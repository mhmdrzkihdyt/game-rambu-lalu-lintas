package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel jawaban_sesi (detail transaksi permainan).
 */
public class JawabanSesi {
    private int idJawaban;
    private int idSesi;
    private int urutan;
    private int idRambu;
    private String namaRambu;
    private Integer idPengecohDipilih; // NULL bila Benar atau Waktu Habis
    private String teksPengecohDipilih;
    private String statusJawaban; // "Benar", "Salah", "Waktu Habis"
    private double waktuRespons;  // detik (DECIMAL(4,1))

    public JawabanSesi() {
    }

    public JawabanSesi(int urutan, int idRambu, Integer idPengecohDipilih,
                       String statusJawaban, double waktuRespons) {
        this.urutan = urutan;
        this.idRambu = idRambu;
        this.idPengecohDipilih = idPengecohDipilih;
        this.statusJawaban = statusJawaban;
        this.waktuRespons = waktuRespons;
    }

    public int getIdJawaban() { return idJawaban; }
    public void setIdJawaban(int idJawaban) { this.idJawaban = idJawaban; }

    public int getIdSesi() { return idSesi; }
    public void setIdSesi(int idSesi) { this.idSesi = idSesi; }

    public int getUrutan() { return urutan; }
    public void setUrutan(int urutan) { this.urutan = urutan; }

    public int getIdRambu() { return idRambu; }
    public void setIdRambu(int idRambu) { this.idRambu = idRambu; }

    public String getNamaRambu() { return namaRambu; }
    public void setNamaRambu(String namaRambu) { this.namaRambu = namaRambu; }

    public Integer getIdPengecohDipilih() { return idPengecohDipilih; }
    public void setIdPengecohDipilih(Integer idPengecohDipilih) { this.idPengecohDipilih = idPengecohDipilih; }

    public String getTeksPengecohDipilih() { return teksPengecohDipilih; }
    public void setTeksPengecohDipilih(String teksPengecohDipilih) { this.teksPengecohDipilih = teksPengecohDipilih; }

    public String getStatusJawaban() { return statusJawaban; }
    public void setStatusJawaban(String statusJawaban) { this.statusJawaban = statusJawaban; }

    public double getWaktuRespons() { return waktuRespons; }
    public void setWaktuRespons(double waktuRespons) { this.waktuRespons = waktuRespons; }
}
