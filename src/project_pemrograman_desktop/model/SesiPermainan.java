package project_pemrograman_desktop.model;

import java.time.LocalDateTime;

/**
 * Entity untuk tabel sesi_permainan (header transaksi permainan).
 */
public class SesiPermainan {
    private int idSesi;
    private int idPemain;
    private String namaPemain;
    private String kelasPemain;
    private int idTingkat;
    private String namaTingkat;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private int skor;
    private int jumlahBenar;
    private int jumlahSalah;
    private int nyawaTersisa;
    private String status; // "Selesai", "Kalah", "Dihentikan"

    public SesiPermainan() {
    }

    public int getIdSesi() { return idSesi; }
    public void setIdSesi(int idSesi) { this.idSesi = idSesi; }

    public int getIdPemain() { return idPemain; }
    public void setIdPemain(int idPemain) { this.idPemain = idPemain; }

    public String getNamaPemain() { return namaPemain; }
    public void setNamaPemain(String namaPemain) { this.namaPemain = namaPemain; }

    public String getKelasPemain() { return kelasPemain; }
    public void setKelasPemain(String kelasPemain) { this.kelasPemain = kelasPemain; }

    public int getIdTingkat() { return idTingkat; }
    public void setIdTingkat(int idTingkat) { this.idTingkat = idTingkat; }

    public String getNamaTingkat() { return namaTingkat; }
    public void setNamaTingkat(String namaTingkat) { this.namaTingkat = namaTingkat; }

    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }

    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) { this.waktuSelesai = waktuSelesai; }

    public int getSkor() { return skor; }
    public void setSkor(int skor) { this.skor = skor; }

    public int getJumlahBenar() { return jumlahBenar; }
    public void setJumlahBenar(int jumlahBenar) { this.jumlahBenar = jumlahBenar; }

    public int getJumlahSalah() { return jumlahSalah; }
    public void setJumlahSalah(int jumlahSalah) { this.jumlahSalah = jumlahSalah; }

    public int getNyawaTersisa() { return nyawaTersisa; }
    public void setNyawaTersisa(int nyawaTersisa) { this.nyawaTersisa = nyawaTersisa; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
