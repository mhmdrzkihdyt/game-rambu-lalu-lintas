package project_pemrograman_desktop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import project_pemrograman_desktop.model.PengecohRambu;
import project_pemrograman_desktop.model.Rambu;
import project_pemrograman_desktop.util.Koneksi;

/**
 * DAO untuk tabel rambu dan pengecoh_rambu (KF-03, KF-04, KF-05, KF-06).
 * Operasi simpan & ubah rambu beserta pengecohnya dijalankan dalam satu transaksi atomik.
 */
public class RambuDao {

    public List<Rambu> semua() throws SQLException {
        return cari("", null, null);
    }

    /**
     * Pencarian dan penyaringan rambu berdasarkan nama, kategori, dan tingkat kesulitan.
     */
    public List<Rambu> cari(String kataKunci, Integer idKategori, Integer idTingkat) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT r.id_rambu, r.nama_rambu, r.id_kategori, k.nama_kategori, "
          + "r.id_tingkat, t.nama_tingkat, r.arti_rambu, r.berkas_gambar, "
          + "r.penjelasan, r.aktif, r.ditambahkan_oleh, u.nama_lengkap AS nama_penambah "
          + "FROM rambu r "
          + "JOIN kategori_rambu k ON k.id_kategori = r.id_kategori "
          + "JOIN tingkat_kesulitan t ON t.id_tingkat = r.id_tingkat "
          + "JOIN pengguna u ON u.id_pengguna = r.ditambahkan_oleh "
          + "WHERE (r.nama_rambu LIKE ? OR r.arti_rambu LIKE ?)"
        );
        if (idKategori != null && idKategori > 0) {
            sql.append(" AND r.id_kategori = ?");
        }
        if (idTingkat != null && idTingkat > 0) {
            sql.append(" AND r.id_tingkat = ?");
        }
        sql.append(" ORDER BY r.id_rambu ASC");

        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        List<Rambu> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, pola);
            ps.setString(idx++, pola);
            if (idKategori != null && idKategori > 0) {
                ps.setInt(idx++, idKategori);
            }
            if (idTingkat != null && idTingkat > 0) {
                ps.setInt(idx++, idTingkat);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRambu(rs));
                }
            }
            muatPengecoh(con, daftar);
        }
        return daftar;
    }

    /**
     * Mengambil daftar rambu aktif untuk permainan pada tingkat kesulitan tertentu beserta pengecohnya.
     */
    public List<Rambu> aktifByTingkat(int idTingkat) throws SQLException {
        String sql = "SELECT r.id_rambu, r.nama_rambu, r.id_kategori, k.nama_kategori, "
                   + "r.id_tingkat, t.nama_tingkat, r.arti_rambu, r.berkas_gambar, "
                   + "r.penjelasan, r.aktif, r.ditambahkan_oleh, u.nama_lengkap AS nama_penambah "
                   + "FROM rambu r "
                   + "JOIN kategori_rambu k ON k.id_kategori = r.id_kategori "
                   + "JOIN tingkat_kesulitan t ON t.id_tingkat = r.id_tingkat "
                   + "JOIN pengguna u ON u.id_pengguna = r.ditambahkan_oleh "
                   + "WHERE r.aktif = 1 AND r.id_tingkat = ? "
                   + "ORDER BY r.id_rambu ASC";
        List<Rambu> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTingkat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRambu(rs));
                }
            }
            muatPengecoh(con, daftar);
        }
        return daftar;
    }

    /**
     * Menghitung jumlah rambu aktif per tingkat kesulitan (untuk Dashboard Staf IT & validasi main).
     */
    public Map<Integer, Integer> hitungAktifPerTingkat() throws SQLException {
        String sql = "SELECT id_tingkat, COUNT(*) AS jumlah FROM rambu WHERE aktif = 1 GROUP BY id_tingkat";
        Map<Integer, Integer> hasil = new LinkedHashMap<>();
        hasil.put(1, 0);
        hasil.put(2, 0);
        hasil.put(3, 0);
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getInt("id_tingkat"), rs.getInt("jumlah"));
            }
        }
        return hasil;
    }

    /**
     * Menambah rambu baru beserta minimal 3 pengecohnya dalam satu transaksi (commit/rollback).
     */
    public int tambah(Rambu r, List<String> teksPengecoh) throws SQLException {
        String sqlRambu = "INSERT INTO rambu (nama_rambu, id_kategori, id_tingkat, arti_rambu, "
                        + "berkas_gambar, penjelasan, aktif, ditambahkan_oleh) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlPengecoh = "INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (?, ?)";

        Connection con = null;
        try {
            con = Koneksi.buka();
            con.setAutoCommit(false);

            int idBaru;
            try (PreparedStatement ps = con.prepareStatement(sqlRambu, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, r.getNamaRambu().trim());
                ps.setInt(2, r.getIdKategori());
                ps.setInt(3, r.getIdTingkat());
                ps.setString(4, r.getArtiRambu().trim());
                ps.setString(5, r.getBerkasGambar().trim());
                ps.setString(6, r.getPenjelasan().trim());
                ps.setBoolean(7, r.isAktif());
                ps.setInt(8, r.getDitambahkanOleh());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Gagal memperoleh id_rambu baru.");
                    }
                    idBaru = keys.getInt(1);
                }
            }

            if (teksPengecoh != null && !teksPengecoh.isEmpty()) {
                try (PreparedStatement psP = con.prepareStatement(sqlPengecoh)) {
                    for (String p : teksPengecoh) {
                        if (p != null && !p.trim().isEmpty()) {
                            psP.setInt(1, idBaru);
                            psP.setString(2, p.trim());
                            psP.addBatch();
                        }
                    }
                    psP.executeBatch();
                }
            }

            con.commit();
            return idBaru;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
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

    /**
     * Memperbarui data rambu dan menyelaraskan daftar pengecohnya dalam satu transaksi.
     * Pengecoh yang masih diacu jawaban_sesi dipertahankan agar integritas referensial tetap terjaga.
     */
    public void ubah(Rambu r, List<String> teksPengecohBaru) throws SQLException {
        String sqlUpdate = "UPDATE rambu SET nama_rambu = ?, id_kategori = ?, id_tingkat = ?, "
                         + "arti_rambu = ?, berkas_gambar = ?, penjelasan = ?, aktif = ? "
                         + "WHERE id_rambu = ?";
        String sqlCekLama = "SELECT id_pengecoh, teks_pengecoh FROM pengecoh_rambu WHERE id_rambu = ?";
        String sqlHapusTakDipakai = "DELETE FROM pengecoh_rambu WHERE id_pengecoh = ? "
                                  + "AND id_pengecoh NOT IN (SELECT DISTINCT id_pengecoh_dipilih FROM jawaban_sesi WHERE id_pengecoh_dipilih IS NOT NULL)";
        String sqlInsert = "INSERT IGNORE INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (?, ?)";

        Connection con = null;
        try {
            con = Koneksi.buka();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setString(1, r.getNamaRambu().trim());
                ps.setInt(2, r.getIdKategori());
                ps.setInt(3, r.getIdTingkat());
                ps.setString(4, r.getArtiRambu().trim());
                ps.setString(5, r.getBerkasGambar().trim());
                ps.setString(6, r.getPenjelasan().trim());
                ps.setBoolean(7, r.isAktif());
                ps.setInt(8, r.getIdRambu());
                ps.executeUpdate();
            }

            if (teksPengecohBaru != null) {
                List<String> bersih = new ArrayList<>();
                for (String t : teksPengecohBaru) {
                    if (t != null && !t.trim().isEmpty()) {
                        bersih.add(t.trim());
                    }
                }
                // Hapus pengecoh lama yang tidak lagi ada di daftar baru (bila tidak diacu jawaban_sesi)
                try (PreparedStatement psLama = con.prepareStatement(sqlCekLama);
                     PreparedStatement psDel = con.prepareStatement(sqlHapusTakDipakai)) {
                    psLama.setInt(1, r.getIdRambu());
                    try (ResultSet rs = psLama.executeQuery()) {
                        while (rs.next()) {
                            int idP = rs.getInt("id_pengecoh");
                            String teks = rs.getString("teks_pengecoh");
                            if (!bersih.contains(teks)) {
                                psDel.setInt(1, idP);
                                psDel.addBatch();
                            }
                        }
                    }
                    psDel.executeBatch();
                }

                // Tambahkan pengecoh baru
                try (PreparedStatement psIns = con.prepareStatement(sqlInsert)) {
                    for (String t : bersih) {
                        psIns.setInt(1, r.getIdRambu());
                        psIns.setString(2, t);
                        psIns.addBatch();
                    }
                    psIns.executeBatch();
                }
            }

            con.commit();
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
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

    /**
     * Memeriksa apakah rambu sudah pernah muncul pada riwayat jawaban_sesi (sesuai PD_P10 hal. 7).
     */
    public boolean sudahDipakaiDiSesi(int idRambu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM jawaban_sesi WHERE id_rambu = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRambu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean hapus(int idRambu) throws SQLException {
        String sql = "DELETE FROM rambu WHERE id_rambu = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRambu);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Soft delete: menonaktifkan rambu agar tidak tampil di permainan tanpa merusak riwayat.
     */
    public boolean nonaktifkan(int idRambu) throws SQLException {
        String sql = "UPDATE rambu SET aktif = 0 WHERE id_rambu = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRambu);
            return ps.executeUpdate() == 1;
        }
    }

    private Rambu mapRambu(ResultSet rs) throws SQLException {
        Rambu r = new Rambu();
        r.setIdRambu(rs.getInt("id_rambu"));
        r.setNamaRambu(rs.getString("nama_rambu"));
        r.setIdKategori(rs.getInt("id_kategori"));
        r.setNamaKategori(rs.getString("nama_kategori"));
        r.setIdTingkat(rs.getInt("id_tingkat"));
        r.setNamaTingkat(rs.getString("nama_tingkat"));
        r.setArtiRambu(rs.getString("arti_rambu"));
        r.setBerkasGambar(rs.getString("berkas_gambar"));
        r.setPenjelasan(rs.getString("penjelasan"));
        r.setAktif(rs.getBoolean("aktif"));
        r.setDitambahkanOleh(rs.getInt("ditambahkan_oleh"));
        r.setNamaPenambah(rs.getString("nama_penambah"));
        return r;
    }

    private void muatPengecoh(Connection con, List<Rambu> daftar) throws SQLException {
        if (daftar.isEmpty()) {
            return;
        }
        Map<Integer, Rambu> peta = new HashMap<>();
        for (Rambu r : daftar) {
            peta.put(r.getIdRambu(), r);
        }
        String sql = "SELECT id_pengecoh, id_rambu, teks_pengecoh FROM pengecoh_rambu ORDER BY id_pengecoh ASC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idR = rs.getInt("id_rambu");
                Rambu r = peta.get(idR);
                if (r != null) {
                    r.getDaftarPengecoh().add(new PengecohRambu(
                        rs.getInt("id_pengecoh"),
                        idR,
                        rs.getString("teks_pengecoh")
                    ));
                }
            }
        }
    }
}
