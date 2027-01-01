# Laporan Singkat Minggu 14

## 1. Tujuan dan ruang lingkup

Minggu ini saya menyelesaikan integrasi akhir Aset-Pinjam: menyambungkan API Spring Boot ke PostgreSQL melalui `JdbcAsetRepository` dan `JdbcPeminjamanRepository`, melengkapi endpoint peminjaman dari pengajuan sampai pengembalian, menambahkan laporan peminjaman per periode, serta menyiapkan `Dockerfile` dan `docker-compose.yml` agar seluruh sistem dapat dijalankan dari nol dengan `docker compose up`. Saya juga memperbarui dokumen asumsi dan UML serta menambahkan tes integrasi minggu 14.

## 2. Desain

Lapisan aplikasi mengikuti alur controller -> service -> repository/DAO. `AsetController` dan `PeminjamanController` hanya menerima request, memanggil `@Valid`, lalu meneruskan ke service dan mengembalikan DTO response. Seluruh aturan bisnis peminjaman (aset dapat dipinjam, bentrok jadwal, kuota laptop saat pengajuan dan persetujuan, batas durasi ruang, perpindahan status, serta denda) berada di `PeminjamanService`. SQL hanya ada di DAO modul core (`JdbcAsetDAO` dan `JdbcPeminjamanDAO`), yang dibungkus oleh repository di modul api.

`JdbcAsetRepository` dan `JdbcPeminjamanRepository` diberi `@Profile("jdbc")` dan `@Primary`. Profil bawaan tetap memakai `InMemoryAsetRepository` dan `InMemoryPeminjamanRepository` agar tes API minggu 12-13 tetap hijau, sedangkan Docker menjalankan API dengan `SPRING_PROFILES_ACTIVE=jdbc`. Model `Peminjaman` ditambah field pengembalian (`tanggalKembali`, `denda`, `kondisiKembali`) dan method `catatPengembalian`. Skema `peminjaman` ditambah kolom `tanggal_kembali`, `denda`, dan `kondisi_kembali` dengan `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` agar kompatibel dengan database lama.

Struktur kode dibuat ringkas dengan menempatkan request dan response peminjaman sebagai record bersarang `PeminjamanService.AjukanRequest`, `KembalikanRequest`, `Response`, dan `LaporanPeriode`. Perubahan aset memakai record bersarang `AsetService.Perubahan`. Endpoint `GET /api/laporan/peminjaman?dari=&sampai=` berada di `LaporanController` dan memanggil `PeminjamanService.laporanPeriode`, sementara `GET /api/laporan/aset-per-jenis` tetap tersedia. Peminjaman atau peminjam yang tidak ditemukan memakai `NoSuchElementException` yang dipetakan `GlobalExceptionHandler` menjadi `404`.

Denda memakai pola Strategy melalui `AturanDenda` dan `LayananDenda`. `PeminjamanService` memilih `DendaFlat` (bawaan) atau `DendaProgresif` dari properti `asetpinjam.denda.aturan` lewat `@Value` tanpa kelas konfigurasi terpisah. Untuk menjalankan sistem dari nol ditambahkan `Dockerfile` multi-stage, `.dockerignore`, dan layanan `api` pada `docker-compose.yml`. Diagram kelas dan sequence terbaru ada di `docs/uml/class.mmd` dan `docs/uml/sequence.mmd`.

## 3. Hasil

Tes terbuka minggu 1-14 berhasil dijalankan dengan `.\scripts\uji.ps1 -Minggu 14`:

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

Tes API mencakup 6 tes `Minggu12AsetApiTest`, 7 tes `Minggu13LanjutanApiTest`, dan 6 tes `Minggu14IntegrasiApiTest` (alur lengkap dan denda, bentrok, durasi ruang, kuota laptop, ubah/cari aset, laporan periode).

Uji end-to-end dari nol dengan Docker Compose setelah perapian juga berhasil. Pengujian manual yang dilakukan meliputi:

- `docker compose down -v` lalu `docker compose up --build -d`; `GET /v3/api-docs` mengembalikan `200` dan API aktif dengan profil `jdbc`.
- Alur peminjaman lengkap dengan aset `UJI-R1B` dan peminjaman `PJ-UJI-1B`: `POST /api/aset` (`201`), ajukan (`201`, `DIAJUKAN`), setujui (`200`, `DISETUJUI`), pinjam (`200`, `DIPINJAM`, aset ikut `DIPINJAM`), lalu kembalikan (`200`, `DIKEMBALIKAN`, `hariTerlambat=1`, `denda=10000`); aset kembali `TERSEDIA` dengan kondisi `BAIK`.
- Pengajuan jadwal bentrok pada aset yang sama menghasilkan HTTP `409`.
- Pengajuan ruang dengan durasi melebihi batas (`08:00` sampai `17:00`) menghasilkan HTTP `400`.
- `GET /api/laporan/peminjaman?dari=2026-03-09T00:00:00&sampai=2026-03-11T00:00:00` menghasilkan `total=1`, `perStatus.DIKEMBALIKAN=1`, `perJenis.RUANG=1`, dan `totalDenda=10000`.
- Setelah `docker compose restart api`, `GET /api/aset/UJI-R1B` dan `GET /api/peminjaman/PJ-UJI-1B` tetap mengembalikan `200`, sehingga data terbukti tersimpan di PostgreSQL.

