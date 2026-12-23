# Changelog — Nota Kasir Pro

Catatan lengkap perkembangan dan pembaruan aplikasi **Nota Kasir Pro** dari awal pembuatan hingga versi terbaru.

---

## [v1.9.24] — Pembaruan Aplikasi (2026-12-23)
- feat(notification): add quick settings tiles and 1-tap notification actions

---

## [v1.9.23] — Pembaruan Aplikasi (2026-12-19)
- feat(notification): upgrade quick notification to top priority silent channel

---

## [v1.9.22] — Pembaruan Aplikasi (2026-12-18)
- build: upgrade Gradle, AGP, Kotlin, and dependencies
- feat(app): release v1.9.22 with performance optimizations

---

## [v1.9.21] — Kategori Murni Kata Pertama & Ringkasan Panel Spiral (2026-12-17)
- **Kategorisasi Murni Kata Pertama Nama Produk**: Menghapus pencocokan aturan kata kunci agar kata di tengah atau belakang nama produk tidak salah membelokkan kategori (misalnya *Tingwe Samsu Filter 10k* masuk ke **Tingwe**, sedangkan *Filter Reguler* masuk ke **Filter**).
- **Sinkronisasi Penuh Master Produk & Form Produk**: Kategori di **Master Produk** selalu diturunkan dan diperbarui otomatis dari kata pertama saat produk disimpan, diimpor, maupun saat aplikasi dibuka, lengkap dengan pratinjau kategori otomatis di formulir produk serta penyederhanaan halaman **Kategori Nota Otomatis**.
- **Footer Nama & Versi Tetap di Semua Halaman Panel**: Menambahkan bilah footer tetap **Nota Kasir Pro • v1.9.21 • 100% Offline** di bagian paling bawah seluruh 13 halaman panel buku catatan spiral.
- **Kartu Ringkasan Hari Ini & Total Data di Panel**: Mengisi ruang kosong di halaman **Daftar Menu** dan **Pengaturan Aplikasi** dengan kartu real-time **Omzet Lunas Hari Ini**, **Tagihan Hari Ini**, jumlah nota hari ini, serta total **Nota**, **Produk**, dan **Pelanggan**.

---

## [v1.9.20] — Kategori Otomatis Nama Depan Barang & Tanpa Prioritas (2026-12-17)
- **Kategori Otomatis dari Nama Depan Barang & Kata Kunci Tanpa Prioritas**: Pencocokan kategori barang kini mengecek aturan kata kunci alias terlebih dahulu lalu otomatis mengambil kata pertama dari nama barang tanpa bergantung pada urutan prioritas (`#1`/`#2`).
- **Multi-Kategori dalam Satu Nota untuk Omzet Terpisah**: Satu nota campuran dapat menampilkan beberapa badge kategori sekaligus di kartu **Riwayat Nota** dan rincian **Kategori Nota** di **Detail Nota**, sementara perhitungan omzet dan tagihan tetap dipisah per item ke tiap kategorinya masing-masing.
- **Sinkronisasi Otomatis Master Produk & Bersihkan Data Lama**: Kategori di **Master Produk** otomatis diperbarui mengikuti nama depan barang atau aturan kata kunci (termasuk membersihkan kata kunci bawaan lama pada aturan `Umum` yang sempat menyedot item), dan kategori barang baru otomatis terisi saat disimpan.
- **Tampilan Baru Halaman Kategori Nota & Aturan**: Menghapus nomor urut prioritas `#1/#2` dan tombol panah naik/turun, serta menambahkan bagian **Semua Kategori Nota** yang menampilkan seluruh kategori terdeteksi otomatis agar mudah diketuk untuk menambah alias kata kunci.

---

## [v1.9.19] — Pemisahan Omzet per Kategori Barang (2026-12-17)
- **Omzet & Tagihan Terpisah per Item Barang**: Menambahkan pemecahan kategori hingga level tiap item dalam nota (`NotaCategoryBreakdown`) untuk **Ringkasan Keuangan**, pill kategori, dan **Grafik Penjualan Bulanan** agar nota yang berisi barang campuran (misalnya Tembakau, Papir, dan Filter sekaligus) menyumbang nominal tepat ke kategorinya masing-masing tanpa tercampur.
- **Prioritas Master Produk lalu Kata Kunci**: Kategori tiap item dibaca secara dinamis dari **Master Produk** terlebih dahulu sebelum mencocokkan **Aturan Kata Kunci**, sekaligus mencegah produk baru yang otomatis tercatat mewarisi kategori dari item lain di nota yang sama.
- **Filter & Kartu Riwayat Multi-Kategori**: Saat memilih filter satu kategori, **Riwayat Nota** tetap menampilkan seluruh nota terkait lengkap dengan badge multi-kategori dan label porsi rupiah kategori tersebut, sementara **Total Omzet Lunas** dan **Total Tagihan** menghitung khusus subtotal item kategori yang dipilih.

