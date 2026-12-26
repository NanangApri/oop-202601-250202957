package id.ac.upb.asetpinjam.api.web;

import java.util.List;

/**
 * Pembungkus generik untuk daftar yang dibagi per halaman.
 *
 * <p>Tipe isi ditentukan oleh pemakai, misalnya {@code Halaman<AsetResponse>}, sehingga
 * pemanggil tidak perlu melakukan cast dan kompilator memeriksa tipenya.
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public static <T> Halaman<T> dari(List<T> semua, int halaman, int ukuran) {
        int nomor = Math.max(halaman, 1);
        int batas = Math.max(ukuran, 1);
        int mulai = Math.min((nomor - 1) * batas, semua.size());
        int selesai = Math.min(mulai + batas, semua.size());
        return new Halaman<>(List.copyOf(semua.subList(mulai, selesai)), nomor, batas, semua.size());
    }
}
