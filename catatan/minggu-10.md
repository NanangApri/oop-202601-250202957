# Catatan Minggu 10: Design Pattern dan Testing

## Tujuan

> - Menerapkan pola Strategy dan Factory.
> - Menulis unit test sendiri.

## Yang saya kerjakan

Saya mengisi method `buat` pada `core/src/main/java/id/ac/upb/asetpinjam/factory/AsetFactory.java` agar bisa menghasilkan `Ruang`, `Laptop`, atau `AlatLab` berdasarkan `JenisAset` yang diminta. Setelah itu saya melengkapi `core/src/main/java/id/ac/upb/asetpinjam/denda/LayananDenda.java` supaya `AturanDenda` masuk lewat konstruktor dan disimpan pada field final. Saya juga menulis empat belas tes di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/KeputusanMinggu10Test.java`. Tes tersebut mencakup pembuatan aset, penolakan masukan yang salah, pemakaian strategi denda, serta pengujian pendukung untuk keputusan yang relevan di `docs/asumsi.md`, selanjutnya saya juga membuat sebuah laporan singkat di `/docs/templates/laporan_minggu-10` tentang manfaat testing. Setelah semua selesai saya jalankan `.\scripts\uji.ps1 10` kemudian saya mencaatat semua ynag saya lakukan di minggu ini di `catatan/minggu-10`.

## Keputusan desain

Pada `AsetFactory`, saya memakai `switch` berdasarkan jenis aset. Sebelum objek dibuat, jumlah atribut diperiksa lebih dulu, lalu nilai angka dan nama enum diubah ke tipe yang sesuai. Validasi isi seperti kapasitas harus lebih dari nol saya biarkan tetap di konstruktor `Ruang`, `Laptop`, dan `AlatLab` agar aturannya tidak ditulis dua kali. Dengan cara ini, semua pembuatan aset lewat satu pintu dan pesan kesalahannya tetap konsisten.

Untuk `LayananDenda`, `AturanDenda` saya simpan di field final dan nilainya diperiksa di konstruktor. Method `hitung` hanya meneruskan pekerjaan ke strategi tersebut. Saya memilih cara ini karena kelas layanan tidak perlu tahu rumus denda yang sedang dipakai. Kalau nanti ada aturan baru, cukup menambah implementasi `AturanDenda` lain tanpa mengubah `LayananDenda`. Kedua keputusan minggu ini saya catat sebagai A-06 untuk pemusatan pembuatan aset dan A-07 untuk penyuntikan strategi denda di `docs/asumsi.md`.

Tes yang saya anggap paling penting pada minggu ini adalah tes yang langsung menjaga dua aturan utama. Pertama, `AsetFactory.buat` harus menerima atribut sesuai jenis: RUANG memakai kapasitas, LAPTOP memakai spesifikasi dan nomor inventaris, sedangkan ALAT_LAB memakai laboratorium dan tingkat risiko. Tes ini juga memastikan jumlah atribut yang salah, angka yang tidak valid, atau jenis null berhenti dengan `IllegalArgumentException`. Kedua, `LayananDenda` harus memakai strategi yang diberikan lewat konstruktor, hasilnya mengikuti strategi tersebut, dan strategi null ditolak. Pengujian lain yang mengacu ke `docs/asumsi.md` saya perlakukan sebagai pengujian pendukung, bukan fokus utama minggu ini, karena keputusan-keputusan itu sudah dibahas pada minggu sebelumnya.

Jumlah tes buatan sendiri yang saya tulis ada empat belas, semuanya di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/KeputusanMinggu10Test.java`. Jumlahnya sudah melewati batas minmal delapan tes. isinya saya bagi ke beberapa kelompok: pembuatan aset lewat factory, penolakan masukan yang tidak valid, pemakaian strategi denda, serta keputusan pendukung di `docs/asumsi.md`.

## Kendala

