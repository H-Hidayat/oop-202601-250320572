package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class BatasBentrokTest {

    private static final LocalDateTime T08 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private static final LocalDateTime T09 = LocalDateTime.of(2026, 1, 5, 9, 0);
    private static final LocalDateTime T11 = LocalDateTime.of(2026, 1, 5, 11, 0);
    private static final LocalDateTime T13 = LocalDateTime.of(2026, 1, 5, 13, 0);
    private static final LocalDateTime T15 = LocalDateTime.of(2026, 1, 5, 15, 0);

    private static Peminjam buatPeminjam() {
        return new Peminjam("MHS-01", "Peminjam 1");
    }

    private static Aset buatAset(String kode) {
        // Sesuaikan 4 argumen String dengan urutan konstruktor Laptop.java milikmu
        return new Laptop(kode, "Laptop " + kode, "Generic", "SN-" + kode);
    }

    private static Peminjaman buat(String id, String kodeAset, LocalDateTime mulai, LocalDateTime selesai) {
        return new Peminjaman(id, buatPeminjam(), buatAset(kodeAset), mulai, selesai);
    }

    private static JadwalPeminjaman jadwalDengan(Peminjaman... awal) {
        JadwalPeminjaman j = new JadwalPeminjaman(1);
        for (Peminjaman p : awal) {
            j.tambah(p);
        }
        return j;
    }

    @Test
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T09, T11));
        assertThat(j.bentrok(buat("P2", "LAP-01", T11, T13))).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiYangAda() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T11, T13));
        assertThat(j.bentrok(buat("P2", "LAP-01", T09, T11))).isFalse();
    }

    @Test
    void tumpangTindihSatuMenitBentrok() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T09, T11));
        assertThat(j.bentrok(buat("P2", "LAP-01", T11.minusMinutes(1), T13))).isTrue();
    }

    @Test
    void rentangSamaPersisBentrok() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T09, T11));
        assertThat(j.bentrok(buat("P2", "LAP-01", T09, T11))).isTrue();
    }

    @Test
    void rentangBaruTerkandungDiDalamYangAdaBentrok() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T08, T15));
        assertThat(j.bentrok(buat("P2", "LAP-01", T09, T11))).isTrue();
    }

    @Test
    void rentangBaruMembungkusYangAdaBentrok() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T09, T11));
        assertThat(j.bentrok(buat("P2", "LAP-01", T08, T15))).isTrue();
    }

    @Test
    void terpisahJauhTidakBentrok() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T08, T09));
        assertThat(j.bentrok(buat("P2", "LAP-01", T13, T15))).isFalse();
    }

    @Test
    void asetBerbedaTidakBentrokMeskiWaktuSama() {
        JadwalPeminjaman j = jadwalDengan(buat("P1", "LAP-01", T09, T11));
        assertThat(j.bentrok(buat("P2", "LAP-02", T09, T11))).isFalse();
    }
}