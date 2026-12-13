package project_pemrograman_desktop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.Pengguna;
import project_pemrograman_desktop.util.Keamanan;
import project_pemrograman_desktop.util.Koneksi;

/**
 * DAO untuk tabel pengguna dan pemain (autentikasi salted SHA-256, registrasi mandiri transaksional,
 * serta pengelolaan akun pemain oleh Staf IT).
 */
public class PenggunaDao {

    public static class HasilLogin {
        public final Pengguna pengguna;
        public final Pemain pemain; // null bila peran = Staf IT

        public HasilLogin(Pengguna pengguna, Pemain pemain) {
            this.pengguna = pengguna;
            this.pemain = pemain;
        }
    }

    /**
     * Memverifikasi username & kata sandi menggunakan garam (salt) per pengguna + SHA-256.
     * Hanya akun berstatus aktif = 1 yang diizinkan masuk.
     */
    public HasilLogin masuk(String username, String kataSandi) throws SQLException {
        String sql = "SELECT u.id_pengguna, u.username, u.nama_lengkap, u.kata_sandi, u.garam, "
                   + "u.peran, u.aktif, DATE_FORMAT(u.dibuat_pada, '%Y-%m-%d %H:%i:%s') AS dibuat_pada, "
                   + "p.id_pemain, p.nis, p.kelas "
                   + "FROM pengguna u "
                   + "LEFT JOIN pemain p ON p.id_pengguna = u.id_pengguna "
                   + "WHERE u.username = ? AND u.aktif = 1";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String garam = rs.getString("garam");
                String hashTersimpan = rs.getString("kata_sandi");
                if (!Keamanan.cocok(garam, kataSandi, hashTersimpan)) {
                    return null;
                }
                Pengguna u = new Pengguna(
                    rs.getInt("id_pengguna"),
                    rs.getString("username"),
                    rs.getString("nama_lengkap"),
                    rs.getString("peran"),
                    rs.getBoolean("aktif"),
                    rs.getString("dibuat_pada")
                );
                Pemain pm = null;
                int idPemain = rs.getInt("id_pemain");
                if (!rs.wasNull() && idPemain > 0) {
                    pm = new Pemain(
                        idPemain,
                        u.getIdPengguna(),
                        u.getUsername(),
                        u.getNamaLengkap(),
                        rs.getString("nis"),
                        rs.getString("kelas"),
                        u.isAktif(),
                        u.getDibuatPada()
                    );
                }
                return new HasilLogin(u, pm);
            }
        }
    }

    /**
     * Pendaftaran akun mandiri pemain (KF-01, KF-07) dalam satu transaksi database:
     * INSERT pengguna (dengan garam & hash SHA-256) + INSERT pemain.
     */
    public int daftarPemain(String namaLengkap, String username, String kataSandi,
                            String nis, String kelas) throws SQLException {
        String garam = Keamanan.buatGaram();
        String hash = Keamanan.hash(garam, kataSandi);

        String sqlUser = "INSERT INTO pengguna (username, nama_lengkap, kata_sandi, garam, peran, aktif) "
                       + "VALUES (?, ?, ?, ?, 'Pemain', 1)";
        String sqlPemain = "INSERT INTO pemain (id_pengguna, nis, kelas) VALUES (?, ?, ?)";

        Connection con = null;
        try {
            con = Koneksi.buka();
            con.setAutoCommit(false);

            int idPenggunaBaru;
            try (PreparedStatement psUser = con.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, username.trim());
                psUser.setString(2, namaLengkap.trim());
                psUser.setString(3, hash);
                psUser.setString(4, garam);
                psUser.executeUpdate();
                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Gagal memperoleh id_pengguna baru.");
                    }
                    idPenggunaBaru = keys.getInt(1);
                }
            }

            int idPemainBaru;
            try (PreparedStatement psPemain = con.prepareStatement(sqlPemain, Statement.RETURN_GENERATED_KEYS)) {
                psPemain.setInt(1, idPenggunaBaru);
                if (nis == null || nis.trim().isEmpty()) {
                    psPemain.setNull(2, Types.VARCHAR);
                } else {
                    psPemain.setString(2, nis.trim());
                }
                if (kelas == null || kelas.trim().isEmpty()) {
                    psPemain.setNull(3, Types.VARCHAR);
                } else {
                    psPemain.setString(3, kelas.trim());
                }
                psPemain.executeUpdate();
                try (ResultSet keys = psPemain.getGeneratedKeys()) {
                    idPemainBaru = keys.next() ? keys.getInt(1) : 0;
                }
            }

            con.commit();
            return idPemainBaru;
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

    public List<Pemain> semuaPemain() throws SQLException {
        return cariPemain("", "Semua");
    }

    /**
     * Pencarian dan penyaringan akun pemain berdasarkan kata kunci (nama/username/identitas) dan kelompok.
     */
    public List<Pemain> cariPemain(String kataKunci, String filterKelas) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT p.id_pemain, u.id_pengguna, u.username, u.nama_lengkap, p.nis, p.kelas, "
          + "u.aktif, DATE_FORMAT(u.dibuat_pada, '%Y-%m-%d %H:%i:%s') AS dibuat_pada "
          + "FROM pemain p "
          + "JOIN pengguna u ON u.id_pengguna = p.id_pengguna "
          + "WHERE (u.nama_lengkap LIKE ? OR u.username LIKE ? OR COALESCE(p.nis, '') LIKE ?)"
        );
        boolean pakaiKelas = filterKelas != null && !filterKelas.isEmpty() && !"Semua".equalsIgnoreCase(filterKelas);
        if (pakaiKelas) {
            sql.append(" AND p.kelas = ?");
        }
        sql.append(" ORDER BY p.id_pemain ASC");

        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        List<Pemain> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            if (pakaiKelas) {
                ps.setString(4, filterKelas);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Pemain(
                        rs.getInt("id_pemain"),
                        rs.getInt("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("nis"),
                        rs.getString("kelas"),
                        rs.getBoolean("aktif"),
                        rs.getString("dibuat_pada")
                    ));
                }
            }
        }
        return daftar;
    }

    /**
     * Memperbarui data pemain (nama_lengkap, aktif di tabel pengguna; nis, kelas di tabel pemain)
     * secara atomik dalam satu transaksi.
     */
    public void ubahPemain(Pemain p) throws SQLException {
        String sqlUser = "UPDATE pengguna SET nama_lengkap = ?, aktif = ? WHERE id_pengguna = ?";
        String sqlPemain = "UPDATE pemain SET nis = ?, kelas = ? WHERE id_pemain = ?";

        Connection con = null;
        try {
            con = Koneksi.buka();
            con.setAutoCommit(false);

            try (PreparedStatement psUser = con.prepareStatement(sqlUser)) {
                psUser.setString(1, p.getNamaLengkap().trim());
                psUser.setBoolean(2, p.isAktif());
                psUser.setInt(3, p.getIdPengguna());
                psUser.executeUpdate();
            }

            try (PreparedStatement psPemain = con.prepareStatement(sqlPemain)) {
                if (p.getNis() == null || p.getNis().trim().isEmpty()) {
                    psPemain.setNull(1, Types.VARCHAR);
                } else {
                    psPemain.setString(1, p.getNis().trim());
                }
                if (p.getKelas() == null || p.getKelas().trim().isEmpty()) {
                    psPemain.setNull(2, Types.VARCHAR);
                } else {
                    psPemain.setString(2, p.getKelas().trim());
                }
                psPemain.setInt(3, p.getIdPemain());
                psPemain.executeUpdate();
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

    public boolean ubahStatusAktif(int idPengguna, boolean aktif) throws SQLException {
        String sql = "UPDATE pengguna SET aktif = ? WHERE id_pengguna = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPengguna);
            return ps.executeUpdate() == 1;
        }
    }
}
