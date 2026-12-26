# Laporan Singkat Minggu 6

## 1. Tujuan dan ruang lingkup

Pada minggu 06 saya mengerjakan dua diagram UML dan satu catatan SOLID untuk kode Aset-Pinjam yang sudah ada. Class diagram saya simpan di `docs/uml/class.mmd` dengan gambar `class.png`, sedangkan sequence diagram ada di `docs/uml/sequence.mmd` dan `sequence.png`. Penjelasan prinsip SOLID saya tulis di `docs/uml/solid.md`. Saya juga mengisi `catatan/minggu-06.md` dan menaikkan `minggu-aktif.txt` ke 6 supaya tes minggu 6 ikut berjalan. Pada minggu ini saya tidak mengubah kode atau komentar apa pun; fokusnya hanya membaca kode yang ada lalu memodelkannya.

## 2. Desain

Class diagram memakai Mermaid dan mencakup paket core saja, yaitu `model`, `kontrak`, `katalog`, `jadwal`, `denda`, `factory`, `dao`, dan `exception`. Saya membatasi cakupan ke paket core supaya diagram tidak terlalu ramai. Di diagram saya cantumkan atribut, method, tipe, visibility, nama paket, relasi, dan multiplicity.

Kelas yang menjadi pusat diagram adalah `Aset` sebagai class abstrak dengan turunan `Ruang`, `Laptop`, dan `AlatLab`, lalu `Peminjaman`, `Peminjam`, `KatalogAset`, dan `JadwalPeminjaman`. Relasi yang saya gambar mengikuti kode: turunan memakai inheritance ke `Aset`, `Aset` mengimplementasikan `DapatDipinjam`, `KatalogAset` berelasi aggregation ke `Aset`, `JadwalPeminjaman` berelasi aggregation ke `Peminjaman`, dan `Peminjaman` berasosiasi banyak ke satu dengan `Peminjam` serta `Aset`. Untuk bagian denda, `DendaFlat` dan `DendaProgresif` mengimplementasikan `AturanDenda`. Di paket `dao`, `JdbcAsetDAO` dan `JdbcPeminjamanDAO` mengimplementasikan `AsetDAO` dan `PeminjamanDAO`.

Sequence diagram menggambarkan alur `JadwalPeminjaman.ajukan(baru)` dengan aktor Peminjam. Saya memakai fragmen `alt` untuk dua cabang: saat `bentrok(baru)` bernilai true, sistem mengembalikan `PeminjamanBentrokException` dan data baru tidak ditambahkan; saat false, `tambah(baru)` dipanggil dan status pengajuan tetap `DIAJUKAN`. Diagram ini hanya memakai method yang sudah ada di kode minggu 6, seperti `ajukan`, `bentrok`, `tambah`, `getAset`, `getMulai`, `getSelesai`, dan `getKode`; saya tidak menambah method baru.

Penjelasan SOLID di `docs/uml/solid.md` memilih tiga prinsip yang paling terlihat. OCP saya tunjukkan pada `Aset` dan turunannya: jenis baru cukup dibuat sebagai subclass tanpa mengubah `KatalogAset`. LSP saya tunjukkan pada `Ruang`, `Laptop`, dan `AlatLab` yang bisa dipakai sebagai `Aset`. DIP saya tunjukkan pada `JdbcPeminjamanDAO` yang menerima `AsetDAO` dan `Supplier<Connection>` lewat konstruktor, bukan membuat keduanya sendiri. Saya tidak melakukan refactor karena ketiga prinsip itu sudah terlihat dari struktur kode.

## 3. Hasil

Tes dijalankan dengan `.\scripts\uji.ps1` dan hasilnya hijau. Ringkasan keluarannya:

```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1
Menjalankan tes minggu 1 sampai 6  (groups: week1 | week2 | week3 | week4 | week5 | week6)
[INFO] Scanning for projects...
[INFO] Loaded 24401 auto-discovered prefixes for remote repository central (prefixes-central.txt)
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
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.225 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.060 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.059 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.041 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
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
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.052 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  6.051 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  2.954 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  11.025 s
[INFO] Finished at: 2026-11-07T17:39:27+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957>
```

Gambar diagram bisa dilihat di `docs/uml/class.png` dan `docs/uml/sequence.png`.

Tautan commit: https://github.com/NanangApri/oop-202601-250202957/commit/9ba8dbf dan https://github.com/NanangApri/oop-202601-250202957/commit/c570afc

## 4. Keputusan dan asumsi

Minggu 6 tidak menambah asumsi baru di `docs/asumsi.md` karena pengerjaannya berupa diagram dan dokumentasi, bukan aturan bisnis baru. Asumsi yang sudah ada dan berkaitan dengan desain ini adalah A-02 dan A-03 tentang denda. A-03 menjelaskan kenapa `Aset` punya `dendaDasar()` dan subclass meng-override `hitungDenda()`, sedangkan A-02 menjelaskan rumus `DendaProgresif`. keduanya menjadi dasar relasi antara `Aset`, `DendaFlat`, `DendaProgresif`, dan `AturanDenda` di class diagram.

Keputusan diagram yang saya ambil sendiri adalah memakai aggregation untuk `KatalogAset`-`Aset` dan `JadwalPeminjaman`-`Peminjaman`. Alasannya,kedua kelas itu hanya menyimpan referensi di dalam daftar; objek `Aset` dan `Peminjaman` tetap bisa ada di luar daftar.untuk sequence diagram, saya memilih hanya memakai method yang sudah ada di kode dan menuliskan cabang bentrok serta tidak bentrok dalam satu fragmen `alt`.

## 5. Kendala dan solusi

1. Menjaga diagram tetap sama dengan kode. Saya sempat ingin menambahkan method persetujuan agar alur terlihat lengkap, tetapi method itu belum ada di kode minggu 6. Solusinya, saya hanya memakai method yang sudah dideklarasikan dan tidak mengubah kode.
2. Membedakan aggregation dan composition. Saya bingung menentukan hubungan `JadwalPeminjaman` dengan `Peminjaman`. Setelah memeriksa siapa yang membuat objek dan siapa yang menyimpan referensinya, saya memasukkannya sebagai aggregation karena `Peminjaman` dibuat di luar jadwal.
3. Merapikan hasil render Mermaid. Diagram class pertama terlalu lebar sehingga teksnya kecil, jadi saya render ulang dengan ukuran lebih besar. Pada sequence diagram, blok `loop` sempat menumpuk dengan fragmen `alt`; saya ganti dengan `Note` yang menjelaskan pemeriksaan berulang.

## 6. Refleksi

Kalau mengulang minggu ini, saya akan menulis daftar method yang benar-benar ada lebih dulu, lalu menyusun diagram dari daftar itu. Dengan cara itu saya tidak tergoda menambahkan alur yang belum ada di kode dan tidak perlu memperbaiki diagram berkali-kali hanya karena ada bagian yang belum sesuai.

