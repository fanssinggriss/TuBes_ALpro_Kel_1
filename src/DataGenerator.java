import java.util.Random;

public class DataGenerator {
    public static final String NAMA_KASUS = "Manajemen Mahasiswa";
    public static final String ATRIBUT = "IPK x 100";
    public static final int NILAI_MINIMUM = 0;
    public static final int NILAI_MAKSIMUM = 400;
    public static final int SEED = 42;

    public static int[] buat(int jumlah) {
        Random rand = new Random(SEED);
        int[] data = new int[jumlah];
        for (int i = 0; i < data.length; i++) {
            data[i] = NILAI_MINIMUM + rand.nextInt(NILAI_MAKSIMUM - NILAI_MINIMUM + 1);
        }
        return data;
    }

    public static int cariMin(int[] data) {
        int min = data[0];
        for (int i = 1; i < data.length; i++) {
            if (data[i] < min) min = data[i];
        }
        return min;
    }

    public static int cariMax(int[] data) {
        int max = data[0];
        for (int i = 1; i < data.length; i++) {
            if (data[i] > max) max = data[i];
        }
        return max;
    }

    public static void main(String[] args) {
        int jumlahData = 10000;
        int[] data = buat(jumlahData);

        System.out.println("STUDI KASUS: " + NAMA_KASUS);
        System.out.println("Atribut: " + ATRIBUT);
        System.out.println("Jumlah data: " + jumlahData);
        System.out.println("\n20 data pertama:");
        for (int i = 0; i < 20; i++) {
            System.out.print(data[i] + " ");
        }
        System.out.println("\n\nNilai minimum: " + cariMin(data));
        System.out.println("Nilai maksimum: " + cariMax(data));
    }
}
