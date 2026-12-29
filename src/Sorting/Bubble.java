package Sorting;

public class Bubble {
    public static long perbandingan;
    public static long pertukaran;

    // Membandingkan dua data bersebelahan, lalu menukar jika urutannya salah
    public static void sort(int[] data) {
        perbandingan = 0;
        pertukaran = 0;
        int n = data.length;
        for (int i = 0; i < n - 1; i++) {
            boolean adaTukar = false;
            for (int j = 0; j < n - 1 - i; j++) {
                perbandingan++;
                if (data[j] > data[j + 1]) {
                    int temp = data[j];
                    data[j] = data[j + 1];
                    data[j + 1] = temp;
                    pertukaran++;
                    adaTukar = true;
                }
            }
            if (!adaTukar) break; // data sudah urut
        }
    }
}
