# Laporan Singkat Minggu 14: Integrasi Individu

## 1. Tujuan dan ruang lingkup

Minggu ini saya menyelesaikan integrasi akhir Aset-Pinjam: menyambungkan API Spring Boot ke PostgreSQL melalui `JdbcAsetRepository` dan `JdbcPeminjamanRepository`, melengkapi endpoint peminjaman dari pengajuan sampai pengembalian, menambahkan laporan peminjaman per periode, serta menyiapkan `Dockerfile` dan `docker-compose.yml` agar seluruh sistem dapat dijalankan dari nol dengan `docker compose up`. Saya juga memperbarui dokumen asumsi dan UML serta menambahkan tes integrasi minggu 14.

## 2. Desain

Lapisan aplikasi mengikuti alur controller -> service -> repository/DAO. `AsetController` dan `PeminjamanController` hanya menerima request, memanggil `@Valid`, lalu meneruskan ke service dan mengembalikan DTO response. Seluruh aturan bisnis peminjaman (aset dapat dipinjam, bentrok jadwal, kuota laptop saat pengajuan dan persetujuan, batas durasi ruang, perpindahan status, serta denda) berada di `PeminjamanService`. SQL hanya ada di DAO modul core (`JdbcAsetDAO` dan `JdbcPeminjamanDAO`), yang dibungkus oleh repository di modul api.

`JdbcAsetRepository` dan `JdbcPeminjamanRepository` diberi `@Profile("jdbc")` dan `@Primary`. Profil bawaan tetap memakai `InMemoryAsetRepository` dan `InMemoryPeminjamanRepository` agar tes API minggu 12-13 tetap hijau, sedangkan Docker menjalankan API dengan `SPRING_PROFILES_ACTIVE=jdbc`. Model `Peminjaman` ditambah field pengembalian (`tanggalKembali`, `denda`, `kondisiKembali`) dan method `catatPengembalian`. Skema `peminjaman` ditambah kolom `tanggal_kembali`, `denda`, dan `kondisi_kembali` dengan `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` agar kompatibel dengan database lama.

Struktur kode dibuat ringkas dengan menempatkan request dan response peminjaman sebagai record bersarang `PeminjamanService.AjukanRequest`, `KembalikanRequest`, `Response`, dan `LaporanPeriode`. Perubahan aset memakai record bersarang `AsetService.Perubahan`. Endpoint `GET /api/laporan/peminjaman?dari=&sampai=` berada di `LaporanController` dan memanggil `PeminjamanService.laporanPeriode`, sementara `GET /api/laporan/aset-per-jenis` tetap tersedia. Peminjaman atau peminjam yang tidak ditemukan memakai `NoSuchElementException` yang dipetakan `GlobalExceptionHandler` menjadi `404`.

Denda memakai pola Strategy melalui `AturanDenda` dan `LayananDenda`. `PeminjamanService` memilih `DendaFlat` (bawaan) atau `DendaProgresif` dari properti `asetpinjam.denda.aturan` lewat `@Value` tanpa kelas konfigurasi terpisah. Untuk menjalankan sistem dari nol ditambahkan `Dockerfile` multi-stage, `.dockerignore`, dan layanan `api` pada `docker-compose.yml`. Diagram kelas dan sequence terbaru ada di `docs/uml/class.mmd` dan `docs/uml/sequence.mmd`.

## 3. Hasil

Tes terbuka minggu 1-14 berhasil dijalankan dengan `.\scripts\uji.ps1 -Minggu 14`:

```text
Menjalankan tes minggu 1 sampai 14  (groups: week1 | ... | week14)
Aset-Pinjam Core (minggu 1-11) ... Tests run: 96, Failures: 0, Errors: 0, Skipped: 0
Aset-Pinjam API (minggu 12-15) ... Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Tes API mencakup 6 tes `Minggu12AsetApiTest`, 7 tes `Minggu13LanjutanApiTest`, dan 6 tes `Minggu14IntegrasiApiTest` (alur lengkap dan denda, bentrok, durasi ruang, kuota laptop, ubah/cari aset, laporan periode).

Uji end-to-end dari nol dengan Docker Compose setelah perapian juga berhasil. Pengujian manual yang dilakukan meliputi:

- `docker compose down -v` lalu `docker compose up --build -d`; `GET /v3/api-docs` mengembalikan `200` dan API aktif dengan profil `jdbc`.
- Alur peminjaman lengkap dengan aset `UJI-R1B` dan peminjaman `PJ-UJI-1B`: `POST /api/aset` (`201`), ajukan (`201`, `DIAJUKAN`), setujui (`200`, `DISETUJUI`), pinjam (`200`, `DIPINJAM`, aset ikut `DIPINJAM`), lalu kembalikan (`200`, `DIKEMBALIKAN`, `hariTerlambat=1`, `denda=10000`); aset kembali `TERSEDIA` dengan kondisi `BAIK`.
- Pengajuan jadwal bentrok pada aset yang sama menghasilkan HTTP `409`.
- Pengajuan ruang dengan durasi melebihi batas (`08:00` sampai `17:00`) menghasilkan HTTP `400`.
- `GET /api/laporan/peminjaman?dari=2026-03-09T00:00:00&sampai=2026-03-11T00:00:00` menghasilkan `total=1`, `perStatus.DIKEMBALIKAN=1`, `perJenis.RUANG=1`, dan `totalDenda=10000`.
- Setelah `docker compose restart api`, `GET /api/aset/UJI-R1B` dan `GET /api/peminjaman/PJ-UJI-1B` tetap mengembalikan `200`, sehingga data terbukti tersimpan di PostgreSQL.

Tautan commit: 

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
