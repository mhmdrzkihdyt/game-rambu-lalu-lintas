package project_pemrograman_desktop.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitas validasi masukan pengguna sebelum dikirim ke lapisan DAO.
 */
public final class Validasi {

    private static final DateTimeFormatter FMT_ID = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Validasi() {
    }

    public static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    public static boolean panjangMinimal(String teks, int min) {
        return teks != null && teks.trim().length() >= min;
    }

    public static boolean hanyaUsernameValid(String username) {
        if (kosong(username)) {
            return false;
        }
        return username.trim().matches("^[a-zA-Z0-9._-]{3,30}$");
    }

    public static boolean nisValid(String nis) {
        if (kosong(nis)) {
            return true; // Nomor identitas bersifat opsional di skema (NULL diperbolehkan)
        }
        return nis.trim().matches("^[a-zA-Z0-9-]{3,20}$");
    }

    /**
     * Mengubah tanggal masukan (dd-MM-yyyy atau yyyy-MM-dd) ke format ISO yyyy-MM-dd untuk query SQL.
     * Mengembalikan null jika kosong atau format tidak valid.
     */
    public static String keIsoDate(String teks) {
        if (kosong(teks)) {
            return null;
        }
        String s = teks.trim();
        try {
            return LocalDate.parse(s, FMT_ID).format(FMT_ISO);
        } catch (DateTimeParseException ex1) {
            try {
                return LocalDate.parse(s, FMT_ISO).format(FMT_ISO);
            } catch (DateTimeParseException ex2) {
                return null;
            }
        }
    }
}
