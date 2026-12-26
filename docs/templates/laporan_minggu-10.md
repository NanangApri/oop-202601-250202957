# Laporan Singkat Minggu 10

## 1. Tujuan dan ruang lingkup

Minggu ini saya mengerjakan dua pola desain yang sudah disiapkan di proyek Aset-Pinjam, yaitu Factory pada `AsetFactory` dan Strategy pada `LayananDenda`. Saya juga menulis tes sendiri di `mahasiswa/KeputusanMinggu10Test.java`. Tes itu saya pakai untuk memeriksa pembuatan aset, cara kerja aturan denda, dan keputusan pendukung yang relevan di `docs/asumsi.md`.

## 2. Desain

`AsetFactory` saya jadikan satu pintu untuk membuat aset. Method `buat` menerima jenis aset, lalu memilih kelas yang sesuai, yaitu `Ruang`, `Laptop`, atau `AlatLab`. Sebelum objek dibuat, jumlah atribut diperiksa lebih dulu. Setelah itu, teks untuk kapasitas atau tingkat risiko diubah ke tipe yang benar. Validasi isi seperti kapasitas harus lebih dari nol tetap saya serahkan ke konstruktor masing-masing kelas. Alasannya sederhana: aturan itu sudah ada di sana, jadi tidak perlu ditulis ulang di factory.

`LayananDenda` memakai pola Strategy. `AturanDenda` saya simpan di field final dan saya masukkan lewat konstruktor. Method `hitung` tidak menghitung apa pun sendiri; tugasnya hanya meneruskan aset dan jumlah hari terlambat ke strategi yang sedang dipakai. Dengan cara ini, kelas layanan tidak perlu tahu rumus denda yang aktif. Kalau nanti ada aturan baru, saya cukup menambah implementasi `AturanDenda` lain tanpa mengubah `LayananDenda`.

## 3. Hasil

```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 10
Menjalankan tes minggu 1 sampai 10  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10)
[INFO] Scanning for projects...
[INFO] Loaded 24837 auto-discovered prefixes for remote repository central (prefixes-central.txt)
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Build Order:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601)                                                                                             [pom]
[INFO] Aset-Pinjam Core (minggu 1-11)                                                                                       [jar]
[INFO] Aset-Pinjam API (minggu 12-15)                                                                                       [jar]
[INFO] 
[INFO] ---------------------------------------------< id.ac.upb:asetpinjam-parent >----------------------------------------------
[INFO] Building Aset-Pinjam (OOP 202601) 0.1.0                                                                              [1/3]
[INFO]   from pom.xml
[INFO] ---------------------------------------------------------[ pom ]----------------------------------------------------------
[INFO] 
[INFO] ----------------------------------------------< id.ac.upb:asetpinjam-core >-----------------------------------------------
[INFO] Building Aset-Pinjam Core (minggu 1-11) 0.1.0                                                                        [2/3]
[INFO]   from core\pom.xml
[INFO] ---------------------------------------------------------[ jar ]----------------------------------------------------------
[INFO] Loaded 64 auto-discovered prefixes for remote repository apache.snapshots (prefixes-apache.snapshots.txt)
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ asetpinjam-core ---
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.14.1:compile (default-compile) @ asetpinjam-core ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.3.1:testResources (default-testResources) @ asetpinjam-core ---
[INFO] skip non existing resourceDirectory C:\Users\LENOVO LOQ\oop-202601-250202957\core\src\test\resources
[INFO] 
[INFO] --- compiler:3.14.1:testCompile (default-testCompile) @ asetpinjam-core ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- surefire:3.5.6:test (default-test) @ asetpinjam-core ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.254 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.043 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.071 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 77, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] 
[INFO] -----------------------------------------------< id.ac.upb:asetpinjam-api >-----------------------------------------------
[INFO] Building Aset-Pinjam API (minggu 12-15) 0.1.0                                                                        [3/3]
[INFO]   from api\pom.xml
[INFO] ---------------------------------------------------------[ jar ]----------------------------------------------------------
[WARNING] 1 problem was encountered while building the effective model for 'org.springdoc:springdoc-openapi-starter-webmvc-ui:jar:2.8.9' during dependency collection step for project (use -X to see details)
[WARNING] 1 problem was encountered while building the effective model for 'org.springdoc:springdoc-openapi-starter-webmvc-api:jar:2.8.9' during dependency collection step for project (use -X to see details)
[WARNING] 1 problem was encountered while building the effective model for 'org.springdoc:springdoc-openapi-starter-common:jar:2.8.9' during dependency collection step for project (use -X to see details)
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ asetpinjam-api ---
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.14.1:compile (default-compile) @ asetpinjam-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.3.1:testResources (default-testResources) @ asetpinjam-api ---
[INFO] skip non existing resourceDirectory C:\Users\LENOVO LOQ\oop-202601-250202957\api\src\test\resources
[INFO] 
[INFO] --- compiler:3.14.1:testCompile (default-testCompile) @ asetpinjam-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- surefire:3.5.6:test (default-test) @ asetpinjam-api ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.067 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  6.146 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  4.594 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  14.964 s
[INFO] Finished at: 2026-12-11T07:11:05+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> 
```

