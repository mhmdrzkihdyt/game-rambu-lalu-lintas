package project_pemrograman_desktop.util;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.plaf.basic.BasicPanelUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

/**
 * Utilitas desain UI aplikasi desktop modern bergaya NetBeans dengan kedalaman visual
 * (gradient halus, bayangan berlapis, tepi bevel/glossy sehingga tidak datar),
 * dukungan ikon FlatLaf SVG + Ikonli FontAwesome5, serta kontrol sandi (show/hide password).
 */
public final class TampilanUtil {

    public static final Color NAVY         = new Color(23, 47, 95);     // #172F5F
    public static final Color BIRU_TUA     = new Color(30, 64, 175);    // #1E40AF
    public static final Color BIRU_CERAH   = new Color(37, 99, 235);    // #2563EB
    public static final Color BIRU_LANGIT  = new Color(14, 165, 233);   // #0EA5E9
    public static final Color BIRU_MUDA    = new Color(239, 246, 255);  // #EFF6FF
    public static final Color KUNING       = new Color(245, 158, 11);   // #F59E0B
    public static final Color KUNING_CERAH = new Color(251, 191, 36);   // #FBBF24
    public static final Color KUNING_MUDA  = new Color(254, 243, 199);  // #FEF3C7
    public static final Color HIJAU        = new Color(16, 185, 129);   // #10B981
    public static final Color HIJAU_TUA    = new Color(5, 150, 105);    // #059669
    public static final Color HIJAU_MUDA   = new Color(209, 250, 229);  // #D1FAE5
    public static final Color MERAH        = new Color(239, 68, 68);    // #EF4444
    public static final Color MERAH_MUDA   = new Color(254, 226, 226);  // #FEE2E2
    public static final Color UNGU         = new Color(124, 58, 237);   // #7C3AED
    public static final Color LATAR        = new Color(236, 243, 252);  // #ECF3FC
    public static final Color PUTIH        = Color.WHITE;
    public static final Color TEKS_UTAMA   = new Color(15, 23, 42);     // #0F172A
    public static final Color TEKS_MUTED   = new Color(71, 85, 105);    // #475569
    public static final Color GARIS_HALUS   = new Color(203, 213, 225);  // #CBD5E1
    public static final Color TEKS_NONAKTIF = new Color(148, 163, 184);  // #94A3B8
    public static final Color LATAR_NONAKTIF = new Color(241, 245, 249); // #F1F5F9

    public static final Color[] WARNA_OPSI = {
        new Color(37, 99, 235),   // A - Royal Blue
        new Color(2, 132, 199),   // B - Sky Blue
        new Color(13, 148, 136),  // C - Clean Teal
        new Color(79, 70, 229)    // D - Indigo
    };

    private static boolean temaTerpasang = false;

    private TampilanUtil() {
    }

