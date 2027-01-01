# Catatan Minggu 14: Integrasi Individu

## Tujuan

> - Menyambungkan seluruh lapisan: API, service, DAO, PostgreSQL.
> - Menjalankan sistem lengkap dari nol.

## Yang saya kerjakan

Minggu ini saya menyambungkan API Spring Boot ke PostgreSQL melalui `JdbcAsetRepository` dan `JdbcPeminjamanRepository`, melengkapi endpoint siklus peminjaman dari pengajuan sampai pengembalian beserta perhitungan denda,serta menambahkan laporan peminjaman per periode. Saya juga menambahkan`Dockerfile`,`.dockerignore`, dan layanan `api` pada `docker-compose.yml` agar sistem dapat dijalankan dari nol dengan `docker compose up`. Untuk keputusan yang relevan di `docs/asumsi.md`, selanjutnya saya juga membuat sebuah laporan singkat di `/docs/templates/laporan_minggu-14`,setelah semua selesai saya jalankan `.\scripts\uji.ps1 14` kemudian saya mencaatat semua ynag saya lakukan di minggu ini di `catatan/minggu-14`.

## Keputusan desain

Pada minggu ini saya menambahkan implementasi JDBC untuk `AsetRepository` dan repositori peminjaman (`JdbcAsetRepository`, `JdbcPeminjamanRepository`) yang membungkus DAO dari modul core, beserta pasangan penyimpanan memori `InMemoryPeminjamanRepository` dan antarmuka `PeminjamanRepository`. Saya juga menambahkan `PeminjamanController` dan `PeminjamanService` untuk endpoint pengajuan, persetujuan, penolakan, pembatalan, serah terima, pengembalian, pencarian, daftar, dan laporan periode, serta tes integrasi `Minggu14IntegrasiApiTest`. Untuk menjalankan sistem dari nol ditambahkan `Dockerfile`, `.dockerignore`, dan layanan `api` pada `docker-compose.yml`.

Beberapa berkas lama syaa sesuaikan agar mendukung alur tersebut. `sql/schema.sql` ditambah kolom `tanggal_kembali`, `denda`, dan `kondisi_kembali` dengan `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`; model `Peminjaman` ditambah field pengembalian dan method `catatPengembalian`; `JdbcPeminjamanDAO` ditambah method `semua()`, `cariPeminjamById()`, dan `catatPengembalian()` tanpa mengubah interface `PeminjamanDAO` yang disediakan dosen (A-17). `LaporanController` ditambah endpoint `GET /api/laporan/peminjaman?dari=&sampai=`, `AsetController`/`AsetService` ditambah ubah dan cari aset, `AsetRepository` dan `JdbcAsetRepository` ditambah method `perbarui`, serta `GlobalExceptionHandler` memetakan error baru ke `KesalahanApi`.

Keputusan terpenting adalah memisahkan penyimpanan memori dan database memakai profil Spring. `JdbcAsetRepository` dan `JdbcPeminjamanRepository` saya beri `@Profile("jdbc")` dan `@Primary`, sedangkan profil bawaan tetap memakai repositori memori. Dengan begitu tes API minggu 12-13 tidak berubah dan tetap hijau,tetapi aplikasi Docker dengan `SPRING_PROFILES_ACTIVE=jdbc` benar-benar memakai PostgreSQL (A-16). `Dockerfile` memakai build multi-stage Maven/JDK 21 lalu JRE 21, sedangkan healthcheck PostgreSQL dan `condition: service_healthy` membuat API baru aktif setelah database siap.

Agar struktur kode tetap ringkas, request dan response peminjaman ditempatkan sebagai record bersarang di `PeminjamanService`, perubahan aset memakai record bersarang `AsetService.Perubahan`, dan logika laporan periode berada di `PeminjamanService` lalu dipanggil oleh `LaporanController`. Peminjaman atau peminjam yang tidak ditemukan melempar `NoSuchElementException` yang dipetakan `GlobalExceptionHandler` menjadi HTTP `404`, sehingga tidak diperlukan kelas exception khusus. Seluruh aturan bisnis seperti bentrok jadwal, kuota laptop, batas durasi ruang, perpindahan status, dan denda tetap berada di service, bukan di controller, dan SQL hanya ada di DAO modul core.