Tautan commit: https://github.com/NanangApri/oop-202601-250202957/commit/1d629a5 

## 4. Keputusan dan asumsi

Keputusan lengkap dicatat di `docs/asumsi.md` (A-01 sampai A-20). Keputusan minggu 14 yang paling relevan:

- **A-16**: profil `jdbc` dan `@Primary` untuk repositori database agar tes lama tetap memakai memori, ditambah `Dockerfile` multi-stage, `.dockerignore`, dan `docker-compose.yml` yang menjalankan `db` serta `api` dari nol.
- **A-17**: penambahan kolom pengembalian/denda dan method DAO tanpa mengubah interface `PeminjamanDAO`.
- **A-18**: kontrak endpoint peminjaman, ubah/cari aset, laporan periode, DTO bersarang, dan pemetaan error ke `KesalahanApi` (404, 400, 409, 503).
- **A-19**: batas durasi hanya untuk ruang, ditolak bila durasi lebih besar dari `batasDurasiJam`.
- **A-20**: pengembalian memperbarui kondisi/status aset, menghitung denda dengan pembulatan hari ke atas (A-11), dan memilih strategi denda lewat properti `asetpinjam.denda.aturan`.

## 5. Kendala dan solusi

1. **Bentrok bean repositori dan tes lama.** Dua implementasi `AsetRepository` membuat Spring bingung dan tes minggu 12-13 mengharapkan penyimpanan memori kosong. Solusinya, implementasi JDBC diberi `@Profile("jdbc")` dan `@Primary`; profil bawaan tetap memakai repositori memori.
2. **Data pengembalian dan denda harus bertahan setelah restart tanpa merusak DAO minggu 11.** Saya menambah kolom kompatibel di `sql/schema.sql`, field di `Peminjaman`, dan method konkret di `JdbcPeminjamanDAO` tanpa mengubah interface `PeminjamanDAO`. Data tetap terbaca setelah container `api` di-restart.
3. **Tes batas durasi ruang salah menghitung waktu selesai.** Tes awal memakai format `%02d` untuk jam sehingga durasi hanya satu jam. Saya menggantinya dengan `LocalDateTime.of(...).plusHours(jam)` agar durasi benar-benar melebihi `batasDurasiJam`.
4. **Docker Desktop belum berjalan saat pengujian end-to-end.** Setelah Docker Desktop dinyalakan, saya menjalankan `docker compose down -v` dan `docker compose up --build -d`. Healthcheck PostgreSQL dan `condition: service_healthy` membuat API baru aktif setelah database siap, lalu seluruh smoke test dan uji restart berhasil.

## 6. Status pemenuhan FR-1 sampai FR-7

| FR | Status | Keterangan |
|---|---|---|
| FR-1 Kelola aset (tambah, ubah, hapus, cari) | Terpenuhi | `POST`, `GET`, `PUT`/`PATCH`, `DELETE /api/aset`, `GET /api/aset/cari`, dan `GET /api/aset/halaman` tersedia. |
| FR-2 Ajukan peminjaman | Terpenuhi | `POST /api/peminjaman` (alias `/ajukan`) mengembalikan `201` dengan status `DIAJUKAN`. |
| FR-3 Validasi pengajuan (bentrok, kuota, durasi) | Terpenuhi | Bentrok dan kuota laptop memakai `JadwalPeminjaman` (409), batas durasi ruang memakai `Varian.aktif().batasDurasiJam` (400). |
| FR-4 Persetujuan sesuai jenis aset | Terpenuhi | `setujui`/`tolak` tersedia; persetujuan mengecek ulang kuota khusus laptop. Belum ada aturan persetujuan berjenjang khusus per jenis karena tidak dirinci di spesifikasi. |
| FR-5 Serah terima dan pengembalian | Terpenuhi | `pinjam` mengubah status aset menjadi `DIPINJAM` dan membatalkan bila aset rusak sebelum serah terima; `kembalikan` mencatat tanggal, kondisi, denda, dan mengembalikan aset ke `TERSEDIA` atau `RUSAK`. |
| FR-6 Denda dengan aturan yang bisa diganti | Terpenuhi | Strategy `AturanDenda` dengan `DendaFlat`/`DendaProgresif` melalui `LayananDenda`; strategi dipilih dari properti `asetpinjam.denda.aturan` di `PeminjamanService`. |
| FR-7 Laporan per periode dan per jenis | Terpenuhi | `GET /api/laporan/peminjaman?dari=&sampai=` dan `GET /api/laporan/aset-per-jenis`. |

## 7. Refleksi

Kalau mengulang minggu ini, saya akan menguji jalur JDBC dan Docker Compose sejak awal sebelum menambah banyak endpoint, serta menjaga struktur kelas tetap sederhana dengan menempatkan DTO kecil di kelas service yang bersangkutan. Dengan begitu masalah konfigurasi profil, koneksi database, dan pembentukan data uji bisa ditemukan lebih cepat, sementara struktur proyek tetap rapi dan mudah ditinjau.
