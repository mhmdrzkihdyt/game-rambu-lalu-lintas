import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import project_pemrograman_desktop.dao.KategoriDao;
import project_pemrograman_desktop.dao.PenggunaDao;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.JawabanSesi;
import project_pemrograman_desktop.model.KategoriRambu;
import project_pemrograman_desktop.model.Rambu;
import project_pemrograman_desktop.model.SesiPermainan;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.LaporanUtil;

/**
 * Pengujian fungsi otomatis Tahap 2 & Tahap 3 terhadap basis data MySQL nyata.
 */
public class UjiFungsiTahap2 {

    private static int lulus = 0;
    private static int gagal = 0;

    private static void cek(String namaUji, boolean kondisi, String detail) {
        if (kondisi) {
            lulus++;
            System.out.println("[LULUS] " + namaUji + " -> " + detail);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + namaUji + " -> " + detail);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== PENGUJIAN OTOMATIS GAME EDUKASI RAMBU LALU LINTAS ===");

        // 1. Koneksi JDBC via db.properties
        try (Connection con = Koneksi.buka()) {
            cek("UJI-01 Koneksi JDBC MySQL", con != null && !con.isClosed(),
                    "Terhubung ke " + con.getMetaData().getDatabaseProductName() + " (phpMyAdmin / XAMPP)");
        }

        PenggunaDao pDao = new PenggunaDao();
        KategoriDao kDao = new KategoriDao();
        TingkatDao tDao = new TingkatDao();
        RambuDao rDao = new RambuDao();
        SesiDao sDao = new SesiDao();

        // 2. Login Staf IT & Pemain (Salted SHA-256)
        PenggunaDao.HasilLogin loginStaf = pDao.masuk("StafIT", "admin123");
        cek("UJI-02 Login Staf IT (Hash SHA-256+Salt)", loginStaf != null && loginStaf.pengguna.isStafIT(),
                loginStaf != null ? "Masuk sebagai " + loginStaf.pengguna.getNamaLengkap() : "null");

        String[][] akunPemain = {
            {"Lita", "Lita123", "Lita Widya Putri"},
            {"Firda", "Firda123", "Finda Farhana"},
            {"Sherin", "Sherin123", "Sherin Tri Aprilia Pangesti"},
            {"Siti", "Siti123", "Siti Puspita Indriyanti"},
            {"Ziyad", "Ziyad123", "Ziyad Hakim Ayyasi"}
        };
        boolean semuaPemainOk = true;
        for (String[] ak : akunPemain) {
            PenggunaDao.HasilLogin hp = pDao.masuk(ak[0], ak[1]);
            if (hp == null || hp.pemain == null || !ak[2].equals(hp.pengguna.getNamaLengkap())) {
                semuaPemainOk = false;
            }
        }
        cek("UJI-03 Login 5 Akun Pemain (Lita, Firda, Sherin, Siti, Ziyad)", semuaPemainOk,
                "Seluruh 5 akun pemain berhasil diverifikasi SHA-256+Salt");

        // 3. Uji Negatif: Sandi salah & SQL Injection
        PenggunaDao.HasilLogin loginSalah = pDao.masuk("StafIT", "salah999");
        cek("UJI-04 Tolak Kata Sandi Salah", loginSalah == null, "Login ditolak sesuai harapan");

        PenggunaDao.HasilLogin loginSqli = pDao.masuk("' OR '1'='1' -- ", "bebas");
        cek("UJI-05 Tolak SQL Injection (PreparedStatement)", loginSqli == null, "Percobaan injeksi ditolak aman");

        // 4. CRUD Kategori + Penolakan FK 1451
        KategoriRambu katBaru = new KategoriRambu(0, "Uji Kategori Sementara", "Untuk uji CRUD");
        int idKatBaru = kDao.tambah(katBaru);
        katBaru.setIdKategori(idKatBaru);
        katBaru.setKeterangan("Keterangan telah diubah");
        boolean ubahKat = kDao.ubah(katBaru);
        List<KategoriRambu> hasilCariKat = kDao.cari("Uji Kategori");
        boolean hapusKat = kDao.hapus(idKatBaru);
        cek("UJI-06 CRUD Kategori (Tambah, Ubah, Cari, Hapus)",
                idKatBaru > 0 && ubahKat && hasilCariKat.size() == 1 && hapusKat,
                "ID=" + idKatBaru + ", cari=" + hasilCariKat.size() + ", hapus=" + hapusKat);

        boolean tolakFk1451 = false;
        try {
            kDao.hapus(1); // Peringatan masih dipakai rambu
        } catch (SQLException ex) {
            tolakFk1451 = (ex.getErrorCode() == 1451);
        }
        cek("UJI-07 Integritas Referensial FK (Galat 1451)", tolakFk1451,
                "Penghapusan kategori yang masih diacu rambu ditolak (Error 1451)");

        // 5. CRUD Rambu + Pengecoh (Transaksional) + Cari/Filter
        Rambu rBaru = new Rambu();
        rBaru.setNamaRambu("Rambu Uji Otomatis");
        rBaru.setIdKategori(1);
        rBaru.setIdTingkat(1);
        rBaru.setArtiRambu("Arti rambu uji otomatis");
        rBaru.setBerkasGambar("gambar_rambu/rambu_peringatan_hati_hati.png");
        rBaru.setPenjelasan("Penjelasan rambu uji otomatis");
        rBaru.setAktif(true);
        rBaru.setDitambahkanOleh(1);
        int idRambuBaru = rDao.tambah(rBaru, Arrays.asList("Pengecoh A", "Pengecoh B", "Pengecoh C"));
        List<Rambu> cariR = rDao.cari("Rambu Uji Otomatis", 1, 1);
        boolean punya3Pengecoh = !cariR.isEmpty() && cariR.get(0).getDaftarPengecoh().size() == 3;
        boolean softDel = rDao.nonaktifkan(idRambuBaru);
        boolean hardDel = rDao.hapus(idRambuBaru);
        cek("UJI-08 CRUD Rambu + 3 Pengecoh + Filter + Soft/Hard Delete",
                idRambuBaru > 0 && punya3Pengecoh && softDel && hardDel,
                "ID=" + idRambuBaru + ", pengecoh=3, softDelete=" + softDel + ", hapus=" + hardDel);

        // 6. Tingkat Kesulitan
        List<TingkatKesulitan> tkts = tDao.semua();
        Map<Integer, Integer> aktifPerTkt = rDao.hitungAktifPerTingkat();
        cek("UJI-09 Kesiapan Bank Soal (45 Rambu Aktif)",
                tkts.size() == 3 && aktifPerTkt.get(1) >= 10 && aktifPerTkt.get(2) >= 15 && aktifPerTkt.get(3) >= 20,
                "Mudah=" + aktifPerTkt.get(1) + ", Sedang=" + aktifPerTkt.get(2) + ", Sulit=" + aktifPerTkt.get(3));

        // 7. Transaksi Sesi Permainan: COMMIT
        int jumlahSesiAwal = sDao.ringkasanDashboard().totalSesi;
        SesiPermainan sesiCommit = new SesiPermainan();
        sesiCommit.setIdPemain(1);
        sesiCommit.setIdTingkat(1);
        sesiCommit.setWaktuMulai(LocalDateTime.now().minusMinutes(2));
        sesiCommit.setWaktuSelesai(LocalDateTime.now());
        sesiCommit.setSkor(270);
        sesiCommit.setJumlahBenar(3);
        sesiCommit.setJumlahSalah(0);
        sesiCommit.setNyawaTersisa(3);
        sesiCommit.setStatus("Selesai");
        List<JawabanSesi> jawCommit = Arrays.asList(
            new JawabanSesi(1, 1, null, "Benar", 4.2),
            new JawabanSesi(2, 2, null, "Benar", 5.5),
            new JawabanSesi(3, 3, null, "Benar", 3.9)
        );
        int idSesiBaru = sDao.simpan(sesiCommit, jawCommit);
        int jumlahSesiSetelahCommit = sDao.ringkasanDashboard().totalSesi;
        int jumlahDetail = sDao.detailJawaban(idSesiBaru).size();
        cek("UJI-10 Transaksi Sesi Permainan (COMMIT)",
                idSesiBaru > 0 && jumlahSesiSetelahCommit == jumlahSesiAwal + 1 && jumlahDetail == 3,
                "id_sesi=" + idSesiBaru + ", total_sesi " + jumlahSesiAwal + " -> " + jumlahSesiSetelahCommit + ", detail=" + jumlahDetail);

        // 8. Transaksi Sesi Permainan: ROLLBACK (id_rambu=99999 melanggar FK 1452)
        SesiPermainan sesiRollback = new SesiPermainan();
        sesiRollback.setIdPemain(1);
        sesiRollback.setIdTingkat(1);
        sesiRollback.setWaktuMulai(LocalDateTime.now().minusMinutes(1));
        sesiRollback.setWaktuSelesai(LocalDateTime.now());
        sesiRollback.setSkor(100);
        sesiRollback.setJumlahBenar(1);
        sesiRollback.setJumlahSalah(1);
        sesiRollback.setNyawaTersisa(2);
        sesiRollback.setStatus("Selesai");
        List<JawabanSesi> jawRollback = Arrays.asList(
            new JawabanSesi(1, 1, null, "Benar", 5.0),
            new JawabanSesi(2, 99999, null, "Benar", 6.0) // Sengaja invalid untuk menguji rollback
        );
        boolean rollbackTerjadi = false;
        int kodeGalat = 0;
        try {
            sDao.simpan(sesiRollback, jawRollback);
        } catch (SQLException ex) {
            rollbackTerjadi = true;
            kodeGalat = ex.getErrorCode();
        }
        int jumlahSesiSetelahRollback = sDao.ringkasanDashboard().totalSesi;
        cek("UJI-11 Transaksi Sesi Permainan (ROLLBACK saat galat FK 1452)",
                rollbackTerjadi && jumlahSesiSetelahRollback == jumlahSesiSetelahCommit,
                "Galat=" + kodeGalat + ", total_sesi tetap " + jumlahSesiSetelahRollback + " (tidak ada data setengah jadi)");

        // 9. Ekspor 3 Laporan PDF Nyata (termasuk grafik batang)
        File dirPdf = new File("reports/output_pdf");
        dirPdf.mkdirs();

        // Laporan 1: Data Rambu
        List<Rambu> semuaRambu = rDao.semua();
        List<String[]> rows1 = new java.util.ArrayList<>();
        int n = 1;
        for (Rambu r : semuaRambu) {
            rows1.add(new String[] { String.valueOf(n++), r.getNamaRambu(), r.getNamaKategori(), r.getNamaTingkat(), r.getArtiRambu() });
        }
        File pdf1 = new File(dirPdf, "Laporan_1_Data_Rambu.pdf");
        LaporanUtil.eksporPdf(pdf1, "LAPORAN DATA RAMBU LALU LINTAS PER KATEGORI",
                "Kategori: Semua | Tingkat: Semua",
                new String[] { "No", "Nama Rambu", "Kategori", "Tingkat", "Arti Rambu" }, rows1, null);

        // Laporan 2: Riwayat Permainan
        List<SesiPermainan> semuaSesi = sDao.semuaRiwayat(null, null, null, null);
        List<String[]> rows2 = new java.util.ArrayList<>();
        for (SesiPermainan s : semuaSesi) {
            rows2.add(new String[] {
                String.valueOf(s.getIdSesi()), s.getNamaPemain(), s.getNamaTingkat(),
                s.getWaktuMulai().toString().replace('T', ' '), String.valueOf(s.getSkor()),
                s.getJumlahBenar() + "/" + s.getJumlahSalah(), s.getStatus()
            });
        }
        File pdf2 = new File(dirPdf, "Laporan_2_Riwayat_Permainan.pdf");
        LaporanUtil.eksporPdf(pdf2, "LAPORAN RIWAYAT PERMAINAN PEMAIN",
                "Periode: Semua | Tingkat: Semua | Pemain: Semua Pemain",
                new String[] { "ID", "Nama Pemain", "Tingkat", "Waktu Mulai", "Skor", "Benar/Salah", "Status" }, rows2, null);

        // Laporan 3: Rekapitulasi Jawaban Bergrafik
        List<SesiDao.RekapJawaban> rekap = sDao.rekapJawaban(null, null, null);
        List<String[]> rows3 = new java.util.ArrayList<>();
        Map<String, int[]> grafik = new LinkedHashMap<>();
        int k = 1;
        for (SesiDao.RekapJawaban rk : rekap) {
            int totSalah = rk.jumlahSalah + rk.jumlahWaktuHabis;
            rows3.add(new String[] {
                String.valueOf(k++), rk.namaRambu, rk.namaKategori,
                String.valueOf(rk.jumlahBenar), String.valueOf(totSalah),
                String.format("%.1f%%", rk.getPersenBenar())
            });
            int[] agg = grafik.computeIfAbsent(rk.namaKategori, key -> new int[2]);
            agg[0] += rk.jumlahBenar;
            agg[1] += totSalah;
        }
        File pdf3 = new File(dirPdf, "Laporan_3_Rekap_Jawaban_Bergrafik.pdf");
        LaporanUtil.eksporPdf(pdf3, "LAPORAN REKAPITULASI JAWABAN BENAR & SALAH (BERGRAFIK)",
                "Periode: Semua | Tingkat: Semua",
                new String[] { "No", "Nama Rambu", "Kategori", "Benar", "Salah/Habis", "Akurasi" }, rows3, grafik);

        cek("UJI-12 Ekspor 3 Laporan PDF (Data Rambu, Riwayat, Rekap Bergrafik)",
                pdf1.exists() && pdf1.length() > 500 && pdf2.exists() && pdf2.length() > 500 && pdf3.exists() && pdf3.length() > 500,
                "PDF1=" + pdf1.length() + "B, PDF2=" + pdf2.length() + "B, PDF3=" + pdf3.length() + "B");

        System.out.println("\n=== RINGKASAN UJI: " + lulus + " LULUS, " + gagal + " GAGAL ===");
        if (gagal > 0) {
            System.exit(1);
        }
    }
}
