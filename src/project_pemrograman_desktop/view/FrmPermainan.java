package project_pemrograman_desktop.view;

import java.awt.Color;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.model.JawabanSesi;
import project_pemrograman_desktop.model.PengecohRambu;
import project_pemrograman_desktop.model.Rambu;
import project_pemrograman_desktop.model.SesiPermainan;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.GambarUtil;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;

/**
 * Layar Permainan Edukasi Rambu-Rambu Lalu Lintas (KF-10, KF-11, KF-12, KF-13, KF-14).
 * Menyimpan sesi_permainan dan seluruh jawaban_sesi secara atomik (commit/rollback) melalui SesiDao.
 */
public class FrmPermainan extends javax.swing.JFrame {

    private static class OpsiJawaban {
        final String teks;
        final boolean benar;
        final Integer idPengecoh;

        OpsiJawaban(String teks, boolean benar, Integer idPengecoh) {
            this.teks = teks;
            this.benar = benar;
            this.idPengecoh = idPengecoh;
        }
    }

    private final RambuDao rambuDao = new RambuDao();
    private final SesiDao sesiDao = new SesiDao();
    private final TingkatKesulitan tingkat;

    private final List<Rambu> daftarSoal = new ArrayList<>();
    private final List<JawabanSesi> daftarJawaban = new ArrayList<>();
    private final List<OpsiJawaban> opsiSaatIni = new ArrayList<>();

    private int indeksSoal = 0;
    private int skorTotal = 0;
    private int jumlahBenar = 0;
    private int jumlahSalah = 0;
    private int sisaNyawa;
    private int sisaDetik;
    private long waktuMulaiSoalMs;
    private LocalDateTime waktuMulaiSesi;
    private boolean sudahMenjawab = false;
    private Timer timerHitungMundur;

    public FrmPermainan() {
        this(Sesi.getTingkatDipilih() != null ? Sesi.getTingkatDipilih()
                : new TingkatKesulitan(1, "Mudah", 10, 60, 3, 100));
    }

    static {
        TampilanUtil.initTema();
    }

