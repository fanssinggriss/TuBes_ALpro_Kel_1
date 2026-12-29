# Tugas Besar Alpro - Kelompok 1 (ALPRO B)

Program Java untuk membandingkan performa Bubble Sort, Quick Sort, Linear Search, dan Fibonacci Search pada studi kasus mahasiswa (data IPK x 100, rentang 0 sampai 400).

## Anggota Kelompok
- Muhammad Habib Fadillah (202510370110034)
- Muhammad Reyhan Febiansyah (202510370110281)
- Jessen Meganathan Santoso (202510370110294)

## Isi Folder src
- `DataGenerator.java` : menjalankan pembuatan 10.000 data acak IPK x 100 dengan seed 42, serta fungsi min dan max
- `Main.java` : menjalankan pengujian sorting (Random, Ascending, Descending) dan searching (Awal, Tengah, Akhir, Tidak ditemukan) pada ukuran 100, 1000, 5000, 10000
- `ChartGenerator.java` : membuat 4 gambar grafik perbandingan
- `Sorting/Bubble.java` : Bubble Sort ascending
- `Sorting/Quick.java` : Quick Sort ascending (pivot berada di tengah)
- `Searching/Linear.java` : Linear Search
- `Searching/Fibonacci.java` : Fibonacci Search (data harus dalam keadaan urut)

## Cara Menjalankan
```powershell
mkdir out -Force
javac -d out src\DataGenerator.java src\ChartGenerator.java src\Main.java src\Sorting\Bubble.java src\Sorting\Quick.java src\Searching\Linear.java src\Searching\Fibonacci.java

java -cp out DataGenerator
java -cp out Main
```

Jika ingin mencari nilai target tertentu (misal 350 untuk IPK 3.50):
```powershell
java -cp out Main 350
```

## Grafik Hasil Pengujian

### Perbandingan Waktu Eksekusi Sorting
![Perbandingan Waktu Eksekusi Sorting](grafik/1_waktu_sorting.png)

### Perbandingan Jumlah Perbandingan Sorting
![Perbandingan Jumlah Perbandingan Sorting](grafik/2_perbandingan_sorting.png)

### Perbandingan Waktu Eksekusi Searching
![Perbandingan Waktu Eksekusi Searching](grafik/3_waktu_searching.png)

### Perbandingan Jumlah Perbandingan Searching
![Perbandingan Jumlah Perbandingan Searching](grafik/4_perbandingan_searching.png)
