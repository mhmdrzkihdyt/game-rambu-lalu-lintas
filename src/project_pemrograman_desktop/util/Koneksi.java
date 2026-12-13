package project_pemrograman_desktop.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Kelas utilitas koneksi JDBC ke basis data MySQL/MariaDB.
 * Membaca pengaturan dari berkas eksternal db.properties (sejajar folder src / JAR)
 * sehingga konfigurasi dapat diubah tanpa kompilasi ulang.
 */
public final class Koneksi {

    private static final Properties CFG = muat();

    private Koneksi() {
        // Utilitas statis
    }

    private static Properties muat() {
        Properties p = new Properties();
        // Nilai bawaan XAMPP agar tetap berjalan bila db.properties belum dibuat
        p.setProperty("url", "jdbc:mysql://localhost:3306/game_rambu_lalu_lintas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
        p.setProperty("user", "root");
        p.setProperty("password", "");

        Path[] kandidat = new Path[] {
            Path.of("db.properties"),
            Path.of("config", "db.properties")
        };
        for (Path f : kandidat) {
            if (Files.exists(f)) {
                try (Reader r = Files.newBufferedReader(f)) {
                    p.load(r);
                    break;
                } catch (IOException e) {
                    // Tetap gunakan nilai bawaan jika gagal membaca
                }
            }
        }
        return p;
    }

    /**
     * Membuka koneksi baru ke basis data MySQL.
     * Pemanggil wajib menutup Connection (misalnya dengan try-with-resources).
     */
    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(
            CFG.getProperty("url"),
            CFG.getProperty("user"),
            CFG.getProperty("password")
        );
    }

    /**
     * Menerjemahkan SQLException menjadi pesan yang ramah dan mudah dipahami pengguna
     * tanpa membocorkan detail teknis yang membingungkan.
     */
    public static String pesan(SQLException e) {
        if (e == null) {
            return "Terjadi kesalahan basis data yang tidak diketahui.";
        }
        String state = e.getSQLState() != null ? e.getSQLState() : "";
        switch (e.getErrorCode()) {
            case 1045:
                return "Akses basis data ditolak (1045). Periksa username dan password pada berkas db.properties.";
            case 1049:
                return "Basis data 'game_rambu_lalu_lintas' belum tersedia (1049). Silakan impor skrip SQL terlebih dahulu.";
            case 1146:
                return "Tabel basis data tidak ditemukan (1146). Pastikan skrip DDL terbaru sudah dijalankan.";
            case 1062:
                return "Data sudah terdaftar (duplikat). Gunakan nama, username, atau nomor identitas yang berbeda.";
            case 1451:
                return "Data tidak dapat dihapus karena masih digunakan pada riwayat atau tabel lain.";
            case 1452:
                return "Data referensi tidak ditemukan di tabel induk (pelanggaran relasi kunci asing).";
            default:
                if (state.startsWith("08")) {
                    return "Tidak dapat terhubung ke server MySQL. Pastikan layanan MySQL di XAMPP sudah menyala.";
                }
                if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                    return "Driver MySQL Connector/J belum terpasang pada Libraries proyek.";
                }
                return "Terjadi kesalahan saat memproses data basis data: " + e.getMessage();
        }
    }
}