---

## [v1.9.18] — Pembaruan Aplikasi (2026-12-17)
- feat(nota): add decimal quantity and quick fraction chips support

---

## [v1.9.17] — Input Jumlah Desimal & Chip Cepat Pecahan (2026-12-17)
- **Input Desimal di Buat Nota & Progres Pesanan**: Kolom **Jumlah (Qty)** barang pada formulir Buat Nota (baik di aplikasi utama maupun panel melayang) serta dialog **Progres Pesanan** kini mendukung angka pecahan seperti `1,5`, `1,25`, atau `0,5` dengan konversi otomatis titik (`.`) ke koma (`,`).
- **Chip Cepat Pecahan & Stepper Ramah Desimal**: Menambahkan barisan chip cepat (`0,25`, `0,5`, `0,75`, `+0,25`, `+0,5`) dan preset setengah/pecahan di progres pesanan, serta menyempurnakan tombol stepper `+` / `-` agar tetap halus saat mengurangi jumlah pecahan.
- **Format Koma Indonesia & Pembulatan Akurat**: Menyeragamkan tampilan jumlah desimal bergaya Indonesia (`1,5`, `1,25`, tanpa `,0` untuk bilangan bulat) di kartu daftar barang, Riwayat Nota, Ambil Nota, Detail Nota, teks salin WhatsApp, progres pesanan, hingga gambar struk HD, sekaligus memperbaiki pembulatan perhitungan subtotal barang.

---

## [v1.9.16] — Saran Produk Langganan Pelanggan & Fokus Cepat Buat Nota (2026-12-16)
- **Saran Produk Langganan Otomatis**: Saat mengetik atau memilih nama pelanggan di **Buat Nota** (termasuk di panel melayang pintasan & notifikasi), produk yang biasa dibeli pelanggan langsung tampil sebagai barisan chip cepat di **Daftar Barang** sekaligus di urutan teratas dropdown kolom **Nama Barang**.
- **Prioritas Frekuensi & Harga Terakhir Pelanggan**: Saran diurutkan dari produk yang paling sering dibeli lalu transaksi terbaru, dan otomatis mengisi harga serta satuan dari transaksi terakhir pelanggan tersebut (dengan cadangan dari Master Produk bila kosong).
- **Fokus Kursor Awal di Nama Pelanggan**: Membuka formulir **Buat Nota Baru** kini langsung menempatkan kursor di kolom **Nama Pelanggan** agar alur input mengalir cepat dari pelanggan ke daftar barang langganan.
- **Penyempurnaan Workflow Rilis**: Membersihkan log verifikasi sidik jari SHA-256 pada workflow rilis otomatis agar hanya menampilkan sertifikat APK final yang ditandatangani.

---

## [v1.9.15] — Pembaruan Aplikasi (2026-12-16)
- ci: fix apksigner path resolution in workflows
- ci: optimize Android build workflows and artifacts

---

## [v1.9.14] — Pembaruan Aplikasi (2026-12-16)
- feat(ui): add customer and product editor pages to notebook

---

## [v1.9.13] — Pembaruan Aplikasi (2026-12-15)
- feat(shortcuts): add quick overlay activity and app shortcuts support

---

## [v1.9.12] — Panel Melayang Pintasan & Ambil Nota Terkelompok (2026-12-15)
- **Pintasan Tahan Ikon Aplikasi & Notifikasi Drawer Mandiri**: Menahan ikon aplikasi (**Buat Nota Baru** & **Ambil Nota Cepat**) maupun mengetuk aksi di bar notifikasi kini langsung membuka panel melayang transparan di atas layar aktif tanpa memunculkan halaman utama aplikasi di belakangnya, dilengkapi sinkronisasi pintasan otomatis saat aplikasi dibuka.
- **Simpan Terjamin Langsung ke Home Screen**: Menyelesaikan penyimpanan nota ke database lokal dan cadangan secara aman terlebih dahulu sebelum langsung menutup panel kembali ke Home Screen.
- **Ambil Nota Terkelompok & Pratinjau Struk dalam Panel**: Kolom pencarian dan chip pengelompokan (**Tanggal** sebagai default, **Pelanggan**, dan **Produk** dengan nota multi-barang tampil di setiap kelompok produknya) terkunci tetap di atas saat digulir, serta mengetuk kartu nota langsung membuka pratinjau struk di dalam panel melayang.

