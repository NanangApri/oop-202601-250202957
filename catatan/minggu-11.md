# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Tujuan

> - Memisahkan akses data dari logika bisnis dengan DAO.
> - Mengakses PostgreSQL dengan JDBC secara aman.

## Yang saya kerjakan

Saya melengkapi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` supaya data aset dan peminjaman bisa disimpan ke PostgreSQL lalu dibaca kembali,untuk Semua query saya tulis dengan `PreparedStatement` dan parameter `?`, lalu koneksi, statement, dan result set syaa tutup memakai try-with-resources. Kalau terjadi `SQLException`, galatnya saya bungkus menjadi `DataAksesException` dengan pesan yang menyebut kode atau id terkait,untuk mengubah baris database menjadi objek aset, saya memakai `AsetFactory.buat`, lalu status dan kondisinya dipulihkan lewat setter. Saya juga mengisi berkas `.env` di lokal dan menjalankan PostgreSQL lewat Docker Compose untuk menguji kesepuluh tes `Minggu11DaoTest`, sselain itu, saya juga memperbarui `scripts/uji.ps1` dan `scripts/uji.sh` agar membaca `.env` secara otomatis kalau variabel lingkungannya belum ada, sehingga tes `Minggu11DaoTest` tidak lagi ter-skip saat dijalankan dari terminal baru,lalu saaya juga mengubah `docker-compose.yml` supaya port host mengikuti `DB_PORT` dengan bawaan 5432, lalu di `.env` lokal saya isi `DB_PORT=5433` dan `DB_URL` dengan port 5433 karena port 5432 di laptop saya sudah dipakai PostgreSQL lain, kemudian keputusan saya tentang cara memetakan hierarki aset ke satu tabel saya, saya catat di `docs/asumsi.md`, Setelah semua selesai saya jalankan `.\scripts\uji.ps1 11` kemudian saya mencaatat semua ynag saya lakukan di minggu ini di `catatan/minggu-11`.

## Keputusan desain

Saya memakai skema yang sudah disediakan tanpa mengubah tabel, yaitu satu tabel `aset` untuk seluruh hierarki. Kolom `jenis` menjadi pembeda antara `RUANG`, `LAPTOP`, dan `ALAT_LAB`, sedangkan kolom khusus tiap jenis saya isi hanya untuk jenis yang memakainya dan saya beri `NULL` untuk jenis lain. Saat membaca baris, nilai `jenis` saya teruskan ke `AsetFactory.buat` bersama atribut yang sesuai, baru setelah itu status dan kondisi diisi dari kolom database. Dengan cara ini pembuatan objek tetap lewat satu pintu seperti aturan minggu 10, dan `JdbcAsetDAO` tidak perlu menulis `new Ruang` atau `new Laptop` sendiri. Keputusan ini saya catat sebagai A-08 di `docs/asumsi.md`.

Untuk peminjaman, saya memilih query `JOIN` antara tabel `peminjaman` dan `peminjam` saat mengambil data berdasarkan id. Alasannya supaya nama peminjam langsung didapat dalam satu query, sedangkan asetnya tetap dimuat lewat `asetDao.cariByKode` sesuai yang diminta. Status peminjaman yang dibaca dari database saya pasang memakai `setStatusDariPenyimpanan`, bukan `ubahStatus`, karena data yang sudah tersimpan tidak perlu diperiksa ulang aturan perpindahannya. Waktu `LocalDateTime` saya ubah ke `Timestamp` saat menyimpan dan sebaliknya saat membaca.

## Kendala

Bagian yang sempat membuat saya bingung adalah menentukan kolom mana saja yang harus diisi untuk tiap jenis aset. Awalnya saya sempat berpikir cukup mengisi kolom yang dipakai saja, tetapi PreparedStatement tetap perlu menyebut semua kolom agar jumlah placeholder cocok dengan urutan nilainya. Akhirnya saya buat satu method bantu untuk mengisi kolom jenis berdasarkan `instanceof`, lalu memakai `setNull` dengan tipe `INTEGER` atau `VARCHAR` untuk kolom yang tidak terpakai. Method itu dipakai di `simpan` dan `perbarui` dengan posisi parameter awal yang berbeda.

Kendala lain ada di lingkungan lokal. Di laptop saya sudah ada PostgreSQL lain yang memakai port 5432, sehingga koneksi ke `localhost:5432` malah masuk ke database itu dan diminta kata sandi berbeda. Selain itu, kalau skrip uji dijalankan dari terminal baru tanpa mengatur variabel lingkungan, `Minggu11DaoTest` akan dilewati semua. Saya memperbaiki `scripts/uji.ps1` dan `scripts/uji.sh` agar membaca `.env` otomatis bila variabelnya belum ada, lalu membuat port host di `docker-compose.yml` mengikuti `DB_PORT` dengan bawaan 5432. Di `.env` lokal saya isi `DB_PORT=5433` dan `DB_URL` port 5433 supaya tidak bentrok, tanpa mengubah skema maupun tes. Setelah itu `.\scripts\uji.ps1 -Minggu 11` menjalankan kesepuluh tes DAO dengan `Skipped: 0`, termasuk tes masukan berbahaya `"X'; DROP TABLE aset;--"` yang tersimpan apa adanya dan tes kode ganda yang menghasilkan `DataAksesException`.

## Kuis
---
### Soal
---
1. Mengapa SQL tidak boleh ada di kelas layanan?
2. Apa yang terjadi bila input digabung ke string SQL?
3. Mengapa koneksi harus ditutup, dan bagaimana caranya?

---
### Jawaban
---
1. SQL tdak boleh ada di kelas layanan karena kelas layanan bertugas mengatur logika bisnis, sedangkan SQL bertugas mengakses database. Dengan memisahkannya ke kelas DAO,kode menjadi lebih rapi, mudah diperbaiki  , dan mudah diuji.
2. Input yang digabung ke string SQL bisa dibaca database sebagai bagian dari perintah dan dapat menyebabkan SQL Injection, bukan sebagai data biasa . Akibatnya orang bisa menyisipkan perintah lain, misalnya mengubah atau menghapus tabel. 
3. Koneksi dan statement memakai sumber daya terbatas di database. Kalau tidak ditutup, koneksi bisa menumpuk dan database akhirnya menolak sambungan baru. Cara paling rapi adalah try-with-resources: resource ditutup otomatis dalam urutan terbalik, termasuk ketika terjadi exception, jadi tidak perlu blok `finally` manual.

## Penggunaan AI

- Alat yang dipakai: DeepSeek
- Bagian yang dibantu AI: `JdbcAsetDAO` (method bantu pemetaan baris) dan `JdbcPeminjamanDAO` (`simpan`, `cariById`, `perbaruiStatus`).
- Prompt utama:
    - Jelaskan cara memetakan baris tabel `aset` ke `Ruang`, `Laptop`, dan `AlatLab` lewat `AsetFactory` tanpa menambah comment di kode.
    - Bantu cek kenapa tes DAO gagal terhubung ke PostgreSQL padahal container sudah jalan.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan memisahkan kolom SQL ke sebuah konstanta yang digabung ke string query. Saya ubah menjadi string query utuh di tiap method supaya tidak ada penggabungan string pada SQL sama sekali dan lebih mudah dibaca. AI juga sempat menyarankan membuat tabel terpisah per jenis aset, tetapi saya tolak karena skema satu tabel sudah cukup dan tidak perlu mengubah `sql/schema.sql`.
- Satu hal yang saya pahami lebih baik sekarang: `PreparedStatement` bukan sekadar pengganti string biasa, tetapi cara agar input tidak pernah ikut dibaca sebagai perintah SQL. Selain itu, memisahkan SQL di kelas DAO membuat aturan bisnis dan urusan database tidak saling bergantung.

## Hasil
```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 11
Menjalankan tes minggu 1 sampai 11  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11)
[INFO] Scanning for projects...
[INFO] Loaded 25052 auto-discovered prefixes for remote repository central (prefixes-central.txt)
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
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.151 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.043 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.084 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.033 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.034 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Running id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.457 s -- in id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 87, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] 
[INFO] -----------------------------------------------< id.ac.upb:asetpinjam-api >-----------------------------------------------
[INFO] Building Aset-Pinjam API (minggu 12-15) 0.1.0                                                                        [3/3]
[INFO]   from api\pom.xml
[INFO] ---------------------------------------------------------[ jar ]----------------------------------------------------------
[WARNING] 1 problem was encountered while building the effective model for 'org.springdoc:springdoc-openapi-starter-webmvc-ui:jar:2.8.9' during dependencycollection step for project (use -X to see details)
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
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.040 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  6.336 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  2.289 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  10.535 s
[INFO] Finished at: 2026-12-25T10:24:39+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957>  
```
