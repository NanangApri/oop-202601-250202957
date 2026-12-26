package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class PeminjamAsetSamaSehariTest {

    @Test
    void bolehMeminjamAsetSamaDuaKaliSehariJikaTidakTumpangTindih() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam peminjam = TestSupport.peminjam("P-01");
        Ruang ruang = TestSupport.ruang("R-01");

        Peminjaman pagi = pinjam("1", peminjam, ruang, 8, 9);
        Peminjaman siang = pinjam("2", peminjam, ruang, 13, 14);

        assertThatCode(() -> jadwal.ajukan(pagi)).doesNotThrowAnyException();
        assertThat(jadwal.bentrok(siang)).isFalse();
        assertThatCode(() -> jadwal.ajukan(siang)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai())
                .extracting(Peminjaman::getId)
                .containsExactly("1", "2");
    }

    @Test
    void tetapBentrokJikaSlotSehariTumpangTindih() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam peminjam = TestSupport.peminjam("P-02");
        Ruang ruang = TestSupport.ruang("R-02");

        Peminjaman pagi = pinjam("1", peminjam, ruang, 8, 10);
        Peminjaman siang = pinjam("2", peminjam, ruang, 9, 11);
        jadwal.ajukan(pagi);

        assertThat(jadwal.bentrok(siang)).isTrue();
        assertThatThrownBy(() -> jadwal.ajukan(siang))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-02");
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }
}