Denda memakai pola Strategy melalui `AturanDenda` dan `LayananDenda`. `PeminjamanService` memilih `DendaFlat` (bawaan) atau `DendaProgresif` dari properti `asetpinjam.denda.aturan` lewat `@Value` tanpa kelas konfigurasi terpisah (A-20). Batas durasi hanya diperiksa untuk aset berjenis `RUANG` dan ditolak dengan `IllegalArgumentException` bila melebihi `Varian.aktif().batasDurasiJam` (A-19). Saat pengembalian, tanggal kembali yang kosong memakai waktu saat ini, hari terlambat dibulatkan ke atas sesuai A-11, denda dihitung lewat `LayananDenda`, kondisi aset diperbarui, dan status aset menjadi `RUSAK` bila kondisi kembali `RUSAK_BERAT` atau `TERSEDIA` untuk kondisi lain. Kontrak endpoint, laporan, dan pemetaan status error dirangkum di A-18.

## Kendala

Kendala pertama adalah bentrok bean ketika dua implementasi `AsetRepository` aktif bersamaan. Solusinya, implementasi JDBC diberi profil `jdbc` dan `@Primary`, sehingga tes minggu 12-13 memakai repositori memori, sementara runtime Docker memakai JDBC.

Kendala kedua adalah menyimpan data pengembalian dan denda tanpa merusak kontrak DAO minggu 11. Saya menambah kolom yang kompatibel di skema dan method konkret di `JdbcPeminjamanDAO`, lalu memetakan ulang data tersebut di `JdbcPeminjamanRepository`. Dengan cara ini laporan dan detail peminjaman tetap terbaca setelah container `api` di-restart.

Kendala ketiga terjadi saat menguji batas durasi ruang. Tes awal saya membentuk jam selesai dengan `%02d`, sehingga yang bertambah adalah jam dalam sehari, bukan durasinya. Akibatnya pengajuan dianggap hanya satu jam dan tidak ditolak. Saya memperbaiki tes agar waktu selesai dihitung dengan `LocalDateTime.of(...).plusHours(jam)` sehingga durasi benar-benar melebihi `batasDurasiJam`.

Kendala keempat adalah Docker Desktop belum berjalan saat pengujian end-to-end. Setelah Docker Desktop dinyalakan, saya menjalankan `docker compose down -v` lalu `docker compose up --build -d`, kemudian menguji alur buat aset, ajukan, setujui, pinjam, kembalikan, laporan, dan restart container `api`. Data tetap ada setelah restart.

## Kuis
---
### Soal
---
1. Mengapa SQL tidak boleh ada di controller?
2. Mengapa host database di Compose adalah db, bukan localhost?
3.  Mengapa UML harus diperbarui setelah kode selesai?

---
### Jawaban
---

1. SQL tidak boleh ada di controller karena controller hanya bertugas menerima request dan mengembalikan response HTTP. Jika SQL ditulis di controller, aturan bisnis dan akses data menjadi tercampur sehingga kode sulit diuji, diubah, dan digunakan ulang. Oleh karena itu, SQL ditempatkan di DAO/repository, sedangkan controller memanggil service.
2. Host database di Compose adalah `db` karena `api` dan `db` berjalan di container yang berbeda. Di dalam jaringan Docker Compose, `localhost` merujuk ke container `api` itu sendiri, bukan ke container database. Nama layanan `db` dapat di-resolve oleh DNS internal Compose ke alamat IP container database.
3. UML harus diperbarui setelah kode selesai agar diagram sesuai dengan implementasi akhir. Dengan begitu, UML tetap menjadi dokumentasi yang akurat untuk memahami struktur kelas dan alur sistem, serta tidak menyesatkan pembaca atau pengembang berikutnya.

## Penggunaan AI

