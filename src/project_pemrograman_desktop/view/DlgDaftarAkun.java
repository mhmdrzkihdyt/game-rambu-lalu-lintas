package project_pemrograman_desktop.view;

import java.awt.Color;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.dao.PenggunaDao;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Dialog pendaftaran akun mandiri untuk Pemain baru (KF-01, KF-07).
 */
public class DlgDaftarAkun extends javax.swing.JFrame {

    private final PenggunaDao penggunaDao = new PenggunaDao();

    static {
        TampilanUtil.initTema();
    }

    public DlgDaftarAkun() {
        this(null, false);
    }

    public DlgDaftarAkun(java.awt.Frame parent, boolean modal) {
        initComponents();
        TampilanUtil.aturFullscreen(this, 680, 560);
        aturTampilan();
        pasangEvent();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblDialogTitle, FontAwesomeSolid.USER_PLUS, 22, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblNamaLengkap, FontAwesomeSolid.USER_CIRCLE, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblRegUsername, FontAwesomeSolid.USER, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblRegSandi, FontAwesomeSolid.LOCK, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblRegKonfirmasi, FontAwesomeSolid.KEY, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblRegNis, FontAwesomeSolid.ID_CARD, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblRegKelas, FontAwesomeSolid.LAYER_GROUP, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasInputIkon(txtRegNama, FontAwesomeSolid.USER_CIRCLE, "Nama lengkap pemain");
        TampilanUtil.hiasInputIkon(txtRegUsername, FontAwesomeSolid.USER, "Minimal 3 karakter (tanpa spasi)");
        TampilanUtil.hiasPassword(txtRegSandi, "Minimal 6 karakter");
        TampilanUtil.hiasPassword(txtRegKonfirmasi, "Ketik ulang kata sandi");
        TampilanUtil.hiasInputIkon(txtRegNis, FontAwesomeSolid.ID_CARD, "Nomor identitas (opsional)");
        TampilanUtil.hiasInputIkon(txtRegKelas, FontAwesomeSolid.LAYER_GROUP, "Contoh: Umum");
        TampilanUtil.hiasTombolPrimer(btnSimpanDaftar, FontAwesomeSolid.SAVE);
        TampilanUtil.hiasTombolNetral(btnBatalDaftar, FontAwesomeSolid.TIMES);
    }

    private void pasangEvent() {
        btnSimpanDaftar.addActionListener(e -> prosesDaftar());
        btnBatalDaftar.addActionListener(e -> dispose());
    }

