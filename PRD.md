# PRD — Fitur Tambahan Qiblatku

> **Dokumen ini adalah pengingat untuk agent/pengembang yang melanjutkan
> Qiblatku.** Baca dokumen ini sebelum mengerjakan fitur tambahan.
> Perbarui status dan kotak centang di dokumen ini setiap kali sebuah
> fitur selesai, berubah, atau dibatalkan. Jangan mengklaim fitur selesai
> sebelum terverifikasi di APK yang benar-benar dibangun.

| Hal | Isi |
|---|---|
| Produk | Qiblatku — Jadwal Sholat & Arah Kiblat |
| Platform | Android (minSdk 26, targetSdk 34, saat ini arm64) |
| Stack | Inti perhitungan Rust (`rust-core/`) + UI/lapisan Android Kotlin native |
| Versi saat PRD ditulis | v0.1.1 (versionCode 2); v0.2.0 (versionCode 3), v0.3.0 (versionCode 4), dan v0.4.0 (versionCode 5), v0.5.0 (versionCode 6), dan v0.5.1 (versionCode 7), v1.0.0 release (versionCode 8), dan v1.0.1 release (versionCode 9) selesai 27 Desember 2026 |
| Tanggal PRD | 27 Desember 2026 |
| Status | Draf usulan — prioritas akhir ditentukan pemilik produk |
| Dokumen terkait | `README.md` (fitur saat ini), `CREDITS.md` (lisensi aset/konten), `PRD-LANJUTAN.md` (pengembangan setelah v1.0.1) |

> **Kelanjutan:** peta jalan setelah v1.0.1 ada di
> [PRD-LANJUTAN.md](PRD-LANJUTAN.md). Pemilik menunda rilis Play Store
> karena biaya akun pengembang; peta jalan aktif dimulai dari
> stabilisasi dan distribusi gratis, lalu murottal, masjid terdekat,
> dan kebiasaan ibadah. Dokumen ini tetap berlaku untuk aturan dasar
> dan catatan implementasi v0.2–v1.0.1.

---

## 1. Kondisi saat ini (sudah ada di v0.1.1)

Fakta berikut adalah titik awal PRD ini. Fitur tambahan di bawah
**belum ada**, kecuali dinyatakan lain.

- Beranda: salam, tanggal Masehi + Hijriah, kartu ilustrasi
  pagi/siang/sore/malam yang berganti mengikuti jadwal sholat,
  hitung mundur sholat berikutnya, lima waktu sholat hari ini.
- Jadwal hari ini (termasuk Syuruq) dan besok.
- Kompas kiblat mengikuti sensor perangkat, bearing, jarak ke Ka'bah,
  simulasi arah manual bila sensor tidak tersedia.
- Lokasi GPS dengan nama tempat hasil reverse-geocode
  (kecamatan, kota/kabupaten, provinsi) + koordinat + akurasi;
  koordinat manual; lokasi demo Ciledug, Kota Tangerang.
- Adzan otomatis berbunyi meski aplikasi ditutup: alarm eksak
  `AlarmManager`, foreground service `mediaPlayback`, penjadwalan ulang
  setelah boot/jam berubah/lokasi berubah, saklar per sholat,
  4 pilihan suara muadzin berlisensi bebas + berkas audio sendiri,
  tombol uji adzan 1 menit, panduan izin.
