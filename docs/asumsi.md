# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok(false)
- Alasan: karenaa sistem memeriksa apkah waktu mulai peminjaman baru lebih awal dari waktu selesai peminjaman lama dan sebaliknya. Karena kedua waktu hanya bertemu tepat pada batas selesai dan mulai, tidak ada waktu yang saling tumpang tindih.Karna kedua peminjaman tidak berlangsung pada waktu yang bersamaan. Jadi ini itu seperti peminjam pertama selesai meminjam laptop pukul 11.00, lalu peminjam kedua mulai meminjam pada pukul 11.00 tepat setelah peminjam pertama selesai, sehingga peminjam kedua tersebut bisa meminjam laptop tersebut tanpa bentrok. 
- Dampak ke kode: `JadwalPeminjaman.java` –> `bentrok()` dan `ajukan()`, `BatasBentrokTest.java` –> `selesaiSamaDenganMulai()`
- Tes yang membuktikan: `mahasiswa/BatasBentrokTest.java`, method `selesaiSamaDenganMulai`, `Minggu07JadwalTest.java`.

## A-02: Rumus denda progresif
- Pertanyaan: Bagaimana denda bertambah seiring lama keterlambatan?
- Keputusan: Denda = denda flat + (hari terlambat / 7) x denda satu hari. Setiap kelipatan 7 hari terlambat menambah denda sebesar satu hari.
- Alasan: Rumusnya sederhana dan mudah dijelaskan. Denda tetap sama dengan flat pada hari 1-6, lalu naik bertahap setiap minggu, sehingga tidak pernah lebih murah dan tidak pernah turun.
- Dampak ke kode: `denda/DendaProgresif.hitung(Aset, int)`.
- Tes yang membuktikan: `Minggu05AbstraksiTest.java`.

## A-03: Hitungan denda dipindah ke dendaDasar
- Pertanyaan: Bagaimana subclass tetap memakai hitungan denda dasar setelah hitungDenda di Aset dijadikan abstract?
- Keputusan: Isi `hitungDenda` yang lama saya pindahkan ke method `dendaDasar` di Aset, lalu `hitungDenda` saya jadikan `abstract`. Kemudian di Ruang, Laptop, dan AlatLab saya mengganti pemanggilan dengan menggunakan`super.dendaDasar` dan mengalikannya dengan multiplier jenisnya: 1x, 2x, dan 4x.
- Alasan: Method abstract tidak punya isi, sehingga tidak bisa dipanggil lewat `super`.
- Dampak ke kode: `Aset.dendaDasar`, `Aset.hitungDenda`, serta `hitungDenda` di Ruang, Laptop, dan AlatLab.
- Tes yang membuktikan: `Minggu05AbstraksiTest.java`

## A-04: DIAJUKAN tidak dihitung dalam kuota
- Pertanyaan: Apakah peminjaman berstatus DIAJUKAN ikut dihitung dalam kuota laptop?
- Keputusan: Tidak. Kuota hanya menghitung peminjaman laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama.
- Alasan: Pengajuan yang masih DIAJUKAN belum tentu disetujui, jadi peminjam belum benar-benar memegang laptop tersebut. Keputusan ini juga mengikuti aturan pasti nomor 5 di `docs/aturan-bisnis.md` yang menyebut status aktif hanya DISETUJUI atau DIPINJAM.
- Dampak ke kode: `JadwalPeminjaman.ajukan(Peminjaman)`.
- Tes yang membuktikan: `mahasiswa/KeputusanMinggu09Test.java`, method `diajukanTidakDihitungKuota`.

