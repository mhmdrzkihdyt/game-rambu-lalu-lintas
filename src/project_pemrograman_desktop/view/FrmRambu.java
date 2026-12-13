package project_pemrograman_desktop.view;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import project_pemrograman_desktop.dao.KategoriDao;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.KategoriRambu;
import project_pemrograman_desktop.model.PengecohRambu;
import project_pemrograman_desktop.model.Rambu;
import project_pemrograman_desktop.model.TingkatKesulitan;
import java.awt.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.util.GambarUtil;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;
import project_pemrograman_desktop.util.Validasi;

/**
 * Form Data Master Rambu Lalu Lintas dan Pengecoh (KF-03, KF-04, KF-05, KF-06).
 */
public class FrmRambu extends javax.swing.JFrame {

    private final RambuDao rambuDao = new RambuDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final TingkatDao tingkatDao = new TingkatDao();

    private List<KategoriRambu> daftarKategori = new ArrayList<>();
    private List<TingkatKesulitan> daftarTingkat = new ArrayList<>();
    private List<Rambu> daftarRambu = new ArrayList<>();
    private final DefaultListModel<String> modelPengecoh = new DefaultListModel<>();
    private Rambu dipilih = null;
    private boolean sedangInisialisasi = true;

    static {
        TampilanUtil.initTema();
    }

