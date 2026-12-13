package project_pemrograman_desktop.view;

import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.model.SesiPermainan;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;

/**
 * Form Hasil Permainan (KF-15).
 */
public class FrmHasil extends javax.swing.JFrame {

    private final SesiPermainan sesi;
    private final TingkatKesulitan tingkat;

    public FrmHasil() {
        this(null, Sesi.getTingkatDipilih());
    }

    static {
        TampilanUtil.initTema();
    }

    public FrmHasil(SesiPermainan sesi, TingkatKesulitan tingkat) {
        this.sesi = sesi;
        this.tingkat = tingkat;
        initComponents();
        TampilanUtil.aturFullscreen(this, 800, 600);
        aturTampilan();
        tampilkanHasil();
        pasangEvent();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasKartuElevasi(pnlCardHasil, Color.WHITE, TampilanUtil.KUNING_CERAH, 26, 20, 26);
        TampilanUtil.hiasLabelIkon(lblStatusJudul, FontAwesomeSolid.TROPHY, 28, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblTtlSkor, FontAwesomeSolid.STAR, 16, TampilanUtil.KUNING);
        TampilanUtil.hiasLabelIkon(lblTtlBenar, FontAwesomeSolid.CHECK_CIRCLE, 16, TampilanUtil.HIJAU);
        TampilanUtil.hiasLabelIkon(lblTtlSalah, FontAwesomeSolid.TIMES_CIRCLE, 16, TampilanUtil.MERAH);
        TampilanUtil.hiasLabelIkon(lblTtlNyawa, FontAwesomeSolid.HEART, 16, TampilanUtil.MERAH);
        TampilanUtil.hiasLabelIkon(lblTtlTingkat, FontAwesomeSolid.SLIDERS_H, 16, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasLabelIkon(lblTtlStatus, FontAwesomeSolid.SHIELD_ALT, 16, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblEvaluasiKetercapaian, FontAwesomeSolid.AWARD, 18, TampilanUtil.KUNING);

        TampilanUtil.hiasTombolPrimer(btnMainLagi, FontAwesomeSolid.PLAY);
        TampilanUtil.hiasTombolSekunder(btnRiwayat, FontAwesomeSolid.HISTORY);
        TampilanUtil.hiasTombolNetral(btnMenuUtama, FontAwesomeSolid.HOME);
    }

    private void tampilkanHasil() {
        if (sesi == null) return;
        lblValTingkat.setText(sesi.getNamaTingkat());
        lblValSkor.setText(String.valueOf(sesi.getSkor()));
        lblValBenar.setText(sesi.getJumlahBenar() + " Soal");
        lblValSalah.setText(sesi.getJumlahSalah() + " Soal");
        lblValNyawa.setText(sesi.getNyawaTersisa() + " Tersisa");
        lblValStatus.setText(sesi.getStatus());

        int total = sesi.getJumlahBenar() + sesi.getJumlahSalah();
        double persen = total > 0 ? (100.0 * sesi.getJumlahBenar() / total) : 0.0;

        if ("Selesai".equalsIgnoreCase(sesi.getStatus()) && persen >= 80) {
            lblStatusJudul.setText("Luar Biasa, Hebat Sekali!");
            lblStatusSub.setText("Kamu sangat memahami arti rambu-rambu lalu lintas!");
            lblEvaluasiKetercapaian.setText(String.format("Akurasi jawaban: %.0f%% - Pertahankan keselamatan di jalan!", persen));
            lblValStatus.setForeground(new Color(22, 163, 74));
        } else if ("Selesai".equalsIgnoreCase(sesi.getStatus())) {
            lblStatusJudul.setText("Bagus Sekali! Terus Berlatih!");
            lblStatusSub.setText("Sesi permainan berhasil diselesaikan dan tersimpan ke riwayat.");
            lblEvaluasiKetercapaian.setText(String.format("Akurasi jawaban: %.0f%% - Coba lagi untuk skor lebih tinggi!", persen));
            lblValStatus.setForeground(new Color(37, 99, 235));
        } else {
            lblStatusJudul.setText("Tetap Semangat, Ayo Coba Lagi!");
            lblStatusSub.setText("Status sesi: " + sesi.getStatus() + ". Kamu bisa belajar dari penjelasan rambu!");
            lblEvaluasiKetercapaian.setText(String.format("Akurasi jawaban: %.0f%% - Jangan menyerah ya!", persen));
            lblValStatus.setForeground(new Color(220, 38, 38));
        }
    }

    private void pasangEvent() {
        btnMainLagi.addActionListener(e -> {
            if (tingkat != null) {
                new FrmPermainan(tingkat).setVisible(true);
            } else {
                new FrmUtamaPemain().setVisible(true);
            }
            dispose();
        });
        btnRiwayat.addActionListener(e -> new FrmRiwayat().setVisible(true));
        btnMenuUtama.addActionListener(e -> {
            new FrmUtamaPemain().setVisible(true);
            dispose();
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblStatusJudul = new javax.swing.JLabel();
        lblStatusSub = new javax.swing.JLabel();
        pnlCardHasil = new javax.swing.JPanel();
        lblTtlSkor = new javax.swing.JLabel();
        lblValSkor = new javax.swing.JLabel();
        lblTtlBenar = new javax.swing.JLabel();
        lblValBenar = new javax.swing.JLabel();
        lblTtlSalah = new javax.swing.JLabel();
        lblValSalah = new javax.swing.JLabel();
        lblTtlNyawa = new javax.swing.JLabel();
        lblValNyawa = new javax.swing.JLabel();
        lblTtlTingkat = new javax.swing.JLabel();
        lblValTingkat = new javax.swing.JLabel();
        lblTtlStatus = new javax.swing.JLabel();
        lblValStatus = new javax.swing.JLabel();
        lblEvaluasiKetercapaian = new javax.swing.JLabel();
        btnMainLagi = new javax.swing.JButton();
        btnRiwayat = new javax.swing.JButton();
        btnMenuUtama = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Hasil Permainan");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblStatusJudul.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblStatusJudul.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusJudul.setText("Permainan Selesai!");

        lblStatusSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatusSub.setForeground(new java.awt.Color(251, 191, 36));
        lblStatusSub.setText("Berikut adalah ringkasan skor dan pencapaian belajarmu");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatusSub)
                    .addComponent(lblStatusJudul))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblStatusJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatusSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pnlCardHasil.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardHasil.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblTtlSkor.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlSkor.setText("Skor Akhir :");

        lblValSkor.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblValSkor.setForeground(new java.awt.Color(37, 99, 235));
        lblValSkor.setText("850 Poin");

        lblTtlBenar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlBenar.setText("Jawaban Benar :");

        lblValBenar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblValBenar.setForeground(new java.awt.Color(16, 185, 129));
        lblValBenar.setText("9 Soal");

        lblTtlSalah.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlSalah.setText("Jawaban Salah :");

        lblValSalah.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblValSalah.setForeground(new java.awt.Color(220, 38, 38));
        lblValSalah.setText("1 Soal (termasuk waktu habis)");

        lblTtlNyawa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlNyawa.setText("Nyawa Tersisa :");

        lblValNyawa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblValNyawa.setText("2 Nyawa");

        lblTtlTingkat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlTingkat.setText("Tingkat Kesulitan :");

        lblValTingkat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblValTingkat.setText("Mudah");

        lblTtlStatus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlStatus.setText("Status Permainan :");

        lblValStatus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblValStatus.setText("Selesai");

        lblEvaluasiKetercapaian.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEvaluasiKetercapaian.setForeground(new java.awt.Color(27, 59, 111));
        lblEvaluasiKetercapaian.setText("Pencapaian: 90.0% Benar - KOMPETENSI TERCAPAI (>= 80%)");

        javax.swing.GroupLayout pnlCardHasilLayout = new javax.swing.GroupLayout(pnlCardHasil);
        pnlCardHasil.setLayout(pnlCardHasilLayout);
        pnlCardHasilLayout.setHorizontalGroup(
            pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardHasilLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEvaluasiKetercapaian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlCardHasilLayout.createSequentialGroup()
                        .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTtlSkor, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTtlBenar, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTtlSalah, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTtlNyawa, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTtlTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTtlStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblValSkor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblValBenar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblValSalah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblValNyawa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblValTingkat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblValStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(30, 30, 30))
        );
        pnlCardHasilLayout.setVerticalGroup(
            pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardHasilLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlSkor)
                    .addComponent(lblValSkor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlBenar)
                    .addComponent(lblValBenar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlSalah)
                    .addComponent(lblValSalah))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlNyawa)
                    .addComponent(lblValNyawa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlTingkat)
                    .addComponent(lblValTingkat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCardHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTtlStatus)
                    .addComponent(lblValStatus))
                .addGap(18, 18, 18)
                .addComponent(lblEvaluasiKetercapaian)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        btnMainLagi.setBackground(new java.awt.Color(37, 99, 235));
        btnMainLagi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMainLagi.setForeground(new java.awt.Color(255, 255, 255));
        btnMainLagi.setText("Main Lagi");
        btnMainLagi.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnRiwayat.setBackground(new java.awt.Color(245, 158, 11));
        btnRiwayat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRiwayat.setForeground(new java.awt.Color(255, 255, 255));
        btnRiwayat.setText("Riwayat Permainan");
        btnRiwayat.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnMenuUtama.setBackground(new java.awt.Color(241, 245, 248));
        btnMenuUtama.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMenuUtama.setForeground(new java.awt.Color(71, 85, 100));
        btnMenuUtama.setText("Menu Utama");
        btnMenuUtama.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlCardHasil, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnMainLagi, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnMenuUtama, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE)
                .addComponent(pnlCardHasil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMainLagi, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMenuUtama, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(40, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMainLagi;
    private javax.swing.JButton btnMenuUtama;
    private javax.swing.JButton btnRiwayat;
    private javax.swing.JLabel lblEvaluasiKetercapaian;
    private javax.swing.JLabel lblStatusJudul;
    private javax.swing.JLabel lblStatusSub;
    private javax.swing.JLabel lblTtlBenar;
    private javax.swing.JLabel lblTtlNyawa;
    private javax.swing.JLabel lblTtlSalah;
    private javax.swing.JLabel lblTtlSkor;
    private javax.swing.JLabel lblTtlStatus;
    private javax.swing.JLabel lblTtlTingkat;
    private javax.swing.JLabel lblValBenar;
    private javax.swing.JLabel lblValNyawa;
    private javax.swing.JLabel lblValSalah;
    private javax.swing.JLabel lblValSkor;
    private javax.swing.JLabel lblValStatus;
    private javax.swing.JLabel lblValTingkat;
    private javax.swing.JPanel pnlCardHasil;
    private javax.swing.JPanel pnlHeader;
    // End of variables declaration//GEN-END:variables
}
