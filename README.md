# Qiblatku — Jadwal Sholat & Arah Kiblat

Aplikasi Android jadwal sholat, kiblat, Al-Qur'an, murottal,
tajwid, dan masjid terdekat. Bahasa Indonesia dan Inggris,
offline-first, tanpa akun, tanpa iklan, data ibadah tersimpan
lokal di HP. Antarmuka hangat dan playful (latar krem, kartu
membulat, kartu biru jadwal, ubin menu warna-warni, navigasi
bawah), dengan aset dan kode orisinal. Inti perhitungan Rust,
UI Kotlin + framework Android.

Deskripsi repo GitHub: "Qiblatku — Jadwal Sholat & Arah Kiblat |
Aplikasi Android jadwal sholat, kiblat, Al-Qur'an, murottal,
tajwid, dan masjid terdekat". Topik: `android`, `kotlin`, `rust`,
`prayer-times`, `qibla`, `quran`.

**v2.7.4** merapikan kode tanpa mengubah perilaku aplikasi:
MainActivity yang tadinya 19.323 baris kini 92 baris, hanya
titik masuk yang mendelegasikan ke berkas per tanggung jawab
(Beranda, jadwal, kiblat, lokasi, adzan, Pengaturan, cadangan,
ibadah, Al-Qur'an, tajwid, belajar, hafalan, masjid, halal,
kalender, Ramadhan, zakat, widget, bantuan, pengembang, UI,
navigasi, animasi, panduan, keadaan layar). Berkas data besar
ikut dipecah; tidak ada lagi berkas di atas 1.000 baris.

**v2.7.3** memasang **animasi halus** di seluruh aplikasi:
langit Beranda bergerak pelan dengan awan berjalan dan
matahari/bulan mengikuti jam, hitung mundur berdenyut lembut,
jarum kompas kiblat bergerak mulus dan menyala serta bergetar
halus saat tepat kiblat, kartu halaman masuk bergeser memudar,
ayat aktif murottal menyala lembut, pindah surah bergeser
seperti membalik halaman, centang tracker dan bintang capaian
muncul membesar, batang kemajuan hafalan terisi bergerak,
lingkaran dzikir berdenyut tiap ketuk, animasi angka zakat
dipertahankan, dan logo splash bergerak masuk. Semua dapat
dimatikan lewat saklar **Animasi halus** di Pengaturan,
Tampilan dan bahasa, dan berhenti sendiri saat hemat baterai
menyala.

**v2.7.2** mempermudah **pindah surah** dan mempercantik
**zakat**. Di layar baca ada tombol **Pindah surah** (kepala
surah juga bisa diketuk) membuka lembar bawah berisi surah
sebelumnya/berikutnya, lompat ayat, dan pencarian 114 surah
tanpa keluar layar baca; dari Beranda kartu Al-Qur'an punya
tombol **Semua surah (114)** langsung ke daftar. Zakat kini
kartu nisab hijau, hasil beranimasi angka menghitung naik,
langkah hitung bernomor bahasa awam, salin/bagikan hasil, dan
sumber cara hitung BAZNAS/Kementerian Agama disebut di
aplikasi: nisab 85 gram emas, kadar 2,5%, fitrah 2,5 kg beras
per jiwa.

**v2.7.1** membuat **lokasi otomatis**. Saat aplikasi dibuka dan
izin lokasi sudah ada, lokasi diperbarui sendiri tanpa pengguna
memencet apa pun. Titik sekarang dicocokkan dengan daftar
tersimpan dalam radius kira-kira **20 km, sekitar satu
kabupaten**: bila masih di daerah yang sama, simpanan yang sudah
ada dipakai dan tidak dibuat simpanan baru; simpanan baru hanya
dibuat bila jauh dari semua simpanan, paling banyak 12, dan
lokasi contoh lama diganti titik nyata pertama. Izin belum ada
diminta sekali dengan bahasa awam dan tidak memaksa; ditolak pun
jadwal tetap memakai lokasi saat ini. Jadwal, kiblat, adzan,
masjid, dan makanan mengikuti lokasi aktif hasil otomatis,
tombol **Perbarui lokasi sekarang** tetap ada sebagai pilihan.

**v2.7.0** menambah **halal dan tempat**. Menu Beranda
**Tempat** kini punya tiga tab sama lebar: **Masjid** (masjid
dan musholla terdekat seperti sebelumnya, kini dengan saringan
Favorit, tanggal hasil, dan tombol direktori resmi SIMAS
Kementerian Agama), **Makanan** (tempat makan terdekat dari
OpenStreetMap yang di data peta bertanda jelas halal, berlabel
jujur bahwa tanda data peta bukan sertifikat halal, dengan
saringan, favorit, panduan perjalanan di dalam aplikasi, dan
tautan koreksi data peta), dan **Cek Halal** (penjelasan bahasa
awam bahwa yang menentukan resmi adalah BPJPH, tombol membuka
pencarian sertifikat resmi BPJPH di peramban, panduan langkah
memeriksa nomor sertifikat, edukasi membaca label dan wajib
halal bertahap bersumber BPJPH, serta catatan hasil cek manual
pengguna — nama produk, nomor sertifikat, tanggal cek, hasil
menurut situs resmi — tersimpan lokal, berfavorit, dan ikut
cadangan). Qiblatku tidak menentukan produk halal atau tidak,
tidak scraping database halal, tanpa akun, tanpa server
sendiri, tanpa donasi.

**v2.6.0** menambah **Al-Qur'an mendalam offline**: **Cari Ayat**
mencari kata di arti Bahasa Indonesia dan teks Arab (boleh tanpa
harakat) sepenuhnya di HP, hasil per ayat dengan potongan dan
sorotan, ketuk membuka ayat itu; **Mushaf** membaca per halaman
mushaf Madinah 604 halaman dengan nomor halaman dan juz, lompat
halaman/juz, ayat utuh menyambung dan basmalah kepala surah
tanpa nomor; **Tafsir Jalalayn Bahasa Indonesia** per ayat
sebagai paket unduhan per surah (ukuran tampil sebelum unduh,
mis. Al-Fatihah 3,5 KB dan Yasin 43 KB), tersimpan lokal,
dibaca tanpa internet sesudah unduh, dan dapat dihapus. Sumber
tafsir Tanzil dengan ketentuan non-komersial dicatat di
[CREDITS.md](CREDITS.md); tanpa akun, tanpa server sendiri,
tanpa donasi.

**v2.5.0** menambah **hafalan dan murajaah terjadwal** di layar
Belajar. Pengguna memilih target per surah atau rentang ayat,
menghafal ayat demi ayat dengan mode Tampil, Petunjuk kata awal,
atau Sembunyi, mendengar murottal ayat itu berulang, lalu menilai
sendiri: **Lancar**, **Masih ragu**, atau **Perlu diulang**.
Jadwal murajaah berikutnya mengikuti penilaian (lancar naik
3/7/14/30 hari, ragu besok, perlu diulang hari ini). Ada daftar
murajaah hari ini, kemajuan per surah, runtunan hari latihan, dan
pengingat harian opsional berbahasa menyemangati. Aplikasi tidak
mengoreksi bacaan dan tidak mengklaim koreksi otomatis; talaqqi
dengan guru tetap terbaik. Data hafalan tersimpan lokal, ikut
cadangan, dan dapat dihapus dari layar Hafalan.

