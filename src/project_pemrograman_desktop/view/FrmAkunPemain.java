package project_pemrograman_desktop.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.PenggunaDao;
import project_pemrograman_desktop.model.Pemain;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Pengelolaan Akun Pemain oleh Staf IT (KF-07).
 */
public class FrmAkunPemain extends javax.swing.JFrame {

    private final PenggunaDao penggunaDao = new PenggunaDao();
    private List<Pemain> daftar = new ArrayList<>();
    private Pemain dipilih = null;

    static {
        TampilanUtil.initTema();
    }

    public FrmAkunPemain() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 960, 620);
        aturTampilan();
        pasangEvent();
        muatTabel();
        kosongkan();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.USERS, 22, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblIdPemain, FontAwesomeSolid.HASHTAG, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblUsername, FontAwesomeSolid.USER, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblNamaLengkap, FontAwesomeSolid.USER_CIRCLE, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblNis, FontAwesomeSolid.ID_CARD, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblKelas, FontAwesomeSolid.LAYER_GROUP, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblStatusAkun, FontAwesomeSolid.SHIELD_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblCari, FontAwesomeSolid.SEARCH, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblFilterStatus, FontAwesomeSolid.FILTER, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasInputIkon(txtNamaLengkap, FontAwesomeSolid.USER_CIRCLE, "Nama lengkap pemain");
        TampilanUtil.hiasInputIkon(txtNis, FontAwesomeSolid.ID_CARD, "Nomor identitas (opsional)");
        TampilanUtil.hiasInputIkon(txtKelas, FontAwesomeSolid.LAYER_GROUP, "Contoh: Umum");
        TampilanUtil.hiasInputIkon(txtCari, FontAwesomeSolid.SEARCH, "Cari nama, username, atau nomor identitas...");
        TampilanUtil.hiasTombolPrimer(btnSimpan, FontAwesomeSolid.SAVE);
        TampilanUtil.hiasTombolSekunder(btnToggleStatus, FontAwesomeSolid.SYNC_ALT);
        TampilanUtil.hiasTombolNetral(btnBatal, FontAwesomeSolid.UNDO);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblPemain);
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnToggleStatus.addActionListener(e -> toggleStatus());
        btnBatal.addActionListener(e -> kosongkan());
        btnTutup.addActionListener(e -> dispose());
        cmbFilterStatus.addActionListener(e -> muatTabel());

        tblPemain.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblPemain.getSelectedRow();
                if (row >= 0 && row < daftar.size()) {
                    dipilih = daftar.get(tblPemain.convertRowIndexToModel(row));
                    txtIdPemain.setText(String.valueOf(dipilih.getIdPemain()));
                    txtUsername.setText(dipilih.getUsername());
                    txtNamaLengkap.setText(dipilih.getNamaLengkap());
                    txtNis.setText(dipilih.getNis() == null ? "" : dipilih.getNis());
                    txtKelas.setText(dipilih.getKelas() == null ? "" : dipilih.getKelas());
                    cmbStatusAkun.setSelectedItem(dipilih.isAktif() ? "Aktif" : "Nonaktif");
                    btnSimpan.setEnabled(true);
                    btnToggleStatus.setEnabled(true);
                }
            }
        });

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { muatTabel(); }
            @Override public void removeUpdate(DocumentEvent e) { muatTabel(); }
            @Override public void changedUpdate(DocumentEvent e) { muatTabel(); }
        });
    }

    private void muatTabel() {
        DefaultTableModel model = (DefaultTableModel) tblPemain.getModel();
        model.setRowCount(0);
        String filterStatus = cmbFilterStatus.getSelectedItem() != null
                ? cmbFilterStatus.getSelectedItem().toString() : "Semua";
        try {
            List<Pemain> semua = penggunaDao.cariPemain(txtCari.getText(), "Semua");
            daftar = new ArrayList<>();
            for (Pemain p : semua) {
                if ("Aktif".equalsIgnoreCase(filterStatus) && !p.isAktif()) continue;
                if ("Nonaktif".equalsIgnoreCase(filterStatus) && p.isAktif()) continue;
                daftar.add(p);
                model.addRow(new Object[] {
                    p.getIdPemain(),
                    p.getUsername(),
                    p.getNamaLengkap(),
                    p.getNis() == null ? "-" : p.getNis(),
                    p.getKelas() == null ? "-" : p.getKelas(),
                    p.isAktif() ? "Aktif" : "Nonaktif",
                    p.getDibuatPada() != null ? p.getDibuatPada() : "-"
                });
            }
        } catch (SQLException ex) {
            daftar = new ArrayList<>();
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kosongkan() {
        dipilih = null;
        txtIdPemain.setText("");
        txtUsername.setText("");
        txtNamaLengkap.setText("");
        txtNis.setText("");
        txtKelas.setText("");
        cmbStatusAkun.setSelectedIndex(0);
        tblPemain.clearSelection();
        btnSimpan.setEnabled(false);
        btnToggleStatus.setEnabled(false);
    }

    private void simpan() {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang dapat mengubah akun pemain.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih akun pemain dari tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNamaLengkap.getText().trim();
        String nis = txtNis.getText().trim();
        String kelas = txtKelas.getText().trim();
        if (Validasi.kosong(nama)) {
            JOptionPane.showMessageDialog(this, "Nama lengkap wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validasi.nisValid(nis)) {
            JOptionPane.showMessageDialog(this, "Nomor identitas hanya boleh berupa 3-20 huruf, angka, atau tanda hubung (atau kosong).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dipilih.setNamaLengkap(nama);
            dipilih.setNis(nis);
            dipilih.setKelas(kelas);
            dipilih.setAktif("Aktif".equalsIgnoreCase(String.valueOf(cmbStatusAkun.getSelectedItem())));
            penggunaDao.ubahPemain(dipilih);
            JOptionPane.showMessageDialog(this, "Data akun pemain berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleStatus() {
        if (!Sesi.isStafIT() || dipilih == null) return;
        boolean statusBaru = !dipilih.isAktif();
        String aksi = statusBaru ? "mengaktifkan" : "menonaktifkan";
        int j = JOptionPane.showConfirmDialog(this,
                "Yakin ingin " + aksi + " akun \"" + dipilih.getNamaLengkap() + "\"?",
                "Konfirmasi Status Akun", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) return;
        try {
            penggunaDao.ubahStatusAktif(dipilih.getIdPengguna(), statusBaru);
            JOptionPane.showMessageDialog(this, "Status akun berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memperbarui Status", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        lblIdPemain = new javax.swing.JLabel();
        txtIdPemain = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblNamaLengkap = new javax.swing.JLabel();
        txtNamaLengkap = new javax.swing.JTextField();
        lblNis = new javax.swing.JLabel();
        txtNis = new javax.swing.JTextField();
        lblKelas = new javax.swing.JLabel();
        txtKelas = new javax.swing.JTextField();
        lblStatusAkun = new javax.swing.JLabel();
        cmbStatusAkun = new javax.swing.JComboBox<>();
        btnSimpan = new javax.swing.JButton();
        btnToggleStatus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        lblFilterStatus = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        btnTutup = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPemain = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pengelolaan Data Akun Pemain");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Pengelolaan Data Akun Pemain");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Kelola data profil pemain, nomor identitas, kelompok, dan status keaktifan akun");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSub)
                    .addComponent(lblTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblIdPemain.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblIdPemain.setText("ID Pemain");

        txtIdPemain.setEditable(false);

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUsername.setText("Username");

        txtUsername.setEditable(false);

        lblNamaLengkap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNamaLengkap.setText("Nama Lengkap *");

        lblNis.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNis.setText("No. Identitas");

        lblKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblKelas.setText("Kelompok");

        lblStatusAkun.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStatusAkun.setText("Status");

        cmbStatusAkun.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Nonaktif" }));

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan Perubahan");
        btnSimpan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnToggleStatus.setBackground(new java.awt.Color(245, 158, 11));
        btnToggleStatus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnToggleStatus.setForeground(new java.awt.Color(255, 255, 255));
        btnToggleStatus.setText("Aktifkan / Nonaktifkan");
        btnToggleStatus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnBatal.setBackground(new java.awt.Color(241, 245, 248));
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(100, 85, 71));
        btnBatal.setText("Batal");
        btnBatal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        lblCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCari.setText("Cari Pemain:");

        lblFilterStatus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFilterStatus.setText("Filter:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Aktif", "Nonaktif" }));

        btnTutup.setBackground(new java.awt.Color(241, 245, 248));
        btnTutup.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTutup.setForeground(new java.awt.Color(100, 85, 71));
        btnTutup.setText("Tutup");
        btnTutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        tblPemain.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblPemain.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Username", "Nama Lengkap", "No. Identitas", "Kelompok", "Status", "Dibuat Pada"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPemain.setRowHeight(26);
        jScrollPane1.setViewportView(tblPemain);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblFilterStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnToggleStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblIdPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNis, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtIdPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(30, 30, 30)
                                .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtUsername))
                            .addComponent(txtNamaLengkap)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtNis, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblStatusAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbStatusAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdPemain)
                    .addComponent(txtIdPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaLengkap)
                    .addComponent(txtNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNis)
                    .addComponent(txtNis, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKelas)
                    .addComponent(txtKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatusAkun)
                    .addComponent(cmbStatusAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnToggleStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCari)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnToggleStatus;
    private javax.swing.JButton btnTutup;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbStatusAkun;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblIdPemain;
    private javax.swing.JLabel lblKelas;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblNis;
    private javax.swing.JLabel lblStatusAkun;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblPemain;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtIdPemain;
    private javax.swing.JTextField txtKelas;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JTextField txtNis;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
