package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class KeputusanMinggu09Test {

    private static final LocalDateTime T09 = LocalDateTime.of(2026, 3, 2, 9, 0);
    private static final LocalDateTime T11 = LocalDateTime.of(2026, 3, 2, 11, 0);

    private static Peminjam peminjam(String id) {
        return new Peminjam(id, "Peminjam " + id);
    }

    private static Laptop laptop(String kode) {
        return new Laptop(kode, "Laptop " + kode, "i5/16GB", "INV-" + kode);
    }

    private static Ruang ruang(String kode) {
        return new Ruang(kode, "Ruang " + kode, 20);
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjam budi = peminjam("P-BUDI");
        Peminjaman pertama = new Peminjaman("p1", budi, laptop("L-1"), T09, T11);
        jadwal.tambah(pertama);

        Peminjaman kedua = new Peminjaman("p2", budi, laptop("L-2"), T09, T11);
        assertThatCode(() -> jadwal.ajukan(kedua)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void dipinjamDihitungDalamKuotaLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjam budi = peminjam("P-BUDI");
        Peminjaman aktif = new Peminjaman("p1", budi, laptop("L-1"), T09, T11);
        aktif.ubahStatus(StatusPeminjaman.DISETUJUI);
        aktif.ubahStatus(StatusPeminjaman.DIPINJAM);
        jadwal.tambah(aktif);

        Peminjaman kedua = new Peminjaman("p2", budi, laptop("L-2"), T09, T11);
        assertThatThrownBy(() -> jadwal.ajukan(kedua))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("P-BUDI")
                .hasMessageContaining("1");
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjaman ditolak = new Peminjaman("p1", peminjam("P1"), ruang("R-1"), T09, T11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = new Peminjaman("p2", peminjam("P2"), ruang("R-1"), T09, T11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjaman dibatalkan = new Peminjaman("p1", peminjam("P1"), ruang("R-1"), T09, T11);
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        Peminjaman baru = new Peminjaman("p2", peminjam("P2"), ruang("R-1"), T09, T11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        Peminjaman p = new Peminjaman("p1", peminjam("P1"), ruang("R-1"), T09, T11);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}
