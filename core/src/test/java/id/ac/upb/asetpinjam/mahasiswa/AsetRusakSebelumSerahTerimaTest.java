package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class AsetRusakSebelumSerahTerimaTest {

    @Test
    void pengajuanDisetujuiDibatalkanJikaAsetRusakSebelumSerahTerima() {
        Ruang ruang = TestSupport.ruang("R-14");
        Peminjaman disetujui = pinjam("1", TestSupport.peminjam("P-14"), ruang, 8, 9);
        disetujui.ubahStatus(StatusPeminjaman.DISETUJUI);

        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(ruang.bisaDipinjam()).isFalse();

        ruang.setStatus(StatusAset.RUSAK);
        assertThat(ruang.bisaDipinjam()).isFalse();

        assertThatCode(() -> disetujui.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .doesNotThrowAnyException();
        assertThat(disetujui.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
        assertThat(disetujui.getStatus()).isNotEqualTo(StatusPeminjaman.DIPINJAM);
    }
}
