package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.api.web.Halaman;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.katalog.KatalogAset;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * TODO minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }
        Aset aset = AsetFactory.buat(
                permintaan.jenis(),
                permintaan.kode(),
                permintaan.nama(),
                atribut(permintaan));
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    /** TODO minggu 12. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Mengambil daftar aset dalam bentuk halaman generik. */
    public Halaman<AsetResponse> semuaHalaman(int halaman, int ukuran) {
        return Halaman.dari(semua(), halaman, ukuran);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /** Mengubah nama/status/kondisi aset tanpa mengubah kode dan jenisnya. */
    public AsetResponse perbarui(String kode, Perubahan permintaan) {
        if (permintaan == null || (permintaan.nama() == null
                && permintaan.status() == null
                && permintaan.kondisi() == null)) {
            throw new IllegalArgumentException("minimal satu field yang akan diubah harus diisi");
        }
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        if (permintaan.nama() != null) {
            aset.setNama(permintaan.nama());
        }
        if (permintaan.status() != null) {
            aset.setStatus(permintaan.status());
        }
        if (permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        repository.perbarui(aset);
        return AsetResponse.dari(aset);
    }

    /** Mencari aset berdasarkan potongan nama, opsional disaring menurut jenis. */
    public List<AsetResponse> cariBerdasarkanNama(String kata, JenisAset jenis) {
        String kunci = kata == null ? "" : kata;
        KatalogAset katalog = new KatalogAset();
        for (Aset aset : repository.semua()) {
            katalog.tambah(aset);
        }
        List<Aset> hasil = jenis == null ? katalog.cari(kunci) : katalog.cari(kunci, jenis);
        return hasil.stream().map(AsetResponse::dari).toList();
    }

    /** Perubahan sebagian aset pada PUT/PATCH; minimal satu field harus diisi. */
    public record Perubahan(String nama, StatusAset status, Kondisi kondisi) {
    }

    private String[] atribut(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("jenis tidak boleh null");
        }
        return switch (permintaan.jenis()) {
            case RUANG -> {
                if (permintaan.kapasitas() == null) {
                    throw new IllegalArgumentException("kapasitas wajib diisi untuk RUANG");
                }
                yield new String[] { String.valueOf(permintaan.kapasitas()) };
            }
            case LAPTOP -> new String[] { permintaan.spesifikasi(), permintaan.nomorInventaris() };
            case ALAT_LAB -> new String[] { permintaan.laboratorium(), permintaan.tingkatRisiko() };
        };
    }
}
