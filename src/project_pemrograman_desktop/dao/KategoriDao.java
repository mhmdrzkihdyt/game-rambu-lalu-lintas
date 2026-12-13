package project_pemrograman_desktop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import project_pemrograman_desktop.model.KategoriRambu;
import project_pemrograman_desktop.util.Koneksi;

/**
 * DAO untuk tabel kategori_rambu (CRUD lengkap + pencarian).
 */
public class KategoriDao {

    public List<KategoriRambu> semua() throws SQLException {
        return cari("");
    }

    public List<KategoriRambu> cari(String kataKunci) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, keterangan "
                   + "FROM kategori_rambu "
                   + "WHERE nama_kategori LIKE ? OR COALESCE(keterangan, '') LIKE ? "
                   + "ORDER BY id_kategori ASC";
        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        List<KategoriRambu> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new KategoriRambu(
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getString("keterangan")
                    ));
                }
            }
        }
        return daftar;
    }

    public int tambah(KategoriRambu k) throws SQLException {
        String sql = "INSERT INTO kategori_rambu (nama_kategori, keterangan) VALUES (?, ?)";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNamaKategori().trim());
            ps.setString(2, k.getKeterangan() == null ? "" : k.getKeterangan().trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean ubah(KategoriRambu k) throws SQLException {
        String sql = "UPDATE kategori_rambu SET nama_kategori = ?, keterangan = ? WHERE id_kategori = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori().trim());
            ps.setString(2, k.getKeterangan() == null ? "" : k.getKeterangan().trim());
            ps.setInt(3, k.getIdKategori());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(int idKategori) throws SQLException {
        String sql = "DELETE FROM kategori_rambu WHERE id_kategori = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            return ps.executeUpdate() == 1;
        }
    }
}
