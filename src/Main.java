import Searching.Fibonacci;
import Searching.Linear;
import Sorting.Bubble;
import Sorting.Quick;

import java.util.Arrays;

public class Main {
    static final int[] UKURAN = {100, 1000, 5000, 10000};
    static final int ULANG_SORT = 5;
    static final int ULANG_CARI = 10000;
    static long penampung; 

    public static void main(String[] args) {
        int[] data = DataGenerator.buat(10000);

        System.out.println("STUDI KASUS: Manajemen Mahasiswa");
        System.out.println("Atribut    : IPK x 100 (contoh: 350 = IPK 3.50)");
        System.out.println("Jumlah data: " + data.length);
        System.out.println("20 data pertama: "
                + Arrays.toString(Arrays.copyOf(data, 20)));

        pemanasan(data);
        ujiSorting(data);
        ujiSearching(data);
    }

    static void pemanasan(int[] data) {
        for (int i = 0; i < 30; i++) {
            Bubble.sort(Arrays.copyOf(data, 2000));
            Quick.sort(data.clone());
        }
        for (int i = 0; i < 3; i++) {
            for (int n : UKURAN) {
                int[] urut = Arrays.copyOf(data, n);
                Quick.sort(urut);
                for (int target : new int[]{urut[0], urut[n / 2], urut[n - 1], 401}) {
                    ukurLinear(urut, target);
                    ukurFibonacci(urut, target);
                }
            }
        }
    }

    static double ukurLinear(int[] data, int target) {
        double[] waktu = new double[7];
        for (int k = 0; k < waktu.length; k++) {
            long mulai = System.nanoTime();
            for (int u = 0; u < ULANG_CARI; u++) penampung += Linear.cari(data, target);
            waktu[k] = (System.nanoTime() - mulai) / (double) ULANG_CARI;
        }
        Arrays.sort(waktu);
        return waktu[waktu.length / 2];
    }

    static double ukurFibonacci(int[] data, int target) {
        double[] waktu = new double[7];
        for (int k = 0; k < waktu.length; k++) {
            long mulai = System.nanoTime();
            for (int u = 0; u < ULANG_CARI; u++) penampung += Fibonacci.cari(data, target);
            waktu[k] = (System.nanoTime() - mulai) / (double) ULANG_CARI;
        }
        Arrays.sort(waktu);
        return waktu[waktu.length / 2];
    }

    static void ujiSorting(int[] data) {
        System.out.println("\n===== SORTING (waktu = median dari " + ULANG_SORT + " kali) =====");
        System.out.printf("%-7s %-7s %12s %14s %13s%n",
                "n", "Metode", "Waktu (ms)", "Perbandingan", "Pertukaran");
        for (int n : UKURAN) {
            long[] bubble = new long[ULANG_SORT];
            long[] quick = new long[ULANG_SORT];
            for (int u = 0; u < ULANG_SORT; u++) {
                int[] a = Arrays.copyOf(data, n);
                long mulai = System.nanoTime();
                Bubble.sort(a);
                bubble[u] = System.nanoTime() - mulai;

                int[] b = Arrays.copyOf(data, n);
                mulai = System.nanoTime();
                Quick.sort(b);
                quick[u] = System.nanoTime() - mulai;
            }
            Arrays.sort(bubble);
            Arrays.sort(quick);
            System.out.printf("%-7d %-7s %12.4f %14d %13d%n", n, "Bubble",
                    bubble[ULANG_SORT / 2] / 1e6, Bubble.perbandingan, Bubble.pertukaran);
            System.out.printf("%-7d %-7s %12.4f %14d %13d%n", n, "Quick",
                    quick[ULANG_SORT / 2] / 1e6, Quick.perbandingan, Quick.pertukaran);
        }
    }

    static void ujiSearching(int[] data) {
        System.out.println("\n===== SEARCHING (data urut, waktu per pencarian) =====");
        System.out.printf("%-7s %-10s %-6s | %6s %6s %10s | %6s %6s %10s%n",
                "n", "Posisi", "Target",
                "Linear", "Banding", "Waktu(ns)",
                "Fibo", "Banding", "Waktu(ns)");
        for (int n : UKURAN) {
            int[] urut = Arrays.copyOf(data, n);
            Quick.sort(urut);
            String[] posisi = {"Awal", "Tengah", "Akhir", "Tidak ada"};
            int[] target = {urut[0], urut[n / 2], urut[n - 1], 401};

            for (int t = 0; t < target.length; t++) {
                double waktuLinear = ukurLinear(urut, target[t]);
                double waktuFibo = ukurFibonacci(urut, target[t]);
                int iLinear = Linear.cari(urut, target[t]);
                int iFibo = Fibonacci.cari(urut, target[t]);

                System.out.printf("%-7d %-10s %-6d | %6d %6d %10.1f | %6d %6d %10.1f%n",
                        n, posisi[t], target[t],
                        iLinear, Linear.perbandingan, waktuLinear,
                        iFibo, Fibonacci.perbandingan, waktuFibo);
            }
        }
        System.out.println("\nCatatan: kolom Linear/Fibo = indeks ditemukan (-1 = tidak ada)");
    }
}
