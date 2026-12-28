# Laporan Singkat Minggu 10: Design Pattern dan Testing

## 1. Tujuan dan ruang lingkup
Pada minggu kesepuluh, pekerjaan difokuskan pada penerapan pola Factory dan Strategy pada modul `core/`, pengisian dokumentasi keputusan di `docs/asumsi.md`, serta penambahan unit test mandiri di folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`. Targetnya adalah membuat proses pembuatan aset lebih terpusat, memisahkan perhitungan denda dari kelas pemanggilnya, dan membuktikan keputusan aturan bisnis lewat tes otomatis.

## 2. Desain
- **Factory (`AsetFactory`)**: menyediakan method statis `buat(JenisAset, String, String, String...)` sebagai satu pintu pembuatan objek `Ruang`, `Laptop`, dan `AlatLab`. Input `null`, jumlah atribut yang tidak sesuai, angka kapasitas yang bukan bilangan bulat, serta nama enum `TingkatRisiko` yang tidak dikenal semuanya ditolak dengan `IllegalArgumentException`.
- **Strategy (`LayananDenda`)**: menyimpan kontrak `AturanDenda` pada field `private final` yang disuntikkan lewat konstruktor. Strategi `null` ditolak dengan `IllegalArgumentException`. Perhitungan denda cukup didelegasikan ke `aturan.hitung(aset, hariTerlambat)` sehingga aturan seperti `DendaFlat` dan `DendaProgresif` dapat ditukar tanpa mengubah `LayananDenda`.
- **Unit test mandiri (`AturanMahasiswaTest`)**: 8 tes baru ditambahkan di luar `BatasBentrokTest` (8 tes) dan `KeputusanMinggu09Test` (5 tes). Tes yang dianggap paling penting adalah yang menjaga aturan rawan salah: bentrok batas waktu, kuota laptop sesuai varian NIM (`250320572`, tarif dasar Rp10.000/hari dan kuota 3 laptop), transisi status saat aset rusak, validasi input `AsetFactory`, serta perbandingan `DendaFlat` dan `DendaProgresif`.

## 3. Hasil
Pengujian yang sudah dijalankan:
- `.\scripts\uji.ps1 10`: 59 tes lulus (0 gagal, 0 error), mencakup `Minggu01Test` sampai `Minggu10PatternTest` (`Minggu10PatternTest`: 7/7 lulus). Modul `asetpinjam-api` juga terkompilasi tanpa error.
- `mvn -B -ntp test -pl core "-Dtest=AturanMahasiswaTest,KeputusanMinggu09Test,BatasBentrokTest"`: 21 tes lulus (0 gagal, 0 error), dengan rincian `AturanMahasiswaTest` 8/8, `BatasBentrokTest` 8/8, dan `KeputusanMinggu09Test` 5/5.
- Tautan commit: `[isi tautan commit setelah push]`.

## 4. Keputusan dan asumsi
Seluruh keputusan aturan ambigu dan asumsi tambahan dirujuk ke `docs/asumsi.md` (entri `A-01` sampai `A-09`), mulai dari batas waktu bentrok setengah-terbuka, pembulatan denda hari bulat, peminjaman aset yang sama di jam berbeda, kondisi aset rusak, larangan `DIAJUKAN` langsung ke `DIBATALKAN`, status yang menempati jadwal dan kuota, aturan denda progresif, hingga normalisasi `trim()`/`toUpperCase()` pada `AsetFactory`.

## 5. Kendala dan solusi
Saat `AturanMahasiswaTest` pertama kali dijalankan, tes `kuotaLaptopMengikutiVarianNim` sempat gagal dengan `StatusTidakSahException: Perpindahan status tidak sah dari DIAJUKAN ke DIPINJAM`. Penyebabnya karena objek tes langsung melompat ke `DIPINJAM` tanpa melewati `DISETUJUI`. Perbaikannya cukup mengubah alur di tes menjadi `DIAJUKAN -> DISETUJUI -> DIPINJAM`, lalu tes dijalankan ulang hingga seluruh 21 tes di `mahasiswa/` lulus.

## 6. Refleksi
Manfaat testing yang paling terasa adalah kesalahan logika langsung ketahuan begitu tes dijalankan, bahkan pada kode tes sendiri. Kalau mengulang dari awal, saya akan menulis daftar skenario tes dari `docs/asumsi.md` lebih dulu sebelum mengisi kode agar aturan seperti alur status dan input batas langsung teruji sejak awal.