---

## [v1.9.11] — Panel Geser Dark Spiral Notebook & Efek 3D Balik Halaman (2026-12-15)
- **Dark Spiral Notebook Drawer**: Mengubah tampilan panel geser samping menjadi buku catatan spiral gelap lengkap dengan ring kawat spiral metalik di sisi kiri, garis kertas catatan tipis, dan tumpukan tepi kertas.
- **Efek 3D Membalik Halaman di Semua Menu Pengaturan**: Membuka Pengaturan Aplikasi beserta seluruh sub-menu pengaturan (Profil Bisnis, Database & Katalog, Tampilan & Gaya, Data & Cadangan, Perangkat & Aplikasi, serta Tentang Aplikasi) kini menggunakan animasi 3D membalik halaman kertas ke kiri bertumpu pada spiral.
- **Tombol Kembali di Setiap Halaman**: Menyediakan tombol Kembali di header setiap sub-halaman notebook serta dukungan tombol Back perangkat untuk membalik halaman kembali ke halaman sebelumnya.

---

## [v1.9.10] — Pembaruan Aplikasi (2026-12-15)
- feat(ui): relocate search bar below category chips and auto-hide monthly sales chart when closed

---

## [v1.9.9] — Pembaruan Aplikasi (2026-12-15)
- ci: fix unclosed conditional in auto-release workflow

---

## [v1.9.8] — Pembaruan Aplikasi (2026-12-15)
- refactor(package): migrate application ID and package name to `com.ekofebri.nota`

---

## [v1.9.7] — Pembaruan Aplikasi (2026-12-15)
- refactor(update): disable automatic update check on startup

---

## [v1.9.6] — Pembaruan Aplikasi (2026-12-15)
- feat(ui): add category sales charts and collapsible settings

---

## [v1.9.5] — Grafik Bulanan per Kategori, Pengaturan Lipat & UI Ringkas (2026-12-14)
- **Grafik Penjualan Bulanan per Kategori**: Memperluas kartu Grafik Penjualan Bulanan dengan mode multi-batang dan multi-garis untuk setiap kategori nota, dilengkapi chip pemilih kategori (**Semua Kategori**, **Total**, dan tiap kategori), serta rincian omzet & kontribusi persentase per kategori.
- **Pill Versi & Ringkasan Keuangan Proporsional**: Menampilkan versi aplikasi aktif di pojok kanan atas bar utama serta merapikan ukuran teks, jarak, dan pembatas kartu Ringkasan Keuangan agar lebih ringkas.
- **Sub-Kategori Lipat di Pengaturan**: Mengelompokkan menu di jendela Pengaturan ke dalam 4 kartu sub-kategori lipat (*accordion*) dengan ringkasan status aktif serta tombol **Buka Semua / Tutup Semua**.

---

## [v1.9.4] — Panel Menu Mengambang, Batch Edit Produk & Kategori Nota (2026-12-14)
- **Panel Menu Samping Mengambang**: Memindahkan pintasan Notifikasi Pintas, Pelanggan, Produk, dan Pengaturan ke dalam panel menu mengambang yang ringkas menyesuaikan ukuran isi saat mengetuk logo **Nota Kasir PRO** di pojok kiri atas.
- **Batch Edit Master Produk**: Menambahkan fitur seleksi multi-item untuk mengubah **Kategori** maupun **Satuan** produk secara massal langsung dari layar Master Produk.
- **Kategori Nota & Ringkasan Omzet**: Menambahkan dukungan kategori nota otomatis dan ringkasan omzet per kategori.

---

## [v1.9.3] — Pembaruan Aplikasi (2026-12-03)
- feat(models): support partial completion for nota items

---

