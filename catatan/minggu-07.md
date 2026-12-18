# Catatan Minggu 07: Koleksi & Comparator pada JadwalPeminjaman

## Yang saya kerjakan
Saya melengkapi implementasi `JadwalPeminjaman` pada method `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus` agar memenuhi aturan penjadwalan aset di memori. Pada `bentrok`, pengecekan dibatasi untuk aset yang sama (`kodeAset`) dengan deteksi irisan rentang waktu. Pada `semuaUrutMulai`, salinan daftar diurutkan menaik menggunakan `Comparator.comparing(Peminjaman::getMulai)`, sementara `perAset` mengelompokkan peminjaman ke dalam `Map<String, List<Peminjaman>>` berdasarkan kode aset. Saya juga menulis pengujian batas waktu di `mahasiswa/BatasBentrokTest.java` dan menyesuaikan method `ajukan` agar kompilasi tes modul `asetpinjam-core` berjalan.

## Keputusan desain
- **Batas waktu (selesai sama dengan mulai):** Diputuskan **tidak bentrok** (interval setengah-terbuka `[mulai, selesai)`), sehingga peminjaman yang berakhir tepat pada jam mulai peminjaman berikutnya diizinkan (`baru.getMulai().isBefore(p.getSelesai()) && p.getMulai().isBefore(baru.getSelesai())`). Keputusan ini konsisten dengan serah-terima aset berurutan dan dirujuk ke `docs/asumsi.md`.
- **Struktur data internal:** Tetap mempertahankan `List<Peminjaman>` (`ArrayList`) sebagai sumber kebenaran utama (`daftar`) karena urutan penyisipan dan akses iterasi penuh untuk cek irisan rentang sederhana, sementara `LinkedHashMap` dipakai secara lokal di `perAset()` untuk mempertahankan urutan kemunculan kode aset saat pengelompokan. Penambahan indeks `Map`/`Set` di tingkat field tidak dilakukan di minggu ini agar tidak menambah kompleksitas sinkronisasi saat `tambah` maupun `hapus`.

## Kendala
Kendala utama adalah ketidakcocokan kontrak antar-kelas dan tes saat kompilasi: `JadwalPeminjaman` awalnya memanggil `getKodeAset()` yang tidak ada di `Peminjaman` (seharusnya `getAset().getKode()`), `Minggu09ExceptionTest` memanggil `ajukan(...)` yang belum ada, dan `BatasBentrokTest` memakai konstruktor lama berbasis `String` serta argumen `Laptop` yang kurang lengkap. Semuanya diatasi dengan menyelaraskan pemanggilan ke getter domain yang valid, menambahkan `ajukan(...)`, dan memperbarui data uji di `BatasBentrokTest`.

## Penggunaan AI
Alat yang dipakai: Gemini
Bagian yang dibantu AI: `JadwalPeminjaman` (`bentrok`, `semuaUrutMulai`, `perAset`, `hapus`, kerangka `ajukan`), `mahasiswa/BatasBentrokTest`, dan draf catatan ini
Prompt utama:
1. "Bantu saya menganalisis error dari kode `JadwalPeminjaman.java` dan `BatasBentrok.java`"

**Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya tetap memverifikasi ulang signature asli di `Peminjaman.java` dan `Aset.java` serta menyesuaikan argumen konstruktor `Laptop` di `BatasBentrokTest` karena tebakan awal konstruktor tidak langsung cocok dengan definisi kelas di repositori.
**Satu hal yang saya pahami lebih baik sekarang:** Pesan `cannot find symbol` pada kompilasi Java sering kali berakar dari perbedaan model relasi antar-kelas (misalnya objek `Aset` di dalam `Peminjaman`, bukan sekadar `String` kode), dan memilih koleksi seperti `List` vs `LinkedHashMap` perlu menyeimbangkan kebutuhan pengurutan/pengelompokan dengan konsistensi mutasi.