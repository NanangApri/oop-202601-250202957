# Laporan Singkat Minggu 11

## 1. Tujuan dan ruang lingkup

Pada minggu 11 saya mengerjakan bagian persistensi data, yaitu menghubungkan proyek Aset-Pinjam ke PostgreSQL melalui JDBC dengan pola DAO. Saya melengkapi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` agar data aset dan peminjaman bisa disimpan lalu dibaca kembali dari database. Fokusnya hanya minggu 11: memisahkan akses data dari logika bisnis, memakai `PreparedStatement`, menutup resource dengan try-with-resources, membungkus `SQLException` menjadi `DataAksesException`, dan membuat objek aset lewat `AsetFactory`. Supaya tes `Minggu11DaoTest` benar-benar berjalan, saya juga menyesuaikan pembacaan `.env` pada skrip uji dan pengaturan port Docker Compose untuk lingkungan lokal.

## 2. Desain

Akses database saya pisahkan ke kelas DAO sesuai kontrak yang sudah disediakan. `JdbcAsetDAO` menerima `Supplier<Connection>` lewat konstruktor, lalu memakai koneksi tersebut untuk `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus`. `JdbcPeminjamanDAO` juga menerima `Supplier<Connection>` dan `AsetDAO`, sehingga saat memuat peminjaman, data aset tetap diambil lewat `asetDao.cariByKode` dan tidak dibuat ulang di kelas peminjaman.

Semua query ditulis utuh di kelas DAO dengan placeholder `?`, lalu nilainya diisi memakai `setString`, `setInt`, atau `setTimestamp`. Pembacaan data aset memakai kolom `jenis` untuk memanggil `AsetFactory.buat`, kemudian status dan kondisi dipulihkan lewat setter. Untuk kolom khusus jenis yang tidak terpakai, saya isi `NULL` dengan `setNull`. Pada peminjaman, data peminjam diambil lewat query `JOIN` ke tabel `peminjam`, sedangkan status yang sudah tersimpan dipasang memakai `setStatusDariPenyimpanan`.

## 3. Hasil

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

Tes `Minggu11DaoTest` mencakup penyimpanan dan pembacaan balik `Ruang` dan `Laptop`, kode yang tidak ada, pengambilan semua aset, pembaruan nama/status/kondisi, penghapusan, kode ganda, masukan berbahaya, serta penyimpanan dan pembaruan status peminjaman. Semua berjalan dengan `Skipped: 0`.

Tautan commit: https://github.com/NanangApri/oop-202601-250202957/commit/b9a47f7 dan https://github.com/NanangApri/oop-202601-250202957/commit/df0a7f9


## 4. Keputusan dan asumsi

Keputusan utama minggu 11 saya catat sebagai **A-08** di `docs/asumsi.md`. Skema yang sudah disediakan tidak saya ubah. Seluruh hierarki aset dipetakan ke satu tabel `aset` dengan kolom `jenis` sebagai pembeda `RUANG`, `LAPTOP`, dan `ALAT_LAB`. Kolom bersama seperti `kode`, `nama`, `status`, dan `kondisi` dipakai semua jenis, sedangkan kolom khusus (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`) hanya diisi untuk jenis yang memakainya dan diberi `NULL` untuk jenis lain.

Alasannya, skema tersebut sudah cukup dan tidak perlu menambah tabel baru. Saat membaca baris database, objek tetap dibuat melalui `AsetFactory.buat` sehingga aturan **A-06** tentang pemusatan pembuatan aset tetap berlaku. Untuk peminjaman, saya memilih `JOIN` ke tabel `peminjam` agar nama peminjam langsung didapat dalam satu query, sementara asetnya tetap dimuat lewat `AsetDAO`.

## 5. Kendala dan solusi

1. Menentukan isi kolom khusus untuk tiap jenis aset. `PreparedStatement` perlu menyebut semua kolom agar jumlah placeholder cocok dengan urutan nilainya. Solusinya, saya membuat method bantu yang mengisi kolom jenis berdasarkan `instanceof`, lalu memakai `setNull` dengan tipe `INTEGER` atau `VARCHAR` untuk kolom yang tidak terpakai.
2. Tes `Minggu11DaoTest` sempat ter-skip semua ketika skrip dijalankan dari terminal baru karena `DB_URL` belum diatur. Solusinya, `scripts/uji.ps1` dan `scripts/uji.sh` saya perbarui agar membaca `.env` otomatis bila variabel lingkungannya belum ada, tanpa menimpa variabel yang sudah diatur.
3. Di laptop saya port 5432 sudah dipakai PostgreSQL lain, sehingga koneksi ke database container tidak sampai. Solusinya, `docker-compose.yml` saya ubah agar port host mengikuti `DB_PORT` dengan nilai bawaan 5432, lalu di `.env` lokal saya isi `DB_PORT=5433` dan `DB_URL` dengan port 5433. Perubahan ini hanya untuk lingkungan lokal; skema dan kode DAO tidak diubah.

## 6. Refleksi

Kalau mengulang minggu ini, saya akan menyiapkan dan memeriksa koneksi database lebih awal sebelum menulis kode DAO. Dengan begitu, masalah variabel lingkungan yang belum terbaca dan bentrok port bisa ketahuan sejak awal, sehingga waktu lebih banyak dipakai untuk memahami pemetaan data dan memastikan semua tes benar-benar berjalan.
