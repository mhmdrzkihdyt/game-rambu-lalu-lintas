package project_pemrograman_desktop.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.TingkatKesulitan;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;

/**
 * Form Pengaturan Tingkat Kesulitan (KF-08).
 */
public class FrmTingkat extends javax.swing.JFrame {

    private final TingkatDao tingkatDao = new TingkatDao();
    private List<TingkatKesulitan> daftar = new ArrayList<>();
    private TingkatKesulitan dipilih = null;

    static {
        TampilanUtil.initTema();
    }

    public FrmTingkat() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 960, 620);
        aturTampilan();
        pasangEvent();
        muatTabel();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.SLIDERS_H, 22, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblIdTingkat, FontAwesomeSolid.HASHTAG, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblNamaTingkat, FontAwesomeSolid.FLAG, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblJumlahSoal, FontAwesomeSolid.LIST_OL, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblBatasWaktu, FontAwesomeSolid.CLOCK, 13, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasLabelIkon(lblJumlahNyawa, FontAwesomeSolid.HEART, 13, TampilanUtil.MERAH);
        TampilanUtil.hiasLabelIkon(lblSkorMaks, FontAwesomeSolid.STAR, 13, TampilanUtil.KUNING);
        TampilanUtil.hiasInput(txtNamaTingkat, "Nama tingkat kesulitan");
        TampilanUtil.hiasTombolPrimer(btnSimpan, FontAwesomeSolid.SAVE);
        TampilanUtil.hiasTombolSekunder(btnResetDefault, FontAwesomeSolid.SYNC_ALT);
        TampilanUtil.hiasTombolNetral(btnBatal, FontAwesomeSolid.UNDO);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblTingkat);
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnResetDefault.addActionListener(e -> resetDefault());
        btnBatal.addActionListener(e -> muatPilihanKeForm());
        btnTutup.addActionListener(e -> dispose());

        tblTingkat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblTingkat.getSelectedRow();
                if (row >= 0 && row < daftar.size()) {
                    dipilih = daftar.get(tblTingkat.convertRowIndexToModel(row));
                    muatPilihanKeForm();
                }
            }
        });
    }

    private void muatTabel() {
        int idSebelumnya = dipilih != null ? dipilih.getIdTingkat() : -1;
        DefaultTableModel model = (DefaultTableModel) tblTingkat.getModel();
        model.setRowCount(0);
        try {
            daftar = tingkatDao.semua();
            int idxPilih = 0;
            for (int i = 0; i < daftar.size(); i++) {
                TingkatKesulitan t = daftar.get(i);
                if (t.getIdTingkat() == idSebelumnya) {
                    idxPilih = i;
                }
                model.addRow(new Object[] {
                    t.getIdTingkat(), t.getNamaTingkat(), t.getJumlahSoal(),
                    t.getBatasWaktu(), t.getJumlahNyawa(), t.getSkorPerSoal()
                });
            }
            if (!daftar.isEmpty()) {
                tblTingkat.setRowSelectionInterval(idxPilih, idxPilih);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatPilihanKeForm() {
        if (dipilih == null) return;
        txtIdTingkat.setText(String.valueOf(dipilih.getIdTingkat()));
        txtNamaTingkat.setText(dipilih.getNamaTingkat());
        spnJumlahSoal.setValue(dipilih.getJumlahSoal());
        spnBatasWaktu.setValue(dipilih.getBatasWaktu());
        spnJumlahNyawa.setValue(dipilih.getJumlahNyawa());
        spnSkorPerSoal.setValue(dipilih.getSkorPerSoal());
    }

    private void simpan() {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang dapat mengubah pengaturan.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih tingkat kesulitan dari tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int soal = (Integer) spnJumlahSoal.getValue();
        int waktu = (Integer) spnBatasWaktu.getValue();
        int nyawa = (Integer) spnJumlahNyawa.getValue();
        int skor = (Integer) spnSkorPerSoal.getValue();

        if (soal <= 0 || waktu <= 0 || nyawa <= 0 || skor <= 0) {
            JOptionPane.showMessageDialog(this, "Semua nilai pengaturan harus lebih besar dari 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dipilih.setJumlahSoal(soal);
            dipilih.setBatasWaktu(waktu);
            dipilih.setJumlahNyawa(nyawa);
            dipilih.setSkorPerSoal(skor);
            tingkatDao.ubah(dipilih);
            JOptionPane.showMessageDialog(this, "Pengaturan tingkat " + dipilih.getNamaTingkat() + " berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatTabel();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetDefault() {
        if (dipilih == null) return;
        int j = JOptionPane.showConfirmDialog(this,
                "Kembalikan pengaturan tingkat " + dipilih.getNamaTingkat() + " ke nilai bawaan?",
                "Konfirmasi Reset", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) return;
        try {
            tingkatDao.resetDefault(dipilih.getIdTingkat());
            JOptionPane.showMessageDialog(this, "Pengaturan dikembalikan ke nilai bawaan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatTabel();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Reset", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        lblIdTingkat = new javax.swing.JLabel();
        txtIdTingkat = new javax.swing.JTextField();
        lblNamaTingkat = new javax.swing.JLabel();
        txtNamaTingkat = new javax.swing.JTextField();
        lblJumlahSoal = new javax.swing.JLabel();
        spnJumlahSoal = new javax.swing.JSpinner();
        lblBatasWaktu = new javax.swing.JLabel();
        spnBatasWaktu = new javax.swing.JSpinner();
        lblJumlahNyawa = new javax.swing.JLabel();
        spnJumlahNyawa = new javax.swing.JSpinner();
        lblSkorMaks = new javax.swing.JLabel();
        spnSkorPerSoal = new javax.swing.JSpinner();
        btnSimpan = new javax.swing.JButton();
        btnResetDefault = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTingkat = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pengaturan Tingkat Kesulitan");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Pengaturan Tingkat Kesulitan Permainan");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Sesuaikan jumlah soal, batas waktu hitung mundur, nyawa, dan batas skor per soal");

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

        lblIdTingkat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblIdTingkat.setText("ID Tingkat");

        txtIdTingkat.setEditable(false);

        lblNamaTingkat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNamaTingkat.setText("Nama Tingkat *");

        lblJumlahSoal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblJumlahSoal.setText("Jumlah Soal per Sesi");

        spnJumlahSoal.setModel(new javax.swing.SpinnerNumberModel(10, 1, 100, 1));

        lblBatasWaktu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBatasWaktu.setText("Batas Waktu (detik)");

        spnBatasWaktu.setModel(new javax.swing.SpinnerNumberModel(60, 5, 300, 5));

        lblJumlahNyawa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblJumlahNyawa.setText("Jumlah Nyawa Awal");

        spnJumlahNyawa.setModel(new javax.swing.SpinnerNumberModel(3, 1, 10, 1));

        lblSkorMaks.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSkorMaks.setText("Skor Maks per Soal");

        spnSkorPerSoal.setModel(new javax.swing.SpinnerNumberModel(100, 10, 1000, 10));

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan Pengaturan");
        btnSimpan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnResetDefault.setBackground(new java.awt.Color(245, 158, 11));
        btnResetDefault.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnResetDefault.setForeground(new java.awt.Color(255, 255, 255));
        btnResetDefault.setText("Reset Standar");
        btnResetDefault.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnBatal.setBackground(new java.awt.Color(241, 245, 248));
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(100, 85, 71));
        btnBatal.setText("Batal");
        btnBatal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnTutup.setBackground(new java.awt.Color(241, 245, 248));
        btnTutup.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTutup.setForeground(new java.awt.Color(100, 85, 71));
        btnTutup.setText("Tutup");
        btnTutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        tblTingkat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblTingkat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tingkat Kesulitan", "Jumlah Soal", "Batas Waktu (detik)", "Jumlah Nyawa", "Skor Maks / Soal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTingkat.setRowHeight(26);
        jScrollPane1.setViewportView(tblTingkat);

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
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnResetDefault, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblIdTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblJumlahSoal, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblJumlahNyawa, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtIdTingkat, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(spnJumlahSoal)
                            .addComponent(spnJumlahNyawa))
                        .addGap(35, 35, 35)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNamaTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBatasWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSkorMaks, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNamaTingkat, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                            .addComponent(spnBatasWaktu)
                            .addComponent(spnSkorPerSoal))))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdTingkat)
                    .addComponent(txtIdTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNamaTingkat)
                    .addComponent(txtNamaTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlahSoal)
                    .addComponent(spnJumlahSoal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBatasWaktu)
                    .addComponent(spnBatasWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlahNyawa)
                    .addComponent(spnJumlahNyawa, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSkorMaks)
                    .addComponent(spnSkorPerSoal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetDefault, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnResetDefault;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTutup;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBatasWaktu;
    private javax.swing.JLabel lblIdTingkat;
    private javax.swing.JLabel lblJumlahNyawa;
    private javax.swing.JLabel lblJumlahSoal;
    private javax.swing.JLabel lblNamaTingkat;
    private javax.swing.JLabel lblSkorMaks;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JSpinner spnBatasWaktu;
    private javax.swing.JSpinner spnJumlahNyawa;
    private javax.swing.JSpinner spnJumlahSoal;
    private javax.swing.JSpinner spnSkorPerSoal;
    private javax.swing.JTable tblTingkat;
    private javax.swing.JTextField txtIdTingkat;
    private javax.swing.JTextField txtNamaTingkat;
    // End of variables declaration//GEN-END:variables
}
