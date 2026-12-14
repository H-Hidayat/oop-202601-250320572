# Catatan Minggu 06: UML dan SOLID 

## 1. Tujuan dan ruang lingkup
Pada minggu keenam, saya mengerjakan pemodelan UML dan penerapan prinsip SOLID pada proyek Aset-Pinjam, yaitu sistem peminjaman aset kampus berupa ruang, laptop, dan alat laboratorium.

Pekerjaan yang dilakukan meliputi:
- Membuat Class Diagram untuk menggambarkan struktur kelas, atribut, method, dan hubungan antarkelas.
- Membuat Sequence Diagram untuk menggambarkan alur pengajuan peminjaman.
- Mengidentifikasi dan menunjukkan minimal dua prinsip SOLID pada kode program.
- Menyesuaikan diagram agar sesuai dengan implementasi program.
Ruang lingkup Sequence Diagram difokuskan pada proses pengajuan peminjaman, mulai dari pembuatan objek Peminjaman, pemeriksaan bentrok jadwal, pemeriksaan kuota laptop, hingga penyimpanan pengajuan.

## 2. Desain

### A. Class Diagram

Class Diagram dirancang untuk menggambarkan struktur program berdasarkan pembagian package dan tanggung jawab setiap kelas. Beberapa kelas utama yang digunakan adalah:
Kelas	Fungsi
Aset	Kelas abstrak yang menjadi dasar jenis aset.
Laptop, Ruang, AlatLab	Turunan kelas Aset dengan atribut khusus.
Peminjam	Menyimpan identitas peminjam.
Peminjaman	Menyimpan informasi transaksi peminjaman.
JadwalPeminjaman	Mengelola jadwal, bentrok, kuota, dan pengajuan.
KatalogAset	Mengelola daftar aset.
AsetFactory	Membuat objek berdasarkan jenis aset.
LayananDenda	Mengelola perhitungan denda menggunakan aturan yang diberikan.

Desain ini dipilih karena sistem memiliki beberapa jenis aset dengan karakteristik berbeda. Dengan pewarisan, kelas Laptop, Ruang, dan AlatLab dapat menggunakan atribut dan perilaku dasar dari Aset, sekaligus mempunyai atribut masing-masing.

Selain itu, penggunaan interface seperti AturanDenda, DapatDipinjam, AsetDAO, dan PeminjamanDAO membantu memisahkan kontrak perilaku dari implementasinya.

### B. Sequence Diagram

Sequence Diagram menggambarkan proses pengajuan peminjaman dengan empat partisipan utama:
1. Peminjam sebagai pemanggil.
2. baru : Peminjaman sebagai objek pengajuan.
3. jadwal : JadwalPeminjaman sebagai pengelola jadwal.
4. daftar : List Peminjaman sebagai tempat penyimpanan daftar peminjaman.
Alur prosesnya adalah:
1. Peminjam membuat objek Peminjaman.
2. Sistem memeriksa validitas waktu mulai dan selesai.
3. Objek pengajuan diberikan kepada JadwalPeminjaman melalui method ajukan().
4. Sistem memeriksa bentrok jadwal menggunakan bentrok().
5. Sistem memeriksa kuota laptop apabila aset yang diajukan merupakan laptop.
6. Jika seluruh pemeriksaan berhasil, pengajuan ditambahkan ke daftar peminjaman.
7. Jika terjadi bentrok atau kuota habis, sistem memberikan exception yang sesuai.
Diagram menggunakan fragmen alt untuk menunjukkan perbedaan kondisi pengajuan berhasil dan pengajuan gagal. Dengan demikian, alur normal dan penanganan kesalahan dapat terlihat dengan jelas.

## 3. Hasil

Hasil pengerjaan berupa dua diagram UML:
- Class Diagram: menggambarkan struktur kelas dan hubungan antarkelas pada sistem Aset-Pinjam.
- Sequence Diagram: menggambarkan alur pengajuan peminjaman dengan 
skenario berhasil dan bentrok.

## 4. Keputusan dan asumsi desain

Berikut keputusan yang dapat digunakan sebagai rancangan awal berdasarkan aturan bisnis dan diagram. Keputusan ini harus disesuaikan dengan implementasi kode dan tes yang benar-benar dibuat.

### A. Aturan ambigu