## A-05: DITOLAK dan DIBATALKAN masih menempati jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal aset?
- Keputusan: Ya. Keduanya tetap tersimpan di jadwal dan tetap dianggap bentrok bila waktunya tumpang tindih dengan pengajuan baru pada aset yang sama.
- Alasan: Saya memilih agar pengecekan bentrok tetap memakai satu aturan yang sama untuk semua data di jadwal. Dengan begitu, hasil `bentrok()` dan `ajukan()` tidak berbeda, dan riwayat pengajuan yang sudah final tidak hilang dari daftar. Pengecualian status hanya saya pakai untuk perhitungan kuota laptop, bukan untuk pengecekan jadwal.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` dan `JadwalPeminjaman.ajukan(Peminjaman)`.
- Tes yang membuktikan: `mahasiswa/KeputusanMinggu09Test.java`, method `ditolakMasihMenempatiJadwal` dan `dibatalkanMasihMenempatiJadwal`.

## A-06: Pembuatan aset dipusatkan di AsetFactory
- Pertanyaan: Bagaimana memastikan pembuatan `Ruang`, `Laptop`, dan `AlatLab` konsisten dan tidak tersebar di banyak tempat?
- Keputusan: Semua pembuatan aset lewat `AsetFactory.buat(JenisAset, String, String, String...)`. Jenis aset menentukan atribut yang wajib: RUANG memakai kapasitas, LAPTOP memakai spesifikasi dan nomor inventaris, sedangkan ALAT_LAB memakai laboratorium dan tingkat risiko. Jumlah atribut yang salah, angka yang tidak valid, atau jenis null ditolak dengan `IllegalArgumentException`. Validasi isi seperti kapasitas harus lebih dari nol tetap berada di konstruktor masing-masing kelas.
- Alasan: Kalau pembuatan objek tersebar, aturan atribut bisa berbeda di tiap tempat dan lebih mudah lolos dari pemeriksaan. Dengan satu pintu, kesalahan masukan bisa ditolak lebih awal dan pesannya konsisten. Validasi isi tidak saya pindahkan ke factory supaya aturannya tidak ditulis dua kali dan tetap dekat dengan kelas yang memilikinya.
- Dampak ke kode: `factory/AsetFactory.buat(JenisAset, String, String, String...)`.
- Tes yang membuktikan: `KeputusanMinggu10Test.java`; `Minggu10PatternTest.java`.

## A-07: Strategi denda diberikan lewat konstruktor
- Pertanyaan: Bagaimana `LayananDenda` bisa memakai rumus denda yang berbeda tanpa diubah?
- Keputusan: `AturanDenda` disimpan di field final dan diberikan lewat konstruktor. Konstruktor menolak `null` dengan `IllegalArgumentException`. Method `hitung` hanya meneruskan aset dan jumlah hari terlambat ke strategi yang dipakai.
- Alasan: Dengan cara ini `LayananDenda` tidak terikat pada satu rumus. Kalau ada aturan baru, cukup menambah implementasi `AturanDenda` lain tanpa mengubah kelas layanan. Penyuntikan lewat konstruktor juga memudahkan tes memakai strategi palsu untuk memastikan hasilnya benar-benar berasal dari strategi yang diberikan.
- Dampak ke kode: `denda/LayananDenda` dan `kontrak/AturanDenda`.
- Tes yang membuktikan: `KeputusanMinggu10Test.java`; `Minggu10PatternTest.java`.

## A-08: Hierarki aset dipetakan ke satu tabel
- Pertanyaan: Bagaimana cara memetakan `Ruang`, `Laptop`, dan `AlatLab` ke dalam database tanpa mengubah skema?
- Keputusan: Semua jenis aset disimpan di satu tabel `aset` dengan kolom `jenis` sebagai pembeda. Kolom bersama seperti `kode`, `nama`, `status`, dan `kondisi` dipakai oleh semua jenis, sedangkan kolom khusus (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`) diisi hanya untuk jenis yang memakainya dan diisi `NULL` untuk jenis lain.
- Alasan: Skema dari dosen sudah mendukung cara ini, jadi tidak perlu menambah tabel baru. Saat membaca baris, nilai `jenis` dipakai untuk memanggil `AsetFactory.buat`, lalu status dan kondisi dipulihkan dari kolomnya. Dengan begitu pembuatan objek tetap lewat satu pintu dan aturan minggu 10 tetap terpakai.
- Dampak ke kode: `JdbcAsetDAO.simpan`, `JdbcAsetDAO.perbarui`, dan `JdbcAsetDAO.petakan`.
- Tes yang membuktikan: `Minggu11DaoTest.java`, method `simpanLaluCariRuang`, `simpanLaluCariLaptop`, dan `semuaMengembalikanSemuaAset`.

