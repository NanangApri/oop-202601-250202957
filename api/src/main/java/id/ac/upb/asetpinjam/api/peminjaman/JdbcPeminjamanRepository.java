package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/** Implementasi JDBC dari PeminjamanRepository yang membungkus DAO modul core. */
@Repository
@Profile("jdbc")
@Primary
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private final JdbcPeminjamanDAO peminjamanDao;

    public JdbcPeminjamanRepository() {
        this.peminjamanDao = new JdbcPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru));
    }

    public JdbcPeminjamanRepository(JdbcPeminjamanDAO peminjamanDao) {
        this.peminjamanDao = peminjamanDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        peminjamanDao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return peminjamanDao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        return peminjamanDao.semua();
    }

    @Override
    public void perbaruiStatus(String id, StatusPeminjaman status) {
        if (!peminjamanDao.perbaruiStatus(id, status)) {
            throw new NoSuchElementException("Peminjaman dengan id " + id + " tidak ditemukan");
        }
    }

    @Override
    public void perbaruiPengembalian(Peminjaman peminjaman) {
        boolean berhasil = peminjamanDao.catatPengembalian(
                peminjaman.getId(),
                peminjaman.getStatus(),
                peminjaman.getTanggalKembali(),
                peminjaman.getDenda(),
                peminjaman.getKondisiKembali());
        if (!berhasil) {
            throw new NoSuchElementException("Peminjaman dengan id " + peminjaman.getId() + " tidak ditemukan");
        }
    }

    @Override
    public Optional<Peminjam> cariPeminjam(String id) {
        return peminjamanDao.cariPeminjamById(id);
    }
}