**v2.4.0** menambah **kalender penetapan Indonesia dan
imsakiyah**. Layar Kalender sekarang punya pilihan acuan
**Pemerintah** (sidang isbat Kementerian Agama),
**Muhammadiyah** (Kalender Hijriah Global Tunggal), atau
**Perkiraan** perhitungan aplikasi, yang tersimpan dan juga
dipakai mode Ramadhan. Kartu penetapan terdekat awal
Ramadhan, 1 Syawal, dan 1 Dzulhijjah menampilkan tanggal
Masehi, label **Resmi** atau **Perkiraan**, dan sumbernya:
label Resmi hanya dipakai setelah penetapan terbit, jadi
tanggal Pemerintah 1448 H masih berlabel Perkiraan menunggu
sidang isbat. Ada saklar **pengingat sidang isbat** (pukul
19.30 sehari sebelum perkiraan sidang) dan layar
**Imsakiyah** sebulan Ramadhan terdekat untuk lokasi aktif
(tanggal, imsak, Subuh, berbuka) yang dapat dibagikan
sebagai gambar hitam-putih yang terbaca dicetak dan sebagai
teks. Paket data penetapan versi 1 (29 Desember 2026)
dibundel di aplikasi tanpa server; sumbernya dicatat di
[CREDITS.md](CREDITS.md). Kalender Masehi-Hijriah lama tetap
ada di bawahnya.

**v2.3.1** menaruh **Al-Qur'an di Beranda**: satu kartu ringkas
sesudah kartu jadwal berisi terakhir dibaca, tombol Lanjutkan
membaca, surah pilihan cepat Al-Fatihah, Al-Kahf, Yasin, dan
Al-Mulk, serta ayat hari ini satu baris. Ketuk kartu membuka
ayat terakhir dan tombol kembali pulang ke Beranda.

**v2.3.0** menambah dua hal. Pertama, halaman **Tentang
pengembang**: profil Patriot Kusuma Sejati dengan UI sendiri,
kartu kontak yang bisa diketuk (email
patriot.kusumasejati@gmail.com dengan subjek dan contoh isi
terisi, GitHub @patriotkusuma, kode Qiblatku, Instagram
@patriotkusuma, situs patriotkusuma.my.id), undangan kritik,
saran, koreksi isi — termasuk dari ustadz/guru — dan kolaborasi
sekalian silaturahmi. Qiblatku tetap gratis dan **tidak menerima
donasi** lewat aplikasi. Kedua, **peta ilustrasi dan panduan ke
masjid di dalam aplikasi**: tombol Panduan ke sini membuka peta
yang digambar sendiri dari jalan OpenStreetMap (tanpa ubin
peta), rute mengikuti jalan dari OSRM untuk jalan kaki atau
motor/mobil, petunjuk belokan bahasa awam, sisa jarak dan
perkiraan tiba, titik posisi mengikuti GPS selama layar
terbuka, dan cadangan arah lurus berlabel jujur bila rute gagal
diambil. Tidak perlu membuka aplikasi peta lain. Tulisan versi
di Bantuan dan laporan diagnostik kini membaca versi paket
sebenarnya agar tidak basi lagi.

**v2.2.1** memperluas pilihan qari menjadi **20 qari**
murattal Hafs lengkap dari MP3Quran, ditampilkan sebagai
**dropdown ringkas** dengan cari nama di rincian murottal
dan Pengaturan, bukan daftar kartu menumpuk. Sa'ad
Al-Ghamidi berirama jiharkah tetap ada.

**v2.2.0** adalah **redesign draf untuk dinilai pemilik**
setelah laporan UI bikin pusing dan widget kosong kurang
menarik. Layar baca Al-Qur'an sekarang ayatnya langsung
terlihat: kepala surah ringkas, semua pengaturan baca masuk
satu tombol **Atur bacaan** yang membuka lembar bawah, dan
murottal jadi bilah putar ringkas di bawah dengan halaman
rincian sendiri untuk pilih qari, murottal anak-anak, tempo,
ulang, dan unduhan. Widget kecil dan jadwal berilustrasi
masjid besar pagi/siang/sore/malam/Ramadhan dengan sholat
berikutnya besar, hitung mundur, nama tempat, dan tombol
Kiblat emas.

**v2.1.4** menambah **pilihan qari murottal**: enam qari
murattal Hafs lengkap 114 surah dari MP3Quran — Mishary
Rashid Alafasy, Mahmoud Khalil Al-Husary, Sa'ad Al-Ghamidi
berirama **jiharkah**, Abdulrahman As-Sudais, Muhammad
Siddiq Al-Minshawi, dan Maher Al-Muaiqly. Kartu qari di
panel murottal dan Pengaturan menyebut nama, irama yang
terverifikasi, tempo bacaan, dan cocok untuk siapa dalam
bahasa awam. Sorotan ayat dan kata per kata tetap jalan
untuk semua qari karena data waktu ayat dan katanya ada di
sumber yang sama; unduhan offline terpisah per qari dan
pilihan qari tersimpan.

**v2.1.3** menambah **sorotan kata per kata saat murottal**:
kata yang sedang dibaca tersorot lembut bergerak mengikuti
bacaan qari di dalam kalimat ayat yang tetap utuh menyambung
dari kanan, membantu pemula dan anak mengikuti bacaan. Data
waktu katanya asli dari MP3Quran, sumber yang sama dengan
audionya, untuk Alafasy dan Al-Husary; dibuat otomatis
sehingga bisa sedikit meleset, dan itu dinyatakan jujur di
panel murottal. Bila data asli tidak tersedia, sorotannya
perkiraan dari lama ayat dan dinyatakan sebagai perkiraan.
Saklarnya bisa dimatikan, jeda membekukan sorotan, dan layar
mengikuti baris kata aktif pada ayat panjang.

**v2.1.2** merevisi alert dan teks Arab: semua alert
informasi (juga pilihan dan isian) memakai cangkang Qiblatku
sendiri — kepala berikon, judul jelas, tombol besar — bukan
dialog bawaan Android. Alert tajwid kini menyertakan
**potongan ayat yang ditekan**, tampil utuh menyambung dari
kanan dengan kata hukum berwarna, cara membaca langkah demi
langkah, contoh lain, dan tombol **Dengar ayat ini** tetap di
tempat. Tulisan Arab selalu **dari kanan** di layar baca,
contoh tajwid, do'a, dzikir, dan alert, dan jarak antar
barisnya dikurangi menjadi lebih rapat (bawaan 1,45, pilihan
Rapat/Nyaman/Lega) agar tidak terlalu tinggi.

