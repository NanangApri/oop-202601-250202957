package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class PembatalanMendadakTest {

    @Test
    void diajukanTidakBolehLangsungDibatalkan() {
        Peminjaman diajukan = pinjam(
                "1", TestSupport.peminjam("P-15"), TestSupport.ruang("R-15"), 8, 9
        );

        assertThatThrownBy(() -> diajukan.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(diajukan.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void pembatalanMendadakDariDisetujuiTetapSahTanpaDenda() {
        Ruang ruang = TestSupport.ruang("R-16");
        Peminjaman disetujui = pinjam("1", TestSupport.peminjam("P-16"), ruang, 8, 9);
        disetujui.ubahStatus(StatusPeminjaman.DISETUJUI);

        assertThatCode(() -> disetujui.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .doesNotThrowAnyException();
        assertThat(disetujui.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
        assertThat(ruang.hitungDenda(0)).isZero();
    }
}
