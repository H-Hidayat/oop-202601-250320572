# Laporan Singkat Minggu 11: Persistensi Data: DAO dan JDBC

## 1. Tujuan dan ruang lingkup

Pada minggu kesebelas, pekerjaan difokuskan pada pemisahan akses data dari logika bisnis menggunakan pola Data Access Object (DAO) dengan JDBC dan PostgreSQL 16. Cakupan pengerjaan meliputi implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` pada modul `core/`, pencatatan keputusan pemetaan skema di `docs/asumsi.md` (`A-10`), penyiapan database lokal lewat Docker Compose dan file `.env`, serta pengujian integrasi `Minggu11DaoTest` beserta seluruh tes minggu 1 sampai 11.

## 2. Desain

- **`JdbcAsetDAO`**: mengimplementasikan kontrak `AsetDAO` (`simpan`, `cariByKode`, `semua`, `perbarui`, `hapus`) terhadap tabel `aset` menggunakan `PreparedStatement` dan konstanta query SQL dengan parameter `?`. Seluruh `Connection`, `PreparedStatement`, dan `ResultSet` dikelola dengan `try-with-resources`, dan setiap `SQLException` maupun data baris yang tidak valid dibungkus ke `DataAksesException`. Saat menyimpan aset, kolom khusus subkelas (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`) diisi sesuai jenisnya dan lainnya diset `NULL`. Saat membaca baris database (`petakanAset`), objek `Ruang`, `Laptop`, dan `AlatLab` dibuat ulang lewat `AsetFactory.buat()`, lalu `status` dan `kondisi` dipasang kembali.
- **`JdbcPeminjamanDAO`**: mengimplementasikan kontrak `PeminjamanDAO` (`simpan`, `cariById`, `perbaruiStatus`) terhadap tabel `peminjaman`. Pada `cariById()`, data peminjam diambil langsung dengan `JOIN` ke tabel `peminjam`, kemudian koneksi ditutup terlebih dahulu sebelum memanggil `asetDao.cariByKode()` agar tidak menahan dua koneksi database sekaligus. Status peminjaman dipulihkan lewat `setStatusDariPenyimpanan()` karena data di database dapat berstatus selain `DIAJUKAN` (tidak selalu melewati transisi awal).
- **Kepatuhan layering**: tidak ada query SQL di luar paket `id.ac.upb.asetpinjam.dao`, dan seluruh input pengguna diikat melalui parameter `?` pada `PreparedStatement` sehingga input berbahaya tersimpan apa adanya tanpa dieksekusi sebagai SQL.

## 3. Hasil

Pengujian dilakukan terhadap PostgreSQL 16 yang berjalan di Docker Compose (`oop-202601-250320572-db-1`, port `5432`) dengan skema `sql/schema.sql` (`CREATE TABLE` untuk `aset`, `peminjam`, `peminjaman`) dan data awal `sql/seed.sql` (`INSERT 0 1` untuk `P-01`). Bukti keluaran lengkap disimpan di `catatan/assets/Pengujian Minggu 11.txt`:

- `mvn -pl core test -Dtest=Minggu11DaoTest`: **10 tes lulus** (0 gagal, 0 error, 0 skipped, waktu 2,077 detik).
- `.\scripts\uji.ps1 11`: **69 tes lulus** di `asetpinjam-core` (0 gagal, 0 error, 0 skipped), mencakup `Minggu01Test` (5), `Minggu02AsetTest` (6), `Minggu03HierarkiTest` (8), `Minggu04PolimorfismeTest` (8), `Minggu05AbstraksiTest` (5), `Minggu06DokumenTest` (3), `Minggu07JadwalTest` (8), `Minggu09ExceptionTest` (9), `Minggu10PatternTest` (7), dan `Minggu11DaoTest` (10). Modul `asetpinjam-api` juga terkompilasi tanpa error (0 tes dijalankan).
- Tautan commit: `[isi tautan commit setelah push]`.

## 4. Keputusan dan asumsi

Keputusan pemetaan hierarki aset dicatat di `docs/asumsi.md` pada entri `A-10`: tetap memakai satu tabel tunggal (`aset`) sesuai `sql/schema.sql` dengan kolom pembeda `jenis` (`RUANG`, `LAPTOP`, `ALAT_LAB`) dan kolom khusus subkelas yang tidak dipakai disimpan sebagai `NULL`. Pemilihan pola satu tabel membuat query daftar aset sederhana tanpa perlu `JOIN` ke tiga tabel terpisah.

## 5. Kendala dan solusi

- **Docker Desktop belum aktif**: saat menjalankan `docker compose up -d`, muncul error `failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine`. Solusinya adalah menyalakan aplikasi Docker Desktop terlebih dahulu hingga status _Engine running_, lalu menjalankan ulang `docker compose up -d` hingga `01-schema.sql` dan `02-seed.sql` selesai dieksekusi dan PostgreSQL siap menerima koneksi.
- **Konfigurasi password `.env` dan variabel lingkungan terminal**: file `.env` awalnya masih berisi nilai placeholder `DB_PASSWORD=ganti-di-lokal`, dan variabel `DB_URL`, `DB_USER`, `DB_PASSWORD` belum dimuat ke sesi PowerShell sehingga `Minggu11DaoTest` berpotensi ter-skip (`@EnabledIfEnvironmentVariable`). Solusinya adalah mengganti `DB_PASSWORD` di `.env` (tetap diabaikan Git lewat `.gitignore`), lalu memuat isi `.env` ke environment variable sesi PowerShell sebelum menjalankan `mvn -pl core test -Dtest=Minggu11DaoTest` dan `.\scripts\uji.ps1 11`.
- **Sinkronisasi CI dengan `minggu-aktif.txt`**: berkas `minggu-aktif.txt` dari repo template masih bernilai `1`, sehingga CI (`bash scripts/uji.sh`) belum otomatis mengeksekusi grup tes `week11`. Untuk memastikan tes minggu 11 benar-benar berjalan di lokal, pengujian dijalankan secara eksplisit dengan `.\scripts\uji.ps1 11` dan `mvn -pl core test -Dtest=Minggu11DaoTest` tanpa mengubah `minggu-aktif.txt` secara manual.

## 6. Refleksi

Hal penting yang saya pelajari minggu ini adalah Lengkapi sendiri setelah mencoba `Minggu11DaoTest` dan menelusuri alur `PreparedStatement`, `try-with-resources`, serta `setStatusDariPenyimpanan()`dan koneksi database harus disiapkan dengan benar sebelum menjalankan tes: menyalakan Docker Desktop, mengisi password di `.env`, lalu memuat `DB_URL`, `DB_USER`, dan `DB_PASSWORD` ke terminal agar `Minggu11DaoTest` benar-benar berjalan dan tidak ter-skip.
