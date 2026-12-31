# Asumsi dan Keputusan Desain

## Aturan ambigu dari docs/aturan-bisnis.md

## A-01: batas waktu bentrok
- Pertanyaan: Apakah peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama termasuk bentrok atau tidak?
- Keputusan: Tidak bentrok karena waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua.
- Alasan: Kedua peminjaman tidak menggunakan aset pada waktu yang bersamaan sehingga serah terima berurutan dapat dilakukan.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` memakai kondisi `baru.getMulai().isBefore(p.getSelesai()) && p.getMulai().isBefore(baru.getSelesai())`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai`, `BatasBentrokTest.mulaiSamaDenganSelesaiYangAda`, `BatasBentrokTest.tumpangTindihSatuMenitBentrok`.

## A-02: perhitungan keterlambatan sebagian hari
- Pertanyaan: Bagaimana denda dihitung jika terlambat 1 menit atau 25 jam, sedangkan `hitungDenda` hanya menerima hari bulat?
- Keputusan: Keterlambatan sebagian hari dibulatkan ke atas sebelum dikirim ke `hitungDenda` (1 menit dihitung 1 hari, 25 jam dihitung 2 hari), sementara keterlambatan 0 hari didenda 0 dan hari negatif ditolak.
- Alasan: Agar keterlambatan sebagian hari tetap dihitung sesuai hari berjalan.
- Dampak ke kode: `Aset.hitungDenda()`, `DendaFlat.hitung()`, `DendaProgresif.hitung()`. Konversi menit/jam ke hari bulat dilakukan di luar method `hitungDenda` karena parameternya berupa `int hariTerlambat`.
- Tes yang membuktikan: `AturanMahasiswaTest.layananDendaMenghitungNolUntukTepatWaktuDanMenolakHariNegatif`, `AturanMahasiswaTest.dendaFlatMengikutiVarianNimDanMultiplierJenis`.

## A-03: meminjam aset yang sama dua kali di hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh selama rentang waktunya tidak bentrok.
- Alasan: Penggunaan aset di jam yang berbeda tidak menimbulkan konflik jadwal.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` dan `JadwalPeminjaman.ajukan()`.
- Tes yang membuktikan: `AturanMahasiswaTest.peminjamBolehPinjamAsetSamaDuaKaliDiHariYangSamaTanpaBentrok`.

## A-04: kerusakan aset tanpa saksi
- Pertanyaan: Siapa menanggung biaya jika kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Biaya kerusakan tidak langsung dibebankan kepada peminjam tanpa bukti pemeriksaan. Di sisi kode saat ini, aset yang sudah ditandai `RUSAK_BERAT` atau `StatusAset.RUSAK` tidak boleh dipinjam lagi.
- Alasan: Penetapan tanggung jawab membutuhkan dasar pemeriksaan, dan aset rusak harus dicegah agar tidak dipinjamkan kembali.
- Dampak ke kode: `Aset.setKondisi()`, `Aset.setStatus()`, `Aset.bisaDipinjam()`. Modul penagihan biaya kerusakan belum diimplementasikan di `core/`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakBeratTidakBisaDipinjam`.

## A-05: aset rusak setelah disetujui
- Pertanyaan: Apa yang terjadi jika pengajuan sudah disetujui, tetapi aset rusak sebelum serah terima?
- Keputusan: Peminjaman dibatalkan dan aset ditandai rusak.
- Alasan: Aset yang tidak layak tidak boleh diserahkan kepada peminjam.
- Dampak ke kode: `Peminjaman.ubahStatus()`, `Aset.setStatus()`, `Aset.setKondisi()`, `Aset.bisaDipinjam()`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakSetelahDisetujuiDibatalkanDanAsetDitandaiRusak`.

## A-06: pembatalan mendadak dan pembatalan status DIAJUKAN
- Pertanyaan: Apakah pembatalan kurang dari 1 jam dikenai sanksi? Bolehkah `DIAJUKAN` langsung `DIBATALKAN`?
- Keputusan: Tidak dikenai denda pembatalan, dan status `DIAJUKAN` tidak boleh langsung berubah menjadi `DIBATALKAN`; pembatalan hanya bisa dilakukan dari `DISETUJUI`.
- Alasan: Mengikuti daftar perpindahan status resmi di `docs/aturan-bisnis.md`.
- Dampak ke kode: `Peminjaman.ubahStatus()`.
- Tes yang membuktikan: `KeputusanMinggu09Test.diajukanTidakBisaLangsungDibatalkan`.

## A-07: status yang menempati jadwal dan kuota
- Pertanyaan: Apakah `DITOLAK` atau `DIBATALKAN` masih menempati jadwal? Apakah `DIAJUKAN` dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal. `DIAJUKAN` tidak dihitung dalam kuota laptop; kuota hanya menghitung `DISETUJUI` dan `DIPINJAM` milik peminjam yang sama.
- Alasan: Pengajuan yang belum disetujui belum menjadi peminjaman aktif, sedangkan pengajuan yang ditolak atau dibatalkan tidak lagi memakai aset.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` dan `JadwalPeminjaman.ajukan()`.
- Tes yang membuktikan: `KeputusanMinggu09Test.diajukanTidakDihitungDalamKuotaLaptop`, `KeputusanMinggu09Test.dipinjamDihitungDalamKuotaLaptop`, `KeputusanMinggu09Test.ditolakTidakMenempatiJadwal`, `KeputusanMinggu09Test.dibatalkanTidakMenempatiJadwal`.

## Asumsi lain

