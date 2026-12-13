package project_pemrograman_desktop.util;

import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.swing.ImageIcon;

/**
 * Utilitas pengelolaan berkas gambar rambu lalu lintas (KF-04).
 * Memuat gambar dari folder aplikasi maupun classpath serta menyalin berkas gambar baru
 * secara permanen ke folder gambar_rambu/.
 */
public final class GambarUtil {

    public static final String FOLDER_GAMBAR = "gambar_rambu";

    private GambarUtil() {
    }

    public static ImageIcon muatIkon(String pathRelatif, int lebar, int tinggi) {
        if (pathRelatif == null || pathRelatif.trim().isEmpty()) {
            return null;
        }
        File f = cariBerkas(pathRelatif.trim());
        if (f != null && f.exists()) {
            ImageIcon raw = new ImageIcon(f.getAbsolutePath());
            Image scaled = raw.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
        // Fallback ke classpath (misalnya ketika dikemas di dalam JAR)
        String resourcePath = pathRelatif.startsWith("/") ? pathRelatif : "/" + pathRelatif.replace('\\', '/');
        java.net.URL url = GambarUtil.class.getResource(resourcePath);
        if (url != null) {
            ImageIcon raw = new ImageIcon(url);
            Image scaled = raw.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
        return null;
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
