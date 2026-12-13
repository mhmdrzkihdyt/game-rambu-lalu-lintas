package project_pemrograman_desktop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Koneksi;

/**
 * DAO untuk tabel tingkat_kesulitan (KF-08).
 */
public class TingkatDao {

    public List<TingkatKesulitan> semua() throws SQLException {
        String sql = "SELECT id_tingkat, nama_tingkat, jumlah_soal, batas_waktu, jumlah_nyawa, skor_per_soal "
                   + "FROM tingkat_kesulitan ORDER BY id_tingkat ASC";
        List<TingkatKesulitan> daftar = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new TingkatKesulitan(
                    rs.getInt("id_tingkat"),
                    rs.getString("nama_tingkat"),
                    rs.getInt("jumlah_soal"),
                    rs.getInt("batas_waktu"),
                    rs.getInt("jumlah_nyawa"),
                    rs.getInt("skor_per_soal")
                ));
            }
        }
        return daftar;
    }

    public TingkatKesulitan cariById(int idTingkat) throws SQLException {
        String sql = "SELECT id_tingkat, nama_tingkat, jumlah_soal, batas_waktu, jumlah_nyawa, skor_per_soal "
                   + "FROM tingkat_kesulitan WHERE id_tingkat = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTingkat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TingkatKesulitan(
                        rs.getInt("id_tingkat"),
                        rs.getString("nama_tingkat"),
                        rs.getInt("jumlah_soal"),
                        rs.getInt("batas_waktu"),
                        rs.getInt("jumlah_nyawa"),
                        rs.getInt("skor_per_soal")
                    );
                }
            }
        }
        return null;
    }

    public boolean ubah(TingkatKesulitan t) throws SQLException {
        String sql = "UPDATE tingkat_kesulitan "
                   + "SET jumlah_soal = ?, batas_waktu = ?, jumlah_nyawa = ?, skor_per_soal = ? "
                   + "WHERE id_tingkat = ?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getJumlahSoal());
            ps.setInt(2, t.getBatasWaktu());
            ps.setInt(3, t.getJumlahNyawa());
            ps.setInt(4, t.getSkorPerSoal());
            ps.setInt(5, t.getIdTingkat());
            return ps.executeUpdate() == 1;
        }
    }

    public void resetDefault(int idTingkat) throws SQLException {
        int soal = (idTingkat == 1) ? 10 : (idTingkat == 2 ? 15 : 20);
        int waktu = (idTingkat == 1) ? 60 : (idTingkat == 2 ? 45 : 30);
        TingkatKesulitan def = new TingkatKesulitan(idTingkat, "", soal, waktu, 3, 100);
        ubah(def);
    }
}
