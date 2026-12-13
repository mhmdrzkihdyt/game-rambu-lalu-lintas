package project_pemrograman_desktop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import project_pemrograman_desktop.dao.RambuDao;
import project_pemrograman_desktop.dao.SesiDao;
import project_pemrograman_desktop.dao.TingkatDao;
import project_pemrograman_desktop.model.Pemain;
import project_pemrograman_desktop.model.TingkatKesulitan;
import project_pemrograman_desktop.util.Koneksi;
import project_pemrograman_desktop.util.Sesi;
import project_pemrograman_desktop.util.TampilanUtil;

/**
 * Halaman Utama Pemain dengan tiga menu utama: Mulai Bermain, Riwayat Permainan, dan Keluar (KF-10).
 * Pemilihan kategori tingkat kesulitan dimunculkan dalam dialog modal saat menekan Mulai Bermain.
 */
public class FrmUtamaPemain extends javax.swing.JFrame {

    private final TingkatDao tingkatDao = new TingkatDao();
    private final RambuDao rambuDao = new RambuDao();
    private final SesiDao sesiDao = new SesiDao();
    private List<TingkatKesulitan> daftarTingkat = new ArrayList<>();

    static {
        TampilanUtil.initTema();
    }

    public FrmUtamaPemain() {
        initComponents();
        TampilanUtil.aturFullscreen(this, 980, 620);
        aturTampilan();
        muatDataPemain();
        pasangEvent();
    }

    private void aturTampilan() {
        if (getContentPane() instanceof javax.swing.JPanel panel) {
            TampilanUtil.hiasLatarCeria(panel);
        }
        TampilanUtil.hiasHeaderModern(pnlHeader);
        javax.swing.Icon svgUtama = TampilanUtil.ikonSvg("gambar_rambu/emblem_rambu.svg", 40);
        if (svgUtama != null) {
            lblHeaderTitle.setIcon(svgUtama);
            lblHeaderTitle.setIconTextGap(12);
        } else {
            TampilanUtil.hiasLabelIkon(lblHeaderTitle, FontAwesomeSolid.TRAFFIC_LIGHT, 26, TampilanUtil.KUNING_CERAH);
        }
        TampilanUtil.hiasLabelIkon(lblSapaan, FontAwesomeSolid.GAMEPAD, 28, TampilanUtil.BIRU_CERAH);
        TampilanUtil.hiasLabelIkon(lblStatusPemain, FontAwesomeSolid.USER_CIRCLE, 15, TampilanUtil.NAVY);
        TampilanUtil.hiasLabelIkon(lblStatusApp, FontAwesomeSolid.SHIELD_ALT, 15, TampilanUtil.KUNING);

        btnMulaiBermain.setVerticalTextPosition(SwingConstants.BOTTOM);
        btnMulaiBermain.setHorizontalTextPosition(SwingConstants.CENTER);
        btnMulaiBermain.setIconTextGap(14);
        TampilanUtil.hiasTombolHero(btnMulaiBermain, FontAwesomeSolid.PLAY_CIRCLE, 44,
                TampilanUtil.BIRU_CERAH, TampilanUtil.BIRU_TUA, Color.WHITE, TampilanUtil.KUNING_CERAH);

        btnRiwayatPermainan.setVerticalTextPosition(SwingConstants.BOTTOM);
        btnRiwayatPermainan.setHorizontalTextPosition(SwingConstants.CENTER);
        btnRiwayatPermainan.setIconTextGap(14);
        TampilanUtil.hiasTombolHero(btnRiwayatPermainan, FontAwesomeSolid.TROPHY, 44,
                Color.WHITE, TampilanUtil.GARIS_HALUS, TampilanUtil.NAVY, TampilanUtil.KUNING);

        btnKeluar.setVerticalTextPosition(SwingConstants.BOTTOM);
        btnKeluar.setHorizontalTextPosition(SwingConstants.CENTER);
        btnKeluar.setIconTextGap(14);
        TampilanUtil.hiasTombolHero(btnKeluar, FontAwesomeSolid.SIGN_OUT_ALT, 44,
                Color.WHITE, TampilanUtil.GARIS_HALUS, TampilanUtil.NAVY, new Color(220, 38, 38));
    }

