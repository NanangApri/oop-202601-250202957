package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;

/** DISEDIAKAN dosen. Kontrak penyimpanan aset untuk lapisan API. Minggu 14: tulis implementasi JDBC. */
public interface AsetRepository {

    void simpan(Aset aset);

    Optional<Aset> cariByKode(String kode);

    List<Aset> semua();

    /** True jika ada yang terhapus. */
    boolean hapus(String kode);

    /** Memperbarui data aset yang sudah ada. Implementasi bawaan memakai hapus lalu simpan. */
    default void perbarui(Aset aset) {
        if (!hapus(aset.getKode())) {
            throw new IllegalArgumentException("Aset dengan kode " + aset.getKode() + " tidak ditemukan");
        }
        simpan(aset);
    }
}
