# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Pada minggu kesepuluh, saya menerapkan pola Factory di AsetFactory.java dan pola Strategy di LayananDenda.java. Di AsetFactory.buat(), pembuatan objek Ruang, Laptop, dan AlatLab disatukan dalam satu method dengan validasi jenis, jumlah atribut, angka kapasitas, dan tingkat risiko. Di LayananDenda, aturan denda diterima lewat konstruktor sehingga bisa diganti tanpa mengubah isi class tersebut. Selain itu, saya mengisi docs/asumsi.md, menambah 8 tes baru di mahasiswa/AturanMahasiswaTest.java, dan membuat laporan singkat di docs/laporan-minggu-10.md.

## Keputusan desain

Saya memakai switch expression di AsetFactory.buat() supaya pembuatan tiap jenis aset jelas dan semua input yang salah langsung melempar IllegalArgumentException. Nilai kapasitas ruang dan tingkat risiko dirapikan dengan trim(), dan tingkat risiko diubah ke huruf besar dengan Locale.ROOT sebelum diparsing ke enum TingkatRisiko.

Di LayananDenda, field AturanDenda dibuat private final dan nilai null ditolak di konstruktor. Saat hitung() dipanggil, class ini cukup meneruskannya ke aturan.hitung(aset, hariTerlambat), jadi DendaFlat, DendaProgresif, atau strategi lain saat testing bisa langsung dipakai tanpa mengubah LayananDenda.

Untuk tes di mahasiswa/AturanMahasiswaTest.java, saya mengambil kasus yang menguji keputusan di docs/asumsi.md dan varian NIM 250320572 (tarif dasar 10.000 per hari dan kuota laptop 3), seperti pinjam aset yang sama dua kali dalam sehari tanpa bentrok, aset rusak tidak bisa dipinjam, pembatalan setelah disetujui ketika aset rusak, denda flat dan progresif, input salah di factory, serta batas kuota laptop.

## Kendala

Saat menjalankan tes pertama kali, ada satu error di AturanMahasiswaTest.kuotaLaptopMengikutiVarianNim karena status peminjaman langsung dipindah dari DIAJUKAN ke DIPINJAM sehingga memicu StatusTidakSahException dari validasi minggu sembilan. Setelah saya ubah agar melewati DISETUJUI dulu baru ke DIPINJAM, semua tes di folder mahasiswa/ lulus (AturanMahasiswaTest 8 tes, BatasBentrokTest 8 tes, KeputusanMinggu09Test 5 tes). Tes gabungan minggu 1 sampai 10 lewat scripts/uji.ps1 10 juga lulus semua (59 tes).

## Penggunaan AI

**Alat yang dipakai:** Gemini

**Bagian yang dibantu AI:** `AsetFactory.buat`, `LayananDenda`, `AturanMahasiswaTest`, pembaruan `docs/asumsi.md`, draf `docs/laporan-minggu-10.md`, dan draf catatan ini.

**Prompt utama:** "Bantu saya memahami tugas minggu-10 dan bagian apa saja yang perlu dikerjakan sesuai instruksi yang ada."

**Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya menyesuaikan beberapa saran AI agar sesuai dengan kebutuhan program dan aturan tugas. Saya juga mengecek kembali kode dan tes supaya tidak ada bagian yang bertentangan dengan instruksi di `docs/minggu-10.md`, `docs/asumsi.md`, dan `mahasiswa.properties`.

**Satu hal yang saya pahami lebih baik sekarang:** Dari tes yang saya buat, saya mengetahui bahwa status peminjaman tidak boleh langsung berubah dari `DIAJUKAN` ke `DIPINJAM`. Kesalahan tersebut bisa diketahui saat tes dijalankan. Saya juga lebih memahami bahwa Strategy Pattern memudahkan penggantian aturan denda melalui konstruktor tanpa harus mengubah isi class `LayananDenda`.
