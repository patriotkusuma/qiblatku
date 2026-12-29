# PRD Lanjutan — Pengembangan Qiblatku Setelah v1.0.1

> **Penunjuk:** pengembangan setelah v2.0.0 ada di
> [PRD-V2.1.md](PRD-V2.1.md), disusun dari riset mendalam
> kebutuhan aplikasi Muslim Indonesia pada 27 Desember 2026
> (v2.1 keandalan adzan, v2.2 kalender penetapan Indonesia,
> v2.3 hafalan SRS, v2.4 Qur'an mendalam, v2.5 halal, v3.0 bila
> ramai). Dokumen ini tetap menjadi catatan v1.1–v2.0 dan aturan
> permanen pemilik.

> **Dokumen ini adalah pengingat untuk agent/pengembang yang melanjutkan
> Qiblatku setelah v1.0.1.** Ini kelanjutan [PRD.md](PRD.md) (peta jalan
> v0.2–v1.0, sebagian besar sudah dikerjakan). Baca PRD.md untuk aturan
> dasar dan catatan implementasi per versi, lalu dokumen ini untuk arah
> berikutnya. Perbarui status dan kotak centang di dokumen ini setiap
> kali sebuah tahap selesai, berubah, atau dibatalkan. Jangan mengklaim
> tahap selesai sebelum terverifikasi di APK yang benar-benar
> dibangun dan, untuk hal yang bergantung pada perangkat, diuji di
> perangkat nyata.

| Hal | Isi |
|---|---|
| Produk | Qiblatku — Jadwal Sholat & Arah Kiblat |
| Paket Android | `id.qiblatku.app` |
| Platform | Android (minSdk 26, targetSdk 34 saat dokumen ini ditulis; periksa target API yang diwajibkan Play saat submit) |
| Stack | Inti perhitungan Rust (`rust-core/`) + UI/lapisan Android Kotlin native, jembatan JNI, SQLite langsung tanpa AndroidX |
| Versi saat PRD lanjutan ditulis | v1.0.1 release (versionCode 9), `debuggable=false`, arm64-v8a + armeabi-v7a, kunci rilis khusus Qiblatku |
| Tanggal PRD lanjutan | 27 Desember 2026 |
| Status | Rekomendasi urutan pengembangan; pemilik menunda rilis Play Store karena biaya akun (Bagian 4.1) dan belum memilih satu arah fitur secara eksplisit (Bagian 5) |
| Dokumen terkait | [PRD.md](PRD.md) (aturan dasar + v0.2–v1.0), [README.md](README.md) (fitur saat ini), [CREDITS.md](CREDITS.md) (lisensi), [docs/PLAY_STORE.md](docs/PLAY_STORE.md), [docs/PRIVACY.md](docs/PRIVACY.md) |

---

## 1. Kondisi v1.0.1 dan aturan yang tidak boleh mundur

### 1.1 Yang sudah ada di v1.0.1

- **Beranda**: salam, tanggal Masehi + Hijriah, kartu ilustrasi
  pagi/siang/sore/malam (dan Ramadhan) yang berganti mengikuti jadwal,
  hitung mundur sholat berikutnya, lima waktu dalam lima kolom sama
  lebar, tiga kartu info metode/offline/GPS.
- **Jadwal**: hari ini termasuk Syuruq, besok, dan bulanan yang dapat
  dibagikan sebagai gambar PNG atau teks.
- **Kiblat**: kompas sensor, bearing, jarak ke Ka'bah, simulasi manual
  bila sensor tidak ada/kurang akurat.
- **Lokasi**: GPS dengan nama tempat hasil reverse-geocode, koordinat
  manual, lokasi demo Ciledug (hanya demo, bukan rumah pengguna),
  banyak lokasi tersimpan, tawaran simpan lokasi baru saat bepergian
  jauh, tanpa pelacakan latar belakang.
- **Adzan otomatis** lima waktu meski aplikasi ditutup (alarm eksak +
  foreground service `mediaPlayback`), dijadwalkan ulang setelah boot,
  jam/zona waktu berubah, dan pengaturan berubah. Saklar utama dan per
  sholat, 4 pilihan muadzin berlisensi bebas terverifikasi (lihat
  CREDITS.md) plus berkas audio sendiri, tombol uji, panduan izin.
- **Pengingat sebelum adzan** per sholat (mati/5/10/15/30 menit) dan
  **iqamah** per sholat (mati/5/10/15/20/25/30 menit) dengan hitung
  mundur di Beranda dan notifikasi.
- **Tracker sholat**: status Sudah/Jamaah/Qadha/Kosong, hari ini dan
  30 hari lampau, kalender bulanan, rentetan hari lengkap, persentase
  7 hari dan bulan ini, catatan qadha, pengingat lembut opsional,
  bahasa menyemangati dan tidak menghakimi.
- **Dua widget layar utama** (Kecil dan Jadwal) berilustrasi penuh
  pagi/siang/sore/malam dan Ramadhan, tombol Kiblat, tombol pin dari
  Pengaturan, pembaruan tiap menit hanya bila widget terpasang.
- **Do'a harian** 35 do'a 6 kategori dengan pencarian, favorit,
  terakhir dibaca, teks Arab berharakat, transliterasi, terjemahan,
  rujukan; **dzikir/tasbih** 8 preset, target 33/100/kustom, rangkaian
  setelah sholat, riwayat harian; **catatan ibadah** lokal.
- **Belajar**: Al-Qur'an offline 114 surah/6.236 ayat (Tanzil Uthmani
  bertanda waqaf CC BY 3.0 verbatim, terjemahan Kemenag RI via Tanzil
  non-komersial, font Amiri Quran OFL 1.1), Asmaul Husna 99 nama, ayat
  dan hadits harian bersumber, kalender ganda Masehi/Hijriah, pengingat
  puasa sunnah.
- **Personalisasi**: metode Kemenag (bawaan)/MWL/ISNA/Mesir/Makkah/
  kustom, mazhab Ashar Syafi'i/Hanafi, ihtiyath per sholat, tema
  Terang/Gelap/Ikuti sistem, ukuran huruf 90–130%, cadangan/pulihkan
  JSON berversi tanpa unggahan.
- **Mode Ramadhan** (otomatis/manual, imsak, pengingat sahur/berbuka,
  tracker puasa dan tarawih, qadha puasa) dan **kalkulator zakat**
  (penghasilan, tabungan/emas, fitrah; rumus terbuka; bukan fatwa).
- **Dokumen/aset Play Store** sudah disiapkan (docs/PLAY_STORE.md,
  docs/PRIVACY.md, ikon 512, grafis fitur), tetapi aplikasi **belum**
  diunggah ke Play Store dan belum siap unggah sebelum sisa kebutuhan
  pemilik di Bagian 5 terpenuhi.

### 1.2 Pelajaran dari koreksi pengguna — aturan permanen

Aturan berikut lahir dari masukan langsung pengguna pada perangkat
kecilnya. Semuanya **tidak boleh mundur** pada tahap mana pun di
dokumen ini. Agent yang melanggar salah satunya harus memperbaikinya
sebelum menyatakan tahap selesai.

1. **Layout simetris dan terbaca di layar kecil 320–412dp.** Grid
   margin konsisten, kolom/tombol setara sama lebar dan tinggi, label
   menu/navigasi tepat di tengah, target sentuh minimal sekitar 44dp,
   konten tidak tertutup navigasi bawah, tidak ada teks terpotong,
   bertumpuk, atau saling menempel. Layar baru/berubah wajib pratinjau
   320dp yang diinspeksi visual sebelum dinyatakan selesai.
2. **Tanpa emotikon/emoji** dan tanpa glif pengganti ikon di UI,
   dialog, toast, dan notifikasi. Ikon hanya SVG/vector drawable satu
   gaya (saat ini Lucide, ISC/MIT).
3. **Lokasi GPS wajib menampilkan nama tempat** (kecamatan,
   kota/kabupaten, provinsi bila tersedia), bukan hanya "Lokasi GPS";
   koordinat dan akurasi hanya keterangan sekunder.
4. **Ilustrasi kartu Beranda berbeda pagi, siang, sore, malam**
   (ditambah Ramadhan), berganti mengikuti jadwal sholat lokasi aktif.
5. **Widget juga wajib berilustrasi gambar**, berganti pagi/siang/
   sore/malam mengikuti jadwal. Layout widget hanya boleh memakai
   kelas yang didukung RemoteViews (pelajaran v0.4.0: elemen `<View>`
   polos membuat widget tidak bisa ditambahkan); ukuran minimum
   mengikuti sel launcher standar; `previewImage` gambar pratinjau
   widget sungguhan; jalur update widget tidak boleh melempar
   exception.
6. **Tema gelap harus terbaca di semua layar.** Permukaan pastel
   terang tidak boleh dipasangkan dengan teks/ikon terang (laporan
   v0.5.0). Setiap latar pastel wajib lewat pemetaan tema; audit
   kontras mencakup dialog, chip, hint, dan teks sekunder/status.
   Gambar yang dibagikan selalu berlatar terang, jadi teksnya tetap
   varian terang.
7. **Basmalah bukan ayat.** Di semua surah kecuali At-Taubah, basmalah
   tampil sebagai kepala surah tanpa nomor dan tanpa terjemahan
   bernomor; ayat 1 tampil bersih (Al-Baqarah ayat 1 = Alif Lam Mim).
   Al-Fatihah basmalah adalah ayat 1. At-Taubah tanpa basmalah dengan
   keterangan. An-Naml ayat 30 basmalah di tengah ayat tetap utuh.
   Penomoran total 6.236 ayat tidak boleh bergeser; penanda dan
   terakhir dibaca pengguna tidak boleh rusak oleh perubahan tampilan.
8. **Tanda baca Al-Qur'an harus lengkap.** Teks Arab tampil dengan
   harakat penuh dan tanda waqaf/sajdah/rubu' seperti mushaf, memakai
   font Amiri Quran yang dibundel dan jarak baris yang nyaman
   (bawaan 1,45 sejak v2.1.2; 1,9 terasa terlalu tinggi) agar
   harakat atas/bawah tidak terpotong. Jangan menurunkan ke varian
   teks tanpa waqaf atau font sistem yang merender harakat tidak
   konsisten. Teks Al-Qur'an tidak boleh diubah manual; hanya salinan
   verbatim dari sumber berlisensi.
9. **Kalender Masehi untuk orang awam.** Kalender hanya-Hijriah
   membingungkan. Layar kalender wajib ganda Masehi/Hijriah dengan
   Masehi sebagai tampilan awal, setiap sel menampilkan kedua tanggal,
   kepala menyebut kedua kalender, hari ini ditandai jelas, hari
   penting Islam berketerangan bahasa awam. Prinsip yang sama berlaku
   umum: istilah yang asing bagi orang awam harus dijelaskan dengan
   bahasa sederhana di tempat ia muncul.
10. **Pengiriman ke pengguna lewat tautan unduhan.** Lampiran APK
    lewat WhatsApp pernah gagal; kirim APK sebagai tautan unduhan
    Muse Storage dengan masa berlaku dan catatan siapa pun yang punya
    tautan dapat mengunduhnya.