A-01: Batas waktu bentrok
- Pertanyaan: Apakah peminjaman 09.00–11.00 dan 11.00–13.00 pada aset yang sama termasuk bentrok?
- Keputusan: Tidak bentrok karena waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua.
- Alasan: Kedua peminjaman tidak menggunakan aset pada waktu yang bersamaan.
- Dampak ke kode: JadwalPeminjaman.bentrok().
- Tes yang membuktikan: test_jadwal_berurutan_tidak_bentrok (perlu dibuat).
A-02: Perhitungan keterlambatan
- Pertanyaan: Bagaimana denda dihitung jika terlambat 1 menit atau 25 jam?
- Keputusan: Keterlambatan sebagian hari dibulatkan ke atas. Satu menit dihitung satu hari dan 25 jam dihitung dua hari.
- Alasan: Menghindari keterlambatan sebagian hari dianggap gratis.
- Dampak ke kode: DendaFlat, DendaProgresif, dan pemanggil hitungDenda().
- Tes yang membuktikan: test_denda_keterlambatan_sebagian_hari (perlu dibuat).
A-03: Peminjaman aset yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh selama rentang waktunya tidak bentrok.
- Alasan: Penggunaan aset yang berbeda waktu tidak menyebabkan konflik jadwal.
- Dampak ke kode: JadwalPeminjaman.bentrok().
- Tes yang membuktikan: test_peminjam_dapat_meminjam_aset_dua_kali_tanpa_bentrok (perlu dibuat).
A-04: Kerusakan aset tanpa saksi
- Pertanyaan: Siapa menanggung biaya jika kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Biaya kerusakan tidak langsung dibebankan kepada peminjam tanpa bukti yang cukup.
- Alasan: Penetapan tanggung jawab harus memiliki dasar pemeriksaan.
- Dampak ke kode: Pengelolaan kondisi pada kelas Aset dan proses pengembalian.
- Tes yang membuktikan: test_kerusakan_tanpa_bukti_tidak_membebankan_biaya (perlu dibuat).
A-05: Aset rusak setelah disetujui
- Pertanyaan: Apa yang terjadi jika pengajuan sudah disetujui, tetapi aset rusak sebelum serah terima?
- Keputusan: Peminjaman dibatalkan dan aset ditandai rusak.
- Alasan: Aset yang sudah tidak layak tidak boleh diserahkan kepada peminjam.
- Dampak ke kode: Peminjaman.ubahStatus() dan Aset.setKondisi().
- Tes yang membuktikan: test_aset_rusak_sebelum_serah_terima (perlu dibuat).
A-06: Pembatalan mendadak
- Pertanyaan: Apakah pembatalan kurang dari satu jam dikenai sanksi? Bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: Tidak dikenai denda pembatalan. Status DIAJUKAN tidak dapat langsung menjadi DIBATALKAN; pembatalan dilakukan setelah disetujui.
- Alasan: Mengikuti transisi status yang ditetapkan dan tidak menambahkan mekanisme sanksi yang belum tersedia.
- Dampak ke kode: Peminjaman.ubahStatus().
- Tes yang membuktikan: test_status_diajukan_tidak_dapat_langsung_dibatalkan (perlu dibuat).
A-07: Status yang menempati jadwal dan kuota
- Pertanyaan: Apakah DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: Status DITOLAK dan DIBATALKAN tidak menempati jadwal. Status DIAJUKAN tidak dihitung dalam kuota laptop. Kuota dihitung untuk status DISETUJUI dan DIPINJAM.
- Alasan: Pengajuan yang belum disetujui belum termasuk peminjaman aktif, sedangkan pengajuan yang ditolak atau dibatalkan tidak lagi menggunakan aset.
- Dampak ke kode: JadwalPeminjaman.bentrok() dan JadwalPeminjaman.ajukan().
- Tes yang membuktikan: test_status_terminal_tidak_menempati_jadwal dan test_diajukan_tidak_dihitung_dalam_kuota (perlu dibuat).

### B. Asumsi lain

A-08: Pemilihan strategi denda
- Pertanyaan: Bagaimana sistem mendukung perbedaan perhitungan denda?
- Keputusan: Menggunakan interface AturanDenda dengan dua implementasi, yaitu DendaFlat dan DendaProgresif.
- Alasan: Metode perhitungan denda dapat diganti tanpa mengubah layanan utama.
- Dampak ke kode: AturanDenda, DendaFlat, DendaProgresif, dan LayananDenda.
- Tes yang membuktikan: Tes perhitungan masing-masing strategi denda (perlu disesuaikan dengan tes yang dibuat).


## 5. Kendala dan solusi

