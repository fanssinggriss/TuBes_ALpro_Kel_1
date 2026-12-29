import Searching.Fibonacci;
import Searching.Linear;
import Sorting.Bubble;
import Sorting.Quick;

import java.io.IOException;
import java.util.Arrays;

public class Main {
    static final int[] UKURAN = {100, 1000, 5000, 10000};
    static final String[] KONDISI = {"Random", "Ascending", "Descending"};
    static final String[] POSISI = {"Awal", "Tengah", "Akhir", "Tidak ditemukan"};
    static final int ULANG_SORT = 5;
    static final int ULANG_CARI_BATCH = 5;
    static final int ULANG_CARI_PER_BATCH = 10000;
    static long penampung;

    // Simpan hasil pengujian untuk dibuat grafik
    static double[] bubbleRandomTimeNs = new double[UKURAN.length];
    static double[] quickRandomTimeNs = new double[UKURAN.length];
    static long[] bubbleRandomComp = new long[UKURAN.length];
    static long[] quickRandomComp = new long[UKURAN.length];

    static double[][] linearTimeNs = new double[POSISI.length][UKURAN.length];
    static double[][] fiboTimeNs = new double[POSISI.length][UKURAN.length];
    static int[][] linearComp = new int[POSISI.length][UKURAN.length];
    static int[][] fiboComp = new int[POSISI.length][UKURAN.length];

    public static void main(String[] args) {
        int[] data = DataGenerator.buat(10000);

        System.out.println("==============================================================");
        System.out.println("STUDI KASUS : " + DataGenerator.NAMA_KASUS);
        System.out.println("Atribut     : " + DataGenerator.ATRIBUT
                + " (rentang " + DataGenerator.NILAI_MINIMUM + " - " + DataGenerator.NILAI_MAKSIMUM
                + ", contoh: 350 = IPK 3.50)");
        System.out.println("Seed Random : " + DataGenerator.SEED);
        System.out.println("Jumlah data : " + data.length);
        System.out.println("Nilai min   : " + DataGenerator.cariMin(data));
        System.out.println("Nilai max   : " + DataGenerator.cariMax(data));
        System.out.println("20 data pertama (sebelum sorting): "
                + Arrays.toString(Arrays.copyOf(data, 20)));
        System.out.println("==============================================================");

        pemanasan(data);
        verifikasiSorting(data);
        ujiSorting(data);
        ujiSearching(data);

        // Contoh pesan jika target tidak ditemukan
        System.out.println("\nContoh pesan target tidak ditemukan:");
        System.out.println("Nilai target 401 tidak ditemukan dalam array (indeks = -1).");

        // Pengujian pencarian nilai target lewat argumen
        if (args.length > 0) {
            int targetUser = Integer.parseInt(args[0]);
            demonstrasiTarget(data, targetUser);
        } else {
            try {
                ChartGenerator.generateAll(
                        UKURAN,
                        bubbleRandomTimeNs,
                        quickRandomTimeNs,
                        bubbleRandomComp,
                        quickRandomComp,
                        POSISI,
                        linearTimeNs,
                        fiboTimeNs,
                        linearComp,
                        fiboComp
                );
                System.out.println("\nKeempat grafik berhasil dibuat di folder: grafik/");
            } catch (IOException e) {
                System.err.println("Gagal membuat grafik: " + e.getMessage());
            }
        }
    }

    static void pemanasan(int[] data) {
        int[] asc = Arrays.copyOf(data, 2000);
        Arrays.sort(asc);
        int[] desc = balikArray(asc);

        for (int i = 0; i < 20; i++) {
            Bubble.sort(Arrays.copyOf(data, 2000));
            Bubble.sort(asc.clone());
            Bubble.sort(desc.clone());
            Quick.sort(data.clone());
            Quick.sort(asc.clone());
            Quick.sort(desc.clone());
        }
        for (int i = 0; i < 2; i++) {
            for (int n : UKURAN) {
                int[] urut = Arrays.copyOf(data, n);
                Quick.sort(urut);
                for (int target : new int[]{urut[0], urut[n / 2], urut[n - 1], 401}) {
                    ukurLinearRataRata(urut, target);
                    ukurFibonacciRataRata(urut, target);
                }
            }
        }
    }