11. **UI bersih dari catatan dev** (permintaan pengguna 2026-12-27:
    "informasi dev jangan sampe muncul ke ui, aku mau uinya bersih
    dari catatan dev"). UI hanya berisi bahasa awam yang berguna bagi
    pengguna. Istilah dan catatan pengembangan (nama layanan teknis,
    lisensi gaya laporan, cache, endpoint, diagnostik mentah, SHA,
    versionCode, debug/release, PRD, agent, keterbatasan teknis gaya
    laporan agent) hanya boleh ada di dokumen repo, tidak pernah di
    UI/dialog/toast/notifikasi/widget. Yang tetap wajib: atribusi
    sumber yang diwajibkan lisensi secara ringkas di layar
    Kredit/Sumber, keterangan privasi sederhana, versi aplikasi di
    Tentang, dan pesan kesalahan bahasa awam.
12. **Teks belajar tidak menumpuk** (permintaan pengguna
    2026-12-28: "text nya terlalu numpuk"). Pelajaran tajwid dan
    materi belajar panjang lain dibuka per bagian pendek: inti
    satu kalimat besar, materi poin kalimat pendek di kartu,
    contoh satu per halaman, ingat ini/kesalahan umum, latihan,
    kuis; ada penanda kemajuan bagian dan tombol Kembali/Lanjut.
    Tipografi lega di 320dp, huruf Arab besar berharakat, istilah
    asing diberi arti awam, daftar pelajaran kartu ringkas.
    Materi, kemajuan, dan kuis tidak boleh berkurang karena
    perubahan tampilan.
13. **Kalimat ayat utuh, highlight hanya membantu** (revisi
    penting pemilik 2026-12-28). Walaupun warna tajwid menyala,
    kalimat Al-Qur'an harus tampil utuh menyambung dan tidak
    boleh dipecah, termasuk mode Belajar, Pemula, dan Anak.
    Warna diterapkan pada kata utuh yang memuat hukumnya (batas
    warna selalu di spasi), bukan huruf demi huruf, tanpa kotak
    latar per kata/huruf dan tanpa tebal sebagian kata yang
    memisah bentuk huruf Arab. Kartu ayat menyesuaikan tinggi
    ayat; ayat panjang terbaca penuh, tidak kepotong kotak;
    jarak baris Arab minimum 1,9.
14. **Tombol kembali mengikuti riwayat** (2026-12-28). Tombol
    kembali HP dan tombol kembali di aplikasi mengikuti halaman
    dan tab sebelumnya persis beserta konteksnya (mode Belajar,
    kelompok pengaturan, pelajaran/halaman tajwid, surah/ayat),
    bukan tebakan tetap per layar. Dari Pemula kembali ke
    Pemula, dari Anak ke Anak, dari tajwid ke tajwid.
15. **UI tidak menumpuk, isi utama langsung terlihat**
    (2026-12-28, pemilik jujur: "uinya bikin pusing").
    Fitur dipisah per halaman/lembar, bukan ditumpuk di atas
    isi utama. Layar baca Al-Qur'an: ayat langsung terlihat,
    kepala surah ringkas satu strip, semua pengaturan baca
    satu tombol **Atur bacaan** membuka lembar bawah (huruf
    Arab, arti tampil, warna tajwid dan legendanya, tema
    baca, sorotan kata), murottal bilah putar ringkas
    menempel bawah (putar/jeda besar, ayat dan qari sekarang,
    tombol Rincian) dan rincian murottal halaman sendiri
    (pilih qari, murottal anak-anak, tempo, ulang, unduh).
    Kontrol per ayat tetap di kartu ayat. Pola sama untuk
    layar lain: Beranda dan Pengaturan berkelompok, Belajar
    berjudul bagian. Redesign pertama dipresentasikan sebagai
    draf untuk dinilai pemilik, bukan diklaim premium.
    **Widget tidak boleh kosong**: ilustrasi masjid besar per
    ukuran widget (kecil persegi, jadwal lebar) pagi/siang/
    sore/malam/Ramadhan, sholat berikutnya besar, jam, hitung
    mundur, nama tempat, lima waktu pada widget jadwal,
    tombol Kiblat emas, terbaca launcher terang/gelap.
    Akar widget kosong v2.1.4: ilustrasi lama masjid kecil di
    kanan dengan langit kosong lebar dan centerCrop widget
    persegi memotong masjidnya.
16. **Al-Qur'an ada di Beranda** (2026-12-29, pemilik:
    "Alquran di qiblatku harusnya ada di beranda"). Beranda
    memuat satu kartu Al-Qur'an ringkas sesudah kartu jadwal:
    terakhir dibaca (surah dan ayat), tombol Lanjutkan
    membaca/Baca Al-Qur'an, surah pilihan cepat Al-Fatihah,
    Al-Kahf, Yasin, Al-Mulk, dan ayat hari ini satu baris.
    Ketuk kartu membuka ayat terakhir, tombol kembali pulang
    ke Beranda. Beranda tetap ringkas, menu lain tidak
    ditumpuk di kartu ini.

### 1.3 Batasan yang tetap berlaku dan harus dinyatakan jujur

- Aplikasi yang di-*force stop* atau HP mati tidak dapat berbunyi
  sampai dibuka lagi; penghemat baterai agresif sebagian merek dapat
  menunda alarm. Pengguna perlu izin notifikasi, alarm tepat waktu,
  dan pembebasan hemat baterai.
- Tanggal Hijriah dari kalender Islam Android dapat berbeda satu hari
  dari penetapan resmi; aplikasi bukan penetapan resmi awal bulan.
- Nama tempat dari Geocoder dapat membutuhkan jaringan dan bergantung
  pada layanan perangkat; perhitungan jadwal/kiblat tetap offline.
- Tampilan widget dapat sedikit berbeda antar-launcher.
- Berkas audio adzan pilihan sendiri setelah impor cadangan di HP
  lain perlu dipilih ulang.
- Terjemahan Al-Qur'an Kemenag RI via Tanzil hanya untuk penggunaan
  **non-komersial**. Bila Qiblatku dikomersialkan (iklan, pembayaran,
  langganan), terjemahan wajib diganti atau izinnya diminta dulu.
- Pembaruan release wajib memakai kunci rilis yang sama dengan
  v1.0.0/v1.0.1 (sidik jari sertifikat SHA-256
  `79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de`).
  Keystore dan kredensial berada di luar repo; kata sandi tidak boleh
  ditulis di repo, dokumen, atau laporan.

---

## 2. Visi dan prinsip lanjutan

### 2.1 Visi

Qiblatku menjadi aplikasi ibadah yang **dipercaya dan dipakai setiap
hari** oleh Muslim Indonesia, termasuk orang awam dan pemakai HP
kecil/kelas bawah: jadwal dan adzan yang benar-benar berbunyi, kiblat
yang mudah, Al-Qur'an yang nyaman dibaca dan didengar, dan kebiasaan
sholat yang terjaga — tanpa akun, tanpa iklan, tanpa pelacakan.

Arah pengembangannya bukan menambah fitur sebanyak-banyaknya,
melainkan memperdalam kepercayaan dan kebiasaan: pertama matangkan
dan rilis, lalu buat Al-Qur'an lebih hidup, lalu bantu menemukan
masjid, lalu perkuat kebiasaan, dan hanya bila pengguna sudah ramai
pertimbangkan bahasa lain, sinkronisasi, dan jam tangan.

### 2.2 Prinsip lanjutan (di atas prinsip PRD.md Bagian 3)

1. **Dipercaya dulu, fitur kemudian.** Keandalan adzan, ketepatan
   jadwal, dan kebenaran konten keagamaan mengalahkan fitur baru.
   Bug yang merusak kepercayaan (adzan tidak bunyi, ayat salah nomor,
   teks tidak terbaca) selalu lebih prioritas daripada fitur tahap
   berikutnya.
2. **Ringan tetap.** Ukuran unduhan awal dijaga ramping; konten besar
   (audio murottal, data peta) adalah unduhan opsional per bagian
   dengan ukuran dinyatakan terbuka sebelum mengunduh. Kinerja dan
   baterai di HP kelas bawah adalah kriteria rilis, bukan tambahan.
3. **Offline-first.** Fitur inti bekerja tanpa internet. Jaringan
   hanya untuk hal yang memang membutuhkannya (geocoder nama tempat,
   unduhan murottal, pencarian masjid) dan selalu atas tindakan atau
   persetujuan pengguna, dinyatakan terbuka di UI dan kebijakan
   privasi.
4. **Pribadi sebagai bawaan.** Tanpa akun, tanpa iklan, tanpa
   analitik pihak ketiga. Data ibadah, lokasi, tracker, dan catatan
   tersimpan lokal. Setiap pengecualian (mis. sinkronisasi opsional
   v2.0) butuh persetujuan eksplisit pengguna dan keputusan pemilik
   tercatat di Bagian 5.
5. **Bahasa awam.** UI Bahasa Indonesia sederhana; istilah teknis
   atau keagamaan yang mungkin asing dijelaskan singkat di tempatnya
   (pelajaran kalender Masehi). Bahasa tracker/pengingat menyemangati,
   tidak menghakimi, tanpa poin/XP yang memaksa.
6. **Konten berlisensi jelas.** Teks, terjemahan, audio, data peta,
   dan font hanya dari sumber yang lisensinya diverifikasi di sumber
   aslinya, dicatat di CREDITS.md dan layar kredit aplikasi. Jangan
   mengarang lisensi; rekaman qari/muadzin terkenal dari agregator
   tanpa kejelasan hak tidak boleh dibundel atau diunduhkan.
7. **Satu tahap, satu janji.** Setiap tahap di Bagian 3 punya definisi
   selesai yang terukur. Jangan mencampur fitur tahap berikutnya ke
   tahap yang sedang dikerjakan tanpa mencatatnya di dokumen ini.

### 2.3 Persona lanjutan

- **Orang awam** yang baru memakai aplikasi sholat: butuh bahasa
  sederhana, kalender Masehi, panduan izin yang jelas, dan tidak
  bingung oleh istilah.
- **Pengguna harian** yang menjaga lima waktu: butuh adzan andal,
  pengingat/iqamah, tracker, widget, dan murottal untuk tilawah/
  hafalan.
- **Pengguna bepergian**: butuh lokasi cepat berganti, kiblat akurat,
  dan masjid/musholla terdekat di tempat baru.
- **Pengguna HP kecil/kelas bawah**: butuh aplikasi ringan, hemat
  kuota dan penyimpanan, terbaca di layar 320dp, hemat baterai.

---
## 3. Peta jalan bertahap

Urutan di bawah adalah rekomendasi yang sudah disampaikan kepada
pemilik pada 27 Desember 2026. Pemilik kemudian memutuskan:
**"Rilis playstore skip dulu, lagi gk ada uang."** Karena itu rilis
Play Store **ditunda dan dikeluarkan dari peta jalan aktif** (lihat
Bagian 4) dan urutan aktif dimulai dari stabilisasi dan distribusi
gratis. Pemilik belum memilih satu arah fitur secara eksplisit selain
penundaan itu; urutan v1.2–v2.0 tetap rekomendasi yang dapat diubah
pemilik, bukan kesepakatan final. Catat perubahan urutan di dokumen
ini bila pemilik memutuskan lain.

**Prinsip biaya nol:** semua tahap aktif harus bisa dikerjakan tanpa
biaya berlangganan atau akun berbayar. Sumber data, audio, dan peta
harus gratis dan berlisensi jelas. Opsi berbayar apa pun ditandai
opsional ditunda di Bagian 4, bukan syarat tahap aktif.

| Tahap | Fokus | Alasan urutan |
|---|---|---|
| v1.1 — Stabilisasi & distribusi gratis | Uji perangkat, perbaikan bug, APK release dibagikan lewat tautan unduhan dan kanal gratis pilihan pemilik | Kepercayaan dulu; tanpa biaya akun |
| v1.2 — Murottal | Audio Al-Qur'an per ayat/per surah, unduh offline | Membuat Al-Qur'an hidup, alasan membuka aplikasi lebih lama |
| v1.3 — Masjid terdekat | Daftar/peta masjid dan musholla, jarak, rute | Paling sering dicari orang awam, terutama saat bepergian |
| v1.4 — Kebiasaan ibadah | Target, ringkasan, pengingat pintar lembut, Ramadhan lebih dalam | Memperkuat pemakaian harian tanpa akun |
| v2.0 — Diputuskan pemilik | Bahasa Inggris, cadangan terenkripsi tanpa server, Wear OS, tablet/lipat, splash, panduan, tajwid | Persetujuan pemilik 27 Desember 2026 (Bagian 3.5) |

Status pengerjaan (perbarui saat berubah):

- [x] v1.1 Stabilisasi dan distribusi gratis — dikerjakan gabung
      dengan v1.2 sebagai satu APK release v1.2.0 (27 Desember
      2026); matriks uji perangkat nyata dan kanal distribusi
      pilihan pemilik masih terbuka, lihat catatan implementasi
      Bagian 3.1
- [x] v1.2 Murottal Al-Qur'an — dikerjakan gabung dengan v1.1
      sebagai v1.2.0; sumber MP3Quran.net, lihat catatan
      implementasi Bagian 3.2
- [x] v1.3 Masjid dan musholla terdekat (v1.3.0, bersama perbaikan bug murottal)
- [x] v1.4 Kebiasaan ibadah (v1.4.0, bersama perbaikan masjid
      kosong, UI bersih dari catatan dev, dan bug guliran murottal;
      lihat catatan implementasi Bagian 3.4)