Kendala yang dihadapi selama pengerjaan adalah menentukan hubungan antarkelas agar tidak hanya terlihat benar dalam diagram, tetapi juga sesuai dengan kode program. Selain itu, proses pengajuan peminjaman memiliki beberapa kondisi yang harus diperiksa, seperti validitas waktu, bentrok jadwal, dan kuota laptop. Solusi yang dilakukan adalah membagi tanggung jawab ke dalam kelas masing-masing. Pemeriksaan jadwal ditempatkan pada JadwalPeminjaman, sedangkan perubahan status ditempatkan pada Peminjaman. Penggunaan interface juga membantu memisahkan aturan dari implementasinya.

## 6. Refleksi

Jika mengulang pengerjaan ini, saya akan membuat rancangan hubungan antarkelas dan menentukan tanggung jawab setiap kelas sejak awal sebelum membuat diagram. Saya juga akan menambahkan pengujian untuk setiap aturan bisnis yang ambigu agar keputusan desain tidak hanya terdokumentasi, tetapi benar-benar dibuktikan melalui kode program.

## Kuis Tanpa AI 

1. Perbedaan Aggregation dan Composition
Aggregation dan Composition merupakan hubungan antara dua kelas dalam pemrograman berorientasi objek (OOP). Perbedaannya terletak pada ketergantungan antara objek yang satu dengan objek lainnya. Aggregation adalah hubungan ketika suatu objek memiliki atau menggunakan objek lain, tetapi kedua objek tersebut tetap bisa berdiri sendiri. Artinya, jika objek utama dihapus, objek yang dimilikinya masih bisa tetap ada. Composition adalah hubungan ketika suatu objek memiliki objek lain yang keberadaannya sangat bergantung pada objek utama. Jika objek utama dihapus, objek yang menjadi bagiannya juga ikut dihapus. 
OCP (Open-Closed Principle) adalah prinsip yang menyatakan bahwa sebuah kelas sebaiknya terbuka untuk dikembangkan, tetapi tertutup untuk diubah secara langsung. Maksudnya, ketika kita ingin menambahkan fitur baru, kita tidak perlu mengubah kode lama yang sudah berjalan dengan baik. Kita cukup menambahkan kelas atau fungsi baru sesuai kebutuhan. Dengan demikian, pengembangan program menjadi lebih mudah karena risiko merusak fitur yang sudah ada dapat dikurangi. Selain itu, kode menjadi lebih mudah dirawat dan dikembangkan di kemudian hari.
3. Mengapa DIP Meningkatkan Testability?
DIP (Dependency Inversion Principle) adalah prinsip yang menyatakan bahwa kelas sebaiknya bergantung pada abstraksi, seperti interface, bukan langsung bergantung pada kelas tertentu. Dengan cara ini, suatu kelas tidak terlalu terikat pada satu implementasi saja. Contohnya, jika sebuah kelas menggunakan interface untuk mengakses database, kita dapat mengganti database asli dengan database sederhana atau objek tiruan (mock object) ketika melakukan pengujian. Hal ini membuat pengujian lebih mudah karena kita dapat menguji suatu kelas tanpa harus selalu menggunakan komponen aslinya.

## Penggunaan AI

**Alat yang dipakai:** ChatGPT (GPT-6).

**Bagian yang dibantu AI:**

- Pemahaman perintah tugas minggu-06.
- Membantu menganalisis diagram yang saya buat.

**Prompt utama:**

- Berdasarkan gambar tersebut, apakah terdapat kekurangan atau sesuatu yang harus diperbaiki?

**Yang saya ubah atau tolak dari saran AI, dan alasannya:**

Saya tidak langsung menggunakan seluruh saran AI. Beberapa keputusan desain dan nama pengujian masih perlu disesuaikan dengan aturan bisnis serta implementasi kode yang sebenarnya. Saya juga tidak menjadikan nama tes yang disarankan AI sebagai bukti pengujian sebelum memastikan tes tersebut benar-benar tersedia dan berhasil dijalankan. Hal ini dilakukan agar dokumentasi tetap sesuai dengan program yang saya buat.

**Satu hal yang saya pahami lebih baik sekarang:**

Saya lebih memahami hubungan antara UML dan kode program. Class Diagram digunakan untuk menggambarkan struktur kelas, sedangkan Sequence Diagram menjelaskan urutan interaksi antarobjek. Saya juga memahami bahwa prinsip SOLID membantu membagi tanggung jawab kelas dan membuat program lebih mudah dikembangkan serta diuji.