    public FrmPermainan(TingkatKesulitan tingkat) {
        this.tingkat = tingkat;
        this.sisaNyawa = tingkat.getJumlahNyawa();
        initComponents();
        TampilanUtil.aturFullscreen(this, 1000, 680);
        aturTampilan();
        pasangEvent();
        siapkanSesi();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlStatusAtas);
        TampilanUtil.hiasLabelIkon(lblStatusPemain, FontAwesomeSolid.USER_CIRCLE, 16, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblStatusTingkat, FontAwesomeSolid.SLIDERS_H, 16, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblStatusSoal, FontAwesomeSolid.LIST_ALT, 16, Color.WHITE);
        TampilanUtil.hiasLabelIkon(lblStatusSkor, FontAwesomeSolid.STAR, 16, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblSisaWaktu, FontAwesomeSolid.CLOCK, 16, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasLabelIkon(lblPertanyaan, FontAwesomeSolid.QUESTION_CIRCLE, 20, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasTombolBahaya(btnHentikan, FontAwesomeSolid.STOP_CIRCLE);
        TampilanUtil.hiasTombolPrimer(btnLanjut, FontAwesomeSolid.ARROW_RIGHT);
        TampilanUtil.hiasKartuElevasi(pnlBoxGambar, Color.WHITE, TampilanUtil.KUNING_CERAH, 24, 8, 12);
        TampilanUtil.hiasKartuElevasi(pnlFeedback, Color.WHITE, TampilanUtil.BIRU_CERAH, 18, 12, 16);
        prgWaktu.putClientProperty("FlatLaf.style", "arc: 999");
    }

    private void pasangEvent() {
        btnPilihanA.addActionListener(e -> pilihJawaban(0));
        btnPilihanB.addActionListener(e -> pilihJawaban(1));
        btnPilihanC.addActionListener(e -> pilihJawaban(2));
        btnPilihanD.addActionListener(e -> pilihJawaban(3));
        btnLanjut.addActionListener(e -> {
            indeksSoal++;
            tampilkanSoal();
        });
        btnHentikan.addActionListener(e -> {
            int j = JOptionPane.showConfirmDialog(this,
                    "Hentikan permainan sekarang? Progres yang sudah dijawab tetap akan disimpan.",
                    "Konfirmasi Hentikan", JOptionPane.YES_NO_OPTION);
            if (j == JOptionPane.YES_OPTION) {
                selesaikanSesi("Dihentikan");
            }
        });
    }

    private void siapkanSesi() {
        waktuMulaiSesi = LocalDateTime.now();
        lblSkorMaksKet.setText("Maks: " + tingkat.getSkorPerSoal() + " poin/soal (berbasis waktu)");
        try {
            List<Rambu> semua = rambuDao.aktifByTingkat(tingkat.getIdTingkat());
            Collections.shuffle(semua);
            int target = Math.min(tingkat.getJumlahSoal(), semua.size());
            daftarSoal.clear();
            for (int i = 0; i < target; i++) {
                daftarSoal.add(semua.get(i));
            }
            if (daftarSoal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Belum ada soal rambu aktif untuk tingkat ini.", "Info", JOptionPane.WARNING_MESSAGE);
                new FrmUtamaPemain().setVisible(true);
                dispose();
                return;
            }
            timerHitungMundur = new Timer(1000, e -> tickWaktu());
            tampilkanSoal();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Soal", JOptionPane.ERROR_MESSAGE);
            new FrmUtamaPemain().setVisible(true);
            dispose();
        }
    }

    private void perbaruiStatusBar() {
        String nama = Sesi.getPengguna() != null ? Sesi.getPengguna().getNamaLengkap() : "Pemain";
        lblStatusPemain.setText("Pemain: " + nama);
        lblStatusTingkat.setText("Tingkat: " + tingkat.getNamaTingkat());
        lblStatusSoal.setText("Soal: " + (indeksSoal + 1) + " / " + daftarSoal.size());
        lblStatusSkor.setText("Skor: " + skorTotal);

        lblStatusNyawa.setText("Nyawa (" + sisaNyawa + "): ");
        lblStatusNyawa.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblStatusNyawa.setIcon(TampilanUtil.ikonNyawa(sisaNyawa, tingkat.getJumlahNyawa()));
    }

    private void tampilkanSoal() {
        if (indeksSoal >= daftarSoal.size() || sisaNyawa <= 0) {
            selesaikanSesi(sisaNyawa <= 0 ? "Kalah" : "Selesai");
            return;
        }

        Rambu r = daftarSoal.get(indeksSoal);
        sudahMenjawab = false;
        perbaruiStatusBar();

        ImageIcon ikon = GambarUtil.muatIkon(r.getBerkasGambar(), 140, 140);
        if (ikon != null) {
            lblGambarRambu.setIcon(ikon);
            lblGambarRambu.setText("");
        } else {
            lblGambarRambu.setIcon(null);
            lblGambarRambu.setText("[Gambar: " + r.getNamaRambu() + "]");
        }

        // Susun 4 pilihan jawaban acak (1 benar + 3 pengecoh)
        opsiSaatIni.clear();
        opsiSaatIni.add(new OpsiJawaban(r.getArtiRambu(), true, null));
        List<PengecohRambu> peng = new ArrayList<>(r.getDaftarPengecoh());
        Collections.shuffle(peng);
        for (int i = 0; i < Math.min(3, peng.size()); i++) {
            PengecohRambu p = peng.get(i);
            opsiSaatIni.add(new OpsiJawaban(p.getTeksPengecoh(), false, p.getIdPengecoh()));
        }
        while (opsiSaatIni.size() < 4) {
            opsiSaatIni.add(new OpsiJawaban("Pilihan pengecoh tambahan", false, null));
        }
        Collections.shuffle(opsiSaatIni);

        JButton[] tombol = { btnPilihanA, btnPilihanB, btnPilihanC, btnPilihanD };
        for (int i = 0; i < 4; i++) {
            tombol[i].setText("<html><body style='width:320px'><b>" + opsiSaatIni.get(i).teks + "</b></body></html>");
            tombol[i].setEnabled(true);
            TampilanUtil.hiasTombolKuis(tombol[i], i);
        }

        TampilanUtil.hiasKartu(pnlFeedback, Color.WHITE, TampilanUtil.GARIS_HALUS, 16, 10, 14);
        lblFeedbackStatus.setIcon(TampilanUtil.ikon(FontAwesomeSolid.INFO_CIRCLE, 16, TampilanUtil.BIRU_CERAH));
        lblFeedbackStatus.setText("Pilih jawaban yang menurutmu paling tepat!");
        lblFeedbackStatus.setForeground(new Color(71, 85, 105));
        lblFeedbackPenjelasan.setText("Penjelasan rambu akan muncul setelah kamu menjawab.");
        btnLanjut.setEnabled(false);

        sisaDetik = tingkat.getBatasWaktu();
        prgWaktu.setMaximum(tingkat.getBatasWaktu());
        prgWaktu.setValue(sisaDetik);
        prgWaktu.setForeground(TampilanUtil.HIJAU);
        lblSisaWaktu.setText("Sisa Waktu: " + sisaDetik + " detik");
        waktuMulaiSoalMs = System.currentTimeMillis();
        timerHitungMundur.restart();
    }

    private void tickWaktu() {
        sisaDetik--;
        prgWaktu.setValue(Math.max(0, sisaDetik));
        lblSisaWaktu.setText("Sisa Waktu: " + Math.max(0, sisaDetik) + " detik");
        if (sisaDetik <= 10) {
            prgWaktu.setForeground(TampilanUtil.MERAH);
        } else if (sisaDetik <= 20) {
            prgWaktu.setForeground(TampilanUtil.KUNING);
        } else {
            prgWaktu.setForeground(TampilanUtil.HIJAU);
        }
        if (sisaDetik <= 0) {
            timerHitungMundur.stop();
            waktuHabis();
        }
    }

    private void pilihJawaban(int indeksTombol) {
        if (sudahMenjawab || indeksTombol >= opsiSaatIni.size()) return;
        sudahMenjawab = true;
        timerHitungMundur.stop();

        double respons = Math.round(((System.currentTimeMillis() - waktuMulaiSoalMs) / 1000.0) * 10.0) / 10.0;
        Rambu r = daftarSoal.get(indeksSoal);
        OpsiJawaban dipilih = opsiSaatIni.get(indeksTombol);
        JButton[] tombol = { btnPilihanA, btnPilihanB, btnPilihanC, btnPilihanD };

        for (int i = 0; i < 4; i++) {
            tombol[i].setEnabled(false);
            if (opsiSaatIni.get(i).benar) {
                TampilanUtil.hiasTombolKuisHasil(tombol[i], true);
            }
        }

        if (dipilih.benar) {
            int poin = Math.max(10, (int) Math.round(((double) Math.max(1, sisaDetik) / tingkat.getBatasWaktu()) * tingkat.getSkorPerSoal()));
            skorTotal += poin;
            jumlahBenar++;
            daftarJawaban.add(new JawabanSesi(indeksSoal + 1, r.getIdRambu(), null, "Benar", respons));

            TampilanUtil.hiasKartu(pnlFeedback, TampilanUtil.HIJAU_MUDA, TampilanUtil.HIJAU, 16, 10, 14);
            lblFeedbackStatus.setIcon(TampilanUtil.ikon(FontAwesomeSolid.CHECK_CIRCLE, 18, TampilanUtil.HIJAU));
            lblFeedbackStatus.setText("BENAR! Kamu mendapat +" + poin + " poin!");
            lblFeedbackStatus.setForeground(new Color(22, 101, 52));
        } else {
            jumlahSalah++;
            sisaNyawa = Math.max(0, sisaNyawa - 1);
            TampilanUtil.hiasTombolKuisHasil(tombol[indeksTombol], false);
            daftarJawaban.add(new JawabanSesi(indeksSoal + 1, r.getIdRambu(), dipilih.idPengecoh, "Salah", respons));

            TampilanUtil.hiasKartu(pnlFeedback, TampilanUtil.MERAH_MUDA, TampilanUtil.MERAH, 16, 10, 14);
            lblFeedbackStatus.setIcon(TampilanUtil.ikon(FontAwesomeSolid.TIMES_CIRCLE, 18, TampilanUtil.MERAH));
            lblFeedbackStatus.setText("KURANG TEPAT! Jawaban benar: " + r.getArtiRambu());
            lblFeedbackStatus.setForeground(new Color(185, 28, 28));
        }

        lblFeedbackPenjelasan.setText("<html><body style='width:680px'><b>Penjelasan:</b> " + r.getPenjelasan() + "</body></html>");
        perbaruiStatusBar();
        btnLanjut.setEnabled(true);
        btnLanjut.setText((sisaNyawa <= 0 || indeksSoal + 1 >= daftarSoal.size()) ? "Lihat Hasil" : "Soal Berikutnya");
    }

    private void waktuHabis() {
        if (sudahMenjawab) return;
        sudahMenjawab = true;
        Rambu r = daftarSoal.get(indeksSoal);
        jumlahSalah++;
        sisaNyawa = Math.max(0, sisaNyawa - 1);
        daftarJawaban.add(new JawabanSesi(indeksSoal + 1, r.getIdRambu(), null, "Waktu Habis", tingkat.getBatasWaktu()));

        JButton[] tombol = { btnPilihanA, btnPilihanB, btnPilihanC, btnPilihanD };
        for (int i = 0; i < 4; i++) {
            tombol[i].setEnabled(false);
            if (opsiSaatIni.get(i).benar) {
                TampilanUtil.hiasTombolKuisHasil(tombol[i], true);
            }
        }
        TampilanUtil.hiasKartu(pnlFeedback, TampilanUtil.KUNING_MUDA, TampilanUtil.KUNING, 16, 10, 14);
        lblFeedbackStatus.setIcon(TampilanUtil.ikon(FontAwesomeSolid.CLOCK, 18, TampilanUtil.KUNING));
        lblFeedbackStatus.setText("WAKTU HABIS! Jawaban benar: " + r.getArtiRambu());
        lblFeedbackStatus.setForeground(new Color(180, 83, 9));
        lblFeedbackPenjelasan.setText("<html><body style='width:680px'><b>Penjelasan:</b> " + r.getPenjelasan() + "</body></html>");
        perbaruiStatusBar();
        btnLanjut.setEnabled(true);
        btnLanjut.setText((sisaNyawa <= 0 || indeksSoal + 1 >= daftarSoal.size()) ? "Lihat Hasil" : "Soal Berikutnya");
    }

    private void selesaikanSesi(String status) {
        if (timerHitungMundur != null && timerHitungMundur.isRunning()) {
            timerHitungMundur.stop();
        }
        SesiPermainan sesi = new SesiPermainan();
        sesi.setIdPemain(Sesi.getPemain() != null ? Sesi.getPemain().getIdPemain() : 1);
        sesi.setNamaPemain(Sesi.getPengguna() != null ? Sesi.getPengguna().getNamaLengkap() : "Pemain");
        sesi.setIdTingkat(tingkat.getIdTingkat());
        sesi.setNamaTingkat(tingkat.getNamaTingkat());
        sesi.setWaktuMulai(waktuMulaiSesi);
        sesi.setWaktuSelesai(LocalDateTime.now());
        sesi.setSkor(skorTotal);
        sesi.setJumlahBenar(jumlahBenar);
        sesi.setJumlahSalah(jumlahSalah);
        sesi.setNyawaTersisa(sisaNyawa);
        sesi.setStatus(status);

        try {
            sesiDao.simpan(sesi, daftarJawaban);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan sesi permainan (transaksi dibatalkan / rollback):\n" + Koneksi.pesan(ex),
                    "Kesalahan Penyimpanan", JOptionPane.ERROR_MESSAGE);
        }

        new FrmHasil(sesi, tingkat).setVisible(true);
        dispose();
    }