- [x] v1.4.1 Perbaikan parser masjid (nihil padahal data ada) dan
      tombol jeda/berhenti per ayat murottal
- [x] v2.0 Diputuskan pemilik 27 Desember 2026 ("Lanjut v2 aja")
      — bahasa Inggris, cadangan terenkripsi, tablet/lipat,
      Wear OS terpisah, splash animasi, panduan interaktif,
      belajar tajwid; sinkronisasi server dan Play Store tetap
      ditunda (biaya nol)
- [ ] Rilis Play Store — **ditunda** oleh pemilik (biaya akun
      pengembang); lihat Bagian 4

Format tiap tahap: tujuan, bukan-tujuan, fitur rinci, alur pengguna
awam, kebutuhan UX, kebutuhan teknis dan data, lisensi dan privasi,
risiko dan mitigasi, metrik keberhasilan, definisi selesai, dan kotak
centang kriteria penerimaan terukur.

---

### 3.1 v1.1 — Stabilisasi dan distribusi gratis

**Tujuan.** Membuktikan Qiblatku andal di perangkat nyata beragam
merek dan versi Android, memperbaiki bug yang merusak kepercayaan,
dan membagikan APK release secara gratis tanpa akun berbayar, agar
pengguna selain pemilik bisa memasang dan memperbarui dengan aman.

**Bukan-tujuan.** Fitur besar baru; rilis Play Store (ditunda);
iklan/pembayaran/langganan; analitik pihak ketiga; akun pengguna.

**Fitur dan pekerjaan rinci.**

- Matriks uji perangkat: merek dengan penghemat baterai agresif
  (mis. Xiaomi, Oppo/Realme, Vivo, Samsung, Infinix/Tecno) dan merek
  yang relatif bersih (mis. Pixel), Android 8 (API 26) sampai versi
  terbaru yang tersedia, layar kecil 320dp, HP 32-bit (armeabi-v7a)
  untuk membuktikan `.so` 32-bit termuat, dan RAM kecil. Catat hasil
  per sel matriks di dokumen ini atau berkas uji terkait; sel yang
  belum teruji dinyatakan belum teruji, bukan dianggap lolos.
- Adzan aplikasi tertutup: bunyi tepat waktu untuk lima waktu,
  setelah aplikasi ditutup (bukan force stop), setelah restart,
  setelah jam/zona waktu berubah, setelah lokasi/metode berubah;
  tidak ada alarm ganda atau alarm sisa. Panduan izin notifikasi,
  alarm tepat waktu, dan pembebasan hemat baterai diperiksa per merek
  dan ditulis dengan bahasa awam serta nama menu yang sesuai merek
  bila berbeda.
- Widget antar-launcher: tambah dari menu launcher dan tombol pin
  Pengaturan, ilustrasi berganti waktu, berpindah sholat tanpa
  membuka aplikasi, benar setelah restart dan lokasi berubah.
  Launcher yang gagal dicatat merek/launcher/versinya.
- Kompas kiblat: akurasi dan kalibrasi di beberapa perangkat,
  perilaku saat sensor tidak ada/berisik, panduan menjauhkan logam
  dengan bahasa awam.
- Aksesibilitas: skala huruf besar di 320dp tanpa teks terpotong,
  label pembaca layar untuk tombol ikon, kontras terang/gelap,
  target sentuh minimal 44dp.
- Kinerja dan ukuran: waktu buka dingin di HP kelas bawah, pemakaian
  baterai harian (widget dan hitung mundur tidak membangunkan
  perangkat berlebihan), ukuran APK dijaga ramping (target tidak
  membengkak dari kisaran 6–7 MB tanpa alasan tercatat).
- Perbaikan bug dari uji perangkat dan laporan pengguna, dengan uji
  regresi otomatis untuk tiap bug yang dapat diuji logikanya.
- Distribusi gratis: APK release bertanda tangan kunci rilis yang
  sama dibagikan lewat tautan unduhan Muse Storage (masa berlaku
  dinyatakan) dan kanal gratis yang dipilih pemilik. Opsi yang perlu
  dievaluasi tanpa mengklaim sudah terdaftar:
  - **GitHub Releases**: gratis untuk repo publik; perlu repo publik
    dan keputusan pemilik soal membuka kode sumber. APK dan catatan
    rilis diunggah manual; pengguna mengunduh dan memasang sendiri
    (perlu panduan izinkan instalasi dari sumber ini).
  - **F-Droid**: gratis, tetapi mensyaratkan aplikasi perangkat lunak
    bebas sepenuhnya, build dapat direproduksi dari sumber, dan
    lisensi semua aset/konten kompatibel. Syarat ini harus diaudit
    dulu (termasuk terjemahan Kemenag non-komersial, rekaman adzan
    CC BY-SA, font, ilustrasi) dan kemungkinan besar menuntut
    perubahan; jangan menjanjikan diterima.
  - Kanal lain gratis yang dipilih pemilik (mis. halaman unduhan
    sederhana) selama tanpa biaya berlangganan.
  Setiap kanal wajib menyediakan: nomor versi, catatan perubahan
  Bahasa Indonesia, ukuran berkas, SHA-256 APK, syarat Android
  minimum, dan panduan pemasangan/pembaruan (termasuk peringatan
  tanda tangan berbeda bila berasal dari versi debug lama).
- Pembaruan dalam aplikasi yang ringan dan gratis: aplikasi dapat
  memeriksa berkas versi sederhana di kanal terpilih (hanya atas
  tindakan pengguna atau dengan persetujuan jelas), menampilkan ada
  versi baru, dan mengarahkan ke tautan unduhan; tanpa pelacakan,
  tanpa unduhan diam-diam. Bila ini menambah kerumitan/risiko, cukup
  panduan manual dan catat keputusannya.
- Pemantauan crash tanpa analitik invasif: utamakan laporan manual
  pengguna (tangkapan layar, merek HP, versi Android) dan log lokal
  yang dapat dibagikan pengguna atas tindakannya sendiri. Layanan
  crash pihak ketiga hanya bila gratis, opt-in, tanpa data pribadi,
  dan disetujui pemilik; bawaan tetap tanpa.
- Rencana rollback dan dukungan: APK versi sebelumnya tetap tersedia
  di kanal distribusi, catatan perubahan menyebut bila migrasi data
  tidak dapat mundur, dan ada jalur dukungan gratis yang dipilih
  pemilik (mis. WhatsApp/email) dengan templat laporan bug bahasa
  awam (merek HP, versi Android, versi Qiblatku, tangkapan layar).

**Alur pengguna awam.** Pengguna menerima tautan, mengunduh APK,
memasang, memberi izin dengan panduan langkah demi langkah, mengatur
lokasi, dan menguji adzan 1 menit. Bila gagal, pesan kesalahan
menjelaskan langkah berikutnya dengan bahasa sederhana, bukan kode
teknis.

**Kebutuhan UX 320dp terang/gelap.** Semua layar hasil perbaikan
pratinjau 320dp terang dan gelap diinspeksi visual; panduan izin dan
panduan pemasangan terbaca orang awam; tidak ada emoji; ikon SVG.

**Kebutuhan teknis dan data.** Tidak ada skema data baru kecuali
perbaikan bug membutuhkannya; migrasi apa pun hanya menambah dan
teruji tidak menghapus data. Alarm, widget, dan kompas memakai
mekanisme yang ada. Setiap rilis v1.1.x menaikkan versionCode,
`debuggable=false`, kunci rilis sama, multi-ABI.

**Lisensi dan privasi.** Distribusi gratis dan non-komersial sesuai
dengan terjemahan Kemenag non-komersial saat ini; tetap ditinjau ulang
bila suatu hari dikomersialkan. Kanal distribusi tidak boleh
menambah pelacakan ke aplikasi. Kebijakan privasi draf
(docs/PRIVACY.md) diperbarui agar sesuai kanal distribusi, tanpa
menunggu URL publik berbayar; kontak dukungan diisi bila pemilik
memutuskan.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Adzan tidak bunyi di merek tertentu | Matriks uji merek, panduan hemat baterai per merek, tombol uji, fallback alarm |
| Pengguna memasang APK dari sumber tidak resmi | SHA-256 dan sidik jari sertifikat diterbitkan di kanal resmi pemilik |
| F-Droid menolak karena lisensi konten | Audit lisensi dulu, jangan menjanjikan; GitHub Releases/tautan tetap jalan |
| Pembaruan gagal karena tanda tangan | Kunci rilis sama selalu; panduan ekspor-hapus-pasang-impor untuk asal debug |

**Metrik keberhasilan (tanpa melanggar privasi).** Sel matriks uji
yang lolos/tercatat; nol bug kepercayaan terbuka (adzan, penomoran
ayat, teks tidak terbaca); laporan pengguna yang terkonfirmasi
diperbaiki; ukuran APK dan waktu buka terukur di HP kelas bawah.
Tanpa analitik: metrik dari uji dan laporan sukarela saja.

**Definisi selesai.** Matriks uji terisi sejauh perangkat yang dapat
diakses dan sisanya dinyatakan jujur belum teruji; bug kepercayaan
yang ditemukan diperbaiki dan terverifikasi; APK release v1.1
terverifikasi (aapt/apksigner/zipalign, sidik jari sama) dan dibagikan
lewat tautan unduhan serta kanal gratis pilihan pemilik dengan
SHA-256 dan panduan pemasangan.

Kriteria penerimaan:

- [ ] Adzan, pengingat, dan iqamah berbunyi tepat waktu saat
      aplikasi ditutup pada perangkat uji, termasuk setelah restart,
      tanpa alarm ganda.
- [ ] Widget dapat ditambahkan dan benar di launcher perangkat uji;
      kegagalan launcher tertentu tercatat dengan merek/launcher.
- [ ] Kompas menunjukkan arah kiblat wajar dan panduan kalibrasi
      bahasa awam tampil saat sensor kurang akurat.
- [ ] Tidak ada teks terpotong/bertumpuk pada 320dp skala huruf besar,
      terang dan gelap.
- [x] APK release terverifikasi dan dapat dipasang menimpa v1.0.1
      tanpa menghapus data. (v1.2.0 gabungan v1.1+v1.2,
      versionCode 10, kunci rilis yang sama.)
- [ ] Kanal distribusi gratis pilihan pemilik berisi APK, catatan
      perubahan, SHA-256, dan panduan pemasangan Bahasa Indonesia.
      (Panduan dan evaluasi kanal selesai di docs/DISTRIBUSI.md;
      kanal pilihan pemilik belum dibuat/didaftarkan.)

---

### 3.2 v1.2 — Murottal Al-Qur'an

**Tujuan.** Al-Qur'an dapat didengar, bukan hanya dibaca: putar per
ayat dan per surah, ayat berjalan tersorot, dapat diulang untuk
hafalan, dan diunduh per surah untuk offline tanpa membengkakkan
unduhan awal dan tanpa biaya.

**Bukan-tujuan.** Membundel seluruh audio 30 juz ke APK; qari terkenal
tanpa lisensi jelas; layanan streaming berbayar; akun/langganan;
mengubah teks atau penomoran ayat.

**Syarat sebelum implementasi (gerbang lisensi).** Sumber audio wajib
diverifikasi lisensinya di sumber aslinya sebelum satu berkas pun
dipakai: siapa qari/perekamnya, lisensi persisnya, apakah boleh
didistribusikan ulang dan diunduhkan dari aplikasi gratis, atribusi
yang wajib, dan apakah berkas boleh dihosting di kanal gratis pemilik
atau harus menaut ke sumber. **Jangan mengarang lisensi** dan jangan
mengambil dari agregator yang mengklaim "free" tanpa bukti. Kandidat
sumber hanya boleh dicatat sebagai kandidat sampai verifikasi selesai
dan dicatat di CREDITS.md. Bila tidak ada sumber gratis berlisensi
jelas yang layak, tahap ini ditunda dan alasannya dicatat, bukan
dipaksakan.

**Fitur rinci.**

- Putar per ayat (ketuk ayat) dan per surah (putar berurutan),
  jeda/lanjut, ayat berikutnya/sebelumnya, berhenti.
