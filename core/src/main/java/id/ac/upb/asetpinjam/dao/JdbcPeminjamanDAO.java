package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = "SELECT p.id, p.peminjam_id, m.nama AS peminjam_nama, p.aset_kode, "
                + "p.mulai, p.selesai, p.status, p.tanggal_kembali, p.denda, p.kondisi_kembali "
                + "FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id "
                + "WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(petakan(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    /** Mengambil semua peminjaman diurutkan menurut waktu mulai. */
    public List<Peminjaman> semua() {
        String sql = "SELECT p.id, p.peminjam_id, m.nama AS peminjam_nama, p.aset_kode, "
                + "p.mulai, p.selesai, p.status, p.tanggal_kembali, p.denda, p.kondisi_kembali "
                + "FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id "
                + "ORDER BY p.mulai, p.id";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua peminjaman", e);
        }
    }

    public Optional<Peminjam> cariPeminjamById(String id) {
        String sql = "SELECT id, nama FROM peminjam WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Peminjam(rs.getString("id"), rs.getString("nama")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam " + id, e);
        }
    }

    public boolean catatPengembalian(
            String id,
            StatusPeminjaman status,
            LocalDateTime tanggalKembali,
            long denda,
            Kondisi kondisiKembali) {
        String sql = "UPDATE peminjaman SET status = ?, tanggal_kembali = ?, denda = ?, kondisi_kembali = ? "
                + "WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setTimestamp(2, tanggalKembali == null ? null : Timestamp.valueOf(tanggalKembali));
            ps.setLong(3, denda);
            ps.setString(4, kondisiKembali == null ? null : kondisiKembali.name());
            ps.setString(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencatat pengembalian peminjaman " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }

    private Peminjaman petakan(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
        String asetKode = rs.getString("aset_kode");
        Aset aset = asetDao.cariByKode(asetKode)
                .orElseThrow(() -> new DataAksesException(
                        "Aset " + asetKode + " untuk peminjaman " + id + " tidak ditemukan", null));
        Peminjaman peminjaman = new Peminjaman(
                id,
                peminjam,
                aset,
                rs.getTimestamp("mulai").toLocalDateTime(),
                rs.getTimestamp("selesai").toLocalDateTime());
        peminjaman.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
        Timestamp tanggalKembali = rs.getTimestamp("tanggal_kembali");
        String kondisi = rs.getString("kondisi_kembali");
        peminjaman.catatPengembalian(
                tanggalKembali == null ? null : tanggalKembali.toLocalDateTime(),
                rs.getLong("denda"),
                kondisi == null ? null : Kondisi.valueOf(kondisi));
        return peminjaman;
    }
}
