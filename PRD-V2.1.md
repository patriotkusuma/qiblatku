# PRD v2.1 — Pengembangan Qiblatku Setelah v2.0.0

Dokumen ini adalah pengingat agent untuk pengembangan Qiblatku
setelah v2.0.0, disusun dari riset mendalam kebutuhan aplikasi
Muslim Indonesia pada 27 Desember 2026. Dokumen ini melanjutkan
[PRD.md](PRD.md) (v0.2–v1.0) dan
[PRD-LANJUTAN.md](PRD-LANJUTAN.md) (v1.1–v2.0). Bila ada
pertentangan, aturan permanen pemilik di PRD-LANJUTAN Bagian 1.2
dan keputusan pemilik terbaru yang menang; catat perubahan di
dokumen ini.

**Status:** v2.0.2 (27 Desember 2026) merombak UI Pengaturan atas
laporan pemilik yang bingung melihatnya. Aturan permanen UI
pengaturan awam: layar utama Pengaturan hanya lima kelompok
besar (Adzan dan pengingat, Lokasi dan jadwal, Tampilan dan
bahasa, Data dan cadangan, Bantuan dan tentang) dengan ikon,
judul pendek, keterangan satu baris bahasa awam, dan nilai
sekarang di kanan; ada pencarian pengaturan; rincian masuk
sublayar per kelompok dengan tombol kembali yang jelas; izin
adzan dan uji adzan 1 menit mudah ditemukan di kelompok
Adzan; semua pengaturan lama tetap berfungsi dan nilainya
tidak berubah. v2.0.1 (27 Desember 2026) mengerjakan perbaikan awal
keandalan adzan dari laporan pemilik di POCO M3 (Xiaomi MIUI):
adzan tidak jalan saat aplikasi ditutup. Akar paling mungkin dari
kode: izin alarm tepat waktu Android 12+ belum tentu aktif sehingga
alarm jatuh ke tidak-eksak tanpa peringatan di Beranda, dan MIUI
dapat menolak pemutar latar tanpa jejak. v2.0.1 menambah peringatan
izin Beranda, catatan adzan terjadwal/berbunyi/gagal di Bantuan,
pemberitahuan cadangan, uji adzan 1 menit, dan panduan MIUI
(Mulai otomatis nyala, Penghemat baterai Tanpa batasan, kunci di
aplikasi terakhir, notifikasi dan alarm tepat waktu diizinkan).
POCO M3 masuk matriks uji keandalan adzan. Pada 29 Desember 2026
pemilik mengonfirmasi adzan berbunyi di jam asli saat aplikasi
ditutup, dan menyetujui urutan tahap 2 sampai 5 (kalender
penetapan Indonesia dan imsakiyah, hafalan dan murajaah,
Al-Qur'an mendalam, halal dan tempat) dikerjakan berurutan
otomatis sesudah v2.3.1 Al-Qur'an di Beranda.
Pemilik meminta PRD ini dibuat pada 27 Desember 2026 setelah
melihat ringkasan riset; urutan tahap di bawah adalah rekomendasi
riset yang dapat diubah pemilik.

**Sumber riset:** laporan riset mendalam 27 Desember 2026
(`research_notes/qiblatku-kebutuhan-aplikasi-20261227-0355/report.md`
di ruang kerja pemilik, tidak ikut repo publik). Metode riset:
sumber publik dibaca lewat web index, bukan live browser; ulasan
Play/App Store yang terindeks adalah sampel, **bukan statistik
representatif**. Survei representatif fitur aplikasi Muslim paling
dicari di Indonesia **tidak ditemukan**. Angka dalam dokumen ini
dikutip apa adanya dari sumbernya dengan tautan; agent tidak boleh
mengarang statistik baru.

---

## 1. Ringkasan temuan riset

### 1.1 Keluhan terbesar: keandalan dan monetisasi, bukan kurang fitur

Pola berulang lintas aplikasi Muslim populer di Indonesia:

- **Adzan tidak bunyi atau terlambat.** Muslim Pro: adzan tidak
  bunyi di Samsung A73, notifikasi tidak jalan setelah restart dan
  sering ditunda sistem di Mi 11T Pro
  (https://play.google.com/store/apps/details?id=com.bitsmedia.android.muslimpro&hl=id&gl=US).
  ShalatKu: adzan sering tidak berbunyi meski izin baterai dan
  autostart sudah diberikan
  (https://play.google.com/store/apps/details?id=com.kodelokus.prayertime&hl=id).
  Athan: suara adzan kadang hilang, hanya pemberitahuan
  (https://play.google.com/store/apps/details?id=com.athan&hl=id&gl=US).
  Pengembang Jadwal Sholat Dalfindo sendiri menjawab bahwa sejak
  2017 aplikasi kecil "dibunuh di latar belakang" oleh
  Xiaomi/Samsung/Vivo/Oppo demi baterai dan pengguna harus
  mengaktifkan Auto-Start manual
  (https://play.google.com/store/apps/details?id=com.andi.waktusholatdankiblat&hl=en_US).
  Mekanismenya Doze, standby bucket, dan manajer baterai OEM;
  alarm tepat waktu memerlukan izin sejak Android 12–14.
- **Iklan mengganggu, bahkan tidak pantas.** Umma: iklan setiap
  masuk pilihan baru, sebagian masuk ke situs judi online, dan
  keluhan Desember 2026 "banyak sekali iklan, harus bayar premium"
  (https://play.google.com/store/apps/details?id=com.muslim.android&hl=in&gl=id).
  Muslim Pro: iklan setelah membaca Qur'an dinilai tidak pantas,
  widget terkunci setelah upgrade
  (https://apps.apple.com/id/app/muslim-pro-jadwal-sholat-azan/id388389451?l=id).
  Al-Qur'an Indonesia: iklan terlalu lama saat mengecek waktu
  sholat sampai "keburu dengar adzan duluan"
  (https://play.google.com/store/apps/details?id=com.andi.alquran.id&hl=in&gl=US).
- **Fitur dasar dikunci premium dan langganan.** Widget, koreksi
  hafalan AI (Tarteel, Qara'a), dan fitur dasar lain di balik
  langganan; keluhan restore pembelian gagal juga muncul.
- **Kiblat berubah-ubah.** Kompas magnetometer bisa meleset
  10–20° bila tidak terkalibrasi, dekat logam atau casing
  magnetik, dan sebagian HP murah tidak punya magnetometer.
- **Permintaan fitur yang terlihat dari ulasan:** pengingat
  15 menit sebelum sholat, widget tegak memuat imsak dan terbit,
  pilihan suara adzan lebih banyak, pencarian Qur'an kata Arab,
  qari lebih banyak, mushaf per halaman seperti cetak, bookmark,
  mode gelap, ukuran font Arab, offline penuh, dan ringan untuk
  HP spek rendah.

Kesimpulan riset: Qiblatku yang tanpa iklan dan tanpa akun sudah
menjawab keluhan ini di atas kertas, **asal adzannya benar-benar
bunyi di HP Indonesia kelas menengah-bawah**. Kepercayaan
keandalan mendahului fitur baru.

### 1.2 Kebutuhan aplikasi Muslim umum Indonesia

Riset menilai kebutuhan per bidang, bukan hanya sholat:

| Bidang | Nilai untuk Indonesia | Bisa tanpa server? |
|---|---|---|
| Qur'an dan hafalan | Tinggi | Ya: SRS, sembunyi ayat, rekam-bandingkan, tafsir paket unduhan. AI akurat: tidak |
| Belajar agama dan tajwid | Tinggi | Sebagian: materi dan kuis offline ya; setor ustadz/koreksi live tidak |
| Do'a dan dzikir | Tinggi, sudah ada | Ya |
| Puasa dan Ramadhan | Tinggi musiman | Ya: paket data tahunan berlabel resmi/perkiraan |
| Zakat/infak/sedekah | Tinggi | Hitung, pengingat, tautan resmi ya; menerima pembayaran tidak |
| Halal dan makanan | Tinggi dan naik | Cek via tautan resmi dan OpenStreetMap ya; database sertifikat sendiri tidak |
| Keuangan syariah | Sedang | Edukasi/kalkulator ya; produk/transaksi tidak (regulasi OJK) |
| Kajian dan komunitas | Tinggi | Komunitas/live tidak; direktori tautan terkurasi ya |
| Keluarga dan anak | Tinggi | Ya: mode anak ringan tanpa akun/iklan |
| Pernikahan | Sedang, momen hidup | Checklist pranikah dan tautan SIMKAH/Bimwin ya; taaruf tidak |
| Umrah dan haji | Tinggi bagi segmen | Panduan manasik offline ya; booking/visa tidak |
| Dakwah dan konten | Tinggi | Tautan/kurasi dan kartu ayat ya; hosting video tidak |
| Kesehatan dan gaya hidup muslimah | Tinggi, kurang dilayani | Ya, lokal dan privat, dengan disclaimer |
| Kalender dan hari besar | Tinggi khas Indonesia | Ya: paket penetapan tahunan berlabel sumber |
| Masjid dan lingkungan | Tinggi | OpenStreetMap dan tautan SIMAS ya; data kegiatan masjid tidak tanpa mitra |
| Bahasa Arab | Sedang–tinggi | Kosakata Qur'ani dan flashcard SRS ya; kursus percakapan penuh tidak |

Kebutuhan khas Indonesia yang bernilai tinggi dan bisa offline:
label penetapan resmi sidang isbat Kemenag versus KHGT
Muhammadiyah, imsakiyah per kota yang bisa dibagikan dan dicetak,
metode Kemenag yang transparan, kalibrasi kiblat,
masjid/musholla terdekat, nisab zakat BAZNAS tahun berjalan, dan
cek halal resmi BPJPH.

Tren 2025–2026 yang realistis untuk pengembang tunggal biaya
nol: hafalan pengulangan berjeda (SRS) dan rekam-bandingkan,
gamifikasi kebiasaan lokal tanpa papan peringkat publik, widget
dan Wear OS yang sinkron, mode fokus senyap saat sholat, konten
pendek lewat tautan keluar, bahasa daerah dari data Kemenag.
Tidak realistis sekarang: koreksi tajwid AI akurat, komunitas dan
kajian live, pembayaran, video streaming.

### 1.3 Sumber data resmi yang ditemukan riset

Rincian dan syaratnya di Bagian 6. Ringkasnya: SIHAT Kemenag
membuka API jadwal salat dengan pendaftaran, token, dan atribusi;
API Qur'an Kemenag (LPMQ) menyediakan JSON Mushaf Standar
Indonesia; BAZNAS menerbitkan nisab dan kalkulator; SIMAS gratis
diakses tetapi API publik berlisensi tidak ditemukan; BPJPH
menyediakan pencarian sertifikat publik tetapi API resmi terbuka
tidak ditemukan; OpenStreetMap jelas ODbL dengan atribusi dan
share-alike.

---

## 2. Kondisi Qiblatku v2.0.0

### 2.1 Inventaris fitur yang sudah ada

| Bidang | Sudah ada di v2.0.0 |
|---|---|
| Sholat dan kiblat | Jadwal metode Kemenag dan metode lain (MWL, ISNA, Mesir, Makkah, kustom, mazhab Ashar, ihtiyath), adzan otomatis aplikasi tertutup, empat muadzin berlisensi plus berkas sendiri, pengingat sebelum adzan, iqamah, kompas kiblat, GPS dengan nama tempat, banyak lokasi tersimpan, jadwal bulanan bagikan gambar/teks, dua widget berilustrasi pagi/siang/sore/malam |
| Qur'an dan belajar | Al-Qur'an offline 114 surah berharakat dan tanda waqaf, terjemahan Indonesia Kemenag, basmalah bukan ayat, murottal per ayat/per surah dua qari dengan unduhan offline, belajar tajwid 8 pelajaran dan kuis (diperluas v2.0.3 menjadi 21 pelajaran bertahap, 41 soal kuis per bab, dan glosarium), Asmaul Husna, ayat dan hadits harian, kalender Masehi–Hijriah |
| Do'a, dzikir, kebiasaan | 35 do'a harian, dzikir/tasbih dan rangkaian setelah sholat, tracker sholat, target dan ringkasan kebiasaan mingguan, catatan ibadah |
| Puasa, Ramadhan, zakat | Pengingat puasa sunnah, mode Ramadhan (imsak, berbuka, tracker puasa/tarawih), kalkulator zakat penghasilan/tabungan/fitrah |
| Masjid | Masjid/musholla terdekat dari OpenStreetMap, radius sampai 20 km, favorit, rute ke aplikasi peta |
| Platform | Splash animasi, panduan interaktif pertama kali, bahasa Indonesia/Inggris, tema terang/gelap, ukuran huruf, tablet/lipat dua kolom, cadangan JSON dan cadangan terenkripsi kata sandi, Wear OS sederhana, tanpa iklan, tanpa akun, offline-first |

Distribusi: repo publik GitHub
https://github.com/patriotkusuma/qiblatku dan GitHub Releases
v2.0.0 berisi APK HP dan Wear. Play Store ditunda pemilik karena
biaya akun pengembang.

### 2.2 Kelebihan

- **Tanpa iklan, tanpa akun, gratis penuh.** Langsung menjawab
  keluhan teratas pengguna aplikasi pesaing.
- **Offline-first dan metode Kemenag.** Jadwal, kiblat, Qur'an,
  do'a, dzikir, tracker bekerja tanpa internet; relevan untuk
  pengguna Indonesia dan HP spek rendah.
- **Fitur sudah luas** untuk pengembang tunggal: sholat, Qur'an,
  murottal, tajwid, tracker, zakat, masjid, widget, Wear OS,
  setara fitur inti aplikasi besar versi gratis tanpa paywall.
- **Privasi lokal.** Data ibadah tersimpan di HP, cadangan
  terenkripsi tanpa server.
- **UI bahasa awam dan bersih dari catatan dev**, tanpa emoji,
  ikon SVG, simetris di layar kecil, tema gelap terbaca.

Catatan kejujuran riset: belum ada ulasan atau rating publik
Qiblatku yang ditemukan, jadi kelebihan di atas adalah keunggulan
desain dan klaim, belum terbukti oleh pengguna luas.

### 2.3 Kekurangan dan yang belum teruji

1. **Distribusi dan kepercayaan.** Di luar Play Store berarti
   tidak ditemukan lewat pencarian Play, tidak ada rating,
   instalasi APK memicu peringatan, pembaruan tidak otomatis.
   Riset mencatat verifikasi pengembang Android mulai
   diberlakukan 30 September 2026 di Indonesia untuk toko
   tertentu dan direncanakan meluas global 2027, dengan alur
   tunggu 24 jam untuk pengembang tak terverifikasi; ini risiko
   nyata bagi distribusi APK dan wajib dievaluasi pemilik
   (sumber riset:
   https://droidports.com/guides/android-sideloading-rules-developer-verification/).
2. **Adzan belum terbukti di banyak merek HP.** Baru teruji di HP
   pemilik. Belum ada matriks uji Samsung, Xiaomi/Redmi/POCO,
   Oppo/Realme, Vivo, Infinix/Tecno, Android lama–baru, restart,
   Doze, mode jangan ganggu.
3. **Wear OS belum sinkron.** Jam memakai lokasi contoh, belum
   mengikuti lokasi, metode, dan tracker HP; belum teruji di jam
   fisik. Klaimnya harus diturunkan atau disinkronkan.
4. **Murottal bergantung layanan luar.** Audio diputar dan
   diunduh dari MP3Quran.net atas izin umum situsnya; hak
   qari/penerbit rekaman tidak dirinci. Bila pemegang hak
   keberatan, sumber harus diganti.
5. **Data masjid bergantung OpenStreetMap.** Cakupannya tidak
   merata dibanding SIMAS Kemenag yang mencatat 320.219 masjid
   dan 396.540 mushalla terdaftar (dibaca riset 27 Desember 2026:
   https://simas.kemenag.go.id/?hl=id-ID). Tanpa label sumber
   dan tanggal, pengguna menyalahkan aplikasi saat masjid dekat
   rumah tidak muncul. Bug parser yang membuat hasil nihil sudah
   diperbaiki v1.4.1, tetapi kelengkapan data tetap bergantung
   daerah.
6. **Belum ada** hafalan terjadwal, tafsir, pencarian kata Arab,
   mushaf per halaman, cek halal, mode anak/keluarga, mode
   muslimah, panduan umrah/haji, bahasa Arab, keuangan syariah,
   kajian, komunitas. Sebagian memang sengaja dihindari
   (Bagian 7).
7. **Terjemahan ayat hanya Bahasa Indonesia** (Kemenag via
   Tanzil, non-komersial). Mode Inggris menerjemahkan UI, bukan
   ayat. Bahasa daerah belum ada.
8. **Kunci rilis pemilik tunggal.** Cadangan terenkripsi keystore
   dan kredensial oleh pemilik belum terkonfirmasi; kehilangan
   kunci berarti aplikasi tidak dapat diperbarui lagi.
9. **Lisensi konten perlu audit berkala.** Teks dan terjemahan
   Qur'an, hadits, do'a, audio adzan dan murottal, ilustrasi,
   font, ikon: masing-masing tercatat di CREDITS.md, tetapi
   perubahan sumber atau komersialisasi mewajibkan peninjauan
   ulang, terutama terjemahan Kemenag non-komersial.
10. **Widget dan ABI 32-bit** belum terkonfirmasi di launcher dan
    HP 32-bit pengguna luas.

Kesimpulan riset yang diadopsi dokumen ini: Qiblatku sudah luas,
tetapi belum terbukti. Kekurangan terpenting adalah bukti
keandalan, distribusi, dan lisensi, bukan fitur baru.

---

## 3. Prinsip tetap

Prinsip berikut tidak boleh mundur di tahap mana pun:

1. **Biaya nol** untuk tahap aktif. Tidak ada akun berbayar,
   langganan, atau server berbayar sebagai syarat. Opsi berbayar
   dicatat ditunda dengan pemicu membukanya.
2. **Tanpa iklan, tanpa akun, tanpa server untuk fitur inti.**
   Fitur inti penuh tanpa login. Data ibadah, lokasi, tracker,
   catatan, hafalan, dan pengaturan tersimpan lokal.
3. **Offline-first.** Internet hanya untuk fitur yang
   membutuhkannya (murottal, masjid terdekat, cek halal lewat
   tautan, paket data unduhan) dan selalu atas tindakan pengguna
   dengan penjelasan bahasa awam.
4. **UI bersih dari catatan dev.** Istilah internal, catatan
   lisensi gaya laporan, dan keterbatasan teknis agent tidak
   tampil di UI. Yang boleh: atribusi ringkas di layar
   Sumber & terima kasih, keterangan privasi sederhana, versi di
   Tentang, pesan kesalahan bahasa awam. Catatan dev hanya di
   dokumen repo.
5. **Tanpa emotikon/emoji**, ikon SVG/vector satu gaya.
6. **Simetris dan terbaca di layar kecil 320–412dp**, target
   sentuh minimal sekitar 44dp, tema terang dan gelap sama-sama
   terbaca, layar baru dipratinjau 320dp dan diinspeksi visual.
7. **Bahasa awam** Bahasa Indonesia, dan Inggris mengikuti
   pilihan bahasa. Istilah ibadah dijelaskan singkat.
8. **Konten berlisensi jelas.** Teks, terjemahan, tafsir, audio,
   data, font, ilustrasi hanya dari sumber yang lisensinya
   diverifikasi di sumber aslinya, tercatat di CREDITS.md dan
   layar kredit. Jangan mengarang lisensi, jangan scraping tanpa
   izin, jangan menanam token API di APK.
9. **Kejujuran label sumber.** Data resmi, perkiraan, dan data
   komunitas dibedakan jelas di UI dengan sumber dan tanggalnya.
   Jangan mengklaim resmi sebelum penetapan resmi terbit.
10. **Play Store ditunda** oleh pemilik karena biaya. Bukan
    syarat tahap aktif; dokumen dan aset persiapannya disimpan.
    Pemicu membuka lagi: pemilik siap dan ada dana, atau aturan
    verifikasi pengembang membuat distribusi APK tidak lagi
    layak dan pemilik memutuskan lain.
11. **Satu tahap, satu janji.** Tiap tahap punya definisi selesai
    terukur. Fitur tahap berikutnya tidak dicampur tanpa dicatat.
12. **Tidak menghakimi.** Bahasa tracker, hafalan, dan pengingat
    menyemangati; tanpa papan peringkat publik ibadah.
13. **Tanpa donasi, ada halaman pengembang** (keputusan pemilik
    2026-12-28, dirilis v2.3.0). Qiblatku gratis non-komersial dan
    tidak menerima donasi lewat aplikasi; tidak ada tombol/fitur
    donasi di mana pun. Sebagai gantinya ada halaman Tentang
    pengembang ber-UI sendiri: Patriot Kusuma Sejati, GitHub
    @patriotkusuma, kode Qiblatku, Instagram @patriotkusuma,
    situs patriotkusuma.my.id, email
    patriot.kusumasejati@gmail.com untuk kritik, saran, koreksi
    isi — secara eksplisit menyambut ustadz/guru — dan kolaborasi,
    dibingkai silaturahmi. Dukungan terbaik adalah kritik, saran,
    koreksi, dan doa.
14. **Peta ilustrasi sendiri dan panduan dalam aplikasi**
    (keputusan pemilik 2026-12-28, dirilis v2.3.0). Masjid
    Terdekat punya UI peta ilustrasi buatan sendiri dan panduan
    perjalanan di dalam Qiblatku; pengguna tidak dipaksa membuka
    aplikasi peta lain. Ubin tile.openstreetmap.org tetap tidak
    dipakai (kebijakan ubin OSM); jalan digambar di canvas dari
    geometri OpenStreetMap (Overpass), rute mengikuti jalan dari
    OSRM FOSSGIS dengan syarat pemakaian wajar non-komersial,
    atribusi OpenStreetMap terlihat, lokasi hanya selama layar
    panduan terbuka, dan cadangan arah lurus berlabel jujur bila
    rute gagal diambil.

### 3.1 Arah jangka panjang yang disetujui pemilik (2026-12-28)

Pemilik menyetujui arah ini dan mengizinkannya masuk PRD:
Qiblatku **bukan super-app**, melainkan teman ibadah harian
keluarga Indonesia yang offline, tanpa iklan, tanpa akun, gratis
non-komersial tanpa donasi. Urutan pendalaman berikutnya setelah
v2.3.0: (a) kalender penetapan Indonesia (acuan Kemenag sidang
isbat / Muhammadiyah KHGT, label resmi vs perkiraan) + imsakiyah
yang bisa dibagikan/dicetak; (b) hafalan dan murajaah terjadwal
(SRS, sembunyi ayat bertahap, rekam-bandingkan lokal, tanpa
klaim koreksi AI); (c) Qur'an mendalam offline (cari kata Arab
dan Indonesia, mushaf per halaman, tafsir ringkas hanya bila
lisensi jelas); (d) halal dan tempat (cek resmi BPJPH lewat
tautan resmi, tempat halal/masjid berlabel sumber). Jauh nanti
hanya bila pengguna ramai: mode anak/keluarga, panduan
muslimah/qadha, bahasa Arab Qur'ani, panduan umrah/haji
offline, edukasi keuangan syariah, bahasa daerah, Android
TV/jam masjid. Tetap hindari: komunitas/chat, kajian live,
pembayaran zakat/infak, booking umrah, taaruf, AI fatwa,
iklan/langganan pengunci fitur dasar (rincian Bagian 7).

### 3.2 Kekurangan yang diakui pemilik sebagai prioritas perbaikan (2026-12-28)

Pemilik menyetujui daftar kekurangan ini apa adanya.
Kesimpulan yang disetujui: **kekurangan terbesar adalah bukti
keandalan dan distribusi, bukan kurang fitur.**

1. **Adzan belum terbukti luas.** Uji 1 menit di POCO M3
   berhasil; adzan waktu sholat asli saat aplikasi tertutup
   belum terkonfirmasi. Merek lain, restart, mode jangan
   ganggu, dan hemat baterai agresif belum masuk matriks uji.
2. **Distribusi dan pembaruan lemah.** Belum Play Store karena
   biaya; pasang APK manual; belum ada cek versi baru di dalam
   aplikasi — jadikan item perbaikan terencana berikutnya: cek
   rilis resmi hanya atas tindakan pengguna atau berkala sangat
   ringan, tanpa akun/analitik, bahasa awam. Landing page dan
   README yang tertinggal versi diperbaiki di v2.3.0.
3. **Belum terbukti pengguna nyata.** Belum ada ulasan publik;
   tanpa analitik (sengaja, demi privasi) pemakaian dan error
   di HP orang lain tidak terlihat. Pertahankan privasi; cari
   umpan balik sukarela lewat halaman pengembang.
4. **Data/lisensi bergantung pihak luar.** Masjid OpenStreetMap
   tidak selengkap SIMAS Kemenag; murottal bergantung
   MP3Quran; terjemahan ayat Kemenag hanya non-komersial.
5. **Fitur belum ada** sesuai urutan Bagian 3.1.
6. **Wear OS belum sinkron** dengan HP dan belum teruji di jam
   fisik; redesign menunggu penilaian pemilik di layar kecil.
7. **Cadangan terenkripsi kunci rilis oleh pemilik belum
   terkonfirmasi** dan tetap tugas pemilik yang mendesak;
   kehilangan kunci berarti aplikasi tidak dapat diperbarui.

---

## 4. Peta jalan bertahap v2.4–v3.0

Urutan mengikuti rekomendasi riset dan persetujuan pemilik
2026-12-28 (Bagian 3.1): kekhasan Indonesia lebih dulu, lalu
hafalan, Qur'an mendalam, dan halal; alasan tiap tahap dicatat
pada tahapnya.

**Pemetaan nomor lama ke nomor baru (agar tidak bentrok dengan
rilis nyata):** nomor v2.1–v2.2.x sudah terpakai untuk rilis
Qur'an/tajwid/redesign/qari (v2.1.0 warna tajwid dan mode
Pemula/Anak, v2.1.1–v2.1.4 revisi bacaan dan qari, v2.2.0
redesign layar baca/widget, v2.2.1 dropdown 20 qari) dan
v2.3.0 untuk halaman pengembang + peta/panduan masjid dalam
aplikasi. Karena itu tahap lama v2.2 kalender menjadi **v2.4**,
v2.3 hafalan menjadi **v2.5**, v2.4 Qur'an mendalam menjadi
**v2.6**, v2.5 halal menjadi **v2.7**; v3.0 bila ramai tidak
berubah. Keandalan adzan (tahap lama v2.1) bukan lagi tahap
bernomor, melainkan perbaikan berjalan yang belum selesai
buktinya (Bagian 3.2 nomor 1 dan 4.1).

| Tahap | Fokus | Alasan urutan |
|---|---|---|
| (berjalan) | Keandalan adzan dan kepercayaan | Keluhan terbesar semua pesaing; tanpa bukti adzan bunyi, fitur lain tidak dipercaya |
| v2.4 | Kalender penetapan Indonesia dan Ramadhan | Kebutuhan khas Indonesia yang tidak dimiliki aplikasi global secara benar; musiman menjelang Ramadhan |
| v2.5 | Hafalan dan murajaah SRS | Permintaan terbukti dari aplikasi hafalan berbayar; bisa gratis offline tanpa klaim AI palsu |
| v2.6 | Qur'an mendalam offline | Permintaan eksplisit cari kata Arab, tafsir, per halaman; ada jalur data resmi Kemenag |
| v2.7 | Halal dan tempat | Kebutuhan naik karena wajib halal bertahap; bisa jujur lewat tautan resmi |
| v3.0 | Bila ramai: keluarga, muslimah, bahasa Arab, umrah/haji, keuangan syariah edukasi, bahasa daerah | Nilai ada tetapi segmen lebih sempit atau butuh peninjauan isi lebih dalam |

Status pengerjaan (perbarui saat berubah):

- [x] v2.1.0–v2.2.1 Qur'an/tajwid/redesign/qari (rilis nyata;
      redesign v2.2.0 masih draf menunggu penilaian pemilik)
- [x] v2.3.0 Halaman pengembang/kontak kolaborasi tanpa donasi
      + peta ilustrasi dan panduan ke masjid dalam aplikasi
      (siap diuji di HP pemilik; GPS hidup belum terbukti)
- [ ] Keandalan adzan dan kepercayaan (sebagian: peringatan
      izin, uji adzan 1 menit berhasil di POCO M3, panduan
      Xiaomi/POCO; belum: bukti waktu sholat asli aplikasi
      tertutup dan matriks uji merek lain)
- [ ] Cek versi baru di dalam aplikasi (item perbaikan
      terencana, Bagian 3.2 nomor 2)
- [x] v2.4 Kalender penetapan Indonesia dan Ramadhan
      (v2.4.0, 29 Desember 2026: acuan Pemerintah/KHGT/
      perkiraan, paket data versi 1, imsakiyah bagikan
      gambar/teks, pengingat sidang isbat, mode Ramadhan
      mengikuti acuan; siap diuji di HP pemilik)
- [x] v2.5 Hafalan dan murajaah SRS
      (v2.5.0, 29 Desember 2026: target surah/rentang ayat,
      sesi ayat demi ayat mode Tampil/Petunjuk kata awal/
      Sembunyi, dengar murottal ulang ayat, penilaian
      Lancar/Masih ragu/Perlu diulang dengan jadwal
      3/7/14/30 hari, besok, dan hari ini, daftar murajaah
      hari ini, kemajuan per surah, runtunan hari, pengingat
      harian opsional, data lokal ikut cadangan, hapus data
      hafalan; siap diuji di HP pemilik. Rekam-bandingkan
      belum dikerjakan, lihat kriteria 4.3.)
- [x] v2.6 Qur'an mendalam offline
      (v2.6.0, 29 Desember 2026: cari ayat Arab/Indonesia
      offline, mushaf 604 halaman, tafsir Jalalayn Bahasa
      Indonesia paket unduhan per surah; siap diuji di HP
      pemilik, lihat kriteria 4.4.)
- [x] v2.7 Halal dan tempat
      (v2.7.0, 30 Desember 2026: cek halal lewat tautan resmi
      BPJPH + catatan manual lokal, tempat makan bertanda halal
      OpenStreetMap berlabel jujur, SIMAS ditaut keluar; siap
      diuji di HP pemilik, lihat kriteria 4.5.)
- [ ] v3.0 Bila ramai
- [ ] Rilis Play Store — ditunda pemilik (biaya)

Format tiap tahap: tujuan, bukan-tujuan, fitur rinci, alur
pengguna awam, kebutuhan UX, teknis/data, lisensi/privasi, risiko
dan mitigasi, metrik keberhasilan, definisi selesai, kriteria
penerimaan terukur.

---

### 4.1 Keandalan adzan dan kepercayaan (perbaikan berjalan, tahap lama v2.1)

**Tujuan.** Membuktikan dan menjaga adzan bunyi tepat waktu di HP
Indonesia beragam merek, dan menutup kekurangan kepercayaan
v2.0.0: label sumber, audit lisensi, cadangan kunci rilis,
sinkron Wear OS dasar.

**Bukan-tujuan.** Fitur ibadah baru besar; akun/server;
komunitas; Play Store.

**Fitur dan pekerjaan rinci.**

- Pusat Keandalan Adzan di Bantuan & tentang atau Pengaturan:
  keadaan izin notifikasi, alarm tepat waktu, bebas hemat
  baterai, autostart per merek (Samsung, Xiaomi/Redmi/POCO,
  Oppo/Realme/OnePlus, Vivo/iQOO, Infinix/Tecno/itel, Android
  lain) dengan tombol menuju pengaturan HP yang tepat dan
  panduan bahasa awam bergambar langkah.
- Tombol uji adzan terjadwal (mis. 1 menit) dan uji setelah
  restart, dengan hasil yang dicatat pengguna.
- Log uji adzan lokal: jadwal yang direncanakan, alarm yang
  dipasang, waktu adzan benar-benar berbunyi, dan sebab gagal
  yang terdeteksi (izin mati, aplikasi dihentikan paksa, HP
  mati). Log hanya di HP, dapat dibagikan sukarela tanpa lokasi
  dan data ibadah.
- Peringatan proaktif bahasa awam bila izin penting mati atau
  jadwal alarm berikutnya tidak terpasang, tanpa mengganggu
  berulang.
- Matriks uji HP Indonesia: merek di atas, Android 8 sampai
  terbaru yang tersedia, layar kecil, HP 32-bit, RAM kecil.
  Skenario: aplikasi ditutup, restart, jam/zona berubah, mode
  jangan ganggu, hemat baterai agresif, lokasi/metode berubah.
  Hasil dicatat per sel; sel belum teruji dinyatakan belum
  teruji. Penguji sukarelawan direkrut lewat repo dan kanal
  pemilik; target awal 20–50 penguji sesuai saran riset.
- Label sumber dan tanggal pada masjid terdekat (OpenStreetMap,
  tanggal hasil) dan murottal (sumber audio ringkas di layar
  kredit, keterangan kuota bahasa awam), tautan koreksi data
  masjid, dan perilaku jujur saat layanan luar mati.
- Audit lisensi seluruh konten dan aset: inventaris sumber dan
  lisensi di CREDITS.md, tandai yang belum jelas, ganti atau
  turunkan klaimnya. Termasuk terjemahan Kemenag non-komersial,
  audio adzan CC, murottal MP3Quran, font, ikon, ilustrasi.
- Cadangan kunci rilis oleh pemilik: panduan langkah membuat
  cadangan terenkripsi keystore dan kredensial di dua tempat
  aman milik pemilik. Agent tidak memegang salinan baru dan tidak
  menampilkan kredensial.
- Sinkron Wear OS dasar: jam mengikuti lokasi aktif, metode,
  dan jadwal HP; atau bila tidak tercapai, turunkan klaim Wear OS
  di README dan catatan rilis secara jujur.
- Halaman unduh dan kepercayaan: README dan catatan rilis
  memuat SHA-256, sidik jari sertifikat, changelog, kebijakan
  privasi, cara verifikasi, dan status uji perangkat.
- Evaluasi distribusi: Play Store, F-Droid, dan registrasi
  verifikasi pengembang Android dievaluasi tertulis dengan biaya
  dan syaratnya; keputusan tetap di pemilik (Bagian 8).

**Alur pengguna awam.** Pengguna membuka Pusat Keandalan Adzan,
melihat tanda hijau/kuning per izin, mengetuk Perbaiki untuk
dibawa ke pengaturan HP yang tepat, kembali, lalu mengetuk Uji
adzan 1 menit dan menutup aplikasi. Bila bunyi, aplikasi mencatat
berhasil; bila tidak, panduan merek HP-nya ditampilkan.

**Kebutuhan UX.** Bahasa awam tanpa istilah dev, langkah pendek,
simetris 320dp, terang/gelap terbaca, tanpa emoji, ikon SVG.
Panduan per merek memakai nama menu yang sesuai merek bila
berbeda.

**Teknis/data.** Alarm tepat waktu dan foreground service yang
sudah ada diaudit ulang; tidak ada alarm ganda atau sisa. Log uji
lokal dibatasi ukurannya dan ikut cadangan hanya bila tidak
memuat data pribadi. Sinkron Wear OS memakai saluran data lokal
jam–HP tanpa server.

**Lisensi/privasi.** Tidak ada data baru yang dikirim ke mana
pun. Log uji dibagikan hanya atas tindakan pengguna dan tanpa
lokasi/data ibadah. Audit lisensi dicatat di CREDITS.md.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Penghemat baterai OEM tetap membunuh aplikasi | Panduan per merek, peringatan izin, log uji sebagai bukti, bahasa jujur soal batas force stop |
| Matriks uji tidak lengkap karena keterbatasan perangkat | Penguji sukarelawan, sel belum teruji dinyatakan apa adanya |
| Audit menemukan konten lisensinya tidak jelas | Ganti sumber atau hapus konten sebelum rilis berikutnya |
| Sinkron Wear OS tidak tercapai | Turunkan klaim, catat sebagai utang tahap berikutnya |

**Metrik keberhasilan.** Jumlah sel matriks teruji dan lolos,
laporan adzan tidak bunyi per rilis, jumlah penguji sukarelawan,
audit lisensi selesai tanpa butir tak jelas yang dipertahankan.

**Definisi selesai.** Pusat Keandalan Adzan berfungsi, matriks
uji awal tercatat jujur, label sumber tampil, audit lisensi
selesai, panduan cadangan kunci rilis diserahkan ke pemilik,
status Wear OS jelas, dan APK release terverifikasi dibagikan
lewat GitHub Releases dan tautan unduhan.

Kriteria penerimaan:

- [ ] Pengguna dapat melihat keadaan semua izin adzan dan
      memperbaikinya dari satu layar.
- [ ] Uji adzan 1 menit dan log uji berfungsi tanpa mengirim
      data pribadi.
- [ ] Matriks uji merek HP Indonesia tercatat, termasuk sel
      yang belum teruji.
- [ ] Masjid dan murottal berlabel sumber dan tanggal.
- [ ] Audit lisensi selesai dan tercatat di CREDITS.md.
- [ ] Panduan cadangan kunci rilis diserahkan; status cadangan
      pemilik tercatat.
- [ ] Wear OS sinkron dasar atau klaimnya diturunkan jujur.
- [ ] Evaluasi distribusi tertulis; keputusan pemilik tercatat.

---

### 4.2 v2.4 — Kalender penetapan Indonesia dan Ramadhan (tahap lama v2.2)

**Tujuan.** Menampilkan penetapan awal bulan Hijriah Indonesia
secara benar dan jujur: hasil sidang isbat Kemenag dan KHGT
Muhammadiyah dibedakan dari perkiraan, plus imsakiyah yang bisa
dibagikan dan dicetak.

**Bukan-tujuan.** Menetapkan sendiri awal Ramadhan/hari raya;
menggantikan pengumuman resmi; server penetapan.

**Fitur dan pekerjaan rinci.**

- Pilihan acuan kalender: Pemerintah (sidang isbat Kemenag),
  Muhammadiyah (KHGT), atau perkiraan aplikasi. Bawaan mengikuti
  pilihan pengguna yang dijelaskan bahasa awam.
- Paket data penetapan tahunan yang dibundel atau diunduh atas
  tindakan pengguna: tanggal resmi yang sudah ditetapkan,
  tanggal perkiraan yang belum, sumber dan tanggal paketnya.
  Label jelas: "Resmi" hanya setelah penetapan terbit,
  "Perkiraan" sebelumnya.
- Pengingat sidang isbat dan pengumuman hasil untuk awal
  Ramadhan, Syawal, dan Dzulhijjah.
- Imsakiyah Ramadhan per lokasi aktif: imsak, Subuh, berbuka,
  tarawih bila ada, satu bulan penuh, dapat dibagikan sebagai
  gambar dan teks serta dicetak lewat berbagi berkas.
- Kalender Masehi–Hijriah yang sudah ada memakai acuan pilihan,
  hari besar Islam berlabel sumber, Ayyamul Bidh tetap ada.
- Mode Ramadhan yang sudah ada memakai penetapan pilihan untuk
  awal/akhir, dengan catatan perbedaan acuan dapat membuat
  tanggal berbeda satu hari.
- Pembaruan paket penetapan tanpa memperbarui aplikasi: berkas
  paket berversi yang dapat diimpor atau diunduh dari repo resmi
  proyek, terverifikasi tanda tangan atau SHA-256.

**Alur pengguna awam.** Menjelang Ramadhan pengguna membuka
Kalender, melihat "Awal Ramadhan: perkiraan 18 Februari,
menunggu sidang isbat", menerima pengingat sidang, lalu setelah
penetapan label berubah "Resmi". Imsakiyah dibagikan ke keluarga
sebagai gambar.

**Kebutuhan UX.** Label resmi/perkiraan tidak boleh ambigu,
bahasa awam, tanggal Masehi tetap tampil, simetris 320dp,
terang/gelap terbaca, gambar imsakiyah terbaca dicetak hitam
putih.

**Teknis/data.** Paket penetapan berversi dengan sumber, tanggal
terbit, dan cakupan tahun. Data dibangun dari pengumuman resmi
Kemenag dan Muhammadiyah; SIHAT Kemenag dapat dipakai membangun
paket sesuai izinnya, token tidak ditanam di APK (Bagian 6).
Perhitungan Hijriah perangkat tetap menjadi perkiraan cadangan.

**Lisensi/privasi.** Pengumuman penetapan adalah fakta publik;
tetap cantumkan sumber dan tanggalnya. Tidak ada data pengguna
yang dikirim.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Mengklaim resmi sebelum isbat | Label perkiraan sampai penetapan terbit; paket hanya diperbarui dari pengumuman resmi |
| Perbedaan acuan memicu perdebatan | Pilihan acuan di tangan pengguna, bahasa netral, sumber selalu tampil |
| Paket data kedaluwarsa | Tanggal paket tampil, pengingat pembaruan, perkiraan cadangan berlabel |

**Metrik keberhasilan.** Unduhan dan bagikan imsakiyah menjelang
Ramadhan, laporan tanggal salah, ketepatan label resmi setelah
isbat.

**Definisi selesai.** Acuan kalender dapat dipilih, label
resmi/perkiraan benar, imsakiyah dapat dibagikan/dicetak,
pengingat isbat berfungsi, dan sumber data tercatat.

Kriteria penerimaan:

- [x] Pilihan acuan Kemenag/KHGT/perkiraan berfungsi dan
      tersimpan. (v2.4.0: pilihan di layar Kalender tersimpan
      dan ikut cadangan JSON.)
- [x] Tanggal belum ditetapkan selalu berlabel perkiraan.
      (v2.4.0: Pemerintah 1448 H berlabel Perkiraan menunggu
      sidang isbat; label Resmi hanya untuk penetapan terbit.)
- [x] Imsakiyah sebulan dapat dibagikan gambar dan teks.
      (v2.4.0: layar Imsakiyah dari Kalender dan Ramadhan,
      gambar hitam-putih terbaca dicetak, teks sebulan penuh,
      label resmi/perkiraan awal Ramadhan tampil.)
- [ ] Pengingat sidang isbat dan hasil berfungsi.
      (Sebagian v2.4.0: pengingat pukul 19.30 sehari sebelum
      perkiraan sidang isbat pemerintah berfungsi sebagai
      alarm notifikasi. Pengingat pengumuman hasil belum ada:
      hasil resmi baru diketahui dari pengumuman/paket data
      berikutnya, aplikasi tidak mengarangnya.)
- [x] Paket penetapan berversi, bersumber, dan bertanggal.
      (v2.4.0: paket versi 1, 29 Desember 2026. Pemerintah
      1447 H resmi sidang isbat Kemenag; Muhammadiyah KHGT
      1447 H resmi Maklumat PP Muhammadiyah dan 1448 H resmi
      khgt.muhammadiyah.or.id; Pemerintah 1448 H perkiraan
      SKB/prediksi BRIN menunggu sidang isbat. Sumber dan
      tanggal paket tampil di aplikasi dan CREDITS.md.)
- [x] Mode Ramadhan mengikuti acuan pilihan.
      (v2.4.0: otomatis mengikuti paket acuan bila mencakup
      tanggalnya; di luar paket perhitungan cadangan berlabel
      perkiraan. Nyala/Mati manual tetap menang.)

Catatan v2.4.0: pembaruan paket penetapan lewat berkas impor
belum dikerjakan; paket baru masuk lewat pembaruan aplikasi
sampai ada keputusan pemilik. Tarawih pada imsakiyah tidak
ditampilkan karena jamnya berbeda tiap masjid.

---

### 4.3 v2.5 — Hafalan dan murajaah SRS (tahap lama v2.3)

**Tujuan.** Membantu menghafal dan menjaga hafalan Al-Qur'an
dengan pengulangan terjadwal (SRS), gratis dan offline, tanpa
klaim koreksi AI.

**Bukan-tujuan.** Koreksi tajwid AI, setor ke ustadz, papan
peringkat publik, langganan.

**Fitur dan pekerjaan rinci.**

- Target hafalan per surah atau rentang ayat, jadwal murajaah
  otomatis berjeda (mis. 1, 3, 7, 14, 30 hari) yang menyesuaikan
  penilaian diri pengguna: lancar, ragu, lupa.
- Mode sembunyi ayat bertahap: ayat ditutup sebagian, kata awal
  sebagai petunjuk, ketuk untuk membuka.
- Rekam-bandingkan: pengguna merekam bacaannya di HP, memutar
  bergantian dengan murottal qari, menilai sendiri. Rekaman
  hanya di HP, dapat dihapus, tidak diunggah.
- Pengingat murajaah lembut yang dapat dimatikan, ringkasan
  kemajuan dan streak lokal menyemangati.
- Integrasi tajwid: dari pelajaran tajwid menuju ayat contoh
  hafalan, dan sebaliknya.
- Kemajuan hafalan ikut cadangan terenkripsi; rekaman suara
  tidak ikut cadangan kecuali pengguna memilih dan ukurannya
  dinyatakan.

**Alur pengguna awam.** Pengguna memilih surah target, membaca
dan mendengar murottal, menyembunyikan ayat, mencoba mengingat,
menilai kelancarannya, dan aplikasi menjadwalkan murajaah
berikutnya.

**Kebutuhan UX.** Huruf Arab besar berharakat, tombol besar,
bahasa menyemangati, simetris 320dp, terang/gelap terbaca, izin
mikrofon dijelaskan bahasa awam dan hanya diminta saat merekam.

**Teknis/data.** Jadwal SRS lokal di SQLite, migrasi aman,
teks ayat dari data Qur'an yang sudah ada, murottal yang sudah
ada. Rekaman memakai perekam Android, berkas lokal terbatas.

**Lisensi/privasi.** Rekaman suara adalah data pribadi: lokal,
tanpa unggahan, tanpa analitik. Tidak ada klaim AI atau koreksi
otomatis.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Pengguna mengira aplikasi mengoreksi bacaan | Bahasa jelas: nilai sendiri, bandingkan dengan qari, talaqqi guru tetap terbaik |
| Izin mikrofon membuat curiga | Minta hanya saat merekam, jelaskan lokal, fitur lain tetap jalan tanpa izin |
| Jadwal SRS terasa menghakimi | Bahasa menyemangati, target dapat dikecilkan/dimatikan |

**Metrik keberhasilan.** Target hafalan dibuat, murajaah selesai
per minggu dari laporan sukarela, retensi pemakaian hafalan.

**Definisi selesai.** Target, SRS, sembunyi ayat,
rekam-bandingkan, pengingat, dan cadangan kemajuan berfungsi
offline.

Kriteria penerimaan:

- [x] Target hafalan dan jadwal murajaah berfungsi dan tersimpan.
      (v2.5.0: target per surah atau rentang ayat dari layar
      Hafalan di Belajar; penilaian Lancar menjadwalkan
      3/7/14/30 hari naik bertahap, Masih ragu besok, Perlu
      diulang hari ini; daftar Murajaah hari ini, kemajuan
      per surah, dan runtunan hari tampil. Logika SRS murni
      teruji JVM di V250HafalanTest.)
- [x] Sembunyi ayat bertahap dan petunjuk kata awal berfungsi.
      (v2.5.0: mode Tampil/Petunjuk/Sembunyi sama lebar di
      sesi hafalan; Petunjuk hanya menampilkan kata awal,
      Sembunyi menyembunyikan tampilan saja, dan ayat tampil
      utuh menyambung dari kanan pada mode Tampil beserta
      basmalah kepala surah tanpa nomor.)
- [ ] Rekam-bandingkan berfungsi lokal; rekaman dapat dihapus.
      (Belum dikerjakan di v2.5.0: tahap ini mengikuti ringkasan
      pemilik tanpa izin mikrofon baru. Dengar murottal ulang
      ayat yang sudah ada berfungsi di sesi hafalan.
      Rekam-bandingkan menunggu keputusan pemilik soal izin
      mikrofon.)
- [x] Tidak ada klaim koreksi AI di UI dan catatan rilis.
      (v2.5.0: UI menyatakan pengguna menilai sendiri,
      aplikasi tidak mengoreksi bacaan, dan talaqqi dengan
      guru tetap terbaik.)
- [x] Kemajuan ikut cadangan; migrasi data lama aman.
      (v2.5.0: data hafalan lokal di SharedPreferences
      sehingga ikut cadangan JSON dan terenkripsi yang sudah
      ada; baris data rusak diabaikan saat dibaca dan data
      lama tidak diubah. Hapus data hafalan dan hapus target
      memakai konfirmasi desain Qiblatku. Pengingat murajaah
      harian opsional bahasa menyemangati dapat dimatikan.)

---

### 4.4 v2.6 — Qur'an mendalam offline (tahap lama v2.4)

**Tujuan.** Membuat Al-Qur'an di Qiblatku dapat dicari dan
didalami offline: pencarian kata Arab dan Indonesia, tafsir
ringkas bersumber jelas, tampilan mushaf per halaman.

**Bukan-tujuan.** Tafsir lengkap berjilid, fatwa, terjemahan ayat
Inggris tanpa sumber berlisensi, streaming konten.

**Fitur dan pekerjaan rinci.**

- Pencarian kata Arab (dengan dan tanpa harakat) dan kata
  Indonesia pada terjemahan, hasil per ayat dengan sorotan,
  lompat ke ayat, riwayat pencarian lokal.
- Tafsir ringkas per ayat dari sumber berlisensi jelas, paket
  unduhan terpisah agar APK tetap ramping, ukuran paket
  dinyatakan sebelum unduh, dapat dihapus.
- Tampilan mushaf per halaman menyerupai cetak, nomor halaman
  dan juz, lompat halaman/juz, tetap berharakat dan tanda waqaf.
- Penanda ayat dengan label dan catatan pribadi, terakhir
  dibaca per surah, ukuran font Arab lebih besar.
- Asbabun nuzul atau keterangan surah ringkas hanya bila
  sumbernya berlisensi jelas.

**Alur pengguna awam.** Pengguna mengetik kata Indonesia atau
Arab, melihat daftar ayat, mengetuk hasil untuk membaca ayat dan
tafsir ringkasnya, lalu menandainya.

**Kebutuhan UX.** Pencarian cepat di HP spek rendah, huruf Arab
terbaca, simetris 320dp, terang/gelap terbaca, paket unduhan
dijelaskan bahasa awam termasuk ukuran dan kuota.

**Teknis/data.** Indeks pencarian lokal dibangun dari teks yang
sudah ada. Tafsir dan data mushaf per halaman berasal dari API
Qur'an Kemenag atau sumber lain hanya setelah syarat lisensinya
dibaca dan mengizinkan bundel/unduhan offline (Bagian 6). Paket
data berversi dan terverifikasi SHA-256.

**Lisensi/privasi.** Gerbang lisensi adalah syarat tahap ini:
tanpa izin jelas, tafsir tidak dibundel. Pencarian dan penanda
lokal, tanpa pengiriman kata kunci ke server.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Lisensi tafsir tidak mengizinkan bundel | Paket unduhan sesuai izin, atau tunda tafsir dan kerjakan pencarian/per halaman dulu |
| Ukuran data membengkak | Paket terpisah, ukuran dinyatakan, dapat dihapus |
| Pencarian Arab tidak akurat | Uji kata berharakat dan gundul, normalisasi huruf teruji |

**Metrik keberhasilan.** Pencarian dipakai, paket tafsir diunduh,
keluhan font dan pencarian turun.

**Definisi selesai.** Pencarian Arab dan Indonesia berfungsi
offline, tafsir ringkas tersedia sesuai lisensi atau ditunda
dengan catatan jujur, mushaf per halaman berfungsi.

Kriteria penerimaan:

- [x] Cari kata Arab berharakat dan gundul menemukan ayat benar.
      (v2.6.0: layar Cari Ayat dari daftar Al-Qur'an dan
      Belajar; normalisasi harakat hanya untuk pencocokan,
      termasuk dagger alif ejaan Utsmani dua bentuk, basmalah
      kepala surah tidak dicari sebagai ayat. Hasil daftar
      surah:ayat + potongan Arab/arti, ketuk membuka ayat,
      batas 60 tampil dengan total cocok, pesan kosong dan
      terlalu pendek bahasa awam. Teruji JVM di
      V260QuranDeepTest; siap diuji di HP pemilik.)
- [x] Cari kata Indonesia menemukan ayat benar dan menyorotnya.
      (v2.6.0: pencarian yang sama di terjemahan Indonesia,
      kata yang dicari disorot tebal berwarna di potongan
      arti bila ejaannya sama persis; lencana Arti/Arab pada
      hasil. Teruji JVM; siap diuji di HP pemilik.)
- [x] Tafsir ringkas bersumber dan berlisensi jelas, atau
      penundaannya tercatat dengan alasan lisensi.
      (v2.6.0: Tafsir Jalalayn Bahasa Indonesia, teks dari
      Tanzil `id.jalalayn` dengan ketentuan tertulis hanya
      non-komersial, diambil per surah dari spa5k/tafsir_api
      tag persis v1.4.1 edisi `in-tafsir-jalalayn` yang bagian
      Text licenses-nya menyatakan ketentuan yang sama.
      Qiblatku gratis tanpa iklan/pembayaran/donasi; bila
      dikomersialkan wajib diganti/diizinkan dulu. Sumber dan
      ketentuan tampil ringkas di layar Tafsir dan CREDITS.md.
      Tafsir Kemenag/Quraish Shihab dan edisi Indonesia lain
      tanpa ketentuan tertulis tidak dipakai. Asbabun nuzul
      dan keterangan surah belum dikerjakan.)
- [x] Mushaf per halaman dengan nomor halaman dan juz berfungsi.
      (v2.6.0: mode Mushaf 604 halaman Madinah dari metadata
      Tanzil `quran-data.xml` v1.0 CC BY, nomor halaman/juz,
      lompat halaman dan juz, halaman sebelum/berikut, ayat
      utuh menyambung dari kanan, basmalah bukan ayat,
      terakhir dibaca sinkron mengikuti halaman dan ketukan
      ayat. Teruji JVM cakupan 6.236 ayat; siap diuji di HP.)
- [x] Paket data dapat diunduh, diverifikasi, dan dihapus.
      (v2.6.0: tafsir diunduh per surah hanya atas ketukan
      pengguna, ukuran per surah tampil sebelum unduh
      (3,5 KB Al-Fatihah sampai 233 KB Al-Baqarah, total
      114 surah sekitar 3,0 MB bila semua diunduh), hasil
      diverifikasi ukuran + SHA-256 tabel tag v1.4.1 sebelum
      disimpan lokal, dibaca offline sesudahnya, hapus
      unduhan per surah berkonfirmasi. Alamat utama raw
      GitHub tag v1.4.1, cadangan GitHack tag sama; jsDelivr
      ditolak batas ukuran paket repo itu saat diperiksa.)

---

### 4.5 v2.7 — Halal dan tempat (tahap lama v2.5)

**Tujuan.** Membantu pengguna mengecek kehalalan produk lewat
jalur resmi dan menemukan tempat halal serta masjid dengan label
sumber yang jujur.

**Bukan-tujuan.** Database sertifikat halal sendiri, scraping
BPJPH, marketplace, klaim halal/tidak halal dari data sendiri,
pemesanan makanan.

**Fitur dan pekerjaan rinci.**

- Cek halal resmi: pengguna memasukkan nama produk, pelaku
  usaha, atau nomor sertifikat, aplikasi membuka pencarian
  resmi BPJPH dengan kata kunci itu. Penjelasan bahasa awam:
  hasil resmi ada di situs BPJPH, aplikasi tidak menentukan
  halal/tidak.
- Riwayat cek halal lokal dan favorit produk, tanpa akun.
- Tempat halal dan masjid terdekat dari OpenStreetMap dengan
  label sumber dan tanggal, saringan, jarak, rute ke aplikasi
  peta, dan tautan koreksi data.
- Tautan resmi terkait: SIMAS untuk masjid, BPJPH untuk
  sertifikat, dengan keterangan sumber.
- Edukasi ringkas wajib halal bertahap dan cara membaca label,
  bersumber resmi dan bertanggal.

**Alur pengguna awam.** Pengguna mengetik nama produk, mengetuk
Cek di situs resmi, melihat hasil sertifikat di BPJPH, kembali
ke aplikasi. Untuk makan di luar, pengguna melihat tempat halal
terdekat berlabel sumber OpenStreetMap.

**Kebutuhan UX.** Jelas membedakan hasil resmi BPJPH dan data
komunitas OpenStreetMap, bahasa awam, simetris 320dp,
terang/gelap terbaca.

**Teknis/data.** Tautan keluar resmi, kueri OpenStreetMap yang
sudah ada diperluas ke tempat makan halal bertag jelas, cache
bertanggal, atribusi ODbL tampil. API BPJPH resmi terbuka tidak
ditemukan riset, jadi tidak ada integrasi API dan tidak ada
scraping (Bagian 6).

**Lisensi/privasi.** Lokasi hanya dipakai saat mencari, riwayat
lokal, tidak ada kata kunci yang dikirim selain ke situs resmi
atas tindakan pengguna.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Pengguna mengira aplikasi yang menentukan halal | Bahasa dan label jelas: penentu resmi BPJPH |
| Data tempat halal OpenStreetMap tidak lengkap | Label sumber dan tanggal, tautan koreksi, jangan klaim lengkap |
| Situs resmi berubah | Tautan diuji tiap rilis, pesan gagal bahasa awam |

**Metrik keberhasilan.** Cek halal dibuka, tempat halal dicari,
laporan data tempat salah.

**Definisi selesai.** Cek halal resmi berfungsi lewat tautan,
tempat halal/masjid berlabel sumber, edukasi ringkas bersumber.

Kriteria penerimaan:

- [x] Cek nama produk dan nomor sertifikat membuka pencarian
      resmi BPJPH. (v2.7.0: tombol membuka
      https://bpjph.halal.go.id/cari/sertifikat di peramban;
      kata kunci diisi pengguna di situs resmi itu karena
      parameter pencarian resmi tidak terverifikasi dan API
      resmi terbuka tidak ditemukan — tanpa scraping.)
- [x] UI tidak mengklaim halal/tidak dari data sendiri.
      (v2.7.0: label penentu resmi BPJPH, catatan hasil cek
      dinyatakan catatan pengguna, tanda data peta dinyatakan
      bukan sertifikat.)
- [x] Tempat halal terdekat berlabel OpenStreetMap dan tanggal.
      (v2.7.0: hanya tanda diet:halal=yes/only, atribusi dan
      tanggal hasil tampil, saringan/favorit/panduan dalam
      aplikasi, tautan koreksi data.)
- [x] Riwayat dan favorit lokal, tanpa akun.
      (v2.7.0: catatan cek + favorit produk/tempat/masjid
      lokal, ikut cadangan; uji di HP pemilik belum terbukti.)

---

### 4.6 v3.0 — Bila ramai

**Tujuan.** Memperluas Qiblatku ke kebutuhan keluarga dan segmen
lain hanya bila pengguna ramai dan tahap v2.4–v2.7 stabil.

**Syarat pemicu.** Ada bukti permintaan nyata dan berulang,
tahap sebelumnya stabil, pemilik menyetujui isi yang sensitif
(fikih muslimah, anak, keuangan), dan biaya tetap nol untuk
fitur inti.

**Bukan-tujuan.** Komunitas, pembayaran, produk keuangan,
taaruf, booking, hosting video, AI fatwa (Bagian 7).

**Fitur calon, dipilih pemilik berdasarkan permintaan:**

- Mode anak dan keluarga: hijaiyah, do'a anak, hafalan juz
  amma, kisah nabi teks/audio bersumber, tanpa iklan dan akun
  sebagai keunggulan keamanan anak.
- Mode muslimah dan qadha lanjutan: edukasi haid, nifas,
  istihadhah per mazhab bersumber, utang puasa dan fidyah,
  checklist uzur. Wajib peninjauan isi oleh yang kompeten dan
  disclaimer bukan fatwa atau nasihat medis.
- Bahasa Arab Qur'ani: kosakata ayat yang sering muncul,
  flashcard SRS, latihan membaca.
- Panduan umrah dan haji offline: manasik, do'a, checklist,
  hitung tabungan. Tanpa booking dan visa.
- Keuangan syariah edukasi: kalkulator waris/faraid, murabahah,
  zakat saham, edukasi riba dan akad bersumber. Tanpa produk
  dan transaksi.
- Bahasa daerah: terjemahan ayat bahasa daerah paket unduhan
  dari data Kemenag bila lisensinya jelas, mulai dari yang
  tersedia dan diminta.
- Checklist pranikah dan tautan SIMKAH/Bimwin, kartu dakwah
  ayat/hadits untuk dibagikan, direktori kajian tautan terkurasi
  tanpa komentar, mode fokus senyap saat sholat, Android TV dan
  jam masjid sederhana.

**Alur pengguna awam, UX, teknis/data.** Mengikuti prinsip
Bagian 3: offline-first, bahasa awam, simetris 320dp,
terang/gelap terbaca, data lokal, paket unduhan terpisah untuk
konten besar, sumber dan lisensi tercatat.

**Lisensi/privasi.** Isi fikih, anak, dan keuangan wajib sumber
kompeten dan peninjauan; data anak dan muslimah lokal dan
privat; tidak ada akun anak.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Isi fikih/keuangan keliru | Sumber kompeten, peninjauan, disclaimer, bahasa edukasi bukan fatwa |
| Cakupan membengkak dan fitur inti terbengkalai | Pemicu ramai, pilih satu bidang per rilis |
| Konten anak tidak aman | Tanpa akun, iklan, tautan keluar bebas, dan komentar |

**Metrik keberhasilan.** Permintaan yang memicu tahap terjawab,
tidak ada regresi fitur inti, ukuran, dan baterai.

**Definisi selesai.** Hanya bidang yang pemicunya terpenuhi dan
disetujui pemilik yang dikerjakan dan dirilis terverifikasi;
sisanya tetap tercatat ditunda.

Kriteria penerimaan:

- [ ] Pemicu dan persetujuan pemilik tercatat sebelum pekerjaan.
- [ ] Bidang terpilih bersumber, berlisensi jelas, dan ditinjau
      bila sensitif.
- [ ] Fitur inti tetap penuh tanpa akun dan tanpa biaya.

---

## 5. Prioritas ringkas dari riset

**Kerjakan sekarang:** Pusat Keandalan Adzan, kalender penetapan
Indonesia dan imsakiyah, hafalan SRS rekam-bandingkan, Qur'an
mendalam offline, cek halal resmi dan tempat berlabel sumber.
Ditambah dari tabel riset yang dapat menyusul dalam tahap
terkait: mode muslimah dan qadha, mode anak/keluarga, zakat
BAZNAS tahun SK, sinkron Wear OS dan widget imsak/terbit, mode
fokus senyap sholat.

**Kerjakan nanti:** prototipe koreksi kata hafalan offline
berlabel eksperimental, terjemahan bahasa daerah, bahasa Arab
Qur'ani, manasik umrah/haji, checklist pranikah, waris dan
keuangan syariah edukasi, direktori kajian tautan terkurasi,
kartu dakwah, Android TV/jam masjid.

**Hindari:** Bagian 7.

Perkiraan usaha riset (minggu-orang kasar, pengembang tunggal):
Pusat Keandalan Adzan 2–4, kalender penetapan 3–5 plus paket
tahunan, hafalan SRS 4–6, Qur'an mendalam 4–8, cek halal 2–3.
Angka ini perkiraan riset, bukan janji jadwal.

---

## 6. Sumber data resmi dan syaratnya

| Sumber | Ketersediaan menurut riset | Syarat dan peringatan |
|---|---|---|
| SIHAT Kemenag | API jadwal salat, imsakiyah, kalender, kiblat untuk pengembang; data diperbarui mengikuti sidang isbat (https://sihat.kemenag.go.id/) | Pendaftaran, telaah, token pribadi tidak boleh dibagikan, batas permintaan, wajib atribusi Kemenag, token dapat dicabut (https://sihat.kemenag.go.id/pengembang). **Jangan menanam token di APK** karena dapat diekstrak; pakai untuk membangun paket data offline sesuai izin |
| API Qur'an Kemenag (LPMQ) | JSON teks, terjemahan, tafsir Mushaf Standar Indonesia (https://kemenag.go.id/nasional/ada-api-qur-an-kemenag-akses-mushaf-standar-indonesia-makin-mudah-BXlpk) | Syarat lisensi rinci tidak ditemukan riset; daftar dan baca ketentuan portal sebelum membundel atau mengunduhkan offline |
| BAZNAS | Kalkulator resmi, nisab penghasilan 85 gram emas per tahun, kadar 2,5%, nisab mengikuti SK Ketua BAZNAS tahun berjalan (https://cintazakat.baznas.go.id/kalkulator) | Tampilkan tahun SK dan tautan resmi; angka berubah tahunan; jangan menerima pembayaran zakat |
| SIMAS Kemenag | Direktori resmi masjid dan mushalla, gratis diakses, 320.219 masjid dan 396.540 mushalla terdaftar saat riset dibaca (https://simas.kemenag.go.id/?hl=id-ID) | API publik atau ekspor berlisensi **tidak ditemukan**; jangan scraping massal tanpa izin; gunakan tautan keluar dan OpenStreetMap untuk terdekat |
| BPJPH | Pencarian sertifikat halal publik berdasarkan nama produk, pelaku usaha, nomor sertifikat | API resmi terbuka **tidak ditemukan**; gunakan tautan resmi, jangan scraping, jangan membuat database sertifikat sendiri, jangan mengklaim halal/tidak |
| OpenStreetMap | Data ODbL, bebas pakai termasuk komersial dengan atribusi; database turunan yang didistribusikan harus share-alike (https://www.openstreetmap.org/copyright/bg) | Layanan kueri publik punya batas dan tanpa jaminan uptime; cache hasil, User-Agent jelas, atribusi terlihat, label sumber dan tanggal |
| Muhammadiyah KHGT | Kalender Hijriah Global Tunggal berlaku Muhammadiyah sejak 1447 H (https://muhammadiyah.or.id/2026/01/seberapa-penting-kalender-hijriah-global-tunggal-untuk-penentuan-awal-bulan/) | Cantumkan sumber dan tahun penetapan; bedakan dari sidang isbat pemerintah |
| MP3Quran.net | Murottal saat ini, izin umum situs untuk memakai tautannya | Hak qari/penerbit tidak dirinci; siapkan sumber pengganti bila pemegang hak keberatan; jangan menghosting ulang |
| Tanzil dan Kemenag RI | Teks Uthmani CC BY 3.0, terjemahan Kemenag via Tanzil non-komersial, metadata CC BY | Atribusi wajib; komersialisasi mewajibkan penggantian terjemahan atau izin |

Aturan umum: verifikasi lisensi di sumber aslinya sebelum
memakai, catat di CREDITS.md dan layar Sumber & terima kasih,
jangan menanam token atau kredensial di APK dan repo, jangan
scraping tanpa izin, hormati batas laju layanan publik.

---

## 7. Daftar hindari

Fitur berikut **tidak dikerjakan** dalam peta jalan ini. Membukanya
kembali memerlukan keputusan pemilik tertulis dan peninjauan
biaya, regulasi, moderasi, dan keselamatan:

- Komunitas, forum, dan chat pengguna.
- Kajian live dan setor bacaan ke ustadz di dalam aplikasi.
- Marketplace dan booking umrah/haji, visa, dan travel.
- Menerima zakat, infak, sedekah, dan pembayaran apa pun.
- Produk dan transaksi keuangan syariah.
- Taaruf dan matchmaking.
- Hosting video dakwah dan konten streaming sendiri.
- Database halal hasil scraping dan klaim halal sendiri.
- AI fatwa dan chat agama yang menjawab hukum.
- Papan peringkat publik ibadah dan lomba poin.
- Iklan dan langganan yang mengunci fitur dasar.
- Koreksi tajwid AI yang diklaim akurat sebelum terbukti.
- Akun wajib untuk fitur inti dan sinkronisasi server berbayar.

Alasannya sama: server, moderasi, regulasi pembayaran dan
keuangan, lisensi konten, keselamatan pengguna, dan merusak
janji tanpa iklan dan tanpa akun yang menjadi keunggulan
Qiblatku.

---

## 8. Tabel keputusan pemilik

Agent tidak boleh mengarang jawaban tabel ini. Tanyakan pemilik
atau tandai usulan.

| Keputusan | Pilihan | Status | Menghalangi |
|---|---|---|---|
| Distribusi: Play Store, F-Droid, verifikasi pengembang Android | Tetap GitHub Releases, daftar F-Droid bila lisensi lolos, buat akun Play Store bila ada dana, registrasi verifikasi pengembang | Play Store ditunda karena biaya; evaluasi tertulis menyusul | Jangkauan dan kepercayaan jangka panjang, bukan tahap aktif |
| Cadangan kunci rilis oleh pemilik | Pemilik menyimpan cadangan terenkripsi keystore dan kredensial di dua tempat aman | Terbuka, penting | Keamanan pembaruan semua tahap |
| Lisensi kode sumber repo publik | Tanpa lisensi (semua hak dilindungi), MIT, Apache-2.0, GPL, atau lain; perhatikan lisensi konten dan aset yang berbeda | Terbuka; repo sudah publik tanpa keputusan lisensi tercatat | Kontribusi luar, F-Droid, penggunaan ulang kode |
| Sumber tafsir Qur'an mendalam | API Qur'an Kemenag, sumber lain berlisensi jelas, atau tunda tafsir | Terbuka, gerbang lisensi | v2.6 bagian tafsir |
| Data penetapan resmi | Paket dari pengumuman Kemenag dan Muhammadiyah, SIHAT sesuai izin, atau perkiraan berlabel | Terbuka | v2.4 |
| Acuan kalender bawaan | Pemerintah, Muhammadiyah, atau tanya saat pertama kali | Terbuka | v2.4 pengalaman awal |
| Sumber murottal jangka panjang | Tetap MP3Quran, cari sumber berizin tertulis, atau unduhan pilihan pengguna | Terbuka | Keberlanjutan murottal |
| Komersial atau tetap gratis | Tetap gratis non-komersial tanpa donasi (diputuskan pemilik 2026-12-28) | Diputuskan: gratis non-komersial, tanpa donasi, ada halaman pengembang/kontak kolaborasi (v2.3.0) | Terjemahan Kemenag wajib ditinjau bila keputusan ini dibuka lagi |
| Bidang v3.0 pertama | Anak/keluarga, muslimah, bahasa Arab, umrah/haji, keuangan edukasi, bahasa daerah | Menunggu pemicu ramai | v3.0 |
| Kontak dukungan dan URL privasi publik | Email pengembang di halaman Tentang pengembang (v2.3.0): patriot.kusumasejati@gmail.com; halaman privasi di repo atau situs gratis | Kontak diputuskan 2026-12-28; URL privasi publik masih terbuka | Dukungan pengguna dan distribusi lebih luas |

Keputusan terpenting saat ini: **cadangan kunci rilis oleh
pemilik** dan **evaluasi distribusi/verifikasi pengembang**,
karena keduanya menentukan aplikasi dapat terus diperbarui dan
dipasang pengguna. Berikutnya lisensi kode sumber repo publik dan
sumber tafsir sebagai gerbang v2.6.

---

## 9. Daftar periksa agent sebelum menyatakan tahap selesai

- [ ] Baca PRD.md, PRD-LANJUTAN.md, dokumen ini, README.md, dan
      CREDITS.md; kerjakan sesuai tahap dan perbarui kotak
      centang status Bagian 4.
- [ ] Prinsip Bagian 3 tidak mundur: biaya nol, tanpa
      iklan/akun/server untuk fitur inti, offline-first, UI
      bersih dari catatan dev, tanpa emoji ikon SVG, simetris
      320dp, bahasa awam, konten berlisensi jelas, Play Store
      ditunda.
- [ ] Aturan permanen lama tetap berlaku: nama tempat GPS,
      ilustrasi kartu dan widget pagi/siang/sore/malam, tema
      gelap terbaca, basmalah bukan ayat, tanda baca Qur'an
      lengkap, kalender Masehi untuk orang awam, tombol
      jeda/berhenti per ayat dan layar tetap di ayat yang diklik,
      masjid terdekat benar-benar menemukan hasil.
- [ ] Data baru tersimpan lokal, ikut cadangan bila relevan,
      migrasi teruji tidak menghapus data lama.
- [ ] Sumber data dan konten baru diverifikasi lisensinya di
      sumber asli, tercatat di CREDITS.md dan layar kredit;
      tidak ada token di APK atau repo; tidak ada scraping tanpa
      izin.
- [ ] Label resmi/perkiraan dan sumber/tanggal data tampil jujur
      di UI.
- [ ] Unit test Kotlin dan Rust lolos, termasuk uji fitur baru
      dan regresi bug lama.
- [ ] Pratinjau 320dp terang dan gelap layar baru/berubah dibuat
      dan diinspeksi visual; tidak ada teks terpotong/bertumpuk.
- [ ] APK release terverifikasi: versionCode naik, versionName
      sesuai tahap, `debuggable=false`, multi-ABI,
      aapt/apksigner/zipalign lolos, sidik jari sertifikat sama
      persis dengan rilis sebelumnya agar dapat dipasang menimpa
      tanpa menghapus data.
- [ ] Hal yang bergantung pada perangkat dinyatakan jujur:
      teruji di perangkat apa, atau belum teruji dan menunggu
      uji pengguna. Matriks uji keandalan adzan diperbarui.
- [ ] README.md, CREDITS.md, dokumen ini, dan catatan rilis
      diperbarui; keterbatasan dan keputusan terbuka dinyatakan
      apa adanya.
- [ ] APK dibagikan lewat GitHub Releases dan tautan unduhan
      dengan masa berlaku, catatan siapa pun yang punya tautan
      dapat mengunduh, ringkasan perubahan Bahasa Indonesia,
      ukuran, SHA-256, dan permintaan uji dari perangkat
      pengguna.
- [ ] Perubahan teks repo diunggah ke GitHub dan diverifikasi
      terbaca kembali; aset biner penting diunggah per folder
      bila berubah.


---

## 9A. Revisi pemilik v2.7.1 — lokasi otomatis radius satu kabupaten

Pemilik meminta 30 Desember 2026: lokasi Qiblatku otomatis saja;
bila lokasi sekarang dekat daftar tersimpan tidak usah tambah
baru, bila belum ada tambah baru; daftar diberi radius kira-kira
satu kabupaten supaya simpanan tidak banyak; pengguna tidak mau
harus memencet karena terasa usaha, tombol manual boleh tetap ada.

Aturan tetap:

- [x] Aplikasi dibuka dan izin lokasi sudah ada: lokasi
      diperbarui otomatis diam-diam, tanpa pencet. Titik tersimpan
      HP hanya dipakai bila masih segar (paling lama 5 menit),
      agar titik lama dari kota lain tidak membuat simpanan keliru.
- [x] Radius pencocokan 20 km, kira-kira satu kabupaten/kota,
      dijelaskan bahasa awam di dialog lokasi dan kartu lokasi.
      Di dalam radius simpanan terdekat: simpanan itu dipakai,
      koordinat dan nama tempat diperhalus, nama tampilan pilihan
      pengguna dipertahankan, tidak ada simpanan baru.
- [x] Di luar radius semua simpanan: simpanan baru otomatis
      dengan nama tempat kecamatan/kota/provinsi dari geocoder.
      Batas 12 simpanan; bila penuh, simpanan GPS otomatis tertua
      yang tidak aktif diganti, lokasi pilihan manual tidak
      dihapus diam-diam (titik dipakai tanpa menambah).
- [x] Lokasi contoh tidak pernah dianggap cocok dan diganti
      titik nyata pertama, contoh sisa dibersihkan, tidak menumpuk.
- [x] Izin belum ada: diminta sekali dengan bahasa awam
      (dialog Lokasi otomatis, Izinkan lokasi / Nanti saja),
      tidak memaksa dan tidak diulang tiap aplikasi dibuka.
      Izin ditolak: jadwal tetap memakai lokasi saat ini.
- [x] Jadwal, kiblat, adzan, widget, masjid, dan makanan
      mengikuti lokasi aktif hasil otomatis. Pembaruan otomatis
      tidak membangun ulang layar baca Al-Qur'an dan layar lain
      yang tidak bergantung lokasi.
- [x] Tombol manual **Perbarui lokasi sekarang** tetap ada
      sebagai pilihan di daftar lokasi, masjid, dan makanan.
- [x] Uji logika radius: dekat tidak tambah, jauh tambah,
      daftar kosong, hanya contoh, izin ditolak, daftar penuh.

## 9B. Pindah surah mudah dan zakat dipercantik (v2.7.2)

Atas permintaan pemilik 30 Desember 2026: pindah surah harus
dipermudah apalagi dari dalam surah dan dari Beranda; bagian
zakat UI-nya dipercantik, boleh ada animasi perhitungan, dan
cara perhitungan zakatnya dicari dari sumbernya.

- [x] Di layar baca, tombol **Pindah surah** sama lebar dengan
      Atur bacaan, dan kepala surah dapat diketuk. Keduanya
      membuka lembar bawah: surah sebelumnya/berikutnya, lompat
      ayat surah ini, pencarian 114 surah, surah yang sedang
      dibaca ditandai. Ayat tetap langsung terlihat, layar baca
      tidak menumpuk.
- [x] Dari Beranda, kartu Al-Qur'an punya tombol **Semua surah
      (114)** langsung ke daftar surah; lanjutkan membaca tetap
      satu ketuk dan surah pilihan cepat tetap.
- [x] Navigasi kembali mengikuti halaman sebelumnya persis,
      penanda terakhir dibaca mengikuti surah tujuan, ayat utuh.
- [x] Sumber zakat resmi: BAZNAS (SK Ketua BAZNAS Nomor 15
      Tahun 2026: nisab penghasilan 85 gram emas =
      Rp91.681.728/tahun atau Rp7.640.144/bulan, kadar 2,5%,
      mengacu PMA Nomor 31 Tahun 2019 dan Fatwa MUI Nomor 3
      Tahun 2003; fitrah 1447 H/2026 M Rp50.000/jiwa atau
      2,5 kg/3,5 liter beras premium) dan Kementerian Agama
      (fitrah 2,5 kg/jiwa harga beras setempat, nisab maal
      85 gram emas). Sumber disebut di aplikasi bahasa awam
      dan CREDITS.md.
- [x] Perhitungan lama diperiksa terhadap sumber: nisab
      85 gram, kadar 2,5%, nisab bulanan = tahunan/12, haul
      tabungan/emas, fitrah 2,5 kg/jiwa sudah sesuai. Yang
      dijelaskan lebih jujur: nisab rupiah aplikasi mengikuti
      harga emas acuan pengguna sehingga bisa berbeda dari
      angka tetap BAZNAS 2026, dan fitrah uang mengikuti harga
      beras setempat. Penghasilan dihitung dari penghasilan
      kotor sebelum pengeluaran, disebut di UI.
- [x] UI zakat senada Qiblatku: kartu nisab hijau, tab jenis
      zakat, kartu hasil hijau dengan animasi angka menghitung
      naik, label mencapai nisab/belum wajib, langkah hitung
      bernomor bahasa awam, tombol Salin hasil dan Bagikan
      hasil sama lebar, kartu sumber cara hitung. Bukan fatwa.

---

## 9C. Animasi halus semuanya (v2.7.3)

Pemilik menyetujui 30 Desember 2026 memasang animasi halus di
seluruh Qiblatku. Animasi adalah hiasan ringan, bukan fitur yang
mengubah data atau mengganggu ibadah.

- [x] Beranda: ilustrasi langit bergerak pelan, awan berjalan,
      matahari atau bulan mengikuti jam setempat, hitung mundur
      berdenyut sangat lembut tiap detik berganti.
- [x] Kompas kiblat: jarum bergerak mulus lewat jalur sudut
      terpendek, cahaya berdenyut dan getar halus sekali saat
      baru tepat menghadap kiblat.
- [x] Pindah halaman: kartu masuk bergeser dan memudar
      berurutan singkat; segarkan layar yang sama tidak
      dianimasikan agar guliran tidak melompat.
- [x] Al-Qur'an: ayat yang baru aktif murottal menyala lembut
      sekali di tempat, pindah surah bergeser seperti membalik
      halaman, ayat tetap utuh dan layar tidak melompat.
- [x] Tracker dan hafalan: status yang baru dipilih muncul
      membesar, bintang capaian muncul kecil berurutan, batang
      kemajuan terisi bergerak.
- [x] Dzikir: lingkaran tasbih berdenyut tiap ketukan, termasuk
      rangkaian setelah sholat.
- [x] Zakat: animasi angka menghitung naik dipertahankan.
- [x] Splash dan panduan: kubah dan kompas logo bergerak masuk,
      kartu panduan naik memudar.
- [x] Saklar **Animasi halus** di Pengaturan, Tampilan dan
      bahasa, bahasa awam, dapat dicari dengan kata animasi.
      Animasi berhenti sendiri bila saklar mati, sistem
      mematikan animasi, atau hemat baterai menyala.
- [x] Ringan di HP kelas POCO M3: tanpa pustaka baru, tanpa
      emoji, lapisan langit berhenti saat lepas dari layar,
      simetris 320dp terang dan gelap.
- [ ] Rasa animasi di HP pemilik belum terbukti; sebut siap
      diuji, bukan beres, sampai pemilik melihatnya sendiri.

---

## 9D. Perapian kode (v2.7.4)

- [x] MainActivity 19.323 baris dipecah per tanggung jawab;
      kini 92 baris, hanya titik masuk dan delegasi.
- [x] Keadaan layar pindah ke `state/AppState.kt`; fungsi
      fitur menjadi extension function MainActivity di folder
      per fitur (home, prayer, qibla, location, adhan,
      settings, backup, ibadah, quran, tajwid, belajar,
      hafalan, mosque, halal, calendar, ramadan, zakat,
      widget, help, developer, ui, navigation, animation,
      onboarding).
- [x] Berkas data/layanan di atas 1.000 baris ikut dipecah
      (pelajaran tajwid per tahap, glosarium/kuis, kamus
      terjemahan, unduhan murottal); terbesar kini 915 baris.
- [x] Perilaku aplikasi tidak berubah: 263 uji logika lolos,
      build release kunci sama, pasang menimpa data tetap.
- [ ] Rasa di HP pemilik belum terbukti; sebut siap diuji,
      bukan beres, sampai pemilik melihatnya sendiri.

---

## 10. Sumber riset

Dibaca 27 Desember 2026 lewat web index. Tautan utama:

- Muslim Pro: https://play.google.com/store/apps/details?id=com.bitsmedia.android.muslimpro&hl=id&gl=US
- Umma: https://play.google.com/store/apps/details?id=com.muslim.android&hl=in&gl=id
- ShalatKu: https://play.google.com/store/apps/details?id=com.kodelokus.prayertime&hl=id
- Jadwal Sholat Dalfindo: https://play.google.com/store/apps/details?id=com.andi.waktusholatdankiblat&hl=id
- Al-Qur'an Indonesia: https://play.google.com/store/apps/details?id=com.andi.alquran.id&hl=in&gl=US
- Athan: https://play.google.com/store/apps/details?id=com.athan&hl=id&gl=US
- Qur'an Kemenag: https://play.google.com/store/apps/details?id=com.quran.kemenag&hl=id
- SIHAT Kemenag: https://sihat.kemenag.go.id/ dan https://sihat.kemenag.go.id/pengembang
- SIMAS Kemenag: https://simas.kemenag.go.id/?hl=id-ID
- BAZNAS: https://cintazakat.baznas.go.id/kalkulator
- API Qur'an Kemenag: https://kemenag.go.id/nasional/ada-api-qur-an-kemenag-akses-mushaf-standar-indonesia-makin-mudah-BXlpk
- KHGT Muhammadiyah: https://muhammadiyah.or.id/2026/01/seberapa-penting-kalender-hijriah-global-tunggal-untuk-penentuan-awal-bulan/
- OpenStreetMap: https://www.openstreetmap.org/copyright/bg
- Tarteel: https://apps.apple.com/ca/app/tarteel-ai-quran-memorization/id1391009396
- Qara'a: https://apps.apple.com/id/app/qaraa-1-belajar-ngaji-quran/id1520521429?l=id
- Verifikasi pengembang Android: https://droidports.com/guides/android-sideloading-rules-developer-verification/

Yang tidak ditemukan riset dan tidak boleh dikarang agent:
survei representatif fitur paling dicari, API publik berlisensi
jelas untuk SIMAS dan BPJPH, syarat lisensi rinci API Qur'an
Kemenag, dan bukti pengguna publik Qiblatku.
