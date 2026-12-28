# Analisis Prinsip SOLID

1. Open/Closed Principle (OCP): kelas AturanDenda, DendaFlat, DendaProgresif, dan LayananDenda

Prinsip Open/Closed terlihat pada perhitungan denda keterlambatan. Perhitungan tersebut didefinisikan melalui interface AturanDenda yang memiliki metode hitung(aset, hariTerlambat). Kelas DendaFlat dan DendaProgresif mengimplementasikan interface tersebut dengan rumus yang berbeda. Kelas LayananDenda menerima AturanDenda melalui konstruktor dan hanya memanggil metode hitung tanpa mengetahui implementasi konkretnya. Apabila kelak dibutuhkan aturan denda baru, misalnya denda berdasarkan tingkat risiko alat laboratorium, pengembang cukup membuat kelas baru yang mengimplementasikan AturanDenda tanpa mengubah kode LayananDenda. 

2. Dependency Inversion Principle (DIP): kelas AsetDAO, PeminjamanDAO, JdbcAsetDAO, dan JdbcPeminjamanDAO

Prinsip Dependency Inversion terlihat pada lapisan akses data. Logika bisnis tidak bergantung langsung pada implementasi JDBC, melainkan pada abstraksi berupa interface AsetDAO dan PeminjamanDAO. Kelas JdbcAsetDAO dan JdbcPeminjamanDAO merupakan detail implementasi yang bergantung pada abstraksi tersebut. Selain itu, JdbcPeminjamanDAO menerima AsetDAO melalui konstruktor, bukan membuat objek JdbcAsetDAO sendiri, dan koneksi database disuntikkan dalam bentuk Supplier<Connection>. Teknik injeksi dependensi ini membuat modul tingkat tinggi terlepas dari modul tingkat rendah. Akibatnya, penyimpanan data dapat diganti, misalnya dari JDBC ke penyimpanan lain atau objek tiruan (mock) saat pengujian, tanpa mengubah logika bisnis.

3. Liskov Substitution Principle (LSP): kelas Aset, Ruang, Laptop, dan AlatLab

Kelas abstrak Aset menjadi induk bagi Ruang, Laptop, dan AlatLab. Ketiga subkelas mengimplementasikan metode getJenis() dan hitungDenda() sesuai kontrak induknya serta hanya menambahkan atribut khusus, seperti kapasitas pada Ruang, nomorInventaris pada Laptop, dan tingkatRisiko pada AlatLab. Karena kontraknya terjaga, kelas seperti KatalogAset, Peminjaman, dan AsetFactory dapat memperlakukan semua objek sebagai tipe Aset tanpa perlu mengetahui jenis konkretnya. Objek Laptop dapat menggantikan Aset tanpa merusak perilaku program. Pada sequence diagram, kekhususan laptop hanya muncul pada fragmen opt dengan kondisi baru.getAset() adalah Laptop, yaitu pengecekan kuota, sehingga alur utama tetap berlaku untuk semua jenis aset.

4. Single Responsibility Principle (SRP): kelas JadwalPeminjaman, KatalogAset, dan LayananDenda

Setiap kelas memiliki satu alasan untuk berubah. JadwalPeminjaman bertanggung jawab mengelola daftar peminjaman dan memvalidasi pengajuan, yaitu pengecekan data, bentrok jadwal, dan kuota laptop, sebagaimana terlihat pada sequence diagram pengajuan. KatalogAset hanya mengelola dan mencari aset, sedangkan LayananDenda hanya menghitung denda. Pemisahan ini juga tampak pada exception khusus, yaitu KuotaHabisException, PeminjamanBentrokException, dan StatusTidakSahException. Masing-masing mewakili satu jenis kegagalan sehingga penanganannya jelas. 