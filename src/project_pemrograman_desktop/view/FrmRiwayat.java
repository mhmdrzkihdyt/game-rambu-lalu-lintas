package project_pemrograman_desktop.view;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.model.JawabanSesi;
import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.SesiPermainan;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Riwayat Permainan Pemain (KF-16).
 */
public class FrmRiwayat extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final SesiDao sesiDao = new SesiDao();
    private List<SesiPermainan> daftar = new ArrayList<>();

    static {
        TampilanUtil.initTema();
    }

    public FrmRiwayat() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 960, 620);
        aturTampilan();
        txtTglDari.setText("");
        txtTglSampai.setText("");
        pasangEvent();
        muatTabel();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.HISTORY, 22, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasLabelIkon(lblTingkat, FontAwesomeSolid.FILTER, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblDari, FontAwesomeSolid.CALENDAR_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblSampai, FontAwesomeSolid.CALENDAR_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblKeteranganPemain, FontAwesomeSolid.INFO_CIRCLE, 13, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasInputIkon(txtTglDari, FontAwesomeSolid.CALENDAR_ALT, "dd-MM-yyyy");
        TampilanUtil.hiasInputIkon(txtTglSampai, FontAwesomeSolid.CALENDAR_ALT, "dd-MM-yyyy");
        TampilanUtil.hiasTombolPrimer(btnTampilkan, FontAwesomeSolid.SEARCH);
        TampilanUtil.hiasTombolSekunder(btnLihatDetail, FontAwesomeSolid.EYE);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblRiwayat);
    }

    private void pasangEvent() {
        btnTampilkan.addActionListener(e -> muatTabel());
        cmbFilterTingkat.addActionListener(e -> muatTabel());
        btnLihatDetail.addActionListener(e -> lihatDetail());
        btnTutup.addActionListener(e -> dispose());
    }

    private void muatTabel() {
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);

        Pemain pm = Sesi.getPemain();
        Integer idPemain = pm != null ? pm.getIdPemain() : null;
        if (pm != null) {
            String grp = (pm.getKelas() != null && !pm.getKelas().trim().isEmpty()) ? pm.getKelas().trim() : "Umum";
            lblKeteranganPemain.setText("Menampilkan riwayat milik: " + pm.getNamaLengkap() + " (" + grp + ")");
        }

        Integer idTingkat = null;
        String tkt = String.valueOf(cmbFilterTingkat.getSelectedItem());
        if ("Mudah".equalsIgnoreCase(tkt)) idTingkat = 1;
        else if ("Sedang".equalsIgnoreCase(tkt)) idTingkat = 2;
        else if ("Sulit".equalsIgnoreCase(tkt)) idTingkat = 3;

        String dariIso = Validasi.keIsoDate(txtTglDari.getText());
        String sampaiIso = Validasi.keIsoDate(txtTglSampai.getText());

        try {
            daftar = sesiDao.semuaRiwayat(idTingkat, idPemain, dariIso, sampaiIso);
            for (SesiPermainan s : daftar) {
                String tgl = s.getWaktuMulai() != null ? s.getWaktuMulai().format(FMT_TGL) : "-";
                model.addRow(new Object[] {
                    s.getIdSesi(),
                    tgl,
                    s.getNamaTingkat(),
                    s.getSkor(),
                    s.getJumlahBenar(),
                    s.getJumlahSalah(),
                    s.getStatus()
                });
            }
        } catch (SQLException ex) {
            daftar = new ArrayList<>();
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Riwayat", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lihatDetail() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0 || row >= daftar.size()) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris riwayat terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        SesiPermainan s = daftar.get(tblRiwayat.convertRowIndexToModel(row));
        try {
            List<JawabanSesi> rincian = sesiDao.detailJawaban(s.getIdSesi());
            StringBuilder sb = new StringBuilder();
            sb.append("Rincian Jawaban Sesi #").append(s.getIdSesi())
              .append(" (").append(s.getNamaTingkat()).append(") - Skor: ").append(s.getSkor()).append("\n");
            sb.append("==================================================================\n");
            if (rincian.isEmpty()) {
                sb.append("Tidak ada rincian jawaban tersimpan pada sesi ini.\n");
            } else {
                for (JawabanSesi j : rincian) {
                    sb.append(String.format("%2d. %-35s | %-11s | %.1f dtk\n",
                            j.getUrutan(), j.getNamaRambu(), j.getStatusJawaban(), j.getWaktuRespons()));
                }
            }
            JTextArea area = new JTextArea(sb.toString(), 14, 62);
            area.setEditable(false);
            area.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Detail Jawaban Sesi #" + s.getIdSesi(), JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Rincian", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        lblTingkat = new javax.swing.JLabel();
        cmbFilterTingkat = new javax.swing.JComboBox<>();
        lblDari = new javax.swing.JLabel();
        txtTglDari = new javax.swing.JTextField();
        lblSampai = new javax.swing.JLabel();
        txtTglSampai = new javax.swing.JTextField();
        btnTampilkan = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        lblKeteranganPemain = new javax.swing.JLabel();
        btnLihatDetail = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Riwayat Permainan");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Riwayat Permainan Pemain");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Daftar seluruh sesi permainan yang pernah kamu selesaikan");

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

        lblTingkat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTingkat.setText("Tingkat:");

        cmbFilterTingkat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbFilterTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Mudah", "Sedang", "Sulit" }));

        lblDari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblDari.setText("Dari:");

        txtTglDari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTglDari.setText("01-11-2026");

        lblSampai.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSampai.setText("Sampai:");

        txtTglSampai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTglSampai.setText("30-11-2026");

        btnTampilkan.setBackground(new java.awt.Color(37, 99, 235));
        btnTampilkan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTampilkan.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilkan.setText("Tampilkan");
        btnTampilkan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        tblRiwayat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No Sesi", "Tanggal Mulai", "Tingkat", "Skor", "Benar", "Salah", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class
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
        tblRiwayat.setRowHeight(26);
        jScrollPane1.setViewportView(tblRiwayat);

        lblKeteranganPemain.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblKeteranganPemain.setForeground(new java.awt.Color(71, 85, 100));
        lblKeteranganPemain.setText("(Tabel hanya menampilkan riwayat sesi milik pemain yang sedang aktif login)");

        btnLihatDetail.setBackground(new java.awt.Color(245, 158, 11));
        btnLihatDetail.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLihatDetail.setForeground(new java.awt.Color(255, 255, 255));
        btnLihatDetail.setText("Lihat Detail Jawaban");
        btnLihatDetail.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnTutup.setBackground(new java.awt.Color(241, 245, 248));
        btnTutup.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTutup.setForeground(new java.awt.Color(71, 85, 100));
        btnTutup.setText("Tutup");
        btnTutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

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
                        .addComponent(btnLihatDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTingkat)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbFilterTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblDari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTglDari, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblSampai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTglSampai, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTampilkan, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblKeteranganPemain))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTingkat)
                    .addComponent(cmbFilterTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDari)
                    .addComponent(txtTglDari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSampai)
                    .addComponent(txtTglSampai, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTampilkan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKeteranganPemain)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLihatDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLihatDetail;
    private javax.swing.JButton btnTampilkan;
    private javax.swing.JButton btnTutup;
    private javax.swing.JComboBox<String> cmbFilterTingkat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDari;
    private javax.swing.JLabel lblKeteranganPemain;
    private javax.swing.JLabel lblSampai;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTingkat;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtTglDari;
    private javax.swing.JTextField txtTglSampai;
    // End of variables declaration//GEN-END:variables
}
