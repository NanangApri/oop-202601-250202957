package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint siklus hidup peminjaman; seluruh logika bisnis berada di PeminjamanService. */
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping({"", "/ajukan"})
    public ResponseEntity<PeminjamanService.Response> ajukan(
            @Valid @RequestBody PeminjamanService.AjukanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    @GetMapping
    public List<PeminjamanService.Response> semua(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String asetKode,
            @RequestParam(required = false) String peminjamId) {
        return service.semua(status, asetKode, peminjamId);
    }

    @GetMapping("/{id}")
    public PeminjamanService.Response cari(@PathVariable String id) {
        return service.cari(id);
    }

    @RequestMapping(value = "/{id}/setujui", method = { RequestMethod.POST, RequestMethod.PUT })
    public PeminjamanService.Response setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @RequestMapping(value = "/{id}/tolak", method = { RequestMethod.POST, RequestMethod.PUT })
    public PeminjamanService.Response tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    @RequestMapping(value = "/{id}/batalkan", method = { RequestMethod.POST, RequestMethod.PUT })
    public PeminjamanService.Response batalkan(@PathVariable String id) {
        return service.batalkan(id);
    }

    @RequestMapping(value = "/{id}/pinjam", method = { RequestMethod.POST, RequestMethod.PUT })
    public PeminjamanService.Response pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @RequestMapping(value = "/{id}/kembalikan", method = { RequestMethod.POST, RequestMethod.PUT })
    public PeminjamanService.Response kembalikan(
            @PathVariable String id,
            @RequestBody(required = false) PeminjamanService.KembalikanRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }
}
