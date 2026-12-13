package project_pemrograman_desktop.view;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.KategoriDao;
import project_pemrograman_desktop.dao.PenggunaDao;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.KategoriRambu;
import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.Rambu;
import project_pemrograman_desktop.model.SesiPermainan;
import project_pemrograman_desktop.model.TingkatKesulitan;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.LaporanUtil;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Modul Laporan & Ekspor PDF (KF-17, KF-18, KF-19, KF-20).
 * Menampilkan pratinjau langsung dari MySQL dan mengekspor 3 jenis laporan ke PDF.
 */
public class FrmLaporan extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final RambuDao rambuDao = new RambuDao();
    private final SesiDao sesiDao = new SesiDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final TingkatDao tingkatDao = new TingkatDao();
    private final PenggunaDao penggunaDao = new PenggunaDao();

    private List<KategoriRambu> daftarKat = new ArrayList<>();
    private List<TingkatKesulitan> daftarTkt = new ArrayList<>();
    private List<Pemain> daftarPemain = new ArrayList<>();

    private String[] kolomAktif = new String[0];
    private List<String[]> dataAktif = new ArrayList<>();
    private Map<String, int[]> grafikAktif = null;

    static {
        TampilanUtil.initTema();
    }

    public FrmLaporan() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 1024, 680);
        aturTampilan();
        txtDariTgl.setText("01-11-2026");
        txtSampaiTgl.setText("31-12-2026");
        muatFilter();
        pasangEvent();
        tampilkanLaporan();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.CHART_BAR, 24, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasKartuElevasi(pnlFilterParams, Color.WHITE, TampilanUtil.BIRU_CERAH, 18, 12, 16);
        TampilanUtil.hiasKartuElevasi(pnlPreview, Color.WHITE, TampilanUtil.NAVY, 18, 12, 16);
        TampilanUtil.hiasLabelIkon(lblJenisLaporan, FontAwesomeSolid.LIST_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblKategori, FontAwesomeSolid.TAGS, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblTingkat, FontAwesomeSolid.SLIDERS_H, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblPemain, FontAwesomeSolid.USER_CIRCLE, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblDari, FontAwesomeSolid.CALENDAR_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblSampai, FontAwesomeSolid.CALENDAR_ALT, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasInputIkon(txtDariTgl, FontAwesomeSolid.CALENDAR_ALT, "dd-MM-yyyy");
        TampilanUtil.hiasInputIkon(txtSampaiTgl, FontAwesomeSolid.CALENDAR_ALT, "dd-MM-yyyy");
        TampilanUtil.hiasTombolPrimer(btnTampilkanLaporan, FontAwesomeSolid.EYE);
        TampilanUtil.hiasTombolSekunder(btnEksporPDF, FontAwesomeSolid.FILE_PDF);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblLaporanPreview);
    }

    private void muatFilter() {
        try {
            daftarKat = kategoriDao.semua();
            daftarTkt = tingkatDao.semua();
            daftarPemain = penggunaDao.semuaPemain();

            cmbKategori.removeAllItems();
            cmbKategori.addItem("Semua");
            for (KategoriRambu k : daftarKat) cmbKategori.addItem(k.getNamaKategori());

            cmbTingkat.removeAllItems();
            cmbTingkat.addItem("Semua");
            for (TingkatKesulitan t : daftarTkt) cmbTingkat.addItem(t.getNamaTingkat());

            cmbPemain.removeAllItems();
            cmbPemain.addItem("Semua Pemain");
            for (Pemain p : daftarPemain) cmbPemain.addItem(p.getNamaLengkap());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Parameter", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasangEvent() {
        btnTampilkanLaporan.addActionListener(e -> tampilkanLaporan());
        cmbJenisLaporan.addActionListener(e -> tampilkanLaporan());
        btnEksporPDF.addActionListener(e -> eksporPdf());
        btnTutup.addActionListener(e -> dispose());
    }

    private void tampilkanLaporan() {
        int jenis = cmbJenisLaporan.getSelectedIndex();
        Integer idKat = cmbKategori.getSelectedIndex() > 0 ? daftarKat.get(cmbKategori.getSelectedIndex() - 1).getIdKategori() : null;
        Integer idTkt = cmbTingkat.getSelectedIndex() > 0 ? daftarTkt.get(cmbTingkat.getSelectedIndex() - 1).getIdTingkat() : null;
        Integer idPem = cmbPemain.getSelectedIndex() > 0 ? daftarPemain.get(cmbPemain.getSelectedIndex() - 1).getIdPemain() : null;

        String dariIso = Validasi.keIsoDate(txtDariTgl.getText());
        String sampaiIso = Validasi.keIsoDate(txtSampaiTgl.getText());

        dataAktif = new ArrayList<>();
        grafikAktif = null;

        try {
            if (jenis == 0) {
                lblJudulLaporanPratinjau.setText("LAPORAN DATA RAMBU LALU LINTAS PER KATEGORI");
                lblInfoParamAktif.setText("Kategori: " + cmbKategori.getSelectedItem() + " | Tingkat: " + cmbTingkat.getSelectedItem());
                kolomAktif = new String[] { "No", "Nama Rambu", "Kategori", "Tingkat", "Arti Rambu" };
                List<Rambu> list = rambuDao.cari("", idKat, idTkt);
                int no = 1;
                for (Rambu r : list) {
                    dataAktif.add(new String[] {
                        String.valueOf(no++), r.getNamaRambu(), r.getNamaKategori(), r.getNamaTingkat(), r.getArtiRambu()
                    });
                }
            } else if (jenis == 1) {
                lblJudulLaporanPratinjau.setText("LAPORAN RIWAYAT PERMAINAN PEMAIN");
                lblInfoParamAktif.setText("Periode: " + txtDariTgl.getText() + " s/d " + txtSampaiTgl.getText()
                        + " | Tingkat: " + cmbTingkat.getSelectedItem() + " | Pemain: " + cmbPemain.getSelectedItem());
                kolomAktif = new String[] { "ID", "Nama Pemain", "Tingkat", "Waktu Mulai", "Skor", "Benar/Salah", "Status" };
                List<SesiPermainan> list = sesiDao.semuaRiwayat(idTkt, idPem, dariIso, sampaiIso);
                for (SesiPermainan s : list) {
                    dataAktif.add(new String[] {
                        String.valueOf(s.getIdSesi()),
                        s.getNamaPemain(),
                        s.getNamaTingkat(),
                        s.getWaktuMulai() != null ? s.getWaktuMulai().format(FMT_TGL) : "-",
                        String.valueOf(s.getSkor()),
                        s.getJumlahBenar() + " / " + s.getJumlahSalah(),
                        s.getStatus()
                    });
                }
            } else {
                lblJudulLaporanPratinjau.setText("LAPORAN REKAPITULASI JAWABAN BENAR & SALAH (BERGRAFIK)");
                lblInfoParamAktif.setText("Periode: " + txtDariTgl.getText() + " s/d " + txtSampaiTgl.getText()
                        + " | Tingkat: " + cmbTingkat.getSelectedItem());
                kolomAktif = new String[] { "No", "Nama Rambu", "Kategori", "Benar", "Salah/Habis", "Akurasi (%)" };
                List<SesiDao.RekapJawaban> list = sesiDao.rekapJawaban(dariIso, sampaiIso, idTkt);
                grafikAktif = new LinkedHashMap<>();
                int no = 1;
                for (SesiDao.RekapJawaban rk : list) {
                    int totalSalah = rk.jumlahSalah + rk.jumlahWaktuHabis;
                    dataAktif.add(new String[] {
                        String.valueOf(no++), rk.namaRambu, rk.namaKategori,
                        String.valueOf(rk.jumlahBenar), String.valueOf(totalSalah),
                        String.format("%.1f%%", rk.getPersenBenar())
                    });
                    int[] agg = grafikAktif.computeIfAbsent(rk.namaKategori, k -> new int[2]);
                    agg[0] += rk.jumlahBenar;
                    agg[1] += totalSalah;
                }
            }

            DefaultTableModel model = new DefaultTableModel(kolomAktif, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            for (String[] row : dataAktif) {
                model.addRow(row);
            }
            tblLaporanPreview.setModel(model);
            TampilanUtil.hiasTabel(tblLaporanPreview);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporPdf() {
        if (kolomAktif.length == 0) {
            tampilkanLaporan();
        }
        String namaBawaan = cmbJenisLaporan.getSelectedIndex() == 0 ? "Laporan_Data_Rambu.pdf"
                : (cmbJenisLaporan.getSelectedIndex() == 1 ? "Laporan_Riwayat_Permainan.pdf" : "Laporan_Rekap_Jawaban.pdf");
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Laporan sebagai PDF");
        fc.setSelectedFile(new File(namaBawaan));
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = fc.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith(".pdf")) {
            tujuan = new File(tujuan.getAbsolutePath() + ".pdf");
        }
        try {
            LaporanUtil.eksporPdf(tujuan, lblJudulLaporanPratinjau.getText(),
                    lblInfoParamAktif.getText(), kolomAktif, dataAktif, grafikAktif);
            JOptionPane.showMessageDialog(this,
                    "Laporan PDF berhasil diekspor ke:\n" + tujuan.getAbsolutePath(),
                    "Ekspor PDF Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor PDF: " + ex.getMessage(),
                    "Kesalahan Ekspor", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlFilterParams = new javax.swing.JPanel();
        lblJenisLaporan = new javax.swing.JLabel();
        cmbJenisLaporan = new javax.swing.JComboBox<>();
        lblTingkat = new javax.swing.JLabel();
        cmbTingkat = new javax.swing.JComboBox<>();
        lblKategori = new javax.swing.JLabel();
        cmbKategori = new javax.swing.JComboBox<>();
        lblPemain = new javax.swing.JLabel();
        cmbPemain = new javax.swing.JComboBox<>();
        lblDari = new javax.swing.JLabel();
        txtDariTgl = new javax.swing.JTextField();
        lblSampai = new javax.swing.JLabel();
        txtSampaiTgl = new javax.swing.JTextField();
        btnTampilkanLaporan = new javax.swing.JButton();
        btnEksporPDF = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        pnlPreview = new javax.swing.JPanel();
        lblJudulLaporanPratinjau = new javax.swing.JLabel();
        lblInfoParamAktif = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLaporanPreview = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Laporan Sistem Edukasi Rambu Lalu Lintas");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Modul Laporan & Rekapitulasi Data");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Laporan Data Rambu, Riwayat Permainan, dan Rekap Jawaban Bergrafik (PDF)");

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

        pnlFilterParams.setBackground(new java.awt.Color(241, 245, 248));
        pnlFilterParams.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Parameter & Penyaring Laporan", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 59, 111))); // NOI18N

        lblJenisLaporan.setText("Jenis Laporan:");

        cmbJenisLaporan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Data Rambu per Kategori", "Riwayat Permainan Pemain", "Rekapitulasi Jawaban Benar & Salah" }));

        lblTingkat.setText("Tingkat:");

        cmbTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Mudah", "Sedang", "Sulit" }));

        lblKategori.setText("Kategori Rambu:");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Peringatan", "Larangan", "Perintah", "Petunjuk" }));

        lblPemain.setText("Nama Pemain:");

        lblDari.setText("Dari Tanggal:");

        txtDariTgl.setText("01-11-2026");

        lblSampai.setText("Sampai:");

        txtSampaiTgl.setText("30-11-2026");

        javax.swing.GroupLayout pnlFilterParamsLayout = new javax.swing.GroupLayout(pnlFilterParams);
        pnlFilterParams.setLayout(pnlFilterParamsLayout);
        pnlFilterParamsLayout.setHorizontalGroup(
            pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterParamsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJenisLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDari, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cmbJenisLaporan, 0, 340, Short.MAX_VALUE)
                    .addComponent(cmbKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFilterParamsLayout.createSequentialGroup()
                        .addComponent(txtDariTgl, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(lblSampai, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSampaiTgl)))
                .addGap(40, 40, 40)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbTingkat, 0, 250, Short.MAX_VALUE)
                    .addComponent(cmbPemain, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlFilterParamsLayout.setVerticalGroup(
            pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterParamsLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJenisLaporan)
                    .addComponent(cmbJenisLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTingkat)
                    .addComponent(cmbTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategori)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPemain)
                    .addComponent(cmbPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFilterParamsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDari)
                    .addComponent(txtDariTgl, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSampai)
                    .addComponent(txtSampaiTgl, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        btnTampilkanLaporan.setBackground(new java.awt.Color(37, 99, 235));
        btnTampilkanLaporan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTampilkanLaporan.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilkanLaporan.setText("Tampilkan Laporan");
        btnTampilkanLaporan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnEksporPDF.setBackground(new java.awt.Color(245, 158, 11));
        btnEksporPDF.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEksporPDF.setForeground(new java.awt.Color(255, 255, 255));
        btnEksporPDF.setText("Ekspor PDF");
        btnEksporPDF.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnTutup.setBackground(new java.awt.Color(241, 245, 248));
        btnTutup.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTutup.setForeground(new java.awt.Color(100, 85, 71));
        btnTutup.setText("Tutup");
        btnTutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        pnlPreview.setBackground(new java.awt.Color(255, 255, 255));
        pnlPreview.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Pratinjau Lembar Laporan (JasperReports Viewer Simulator)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 59, 111))); // NOI18N

        lblJudulLaporanPratinjau.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblJudulLaporanPratinjau.setForeground(new java.awt.Color(27, 59, 111));
        lblJudulLaporanPratinjau.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJudulLaporanPratinjau.setText("LAPORAN DATA RAMBU LALU LINTAS");

        lblInfoParamAktif.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblInfoParamAktif.setForeground(new java.awt.Color(71, 85, 100));
        lblInfoParamAktif.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInfoParamAktif.setText("Kategori: Semua | Tingkat: Semua | Tanggal: 01-11-2026 s/d 30-11-2026");

        tblLaporanPreview.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblLaporanPreview.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No", "Nama Rambu", "Kategori", "Tingkat", "Arti Rambu"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblLaporanPreview.setRowHeight(26);
        jScrollPane1.setViewportView(tblLaporanPreview);

        javax.swing.GroupLayout pnlPreviewLayout = new javax.swing.GroupLayout(pnlPreview);
        pnlPreview.setLayout(pnlPreviewLayout);
        pnlPreviewLayout.setHorizontalGroup(
            pnlPreviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPreviewLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlPreviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulLaporanPratinjau, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(lblInfoParamAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlPreviewLayout.setVerticalGroup(
            pnlPreviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPreviewLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblJudulLaporanPratinjau)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInfoParamAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlPreview, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTampilkanLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnEksporPDF, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlFilterParams, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(pnlFilterParams, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTampilkanLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEksporPDF, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlPreview, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEksporPDF;
    private javax.swing.JButton btnTampilkanLaporan;
    private javax.swing.JButton btnTutup;
    private javax.swing.JComboBox<String> cmbJenisLaporan;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbPemain;
    private javax.swing.JComboBox<String> cmbTingkat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDari;
    private javax.swing.JLabel lblInfoParamAktif;
    private javax.swing.JLabel lblJenisLaporan;
    private javax.swing.JLabel lblJudulLaporanPratinjau;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblPemain;
    private javax.swing.JLabel lblSampai;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTingkat;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlFilterParams;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlPreview;
    private javax.swing.JTable tblLaporanPreview;
    private javax.swing.JTextField txtDariTgl;
    private javax.swing.JTextField txtSampaiTgl;
    // End of variables declaration//GEN-END:variables
}
