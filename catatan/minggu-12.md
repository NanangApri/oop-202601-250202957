# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Tujuan

> - Memahami alur controller, service, repository.
> - Membuat endpoint REST.

## Yang saya kerjakan

Syaa melengkapi `AsetController` agarr memiliki empat endpoint sesuai kontrak, yaitu `POST /api/aset` untuk membuat aset dengan status `201`, `GET /api/aset` untuk mengambil daftar aset dengan status `200`, `GET /api/aset/{kode}` untuk mencari satu aset dengan status `200`, dan `DELETE /api/aset/{kode}` untuk menghapus aset dengan status `204`, kemudiann Controller hanya menerima permintaan, memanggil `AsetService`, lalu mengembalikan respons tanpa memuat logika bisnis. Di `AsetService` saya mengisi method `buat`, `cari`, `semua`, dan `hapus`; pembuatan objek aset diserahkan ke `AsetFactory.buat` dan penyimpanannya lewat `AsetRepository` yg sudah tersedi, lalu Saya juga menambahkan satu method di `GlobalExceptionHandler` supaya `AsetTidakDitemukanException` diubah menjadi respons `404` berbentuk `KesalahanApi`. Setelah semua selesai saya menjalankan `.\scripts\uji.ps1 12`, `mvn -pl api spring-boot:run`, lalu buka http://localhost:8080/swagger-ui.html dan keenam tes `Minggu12AsetApiTest` lulus,lalu syaa mencatat semua yang saya kerjakan di `catatan/minggu-12.md`.

## Keputusan desain

Keputusan utama minggu ini adlah cara memetakan `AsetRequest` ke atribut `AsetFactory.buat`. Saya membuat method bantu `atribut` di `AsetService` yang memakai `switch` pada jenis aset. Untuk `RUANG` saya kirim satu atribut berupa `kapasitas`; untuk `LAPTOP` saya kirim `spesifikasi` dan `nomorInventaris`; untuk `ALAT_LAB` saya kirim `laboratorium` dan `tingkatRisiko`. Atribut yang tidak dipakai oleh jenis tersebut tidak saya kirim sama sekali, jadi nilai null pada field lain tidak mengganggu.

Untuk atribut yang null, saya membedakan penanganannya. Pada `RUANG`, `kapasitas` yang null saya tolak lebih dulu dengan `IllegalArgumentException` karena `AsetFactory` membaca kapasitas sebagai String lalu mengubahnya menjadi angka. Pada `LAPTOP` dan `ALAT_LAB`, nilai null saya teruskan ke `AsetFactory.buat` karena factory dan konstruktor `Laptop` serta `AlatLab` sudah menolak nilai null atau kosong dengan `IllegalArgumentException`. Dengan begitu aturan validasi tetap berada di satu tempat dan tidak ditulis dua kali. Keputusan ini saya catat sebagai A-09 di `docs/asumsi.md`.

Saya juga menambahkan pengecekan kode ganda di `AsetService.buat` memakai `repository.cariByKode` dan melempar `AsetSudahAdaException` bila kode sudah terdaftar, sesuai arahan bahwa kelas itu sudah disiapkan untuk dipetakan ke `409` pada Minggu 13. Untuk `cari` dan `hapus`, bila data tidak ditemukan saya melempar `AsetTidakDitemukanException`. Karena exception tersebut tidak bisa langsung menjadii status HTTP, `GlobalExceptionHandler` minggu ini saya isi pemetaan minimal ke `404` dengan bentuk `KesalahanApi`.

## Kendala

Bagian yang sempat membuat saya berpikir adalah menangani atribut null tanpa memunculkan `NullPointerException`. Awalnya saya berpikir semua atribut cukup diteruskan ke factory, tetapi untuk `kapasitas` yang bertipe `Integer` nilai null tidak punya bentuk teks yang wajar untuk dikonversi menjadi angka. Akhirnya saya menambahkan pengecekan khusus untuk kapasitas, sedangkan atribut lain saya biarkan ditolak oleh factory atau konstruktor model agar pesan kesalahannya tetap konsisten.

Kendala lain ada pada status `404`. Method `cari` di service mengembalikan `AsetResponse`, bukan `Optional`, sehingga exception yang dilempar tidak otomatis menjadi `404`.saya mengatasinya dengan menambahkan `@ExceptionHandler` di `GlobalExceptionHandler`, lalu menguji ulang lewat `Minggu12AsetApiTest` untuk memastikan `GET` dan `DELETE` pada kode yang tidak ada benar-benar menghasilkan `404`.