- Sorot ayat yang sedang dibaca dan gulir otomatis mengikuti bacaan;
  sorotan terbaca terang/gelap dan tidak menutupi harakat.
- Ulang ayat atau rentang ayat (mis. ayat 1–5 diulang 3/5/10 kali
  atau tanpa batas sampai dihentikan) untuk hafalan, dengan jeda
  antar-ulangan yang dapat diatur sederhana.
- Kecepatan putar (mis. 0,75x/1x/1,25x/1,5x) tanpa mengubah nada
  secara mengganggu bila dukungan perangkat memungkinkan.
- Unduh per surah untuk offline: ukuran berkas dinyatakan sebelum
  mengunduh, unduhan dapat dijeda/dibatalkan, hanya lewat Wi-Fi
  sebagai pilihan hemat data, pengelolaan penyimpanan (lihat total
  ukuran, hapus per surah atau semua), dan peringatan ruang hampir
  penuh dengan bahasa awam.
- Putar latar dengan kontrol notifikasi (putar/jeda, berikutnya,
  berhenti) memakai foreground service media yang sesuai; berhenti
  rapi saat adzan tiba atau panggilan masuk, lalu dapat dilanjutkan.
- Lanjutkan posisi: surah/ayat dan detik terakhir tersimpan lokal;
  membuka lagi menawarkan lanjut dari posisi itu.
- Basmalah audio konsisten dengan aturan tampilan: basmalah pembuka
  surah tidak dihitung ayat; Al-Fatihah basmalah ayat 1; At-Taubah
  tanpa basmalah pembuka; pemutaran per ayat mengikuti penomoran
  mushaf yang sama dengan teks.
- Hemat data: tidak ada unduhan otomatis; streaming (bila sumber
  mengizinkan) dinyatakan memakai kuota dan ukuran perkiraan; unduhan
  offline adalah jalur utama.

**Alur pengguna awam.** Buka surah, ketuk tombol putar besar, ayat
berjalan tersorot. Untuk offline, ketuk "Unduh surah ini", lihat
ukurannya, setujui, tunggu selesai, lalu putar tanpa internet. Semua
tombol berlabel kata, bukan hanya ikon, pada aksi utama.

**Kebutuhan UX 320dp terang/gelap.** Kontrol putar simetris, target
sentuh besar, sorotan ayat kontras di kedua tema, teks Arab tetap
Amiri Quran berharakat lengkap, pratinjau 320dp layar putar dan
pengelola unduhan diinspeksi visual, tanpa emoji.

**Kebutuhan teknis dan data.** Audio sebagai berkas unduhan opsional
di penyimpanan aplikasi, bukan aset APK. Metadata unduhan (surah,
qari, ukuran, versi sumber, checksum bila tersedia) tersimpan lokal
dan ikut cadangan hanya sebagai daftar (berkas audio tidak ikut JSON
cadangan; setelah impor, pengguna mengunduh ulang dan itu dinyatakan).
Pemutaran memakai API media Android yang ada tanpa pustaka berbayar.
Posisi putar dan pengaturan ulang/kecepatan tersimpan lokal.

**Lisensi dan privasi.** Atribusi qari/sumber tampil di layar
Al-Qur'an dan CREDITS.md sesuai syarat lisensi. Unduhan hanya dari
sumber/kanal yang lisensinya mengizinkan; tidak ada pelacakan
unduhan oleh aplikasi. Permintaan jaringan hanya saat pengguna
memutar streaming atau mengunduh, dinyatakan di UI dan kebijakan
privasi.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Lisensi audio tidak jelas | Gerbang lisensi sebelum implementasi; tunda tahap bila tidak ada sumber layak |
| Ukuran unduhan membebani kuota/penyimpanan | Per surah, ukuran dinyatakan, Wi-Fi saja opsional, kelola/hapus unduhan |
| Sorotan ayat tidak sinkron dengan audio | Data timing per ayat dari sumber terverifikasi; uji beberapa surah panjang/pendek |
| Audio bertabrakan dengan adzan | Adzan didahulukan; murottal jeda dan dapat dilanjutkan |

**Metrik keberhasilan.** Surah contoh pendek dan panjang terputar
per ayat dengan sorotan tepat; unduhan offline terputar tanpa
internet; tidak ada keluhan kuota dari unduhan diam-diam (karena
tidak ada); ukuran APK awal tidak membengkak oleh audio.

**Definisi selesai.** Sumber audio terverifikasi dan tercatat;
putar per ayat/per surah, sorot, ulang, kecepatan, unduh offline,
kontrol latar, dan lanjut posisi bekerja pada perangkat uji; APK
release terverifikasi dibagikan lewat tautan unduhan.

Kriteria penerimaan:

- [x] Lisensi audio terverifikasi di sumber asli dan tercatat di
      CREDITS.md serta layar kredit sebelum rilis.
- [x] Ketuk ayat memutar ayat itu; putar surah berjalan berurutan
      dengan sorotan mengikuti ayat yang dibaca.
- [x] Ulang ayat/rentang dan kecepatan bekerja sesuai pengaturan.
- [x] Unduh per surah menampilkan ukuran dulu, dapat dibatalkan,
      terputar offline, dan dapat dihapus dari pengelola penyimpanan.
- [x] Kontrol notifikasi putar/jeda/berikutnya/berhenti bekerja saat
      aplikasi di latar; adzan tetap didahulukan.
- [x] Basmalah audio tidak menggeser penomoran ayat; At-Taubah tanpa
      basmalah pembuka.
- [x] Tidak ada unduhan audio otomatis tanpa tindakan pengguna.

---

**Catatan implementasi v1.1+v1.2 (27 Desember 2026).** Pemilik
meminta v1.1 dan v1.2 dikerjakan bersama dan langsung menjadi satu
APK release yang bisa dipasang menimpa v1.0.1: hasilnya **v1.2.0**
(versionCode 10, `debuggable=false`, arm64-v8a + armeabi-v7a, kunci
rilis yang sama).

v1.1 yang selesai di kode/dokumen: layar Bantuan & tentang (versi,
keadaan izin + tombol perbaikan, panduan hemat baterai per merek
Samsung/Xiaomi/Oppo-Realme/Vivo/Infinix-Tecno/Android lainnya,
panduan memperbarui APK), catatan crash lokal tanpa analitik dan
tanpa unggahan, laporan diagnostik sukarela tanpa lokasi/data
ibadah, templat laporan bug, dan docs/DISTRIBUSI.md (pasang/
perbarui APK, verifikasi SHA-256, evaluasi GitHub Releases dan
F-Droid tanpa membuat akun). Adzan tetap prioritas atas murottal
(fokus audio + perintah jeda dari penerima adzan). Yang **belum**
selesai dan tidak diklaim: matriks uji perangkat nyata beragam
merek/Android/launcher (termasuk HP 32-bit asli), kanal distribusi
gratis pilihan pemilik, dan cadangan terenkripsi kunci rilis oleh
pemilik.

