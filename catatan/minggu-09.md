# Catatan Minggu 09: Exception Handling

## Tujuan

> - Mendesain exception domain.
> - Memastikan keadaan objek tetap konsisten saat terjadi kegagalan.

## Yang saya kerjakan

Saya memperbarui konstruktor padaa `KuotaHabisException.java`, `PeminjamanBentrokException.java`, serta `StatusTidakSahException.java` dengan menambahkan parameter berupa ID peminjam dan jumlah kuota, kode aset, serta status asal dan tujuan, sekaligus memperjelas isi pesan errorr agar sesuai dngan penyebab kesalahan. Setelah itu, saya mengisi method `ubahStatus` pada `Peminjaman.java` dan method `ajukan` pada `JadwalPeminjaman.java`, Saya juga menambahkan pengujian untuk keputusan yang saya pilih di `mahasiswa/KeputusanMinggu09Test.java` dan mencatat keputusannya di `docs/asumsi.md`, Setelah semua selesai saya jalankan `.\scripts\uji.ps1 9` kemudian saya mencaatat semua ynag saya lakukan di minggu ini di `catatan/minggu-09`.

## Keputusan desain

Pada exception, saya memilih pesan yng langsung memberi tahu masalahnya.`PeminjamanBentrokException.java` menyebut kode aset, `KuotaHabisException.java` menyebut ID peminjam dan angka kuota , sedangkan `StatusTidakSahException.java` menyebut status asal dan status tujuan. Menurut saya, hal ini penting karena orang yang membaca log membutuhkan informasi tentang objek mana yng mengalami kesalahan. Jadi seperti, ketika petugas menerima laporan bahwa terjadi masalah pada peminjaman, petugas bisa langsung mmengetahui aset atau peminjam yang bermasalah tanpa harus mencari tahu dari awal.

Untuk `ubahStatus` , saya memeriksa terlebih dhulu apakah perpindahan status diperbolehkan sebelum mengubah status peminjaman. Jika perpindahan tidak sah, method langsung melempar `StatusTidakSahException.java` dan status lama tetap dipertahankan. Saya juga membuat status akhir seperti **DITOLAK**, **DIBATALKAN**, dan **DIKEMBALIKAN** tidak bisa berpindah lagi ke status lainn. Sepertti, ketika pengajuan peminjaman sudah ditolak, keputusan tersebut sudah final sehingga tidak bisa langsung diubah menjadi disetujui tanpa melalui proses pengajuan baru.

Untuk `ajukan`, saya melakukan pemeriksaan bentrok terlebih dahulu, kemudian pemeriksaan kuota laptop, dan setelah semua pemeriksaan berhasil, peminjaman baru ditambahkan ke jadwal. Kuota hanya berlaku untuk laptop dan dihitung berdasarkan peminjaman berstatus **DISETUJUI** atau **DIPINJAM** milik peminjam yang sama . Peminjaman berstatus **DIAJUKAN** tidak dihitung karena pengajuan tersebut belum tentu disetujui. Misalnya, seorang mahasiswa mengajukan dua laptop, tetapi kedua pengajuannya belum disetujui petugas. Kedua pengajuan tersebut belum mengurangi kuotanya karena mahasiswa tersebut belum mendapatkan persetujuan peminjaman. Keputusan ini saya tulis di A-04.

Dalam pengecekan **bentrok**, saya memutuskan bahwa semua peminjaman yang sudah tersimpan di jadwal tetap diperiksa tanpa membedakan statusnya. Artinya, peminjaman berstatus **DITOLAK** maupun **DIBATALKAN** tetap menempati jadwal dan masih dapat menyebabkan bentrok apabila aset yang digunakan sama serta waktu peminjamannya tumpang tindih. Misalnya, seseorang mengajukan aula pukul 09.00–11.00, tetapi pengajuannya ditolak. Jika orang lain mengajukan aula yang sama pukul 10.00–12.00, pengajuan baru tetap dianggap bentrok sesuai aturan yang saya pilih. Saya mempertahankan aturan ini agar pengecekan bentrok pada method `bentrok()` dan `ajukan()` tetap konsisten. Keputusan ini saya tulis di A-05.

## Kendala

