package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel pengguna.
 */
public class Pengguna {
    private int idPengguna;
    private String username;
    private String namaLengkap;
    private String kataSandi;
    private String garam;
    private String peran; // "Staf IT" atau "Pemain"
    private boolean aktif;
    private String dibuatPada;

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String username, String namaLengkap, String peran, boolean aktif, String dibuatPada) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.peran = peran;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
    }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }

    public String getGaram() { return garam; }
    public void setGaram(String garam) { this.garam = garam; }

    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public String getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(String dibuatPada) { this.dibuatPada = dibuatPada; }

    public boolean isStafIT() {
        return "Staf IT".equalsIgnoreCase(peran);
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + username + ")";
    }
}
