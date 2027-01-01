package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanService;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Laporan aset dan peminjaman memakai stream. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;
    private final PeminjamanService peminjamanService;

    public LaporanController(AsetRepository repository, PeminjamanService peminjamanService) {
        this.repository = repository;
        this.peminjamanService = peminjamanService;
    }

    /** Jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}. */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(
                        aset -> aset.getJenis().name(),
                        Collectors.counting()));
    }

    /** Ringkasan peminjaman pada rentang waktu mulai (inklusif). */
    @GetMapping("/peminjaman")
    public PeminjamanService.LaporanPeriode peminjamanPeriode(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dari,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sampai) {
        return peminjamanService.laporanPeriode(dari, sampai);
    }
}