    static void verifikasiSorting(int[] data) {
        int[] hasilBubble = data.clone();
        int[] hasilQuick = data.clone();
        Bubble.sort(hasilBubble);
        Quick.sort(hasilQuick);

        boolean valid = isSortedAscending(hasilBubble)
                && isSortedAscending(hasilQuick)
                && Arrays.equals(hasilBubble, hasilQuick);

        System.out.println("\n===== VERIFIKASI HASIL SORTING (n = " + data.length + ") =====");
        System.out.println("20 data pertama (sebelum sorting) : "
                + Arrays.toString(Arrays.copyOf(data, 20)));
        System.out.println("20 data pertama (sesudah sorting) : "
                + Arrays.toString(Arrays.copyOf(hasilQuick, 20)));
        System.out.println("20 data terakhir (sesudah sorting): "
                + Arrays.toString(Arrays.copyOfRange(hasilQuick, hasilQuick.length - 20, hasilQuick.length)));
        System.out.println("Validasi hasil sorting            : "
                + (valid ? "BENAR (terurut ascending dan kedua algoritma identik)" : "SALAH"));
        if (!valid) {
            throw new IllegalStateException("Hasil sorting tidak valid!");
        }
    }

    static void ujiSorting(int[] data) {
        System.out.println("\n===== HASIL EKSPERIMEN SORTING (rata-rata dari " + ULANG_SORT + " kali) =====");
        System.out.printf("%-12s %7s %-11s %20s %14s %13s%n",
                "Algoritma", "Ukuran", "Kondisi", "Rata-rata waktu (ns)", "Perbandingan", "Pertukaran");
        System.out.println("--------------------------------------------------------------------------------------");

        for (int s = 0; s < UKURAN.length; s++) {
            int n = UKURAN[s];
            int[] baseRandom = Arrays.copyOf(data, n);
            int[] baseAsc = baseRandom.clone();
            Arrays.sort(baseAsc);
            int[] baseDesc = balikArray(baseAsc);

            int[][] sumber = {baseRandom, baseAsc, baseDesc};

            for (int k = 0; k < KONDISI.length; k++) {
                String kondisi = KONDISI[k];
                int[] awal = sumber[k];

                long totalBubbleNs = 0;
                long compBubble = 0;
                long swapBubble = 0;
                for (int u = 0; u < ULANG_SORT; u++) {
                    int[] a = awal.clone();
                    long mulai = System.nanoTime();
                    Bubble.sort(a);
                    long selesai = System.nanoTime();
                    totalBubbleNs += (selesai - mulai);
                    compBubble = Bubble.perbandingan;
                    swapBubble = Bubble.pertukaran;
                    if (!isSortedAscending(a)) {
                        throw new IllegalStateException("Bubble Sort gagal pada n=" + n + ", kondisi=" + kondisi);
                    }
                }
                double rataBubbleNs = totalBubbleNs / (double) ULANG_SORT;

                long totalQuickNs = 0;
                long compQuick = 0;
                long swapQuick = 0;
                for (int u = 0; u < ULANG_SORT; u++) {
                    int[] b = awal.clone();
                    long mulai = System.nanoTime();
                    Quick.sort(b);
                    long selesai = System.nanoTime();
                    totalQuickNs += (selesai - mulai);
                    compQuick = Quick.perbandingan;
                    swapQuick = Quick.pertukaran;
                    if (!isSortedAscending(b)) {
                        throw new IllegalStateException("Quick Sort gagal pada n=" + n + ", kondisi=" + kondisi);
                    }
                }
                double rataQuickNs = totalQuickNs / (double) ULANG_SORT;

                System.out.printf("%-12s %7d %-11s %20.1f %14d %13d%n",
                        "Bubble Sort", n, kondisi, rataBubbleNs, compBubble, swapBubble);
                System.out.printf("%-12s %7d %-11s %20.1f %14d %13d%n",
                        "Quick Sort", n, kondisi, rataQuickNs, compQuick, swapQuick);

                if (k == 0) {
                    bubbleRandomTimeNs[s] = rataBubbleNs;
                    quickRandomTimeNs[s] = rataQuickNs;
                    bubbleRandomComp[s] = compBubble;
                    quickRandomComp[s] = compQuick;
                }
            }
        }
    }

