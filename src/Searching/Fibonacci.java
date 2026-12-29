package Searching;

public class Fibonacci {
    public static int perbandingan;

    // Syarat: data HARUS sudah urut
    public static int cari(int[] data, int target) {
        perbandingan = 0;
        int n = data.length;

        // Cari bilangan Fibonacci terkecil yang >= n
        int fib2 = 0;
        int fib1 = 1;
        int fib = fib2 + fib1;
        while (fib < n) {
            fib2 = fib1;
            fib1 = fib;
            fib = fib2 + fib1;
        }

        int offset = -1; // batas bagian kiri yang sudah dibuang
        while (fib > 1) {
            int i = Math.min(offset + fib2, n - 1);
            perbandingan++;
            if (data[i] < target) {          // target di kanan
                fib = fib1;
                fib1 = fib2;
                fib2 = fib - fib1;
                offset = i;
            } else if (data[i] > target) {   // target di kiri
                fib = fib2;
                fib1 = fib1 - fib2;
                fib2 = fib - fib1;
            } else {
                return i;
            }
        }

        // Periksa satu elemen yang tersisa
        if (fib1 == 1 && offset + 1 < n) {
            perbandingan++;
            if (data[offset + 1] == target) return offset + 1;
        }
        return -1;
    }
}
