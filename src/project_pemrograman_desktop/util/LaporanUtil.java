package project_pemrograman_desktop.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Utilitas ekspor laporan ke berkas PDF (KF-17, KF-18, KF-19, KF-20).
 * Menghasilkan dokumen PDF 1.4 valid lengkap dengan kop laporan resmi,
 * parameter penyaring, tabel data, dan grafik batang vektor (khusus rekap jawaban).
 * Template JasperReports (.jrxml) juga tersedia di folder reports/.
 */
public final class LaporanUtil {

    private LaporanUtil() {
    }

    /**
     * Mengekspor tabel laporan (dan opsional data grafik batang per kategori) ke berkas PDF.
     *
     * @param fileTujuan  berkas .pdf keluaran
     * @param judul       judul laporan
     * @param infoParam   ringkasan parameter penyaring
     * @param kolom       nama-nama kolom tabel
     * @param barisData   isi baris tabel
     * @param grafikKat   peta [NamaKategori -> int[]{benar, salah}] (boleh null jika tanpa grafik)
     */
    public static void eksporPdf(File fileTujuan, String judul, String infoParam,
                                 String[] kolom, List<String[]> barisData,
                                 Map<String, int[]> grafikKat) throws IOException {
        List<String> halamanStreams = new ArrayList<>();

        // Ukuran halaman A4 Landscape (842 x 595 pt) agar tabel lebar terbaca rapi
        final float W = 842f;
        final float H = 595f;
        final float MARGIN = 40f;

        StringBuilder sb = new StringBuilder();
        float y = H - 45f;

        // Kop laporan
        drawRectFill(sb, MARGIN, y - 38f, W - 2 * MARGIN, 46f, 0.106f, 0.231f, 0.435f);
        drawText(sb, "F2", 14, MARGIN + 14, y - 10f, judul, 1f, 1f, 1f);
        drawText(sb, "F1", 9, MARGIN + 14, y - 26f,
                "Game Edukasi Rambu-Rambu Lalu Lintas  |  " + infoParam, 0.98f, 0.75f, 0.14f);
        y -= 56f;

        // Lebar kolom proporsional
        int nCol = kolom.length;
        float tableW = W - 2 * MARGIN;
        float[] colW = hitungLebarKolom(nCol, tableW);

        // Header tabel
        y = gambarHeaderTabel(sb, MARGIN, y, colW, kolom);

        // Baris data (dengan paginasi otomatis)
        int rowIndex = 0;
        for (String[] row : barisData) {
            if (y < 75f) {
                drawFooter(sb, MARGIN, W, halamanStreams.size() + 1);
                halamanStreams.add(sb.toString());
                sb = new StringBuilder();
                y = H - 50f;
                y = gambarHeaderTabel(sb, MARGIN, y, colW, kolom);
            }
            float rowH = 20f;
            if (rowIndex % 2 == 1) {
                drawRectFill(sb, MARGIN, y - rowH + 4f, tableW, rowH, 0.95f, 0.97f, 0.99f);
            }
            float x = MARGIN;
            for (int c = 0; c < nCol; c++) {
                String val = (c < row.length && row[c] != null) ? row[c] : "";
                int maxChars = Math.max(4, (int) (colW[c] / 5.2f));
                if (val.length() > maxChars) {
                    val = val.substring(0, maxChars - 2) + "..";
                }
                drawText(sb, "F1", 8.5f, x + 4f, y - 10f, val, 0.12f, 0.16f, 0.23f);
                x += colW[c];
            }
            // Garis bawah baris
            sb.append(String.format("0.85 0.88 0.92 RG 0.5 w %.1f %.1f m %.1f %.1f l S\n",
                    MARGIN, y - rowH + 4f, MARGIN + tableW, y - rowH + 4f));
            y -= rowH;
            rowIndex++;
        }

        // Grafik batang per kategori (khusus Laporan Rekapitulasi Jawaban)
        if (grafikKat != null && !grafikKat.isEmpty()) {
            if (y < 190f) {
                drawFooter(sb, MARGIN, W, halamanStreams.size() + 1);
                halamanStreams.add(sb.toString());
                sb = new StringBuilder();
                y = H - 60f;
            } else {
                y -= 24f;
            }
            drawText(sb, "F2", 11, MARGIN, y, "Grafik Rekapitulasi Jawaban Benar vs Salah per Kategori", 0.106f, 0.231f, 0.435f);
            y -= 18f;

            // Legenda
            drawRectFill(sb, MARGIN, y - 8f, 10f, 10f, 0.13f, 0.55f, 0.33f);
            drawText(sb, "F1", 8.5f, MARGIN + 14f, y - 6f, "Benar", 0.15f, 0.15f, 0.15f);
            drawRectFill(sb, MARGIN + 70f, y - 8f, 10f, 10f, 0.85f, 0.22f, 0.22f);
            drawText(sb, "F1", 8.5f, MARGIN + 84f, y - 6f, "Salah / Waktu Habis", 0.15f, 0.15f, 0.15f);
            y -= 20f;

            float chartH = 110f;
            float baseY = y - chartH;
            int maxVal = 1;
            for (int[] vals : grafikKat.values()) {
                maxVal = Math.max(maxVal, Math.max(vals[0], vals[1]));
            }

            // Sumbu X dan Y
            sb.append(String.format("0.3 0.35 0.45 RG 1 w %.1f %.1f m %.1f %.1f l %.1f %.1f l S\n",
                    MARGIN + 30f, y, MARGIN + 30f, baseY, MARGIN + tableW - 20f, baseY));

            float slotW = (tableW - 70f) / Math.max(1, grafikKat.size());
            float barW = Math.min(34f, slotW * 0.28f);
            int idx = 0;
            for (Map.Entry<String, int[]> entry : grafikKat.entrySet()) {
                float cx = MARGIN + 45f + idx * slotW;
                int benar = entry.getValue()[0];
                int salah = entry.getValue()[1];
                float hBenar = (float) benar / maxVal * (chartH - 16f);
                float hSalah = (float) salah / maxVal * (chartH - 16f);

                drawRectFill(sb, cx, baseY, barW, hBenar, 0.13f, 0.55f, 0.33f);
                drawText(sb, "F2", 8, cx + 4f, baseY + hBenar + 4f, String.valueOf(benar), 0.10f, 0.42f, 0.24f);

                drawRectFill(sb, cx + barW + 6f, baseY, barW, hSalah, 0.85f, 0.22f, 0.22f);
                drawText(sb, "F2", 8, cx + barW + 10f, baseY + hSalah + 4f, String.valueOf(salah), 0.70f, 0.15f, 0.15f);

                drawText(sb, "F2", 9, cx, baseY - 14f, entry.getKey(), 0.11f, 0.23f, 0.44f);
                idx++;
            }
        }

        drawFooter(sb, MARGIN, W, halamanStreams.size() + 1);
        halamanStreams.add(sb.toString());

        tulisDokumenPdf(fileTujuan, halamanStreams, (int) W, (int) H);
    }

