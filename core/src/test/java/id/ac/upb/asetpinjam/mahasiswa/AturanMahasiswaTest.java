package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AturanMahasiswaTest {

    private static final LocalDateTime T08 = LocalDateTime.of(2026, 3, 2, 8, 0);
    private static final LocalDateTime T10 = LocalDateTime.of(2026, 3, 2, 10, 0);
    private static final LocalDateTime T13 = LocalDateTime.of(2026, 3, 2, 13, 0);
    private static final LocalDateTime T15 = LocalDateTime.of(2026, 3, 2, 15, 0);

    @Test
    void peminjamBolehPinjamAsetSamaDuaKaliDiHariYangSamaTanpaBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam p = new Peminjam("MHS-01", "Hendra");
        Ruang ruang = new Ruang("R-101", "Lab Komputer", 30);

        Peminjaman pagi = new Peminjaman("p1", p, ruang, T08, T10);
        Peminjaman siang = new Peminjaman("p2", p, ruang, T13, T15);

        assertThatCode(() -> {
            jadwal.ajukan(pagi);
            jadwal.ajukan(siang);
        }).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetRusakBeratTidakBisaDipinjam() {
        Laptop laptop = new Laptop("L-01", "Laptop Praktikum", "i5/16GB", "INV-01");
        laptop.setKondisi(Kondisi.RUSAK_RINGAN);
        assertThat(laptop.bisaDipinjam()).isTrue();

        laptop.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(laptop.bisaDipinjam()).isFalse();

        laptop.setKondisi(Kondisi.BAIK);
        laptop.setStatus(StatusAset.RUSAK);
        assertThat(laptop.bisaDipinjam()).isFalse();
    }

    @Test
    void asetRusakSetelahDisetujuiDibatalkanDanAsetDitandaiRusak() {
        Ruang ruang = new Ruang("R-102", "Ruang Rapat", 15);
        Peminjaman p = new Peminjaman("p1", new Peminjam("MHS-02", "Budi"), ruang, T08, T10);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);

        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        ruang.setStatus(StatusAset.RUSAK);
        ruang.setKondisi(Kondisi.RUSAK_BERAT);

        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
        assertThat(ruang.bisaDipinjam()).isFalse();
    }

    @Test
    void dendaFlatMengikutiVarianNimDanMultiplierJenis() {
        long tarifDasar = Varian.aktif().dendaPerHari;
        LayananDenda layanan = new LayananDenda(new DendaFlat());

        Aset ruang = new Ruang("R-1", "Aula", 50);
        Aset laptop = new Laptop("L-1", "Laptop", "i5/16GB", "INV-1");
        Aset alat = new AlatLab("A-1", "Osiloskop", "Lab Elektro", TingkatRisiko.TINGGI);

        assertThat(layanan.hitung(ruang, 2)).isEqualTo(2L * tarifDasar);
        assertThat(layanan.hitung(laptop, 2)).isEqualTo(2L * 2L * tarifDasar);
        assertThat(layanan.hitung(alat, 2)).isEqualTo(2L * 4L * tarifDasar);
    }

    @Test
    void dendaProgresifMengikutiTingkatanHari() {
        Aset ruang = new Ruang("R-1", "Aula", 50);
        long tarifPerHari = ruang.hitungDenda(1);
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        LayananDenda flat = new LayananDenda(new DendaFlat());

        assertThat(progresif.hitung(ruang, 3)).isEqualTo(flat.hitung(ruang, 3));
        assertThat(progresif.hitung(ruang, 4)).isEqualTo(5L * tarifPerHari);
        assertThat(progresif.hitung(ruang, 7)).isEqualTo(12L * tarifPerHari);
        assertThat(progresif.hitung(ruang, 7)).isGreaterThan(flat.hitung(ruang, 7));
    }

    @Test
    void layananDendaMenghitungNolUntukTepatWaktuDanMenolakHariNegatif() {
        Aset laptop = new Laptop("L-2", "Laptop", "i7/16GB", "INV-2");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());

        assertThat(flat.hitung(laptop, 0)).isZero();
        assertThat(progresif.hitung(laptop, 0)).isZero();
        assertThatThrownBy(() -> flat.hitung(laptop, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> progresif.hitung(laptop, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void asetFactoryMenerimaTingkatRisikoHurufKecilDanMenolakInputTidakValid() {
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "A-9", "Mikroskop", "Lab Biologi", " tinggi ");
        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);

        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-0", "Ruang Nol", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-9", "Laptop", (String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-10", "Alat", "Lab", "tidak_ada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kuotaLaptopMengikutiVarianNim() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = new Peminjam("P-250320572", "Hendra");

        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = new Peminjaman("k" + i, peminjam,
                    new Laptop("L-" + i, "Laptop " + i, "i5/16GB", "INV-" + i), T08, T10);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            if (i == 1) {
                p.ubahStatus(StatusPeminjaman.DIPINJAM);
            }
            jadwal.ajukan(p);
        }

        Peminjaman berlebih = new Peminjaman("k-lebih", peminjam,
                new Laptop("L-LEBIH", "Laptop Lebih", "i5/16GB", "INV-LEBIH"), T08, T10);
        assertThatThrownBy(() -> jadwal.ajukan(berlebih))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("P-250320572")
                .hasMessageContaining(String.valueOf(kuota));
    }
}
