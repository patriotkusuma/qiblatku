# Kredit & Lisensi — Qiblatku

## Data penetapan awal bulan Indonesia (v2.4.0)

Pengumuman penetapan adalah fakta publik; sumber dan tanggal
paketnya tetap dicantumkan di aplikasi, PRD, dan di sini.
Paket data penetapan **versi 1, disusun 29 Desember 2026**,
dibundel di aplikasi tanpa server:

- **Pemerintah 1447 H — resmi** hasil sidang isbat Kementerian
  Agama RI: 1 Ramadhan 19 Februari 2026, 1 Syawal 21 Maret
  2026, 1 Dzulhijjah 18 Mei 2026.
- **Muhammadiyah KHGT 1447 H — resmi** Maklumat Pimpinan Pusat
  Muhammadiyah (Kalender Hijriah Global Tunggal): 1 Ramadhan
  18 Februari 2026, 1 Syawal 20 Maret 2026, 1 Dzulhijjah
  18 Mei 2026.
- **Muhammadiyah KHGT 1448 H — resmi** kalender KHGT
  Muhammadiyah (https://khgt.muhammadiyah.or.id): 1 Ramadhan
  8 Februari 2027, 1 Syawal 9 Maret 2027, 1 Dzulhijjah
  7 Mei 2027.
- **Pemerintah 1448 H — perkiraan** menunggu sidang isbat
  Kementerian Agama (SKB hari libur/prediksi BRIN):
  1 Ramadhan 8 Februari 2027, 1 Syawal 10 Maret 2027,
  1 Dzulhijjah 8 Mei 2027. Di aplikasi tanggal ini selalu
  berlabel **Perkiraan**, bukan Resmi, sampai hasil sidang
  isbat diumumkan.

Acuan Perkiraan di aplikasi adalah perhitungan kalender
Hijriah perangkat (Umm al-Qura) dan dapat berbeda 1 hari
dari penetapan resmi. Qiblatku tidak menetapkan sendiri awal
Ramadhan atau hari raya dan tidak menggantikan pengumuman
resmi.

## Rekaman adzan bawaan

Semua rekaman di bawah diverifikasi lisensinya di halaman berkas
Wikimedia Commons (sumber asli) pada 26 Desember 2026. Rekaman
dikonversi ke OGG mono dan disesuaikan level volumenya untuk aplikasi;
perubahan tersebut dicatat di sini sesuai syarat lisensi.

Pengunggah berkas belum tentu muadzin yang bersuara, dan tidak ada
dukungan/endorsement yang tersirat dari para pengunggah/perekam.

### 1. Aaqib Azeez — `adhan_aaqib.ogg` (1:27, ±709 KB)
- Judul asli: "The Adhan - Muslim Call to Prayer - Aaqib Azeez"
- Diunggah oleh: Atcovi
- Lisensi: **CC0 1.0** (domain publik)
- Sumber: https://commons.wikimedia.org/wiki/File:The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3
- Teks lisensi: https://creativecommons.org/publicdomain/zero/1.0/

### 2. Beautiful Adhan — `adhan_beautiful.ogg` (2:34, ±818 KB)
- Judul asli: "Beautiful adhan"
- Diunggah oleh: Adam-synagda
- Lisensi: **CC0 1.0** (domain publik)
- Sumber: https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg
- Teks lisensi: https://creativecommons.org/publicdomain/zero/1.0/

### 3. Azan (Andrewler) — `adhan_azan.ogg` (3:03, ±928 KB)
- Judul asli: "Azan"
- Diunggah oleh: Andrewler
- Lisensi: **CC BY-SA 4.0**
- Sumber: https://commons.wikimedia.org/wiki/File:Azan.ogg
- Teks lisensi: https://creativecommons.org/licenses/by-sa/4.0/
- Catatan: berkas hasil konversi (mono, penyesuaian volume) dibagikan
  dengan lisensi yang sama, CC BY-SA 4.0, sesuai syarat share-alike.

### 4. Masjid Nabawi, Madinah — `adhan_prophet_mosque.ogg` (3:07, ±1,5 MB)
- Judul asli: "Call to prayer from the Prophet's Mosque"
- Direkam/diunggah oleh: ejaz215
- Lisensi: **CC BY 3.0**
- Sumber: https://commons.wikimedia.org/wiki/File:33937_ejaz215_call-to-prayer-from-the-prophet-s-mo.ogg
- Teks lisensi: https://creativecommons.org/licenses/by/3.0/

Rekaman muadzin terkenal (mis. Mishary Alafasy, muadzin Haramain) yang
beredar di agregator **tidak** dibundel karena haknya tidak jelas.
Pengguna dapat memakai berkas audio sendiri lewat menu
Pengaturan → Berkas saya.

## Ikon & logo

Ikon Qiblatku (kubah masjid teal + kompas emas + bulan sabit di latar
krem) dibuat khusus untuk proyek ini; berkas sumber ada di
`assets/branding/`. Antarmuka terinspirasi gaya tangkapan layar
referensi pengguna, tetapi seluruh aset dan kode dibuat orisinal —
tidak menyalin artwork aplikasi lain.

## Ikon antarmuka

Ikon antarmuka memakai [Lucide](https://lucide.dev) (berkas SVG asli
di `assets/icons/lucide/`, termasuk berkas `LICENSE` di folder yang
sama), lisensi **ISC**; sebagian ikon turunan Feather berlisensi
**MIT**. Ikon dikonversi menjadi Android vector drawable
(`app/src/main/res/drawable/ic_*.xml`) oleh
`tools/convert_lucide_icons.py` dan diwarnai lewat tint saat dipakai.
Ikon tambahan v0.2 dari sumber dan lisensi yang sama: `chevron-left`,
`flame`, `users`, `bell-ring`, dan `vibrate`. Ikon tambahan v0.3:
`search`, `star`, `plus`, `trash-2`, `pin`, `share-2`, `minus`, dan
`history` (diunduh dari paket resmi lucide-static).

## Ilustrasi kartu waktu hari

Empat ilustrasi masjid di bukit hijau (pagi, siang, sore, malam;
asli di `assets/time-of-day/`, salinan terkompresi 1080px di
`app/src/main/res/drawable-nodpi/card_*.webp`) dibuat khusus untuk
proyek ini dengan generator gambar Muse. Ilustrasi widget
(`widget_*.webp`) adalah turunan ilustrasi yang sama, diperkecil dan
diberi sudut membulat oleh `tools/make_widget_art.py`.

Ilustrasi Ramadhan v1.0.0 (`assets/time-of-day/ramadan.webp`, salinan
aplikasi `card_ramadan.webp` dan `widget_ramadan.webp`) dibuat baru
dengan generator gambar Muse dari ilustrasi malam Qiblatku yang
sudah ada: masjid berkubah teal, bulan sabit emas, dan lentera
Ramadhan, tanpa teks. Grafis fitur Play Store
(`assets/play-store/feature-graphic-1024x500.png`) adalah turunan
ilustrasi pagi yang sama, dicerminkan simetris dan diberi teks nama
aplikasi oleh skrip proyek.

## Do'a dan dzikir (v0.3)

Teks Arab do'a dan dzikir adalah bacaan klasik yang masyhur dari
Al-Qur'an dan hadits; setiap do'a/dzikir mencantumkan rujukan
(surah/ayat atau perawi dan nomor hadits) di dalam aplikasi agar
dapat ditelusuri. Transliterasi dan terjemahan Bahasa Indonesia
ditulis khusus untuk proyek ini dan tidak menyalin kompilasi atau
terjemahan berhak cipta dari aplikasi/situs lain. Bila menemukan
kekeliruan teks atau rujukan, laporkan agar diperbaiki; aplikasi ini
bukan pengganti bimbingan ulama.

## Al-Qur'an dan Belajar (v0.4)

- **Teks Arab**: Tanzil Quran Text (Uthmani, Version 1.1),
  Copyright (C) 2007-2026 Tanzil Project, lisensi
  **Creative Commons Attribution 3.0**. Sejak v1.0.1 memakai
  varian dengan tanda waqaf (pause marks), tanda sajdah, dan
  tanda rubu' dari halaman unduhan Tanzil (opsi marks/sajdah/rub);
  berkas sebelumnya diunduh tanpa tanda waqaf sehingga pengguna
  merasa tanda bacanya kurang. Syarat Tanzil: salinan verbatim
  saja (teks tidak boleh diubah), sumber Tanzil Project
  dinyatakan jelas dengan tautan ke https://tanzil.net, dan blok
  pemberitahuan hak cipta disertakan. Berkas
  `app/src/main/assets/quran_uthmani.txt` adalah salinan apa adanya
  dari unduhan Tanzil (termasuk blok pemberitahuannya di akhir
  berkas). Satu-satunya penyesuaian tampilan: basmalah yang di
  berkas Tanzil menempel di awal ayat 1 ditampilkan sebagai
  kepala surah tanpa nomor (seperti mushaf cetak; Al-Fatihah
  basmalahnya tetap ayat 1, At-Taubah tanpa basmalah), tanpa
  mengubah berkas atau nomor ayat.
  Syarat lengkap: https://tanzil.net/docs/text_license
- **Huruf Arab**: Amiri Quran 1.002 oleh Khaled Hosny / Alif Type
  (https://github.com/aliftype/amiri), lisensi **SIL Open Font
  License 1.1**. Berkas `app/src/main/assets/fonts/amiri_quran.ttf`
  dipakai apa adanya untuk teks Al-Qur'an, do'a, dan dzikir agar
  harakat dan tanda waqaf tampil benar di semua perangkat; teks
  lisensi disertakan di `app/src/main/assets/fonts/OFL.txt`.
- **Terjemahan Bahasa Indonesia**: Kementerian Agama RI
  (Indonesian Ministry of Religious Affairs), diperoleh dari
  Tanzil (`id.indonesian`, pembaruan terakhir 4 Juni 2010).
  Ketentuan Tanzil untuk terjemahan: **hanya untuk penggunaan
  non-komersial**; penggunaan komersial memerlukan izin penerjemah
  atau penerbit. Qiblatku saat ini gratis tanpa iklan dan tanpa
  pembayaran. Bila kelak Qiblatku dikomersialkan, terjemahan ini
  harus diganti atau izinnya diminta terlebih dahulu.
  Sumber: https://tanzil.net/trans/
- **Metadata surah** (nama, jumlah ayat, Makkiyah/Madaniyah):
  Tanzil Quran Metadata (`quran-data.xml` v1.0), lisensi
  **CC BY**. Nama Latin surah disesuaikan ke ejaan Indonesia dan
  arti nama surah ditulis untuk proyek ini.
- **Halaman mushaf dan juz** (v2.6.0): awal 604 halaman mushaf
  Madinah dan awal 30 juz dari metadata Tanzil yang sama
  (`quran-data.xml` v1.0, lisensi **CC BY**, (C) 2008-2009
  Tanzil.info). Hanya nomor surah/ayat awal tiap halaman dan
  juz yang disalin ke `QuranDeepLogic.kt`; teks ayatnya tetap
  berkas Tanzil Uthmani di atas, verbatim.
- **Tafsir Jalalayn Bahasa Indonesia** (v2.6.0, paket unduhan
  per surah, tidak dibundel di APK): karya Jalaluddin
  al-Mahalli dan Jalaluddin as-Suyuti, teks Bahasa Indonesia
  dari Tanzil (`id.jalalayn`, https://tanzil.net/trans/).
  Ketentuan Tanzil untuk teks di halaman itu: **hanya untuk
  penggunaan non-komersial**; penggunaan lain memerlukan izin
  penerjemah atau penerbit. Qiblatku gratis tanpa iklan,
  pembayaran, dan donasi; bila kelak dikomersialkan, tafsir
  ini wajib diganti atau izinnya diminta terlebih dahulu,
  sama seperti terjemahan Kemenag di atas. Berkas JSON per
  surah diambil atas ketukan pengguna dari repositori
  spa5k/tafsir_api (https://github.com/spa5k/tafsir_api) tag
  persis **v1.4.1**, edisi `in-tafsir-jalalayn`; bagian
  *Text licenses* README repositori itu menyatakan ketentuan
  non-komersial yang sama dan bahwa lisensi MIT repositori
  tidak menggantikan ketentuan teksnya. Ukuran dan SHA-256
  tiap berkas surah diukur dari tag tersebut pada 29 Desember
  2026, tampil sebelum unduh, dan hasil unduhan diverifikasi
  sebelum disimpan lokal; unduhan dapat dihapus dari layar
  Tafsir. jsDelivr tidak dipakai karena batas ukuran paket
  repositori itu menolak sebagian berkas (403) saat diperiksa;
  alamat utama raw GitHub dan cadangan GitHack, keduanya dari
  tag yang sama. Tafsir Kemenag dan Quraish Shihab tidak
  dipakai karena tidak ada lisensi jelas untuk unduhan di
  aplikasi ini. Edisi Bahasa Indonesia lain di repositori itu
  (Al-Mukhtasar, As-Saadi) juga tidak dipakai karena
  ketentuannya tidak dinyatakan di bagian Text licenses.
- **Asmaul Husna dan hadits harian**: teks Arab klasik yang masyhur
  dengan rujukan per hadits di dalam aplikasi; arti Asmaul Husna
  dan terjemahan hadits ditulis khusus untuk Qiblatku, tidak
  menyalin kompilasi berhak cipta. Ayat harian diambil dari teks
  dan terjemahan Al-Qur'an di atas.

## Murottal Al-Qur'an (v1.2)

Gerbang lisensi diperiksa pada **27 Desember 2026** dari halaman
resmi masing-masing sumber sebelum implementasi.

### Sumber yang dipakai: MP3Quran.net

- **Bacaan**: Mishary Rashid Alafasy dan Mahmoud Khalil Al-Husary,
  murattal riwayat Hafs 'an 'Asim, satu berkas MP3 per surah.
- **Qari tambahan (v2.1.4)**: Sa'ad Al-Ghamidi
  (`saad-ghamdi/r1`, server7), Abdulrahman As-Sudais
  (`abdulrahman-sudais/r1`, server11), Muhammad Siddiq
  Al-Minshawi (`muhammad-minshawi/r1`, server10), dan Maher
  Al-Muaiqly (`maher-muaiqly/r1`, server12), semuanya
  murattal Hafs 'an 'Asim lengkap 114 surah dengan data
  waktu ayat dan kata, diperiksa 28 Desember 2026 dari
  katalog API MP3Quran v4. Ketentuan sumbernya sama dengan
  di bawah. Label irama **jiharkah** hanya untuk Sa'ad
  Al-Ghamidi: modul Maqomat Learning (Soulful Quran,
  Module 3 Jiharkah Recitation Style) menyebut Syeikh
  Sa'ad Al-Ghamidi di antara imam yang sering membawakan
  irama jiharkah versi tempo cepat, dan Syeikh Abdul Karim
  Al-Makky versi santai — yang terakhir tidak ada di
  katalog MP3Quran, jadi tidak dipakai. Qari lain tidak
  dilabeli irama agar tidak menebak. Muamar dari Indonesia
  ada di katalog MP3Quran tetapi hanya 8 surah
  (36, 93, 94, 97, 101, 109, 110, 111), jadi tidak
  dimasukkan sebagai pilihan umum.
- **Qari tambahan (v2.2.1, total 20)**: Abu Bakr
  Asy-Syatiri (`abubakr-shatri/r1`), Ahmad bin Ali Al-Ajmi
  (`ahmad-ajmi/r1`), Saud Asy-Syuraim (`saud-shuraim/r1`),
  Shalah Al-Budair (`salah-budair/r1`), Abdullah Al-Juhani
  (`abdullah-juhani/r1`), Nashir Al-Qathami
  (`nasser-qatami/r1`), Faris Abbad (`fares-abbad/r1`),
  Hani Ar-Rifa'i (`hani-rifai/r1`), Abdullah Bashfar
  (`abdullah-basfar/r1`), Khalid Al-Jalil
  (`khalid-jalil/r1`), Idris Abkar (`idrees-abkar/r1`),
  Shalah Bukhatir (`salah-bukhatir/r1`), Muhammad
  Al-Luhaidan (`muhammad-luhaidan/r1`), dan Muhammad
  Ath-Thablawi (`muhammad-tablawi/r1`). Semuanya murattal
  Hafs lengkap 114 surah; diperiksa 28 Desember 2026 dari
  katalog API MP3Quran v4 dan dicek satu per satu:
  ayah-timings dan word-timings Al-Ikhlash menjawab dan
  berkas audionya menjawab. Ketentuan sumber sama dengan
  di bawah. Tidak ada label irama baru yang ditebak.
- **Data waktu ayat**: API MP3Quran v4
  (`https://api.mp3quran.net/v4/recitations/{kode}/surahs/{n}/ayah-timings`,
  dokumentasi https://docs.mp3quran.net/); ayat `0` pada data itu
  adalah basmalah pembuka dan `-1` isti'adzah, sehingga basmalah
  tidak pernah dihitung ayat bernomor.
- **Data waktu kata** (v2.1.3, sorotan kata per kata saat
  murottal): endpoint `word-timings` API MP3Quran v4 yang sama
  (`.../surahs/{n}/word-timings`), untuk berkas audio surah yang
  sama persis dengan yang diputar, untuk semua qari di
  atas (termasuk empat qari tambahan v2.1.4). Entri
  `[ayah, word_position, start_ms, end_ms, occurrence]`; kata
  yang diulang qari muncul lagi dengan occurrence berikutnya.
  Dokumentasi resmi (diperiksa 28 Desember 2026) menyatakan
  waktu kata dibuat otomatis dan dapat meleset sedikit
  (sekitar 50 ms antar pemutar), dan mewajibkan keterangan itu
  tampil di dekat sorotannya; aplikasi menampilkannya bahasa
  awam di panel murottal. Sebagian entri ditandai `estimated`
  oleh sumber. Bila data waktu kata tidak tersedia (misalnya
  tanpa internet dan belum tersimpan), sorotan diperkirakan
  dari lama ayat dibagi bobot panjang kata dan UI
  menyatakannya sebagai perkiraan, bukan kata pasti. Data
  waktu kata ikut tersimpan saat surah diunduh offline dan
  terhapus bersama unduhannya. Ketentuan sumbernya sama
  dengan audio dan data waktu ayat di bawah.
- **Ketentuan sumber**: halaman kebijakan MP3Quran
  (https://www.mp3quran.net/ar/privacy) menyatakan semua hak
  tersedia bagi semua orang dan setiap pengunjung atau pengembang
  boleh menyalin materi apa pun atau memakai tautan apa pun dari
  situsnya. Atas dasar itu aplikasi gratis non-komersial ini
  memutar dan mengunduhkan berkas **langsung dari server
  MP3Quran** (`server6` sampai `server13.mp3quran.net`)
  atas tindakan pengguna. Audio **tidak dibundel** ke APK dan
  **tidak dihosting ulang**; unduhan offline tersimpan di
  penyimpanan privat aplikasi dan dapat dihapus pengguna.
- **Atribusi**: nama qari dan MP3Quran.net dinyatakan di layar
  Al-Qur'an, layar Bantuan & tentang, dialog Kredit & lisensi, dan
  dokumen ini, walaupun ketentuan sumber tidak mewajibkannya.
- **Catatan jujur**: izin umum MP3Quran tidak merinci hak
  qari/penerbit rekaman. Bila pemegang hak keberatan, sumber audio
  harus diganti atau dicabut. Qiblatku gratis tanpa iklan dan
  tanpa pembayaran.

### Sumber yang diteliti tetapi tidak dipakai

- **Quran Foundation** (Quran.com, QuranicAudio, EveryAyah):
  Developer Terms resminya (https://api-docs.quran.com/legal/developer-terms/)
  secara tertulis mengizinkan streaming dan unduh offline dari
  aplikasi pihak ketiga dengan syarat kredit Quran Foundation +
  qari, penyimpanan privat, tanpa hosting ulang, dan hanya qari
  terdaftar di API yang boleh disimpan lebih dari 1 minggu.
  Jalur paling dapat dipertahankan mewajibkan pendaftaran
  Developer Console, Content Sync, dan kebijakan privasi + syarat
  penggunaan publik. Itu dicatat sebagai jalur masa depan di
  PRD-LANJUTAN.md; belum dipakai karena pemilik belum mendaftar
  dan distribusi saat ini berprinsip biaya nol tanpa akun.
  Menghardcode URL audio mereka tanpa API berada di wilayah
  abu-abu terhadap syarat Content Sync, jadi tidak dilakukan.
- **Islamic Network / AlQuran Cloud CDN**: ketentuannya
  (https://alquran.cloud/terms-and-conditions) mengizinkan
  streaming/unduh untuk penggunaan personal dan edukasi, tetapi
  tidak memberi izin tegas untuk aplikasi. Tidak dipakai.
- **EveryAyah/QuranicAudio berdiri sendiri, archive.org tanpa
  lisensi eksplisit, dan berkas qari terkenal berlabel CC0 di
  Wikimedia Commons** (pelepasan hak bukan dari pemegang hak):
  tidak dijadikan dasar hukum.
- **Set murottal Atcovi/Aaqib Azeez di Wikimedia Commons** berlisensi
  CC0 1.0 dan sah dipakai, tetapi per surah tanpa data waktu ayat
  dan berkasnya sangat besar, jadi tidak praktis sebagai sumber
  utama.

## Data masjid dan musholla terdekat (v1.3)

- **Sumber**: OpenStreetMap melalui Overpass API publik
  (`https://overpass-api.de/api/interpreter`), dicari hanya saat
  pengguna menekan tombol cari di fitur Masjid Terdekat.
- **Lisensi data**: Open Database License (ODbL) 1.0. Atribusi
  yang diminta OpenStreetMap Foundation adalah
  "© OpenStreetMap contributors" dengan keterangan data tersedia
  di bawah ODbL (https://www.openstreetmap.org/copyright).
  Qiblatku menampilkan atribusi OpenStreetMap di layar Masjid
  Terdekat, rincian tempat, dan pada peta panduan
  ("© OpenStreetMap contributors").
- **Kebijakan pemakaian Overpass**: instans utama menyatakan
  pemakaian di bawah 10.000 kueri/hari dan unduhan di bawah
  1 GB/hari tidak mengganggu pengguna lain
  (https://wiki.openstreetmap.org/wiki/Overpass_API). Qiblatku
  mengirim satu kueri kecil per pencarian manual, radius maksimal
  20 km, hasil dibatasi 60, User-Agent aplikasi dikirim, hasil
  di-cache lokal, dan tidak ada permintaan latar belakang.
- **Peta ubin tidak dipakai**: ubin tile.openstreetmap.org tunduk
  pada kebijakan pemakaian ubin tersendiri dari server donasi;
  Qiblatku menggambar peta ilustrasinya sendiri di canvas dari
  geometri jalan/sungai/taman OpenStreetMap yang diambil sekali
  lewat Overpass saat pengguna memulai panduan, jadi tidak
  membebani server ubin.
- **Rute mengikuti jalan (v2.3.0)**: OSRM FOSSGIS
  (https://routing.openstreetmap.de, profil routed-foot untuk
  jalan kaki dan routed-car untuk motor/mobil). Syarat layanannya:
  pemakaian wajar non-komersial, sekitar maks 1 permintaan/detik,
  User-Agent pengenal aplikasi, atribusi OpenStreetMap, dan
  tautan perbaiki peta bagi yang menemukan data keliru.
  Qiblatku gratis non-komersial tanpa donasi; rute hanya diminta
  saat pengguna menekan Mulai panduan, mengganti cara jalan, atau
  menghitung ulang, dengan jeda antarpermintaan dijaga di kode,
  dan rute/jalan terakhir di-cache lokal agar panduan tetap
  berjalan saat sinyal hilang. Titik awal dan tujuan dikirim ke
  layanan rute hanya pada saat permintaan itu; posisi selama
  perjalanan hanya dibaca di HP dan berhenti saat layar panduan
  ditutup.
- Data OpenStreetMap dibuat komunitas dan dapat belum lengkap
  atau berubah; aplikasi menyatakannya dengan bahasa awam.
- **Tempat makan bertanda halal (v2.7.0)**: sumber dan lisensi
  sama (OpenStreetMap/Overpass, ODbL, atribusi di layar Makanan
  Terdekat dan rincian tempat). Hanya tempat bertanda jelas
  `diet:halal=yes` atau `diet:halal=only` yang ditampilkan, dan
  UI menyatakan tanda data peta itu bukan sertifikat halal.
  Tautan koreksi membuka halaman tempat itu di
  openstreetmap.org.

## Cek halal resmi BPJPH dan SIMAS (v2.7.0)

- **BPJPH**: API resmi terbuka tidak ditemukan riset PRD-V2.1
  dan pencarian ulang 30 Desember 2026, jadi Qiblatku tidak
  mengintegrasikan API dan tidak scraping database halal.
  Layar Cek Halal hanya menaut keluar ke halaman pencarian
  sertifikat resmi BPJPH
  https://bpjph.halal.go.id/cari/sertifikat (kolom Nama Produk,
  Pelaku Usaha, Nomor Sertifikat; terbuka untuk umum tanpa
  akun), yang dibuka di peramban pengguna. Hasil resmi ada di
  situs itu; aplikasi tidak menyatakan produk halal atau tidak
  halal. Catatan hasil cek adalah catatan manual pengguna,
  tersimpan lokal.
- **Edukasi wajib halal bertahap** di layar Cek Halal diringkas
  dari keterangan resmi BPJPH (bpjph.halal.go.id, dicek
  30 Desember 2026): makanan/minuman usaha menengah dan besar
  wajib bersertifikat sejak 18 Oktober 2024; usaha mikro dan
  kecil sampai 17 Oktober 2028.
- **SIMAS Kementerian Agama**: direktori resmi masjid dan
  musholla https://simas.kemenag.go.id/?hl=id-ID hanya ditaut
  keluar dari layar Masjid Terdekat; API publik berlisensi
  tidak ditemukan, tidak ada scraping.


## Belajar Tajwid (v2.0, diperluas v2.0.3)

- **Sumber isi** (ditulis ulang bahasa awam Bahasa Indonesia dan
  Inggris ringkas oleh proyek; teks aslinya tidak disalin):
  matan dan syarah klasik yang penulisnya telah wafat
  berabad-abad lalu sehingga teks aslinya domain publik —
  *ar-Ri'ayah li-Tajwid al-Qira'ah* karya Makki ibn Abi Thalib
  (w. 437 H), *at-Tahdid fi al-Itqan wa at-Tajwid* dan
  *at-Taysir* karya Abu 'Amr ad-Dani (w. 444 H), *'Ilal
  al-Wuquf* karya Muhammad ibn Tayfur as-Sajawandi (w. 560 H),
  *Hirz al-Amani* (asy-Syathibiyyah) karya al-Qasim ibn Firruh
  asy-Syathibi (w. 590 H), *Muqaddimah al-Jazariyyah*,
  *at-Tamhid fi 'Ilm at-Tajwid*, *an-Nasyr fi al-Qira'at
  al-'Asyr*, *Thayyibat an-Nasyr*, *ad-Durrah al-Mudhiyyah*, dan
  *Munjid al-Muqri'in* karya Ibn al-Jazari (w. 833 H),
  *ad-Daqa'iq al-Muhkamah* karya Zakariya al-Anshari (w. 926 H),
  *al-Minah al-Fikriyyah* karya Mulla 'Ali al-Qari (w. 1014 H),
  serta *Tuhfatul Athfal* (selesai ditulis 1198 H) dan
  syarahnya *Fath al-Aqfal* karya Sulaiman al-Jamzuri (wafat
  setelah 1208 H; tahun pastinya tidak tercatat). Edisi cetak,
  tahqiq, dan terjemahan modern karya-karya itu dapat berhak
  cipta dan tidak disalin. Setiap pelajaran menyebut sumbernya
  sendiri di layar pelajaran.
- **Rujukan silang resmi Indonesia** (disebut sebagai acuan
  tanda dan istilah, teksnya tidak disalin): Mushaf Standar
  Indonesia yang ditetapkan Keputusan Menteri Agama No. 25
  Tahun 1984 dan ditashih Lajnah Pentashihan Mushaf Al-Qur'an
  (LPMQ) Kementerian Agama RI, serta *Pedoman Tajwid
  Transliterasi Al-Qur'an* (LPMQ, 2007) untuk transliterasi.
- Kaidah yang diajarkan adalah riwayat Hafs 'an 'Ashim.
  Contoh ayat memakai teks Al-Qur'an Tanzil yang sudah
  terkredit di atas; audio contoh memakai murottal per ayat
  yang sudah ada dan diputar di layar pelajaran.
- Atribusi ringkas tampil di layar Belajar Tajwid, di setiap
  pelajaran, dan Sumber & terima kasih.

## Cara perhitungan zakat

- **BAZNAS** — nisab zakat penghasilan/pendapatan dan jasa setara
  85 gram emas, kadar 2,5%; tahun 2026 ditetapkan
  Rp91.681.728 per tahun atau Rp7.640.144 per bulan melalui
  SK Ketua BAZNAS Nomor 15 Tahun 2026, mengacu Peraturan Menteri
  Agama Nomor 31 Tahun 2019 dan Fatwa MUI Nomor 3 Tahun 2003.
  Zakat fitrah BAZNAS RI 1447 H/2026 M sebesar Rp50.000 per jiwa
  atau setara 2,5 kg/3,5 liter beras premium. Sumber:
  https://baznas.go.id/artikel-show/Berapa-Zakat-Penghasilan-Akuntan-Ini-Nisab-dan-Cara-Hitungnya/2730
  dan https://lampung.baznas.go.id/artikel/show/sebentar-lagi-idul-fitri-hayo-hitung-zakat-anda-mudah-dan-sesuai-syariat/39531
- **Kementerian Agama** — penetapan daerah zakat fitrah 2,5 kg
  beras per jiwa dengan harga beras setempat, dan nisab zakat
  maal 85 gram emas. Contoh:
  https://babel.kemenag.go.id/id/berita/511783/Kemenag-Bangka-Selatan-Tetapkan-Zakat-Fitrah-1446-H2025-M
- Di aplikasi, nisab rupiah mengikuti harga emas acuan yang diisi
  pengguna dan fitrah uang mengikuti harga beras setempat, jadi
  dapat berbeda dari angka tetap BAZNAS. Kalkulator ini bantu
  hitung, bukan fatwa.
