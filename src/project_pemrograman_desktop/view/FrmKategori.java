package project_pemrograman_desktop.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.KategoriDao;
import project_pemrograman_desktop.model.KategoriRambu;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Data Master Kategori Rambu Lalu Lintas (KF-02).
 * Seluruh operasi CRUD menggunakan KategoriDao (PreparedStatement).
 */
public class FrmKategori extends javax.swing.JFrame {

    private final KategoriDao kategoriDao = new KategoriDao();
    private List<KategoriRambu> daftar = new ArrayList<>();
    private KategoriRambu dipilih = null;

    static {
        TampilanUtil.initTema();
    }

    public FrmKategori() {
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
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.TAGS, 22, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblIdKategori, FontAwesomeSolid.HASHTAG, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblNamaKategori, FontAwesomeSolid.TAG, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblKeterangan, FontAwesomeSolid.INFO_CIRCLE, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblCari, FontAwesomeSolid.SEARCH, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasInput(txtIdKategori, "Otomatis");
        TampilanUtil.hiasInputIkon(txtNamaKategori, FontAwesomeSolid.TAG, "Contoh: Peringatan");
        TampilanUtil.hiasInputIkon(txtKeterangan, FontAwesomeSolid.COMMENT_ALT, "Deskripsi singkat kategori rambu");
        TampilanUtil.hiasInputIkon(txtCari, FontAwesomeSolid.SEARCH, "Cari nama atau keterangan kategori...");
        TampilanUtil.hiasTombolSekunder(btnTambah, FontAwesomeSolid.PLUS);
        TampilanUtil.hiasTombolPrimer(btnSimpan, FontAwesomeSolid.SAVE);
        TampilanUtil.hiasTombolSekunder(btnUbah, FontAwesomeSolid.EDIT);
        TampilanUtil.hiasTombolBahaya(btnHapus, FontAwesomeSolid.TRASH_ALT);
        TampilanUtil.hiasTombolNetral(btnBatal, FontAwesomeSolid.UNDO);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblKategori);
    }

    private void pasangEvent() {
        btnTambah.addActionListener(e -> {
            kosongkan();
            txtNamaKategori.requestFocus();
        });
        btnSimpan.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnBatal.addActionListener(e -> kosongkan());
        btnTutup.addActionListener(e -> dispose());

        tblKategori.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblKategori.getSelectedRow();
                if (row >= 0 && row < daftar.size()) {
                    dipilih = daftar.get(tblKategori.convertRowIndexToModel(row));
                    txtIdKategori.setText(String.valueOf(dipilih.getIdKategori()));
                    txtNamaKategori.setText(dipilih.getNamaKategori());
                    txtKeterangan.setText(dipilih.getKeterangan());
                    btnUbah.setEnabled(true);
                    btnHapus.setEnabled(true);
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
        DefaultTableModel model = (DefaultTableModel) tblKategori.getModel();
        model.setRowCount(0);
        try {
            daftar = kategoriDao.cari(txtCari.getText());
            for (KategoriRambu k : daftar) {
                model.addRow(new Object[] { k.getIdKategori(), k.getNamaKategori(), k.getKeterangan() });
            }
        } catch (SQLException ex) {
            daftar = new ArrayList<>();
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kosongkan() {
        dipilih = null;
        txtIdKategori.setText("(Otomatis)");
        txtNamaKategori.setText("");
        txtKeterangan.setText("");
        tblKategori.clearSelection();
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void simpan(boolean modeUbah) {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang dapat mengubah kategori.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNamaKategori.getText().trim();
        String ket = txtKeterangan.getText().trim();
        if (Validasi.kosong(nama)) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNamaKategori.requestFocus();
            return;
        }
        try {
            if (modeUbah) {
                if (dipilih == null) {
                    JOptionPane.showMessageDialog(this, "Pilih kategori dari tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                dipilih.setNamaKategori(nama);
                dipilih.setKeterangan(ket);
                kategoriDao.ubah(dipilih);
                JOptionPane.showMessageDialog(this, "Data kategori berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                KategoriRambu baru = new KategoriRambu(0, nama, ket);
                kategoriDao.tambah(baru);
                JOptionPane.showMessageDialog(this, "Kategori baru berhasil disimpan ke basis data.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            }
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang dapat menghapus kategori.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int j = JOptionPane.showConfirmDialog(this,
                "Hapus kategori \"" + dipilih.getNamaKategori() + "\"?\nData yang dihapus tidak dapat dikembalikan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (j != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kategoriDao.hapus(dipilih.getIdKategori());
            JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        lblIdKategori = new javax.swing.JLabel();
        txtIdKategori = new javax.swing.JTextField();
        lblNamaKategori = new javax.swing.JLabel();
        txtNamaKategori = new javax.swing.JTextField();
        lblKeterangan = new javax.swing.JLabel();
        txtKeterangan = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnTutup = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKategori = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pengelolaan Data Kategori Rambu");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Pengelolaan Data Kategori Rambu");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Klasifikasi rambu: Peringatan, Larangan, Perintah, dan Petunjuk");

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

        lblIdKategori.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblIdKategori.setText("ID Kategori");

        txtIdKategori.setEditable(false);
        txtIdKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblNamaKategori.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNamaKategori.setText("Nama Kategori *");

        txtNamaKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblKeterangan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblKeterangan.setText("Keterangan");

        txtKeterangan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnTambah.setBackground(new java.awt.Color(37, 99, 235));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah");
        btnTambah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnSimpan.setBackground(new java.awt.Color(16, 185, 129));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnUbah.setBackground(new java.awt.Color(245, 158, 11));
        btnUbah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");
        btnUbah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnHapus.setBackground(new java.awt.Color(220, 38, 38));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnBatal.setBackground(new java.awt.Color(241, 245, 248));
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(100, 85, 71));
        btnBatal.setText("Batal");
        btnBatal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        lblCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCari.setText("Cari Kategori:");

        txtCari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnTutup.setBackground(new java.awt.Color(241, 245, 248));
        btnTutup.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTutup.setForeground(new java.awt.Color(100, 85, 71));
        btnTutup.setText("Tutup");
        btnTutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        tblKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKategori.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID Kategori", "Nama Kategori", "Keterangan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblKategori.setRowHeight(26);
        jScrollPane1.setViewportView(tblKategori);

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblIdKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNamaKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtIdKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNamaKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdKategori)
                    .addComponent(txtIdKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaKategori)
                    .addComponent(txtNamaKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKeterangan)
                    .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCari)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTutup;
    private javax.swing.JButton btnUbah;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblIdKategori;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblNamaKategori;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblKategori;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtIdKategori;
    private javax.swing.JTextField txtKeterangan;
    private javax.swing.JTextField txtNamaKategori;
    // End of variables declaration//GEN-END:variables
}
