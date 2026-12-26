package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class BiayaKondisiMemburukTest {

    @Test
    void kondisiMemburukTanpaSaksiDicatatDanPeminjamTerakhirTeridentifikasi() {
        Ruang ruang = TestSupport.ruang("R-13");
        Peminjaman terakhir = pinjam("1", TestSupport.peminjam("P-13"), ruang, 8, 9);
        terakhir.ubahStatus(StatusPeminjaman.DISETUJUI);
        terakhir.ubahStatus(StatusPeminjaman.DIPINJAM);

        assertThat(ruang.getKondisi()).isEqualTo(Kondisi.BAIK);

        ruang.setKondisi(Kondisi.RUSAK_RINGAN);

        assertThat(ruang.getKondisi()).isEqualTo(Kondisi.RUSAK_RINGAN);
        assertThat(ruang.getKondisi().ordinal()).isGreaterThan(Kondisi.BAIK.ordinal());
        assertThat(terakhir.getPeminjam().id()).isEqualTo("P-13");

        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(ruang.bisaDipinjam()).isFalse();
    }
}
