# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

Pada minggu kedua belas, endpoint REST dasar untuk pengelolaan aset ditambahkan pada `AsetController` (`POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, `DELETE /api/aset/{kode}`) dan logika aplikasi diletakkan di `AsetService` menggunakan `AsetFactory` dari modul `core` serta `InMemoryAsetRepository`. Selain itu, `GlobalExceptionHandler` ditambahkan handler untuk `AsetTidakDitemukanException` (HTTP `404`) dan `IllegalArgumentException` (HTTP `400`), serta keputusan pemetaan `AsetRequest` dicatat di `docs/asumsi.md` (`A-11`).

## Keputusan desain

`AsetController` hanya mengatur HTTP request/response dan mendelegasikan seluruh proses ke `AsetService`. Pada `AsetService.petakanAtribut()`, field `kapasitas` yang bernilai `null` pada jenis `RUANG` langsung ditolak dengan `IllegalArgumentException` sebelum dikirim ke `AsetFactory.buat()`, sedangkan field untuk `LAPTOP` dan `ALAT_LAB` diteruskan ke `AsetFactory.buat()` yang memvalidasinya. Semua respons kesalahan yang sudah ditangani pada minggu ini mengembalikan format `KesalahanApi` melalui `GlobalExceptionHandler`.

## Bukti

![Swagger UI Minggu 12](assets/swagger-minggu-12.png)

Log menjalankan Spring Boot dan pengujian `.\scripts\uji.ps1 12` disimpan di `assets/Pengujian Minggu 12.txt`.

## Kendala

Saat menjalankan `.\scripts\uji.ps1 12` pada `2026-12-29` pukul `09:38`, seluruh tes lulus berdasarkan laporan Surefire (`Minggu12AsetApiTest`: 6/6, `Minggu11DaoTest`: 10/10, 0 gagal/error/skipped; log yang ditempel di `assets/Pengujian Minggu 12.txt` hanya memuat blok `Results` modul `api`). Selain itu, berkas `minggu-aktif.txt` dari template masih bernilai `1`, sehingga pengujian dijalankan eksplisit dengan parameter `12`. Aplikasi Spring Boot juga sudah berhasil dijalankan secara lokal dan seluruh endpoint `/api/aset` tampil di Swagger UI (`http://localhost:8080/swagger-ui.html`).

## Penggunaan AI

Alat yang dipakai: Gemini
Bagian yang dibantu AI: Membantu memetakan alur minggu 12, menyusun draf awal `AsetController.java`, `AsetService.java`, handler `404`/`400` di `GlobalExceptionHandler.java`, poin `A-11` di `docs/asumsi.md`, draf `catatan/minggu-12.md`, serta melakukan pengecekan dan perapian berkas minggu 12 (koreksi catatan hasil `Minggu11DaoTest`, penghapusan screenshot `Failed to fetch` yang tidak terpakai, dan pengembalian log minggu 9–11 yang terpotong).
Prompt utama: "Cek struktur endpoint aset minggu 12, lalu bantu susun draf awal controller, service, dan error 400/404." / "sekarang cek untuk minggu 12" / "perbaiki"
Yang saya ubah atau tolak dari saran AI, dan alasannya: Kode `AsetController`, `AsetService`, dan `GlobalExceptionHandler` sudah dicek terhadap aturan minggu 12 dan laporan tes; catatan hasil `Minggu11DaoTest` dikoreksi agar sesuai laporan Surefire. Tambahkan di sini bila ada penyesuaian pribadi setelah review baris per baris atau uji coba `Execute` di Swagger UI.
Satu hal yang saya pahami lebih baik sekarang: Memisahkan validasi/error (`400` vs `404`) di service dan handler bikin alur API lebih rapi dan gampang dilacak pas dites.