- Perhitungan offline di Rust, metode Kemenag RI
  (Subuh 20°, Isya 18°, Ashar Syafi'i, ihtiyath +2 menit).
- Ikon antarmuka SVG Lucide (tanpa emoji), layout simetris untuk
  layar kecil 320–412dp.
- Menu Do'a, Dzikir, Tracker, Catatan, dan tab Belajar masih
  placeholder "segera hadir".

### Catatan pengiriman ke pengguna

- Lampiran APK lewat WhatsApp pernah gagal ("something went wrong").
  Kirim APK sebagai **tautan unduhan** (penyimpanan bawaan Muse,
  sebutkan masa berlakunya), bukan hanya lampiran.
- Pengguna memakai perangkat kecil dan memberi masukan langsung dari
  tangkapan layar. Setiap perubahan UI wajib dicek pada lebar
  320–360dp dan tidak boleh ada teks terpotong/bertumpuk.
- Pengguna secara eksplisit meminta: **tanpa emotikon/emoji, pakai
  ikon SVG**; layout **simetris**; lokasi GPS harus ada **keterangan
  nama tempatnya**; kartu biru harus ada **gambar pagi/siang/sore/
  malam yang berbeda**. Aturan ini berlaku untuk semua fitur baru.
- Pengguna kemudian menegaskan (27 Desember 2026): **widget juga
  wajib ada gambar ilustrasinya** — kedua widget (Kecil dan Jadwal)
  menampilkan ilustrasi masjid yang berganti pagi/siang/sore/malam
  mengikuti jadwal sholat lokasi aktif, sama seperti kartu Beranda,
  dengan teks tetap terbaca. Aturan ini tidak boleh dihilangkan pada
  revisi widget berikutnya.

---

## 2. Tujuan dan bukan-tujuan

### Tujuan

1. Membantu pengguna menjaga sholat tepat waktu, bukan hanya tahu
   jadwalnya: pengingat, iqamah, dan pencatatan kebiasaan.
2. Menjadikan Qiblatku pendamping ibadah harian yang ringan:
   do'a, dzikir, belajar, dan catatan dalam satu aplikasi offline.
3. Tetap cepat dan nyaman di HP kecil/kelas bawah.
4. Menjaga kepercayaan: data ibadah dan lokasi bersifat pribadi,
   konten keagamaan bersumber jelas, tidak ada iklan/pelacakan.

### Bukan-tujuan (tahap awal)

- Komunitas/sosial, umpan, komentar, atau pesan antar-pengguna
  (butuh moderasi dan server; risiko privasi besar).
- Akun, masuk (login), dan sinkronisasi cloud.
- Iklan, donasi, pembayaran, atau langganan.
- Fatwa atau penetapan resmi awal bulan/hari raya. Aplikasi
  menampilkan perhitungan dan kalender, bukan keputusan resmi.

---

## 3. Persona dan prinsip produk

### Persona utama

Pengguna Muslim Indonesia dengan HP Android kecil/kelas bawah yang
ingin jadwal sholat akurat, arah kiblat, dan adzan yang benar-benar
berbunyi, tanpa aplikasi berat dan tanpa akun.

### Prinsip yang tidak boleh dilanggar

1. **Offline-first.** Fitur inti bekerja tanpa internet. Jaringan
   hanya untuk hal yang memang membutuhkannya (mis. geocoder nama
   tempat, unduhan konten opsional) dan harus dinyatakan terbuka.
2. **Lokal dan pribadi.** Data tracker, catatan, lokasi, dan
   pengaturan tersimpan di perangkat. Tidak ada analitik pihak
   ketiga, tidak ada iklan, tidak ada pengiriman data diam-diam.
3. **Ringan.** Jaga ukuran APK dan pemakaian baterai tetap kecil;
   adzan latar belakang tidak boleh menguras baterai.
4. **Simetris dan terbaca di layar kecil.** Grid margin konsisten,
   kolom sama lebar, label di tengah, target sentuh minimal 44dp,
   uji rancangan pada 320dp, 360dp, dan 412dp.
5. **Tanpa emoji.** Semua ikon adalah SVG/vector drawable dari set
   yang konsisten (saat ini Lucide, lisensi ISC).
6. **Konten bersumber.** Teks Arab, terjemahan, hadits, dan audio
   hanya dari sumber berlisensi jelas; kredit dicantumkan di
   `CREDITS.md` dan layar kredit aplikasi. Jangan mengarang sumber.
7. **Bahasa Indonesia** yang sederhana dan sopan di seluruh UI.

---

## 4. Peta jalan bertahap

Urutan di bawah adalah usulan. Alasannya: fitur yang memperkuat
kebiasaan sholat dan tidak butuh konten besar dikerjakan lebih dulu;
fitur berkonten besar (Al-Qur'an) dan musiman (Ramadhan) menyusul.

| Tahap | Fitur | Alasan |
|---|---|---|
| v0.2 — Kebiasaan | Pengingat sebelum adzan, iqamah, tracker sholat, widget | Memperkuat fungsi inti, tanpa konten eksternal |
| v0.3 — Ibadah harian | Do'a harian, dzikir/tasbih, catatan, jadwal bulanan | Mengisi menu placeholder yang sudah terlihat pengguna |
| v0.4 — Belajar | Al-Qur'an, Asmaul Husna, hadits harian, kalender Hijriah, puasa sunnah | Butuh sumber konten berlisensi dan ruang penyimpanan |
| v0.5 — Personalisasi | Metode perhitungan, banyak lokasi, tema gelap, cadangan data | Untuk pengguna lanjut dan perjalanan |
| v1.0 — Rilis | Mode Ramadhan, kalkulator zakat, kesiapan Play Store | Musiman + kualitas rilis publik |

Status pengerjaan (perbarui saat berubah):

- [x] v0.2 Pengingat sebelum adzan dan iqamah
- [x] v0.2 Tracker sholat
- [x] v0.2 Widget layar utama
- [x] v0.3 Do'a harian
- [x] v0.3 Dzikir/tasbih digital
- [x] v0.3 Catatan ibadah
- [x] v0.3 Jadwal bulanan dan bagikan jadwal
- [x] v0.4 Al-Qur'an dan belajar
- [x] v0.5 Metode perhitungan dan banyak lokasi
- [x] v0.5 Tema gelap dan aksesibilitas
- [x] v0.5 Cadangan/pulihkan data
- [x] v1.0 Mode Ramadhan
- [x] v1.0 Kalkulator zakat
- [ ] v1.0 Kesiapan Play Store — dokumen, aset, multi-ABI, dan
  kunci rilis selesai; unggah menunggu akun pemilik, AAB
  terverifikasi, URL privasi publik, tangkapan layar asli, dan
  keputusan komersial/terjemahan (lihat catatan v1.0.0)

### Catatan implementasi v0.2.0 (27 Desember 2026)

- **Keputusan penyimpanan:** SQLite langsung lewat framework Android
  (`SQLiteOpenHelper`, tanpa pustaka/AndroidX), skema v1 tabel
  `prayer_log` dan `qadha_debt` di `qiblatku_tracker.db`. Migrasi
  berikutnya tidak boleh menghapus data pengguna.
- Pengingat awal 10 menit untuk semua sholat (dapat dimatikan per
  sholat); jeda iqamah awal Subuh 20, Dzuhur 10, Ashar 10, Maghrib 5,
  Isya 10 menit. Pengingat/iqamah terpisah dari saklar adzan.
- Hitung mundur iqamah tampil sebagai banner di Beranda dan
  notifikasi chronometer mundur; penanda iqamah berbunyi singkat
  dengan getar opsional. Tombol uji pengingat (15 detik) dan uji
  iqamah (hitung mundur 1 menit) ada di Pengaturan.
- Tracker: status Sudah/Jamaah/Qadha/Kosong, ubah sampai 30 hari,
  kalender bulanan, ringkasan 7 hari dan bulan ini, rentetan hari
  lengkap, catatan qadha manual yang berkurang saat status Qadha
  ditandai, pengingat lembut pukul 21.00 (awal mati).
- Widget kecil dan sedang; pembaruan tiap menit hanya bila widget
  terpasang, plus pembaruan langsung saat jadwal/lokasi berubah dan
  setelah restart. Ketuk widget membuka Beranda, tombol Kiblat
  membuka layar Kiblat.
- Terverifikasi: 20 unit test Kotlin dan 5 unit test Rust lolos,
  APK v0.2.0 (versionCode 3) terverifikasi aapt/apksigner/zipalign,
  pratinjau 320dp tracker/pengingat/widget diinspeksi visual.
- **Belum teruji di perangkat pengguna:** bunyi pengingat/iqamah saat
  aplikasi ditutup, widget di launcher pengguna, dan tampilan akhir
  di HP kecil pengguna. Kriteria penerimaan yang bergantung pada
  perangkat sengaja belum dicentang sampai ada tangkapan layar/uji
  dari pengguna.

### Catatan implementasi v0.3.0 (27 Desember 2026)

- **Widget berilustrasi (permintaan pengguna):** kedua widget memakai
  ilustrasi masjid pagi/siang/sore/malam sebagai latar penuh
  (`widget_*.webp`, sudut membulat dibakar ke gambar oleh
  `tools/make_widget_art.py`), scrim gelap di kiri dan strip panel
  gelap untuk lima waktu agar teks terbaca. Periode mengikuti jadwal
  lokasi aktif sama seperti Beranda dan diperbarui bersama widget.
- **Do'a harian:** 35 do'a dalam 6 kategori, pencarian, favorit,
  terakhir dibaca, ukuran huruf Arab 22-38. Teks Arab klasik dari
  Al-Qur'an/hadits dengan rujukan per do'a; transliterasi dan
  terjemahan ditulis sendiri (lihat CREDITS.md).
- **Dzikir:** 8 preset, target 33/100/kustom (1-100.000), rangkaian
  setelah sholat (33/33/33 + tahlil penutup), getar opsional, layar
  tetap menyala opsional, riwayat harian lokal, sesi persisten.
- **Catatan:** buat/ubah/hapus (di editor)/pin/cari/bagikan, tanggal
  Masehi + Hijriah, simpan otomatis. Skema database naik ke v2
  (tabel notes, dua_favorite, dua_recent, dzikir_history); migrasi
  hanya menambah tabel dan teruji tidak menghapus data tracker.
- **Jadwal bulanan:** tabel satu bulan (hari ini disorot), pindah
  bulan, bagikan gambar PNG 1080px dan teks, dibuat di perangkat.
- Terverifikasi: 32 unit test Kotlin dan 5 unit test Rust lolos,
  migrasi SQLite v1->v2 dijalankan nyata pada database contoh,
  pratinjau 320dp do'a/dzikir/catatan/jadwal bulanan dan widget
  empat waktu diinspeksi visual, APK v0.3.0 (versionCode 4)
  terverifikasi aapt/apksigner/zipalign.
- **Belum teruji di perangkat pengguna:** tampilan widget
  berilustrasi di launcher, getar dzikir, teks Arab di HP pengguna,
  dan bagikan gambar jadwal bulanan.

### Catatan implementasi v0.4.0 (27 Desember 2026)

- **Perbaikan widget tidak bisa ditambahkan** (laporan pengguna):
  penyebab utama elemen `<View>` polos untuk scrim yang tidak
  didukung RemoteViews; diganti ImageView. Ukuran minimum diturunkan
  ke sel launcher standar (kecil 110x110dp, sedang 250x110dp),
  previewImage menjadi gambar pratinjau widget sungguhan
  (WebP, `tools/make_widget_preview.py`) plus previewLayout di
  xml-v31, jalur update widget dibungkus try/catch agar kegagalan
  data tidak menggagalkan penambahan, dan Pengaturan kini punya
  tombol "Widget Kecil"/"Widget Jadwal"
  (requestPinAppWidget, dengan penjelasan manual bila launcher
  tidak mendukung). Pelajaran RemoteViews dicatat di kriteria 5.3.
- **Belajar berfungsi**: ayat harian dan hadits harian (18 hadits,
  16 rujukan ayat, rotasi harian), Al-Qur'an 114 surah/6236 ayat
  (daftar + pencarian, baca 20 ayat per halaman, ukuran huruf Arab,
  terjemahan tampil/sembunyi, penanda ayat, terakhir dibaca),
  Asmaul Husna 99 nama dengan pencarian, kalender Hijriah bulanan
  dengan hari penting dan Ayyamul Bidh, pengingat puasa sunnah
  Senin-Kamis/Ayyamul Bidh pukul 19.30 malam sebelumnya (awal mati).
- **Keputusan penyimpanan konten**: teks Arab dan terjemahan
  dibundel offline sebagai aset teks verbatim
  (`assets/quran_uthmani.txt`, `assets/quran_id.txt`, terkompresi
  di APK), bukan unduhan paket konten. Sumber/lisensi: Tanzil
  Uthmani v1.1 CC BY 3.0 verbatim, terjemahan Kemenag RI via Tanzil
  non-komersial, metadata Tanzil CC BY (lihat CREDITS.md).
  **Peringatan:** bila Qiblatku dikomersialkan, terjemahan Kemenag
  harus diganti atau izinnya diminta.
- Skema database naik ke v3 (quran_bookmark, quran_progress);
  migrasi hanya menambah tabel dan dijalankan nyata pada database
  contoh berisi data tracker/catatan.
- Terverifikasi: unit test Kotlin dan Rust lolos, pratinjau 320dp
  Belajar/daftar surah/baca Al-Qur'an/Asmaul Husna/kalender
  Hijriah/widget ukuran minimum diinspeksi visual, APK v0.4.0
  (versionCode 5) terverifikasi aapt (termasuk xmltree receiver dan
  meta-data widget), apksigner, zipalign, dan isi APK.
- **Belum teruji di perangkat pengguna:** penambahan widget di
  launcher pengguna (termasuk tombol di Pengaturan), teks Arab
  Al-Qur'an di HP pengguna, dan pengingat puasa sunnah.


### Catatan implementasi v0.5.0 (27 Desember 2026)

- **Metode perhitungan di inti Rust**: `prayer_times_with_params`
  menerima sudut Subuh/Isya, Isya Maghrib+menit (Makkah +90;
  varian Ramadhan +120 menyusul bersama mode Ramadhan v1.0),
  faktor Ashar, dan ihtiyath per sholat. `prayer_times()` lama
  adalah pemanggilnya dengan parameter Kemenag, dan unit test Rust
  membuktikan hasilnya identik persis dengan v0.4 (Ciledug
  26 Des 2026: 04:16, 05:37, 11:56, 15:23, 18:10, 19:27).
  Metode lain pada lokasi/tanggal sama dengan ihtiyath nol
  (Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya): MWL 04:23, 05:39,
  11:54, 15:21, 18:08, 19:20; ISNA 04:37, 05:39, 11:54, 15:21,
  18:08, 19:11; Mesir 04:16, 05:39, 11:54, 15:21, 18:08, 19:23;
  Makkah 04:21, 05:39, 11:54, 15:21, 18:08, 19:38 (Isya tepat
  Maghrib+90). Ihtiyath bawaan hanya Kemenag (+2, Syuruq -2);
  metode lain nol; penyesuaian pengguna (-30..+30) menimpa bawaan
  per sholat. Sudut kustom divalidasi 10-25 derajat. Perubahan
  metode/mazhab/ihtiyath menghitung ulang jadwal, ilustrasi kartu,
  alarm, widget, dan jadwal bulanan; nama metode tampil di Jadwal,
  Pengaturan, dan jadwal bulanan yang dibagikan (gambar dan teks).
- **Banyak lokasi tersimpan**: tabel SQLite `saved_location`
  (skema v4, migrasi hanya menambah tabel dan dijalankan nyata pada
  database contoh berisi data tracker/catatan/penanda). Lokasi
  aktif v0.4 termigrasi menjadi lokasi tersimpan pertama; cermin
  lokasi aktif di SharedPreferences dipertahankan agar scheduler
  dan widget membaca sumber yang sama. Nama tampilan dapat diubah
  terpisah dari nama tempat geocode; lokasi non-aktif dapat
  dihapus. Mode perjalanan: GPS lebih dari 25 km dari lokasi aktif
  menawarkan simpan sebagai lokasi baru; tanpa pelacakan latar
  belakang.
- **Tema gelap dan aksesibilitas**: Terang/Gelap/Ikuti sistem
  berlaku di semua layar, dialog, dan kompas; palet gelap hangat
  (latar #171512, kartu #242019) dengan ilustrasi kartu/widget
  tetap tampil. Ukuran huruf aplikasi 90%/100%/115%/130%
  mengalikan skala huruf sistem. Label aksesibilitas tombol ikon
  dipertahankan; tidak ada animasi dekoratif yang perlu dikurangi.
- **Cadangan data**: satu berkas JSON berversi
  (`qiblatku-backup` v1) berisi seluruh SharedPreferences bertipe
  persis dan kesembilan tabel daftar putih (termasuk
  saved_location). Ekspor lewat pemilih berkas (ACTION_CREATE_DOCUMENT)
  atau bagikan; impor lewat pemilih berkas, divalidasi ketat,
  ringkasan ditampilkan, dan hanya menimpa setelah konfirmasi;
  penimpaan database dalam satu transaksi. Berkas rusak ditolak
  dengan pesan Bahasa Indonesia tanpa mengubah data. Roundtrip
  ekspor-impor dan penolakan berkas rusak teruji unit test.
  Berkas audio adzan sendiri dirujuk URI perangkat asal dan perlu
  dipilih ulang di HP lain.
- Terverifikasi: 10 unit test Rust dan 58 unit test Kotlin lolos, pratinjau 320dp Beranda gelap/metode/lokasi/
  cadangan diinspeksi visual, APK v0.5.0 (versionCode 6)
  terverifikasi aapt/apksigner/zipalign dan isi APK.
- **Belum teruji di perangkat pengguna:** tema gelap dan ukuran
  huruf besar di HP kecil pengguna, penambahan widget setelah
  pembaruan, GPS mode perjalanan, dan ekspor/impor cadangan lewat
  pemilih berkas launcher/perangkat pengguna.

### Catatan perbaikan v0.5.1 (27 Desember 2026)

- **Laporan pengguna:** di tema gelap ada tulisan yang tidak
  terbaca — tiga kartu info Beranda (Kemenag, Offline, GPS) berlatar
  pastel terang tetapi judul/ikon/teks sekundernya terang.
  Penyebab: latar kartu memakai `Color.parseColor` mentah sehingga
  tidak ikut pemetaan tema gelap `themed()`, sedangkan teksnya
  memakai token `ink`/`muted` yang berubah terang di tema gelap.
- **Pelajaran tema gelap (jangan diulang):** setiap latar pastel
  terang wajib lewat `themed()` (atau token tema) agar menjadi
  varian gelapnya; jangan mencampur latar mentah dengan teks token
  tema. Warna untuk teks/ikon dan warna untuk latar berteks putih
  adalah token berbeda (`teal` vs `tealBg`, `greenText` vs
  `darkGreen`, `statusColor` vs `statusBgColor`) karena satu warna
  jarang memenuhi kontras >= 4.5:1 untuk kedua peran. Gambar yang
  dibagikan (jadwal bulanan) selalu berlatar krem terang, jadi warna
  teksnya harus tetap varian terang dan tidak mengikuti tema gelap.
- **Audit kontras v0.5.1** mencakup Beranda, Jadwal, Kiblat/kompas,
  Lokasi, Do'a + detail, Dzikir, Tracker, Catatan + editor, Belajar,
  Al-Qur'an, Asmaul Husna, kalender Hijriah, Pengaturan (metode,
  lokasi, cadangan, widget, muadzin, izin), dialog, chip, hint, dan
  teks sekunder/status di kedua tema. Perbaikan antara lain: kartu
  info Beranda, tombol/chip terpilih berteks putih, status tracker
  terpilih, sel rangkaian dzikir belum aktif, label emas di kartu
  hijau, navigasi terpilih di atas emas, ubin menu, kubus Ka'bah di
  dial kompas gelap, aksen dialog/switch/seekbar di `themes.xml`,
  dan teks sekunder tema terang yang digelapkan.
- Pratinjau: `qiblatku-preview-beranda-gelap-v051-320dp.png` dan
  `qiblatku-preview-kontras-gelap-v051-320dp.png`
  (render ulang: `python3 tools/make_preview_v051.py`), diinspeksi
  visual. Uji akhir tetap tangkapan layar perangkat pengguna.

### Catatan implementasi v1.0.0 release (27 Desember 2026)

- **Keputusan pengguna:** "Nanti v1 langsung versi release bukan
  debug lagi." v1.0.0 (versionCode 8) adalah build **release**:
  `android:debuggable=false` terverifikasi dari APK final, berkas
  `dist/Qiblatku-v1.0.0-release.apk`, ditandatangani kunci rilis
  khusus Qiblatku (RSA 3072, alias `qiblatku`, DN
  `CN=Qiblatku, O=Qiblatku, C=ID`, berlaku 30 tahun). Keystore
  `~/.toolchains/qiblatku-release.keystore` dan kredensial
  `~/.toolchains/qiblatku-release-credentials.txt` disimpan di luar
  repo dengan izin berkas 600; kata sandi tidak ditulis di repo,
  dokumen, atau laporan. Sidik jari sertifikat SHA-256:
  `79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de`.
  Gradle membaca kunci dari properti/lingkungan di luar repo;
  R8 + shrink resources aktif di konfigurasi Gradle release dengan
  aturan keep JNI (`app/proguard-rules.pro`). Jalur manual VM tidak
  menjalankan R8; ia memakai d8 `--release`, tanpa log debug.
- **Konsekuensi migrasi (wajib disampaikan ke pengguna):** tanda
  tangan berbeda dari v0.5.1 debug, jadi pengguna harus ekspor
  cadangan JSON dulu, hapus aplikasi lama, pasang v1.0.0 release,
  lalu impor cadangan. Pembaruan berikutnya wajib memakai kunci
  rilis yang sama; kehilangan keystore/kata sandi berarti aplikasi
  yang sama tidak bisa diperbarui. Pemilik wajib mencadangkan
  keystore + kredensial secara terenkripsi di tempat aman miliknya.
- **Mode Ramadhan:** Otomatis (bulan Hijriah 9 perangkat)/Nyala/
  Mati manual, catatan penetapan resmi dapat berbeda 1 hari.
  Imsak = Subuh - jeda (awal 10, diatur 0-20 menit); kartu Beranda
  dan layar Ramadhan menampilkan Imsak/Subuh/Berbuka sama lebar +
  hitung mundur imsak/berbuka; widget menampilkan peristiwa
  Ramadhan dan ilustrasi Ramadhan pada malam hari. Pengingat sahur
  (0/15/30/45/60 menit sebelum imsak) dan berbuka (Maghrib) memakai
  alarm eksak yang sama, terjadwal ulang bersama alarm lain dan
  dibatalkan bila mode mati. Tracker puasa (Puasa/Tidak/Qadha/
  Kosong), tarawih (Sudah/Tidak/Belum + rakaat), ringkasan bulan,
  catatan qadha puasa berkurang saat Qadha ditandai. SQLite skema
  v5 (`ramadan_log`, `ramadan_qadha`), ikut cadangan JSON; migrasi
  v4->v5 hanya menambah tabel (teruji pada database contoh berisi
  data lama). Metode Makkah Isya Maghrib+120 menit saat Ramadhan
  aktif, +90 di luar (unit test).
- **Ilustrasi Ramadhan:** dibuat baru dengan generator gambar dari
  ilustrasi malam Qiblatku yang ada (masjid berkubah teal, bulan
  sabit emas, lentera, tanpa teks/emoji); asli di
  `assets/time-of-day/ramadan.webp`, salinan aplikasi
  `card_ramadan.webp`/`widget_ramadan.webp`.
- **Kalkulator zakat:** penghasilan (nisab 85 gram emas/tahun,
  2,5%, bulanan/tahunan), tabungan/emas (nisab 85 gram + haul,
  2,5%), fitrah (per jiwa, kg beras atau uang). Harga emas/beras
  dapat diubah; nilai awal dinyatakan contoh yang harus diperiksa,
  bukan harga pasar terkini. Rumus/nisab/asumsi/contoh terbuka;
  contoh aplikasi sama dengan unit test (penghasilan
  Rp10.000.000/bulan + emas Rp1.000.000/gram = zakat
  Rp250.000/bulan; harta Rp100.000.000 + haul = Rp2.500.000;
  fitrah 4 jiwa = 10 kg atau Rp150.000 pada beras Rp15.000/kg).
  Di bawah nisab dinyatakan belum wajib menurut hitungan ini.
  Pengingat zakat opsional pukul 19.30 tanggal/bulan Hijriah
  pilihan; hasil dapat dibagikan sebagai teks; dinyatakan
  perkiraan bantu hitung, bukan fatwa.
- **Play Store sejauh yang bisa tanpa akun pemilik:**
  `docs/PLAY_STORE.md` (langkah rilis, draf listing Bahasa
  Indonesia, deskripsi pendek 77 karakter, keamanan data,
  justifikasi alarm eksak + foreground service, peringatan lisensi
  terjemahan non-komersial dan audio/do'a, matriks pengujian
  perangkat kecil/Android lama), `docs/PRIVACY.md` (draf kebijakan
  privasi jujur, penanda kontak/tanggal menunggu pemilik),
  `assets/play-store/icon-512.png` dan
  `feature-graphic-1024x500.png` (diinspeksi visual).
- **Multi-ABI selesai:** target Rust `armv7-linux-androideabi`
  ditambahkan; inti Rust dikompilasi arm64-v8a + armeabi-v7a
  (cargo-ndk platform 26), simbol JNI terverifikasi di kedua
  `.so`, `abiFilters` Gradle dan jalur manual memuat keduanya.
  Belum teruji memuat `.so` 32-bit di perangkat asli.
- **Verifikasi:** unit test Kotlin 71/71 dan Rust 10/10; pratinjau
  320dp terang + gelap Beranda Ramadhan, Ramadhan/tracker, zakat
  (`tools/make_preview_v10.py`) diinspeksi visual dan diperbaiki
  (label saklar berbuka dipersingkat agar tidak terpotong). APK:
  paket `id.qiblatku.app`, versionCode 8, versionName 1.0.0,
  minSdk 26, targetSdk 34, `debuggable=false`, tanda tangan v2+v3
  kunci rilis di atas, zipalign lolos, memuat kedua ABI +
  ilustrasi Ramadhan + aset Al-Qur'an, ukuran 6.594.157 byte,
  SHA-256 APK
  `a9d60618e2bf2afd5c43feb22384a5e63b3fb05b392467ae1224ebfa89677a48`.
  Belum teruji di perangkat pengguna.
- **Sisa yang membutuhkan pemilik:** akun Google Play (pendaftaran,
  verifikasi, syarat pengujian tertutup bila berlaku), cadangan
  terenkripsi keystore/kredensial rilis, keputusan komersial
  (terjemahan Kemenag hanya non-komersial; bila komersial wajib
  ganti/minta izin), nama/email kontak + tanggal berlaku + URL
  publik kebijakan privasi, tangkapan layar perangkat asli, AAB
  `bundleRelease` terverifikasi di mesin normal, dan pemeriksaan
  target API Play saat submit. Jangan klaim siap unggah Play Store
  sebelum itu selesai.

### Catatan koreksi v1.0.1 (27 Desember 2026)

Koreksi pengguna dari pemakaian nyata: "basmallah itu malah masuk
ayat, alqurannya kurang tanda baca, kalender harus ada kalender
masehi, orang awam bingung". Ketiganya menjadi **aturan produk**:

- **Basmalah bukan ayat.** Berkas Tanzil menempelkan basmalah di
  awal teks ayat 1 semua surah kecuali At-Taubah; penomoran ayat
  sebenarnya sudah benar (total 6236) tetapi tampilannya membuat
  basmalah terbaca bagian ayat 1. Sejak v1.0.1 basmalah tampil
  sebagai kepala surah tanpa nomor dan tanpa terjemahan bernomor,
  ayat 1 tampil bersih (Al-Baqarah ayat 1 = Alif Lam Mim).
  Pengecualian: Al-Fatihah basmalah adalah ayat 1; At-Taubah tanpa
  basmalah (diberi keterangan); An-Naml ayat 30 basmalah di tengah
  ayat tetap utuh. Berkas aset tidak diubah (verbatim); pemisahan
  hanya saat tampil (`QuranData.displayAyahText`). Penanda ayat
  dan terakhir dibaca tidak dimigrasi karena nomor tidak bergeser.
- **Tanda baca lengkap.** Berkas teks sebelumnya diunduh dari
  Tanzil tanpa opsi tanda waqaf, dan font serif perangkat
  merender harakat tidak konsisten. Sejak v1.0.1: teks Tanzil
  Uthmani v1.1 varian tanda waqaf + sajdah + rubu' (verbatim,
  CC BY 3.0), huruf Amiri Quran 1.002 (OFL 1.1, dibundel) untuk
  semua teks Arab, jarak baris 1,9 agar harakat tidak terpotong.
  Jangan menurunkan lagi ke varian tanpa waqaf atau font sistem.
- **Kalender Masehi lebih dulu.** Kalender hanya-Hijriah membuat
  orang awam bingung. Layar kalender sekarang ganda: pilihan
  Masehi/Hijriah dengan Masehi sebagai tampilan awal, setiap sel
  menampilkan kedua tanggal (utama besar, pasangan kecil), kepala
  menyebut kedua kalender ("Desember 2026, bertepatan dengan
  Rajab-Syaban 1448 H"), hari ini ditandai jelas, hari penting dan
  Ayyamul Bidh berketerangan bahasa awam, navigasi bulan, tombol
  Hari Ini, ketuk tanggal menampilkan rincian kedua tanggal.
- v1.0.1 (versionCode 9) release, `debuggable=false`, kunci rilis
  yang sama dengan v1.0.0 (bisa dipasang menimpa), multi-ABI
  arm64 + armeabi-v7a. Uji baru `V101LogicTest` (basmalah
  Al-Fatihah/Al-Baqarah/At-Taubah/An-Naml 30, total 6236, tanda
  waqaf, kalender ganda). Pratinjau 320dp awal surah dan kalender
  Masehi terang/gelap (`tools/make_preview_v101.py`) diinspeksi
  visual. Belum teruji di perangkat pengguna.

---

## 5. Rincian fitur tambahan

Format tiap fitur: masalah, user story, kebutuhan fungsional,
kriteria penerimaan. Semua kriteria harus bisa diuji.

### 5.1 Pengingat sebelum adzan dan iqamah (v0.2)

**Masalah.** Pengguna sering baru bersiap setelah adzan berkumandang
dan tidak tahu berapa lama lagi iqamah di masjidnya.

**User story.** Sebagai pengguna, saya ingin diingatkan beberapa
menit sebelum adzan dan melihat hitung mundur iqamah, agar bisa
bersiap dan berangkat lebih awal.

Kebutuhan fungsional:

- Pengingat sebelum adzan dapat diatur per sholat: mati, 5, 10, 15,
  atau 30 menit sebelum, dengan bunyi notifikasi ringan (bukan
  adzan penuh) dan getar opsional.
- Iqamah dapat diatur per sholat: jeda menit setelah adzan
  (mis. Subuh 20, Dzuhur 10, Ashar 10, Maghrib 5, Isya 10 menit
  sebagai nilai awal yang dapat diubah), hitung mundur tampil di
  Beranda dan notifikasi, bunyi penanda singkat saat iqamah tiba.
- Pengingat dan iqamah mengikuti lokasi/metode aktif dan
  dijadwalkan ulang bersama alarm adzan (boot, jam berubah,
  lokasi berubah).
- Menghormati mode senyap/Jangan Ganggu sesuai pengaturan pengguna;
  adzan tetap memakai aliran audio alarm seperti sekarang.
- Tombol uji untuk pengingat dan iqamah, seperti uji adzan.

Kriteria penerimaan:

- [ ] Pengingat berbunyi tepat pada menit yang dipilih, termasuk
      saat aplikasi ditutup (bukan force stop).
- [x] Mengubah jeda iqamah langsung mengubah hitung mundur dan
      jadwal bunyi penanda. (logika teruji unit test; uji perangkat menyusul)
- [x] Pengingat/iqamah mati untuk sholat tertentu tidak memengaruhi
      sholat lain. (teruji unit test)
- [ ] Tidak ada alarm ganda setelah aplikasi dibuka ulang atau
      perangkat restart.

### 5.2 Tracker sholat (v0.2)

**Masalah.** Pengguna ingin menjaga konsistensi sholat lima waktu
dan melihat kemajuannya tanpa merasa dihakimi.

**User story.** Sebagai pengguna, saya ingin menandai sholat yang
sudah dikerjakan dan melihat riwayat serta rentetan (streak) saya,
agar termotivasi menjaga kebiasaan.

Kebutuhan fungsional:

- Tandai tiap sholat hari ini: sudah, berjamaah (opsional),
  qadha, atau kosong; dapat diubah untuk hari-hari sebelumnya
  dalam batas wajar (mis. 30 hari) dengan penanda "diubah".
- Tampilan kalender bulanan dengan status per hari dan ringkasan
  mingguan/bulanan (persentase, sholat yang paling sering terlewat).
- Streak dihitung dari hari dengan lima sholat lengkap; bahasa UI
  menyemangati, tidak menghakimi, tanpa poin/XP yang memaksa.
- Catatan qadha sederhana: jumlah utang per sholat, berkurang saat
  ditandai qadha selesai.
- Pengingat lembut opsional untuk menandai sholat (mis. malam hari),
  dapat dimatikan.
- Semua data lokal; ikut tercadangkan pada fitur ekspor (5.11).

Kriteria penerimaan:

- [ ] Menandai sholat tersimpan dan tetap ada setelah aplikasi
      ditutup/dibuka ulang dan perangkat restart.
- [x] Streak dan statistik benar pada pergantian hari dan zona waktu.
      (teruji unit test, termasuk lintas bulan/tahun)
- [x] Mengubah hari lampau memperbarui statistik dan streak.
      (dihitung ulang dari data lokal setiap layar dibuka)
- [x] Tidak ada data tracker yang keluar dari perangkat.
      (SQLite lokal, tanpa jaringan/analitik)

### 5.3 Widget layar utama (v0.2)

**Masalah.** Pengguna harus membuka aplikasi hanya untuk melihat
sholat berikutnya.

**User story.** Sebagai pengguna, saya ingin widget yang menampilkan
sholat berikutnya dan hitung mundurnya, agar cukup melirik layar
utama.

Kebutuhan fungsional:

- Widget ukuran kecil (sholat berikutnya + jam + hitung mundur)
  dan sedang (lima waktu hari ini, yang berikutnya disorot).
- Widget memperbarui diri mengikuti jadwal dan pergantian hari
  tanpa menguras baterai (pembaruan terjadwal, bukan per detik
  terus-menerus; hitung mundur menit cukup).
- Ketuk widget membuka Beranda; tombol kiblat membuka layar Kiblat.
- Tampilan widget mengikuti identitas Qiblatku, ikon SVG, terbaca
  di latar terang/gelap.

Kriteria penerimaan:

- [x] Kedua widget menampilkan ilustrasi gambar masjid yang berganti
      pagi/siang/sore/malam mengikuti jadwal lokasi aktif, teks
      terbaca di atasnya (scrim/panel), tidak terpotong pada ukuran
      minimum. (v0.3.0; tampilan di launcher pengguna belum teruji)
- [x] Widget menunjukkan sholat dan jam yang sama dengan aplikasi.
      (sumber perhitungan yang sama: lokasi tersimpan + inti Rust;
      tampilan di launcher pengguna belum teruji)
- [ ] Setelah waktu sholat lewat, widget berpindah ke sholat
      berikutnya tanpa membuka aplikasi.
- [ ] Widget tetap benar setelah restart dan setelah lokasi berubah.
- [x] Widget dapat ditambahkan dari menu launcher dan dari tombol
      "Widget Kecil"/"Widget Jadwal" di Pengaturan
      (requestPinAppWidget). (v0.4.0; uji di launcher pengguna
      menyusul — pengguna melaporkan widget v0.3 tidak bisa
      ditambahkan)

> **Pelajaran RemoteViews (jangan diulang):** layout widget
> diinflasi launcher lewat RemoteViews, yang hanya mendukung kelas
> tertentu (FrameLayout, LinearLayout, RelativeLayout, GridLayout,
> TextView, ImageView, Button, ImageButton, Chronometer,
> ProgressBar). Elemen `<View>` polos untuk scrim pada v0.3 membuat
> inflasi gagal sehingga widget tidak bisa ditambahkan. Scrim
> sekarang ImageView. Selain itu ukuran minimum widget harus
> mengikuti sel launcher standar (70*n-30 dp): kecil 110x110dp,
> sedang 250x110dp; previewImage harus gambar pratinjau widget
> sungguhan (WebP dari tools/make_widget_preview.py), bukan ikon
> aplikasi; dan jalur update widget tidak
> boleh melempar exception (data gagal dimuat tetap menampilkan
> widget dengan teks awal).

### 5.4 Do'a harian (v0.3)

**Masalah.** Menu Do'a masih placeholder; pengguna butuh do'a
sehari-hari yang mudah ditemukan dan dibaca.

**User story.** Sebagai pengguna, saya ingin membaca do'a harian
dengan teks Arab, transliterasi, dan terjemahan, serta menyimpan
yang sering saya baca.

Kebutuhan fungsional:

- Kategori do'a (pagi/petang, setelah sholat, makan, tidur, safar,
  masjid, dan lain-lain) dengan pencarian.
- Setiap do'a: judul, teks Arab, transliterasi, terjemahan
  Indonesia, dan sumber/rujukan yang jelas.
- Favorit, terakhir dibaca, ukuran huruf Arab dapat diperbesar.
- Konten terbundel offline; sumber dan lisensi dicatat di
  `CREDITS.md`. Audio do'a hanya bila lisensinya jelas.

Kriteria penerimaan:

- [x] Semua do'a terbaca offline dan teks Arab tampil benar
      (arah kanan-ke-kiri, harakat utuh) di layar 320dp.
      (35 do'a terbundel; pratinjau 320dp diinspeksi; perangkat
      pengguna belum teruji)
- [x] Pencarian dan favorit bekerja dan tersimpan lokal.
      (teruji unit test; favorit/terakhir dibaca di SQLite)
- [x] Setiap do'a memiliki sumber yang dapat ditelusuri.
      (rujukan surah/ayat atau perawi per do'a; pendekatan sumber
      dicatat di CREDITS.md)

### 5.5 Dzikir/tasbih digital (v0.3)

**Masalah.** Menu Dzikir masih placeholder; pengguna butuh penghitung
dzikir yang sederhana dan tidak mengganggu.

**User story.** Sebagai pengguna, saya ingin menghitung dzikir dengan
target dan getaran penanda, agar fokus tanpa melihat layar terus.

Kebutuhan fungsional:

- Preset dzikir (Subhanallah, Alhamdulillah, Allahu Akbar,
  istighfar, shalawat, dan lain-lain) dengan teks Arab dan arti.
- Target 33, 100, atau kustom; ketuk area besar untuk menghitung,
  getar halus tiap ketukan (dapat dimatikan), getar berbeda saat
  target tercapai, tombol ulang dan kurang satu.
- Rangkaian dzikir setelah sholat sebagai satu alur berurutan.
- Riwayat harian sederhana (total per dzikir), tersimpan lokal.
- Layar tidak mati selama sesi dzikir aktif (dapat diatur).

Kriteria penerimaan:

- [x] Hitungan tidak hilang saat layar diputar atau aplikasi
      berpindah ke latar sebentar. (sesi tersimpan di preferensi;
      logika teruji unit test)
- [x] Target tercapai memberi penanda getar dan visual yang jelas.
      (getar berbeda + lingkaran hijau; uji perangkat menyusul)
- [x] Area ketuk besar dan simetris di layar kecil.
      (lingkaran 250dp di tengah; pratinjau 320dp diinspeksi)

### 5.6 Catatan ibadah (v0.3)

**Masalah.** Menu Catatan masih placeholder; pengguna ingin mencatat
hal terkait ibadah, misalnya target, kajian, atau pengingat pribadi.

Kebutuhan fungsional:

- Buat, ubah, hapus, sematkan (pin), dan cari catatan teks.
- Kaitkan catatan dengan tanggal Hijriah/Masehi secara otomatis.
- Bagikan catatan sebagai teks; ekspor ikut cadangan data (5.11).
- Tersimpan lokal, tanpa akun.

Kriteria penerimaan:

- [x] Catatan tersimpan otomatis dan tidak hilang saat aplikasi
      ditutup paksa oleh sistem. (simpan otomatis tiap perubahan
      ke SQLite skema v2; migrasi v1->v2 teruji tidak menghapus
      data tracker)
- [x] Pencarian menemukan catatan berdasarkan isi dan judul.
      (teruji unit test)

### 5.7 Jadwal bulanan dan bagikan jadwal (v0.3)

**Masalah.** Jadwal saat ini hanya hari ini dan besok; pengguna
kadang butuh jadwal sebulan untuk ditempel atau dibagikan.

Kebutuhan fungsional:

- Tabel jadwal satu bulan untuk lokasi aktif, hari ini disorot,
  dapat berpindah bulan.
- Bagikan sebagai gambar rapi (nama tempat, bulan, metode) dan
  sebagai teks; gambar dibuat di perangkat, tanpa unggahan.
- Cetak/simpan PDF dari jadwal bulanan bila memungkinkan dengan
  kerangka Android yang ada.

Kriteria penerimaan:

- [x] Jadwal bulanan sama dengan perhitungan harian untuk tanggal
      yang sama. (fungsi perhitungan yang sama; teruji unit test)
- [x] Gambar yang dibagikan terbaca jelas dan tidak terpotong.
      (gambar 1080px dibuat di perangkat; uji bagikan di perangkat
      pengguna menyusul)

---

### 5.8 Belajar: Al-Qur'an dan konten harian (v0.4)

**Masalah.** Tab Belajar masih placeholder. Ini fitur berkonten
terbesar, jadi sumber dan lisensi harus beres sebelum dibangun.

**User story.** Sebagai pengguna, saya ingin membaca Al-Qur'an dengan
terjemahan dan melanjutkan bacaan terakhir, serta mendapat konten
harian yang singkat.

Kebutuhan fungsional:

- Daftar surah, baca per ayat dengan teks Arab dan terjemahan
  Indonesia, ukuran huruf dapat diatur, mode gelap baca.
- Terakhir dibaca, penanda (bookmark) per ayat, pencarian surah.
- Asmaul Husna (99 nama, arti, penjelasan singkat bersumber).
- Hadits harian dan ayat harian di Beranda/Belajar, dengan sumber.
- Kalender Hijriah bulanan, hari-hari penting Islam, pengingat
  puasa sunnah (Senin-Kamis, Ayyamul Bidh, dan lain-lain) yang
  dapat dimatikan.
- Keputusan penyimpanan: bundel offline (APK membesar) atau unduh
  paket konten saat pertama dipakai (butuh jaringan dan penjelasan
  ukuran). Tentukan sebelum implementasi; catat di dokumen ini.
- Sumber teks/terjemahan/audio tilawah wajib berlisensi jelas dan
  dikreditkan. Jangan menyalin dari aplikasi/situs tanpa izin.

Kriteria penerimaan:

- [x] Teks Arab tampil benar dan nyaman dibaca di layar 320dp.
      (v0.4.0; pratinjau 320dp diinspeksi, perangkat pengguna
      belum teruji)
- [x] Terakhir dibaca dan penanda tersimpan lokal dan akurat.
      (SQLite skema v3; migrasi hanya menambah tabel)
- [x] Setiap konten memiliki sumber dan lisensi tercatat.
      (Tanzil Uthmani CC BY 3.0 verbatim; terjemahan Kemenag RI
      via Tanzil non-komersial; metadata Tanzil CC BY; lihat
      CREDITS.md)
- [x] Ukuran APK/unduhan dinyatakan terbuka ke pengguna sebelum
      mengunduh paket konten. (diputuskan dibundel offline sebagai
      aset terkompresi di APK; tidak ada unduhan konten)

### 5.9 Metode perhitungan dan banyak lokasi (v0.5)

**Masalah.** Sebagian pengguna mengikuti metode/mazhab berbeda atau
sering bepergian; saat ini metode terkunci Kemenag dan satu lokasi.

Kebutuhan fungsional:

- Pilihan metode: Kemenag RI (default), MWL, ISNA, Mesir, Makkah
  (Umm al-Qura), dan sudut kustom Subuh/Isya.
- Pilihan mazhab Ashar (Syafi'i/Hanafi) dan penyesuaian ihtiyath
  per sholat dalam menit (positif/negatif, batas wajar).
- Banyak lokasi tersimpan (nama, koordinat, nama tempat), satu
  lokasi aktif; mode perjalanan: tawarkan perbarui lokasi saat
  berpindah jauh, tanpa pelacakan latar belakang terus-menerus.
- Perubahan metode/lokasi langsung menghitung ulang jadwal,
  ilustrasi kartu, alarm adzan, pengingat, iqamah, dan widget.

Kriteria penerimaan:

- [x] Jadwal berubah sesuai parameter dan cocok dengan perhitungan
      rujukan metode tersebut dalam toleransi yang dinyatakan.
      (v0.5.0; unit test Rust tiap metode di Ciledug 26 Des 2026,
      Kemenag identik dengan v0.4)
- [x] Alarm lama tidak tersisa setelah metode/lokasi diganti.
      (penjadwalan ulang penuh dari pengaturan terkini, kode
      permintaan unik per jenis alarm; uji perangkat menyusul)
- [x] Nilai kustom di luar batas wajar ditolak dengan penjelasan.
      (sudut 10-25 derajat, ihtiyath -30..+30 menit, toast Bahasa
      Indonesia; teruji unit test)

### 5.10 Tema gelap dan aksesibilitas (v0.5)

Kebutuhan fungsional:

- Tema terang, gelap, dan mengikuti sistem; ilustrasi kartu dan
  ikon tetap terbaca di kedua tema.
- Ukuran huruf aplikasi dan huruf Arab dapat diperbesar; hormati
  skala huruf sistem tanpa layout rusak di 320dp.
- Kontras warna memenuhi keterbacaan, label aksesibilitas untuk
  ikon dan tombol, urutan fokus yang masuk akal untuk pembaca layar.
- Kurangi animasi bila pengaturan sistem memintanya.

Kriteria penerimaan:

- [x] Tidak ada teks terpotong pada skala huruf besar di 320dp.
      (v0.5.0; label pilihan dipersingkat, tabel bulanan menyesuaikan
      skala huruf, pratinjau 320dp diinspeksi; perangkat pengguna
      belum teruji)
- [x] Semua tombol ikon memiliki label aksesibilitas.
      (contentDescription pada tombol ikon/navigasi/baris pilihan)

### 5.11 Cadangan dan pulihkan data (v0.5)

**Masalah.** Data tracker, catatan, favorit, dan pengaturan hilang
bila ganti HP.

Kebutuhan fungsional:

- Ekspor satu berkas cadangan (JSON) berisi pengaturan, lokasi,
  tracker, catatan, favorit, dan riwayat dzikir; impor untuk
  memulihkan, dengan pratinjau isi dan konfirmasi sebelum menimpa.
- Berkas dibagikan/disimpan lewat pemilih berkas Android; aplikasi
  tidak mengunggah cadangan ke mana pun.
- Format berversi agar cadangan lama tetap dapat diimpor.

Kriteria penerimaan:

- [x] Ekspor lalu impor di instalasi bersih memulihkan data yang sama.
      (v0.5.0; roundtrip JSON teruji unit test termasuk tipe prefs
      persis dan teks Arab; impor database satu transaksi)
- [x] Berkas rusak/bukan cadangan ditolak tanpa merusak data saat ini.
      (validasi ketat format/versi/tabel/kolom/tipe sebelum konfirmasi;
      teruji unit test)

### 5.12 Mode Ramadhan (v1.0)

Kebutuhan fungsional:

- Jadwal imsak, Subuh, dan Maghrib (berbuka) menonjol selama
  Ramadhan menurut kalender Hijriah perangkat, dengan catatan
  bahwa penetapan resmi dapat berbeda.
- Pengingat sahur dan berbuka, hitung mundur berbuka di Beranda
  dan widget.
- Tracker puasa dan tarawih, catatan qadha puasa.
- Ilustrasi kartu khusus Ramadhan (gaya sama, tanpa emoji).

Kriteria penerimaan:

- [x] Mode Ramadhan aktif/nonaktif pada tanggal yang benar menurut
      kalender yang dipakai dan dapat dimatikan manual.
- [x] Pengingat sahur/berbuka memakai alarm eksak saat aplikasi
      ditutup (terverifikasi logika + unit test; uji bunyi di
      perangkat pengguna masih menunggu).

### 5.13 Kalkulator zakat (v1.0)

Kebutuhan fungsional:

- Zakat penghasilan, tabungan/emas, dan fitrah dengan nisab,
  haul, dan harga emas yang dapat diubah pengguna; tampilkan
  rumus dan asumsi secara terbuka.
- Pengingat zakat opsional; hasil dapat dibagikan sebagai teks.
- Nyatakan bahwa hasil adalah perkiraan bantu hitung, bukan fatwa;
  arahkan ke lembaga amil/ulama setempat untuk kepastian.

Kriteria penerimaan:

- [x] Perhitungan cocok dengan contoh hitung yang ditampilkan di
      dalam aplikasi.
- [x] Mengubah harga emas/nisab mengubah hasil (tombol Simpan
      Harga & Hitung).

### 5.14 Kesiapan rilis Play Store (v1.0)

- Kunci signing rilis milik pemilik produk, disimpan aman di luar
  repo; build rilis terpisah dari debug.
- Dukungan multi-ABI (arm64 dan armeabi-v7a minimal) atau
  App Bundle; uji di perangkat kecil dan Android lama (API 26+).
- Kebijakan privasi, formulir keamanan data Play Console yang
  jujur (lokasi, notifikasi, alarm eksak), ikon dan tangkapan
  layar toko, deskripsi Bahasa Indonesia.
- Kebijakan alarm eksak Play Store ditinjau ulang sebelum rilis;
  siapkan penjelasan fungsi inti adzan.
- Laporan crash hanya bila opt-in dan tanpa data pribadi.

---

## 6. Kebutuhan UX/UI

- Identitas visual dipertahankan: latar krem, biru kartu jadwal,
  hijau teal, kartu membulat, ubin menu warna-warni, ilustrasi
  masjid pagi/siang/sore/malam.
- Satu grid margin (16dp pada layar sempit, 20dp pada layar lebih
  lebar), spacing konsisten, semua kartu sejajar tepi kiri-kanan.
- Kolom dan tombol yang setara harus sama lebar/tinggi; label
  menu dan navigasi tepat di tengah; tidak ada elemen tertutup
  navigasi bawah (beri padding bawah pada konten gulir).
- Ikon hanya SVG/vector drawable satu gaya (Lucide). Dilarang
  emoji/emotikon dan glif pengganti ikon di UI, toast, dan
  notifikasi.
- Setiap layar baru diuji rancangannya pada lebar 320dp, 360dp,
  dan 412dp, serta skala huruf besar; sertakan pratinjau gambar
  dan inspeksi visual sebelum menyatakan selesai.
- Bahasa UI Bahasa Indonesia, singkat, sopan, tidak menghakimi
  (khususnya tracker dan pengingat).

## 7. Kebutuhan teknis dan data

- Perhitungan jadwal/kiblat tetap di Rust dan teruji unit test;
  fitur baru yang berupa perhitungan murni (metode, zakat, kalender)
  diutamakan di Rust agar teruji dan dapat dipakai ulang.
- Penyimpanan lokal terstruktur untuk tracker, catatan, favorit,
  lokasi, dan riwayat; skema berversi dengan migrasi yang diuji.
  Keputusan teknologi penyimpanan (SQLite langsung atau pustaka)
  dicatat di dokumen ini sebelum implementasi v0.2.
- Alarm: adzan, pengingat, iqamah, sahur/berbuka memakai mekanisme
  yang sama dan dijadwalkan ulang pada boot, perubahan jam/zona
  waktu, lokasi, metode, dan pengaturan. Cegah alarm ganda dan
  alarm sisa dari pengaturan lama.
- Batasan Android dinyatakan jujur di UI: aplikasi yang di-force
  stop atau HP mati tidak dapat berbunyi; penghemat baterai OEM
  dapat menunda; izin alarm eksak dan notifikasi harus diberikan.
- Performa: aplikasi terbuka cepat di HP kelas bawah, hitung
  mundur tidak membangunkan perangkat tiap detik di latar belakang,
  widget tidak memperbarui berlebihan.
- Ukuran: jaga APK tetap ramping; konten besar (Al-Qur'an, audio)
  sebagai paket unduhan opsional bila membengkakkan APK.
- Pengujian tiap rilis: unit test Rust dan Kotlin, verifikasi APK
  (aapt, apksigner, zipalign, isi berkas), pratinjau layout layar
  kecil, dan uji manual adzan/pengingat saat aplikasi ditutup.

### Model data awal (usulan)

| Entitas | Isi pokok |
|---|---|
| `Location` | nama tampilan, koordinat, nama tempat, sumber (GPS/manual/demo), aktif |
| `PrayerSettings` | metode, mazhab, ihtiyath per sholat, saklar adzan/pengingat/iqamah per sholat |
| `PrayerLog` | tanggal, sholat, status (sudah/berjamaah/qadha/kosong), diubah pada |
| `QadhaDebt` | sholat, jumlah utang |
| `DuaFavorite` | id do'a, ditambahkan pada |
| `DhikrSession` | dzikir, jumlah, target, tanggal |
| `Note` | judul, isi, pin, dibuat/diubah pada |
| `Bookmark` | surah, ayat, dibuat pada |
| `FastLog` | tanggal Hijriah/Masehi, status puasa/tarawih |

## 8. Konten, lisensi, dan privasi

- Setiap teks do'a, ayat, terjemahan, hadits, Asmaul Husna, dan
  audio wajib memiliki sumber dan lisensi yang diverifikasi di
  sumber aslinya, lalu dicatat di `CREDITS.md` dan layar kredit.
  Rekaman/teks terkenal dari agregator tanpa kejelasan hak tidak
  boleh dibundel.
- Data lokasi, tracker, catatan, dan riwayat ibadah adalah data
  sensitif: simpan lokal, jangan kirim ke server, jangan pakai
  untuk iklan/analitik. Jaringan hanya untuk geocoder nama tempat
  dan unduhan konten opsional yang disetujui pengguna, dan itu
  dijelaskan di UI serta kebijakan privasi.
- Izin diminta seperlunya dan pada saat dibutuhkan, dengan
  penjelasan Bahasa Indonesia: lokasi, notifikasi, alarm eksak,
  bebas hemat baterai.
- Ekspor cadangan adalah tindakan pengguna; aplikasi tidak
  mengunggah cadangan.

## 9. Metrik keberhasilan

Karena tanpa analitik pihak ketiga, metrik awal bersifat kualitatif
dan dari pengujian:

- Adzan, pengingat, dan iqamah berbunyi tepat waktu saat aplikasi
  ditutup pada perangkat uji, termasuk setelah restart.
- Tidak ada laporan layout terpotong/bertumpuk pada layar kecil.
- Pengguna dapat menyelesaikan tugas utama (lihat jadwal, kiblat,
  tandai tracker, baca do'a, dzikir) tanpa bantuan.
- Ukuran APK dan pemakaian baterai tetap ringan; tidak ada keluhan
  baterai boros.
- Bila kelak ada analitik, harus opt-in, anonim, dan dinyatakan
  terbuka. Keputusan itu di luar PRD ini.

## 10. Risiko dan mitigasi

| Risiko | Mitigasi |
|---|---|
| Alarm ditunda penghemat baterai OEM | Panduan izin di aplikasi, uji adzan, fallback alarm tidak-eksak |
| Konten keagamaan salah sumber/lisensi | Verifikasi di sumber asli, kredit, tinjauan sebelum bundel |
| APK membengkak oleh Al-Qur'an/audio | Paket konten unduhan opsional, kompresi, batas ukuran |
| Layout rusak di layar kecil/huruf besar | Grid simetris, pratinjau 320dp, inspeksi visual tiap layar |
| Data pengguna hilang saat migrasi | Skema berversi, uji migrasi, ekspor cadangan |
| Perbedaan pendapat metode/kalender | Pilihan metode terbuka, catatan penetapan resmi dapat berbeda |
| Kebijakan Play Store soal alarm eksak | Tinjau kebijakan sebelum rilis, siapkan justifikasi fungsi inti |

## 11. Pertanyaan terbuka untuk pemilik produk

Keputusan berikut belum diambil. Agent tidak boleh mengarang
jawabannya; tanyakan atau tandai sebagai usulan.

1. Prioritas pertama setelah v0.1.1: tracker/pengingat (v0.2)
   atau do'a/dzikir (v0.3)?
2. Al-Qur'an dibundel offline atau diunduh sebagai paket konten?
   Sumber teks dan terjemahan mana yang dipakai?
3. Apakah target akhirnya Play Store, atau cukup APK langsung?
4. Nama dan identitas final tetap "Qiblatku"? Logo/ikon saat ini
   dipertahankan?
5. Apakah perlu bahasa selain Indonesia (Inggris/Arab) dan kapan?
6. Batas ukuran APK yang dapat diterima untuk HP pengguna?

## 12. Daftar periksa agent sebelum menyatakan fitur selesai

- [ ] Baca PRD ini dan `README.md`; kerjakan sesuai tahap dan
      perbarui kotak centang status di Bagian 4.
- [ ] Tidak ada emoji/emotikon baru; ikon SVG satu gaya.
- [ ] Layout simetris dan teruji rancangan pada 320–360dp;
      pratinjau gambar sudah diinspeksi visual.
- [ ] Fitur bekerja offline kecuali yang dinyatakan butuh jaringan.
- [ ] Data baru tersimpan lokal, ikut ekspor cadangan, dan
      migrasinya teruji.
- [ ] Konten baru memiliki sumber dan lisensi tercatat di
      `CREDITS.md`.
- [ ] Unit test Rust/Kotlin lolos; APK dibangun dan diverifikasi
      (versi naik, tanda tangan sama untuk update di tempat,
      aapt/apksigner/zipalign, isi APK).
- [ ] README diperbarui; keterbatasan dinyatakan jujur.
- [ ] APK dikirim ke pengguna sebagai tautan unduhan dengan masa
      berlaku, disertai ringkasan perubahan Bahasa Indonesia dan
      permintaan tangkapan layar dari perangkat pengguna.
