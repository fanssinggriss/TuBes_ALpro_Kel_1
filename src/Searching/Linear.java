package Searching;

public class Linear {
    public static int perbandingan;

    // Memeriksa data satu per satu dari depan
    public static int cari(int[] data, int target) {
        perbandingan = 0;
        for (int i = 0; i < data.length; i++) {
            perbandingan++;
            if (data[i] == target) return i;
        }
        return -1;
    }
}
