# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Tujuan

> - Validasi input dan penanganan error yang seragam.
> - Memakai generics, lambda, dan stream bermakna.

## Yang saya kerjakan

Saya menambahkan validasi Jakarta pada `AsetRequest` untuk field yang wajib diisi semua jenis, yaitu `jenis` dengan `@NotNull` serta `kode` dan `nama` dengan `@NotBlank`, lalu memasang `@Valid` pada `AsetController.buat`. Saya juga melengkapi `GlobalExceptionHandler` agar validasi gagal menjadi `400` dengan pesan per field, pelanggaran aturan domain menjadi `400` dengan `pesan`, kode ganda menjadi `409`, dan data tidak ditemukan tetap `404`, semuanya dalam bentuk `KesalahanApi`. Untuk laporan, `LaporanController.asetPerJenis` sekarang menghitung jumlah aset per jenis memakai stream dan `Collectors.groupingBy` dengan `Collectors.counting`.Saya juga menambahkan kelas generik `Halaman<T>` yang dipakai oleh endpoint `GET /api/aset/halaman` agar generics benar-benar terpakai, bukan hanya ada di kode,Setelah itu saya menjalankan `.\scripts\uji.ps1 13` (keterangan: jika ingin menjalankan tes minggu 13 tanpa mengaktifkan docker bisa menggunakan `mvn -B -ntp test "-Dgroups=week13"` ) dan seluruh tes lulus, lalu syaa mencatat semua yang saya kerjakan di `catatan/minggu-13.md`.

## Keputusan desain

