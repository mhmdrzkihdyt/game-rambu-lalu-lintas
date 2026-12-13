package project_pemrograman_desktop.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;

/**
 * Halaman Utama Pemain / Siswa SDN 1 Ciawigebang (KF-10).
 */
public class FrmUtamaPemain extends javax.swing.JFrame {

    private final TingkatDao tingkatDao = new TingkatDao();
    private final RambuDao rambuDao = new RambuDao();
    private final SesiDao sesiDao = new SesiDao();
    private List<TingkatKesulitan> daftarTingkat = new ArrayList<>();

    public FrmUtamaPemain() {
        initComponents();
        setLocationRelativeTo(null);
        muatDataPemainDanTingkat();
        pasangEvent();
    }

    private void muatDataPemainDanTingkat() {
        Pemain pm = Sesi.getPemain();
        String nama = Sesi.getPengguna() != null ? Sesi.getPengguna().getNamaLengkap() : "Siswa";
        String kelas = (pm != null && pm.getKelas() != null) ? pm.getKelas() : "6A";
        lblSapaan.setText("Halo, " + nama + "!");
        lblStatusPemain.setText("Pemain: " + nama + " | Kelas " + kelas);

        try {
            if (pm != null) {
                SesiDao.RingkasanPemain rp = sesiDao.ringkasanPemain(pm.getIdPemain());
                lblStatusPemain.setText(String.format("Pemain: %s (Kelas %s) | Sesi: %d | Skor Tertinggi: %d",
                        nama, kelas, rp.jumlahSesi, rp.skorTertinggi));
            }
            daftarTingkat = tingkatDao.semua();
            cmbTingkat.removeAllItems();
            for (TingkatKesulitan t : daftarTingkat) {
                cmbTingkat.addItem(t.getNamaTingkat());
            }
            if (!daftarTingkat.isEmpty()) {
                cmbTingkat.setSelectedIndex(0);
                perbaruiInfoTingkat();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Memuat Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void perbaruiInfoTingkat() {
        int idx = cmbTingkat.getSelectedIndex();
        if (idx >= 0 && idx < daftarTingkat.size()) {
            TingkatKesulitan t = daftarTingkat.get(idx);
            Sesi.setTingkatDipilih(t);
            lblInfoTingkat.setText(String.format(
                    "Jumlah Soal: %d | Waktu: %d dtk/soal | Nyawa: %d | Skor Maks: %d/soal",
                    t.getJumlahSoal(), t.getBatasWaktu(), t.getJumlahNyawa(), t.getSkorPerSoal()));
        }
    }

    private void pasangEvent() {
        cmbTingkat.addActionListener(e -> perbaruiInfoTingkat());
        btnMulaiBermain.addActionListener(e -> mulaiPermainan());
        btnRiwayatPermainan.addActionListener(e -> new FrmRiwayat().setVisible(true));
        btnKeluar.addActionListener(e -> {
            int j = JOptionPane.showConfirmDialog(this, "Keluar dari akun pemain?",
                    "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
            if (j == JOptionPane.YES_OPTION) {
                Sesi.keluar();
                new FrmLogin().setVisible(true);
                dispose();
            }
        });
    }

    private void mulaiPermainan() {
        int idx = cmbTingkat.getSelectedIndex();
        if (idx < 0 || idx >= daftarTingkat.size()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih tingkat kesulitan terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TingkatKesulitan t = daftarTingkat.get(idx);
        try {
            Map<Integer, Integer> hitung = rambuDao.hitungAktifPerTingkat();
            int tersedia = hitung.getOrDefault(t.getIdTingkat(), 0);
            if (tersedia < t.getJumlahSoal()) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah rambu aktif untuk tingkat " + t.getNamaTingkat()
                        + " baru tersedia " + tersedia + " dari " + t.getJumlahSoal()
                        + " soal yang dibutuhkan. Hubungi Staf IT.",
                        "Bank Soal Belum Mencukupi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Sesi.setTingkatDipilih(t);
            new FrmPermainan(t).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Memulai Permainan", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblHeaderSub = new javax.swing.JLabel();
        lblSapaan = new javax.swing.JLabel();
        btnMulaiBermain = new javax.swing.JButton();
        btnRiwayatPermainan = new javax.swing.JButton();
        lblPilihTingkat = new javax.swing.JLabel();
        cmbTingkat = new javax.swing.JComboBox<>();
        lblInfoTingkat = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        pnlStatus = new javax.swing.JPanel();
        lblStatusPemain = new javax.swing.JLabel();
        lblStatusSekolah = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Game Rambu Lalu Lintas - Menu Pemain");
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblHeaderTitle.setText("GAME EDUKASI RAMBU LALU LINTAS");

        lblHeaderSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblHeaderSub.setForeground(new java.awt.Color(251, 191, 36));
        lblHeaderSub.setText("Kenali rambu, patuhi aturan, dan selamat di jalan!");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderSub)
                    .addComponent(lblHeaderTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblHeaderTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblHeaderSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblSapaan.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblSapaan.setForeground(new java.awt.Color(27, 59, 111));
        lblSapaan.setText("Halo, [Nama Pemain]! Siap bermain? 🚦");

        btnMulaiBermain.setBackground(new java.awt.Color(37, 99, 235));
        btnMulaiBermain.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnMulaiBermain.setForeground(new java.awt.Color(255, 255, 255));
        btnMulaiBermain.setText("MULAI BERMAIN");
        btnMulaiBermain.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnRiwayatPermainan.setBackground(new java.awt.Color(255, 255, 255));
        btnRiwayatPermainan.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnRiwayatPermainan.setForeground(new java.awt.Color(27, 59, 111));
        btnRiwayatPermainan.setText("RIWAYAT PERMAINAN");
        btnRiwayatPermainan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(27, 59, 111), 2, true));
        btnRiwayatPermainan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        lblPilihTingkat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblPilihTingkat.setText("Pilih Tingkat Kesulitan:");

        cmbTingkat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mudah", "Sedang", "Sulit" }));

        lblInfoTingkat.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblInfoTingkat.setForeground(new java.awt.Color(71, 85, 100));
        lblInfoTingkat.setText("60 detik/soal, 3 nyawa, skor maks 100/soal");

        btnKeluar.setBackground(new java.awt.Color(241, 245, 248));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKeluar.setForeground(new java.awt.Color(71, 85, 100));
        btnKeluar.setText("Keluar");
        btnKeluar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        pnlStatus.setBackground(new java.awt.Color(241, 245, 248));
        pnlStatus.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(203, 232, 226)));

        lblStatusPemain.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusPemain.setText("Pengguna: rizki | Peran: Pemain (Muhamad Rizki Hidayat)");

        lblStatusSekolah.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusSekolah.setForeground(new java.awt.Color(71, 85, 100));
        lblStatusSekolah.setText("SDN 1 Ciawigebang - Kelas 6");

        javax.swing.GroupLayout pnlStatusLayout = new javax.swing.GroupLayout(pnlStatus);
        pnlStatus.setLayout(pnlStatusLayout);
        pnlStatusLayout.setHorizontalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblStatusPemain)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStatusSekolah)
                .addGap(20, 20, 20))
        );
        pnlStatusLayout.setVerticalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatusPemain)
                    .addComponent(lblStatusSekolah))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblSapaan)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnMulaiBermain, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(btnRiwayatPermainan, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPilihTingkat)
                        .addGap(18, 18, 18)
                        .addComponent(cmbTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblInfoTingkat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(lblSapaan)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMulaiBermain, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRiwayatPermainan, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPilihTingkat)
                    .addComponent(cmbTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblInfoTingkat)
                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(pnlStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnMulaiBermain;
    private javax.swing.JButton btnRiwayatPermainan;
    private javax.swing.JComboBox<String> cmbTingkat;
    private javax.swing.JLabel lblHeaderSub;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblInfoTingkat;
    private javax.swing.JLabel lblPilihTingkat;
    private javax.swing.JLabel lblSapaan;
    private javax.swing.JLabel lblStatusPemain;
    private javax.swing.JLabel lblStatusSekolah;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlStatus;
    // End of variables declaration//GEN-END:variables
}
