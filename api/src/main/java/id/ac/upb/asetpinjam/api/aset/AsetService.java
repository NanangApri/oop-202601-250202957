package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.api.web.Halaman;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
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