    private static float[] hitungLebarKolom(int nCol, float totalW) {
        float[] w = new float[nCol];
        if (nCol == 5) {
            w[0] = totalW * 0.06f;
            w[1] = totalW * 0.26f;
            w[2] = totalW * 0.14f;
            w[3] = totalW * 0.14f;
            w[4] = totalW * 0.40f;
        } else if (nCol == 7) {
            w[0] = totalW * 0.06f;
            w[1] = totalW * 0.24f;
            w[2] = totalW * 0.12f;
            w[3] = totalW * 0.18f;
            w[4] = totalW * 0.10f;
            w[5] = totalW * 0.15f;
            w[6] = totalW * 0.15f;
        } else {
            for (int i = 0; i < nCol; i++) {
                w[i] = totalW / nCol;
            }
        }
        return w;
    }

    private static float gambarHeaderTabel(StringBuilder sb, float margin, float y, float[] colW, String[] kolom) {
        float totalW = 0f;
        for (float cw : colW) totalW += cw;
        float rowH = 22f;
        drawRectFill(sb, margin, y - rowH + 4f, totalW, rowH, 0.145f, 0.388f, 0.922f);
        float x = margin;
        for (int i = 0; i < kolom.length; i++) {
            drawText(sb, "F2", 9, x + 4f, y - 11f, kolom[i], 1f, 1f, 1f);
            x += colW[i];
        }
        return y - rowH;
    }