## A-09: Atribut null saat memetakan AsetRequest di AsetService
- Pertanyaan: Bagaimana menangani atribut `AsetRequest` yang bernilai null ketika dipetakan ke `AsetFactory.buat`?
- Keputusan: `AsetService` memilih daftar atribut sesuai `jenis` lewat method bantu `atribut`. Atribut yang tidak dipakai oleh jenis tersebut diabaikan. Untuk `RUANG`, nilai `kapasitas` yang null ditolak lebih dulu dengan `IllegalArgumentException` yang jelas. Untuk `LAPTOP` dan `ALAT_LAB`, atribut yang diperlukan diteruskan apa adanya ke `AsetFactory.buat`, lalu nilai null atau kosong ditolak oleh factory atau konstruktor `Laptop` dan `AlatLab` dengan `IllegalArgumentException`.
- Alasan: Aturan validasi tetap terpusat di factory dan kelas model sehingga tidak ditulis dua kali. Pengecekan khusus kapasitas diperlukan karena `AsetFactory` mengubah kapasitas dari String menjadi angka; kalau null diteruskan begitu saja, pesannya bergantung pada kegagalan konversi. Dengan pengecekan awal, kesalahan langsung terbaca sebagai kapasitas yang belum diisi.
- Dampak ke kode: `AsetService.buat` dan `AsetService.atribut`.
- Tes yang membuktikan: `Minggu12AsetApiTest.java` (kontrak endpoint); penolakan masukan tidak valid lewat jalur 400 diuji pada `Minggu13LanjutanApiTest.java`, method `aturanDomainYangDilanggarMenjadi400`.

## A-10: Anotasi validasi untuk atribut yang bergantung pada jenis
- Pertanyaan: Anotasi validasi Jakarta mana yang dipakai untuk `kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, dan `tingkatRisiko`?
- Keputusan: Hanya `jenis` yang diberi `@NotNull`, sedangkan `kode` dan `nama` diberi `@NotBlank`. Atribut khusus jenis tidak diberi `@NotNull` atau `@Positive` di level field. Pemeriksaan atribut tersebut tetap diserahkan ke `AsetFactory.buat(...)` dan konstruktor model, termasuk aturan kapasitas harus lebih dari nol.
- Alasan: Setiap jenis hanya memakai sebagian atribut. Kalau semua atribut diberi `@NotNull`, permintaan `RUANG` yang tidak menyertakan `laboratorium` ikut ditolak padahal field itu tidak relevan. Anotasi `@Positive` pada `kapasitas` juga akan mengubah pelanggaran aturan domain menjadi error validasi per field, padahal aturan domain diminta menghasilkan `400` dengan `pesan`. Dengan cara ini validasi bentuk tetap di DTO dan validasi makna tetap terpusat di domain.
- Dampak ke kode: `AsetRequest`, `AsetController.buat` (memakai `@Valid`), `AsetService.atribut`, `AsetFactory.buat`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.java`, method `kodeKosongDitolakDenganPesanPerField`, `jenisKosongDitolakDenganPesanPerField`, dan `aturanDomainYangDilanggarMenjadi400`.

## A-11: Pembulatan hari keterlambatan ke atas
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Sistem hanya mengenal hari bulat pada `hitungDenda`.)
- Keputusan: Selisih waktu dari batas selesai sampai aset dikembalikan dibulatkan ke atas ke satuan hari penuh. Terlambat 1 menit dihitung 1 hari penuh, sedangkan terlambat 25 jam (1 hari lebih 1 jam) dihitung 2 hari penuh. Jika dikembalikan tepat waktu atau lebih awal, jumlah hari terlambat adalah 0. Setelah itu denda dihitung dengan `hitungDenda(hariTerlambat)` atau `LayananDenda.hitung(aset, hariTerlambat)`.
- Alasan: `hitungDenda` hanya menerima `int` hari, sehingga selisih waktu harus diubah dulu menjadi hari bulat. Pembulatan ke atas saya pilih agar keterlambatan sedikit pun tidak gratis dan denda tidak pernah turun ketika keterlambatan bertambah. Aturannya juga sederhana dan tidak mengubah rumus denda yang sudah ada.
- Dampak ke kode: `Aset.hitungDenda(int)` dan `Aset.dendaDasar(int)`, `DendaFlat.hitung(Aset, int)`, `DendaProgresif.hitung(Aset, int)`, serta `LayananDenda.hitung(Aset, int)` tetap menerima hari bulat. Pembulatan dilakukan sebelum memanggil method tersebut; saat ini belum ada method produksi khusus yang mengubah `LocalDateTime` menjadi hari terlambat.
- Tes yang membuktikan: `mahasiswa/PembulatanDendaTest.java`, method `terlambatSatuMenitDihitungSatuHariPenuh`, `terlambatDuaPuluhLimaJamDihitungDuaHariPenuh`, dan `tepatWaktuDihitungNolHari`.

