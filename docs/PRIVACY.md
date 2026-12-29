# Kebijakan Privasi Qiblatku

**Berlaku mulai:** [ISI: tanggal berlaku]

**Pengembang/pengelola:** [ISI: nama/email kontak pemilik]

Kebijakan privasi ini menjelaskan data apa yang diproses aplikasi
**Qiblatku — Jadwal Sholat & Arah Kiblat** ("Qiblatku", "aplikasi"),
untuk apa, dan pilihan yang Anda miliki. Qiblatku dirancang
offline-first: fitur inti (jadwal sholat, arah kiblat, adzan,
do'a, dzikir, Al-Qur'an) bekerja di perangkat Anda tanpa akun dan
tanpa server Qiblatku.

Ringkasan singkatnya:

- **Tidak ada akun**, tidak ada pendaftaran, tidak ada kata sandi.
- **Tidak ada iklan, analitik, SDK pelacakan, atau penjualan data.**
- Data ibadah dan pengaturan Anda **tersimpan di perangkat Anda**.
- Data yang dapat keluar dari perangkat atas inisiatif aplikasi
  hanya tiga: **koordinat lokasi yang diteruskan ke layanan
  geocoder perangkat** untuk mencari nama tempat (bagian 3), dan
  **permintaan audio murottal ke server MP3Quran.net** saat Anda
  memutar atau mengunduh bacaan Al-Qur'an (bagian 4A), dan
  **koordinat pencarian masjid terdekat ke layanan data peta
  OpenStreetMap (Overpass API)** saat Anda menekan tombol cari di
  fitur Masjid Terdekat (bagian 4A). Selain itu,
  data hanya keluar bila **Anda sendiri** mengekspor/membagikan
  cadangan, jadwal, catatan, do'a, atau laporan diagnostik.

---

## 1. Data yang diproses dan disimpan di perangkat

Data berikut diproses dan disimpan secara lokal di perangkat Anda
(penyimpanan internal aplikasi) agar fitur aplikasi bekerja. Data
ini tidak dikirim ke pengembang dan tidak dapat diakses pengembang:

- **Lokasi:** koordinat lokasi aktif dan lokasi tersimpan (mis.
  Rumah, Kantor), nama tampilan yang Anda buat, nama tempat hasil
  pencarian geocoder, sumber lokasi (GPS/manual/demo), dan akurasi
  GPS terakhir. Dipakai untuk menghitung jadwal sholat, arah dan
  jarak kiblat, serta menjadwalkan alarm. Bila Anda mengizinkan,
  lokasi dibaca saat aplikasi dibuka agar jadwal menyesuaikan
  tempat Anda, atau saat Anda menekan tombol perbarui lokasi;
  daerah yang sama dalam kira-kira 20 km memakai simpanan yang
  sudah ada. Qiblatku tidak melacak lokasi di latar belakang.
- **Pengaturan:** metode perhitungan, mazhab Ashar, penyesuaian
  ihtiyath, saklar adzan/pengingat/iqamah per sholat, pilihan suara
  muadzin, tema, ukuran huruf, dan pengaturan tampilan lain.
- **Data ibadah:** tanda tracker sholat (Sudah/Jamaah/Qadha/Kosong)
  beserta tanggalnya, catatan qadha, tracker puasa/tarawih Ramadhan
  dan catatan qadha puasa, riwayat dzikir, favorit dan
  terakhir dibaca do'a, penanda ayat dan terakhir dibaca Al-Qur'an,
  serta catatan ibadah yang Anda tulis.
- **Kalkulator zakat:** harga acuan emas/beras dan pengingat zakat
  yang Anda atur disimpan di perangkat. Nominal penghasilan/harta
  yang Anda ketik hanya dipakai menghitung di layar itu dan tidak
  disimpan atau dikirim ke mana pun, kecuali Anda sendiri membagikan
  hasilnya sebagai teks.
- **Berkas audio pilihan Anda:** bila Anda memilih berkas audio
  sendiri sebagai suara adzan, aplikasi menyimpan rujukan (URI) ke
  berkas itu di perangkat Anda dan membacanya hanya untuk diputar.
  Berkas tersebut tidak diunggah ke mana pun.
- **Murottal:** pilihan qari, posisi terakhir didengar, kecepatan,
  pengaturan ulang ayat, dan berkas audio surah yang Anda unduh
  untuk offline tersimpan di perangkat Anda (lihat bagian 4A).
- **Catatan gangguan:** ringkasan crash lokal tersimpan di
  perangkat Anda (lihat bagian 4B).

Perhitungan jadwal sholat dan arah kiblat dilakukan sepenuhnya di
perangkat (inti perhitungan offline). Zona waktu mengikuti
pengaturan perangkat Anda.