- Alat yang dipakai: DeepSeek 
- Bagian yang dibantu AI: Docker (`Dockerfile`, `.dockerignore`, `docker-compose.yml`) dan penjelasan tentang integrasi minggu 14.
- Prompt utama:
  - Bagaiamana cara pengerjaan minggu 14 ini?
  - Kenapa pengerjaan minggu ini pada saat saya menjalankan .\scripts\uji.ps1 14 error??
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya mempertahankan profil `jdbc` agar tes lama tidak bergantung pada database dan tidak mengubah kelas yang disediakan dosen. Saya juga tidak mengubah interface `PeminjamanDAO`; method tambahan diletakkan di kelas `JdbcPeminjamanDAO`. Setelah masukan mengenai jumlah berkas, saya menolak struktur yang memecah setiap DTO/exception/konfigurasi ke berkas sendiri dan memilih record bersarang serta penggabungan endpoint laporan ke `LaporanController`.
- Satu hal yang saya pahami lebih baik sekarang: pemisahan lapisan controller, service, repository, dan DAO membuat aturan bisnis mudah diuji tanpa HTTP dan membuat perubahan penyimpanan tidak merembet ke controller, tetapi penempatan DTO dan logika pendukung tetap perlu proporsional agar kode mudah dibaca. Saya juga lebih paham bahwa konfigurasi profil Spring dan healthcheck Docker penting untuk menjaga aplikasi tetap berjalan konsisten di lingkungan tes maupun produksi.

## Pengujian yang dilakukan

1. **Tes otomatis**: menjalankan `.\scripts\uji.ps1 -Minggu 14` (dan `.\scripts\uji.ps1 14`) untuk seluruh tes minggu 1-14.
2. **Docker Compose dari nol**: menjalankan `docker compose down -v` lalu `docker compose up --build -d`, kemudian memanggil `GET /v3/api-docs` untuk memastikan API aktif.
3. **Alur peminjaman lengkap**: membuat aset `UJI-R1B`, mengajukan `PJ-UJI-1B`, menyetujui, meminjam, lalu mengembalikan dengan tanggal terlambat dan kondisi `BAIK`.
4. **Validasi aturan**: mengajukan jadwal bentrok pada aset yang sama dan mengajukan ruang dengan durasi melebihi batas.
5. **Laporan periode**: memanggil `GET /api/laporan/peminjaman?dari=2026-03-09T00:00:00&sampai=2026-03-11T00:00:00`.
6. **Persistensi data**: menjalankan `docker compose restart api`, lalu mengambil kembali aset dan peminjaman.

## Hasil