Tautan Commit: https://github.com/NanangApri/oop-202601-250202957/commit/e4c40a9

## 4. Keputusan dan asumsi

Keputusan yang paling relevan pada minggu ini saya catat sebagai A-06 dan A-07 di `docs/asumsi.md`. A-06 memusatkan pembuatan aset di `AsetFactory.buat`: atribut harus sesuai jenis (RUANG: kapasitas; LAPTOP: spesifikasi dan nomor inventaris; ALAT_LAB: laboratorium dan tingkat risiko), dan jumlah atribut yang salah, angka yang tidak valid, atau jenis null harus ditolak dengan `IllegalArgumentException`. A-07 menetapkan bahwa `LayananDenda` menerima `AturanDenda` lewat konstruktor, menyimpannya di field final, dan menolak strategi null. Keputusan lain di `docs/asumsi.md` tetap menjadi acuan pengujian pendukung, bukan fokus utama minggu ini.

## 5. Kendala dan solusi

1. Membedakan jumlah atribut yang salah dari nilai atribut yang salah. Kalau keduanya diperiksa sekaligus, pesan kesalahannya jadi kabur. Solusinya, panjang array diperiksa lebih dulu, baru nilai diubah ke tipe yang sesuai.
2. Mengubah nama tingkat risiko menjadi enum. Method `valueOf` melempar `IllegalArgumentException` untuk nama yang tidak dikenal, tetapi bisa melempar `NullPointerException` kalau nilainya null. Saya menangkap keduanya lalu mengubahnya menjadi `IllegalArgumentException` agar semua kesalahan masukan punya jenis ynag sama.
3. Menentukan tes yang layak dibuat sendiri. Tes bawaan dosen sudah menguji kasus yang jelas, jadi saya membagi fokus tes buatan sendiri: aturan utama minggu 10 (factory dan strategy) dan keputusan pendukung di `docs/asumsi.md`. Dengan begitu, tes tidak sekadar mengulang, tetapi tetap menjaga aturan yang saya ambil.

## 6. Refleksi

Kalau mengulang minggu ini, saya akan menulis tes lebih dulu sebelum merapikan kode. Selama mengerjakan, saya sempat menyesuaikan kode dan tes secara bergantian. Kalau tesnya dibuat lebih awal, batas antara aturan factory, konstruktor, dan strategi denda akan terlihat lebih jelas sejak awal.

## Tes yang Paling Penting

1. Tes A-06 pada `AsetFactory.buat`. Tes ini memastikan atribut sesuai jenis: RUANG memakai kapasitas, LAPTOP memakai spesifikasi dan nomor inventaris, sedangkan ALAT_LAB memakai laboratorium dan tingkat risiko. Tes ini juga memastikan jumlah atribut yang salah, angka yang tidak valid, dan jenis null berhenti dengan `IllegalArgumentException`.
2. Tes A-07 pada `LayananDenda`. Tes ini memastikan strategi benar-benar disuntikkan lewat konstruktor, hasilnya mengikuti strategi yang diberikan, dan strategi null ditolak.
3. Tes pendukung yang mengacu ke `docs/asumsi.md`. Bagian ini menjaga keputusan yang sudah diambil pada minggu sebelumnya, tetapi bukan fokus utama minggu 10.

## Manfaat Testing

Manfaat testing yang paling terasa bagi saya adalah aturan yang tadinya hanya saya pahami di kepala sekarang punya bentuk yang bisa diperiksa. Tes memaksa saya menuliskan contoh konkret, misalnya kapasitas nol harus ditolak atau strategi null tidak boleh diterima. Dari situ, saya jadi lebih cepat menemukan bagian yang belum sesuai.

Tes juga berguna saat kode berubah. Kalau nanti ada penyesuaian di `AsetFactory` atau `LayananDenda`, tes yang sudah ada bisa langsung memberi tanda kalau perilaku lama ikut berubah. Saya tidak perlu mengingat-ingat semua kasus satu per satu. Dari tes yang saya tulis, pembagian tugas antar kelas juga jadi lebih kelihatan:factory mengurus pembuatan dan jumlah atribut, konstruktor mengurus isi objek, sedangkan strategi mengurus rumus denda.

Satu hal lagi yang saya rasakan: menulis tes membuat saya llebih berhati-hati saat memilih kasus uji. Tidak semua hal perlu diuji dengan cara yang sama. Kasus normal, batas, dan masukan salah punya peran sendiri. Tes yang baik menurut saya adalah tes yang jelas maksudnya, stabil, dan gagal hanya ketika aturan yang diuji memang dilanggar.