## 2. Yang tidak kami kumpulkan

Qiblatku tidak mengumpulkan dan tidak membagikan:

- nama, email, nomor telepon, atau identitas akun (tidak ada akun);
- data keuangan, kesehatan, pesan, kontak, kalender, foto, atau
  berkas Anda (selain membaca berkas audio pilihan Anda di
  perangkat, seperti di atas);
- ID perangkat, ID iklan, riwayat penelusuran, atau data analitik
  pemakaian;
- data lokasi untuk iklan, pemasaran, atau pelacakan.

Kami tidak menjual atau menyewakan data pribadi kepada siapa pun.

## 3. Nama tempat dan layanan geocoder perangkat

Agar lokasi Anda tampil dengan nama tempat (mis. kecamatan,
kota/kabupaten, provinsi), Qiblatku meminta layanan **geocoder
bawaan perangkat** (layanan sistem Android atau penyedia layanan
perangkat Anda) untuk mengubah koordinat menjadi nama tempat.
Layanan tersebut **dapat mengirim koordinat ke server penyedia
layanan geocoder** untuk menjawab permintaan itu. Pengiriman dan
penanganan data oleh layanan geocoder tunduk pada kebijakan
privasi penyedia layanan/perangkat Anda, bukan kebijakan ini;
Qiblatku tidak menerima salinan data dari server mereka selain
nama tempat hasil pencarian, yang kemudian disimpan di perangkat
Anda.

Hal yang perlu Anda ketahui:

- Pencarian nama tempat berjalan untuk koordinat lokasi yang sedang
  aktif, baik dari GPS maupun yang Anda masukkan manual, bila
  layanan geocoder tersedia.
- Anda dapat menolak izin lokasi dan tetap memakai aplikasi dengan
  koordinat manual atau lokasi demo; jadwal dan kiblat tetap
  dihitung offline di perangkat.
- Bila perangkat offline atau geocoder gagal, aplikasi hanya
  menampilkan koordinat dengan catatan nama tempat tidak tersedia.
- Qiblatku sendiri tidak memiliki server dan tidak mengirim
  koordinat Anda ke server pengembang.

## 4. Notifikasi, alarm, dan pemutaran adzan

Agar adzan, pengingat sebelum adzan, penanda iqamah, pengingat
puasa sunnah, dan pengingat tracker berbunyi tepat waktu termasuk
saat aplikasi ditutup, Qiblatku:

- menjadwalkan alarm di perangkat (AlarmManager), termasuk alarm
  eksak bila Anda mengizinkannya;
- menampilkan notifikasi (nama sholat dan tombol Berhenti saat
  adzan berbunyi; hitung mundur iqamah);
- memutar audio adzan melalui foreground service pemutaran media
  yang hanya berjalan selama adzan diputar;
- menjadwalkan ulang alarm setelah perangkat dinyalakan ulang, jam
  atau zona waktu berubah, atau aplikasi diperbarui.

Semua proses ini terjadi di perangkat Anda. Tidak ada data yang
dikirim keluar untuk keperluan alarm/notifikasi. Anda dapat
mematikan adzan, pengingat, dan iqamah per sholat atau seluruhnya
di Pengaturan, dan mencabut izin notifikasi/alarm eksak di
Pengaturan perangkat. Perlu diketahui: bila aplikasi dihentikan
paksa (force stop) atau perangkat mati, Android tidak mengizinkan
aplikasi berjalan sehingga adzan tidak berbunyi sampai aplikasi
dibuka lagi.

## 4A. Murottal Al-Qur'an dan izin internet (v1.2)

Sejak v1.2 Qiblatku meminta izin **internet** dan **keadaan
jaringan** hanya untuk fitur murottal dan, sejak v1.3, pencarian
masjid terdekat:

- Saat Anda menekan tombol putar atau unduh, aplikasi meminta
  berkas audio surah dan data waktu ayat dari server
  **MP3Quran.net** (`server8.mp3quran.net`,
  `server13.mp3quran.net`, `api.mp3quran.net`). Seperti permintaan
  internet pada umumnya, server itu menerima alamat IP dan waktu
  permintaan dari perangkat Anda; penanganan data di sisi server
  tunduk pada kebijakan MP3Quran, bukan kebijakan ini.
- Permintaan itu **tidak memuat** lokasi, data ibadah, catatan,
  atau identitas akun (Qiblatku tidak punya akun). Yang diminta
  hanya nomor surah dan pilihan qari.