Saat mencoba menjalankan `mvn -pl api spring-boot:run`, Maven sempat gagal karena artefak `id.ac.upb:asetpinjam-core:jar:0.1.0` belum ada di repositori lokal. Penyebabnya modul `core` belum dipasang ke repositori lokal ketika perintah hanya dijalankan untuk modul `api`.  SAya mengatasinya dengan menjalankan `mvn -pl core install -DskipTests` terlebih dahulu sesuai panduan, lalu menjalankan ulang `mvn -pl api spring-boot:run`. Aplikasi berhasil start di port `8080`, dan saya mencoba endpoint langsung dengan hasil: `GET /api/aset` mengembalikan `200`, `POST /api/aset` mengembalikan `201` beserta isi aset, `GET /api/aset/{kode}` mengembalikan `200` untuk data yang ada dan `404` untuk data yang tidak ada, `DELETE` mengembalikan `204`, `/v3/api-docs` memuat `/api/aset`, serta `/swagger-ui.html` mengembalikan `200`.

## Kuis
---
### Soal
---
1. Mengapa controller tidak boleh berisi logika bisnis?
2. Kapan API mengembalikan 201, 204, dan 404?
3. Apa manfaat dependency injection bagi repository?

---
### Jawaban
---
1. Controller tidak boleh berisi logika bisnis karena tugasnya hanya menjadi pintu masuk dan keluar HTTP, yaitu menerima permintaan lalu mengembalikan respons. Kalau logika bisnis ditaruh di controller, aturan menjadi tercampur dengan urusan web, sulit diuji, dan mudah terduplikasi saat ada endpoint lain yang memakai aturan yang sama.
2. API mengembalikan `201` ketikka `POST` berhasil membuat data baru, `204` ketika `DELETE` berhasil menghapus data dan tidak ada isi yang perlu dikembalikan, serta `404` ketika data yang diminta berdasarkan kode tidak ditemukan.
3. Dependency injection membuat service menerima repository melalui konstruktor dalam bentuk interface, sehingga service tidak perlu membuat sendiri objek penyimpanannya. Dengan begitu implementasi penyimpanan bisa diganti, misalnya dari `InMemoryAsetRepository` ke JDBC atau tiruan untuk tes, tanpa mengubah kode service.

## Penggunaan AI

- Alat yang dipakai: DeepSeek
- Bagian yang dibantu AI: `GlobalExceptionHandler`.
- Prompt utama:
    - Bagaimana pengerjaan minggu12 berdasarkan file yang saya kirim??
    - Bagaimana memetakan `AsetTidakDitemukanException` menjadi respons `404` berbentuk `KesalahanApi` di `GlobalExceptionHandler`?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan service langsung membuat objek `new Ruang`, `new Laptop`, dan `new AlatLab` berdasarkan jenis. Saya tolak karena aturan modul core meminta semua pembuatan aset lewat `AsetFactory.buat`. AI juga sempat menyarankan mengembalikan `ResponseEntity` dari service, tetapi saya ubah supaya service tetap mengembalikan `AsetResponse` dan pengaturan status HTTP dilakukan di controller agar pemisahan lapisnya jelas.
- Satu hal yang saya pahami lebih baik sekarang: lapisan controller, service, dan repository punya tanggung jawab yang jelas. Controller mengurus HTTP, service mengurus alur dan aturan, sedangkan repository mengurus penyimpanan. Dependency injection membuat ketiganya tersambung tanpa saling membuat objek secara langsung, sehingga mudah diganti dan diuji.

