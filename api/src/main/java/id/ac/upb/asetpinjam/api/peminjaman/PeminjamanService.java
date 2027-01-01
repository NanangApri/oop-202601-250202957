package id.ac.upb.asetpinjam.api.peminjaman;

import com.fasterxml.jackson.annotation.JsonAlias;
import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Orkestrasi seluruh aturan peminjaman: bentrok jadwal, kuota laptop,
 * batas durasi ruang, perpindahan status, perhitungan denda, dan laporan periode.
 */
@Service
public class PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final AsetRepository asetRepository;
    private final LayananDenda layananDenda;

    public PeminjamanService(
            PeminjamanRepository peminjamanRepository,
            AsetRepository asetRepository,
            @Value("${asetpinjam.denda.aturan:flat}") String aturanDenda) {
        this.peminjamanRepository = peminjamanRepository;
        this.asetRepository = asetRepository;
        AturanDenda aturan = "progresif".equalsIgnoreCase(aturanDenda)
                ? new DendaProgresif()
                : new DendaFlat();
        this.layananDenda = new LayananDenda(aturan);
    }

    public Response ajukan(AjukanRequest permintaan) {
        Peminjam peminjam = peminjamanRepository.cariPeminjam(permintaan.peminjamId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Peminjam dengan id " + permintaan.peminjamId() + " tidak ditemukan"));
        Aset aset = asetRepository.cariByKode(permintaan.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.asetKode()));

        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException(
                    "Aset " + aset.getKode() + " tidak dapat dipinjam karena status/kondisinya tidak memenuhi syarat");
        }

        if (aset.getJenis() == JenisAset.RUANG) {
            Duration durasi = Duration.between(permintaan.mulai(), permintaan.selesai());
            Duration batas = Duration.ofHours(Varian.aktif().batasDurasiJam);
            if (durasi.compareTo(batas) > 0) {
                throw new IllegalArgumentException(
                        "Durasi peminjaman ruang melebihi batas " + Varian.aktif().batasDurasiJam + " jam");
            }
        }

        String id = permintaan.id();
        if (id == null || id.isBlank()) {
            id = "PJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } else if (peminjamanRepository.cariById(id).isPresent()) {
            throw new IllegalArgumentException("Peminjaman dengan id " + id + " sudah ada");
        }

        Peminjaman baru = new Peminjaman(
                id, peminjam, aset, permintaan.mulai(), permintaan.selesai());

        JadwalPeminjaman jadwal = jadwalSaatIni();
        jadwal.ajukan(baru);

        peminjamanRepository.simpan(baru);
        return Response.dari(baru);
    }

    public Response setujui(String id) {
        Peminjaman peminjaman = cariAtauLempar(id);
        periksaKuotaSaatPersetujuan(peminjaman);
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanRepository.perbaruiStatus(id, StatusPeminjaman.DISETUJUI);
        return Response.dari(peminjaman);
    }

    public Response tolak(String id) {
        Peminjaman peminjaman = cariAtauLempar(id);
        peminjaman.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(id, StatusPeminjaman.DITOLAK);
        return Response.dari(peminjaman);
    }

    public Response batalkan(String id) {
        Peminjaman peminjaman = cariAtauLempar(id);
        peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
        peminjamanRepository.perbaruiStatus(id, StatusPeminjaman.DIBATALKAN);
        return Response.dari(peminjaman);
    }

    public Response pinjam(String id) {
        Peminjaman peminjaman = cariAtauLempar(id);
        if (peminjaman.getStatus() != StatusPeminjaman.DISETUJUI) {
            // Memanggil ubahStatus agar pesan StatusTidakSahException tetap informatif.
            peminjaman.ubahStatus(StatusPeminjaman.DIPINJAM);
        }

        Aset aset = asetRepository.cariByKode(peminjaman.getAset().getKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(peminjaman.getAset().getKode()));
        if (!aset.bisaDipinjam()) {
            peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
            peminjamanRepository.perbaruiStatus(id, StatusPeminjaman.DIBATALKAN);
            throw new IllegalArgumentException(
                    "Aset " + aset.getKode() + " rusak/tidak tersedia sebelum serah terima; peminjaman dibatalkan");
        }

        peminjaman.ubahStatus(StatusPeminjaman.DIPINJAM);
        aset.setStatus(StatusAset.DIPINJAM);
        asetRepository.perbarui(aset);
        peminjamanRepository.perbaruiStatus(id, StatusPeminjaman.DIPINJAM);
        return Response.dari(peminjaman);
    }

    public Response kembalikan(String id, KembalikanRequest permintaan) {
        Peminjaman peminjaman = cariAtauLempar(id);
        if (peminjaman.getStatus() != StatusPeminjaman.DIPINJAM
                && peminjaman.getStatus() != StatusPeminjaman.TERLAMBAT) {
            peminjaman.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        }

        LocalDateTime tanggalKembali = permintaan != null && permintaan.tanggalKembali() != null
                ? permintaan.tanggalKembali()
                : LocalDateTime.now();
        int hariTerlambat = hitungHariTerlambat(peminjaman.getSelesai(), tanggalKembali);

        if (peminjaman.getStatus() == StatusPeminjaman.DIPINJAM && hariTerlambat > 0) {
            peminjaman.ubahStatus(StatusPeminjaman.TERLAMBAT);
        }
        peminjaman.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);

        Aset aset = asetRepository.cariByKode(peminjaman.getAset().getKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(peminjaman.getAset().getKode()));
        long denda = layananDenda.hitung(aset, hariTerlambat);
        Kondisi kondisi = permintaan != null && permintaan.kondisi() != null
                ? permintaan.kondisi()
                : aset.getKondisi();

        peminjaman.catatPengembalian(tanggalKembali, denda, kondisi);
        aset.setKondisi(kondisi);
        if (kondisi == Kondisi.RUSAK_BERAT) {
            aset.setStatus(StatusAset.RUSAK);
        } else {
            aset.setStatus(StatusAset.TERSEDIA);
        }
        asetRepository.perbarui(aset);
        peminjamanRepository.perbaruiPengembalian(peminjaman);
        return Response.dari(peminjaman);
    }

    public Response cari(String id) {
        return Response.dari(cariAtauLempar(id));
    }

    public List<Response> semua(String status, String asetKode, String peminjamId) {
        return peminjamanRepository.semua().stream()
                .filter(p -> status == null || status.isBlank()
                        || p.getStatus().name().equalsIgnoreCase(status))
                .filter(p -> asetKode == null || asetKode.isBlank()
                        || p.getAset().getKode().equalsIgnoreCase(asetKode))
                .filter(p -> peminjamId == null || peminjamId.isBlank()
                        || p.getPeminjam().id().equalsIgnoreCase(peminjamId))
                .map(Response::dari)
                .toList();
    }

    public LaporanPeriode laporanPeriode(LocalDateTime dari, LocalDateTime sampai) {
        List<Peminjaman> data = peminjamanRepository.semua().stream()
                .filter(p -> dari == null || !p.getMulai().isBefore(dari))
                .filter(p -> sampai == null || !p.getMulai().isAfter(sampai))
                .toList();

        Map<String, Long> perStatus = data.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.counting()));
        Map<String, Long> perJenis = data.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getJenis().name(),
                        Collectors.counting()));
        long totalDenda = data.stream().mapToLong(Peminjaman::getDenda).sum();

        return new LaporanPeriode(dari, sampai, data.size(), perStatus, perJenis, totalDenda);
    }

    private Peminjaman cariAtauLempar(String id) {
        return peminjamanRepository.cariById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Peminjaman dengan id " + id + " tidak ditemukan"));
    }

    private JadwalPeminjaman jadwalSaatIni() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        for (Peminjaman p : peminjamanRepository.semua()) {
            jadwal.tambah(p);
        }
        return jadwal;
    }

    private void periksaKuotaSaatPersetujuan(Peminjaman calon) {
        if (calon.getAset().getJenis() != JenisAset.LAPTOP) {
            return;
        }
        long laptopAktif = peminjamanRepository.semua().stream()
                .filter(p -> !p.getId().equals(calon.getId()))
                .filter(p -> p.getPeminjam().id().equals(calon.getPeminjam().id()))
                .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
        if (laptopAktif >= Varian.aktif().kuotaLaptop) {
            throw new KuotaHabisException(calon.getPeminjam().id(), Varian.aktif().kuotaLaptop);
        }
    }

    /** Selisih hari keterlambatan dibulatkan ke atas sesuai keputusan A-11. */
    static int hitungHariTerlambat(LocalDateTime batasSelesai, LocalDateTime dikembalikan) {
        if (dikembalikan == null || !dikembalikan.isAfter(batasSelesai)) {
            return 0;
        }
        Duration selisih = Duration.between(batasSelesai, dikembalikan);
        long detik = selisih.getSeconds();
        long hari = detik / 86_400;
        if (detik % 86_400 != 0 || selisih.getNano() != 0) {
            hari++;
        }
        return Math.toIntExact(hari);
    }

    /** Badan permintaan pengajuan peminjaman. Id boleh kosong dan akan dibuat otomatis. */
    public record AjukanRequest(
            @JsonAlias({"idPeminjaman", "peminjamanId"}) String id,
            @NotBlank(message = "peminjamId wajib diisi")
            @JsonAlias({"idPeminjam", "peminjam"}) String peminjamId,
            @NotBlank(message = "asetKode wajib diisi")
            @JsonAlias({"kodeAset", "aset"}) String asetKode,
            @NotNull(message = "mulai wajib diisi") LocalDateTime mulai,
            @NotNull(message = "selesai wajib diisi") LocalDateTime selesai) {
    }

    /** Badan permintaan pengembalian. Bila tanggalKembali null dipakai waktu sekarang. */
    public record KembalikanRequest(
            @JsonAlias({"waktuKembali"}) LocalDateTime tanggalKembali,
            @JsonAlias({"kondisiKembali"}) Kondisi kondisi) {
    }

    /** Bentuk JSON respons peminjaman. */
    public record Response(
            String id,
            String peminjamId,
            String peminjamNama,
            String asetKode,
            LocalDateTime mulai,
            LocalDateTime selesai,
            StatusPeminjaman status,
            LocalDateTime tanggalKembali,
            Kondisi kondisiKembali,
            int hariTerlambat,
            long denda) {

        public static Response dari(Peminjaman peminjaman) {
            return new Response(
                    peminjaman.getId(),
                    peminjaman.getPeminjam().id(),
                    peminjaman.getPeminjam().nama(),
                    peminjaman.getAset().getKode(),
                    peminjaman.getMulai(),
                    peminjaman.getSelesai(),
                    peminjaman.getStatus(),
                    peminjaman.getTanggalKembali(),
                    peminjaman.getKondisiKembali(),
                    PeminjamanService.hitungHariTerlambat(
                            peminjaman.getSelesai(), peminjaman.getTanggalKembali()),
                    peminjaman.getDenda());
        }
    }

    /** Ringkasan laporan peminjaman per periode. */
    public record LaporanPeriode(
            LocalDateTime dari,
            LocalDateTime sampai,
            long total,
            Map<String, Long> perStatus,
            Map<String, Long> perJenis,
            long totalDenda) {
    }
}