    @Override
    public void dispose() {
        if (timerHitungMundur != null) {
            timerHitungMundur.stop();
        }
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlStatusAtas = new javax.swing.JPanel();
        lblStatusPemain = new javax.swing.JLabel();
        lblStatusTingkat = new javax.swing.JLabel();
        lblStatusSoal = new javax.swing.JLabel();
        lblStatusSkor = new javax.swing.JLabel();
        lblStatusNyawa = new javax.swing.JLabel();
        lblSisaWaktu = new javax.swing.JLabel();
        prgWaktu = new javax.swing.JProgressBar();
        lblSkorMaksKet = new javax.swing.JLabel();
        btnHentikan = new javax.swing.JButton();
        pnlBoxGambar = new javax.swing.JPanel();
        lblGambarRambu = new javax.swing.JLabel();
        lblPertanyaan = new javax.swing.JLabel();
        btnPilihanA = new javax.swing.JButton();
        btnPilihanB = new javax.swing.JButton();
        btnPilihanC = new javax.swing.JButton();
        btnPilihanD = new javax.swing.JButton();
        pnlFeedback = new javax.swing.JPanel();
        lblFeedbackStatus = new javax.swing.JLabel();
        lblFeedbackPenjelasan = new javax.swing.JLabel();
        btnLanjut = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Game Rambu Lalu Lintas - Bermain");
        
        pnlStatusAtas.setBackground(new java.awt.Color(27, 59, 111));

        lblStatusPemain.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusPemain.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusPemain.setText("Pemain: [Nama]");

        lblStatusTingkat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusTingkat.setForeground(new java.awt.Color(251, 191, 36));
        lblStatusTingkat.setText("Tingkat: Mudah");

        lblStatusSoal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusSoal.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusSoal.setText("Soal: 1 / 10");

        lblStatusSkor.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusSkor.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusSkor.setText("Skor: 0");

        lblStatusNyawa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusNyawa.setForeground(new java.awt.Color(255, 228, 230));
        lblStatusNyawa.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblStatusNyawa.setText("Nyawa: 3");

        javax.swing.GroupLayout pnlStatusAtasLayout = new javax.swing.GroupLayout(pnlStatusAtas);
        pnlStatusAtas.setLayout(pnlStatusAtasLayout);
        pnlStatusAtasLayout.setHorizontalGroup(
            pnlStatusAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusAtasLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblStatusPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblStatusTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblStatusSoal, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblStatusSkor, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStatusNyawa, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );
        pnlStatusAtasLayout.setVerticalGroup(
            pnlStatusAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusAtasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlStatusAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatusPemain)
                    .addComponent(lblStatusTingkat)
                    .addComponent(lblStatusSoal)
                    .addComponent(lblStatusSkor)
                    .addComponent(lblStatusNyawa))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblSisaWaktu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSisaWaktu.setText("Sisa waktu: 60 detik");

