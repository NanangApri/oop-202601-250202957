-- Skema dasar Aset-Pinjam. Mahasiswa boleh menambah kolom/tabel (catat di docs/asumsi.md).
CREATE TABLE IF NOT EXISTS aset (
    kode              VARCHAR(30) PRIMARY KEY,
    nama              VARCHAR(100) NOT NULL,
    jenis             VARCHAR(20)  NOT NULL CHECK (jenis IN ('RUANG', 'LAPTOP', 'ALAT_LAB')),
    status            VARCHAR(20)  NOT NULL DEFAULT 'TERSEDIA',
    kondisi           VARCHAR(20)  NOT NULL DEFAULT 'BAIK',
    kapasitas         INTEGER,
    spesifikasi       VARCHAR(200),
    nomor_inventaris  VARCHAR(50),
    laboratorium      VARCHAR(100),
    tingkat_risiko    VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS peminjam (
    id    VARCHAR(30) PRIMARY KEY,
    nama  VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS peminjaman (
    id               VARCHAR(40) PRIMARY KEY,
    peminjam_id      VARCHAR(30) NOT NULL REFERENCES peminjam (id),
    aset_kode        VARCHAR(30) NOT NULL REFERENCES aset (kode),
    mulai            TIMESTAMP   NOT NULL,
    selesai          TIMESTAMP   NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'DIAJUKAN',
    tanggal_kembali  TIMESTAMP,
    denda            BIGINT      NOT NULL DEFAULT 0,
    kondisi_kembali  VARCHAR(20),
    CHECK (selesai > mulai)
);

-- Menjaga database yang dibuat sebelum minggu 14 tetap memiliki kolom pengembalian.
ALTER TABLE peminjaman ADD COLUMN IF NOT EXISTS tanggal_kembali TIMESTAMP;
ALTER TABLE peminjaman ADD COLUMN IF NOT EXISTS denda BIGINT NOT NULL DEFAULT 0;
ALTER TABLE peminjaman ADD COLUMN IF NOT EXISTS kondisi_kembali VARCHAR(20);