## Hasil
```
PS C:\Users\LENOVO LOQ\oop-202601-250202957> .\scripts\uji.ps1 12
Menjalankan tes minggu 1 sampai 12  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11 | week12)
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
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.119 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.062 s -- in id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu10Test
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Running id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.170 s -- in id.ac.upb.asetpinjam.Minggu11DaoTest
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
[INFO] Running id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] [stdout] 13:16:45.545 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu12AsetApiTest]: Minggu12AsetApiTest does not declare any static, non-private, non-final, nestedclasses annotated with @Configuration.
[INFO] [stdout] 13:16:45.730 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] [stdout] 
[INFO] [stdout]   .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

[INFO] [stdout]  :: Spring Boot ::               (v3.5.16)
[INFO] [stdout] 
[INFO] [stdout] 2026-12-25T13:16:46.354+07:00  INFO 33416 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Starting Minggu12AsetApiTest using Java 21.0.12.1 with PID 33416 (started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
[INFO] [stdout] 2026-12-25T13:16:46.356+07:00  INFO 33416 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : No active profile set, falling back to 1 default profile: "default"
[INFO] [stdout] 2026-12-25T13:16:48.489+07:00  INFO 33416 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
[INFO] [stdout] 2026-12-25T13:16:48.489+07:00  INFO 33416 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
[INFO] [stdout] 2026-12-25T13:16:48.492+07:00  INFO 33416 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
[INFO] [stdout] 2026-12-25T13:16:48.532+07:00  INFO 33416 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Started Minggu12AsetApiTest in 2.569 seconds (process running for 3.954)
[WARNING] [stderr] Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please addMockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
[WARNING] [stderr] WARNING: A Java agent has been loaded dynamically (C:\Users\LENOVO LOQ\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar)
[WARNING] [stderr] WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
[WARNING] [stderr] WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
[WARNING] [stderr] WARNING: Dynamic loading of agents will be disallowed by default in a future release
[WARNING] [stderr] OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.767 s -- in id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ............................................................................. SUCCESS [  0.032 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ....................................................................... SUCCESS [  5.150 s]
[INFO] Aset-Pinjam API (minggu 12-15) ....................................................................... SUCCESS [  6.715 s]
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  13.335 s
[INFO] Finished at: 2026-12-25T13:16:50+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
PS C:\Users\LENOVO LOQ\oop-202601-250202957> mvn -pl api spring-boot:run
[INFO] Scanning for projects...
[INFO] Loaded 25052 auto-discovered prefixes for remote repository central (prefixes-central.txt)
[INFO] 
[INFO] -----------------------------------------------< id.ac.upb:asetpinjam-api >-----------------------------------------------
[INFO] Building Aset-Pinjam API (minggu 12-15) 0.1.0
[INFO]   from api\pom.xml
[INFO] ---------------------------------------------------------[ jar ]----------------------------------------------------------
[INFO] Loaded 64 auto-discovered prefixes for remote repository apache.snapshots (prefixes-apache.snapshots.txt)
[INFO] 
[INFO] >>> spring-boot:3.5.16:run (default-cli) > test-compile @ asetpinjam-api >>>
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
[INFO] <<< spring-boot:3.5.16:run (default-cli) < test-compile @ asetpinjam-api <<<
[INFO] 
[INFO] 
[INFO] --- spring-boot:3.5.16:run (default-cli) @ asetpinjam-api ---
[INFO] Loaded 50 auto-discovered prefixes for remote repository ow2-snapshot (prefixes-ow2-snapshot.txt)
[INFO] Attaching agents: []

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-25T13:18:15.034+07:00  INFO 34332 --- [asetpinjam-api] [           main] i.a.u.a.api.AsetPinjamApplication        : Starting AsetPinjamApplicationusing Java 21.0.12.1 with PID 34332 (C:\Users\LENOVO LOQ\oop-202601-250202957\api\target\classes started by LENOVO LOQ in C:\Users\LENOVO LOQ\oop-202601-250202957\api)
2026-12-25T13:18:15.037+07:00  INFO 34332 --- [asetpinjam-api] [           main] i.a.u.a.api.AsetPinjamApplication        : No active profile set, fallingback to 1 default profile: "default"
2026-12-25T13:18:16.139+07:00  INFO 34332 --- [asetpinjam-api] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port 8080 (http)
2026-12-25T13:18:16.156+07:00  INFO 34332 --- [asetpinjam-api] [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-12-25T13:18:16.156+07:00  INFO 34332 --- [asetpinjam-api] [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/10.1.55]
2026-12-25T13:18:16.231+07:00  INFO 34332 --- [asetpinjam-api] [           main] o.a.c.c.C.[Tomcat].[localhost].[/]       : Initializing Spring embedded WebApplicationContext
2026-12-25T13:18:16.233+07:00  INFO 34332 --- [asetpinjam-api] [           main] w.s.c.ServletWebServerApplicationContext : Root WebApplicationContext: initialization completed in 1148 ms
2026-12-25T13:18:16.780+07:00  INFO 34332 --- [asetpinjam-api] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path '/'
2026-12-25T13:18:16.790+07:00  INFO 34332 --- [asetpinjam-api] [           main] i.a.u.a.api.AsetPinjamApplication        : Started AsetPinjamApplication in 2.254 seconds (process running for 2.633)
2026-12-25T13:18:27.732+07:00  INFO 34332 --- [asetpinjam-api] [nio-8080-exec-1] o.a.c.c.C.[Tomcat].[localhost].[/]       : Initializing Spring DispatcherServlet 'dispatcherServlet'
2026-12-25T13:18:27.733+07:00  INFO 34332 --- [asetpinjam-api] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet        : Initializing Servlet 'dispatcherServlet'
2026-12-25T13:18:27.736+07:00  INFO 34332 --- [asetpinjam-api] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet        : Completed initialization in 3 ms
2026-12-25T13:18:28.709+07:00  INFO 34332 --- [asetpinjam-api] [nio-8080-exec-4] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 520 ms
2026-12-25T13:20:36.873+07:00  INFO 34332 --- [asetpinjam-api] [ionShutdownHook] o.s.b.w.e.tomcat.GracefulShutdown        : Commencing graceful shutdown. Waiting for active requests to complete
2026-12-25T13:20:36.888+07:00  INFO 34332 --- [asetpinjam-api] [tomcat-shutdown] o.s.b.w.e.tomcat.GracefulShutdown        : Graceful shutdown complete
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] --------------------------------------------------------------------------------------------------------------------------
[INFO] Total time:  02:27 min
[INFO] Finished at: 2026-12-25T13:20:36+07:00
[INFO] --------------------------------------------------------------------------------------------------------------------------
Terminate batch job (Y/N)? y
PS C:\Users\LENOVO LOQ\oop-202601-250202957>  

```

![alt text](/catatan/Hasil/image.png)
