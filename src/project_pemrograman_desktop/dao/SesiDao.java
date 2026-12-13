package project_pemrograman_desktop.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import project_pemrograman_desktop.model.JawabanSesi;
import project_pemrograman_desktop.model.SesiPermainan;
import project_pemrograman_desktop.util.Koneksi;

/**
 * DAO untuk transaksi sesi_permainan dan jawaban_sesi (KF-09, KF-14, KF-15, KF-16, KF-18, KF-19).
 * Penyimpanan hasil permainan menggunakan transaksi JDBC (setAutoCommit(false), commit, rollback).
 */
public class SesiDao {

    public static class RingkasanDashboard {
        public int totalRambuAktif;
        public int totalPemain;
        public int totalKategori;
        public int totalSesi;
    }

    public static class RingkasanPemain {
        public int jumlahSesi;
        public int skorTertinggi;
        public double rataRataSkor;
        public double akurasiPersen;
    }

    public static class RekapJawaban {
        public String namaRambu;
        public String namaKategori;
        public int jumlahBenar;
        public int jumlahSalah;
        public int jumlahWaktuHabis;

        public int getTotal() {
            return jumlahBenar + jumlahSalah + jumlahWaktuHabis;
        }

        public double getPersenBenar() {
            int tot = getTotal();
            return tot == 0 ? 0.0 : (100.0 * jumlahBenar / tot);
        }
    }

    /**
     * Menyimpan header sesi_permainan dan seluruh rincian jawaban_sesi (batch) dalam satu transaksi atomik.
     * Bila salah satu langkah gagal, seluruh perubahan dibatalkan (rollback) agar tidak ada data setengah jadi.
     */
    public int simpan(SesiPermainan sesi, List<JawabanSesi> daftarJawaban) throws SQLException {
        String sqlSesi = "INSERT INTO sesi_permainan "
                       + "(id_pemain, id_tingkat, waktu_mulai, waktu_selesai, skor, jumlah_benar, jumlah_salah, nyawa_tersisa, status) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO jawaban_sesi "
                         + "(id_sesi, urutan, id_rambu, id_pengecoh_dipilih, status_jawaban, waktu_respons) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = Koneksi.buka();
            con.setAutoCommit(false); // 1. Mulai transaksi

            int idSesiBaru;
            try (PreparedStatement psSesi = con.prepareStatement(sqlSesi, Statement.RETURN_GENERATED_KEYS)) {
                psSesi.setInt(1, sesi.getIdPemain());
                psSesi.setInt(2, sesi.getIdTingkat());
                psSesi.setTimestamp(3, Timestamp.valueOf(sesi.getWaktuMulai()));
                psSesi.setTimestamp(4, Timestamp.valueOf(sesi.getWaktuSelesai()));
                psSesi.setInt(5, sesi.getSkor());
                psSesi.setInt(6, sesi.getJumlahBenar());
                psSesi.setInt(7, sesi.getJumlahSalah());
                psSesi.setInt(8, sesi.getNyawaTersisa());
                psSesi.setString(9, sesi.getStatus());
                psSesi.executeUpdate();

                try (ResultSet keys = psSesi.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Gagal memperoleh id_sesi baru.");
                    }
                    idSesiBaru = keys.getInt(1);
                }
            }

            if (daftarJawaban != null && !daftarJawaban.isEmpty()) {
                try (PreparedStatement psDet = con.prepareStatement(sqlDetail)) {
                    for (JawabanSesi j : daftarJawaban) {
                        psDet.setInt(1, idSesiBaru);
                        psDet.setInt(2, j.getUrutan());
                        psDet.setInt(3, j.getIdRambu());
                        if (j.getIdPengecohDipilih() == null) {
                            psDet.setNull(4, Types.INTEGER);
                        } else {
                            psDet.setInt(4, j.getIdPengecohDipilih());
                        }
                        psDet.setString(5, j.getStatusJawaban());
                        BigDecimal resp = BigDecimal.valueOf(Math.max(0.0, Math.min(999.9, j.getWaktuRespons())))
                                .setScale(1, RoundingMode.HALF_UP);
                        psDet.setBigDecimal(6, resp);
                        psDet.addBatch();
                    }
                    psDet.executeBatch();
                }
            }

            con.commit(); // 2. Simpan permanen semua langkah
            sesi.setIdSesi(idSesiBaru);
            return idSesiBaru;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // 3. Batalkan semua bila ada galat
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<SesiPermainan> riwayatPemain(int idPemain, Integer idTingkat, String tglDariIso, String tglSampaiIso) throws SQLException {
        return semuaRiwayat(idTingkat, idPemain, tglDariIso, tglSampaiIso);
    }

