package project_pemrograman_desktop.model;

/**
 * Entity untuk tabel tingkat_kesulitan.
 */
public class TingkatKesulitan {
    private int idTingkat;
    private String namaTingkat;
    private int jumlahSoal;
    private int batasWaktu;
    private int jumlahNyawa;
    private int skorPerSoal;

    public TingkatKesulitan() {
    }

    public TingkatKesulitan(int idTingkat, String namaTingkat, int jumlahSoal,
                            int batasWaktu, int jumlahNyawa, int skorPerSoal) {
        this.idTingkat = idTingkat;
        this.namaTingkat = namaTingkat;
        this.jumlahSoal = jumlahSoal;
        this.batasWaktu = batasWaktu;
        this.jumlahNyawa = jumlahNyawa;
        this.skorPerSoal = skorPerSoal;
    }

    public int getIdTingkat() { return idTingkat; }
    public void setIdTingkat(int idTingkat) { this.idTingkat = idTingkat; }

    public String getNamaTingkat() { return namaTingkat; }
    public void setNamaTingkat(String namaTingkat) { this.namaTingkat = namaTingkat; }

    public int getJumlahSoal() { return jumlahSoal; }
    public void setJumlahSoal(int jumlahSoal) { this.jumlahSoal = jumlahSoal; }

    public int getBatasWaktu() { return batasWaktu; }
    public void setBatasWaktu(int batasWaktu) { this.batasWaktu = batasWaktu; }

    public int getJumlahNyawa() { return jumlahNyawa; }
    public void setJumlahNyawa(int jumlahNyawa) { this.jumlahNyawa = jumlahNyawa; }

    public int getSkorPerSoal() { return skorPerSoal; }
    public void setSkorPerSoal(int skorPerSoal) { this.skorPerSoal = skorPerSoal; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TingkatKesulitan)) return false;
        TingkatKesulitan that = (TingkatKesulitan) o;
        return idTingkat == that.idTingkat;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idTingkat);
    }

    @Override
    public String toString() {
        return namaTingkat;
    }
}
