package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel kategori_rambu.
 */
public class KategoriRambu {
    private int idKategori;
    private String namaKategori;
    private String keterangan;

    public KategoriRambu() {
    }

    public KategoriRambu(int idKategori, String namaKategori, String keterangan) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.keterangan = keterangan;
    }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KategoriRambu)) return false;
        KategoriRambu that = (KategoriRambu) o;
        return idKategori == that.idKategori;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idKategori);
    }

    @Override
    public String toString() {
        return namaKategori;
    }
}
