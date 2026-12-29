# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan

Pada minggu kesebelas, implementasi akses data PostgreSQL ditambahkan pada `JdbcAsetDAO` dan `JdbcPeminjamanDAO` memakai JDBC dan `PreparedStatement`. `JdbcAsetDAO` menangani operasi simpan, cari per kode, ambil semua aset, perbarui (`nama`, `status`, `kondisi`), dan hapus, lalu memetakan baris tabel kembali menjadi objek lewat `AsetFactory`. `JdbcPeminjamanDAO` menangani simpan, cari per id (dengan `JOIN` ke tabel `peminjam` dan memuat aset lewat `AsetDAO`), serta perbarui status peminjaman. Keputusan pemetaan satu tabel juga dicatat pada `docs/asumsi.md` (A-10).

## Keputusan desain

Pemetaan hierarki `Aset` (`Ruang`, `Laptop`, `AlatLab`) mengikuti skema satu tabel yang sudah disediakan di `sql/schema.sql` dengan kolom `jenis` sebagai pembeda, sedangkan kolom khusus subkelas yang tidak dipakai disimpan sebagai `NULL`. Semua query ditulis sebagai konstanta SQL dengan parameter `?`, dibungkus `try-with-resources`, dan setiap `SQLException` maupun data baris yang tidak valid dibungkus ke `DataAksesException`.

Di `JdbcPeminjamanDAO.cariById()`, data peminjam diambil langsung dengan `JOIN` ke tabel `peminjam`, dan koneksi ditutup dulu sebelum memanggil `asetDao.cariByKode()` supaya tidak menahan dua koneksi database sekaligus. Status peminjaman dipulihkan lewat `setStatusDariPenyimpanan()` karena data dari database bisa berada di status selain `DIAJUKAN`.

## Kendala

Saat pengerjaan di lingkungan lokal, Docker Desktop / PostgreSQL belum aktif sehingga `Minggu11DaoTest` belum dijalankan terhadap database sungguhan. Kompilasi dan tes unit yang tidak membutuhkan database dijalankan untuk memastikan perubahan tidak merusak kode minggu sebelumnya. Tes integrasi minggu 11 perlu dijalankan kembali setelah file `.env` disiapkan dan `docker compose up -d` berjalan (atau lewat CI GitHub Actions).

## Penggunaan AI

Alat yang dipakai: Gemini
Bagian yang dibantu AI: Membantu merangkum cakupan tugas minggu-11 dan menjadi teman diskusi untuk mengecek kerangka `JdbcAsetDAO.java`, `JdbcPeminjamanDAO.java`, serta poin catatan A-10 di `docs/asumsi.md`. Penulisan kode akhir, penyesuaian logika, dan penyusunan `catatan/minggu-11.md` tetap dikerjakan sendiri.
Prompt utama: "Bantu saya memahami tugas minggu-11 dan bagian apa saja yang perlu dikerjakan sesuai instruksi yang ada."
Yang saya ubah atau tolak dari saran AI, dan alasannya: Bagian ini perlu dilengkapi sendiri setelah kode direview baris per baris dan diuji ke PostgreSQL lokal.
Satu hal yang saya pahami lebih baik sekarang: Melengkapi sendiri setelah mencoba `Minggu11DaoTest` dan menelusuri alur `PreparedStatement`, `try-with-resources`, serta `setStatusDariPenyimpanan()`.