- Tidak ada unduhan otomatis. Ukuran unduhan dinyatakan sebelum
  mengunduh, ada pilihan **unduh hanya lewat Wi-Fi**, dan unduhan
  tersimpan di penyimpanan privat aplikasi sampai Anda
  menghapusnya dari pengelola unduhan murottal.
- Saat Anda menekan **Cari masjid terdekat**, koordinat titik
  pencarian (lokasi aktif, GPS, atau lokasi tersimpan pilihan
  Anda) dikirim sekali ke Overpass API OpenStreetMap
  (`overpass-api.de`) untuk menjawab pencarian. Tidak ada
  pelacakan latar belakang dan tidak ada riwayat perjalanan yang
  disimpan atau dikirim. Hasil terakhir di-cache di perangkat
  dengan tanggalnya untuk ditampilkan saat offline. Data peta
  © OpenStreetMap contributors, berlisensi ODbL.
- Surah yang sudah diunduh dapat didengar sepenuhnya offline.
  Fitur inti lain (jadwal, kiblat, adzan, teks Al-Qur'an, do'a,
  dzikir, tracker) tetap bekerja tanpa internet.
- Keadaan jaringan hanya dibaca untuk mengetahui apakah perangkat
  online dan terhubung Wi-Fi, agar peringatan kuota akurat.
- Ringkasan kebiasaan ibadah, target mingguan, dan pencapaian
  (v1.4) dihitung di perangkat dari data tracker/dzikir/Ramadhan
  Anda sendiri dan tidak dikirim ke mana pun. Ekspor ringkasan
  teks/gambar hanya terjadi atas tindakan Anda.

## 4B. Catatan gangguan lokal dan laporan diagnostik (v1.1)

Bila aplikasi mengalami gangguan (crash), ringkasan teknisnya
(waktu, jenis kesalahan, beberapa baris jejak program) disimpan
**hanya di perangkat Anda**. Tidak ada layanan crash pihak ketiga
dan tidak ada unggahan otomatis. Anda dapat melihatnya, menghapusnya,
atau membagikannya sukarela lewat **laporan diagnostik** di
Pengaturan → Bantuan & tentang. Laporan itu berisi versi aplikasi,
merek/tipe HP, versi Android, status izin, dan ringkasan gangguan;
laporan **tidak memuat** lokasi pribadi, data ibadah, catatan, atau
isi cadangan.

## 5. Cadangan: ekspor dan impor atas tindakan Anda

Fitur **Cadangan & pulihkan data** membuat satu berkas JSON berisi
pengaturan, lokasi tersimpan, tracker, qadha, catatan, favorit/
terakhir do'a, riwayat dzikir, dan penanda/terakhir baca Al-Qur'an.

- Ekspor hanya terjadi saat Anda menekan tombol ekspor/bagikan dan
  memilih sendiri tempat menyimpan atau aplikasi tujuan lewat
  pemilih berkas/bagikan Android. Qiblatku tidak mengunggah
  cadangan ke mana pun.
- Berkas cadangan berisi data pribadi Anda (termasuk koordinat
  lokasi tersimpan dan catatan). Simpan dan bagikan berkas itu
  dengan hati-hati; siapa pun yang menerima berkasnya dapat membaca
  isinya dan memulihkannya ke aplikasi mereka.
- Impor hanya terjadi saat Anda memilih berkas; aplikasi
  menampilkan ringkasan isi dan meminta konfirmasi sebelum menimpa
  data yang ada.
- Sejak v2.0 tersedia **cadangan terenkripsi**: berkas cadangan
  dikunci kata sandi pilihan Anda (AES-GCM dengan kunci turunan
  PBKDF2) sebelum Anda menyimpannya sendiri ke tempat pilihan
  Anda. Qiblatku tidak punya server sinkronisasi, tidak mengunggah
  cadangan, dan tidak dapat memulihkan kata sandi yang lupa.
  Cadangan lama tanpa enkripsi tetap dapat diimpor.
- Berkas audio adzan pilihan Anda tidak ikut tersalin ke cadangan;
  yang disimpan hanya rujukannya di perangkat asal, sehingga di
  perangkat lain berkas itu perlu dipilih ulang.
