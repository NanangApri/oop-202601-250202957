package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Implementasi JDBC dari AsetRepository yang membungkus JdbcAsetDAO modul core.
 * Hanya aktif pada profil jdbc agar tes API minggu 12-13 tetap memakai penyimpanan memori.
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository {

    private final JdbcAsetDAO asetDao;

    public JdbcAsetRepository() {
        this(new JdbcAsetDAO(Koneksi::baru));
    }

    public JdbcAsetRepository(JdbcAsetDAO asetDao) {
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Aset aset) {
        asetDao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return asetDao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return asetDao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return asetDao.hapus(kode);
    }

    @Override
    public void perbarui(Aset aset) {
        asetDao.perbarui(aset);
    }
}