## A-12: Satu peminjam boleh meminjam aset yang sama dua kali sehari
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama kedua rentang waktunya tidak tumpang tindih dan aturan lain tetap terpenuhi. Keduanya dianggap sebagai dua peminjaman terpisah pada jadwal aset yang sama. Jika waktunya tumpang tindih, peminjaman kedua tetap dianggap bentrok dan ditolak.
- Alasan: Aturan pasti nomor 4 hanya melarang bentrok berdasarkan irisan waktu pada aset yang sama, tidak membatasi jumlah peminjaman per peminjam per hari. Setelah slot pertama selesai, aset sudah bebas dan boleh dipakai lagi pada slot berikutnya di hari yang sama. Ini juga sejalan dengan A-01: selesai tepat saat peminjaman lain mulai tidak dihitung bentrok.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` dan `JadwalPeminjaman.ajukan(Peminjaman)`. Keduanya hanya memeriksa irisan waktu pada aset yang sama; `ajukan` juga memeriksa kuota laptop. Tidak ada pemeriksaan "peminjam dan aset yang sama pada hari yang sama", sehingga tidak perlu mengubah kode produksi.
- Tes yang membuktikan: `mahasiswa/PeminjamAsetSamaSehariTest.java`, method `bolehMeminjamAsetSamaDuaKaliSehariJikaTidakTumpangTindih` dan `tetapBentrokJikaSlotSehariTumpangTindih`.

## A-13: Biaya kondisi aset memburuk tanpa saksi ditanggung peminjam terakhir
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Peminjam terakhir yang mengembalikan aset menanggung biaya perbaikan atau penggantian. Tidak adanya saksi tidak memindahkan biaya ke instansi. Petugas tetap mencatat kondisi saat kembali; perbandingan kondisi saat serah terima dan saat kembali menjadi dasar, bukan kesaksian orang ketiga. Jika kondisi memburuk, `Aset.setKondisi(...)` mencatat kondisi baru; bila menjadi `RUSAK_BERAT` atau aset ditandai `RUSAK`, aset tidak bisa dipinjam sampai diperbaiki.
- Alasan: Peminjam terakhir adalah pihak yang memegang aset, jadi ia paling bertanggung jawab atas perubahan kondisi. Sistem tidak punya field saksi; kalau tidak ada saksi membuat biaya gratis, aturan perawatan aset mudah dihindari. Mencatat kondisi di data aset dan menautkannya ke peminjaman terakhir membuat tanggung jawab tetap jelas tanpa menambah data saksi.
- Dampak ke kode: `Aset.getKondisi()`, `Aset.setKondisi(Kondisi)`, `Aset.setStatus(StatusAset)`, `Aset.bisaDipinjam()`, dan `Peminjaman.getPeminjam()`. Belum ada kelas penagihan biaya; pencatatan kondisi dan identifikasi peminjam terakhir adalah dasar untuk penagihan di layanan pengembalian.
- Tes yang membuktikan: `mahasiswa/BiayaKondisiMemburukTest.java`, method `kondisiMemburukTanpaSaksiDicatatDanPeminjamTerakhirTeridentifikasi`.

## A-14: Pengajuan disetujui dibatalkan bila aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: Pengajuan berstatus `DISETUJUI` dibatalkan menjadi `DIBATALKAN`, bukan `DIPINJAM`. Peminjam tidak dikenai denda. Aset ditandai rusak sehingga `bisaDipinjam()` bernilai false dan tidak boleh diserahkan. Karena status `DISETUJUI` hanya bisa berpindah ke `DIPINJAM` atau `DIBATALKAN`, `DIBATALKAN` adalah satu-satunya jalur yang benar saat serah terima tidak bisa dilakukan. Sesuai A-05, data `DIBATALKAN` tetap tercatat di jadwal.
- Alasan: Serah terima tidak boleh memindahkan aset rusak ke peminjam karena aturan pasti nomor 2 mensyaratkan aset `TERSEDIA` dan bukan `RUSAK_BERAT`. Pembatalan melindungi kedua pihak, dan denda hanya berlaku untuk keterlambatan pengembalian, bukan kerusakan yang sudah ditemukan sebelum aset diterima peminjam.
- Dampak ke kode: `Aset.bisaDipinjam()`, `Aset.setStatus(StatusAset)`, `Aset.setKondisi(Kondisi)`, dan `Peminjaman.ubahStatus(StatusPeminjaman)`. `ubahStatus` mengizinkan `DISETUJUI -> DIBATALKAN`; pengecekan `bisaDipinjam()` harus dilakukan sebelum serah terima karena method status tidak memeriksa kondisi aset.
- Tes yang membuktikan: `mahasiswa/AsetRusakSebelumSerahTerimaTest.java`, method `pengajuanDisetujuiDibatalkanJikaAsetRusakSebelumSerahTerima`.

## A-15: Pembatalan mendadak tanpa sanksi dan DIAJUKAN tidak langsung DIBATALKAN
- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah `DIAJUKAN` langsung `DIBATALKAN`?
- Keputusan: Pembatalan mendadak tidak dikenai sanksi denda. Pembatalan hanya boleh dilakukan dari status `DISETUJUI`; `DIAJUKAN` tidak bisa langsung menjadi `DIBATALKAN`. Pengajuan yang masih `DIAJUKAN` harus ditolak lewat `DITOLAK` atau disetujui dulu lalu dibatalkan lewat `DISETUJUI -> DIBATALKAN`. Perpindahan `DIAJUKAN -> DIBATALKAN` ditolak dengan `StatusTidakSahException` dan status tidak berubah. Sesuai A-05, slot yang sudah `DIBATALKAN` tetap tercatat menempati jadwal.
- Alasan: Aturan pasti nomor 6 hanya menyediakan jalur `DIAJUKAN -> DISETUJUI/DITOLAK` dan `DISETUJUI -> DIPINJAM/DIBATALKAN`. Denda yang ada hanya denda keterlambatan pengembalian, tidak ada aturan atau kode sanksi pembatalan. Dengan mengikuti jalur status yang sudah ditetapkan, riwayat pengajuan dan pembatalan tetap konsisten; dampak pembatalan mendadak cukup pada slot jadwal yang tetap terpakai menurut A-05.
- Dampak ke kode: `Peminjaman.ubahStatus(StatusPeminjaman)` (menolak `DIAJUKAN -> DIBATALKAN` dan mengizinkan `DISETUJUI -> DIBATALKAN`), `StatusTidakSahException`; tidak ada kode perhitungan sanksi pembatalan. `JadwalPeminjaman.bentrok(Peminjaman)` dan `ajukan(Peminjaman)` tetap memakai status `DIBATALKAN` sesuai A-05.
- Tes yang membuktikan: `mahasiswa/PembatalanMendadakTest.java`, method `diajukanTidakBolehLangsungDibatalkan` dan `pembatalanMendadakDariDisetujuiTetapSahTanpaDenda`.

## A-16: Profil Spring `jdbc` dan Docker Compose dari nol
- Pertanyaan: Bagaimana mengganti repositori memori dengan JDBC tanpa merusak tes API Minggu 12-13, dan bagaimana menjalankan seluruh sistem dari nol?
- Keputusan: `JdbcAsetRepository` dan `JdbcPeminjamanRepository` diberi `@Profile("jdbc")` dan `@Primary`. Profil bawaan tetap memakai `InMemoryAsetRepository` dan `InMemoryPeminjamanRepository`, sedangkan Docker serta run lokal dengan `SPRING_PROFILES_ACTIVE=jdbc` memakai JDBC. `Dockerfile` memakai build multi-stage Maven/JDK 21 lalu JRE 21; `.dockerignore` mengecualikan `target/`, `.git/`, `.env`, `docs/`, `catatan/`, dan berkas markdown. `docker-compose.yml` menjalankan `db` (PostgreSQL 16 dengan volume `schema.sql` dan `seed.sql` serta healthcheck) dan `api` yang menunggu `db` sehat, memakai host `db`, port container 5432, profil `jdbc`, dan kredensial dari `.env`.
- Alasan: Tes Minggu 12-13 berjalan tanpa database dan mengharapkan penyimpanan memori kosong di setiap metode. Profil terpisah menjaga kontrak `AsetRepository` dan `AsetService` tanpa mengubah kelas yang disediakan dosen. Multi-stage menjaga image akhir kecil, healthcheck mencegah API gagal koneksi saat PostgreSQL belum siap, dan `.env` menjaga password tidak tertulis di image maupun repository.
- Dampak ke kode: `JdbcAsetRepository`, `JdbcPeminjamanRepository`, `InMemoryAsetRepository`, `InMemoryPeminjamanRepository`, `Dockerfile`, `.dockerignore`, `docker-compose.yml`.
- Tes yang membuktikan: `Minggu12AsetApiTest.java`, `Minggu13LanjutanApiTest.java`, `Minggu14IntegrasiApiTest.java`, serta uji end-to-end Docker Compose dengan profil `jdbc`.

## A-17: Kolom pengembalian dan metode tambahan DAO peminjaman
- Pertanyaan: Di mana menyimpan tanggal kembali, denda, dan kondisi saat kembali agar laporan serta riwayat tetap ada setelah aplikasi restart?
- Keputusan: Tabel `peminjaman` ditambah kolom `tanggal_kembali`, `denda BIGINT NOT NULL DEFAULT 0`, dan `kondisi_kembali`, disertai `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` agar database lama tetap kompatibel. `Peminjaman` mendapat field dan method `catatPengembalian`, sedangkan `JdbcPeminjamanDAO` mendapat `semua()`, `cariPeminjamById()`, dan `catatPengembalian()` tanpa mengubah interface `PeminjamanDAO` yang disediakan.
- Alasan: Data pengembalian dan denda harus bertahan di PostgreSQL untuk laporan per periode dan ditampilkan kembali lewat endpoint peminjaman. Menambah method konkret di DAO daripada mengubah interface yang sudah disediakan menjaga kompatibilitas kode dan tes Minggu 11.
- Dampak ke kode: `sql/schema.sql`, `Peminjaman`, `JdbcPeminjamanDAO`, `JdbcPeminjamanRepository`.
- Tes yang membuktikan: `Minggu11DaoTest.java`, `Minggu14IntegrasiApiTest.java` (`alurLengkapSampaiPengembalianDanDenda`), dan uji restart container `api` pada Docker Compose.

## A-18: Kontrak endpoint, laporan, dan pemetaan error API
- Pertanyaan: Bagaimana kontrak HTTP peminjaman, aset, laporan, dan status kode untuk setiap pelanggaran aturan?
- Keputusan: Pengajuan memakai `POST /api/peminjaman` (alias `/ajukan`) dan mengembalikan `201`; daftar dan detail memakai `GET /api/peminjaman` serta `GET /api/peminjaman/{id}`; aksi `setujui`, `tolak`, `batalkan`, `pinjam`, dan `kembalikan` menerima `POST` maupun `PUT` pada `/api/peminjaman/{id}/{aksi}`. Untuk melengkapi FR-1 ditambahkan `PUT`/`PATCH /api/aset/{kode}` (minimal satu field nama/status/kondisi) dan `GET /api/aset/cari?kata=&jenis=`. Laporan per periode tersedia di `GET /api/laporan/peminjaman?dari=&sampai=` dengan rentang inklusif berdasarkan waktu `mulai` dan respons `total`, `perStatus`, `perJenis`, `totalDenda`. Pelanggaran bentrok, kuota, status tidak sah, dan duplikat kunci menjadi `409`; data tidak ditemukan (termasuk `NoSuchElementException` untuk peminjaman/peminjam) menjadi `404`; pelanggaran aturan domain/input menjadi `400`; kegagalan database selain duplikat menjadi `503`. Semua error memakai `KesalahanApi`. Agar tidak menambah banyak berkas, request/response peminjaman menjadi record bersarang di `PeminjamanService`, perubahan aset menjadi `AsetService.Perubahan`, dan endpoint laporan periode digabung ke `LaporanController` yang memanggil `PeminjamanService.laporanPeriode`.
- Alasan: Kontrak dibuat longgar terhadap variasi path dan metode agar mudah dipakai klien, tetapi kode status tetap konsisten dan dapat diuji. Duplikat `SQLState 23505` dipetakan ke `409` karena merupakan konflik data, bukan gangguan layanan. Menggabungkan DTO dan endpoint laporan ke kelas yang sudah ada menjaga struktur tetap ramping tanpa melanggar pemisahan controller -> service -> repository/DAO.
- Dampak ke kode: `PeminjamanController`, `PeminjamanService` (`AjukanRequest`, `KembalikanRequest`, `Response`, `LaporanPeriode`), `AsetController`, `AsetService` (`Perubahan`), `LaporanController`, `GlobalExceptionHandler`.
- Tes yang membuktikan: `Minggu14IntegrasiApiTest.java` (`alurLengkapSampaiPengembalianDanDenda`, `jadwalBentrokDitolakDenganKesalahanApi`, `kuotaLaptopDibatasiSaatPengajuan`, `ubahAsetDanCariNamaBerjalan`, `laporanPeminjamanPerPeriodeMenghitungData`) serta `Minggu12AsetApiTest.java`.

## A-19: Batas durasi hanya untuk ruang dan dihitung inklusif
- Pertanyaan: Kapan pengajuan ruang ditolak karena melebihi `Varian.aktif().batasDurasiJam`?
- Keputusan: Pemeriksaan hanya dilakukan untuk aset berjenis `RUANG`. Durasi dihitung dari selisih `mulai` ke `selesai`; pengajuan ditolak dengan `IllegalArgumentException` (`400`) bila durasinya lebih besar dari batas, sedangkan durasi yang tepat sama dengan batas masih diterima. Laptop dan alat lab tidak dibatasi aturan ini.
- Alasan: Aturan bisnis dan panduan minggu 14 menyebut batas durasi khusus ruang. Memakai perbandingan lebih besar dari batas membuat kasus tepat di batas tetap sah dan mudah dijelaskan.
- Dampak ke kode: `PeminjamanService.ajukan`.
- Tes yang membuktikan: `Minggu14IntegrasiApiTest.java`, method `durasiRuangMelebihiBatasVarianDitolak`.

## A-20: Pengembalian aset, kondisi, denda, dan pilihan strategi denda
- Pertanyaan: Apa yang terjadi saat aset dikembalikan, termasuk bila terlambat atau kondisinya rusak, dan bagaimana rumus denda dapat diganti?
- Keputusan: Jika `tanggalKembali` tidak dikirim, dipakai waktu saat ini. Hari terlambat dihitung dengan pembulatan ke atas sesuai A-11 oleh `PeminjamanService.hitungHariTerlambat`, lalu denda dihitung lewat `LayananDenda`. Strategi `AturanDenda` dipilih dari properti `asetpinjam.denda.aturan` (bawaan `flat` memakai `DendaFlat`; `progresif` memakai `DendaProgresif`) langsung di konstruktor `PeminjamanService` tanpa kelas konfigurasi terpisah. Kondisi kembali diperbarui ke data aset; jika `RUSAK_BERAT` status aset menjadi `RUSAK`, selain itu kembali menjadi `TERSEDIA`. Pengembalian hanya sah dari status `DIPINJAM` atau `TERLAMBAT` dan berakhir di `DIKEMBALIKAN`.
- Alasan: Aturan pasti nomor 2 dan 6 serta keputusan A-11, A-13, dan A-14 menentukan bahwa aset rusak berat tidak boleh tersedia dan denda hanya dihitung dari keterlambatan. Menyimpan kondisi kembali memberi jejak untuk penagihan dan perawatan. Memilih strategi lewat properti mempertahankan pola Strategy (A-07) dengan perubahan paling kecil.
- Dampak ke kode: `PeminjamanService` (konstruktor, `kembalikan`, `hitungHariTerlambat`), `Peminjaman.catatPengembalian`, `JdbcPeminjamanDAO.catatPengembalian`, `LayananDenda`.
- Tes yang membuktikan: `Minggu14IntegrasiApiTest.java` (`alurLengkapSampaiPengembalianDanDenda`), `mahasiswa/PembulatanDendaTest.java`, `mahasiswa/BiayaKondisiMemburukTest.java`, `Minggu10PatternTest.java`.