- Hal yang sama berlaku untuk fitur bagikan lain (jadwal bulanan
  sebagai gambar/teks, catatan, do'a): konten dibuat di perangkat
  dan hanya dibagikan ke tujuan yang Anda pilih.

Catatan cadangan sistem: bergantung pada pengaturan perangkat Anda,
fitur cadangan Android/Google (Auto Backup) dapat mencadangkan data
aplikasi ke akun Google Anda. Cadangan itu dikelola oleh Google
sesuai kebijakan dan pengaturan akun Anda; pengembang Qiblatku
tidak mengaksesnya. Anda dapat mengatur cadangan perangkat di
Pengaturan Android.

## 6. Izin Android yang diminta

Qiblatku meminta izin seperlunya, dengan penjelasan di dalam
aplikasi:

| Izin | Untuk apa | Bila ditolak |
|---|---|---|
| Lokasi (persis/perkiraan) | Koordinat GPS untuk jadwal dan kiblat akurat | Aplikasi tetap jalan dengan koordinat manual/demo |
| Notifikasi | Notifikasi adzan, pengingat, iqamah | Notifikasi tidak tampil; adzan dapat tidak terlihat |
| Alarm tepat waktu (alarm eksak) | Adzan/pengingat/iqamah tepat pada menitnya | Dipakai alarm tidak-eksak; bunyi dapat terlambat beberapa menit |
| Berjalan saat perangkat menyala (boot) | Menjadwalkan ulang alarm setelah restart | Alarm dapat hilang setelah restart sampai aplikasi dibuka |
| Foreground service pemutaran media | Memutar adzan saat aplikasi ditutup, dengan notifikasi terlihat | Adzan latar belakang tidak dapat diputar |
| Wake lock | Menjaga perangkat bangun selama adzan diputar | — |
| Getar | Getar pengingat/iqamah/dzikir (dapat dimatikan) | Tidak ada getar |
| Internet | Memutar/mengunduh murottal dari MP3Quran.net dan mencari masjid terdekat ke OpenStreetMap, keduanya atas tindakan Anda | Murottal hanya dari unduhan offline dan masjid terdekat hanya menampilkan cache terakhir; fitur inti tetap jalan |
| Keadaan jaringan | Peringatan kuota dan pilihan unduh hanya Wi-Fi | Peringatan kuota dapat tidak akurat |

Qiblatku tidak meminta izin kontak, kamera, mikrofon, SMS, telepon,
atau akses berkas umum. Berkas audio dan berkas cadangan hanya
diakses lewat pemilih berkas Android atas pilihan Anda.

## 7. Penyimpanan, keamanan, dan penghapusan data

- Data lokal disimpan di penyimpanan internal aplikasi yang
  dilindungi mekanisme sandbox Android; aplikasi lain tidak dapat
  membacanya pada perangkat yang tidak di-root.
- Karena tidak ada server Qiblatku, tidak ada basis data pengguna
  di pihak pengembang yang dapat bocor atau diminta dihapus.
- **Menghapus data Anda:** buka Pengaturan perangkat → Aplikasi →
  Qiblatku → Penyimpanan → **Hapus data**, atau **uninstall**
  aplikasi. Keduanya menghapus data lokal Qiblatku dari perangkat
  (pengaturan, lokasi tersimpan, tracker, catatan, penanda, dan
  riwayat). Berkas cadangan yang pernah Anda ekspor tidak ikut
  terhapus — hapus berkas itu sendiri di tempat Anda menyimpannya.
  Cadangan sistem Android/Google, bila ada, dikelola lewat
  pengaturan akun/perangkat Anda.
- Ekspor cadangan sebelum menghapus data bila Anda ingin
  memulihkannya nanti.

## 8. Anak-anak

Qiblatku adalah aplikasi jadwal sholat dan ibadah untuk pengguna
umum dan tidak ditujukan khusus kepada anak-anak. Aplikasi tidak
meminta data pribadi dari siapa pun, termasuk anak-anak, tidak
memiliki akun, iklan, atau fitur komunikasi antar-pengguna. Orang
tua/wali yang mendampingi anak memakai aplikasi dapat menghapus
data lokal kapan saja dengan cara pada bagian 7.

## 9. Perubahan kebijakan ini

Bila cara Qiblatku memproses data berubah (misalnya penambahan
fitur yang memerlukan jaringan atau laporan crash), kebijakan ini
akan diperbarui sebelum atau bersamaan dengan rilis versi tersebut,
tanggal berlaku di bagian atas akan diganti, dan perubahan penting
akan dijelaskan di catatan rilis aplikasi. Versi yang berlaku
adalah versi yang diterbitkan pada URL kebijakan privasi yang
tercantum di halaman toko aplikasi.

## 10. Kontak

Pertanyaan tentang kebijakan privasi ini atau data Anda dapat
dikirim ke: [ISI: nama/email kontak pemilik]

---

*Catatan untuk pemilik sebelum menerbitkan halaman ini: ganti
kedua penanda `[ISI: ...]` (nama/email kontak dan tanggal berlaku)
dengan isi sebenarnya, terbitkan di URL publik yang stabil, lalu
cantumkan URL tersebut di Play Console. Hapus catatan ini dari
versi yang diterbitkan.*