    private void muatDataPemain() {
        Pemain pm = Sesi.getPemain();
        String nama = Sesi.getPengguna() != null ? Sesi.getPengguna().getNamaLengkap() : "Pemain";
        String kelompok = (pm != null && pm.getKelas() != null && !pm.getKelas().trim().isEmpty())
                ? pm.getKelas().trim() : "Umum";
        lblSapaan.setText("Halo, " + nama + "!");
        lblStatusPemain.setText("Pemain: " + nama + " | Kelompok: " + kelompok);

        try {
            if (pm != null) {
                SesiDao.RingkasanPemain rp = sesiDao.ringkasanPemain(pm.getIdPemain());
                lblStatusPemain.setText(String.format("Pemain: %s (%s) | Sesi: %d | Skor Tertinggi: %d",
                        nama, kelompok, rp.jumlahSesi, rp.skorTertinggi));
            }
            daftarTingkat = tingkatDao.semua();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Memuat Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasangEvent() {
        btnMulaiBermain.addActionListener(e -> bukaDialogPilihTingkat());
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

    /**
     * Menampilkan dialog pemilihan tingkat kesulitan ketika pemain menekan Mulai Bermain.
     */
    private void bukaDialogPilihTingkat() {
        try {
            daftarTingkat = tingkatDao.semua();
            if (daftarTingkat.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Data tingkat kesulitan belum tersedia. Hubungi Staf IT.",
                        "Informasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Map<Integer, Integer> hitung = rambuDao.hitungAktifPerTingkat();
            JDialog dlg = buatDialogPilihTingkat(hitung);
            dlg.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesan(ex),
                    "Gagal Memuat Tingkat Kesulitan", JOptionPane.ERROR_MESSAGE);
        }
    }

    JDialog buatDialogPilihTingkat(Map<Integer, Integer> hitung) {
        JDialog dlg = new JDialog(this, "Pilih Kategori Kesulitan", true);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dlg.setSize(580, 470);
        dlg.setMinimumSize(new Dimension(540, 440));
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        TampilanUtil.hiasLatarCeria(root);
        dlg.setContentPane(root);

        // Header modal
        JPanel hdr = new JPanel(new GridLayout(2, 1, 0, 3));
        TampilanUtil.hiasHeaderModern(hdr);
        hdr.setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 22));
        JLabel lblTtl = new JLabel("Pilih Kategori Kesulitan");
        lblTtl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTtl.setForeground(Color.WHITE);
        TampilanUtil.hiasLabelIkon(lblTtl, FontAwesomeSolid.SLIDERS_H, 20, TampilanUtil.KUNING_CERAH);
        JLabel lblSub = new JLabel("Tentukan tingkat tantangan sebelum permainan dimulai");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TampilanUtil.KUNING_CERAH);
        hdr.add(lblTtl);
        hdr.add(lblSub);
        root.add(hdr, BorderLayout.NORTH);

        // Daftar kartu pilihan tingkat
        JPanel listPanel = new JPanel(new GridLayout(0, 1, 0, 12));
        listPanel.setOpaque(false);
        listPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));

        ButtonGroup group = new ButtonGroup();
        List<JRadioButton> radios = new ArrayList<>();
        List<JPanel> cards = new ArrayList<>();

        Runnable perbaruiGayaKartu = () -> {
            for (int i = 0; i < cards.size(); i++) {
                boolean sel = radios.get(i).isSelected();
                Color bg = sel ? TampilanUtil.BIRU_MUDA : Color.WHITE;
                Color strip = sel ? TampilanUtil.BIRU_CERAH : TampilanUtil.GARIS_HALUS;
                TampilanUtil.hiasKartuElevasi(cards.get(i), bg, strip, 16, 10, 14);
            }
        };

        int defaultIdx = 0;
        for (int i = 0; i < daftarTingkat.size(); i++) {
            TingkatKesulitan t = daftarTingkat.get(i);
            int tersedia = hitung.getOrDefault(t.getIdTingkat(), 0);
            boolean siap = tersedia >= t.getJumlahSoal();

            JPanel card = new JPanel(new BorderLayout(10, 4));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JRadioButton rb = new JRadioButton("Tingkat " + t.getNamaTingkat());
            rb.setFont(new Font("Segoe UI", Font.BOLD, 15));
            rb.setForeground(TampilanUtil.NAVY);
            rb.setOpaque(false);
            rb.setContentAreaFilled(false);
            rb.setFocusPainted(false);
            rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (i == defaultIdx) {
                rb.setSelected(true);
            }
            group.add(rb);
            radios.add(rb);

            JLabel lblStatus = new JLabel(siap
                    ? "Siap (" + tersedia + "/" + t.getJumlahSoal() + " soal)"
                    : "Belum siap (" + tersedia + "/" + t.getJumlahSoal() + " soal)");
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblStatus.setForeground(siap ? TampilanUtil.HIJAU_TUA : new Color(220, 38, 38));
            TampilanUtil.hiasLabelIkon(lblStatus,
                    siap ? FontAwesomeSolid.CHECK_CIRCLE : FontAwesomeSolid.EXCLAMATION_CIRCLE,
                    14, siap ? TampilanUtil.HIJAU_TUA : new Color(220, 38, 38));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);
            topRow.add(rb, BorderLayout.WEST);
            topRow.add(lblStatus, BorderLayout.EAST);

            JLabel lblDetail = new JLabel(String.format(
                    "%d Soal  \u2022  %d dtk/soal  \u2022  %d Nyawa  \u2022  Maks %d poin/soal",
                    t.getJumlahSoal(), t.getBatasWaktu(), t.getJumlahNyawa(), t.getSkorPerSoal()));
            lblDetail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblDetail.setForeground(TampilanUtil.TEKS_MUTED);
            lblDetail.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 0));

            card.add(topRow, BorderLayout.NORTH);
            card.add(lblDetail, BorderLayout.CENTER);
            cards.add(card);

            rb.addActionListener(e -> perbaruiGayaKartu.run());
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rb.setSelected(true);
                    perbaruiGayaKartu.run();
                }
            });
            listPanel.add(card);
        }
        perbaruiGayaKartu.run();
        root.add(listPanel, BorderLayout.CENTER);

        // Bar tombol bawah
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 14));

        JButton btnBatalModal = new JButton("Batal");
        btnBatalModal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatalModal.setPreferredSize(new Dimension(115, 38));
        TampilanUtil.hiasTombolNetral(btnBatalModal, FontAwesomeSolid.TIMES);
        btnBatalModal.addActionListener(e -> dlg.dispose());

        JButton btnMulaiModal = new JButton("Mulai Permainan");
        btnMulaiModal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnMulaiModal.setPreferredSize(new Dimension(180, 38));
        TampilanUtil.hiasTombolPrimer(btnMulaiModal, FontAwesomeSolid.PLAY);
        btnMulaiModal.addActionListener(e -> {
            int selIdx = -1;
            for (int i = 0; i < radios.size(); i++) {
                if (radios.get(i).isSelected()) {
                    selIdx = i;
                    break;
                }
            }
            if (selIdx < 0 || selIdx >= daftarTingkat.size()) {
                return;
            }
            TingkatKesulitan t = daftarTingkat.get(selIdx);
            int tersedia = hitung.getOrDefault(t.getIdTingkat(), 0);
            if (tersedia < t.getJumlahSoal()) {
                JOptionPane.showMessageDialog(dlg,
                        "Jumlah rambu aktif untuk tingkat " + t.getNamaTingkat()
                        + " baru tersedia " + tersedia + " dari " + t.getJumlahSoal()
                        + " soal yang dibutuhkan. Hubungi Staf IT.",
                        "Bank Soal Belum Mencukupi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dlg.dispose();
            Sesi.setTingkatDipilih(t);
            new FrmPermainan(t).setVisible(true);
            FrmUtamaPemain.this.dispose();
        });

        footer.add(btnBatalModal);
        footer.add(btnMulaiModal);
        root.add(footer, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnMulaiModal);
        return dlg;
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
        btnKeluar = new javax.swing.JButton();
        pnlStatus = new javax.swing.JPanel();
        lblStatusPemain = new javax.swing.JLabel();
        lblStatusApp = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Game Rambu Lalu Lintas - Menu Pemain");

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

        lblSapaan.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSapaan.setForeground(new java.awt.Color(27, 59, 111));
        lblSapaan.setText("Halo, Pemain! Siap bermain?");

        btnMulaiBermain.setBackground(new java.awt.Color(37, 99, 235));
        btnMulaiBermain.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnMulaiBermain.setForeground(new java.awt.Color(255, 255, 255));
        btnMulaiBermain.setText("MULAI BERMAIN");
        btnMulaiBermain.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnRiwayatPermainan.setBackground(new java.awt.Color(255, 255, 255));
        btnRiwayatPermainan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRiwayatPermainan.setForeground(new java.awt.Color(27, 59, 111));
        btnRiwayatPermainan.setText("RIWAYAT PERMAINAN");
        btnRiwayatPermainan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(27, 59, 111), 2, true));
        btnRiwayatPermainan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnKeluar.setBackground(new java.awt.Color(255, 255, 255));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnKeluar.setForeground(new java.awt.Color(27, 59, 111));
        btnKeluar.setText("KELUAR");
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 2, true));
        btnKeluar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        pnlStatus.setBackground(new java.awt.Color(241, 245, 248));
        pnlStatus.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(203, 232, 226)));

        lblStatusPemain.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusPemain.setText("Pengguna aktif: Pemain");

        lblStatusApp.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatusApp.setForeground(new java.awt.Color(71, 85, 100));
        lblStatusApp.setText("Belajar & Bermain Mengenal Rambu Lalu Lintas");

        javax.swing.GroupLayout pnlStatusLayout = new javax.swing.GroupLayout(pnlStatus);
        pnlStatus.setLayout(pnlStatusLayout);
        pnlStatusLayout.setHorizontalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblStatusPemain)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStatusApp)
                .addGap(20, 20, 20))
        );
        pnlStatusLayout.setVerticalGroup(
            pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStatusLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatusPemain)
                    .addComponent(lblStatusApp))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSapaan)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnMulaiBermain, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addComponent(btnRiwayatPermainan, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(55, Short.MAX_VALUE)
                .addComponent(lblSapaan)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMulaiBermain, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRiwayatPermainan, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(pnlStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnMulaiBermain;
    private javax.swing.JButton btnRiwayatPermainan;
    private javax.swing.JLabel lblHeaderSub;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblSapaan;
    private javax.swing.JLabel lblStatusApp;
    private javax.swing.JLabel lblStatusPemain;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlStatus;
    // End of variables declaration//GEN-END:variables
}