        prgWaktu.setForeground(new java.awt.Color(37, 99, 235));
        prgWaktu.setMaximum(60);
        prgWaktu.setValue(60);

        lblSkorMaksKet.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblSkorMaksKet.setForeground(new java.awt.Color(71, 85, 100));
        lblSkorMaksKet.setText("(skor maks 100 poin/soal)");

        btnHentikan.setBackground(new java.awt.Color(241, 245, 248));
        btnHentikan.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        btnHentikan.setForeground(new java.awt.Color(220, 38, 38));
        btnHentikan.setText("Hentikan");
        btnHentikan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        pnlBoxGambar.setBackground(new java.awt.Color(255, 255, 255));
        pnlBoxGambar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 2, true));
        pnlBoxGambar.setLayout(new java.awt.BorderLayout());

        lblGambarRambu.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblGambarRambu.setText("[GAMBAR RAMBU]");
        pnlBoxGambar.add(lblGambarRambu, java.awt.BorderLayout.CENTER);

        lblPertanyaan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPertanyaan.setForeground(new java.awt.Color(27, 59, 111));
        lblPertanyaan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPertanyaan.setText("Apa arti rambu lalu lintas pada gambar di atas?");

        btnPilihanA.setBackground(new java.awt.Color(255, 255, 255));
        btnPilihanA.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPilihanA.setText("A. [pilihan arti 1]");
        btnPilihanA.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilihanA.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnPilihanB.setBackground(new java.awt.Color(255, 255, 255));
        btnPilihanB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPilihanB.setText("B. [pilihan arti 2]");
        btnPilihanB.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilihanB.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnPilihanC.setBackground(new java.awt.Color(255, 255, 255));
        btnPilihanC.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPilihanC.setText("C. [pilihan arti 3]");
        btnPilihanC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilihanC.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnPilihanD.setBackground(new java.awt.Color(255, 255, 255));
        btnPilihanD.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPilihanD.setText("D. [pilihan arti 4]");
        btnPilihanD.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilihanD.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        pnlFeedback.setBackground(new java.awt.Color(241, 245, 248));
        pnlFeedback.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblFeedbackStatus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblFeedbackStatus.setText("Umpan balik: Silakan klik salah satu jawaban di atas");

        lblFeedbackPenjelasan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFeedbackPenjelasan.setForeground(new java.awt.Color(71, 85, 100));
        lblFeedbackPenjelasan.setText("Penjelasan: [penjelasan rambu akan tampil setelah Anda menjawab]");

        btnLanjut.setBackground(new java.awt.Color(37, 99, 235));
        btnLanjut.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLanjut.setForeground(new java.awt.Color(255, 255, 255));
        btnLanjut.setText("Lanjut");
        btnLanjut.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLanjut.setEnabled(false);

        javax.swing.GroupLayout pnlFeedbackLayout = new javax.swing.GroupLayout(pnlFeedback);
        pnlFeedback.setLayout(pnlFeedbackLayout);
        pnlFeedbackLayout.setHorizontalGroup(
            pnlFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFeedbackLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFeedbackStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblFeedbackPenjelasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(btnLanjut, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
        pnlFeedbackLayout.setVerticalGroup(
            pnlFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFeedbackLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnLanjut, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFeedbackLayout.createSequentialGroup()
                        .addComponent(lblFeedbackStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblFeedbackPenjelasan)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlStatusAtas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlFeedback, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSisaWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(prgWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblSkorMaksKet, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnHentikan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnPilihanC, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE)
                            .addComponent(btnPilihanA, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(20, 20, 20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnPilihanB, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE)
                            .addComponent(btnPilihanD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(lblPertanyaan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(330, Short.MAX_VALUE)
                        .addComponent(pnlBoxGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(330, Short.MAX_VALUE)))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlStatusAtas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblSisaWaktu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(prgWaktu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblSkorMaksKet)
                        .addComponent(btnHentikan, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(14, 14, 14)
                .addComponent(pnlBoxGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPertanyaan)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPilihanA, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPilihanB, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPilihanC, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPilihanD, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(pnlFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHentikan;
    private javax.swing.JButton btnLanjut;
    private javax.swing.JButton btnPilihanA;
    private javax.swing.JButton btnPilihanB;
    private javax.swing.JButton btnPilihanC;
    private javax.swing.JButton btnPilihanD;
    private javax.swing.JLabel lblFeedbackPenjelasan;
    private javax.swing.JLabel lblFeedbackStatus;
    private javax.swing.JLabel lblGambarRambu;
    private javax.swing.JLabel lblPertanyaan;
    private javax.swing.JLabel lblSisaWaktu;
    private javax.swing.JLabel lblSkorMaksKet;
    private javax.swing.JLabel lblStatusNyawa;
    private javax.swing.JLabel lblStatusPemain;
    private javax.swing.JLabel lblStatusSkor;
    private javax.swing.JLabel lblStatusSoal;
    private javax.swing.JLabel lblStatusTingkat;
    private javax.swing.JPanel pnlBoxGambar;
    private javax.swing.JPanel pnlFeedback;
    private javax.swing.JPanel pnlStatusAtas;
    private javax.swing.JProgressBar prgWaktu;
    // End of variables declaration//GEN-END:variables
}
