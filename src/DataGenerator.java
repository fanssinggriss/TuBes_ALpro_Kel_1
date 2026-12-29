import java.util.Random;

public class DataGenerator {
    // Studi kasus: Manajemen Mahasiswa, atribut IPK x 100 (0 - 400)
    // Seed 42 membuat data acaknya selalu sama setiap dijalankan
    public static int[] buat(int jumlah) {
        Random rand = new Random(42);
        int[] data = new int[jumlah];
        for (int i = 0; i < data.length; i++) data[i] = rand.nextInt(401);
        return data;
    }
}
