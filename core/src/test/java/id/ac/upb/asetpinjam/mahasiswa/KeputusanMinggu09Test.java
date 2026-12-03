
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
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week9")
class KeputusanMinggu09Test {

    @Test
    void diajukanTidakDihitungKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam nolan = TestSupport.peminjam("P-NOLAN");

        for (int i = 1; i <= kuota + 1; i++) {
            jadwal.tambah(pinjam(
                    "d" + i, nolan,
                    TestSupport.laptop("L-D" + i), 8, 9
            ));
        }

        assertThatCode(() -> jadwal.ajukan(
                pinjam("baru", nolan,
                        TestSupport.laptop("L-BARU"), 10, 11)
        )).doesNotThrowAnyException();

        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 2);
    }

    @Test
    void ditolakMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal =
                new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        Peminjaman ditolak = pinjam(
                "1", TestSupport.peminjam("P1"),
                TestSupport.ruang("R-1"), 9, 11
        );

        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = pinjam(
                "2", TestSupport.peminjam("P2"),
                TestSupport.ruang("R-1"), 10, 12
        );

        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-1");

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void dibatalkanMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal =
                new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        Peminjaman dibatalkan = pinjam(
                "1", TestSupport.peminjam("P1"),
                TestSupport.ruang("R-1"), 9, 11
        );

        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        Peminjaman baru = pinjam(
                "2", TestSupport.peminjam("P2"),
                TestSupport.ruang("R-1"), 10, 12
        );

        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-1");

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }
}