    public static synchronized void initTema() {
        if (temaTerpasang) {
            return;
        }
        try {
            UIManager.put("Button.arc", 14);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("ScrollBar.width", 11);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.focusColor", BIRU_CERAH);
            UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));
            UIManager.put("PasswordField.margin", new Insets(6, 10, 6, 10));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", true);
            UIManager.put("Table.gridColor", new Color(226, 232, 240));
            UIManager.put("Table.intercellSpacing", new Dimension(1, 1));
            UIManager.put("MenuBar.background", Color.WHITE);
            UIManager.put("MenuItem.selectionBackground", BIRU_MUDA);
            UIManager.put("MenuItem.selectionForeground", NAVY);
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            FlatLightLaf.setup();
            temaTerpasang = true;
        } catch (Exception ignored) {
        }
    }

    public static void aturFullscreen(JFrame frame, int minLebar, int minHeight) {
        frame.setResizable(true);
        frame.setMinimumSize(new Dimension(minLebar, minHeight));
        Container cp = frame.getContentPane();
        cp.setBackground(LATAR);
        if (cp instanceof JPanel) {
            hiasLatarCeria((JPanel) cp);
        }
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public static void aturDialog(JDialog dialog, Component parent, int minLebar, int minHeight) {
        dialog.setResizable(true);
        dialog.setMinimumSize(new Dimension(minLebar, minHeight));
        dialog.getContentPane().setBackground(LATAR);
        dialog.setLocationRelativeTo(parent);
    }

    public static FontIcon ikon(FontAwesomeSolid kode, int ukuran, Color warna) {
        return FontIcon.of(kode, ukuran, warna);
    }

    /**
     * Memuat ikon vektor SVG menggunakan FlatLaf Extras (FlatSVGIcon).
     */
    public static Icon ikonSvg(String resourcePath, int ukuran) {
        try {
            return new FlatSVGIcon(resourcePath, ukuran, ukuran);
        } catch (Exception e) {
            return FontIcon.of(FontAwesomeSolid.TRAFFIC_LIGHT, ukuran, KUNING_CERAH);
        }
    }

    /**
     * Memasang tombol ikon Show / Hide Password di dalam sisi kanan JPasswordField
     * serta ikon kunci di sisi kiri (memanfaatkan FlatLaf leading/trailing component).
     */
    public static void hiasPassword(JPasswordField txt, String placeholder) {
        char defaultEcho = txt.getEchoChar() == 0 ? '\u2022' : txt.getEchoChar();
        txt.setEchoChar(defaultEcho);
        txt.putClientProperty("JTextField.placeholderText", placeholder);
        txt.putClientProperty("FlatLaf.style", "showRevealButton: false; arc: 12");

        JLabel lead = new JLabel(FontIcon.of(FontAwesomeSolid.LOCK, 14, TEKS_MUTED));
        lead.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        txt.putClientProperty("JTextField.leadingComponent", lead);

        JToggleButton btnMata = new JToggleButton();
        btnMata.setIcon(FontIcon.of(FontAwesomeSolid.EYE, 15, TEKS_MUTED));
        btnMata.setSelectedIcon(FontIcon.of(FontAwesomeSolid.EYE_SLASH, 15, BIRU_CERAH));
        btnMata.setToolTipText("Tampilkan / Sembunyikan Kata Sandi");
        btnMata.setFocusable(false);
        btnMata.setBorderPainted(false);
        btnMata.setContentAreaFilled(false);
        btnMata.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMata.setPreferredSize(new Dimension(32, 28));
        btnMata.addActionListener(e -> {
            if (btnMata.isSelected()) {
                txt.setEchoChar((char) 0);
            } else {
                txt.setEchoChar(defaultEcho);
            }
        });
        txt.putClientProperty("JTextField.trailingComponent", btnMata);
    }

    /**
     * Menghias JTextField dengan ikon pendukung di sisi kiri dan placeholder modern.
     */
    public static void hiasInputIkon(JTextField txt, FontAwesomeSolid kodeIkon, String placeholder) {
        hiasInput(txt, placeholder);
        JLabel lead = new JLabel(FontIcon.of(kodeIkon, 14, TEKS_MUTED));
        lead.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        txt.putClientProperty("JTextField.leadingComponent", lead);
    }

    public static void hiasInput(JTextField txt, String placeholder) {
        txt.putClientProperty("JTextField.placeholderText", placeholder);
        txt.putClientProperty("FlatLaf.style", "arc: 12; margin: 6,10,6,10");
    }

    /**
     * Header aplikasi berdimensi: gradasi vertikal-diagonal Navy ke Biru Royal,
     * kilap halus di atas, lingkaran dekoratif transparan, serta pita bevel kuning.
     */
    public static void hiasHeaderModern(JPanel pnlHeader) {
        pnlHeader.setOpaque(false);
        for (Component child : pnlHeader.getComponents()) {
            if (child instanceof JLabel lbl && lbl.getBorder() == null
                    && lbl.getText() != null && !lbl.getText().trim().isEmpty()) {
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
            }
        }
        pnlHeader.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(19, 39, 82), w, h, new Color(37, 99, 235));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h - 5);

                // Kilap atas halus agar tidak terlihat datar
                GradientPaint gloss = new GradientPaint(0, 0, new Color(255, 255, 255, 28), 0, h / 2f, new Color(255, 255, 255, 0));
                g2.setPaint(gloss);
                g2.fillRect(0, 0, w, h / 2);

                // Elemen geometris dekoratif modern
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(w - 200, -70, 230, 230);
                g2.setColor(new Color(251, 191, 36, 42));
                g2.fillOval(w - 100, 12, 145, 145);
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(w - 320, 18, 95, 95);

                // Pita bevel kuning bawah + garis bayangan
                g2.setColor(KUNING_CERAH);
                g2.fillRect(0, h - 5, w, 4);
                g2.setColor(new Color(15, 23, 42, 40));
                g2.fillRect(0, h - 1, w, 1);
                g2.dispose();
            }
        });
    }

    /**
     * Latar kanvas lembut berdimensi dengan gradasi dan aksen halus.
     */
    public static void hiasLatarCeria(JPanel pnl) {
        pnl.setOpaque(false);
        pnl.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(243, 247, 253), 0, h, new Color(231, 239, 250));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(37, 99, 235, 9));
                g2.fillOval(-110, h - 250, 340, 340);
                g2.setColor(new Color(14, 165, 233, 9));
                g2.fillOval(w - 230, h - 190, 290, 290);
                g2.dispose();
            }
        });
    }

    /**
     * Kartu berdimensi: bayangan 4 lapis, efek glossy halus di sisi atas,
     * garis tepi tegas, dan pita aksen berwarna di bagian atas.
     */
    public static void hiasKartuElevasi(JPanel comp, Color bg, Color accentTop, int radius, int padV, int padH) {
        comp.setOpaque(false);
        comp.setBackground(bg);
        comp.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                int sh = 6;

                // Bayangan bertingkat untuk kedalaman 3D
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(15, 23, 42, 6 + (5 - i) * 4));
                    g2.fill(new RoundRectangle2D.Float(i * 0.8f, i * 1.2f, w - sh + 2, h - sh + 2, radius + i, radius + i));
                }

                // Permukaan kartu dengan gradasi vertikal ultra-halus (tidak flat polos)
                Color bgBottom = geserWarna(bg, -6);
                GradientPaint cardGrad = new GradientPaint(0, 0, bg, 0, h - sh, bgBottom);
                g2.setPaint(cardGrad);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - sh, h - sh, radius, radius));

                if (accentTop != null) {
                    g2.setClip(new RoundRectangle2D.Float(0, 0, w - sh, h - sh, radius, radius));
                    GradientPaint stripGrad = new GradientPaint(0, 0, geserWarna(accentTop, 18), w - sh, 0, geserWarna(accentTop, -12));
                    g2.setPaint(stripGrad);
                    g2.fillRect(0, 0, w - sh, 6);
                    g2.setClip(null);
                }

                // Highlight dalam bagian atas + border tegas
                g2.setColor(new Color(255, 255, 255, 180));
                g2.draw(new RoundRectangle2D.Float(1f, 6.5f, w - sh - 2, h - sh - 8, radius - 2, radius - 2));

                g2.setColor(new Color(186, 200, 220));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - sh - 1, h - sh - 1, radius, radius));
                g2.dispose();
            }
        });
        Border batasLama = comp.getBorder();
        Border pad = BorderFactory.createEmptyBorder(padV + 6, padH, padV + 6, padH + 6);
        if (batasLama instanceof TitledBorder) {
            TitledBorder tb = (TitledBorder) batasLama;
            tb.setBorder(BorderFactory.createEmptyBorder(4, 2, 2, 2));
            tb.setTitleColor(NAVY);
            comp.setBorder(BorderFactory.createCompoundBorder(pad, tb));
        } else {
            comp.setBorder(pad);
        }
    }

    public static void hiasKartu(JComponent comp, Color bg, Color borderColor, int radius, int padV, int padH) {
        if (comp instanceof JPanel) {
            hiasKartuElevasi((JPanel) comp, bg, borderColor, radius, padV, padH);
            return;
        }
        comp.setBackground(bg);
        comp.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(borderColor, radius, 1),
                BorderFactory.createEmptyBorder(padV, padH, padV, padH)
        ));
    }

    /**
     * Indikator nyawa hati vektor Ikonli (tanpa emoji).
     */
    public static Icon ikonNyawa(int sisaNyawa, int maksNyawa) {
        int total = Math.max(sisaNyawa, Math.max(1, maksNyawa));
        FontIcon[] ikonList = new FontIcon[total];
        for (int i = 0; i < total; i++) {
            if (i < sisaNyawa) {
                ikonList[i] = FontIcon.of(FontAwesomeSolid.HEART, 19, new Color(251, 113, 133));
            } else {
                ikonList[i] = FontIcon.of(FontAwesomeSolid.HEART_BROKEN, 19, new Color(148, 163, 184));
            }
        }
        return new Icon() {
            private final int gap = 6;
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                int cx = x;
                for (FontIcon fi : ikonList) {
                    int iy = y + (getIconHeight() - fi.getIconHeight()) / 2;
                    fi.paintIcon(c, g, cx, iy);
                    cx += fi.getIconWidth() + gap;
                }
            }
            @Override public int getIconWidth() {
                int w = 0;
                for (int i = 0; i < ikonList.length; i++) {
                    w += ikonList[i].getIconWidth();
                    if (i + 1 < ikonList.length) w += gap;
                }
                return w;
            }
            @Override public int getIconHeight() { return 22; }
        };
    }

    /**
     * Badge huruf lingkaran berdimensi (efek glossy + bayangan) untuk pilihan A, B, C, D.
     */
    public static Icon ikonHurufKuis(char huruf, Color bg) {
        return new Icon() {
            private final int size = 32;
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 45));
                g2.fillOval(x, y + 2, size, size);
                GradientPaint gp = new GradientPaint(x, y, geserWarna(bg, 22), x, y + size, geserWarna(bg, -24));
                g2.setPaint(gp);
                g2.fillOval(x, y, size, size);
                g2.setColor(new Color(255, 255, 255, 90));
                g2.drawOval(x + 1, y + 1, size - 3, size - 3);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String s = String.valueOf(huruf);
                int sw = g2.getFontMetrics().stringWidth(s);
                int sh = g2.getFontMetrics().getAscent();
                g2.drawString(s, x + (size - sw) / 2, y + (size + sh) / 2 - 2);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size + 2; }
        };
    }

    /**
     * Menghias tombol dengan kedalaman 3D taktil: gradasi atas-bawah, highlight glossy atas,
     * bibir bevel bawah (shadow lip), serta animasi tekan/hover.
     */
    private static void pasangUiTombolDimensi(JButton btn, Color baseBg, Color borderColor, int radius, int lipHeight) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                ButtonModel m = b.getModel();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();
                boolean disabled = !b.isEnabled();
                boolean paksaWarna = Boolean.TRUE.equals(c.getClientProperty("quiz.hasil"));
                boolean pressed = m.isPressed() && m.isArmed() && !disabled;
                boolean hover = m.isRollover() && !disabled;

                Color topCol;
                Color botCol;
                Color lipCol;
                Color rimCol;

                if (disabled && !paksaWarna) {
                    topCol = LATAR_NONAKTIF;
                    botCol = new Color(230, 236, 245);
                    lipCol = GARIS_HALUS;
                    rimCol = GARIS_HALUS;
                } else {
                    int shift = hover ? 12 : 0;
                    topCol = geserWarna(baseBg, 10 + shift);
                    botCol = geserWarna(baseBg, -10 + shift);
                    lipCol = geserWarna(borderColor != null ? borderColor : baseBg, -34);
                    rimCol = borderColor != null ? borderColor : geserWarna(baseBg, -22);
                }

                int offsetY = pressed ? Math.max(1, lipHeight - 1) : 0;
                int bodyH = h - lipHeight;

                // Bibir 3D / bayangan bawah tombol
                if (!pressed) {
                    g2.setColor(new Color(15, 23, 42, disabled && !paksaWarna ? 10 : 22));
                    g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, h - 3, radius, radius));
                    g2.setColor(lipCol);
                    g2.fill(new RoundRectangle2D.Float(0, lipHeight, w, bodyH, radius, radius));
                }

                // Badan utama tombol dengan gradasi
                GradientPaint bodyGrad = new GradientPaint(0, offsetY, topCol, 0, offsetY + bodyH, botCol);
                g2.setPaint(bodyGrad);
                g2.fill(new RoundRectangle2D.Float(0, offsetY, w - 1, bodyH, radius, radius));

                // Highlight glossy di bagian atas tombol
                g2.setColor(new Color(255, 255, 255, disabled ? 40 : 90));
                g2.draw(new RoundRectangle2D.Float(1.5f, offsetY + 1.5f, w - 4, bodyH - 3, radius - 2, radius - 2));

                // Border luar
                g2.setColor(rimCol);
                g2.setStroke(new BasicStroke(borderColor != null ? 1.4f : 1.0f));
                g2.draw(new RoundRectangle2D.Float(0.5f, offsetY + 0.5f, w - 2, bodyH - 1, radius, radius));

                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
                if (c.getClientProperty(BasicHTML.propertyKey) != null) {
                    super.paintText(g, c, textRect, text);
                    return;
                }
                AbstractButton b = (AbstractButton) c;
                boolean paksaWarna = Boolean.TRUE.equals(c.getClientProperty("quiz.hasil"));
                Color textCol = (b.isEnabled() || paksaWarna) ? b.getForeground() : TEKS_NONAKTIF;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(b.getFont());
                g2.setColor(textCol);
                FontMetrics fm = g2.getFontMetrics();
                int mnIdx = b.getDisplayedMnemonicIndex();
                BasicGraphicsUtils.drawStringUnderlineCharAt(
                        g2, text, mnIdx,
                        textRect.x + getTextShiftOffset(),
                        textRect.y + fm.getAscent() + getTextShiftOffset());
                g2.dispose();
            }
        });
    }

    public static void hiasTombolKuis(JButton btn, int indeks) {
        char[] huruf = {'A', 'B', 'C', 'D'};
        Color aksen = WARNA_OPSI[indeks % WARNA_OPSI.length];
        btn.putClientProperty("quiz.hasil", Boolean.FALSE);
        Icon ikonOpsi = ikonHurufKuis(huruf[indeks % 4], aksen);
        btn.setIcon(ikonOpsi);
        btn.setDisabledIcon(ikonOpsi);
        btn.setIconTextGap(12);
        btn.setForeground(TEKS_UTAMA);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
        pasangUiTombolDimensi(btn, Color.WHITE, GARIS_HALUS, 18, 3);
    }

    public static void hiasTombolKuisHasil(JButton btn, boolean benar) {
        Color bg = benar ? HIJAU_MUDA : MERAH_MUDA;
        Color border = benar ? HIJAU_TUA : MERAH;
        FontAwesomeSolid ic = benar ? FontAwesomeSolid.CHECK_CIRCLE : FontAwesomeSolid.TIMES_CIRCLE;
        btn.putClientProperty("quiz.hasil", Boolean.TRUE);
        Icon ikonHasil = FontIcon.of(ic, 24, border);
        btn.setIcon(ikonHasil);
        btn.setDisabledIcon(ikonHasil);
        btn.setForeground(benar ? new Color(6, 95, 70) : new Color(185, 28, 28));
        pasangUiTombolDimensi(btn, bg, border, 18, 3);
    }

    public static void hiasTombol(JButton btn, FontAwesomeSolid kode, int ukuranIkon, Color warnaIkon) {
        btn.setIcon(FontIcon.of(kode, ukuranIkon, warnaIkon));
        btn.setDisabledIcon(FontIcon.of(kode, ukuranIkon, TEKS_NONAKTIF));
        btn.setIconTextGap(8);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /** Tombol aksi utama (Solid Biru Royal). */
    public static void hiasTombolPrimer(JButton btn, FontAwesomeSolid kode) {
        hiasTombolUtama(btn, kode, BIRU_CERAH, Color.WHITE);
    }

    /** Tombol aksi sekunder (Putih bersih dengan aksen Navy/Biru). */
    public static void hiasTombolSekunder(JButton btn, FontAwesomeSolid kode) {
        btn.setForeground(NAVY);
        hiasTombol(btn, kode, 15, BIRU_CERAH);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 9, 14));
        pasangUiTombolDimensi(btn, Color.WHITE, GARIS_HALUS, 14, 3);
    }

    /** Tombol aksi hapus/henti (Soft rose bersih agar tidak mencolok berlebihan). */
    public static void hiasTombolBahaya(JButton btn, FontAwesomeSolid kode) {
        Color crimson = new Color(220, 38, 38);
        btn.setForeground(crimson);
        hiasTombol(btn, kode, 15, crimson);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 9, 14));
        pasangUiTombolDimensi(btn, new Color(254, 242, 242), new Color(252, 165, 165), 14, 3);
    }

    /** Tombol netral (Batal, Tutup, Keluar). */
    public static void hiasTombolNetral(JButton btn, FontAwesomeSolid kode) {
        btn.setForeground(TEKS_MUTED);
        hiasTombol(btn, kode, 15, TEKS_MUTED);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 9, 14));
        pasangUiTombolDimensi(btn, new Color(248, 250, 252), GARIS_HALUS, 14, 3);
    }

    public static void hiasTombolUtama(JButton btn, FontAwesomeSolid kode, Color bg, Color fg) {
        btn.setForeground(fg);
        hiasTombol(btn, kode, 15, fg);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 9, 14));
        pasangUiTombolDimensi(btn, bg, null, 14, 3);
    }

    public static void hiasTombolHero(JButton btn, FontAwesomeSolid kode, int ukuranIkon, Color bg, Color border, Color fg, Color warnaIkon) {
        btn.setForeground(fg);
        hiasTombol(btn, kode, ukuranIkon, warnaIkon);
        btn.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        pasangUiTombolDimensi(btn, bg, border, 22, 5);
    }

    public static void hiasTombolOutline(JButton btn, FontAwesomeSolid kode, Color border, Color fg) {
        btn.setForeground(fg);
        Color warnaIkon = border.equals(GARIS_HALUS) || border.equals(new Color(203, 213, 225)) ? fg : border;
        hiasTombol(btn, kode, 16, warnaIkon);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 9, 14));
        pasangUiTombolDimensi(btn, Color.WHITE, border, 14, 3);
    }

    public static void hiasLabelIkon(JLabel lbl, FontAwesomeSolid kode, int ukuran, Color warna) {
        lbl.setIcon(FontIcon.of(kode, ukuran, warna));
        lbl.setIconTextGap(8);
        if (lbl.getBorder() == null) {
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        }
    }

    public static void hiasTabel(JTable tbl) {
        tbl.setRowHeight(34);
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(true);
        tbl.setGridColor(new Color(226, 232, 240));
        tbl.setSelectionBackground(new Color(219, 234, 254));
        tbl.setSelectionForeground(new Color(23, 47, 95));
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader hdr = tbl.getTableHeader();
        if (hdr != null) {
            hdr.setBackground(NAVY);
            hdr.setForeground(Color.WHITE);
            hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
            hdr.setPreferredSize(new Dimension(hdr.getPreferredSize().width, 38));
            hdr.setReorderingAllowed(false);
        }

        DefaultTableCellRenderer zebra = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(TEKS_UTAMA);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        };
        for (int i = 0; i < tbl.getColumnCount(); i++) {
            Class<?> colClass = tbl.getColumnClass(i);
            if (colClass == Integer.class || colClass == Number.class) {
                DefaultTableCellRenderer numRenderer = new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                                   boolean hasFocus, int row, int column) {
                        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        if (!isSelected) {
                            c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                            c.setForeground(TEKS_UTAMA);
                        }
                        setHorizontalAlignment(SwingConstants.CENTER);
                        return c;
                    }
                };
                tbl.getColumnModel().getColumn(i).setCellRenderer(numRenderer);
            } else {
                tbl.getColumnModel().getColumn(i).setCellRenderer(zebra);
            }
        }

        if (tbl.getParent() != null && tbl.getParent().getParent() instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) tbl.getParent().getParent();
            sp.getViewport().setBackground(Color.WHITE);
            sp.setBorder(new RoundedBorder(GARIS_HALUS, 14, 1));
        }
    }

    private static Color geserWarna(Color c, int delta) {
        return new Color(
                Math.max(0, Math.min(255, c.getRed() + delta)),
                Math.max(0, Math.min(255, c.getGreen() + delta)),
                Math.max(0, Math.min(255, c.getBlue() + delta))
        );
    }

    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;

        public RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    width - thickness, height - thickness, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + 2, thickness + 2, thickness + 2, thickness + 2);
        }
    }
}