**v2.1.1** adalah revisi penting Al-Qur'an dari pemilik:
kalimat ayat selalu tampil **utuh menyambung** walaupun warna
tajwid menyala — warna diterapkan pada kata utuh yang memuat
hukumnya, bukan memecah huruf demi huruf, tanpa kotak, dan
kartu ayat tidak memotong ayat panjang. Tombol kembali HP dan
di aplikasi kini mengikuti halaman dan tab sebelumnya persis
(dari mode Pemula kembali ke Pemula, bukan melompat ke
Al-Qur'an). Ditambah **Murottal anak-anak** di mode Pemula dan
Anak: bacaan pelan dan jelas untuk ditirukan, tempo
diperlambat, surah pendek diulang tiga kali dengan tombol
dengar besar; suaranya qari dewasa Mahmoud Khalil Al-Husary
yang sudah berizin di aplikasi ini, bukan suara anak, dan itu
dinyatakan jujur di aplikasi.

**v2.1.0** mengembangkan bagian Al-Qur'an: saklar **Warna
tajwid** di layar baca mewarnai hukum nun sakinah/tanwin, mim
sakinah, mad, qalqalah, tafkhim, dan tanda waqaf dengan legenda
bahasa awam; ketuk huruf berwarna untuk penjelasan singkat dan
tautan pelajaran tajwid terkait (pewarnaan hanya tampilan, teks
mushaf tidak diubah). **Tema baca** menyediakan kertas krem,
hijau lembut, biru malam, kontras tinggi, dan anak ceria, plus
ukuran huruf Arab/latin dan jarak baris, berlaku di layar baca,
do'a, dan contoh tajwid. Layar Belajar kini punya mode
**Biasa/Pemula/Anak**: pemula dan anak mendapat langkah baca
harian, bintang capaian, surah pendek kartu besar dengan tombol
dengar, pengenalan huruf dan harakat bertahap, dan huruf
hijaiyah berkelompok. Mode biasa, penanda, dan kemajuan lama
tetap ada.

**v2.0.4** merombak tampilan teks Belajar Tajwid agar tidak
menumpuk: satu pelajaran dibuka per halaman bagian pendek —
inti satu kalimat besar, materi poin kalimat di kartu, contoh
ayat satu per halaman dengan cara membaca langkah demi
langkah, ingat ini dan kesalahan umum, lalu latihan dan kuis —
dengan penanda Bagian x dari y, tombol Kembali/Lanjut, warna
aksen per tahap, dan daftar pelajaran kartu ringkas. Materi
21 pelajaran, kemajuan, kuis, dan tombol dengar contoh di
layar tajwid tidak berubah.

**v2.0.3** memperkaya Belajar Tajwid dan memperbaiki tombol
dengarnya: 21 pelajaran bertahap dalam 4 tahap (sifat huruf,
idgham, hamzah washal dan lam ta'rif, mad cabang, qalqalah,
tafkhim-tarqiq, lam jalalah, ra, tanda mushaf, waqaf-ibtida,
bacaan khusus Hafs, latihan baca, glosarium), 41 soal kuis
termasuk kuis per bab, peta belajar dengan kemajuan, contoh
Arab besar bersorot, dan sumber klasik tiap pelajaran. Tombol
dengar contoh ayat sekarang memutar di layar tajwid itu juga
dengan tombol jeda/lanjut dan berhenti, tidak lagi terlempar
ke layar Al-Qur'an. Kemajuan pelajaran lama tetap terbaca.

**v2.0.2** merombak layar Pengaturan agar mudah untuk orang awam:
lima kelompok besar (Adzan dan pengingat, Lokasi dan jadwal,
Tampilan dan bahasa, Data dan cadangan, Bantuan dan tentang),
pencarian pengaturan, dan rincian di sublayar per kelompok.
Semua pengaturan lama tetap ada dan nilainya tidak berubah.

**v2.0.1** memperbaiki keandalan adzan saat aplikasi ditutup:
peringatan izin di Beranda, catatan adzan berikutnya dan terakhir
berbunyi di Bantuan, pemberitahuan cadangan bila HP menolak pemutar
latar, dan panduan khusus Xiaomi/POCO (Mulai otomatis, Penghemat
baterai Tanpa batasan, kunci di aplikasi terakhir).

**v2.0.0** menambahkan: bahasa Inggris (terjemahan ayat dan arti
do'a tetap Bahasa Indonesia), cadangan terenkripsi kata sandi
tanpa server, layout tablet/lipat dua kolom, splash animasi,
panduan interaktif pertama kali, Belajar Tajwid bertahap dengan
kuis, dan APK pendamping Wear OS terpisah. Sinkronisasi server
dan rilis Play Store tetap ditunda (biaya nol).

Landing page pengenalan ada di folder `landing/` dan terbit di
https://patriotkusuma.github.io/qiblatku/ (GitHub Pages, deploy
otomatis dari folder `landing/`).

## Struktur kode

`app/src/main/java/id/qiblatku/app/`:

- `MainActivity.kt` — titik masuk saja (92 baris): memegang
  `state/AppState.kt` (seluruh keadaan layar) dan
  mendelegasikan siklus hidup.
- Folder per fitur berisi extension function MainActivity:
  `home/`, `prayer/`, `qibla/`, `location/`, `adhan/`,
  `settings/`, `backup/`, `ibadah/`, `quran/`, `tajwid/`,
  `belajar/`, `hafalan/`, `mosque/`, `halal/`, `calendar/`,
  `ramadan/`, `zakat/`, `widget/`, `help/`, `developer/`,
  `ui/` (tema, komponen, dialog), `navigation/`,
  `animation/`, `onboarding/`, `state/`.
- Berkas akar: logika murni dan data (`*Logic.kt`, `*Data.kt`,
  pelajaran tajwid per tahap, kamus terjemahan `I18n*.kt`),
  komponen Android yang namanya tidak boleh berubah
  (layanan adzan/murottal, penerima alarm, widget, penyedia
  berkas), dan jembatan Rust `RustBridge.kt`.
- `rust-core/` — inti perhitungan Rust (jadwal dan kiblat).
- `wear/` — aplikasi pendamping Wear OS.
- `landing/` — landing page GitHub Pages.
- `tools/build-manual.sh` — build release tanpa Gradle yang
  terbukti di VM pengembangan; proyek tetap Gradle standar.

## Pasang APK

Unduh `Qiblatku-v2.7.4-release.apk` dari GitHub Releases atau
tautan rilis resmi, lalu buka berkasnya di HP (izinkan instal
dari sumber tidak dikenal bila diminta). Syarat: Android 8
(API 26) atau lebih baru, arm64-v8a atau armeabi-v7a. APK ini
dapat dipasang menimpa versi release sebelumnya tanpa menghapus
data. APK jam `Qiblatku-Wear-v2.0.0-release.apk` dipasang terpisah
di jam Wear OS. Verifikasi SHA-256 pada catatan rilis sebelum
memasang.

Rencana fitur tambahan dan pengingat untuk agent/pengembang yang
melanjutkan proyek ini ada di [PRD.md](PRD.md) (v0.2–v1.0),
[PRD-LANJUTAN.md](PRD-LANJUTAN.md) (pengembangan setelah v1.0.1:
stabilisasi dan distribusi gratis, murottal, masjid terdekat,
kebiasaan ibadah, v2.0; rilis Play Store ditunda pemilik), dan
[PRD-V2.1.md](PRD-V2.1.md) (pengembangan setelah v2.0.0 dari
riset kebutuhan aplikasi Muslim Indonesia: keandalan adzan,
kalender penetapan Indonesia, hafalan SRS, Qur'an mendalam,
halal). Baca dokumen itu sebelum mengerjakan fitur baru.

![Logo Qiblatku](assets/branding/qiblatku-logo.png)

Pratinjau tampilan pada lebar 320dp (mockup setia-metrik dari layout
aplikasi, bukan tangkapan layar perangkat): Beranda
`assets/branding/qiblatku-preview-beranda-320dp.png`, empat varian
ilustrasi kartu `assets/branding/qiblatku-preview-kartu-waktu.png`
(render ulang: `python3 tools/make_preview.py`), serta layar v0.2
Tracker, Pengingat & iqamah, dan widget
`assets/branding/qiblatku-preview-tracker-320dp.png`,
`assets/branding/qiblatku-preview-pengingat-320dp.png`,
`assets/branding/qiblatku-preview-widget-320dp.png`
(render ulang: `python3 tools/make_preview_v02.py`), serta layar v0.3
Do'a, Dzikir, Catatan, Jadwal Bulanan, dan widget berilustrasi empat
waktu `assets/branding/qiblatku-preview-doa-320dp.png`,
`assets/branding/qiblatku-preview-dzikir-320dp.png`,
`assets/branding/qiblatku-preview-catatan-320dp.png`,
`assets/branding/qiblatku-preview-jadwal-bulanan-320dp.png`,
`assets/branding/qiblatku-preview-widget-ilustrasi.png`
(render ulang: `python3 tools/make_preview_v03.py`), serta layar v0.4
Belajar, daftar surah, baca Al-Qur'an, Asmaul Husna, kalender Hijriah,
dan widget ukuran minimum
`assets/branding/qiblatku-preview-belajar-320dp.png`,
`assets/branding/qiblatku-preview-quran-daftar-320dp.png`,
`assets/branding/qiblatku-preview-quran-baca-320dp.png`,
`assets/branding/qiblatku-preview-asmaul-320dp.png`,
`assets/branding/qiblatku-preview-kalender-hijriah-320dp.png`,
`assets/branding/qiblatku-preview-widget-minimum.png`
(render ulang: `python3 tools/make_preview_v04.py`), serta layar v0.5
Beranda tema gelap, metode perhitungan, daftar lokasi tersimpan, dan
tampilan/cadangan data
`assets/branding/qiblatku-preview-beranda-gelap-320dp.png`,
`assets/branding/qiblatku-preview-metode-320dp.png`,
`assets/branding/qiblatku-preview-lokasi-320dp.png`,
`assets/branding/qiblatku-preview-cadangan-320dp.png`
(render ulang: `python3 tools/make_preview_v05.py`), serta perbaikan
kontras tema gelap v0.5.1
`assets/branding/qiblatku-preview-beranda-gelap-v051-320dp.png` dan
`assets/branding/qiblatku-preview-kontras-gelap-v051-320dp.png`
(render ulang: `python3 tools/make_preview_v051.py`), serta layar
v1.0.0 Beranda mode Ramadhan, Ramadhan/tracker puasa, dan kalkulator
zakat dalam tema terang dan gelap
`assets/branding/qiblatku-preview-beranda-ramadan-v100-320dp.png`,
`assets/branding/qiblatku-preview-ramadhan-v100-320dp.png`,
`assets/branding/qiblatku-preview-zakat-v100-320dp.png` (dan varian
`-gelap` masing-masing; render ulang:
`python3 tools/make_preview_v10.py`), serta koreksi v1.0.1 awal surah
Al-Baqarah (basmalah kepala surah) dan kalender Masehi terang/gelap
`assets/branding/qiblatku-preview-quran-basmalah-v101-320dp.png`,
`assets/branding/qiblatku-preview-kalender-masehi-v101-320dp.png`,
`assets/branding/qiblatku-preview-kalender-masehi-v101-320dp-gelap.png`
(render ulang: `python3 tools/make_preview_v101.py`), serta layar
v1.1 Bantuan & tentang dan v1.2 pemutar murottal terang/gelap
`assets/branding/qiblatku-preview-bantuan-v11-320dp.png`,
`assets/branding/qiblatku-preview-murottal-v12-320dp.png` (dan
varian `-gelap` masing-masing; render ulang:
`python3 tools/make_preview_v12.py`).

## Kontak & kolaborasi pengembang

Qiblatku dikembangkan oleh **Patriot Kusuma Sejati**, software
engineer di Yogyakarta. Aplikasi ini gratis, tanpa iklan, tanpa
akun, dan tidak menerima donasi. Kritik, saran, koreksi isi —
termasuk dari ustadz dan guru yang menemukan materi yang keliru
atau bisa diperbaiki — serta tawaran kolaborasi sangat disambut,
sekalian silaturahmi:

- Email: patriot.kusumasejati@gmail.com
- GitHub: https://github.com/patriotkusuma
  (kode Qiblatku: https://github.com/patriotkusuma/qiblatku)
- Instagram: https://instagram.com/patriotkusuma
- Situs: https://patriotkusuma.my.id

Di dalam aplikasi, halaman yang sama ada di Pengaturan >
Bantuan dan tentang > Tentang pengembang.

## Fitur

### Beranda
- Salam, tanggal Masehi + Hijriah (kalender Islam Android; bisa
  berbeda 1 hari dari penetapan resmi).
- Kartu biru berilustrasi masjid yang berganti mengikuti waktu hari
  menurut jadwal sholat lokasi terpilih: **pagi** (Subuh-Dzuhur),
  **siang** (Dzuhur-Ashar), **sore** (Ashar-Maghrib), **malam**
  (Maghrib-Subuh); berganti langsung saat periode berubah. Di atasnya:
  nama tempat + koordinat, hitung mundur besar ke sholat berikutnya,
  dan lima waktu sholat hari ini dalam lima kolom sama lebar (yang
  berikutnya disorot). Scrim biru gelap di sisi kiri menjaga teks
  putih tetap terbaca di atas langit terang.
- Seluruh ikon antarmuka memakai ikon vektor Lucide (SVG, lisensi ISC)
  yang dikonversi ke Android vector drawable — tidak ada emoji.
  Sumber SVG di `assets/icons/lucide/`, konversi dengan
  `python3 tools/convert_lucide_icons.py`.
- Layout responsif untuk HP kecil (diuji rancangan pada 320-412dp):
  satu grid margin 16/20dp, menu grid simetris dengan label di tengah,
  navigasi bawah empat item sama lebar (ikon di atas label), dan
  konten bisa digulir melewati navigasi bawah.
- Tombol besar Arah Kiblat (bearing + jarak ke Ka'bah).
- Ubin menu warna-warni (Kiblat, Jadwal, Lokasi, Do'a, Dzikir,
  Tracker, Catatan, Tentang) semuanya berfungsi sejak v0.3.
- Banner hitung mundur iqamah muncul di Beranda selama jeda antara
  adzan dan iqamah berjalan.

### Jadwal
- Jadwal hari ini (termasuk Syuruq) dan besok, sholat berikutnya
  disorot, plus tombol menuju Jadwal Bulanan (v0.3).

### Kiblat
- Dial kompas yang berputar mengikuti sensor perangkat
  (rotation vector, atau akselerometer + magnetometer).
- Panah emas arah kiblat, bearing derajat dari utara, jarak ke
  Ka'bah, dan petunjuk "putar ke kanan/kiri …° lagi".
- Bila sensor tidak ada/kurang akurat: geseran simulasi arah manual
  (berlabel jelas), plus tombol kembali ke sensor.

### Lokasi
- **Default demo**: Ciledug, Kota Tangerang (-6,23 / 106,72), sesuai
  tangkapan layar referensi dan berlabel "demo" — ini **bukan**
  diasumsikan rumah pengguna.
- **Banyak lokasi tersimpan** (v0.5): daftar lokasi dengan nama
  tampilan yang dapat diubah (mis. Rumah, Kantor), nama tempat hasil
  geocode, koordinat, dan sumber (GPS/manual/demo); satu lokasi
  aktif, lokasi non-aktif dapat dihapus. Lokasi aktif dari versi
  lama termigrasi otomatis menjadi lokasi tersimpan pertama.
  Mengganti lokasi aktif menghitung ulang jadwal, alarm, dan widget.
- **Lokasi otomatis** (v2.7.1, menggantikan mode perjalanan
  v0.5): saat aplikasi dibuka dan izin lokasi sudah ada, titik
  sekarang dibaca sendiri lalu dicocokkan dengan daftar tersimpan
  dalam radius kira-kira 20 km (sekitar satu kabupaten). Dekat
  simpanan yang ada berarti simpanan itu dipakai, koordinat dan
  nama tempatnya diperhalus, tanpa simpanan baru. Jauh dari semua
  simpanan berarti simpanan baru dibuat (paling banyak 12;
  simpanan GPS otomatis tertua yang tidak aktif diganti bila
  penuh, lokasi contoh diganti titik nyata pertama). Izin belum
  ada diminta sekali bahasa awam, tidak memaksa dan tidak
  diulang tiap dibuka. Tanpa pelacakan latar belakang: lokasi
  hanya dibaca saat aplikasi dibuka atau tombol manual ditekan.
- Tombol GPS (izin lokasi) dan masukan koordinat manual; pilihan
  tersimpan dan alarm adzan dijadwalkan ulang otomatis.
- Nama tempat dicari otomatis dari koordinat (reverse-geocode
  `Geocoder` Android di thread latar), mis. "Ciledug, Kota Tangerang,
  Banten", ditampilkan bersama koordinat dan akurasi GPS. Nama
  tersimpan agar langsung tampil saat aplikasi dibuka lagi; nama
  manual dapat menimpanya. Bila geocoder gagal/offline, koordinat
  tetap ditampilkan dengan catatan "nama tempat tidak tersedia
  (offline)". Geocoder dapat membutuhkan jaringan; perhitungan
  jadwal/kiblat tetap offline.

### Adzan otomatis (berbunyi meski aplikasi ditutup)
- Alarm eksak `AlarmManager` untuk lima waktu sholat; dijadwalkan
  ulang setelah berbunyi, setelah boot, setelah jam/zona waktu
  berubah, dan setiap lokasi/pengaturan berubah.
- Saat waktunya tiba, foreground service tipe `mediaPlayback`
  memutar adzan dengan notifikasi (nama sholat + tombol Berhenti),
  memakai aliran audio alarm agar terdengar meski HP senyap.
- Saklar utama + saklar per sholat di Pengaturan.
- **4 pilihan suara muadzin** berlisensi bebas terverifikasi
  (CC0 / CC BY / CC BY-SA dari Wikimedia Commons) dengan tombol
  dengar pratinjau, pilihan tersimpan, plus opsi berkas audio
  sendiri dari HP. Rincian: [CREDITS.md](CREDITS.md).
- Tombol **"Uji adzan 1 menit lagi"** untuk membuktikan adzan
  berbunyi setelah aplikasi ditutup.
- Panduan izin di dalam aplikasi: notifikasi (Android 13+), alarm
  tepat waktu (`SCHEDULE_EXACT_ALARM`), dan pembebasan hemat
  baterai. Bila izin alarm eksak ditolak, aplikasi memakai alarm
  tidak-eksak sebagai cadangan (bisa terlambat beberapa menit).

### Pengingat sebelum adzan & iqamah (v0.2)
- Pengingat ringan per sholat: mati, 5, 10, 15, atau 30 menit sebelum
  adzan (awal 10 menit), bunyi notifikasi bawaan perangkat dan getar
  opsional; menghormati mode senyap/Jangan Ganggu.
- Jeda iqamah per sholat: mati, 5, 10, 15, 20, 25, atau 30 menit
  setelah adzan (awal Subuh 20, Dzuhur 10, Ashar 10, Maghrib 5,
  Isya 10). Hitung mundur tampil di Beranda dan sebagai notifikasi
  chronometer mundur; penanda singkat berbunyi saat iqamah tiba.
- Pengingat/iqamah terpisah dari saklar adzan dan dijadwalkan ulang
  bersama alarm adzan (boot, jam/zona berubah, lokasi/pengaturan
  berubah), tanpa alarm ganda atau sisa.
- Tombol uji di Pengaturan: "Uji pengingat" (15 detik) dan
  "Uji iqamah" (hitung mundur 1 menit lalu penanda).

### Tracker sholat (v0.2)
- Tandai lima sholat: Sudah, Jamaah, Qadha, atau Kosong; hari lampau
  dapat diubah sampai 30 hari. Bahasa menyemangati, tidak menghakimi.
- Ringkasan rentetan hari lengkap, persentase 7 hari terakhir dan
  bulan ini, sholat yang paling sering belum ditandai, dan kalender
  bulanan (ketuk tanggal untuk melihat/mengubah tanda).
- Catatan qadha per sholat (tambah/kurang manual; menandai status
  Qadha mengurangi catatan satu).
- Pengingat lembut opsional pukul 21.00 untuk menandai hari ini
  (awal mati, hanya bila belum lengkap).
- Data tersimpan lokal di SQLite perangkat
  (`qiblatku_tracker.db`, skema v4 sejak v0.5); tidak dikirim ke
  mana pun.

### Widget layar utama (v0.2, berilustrasi sejak v0.3, diperbaiki v0.4)
- Dua widget: **Qiblatku Kecil** (sholat berikutnya, jam, hitung
  mundur) dan **Qiblatku Jadwal** (lima waktu hari ini, berikutnya
  disorot). Keduanya menampilkan nama tempat dan tombol Kiblat.
- **Kedua widget berilustrasi gambar masjid** yang berganti
  pagi/siang/sore/malam mengikuti jadwal sholat lokasi aktif, sama
  seperti kartu Beranda, dengan scrim gelap di kiri dan strip panel
  gelap agar teks tetap terbaca.
- Ketuk widget membuka Beranda; tombol Kiblat membuka layar Kiblat.
- Diperbarui tiap menit hanya bila widget terpasang, dan langsung
  saat jadwal/lokasi berubah atau setelah restart.
- Cara pasang: buka Pengaturan di aplikasi, bagian **Widget layar
  utama**, ketuk **Widget Kecil** atau **Widget Jadwal**; atau tekan
  lama layar utama HP, pilih Widget, cari Qiblatku, lalu seret widget
  yang diinginkan. Ukuran minimum widget kecil 110x110dp dan widget
  jadwal 250x110dp agar muat di sel launcher kecil.

### Do'a harian (v0.3)
- 35 do'a pilihan dalam 6 kategori (Pagi & Petang, Setelah Sholat,
  Makan & Minum, Tidur & Bangun, Masjid & Safar, Kebaikan
  Dunia-Akhirat), terbundel offline.
- Setiap do'a: teks Arab (kanan-ke-kiri, harakat utuh), transliterasi,
  terjemahan Bahasa Indonesia, rujukan surah/ayat atau perawi, dan
  catatan pemakaian bila ada. Ukuran huruf Arab dapat diperbesar.
- Pencarian (judul, isi, transliterasi, rujukan), favorit, dan
  terakhir dibaca tersimpan lokal. Do'a dapat dibagikan sebagai teks.
- Pendekatan sumber: teks Arab klasik dari Al-Qur'an/hadits;
  transliterasi dan terjemahan ditulis khusus untuk Qiblatku, tidak
  menyalin kompilasi berhak cipta (lihat CREDITS.md).

### Dzikir / tasbih digital (v0.3)
- 8 preset dzikir dengan teks Arab, arti, dan rujukan; target 33,
  100, atau kustom (1-100.000).
- Lingkaran ketuk besar simetris, getar halus tiap ketukan dan getar
  berbeda saat target tercapai (dapat dimatikan), tombol kurang satu
  dan ulang, putaran berikutnya setelah target tercapai.
- Mode **Setelah Sholat**: rangkaian Subhanallah, Alhamdulillah,
  Allahu Akbar masing-masing 33 kali, ditutup tahlil satu kali,
  dengan kemajuan langkah yang terlihat.
- Riwayat total harian tersimpan lokal; hitungan sesi tidak hilang
  saat aplikasi ditutup; layar dapat ditahan tetap menyala.

### Catatan ibadah (v0.3)
- Buat, ubah, hapus, sematkan (pin), cari, dan bagikan catatan;
  tanggal Masehi + Hijriah tampil otomatis.
- Tersimpan otomatis setiap perubahan ke SQLite lokal (skema v4 sejak v0.5);
  data tracker v0.2 tetap utuh setelah pembaruan.

### Jadwal bulanan (v0.3)
- Tabel jadwal satu bulan untuk lokasi aktif (termasuk Syuruq),
  hari ini disorot, dapat berpindah bulan; perhitungan sama persis
  dengan jadwal harian.
- Bagikan sebagai gambar PNG rapi (nama tempat, bulan, metode) atau
  sebagai teks; gambar dibuat di perangkat, tanpa unggahan.

### Belajar (v0.4)
- Tab **Belajar** di Beranda kini berfungsi: ayat harian, hadits
  harian, Al-Qur'an, Asmaul Husna, kalender Hijriah, dan pengingat
  puasa sunnah.
- **Al-Qur'an**: daftar 114 surah dengan pencarian (nama, arti,
  nomor), baca per ayat (20 ayat per halaman) dengan teks Arab
  Utsmani berharakat lengkap dan bertanda waqaf, huruf Amiri Quran,
  dan terjemahan Bahasa Indonesia, ukuran huruf Arab dapat
  diperbesar, terjemahan dapat disembunyikan, penanda ayat, dan
  terakhir dibaca. Ketuk ayat untuk menandainya sebagai terakhir
  dibaca; ikon penanda menyimpan ayat. Semuanya offline.
  Basmalah awal surah tampil sebagai kepala surah tanpa nomor dan
  tidak masuk hitungan ayat (Al-Fatihah basmalahnya ayat 1;
  At-Taubah tanpa basmalah) — koreksi pengguna v1.0.1.
- **Murottal (v1.2)**: dengarkan bacaan Mishary Rashid Alafasy
  atau Mahmoud Khalil Al-Husary (murattal, Hafs) dari
  MP3Quran.net. Putar per ayat (tombol putar pada kartu ayat) dan
  per surah, ayat yang dibaca tersorot dan layar mengikuti,
  jeda/lanjut, ayat sebelum/berikut, berhenti, tempo
  0,75x/1x/1,25x/1,5x, ulang rentang ayat untuk hafalan
  (1/3/5/10 kali atau terus), putar latar dengan kontrol
  notifikasi, dan posisi terakhir tersimpan. Unduh per surah
  untuk offline dengan ukuran dinyatakan dulu, peringatan unduhan
  besar, pilihan unduh hanya Wi-Fi (awal menyala), progres dan
  pembatalan, serta pengelola unduhan (total ukuran, hapus per
  surah/semua). Tidak ada unduhan otomatis; memutar tanpa unduhan
  memakai kuota internet dan dinyatakan di layar. Basmalah
  pembuka tidak dihitung ayat (Al-Fatihah ayat 1; At-Taubah tanpa
  basmalah). Adzan didahulukan: murottal jeda saat adzan berbunyi.
  Audio tidak dibundel ke APK. Lisensi dan gerbang pemeriksaannya
  di [CREDITS.md](CREDITS.md).
- Sumber teks: teks Arab Tanzil Project (tanzil.net) Uthmani v1.1
  varian tanda waqaf, lisensi CC BY 3.0, berkas dipakai verbatim
  tanpa perubahan; huruf Amiri Quran lisensi OFL 1.1; terjemahan
  Kementerian Agama RI melalui Tanzil untuk penggunaan
  non-komersial; metadata surah Tanzil CC BY. Rincian dan syaratnya
  di [CREDITS.md](CREDITS.md). Bila Qiblatku kelak dikomersialkan,
  terjemahan harus diganti atau izinnya diminta.
- **Asmaul Husna**: 99 nama dengan teks Arab, latin, dan arti,
  dapat dicari.
- **Kalender penetapan & imsakiyah** (v2.4.0): pilihan acuan
  Pemerintah/Muhammadiyah (KHGT)/Perkiraan tersimpan, kartu
  penetapan terdekat Ramadhan/Syawal/Dzulhijjah berlabel
  Resmi/Perkiraan beserta sumber dan tanggal paket data,
  pengingat sidang isbat, dan imsakiyah sebulan per lokasi
  aktif yang dapat dibagikan gambar hitam-putih dan teks.
- **Hafalan & murajaah** (v2.5.0): target per surah atau rentang
  ayat, sesi ayat demi ayat mode Tampil/Petunjuk kata awal/
  Sembunyi (ayat utuh saat ditampilkan), dengar murottal ulang
  ayat, penilaian Lancar/Masih ragu/Perlu diulang dengan jadwal
  pengulangan 3/7/14/30 hari, besok, atau hari ini, daftar
  murajaah hari ini, kemajuan per surah, runtunan hari, dan
  pengingat harian opsional. Nilai sendiri, tanpa klaim koreksi
  otomatis; data lokal ikut cadangan dan dapat dihapus.
- **Cari ayat, mushaf & tafsir** (v2.6.0): pencarian kata Arab
  (berharakat/gundul) dan Indonesia offline dengan hasil
  surah:ayat, mushaf per halaman 604 halaman dan 30 juz dengan
  lompat halaman/juz, dan tafsir Jalalayn Bahasa Indonesia
  paket unduhan per surah berukuran tampil, terverifikasi,
  tersimpan lokal, dapat dihapus.
- **Kalender Masehi & Hijriah** (v1.0.1): kalender ganda dengan
  Masehi sebagai tampilan awal agar orang awam tidak bingung dan
  Hijriah sebagai pilihan; setiap sel menampilkan kedua tanggal,
  kepala menyebut kedua kalender, hari ini ditandai jelas, hari
  penting Islam dan Ayyamul Bidh diberi keterangan bahasa awam,
  ketuk tanggal menampilkan rincian kedua tanggal, ada tombol
  Hari Ini. Hasil perhitungan Hijriah dapat berbeda 1 hari dari
  penetapan resmi.
- **Puasa sunnah**: Senin, Kamis, dan Ayyamul Bidh (13-15 Hijriah);
  pengingat opsional berbunyi pukul 19.30 malam sebelumnya,
  diaktifkan dari layar Belajar.

### Personalisasi (v0.5)
- **Metode perhitungan**: Kemenag RI (awal, hasil sama seperti versi
  sebelumnya), Muslim World League (Subuh 18°, Isya 17°), ISNA
  (15°/15°), Mesir (19,5°/17,5°), Makkah Umm al-Qura (Subuh 18,5°,
  Isya Maghrib + 90 menit, dan +120 menit selama mode Ramadhan
  aktif sejak v1.0.0), dan sudut kustom Subuh/Isya (10-25°).
  Mazhab Ashar Syafi'i (faktor 1) atau Hanafi (faktor 2), serta
  penyesuaian ihtiyath per sholat (-30 sampai +30 menit) yang
  menimpa ihtiyath bawaan metode. Semua dihitung di inti Rust;
  perubahan langsung menghitung ulang jadwal, ilustrasi kartu,
  alarm adzan/pengingat/iqamah, widget, dan jadwal bulanan. Nama
  metode tampil di layar Jadwal, Pengaturan, dan jadwal bulanan
  yang dibagikan.
- **Tema gelap**: Terang, Gelap, atau Ikuti sistem, berlaku di
  semua layar termasuk dialog dan kompas; ilustrasi kartu dan
  widget tetap tampil. **Ukuran huruf aplikasi** 90%/100%/115%/130%
  mengalikan ukuran huruf sistem. v0.5.1 memperbaiki kontras tema
  gelap (kartu info Beranda dan audit chip/tombol/status/dialog di
  semua layar) setelah laporan pengguna bahwa ada tulisan yang
  tidak terbaca di tema gelap.
- **Cadangan & pulihkan data**: ekspor satu berkas JSON berversi
  berisi pengaturan (metode, lokasi, tema), lokasi tersimpan,
  tracker, qadha, catatan, favorit/terakhir do'a, riwayat dzikir,
  penanda/terakhir Al-Qur'an, tracker puasa/tarawih dan
  qadha puasa Ramadhan, serta target/jadwal/kemajuan hafalan
  (v2.5.0), lewat pemilih berkas atau tombol
  bagikan. Impor menampilkan ringkasan isi dan meminta konfirmasi
  sebelum menimpa; berkas rusak/bukan cadangan ditolak tanpa
  mengubah data. Aplikasi tidak mengunggah cadangan ke mana pun.
  Catatan: berkas audio adzan pilihan sendiri dirujuk dengan URI
  perangkat asal, jadi di HP lain berkas itu perlu dipilih ulang.

### Mode Ramadhan (v1.0.0)
- Aktif **otomatis** mengikuti acuan kalender pilihan pengguna
  (v2.4.0: Pemerintah/Muhammadiyah/Perkiraan) bila paket data
  penetapan mencakup tanggalnya, selain itu perhitungan
  cadangan berlabel perkiraan; dapat dinyalakan/dimatikan
  manual (Otomatis/Nyala/Mati) untuk uji dan perbedaan
  penetapan.
- Kartu Ramadhan di Beranda dan layar Ramadhan menampilkan
  **Imsak** (Subuh dikurangi 10 menit, dapat diatur 0-20 menit),
  Subuh, dan **Berbuka** (Maghrib) sama lebar, dengan hitung mundur
  imsak/berbuka berikutnya. Kartu Beranda dan widget malam memakai
  ilustrasi khusus Ramadhan (masjid berkubah teal, bulan sabit,
  lentera) selama mode aktif.
- **Pengingat sahur** (15/30/45/60 menit sebelum imsak atau mati)
  dan **pengingat berbuka** saat Maghrib berbunyi meski aplikasi
  ditutup, memakai alarm eksak yang sama dengan adzan.
- **Tracker puasa** per hari (Puasa/Tidak/Qadha/Kosong) dan
  **tarawih** (Sudah/Tidak/Belum, jumlah rakaat opsional), ringkasan
  bulan Ramadhan, dan catatan qadha puasa yang berkurang saat hari
  ditandai Qadha. Data lokal (SQLite skema v5) dan ikut cadangan
  JSON.
- Metode Makkah: Isya Maghrib +120 menit selama mode Ramadhan
  aktif, +90 menit di luar Ramadhan.

### Kalkulator zakat (v1.0.0)
- **Penghasilan**: nisab 85 gram emas per tahun, kadar 2,5%,
  pilihan hitung bulanan (nisab tahunan/12) atau tahunan.
- **Tabungan/emas**: nisab 85 gram emas, syarat haul satu tahun,
  kadar 2,5%.
- **Fitrah**: per jiwa, pilihan beras kg (awal 2,5 kg/jiwa) atau
  uang dengan harga beras per kg yang dapat diubah.
- Harga emas per gram dan beras per kg dapat diubah pengguna;
  nilai awalnya **contoh** (emas Rp1.000.000/gram, beras
  Rp15.000/kg), bukan harga pasar terkini — periksa harga setempat.
  Rumus, nisab, asumsi, dan contoh hitung ditampilkan terbuka;
  hasil di bawah nisab dinyatakan belum wajib zakat menurut
  hitungan ini. Contoh: penghasilan Rp10.000.000/bulan pada emas
  contoh menghasilkan zakat Rp250.000/bulan.
- Pengingat zakat opsional pukul 19.30 pada tanggal/bulan Hijriah
  pilihan pengguna; hasil dapat dibagikan sebagai teks.
- Hasil adalah **perkiraan bantu hitung, bukan fatwa**; tanyakan
  lembaga amil atau ulama setempat untuk kepastian.

### Kesiapan Play Store (v1.0.0)
- v1.0.0 adalah build **release** (`debuggable=false`), memuat
  **arm64-v8a + armeabi-v7a**, ditandatangani kunci rilis khusus
  Qiblatku (bukan kunci debug; lihat bagian Build).
- Dokumen rilis: [docs/PLAY_STORE.md](docs/PLAY_STORE.md) (langkah
  rilis, draf listing, keamanan data, justifikasi izin, lisensi,
  matriks pengujian) dan [docs/PRIVACY.md](docs/PRIVACY.md) (draf
  kebijakan privasi). Aset toko: `assets/play-store/icon-512.png`
  dan `assets/play-store/feature-graphic-1024x500.png`.
- Belum siap diunggah ke Play Store: masih butuh akun pengembang
  pemilik, AAB `bundleRelease` terverifikasi, URL kebijakan privasi
  publik, tangkapan layar perangkat asli, dan keputusan komersial
  terkait lisensi terjemahan Al-Qur'an non-komersial.

## Arsitektur & pilihan stack

| Lapisan | Teknologi | Alasan |
|---|---|---|
| Inti perhitungan | **Rust** (`rust-core/`) | Jadwal sholat & kiblat dihitung offline di Rust, teruji unit test, siap dipakai ulang |
| Jembatan | JNI (`jni` crate) | Kotlin memanggil fungsi Rust secara langsung |
| UI + Android | **Kotlin** + framework Android (tanpa AndroidX/Compose) | Akses penuh GPS, kompas, AlarmManager, foreground service; build ringan di VM kecil |
| Build | Gradle 8.7 + AGP 8.5.2, cargo-ndk | APK/AAB release arm64 + armeabi-v7a |

Alternatif yang dipertimbangkan: Slint (UI Rust penuh, tetapi akses
sensor/GPS/alarm tetap butuh jembatan JNI dan build Android-nya lebih
berisiko di VM ini) dan Tauri v2 (UI web, tetapi kompas/GPS/alarm
latar belakang butuh plugin native juga). Kotlin + inti Rust memberi
peluang build APK berhasil paling besar sekaligus fitur latar
belakang yang benar-benar bekerja, dengan seluruh logika perhitungan
tetap di Rust.

## Perhitungan

- Algoritma posisi matahari (gaya PrayTimes), dihitung offline.
- Parameter awal **Kemenag RI**: Subuh 20°, Isya 18°, Ashar faktor
  bayangan 1 (Syafi'i), Maghrib saat terbenam (0,833°).
- **Ihtiyath** awal +2 menit (dibulatkan ke atas) untuk Subuh,
  Dzuhur, Ashar, Maghrib, Isya; Syuruq -2 menit (dibulatkan ke
  bawah). Sejak v0.5 sudut, faktor Ashar, dan ihtiyath per sholat
  adalah parameter inti Rust yang dipilih pengguna di Pengaturan
  (metode MWL/ISNA/Mesir/Makkah/kustom); hasil Kemenag awal tidak
  berubah dari versi sebelumnya.
- Zona waktu mengikuti perangkat.
- Kiblat: bearing awal lingkaran besar ke Ka'bah
  (21,4225° LU, 39,8262° BT); jarak haversine.

### Validasi (unit test Rust)

Ciledug (-6,23 / 106,72), 26 Des 2026, WIB — hasil Qiblatku vs
tangkapan layar referensi:

| Sholat | Qiblatku | Referensi |
|---|---|---|
| Subuh | 04:16 | 04:16 |
| Dzuhur | 11:56 | 11:57 |
| Ashar | 15:23 | 15:24 |
| Maghrib | 18:10 | 18:12 |
| Isya | 19:27 | 19:27 |

Selisih 0–2 menit wajar karena koordinat demo hanya perkiraan dan
metode/ihtiyath aplikasi referensi tidak diketahui persis. Bearing
kiblat dari Ciledug: **295,2°**, jarak ke Ka'bah ±**7.909 km**.

### Stabilisasi & distribusi gratis (v1.1)
- Layar **Bantuan & tentang** (Pengaturan): versi aplikasi, keadaan
  izin dengan tombol perbaikan, panduan hemat baterai per merek
  (Samsung, Xiaomi/Redmi/POCO, Oppo/Realme/OnePlus, Vivo/iQOO,
  Infinix/Tecno/itel, Android lainnya) dengan bahasa awam, panduan
  memperbarui lewat APK gratis, laporan diagnostik dan templat
  laporan bug yang dapat dibagikan sukarela.
- **Catatan gangguan lokal**: ringkasan crash tersimpan hanya di
  perangkat, tanpa analitik pihak ketiga dan tanpa unggahan
  otomatis; dapat dilihat, dibagikan sukarela, atau dihapus.
  Laporan diagnostik tidak memuat lokasi pribadi atau data ibadah.
- Distribusi gratis tanpa Play Store (ditunda pemilik karena
  biaya): panduan pasang/perbarui APK, verifikasi SHA-256, dan
  evaluasi kanal GitHub Releases/F-Droid ada di
  [docs/DISTRIBUSI.md](docs/DISTRIBUSI.md). Belum ada akun/kanal
  yang dibuat atas nama pemilik.
- Izin internet hanya untuk murottal v1.2; fitur inti tetap
  offline. Rincian di [docs/PRIVACY.md](docs/PRIVACY.md).

## Build

Prasyarat (terpasang di `~/.toolchains` pada VM ini): Rust + target
`aarch64-linux-android` dan `armv7-linux-androideabi` + cargo-ndk,
JDK 17, Android SDK 34 + NDK 26, Gradle 8.7.

```bash
./build-apk.sh
# hasil: dist/Qiblatku-v2.0.0-release.apk
```

Skrip menjalankan unit test Rust, mengompilasi inti Rust untuk
arm64-v8a + armeabi-v7a, unit test Kotlin, lalu `assembleRelease`
(R8 + shrink resources; aturan keep JNI di `app/proguard-rules.pro`).

> Catatan VM ini: daemon Gradle tidak bisa berkomunikasi dengan
> kliennya di VM pengembangan ini ("Could not receive a message from
> the daemon") dan RAM sangat terbatas, jadi APK release di `dist/`
> dibangun dengan jalur manual: `tools/build-manual.sh` (kotlinc +
> aapt2 + d8 `--release` + apksigner, termasuk unit test Kotlin).
> Jalur manual tidak menjalankan R8/obfuskasi; `debuggable=false`
> terverifikasi dari APK final dan tidak ada log debug di kode.
> Di Android Studio / mesin normal, gunakan `./build-apk.sh`
> (Gradle) atau `bundleRelease` untuk Play Store.

### Kunci rilis dan migrasi dari versi debug

Sejak v1.0.0 Qiblatku ditandatangani **kunci rilis khusus
Qiblatku**, bukan kunci debug lagi:

- Keystore: `~/.toolchains/qiblatku-release.keystore` (di luar
  repo, izin berkas 600), alias `qiblatku`, RSA 3072, masa berlaku
  30 tahun, DN `CN=Qiblatku, O=Qiblatku, C=ID`.
- Kredensial: `~/.toolchains/qiblatku-release-credentials.txt`
  (di luar repo, izin berkas 600). Kata sandi tidak pernah ditulis
  di repo atau dokumen ini. Konfigurasi Gradle membaca kunci dari
  properti/lingkungan di luar repo (`QIBLATKU_KEYSTORE`,
  `QIBLATKU_KEY_ALIAS`, `QIBLATKU_STORE_PASSWORD`,
  `QIBLATKU_KEY_PASSWORD`).
- Sidik jari sertifikat SHA-256:
  `79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de`.

**Penting — pindah dari v0.5.1 (debug) ke v1.0.0 (release):**
karena tanda tangannya berbeda, v1.0.0 **tidak bisa** dipasang
menimpa v0.5.1. Urutannya: (1) ekspor cadangan JSON dari v0.5.1,
(2) hapus aplikasi lama, (3) pasang v1.0.0 release, (4) impor
cadangan. Semua pembaruan berikutnya wajib memakai kunci rilis
yang sama; kehilangan keystore/kata sandi berarti aplikasi yang
sama tidak bisa diperbarui lagi, jadi buat cadangan terenkripsi
keystore + kredensial di tempat aman milik pemilik.

Pasang ke HP: salin `dist/Qiblatku-v2.0.0-release.apk` ke HP lalu
buka (izinkan "instal dari sumber tidak dikenal"), atau
`adb install dist/Qiblatku-v2.0.0-release.apk`. v2.0.0 memakai
kunci rilis yang sama dengan versi release sebelumnya sehingga
bisa langsung menimpa v1.4.1 tanpa menghapus data. Kunci
penandatanganan rilis **tidak disertakan** di repo ini; build
release resmi hanya dapat ditandatangani pemilik kunci.

## Izin yang perlu diberikan pengguna

1. **Notifikasi** — agar notifikasi adzan tampil (Android 13+).
2. **Alarm tepat waktu** — Pengaturan → "Izinkan alarm tepat waktu"
   (di Android 12+ izin ini diberikan manual lewat Pengaturan HP;
   tanpa izin ini adzan bisa terlambat beberapa menit).
3. **Bebas hemat baterai** — disarankan, terutama di HP dengan
   penghemat baterai agresif (Xiaomi, Oppo, Vivo, dsb.).
4. **Lokasi** (opsional) — hanya bila memakai GPS.
5. **Internet** — hanya untuk memutar/mengunduh murottal dari
   MP3Quran.net atas tindakan pengguna; fitur inti offline.

Semua bisa diatur dari layar **Pengaturan** di aplikasi, lengkap
dengan status izin saat ini.

## Keterbatasan jujur & langkah berikutnya

- Bila aplikasi **dihentikan paksa** (force stop) atau HP mati,
  Android tidak mengizinkan aplikasi berjalan — adzan tidak
  berbunyi sampai aplikasi dibuka lagi. Ini batasan Android untuk
  semua aplikasi.
- Penghemat baterai agresif sebagian merek HP bisa menunda alarm
  meski sudah memakai alarm eksak; bebaskan Qiblatku dari
  pembatasan baterai.
- Tanggal Hijriah dari kalender Islam Android bisa berbeda 1 hari
  dari penetapan resmi pemerintah/ormas.
- Jadwal memakai koordinat lokasi aktif + zona waktu perangkat;
  bila bepergian jauh, ganti/tambah lokasi tersimpan (GPS/manual)
  agar jadwal & alarm mengikuti.
- APK v1.0.0 release memuat arm64-v8a + armeabi-v7a dan
  ditandatangani kunci rilis Qiblatku. Fitur terverifikasi unit
  test (Kotlin 71, Rust 10), build APK, dan pratinjau 320dp terang
  + gelap, tetapi v1.0.0 belum diuji di perangkat pengguna —
  gunakan tombol uji adzan/pengingat/iqamah dan mode Ramadhan
  manual untuk verifikasi di HP. Pustaka armeabi-v7a belum diuji
  di perangkat 32-bit asli.
- Widget mengikuti lokasi tersimpan; bila lokasi diubah di aplikasi,
  widget dan ilustrasinya ikut diperbarui. Tampilan widget dapat
  sedikit berbeda antar-launcher; nama tempat panjang pada widget
  kecil dipotong elipsis. Bila widget tetap tidak bisa ditambahkan
  setelah pembaruan v0.4, coba tombol Widget Kecil/Widget Jadwal di
  Pengaturan aplikasi, lalu laporkan merek HP dan launcher-nya.
- Terjemahan Al-Qur'an Kementerian Agama RI dipakai untuk
  penggunaan non-komersial sesuai ketentuan Tanzil; Qiblatku saat
  ini gratis tanpa iklan/pembayaran.
- Rilis Play Store **ditunda pemilik** karena biaya akun
  pengembang; distribusi saat ini APK gratis (lihat
  docs/DISTRIBUSI.md). Dokumen persiapan Play Store tetap disimpan
  di docs/PLAY_STORE.md. Kunci rilis sudah ada di luar repo;
  pemilik wajib mencadangkannya secara terenkripsi.
- Murottal bergantung pada server MP3Quran.net untuk streaming dan
  unduhan; surah yang sudah diunduh tetap bisa didengar offline.
  Izin umum MP3Quran tidak merinci hak qari/penerbit rekaman
  (lihat CREDITS.md); jalur Quran Foundation yang lebih rinci
  mewajibkan pendaftaran pengembang dan dicatat di
  PRD-LANJUTAN.md sebagai masa depan.


## Lisensi

Lisensi kode sumber Qiblatku adalah **keputusan pemilik yang
masih terbuka** dan belum dipilih; sampai dipilih, tidak ada
izin penggunaan ulang kode di luar yang diberikan hukum.
Lisensi konten pihak ketiga (teks Al-Qur'an Tanzil, terjemahan
Kemenag RI non-komersial, rekaman adzan, font Amiri Quran, ikon
Lucide, data OpenStreetMap, murottal MP3Quran, matan tajwid
klasik) dirinci di [CREDITS.md](CREDITS.md) dan wajib dipatuhi
terpisah dari lisensi kode.
