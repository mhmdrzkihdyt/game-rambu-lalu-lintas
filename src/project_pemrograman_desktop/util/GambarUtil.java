package project_pemrograman_desktop.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Utilitas pengelolaan berkas gambar rambu lalu lintas (KF-04).
 * Memuat gambar dari folder aplikasi maupun classpath secara proporsional
 * tanpa distorsi atau terpotong, serta menyalin berkas baru ke folder gambar_rambu/.
 */
public final class GambarUtil {

    public static final String FOLDER_GAMBAR = "gambar_rambu";

    private GambarUtil() {
    }

    public static ImageIcon muatIkon(String pathRelatif, int maxLebar, int maxTinggi) {
        if (pathRelatif == null || pathRelatif.trim().isEmpty() || maxLebar <= 0 || maxTinggi <= 0) {
            return null;
        }
        BufferedImage img = null;
        try {
            File f = cariBerkas(pathRelatif.trim());
            if (f != null && f.exists()) {
                img = ImageIO.read(f);
            }
            if (img == null) {
                String resourcePath = pathRelatif.startsWith("/")
                        ? pathRelatif : "/" + pathRelatif.replace('\\', '/');
                java.net.URL url = GambarUtil.class.getResource(resourcePath);
                if (url != null) {
                    img = ImageIO.read(url);
                }
            }
        } catch (IOException ignored) {
        }
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
            return null;
        }

        double skala = Math.min((double) maxLebar / img.getWidth(), (double) maxTinggi / img.getHeight());
        int w = Math.max(1, (int) Math.round(img.getWidth() * skala));
        int h = Math.max(1, (int) Math.round(img.getHeight() * skala));

        BufferedImage hasil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return new ImageIcon(hasil);
    }

    public static File cariBerkas(String path) {
        File f = new File(path);
        if (f.exists()) {
            return f;
        }
        File fSrc = new File("src", path);
        if (fSrc.exists()) {
            return fSrc;
        }
        return null;
    }

    /**
     * Menyalin berkas gambar yang dipilih Staf IT ke folder gambar_rambu/ di direktori aplikasi
     * dan mengembalikan path relatif standar (contoh: gambar_rambu/rambu_1700000000.png).
     */
    public static String salinKeFolderAplikasi(String pathSumber) throws IOException {
        if (pathSumber == null || pathSumber.trim().isEmpty()) {
            return "";
        }
        String bersih = pathSumber.trim().replace('\\', '/');
        if (bersih.startsWith(FOLDER_GAMBAR + "/")) {
            File cek = cariBerkas(bersih);
            if (cek != null && cek.exists()) {
                return bersih;
            }
        }
        File sumber = new File(pathSumber);
        if (!sumber.exists()) {
            return bersih;
        }
        Path folderTujuan = Path.of(FOLDER_GAMBAR);
        Files.createDirectories(folderTujuan);

        String namaAsli = sumber.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path tujuan = folderTujuan.resolve(namaAsli);
        if (!sumber.getCanonicalPath().equals(tujuan.toFile().getCanonicalPath())) {
            if (Files.exists(tujuan)) {
                int dot = namaAsli.lastIndexOf('.');
                String base = dot > 0 ? namaAsli.substring(0, dot) : namaAsli;
                String ext = dot > 0 ? namaAsli.substring(dot) : ".png";
                namaAsli = base + "_" + System.currentTimeMillis() + ext;
                tujuan = folderTujuan.resolve(namaAsli);
            }
            Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        }
        return FOLDER_GAMBAR + "/" + namaAsli;
    }
}
