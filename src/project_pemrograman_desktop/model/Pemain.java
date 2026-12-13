package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel pemain (berelasi 1-ke-1 dengan pengguna).
 */
public class Pemain {
    private int idPemain;
    private int idPengguna;
    private String username;
    private String namaLengkap;
    private String nis;
    private String kelas;
    private boolean aktif;
    private String dibuatPada;

    public Pemain() {
    }

    public Pemain(int idPemain, int idPengguna, String username, String namaLengkap,
                  String nis, String kelas, boolean aktif, String dibuatPada) {
        this.idPemain = idPemain;
        this.idPengguna = idPengguna;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.nis = nis;
        this.kelas = kelas;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
    }

    public int getIdPemain() { return idPemain; }
    public void setIdPemain(int idPemain) { this.idPemain = idPemain; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNis() { return nis; }
    public void setNis(String nis) { this.nis = nis; }

    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public String getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(String dibuatPada) { this.dibuatPada = dibuatPada; }

    @Override
    public String toString() {
        return namaLengkap + (kelas != null && !kelas.isEmpty() ? " (" + kelas + ")" : "");
    }
}