v1.2 gerbang lisensi: kandidat diteliti dari halaman resmi
27 Desember 2026. **Dipakai MP3Quran.net**: ketentuannya
(https://www.mp3quran.net/ar/privacy) mengizinkan setiap
pengunjung/pengembang menyalin materi dan memakai tautan apa pun
dari situsnya. Bacaan Mishary Rashid Alafasy dan Mahmoud Khalil
Al-Husary (murattal Hafs), satu MP3 per surah langsung dari server
MP3Quran plus data waktu ayat API v4 (ayat 0 = basmalah), tanpa
bundel audio ke APK dan tanpa hosting ulang, kredit qari +
MP3Quran di aplikasi dan CREDITS.md. Catatan jujur: izin umum itu
tidak merinci hak qari/penerbit; bila pemegang hak keberatan,
sumber harus diganti. **Quran Foundation** mempunyai syarat
tertulis lebih rinci untuk streaming/unduh offline aplikasi
(https://api-docs.quran.com/legal/developer-terms/) tetapi jalur
paling dapat dipertahankan mewajibkan pendaftaran Developer
Console, Content Sync, dan kebijakan privasi/syarat publik; itu
jalur masa depan bila pemilik bersedia mendaftar, bukan syarat
v1.2. Islamic Network hanya personal/edukasi, EveryAyah/
QuranicAudio mandiri dan archive.org tanpa lisensi tidak dijadikan
dasar. Fitur pemutar selesai di kode: per ayat/per surah, sorot
ayat mengikuti data waktu, jeda/lanjut/sebelum/berikut/berhenti,
tempo 0,75x-1,5x, ulang rentang 1/3/5/10/terus, unduh per surah
(ukuran dulu, peringatan besar, hanya Wi-Fi opsional, progres,
batal, kelola/hapus), kontrol notifikasi latar, lanjut posisi,
keadaan offline/gagal dengan bahasa awam. Izin INTERNET dan
ACCESS_NETWORK_STATE ditambah hanya untuk murottal dan dicatat di
docs/PRIVACY.md. Belum teruji di perangkat pengguna: streaming dan
seek ayat pada jaringan nyata, sorotan pada surah panjang,
unduhan besar, dan jeda murottal saat adzan di merek HP pengguna.


**Catatan bug v1.2.0 dan perbaikan v1.2.1 (27 Desember 2026).**
Pengguna melaporkan dari HP-nya: mengetuk putar pada ayat membuat
layar kembali ke atas dan audio tidak mulai tepat di ayat itu.
Penyebab ganda: (1) layar Al-Qur'an dibangun ulang penuh setiap
perubahan status murottal tanpa mempertahankan posisi gulir;
(2) `MediaPlayer.seekTo()` asinkron tetapi pemutaran dimulai dan
posisi dibaca sebelum seek selesai, sehingga posisi lama (0)
mengembalikan ayat aktif ke basmalah/ayat 1 dan audio terdengar
dari awal surah. Perbaikan digabung ke v1.3.0 (versionCode 11, kunci rilis
sama, pasang menimpa v1.2.0) atas permintaan pemilik sekalian
lanjut versi: posisi gulir dipertahankan dan
layar hanya digeser seperlunya bila ayat yang dibaca keluar
pandangan; audio baru berbunyi setelah seek selesai
(`OnSeekCompleteListener`, `SEEK_CLOSEST`); posisi lama selama
seek diabaikan ticker; tanpa data waktu ayat, pemutar tidak lagi
diam-diam mulai dari awal surah melainkan memberi pesan jujur;
permintaan putar terbaru menang atas ketukan lama. Pelajaran
permanen: setiap pembangunan ulang layar yang sedang digulir
pengguna wajib mempertahankan posisi gulir, dan seek audio
wajib ditunggu selesai sebelum posisi dibaca atau suara dimulai.
Uji regresi: pemetaan ayat ke target seek (termasuk basmalah,
Al-Fatihah, At-Taubah), pengabaian posisi basi selama seek, dan
keputusan gulir kartu ayat.

### 3.3 v1.3 — Masjid dan musholla terdekat

**Tujuan.** Membantu pengguna, terutama saat bepergian dan orang
awam, menemukan masjid/musholla terdekat: daftar dan peta, jarak dan
arah, lalu rute lewat aplikasi peta yang sudah ada di HP.

**Bukan-tujuan.** Membangun layanan peta sendiri; pelacakan lokasi
latar belakang; ulasan/foto/komunitas; data berbayar; menjanjikan
kelengkapan data masjid di semua daerah.

**Syarat sebelum implementasi (gerbang data).** Sumber data peta
wajib dievaluasi dan dicatat sebelum implementasi, tanpa mengarang
syaratnya:
- **OpenStreetMap/Overpass** sebagai kandidat utama gratis: lisensi
  data ODbL dan atribusi yang wajib, batas laju dan kebijakan
  pemakaian Overpass publik (tidak untuk beban berat), kebutuhan
  cache, dan kualitas kelengkapan data masjid/musholla di Indonesia
  yang beragam.
- Alternatif gratis lain hanya bila lisensi, atribusi, batas laju,
  dan biaya nolnya terverifikasi di sumber resmi.
- Keputusan akhir (sumber, atribusi persis, strategi cache, batas
  radius/jumlah hasil) dicatat di dokumen ini dan CREDITS.md sebelum
  kode fitur ditulis. Bila tidak ada sumber gratis yang layak dan
  sopan terhadap batas lajunya, tahap ditunda dengan alasan tercatat.

**Fitur rinci.**

- Daftar masjid/musholla terdekat dari lokasi aktif atau GPS saat
  diminta: nama, jarak, arah mata angin sederhana, dan perkiraan
  jalan kaki/kendaraan hanya bila datanya memang tersedia (jangan
  mengarang waktu tempuh).
- Peta sederhana dengan penanda pengguna dan masjid/musholla, atribusi
  sumber data tampil di peta, dapat digeser/diperbesar seperlunya.
- Saringan: semua, masjid saja, musholla saja; urut jarak terdekat.
- Ketuk hasil membuka rincian dan tombol "Rute" yang membuka aplikasi
  peta terpasang; bila tidak ada aplikasi peta, tampilkan koordinat
  dan arah kompas sederhana dengan bahasa awam.
- Mode offline terbatas: hasil pencarian terakhir dan peta area yang
  sudah dimuat tersimpan sebagai cache dengan tanggalnya dinyatakan;
  tanpa internet aplikasi menjelaskan data ini dari pencarian
  terakhir, bukan data langsung.
- Keadaan kosong dan data tidak lengkap: bila tidak ada hasil dalam
  radius, tampilkan penjelasan awam dan pilihan perbesar radius;
  nama kosong ditampilkan sebagai "Masjid/Musholla (nama belum ada di
  data)" dan pengguna diarahkan bahwa data berasal dari peta terbuka
  yang dapat belum lengkap.

**Alur pengguna awam.** Ketuk menu "Masjid Terdekat", izinkan lokasi
bila diminta, lihat daftar terdekat, ketuk satu, ketuk "Rute". Tidak
ada istilah teknis seperti koordinat sebagai label utama.

**Kebutuhan UX 320dp terang/gelap.** Daftar simetris dan terbaca,
penanda peta jelas di kedua tema, atribusi tidak tertutup, pratinjau
320dp daftar/peta/rincian/keadaan kosong diinspeksi visual, tanpa
emoji, ikon SVG.

**Kebutuhan teknis dan data.** Permintaan jaringan hanya saat
pengguna membuka fitur atau menyegarkan; radius dan jumlah hasil
dibatasi; cache lokal berbatas ukuran dan umur; tidak ada permintaan
berkala di latar belakang. Kueri dirancang hemat agar sopan terhadap
batas laju sumber data. Hasil cache tidak ikut cadangan JSON kecuali
keputusan tercatat lain.

**Lisensi dan privasi.** Atribusi sumber data tampil di peta, daftar,
dan CREDITS.md sesuai lisensi. Lokasi hanya dipakai saat fitur
diminta, dikirim hanya ke layanan data peta yang dipilih untuk
menjawab pencarian, dan itu dinyatakan di UI serta kebijakan privasi
sebelum pencarian pertama. Tanpa pelacakan latar, tanpa riwayat
lokasi yang dikirim ke mana pun.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Data masjid tidak lengkap/salah | Bahasa awam soal data terbuka, keadaan kosong yang membantu, jangan mengklaim lengkap |
| Batas laju layanan data terlampaui | Kueri hemat, cache, radius terbatas, tidak ada permintaan latar |
| Privasi lokasi | Hanya saat diminta, penjelasan sebelum pencarian, tanpa pelacakan |
| Peta berat di HP kelas bawah | Peta sederhana, cache terbatas, daftar tetap berguna tanpa peta |

**Metrik keberhasilan.** Pencarian di lokasi uji menghasilkan daftar
terurut jarak dengan atribusi tampil; rute membuka aplikasi peta;
mode offline menampilkan cache bertanggal; tidak ada permintaan
jaringan saat fitur tidak dibuka.

**Definisi selesai.** Sumber data terverifikasi dan tercatat; daftar,
peta, saringan, rute, cache offline, dan keadaan kosong bekerja pada
perangkat uji; kebijakan privasi diperbarui; APK release terverifikasi
dibagikan lewat tautan unduhan.

Kriteria penerimaan:

- [x] Sumber data, lisensi, atribusi, dan batas laju terverifikasi
      dan tercatat sebelum rilis.
- [x] Daftar terdekat terurut jarak dengan nama, jarak, dan arah;
      saringan masjid/musholla bekerja.
- [x] Peta skematik menampilkan penanda dan atribusi; ketuk hasil membuka
      rincian dan rute ke aplikasi peta.
- [x] Tanpa internet, cache terakhir tampil dengan tanggalnya dan
      penjelasan awam.
- [x] Lokasi hanya diminta/dipakai saat fitur dibuka; tidak ada
      pelacakan latar belakang.
- [x] Keadaan kosong memberi pilihan perbesar radius, bukan layar
      buntu.

---


**Catatan implementasi v1.3 (27 Desember 2026).** Digabung dengan
perbaikan bug murottal menjadi satu APK release **v1.3.0**
(versionCode 11, `debuggable=false`, arm64-v8a + armeabi-v7a,
kunci rilis sama, pasang menimpa v1.2.0) atas permintaan pemilik
"sekalian lanjut versi". Gerbang data: OpenStreetMap melalui
Overpass API publik dipilih; data ODbL 1.0 dengan atribusi
"© OpenStreetMap contributors" tampil di layar dan CREDITS.md;
kebijakan instans utama (<10.000 kueri/hari, <1 GB/hari) dipatuhi
dengan satu kueri kecil per pencarian manual, radius 1-10 km,
hasil maksimal 60, User-Agent aplikasi, cache lokal, tanpa
permintaan latar. Peta ubin tile.openstreetmap.org tidak dipakai
(kebijakan ubin server donasi); diganti peta skematik posisi
relatif + daftar + rute ke aplikasi peta pengguna, dinyatakan
jujur sebagai keterbatasan. Fitur: menu Masjid di Beranda, cari
dari lokasi aktif/GPS/lokasi tersimpan, penjelasan privasi sebelum
pencarian pertama, saringan Semua/Masjid/Musholla, jarak dan arah
mata angin, alamat bila ada di data, favorit lokal, rincian,
tombol Rute dan Arah kiblat, cache hasil terakhir bertanggal
untuk offline, keadaan kosong/tanpa internet bahasa awam.
Kueri nyata lokasi demo Ciledug radius 2 km terverifikasi
mengembalikan 28 elemen termasuk Masjid Agung Ciledug. Yang belum
teruji: pencarian dan rute di HP/launcher pemilik serta daerah
dengan data OSM jarang.

---

### 3.4 v1.4 — Kebiasaan ibadah

**Tujuan.** Memperkuat pemakaian harian dan konsistensi ibadah dengan
target dan ringkasan yang menyemangati, pengingat yang lebih pintar
tetapi tetap lembut, dan pendalaman Ramadhan — tetap lokal, tanpa
akun, tanpa menghakimi.

**Bukan-tujuan.** Poin/XP/level yang memaksa, papan peringkat,
komunitas, akun, sinkronisasi, iklan, atau bahasa yang membuat
pengguna merasa bersalah.

**Fitur rinci.**

- Target mingguan yang dipilih pengguna sendiri (mis. lima waktu
  lengkap sekian hari, berjamaah sekian kali, dzikir harian, tilawah
  sekian ayat/halaman bila data murottal/bacaan tersedia), dapat
  diubah atau dimatikan kapan pun.
- Ringkasan ibadah mingguan/bulanan: sholat, qadha, puasa sunnah,
  dzikir, catatan, dan Ramadhan bila relevan, dengan bahasa
  menyemangati dan perbandingan terhadap target sendiri, bukan orang
  lain.
- Pencapaian sederhana tanpa menghakimi (mis. rentetan hari lengkap,
  pekan pertama target tercapai) yang dapat disembunyikan; tidak ada
  hukuman, tidak ada pesan mempermalukan saat target meleset.
- Pengingat lebih pintar yang tetap lembut: waktu pengingat menandai
  tracker menyesuaikan kebiasaan pengguna di perangkat (mis. setelah
  Isya), pengingat qadha berkala opsional, dan semua pengingat dapat
  dimatikan per jenis; tidak ada pengingat beruntun yang mengganggu.
- Pendalaman Ramadhan: target tilawah Ramadhan, ringkasan puasa/
  tarawih/zakat fitrah dalam satu layar, pengingat zakat fitrah
  menjelang akhir Ramadhan, dan catatan i'tikaf sederhana bila
  diputuskan pemilik; tetap dengan catatan penetapan resmi dapat
  berbeda.
- Ekspor ringkasan sebagai teks/gambar yang dibuat di perangkat untuk
  disimpan atau dibagikan atas tindakan pengguna; tanpa unggahan.

**Catatan implementasi v1.4.0 (2026-12-27).** Pengguna melaporkan
masjid kosong sampai radius 10 km, meminta UI bersih dari catatan
dev, dan mengirim video bug murottal (Ali 'Imran ayat 20 diketuk,
layar melompat ke atas). Diagnosis: kueri lama hanya mencari tag
lengkap sehingga masjid/musholla Indonesia yang hanya bernama
Masjid/Musholla/Langgar/Surau tidak tertangkap, kegagalan layanan
dapat tampil seperti kosong, dan hasil kosong dapat menimpa hasil
baik; kueri diperluas (nama Indonesia, building=religious, radius
sampai 20 km, batas 200, endpoint cadangan), gagal terhubung
dibedakan dari kosong dengan tombol Coba lagi dan jalan keluar
aplikasi peta. Akar bug guliran: setiap perubahan status murottal
membangun ulang layar dan memulihkan guliran sebelum layout
selesai, sehingga posisi 0 menimpa posisi pengguna; v1.4.0
memperbarui panel dan sorotan ayat di tempat tanpa membangun ulang
layar, mengompensasi perubahan tinggi panel, mengikuti ayat aktif
hanya bila keluar pandangan, dan menyediakan tombol "Kembali ke
ayat yang dibaca". Kebiasaan ibadah: kartu ringkasan pekan ini di
Tracker (sholat, hari lengkap, berjamaah, dzikir, bulan ini,
puasa/tarawih Ramadhan), target mingguan yang dapat diatur/
dimatikan, pencapaian yang dapat disembunyikan, bagikan ringkasan
teks/gambar, jam pengingat tracker yang dapat dipilih, pengingat
qadha Minggu malam opsional; semua lokal dan target ikut cadangan.
Pendalaman Ramadhan target tilawah/i'tikaf belum dikerjakan.
Cadangan juga diperbaiki agar favorit masjid (kumpulan teks) tidak
menggagalkan ekspor.

**Catatan implementasi v1.4.1 (2026-12-27).** Pengguna membuktikan
dengan tangkapan layar pencarian OpenStreetMap di peramban bahwa
masjid sangat dekat dari lokasinya di Sleman, tetapi aplikasi tetap
nihil. Reproduksi persis kueri aplikasi dari VM ke titik uji daerah
Wedomartani, Ngemplak, Sleman menghasilkan HTTP 200 dan 14 elemen
radius 1 km, 60 elemen radius 2 km, 200 elemen radius 10 km, tetapi
parser aplikasi mengembalikan 0: jawaban layanan berbentuk JSON rapi
berbaris baru, sedangkan pola pemisah elemen lama menuntut
`{"type"` menempel tanpa jarak. Uji sintetis lama memakai JSON rapat
sehingga bug tidak tertangkap. Pelajaran permanen: uji parser wajib
memakai bentuk jawaban layanan sebenarnya (JSON rapi), dan jawaban
berelemen yang tidak ter-parse harus diperlakukan sebagai kegagalan,
bukan kosong. v1.4.1 memperbaiki parser (58 dari 60 elemen radius
2 km ter-parse, sisanya duplikat), memakai instans cadangan resmi
lz4/z yang teruji cepat, dan mengirim badan permintaan dengan
panjang tetap. Permintaan pengguna berikutnya: tombol murottal per
ayat harus berubah keadaan dan bisa berhenti dari ayat itu; kartu
ayat aktif kini tombolnya menjadi jeda, muncul tombol berhenti di
kartu yang sama, ayat dijeda tombolnya putar lagi, dan keadaan
sinkron saat audio berpindah ayat, dijeda dari panel/notifikasi,
atau berhenti karena adzan.

**Alur pengguna awam.** Pengguna memilih target sederhana dari pilihan
yang sudah disiapkan, melihat ringkasan pekanan dalam bahasa sehari-
hari, dan dapat mematikan semua pengingat tambahan dalam satu tempat.

**Kebutuhan UX 320dp terang/gelap.** Ringkasan dan target simetris,
angka besar terbaca, grafik sederhana tidak bergantung warna saja
(ada label), pratinjau 320dp terang/gelap diinspeksi visual, tanpa
emoji.

**Kebutuhan teknis dan data.** Data target, pencapaian, dan ringkasan
dihitung dari data lokal yang ada; tabel baru hanya bila perlu, ikut
cadangan JSON, migrasi hanya menambah. Perhitungan ringkasan teruji
unit test termasuk lintas pekan/bulan/Ramadhan dan perubahan zona
waktu.

**Lisensi dan privasi.** Tidak ada konten eksternal baru; semua data
tetap lokal. Ekspor hanya atas tindakan pengguna. Tidak ada analitik
perilaku yang dikirim ke mana pun; "pintar" berarti dihitung di
perangkat dari data pengguna sendiri.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Pengguna merasa dihakimi/dikejar target | Bahasa menyemangati, target pilihan sendiri, dapat dimatikan/disembunyikan |
| Pengingat mengganggu | Batas jumlah, per jenis dapat dimatikan, tidak beruntun |
| Ringkasan salah hitung | Unit test lintas waktu, hitung ulang dari data mentah |

**Metrik keberhasilan.** Ringkasan cocok dengan data tracker pada
kasus uji; target dapat diatur/dimatikan; tidak ada pengingat di luar
yang diizinkan pengguna; umpan balik pengguna soal bahasa yang
menyemangati.

**Definisi selesai.** Target, ringkasan, pencapaian lembut, pengingat
pintar opsional, pendalaman Ramadhan, dan ekspor ringkasan bekerja
lokal dan teruji; APK release terverifikasi dibagikan lewat tautan
unduhan.

Kriteria penerimaan:

- [ ] Target mingguan dapat dipilih, diubah, dan dimatikan; ringkasan
      membandingkan dengan target sendiri.
- [ ] Pencapaian tampil tanpa bahasa menghakimi dan dapat
      disembunyikan.
- [ ] Pengingat tambahan hanya berbunyi sesuai izin per jenis dan
      dapat dimatikan semua.
- [ ] Ringkasan Ramadhan dan ekspor teks/gambar dibuat di perangkat.
- [ ] Semua data baru lokal dan ikut cadangan JSON; migrasi teruji.

---

### 3.5 v2.0 — Diputuskan pemilik (27 Desember 2026)

**Keputusan pemilik.** Pada 27 Desember 2026 pengguna berkata
"Lanjut v2 aja", lalu menambahkan splash screen animasi, panduan
interaktif pertama kali, belajar tajwid dari sumber kompeten, dan
menyiapkan repo GitHub. Persetujuan eksplisit ini menggantikan
syarat "bila ramai" di bawah sebagai pemicu tahap v2.0. Bagian
berbiaya (sinkronisasi server, Play Store) tetap ditunda; yang
dikerjakan hanya bagian biaya nol.

**Tujuan.** Memperluas jangkauan hanya setelah Qiblatku terbukti
dipakai dan diminta banyak orang: bahasa lain, sinkronisasi opsional,
dan perangkat lain — tanpa mengorbankan prinsip ringan, pribadi, dan
biaya nol untuk fitur inti.

**Syarat pemicu (semua harus dinilai pemilik sebelum tahap dimulai).**

- Ada bukti permintaan nyata dan berulang, misalnya banyak pengguna
  aktif dari laporan/kanal distribusi, permintaan bahasa Inggris/
  daerah, atau permintaan pindah HP tanpa kehilangan data yang tidak
  cukup dijawab cadangan JSON manual.
- Tahap v1.1–v1.4 yang dipilih pemilik sudah stabil dan bug
  kepercayaan tidak ada yang terbuka.
- Pemilik menyetujui secara eksplisit perubahan sifat aplikasi yang
  relevan (mis. sinkronisasi berarti ada server/layanan dan kebijakan
  privasi baru; bahasa baru berarti komitmen pemeliharaan terjemahan).
- Biaya berjalan apa pun (server, akun, layanan) punya sumber dana
  yang diputuskan pemilik; bila tidak ada, bagian berbayar tetap
  ditunda dan hanya bagian gratis yang dikerjakan.

**Bukan-tujuan.** Mengubah Qiblatku menjadi jejaring sosial; iklan;
memaksa akun untuk fitur inti; menghapus mode offline/lokal.

**Fitur rinci (hanya yang pemicunya terpenuhi).**

- Bahasa Inggris dan bahasa daerah prioritas yang dipilih pemilik
  berdasarkan permintaan pengguna; seluruh UI, panduan izin, dan
  catatan rilis diterjemahkan dan ditinjau penutur; istilah ibadah
  dijelaskan, bukan sekadar diterjemahkan kata per kata. Layout
  diuji ulang 320dp karena teks bahasa lain dapat lebih panjang.
- Sinkronisasi cadangan opsional terenkripsi: hanya dengan
  persetujuan eksplisit, data terenkripsi di perangkat sebelum
  dikirim, kunci di tangan pengguna, dapat dimatikan dan dihapus,
  fitur inti tetap penuh tanpa sinkronisasi. Layanan penyimpanan
  harus dievaluasi biaya, lisensi, dan privasinya; tanpa dana,
  bagian ini tetap ditunda.
- Wear OS: jadwal berikutnya, hitung mundur, dan kiblat sederhana di
  jam, memakai data dari HP; diuji baterai dan keterbacaan layar
  kecil jam.
- Tablet dan layar lipat: layout dua kolom yang simetris, bukan
  sekadar diperbesar; widget dan kalender menyesuaikan lebar.

**Alur pengguna awam.** Pengguna memilih bahasa dari Pengaturan;
sinkronisasi dijelaskan dengan bahasa sederhana sebelum diaktifkan,
termasuk apa yang dikirim, apa yang tidak, dan cara mematikannya.

**Kebutuhan UX.** Semua bahasa dan ukuran layar diuji 320dp dan lebar
tablet, terang/gelap, tanpa teks terpotong; tanpa emoji.

**Kebutuhan teknis dan data.** String UI terpisah untuk terjemahan;
format cadangan tetap dapat diimpor versi lama; sinkronisasi tidak
boleh merusak data lokal saat konflik (aturan konflik dinyatakan dan
teruji). Wear OS dan tablet tidak boleh membengkakkan APK HP secara
tidak wajar.

**Lisensi dan privasi.** Terjemahan UI milik proyek; konten keagamaan
bahasa lain butuh sumber berlisensi jelas tersendiri. Sinkronisasi
mengubah kebijakan privasi dan wajib persetujuan baru; bawaan tetap
lokal tanpa akun.

**Risiko dan mitigasi.**

| Risiko | Mitigasi |
|---|---|
| Komitmen pemeliharaan bahasa/server melebihi kemampuan | Pemicu dan persetujuan pemilik, mulai dari satu bahasa/bagian |
| Sinkronisasi merusak kepercayaan privasi | Opt-in eksplisit, enkripsi di perangkat, dapat dimatikan/dihapus, inti tetap lokal |
| Fitur inti terbengkalai | v2.0 hanya setelah v1.x stabil |

**Metrik keberhasilan.** Permintaan pengguna yang memicu tahap
terjawab; tidak ada regresi fitur inti, ukuran, dan baterai;
pengguna tanpa akun tetap mendapat fitur inti penuh.

**Definisi selesai.** Hanya bagian yang pemicunya terpenuhi dan
disetujui pemilik yang dikerjakan, teruji, dan dirilis sebagai APK
release terverifikasi lewat tautan unduhan/kanal gratis; bagian lain
tetap tercatat ditunda.

Kriteria penerimaan:

- [x] Pemicu dan persetujuan pemilik tercatat di dokumen ini
      (27 Desember 2026, "Lanjut v2 aja").
- [x] Bahasa Inggris di UI utama, panduan, notifikasi, dan
      widget; terjemahan ayat/arti do'a tetap Bahasa Indonesia
      dengan keterangan; pratinjau 320dp terang/gelap.
- [x] Cadangan terenkripsi kata sandi (AES-GCM + PBKDF2) sebagai
      pengganti sinkronisasi tanpa server; cadangan lama tetap
      dapat diimpor; sinkronisasi server tetap ditunda.
- [x] Tablet/lipat dua kolom >=600dp; Wear OS APK jam terpisah
      (belum teruji jam fisik, lokasi contoh, belum sinkron HP).
- [x] Splash animasi singkat dapat dilewati dan panduan
      interaktif sekali tampil, dapat diulang dari Bantuan.
- [x] Belajar Tajwid riwayat Hafs dari Tuhfatul Athfal dan
      Muqaddimah al-Jazariyyah, kuis dan kemajuan lokal.
- [x] v2.0.3: Belajar Tajwid diperluas menjadi 21 pelajaran
      bertahap (sifat huruf, idgham, hamzah washal/lam ta'rif,
      mad cabang, qalqalah, tafkhim-tarqiq, lam jalalah, ra,
      tanda mushaf, waqaf-ibtida, bacaan khusus Hafs, latihan
      baca, glosarium), 41 soal kuis termasuk kuis per bab,
      sumber klasik domain publik per pelajaran (Makki, ad-Dani,
      as-Sajawandi, asy-Syathibi, Ibn al-Jazari, Zakariya
      al-Anshari, Mulla 'Ali al-Qari, al-Jamzuri) dengan Mushaf
      Standar Indonesia/LPMQ sebagai rujukan silang tanda dan
      transliterasi saja. Bug tombol dengar contoh yang
      terlempar ke layar Al-Qur'an diperbaiki: audio contoh
      diputar di layar tajwid dengan jeda/lanjut/berhenti,
      berhenti saat pindah pelajaran, ID pelajaran lama dan
      kemajuan pengguna tidak berubah.
- [x] v2.0.4: tampilan teks Belajar Tajwid dirombak per halaman
      bagian (inti, materi poin pendek, contoh satu per halaman,
      ingat ini/kesalahan umum, latihan dan kuis) dengan penanda
      Bagian x dari y, warna aksen per tahap, chip hukum, dan
      daftar pelajaran kartu ringkas. Materi 21 pelajaran,
      kemajuan, kuis, dan tombol dengar di tempat tidak berubah.
- [x] v2.1.0 (28 Desember 2026, permintaan pemilik): bagian
      Al-Qur'an ditambah saklar Warna tajwid (nun sakinah/tanwin,
      mim sakinah, mad, qalqalah, tafkhim, tanda waqaf) dengan
      legenda bahasa awam, ketuk huruf berwarna untuk penjelasan
      dan tautan pelajaran terkait; pewarnaan hanya tampilan dan
      teks Tanzil verbatim tidak diubah. Hukum yang bergantung
      pada tempat berhenti/konteks lisan tidak diklaim pasti.
      Tema baca kertas krem, hijau lembut, biru malam, kontras
      tinggi, anak ceria, ukuran huruf Arab/latin, dan jarak
      baris tersimpan dan berlaku di layar baca, do'a, dan
      contoh tajwid. Mode Belajar Biasa/Pemula/Anak: langkah
      baca harian, bintang capaian sederhana tanpa emoji, surah
      pendek kartu besar dengan tombol dengar besar, huruf dan
      harakat bertahap, huruf hijaiyah berkelompok, bahasa
      menyemangati; mode biasa, penanda, dan kemajuan lama tetap.
      Catatan penomoran: nomor v2.1.0 dipakai rilis ini atas
      permintaan pemilik; peta jalan PRD-V2.1.md (keandalan
      adzan dan seterusnya) tidak berubah isinya.
- [x] v2.1.1 (28 Desember 2026, revisi penting pemilik):
      **aturan permanen ayat utuh** — walaupun highlight tajwid
      menyala, kalimat Al-Qur'an harus tampil utuh menyambung
      dan tidak boleh dipecah, termasuk mode Belajar, Pemula,
      dan Anak. Highlight hanya membantu: warna diterapkan pada
      kata utuh yang memuat hukumnya (batas warna di spasi),
      bukan huruf demi huruf, tanpa kotak latar per kata/huruf,
      tanpa huruf tebal sebagian kata. Kartu ayat menyesuaikan
      tinggi ayat, ayat panjang terbaca penuh, tidak kepotong
      kotak; jarak baris Arab minimum 1,9 agar harakat dan
      tanda waqaf tidak terpotong. Berlaku layar baca, contoh
      tajwid, mode Biasa/Pemula/Anak.
      **Aturan permanen navigasi kembali** — tombol kembali HP
      dan tombol kembali di aplikasi mengikuti riwayat halaman
      dan tab sebelumnya persis (layar + konteksnya: mode
      Belajar, kelompok pengaturan, pelajaran dan halaman
      tajwid, surah/ayat yang dibaca), bukan tebakan tetap per
      layar. Bug yang diperbaiki: dari mode Pemula membuka
      surah lalu kembali melompat ke Al-Qur'an; sekarang
      kembali ke Belajar mode Pemula.
      **Murottal anak-anak** di mode Pemula dan Anak serta
      panel murottal: belum ada sumber qari anak berketentuan
      jelas seperti MP3Quran, jadi memakai qari berizin yang
      sudah ada (Mahmoud Khalil Al-Husary, bacaan pelan dan
      jelas) dengan tempo 0,75x dan surah pendek diulang tiga
      kali, tombol dengar besar, tetap di ayat dengan
      jeda/berhenti per ayat. UI menyatakan jujur suaranya qari
      dewasa, bukan suara anak; jangan mengarang lisensi qari
      anak.
- [x] v2.1.2 (28 Desember 2026, revisi pemilik): **alert
      informasi didesain ulang** senada Qiblatku untuk semua
      dialog (informasi, pilihan, isian), bukan dialog bawaan
      Android. **Alert tajwid menyertakan potongan ayat** yang
      ditekan: kalimat utuh menyambung dari kanan, kata hukum
      berwarna, nama hukum bahasa awam, cara membaca langkah
      demi langkah, contoh lain, tombol Dengar ayat ini tetap
      di tempat dan Buka pelajaran tajwid; dari legenda,
      contoh ayat pelajaran terkait yang tampil. **Tulisan
      Arab selalu dari kanan** (rata kanan fisik, arah
      kanan-ke-kiri) di layar baca, contoh tajwid, do'a,
      dzikir, dan alert. **Jarak baris Arab dikurangi** dari
      1,9 menjadi bawaan 1,45 (Rapat/Nyaman/Lega
      1,45/1,65/1,85); nilai lama pengguna dipetakan setara
      kelegaannya, harakat dan waqaf tetap utuh.
- [x] v2.1.3 (28 Desember 2026, permintaan pemilik):
      **sorotan kata per kata saat murottal**. Kata yang sedang
      dibaca tersorot lembut bergerak mengikuti bacaan di dalam
      kalimat ayat yang tetap utuh menyambung dari kanan —
      sorotan hanya membantu, bukan memecah huruf demi huruf,
      batasnya selalu di spasi, tanpa kotak yang memotong ayat
      (aturan ayat utuh v2.1.1 tetap berlaku). Sumbernya data
      waktu kata asli endpoint `word-timings` API MP3Quran v4,
      sumber yang sama dengan audio dan data waktu ayat, untuk
      kedua qari (Alafasy dan Al-Husary, termasuk Murottal
      anak-anak); kata yang diulang qari disorot lagi, basmalah
      pembuka ayat 0 ikut tersorot kata per kata tanpa menjadi
      ayat bernomor. Dokumentasi sumber menyatakan waktu kata
      dibuat otomatis dan bisa meleset sedikit, keterangan itu
      tampil jujur bahasa awam di panel murottal. Bila data
      asli tidak tersedia, sorotan diperkirakan dari lama ayat
      dibagi bobot panjang kata dan dinyatakan sebagai
      perkiraan di UI. Saklar **Sorotan kata saat murottal**
      bisa dimatikan (bawaan menyala); jeda membekukan sorotan,
      lanjut meneruskannya, tempo berapa pun tetap sinkron
      karena posisi audio dalam milidetik berkas, dan layar
      mengikuti baris kata aktif pada ayat panjang tanpa
      melawan guliran pengguna. Data waktu kata ikut unduhan
      offline surah.
- [x] v2.1.4 (28 Desember 2026, permintaan pemilik):
      **beberapa pilihan qari murottal termasuk yang
      berirama jiharkah**. Enam qari murattal Hafs lengkap
      114 surah dari MP3Quran dengan data waktu ayat dan
      kata (diperiksa 28 Desember 2026 dari katalog API v4):
      Alafasy dan Al-Husary tetap, ditambah Sa'ad
      Al-Ghamidi, Abdulrahman As-Sudais, Muhammad Siddiq
      Al-Minshawi, dan Maher Al-Muaiqly. Label irama hanya
      yang terverifikasi: modul Maqomat Learning Soulful
      Quran menyebut Sa'ad Al-Ghamidi sering membawakan
      jiharkah versi tempo cepat, jadi kartunya berlabel
      Irama jiharkah; Abdul Karim Al-Makki versi santai
      tidak ada di katalog MP3Quran dan Muamar Indonesia
      hanya 8 surah, keduanya tidak dipakai. Kartu qari
      bahasa awam di panel murottal dan Pengaturan
      (Tampilan dan bahasa): nama, irama bila terverifikasi,
      tempo pelan/sedang, cocok untuk anak/pemula/hafalan.
      Pilihan tersimpan, unduhan offline terpisah per qari
      dan tidak hilang, sorotan ayat/kata tetap jalan untuk
      qari baru, Murottal anak-anak tetap jujur suara qari
      dewasa Al-Husary.
- [x] v2.2.0 (28 Desember 2026, redesign atas laporan
      pemilik UI bikin pusing dan widget kosong kurang
      menarik; draf untuk dinilai pemilik): layar baca
      Al-Qur'an dirombak, ayat langsung terlihat, kepala
      surah ringkas, satu tombol Atur bacaan membuka lembar
      bawah berisi huruf Arab, arti tampil, warna tajwid dan
      legendanya, tema baca, sorotan kata. Murottal bilah
      putar ringkas menempel bawah di atas navigasi dengan
      putar/jeda besar, ayat dan qari sekarang, tombol
      Rincian; rincian murottal halaman sendiri berisi pilih
      qari, murottal anak-anak, tempo, ulang, sorotan kata,
      unduhan. Kontrol per ayat tetap di kartu ayat, tombol
      kembali mengikuti riwayat termasuk dari rincian.
      Belajar diberi judul bagian Pilih belajar; Beranda dan
      Pengaturan sudah berkelompok dan dipertahankan.
      Widget kecil dan jadwal berilustrasi masjid besar per
      ukuran pagi/siang/sore/malam/Ramadhan, tipografi besar,
      tombol Kiblat emas, pratinjau launcher diperbarui.
      Aturan permanen 15 dicatat.
- [x] v2.2.1 (28 Desember 2026, permintaan pemilik):
      pilihan qari diperluas jadi **20 qari** dan
      tampilannya **dropdown ringkas** biar tidak menumpuk.
      Empat belas qari baru murattal Hafs lengkap 114 surah
      dari MP3Quran, diperiksa katalog API v4 dan dicek satu
      per satu ayah-timings, word-timings, dan audionya:
      Asy-Syatiri, Al-Ajmi, Asy-Syuraim, Al-Budair,
      Al-Juhani, Al-Qathami, Faris Abbad, Ar-Rifa'i,
      Bashfar, Al-Jalil, Idris Abkar, Bukhatir, Al-Luhaidan,
      Ath-Thablawi. Dropdown senada Qiblatku di rincian
      murottal dan Pengaturan: tombol qari sekarang, ketuk
      membuka lembar pilihan dengan cari nama dan daftar
      gulir bertanda terpilih, bukan spinner bawaan Android.
      Pilihan tersimpan, unduhan per qari tidak tercampur,
      sorotan kata tetap jalan, Murottal anak-anak tetap
      jujur.
- [x] v2.3.0 (28 Desember 2026): halaman Tentang pengembang
      tanpa donasi dan peta panduan masjid ilustrasi dalam
      aplikasi (rute jalan kaki/berkendara, posisi langsung,
      sisa jarak, petunjuk belokan, deteksi keluar rute dan
      tiba, cadangan garis lurus jujur).
- [x] Adzan terkonfirmasi pemilik (29 Desember 2026): adzan
      berbunyi di jam asli saat aplikasi ditutup di POCO M3.
      Pemilik menyetujui urutan tahap 2 sampai 5 dikerjakan
      berurutan otomatis: kalender penetapan Indonesia dan
      imsakiyah, hafalan dan murajaah, Al-Qur'an mendalam,
      halal dan tempat.
- [x] v2.3.1 (29 Desember 2026, permintaan pemilik
      Al-Qur'an di Beranda): satu kartu Al-Qur'an ringkas
      sesudah kartu jadwal berisi terakhir dibaca, tombol
      Lanjutkan membaca/Baca Al-Qur'an, surah pilihan cepat
      Al-Fatihah, Al-Kahf, Yasin, Al-Mulk, dan ayat hari ini
      satu baris. Ketuk membuka ayat terakhir, kembali ke
      Beranda. Aturan permanen 16 dicatat.
- [x] v2.4.0 (29 Desember 2026, tahap 2 urutan pemilik):
      kalender penetapan Indonesia dan imsakiyah. Layar
      Kalender punya pilihan acuan Pemerintah (sidang isbat
      Kemenag)/Muhammadiyah (KHGT)/Perkiraan yang tersimpan,
      kartu penetapan terdekat Ramadhan/Syawal/Dzulhijjah
      berlabel Resmi/Perkiraan beserta sumbernya, pengingat
      sidang isbat pukul 19.30 sehari sebelum perkiraan
      sidang, dan kalender Masehi-Hijriah lama tetap. Paket
      data penetapan versi 1 (29 Desember 2026): Pemerintah
      1447 H resmi, KHGT 1447-1448 H resmi, Pemerintah 1448 H
      perkiraan menunggu sidang isbat. Layar Imsakiyah
      sebulan per acuan untuk lokasi aktif dapat dibagikan
      gambar hitam-putih dan teks. Mode Ramadhan otomatis
      mengikuti acuan; di luar cakupan paket perhitungan
      cadangan berlabel perkiraan. Siap diuji di HP pemilik;
      pengingat pengumuman hasil isbat dan impor paket data
      belum dikerjakan.
- [x] v2.5.0 (29 Desember 2026, tahap 3 urutan pemilik):
      hafalan dan murajaah SRS. Layar Hafalan & Murajaah dari
      Belajar (Beranda tetap ringkas): target per surah atau
      rentang ayat, sesi ayat demi ayat mode Tampil/Petunjuk
      kata awal/Sembunyi (sembunyi tampilan saja, ayat utuh
      saat ditampilkan), dengar murottal ulang ayat, penilaian
      Lancar/Masih ragu/Perlu diulang. Jadwal SRS sederhana
      teruji: lancar 3/7/14/30 hari naik bertahap, ragu besok,
      perlu diulang hari ini; daftar Murajaah hari ini,
      kemajuan per surah, runtunan hari, pengingat harian
      opsional menyemangati. Data lokal ikut cadangan JSON,
      hapus data hafalan berkonfirmasi. Tanpa klaim koreksi
      AI; rekam-bandingkan belum dikerjakan (izin mikrofon
      menunggu keputusan pemilik). Siap diuji di HP pemilik.
- [x] v2.6.0 (29 Desember 2026, tahap 4 urutan pemilik):
      Al-Qur'an mendalam offline. Layar Cari Ayat (kata Arab
      berharakat/gundul dan Indonesia, offline, hasil
      surah:ayat + potongan + sorotan, batas 60), Mushaf per
      halaman 604 halaman/30 juz dari metadata Tanzil CC BY
      (lompat halaman/juz, ayat utuh, basmalah bukan ayat,
      terakhir dibaca sinkron), dan Tafsir Jalalayn Bahasa
      Indonesia paket unduhan per surah (teks Tanzil
      `id.jalalayn` non-komersial via spa5k/tafsir_api tag
      v1.4.1, ukuran tampil, verifikasi SHA-256, simpan lokal,
      hapus unduhan). Masuk dari strip tiga tombol di daftar
      Al-Qur'an, baris Belajar, dan tombol tafsir per ayat;
      kembali mengikuti riwayat. Siap diuji di HP pemilik;
      unduhan tafsir dan pencarian di HP nyata belum terbukti.
- [x] v2.7.0 (30 Desember 2026, tahap 5 urutan pemilik):
      halal dan tempat. Menu Beranda Tempat bertab Masjid /
      Makanan / Cek Halal. Cek Halal menaut keluar ke pencarian
      sertifikat resmi BPJPH
      (https://bpjph.halal.go.id/cari/sertifikat, terverifikasi
      30 Desember 2026; API resmi terbuka tidak ditemukan,
      tanpa scraping, aplikasi tidak menentukan halal/tidak),
      panduan langkah memeriksa nomor sertifikat, edukasi
      label dan wajib halal bertahap bersumber BPJPH, catatan
      hasil cek manual lokal berfavorit ikut cadangan. Makanan
      Terdekat dari OpenStreetMap hanya bertanda jelas
      diet:halal=yes/only, label jujur bukan sertifikat,
      saringan/favorit/panduan dalam aplikasi/tautan koreksi,
      atribusi ODbL + tanggal hasil; Masjid Terdekat mendapat
      saringan Favorit, tanggal hasil, dan tautan SIMAS resmi.
      Siap diuji di HP pemilik; pencarian tempat dan tautan
      keluar di HP nyata belum terbukti.
- [ ] Repo Git lokal siap; unggahan isi teks ke repo publik
      https://github.com/patriotkusuma/qiblatku ditolak 403,
      aplikasi GitHub Muse belum diberi akses ke repo itu.
      Setelah pemilik memilih repo tersebut pada pemasangan
      aplikasi, unggahan snapshot UTF-8 diulang. Aset biner,
      deskripsi/topik repo, dan GitHub Release v2.0.0 juga
      belum terunggah karena konektor resmi tidak menyediakan
      alatnya; langkah manual ada di docs/DISTRIBUSI.md.

---

## 4. Ditunda (di luar peta jalan aktif)

Bagian ini menampung hal yang sengaja tidak dikerjakan sekarang agar
agent tidak menghidupkannya tanpa keputusan pemilik.

### 4.1 Rilis Play Store — ditunda oleh pemilik

Keputusan pemilik 27 Desember 2026: **"Rilis playstore skip dulu,
lagi gk ada uang."** Rilis Play Store ditunda karena biaya akun
pengembang Google Play. Konsekuensinya:

- Play Store **bukan** tahap v1.1 dan **bukan** syarat tahap aktif
  mana pun. Tidak ada AAB, Play Console, uji tertutup Play, atau
  target API Play sebagai syarat selesai tahap aktif. Yang wajib
  adalah APK release terverifikasi dan tautan unduhan/kanal gratis.
- Dokumen dan aset persiapan yang sudah ada **tetap disimpan, tidak
  dihapus**: docs/PLAY_STORE.md, docs/PRIVACY.md, assets/play-store/,
  dan catatan kunci rilis. Perbarui seperlunya bila fakta aplikasi
  berubah, tetapi jangan menghabiskan tahap aktif untuknya.
- **Pemicu membuka lagi:** pemilik menyatakan siap dan ada dana untuk
  akun pengembang. Saat itu, kerjakan dari docs/PLAY_STORE.md:
  akun dan nama penerbit, AAB `bundleRelease` terverifikasi, target
  API dan kebijakan alarm eksak/foreground service yang berlaku saat
  submit, tangkapan layar perangkat asli, deskripsi toko, kebijakan
  privasi publik dan kontak, formulir keamanan data, uji
  tertutup/terbuka sesuai syarat akun, dan keputusan komersial
  terjemahan.
- Keputusan akun Play Store dan komersial ditandai **ditunda**, bukan
  menghalangi tahap aktif. Aplikasi saat ini gratis dan
  non-komersial, sesuai syarat terjemahan Kemenag via Tanzil; bila
  suatu hari dikomersialkan, terjemahan wajib ditinjau ulang (diganti
  atau izin diminta) sebelum komersialisasi.

### 4.2 Opsi berbayar lain — ditunda

Layanan berbayar apa pun (hosting audio/peta berbayar, layanan crash/
analitik berbayar, server sinkronisasi berbayar, akun pengembang
platform lain) ditandai opsional ditunda. Tahap aktif memakai sumber
gratis berlisensi jelas; bila sumber gratis yang layak tidak ada,
tahap atau bagian itu ditunda dengan alasan tercatat, bukan diganti
layanan berbayar tanpa keputusan dan dana pemilik.

### 4.3 Video Bloodshot — menunggu persetujuan

Lihat Bagian 7. Memasang/menjalankan Bloodshot menunggu persetujuan
eksplisit pengguna karena kode yang diunduh gagal pemeriksaan
keamanan sistem; jangan menjalankannya tanpa persetujuan itu.

---

## 5. Keputusan pemilik yang masih terbuka

Pemilik belum memilih satu arah fitur secara eksplisit selain menunda
Play Store. Agent tidak boleh mengarang jawaban tabel ini; tanyakan
atau tandai sebagai usulan. Kolom "Menghalangi" menunjukkan tahap yang
tidak boleh dinyatakan selesai sebelum keputusan diambil.

| Keputusan | Pilihan/contoh | Status | Menghalangi |
|---|---|---|---|
| Akun Play Store dan nama penerbit | Buat akun berbayar atau tetap distribusi gratis | **Ditunda** — pemilik: skip dulu, belum ada uang | Hanya rilis Play Store (Bagian 4.1), bukan tahap aktif |
| Komersial atau gratis | Tetap gratis non-komersial, atau iklan/pembayaran kelak | **Ditunda** — saat ini gratis/non-komersial | Komersialisasi; terjemahan Kemenag wajib ditinjau sebelum komersial |
| Kanal distribusi gratis | Tautan unduhan saja, GitHub Releases, F-Droid bila syarat lisensi terpenuhi, kanal gratis lain | Terbuka | Penyelesaian distribusi v1.1 di luar tautan unduhan |
| Kontak dukungan dan URL privasi | Email/WhatsApp dukungan; halaman privasi gratis atau cukup di aplikasi/repo | Terbuka | Dukungan pengguna v1.1; URL publik hanya wajib bila Play Store dibuka lagi |
| Cadangan terenkripsi kunci rilis oleh pemilik | Pemilik menyimpan salinan terenkripsi keystore + kredensial di tempat aman miliknya | Terbuka, penting | Keamanan pembaruan jangka panjang semua tahap |
| Pilihan qari murottal | Qari dari sumber gratis berlisensi jelas yang lolos gerbang lisensi v1.2 | Terbuka | v1.2 |
| Sumber data masjid | OpenStreetMap/Overpass atau alternatif gratis terverifikasi | Terbuka | v1.3 |
| Urutan fitur setelah v1.1 | Murottal, masjid, kebiasaan sesuai rekomendasi, atau urutan lain | Terbuka | Penjadwalan v1.2–v1.4 |
| Bahasa berikutnya | Inggris, bahasa daerah tertentu, atau tetap Indonesia | Terbuka | v2.0 bahasa |
| Sinkronisasi ya/tidak | Tetap lokal saja, atau sinkronisasi opsional terenkripsi | Terbuka | v2.0 sinkronisasi |
| Memasang/menjalankan Bloodshot | Setuju atau tidak | Menunggu persetujuan eksplisit | Video versi Bloodshot (Bagian 7) |

Keputusan terpenting saat ini: **kanal distribusi gratis v1.1** dan
**cadangan terenkripsi kunci rilis oleh pemilik**, karena keduanya
menentukan pengguna dapat memasang/memperbarui dengan aman tanpa
biaya. Berikutnya pilihan qari dan sumber data masjid sebagai gerbang
v1.2 dan v1.3.

---

## 6. Daftar periksa agent sebelum menyatakan tahap selesai

- [ ] Baca PRD.md, dokumen ini, README.md, dan CREDITS.md; kerjakan
      sesuai tahap dan perbarui kotak centang status di Bagian 3.
- [ ] Aturan permanen Bagian 1.2 tidak mundur: simetris 320dp, tanpa
      emoji ikon SVG, nama tempat GPS, ilustrasi kartu dan widget
      pagi/siang/sore/malam, tema gelap terbaca, basmalah bukan ayat,
      tanda baca Al-Qur'an lengkap, kalender Masehi untuk orang awam.
- [ ] Prinsip biaya nol dipatuhi: tidak ada akun/layanan berbayar
      sebagai syarat tahap aktif; opsi berbayar tercatat ditunda.
- [ ] Play Store tidak dijadikan syarat selesai tahap aktif; dokumen/
      aset persiapannya tidak dihapus.
- [ ] Fitur bekerja offline kecuali yang dinyatakan butuh jaringan
      atas tindakan/persetujuan pengguna.
- [ ] Data baru tersimpan lokal, ikut ekspor cadangan bila relevan,
      dan migrasinya teruji tidak menghapus data lama.
- [ ] Konten/data/audio/peta/font baru memiliki sumber dan lisensi
      yang diverifikasi di sumber aslinya dan tercatat di CREDITS.md
      serta layar kredit. Jangan mengarang lisensi.
- [ ] Unit test Kotlin dan Rust lolos, termasuk uji baru untuk fitur
      dan regresi bug tahap ini.
- [ ] Pratinjau 320dp terang dan gelap layar baru/berubah dibuat dan
      **diinspeksi visual**; tidak ada teks terpotong/bertumpuk.
- [ ] APK release dibangun dan diverifikasi: versionCode naik,
      versionName sesuai tahap, `debuggable=false`, multi-ABI,
      aapt/apksigner/zipalign lolos, isi APK diperiksa, dan sidik jari
      sertifikat sama persis dengan v1.0.0/v1.0.1
      (`79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de`)
      agar dapat dipasang menimpa tanpa menghapus data.
- [ ] Hal yang bergantung pada perangkat dinyatakan jujur: sudah
      teruji di perangkat apa, atau belum teruji dan menunggu
      tangkapan layar/uji pengguna.
- [ ] PRD.md, dokumen ini, README.md, dan CREDITS.md diperbarui;
      keterbatasan dan keputusan terbuka dinyatakan apa adanya.
- [ ] APK dikirim ke pengguna sebagai tautan unduhan dengan masa
      berlaku dan catatan siapa pun yang punya tautan dapat
      mengunduh, disertai ringkasan perubahan Bahasa Indonesia,
      ukuran berkas, dan permintaan tangkapan layar dari perangkat
      pengguna. Lampiran WhatsApp saja tidak cukup.

---

## 7. Aset pemasaran: video pengenalan

Video pengenalan dan edukasi Qiblatku sudah dibuat dan tersimpan di
`assets/video/`:

- `qiblatku-pengenalan-1-menit-vertikal.mp4` — 1 menit, vertikal
  1080x1920, VO Bahasa Indonesia dan caption sinkron, naskah di
  `naskah-vo-qiblatku.txt`.
- `qiblatku-pengenalan-3-menit-vertikal.mp4` — 3 menit, vertikal
  1080x1920, VO dengan intonasi dan jeda, animasi interaktif
  (ketukan menu, kompas berputar, centang tracker, tasbih bertambah,
  widget dan tema gelap), naskah di `naskah-vo-qiblatku-3-menit.txt`.

Kedua video dibuat dengan ffmpeg dan frame programatis, **bukan**
Bloodshot. Pengguna awalnya meminta dibuat memakai Bloodshot
(https://github.com/anomalyco/bloodshot/), tetapi kode Bloodshot yang
diunduh gagal pemeriksaan keamanan sistem, sehingga memasang dan
menjalankannya **menunggu persetujuan eksplisit pengguna**. Agent
tidak boleh memasang/menjalankan Bloodshot sebelum persetujuan itu
diberikan; bila diberikan, visual video dapat dibuat ulang sebagai
proyek Bloodshot dengan VO yang sama dan kode sumber film disimpan di
proyek.

Video ini aset pemasaran untuk kanal distribusi gratis v1.1 dan,
bila Play Store dibuka lagi kelak, bahan demonstrasi. Perbarui video
bila fitur yang ditampilkan berubah besar (mis. murottal dan masjid
terdekat selesai), dan jangan menampilkan lokasi pribadi pengguna
atau mengklaim sudah ada di Play Store selama belum rilis di sana.