## [v1.9.2] — Gaya Font Kustom, Unduh Font Web & Catatan di Riwayat Nota (2026-12-03)
- **Gaya Font Aplikasi & Unduh Font dari Web**: Menambahkan menu **Pengaturan > Gaya Font Aplikasi** dengan pratinjau langsung, 8 pilihan font bawaan (**Default Sistem**, **Plus Jakarta Sans**, **Poppins**, **Inter**, **Montserrat**, **Roboto Mono**, **JetBrains Mono**, dan **Playfair Display**), katalog Google Fonts siap unduh 1-ketuk, serta kolom pengunduhan langsung via nama Google Font atau URL file `.ttf`/`.otf` yang tersimpan offline di perangkat.
- **Catatan Tambahan di Riwayat Nota**: Catatan tambahan transaksi kini tampil langsung di kartu **Riwayat Nota** pada halaman utama (dan pada daftar **Ambil Nota**) apabila nota memiliki catatan.

---

## [v1.9.1] — Notifikasi Pintas Kasir & Konfirmasi Hapus (2026-11-30)
- **Notifikasi Pintas (`NotificationActionService`)**: Menambahkan pintasan cepat di bar notifikasi untuk langsung membuka **+ Buat Nota** atau **Ambil Nota** (cari nota tersimpan, kirim gambar struk HD langsung ke WhatsApp Business, atau salin teks nota ke clipboard) dengan toggle cepat di bar atas serta menu **Pengaturan > Notifikasi Pintas** dan tombol **Matikan** langsung dari notifikasi.
- **Konfirmasi Aman Sebelum Hapus**: Menambahkan dialog konfirmasi sebelum menghapus nota di **Detail Nota** maupun menghapus item barang di formulir **Buat / Edit Nota** untuk mencegah penghapusan tidak sengaja.

---

## [v1.9.0] — Grafik Penjualan Bulanan, Storage Aman & Perbaikan UI (2026-11-29)
- **Grafik Ringkasan Penjualan Bulanan (Vico)**: Menambahkan kartu grafik penjualan bulanan di halaman utama yang dapat dibuka dan ditutup (*expand/collapse*) kapan saja, lengkap dengan pilihan **Grafik Batang** maupun **Grafik Garis**, rentang **6 Bln** / **12 Bln**, serta ringkasan total, rata-rata per bulan, dan bulan tertinggi.
- **Perizinan Storage Aman & Scoped Storage**: Menghapus deklarasi `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` serta seluruh akses path mentah `/storage/emulated/0` dan direktori publik; cadangan kini murni memakai **Storage Access Framework (SAF)** & penyimpanan aplikasi, pemilihan foto memakai **Photo Picker**, dan simpan gambar nota memakai **MediaStore** (Android 10+) serta penyimpanan khusus aplikasi.
- **Perbaikan Tampilan Kotak Jumlah (Qty)**: Mengganti field input `Jumlah (Qty)` pada formulir Buat/Edit Nota menjadi input ringkas rata tengah dengan ruang lebih lega sehingga angka beberapa digit tampil penuh tanpa terpotong.
- **Perapian Menu Profil Bisnis**: Menghapus entri **Profil Bisnis** yang ganda di halaman Pengaturan agar tersaji ringkas melalui satu kartu profil utama di bagian atas.

---

## [v1.8.9] — Tombol Simpan Dinamis Anti-Ketutup Keyboard (2026-11-29)
- **Tombol Simpan Dinamis & Pinned di Atas Keyboard**: Memperbaiki formulir **Tambah / Edit Produk** (`ProductFormDialog`) dan **Tambah / Edit Pelanggan** (`CustomerFormDialog`) menjadi *floating window* responsif dengan header tetap, area isi form yang dapat digulir bebas, serta bar tombol **Batal & Simpan** yang selalu menempel tepat di atas keyboard saat keyboard terbuka.
- **Penyesuaian Inset Keyboard Otomatis**: Memperbarui `FloatingWindowOverlay` menggunakan `WindowInsets.systemBars.union(WindowInsets.ime)` dengan margin dinamis saat keyboard aktif agar jendela form, **Buat Nota**, maupun **Profil Bisnis** tidak pernah tertutup keyboard.

---