Bagian yang sempat membingungkan adalah membedakan antara jumlah atribut ynag salah dan nilai atribut yang salah. Kalau keduanya diperiksa sekaligus, pesan kesalahannya jadi kurang jelas. Saya akhirnya memeriksa panjang array terlebih dahulu, baru setelah itu mengubah angka dan enum. Dengan urutan seperti ini, penyebab kegagalan bisa diketahui lebih cepat.

Kendala lain muncul saat mengubah nama tingkat risiko menjadi `TingkatRisiko`. Method `valueOf` melempar `IllegalArgumentException` untuk nama yang tidak dikenal, tetapi bisa melempar `NullPointerException` kalau nilainya null. Supaya semua kesalahan tetap masuk ke jenis exception yang sama, saya menangkap keduanya lalu membungkusnya menjadi `IllegalArgumentException`.

Hal lain yang sempat saya ragukan adalah menentukan tes mana yang perlu dibuat sendiri. Tes bawaan dosen sudah menguji kasus yang jelas, jadi saya membagi fokus tes buatan sendiri: bagian utama untuk aturan minggu 10 (factory dan strategy), lalu bagian pendukung untuk keputusan yang relevan di `docs/asumsi.md`. Dengan begitu, tes tidak sekadar mengulang, tetapi tetap menjaga aturan yang saya ambil.

## Kuis
---
### Soal
---
1. Kapan memilih Strategy daripada if-else bertingkat?
2. Mengapa Factory memusatkan pembuatan objek?
3. Apa ciri tes yang baik dibanding tes yang rapuh?

---
### Jawaban
---
1. Strategy digunakan ketika suatu program memiliki beberapa aturan atau proses yang sering berubah dan perlu dipisahkan agar lebih mudah diatur, diperbarui,serta dikembangkan tanpa mengubah keseluruhan kode program.Sedangkan kalau memilih if-else bertingkat yang dapat membuat kondisi semakin banyak dan kode lebih sulit diperbarui ketika ada metode pembayaran baru .
2. Factory memusatkan pembuatan objek agar proses pembuatan tidak tersebar dibanyak bagian kode ,sehingga pengelolaan dan perubahan objek menjadi lebih mudah tanpa harus mengubah banyak bagian program.
3. Tes yang baik memiliki ciri ciri hasil yang konsisten, mudah dipahami, dan mampu mendeteksi kesalahan sesuai dengan fungsi yang diuji. sedangkan, tes yang rapuh memiliki ciri ciri mudah gagal akibat perubahan kecil pada kode, meskipun fungsi utama program masih berjalan dengan benar.

## Penggunaan AI

- Alat yang dipakai: DeepSeek
- Bagian yang dibantu AI: `AsetFactory.buat`, `LayananDenda`, dan penyusunan `mahasiswa/KeputusanMinggu10Test.java`.
- Prompt utama:
    - Bantu saya memetakan aturanAsetFactory.buat ke kode, terutama caraa membedakan jumlah atribut yang salah dan nilai atribut yang tidak validd
    - Periksa apakah tes yang saya tulis sudah mencakup aturan utama minggu 10 dan keputusan yang relevan di docs/asumsi.md inni
    - Jelaskan kenapa strategi null sebaiknya ditolak di konstruktor LayananDenda
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan pemisahan method bantu untuk parsing angka dan enum. Saya tidak memakai saran itu karena kasusnya masih sedikit dan `switch` langsung lebih mudah saya jelaskan. Saya menolak ide menambah tes untuk semua method lain, karena fokus minggu ini adalah Factory, Strategy, dan keputusan yang tercatat di `docs/asumsi.md`.
- Satu hal yang saya pahami lebih baik sekarang: Strategy membuat aturan bisa diganti tanpa menyentuh kelas pemakainya, sedangkan Factory membuat proses pembuatan objek dan validasinya terkumpul di satu tempat yang mudah diuji.

## Hasil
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