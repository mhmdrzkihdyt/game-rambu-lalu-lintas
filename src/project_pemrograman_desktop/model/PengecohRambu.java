package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel pengecoh_rambu.
 */
public class PengecohRambu {
    private int idPengecoh;
    private int idRambu;
    private String teksPengecoh;

    public PengecohRambu() {
    }

    public PengecohRambu(int idPengecoh, int idRambu, String teksPengecoh) {
        this.idPengecoh = idPengecoh;
        this.idRambu = idRambu;
        this.teksPengecoh = teksPengecoh;
    }

    public int getIdPengecoh() { return idPengecoh; }
    public void setIdPengecoh(int idPengecoh) { this.idPengecoh = idPengecoh; }

    public int getIdRambu() { return idRambu; }
    public void setIdRambu(int idRambu) { this.idRambu = idRambu; }

    public String getTeksPengecoh() { return teksPengecoh; }
    public void setTeksPengecoh(String teksPengecoh) { this.teksPengecoh = teksPengecoh; }

    @Override
    public String toString() {
        return teksPengecoh;
    }
}