```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 14                                                                                          
Menjalankan tes minggu 1 sampai 14  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11 | week12 | week13 | week14)
[INFO] Scanning for projects...
[INFO] Loaded 25162 auto-discovered prefixes for remote repository central (prefixes-central.txt)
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
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.AsetRusakSebelumSerahTerimaTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.166 s -- in id.ac.upb.asetpinjam.mahasiswa.AsetRusakSebelumSerahTerimaTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.BiayaKondisiMemburukTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in id.ac.upb.asetpinjam.mahasiswa.BiayaKondisiMemburukTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.067 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.PembatalanMendadakTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.mahasiswa.PembatalanMendadakTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.PembulatanDendaTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in id.ac.upb.asetpinjam.mahasiswa.PembulatanDendaTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.PeminjamAsetSamaSehariTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in id.ac.upb.asetpinjam.mahasiswa.PeminjamAsetSamaSehariTest
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.037 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Running id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.897 s -- in id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 96, Failures: 0, Errors: 0, Skipped: 0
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
[INFO] Running id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] [stdout] 09:00:42.065 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu12AsetApiTest]: Minggu12AsetApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 09:00:42.306 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:43.143+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Starting Minggu12AsetApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:43.145+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:45.939+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:45.940+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:45.943+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:45.989+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Started Minggu12AsetApiTest in 3.383 seconds (process running for 5.159)
[WARNING] [stderr] Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
[WARNING] [stderr] WARNING: A Java agent has been loaded dynamically (C:\Users\LENOVO LOQ\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar)
[WARNING] [stderr] WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
[WARNING] [stderr] WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
[WARNING] [stderr] WARNING: Dynamic loading of agents will be disallowed by default in a future release
[WARNING] [stderr] OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.959 s -- in id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] Running id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 2027-01-01T09:00:47.746+07:00  INFO 22224 --- [asetpinjam-api] [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest]: Minggu13LanjutanApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 2027-01-01T09:00:47.752+07:00  INFO 22224 --- [asetpinjam-api] [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 2027-01-01T09:00:48.726+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 947 ms
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:48.846+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:48.846+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:49.523+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:49.523+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:49.524+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:49.542+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.739 seconds (process running for 8.711)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:49.664+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:49.665+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:50.372+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:50.373+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:50.373+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:50.381+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.781 seconds (process running for 9.55)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:50.464+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:50.464+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:51.084+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:51.084+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:51.085+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:51.094+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.676 seconds (process running for 10.263)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:51.183+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:51.184+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:51.688+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:51.688+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:51.689+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:51.703+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.551 seconds (process running for 10.873)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:51.764+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:51.765+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:52.223+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:52.224+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:52.224+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:52.232+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.507 seconds (process running for 11.401)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:52.305+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:52.305+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:52.746+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:52.746+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:52.747+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:52.755+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.487 seconds (process running for 11.924)
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.052 s -- in id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] Running id.ac.upb.asetpinjam.api.Minggu14IntegrasiApiTest
[INFO] [stdout] 2027-01-01T09:00:52.799+07:00  INFO 22224 --- [asetpinjam-api] [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu14IntegrasiApiTest]: Minggu14IntegrasiApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 2027-01-01T09:00:52.804+07:00  INFO 22224 --- [asetpinjam-api] [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu14IntegrasiApiTest
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:52.845+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:52.845+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:53.258+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:53.258+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:53.258+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:53.265+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.456 seconds (process running for 12.434)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:53.357+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:53.357+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:53.735+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:53.735+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:53.736+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:53.740+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.413 seconds (process running for 12.91)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:53.833+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:53.834+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:54.131+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:54.132+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:54.132+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:54.137+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.328 seconds (process running for 13.306)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:54.219+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:54.219+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:54.628+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:54.628+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:54.629+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:54.636+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.449 seconds (process running for 13.805)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:54.732+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:54.734+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:55.129+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:55.129+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:55.130+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2027-01-01T09:00:55.136+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.457 seconds (process running for 14.305)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2027-01-01T09:00:55.219+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Starting Minggu14IntegrasiApiTest using Java 21.0.12.1 with PID 22224 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2027-01-01T09:00:55.219+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2027-01-01T09:00:55.527+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2027-01-01T09:00:55.528+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2027-01-01T09:00:55.528+07:00  INFO 22224 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2027-01-01T09:00:55.533+07:00  INFO 22224 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu14IntegrasiApiTest     : Started Minggu14IntegrasiApiTest in 0.339 seconds (process running for 14.703)
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.762 s -- in id.ac.upb.asetpinjam.api.Minggu14IntegrasiApiTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.037 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  7.050 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [ 16.156 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  25.298 s
[INFO] Finished at: 2027-01-01T09:00:55+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> 
```

Semua tes minggu 1 sampai 14 lulus: 96 tes modul core dan 19 tes modul api (total 115 tes, 0 gagal, 0 error, 0 dilewati). Uji end-to-end Docker Compose dari nol juga berhasil: aset `UJI-R1B` berhasil dibuat (`201`), pengajuan `PJ-UJI-1B` berjalan `DIAJUKAN` -> `DISETUJUI` -> `DIPINJAM` -> `DIKEMBALIKAN` dengan `hariTerlambat=1` dan `denda=10000`, aset kembali `TERSEDIA` dengan kondisi `BAIK`, jadwal bentrok menghasilkan HTTP `409`, durasi ruang berlebih menghasilkan HTTP `400`, laporan periode menghitung `total=1`, `perStatus.DIKEMBALIKAN=1`, `perJenis.RUANG=1`, dan `totalDenda=10000`, serta data aset dan peminjaman tetap ada setelah `docker compose restart api`.
