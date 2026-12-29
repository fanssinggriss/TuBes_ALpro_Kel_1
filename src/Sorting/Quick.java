package Sorting;

public class Quick {
    public static long perbandingan;
    public static long pertukaran;

    public static void sort(int[] data) {
        perbandingan = 0;
        pertukaran = 0;
        quickSort(data, 0, data.length - 1);
    }

    // Pilih pivot di tengah, pisahkan data kecil ke kiri dan besar ke kanan,
    // lalu ulangi pada kedua bagian (rekursif)
    private static void quickSort(int[] data, int kiri, int kanan) {
        if (kiri >= kanan) return;
        int pivot = data[(kiri + kanan) / 2];
        int i = kiri;
        int j = kanan;
        while (i <= j) {
            while (data[i] < pivot) { i++; perbandingan++; }
            perbandingan++;
            while (data[j] > pivot) { j--; perbandingan++; }
            perbandingan++;
            if (i <= j) {
                int temp = data[i];
                data[i] = data[j];
                data[j] = temp;
                pertukaran++;
                i++;
                j--;
            }
        }
        quickSort(data, kiri, j);
        quickSort(data, i, kanan);
    }
}
