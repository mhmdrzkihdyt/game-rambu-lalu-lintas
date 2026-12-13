package project_pemrograman_desktop.view;

import java.awt.Image;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import project_pemrograman_desktop.dao.PenggunaDao;
import project_pemrograman_desktop.util.GambarUtil;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Login dan Pendaftaran Akun Mandiri Pemain (KF-01).
 * Autentikasi dilakukan melalui PenggunaDao (PreparedStatement + salted SHA-256).
 */
public class FrmLogin extends javax.swing.JFrame {

    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmLogin() {
        initComponents();
        setLocationRelativeTo(null);
        muatLogo();
        pasangEvent();
        getRootPane().setDefaultButton(btnMasuk);
    }

    private void muatLogo() {
        ImageIcon ikonHeader = GambarUtil.muatIkon("gambar_rambu/logo_aplikasi.png", 52, 52);
        if (ikonHeader != null) {
            lblHeaderLogo.setIcon(ikonHeader);
            lblHeaderLogo.setText("");
        }
        ImageIcon ikonCard = GambarUtil.muatIkon("gambar_rambu/logo_aplikasi.png", 76, 76);
        if (ikonCard != null) {
            lblLogoCard.setIcon(ikonCard);
            lblLogoCard.setText("");
        }
    }

    private void pasangEvent() {
        btnMasuk.addActionListener(e -> prosesLogin());
        btnDaftarAkun.addActionListener(e -> {
            DlgDaftarAkun dlg = new DlgDaftarAkun(this, true);
            dlg.setVisible(true);
        });
        btnKeluar.addActionListener(e -> {
            int j = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?",
                    "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
            if (j == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String sandi = new String(txtKataSandi.getPassword());

        if (Validasi.kosong(username) || Validasi.kosong(sandi)) {
            JOptionPane.showMessageDialog(this,
                    "Username dan kata sandi wajib diisi!",
                    "Validasi Login", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        try {
            PenggunaDao.HasilLogin hasil = penggunaDao.masuk(username, sandi);
            if (hasil == null) {
                JOptionPane.showMessageDialog(this,
                        "Username atau kata sandi salah, atau akun tidak aktif.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                txtKataSandi.setText("");
                txtKataSandi.requestFocus();
                return;
            }

            Sesi.mulai(hasil.pengguna, hasil.pemain);
            if (Sesi.isStafIT()) {
                new FrmDashboardStafIT().setVisible(true);
            } else {
                new FrmUtamaPemain().setVisible(true);
            }
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    Koneksi.pesan(ex),
                    "Koneksi Basis Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMain = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeaderLogo = new javax.swing.JLabel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblHeaderSubtitle = new javax.swing.JLabel();
        pnlCard = new javax.swing.JPanel();
        lblLogoCard = new javax.swing.JLabel();
        lblTitleMasuk = new javax.swing.JLabel();
        lblSubMasuk = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblKataSandi = new javax.swing.JLabel();
        txtKataSandi = new javax.swing.JPasswordField();
        btnMasuk = new javax.swing.JButton();
        btnDaftarAkun = new javax.swing.JButton();
        btnKeluar = new javax.swing.JButton();
        lblPetunjuk = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Game Edukasi Rambu Lalu Lintas - Masuk / Daftar");
        setResizable(false);

        pnlMain.setBackground(new java.awt.Color(241, 245, 249));

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblHeaderLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblHeaderTitle.setText("GAME EDUKASI RAMBU-RAMBU LALU LINTAS");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(251, 191, 36));
        lblHeaderSubtitle.setText("Media Edukasi Keselamatan Berlalu Lintas untuk Siswa Sekolah Dasar");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblHeaderLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblHeaderSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeaderTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHeaderSubtitle)))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblLogoCard.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblTitleMasuk.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitleMasuk.setForeground(new java.awt.Color(27, 59, 111));
        lblTitleMasuk.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitleMasuk.setText("Game Edukasi Rambu Lalu Lintas");

        lblSubMasuk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubMasuk.setForeground(new java.awt.Color(71, 85, 100));
        lblSubMasuk.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubMasuk.setText("Silakan masuk untuk melanjutkan");

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUsername.setForeground(new java.awt.Color(27, 27, 27));
        lblUsername.setText("Username");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsername.setToolTipText("Ketik username Anda");

        lblKataSandi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblKataSandi.setForeground(new java.awt.Color(27, 27, 27));
        lblKataSandi.setText("Kata Sandi");

        txtKataSandi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtKataSandi.setToolTipText("Ketik kata sandi Anda");

        btnMasuk.setBackground(new java.awt.Color(37, 99, 235));
        btnMasuk.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMasuk.setForeground(new java.awt.Color(255, 255, 255));
        btnMasuk.setText("Masuk");
        btnMasuk.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnDaftarAkun.setBackground(new java.awt.Color(245, 158, 11));
        btnDaftarAkun.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDaftarAkun.setForeground(new java.awt.Color(255, 255, 255));
        btnDaftarAkun.setText("Daftar Akun");
        btnDaftarAkun.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnKeluar.setBackground(new java.awt.Color(248, 245, 241));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKeluar.setForeground(new java.awt.Color(100, 85, 71));
        btnKeluar.setText("Keluar");
        btnKeluar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout pnlCardLayout = new javax.swing.GroupLayout(pnlCard);
        pnlCard.setLayout(pnlCardLayout);
        pnlCardLayout.setHorizontalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCardLayout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblTitleMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblSubMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlCardLayout.createSequentialGroup()
                                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblKataSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtUsername)
                                    .addComponent(txtKataSandi)))
                            .addGroup(pnlCardLayout.createSequentialGroup()
                                .addComponent(btnMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnDaftarAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(pnlCardLayout.createSequentialGroup()
                        .addGap(230, 230, 230)
                        .addComponent(lblLogoCard, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(45, Short.MAX_VALUE))
        );
        pnlCardLayout.setVerticalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblLogoCard, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblTitleMasuk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubMasuk)
                .addGap(30, 30, 30)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKataSandi)
                    .addComponent(txtKataSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDaftarAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        lblPetunjuk.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblPetunjuk.setForeground(new java.awt.Color(71, 85, 100));
        lblPetunjuk.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPetunjuk.setText("Pemain baru dapat menekan \"Daftar Akun\" (registrasi mandiri)");

        javax.swing.GroupLayout pnlMainLayout = new javax.swing.GroupLayout(pnlMain);
        pnlMain.setLayout(pnlMainLayout);
        pnlMainLayout.setHorizontalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMainLayout.createSequentialGroup()
                .addContainerGap(183, Short.MAX_VALUE)
                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(183, 183, 183))
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(250, 250, 250)
                .addComponent(lblPetunjuk, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlMainLayout.setVerticalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblPetunjuk)
                .addContainerGap(50, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(FrmLogin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new FrmLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDaftarAkun;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnMasuk;
    private javax.swing.JLabel lblHeaderLogo;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblKataSandi;
    private javax.swing.JLabel lblLogoCard;
    private javax.swing.JLabel lblPetunjuk;
    private javax.swing.JLabel lblSubMasuk;
    private javax.swing.JLabel lblTitleMasuk;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPasswordField txtKataSandi;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