    static double ukurLinearRataRata(int[] data, int target) {
        double totalPerCari = 0;
        for (int b = 0; b < ULANG_CARI_BATCH; b++) {
            long mulai = System.nanoTime();
            for (int u = 0; u < ULANG_CARI_PER_BATCH; u++) {
                penampung += Linear.cari(data, target);
            }
            long selesai = System.nanoTime();
            totalPerCari += (selesai - mulai) / (double) ULANG_CARI_PER_BATCH;
        }
        return totalPerCari / ULANG_CARI_BATCH;
    }

    static double ukurFibonacciRataRata(int[] data, int target) {
        double totalPerCari = 0;
        for (int b = 0; b < ULANG_CARI_BATCH; b++) {
            long mulai = System.nanoTime();
            for (int u = 0; u < ULANG_CARI_PER_BATCH; u++) {
                penampung += Fibonacci.cari(data, target);
            }
            long selesai = System.nanoTime();
            totalPerCari += (selesai - mulai) / (double) ULANG_CARI_PER_BATCH;
        }
        return totalPerCari / ULANG_CARI_BATCH;
    }

    static void ujiSearching(int[] data) {
        System.out.println("\n===== HASIL EKSPERIMEN SEARCHING (data urut ascending, rata-rata "
                + ULANG_CARI_BATCH + " x " + ULANG_CARI_PER_BATCH + " kali) =====");
        System.out.printf("%-16s %7s %-16s %7s %-16s %20s %13s%n",
                "Algoritma", "Ukuran", "Posisi target", "Target", "Indeks", "Rata-rata waktu (ns)", "Perbandingan");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int s = 0; s < UKURAN.length; s++) {
            int n = UKURAN[s];
            int[] urut = Arrays.copyOf(data, n);
            Quick.sort(urut);

            int[] target = {urut[0], urut[n / 2], urut[n - 1], 401};

            for (int p = 0; p < POSISI.length; p++) {
                double rataLinear = ukurLinearRataRata(urut, target[p]);
                double rataFibo = ukurFibonacciRataRata(urut, target[p]);
                int iLinear = Linear.cari(urut, target[p]);
                int iFibo = Fibonacci.cari(urut, target[p]);

                String idxLinearStr = (iLinear >= 0) ? String.valueOf(iLinear) : "Tidak ditemukan";
                String idxFiboStr = (iFibo >= 0) ? String.valueOf(iFibo) : "Tidak ditemukan";

                System.out.printf("%-16s %7d %-16s %7d %-16s %20.1f %13d%n",
                        "Linear Search", n, POSISI[p], target[p], idxLinearStr, rataLinear, Linear.perbandingan);
                System.out.printf("%-16s %7d %-16s %7d %-16s %20.1f %13d%n",
                        "Fibonacci Search", n, POSISI[p], target[p], idxFiboStr, rataFibo, Fibonacci.perbandingan);

                linearTimeNs[p][s] = rataLinear;
                fiboTimeNs[p][s] = rataFibo;
                linearComp[p][s] = Linear.perbandingan;
                fiboComp[p][s] = Fibonacci.perbandingan;
            }
        }
    }

    static void demonstrasiTarget(int[] data, int targetUser) {
        int[] urut = data.clone();
        Quick.sort(urut);

        int idxLinear = Linear.cari(urut, targetUser);
        int compLinear = Linear.perbandingan;
        int idxFibo = Fibonacci.cari(urut, targetUser);
        int compFibo = Fibonacci.perbandingan;

        System.out.println("\n===== PENCARIAN TARGET PENGGUNA (n = " + urut.length + ", target = " + targetUser + ") =====");
        if (idxLinear >= 0) {
            System.out.println("Linear Search   : Target " + targetUser + " ditemukan pada indeks " + idxLinear
                    + " (" + compLinear + " perbandingan)");
        } else {
            System.out.println("Linear Search   : Target " + targetUser + " tidak ditemukan dalam array ("
                    + compLinear + " perbandingan)");
        }

        if (idxFibo >= 0) {
            System.out.println("Fibonacci Search: Target " + targetUser + " ditemukan pada indeks " + idxFibo
                    + " (" + compFibo + " perbandingan)");
        } else {
            System.out.println("Fibonacci Search: Target " + targetUser + " tidak ditemukan dalam array ("
                    + compFibo + " perbandingan)");
        }
    }

    static int[] balikArray(int[] arr) {
        int[] hasil = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            hasil[i] = arr[arr.length - 1 - i];
        }
        return hasil;
    }

    static boolean isSortedAscending(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) return false;
        }
        return true;
    }
}