## A-08: pemilihan strategi denda dan aturan progresif
- Pertanyaan: Bagaimana sistem mendukung lebih dari satu cara hitung denda?
- Keputusan: Menggunakan interface `AturanDenda` dengan implementasi `DendaFlat` dan `DendaProgresif` yang disuntikkan ke `LayananDenda`. Aturan progresif: hari 1-3 tarif normal, hari 4-6 dua kali tarif normal, hari 7 ke atas tiga kali tarif normal.
- Alasan: Agar cara hitung denda dapat diganti tanpa mengubah `LayananDenda`.
- Dampak ke kode: `AturanDenda`, `DendaFlat`, `DendaProgresif`, `LayananDenda`.
- Tes yang membuktikan: `AturanMahasiswaTest.dendaFlatMengikutiVarianNimDanMultiplierJenis`, `AturanMahasiswaTest.dendaProgresifMengikutiTingkatanHari`.

## A-09: input atribut pada AsetFactory
- Pertanyaan: Bagaimana `AsetFactory.buat()` menangani huruf kecil atau spasi pada `tingkatRisiko` dan `kapasitas`?
- Keputusan: Spasi di tepi string `kapasitas` dan `tingkatRisiko` di-`trim()`, dan `tingkatRisiko` diubah ke huruf besar (`Locale.ROOT`) sebelum `TingkatRisiko.valueOf()`. Input null, salah jumlah, atau tidak valid melempar `IllegalArgumentException`.
- Alasan: Menjaga konsistensi error agar semua kesalahan masukan di factory menghasilkan `IllegalArgumentException`.
- Dampak ke kode: `AsetFactory.buat()`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetFactoryMenerimaTingkatRisikoHurufKecilDanMenolakInputTidakValid`.

## A-10: pemetaan hierarki aset ke tabel tunggal (single table)
- Pertanyaan: Bagaimana memetakan `Ruang`, `Laptop`, dan `AlatLab` ke tabel `aset` di PostgreSQL?
- Keputusan: Tetap memakai satu tabel `aset` sesuai `sql/schema.sql` dengan kolom pembeda `jenis` (`RUANG`, `LAPTOP`, `ALAT_LAB`). Kolom khusus subkelas (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`) diisi sesuai jenisnya dan diset `NULL` untuk subkelas lain. Saat membaca baris dari database, objek dibentuk kembali lewat `AsetFactory.buat()` lalu `status` dan `kondisi` dipasang ulang.
- Alasan: Skema sudah mendukung pola satu tabel sehingga query daftar aset lebih sederhana tanpa perlu `JOIN` ke tiga tabel terpisah.
- Dampak ke kode: `JdbcAsetDAO.simpan()`, `JdbcAsetDAO.petakanAset()`, dan `JdbcPeminjamanDAO.cariById()` (mengambil nama peminjam lewat `JOIN` ke tabel `peminjam` lalu memuat `Aset` lewat `AsetDAO`).
- Tes yang membuktikan: `Minggu11DaoTest` (memerlukan database PostgreSQL aktif).

## A-11: pemetaan AsetRequest ke atribut AsetFactory
- Pertanyaan: Bagaimana `AsetService.buat()` memetakan `AsetRequest` ke argumen `AsetFactory.buat()` jika ada field yang `null`?
- Keputusan: `permintaan` atau `jenis` yang `null` langsung ditolak dengan `IllegalArgumentException`. Untuk `RUANG`, jika `kapasitas` bernilai `null`, lempar `IllegalArgumentException` (tidak diubah menjadi string `"null"`). Untuk `LAPTOP` (`spesifikasi`, `nomorInventaris`) dan `ALAT_LAB` (`laboratorium`, `tingkatRisiko`), atribut diteruskan ke `AsetFactory.buat()` sehingga nilai yang `null` atau tidak valid tetap ditolak sebagai `IllegalArgumentException` dan dipetakan `GlobalExceptionHandler` menjadi HTTP `400`.
- Alasan: Mencegah `NullPointerException` atau pesan error yang membingungkan serta menjaga agar semua kesalahan input menghasilkan respons HTTP `400`.
- Dampak ke kode: `AsetService.buat()`, `AsetService.petakanAtribut()`, dan `GlobalExceptionHandler.tanganiArgumenTidakValid()`.
- Tes yang membuktikan: `Minggu12AsetApiTest` (alur normal CRUD) dan penanganan input pada minggu 13.

## A-12: anotasi validasi pada atribut per jenis di AsetRequest
- Pertanyaan: Anotasi validasi Jakarta mana yang dipasang di `AsetRequest` untuk atribut yang bergantung pada jenis aset (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`)?
- Keputusan: `@NotNull` hanya dipasang pada `jenis`, dan `@NotBlank` hanya dipasang pada `kode` dan `nama`. Atribut khusus per jenis (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) dibiarkan tanpa `@NotNull` atau `@NotBlank` di level field. Validasi detail sesuai jenis (termasuk kapasitas null/negatif, spesifikasi/nomor inventaris laptop, dan laboratorium/tingkat risiko alat lab) tetap dijalankan di `AsetService.petakanAtribut()` dan `AsetFactory.buat()`.
- Alasan: Satu record `AsetRequest` dipakai bersama oleh ketiga jenis aset. Kalau anotasi wajib dipasang pada atribut khusus di level field, permintaan `RUANG` akan tertolak karena field milik `LAPTOP` dan `ALAT_LAB` kosong.
- Dampak ke kode: `AsetRequest`, `AsetController.buat()`, `AsetService.buat()`, `AsetService.petakanAtribut()`, dan `GlobalExceptionHandler.tanganiValidasiGagal()`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.kodeKosongDitolakDenganPesanPerField`, `Minggu13LanjutanApiTest.jenisKosongDitolakDenganPesanPerField`, dan `Minggu13LanjutanApiTest.aturanDomainYangDilanggarMenjadi400`.
