package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class KeputusanMinggu10Test {

    @Test
    void factoryMembuatRuangSesuaiAtribut() {
        Aset aset = AsetFactory.buat(JenisAset.RUANG, "R-10", "Ruang Diskusi", "12");
        assertThat(aset).isInstanceOf(Ruang.class);
        assertThat(aset.getJenis()).isEqualTo(JenisAset.RUANG);
        assertThat(((Ruang) aset).getKapasitas()).isEqualTo(12);
    }

    @Test
    void factoryMembuatLaptopSesuaiAtribut() {
        Aset aset = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "Laptop Lab", "Ryzen 7/16GB", "INV-10");
        assertThat(aset).isInstanceOf(Laptop.class);
        assertThat(aset.getJenis()).isEqualTo(JenisAset.LAPTOP);
        assertThat(((Laptop) aset).getSpesifikasi()).isEqualTo("Ryzen 7/16GB");
        assertThat(((Laptop) aset).getNomorInventaris()).isEqualTo("INV-10");
    }

    @Test
    void factoryMembuatAlatLabSesuaiAtribut() {
        Aset aset = AsetFactory.buat(JenisAset.ALAT_LAB, "A-10", "Mikroskop", "Lab Biologi", "SEDANG");
        assertThat(aset).isInstanceOf(AlatLab.class);
        assertThat(aset.getJenis()).isEqualTo(JenisAset.ALAT_LAB);
        assertThat(((AlatLab) aset).getLaboratorium()).isEqualTo("Lab Biologi");
        assertThat(((AlatLab) aset).getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "Tanpa Jenis"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJumlahAtributTidakSesuai() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-11", "Ruang", "10", "11"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-11", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-11", "Alat", "Lab"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasBukanAngka() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-12", "Ruang", "dua puluh"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-13", "Ruang", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-14", "Ruang", "-3"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakTingkatRisikoTidakDikenal() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-12", "Alat", "Lab Kimia", "SANGAT-TINGGI"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        Aset ruang = TestSupport.ruang("R-20");
        LayananDenda layanan = new LayananDenda((aset, hari) -> 42L);
        assertThat(layanan.hitung(ruang, 5)).isEqualTo(42L);

        LayananDenda flat = new LayananDenda(new DendaFlat());
        assertThat(flat.hitung(ruang, 5)).isEqualTo(ruang.hitungDenda(5));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void batasWaktuSelesaiSamaDenganMulaiTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-30"), 9, 11));

        Peminjaman sesudah = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-30"), 11, 13);
        Peminjaman sebelum = pinjam("3", TestSupport.peminjam("P3"), TestSupport.ruang("R-30"), 7, 9);

        assertThat(jadwal.bentrok(sesudah)).isFalse();
        assertThat(jadwal.bentrok(sebelum)).isFalse();
    }

    @Test
    void dendaProgresifTidakLebihMurahDariFlat() {
        Aset laptop = TestSupport.laptop("L-30");
        DendaFlat flat = new DendaFlat();
        DendaProgresif progresif = new DendaProgresif();

        assertThat(progresif.hitung(laptop, 0)).isZero();
        for (int hari = 0; hari <= 30; hari++) {
            long nilaiFlat = flat.hitung(laptop, hari);
            long nilaiProgresif = progresif.hitung(laptop, hari);
            assertThat(nilaiProgresif).isGreaterThanOrEqualTo(nilaiFlat);
        }
        assertThat(progresif.hitung(laptop, 7)).isGreaterThan(progresif.hitung(laptop, 6));
    }

    @Test
    void pengajuanDiajukanTidakMenghitungKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        var peminjam = TestSupport.peminjam("P-10");

        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(pinjam("lama-" + i, peminjam, TestSupport.laptop("L-10-" + i), 8, 9));
        }

        Peminjaman baru = pinjam("baru", peminjam, TestSupport.laptop("L-10-baru"), 10, 11);
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void peminjamanDitolakMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman ditolak = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-40"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-40"), 10, 12);
        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-40");
    }
}