    private static void drawFooter(StringBuilder sb, float margin, float pageW, int hal) {
        String tgl = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        drawText(sb, "F1", 8, margin, 22f,
                "Dicetak dari Game Edukasi Rambu-Rambu Lalu Lintas - Universitas Kuningan (" + tgl + ")", 0.45f, 0.50f, 0.58f);
        drawText(sb, "F1", 8, pageW - margin - 60f, 22f, "Halaman " + hal, 0.45f, 0.50f, 0.58f);
    }

    private static void drawRectFill(StringBuilder sb, float x, float y, float w, float h, float r, float g, float b) {
        sb.append(String.format("%.3f %.3f %.3f rg %.1f %.1f %.1f %.1f re f\n", r, g, b, x, y, w, h));
    }

    private static void drawText(StringBuilder sb, String font, float size, float x, float y,
                                 String text, float r, float g, float b) {
        String safe = escapePdf(text == null ? "" : text);
        sb.append(String.format("BT /%s %.1f Tf %.3f %.3f %.3f rg %.1f %.1f Td (%s) Tj ET\n",
                font, size, r, g, b, x, y, safe));
    }

    private static String escapePdf(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                out.append('\\').append(c);
            } else if (c >= 32 && c <= 126) {
                out.append(c);
            } else {
                out.append(' ');
            }
        }
        return out.toString();
    }

    private static void tulisDokumenPdf(File file, List<String> pageStreams, int width, int height) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        pdf.write("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));

        // 1: Catalog, 2: Pages, 3: Font F1 (Helvetica), 4: Font F2 (Helvetica-Bold)
        int numPages = pageStreams.size();
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < numPages; i++) {
            int pageObjId = 5 + i * 2;
            kids.append(pageObjId).append(" 0 R ");
        }

        offsets.add(pdf.size());
        pdf.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        offsets.add(pdf.size());
        pdf.write(("2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + numPages + " >>\nendobj\n")
                .getBytes(StandardCharsets.US_ASCII));

        offsets.add(pdf.size());
        pdf.write("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n"
                .getBytes(StandardCharsets.US_ASCII));

        offsets.add(pdf.size());
        pdf.write("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n"
                .getBytes(StandardCharsets.US_ASCII));

        for (int i = 0; i < numPages; i++) {
            int pageObjId = 5 + i * 2;
            int contentObjId = pageObjId + 1;
            byte[] streamBytes = pageStreams.get(i).getBytes(StandardCharsets.US_ASCII);

            offsets.add(pdf.size());
            String pageObj = pageObjId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + width + " " + height + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObjId + " 0 R >>\nendobj\n";
            pdf.write(pageObj.getBytes(StandardCharsets.US_ASCII));

            offsets.add(pdf.size());
            pdf.write((contentObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n")
                    .getBytes(StandardCharsets.US_ASCII));
            pdf.write(streamBytes);
            pdf.write("\nendstream\nendobj\n".getBytes(StandardCharsets.US_ASCII));
        }

        int xrefPos = pdf.size();
        int totalObjs = offsets.size() + 1;
        pdf.write(("xref\n0 " + totalObjs + "\n0000000000 65535 f \n").getBytes(StandardCharsets.US_ASCII));
        for (int off : offsets) {
            pdf.write(String.format("%010d 00000 n \n", off).getBytes(StandardCharsets.US_ASCII));
        }
        pdf.write(("trailer\n<< /Size " + totalObjs + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF\n")
                .getBytes(StandardCharsets.US_ASCII));

        try (FileOutputStream fos = new FileOutputStream(file)) {
            pdf.writeTo(fos);
        }
    }
}
