package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = "INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, "
                + "spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiKolomJenis(ps, 6, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
                + "nomor_inventaris, laboratorium, tingkat_risiko FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakan(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
                + "nomor_inventaris, laboratorium, tingkat_risiko FROM aset";
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama = ?, status = ?, kondisi = ?, kapasitas = ?, "
                + "spesifikasi = ?, nomor_inventaris = ?, laboratorium = ?, tingkat_risiko = ? "
                + "WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            isiKolomJenis(ps, 4, aset);
            ps.setString(9, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    private void isiKolomJenis(PreparedStatement ps, int mulai, Aset aset) throws SQLException {
        if (aset instanceof Ruang ruang) {
            ps.setInt(mulai, ruang.getKapasitas());
            ps.setNull(mulai + 1, Types.VARCHAR);
            ps.setNull(mulai + 2, Types.VARCHAR);
            ps.setNull(mulai + 3, Types.VARCHAR);
            ps.setNull(mulai + 4, Types.VARCHAR);
        } else if (aset instanceof Laptop laptop) {
            ps.setNull(mulai, Types.INTEGER);
            ps.setString(mulai + 1, laptop.getSpesifikasi());
            ps.setString(mulai + 2, laptop.getNomorInventaris());
            ps.setNull(mulai + 3, Types.VARCHAR);
            ps.setNull(mulai + 4, Types.VARCHAR);
        } else if (aset instanceof AlatLab alatLab) {
            ps.setNull(mulai, Types.INTEGER);
            ps.setNull(mulai + 1, Types.VARCHAR);
            ps.setNull(mulai + 2, Types.VARCHAR);
            ps.setString(mulai + 3, alatLab.getLaboratorium());
            ps.setString(mulai + 4, alatLab.getTingkatRisiko().name());
        } else {
            throw new IllegalArgumentException("Jenis aset tidak dikenal: " + aset.getClass().getName());
        }
    }

    private Aset petakan(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}
