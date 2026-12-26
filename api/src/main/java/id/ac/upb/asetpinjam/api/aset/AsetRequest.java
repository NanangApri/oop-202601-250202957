package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Validasi di sini hanya untuk field yang wajib untuk semua jenis. Atribut khusus jenis
 * diperiksa oleh AsetFactory dan kelas model masing-masing.
 */
public record AsetRequest(
        @NotNull(message = "jenis wajib diisi") JenisAset jenis,
        @NotBlank(message = "kode tidak boleh kosong") String kode,
        @NotBlank(message = "nama tidak boleh kosong") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}
