package project_pemrograman_desktop.util;

import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.Pengguna;
import project_pemrograman_desktop.model.TingkatKesulitan;

/**
 * Menyimpan state sesi pengguna yang sedang login beserta hak akses perannya.
 */
public final class Sesi {

    private static Pengguna penggunaAktif;
    private static Pemain pemainAktif;
    private static TingkatKesulitan tingkatDipilih;

    private Sesi() {
    }

    public static void mulai(Pengguna pengguna, Pemain pemain) {
        penggunaAktif = pengguna;
        pemainAktif = pemain;
    }

    public static void keluar() {
        penggunaAktif = null;
        pemainAktif = null;
        tingkatDipilih = null;
    }

    public static Pengguna getPengguna() {
        return penggunaAktif;
    }

    public static Pemain getPemain() {
        return pemainAktif;
    }

    public static TingkatKesulitan getTingkatDipilih() {
        return tingkatDipilih;
    }

    public static void setTingkatDipilih(TingkatKesulitan tingkat) {
        tingkatDipilih = tingkat;
    }

    public static boolean isLogin() {
        return penggunaAktif != null;
    }

    public static boolean isStafIT() {
        return penggunaAktif != null && "Staf IT".equalsIgnoreCase(penggunaAktif.getPeran());
    }

    public static boolean isPemain() {
        return penggunaAktif != null && "Pemain".equalsIgnoreCase(penggunaAktif.getPeran());
    }
}
