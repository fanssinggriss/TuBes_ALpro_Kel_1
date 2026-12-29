import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class ChartGenerator {
    private static final Color BG_COLOR = Color.WHITE;
    private static final Color PANEL_BG = new Color(248, 250, 252);
    private static final Color GRID_COLOR = new Color(226, 232, 240);
    private static final Color AXIS_COLOR = new Color(100, 116, 139);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);
    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);   // Bubble Sort / Linear Search
    private static final Color COLOR_SECONDARY = new Color(234, 88, 12); // Quick Sort / Fibonacci Search

    public static void generateAll(
            int[] sizes,
            double[] bubbleTimeNs,
            double[] quickTimeNs,
            long[] bubbleComp,
            long[] quickComp,
            String[] positions,
            double[][] linearTimeNs,
            double[][] fiboTimeNs,
            int[][] linearComp,
            int[][] fiboComp
    ) throws IOException {
        System.setProperty("java.awt.headless", "true");
        File dir = new File("grafik");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Gagal membuat direktori grafik: " + dir.getPath());
        }

        double[] bubbleCompD = new double[bubbleComp.length];
        double[] quickCompD = new double[quickComp.length];
        for (int i = 0; i < bubbleComp.length; i++) {
            bubbleCompD[i] = bubbleComp[i];
            quickCompD[i] = quickComp[i];
        }

        renderLogBarChart(
                new File(dir, "1_waktu_sorting.png"),
                "Perbandingan Waktu Eksekusi Sorting",
                "Rata-rata dari 5 pengulangan (Kondisi Random - Skala Logaritmik)",
                "Rata-rata Waktu (ns)",
                "Ukuran Data (n)",
                sizes,
                "Bubble Sort",
                bubbleTimeNs,
                "Quick Sort",
                quickTimeNs,
                true
        );

        renderLogBarChart(
                new File(dir, "2_perbandingan_sorting.png"),
                "Perbandingan Jumlah Perbandingan Sorting",
                "Total perbandingan dua elemen (Kondisi Random - Skala Logaritmik)",
                "Jumlah Perbandingan",
                "Ukuran Data (n)",
                sizes,
                "Bubble Sort",
                bubbleCompD,
                "Quick Sort",
                quickCompD,
                false
        );

        renderSearchGridChart(
                new File(dir, "3_waktu_searching.png"),
                "Perbandingan Waktu Eksekusi Searching",
                "Rata-rata waktu per pencarian dari 5 x 10.000 pengulangan (Data Terurut Ascending)",
                "Waktu (ns)",
                sizes,
                positions,
                "Linear Search",
                linearTimeNs,
                "Fibonacci Search",
                fiboTimeNs,
                true
        );

        double[][] linearCompD = new double[positions.length][sizes.length];
        double[][] fiboCompD = new double[positions.length][sizes.length];
        for (int p = 0; p < positions.length; p++) {
            for (int s = 0; s < sizes.length; s++) {
                linearCompD[p][s] = linearComp[p][s];
                fiboCompD[p][s] = fiboComp[p][s];
            }
        }

        renderSearchGridChart(
                new File(dir, "4_perbandingan_searching.png"),
                "Perbandingan Jumlah Perbandingan Searching",
                "Jumlah pemeriksaan elemen terhadap target pada setiap posisi (Data Terurut Ascending)",
                "Perbandingan",
                sizes,
                positions,
                "Linear Search",
                linearCompD,
                "Fibonacci Search",
                fiboCompD,
                false
        );
    }

    private static void renderLogBarChart(
            File outFile,
            String title,
            String subtitle,
            String yAxisLabel,
            String xAxisLabel,
            int[] sizes,
            String labelA,
            double[] seriesA,
            String labelB,
            double[] seriesB,
            boolean isTime
    ) throws IOException {
        int width = 1100;
        int height = 650;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = createGraphics(img);

        g.setColor(BG_COLOR);
        g.fillRect(0, 0, width, height);

        // Title & Subtitle
        g.setColor(TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        drawCenteredString(g, title, width / 2, 46);

        g.setColor(TEXT_MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        drawCenteredString(g, subtitle, width / 2, 72);

        // Legend
        drawLegend(g, width / 2, 102, labelA, labelB);

        int marginLeft = 110;
        int marginRight = 45;
        int marginTop = 128;
        int marginBottom = 88;
        int plotW = width - marginLeft - marginRight;
        int plotH = height - marginTop - marginBottom;

        // Plot background
        g.setColor(PANEL_BG);
        g.fillRect(marginLeft, marginTop, plotW, plotH);

        double maxVal = 1.0;
        for (int i = 0; i < sizes.length; i++) {
            maxVal = Math.max(maxVal, Math.max(seriesA[i], seriesB[i]));
        }
        int minExp = 0; // 1
        int maxExp = Math.max(2, (int) Math.ceil(Math.log10(maxVal * 1.6)));

        // Horizontal gridlines (powers of 10)
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();
        for (int e = minExp; e <= maxExp; e++) {
            double frac = (double) (e - minExp) / (maxExp - minExp);
            int y = marginTop + plotH - (int) Math.round(frac * plotH);
            g.setColor(GRID_COLOR);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(marginLeft, y, marginLeft + plotW, y);

            String tick = formatPowerLabel(e);
            g.setColor(TEXT_MUTED);
            g.drawString(tick, marginLeft - fm.stringWidth(tick) - 12, y + fm.getAscent() / 2 - 1);
        }

        // Axes
        g.setColor(AXIS_COLOR);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(marginLeft, marginTop, marginLeft, marginTop + plotH);
        g.drawLine(marginLeft, marginTop + plotH, marginLeft + plotW, marginTop + plotH);

        // Y-axis rotated label
        g.setColor(TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        Graphics2D gRot = (Graphics2D) g.create();
        gRot.translate(32, marginTop + plotH / 2);
        gRot.rotate(-Math.PI / 2);
        FontMetrics fmY = gRot.getFontMetrics();
        gRot.drawString(yAxisLabel, -fmY.stringWidth(yAxisLabel) / 2, 0);
        gRot.dispose();

        // X-axis label
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        drawCenteredString(g, xAxisLabel, marginLeft + plotW / 2, height - 24);

        // Grouped Bars
        int groups = sizes.length;
        double groupW = (double) plotW / groups;
        int barW = Math.min(82, (int) (groupW * 0.30));
        int gap = 14;

        for (int i = 0; i < groups; i++) {
            int groupCenterX = marginLeft + (int) Math.round((i + 0.5) * groupW);
            int xA = groupCenterX - barW - gap / 2;
            int xB = groupCenterX + gap / 2;

            drawLogBar(g, xA, barW, marginTop, plotH, minExp, maxExp, seriesA[i], COLOR_PRIMARY, isTime);
            drawLogBar(g, xB, barW, marginTop, plotH, minExp, maxExp, seriesB[i], COLOR_SECONDARY, isTime);

            // X tick label
            g.setColor(TEXT_DARK);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            drawCenteredString(g, formatInt(sizes[i]), groupCenterX, marginTop + plotH + 26);
        }

        // Border around plot
        g.setColor(new Color(203, 213, 225));
        g.setStroke(new BasicStroke(1f));
        g.drawRect(marginLeft, marginTop, plotW, plotH);

        g.dispose();
        ImageIO.write(img, "png", outFile);
    }

    private static void drawLogBar(
            Graphics2D g, int x, int barW, int marginTop, int plotH,
            int minExp, int maxExp, double value, Color color, boolean isTime
    ) {
        double safeVal = Math.max(1.0, value);
        double logV = Math.log10(safeVal);
        double frac = Math.max(0.0, Math.min(1.0, (logV - minExp) / (maxExp - minExp)));
        int h = Math.max(4, (int) Math.round(frac * plotH));
        int y = marginTop + plotH - h;

        g.setColor(color);
        g.fillRoundRect(x, y, barW, h, 4, 4);
        if (h > 4) {
            g.fillRect(x, y + h - 4, barW, 4); // flat bottom
        }

        String label = formatCompact(value, isTime);
        g.setColor(TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (barW - fm.stringWidth(label)) / 2;
        int ty = Math.max(marginTop + 14, y - 7);
        g.drawString(label, tx, ty);
    }

    private static void renderSearchGridChart(
            File outFile,
            String title,
            String subtitle,
            String yAxisUnit,
            int[] sizes,
            String[] positions,
            String labelA,
            double[][] dataA,
            String labelB,
            double[][] dataB,
            boolean isTime
    ) throws IOException {
        int width = 1260;
        int height = 840;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = createGraphics(img);

        g.setColor(BG_COLOR);
        g.fillRect(0, 0, width, height);

        // Main Title & Subtitle
        g.setColor(TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        drawCenteredString(g, title, width / 2, 42);

        g.setColor(TEXT_MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        drawCenteredString(g, subtitle, width / 2, 66);

        drawLegend(g, width / 2, 94, labelA, labelB);

        int outerX = 34;
        int outerTop = 118;
        int outerBottom = 26;
        int colGap = 28;
        int rowGap = 32;
        int cardW = (width - 2 * outerX - colGap) / 2;
        int cardH = (height - outerTop - outerBottom - rowGap) / 2;

        String[] panelTitles = {
                "1. Target Awal",
                "2. Target Tengah",
                "3. Target Akhir",
                "4. Target Tidak Ditemukan (401)"
        };

        for (int p = 0; p < 4; p++) {
            int col = p % 2;
            int row = p / 2;
            int cx = outerX + col * (cardW + colGap);
            int cy = outerTop + row * (cardH + rowGap);

            // Card background & border
            g.setColor(PANEL_BG);
            g.fillRoundRect(cx, cy, cardW, cardH, 10, 10);
            g.setColor(GRID_COLOR);
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(cx, cy, cardW, cardH, 10, 10);

            // Panel title
            g.setColor(TEXT_DARK);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            drawCenteredString(g, panelTitles[p], cx + cardW / 2, cy + 28);

            int padL = 70;
            int padR = 24;
            int padT = 46;
            int padB = 46;
            int px = cx + padL;
            int py = cy + padT;
            int pw = cardW - padL - padR;
            int ph = cardH - padT - padB;

            double maxVal = 0.0;
            for (int s = 0; s < sizes.length; s++) {
                maxVal = Math.max(maxVal, Math.max(dataA[p][s], dataB[p][s]));
            }
            double niceMax = computeNiceMax(maxVal * 1.18);
            int ticks = (!isTime && niceMax <= 10) ? 5 : 4;

            // Gridlines & Y ticks
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            for (int t = 0; t <= ticks; t++) {
                double val = (niceMax * t) / ticks;
                int y = py + ph - (int) Math.round(((double) t / ticks) * ph);
                g.setColor(GRID_COLOR);
                g.setStroke(new BasicStroke(1f));
                g.drawLine(px, y, px + pw, y);

                String tickLabel = isTime ? formatTickTime(val) : formatInt(Math.round(val));
                g.setColor(TEXT_MUTED);
                g.drawString(tickLabel, px - fm.stringWidth(tickLabel) - 8, y + fm.getAscent() / 2 - 1);
            }

            // Axes
            g.setColor(AXIS_COLOR);
            g.setStroke(new BasicStroke(1.3f));
            g.drawLine(px, py, px, py + ph);
            g.drawLine(px, py + ph, px + pw, py + ph);

            // Unit hint near top-left of panel
            g.setColor(TEXT_MUTED);
            g.setFont(new Font("SansSerif", Font.ITALIC, 11));
            g.drawString(yAxisUnit, px + 6, py + 12);

            // Bars
            int groups = sizes.length;
            double groupW = (double) pw / groups;
            int barW = Math.min(44, (int) (groupW * 0.34));
            int barGap = 6;

            for (int s = 0; s < groups; s++) {
                int centerX = px + (int) Math.round((s + 0.5) * groupW);
                int xA = centerX - barW - barGap / 2;
                int xB = centerX + barGap / 2;

                drawLinearBar(g, xA, barW, py, ph, niceMax, dataA[p][s], COLOR_PRIMARY, isTime);
                drawLinearBar(g, xB, barW, py, ph, niceMax, dataB[p][s], COLOR_SECONDARY, isTime);

                g.setColor(TEXT_DARK);
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                drawCenteredString(g, "n=" + formatInt(sizes[s]), centerX, py + ph + 20);
            }
        }

        g.dispose();
        ImageIO.write(img, "png", outFile);
    }

    private static void drawLinearBar(
            Graphics2D g, int x, int barW, int py, int ph,
            double maxVal, double value, Color color, boolean isTime
    ) {
        double frac = maxVal <= 0 ? 0 : Math.min(1.0, value / maxVal);
        int h = Math.max(3, (int) Math.round(frac * ph));
        int y = py + ph - h;

        g.setColor(color);
        g.fillRect(x, y, barW, h);

        String label = isTime ? formatTimeValue(value) : formatInt(Math.round(value));
        g.setColor(TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (barW - fm.stringWidth(label)) / 2;
        int ty = Math.max(py + 11, y - 5);
        g.drawString(label, tx, ty);
    }

    private static void drawLegend(Graphics2D g, int centerX, int y, String labelA, String labelB) {
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        int box = 16;
        int itemGap = 36;
        int wA = box + 8 + fm.stringWidth(labelA);
        int wB = box + 8 + fm.stringWidth(labelB);
        int totalW = wA + itemGap + wB;
        int startX = centerX - totalW / 2;

        g.setColor(COLOR_PRIMARY);
        g.fillRoundRect(startX, y - 12, box, box, 4, 4);
        g.setColor(TEXT_DARK);
        g.drawString(labelA, startX + box + 8, y + 1);

        int bx = startX + wA + itemGap;
        g.setColor(COLOR_SECONDARY);
        g.fillRoundRect(bx, y - 12, box, box, 4, 4);
        g.setColor(TEXT_DARK);
        g.drawString(labelB, bx + box + 8, y + 1);
    }

    private static Graphics2D createGraphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }

    private static void drawCenteredString(Graphics2D g, String text, int centerX, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, y);
    }

    private static double computeNiceMax(double rawMax) {
        if (rawMax <= 0) return 10;
        double exp = Math.floor(Math.log10(rawMax));
        double base = Math.pow(10, exp);
        double frac = rawMax / base;
        double nice;
        if (frac <= 1.0) nice = 1.0;
        else if (frac <= 1.5) nice = 1.5;
        else if (frac <= 2.0) nice = 2.0;
        else if (frac <= 2.5) nice = 2.5;
        else if (frac <= 3.0) nice = 3.0;
        else if (frac <= 4.0) nice = 4.0;
        else if (frac <= 5.0) nice = 5.0;
        else if (frac <= 6.0) nice = 6.0;
        else if (frac <= 8.0) nice = 8.0;
        else nice = 10.0;
        return nice * base;
    }

    private static String formatPowerLabel(int exp) {
        return switch (exp) {
            case 0 -> "1";
            case 1 -> "10";
            case 2 -> "100";
            case 3 -> "1K";
            case 4 -> "10K";
            case 5 -> "100K";
            case 6 -> "1M";
            case 7 -> "10M";
            case 8 -> "100M";
            case 9 -> "1G";
            default -> "1e" + exp;
        };
    }

    private static String formatCompact(double value, boolean isTime) {
        if (value >= 1_000_000_000) return String.format(Locale.US, "%.2fG", value / 1_000_000_000.0);
        if (value >= 1_000_000) return String.format(Locale.US, "%.2fM", value / 1_000_000.0);
        if (value >= 10_000) return String.format(Locale.US, "%.1fK", value / 1_000.0);
        return formatInt(Math.round(value));
    }

    private static String formatTimeValue(double val) {
        if (val >= 100) return formatInt(Math.round(val));
        return String.format(Locale.US, "%.1f", val);
    }

    private static String formatTickTime(double val) {
        if (val == Math.floor(val)) return formatInt(Math.round(val));
        return String.format(Locale.US, "%.1f", val);
    }

    private static String formatInt(long val) {
        return String.format(Locale.US, "%,d", val).replace(',', '.');
    }
}