Keputusan utama minggu ini adalah anotasi untuk atribut yang bergantung pada jenis. Saya hanya memberi anotasi pada `jenis`, `kode`, dan `nama`. Atribut seperti `kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, dan `tingkatRisiko` tidak saya beri `@NotNull` di level field karena setiap jenis hanya memakai sebagian atribut. Kalau semuanya diberi `@NotNull`, permintaan `RUANG` yang tidak mengirim `laboratorium` akan ikut ditolak padahal field itu tidak relevan. Saya juga tidak memakai `@Positive` pada `kapasitas` karena pelanggaran kapasitas negatif termasuk aturan domain yang harus menghasilkan `400` dengan `pesan`, bukan error validasi per field. Pemeriksaan atribut khusus jenis tetap diserahkan ke `AsetFactory.buat` dan konstruktor model. Keputusan ini saya catat sebagai A-10 di`docs/asumsi.md`.

Di `GlobalExceptionHandler`, semua error saya arahkan ke satu method bantu `kesalahan(...)` supaya bentuk `KesalahanApi` konsisten. Untuk `MethodArgumentNotValidException`, field error dari `getBindingResult()` saya kumpulkan menjadi `Map<String, String>` berisi nama field dan pesannya. Saya menambahkan merge function `(pesanLama, pesanBaru) -> pesanLama` agar `Collectors.toMap` tidak melempar exception bila ada dua pesan untuk field yang sama.saya juga menambahkan handler `HttpMessageNotReadableException` supaya JSON rusak atau nilai enum yang salah tetap dijawab dengan bentuk `KesalahanApi`.

Untuk generics, saya membuat record `Halaman<T>(List<T> isi, int halaman, int ukuran, long total)` beserta method statis `dari(...)` yang membagi daftar menjadi beberapa halaman. Tipe `T` ditentukan pemakai, sehingga `AsetService.semuaHalaman` mengembalikan `Halaman<AsetResponse>` tanpa perlu cast. kompilator memeriksa isi daftar harus bertipe sama dengan yang dijanjikan, dan suatu saat pembungkus ini bisa dipakai lagi untuk tipe lain seperti daftar peminjaman tanpa menulis kelas halaman baru. Ini sesuai contoh pada slide pertemuan 13.

## Kendala

Kendala pertama adalah memisahkan error validasi bentuk dari error aturan domain. Awalnya saya sempat berpikir memberi `@Positive` pada `kapasitas`, tetapi kalau itu dilakukan, kapasitas negatif akan msuk `MethodArgumentNotValidException` dan responsnya hanya punya `kesalahan` per field,sedangkan tes meminta `pesan` dari aturan domain. Akhirnya anotasi saya batasi pada field yang wajib untuk semua jenis dan kapasitas negatif dibiarkan ditolak oleh `AsetFactory` sehingga tertangkap handler `IllegalArgumentException`.

Kendala kedua ada saat menjalankan `.\scripts\uji.ps1 13`. Tes `Minggu11DaoTest` gagal karena database PostgreSQL di `localhost:5433` tidak bisa dihubungi. Ternyata Docker Desktop belum berjalan sehingga container database belum aktif. Saya menyalakan Docker Desktop, menjalankan `docker compose up -d`, lalu menjalankan ulang `.\scripts\uji.ps1 13`. Semua tes Minggu 1 sampai 13 lulus, termasuk 10 tes DAO, 6 tes Minggu 12, dan 7 tes Minggu 13 .

## Kuis

---
### Soal
---

1. Mengapa validasi dipasang di DTO, bukan di controller?
2. Apa keuntungan handler error global dibanding try-catch di controller?
3. Kapan stream lebih jelas daripada perulangan biasa?

---
### Jawaban
---

1. Validasi dipasang di DTO karena aturannyaa melekat pada bentuk data yang diterima, bukan pada alur HTTP. Dengan anotasi di `AsetRequest`, aturan seperti `kode` tidak boleh kosong cukup ditulis sekali di dekat fieldnya dan dibaca otomatis oleh `@Valid`, sehingga controller tetap bersih dan DTO yang sama bisa dipakai ulang.
2. Handler error global membuat satu tempat untuk seluruh exception API,sehingga bentuk `KesalahanApi` dan kode status selalu konsisten. Controller tidak perlu berisi try-catch berulang, dan penambahan jenis error baru cukup dilakukan di `GlobalExceptionHandler` tanpa mengubah setiap endpoint.
3. Stream lebih jelas ketika tugasnya adalah mengolah koleksi, misalnya menyaring, mengubah, atau mengelompokkan data, karena maksudnya bisa dibaca langsung sebagai rangkaian langkah. Untuk laporan `aset-per-jenis`, stream dengan `groupingBy` dan `counting` lebih singkat dan jelas dibanding membuat map lalu menaikkan hitungan di dalam loop manual.

## Penggunaan AI

- Alat yang dipakai: DeepSeek
- Bagian yang dibantu AI:  `GlobalExceptionHandler`, `LaporanController`, `Halaman<T>`, dan `AsetService.semuaHalaman`.
- Prompt utama:
    - bagaimana pengerjaan minggu 13 dengann berdasarkan 06-setting?
    - kenapa hasil pengujiaannnya error? 
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya tidak memakai `@Positive` pada `kapasitas` karena akan mengubah pelanggaran aturan domain menjadi error validasi per field dan menghilangkan `pesan` yang diuji. Saya juga tidak mengubah bentuk respons endpoint yang sudah ada untuk memasang `Halaman<T>`, melainkan menambahkan endpoint terpisah `/api/aset/halaman` agar tes Minggu 12 tetap lolos.
- Satu hal yang saya pahami lebih baik sekarang: validasi DTO sebaiknya mengurus bentuk input yang berlaku umum, sedangkan aturan yang bergantung pada jenis atau makna data tetap di domain. Dengan pemisahan itu, `GlobalExceptionHandler` bisa memberi status dan bentuk respons yang berbeda untuk salah format dan salah aturan. Saya juga lebih paham bahwa generics berguna saat satu struktur pembungkus dipakai untuk beberapa tipe data tanpa kehilangan pemeriksaan tipe saat kompilasi.

## Hasil

```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 13
Menjalankan tes minggu 1 sampai 13  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11 | week12 | week13)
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
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.188 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.043 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.087 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.034 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.033 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.046 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Running id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.624 s -- in id.ac.upb.asetpinjam.Minggu11DaoTest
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
[INFO] [stdout] 22:38:43.131 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu12AsetApiTest]: Minggu12AsetApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 22:38:43.385 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:44.273+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Starting Minggu12AsetApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:44.275+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:47.027+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:47.027+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:47.031+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:47.101+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Started Minggu12AsetApiTest in 3.409 seconds (process running for 5.136)
[WARNING] [stderr] Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
[WARNING] [stderr] OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[WARNING] [stderr] WARNING: A Java agent has been loaded dynamically (C:\Users\LENOVO LOQ\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar)
[WARNING] [stderr] WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
[WARNING] [stderr] WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
[WARNING] [stderr] WARNING: Dynamic loading of agents will be disallowed by default in a future release
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.033 s -- in id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] Running id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 2026-12-25T22:38:48.903+07:00  INFO 24060 --- [asetpinjam-api] [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest]: Minggu13LanjutanApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 2026-12-25T22:38:48.914+07:00  INFO 24060 --- [asetpinjam-api] [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 2026-12-25T22:38:49.380+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 439 ms
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:49.506+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:49.507+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:50.091+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:50.091+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:50.092+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:50.104+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.651 seconds (process running for 8.14)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:50.190+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:50.190+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:50.751+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:50.751+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:50.752+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:50.761+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.616 seconds (process running for 8.797)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:50.856+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:50.856+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:51.335+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:51.336+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:51.336+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2026-12-25T22:38:51.343+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.537 seconds (process running for 9.379)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:51.427+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:51.427+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:51.852+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:51.852+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:51.853+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:51.866+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.479 seconds (process running for 9.901)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:51.932+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:51.933+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:52.470+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:52.470+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:52.471+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:52.479+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.586 seconds (process running for 10.514)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T22:38:52.547+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 24060 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T22:38:52.547+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T22:38:52.930+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T22:38:52.930+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T22:38:52.931+07:00  INFO 24060 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T22:38:52.936+07:00  INFO 24060 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.423 seconds (process running for 10.972)
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.076 s -- in id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.035 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  7.192 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [ 12.377 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  21.397 s
[INFO] Finished at: 2026-12-25T22:38:53+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> mvn -B -ntp test "-Dgroups=week13"
[INFO] Scanning for projects...
[INFO] Loaded 25063 auto-discovered prefixes for remote repository central (prefixes-central.txt)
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
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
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
[INFO] Running id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 08:55:07.414 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest]: Minggu13LanjutanApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
[INFO] [stdout] 08:55:07.612 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:08.231+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:08.234+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:10.364+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:10.365+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:10.367+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-26T08:55:10.410+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 2.579 seconds (process running for 3.875)
[WARNING] [stderr] Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
[WARNING] [stderr] WARNING: A Java agent has been loaded dynamically (C:\Users\LENOVO LOQ\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar)
[WARNING] [stderr] WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
[WARNING] [stderr] WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
[WARNING] [stderr] WARNING: Dynamic loading of agents will be disallowed by default in a future release
[WARNING] [stderr] OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[INFO] [stdout] 2026-12-26T08:55:11.881+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 457 ms
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:12.044+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:12.044+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:12.507+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:12.507+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:12.508+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-26T08:55:12.520+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.517 seconds (process running for 5.986)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:12.808+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:12.808+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:13.344+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:13.344+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:13.345+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-26T08:55:13.360+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.599 seconds (process running for 6.825)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:13.455+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:13.455+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:13.801+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:13.802+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:13.803+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-26T08:55:13.815+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.398 seconds (process running for 7.28)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:13.883+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:13.884+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:14.180+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:14.180+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:14.180+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2026-12-26T08:55:14.188+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.332 seconds (process running for 7.654)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:14.244+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:14.245+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:14.559+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:14.560+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:14.560+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2026-12-26T08:55:14.564+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.351 seconds (process running for 8.029)
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-26T08:55:14.609+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 22256 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-26T08:55:14.609+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-26T08:55:14.901+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-26T08:55:14.902+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-26T08:55:14.902+07:00  INFO 22256 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
[INFO] [stdout] 2026-12-26T08:55:14.906+07:00  INFO 22256 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 0.319 seconds (process running for 8.372)
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.753 s -- in id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.030 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  3.441 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  9.562 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  14.359 s
[INFO] Finished at: 2026-12-26T08:55:15+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> 
```
