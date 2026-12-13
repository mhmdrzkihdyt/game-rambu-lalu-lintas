package project_pemrograman_desktop.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;

/**
 * Dashboard Staf IT dengan ringkasan data dari MySQL dan pembatasan hak akses menu (KF-09).
 */
public class FrmDashboardStafIT extends javax.swing.JFrame {

    private final SesiDao sesiDao = new SesiDao();
    private final RambuDao rambuDao = new RambuDao();
    private final TingkatDao tingkatDao = new TingkatDao();

    static {
        TampilanUtil.initTema();
    }

    public FrmDashboardStafIT() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 1024, 680);
        aturTampilan();
        terapkanHakAkses();
        pasangEvent();
        muatRingkasan();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        javax.swing.Icon svgDash = TampilanUtil.ikonSvg("gambar_rambu/emblem_rambu.svg", 40);
        if (svgDash != null) {
            lblDashboardTitle.setIcon(svgDash);
            lblDashboardTitle.setIconTextGap(12);
        } else {
            TampilanUtil.hiasLabelIkon(lblDashboardTitle, FontAwesomeSolid.SHIELD_ALT, 26, TampilanUtil.KUNING_CERAH);
        }
        TampilanUtil.hiasLabelIkon(lblJudulRingkasan, FontAwesomeSolid.CHART_BAR, 18, TampilanUtil.NAVY);
        TampilanUtil.hiasKartuElevasi(pnlCardRambu, Color.WHITE, TampilanUtil.BIRU_CERAH, 22, 14, 16);
        TampilanUtil.hiasKartuElevasi(pnlCardPemain, Color.WHITE, TampilanUtil.HIJAU_TUA, 22, 14, 16);
        TampilanUtil.hiasKartuElevasi(pnlCardSesi, Color.WHITE, TampilanUtil.KUNING, 22, 14, 16);
        TampilanUtil.hiasKartuElevasi(pnlTabelTingkat, Color.WHITE, TampilanUtil.NAVY, 20, 10, 14);
        TampilanUtil.hiasLabelIkon(lblTtlRambu, FontAwesomeSolid.TRAFFIC_LIGHT, 16, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasLabelIkon(lblTtlPemain, FontAwesomeSolid.USERS, 16, TampilanUtil.HIJAU_TUA);
        lblTtlPemain.setPreferredSize(new java.awt.Dimension(225, 22));
        TampilanUtil.hiasLabelIkon(lblTtlSesi, FontAwesomeSolid.GAMEPAD, 16, TampilanUtil.KUNING);
        lblValRambu.setForeground(TampilanUtil.BIRU_CERAH);
        lblValPemain.setForeground(TampilanUtil.HIJAU_TUA);
        lblValSesi.setForeground(new Color(217, 119, 6));
        TampilanUtil.hiasLabelIkon(lblCatatanTingkat, FontAwesomeSolid.INFO_CIRCLE, 14, TampilanUtil.BIRU_CERAH);
        lblCatatanTingkat.setPreferredSize(new java.awt.Dimension(720, 20));
        TampilanUtil.hiasLabelIkon(lblStatusUser, FontAwesomeSolid.USER_SHIELD, 13, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblStatusApp, FontAwesomeSolid.SHIELD_ALT, 13, TampilanUtil.BIRU_CERAH);
        lblStatusApp.setPreferredSize(new java.awt.Dimension(290, 20));

        pnlCardRambu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlCardPemain.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlCardSesi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlCardRambu.setToolTipText("Klik untuk membuka Data Rambu Lalu Lintas");
        pnlCardPemain.setToolTipText("Klik untuk membuka Data Akun Pemain");
        pnlCardSesi.setToolTipText("Klik untuk membuka Halaman Laporan");

        menuBerkas.setIcon(TampilanUtil.ikon(FontAwesomeSolid.FOLDER_OPEN, 14, TampilanUtil.NAVY));
        menuDataMaster.setIcon(TampilanUtil.ikon(FontAwesomeSolid.SLIDERS_H, 14, TampilanUtil.NAVY));
        menuLaporan.setIcon(TampilanUtil.ikon(FontAwesomeSolid.CHART_BAR, 14, TampilanUtil.NAVY));
        menuItemKeluar.setIcon(TampilanUtil.ikon(FontAwesomeSolid.SIGN_OUT_ALT, 14, TampilanUtil.MERAH));
        menuItemKategori.setIcon(TampilanUtil.ikon(FontAwesomeSolid.TAGS, 14, TampilanUtil.BIRU_CERAH));
        menuItemRambu.setIcon(TampilanUtil.ikon(FontAwesomeSolid.TRAFFIC_LIGHT, 14, TampilanUtil.BIRU_CERAH));
        menuItemAkunPemain.setIcon(TampilanUtil.ikon(FontAwesomeSolid.USERS, 14, TampilanUtil.HIJAU));
        menuItemTingkat.setIcon(TampilanUtil.ikon(FontAwesomeSolid.SLIDERS_H, 14, TampilanUtil.KUNING));
        menuItemLaporan.setIcon(TampilanUtil.ikon(FontAwesomeSolid.FILE_PDF, 14, TampilanUtil.MERAH));
        TampilanUtil.hiasTabel(tblRingkasanTingkat);
    }

    private void terapkanHakAkses() {
        boolean isStaf = Sesi.isStafIT();
        menuDataMaster.setEnabled(isStaf);
        menuLaporan.setEnabled(isStaf);
        if (Sesi.getPengguna() != null) {
            lblStatusUser.setText("Pengguna aktif: " + Sesi.getPengguna().getNamaLengkap()
                    + " (" + Sesi.getPengguna().getPeran() + ")");
        }
    }

    private void bukaAnak(JFrame form) {
        if (!Sesi.isStafIT()) {
            JOptionPane.showMessageDialog(this, "Hanya Staf IT yang berhak mengakses menu ini.",
                    "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        form.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                muatRingkasan();
            }
        });
        form.setVisible(true);
    }

    private void pasangEvent() {
        menuItemKategori.addActionListener(e -> bukaAnak(new FrmKategori()));
        menuItemRambu.addActionListener(e -> bukaAnak(new FrmRambu()));
        menuItemAkunPemain.addActionListener(e -> bukaAnak(new FrmAkunPemain()));
        menuItemTingkat.addActionListener(e -> bukaAnak(new FrmTingkat()));
        menuItemLaporan.addActionListener(e -> bukaAnak(new FrmLaporan()));
        pnlCardRambu.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { bukaAnak(new FrmRambu()); }
        });
        pnlCardPemain.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { bukaAnak(new FrmAkunPemain()); }
        });
        pnlCardSesi.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { bukaAnak(new FrmLaporan()); }
        });
        menuItemKeluar.addActionListener(e -> {
            int j = JOptionPane.showConfirmDialog(this, "Keluar dari sesi Staf IT?",
                    "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
            if (j == JOptionPane.YES_OPTION) {
                Sesi.keluar();
                new FrmLogin().setVisible(true);
                dispose();
            }
        });
    }

    public final void muatRingkasan() {
        try {
            SesiDao.RingkasanDashboard ringkasan = sesiDao.ringkasanDashboard();
            lblValRambu.setText(String.valueOf(ringkasan.totalRambuAktif));
            lblValPemain.setText(String.valueOf(ringkasan.totalPemain));
            lblValSesi.setText(String.valueOf(ringkasan.totalSesi));

            Map<Integer, Integer> aktifPerTingkat = rambuDao.hitungAktifPerTingkat();
            List<TingkatKesulitan> daftarTingkat = tingkatDao.semua();

            DefaultTableModel model = (DefaultTableModel) tblRingkasanTingkat.getModel();
            model.setRowCount(0);
            for (TingkatKesulitan t : daftarTingkat) {
                int tersedia = aktifPerTingkat.getOrDefault(t.getIdTingkat(), 0);
                String status = tersedia >= t.getJumlahSoal() ? "Siap Dimainkan" : "Kurang " + (t.getJumlahSoal() - tersedia) + " Rambu";
                model.addRow(new Object[] {
                    t.getNamaTingkat(),
                    tersedia + " Rambu",
                    t.getJumlahSoal() + " Soal (" + t.getBatasWaktu() + " dtk, " + t.getJumlahNyawa() + " Nyawa)",
                    status
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Memuat Dashboard", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblDashboardTitle = new javax.swing.JLabel();
        lblDashboardSub = new javax.swing.JLabel();
        lblJudulRingkasan = new javax.swing.JLabel();
        pnlCardRambu = new javax.swing.JPanel();
        lblTtlRambu = new javax.swing.JLabel();
        lblValRambu = new javax.swing.JLabel();
        pnlCardPemain = new javax.swing.JPanel();
        lblTtlPemain = new javax.swing.JLabel();
        lblValPemain = new javax.swing.JLabel();
        pnlCardSesi = new javax.swing.JPanel();
        lblTtlSesi = new javax.swing.JLabel();
        lblValSesi = new javax.swing.JLabel();
        pnlTabelTingkat = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRingkasanTingkat = new javax.swing.JTable();
        lblCatatanTingkat = new javax.swing.JLabel();
        pnlStatus = new javax.swing.JPanel();
        lblStatusUser = new javax.swing.JLabel();
        lblStatusApp = new javax.swing.JLabel();
        menuBarUtama = new javax.swing.JMenuBar();
        menuBerkas = new javax.swing.JMenu();
        menuItemKeluar = new javax.swing.JMenuItem();
        menuDataMaster = new javax.swing.JMenu();
        menuItemKategori = new javax.swing.JMenuItem();
        menuItemRambu = new javax.swing.JMenuItem();
        menuItemAkunPemain = new javax.swing.JMenuItem();
        menuItemTingkat = new javax.swing.JMenuItem();
        menuLaporan = new javax.swing.JMenu();
        menuItemLaporan = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Game Rambu Lalu Lintas - Dashboard Staf IT");

        pnlHeader.setBackground(new java.awt.Color(27, 59, 111));

        lblDashboardTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblDashboardTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblDashboardTitle.setText("PANEL KENDALI & DASHBOARD STAF IT");

        lblDashboardSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDashboardSub.setForeground(new java.awt.Color(251, 191, 36));
        lblDashboardSub.setText("Pengelolaan data rambu, pemantauan pemain, tingkat kesulitan, dan rekapitulasi laporan");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDashboardSub)
                    .addComponent(lblDashboardTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblDashboardTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDashboardSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblJudulRingkasan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblJudulRingkasan.setForeground(new java.awt.Color(27, 59, 111));
        lblJudulRingkasan.setText("Ringkasan Statistik Sistem");

        pnlCardRambu.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardRambu.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblTtlRambu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlRambu.setForeground(new java.awt.Color(71, 85, 100));
        lblTtlRambu.setText("Rambu Aktif");

        lblValRambu.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblValRambu.setForeground(new java.awt.Color(37, 99, 235));
        lblValRambu.setText("11");

        javax.swing.GroupLayout pnlCardRambuLayout = new javax.swing.GroupLayout(pnlCardRambu);
        pnlCardRambu.setLayout(pnlCardRambuLayout);
        pnlCardRambuLayout.setHorizontalGroup(
            pnlCardRambuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardRambuLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlCardRambuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblValRambu, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTtlRambu))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        pnlCardRambuLayout.setVerticalGroup(
            pnlCardRambuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardRambuLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTtlRambu)
                .addGap(18, 18, 18)
                .addComponent(lblValRambu)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pnlCardPemain.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardPemain.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblTtlPemain.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlPemain.setForeground(new java.awt.Color(71, 85, 100));
        lblTtlPemain.setText("Pemain Terdaftar");

        lblValPemain.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblValPemain.setForeground(new java.awt.Color(245, 158, 11));
        lblValPemain.setText("3");

        javax.swing.GroupLayout pnlCardPemainLayout = new javax.swing.GroupLayout(pnlCardPemain);
        pnlCardPemain.setLayout(pnlCardPemainLayout);
        pnlCardPemainLayout.setHorizontalGroup(
            pnlCardPemainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardPemainLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlCardPemainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblValPemain, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTtlPemain))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        pnlCardPemainLayout.setVerticalGroup(
            pnlCardPemainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardPemainLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTtlPemain)
                .addGap(18, 18, 18)
                .addComponent(lblValPemain)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pnlCardSesi.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardSesi.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 232, 226), 1, true));

        lblTtlSesi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTtlSesi.setForeground(new java.awt.Color(71, 85, 100));
        lblTtlSesi.setText("Sesi Dimainkan");

        lblValSesi.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblValSesi.setForeground(new java.awt.Color(16, 185, 129));
        lblValSesi.setText("4");

        javax.swing.GroupLayout pnlCardSesiLayout = new javax.swing.GroupLayout(pnlCardSesi);
        pnlCardSesi.setLayout(pnlCardSesiLayout);
        pnlCardSesiLayout.setHorizontalGroup(
            pnlCardSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardSesiLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlCardSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblValSesi, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTtlSesi))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        pnlCardSesiLayout.setVerticalGroup(
            pnlCardSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardSesiLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTtlSesi)
                .addGap(18, 18, 18)
                .addComponent(lblValSesi)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pnlTabelTingkat.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelTingkat.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Status Rambu Aktif per Tingkat Kesulitan", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(27, 59, 111))); // NOI18N

        tblRingkasanTingkat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRingkasanTingkat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Mudah", "6 rambu", "10 soal", "Siap dimainkan"},
                {"Sedang", "4 rambu", "15 soal", "Perlu penambahan rambu"},
                {"Sulit", "1 rambu", "20 soal", "Perlu penambahan rambu"}
            },
            new String [] {
                "Tingkat Kesulitan", "Jumlah Rambu Aktif", "Syarat Soal per Sesi", "Status Kesiapan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRingkasanTingkat.setRowHeight(26);
        jScrollPane1.setViewportView(tblRingkasanTingkat);

        lblCatatanTingkat.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblCatatanTingkat.setForeground(new java.awt.Color(220, 38, 38));
        lblCatatanTingkat.setText("Catatan: Tingkat siap dimainkan jika jumlah rambu aktif mencukupi syarat soal per sesi (kelola di Data Master -> Rambu).");

        javax.swing.GroupLayout pnlTabelTingkatLayout = new javax.swing.GroupLayout(pnlTabelTingkat);
        pnlTabelTingkat.setLayout(pnlTabelTingkatLayout);
        pnlTabelTingkatLayout.setHorizontalGroup(
            pnlTabelTingkatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelTingkatLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTabelTingkatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(pnlTabelTingkatLayout.createSequentialGroup()
                        .addComponent(lblCatatanTingkat)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        pnlTabelTingkatLayout.setVerticalGroup(
            pnlTabelTingkatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelTingkatLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCatatanTingkat)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlStatus.setBackground(new java.awt.Color(241, 245, 248));
        pnlStatus.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(203, 232, 226)));

        lblStatusUser.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusUser.setText("Pengguna: staf.it | Peran: Staf IT (Administrator)");

        lblStatusApp.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusApp.setForeground(new java.awt.Color(71, 85, 100));
        lblStatusApp.setText("Game Edukasi Rambu-Rambu Lalu Lintas");

        javax.swing.GroupLayout pnlStatusLayout = new javax.swing.GroupLayout(pnlStatus);
        pnlStatus.setLayout(pnlStatusLayout);
        pnlStatusLayout.setHorizontalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblStatusUser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStatusApp)
                .addGap(20, 20, 20))
        );
        pnlStatusLayout.setVerticalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatusUser)
                    .addComponent(lblStatusApp))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        menuBerkas.setText("Berkas");

        menuItemKeluar.setText("Keluar / Logout");
        menuBerkas.add(menuItemKeluar);

        menuBarUtama.add(menuBerkas);

        menuDataMaster.setText("Data Master");

        menuItemKategori.setText("Data Kategori Rambu");
        menuDataMaster.add(menuItemKategori);

        menuItemRambu.setText("Data Rambu Lalu Lintas");
        menuDataMaster.add(menuItemRambu);

        menuItemAkunPemain.setText("Data Akun Pemain");
        menuDataMaster.add(menuItemAkunPemain);

        menuItemTingkat.setText("Pengaturan Tingkat Kesulitan");
        menuDataMaster.add(menuItemTingkat);

        menuBarUtama.add(menuDataMaster);

        menuLaporan.setText("Laporan");

        menuItemLaporan.setText("Buka Halaman Laporan");
        menuLaporan.add(menuItemLaporan);

        menuBarUtama.add(menuLaporan);

        setJMenuBar(menuBarUtama);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulRingkasan)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlCardRambu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(25, 25, 25)
                        .addComponent(pnlCardPemain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(25, 25, 25)
                        .addComponent(pnlCardSesi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(pnlTabelTingkat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(lblJudulRingkasan)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlCardRambu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlCardPemain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlCardSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addComponent(pnlTabelTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addComponent(pnlStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCatatanTingkat;
    private javax.swing.JLabel lblDashboardSub;
    private javax.swing.JLabel lblDashboardTitle;
    private javax.swing.JLabel lblJudulRingkasan;
    private javax.swing.JLabel lblStatusApp;
    private javax.swing.JLabel lblStatusUser;
    private javax.swing.JLabel lblTtlPemain;
    private javax.swing.JLabel lblTtlRambu;
    private javax.swing.JLabel lblTtlSesi;
    private javax.swing.JLabel lblValPemain;
    private javax.swing.JLabel lblValRambu;
    private javax.swing.JLabel lblValSesi;
    private javax.swing.JMenuBar menuBarUtama;
    private javax.swing.JMenu menuBerkas;
    private javax.swing.JMenu menuDataMaster;
    private javax.swing.JMenuItem menuItemAkunPemain;
    private javax.swing.JMenuItem menuItemKategori;
    private javax.swing.JMenuItem menuItemKeluar;
    private javax.swing.JMenuItem menuItemLaporan;
    private javax.swing.JMenuItem menuItemRambu;
    private javax.swing.JMenuItem menuItemTingkat;
    private javax.swing.JMenu menuLaporan;
    private javax.swing.JPanel pnlCardPemain;
    private javax.swing.JPanel pnlCardRambu;
    private javax.swing.JPanel pnlCardSesi;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlTabelTingkat;
    private javax.swing.JTable tblRingkasanTingkat;
    // End of variables declaration//GEN-END:variables
}