    public FrmRambu() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 1080, 720);
        aturTampilan();
        lstPengecoh.setModel(modelPengecoh);
        muatComboReferensi();
        sedangInisialisasi = false;
        pasangEvent();
        muatTabel();
        kosongkan();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        TampilanUtil.hiasLabelIkon(lblTitle, FontAwesomeSolid.TRAFFIC_LIGHT, 24, TampilanUtil.KUNING_CERAH);
        TampilanUtil.hiasKartuElevasi(pnlIsianKiri, Color.WHITE, TampilanUtil.BIRU_CERAH, 18, 12, 14);
        TampilanUtil.hiasKartuElevasi(pnlPengecohKanan, Color.WHITE, TampilanUtil.KUNING, 18, 12, 14);
        TampilanUtil.hiasKartuElevasi(pnlFilter, Color.WHITE, TampilanUtil.NAVY, 16, 8, 12);
        TampilanUtil.hiasLabelIkon(lblNamaRambu, FontAwesomeSolid.SIGN, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblKategori, FontAwesomeSolid.TAGS, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblTingkat, FontAwesomeSolid.SLIDERS_H, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblArti, FontAwesomeSolid.CHECK_CIRCLE, 13, TampilanUtil.HIJAU_TUA);
        TampilanUtil.hiasLabelIkon(lblPenjelasan, FontAwesomeSolid.BOOK_OPEN, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblGambar, FontAwesomeSolid.IMAGE, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblCariNama, FontAwesomeSolid.SEARCH, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblFilterKat, FontAwesomeSolid.FILTER, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblFilterTingkat, FontAwesomeSolid.SLIDERS_H, 14, TampilanUtil.NAVY);
        TampilanUtil.hiasInputIkon(txtNamaRambu, FontAwesomeSolid.SIGN, "Contoh: Rambu Peringatan Jalan Licin");
        TampilanUtil.hiasInputIkon(txtArtiRambu, FontAwesomeSolid.CHECK_SQUARE, "Arti / jawaban yang benar");
        TampilanUtil.hiasInputIkon(txtPenjelasan, FontAwesomeSolid.LIGHTBULB, "Penjelasan edukatif rambu lalu lintas");
        TampilanUtil.hiasInputIkon(txtInputPengecoh, FontAwesomeSolid.LIST_ALT, "Teks pilihan pengecoh...");
        TampilanUtil.hiasInputIkon(txtCariNama, FontAwesomeSolid.SEARCH, "Cari nama atau arti rambu...");

        TampilanUtil.hiasTombolSekunder(btnPilihGambar, FontAwesomeSolid.IMAGE);
        TampilanUtil.hiasTombolSekunder(btnTambahPengecoh, FontAwesomeSolid.PLUS);
        TampilanUtil.hiasTombolSekunder(btnUbahPengecoh, FontAwesomeSolid.EDIT);
        TampilanUtil.hiasTombolBahaya(btnHapusPengecoh, FontAwesomeSolid.TRASH_ALT);

        TampilanUtil.hiasTombolSekunder(btnTambah, FontAwesomeSolid.PLUS);
        TampilanUtil.hiasTombolPrimer(btnSimpan, FontAwesomeSolid.SAVE);
        TampilanUtil.hiasTombolSekunder(btnUbah, FontAwesomeSolid.EDIT);
        TampilanUtil.hiasTombolBahaya(btnHapus, FontAwesomeSolid.TRASH_ALT);
        TampilanUtil.hiasTombolNetral(btnBatal, FontAwesomeSolid.UNDO);
        TampilanUtil.hiasTombolNetral(btnTutup, FontAwesomeSolid.TIMES);
        TampilanUtil.hiasTabel(tblRambu);
    }

    private void muatComboReferensi() {
        try {
            daftarKategori = kategoriDao.semua();
            daftarTingkat = tingkatDao.semua();

            cmbKategori.removeAllItems();
            cmbFilterKat.removeAllItems();
            cmbFilterKat.addItem("Semua");
            for (KategoriRambu k : daftarKategori) {
                cmbKategori.addItem(k.getNamaKategori());
                cmbFilterKat.addItem(k.getNamaKategori());
            }

            cmbTingkat.removeAllItems();
            cmbFilterTingkat.removeAllItems();
            cmbFilterTingkat.addItem("Semua");
            for (TingkatKesulitan t : daftarTingkat) {
                cmbTingkat.addItem(t.getNamaTingkat());
                cmbFilterTingkat.addItem(t.getNamaTingkat());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Referensi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasangEvent() {
        btnPilihGambar.addActionListener(e -> pilihGambar());
        btnTambah.addActionListener(e -> {
            kosongkan();
            txtNamaRambu.requestFocus();
        });
        btnSimpan.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnBatal.addActionListener(e -> kosongkan());
        btnTutup.addActionListener(e -> dispose());

        btnTambahPengecoh.addActionListener(e -> tambahPengecoh());
        btnUbahPengecoh.addActionListener(e -> ubahPengecoh());
        btnHapusPengecoh.addActionListener(e -> hapusPengecoh());

        lstPengecoh.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && lstPengecoh.getSelectedValue() != null) {
                txtInputPengecoh.setText(lstPengecoh.getSelectedValue());
            }
        });

        cmbFilterKat.addActionListener(e -> { if (!sedangInisialisasi) muatTabel(); });
        cmbFilterTingkat.addActionListener(e -> { if (!sedangInisialisasi) muatTabel(); });

        txtCariNama.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { muatTabel(); }
            @Override public void removeUpdate(DocumentEvent e) { muatTabel(); }
            @Override public void changedUpdate(DocumentEvent e) { muatTabel(); }
        });

        tblRambu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblRambu.getSelectedRow();
                if (row >= 0 && row < daftarRambu.size()) {
                    dipilih = daftarRambu.get(tblRambu.convertRowIndexToModel(row));
                    isiFormDariRambu(dipilih);
                }
            }
        });
    }

    private void isiFormDariRambu(Rambu r) {
        txtIdRambu.setText(String.valueOf(r.getIdRambu()));
        txtNamaRambu.setText(r.getNamaRambu());
        cmbKategori.setSelectedItem(r.getNamaKategori());
        cmbTingkat.setSelectedItem(r.getNamaTingkat());
        txtArtiRambu.setText(r.getArtiRambu());
        txtPenjelasan.setText(r.getPenjelasan());
        txtBerkasGambar.setText(r.getBerkasGambar());
        chkAktif.setSelected(r.isAktif());
        tampilkanPratinjau(r.getBerkasGambar());

        modelPengecoh.clear();
        for (PengecohRambu p : r.getDaftarPengecoh()) {
            modelPengecoh.addElement(p.getTeksPengecoh());
        }
        txtInputPengecoh.setText("");
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void muatTabel() {
        DefaultTableModel model = (DefaultTableModel) tblRambu.getModel();
        model.setRowCount(0);

        Integer idKat = null;
        int idxKat = cmbFilterKat.getSelectedIndex();
        if (idxKat > 0 && idxKat - 1 < daftarKategori.size()) {
            idKat = daftarKategori.get(idxKat - 1).getIdKategori();
        }
        Integer idTkt = null;
        int idxTkt = cmbFilterTingkat.getSelectedIndex();
        if (idxTkt > 0 && idxTkt - 1 < daftarTingkat.size()) {
            idTkt = daftarTingkat.get(idxTkt - 1).getIdTingkat();
        }

        try {
            daftarRambu = rambuDao.cari(txtCariNama.getText(), idKat, idTkt);
            for (Rambu r : daftarRambu) {
                model.addRow(new Object[] {
                    r.getIdRambu(),
                    r.getNamaRambu(),
                    r.getNamaKategori(),
                    r.getNamaTingkat(),
                    r.isAktif() ? "Aktif" : "Nonaktif",
                    r.getNamaPenambah() != null ? r.getNamaPenambah() : "Staf IT"
                });
            }
        } catch (SQLException ex) {
            daftarRambu = new ArrayList<>();
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Memuat Rambu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kosongkan() {
        dipilih = null;
        txtIdRambu.setText("(Otomatis)");
        txtNamaRambu.setText("");
        txtArtiRambu.setText("");
        txtPenjelasan.setText("");
        txtBerkasGambar.setText("gambar_rambu/rambu_peringatan_hati_hati.png");
        chkAktif.setSelected(true);
        modelPengecoh.clear();
        txtInputPengecoh.setText("");
        tampilkanPratinjau(txtBerkasGambar.getText());
        tblRambu.clearSelection();
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void tampilkanPratinjau(String path) {
        ImageIcon ikon = GambarUtil.muatIkon(path, 78, 78);
        if (ikon != null) {
            lblImgPreview.setIcon(ikon);
            lblImgPreview.setText("");
        } else {
            lblImgPreview.setIcon(null);
            lblImgPreview.setText("[Gambar Tidak Ditemukan]");
        }
    }

    private void pilihGambar() {
        File dirAwal = new File(GambarUtil.FOLDER_GAMBAR);
        JFileChooser fc = dirAwal.exists() ? new JFileChooser(dirAwal) : new JFileChooser();
        fc.setDialogTitle("Pilih Berkas Gambar Rambu");
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Gambar (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            txtBerkasGambar.setText(f.getAbsolutePath());
            tampilkanPratinjau(f.getAbsolutePath());
        }
    }

    private void tambahPengecoh() {
        String teks = txtInputPengecoh.getText().trim();
        if (Validasi.kosong(teks)) {
            JOptionPane.showMessageDialog(this, "Masukkan teks pilihan pengecoh terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (teks.equalsIgnoreCase(txtArtiRambu.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Teks pengecoh tidak boleh sama dengan arti rambu yang benar.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (int i = 0; i < modelPengecoh.size(); i++) {
            if (modelPengecoh.get(i).equalsIgnoreCase(teks)) {
                JOptionPane.showMessageDialog(this, "Pengecoh tersebut sudah ada di daftar.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        modelPengecoh.addElement(teks);
        txtInputPengecoh.setText("");
    }

    private void ubahPengecoh() {
        int idx = lstPengecoh.getSelectedIndex();
        String teks = txtInputPengecoh.getText().trim();
        if (idx < 0 || Validasi.kosong(teks)) {
            JOptionPane.showMessageDialog(this, "Pilih item pengecoh di daftar dan isi teks perubahannya.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (teks.equalsIgnoreCase(txtArtiRambu.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Teks pengecoh tidak boleh sama dengan arti rambu yang benar.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (int i = 0; i < modelPengecoh.size(); i++) {
            if (i != idx && modelPengecoh.get(i).equalsIgnoreCase(teks)) {
                JOptionPane.showMessageDialog(this, "Pengecoh tersebut sudah ada di daftar.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        modelPengecoh.set(idx, teks);
        txtInputPengecoh.setText("");
    }

    private void hapusPengecoh() {
        int idx = lstPengecoh.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item pengecoh yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        modelPengecoh.remove(idx);
        txtInputPengecoh.setText("");
    }

    private void simpan(boolean modeUbah) {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang berhak mengelola data rambu.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNamaRambu.getText().trim();
        String arti = txtArtiRambu.getText().trim();
        String penj = txtPenjelasan.getText().trim();
        String gbr = txtBerkasGambar.getText().trim();

        if (Validasi.kosong(nama) || Validasi.kosong(arti) || Validasi.kosong(penj) || Validasi.kosong(gbr)) {
            JOptionPane.showMessageDialog(this, "Nama rambu, arti, penjelasan, dan berkas gambar wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (modelPengecoh.size() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Setiap rambu wajib memiliki minimal 3 pilihan pengecoh agar tersedia 4 opsi jawaban.",
                    "Validasi Pengecoh", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idxKat = cmbKategori.getSelectedIndex();
        int idxTkt = cmbTingkat.getSelectedIndex();
        if (idxKat < 0 || idxTkt < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan tingkat kesulitan.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> pengecohList = new ArrayList<>();
        for (int i = 0; i < modelPengecoh.size(); i++) {
            pengecohList.add(modelPengecoh.get(i));
        }

        try {
            // Salin gambar baru secara permanen ke folder gambar_rambu/ (KF-04)
            String pathRelatif = GambarUtil.salinKeFolderAplikasi(gbr);

            Rambu r = modeUbah ? dipilih : new Rambu();
            if (modeUbah && r == null) {
                JOptionPane.showMessageDialog(this, "Pilih data rambu dari tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            r.setNamaRambu(nama);
            r.setIdKategori(daftarKategori.get(idxKat).getIdKategori());
            r.setIdTingkat(daftarTingkat.get(idxTkt).getIdTingkat());
            r.setArtiRambu(arti);
            r.setPenjelasan(penj);
            r.setBerkasGambar(pathRelatif);
            r.setAktif(chkAktif.isSelected());
            r.setDitambahkanOleh(Sesi.getPengguna() != null ? Sesi.getPengguna().getIdPengguna() : 1);

            if (modeUbah) {
                rambuDao.ubah(r, pengecohList);
                JOptionPane.showMessageDialog(this, "Data rambu dan pengecoh berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                rambuDao.tambah(r, pengecohList);
                JOptionPane.showMessageDialog(this, "Data rambu baru beserta pengecoh berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            }
            muatTabel();
            kosongkan();
        } catch (IOException ioEx) {
            JOptionPane.showMessageDialog(this, "Gagal menyalin berkas gambar: " + ioEx.getMessage(), "Kesalahan Berkas", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (!Sesi.isStafIT() || dipilih == null) {
            return;
        }
        try {
            if (rambuDao.sudahDipakaiDiSesi(dipilih.getIdRambu())) {
                int j = JOptionPane.showConfirmDialog(this,
                        "Rambu \"" + dipilih.getNamaRambu() + "\" sudah pernah dimainkan sehingga tidak dapat dihapus permanen.\n"
                        + "Nonaktifkan rambu ini agar tidak muncul lagi di permainan?",
                        "Rambu Sudah Dipakai (Soft Delete)", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (j == JOptionPane.YES_OPTION) {
                    rambuDao.nonaktifkan(dipilih.getIdRambu());
                    JOptionPane.showMessageDialog(this, "Rambu berhasil dinonaktifkan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                    muatTabel();
                    kosongkan();
                }
                return;
            }
            int j = JOptionPane.showConfirmDialog(this,
                    "Hapus rambu \"" + dipilih.getNamaRambu() + "\" beserta semua pengecohnya?\nData yang dihapus tidak dapat dikembalikan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (j != JOptionPane.YES_OPTION) return;
            rambuDao.hapus(dipilih.getIdRambu());
            JOptionPane.showMessageDialog(this, "Data rambu berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
        pnlIsianKiri = new javax.swing.JPanel();
        lblIdRambu = new javax.swing.JLabel();
        txtIdRambu = new javax.swing.JTextField();
        lblNamaRambu = new javax.swing.JLabel();
        txtNamaRambu = new javax.swing.JTextField();
        lblKategori = new javax.swing.JLabel();
        cmbKategori = new javax.swing.JComboBox<>();
        lblTingkat = new javax.swing.JLabel();
        cmbTingkat = new javax.swing.JComboBox<>();
        lblArti = new javax.swing.JLabel();
        txtArtiRambu = new javax.swing.JTextField();
        lblPenjelasan = new javax.swing.JLabel();
        txtPenjelasan = new javax.swing.JTextField();
        lblGambar = new javax.swing.JLabel();
        txtBerkasGambar = new javax.swing.JTextField();
        btnPilihGambar = new javax.swing.JButton();
        pnlPratinjauGambar = new javax.swing.JPanel();
        lblImgPreview = new javax.swing.JLabel();
        chkAktif = new javax.swing.JCheckBox();
        pnlPengecohKanan = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstPengecoh = new javax.swing.JList<>();
        lblInputPengecoh = new javax.swing.JLabel();
        txtInputPengecoh = new javax.swing.JTextField();
        btnTambahPengecoh = new javax.swing.JButton();
        btnUbahPengecoh = new javax.swing.JButton();
        btnHapusPengecoh = new javax.swing.JButton();
        btnTambah = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        pnlFilter = new javax.swing.JPanel();
        lblCariNama = new javax.swing.JLabel();
        txtCariNama = new javax.swing.JTextField();
        lblFilterKat = new javax.swing.JLabel();
        cmbFilterKat = new javax.swing.JComboBox<>();
        lblFilterTingkat = new javax.swing.JLabel();
        cmbFilterTingkat = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblRambu = new javax.swing.JTable();
        lblPetunjukTabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pengelolaan Data Rambu Lalu Lintas");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Pengelolaan Master Data Rambu Lalu Lintas");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(251, 191, 36));
        lblSub.setText("Kelola data rambu, gambar, jawaban benar, penjelasan, dan pilihan pengecoh");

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
                .addGap(14, 14, 14)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSub)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlIsianKiri.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Informasi Rambu", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 59, 111))); // NOI18N

        lblIdRambu.setText("ID Rambu");

        txtIdRambu.setEditable(false);

        lblNamaRambu.setText("Nama Rambu *");

        lblKategori.setText("Kategori *");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Peringatan", "Larangan", "Perintah", "Petunjuk" }));

        lblTingkat.setText("Tingkat *");

        cmbTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mudah", "Sedang", "Sulit" }));

        lblArti.setText("Arti / Benar *");

        lblPenjelasan.setText("Penjelasan *");

        lblGambar.setText("Berkas Gambar");

        btnPilihGambar.setText("Pilih Gambar...");
        btnPilihGambar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        pnlPratinjauGambar.setBackground(new java.awt.Color(248, 245, 241));
        pnlPratinjauGambar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 203, 203)));
        pnlPratinjauGambar.setLayout(new java.awt.BorderLayout());

        lblImgPreview.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblImgPreview.setText("[Pratinjau]");
        pnlPratinjauGambar.add(lblImgPreview, java.awt.BorderLayout.CENTER);

        chkAktif.setSelected(true);
        chkAktif.setText("Aktif (Tampilkan dalam Game)");

        javax.swing.GroupLayout pnlIsianKiriLayout = new javax.swing.GroupLayout(pnlIsianKiri);
        pnlIsianKiri.setLayout(pnlIsianKiriLayout);
        pnlIsianKiriLayout.setHorizontalGroup(
            pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                        .addComponent(lblGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                                .addComponent(txtBerkasGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnPilihGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                                .addComponent(pnlPratinjauGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(chkAktif))))
                    .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                        .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblIdRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblArti, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPenjelasan, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                                .addComponent(txtIdRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblNamaRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtNamaRambu, javax.swing.GroupLayout.DEFAULT_SIZE, 232, Short.MAX_VALUE))
                            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                                .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbTingkat, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(txtArtiRambu)
                            .addComponent(txtPenjelasan))))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        pnlIsianKiriLayout.setVerticalGroup(
            pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIsianKiriLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdRambu)
                    .addComponent(txtIdRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNamaRambu)
                    .addComponent(txtNamaRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategori)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTingkat)
                    .addComponent(cmbTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblArti)
                    .addComponent(txtArtiRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPenjelasan)
                    .addComponent(txtPenjelasan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGambar)
                    .addComponent(txtBerkasGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPilihGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlIsianKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlPratinjauGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkAktif))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlPengecohKanan.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Pilihan Pengecoh (Minimal 3 Pengecoh)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 59, 111))); // NOI18N

        lstPengecoh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lstPengecoh.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "teks pengecoh 1", "teks pengecoh 2", "teks pengecoh 3" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(lstPengecoh);

        lblInputPengecoh.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblInputPengecoh.setText("Teks Pengecoh Baru / Diedit:");

        txtInputPengecoh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnTambahPengecoh.setText("Tambah");

        btnUbahPengecoh.setText("Ubah");

        btnHapusPengecoh.setText("Hapus");

        javax.swing.GroupLayout pnlPengecohKananLayout = new javax.swing.GroupLayout(pnlPengecohKanan);
        pnlPengecohKanan.setLayout(pnlPengecohKananLayout);
        pnlPengecohKananLayout.setHorizontalGroup(
            pnlPengecohKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPengecohKananLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPengecohKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addGroup(pnlPengecohKananLayout.createSequentialGroup()
                        .addComponent(btnTambahPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbahPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusPengecoh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(txtInputPengecoh)
                    .addGroup(pnlPengecohKananLayout.createSequentialGroup()
                        .addComponent(lblInputPengecoh)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        pnlPengecohKananLayout.setVerticalGroup(
            pnlPengecohKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPengecohKananLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblInputPengecoh)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtInputPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlPengecohKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbahPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusPengecoh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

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
        btnHapus.setText("Hapus/Nonaktifkan");
        btnHapus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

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

        pnlFilter.setBackground(new java.awt.Color(241, 245, 248));

        lblCariNama.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCariNama.setText("Cari Rambu:");

        lblFilterKat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFilterKat.setText("Kategori:");

        cmbFilterKat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Peringatan", "Larangan", "Perintah", "Petunjuk" }));

        lblFilterTingkat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFilterTingkat.setText("Tingkat:");

        cmbFilterTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Mudah", "Sedang", "Sulit" }));

        javax.swing.GroupLayout pnlFilterLayout = new javax.swing.GroupLayout(pnlFilter);
        pnlFilter.setLayout(pnlFilterLayout);
        pnlFilterLayout.setHorizontalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblCariNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtCariNama, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblFilterKat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cmbFilterKat, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblFilterTingkat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cmbFilterTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );
        pnlFilterLayout.setVerticalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCariNama)
                    .addComponent(txtCariNama, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterKat)
                    .addComponent(cmbFilterKat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterTingkat)
                    .addComponent(cmbFilterTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        tblRambu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRambu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama Rambu", "Kategori", "Tingkat", "Aktif", "Ditambahkan Oleh"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        tblRambu.setRowHeight(26);
        jScrollPane2.setViewportView(tblRambu);

        lblPetunjukTabel.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblPetunjukTabel.setForeground(new java.awt.Color(71, 85, 100));
        lblPetunjukTabel.setText("(Tabel: Klik baris untuk mengisi isian di atas, memuat pilihan pengecoh, dan menampilkan pratinjau gambar)");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addComponent(pnlFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlIsianKiri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlPengecohKanan, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblPetunjukTabel))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlIsianKiri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlPengecohKanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPetunjukTabel)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnHapusPengecoh;
    private javax.swing.JButton btnPilihGambar;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTambahPengecoh;
    private javax.swing.JButton btnTutup;
    private javax.swing.JButton btnUbah;
    private javax.swing.JButton btnUbahPengecoh;
    private javax.swing.JCheckBox chkAktif;
    private javax.swing.JComboBox<String> cmbFilterKat;
    private javax.swing.JComboBox<String> cmbFilterTingkat;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbTingkat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblArti;
    private javax.swing.JLabel lblCariNama;
    private javax.swing.JLabel lblFilterKat;
    private javax.swing.JLabel lblFilterTingkat;
    private javax.swing.JLabel lblGambar;
    private javax.swing.JLabel lblIdRambu;
    private javax.swing.JLabel lblImgPreview;
    private javax.swing.JLabel lblInputPengecoh;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblNamaRambu;
    private javax.swing.JLabel lblPenjelasan;
    private javax.swing.JLabel lblPetunjukTabel;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTingkat;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JList<String> lstPengecoh;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIsianKiri;
    private javax.swing.JPanel pnlPengecohKanan;
    private javax.swing.JPanel pnlPratinjauGambar;
    private javax.swing.JTable tblRambu;
    private javax.swing.JTextField txtArtiRambu;
    private javax.swing.JTextField txtBerkasGambar;
    private javax.swing.JTextField txtCariNama;
    private javax.swing.JTextField txtIdRambu;
    private javax.swing.JTextField txtInputPengecoh;
    private javax.swing.JTextField txtNamaRambu;
    private javax.swing.JTextField txtPenjelasan;
    // End of variables declaration//GEN-END:variables
}
