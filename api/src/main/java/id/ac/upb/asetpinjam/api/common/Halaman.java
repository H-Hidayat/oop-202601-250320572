package id.ac.upb.asetpinjam.api.common;

import java.util.List;

/** Pembungkus generik untuk data berhalaman agar type-safe dan bisa dipakai ulang. */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public Halaman {
        if (isi == null) {
            throw new IllegalArgumentException("Isi halaman tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari nol");
        }
        if (total < 0) {
            throw new IllegalArgumentException("Total data tidak boleh negatif");
        }
        isi = List.copyOf(isi);
    }

    public static <T> Halaman<T> dari(List<T> semuaData, int halaman, int ukuran) {
        if (semuaData == null) {
            throw new IllegalArgumentException("Daftar data tidak boleh null");
        }
        if (halaman < 0 || ukuran <= 0) {
            throw new IllegalArgumentException("Halaman harus >= 0 dan ukuran harus > 0");
        }
        long mulai = Math.min((long) halaman * ukuran, semuaData.size());
        long selesai = Math.min(mulai + ukuran, semuaData.size());
        return new Halaman<>(semuaData.subList((int) mulai, (int) selesai), halaman, ukuran, semuaData.size());
    }
}
