package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) throw new IllegalArgumentException("jenis tidak boleh null");
        if (atribut == null) throw new IllegalArgumentException("atribut tidak boleh null");
        switch (jenis) {
            case RUANG: {
                if (atribut.length != 1) throw new IllegalArgumentException("RUANG butuh 1 atribut: kapasitas");
                int kapasitas;
                try { kapasitas = Integer.parseInt(atribut[0]); }
                catch (NumberFormatException e) { throw new IllegalArgumentException("kapasitas bukan angka: " + atribut[0], e); }
                return new Ruang(kode, nama, kapasitas);
            }
            case LAPTOP: {
                if (atribut.length != 2) throw new IllegalArgumentException("LAPTOP butuh 2 atribut: spesifikasi, nomorInventaris");
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            }
            case ALAT_LAB: {
                if (atribut.length != 2) throw new IllegalArgumentException("ALAT_LAB butuh 2 atribut: laboratorium, tingkatRisiko");
                TingkatRisiko risiko;
                try { risiko = TingkatRisiko.valueOf(atribut[1]); }
                catch (IllegalArgumentException | NullPointerException e) { throw new IllegalArgumentException("tingkat risiko tidak dikenal: " + atribut[1], e); }
                return new AlatLab(kode, nama, atribut[0], risiko);
            }
            default:
                throw new IllegalArgumentException("jenis tidak dikenal: " + jenis);
        }
    }
}