    public List<SesiPermainan> semuaRiwayat(Integer idTingkat, Integer idPemain, String tglDariIso, String tglSampaiIso) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT s.id_sesi, s.id_pemain, u.nama_lengkap AS nama_pemain, p.kelas, "
          + "s.id_tingkat, t.nama_tingkat, s.waktu_mulai, s.waktu_selesai, "
          + "s.skor, s.jumlah_benar, s.jumlah_salah, s.nyawa_tersisa, s.status "
          + "FROM sesi_permainan s "
          + "JOIN pemain p ON p.id_pemain = s.id_pemain "
          + "JOIN pengguna u ON u.id_pengguna = p.id_pengguna "
          + "JOIN tingkat_kesulitan t ON t.id_tingkat = s.id_tingkat "
          + "WHERE 1=1"
        );
        if (idPemain != null && idPemain > 0) {
            sql.append(" AND s.id_pemain = ?");
        }
        if (idTingkat != null && idTingkat > 0) {
            sql.append(" AND s.id_tingkat = ?");
        }
        if (tglDariIso != null && !tglDariIso.isEmpty()) {
            sql.append(" AND DATE(s.waktu_mulai) >= ?");
        }
        if (tglSampaiIso != null && !tglSampaiIso.isEmpty()) {
            sql.append(" AND DATE(s.waktu_mulai) <= ?");
        }
        sql.append(" ORDER BY s.waktu_mulai DESC, s.id_sesi DESC");

        List<SesiPermainan> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (idPemain != null && idPemain > 0) {
                ps.setInt(idx++, idPemain);
            }
            if (idTingkat != null && idTingkat > 0) {
                ps.setInt(idx++, idTingkat);
            }
            if (tglDariIso != null && !tglDariIso.isEmpty()) {
                ps.setString(idx++, tglDariIso);
            }
            if (tglSampaiIso != null && !tglSampaiIso.isEmpty()) {
                ps.setString(idx++, tglSampaiIso);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SesiPermainan s = new SesiPermainan();
                    s.setIdSesi(rs.getInt("id_sesi"));
                    s.setIdPemain(rs.getInt("id_pemain"));
                    s.setNamaPemain(rs.getString("nama_pemain"));
                    s.setKelasPemain(rs.getString("kelas"));
                    s.setIdTingkat(rs.getInt("id_tingkat"));
                    s.setNamaTingkat(rs.getString("nama_tingkat"));
                    Timestamp tm = rs.getTimestamp("waktu_mulai");
                    Timestamp ts = rs.getTimestamp("waktu_selesai");
                    if (tm != null) s.setWaktuMulai(tm.toLocalDateTime());
                    if (ts != null) s.setWaktuSelesai(ts.toLocalDateTime());
                    s.setSkor(rs.getInt("skor"));
                    s.setJumlahBenar(rs.getInt("jumlah_benar"));
                    s.setJumlahSalah(rs.getInt("jumlah_salah"));
                    s.setNyawaTersisa(rs.getInt("nyawa_tersisa"));
                    s.setStatus(rs.getString("status"));
                    daftar.add(s);
                }
            }
        }
        return daftar;
    }

    public List<JawabanSesi> detailJawaban(int idSesi) throws SQLException {
        String sql = "SELECT j.id_jawaban, j.id_sesi, j.urutan, j.id_rambu, r.nama_rambu, "
                   + "j.id_pengecoh_dipilih, pr.teks_pengecoh, j.status_jawaban, j.waktu_respons "
                   + "FROM jawaban_sesi j "
                   + "JOIN rambu r ON r.id_rambu = j.id_rambu "
                   + "LEFT JOIN pengecoh_rambu pr ON pr.id_pengecoh = j.id_pengecoh_dipilih "
                   + "WHERE j.id_sesi = ? ORDER BY j.urutan ASC";
        List<JawabanSesi> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSesi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JawabanSesi j = new JawabanSesi();
                    j.setIdJawaban(rs.getInt("id_jawaban"));
                    j.setIdSesi(rs.getInt("id_sesi"));
                    j.setUrutan(rs.getInt("urutan"));
                    j.setIdRambu(rs.getInt("id_rambu"));
                    j.setNamaRambu(rs.getString("nama_rambu"));
                    int idP = rs.getInt("id_pengecoh_dipilih");
                    j.setIdPengecohDipilih(rs.wasNull() ? null : idP);
                    j.setTeksPengecohDipilih(rs.getString("teks_pengecoh"));
                    j.setStatusJawaban(rs.getString("status_jawaban"));
                    j.setWaktuRespons(rs.getDouble("waktu_respons"));
                    daftar.add(j);
                }
            }
        }
        return daftar;
    }

    public RingkasanDashboard ringkasanDashboard() throws SQLException {
        RingkasanDashboard r = new RingkasanDashboard();
        String sql = "SELECT "
                   + "(SELECT COUNT(*) FROM rambu WHERE aktif = 1) AS total_rambu, "
                   + "(SELECT COUNT(*) FROM pemain) AS total_pemain, "
                   + "(SELECT COUNT(*) FROM kategori_rambu) AS total_kategori, "
                   + "(SELECT COUNT(*) FROM sesi_permainan) AS total_sesi";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                r.totalRambuAktif = rs.getInt("total_rambu");
                r.totalPemain = rs.getInt("total_pemain");
                r.totalKategori = rs.getInt("total_kategori");
                r.totalSesi = rs.getInt("total_sesi");
            }
        }
        return r;
    }

    public RingkasanPemain ringkasanPemain(int idPemain) throws SQLException {
        RingkasanPemain r = new RingkasanPemain();
        String sql = "SELECT COUNT(*) AS jml, COALESCE(MAX(skor), 0) AS maks, "
                   + "COALESCE(AVG(skor), 0) AS rata, "
                   + "COALESCE(100.0 * SUM(jumlah_benar) / NULLIF(SUM(jumlah_benar + jumlah_salah), 0), 0) AS akurasi "
                   + "FROM sesi_permainan WHERE id_pemain = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemain);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r.jumlahSesi = rs.getInt("jml");
                    r.skorTertinggi = rs.getInt("maks");
                    r.rataRataSkor = rs.getDouble("rata");
                    r.akurasiPersen = rs.getDouble("akurasi");
                }
            }
        }
        return r;
    }

    public List<RekapJawaban> rekapJawaban(String tglDariIso, String tglSampaiIso, Integer idTingkat) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT r.nama_rambu, k.nama_kategori, "
          + "SUM(CASE WHEN j.status_jawaban = 'Benar' THEN 1 ELSE 0 END) AS jml_benar, "
          + "SUM(CASE WHEN j.status_jawaban = 'Salah' THEN 1 ELSE 0 END) AS jml_salah, "
          + "SUM(CASE WHEN j.status_jawaban = 'Waktu Habis' THEN 1 ELSE 0 END) AS jml_habis "
          + "FROM jawaban_sesi j "
          + "JOIN sesi_permainan s ON s.id_sesi = j.id_sesi "
          + "JOIN rambu r ON r.id_rambu = j.id_rambu "
          + "JOIN kategori_rambu k ON k.id_kategori = r.id_kategori "
          + "WHERE 1=1"
        );
        if (idTingkat != null && idTingkat > 0) {
            sql.append(" AND s.id_tingkat = ?");
        }
        if (tglDariIso != null && !tglDariIso.isEmpty()) {
            sql.append(" AND DATE(s.waktu_mulai) >= ?");
        }
        if (tglSampaiIso != null && !tglSampaiIso.isEmpty()) {
            sql.append(" AND DATE(s.waktu_mulai) <= ?");
        }
        sql.append(" GROUP BY r.id_rambu, r.nama_rambu, k.nama_kategori ORDER BY k.nama_kategori ASC, jml_benar DESC");

        List<RekapJawaban> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (idTingkat != null && idTingkat > 0) {
                ps.setInt(idx++, idTingkat);
            }
            if (tglDariIso != null && !tglDariIso.isEmpty()) {
                ps.setString(idx++, tglDariIso);
            }
            if (tglSampaiIso != null && !tglSampaiIso.isEmpty()) {
                ps.setString(idx++, tglSampaiIso);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RekapJawaban rk = new RekapJawaban();
                    rk.namaRambu = rs.getString("nama_rambu");
                    rk.namaKategori = rs.getString("nama_kategori");
                    rk.jumlahBenar = rs.getInt("jml_benar");
                    rk.jumlahSalah = rs.getInt("jml_salah");
                    rk.jumlahWaktuHabis = rs.getInt("jml_habis");
                    daftar.add(rk);
                }
            }
        }
        return daftar;
    }
}