## [v1.8.8] — Total Omzet Presisi Mengikuti Filter (2026-11-28)
- **Total Omzet & Tagihan Dinamis Berdasarkan Filter**: Angka omzet dan piutang tagihan pada kartu Ringkasan Keuangan kini secara konsisten dan presisi menghitung total sesuai filter periode yang dipilih (Harian menghitung transaksi hari bersangkutan, Bulanan menghitung bulan berjalan/terpilih, Tahunan menghitung tahun berjalan, dan All Time untuk seluruh waktu).
- **Label & Badge Periode Real-Time**: Label angka otomatis berganti secara jelas (*Omzet Hari Ini*, *Omzet Kemarin*, *Omzet Bulan Ini*, *Omzet Tahun Ini*) disertai badge indikator periode dan metode bayar aktif di sudut kartu.
- **Parser Tanggal Multi-Format & Fallback Timestamp**: Menggunakan parser tanggal tangguh dengan dukungan beragam format lokal/internasional dan fallback ID nota untuk memastikan tidak ada nota transaksi yang terlewat dalam filter periode.

---

## [v1.8.7] — Ringkasan Keuangan & Statistik 3 Kolom Sinkron (2026-11-28)
- **Desain Baru Kartu Ringkasan Keuangan**: Menggabungkan metrik keuangan (**Total Omzet Lunas** & **Total Tagihan**) dengan 3 kolom statistik aktivitas berdesain modern dan pemisah tipis.
- **3 Kolom Statistik Sejajar**: Menampilkan angka jumlah **Nota Dibuat** (biru), **Sudah Diambil** (hijau), dan **Sudah Lunas** (kuning) secara elegan tanpa ikon yang memenuhi kartu.
- **Sinkronisasi Penuh dengan Periode & Filter**: Ketiga statistik selalu tersinkronisasi otomatis dengan pilihan periode aktif (*Harian*, *Bulanan*, *Tahunan*, *All Time*) dan kata kunci pencarian.
- **Filter Cepat 1-Sentuh**: Mengetuk salah satu dari 3 kolom statistik langsung memfilter status daftar nota di bawahnya (*Semua*, *Sudah Diambil*, *Lunas*).

---

## [v1.8.6] — Auto-Simpan Kontak Pelanggan dari Nota (2026-11-28)
- **Auto-Simpan Kontak Pelanggan**: Setiap kali membuat atau mengedit nota transaksi, kontak pelanggan (nama, nomor telepon, dan alamat) otomatis tersimpan ke **Database Kontak Pelanggan** jika belum terdaftar.
- **Pembaruan Otomatis Kontak Tersimpan**: Jika nama pelanggan sudah ada di database namun nomor HP atau alamatnya masih kosong dan di nota diisi, data kontak pelanggan tersebut otomatis dilengkapi.
- **Sinkronisasi Otomatis & Tombol Impor dari Nota**: Saat aplikasi dibuka, seluruh kontak unik dari riwayat nota otomatis disinkronkan ke database pelanggan. Di jendela **Database Pelanggan** juga ditambahkan tombol cepat **Impor** untuk menarik kontak dari seluruh transaksi sebelumnya.

---

## [v1.8.5] — Jendela Floating Buat Nota & Database (2026-11-28)
- **Jendela Floating Buat & Edit Nota**: Formulir **Buat Nota Baru**, **Edit Nota**, dan **Preview Struk** kini tampil sebagai jendela melayang (*floating window*) modern berborder gradien dengan animasi spring halus di atas layar utama.
- **Jendela Floating Database Produk & Pelanggan**: Menu **Database Master Produk** dan **Database Kontak Pelanggan** (termasuk saat dipilih sebagai picker di form buat nota maupun dibuka dari beranda atau pengaturan) kini hadir dengan desain *floating window* futuristik yang seragam.
- **Akses Cepat Database Pelanggan**: Menambahkan tombol pintas Database Pelanggan di header beranda serta menu **Database Kontak Pelanggan** di halaman **Pengaturan**.

---

## [v1.8.4] — Pembaruan Aplikasi (2026-11-28)
- feat: tampilan futuristik (tema, border gradien, glow, splash)

---

## [v1.8.3] — Pembaruan Aplikasi (2026-11-28)
- feat: saran kategori tersimpan saat mengetik di form produk

---

## [v1.8.2] — Pembaruan Aplikasi (2026-11-28)
- fix: backup via SAF, persempit izin storage dan FileProvider

---

