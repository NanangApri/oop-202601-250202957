package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * Penyimpanan peminjaman di memori untuk profil default (tes API tanpa database).
 * Peminjam P-01 disediakan agar alurnya sejalan dengan sql/seed.sql.
 */
@Repository
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();
    private final Map<String, Peminjam> peminjam = new ConcurrentHashMap<>();

    public InMemoryPeminjamanRepository() {
        peminjam.put("P-01", new Peminjam("P-01", "Peminjam Contoh"));
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        return data.values().stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId))
                .toList();
    }

    @Override
    public void perbaruiStatus(String id, StatusPeminjaman status) {
        Peminjaman p = data.get(id);
        if (p == null) {
            throw new NoSuchElementException("Peminjaman dengan id " + id + " tidak ditemukan");
        }
        p.setStatusDariPenyimpanan(status);
    }

    @Override
    public void perbaruiPengembalian(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjam> cariPeminjam(String id) {
        return Optional.ofNullable(peminjam.get(id));
    }
}
