# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan

Di minggu ketiga belas ini saya melengkapi validasi input di `AsetRequest` dan mengaktifkannya dengan `@Valid` pada `AsetController.buat()`, lalu menambah pengecekan kode ganda di `AsetService.buat()`. Untuk respons error, saya menambahkan handler `AsetSudahAdaException` (409) dan `MethodArgumentNotValidException` (400 per field) di `GlobalExceptionHandler` supaya semuanya tetap memakai bentuk `KesalahanApi`. Saya juga mengisi endpoint `GET /api/laporan/aset-per-jenis` di `LaporanController` menggunakan stream, membuat record generik `Halaman<T>` di paket `api.common`, dan mencatat keputusan validasi atribut per jenis sebagai `A-12` di `docs/asumsi.md`.

## Keputusan desain

Anotasi validasi wajib di `AsetRequest` hanya dipasang pada tiga field yang selalu dipakai semua jenis aset, yaitu `@NotNull` di `jenis` serta `@NotBlank` di `kode` dan `nama`. Field khusus seperti `kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, dan `tingkatRisiko` sengaja dibiarkan tanpa anotasi wajib di level field. Alasannya karena satu record `AsetRequest` dipakai bersama oleh `RUANG`, `LAPTOP`, dan `ALAT_LAB`; kalau diberi `@NotNull` langsung, request untuk satu jenis akan tertolak gara-gara field milik jenis lain kosong. Pengecekan detail per jenis tetap saya biarkan di `AsetService.petakanAtribut()` dan `AsetFactory.buat()`, dan keputusan ini saya catat di `docs/asumsi.md` (`A-12`).

Pada `AsetService.buat()`, pengecekan kode ganda lewat `repository.cariByKode(aset.getKode())` saya taruh setelah `AsetFactory.buat()`. Dengan urutan itu, input yang melanggar aturan domain seperti kapasitas negatif tetap ditolak sebagai HTTP 400 (`IllegalArgumentException`), bukan keburu jadi HTTP 409 hanya karena kodenya sudah ada.

Di `GlobalExceptionHandler.tanganiValidasiGagal()`, error per field dikumpulkan ke `LinkedHashMap` memakai `putIfAbsent`. Urutan field jadi rapi dan tidak melempar error kalau nanti ada dua anotasi validasi yang gagal di field yang sama. Sementara untuk `LaporanController.asetPerJenis()`, saya memakai `Collectors.groupingBy(aset -> aset.getJenis().name(), Collectors.counting())` sesuai kontrak endpoint yang hanya meminta jumlah untuk jenis aset yang sudah ada datanya.

Untuk kebutuhan generics, saya menambah record `Halaman<T>(List<T> isi, int halaman, int ukuran, long total)` beserta helper statis `Halaman.dari(...)`. Karena memakai parameter tipe `T`, pembungkus ini type-safe dan bisa dipakai ulang untuk daftar `AsetResponse` atau DTO lain kalau nanti butuh pagination. Record ini belum saya pasang ke endpoint `/api/aset` supaya kontrak JSON yang sudah diuji tes minggu 12 dan 13 (`List<AsetResponse>`) tidak berubah.

## Kendala

Berkas `minggu-aktif.txt` dari template masih berisi `1`, jadi pengujian harus dijalankan eksplisit dengan `.\scripts\uji.ps1 -Minggu 13`. Selain itu, saat perintah tes dijalankan pertama kali di sandbox tool, Maven gagal memuat `org.codehaus.plexus.classworlds.launcher.Launcher`, sehingga tes dijalankan ulang di luar sandbox.

Pada hasil eksekusi `.\scripts\uji.ps1 -Minggu 13` tanggal 29 Desember 2026 (selesai pukul 10:31 WIB), seluruh tes modul `api` lulus: `Minggu12AsetApiTest` 6/6 dan `Minggu13LanjutanApiTest` 7/7 (total 13 tes, 0 gagal, 0 error, 0 skipped), termasuk pengecekan `/v3/api-docs`. Di modul `asetpinjam-core`, 69 tes terdata dengan 0 gagal dan 0 error, namun 10 tes di `Minggu11DaoTest` berstatus skipped. Perubahan minggu 13 tidak memengaruhi tes unit core maupun tes API minggu 12, sedangkan verifikasi DAO database tetap bergantung pada lingkungan PostgreSQL aktif.

## Penggunaan AI

Alat yang dipakai: Gemini
Bagian yang dibantu AI: Penyusunan dan pembaruan `AsetRequest.java`, `AsetController.java`, `AsetService.java`, `GlobalExceptionHandler.java`, `LaporanController.java`, pembuatan `Halaman.java`, penambahan poin `A-12` di `docs/asumsi.md`, serta draf awal `catatan/minggu-13.md`.

Prompt utama: Saya sedang mengerjakan handler 409 dan 400 per field, stream `asetPerJenis`, dan record generik `Halaman<T>`. Jangan tuliskan kode jadinya. Jelaskan konsepnya, beri petunjuk langkah demi langkah, lalu review kode yang saya tulis sendiri.

Yang saya ubah/tolak dari saran AI:

1. Anotasi validasi di `AsetRequest` hanya saya pasang pada `jenis`, `kode`, dan `nama`, tidak pada atribut khusus seperti `kapasitas`, `spesifikasi`, atau `laboratorium`, karena satu record dipakai bersama oleh ketiga jenis aset.
2. Pengecekan kode ganda di `AsetService.buat()` saya letakkan setelah `AsetFactory.buat()`, supaya pelanggaran aturan domain tetap menghasilkan HTTP 400, bukan 409.
3. `Halaman<T>` belum saya pakai di endpoint `/api/aset`, supaya kontrak respons `List<AsetResponse>` tidak berubah.

Satu hal yang sekarang lebih saya pahami: alur validasi di Spring Boot. `@Valid` pada `@RequestBody` di controller memicu `MethodArgumentNotValidException` sebelum service dipanggil, lalu `GlobalExceptionHandler` memetakan setiap `FieldError` ke `Map<String, String>` supaya format error tetap seragam sebagai `KesalahanApi`. Saya juga lebih paham bahwa `Collectors.groupingBy` membuat pengelompokan data lebih ringkas, dan generik `Halaman<T>` bisa dipakai ulang untuk berbagai tipe data dengan tetap _type-safe_.