## [v1.8.1] — Auto-Add Produk Baru ke Database Master (2026-11-27)
- **Auto-Tambah Produk ke Database**: Saat Anda mengisi atau mengetik nama produk baru pada formulir pembuatan nota yang belum terdaftar di database, sistem kini secara otomatis menyimpan produk tersebut ke master database produk agar tersimpan permanen dan dapat digunakan kembali di masa mendatang.

---

## [v1.8.0] — Database Master Produk & Optimasi Kecepatan Ketik (2026-11-27)
- **Database Master Produk / Barang**: Menambahkan tabel lokal `products` di Room Database (versi 3, migrasi non-destruktif `MIGRATION_2_3`), lengkap dengan manajemen CRUD (tambah barang, edit harga/satuan/kategori/kode, dan hapus barang).
- **Fitur Impor dari Riwayat Nota**: Fitur otomatis mengekstrak semua barang unik dari nota-nota sebelumnya langsung ke dalam Master Database Produk dengan satu klik.
- **Pilih Produk Langsung**: Penambahan tombol `Pilih Master` pada form pembuatan nota untuk memilih barang langsung dari database produk dengan auto-fill nama, satuan, dan harga jual standar.
- **Optimasi Kecepatan Mengetik (Bebas Lag)**: Memperbaiki penanganan `BringIntoViewRequester` dan isolasi recomposition menggunakan `derivedStateOf` pada kalkulasi total/subtotal, sehingga pengetikan nama pelanggan dan nama barang berjalan mulus tanpa jeda/stutter.
- **Dukungan Backup & Restore**: Data master produk kini otomatis disertakan dalam file cadangan JSON dan file ZIP.

---

## [v1.7.7] — Pembaruan Aplikasi (2026-11-27)
- build(deps): update GitHub Actions to latest versions

---

## [v1.7.6] — Pembaruan Aplikasi (2026-11-27)
- ci: sanitize signing credentials in auto-release

---

## [v1.7.5] — Optimasi Kode & Penyempurnaan Aplikasi
- **Pembaruan Ikon & Navigasi**: Memperbarui penggunaan ikon ke varian `Icons.AutoMirrored` dan membersihkan variabel/parameter navigasi yang tidak terpakai pada `NotaApp`, `CreateNotaScreen`, dan `UpdateDialog`.
- **Null-Safety Generator Struk**: Menghapus assertion `!!` pada pembacaan URI gambar QRIS di `ReceiptBitmapGenerator` agar rendering struk lebih aman dan bebas warning compiler.

---

## [v1.7.4] — Pengaturan Floating Window & Animasi
- **Tampilan Floating Window Pengaturan**: Halaman **Pengaturan** kini tampil sebagai jendela melayang (*floating window*) modern dengan sudut membulat, efek bayangan, dan latar beranda yang diredupkan secara elegan.
- **Animasi Halus Buka & Tutup**: Menambahkan animasi spring pop-in halus (*scale + slide + fade scrim*) saat jendela Pengaturan muncul maupun ditutup, mendukung ketuk luar jendela dan tombol kembali sistem.

---

## [v1.7.3] — Toggle Lunas / Belum Lunas di Menu Riwayat Nota
- **Toggle Status Pembayaran di Menu Kartu**: Menambahkan menu cepat **Tandai Sudah Lunas / Tandai Belum Lunas** langsung pada tombol **Menu (⋮)** di setiap kartu **Riwayat Nota**, sehingga status transaksi dan **Ringkasan Keuangan** langsung terupdate instan tanpa harus membuka halaman Detail Nota.

---

