package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class PembulatanDendaTest {

    @Test
    void terlambatSatuMenitDihitungSatuHariPenuh() {
        LocalDateTime selesai = LocalDateTime.of(2026, 3, 2, 11, 0);
        LocalDateTime dikembalikan = selesai.plusMinutes(1);
        Ruang ruang = TestSupport.ruang("R-01");

        int hariTerlambat = hariTerlambat(selesai, dikembalikan);

        assertThat(hariTerlambat).isEqualTo(1);
        assertThat(ruang.hitungDenda(hariTerlambat))
                .isEqualTo(1L * Varian.aktif().dendaPerHari);
        assertThat(new LayananDenda(new DendaFlat()).hitung(ruang, hariTerlambat))
                .isEqualTo(ruang.hitungDenda(hariTerlambat));
    }

    @Test
    void terlambatDuaPuluhLimaJamDihitungDuaHariPenuh() {
        LocalDateTime selesai = LocalDateTime.of(2026, 3, 2, 11, 0);
        LocalDateTime dikembalikan = selesai.plusHours(25);
        Laptop laptop = TestSupport.laptop("L-01");

        int hariTerlambat = hariTerlambat(selesai, dikembalikan);

        assertThat(hariTerlambat).isEqualTo(2);
        assertThat(laptop.hitungDenda(hariTerlambat))
                .isEqualTo(2L * 2L * Varian.aktif().dendaPerHari);
        assertThat(new LayananDenda(new DendaFlat()).hitung(laptop, hariTerlambat))
                .isEqualTo(laptop.hitungDenda(hariTerlambat));
        assertThat(new LayananDenda(new DendaProgresif()).hitung(laptop, hariTerlambat))
                .isEqualTo(laptop.hitungDenda(hariTerlambat));
    }

    @Test
    void tepatWaktuDihitungNolHari() {
        LocalDateTime selesai = LocalDateTime.of(2026, 3, 2, 11, 0);
        Ruang ruang = TestSupport.ruang("R-02");

        int hariTerlambat = hariTerlambat(selesai, selesai);

        assertThat(hariTerlambat).isZero();
        assertThat(ruang.hitungDenda(hariTerlambat)).isZero();
    }

    /**
     * Selisih waktu positif dibulatkan ke atas ke satuan hari penuh.
     * Pemanggilan hitungDenda tetap memakai hari bulat hasil pembulatan ini.
     */
    private static int hariTerlambat(LocalDateTime batasSelesai, LocalDateTime dikembalikan) {
        if (!dikembalikan.isAfter(batasSelesai)) {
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
}
