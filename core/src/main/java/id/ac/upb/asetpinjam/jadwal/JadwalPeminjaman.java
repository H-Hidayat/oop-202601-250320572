package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} bentrok dengan peminjaman aktif yang sudah ada untuk aset yang sama.
     * Batas waktu sentuh (selesai == mulai) dianggap tidak bentrok.
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            return false;
        }
        String kodeBaru = kodeAset(baru);
        for (Peminjaman p : daftar) {
            if (p == null
                    || p.getStatus() == StatusPeminjaman.DIBATALKAN
                    || p.getStatus() == StatusPeminjaman.DITOLAK) {
                continue;
            }
            if (Objects.equals(kodeAset(p), kodeBaru)
                    && baru.getMulai().isBefore(p.getSelesai())
                    && p.getMulai().isBefore(baru.getSelesai())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mengajukan peminjaman baru setelah validasi dasar, bentrok, dan kuota laptop.
     * Jika gagal, daftar jadwal tidak berubah.
     */
    public void ajukan(Peminjaman p) {
        if (p == null) {
            throw new IllegalArgumentException("peminjaman tidak boleh null");
        }
        Aset aset = p.getAset();
        if (aset == null) {
            throw new IllegalArgumentException("aset peminjaman wajib diisi");
        }
        if (!aset.bisaDipinjam()) {
            throw new IllegalStateException("aset tidak dapat dipinjam: " + aset.getKode());
        }
        if (bentrok(p)) {
            throw new PeminjamanBentrokException(aset.getKode());
        }
        if (aset.getJenis() == JenisAset.LAPTOP) {
            String idPeminjam = p.getPeminjam().id();
            long jumlahLaptopAktif = daftar.stream()
                    .filter(Objects::nonNull)
                    .filter(item -> item.getAset() != null && item.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(item -> item.getPeminjam() != null && Objects.equals(item.getPeminjam().id(), idPeminjam))
                    .filter(item -> item.getStatus() == StatusPeminjaman.DISETUJUI
                            || item.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (jumlahLaptopAktif >= kuotaLaptop()) {
                throw new KuotaHabisException(idPeminjam, kuotaLaptop());
            }
        }
        daftar.add(p);
    }

    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<>(daftar);
        salinan.sort(Comparator.comparing(Peminjaman::getMulai));
        return salinan;
    }

    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            hasil.computeIfAbsent(kodeAset(p), k -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    public boolean hapus(String id) {
        return daftar.removeIf(p -> p != null && Objects.equals(p.getId(), id));
    }

    private static String kodeAset(Peminjaman p) {
        if (p == null) {
            return null;
        }
        Aset aset = p.getAset();
        return aset == null ? null : aset.getKode();
    }
}