## [v1.7.2] — Auto Build Release APK & Auto Changelog / What's New
- **GitHub Actions Auto-Release APK**: Menambahkan workflow `.github/workflows/auto-release.yml` untuk otomatis membuild APK release (`Nota-Kasir-Pro-vX.Y.Z.apk`) dan menerbitkannya ke **GitHub Releases** setiap kali ada push ke branch `main`/`master` atau dijalankan manual lewat `workflow_dispatch`.
- **Auto-Changelog & Auto-What's New**: Menambahkan skrip `scripts/auto_release_notes.py` untuk otomatis menaikkan versi (jika tag versi sudah ada), mencatat poin perubahan dari git commit ke **`changelog.md`**, serta menyuntikkan pembaruan ke **`app/src/main/assets/whatsnew.json`**.
- **In-App What's New Dinamis**: Halaman **Catatan Pembaruan (What's New)** di Pengaturan kini membaca langsung dari `assets/whatsnew.json`, sehingga setiap rilis otomatis dari GitHub langsung memuat riwayat pembaruan terbaru di dalam aplikasi.
- **Dukungan Signing Upload Key Opsional via GitHub Secrets**: Workflow otomatis menggunakan fallback `debug.keystore` atau memakai upload key (`my-upload-key.jks`) bila secrets `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, dan `SIGNING_KEY_PASSWORD` diisi di GitHub.

---

## [v1.7.1] — Menu & Checklist Pesanan Sudah Diambil
- **Menu & Toggle Pengambilan di Riwayat Nota**: Setiap kartu pada **Riwayat Nota** kini memiliki toggle checklist cepat (**Sudah Diambil / Belum Diambil**) serta tombol **Menu (⋮)** untuk mengubah status pengambilan, membuka checklist item pesanan, atau membuka detail struk.
- **Status Pengambilan di Detail Nota**: Menambahkan kontrol status pengambilan pesanan di halaman **Detail Nota** yang tersinkron langsung dengan Riwayat Nota.
- **Filter & Pencarian Status Pengambilan**: Menambahkan filter **Belum Diambil** dan **Sudah Diambil** di baris filter status beranda serta dukungan kata kunci pencarian `sudah diambil` / `belum diambil`.
- **Migrasi Database Aman (Room v2) & Auto-Backup**: Penambahan kolom `isPickedUp` dilengkapi migrasi database otomatis tanpa menghapus data transaksi lama, dan tersimpan penuh di backup ZIP/JSON.

---

## [v1.7.0] — Default Tampilan Awal Beranda
- **Pengaturan Default Tampilan Riwayat**: Menambahkan menu **Tampilan Beranda** di halaman **Pengaturan** untuk memilih tampilan awal otomatis saat aplikasi dibuka (`Harian`, `Bulanan`, `Tahunan`, atau `All Time`).
- **Sinkronisasi Otomatis**: Pilihan tersimpan permanen di preferensi perangkat (`SharedPreferences`) dan langsung diterapkan ke filter beranda serta Ringkasan Keuangan.

---

## [v1.6.9] — Checklist Pesanan Sudah Dibuat
- **Checklist Status Pesanan per Item**: Di bagian **Riwayat Nota** (dan halaman **Detail Nota**), kini tersedia checklist per item pesanan untuk menandai mana pesanan yang **Sudah Dibuat** dan mana yang **Belum**.
- **Badge Progres pada Kartu Nota**: Setiap kartu riwayat menampilkan ringkasan progres (contoh: `Pesanan 0/3`, `Pesanan 1/3`, hingga `Dibuat 3/3`), lengkap dengan tombol cepat **Tandai Semua / Reset Belum**.
- **Kompatibel Data Lama & Backup**: Status `isDone` tersimpan otomatis di database lokal Room dan ikut tercadangkan di Auto-Backup ZIP/JSON tanpa mengganggu data lama maupun tampilan gambar struk pelanggan.

---

## [v1.6.8] — Header Compact & Fitur Pencarian Cepat
- **Pencarian Pelanggan, Barang & Nota**: Kolom pencarian multi-kata di layar utama untuk memfilter riwayat berdasarkan nama pelanggan, barang yang dibeli, kode nota (`INV-...`), nomor HP, alamat, label pelanggan, catatan, tanggal, dan metode pembayaran.
- **Ringkasan Otomatis & Item Terbeli**: Saat mencari nama pelanggan, kartu riwayat menampilkan daftar barang yang dibeli hingga 3 baris (lengkap dengan jumlah/satuannya) dan Ringkasan Keuangan otomatis menghitung total omzet lunas & tagihan hasil pencarian.
- **Tampilan Header & Ringkasan Lebih Compact**: Menghilangkan jarak kosong berlebih di atas layar (double window insets pada nested Scaffold), merampingkan bar atas menjadi `48dp`, serta merapatkan kartu Ringkasan Keuangan dan baris filter agar lebih banyak riwayat nota terlihat dalam satu layar.

---

## [v1.6.7] — Filter Periode Geser & Update 100% In-App
- **Filter Periode Geser Maju / Mundur**: Filter `Harian`, `Bulanan`, dan `Tahunan` dilengkapi bar periode dengan tombol panah `<` / `>`, ketuk untuk `Reset` ke periode berjalan, serta gestur geser kiri/kanan untuk berpindah antar periode (*Hari Ini / Kemarin / Besok*, *Bulan Kemarin*, *Tahun Kemarin*).
- **Update 100% In-App (Unduh hingga Instal)**: Seluruh alur pembaruan berjalan langsung di dalam aplikasi—cek rilis GitHub, unduh APK dengan progres animasi & ukuran MB (aman disembunyikan ke banner beranda dan bisa dibatalkan), panduan izin instalasi (*Instal apl yang tidak dikenal*), pemasangan 1-ketuk, dan pembersihan file sementara otomatis.

---

## [v1.6.6] — Ikon Pembayaran, Filter Bayar & Header Fixed
- **Ikon & Filter Jenis Pembayaran**: Ikon kartu pada riwayat nota kini menampilkan kategori metode bayar (**Tunai**, **Transfer**, **QRIS**, **E-Wallet**) dengan warna status transaksi, ditambah baris filter cepat jenis pembayaran di layar utama.
- **Ringkasan Omzet & Filter Fixed**: Bagian Header, Ringkasan Keuangan, seluruh baris filter, dan judul Riwayat Nota dibuat tetap (*sticky/fixed*) di atas saat daftar riwayat nota digulir.
- **Auto-Cek Pembaruan Saat App Dibuka**: Pengecekan rilis terbaru dari GitHub berjalan otomatis di latar belakang tepat saat aplikasi pertama kali dibuka (dengan retry otomatis jika koneksi baru siap).

---

## [v1.6.5] — Perhitungan Omzet dari Subtotal Murni
- **Omzet Murni Subtotal Barang**: Perhitungan **Total Omzet Lunas** dan **Total Tagihan** pada Ringkasan Keuangan kini menghitung Subtotal murni item/barang saja—biaya ongkir dan diskon tidak lagi memengaruhi angka omzet.

---

## [v1.6.4] — Animasi Unduh APK, Bebas Ongkir & Penataan Satuan
- **Animasi Progres Unduh & Auto-Cleanup**: Bar progres unduhan APK real-time lengkap dengan persentase & MB, dialog siap instal, dan pembersihan APK lama otomatis.
- **Ringkasan Keuangan Bebas Ongkir**: Pemisahan biaya pengiriman (ongkir) dari perhitungan omzet agar laporan pendapatan penjualan lebih akurat.
- **Penataan Pilihan Satuan Barang**: Perbaikan tata letak tombol hapus pada chip satuan barang saat membuat/mengedit nota agar tidak tertekan secara tidak sengaja.

---

## Rilis Awal hingga v1.6.3 — Pondasi Nota Kasir Pro Edition
- **Pembuatan & Manajemen Nota Cepat**: Form pembuatan/edit nota lengkap dengan detail pelanggan, daftar barang dinamis (qty, satuan, harga), diskon, ongkir, pajak, DP/titipan, catatan, metode pembayaran (Tunai, Transfer Bank, QRIS, E-Wallet), serta status **Lunas** / **Tagihan**.
- **Rekomendasi Produk & Pelanggan Cerdas**: Autocomplete nama pelanggan dan daftar produk yang otomatis menyesuaikan posisi di atas keyboard, ditambah fitur **Ambil dari Kontak** HP.
- **Generator Struk HD & Live Preview**: Mendukung **Mode Struk Kasir (Thermal 58mm/80mm)** dan **Mode Digital Pro**, lengkap dengan tampilan **QRIS Pembayaran** di atas struk, **Simpan ke Galeri**, dan **Bagikan ke WhatsApp** tanpa gagal.
- **Profil Bisnis & Pengaturan Ringkas**: Pengaturan logo toko, nama, alamat, rekening bank, info E-Wallet, dan gambar QRIS.
- **Penyimpanan 100% Offline (Room Database)**: Seluruh transaksi tersimpan cepat di perangkat tanpa ketergantungan internet, dengan urutan transaksi terbaru di atas.
- **Auto-Backup Real-Time & 1-Klik Pulihkan**: Pencadangan otomatis ke folder lokal (`/backups/NotaKasir/nota_backup.zip` lengkap dengan logo & QRIS serta `nota_backup.json`) setiap kali data berubah, plus impor/ekspor ZIP & JSON.
- **Integrasi Cek Pembaruan GitHub Releases**: Pemeriksaan pembaruan aplikasi otomatis dan manual langsung dari rilis GitHub repository.
