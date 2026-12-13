package project_pemrograman_desktop.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utilitas keamanan kata sandi menggunakan SHA-256 dengan garam (salt) acak 32 karakter heksadesimal.
 * Format cocok dengan fungsi MySQL: SHA2(CONCAT(garam, kata_sandi), 256).
 */
public final class Keamanan {

    private static final SecureRandom RANDOM = new SecureRandom();

    private Keamanan() {
    }

    /**
     * Menghasilkan garam (salt) acak sepanjang 32 karakter heksadesimal (16 byte).
     */
    public static String buatGaram() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return keHeksa(bytes);
    }

    /**
     * Menghitung hash SHA-256 dari (garam + kataSandi) dalam 64 karakter heksadesimal huruf kecil.
     */
    public static String hash(String garam, String kataSandi) {
        String gabungan = (garam == null ? "" : garam) + (kataSandi == null ? "" : kataSandi);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(gabungan.getBytes(StandardCharsets.UTF_8));
            return keHeksa(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia pada JVM ini.", e);
        }
    }

    /**
     * Memverifikasi kecocokan kata sandi masukan terhadap hash tersimpan dengan perbandingan konstan.
     */
    public static boolean cocok(String garam, String kataSandiMasukan, String hashTersimpan) {
        if (hashTersimpan == null) {
            return false;
        }
        String hasil = hash(garam, kataSandiMasukan);
        return MessageDigest.isEqual(
            hasil.getBytes(StandardCharsets.UTF_8),
            hashTersimpan.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String keHeksa(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