    private void prosesDaftar() {
        String nama = txtRegNama.getText().trim();
        String username = txtRegUsername.getText().trim();
        String nis = txtRegNis.getText().trim();
        String kelas = txtRegKelas.getText().trim();
        String sandi = new String(txtRegSandi.getPassword());
        String konfirmasi = new String(txtRegKonfirmasi.getPassword());

        if (Validasi.kosong(nama)) {
            JOptionPane.showMessageDialog(this, "Nama lengkap wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            txtRegNama.requestFocus();
            return;
        }
        if (!Validasi.hanyaUsernameValid(username)) {
            JOptionPane.showMessageDialog(this,
                    "Username harus 3-30 karakter (huruf, angka, titik, garis bawah, atau strip).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtRegUsername.requestFocus();
            return;
        }
        if (!Validasi.nisValid(nis)) {
            JOptionPane.showMessageDialog(this,
                    "Nomor identitas hanya boleh berisi 3-20 huruf, angka, atau tanda hubung (atau dikosongkan).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtRegNis.requestFocus();
            return;
        }
        if (!Validasi.panjangMinimal(sandi, 6)) {
            JOptionPane.showMessageDialog(this,
                    "Kata sandi minimal terdiri dari 6 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtRegSandi.requestFocus();
            return;
        }
        if (!sandi.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this,
                    "Konfirmasi kata sandi tidak cocok!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtRegKonfirmasi.requestFocus();
            return;
        }

        try {
            penggunaDao.daftarPemain(nama, username, sandi, nis, kelas.isEmpty() ? "Umum" : kelas);
            JOptionPane.showMessageDialog(this,
                    "Pendaftaran akun berhasil!\nSilakan masuk menggunakan username: " + username,
                    "Registrasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Mendaftar", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblDialogTitle = new javax.swing.JLabel();
        lblDialogSubtitle = new javax.swing.JLabel();
        lblNamaLengkap = new javax.swing.JLabel();
        txtRegNama = new javax.swing.JTextField();
        lblRegUsername = new javax.swing.JLabel();
        txtRegUsername = new javax.swing.JTextField();
        lblRegSandi = new javax.swing.JLabel();
        txtRegSandi = new javax.swing.JPasswordField();
        lblRegKonfirmasi = new javax.swing.JLabel();
        txtRegKonfirmasi = new javax.swing.JPasswordField();
        lblRegNis = new javax.swing.JLabel();
        txtRegNis = new javax.swing.JTextField();
        lblRegKelas = new javax.swing.JLabel();
        txtRegKelas = new javax.swing.JTextField();
        btnSimpanDaftar = new javax.swing.JButton();
        btnBatalDaftar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pendaftaran Akun Pemain Baru");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblDialogTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDialogTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblDialogTitle.setText("Formulir Pendaftaran Pemain Baru");

        lblDialogSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDialogSubtitle.setForeground(new java.awt.Color(251, 191, 36));
        lblDialogSubtitle.setText("Lengkapi profil akun untuk mulai bermain kuis rambu lalu lintas");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDialogSubtitle)
                    .addComponent(lblDialogTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblDialogTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDialogSubtitle)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblNamaLengkap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNamaLengkap.setText("Nama Lengkap *");

        txtRegNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRegUsername.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRegUsername.setText("Username *");

        txtRegUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRegSandi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRegSandi.setText("Kata Sandi *");

        txtRegSandi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRegKonfirmasi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRegKonfirmasi.setText("Ulangi Sandi *");

        txtRegKonfirmasi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRegNis.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRegNis.setText("No. Identitas (Opsional)");

        txtRegNis.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRegKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRegKelas.setText("Kategori / Komunitas");

        txtRegKelas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnSimpanDaftar.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpanDaftar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanDaftar.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanDaftar.setText("Simpan Pendaftaran");
        btnSimpanDaftar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnBatalDaftar.setBackground(new java.awt.Color(248, 245, 241));
        btnBatalDaftar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBatalDaftar.setForeground(new java.awt.Color(100, 85, 71));
        btnBatalDaftar.setText("Batal");
        btnBatalDaftar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpanDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatalDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRegUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRegSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRegKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRegNis, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRegKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtRegNama)
                            .addComponent(txtRegUsername)
                            .addComponent(txtRegSandi)
                            .addComponent(txtRegKonfirmasi)
                            .addComponent(txtRegNis)
                            .addComponent(txtRegKelas, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE))))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaLengkap)
                    .addComponent(txtRegNama, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRegUsername)
                    .addComponent(txtRegUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRegSandi)
                    .addComponent(txtRegSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRegKonfirmasi)
                    .addComponent(txtRegKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRegNis)
                    .addComponent(txtRegNis, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRegKelas)
                    .addComponent(txtRegKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatalDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatalDaftar;
    private javax.swing.JButton btnSimpanDaftar;
    private javax.swing.JLabel lblDialogSubtitle;
    private javax.swing.JLabel lblDialogTitle;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblRegKelas;
    private javax.swing.JLabel lblRegKonfirmasi;
    private javax.swing.JLabel lblRegNis;
    private javax.swing.JLabel lblRegSandi;
    private javax.swing.JLabel lblRegUsername;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPasswordField txtRegKonfirmasi;
    private javax.swing.JTextField txtRegKelas;
    private javax.swing.JTextField txtRegNama;
    private javax.swing.JTextField txtRegNis;
    private javax.swing.JPasswordField txtRegSandi;
    private javax.swing.JTextField txtRegUsername;
    // End of variables declaration//GEN-END:variables
}
