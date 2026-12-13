package project_pemrograman_desktop.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity untuk tabel rambu beserta daftar pengecohnya.
 */
public class Rambu {
    private int idRambu;
    private String namaRambu;
    private int idKategori;
    private String namaKategori;
    private int idTingkat;
    private String namaTingkat;
    private String artiRambu;
    private String berkasGambar;
    private String penjelasan;
    private boolean aktif;
    private int ditambahkanOleh;
    private String namaPenambah;
    private List<PengecohRambu> daftarPengecoh = new ArrayList<>();

    public Rambu() {
    }

    public int getIdRambu() { return idRambu; }
    public void setIdRambu(int idRambu) { this.idRambu = idRambu; }

    public String getNamaRambu() { return namaRambu; }
    public void setNamaRambu(String namaRambu) { this.namaRambu = namaRambu; }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public int getIdTingkat() { return idTingkat; }
    public void setIdTingkat(int idTingkat) { this.idTingkat = idTingkat; }

    public String getNamaTingkat() { return namaTingkat; }
    public void setNamaTingkat(String namaTingkat) { this.namaTingkat = namaTingkat; }

    public String getArtiRambu() { return artiRambu; }
    public void setArtiRambu(String artiRambu) { this.artiRambu = artiRambu; }

    public String getBerkasGambar() { return berkasGambar; }
    public void setBerkasGambar(String berkasGambar) { this.berkasGambar = berkasGambar; }

    public String getPenjelasan() { return penjelasan; }
    public void setPenjelasan(String penjelasan) { this.penjelasan = penjelasan; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public int getDitambahkanOleh() { return ditambahkanOleh; }
    public void setDitambahkanOleh(int ditambahkanOleh) { this.ditambahkanOleh = ditambahkanOleh; }

    public String getNamaPenambah() { return namaPenambah; }
    public void setNamaPenambah(String namaPenambah) { this.namaPenambah = namaPenambah; }

    public List<PengecohRambu> getDaftarPengecoh() { return daftarPengecoh; }
    public void setDaftarPengecoh(List<PengecohRambu> daftarPengecoh) {
        this.daftarPengecoh = daftarPengecoh != null ? daftarPengecoh : new ArrayList<>();
    }

    @Override
    public String toString() {
        return namaRambu;
    }
}