Bagian yang paling membuat saya terkenndala adalh menentukan apakah peminjaman berstatus **DITOLAK** dan **DIBATALKAN** masih dianggap menempati jadwal atau tidak. Awalnya saya menganggap kedua status tersebut seharusnya tidak lagi menyebabkan bentrok karena peminjamannya sudah ditolak atau dibatalkan. Namun, setelah mempertimbangkan kembali aturan yang sudah digunakan pada minggu 7 , saya memutuskan untuk tetap menganggap keduanya menempati jadwal agar aturan pada method bentrok dan ajukan tetap konsisten.S Saya kemudian menyesuaikan pengecekan bentrok agar tidak melewati kedua status tersebut.

Kendala lainnya adalah menentukan jumlh kuota laptop yang sedang digunakan oleh peminjam. Saya harus memastikan bahwa yang dihitung hanya aset berjenis laptop, milik peminjam yang sama, dan memiliki status **DISETUJUI** atau **DIPINJAM**. Saya menyelesaikannya dengan menggunakan beberapa filter pada daftar peminjaman sebelum menghitung jumlahnya. Jadi , peminjaman yang masih berstatus **DIAJUKAN** tidak ikut mengurangi kuota laptop.

## Kuis
---
### Soal
---
1. Apa beda checked dan unchecked exception, dan kapan memilihnya?
2. Mengapa validasi dilakukan sebelum mengubah keadaan objek?
3. Mengapa try-with-resources lebih baik daripada finally manual?

---
### Jawaban
---
1. Checked exception adalah exception ynag wajib ditangani menggunakan `try-catch` atau `throws`. Biasanya digunakan untuk kesalahan yang mungkin terjadi di luar kendali program, seperti file tidak ditemukan atau koneksi database gagal.Kemudian unchecked exception adalah exception ynag tidak wajib ditangani karena tidak diperiksa oleh compiler. Biasanya digunakan untuk kesalahan pemrograman atau kondisi yang tidak sesuai, seperti mengakses objek bernilai `null` atau indeks array di luar batas.
2. Validasi dilakukan sebelum mengubah keadaan objek agar objek tetap utuh saat terjadi kegagalan. Jikaa objek diubah lebih dulu lalu baru diperiksa, exception yangmuncul akan meninggalkan objek dalam keadaan yang tidak lengkap, sehingga datanya tidak konsisten.
3. Try-with-resources lebih baik karena resource ditutup secara otomatis setelah digunakan, termasuk ketika terjadi exception. Dengan begitu, kode lebih singkat dan mengurangi risiko lupa menutup resource dibandingkan menggunakan `finally` secara manual yangg harus menulis kode penutupan resource sendiri dan memastikan resource tetap ditutup meskipun terjadi exception.

## Penggunaan AI

- Alat yang dipakai: DeepSeek
- Bagian yang dibantu AI: Membantu memahami penggunaan exception, aturan perpindahan status peminjaman, pengecekan bentrok, serta melakukan pengecekan kode yang gagagl.
- Prompt utama:
    - Jelaskan bagaimana method ajukan memeriksa bentrok dan kuota laptop? kemmudian gunakan contoh kasus nyatanya
    - Bantu saya memahami hasil tes yang gagal dan tunjukkan bagian kode yang perlu diperbrui
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan agar method `bentrok` mengabaikan peminjaman yang berstatus DITOLAK dan DIBATALKAN supaya slot waktunya bisa digunakan kembali. Namun, sayya tidak mengikuti saran tersebut karena saya ingin mempertahankan aturan pada minggu 7 dan tidak mengubah cara kerja method yang sudah dibuat sebelummnya . Saya juga memilih tetap menggunakan StatusPeminjaman sebagai tipe parameter pada exception status, karena penggunaan enum membuat pilihan status lebih terkontrol dan mengurangi risiko kesalahan penulisan.
- Satu hal yang saya pahami lebih baik sekarang: exception bukan cuma alat untuk menandai error, tetapi juga bagian dari aturan bisnis.jadi, pengecekan harus dilakukan sebelum objek diubah supaya kegagalan tidak meninggalkan data yang setengah jadi.

## Hasil
```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 9
Menjalankan tes minggu 1 sampai 9  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9)
[INFO] Scanning for projects...
[INFO] Loaded 24727 auto-discovered prefixes for remote repository central (prefixes-central.txt)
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
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.117 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 56, Failures: 0, Errors: 0, Skipped: 0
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
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.027 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [ 12.655 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  1.689 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  15.802 s
[INFO] Finished at: 2026-12-03T19:00:57+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> 
```