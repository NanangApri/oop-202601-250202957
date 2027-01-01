package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.config.Varian;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14IntegrasiApiTest {

    @Autowired
    private MockMvc mvc;

    private void buatRuang(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"%s\",\"nama\":\"Ruang %s\",\"kapasitas\":30}"
                                .formatted(kode, kode)))
                .andExpect(status().isCreated());
    }

    private void buatLaptop(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"LAPTOP\",\"kode\":\"%s\",\"nama\":\"Laptop %s\",\"spesifikasi\":\"i5\",\"nomorInventaris\":\"INV-%s\"}"
                                .formatted(kode, kode, kode)))
                .andExpect(status().isCreated());
    }

    private String ajukan(String id, String asetKode, String mulai, String selesai) throws Exception {
        String json = """
                {"id":"%s","peminjamId":"P-01","asetKode":"%s","mulai":"%s","selesai":"%s"}
                """.formatted(id, asetKode, mulai, selesai);
        return mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void alurLengkapSampaiPengembalianDanDenda() throws Exception {
        buatRuang("R-14");
        ajukan("PJ-14", "R-14", "2026-03-02T09:00:00", "2026-03-02T11:00:00");

        mvc.perform(post("/api/peminjaman/PJ-14/setujui")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));
        mvc.perform(post("/api/peminjaman/PJ-14/pinjam")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));
        mvc.perform(get("/api/aset/R-14")).andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(post("/api/peminjaman/PJ-14/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tanggalKembali\":\"2026-03-03T10:00:00\",\"kondisi\":\"BAIK\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.hariTerlambat").value(1))
                .andExpect(jsonPath("$.denda").value(Varian.aktif().dendaPerHari));

        mvc.perform(get("/api/aset/R-14"))
                .andExpect(jsonPath("$.status").value("TERSEDIA"))
                .andExpect(jsonPath("$.kondisi").value("BAIK"));
    }

    @Test
    void jadwalBentrokDitolakDenganKesalahanApi() throws Exception {
        buatRuang("R-15");
        ajukan("PJ-15A", "R-15", "2026-03-02T09:00:00", "2026-03-02T11:00:00");

        String json = """
                {"id":"PJ-15B","peminjamId":"P-01","asetKode":"R-15",
                 "mulai":"2026-03-02T10:00:00","selesai":"2026-03-02T12:00:00"}
                """;
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.pesan").value(containsString("R-15")));
    }

    @Test
    void durasiRuangMelebihiBatasVarianDitolak() throws Exception {
        buatRuang("R-16");
        int jam = Varian.aktif().batasDurasiJam + 1;
        String mulai = "2026-03-02T08:00:00";
        String selesai = java.time.LocalDateTime.of(2026, 3, 2, 8, 0).plusHours(jam).toString();
        String json = """
                {"peminjamId":"P-01","asetKode":"R-16",
                 "mulai":"%s","selesai":"%s"}
                """.formatted(mulai, selesai);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").value(containsString("Durasi")));
    }

    @Test
    void kuotaLaptopDibatasiSaatPengajuan() throws Exception {
        int kuota = Varian.aktif().kuotaLaptop;
        for (int i = 0; i <= kuota; i++) {
            buatLaptop("L-14-" + i);
        }
        for (int i = 0; i < kuota; i++) {
            ajukan("PJ-L-" + i, "L-14-" + i, "2026-03-02T08:00:00", "2026-03-02T10:00:00");
            mvc.perform(post("/api/peminjaman/PJ-L-" + i + "/setujui")).andExpect(status().isOk());
        }
        String json = """
                {"id":"PJ-L-LEBIH","peminjamId":"P-01","asetKode":"L-14-%d",
                 "mulai":"2026-03-02T08:00:00","selesai":"2026-03-02T10:00:00"}
                """.formatted(kuota);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.pesan").value(containsString("Kuota")));
    }

    @Test
    void ubahAsetDanCariNamaBerjalan() throws Exception {
        buatRuang("R-17");
        mvc.perform(patch("/api/aset/R-17").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Aula Baru\",\"kondisi\":\"RUSAK_RINGAN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Aula Baru"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_RINGAN"));
        mvc.perform(get("/api/aset/cari").param("kata", "aula"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void laporanPeminjamanPerPeriodeMenghitungData() throws Exception {
        buatRuang("R-18");
        ajukan("PJ-18", "R-18", "2026-03-02T09:00:00", "2026-03-02T11:00:00");
        mvc.perform(get("/api/laporan/peminjaman")
                        .param("dari", "2026-03-01T00:00:00")
                        .param("sampai", "2026-03-03T00:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.perStatus.DIAJUKAN").value(1));
    }
}
