# Panduan Rilis Qiblatku ke Google Play Store

Dokumen ini adalah panduan dan draf isian Play Console untuk rilis
Qiblatku v1.0.0. Isinya disusun dari kondisi aplikasi saat ini
(`README.md`, `PRD.md` bagian 5.14, dan `CREDITS.md`): Android
minSdk 26, targetSdk 34, paket `id.qiblatku.app`, inti perhitungan
Rust + UI Kotlin, memuat arm64-v8a dan armeabi-v7a, dan v1.0.0
ditandatangani kunci rilis khusus Qiblatku (bukan kunci debug).
Kunci rilis dan kredensialnya disimpan di luar repo ini; sidik jari
sertifikatnya dicatat di README/PRD.

> **Penting:** dokumen ini bukan bukti bahwa rilis sudah siap.
> Beberapa hal hanya bisa dilakukan pemilik produk (akun pengembang,
> kunci rilis, keputusan lisensi/komersial, URL kebijakan privasi,
> tangkapan layar perangkat asli). Daftarnya ada di bagian 10.
> Kebijakan Google Play berubah dari waktu ke waktu; periksa ulang
> syarat terbaru di Play Console sebelum mengirim (submit), terutama
> target API minimum, syarat pengujian akun pribadi baru, dan
> deklarasi izin khusus.

---

## 1. Langkah rilis dari nol

### 1.1 Akun pengembang Google Play

1. Siapkan akun Google khusus pemilik produk (jangan memakai akun
   pribadi bersama bila bisa dihindari) dan aktifkan verifikasi
   2 langkah.
2. Daftar di Google Play Console sebagai pengembang **pribadi**
   atau **organisasi**, sesuai status pemilik. Organisasi biasanya
   memerlukan nomor D-U-N-S. Bayar biaya pendaftaran satu kali
   sesuai ketentuan Google saat mendaftar (umumnya US$25; periksa
   nominal terbaru saat pendaftaran).
3. Selesaikan verifikasi identitas (dan verifikasi kontak/telepon)
   yang diminta Play Console. Nama pengembang yang tampil di toko
   ditentukan di tahap ini — putuskan nama tampilnya sebelum rilis.
4. Periksa syarat akun baru: akun pribadi baru umumnya wajib
   menjalankan **pengujian tertutup (closed testing)** dengan
   jumlah penguji dan durasi minimum tertentu (kebijakan terakhir
   yang dikenal: minimal 12 penguji selama 14 hari) sebelum boleh
   mengajukan akses produksi. Angka ini bisa berubah; ikuti
   petunjuk yang tampil di Play Console akun pemilik.
5. Lengkapi profil pembayaran/pajak **hanya bila** aplikasi akan
   berbayar, ada pembelian dalam aplikasi, atau iklan berbayar.
   Rencana saat ini: gratis, tanpa iklan, tanpa pembayaran
   (lihat peringatan lisensi di bagian 6 sebelum mengubah ini).

### 1.2 Kunci penandatanganan rilis (milik pemilik, di luar repo)

- Buat **upload keystore** rilis milik pemilik produk, misalnya
  dengan Android Studio (Build → Generate Signed App Bundle) atau
  `keytool`. Simpan berkas `.jks`/`.keystore` dan kata sandinya
  **di luar repositori ini** (mis. pengelola kata sandi + salinan
  cadangan terenkripsi di dua tempat). Jangan pernah commit
  keystore, kata sandi, atau `keystore.properties` berisi rahasia
  ke repo.
- Aktifkan **Play App Signing** (wajib untuk aplikasi baru):
  Google menyimpan kunci penandatanganan aplikasi akhir, pemilik
  menandatangani unggahan dengan upload key. Bila upload key
  hilang, masih bisa diminta reset lewat Play Console; kunci
  penandatanganan akhir di Google tidak bisa diganti sembarangan.
- Build rilis harus terpisah dari debug: varian `release`,
  `debuggable=false`, penandatanganan rilis, dan versionCode naik
  setiap unggahan (versionCode tidak boleh sama/turun).
- Periksa syarat **target API** Play saat akan rilis. PRD mencatat
  targetSdk 34; Google menaikkan syarat target API secara berkala
  untuk aplikasi baru dan pembaruan. Bila saat submit syaratnya
  sudah lebih tinggi, targetSdk harus dinaikkan dan perilaku izin
  (notifikasi, alarm eksak, foreground service) diuji ulang di
  API baru tersebut sebelum rilis.

### 1.3 App Bundle (AAB), bukan APK

Play Store mewajibkan **Android App Bundle** (`.aab`) untuk aplikasi
baru. Dari Gradle (di mesin normal/Android Studio):

```bash
./gradlew bundleRelease
# hasil: app/build/outputs/bundle/release/app-release.aab
```

Catatan kondisi repo: build di VM pengembangan saat ini memakai
jalur manual (`tools/build-manual.sh`) yang menghasilkan APK
**release** (`debuggable=false`, d8 `--release`, ditandatangani
kunci rilis Qiblatku di luar repo, arm64-v8a + armeabi-v7a) untuk
dipasang langsung. Jalur itu **bukan** jalur unggah Play: Play
memerlukan AAB. Rilis Play memerlukan build Gradle
`bundleRelease` yang terverifikasi (R8 + shrink resources aktif di
konfigurasi Gradle, kunci dibaca dari properti/lingkungan di luar
repo), atau jalur setara yang menghasilkan AAB bertanda tangan
rilis. Uji AAB dengan
`bundletool` (buat APK set dari AAB lalu pasang ke perangkat uji)
sebelum diunggah, dan periksa isi bundle (ABI, aset, ukuran unduhan
per perangkat) di Play Console → App bundle explorer setelah unggah.

### 1.4 Track pengujian dan tahapan rilis

Urutan yang disarankan:

1. **Pengujian internal (internal testing)** — unggah AAB pertama,
   pasang lewat tautan Play ke perangkat pemilik dan penguji dekat.
   Periksa: instalasi bersih, pembaruan dari versi sebelumnya,
   adzan saat aplikasi ditutup, widget, dan izin.
2. **Pengujian tertutup (closed testing)** — bila diwajibkan akun
   pribadi baru, jalankan sesuai syarat jumlah penguji/durasi di
   Play Console. Kumpulkan masukan lewat kanal yang disiapkan
   pemilik (mis. email kontak).
3. **Pengujian terbuka (open testing)** — opsional, bila ingin umpan
   balik publik sebelum produksi.
4. **Produksi bertahap (staged rollout)** — mulai persentase kecil
   (mis. 10–20%), pantau laporan crash/ANR di Play Console
   (Android vitals), lalu naikkan bertahap. Siapkan catatan rilis
   Bahasa Indonesia yang jujur untuk tiap versi.
5. Di setiap tahap: lengkapi **Kebijakan aplikasi (App content)**
   di Play Console — kebijakan privasi (URL publik, bagian 10),
   keamanan data (bagian 4), deklarasi izin alarm eksak dan
   foreground service (bagian 5), target audiens & konten,
   deklarasi iklan (tidak ada iklan), dan kuesioner rating konten
   (IARC). Rating dan target audiens harus dijawab sesuai isi
   aplikasi sebenarnya; jangan menargetkan anak-anak kecuali
   memang disiapkan memenuhi kebijakan Families.

---

## 2. Draf listing toko

### 2.1 Nama aplikasi (maks. 30 karakter)

> Qiblatku: Jadwal Sholat Kiblat

Jumlah: **30 karakter**.

### 2.2 Deskripsi pendek (maks. 80 karakter)

> Jadwal sholat & arah kiblat offline, adzan otomatis, do'a, dzikir, Al-Qur'an.

Jumlah: **77 karakter** (termasuk spasi dan tanda baca), di bawah
batas 80 karakter Play Store.

### 2.3 Deskripsi panjang (draf)

> **Qiblatku — pendamping sholat harian yang ringan dan offline.**
>
> Qiblatku membantu Anda menjaga sholat tepat waktu tanpa akun,
> tanpa iklan, dan tanpa pelacakan. Jadwal sholat dan arah kiblat
> dihitung langsung di perangkat Anda, jadi fitur inti tetap
> bekerja tanpa internet — cocok untuk HP kecil dan kelas bawah.
>
> **Jadwal sholat & adzan otomatis**
> - Jadwal hari ini, besok, dan sebulan penuh, termasuk Syuruq.
> - Metode perhitungan Kemenag RI sebagai awal, dengan pilihan
>   MWL, ISNA, Mesir, Makkah, sudut kustom, mazhab Ashar, dan
>   penyesuaian ihtiyath per sholat.
> - Adzan otomatis berbunyi meski aplikasi ditutup, dengan pilihan
>   suara muadzin berlisensi bebas atau berkas audio Anda sendiri.
> - Pengingat sebelum adzan dan hitung mundur iqamah per sholat.
> - Widget layar utama berilustrasi pagi/siang/sore/malam.
>
> **Arah kiblat**
> - Kompas kiblat mengikuti sensor perangkat, lengkap dengan
>   bearing dan jarak ke Ka'bah.
>
> **Ibadah harian**
> - Tracker sholat dengan kalender, rentetan hari lengkap, dan
>   catatan qadha — tersimpan lokal di perangkat.
> - 35 do'a harian dengan teks Arab, transliterasi, terjemahan,
>   dan rujukan.
> - Dzikir/tasbih digital, termasuk rangkaian setelah sholat.
> - Al-Qur'an offline 114 surah dengan terjemahan Bahasa Indonesia,
>   penanda ayat, dan terakhir dibaca.
> - Asmaul Husna, ayat dan hadits harian, kalender Hijriah, dan
>   pengingat puasa sunnah.
> - Mode Ramadhan: imsak, hitung mundur berbuka, pengingat sahur
>   dan berbuka, tracker puasa dan tarawih, catatan qadha puasa.
> - Kalkulator zakat penghasilan, tabungan/emas, dan fitrah dengan
>   rumus dan nisab terbuka (perkiraan bantu hitung, bukan fatwa).
> - Catatan ibadah pribadi.
>
> **Pribadi dan ringan**
> - Tanpa akun, tanpa iklan, tanpa analitik, tanpa penjualan data.
> - Data lokasi, tracker, dan catatan tersimpan di perangkat Anda.
>   Nama tempat dicari lewat layanan geocoder perangkat, yang dapat
>   mengirim koordinat ke layanan tersebut (lihat kebijakan privasi).
> - Banyak lokasi tersimpan untuk di rumah dan perjalanan, tema
>   gelap, ukuran huruf dapat diperbesar, dan cadangan data ke
>   berkas atas tindakan Anda sendiri.
>
> Catatan: tanggal Hijriah dan jadwal adalah hasil perhitungan dan
> dapat berbeda dari penetapan resmi pemerintah/ormas. Bila aplikasi
> dihentikan paksa (force stop) atau HP mati, adzan tidak dapat
> berbunyi sampai aplikasi dibuka lagi — batasan Android untuk
> semua aplikasi. Bebaskan Qiblatku dari pembatasan hemat baterai
> agar alarm adzan tepat waktu.

Catatan sebelum memakai draf ini:

- Daftar fitur di atas sudah disesuaikan dengan build v1.0.0 final
  (termasuk mode Ramadhan dan kalkulator zakat). Bila build yang
  diunggah berubah, sesuaikan lagi; jangan mengklaim fitur yang
  belum ada.
- Jangan memakai kata kunci berulang berlebihan (keyword stuffing)
  dan jangan menyebut merek/aplikasi lain; itu melanggar kebijakan
  metadata Play.
- Kategori yang disarankan: **Gaya Hidup** (Lifestyle). Tag dan
  email kontak diisi pemilik.

### 2.4 Aset grafis

- Ikon toko 512×512: `assets/play-store/icon-512.png`
  (dari ikon Qiblatku yang ada: kubah masjid teal, kompas emas,
  bulan sabit, latar krem).
- Grafis fitur 1024×500: `assets/play-store/feature-graphic-1024x500.png`
  (ilustrasi masjid berkubah teal pagi hari, teks "Qiblatku" dan
  "Jadwal Sholat & Arah Kiblat", tanpa emoji, komposisi simetris).
- Tangkapan layar telepon: **belum ada** — wajib dari perangkat
  asli (lihat bagian 10). Play mewajibkan minimal 2 tangkapan layar
  telepon; siapkan 4–8 layar utama (Beranda, Kiblat, Jadwal,
  Tracker, Al-Qur'an, Pengaturan izin) pada perangkat nyata, bukan
  mockup/pratinjau 320dp di repo. Periksa tidak ada data pribadi
  (koordinat rumah, catatan) yang ikut tampil.

---

## 3. Izin aplikasi dan alasannya

Izin di `AndroidManifest.xml` saat dokumen ini ditulis:

| Izin | Alasan | Keterangan |
|---|---|---|
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Koordinat untuk jadwal sholat dan arah kiblat yang akurat | Opsional; aplikasi jalan dengan lokasi manual/demo. Diminta saat tombol GPS ditekan |
| `POST_NOTIFICATIONS` | Notifikasi adzan, pengingat, iqamah | Android 13+; tanpa izin, notifikasi tidak tampil |
| `SCHEDULE_EXACT_ALARM` | Alarm adzan/pengingat/iqamah tepat pada menitnya | Lihat justifikasi bagian 5.1; ada cadangan alarm tidak-eksak bila ditolak |
| `RECEIVE_BOOT_COMPLETED` | Menjadwalkan ulang alarm setelah HP restart, jam/zona berubah, aplikasi diperbarui | Tanpa ini adzan hilang setelah restart |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Memutar adzan saat aplikasi ditutup | Lihat justifikasi bagian 5.2 |
| `WAKE_LOCK` | Menjaga perangkat bangun selama adzan diputar | Hanya selama pemutaran |
| `VIBRATE` | Getar pengingat/iqamah/dzikir | Dapat dimatikan pengguna |

Tidak ada izin internet yang dideklarasikan aplikasi. Satu-satunya
jalur jaringan yang mungkin terjadi adalah layanan geocoder
perangkat (bagian 4) — itu layanan sistem Android/OEM, bukan
server Qiblatku.

---

## 4. Draf jawaban formulir Keamanan Data (Data safety)

Jawaban di bawah disusun jujur dari perilaku aplikasi. Istilah
"dikumpulkan" (collected) dan "dibagikan" (shared) mengikuti
definisi Play: data yang **keluar dari perangkat**. Periksa ulang
definisi dan pilihan yang tampil di Play Console saat mengisi,
karena formulirnya dapat berubah.

### 4.1 Ringkasan jawaban

- **Apakah aplikasi mengumpulkan atau membagikan data pengguna?**
  Ya — terbatas pada lokasi untuk nama tempat (lihat 4.2). Selain
  itu tidak ada data yang keluar dari perangkat atas inisiatif
  aplikasi.
- **Apakah semua data yang dikumpulkan dienkripsi saat transit?**
  Qiblatku tidak punya server dan tidak mengirim data ke server
  sendiri. Koordinat yang diteruskan ke layanan geocoder perangkat
  ditransmisikan oleh layanan sistem Android/OEM tersebut; jalur
  dan enkripsinya dikendalikan penyedia layanan geocoder, bukan
  Qiblatku. Jawab sesuai pilihan formulir dan jangan mengklaim
  enkripsi yang tidak dikendalikan aplikasi.
- **Apakah pengguna dapat meminta penghapusan data?** Data yang
  disimpan Qiblatku ada di perangkat dan dapat dihapus pengguna
  sendiri dengan menghapus data aplikasi atau uninstall (lihat
  kebijakan privasi). Tidak ada akun dan tidak ada data di server
  pengembang yang perlu dihapus lewat permintaan. Isi kolom URL
  penghapusan data hanya bila Play mewajibkannya untuk kategori
  data yang dideklarasikan, dan arahkan ke halaman kebijakan
  privasi yang menjelaskan cara menghapus data di perangkat.

### 4.2 Jenis data: Lokasi persis (precise location)

- **Dikumpulkan:** Ya, dalam arti sempit Play — koordinat dapat
  keluar dari perangkat saat nama tempat dicari.
- **Dibagikan:** Ya — koordinat diteruskan ke **layanan geocoder
  perangkat** (layanan sistem Android/OEM, mis. penyedia geocoder
  bawaan perangkat) untuk mengubah koordinat menjadi nama tempat
  (kecamatan/kota/provinsi). Qiblatku tidak menerima, menyimpan di
  server, atau menjual data ini; tidak ada server Qiblatku.
- **Tujuan:** Fungsi aplikasi (app functionality) — menampilkan
  nama tempat lokasi jadwal/kiblat. Bukan untuk iklan, analitik,
  pemasaran, atau pelacakan.
- **Wajib atau opsional:** Opsional. Pengguna dapat menolak izin
  lokasi dan memakai koordinat manual atau lokasi demo; perhitungan
  jadwal/kiblat sendiri berjalan offline di perangkat. Catatan
  jujur: pencarian nama tempat berjalan otomatis untuk koordinat
  yang sedang aktif (GPS maupun manual) bila geocoder perangkat
  tersedia; bila offline/gagal, aplikasi menampilkan koordinat saja.
- **Diproses sementara (ephemeral):** Jangan centang kecuali sudah
  diverifikasi terhadap definisi Play dan perilaku layanan geocoder
  perangkat — Qiblatku menyimpan **hasil nama tempat dan koordinat
  lokasi tersimpan di perangkat** agar jadwal/alarm bekerja, jadi
  klaim ephemeral untuk keseluruhan pemrosesan lokasi tidak tepat.
- **Lokasi perkiraan (approximate):** Koordinat GPS/manual yang
  dipakai adalah koordinat persis; deklarasikan lokasi persis.
  Jangan mendeklarasikan keduanya tanpa alasan.

### 4.3 Data yang TIDAK dikumpulkan/dibagikan

Nyatakan tidak dikumpulkan dan tidak dibagikan untuk kategori
berikut, karena semuanya hanya diproses dan disimpan di perangkat:

- Data ibadah: tracker sholat, qadha, tracker puasa/tarawih
  Ramadhan, catatan, favorit/terakhir
  do'a, riwayat dzikir, penanda/terakhir baca Al-Qur'an, pengaturan
  metode/tema/muadzin, dan lokasi tersimpan (selain penerusan
  koordinat ke geocoder di 4.2).
- Informasi pribadi (nama, email, nomor telepon): tidak ada akun,
  tidak diminta.
- Informasi keuangan, kesehatan, pesan, foto/video, berkas, kontak,
  kalender, aktivitas aplikasi, riwayat penelusuran, ID perangkat
  atau ID iklan: tidak diakses untuk dikirim ke mana pun. Berkas
  audio pilihan pengguna hanya dibaca dari perangkat untuk diputar
  sebagai adzan dan tidak diunggah.
- **Cadangan (backup) ekspor/impor** hanya terjadi atas tindakan
  pengguna lewat pemilih berkas/bagikan Android; aplikasi tidak
  mengunggah cadangan. Ini bukan pengumpulan data oleh pengembang.
- **Tidak ada iklan, analitik, SDK pelacakan, atau penjualan data.**
  Bila kelak laporan crash ditambahkan, PRD mensyaratkan opt-in dan
  tanpa data pribadi — dan formulir ini serta kebijakan privasi
  wajib diperbarui sebelum versi itu dirilis.
- Catatan cadangan sistem: manifest saat ini mengizinkan Android
  Auto Backup (`allowBackup=true`). Bila aktif di perangkat, sistem
  Android/Google dapat mencadangkan data aplikasi ke akun Google
  pengguna sesuai pengaturan perangkat; Qiblatku tidak mengakses
  cadangan itu. Sebelum rilis, putuskan apakah perilaku ini
  dipertahankan, dan pastikan jawaban formulir serta kebijakan
  privasi tetap konsisten dengan keputusan itu.

---

## 5. Deklarasi izin khusus

Play mewajibkan deklarasi dan justifikasi untuk izin tertentu.
Draf di bawah siap ditempel (Bahasa Indonesia dan versi Inggris
singkat, karena peninjau Play dapat berbahasa Inggris). Sesuaikan
dengan kolom yang tampil di Play Console dan sertakan video
demonstrasi bila diminta.

### 5.1 Alarm eksak (`SCHEDULE_EXACT_ALARM`)

Justifikasi (Indonesia):

> Qiblatku adalah aplikasi jadwal sholat. Fungsi inti yang
> dijanjikan kepada pengguna adalah adzan yang berbunyi tepat pada
> waktu sholat, termasuk saat aplikasi ditutup. Waktu sholat
> berubah setiap hari mengikuti perhitungan astronomi dan lokasi,
> dan keterlambatan beberapa menit membuat adzan kehilangan
> maknanya. Karena itu aplikasi menjadwalkan alarm eksak
> (AlarmManager) untuk lima waktu sholat, pengingat sebelum adzan,
> dan penanda iqamah yang dipilih pengguna. Alarm hanya dijadwalkan
> untuk waktu-waktu tersebut, dijadwalkan ulang setelah boot/
> perubahan jam/lokasi, dan pengguna dapat mematikan adzan per
> sholat atau seluruhnya. Bila izin ditolak, aplikasi memakai alarm
> tidak-eksak sebagai cadangan dan menjelaskan risikonya di dalam
> aplikasi.

Justification (English, short):

> Qiblatku is a prayer-times app whose core, user-facing function is
> playing the adhan exactly at each prayer time, even when the app
> is closed. Prayer times change daily by astronomical calculation
> and location, and a delay of several minutes defeats the purpose.
> Exact alarms are used only for the five daily prayers and the
> user-configured pre-adhan reminders and iqamah markers; users can
> disable them per prayer or entirely, and the app falls back to
> inexact alarms if the permission is denied.

Periksa kebijakan alarm eksak terbaru sebelum rilis: Google
membatasi `SCHEDULE_EXACT_ALARM` untuk kasus penggunaan inti
seperti alarm/jadwal yang peka waktu; aplikasi kalender/alarm
adzan termasuk pola yang diakui, tetapi deklarasi tetap dinilai
peninjau. Jangan memakai `USE_EXACT_ALARM` kecuali memenuhi syarat
kebijakannya (izin itu untuk aplikasi alarm/kalender inti tertentu)
— keputusan itu harus ditinjau ulang secara sadar, bukan diganti
diam-diam.

### 5.2 Foreground service `mediaPlayback`

Justifikasi (Indonesia):

> Saat waktu sholat tiba, Qiblatku memutar rekaman adzan (audio)
> yang dipilih pengguna, termasuk saat aplikasi ditutup. Pemutaran
> dilakukan foreground service bertipe mediaPlayback dengan
> notifikasi yang terlihat (nama sholat dan tombol Berhenti),
> memakai aliran audio alarm agar terdengar. Service hanya berjalan
> selama adzan diputar lalu berhenti; tidak ada pemutaran latar
> belakang lain, tidak ada perekaman, dan tidak ada data yang
> dikirim. Pengguna dapat mematikan adzan per sholat atau
> seluruhnya di Pengaturan.

Justification (English, short):

> At each prayer time Qiblatku plays the user-selected adhan audio,
> including when the app is closed. Playback runs in a mediaPlayback
> foreground service with a visible notification (prayer name and a
> Stop button) and stops when playback ends. There is no other
> background playback, no recording, and no data transmission.

Siapkan video demonstrasi singkat bila Play Console memintanya:
atur uji adzan, tutup aplikasi, tunjukkan notifikasi dan bunyi
adzan, lalu tombol Berhenti.

---

## 6. Peringatan lisensi sebelum rilis publik

Rincian lengkap ada di `CREDITS.md`; ringkasan yang menentukan
keputusan rilis:

1. **Terjemahan Al-Qur'an Kementerian Agama RI via Tanzil — hanya
   non-komersial.** Ketentuan Tanzil untuk terjemahan: penggunaan
   komersial memerlukan izin penerjemah/penerbit. Selama Qiblatku
   gratis, tanpa iklan, tanpa pembelian dalam aplikasi, dan tanpa
   monetisasi lain, pemakaian saat ini sesuai ketentuan itu.
   **Bila Qiblatku akan dikomersialkan dalam bentuk apa pun**
   (berbayar, iklan, langganan, donasi yang terkait aplikasi —
   tafsirkan secara hati-hati), terjemahan ini **harus diganti**
   dengan terjemahan berlisensi yang mengizinkan komersial **atau**
   izin tertulisnya diminta terlebih dahulu. Keputusan
   komersial/non-komersial adalah keputusan pemilik (bagian 10) dan
   harus diambil sebelum listing dibuat berbayar/beriklan.
2. **Teks Arab Al-Qur'an Tanzil Uthmani v1.1 — CC BY 3.0, verbatim.**
   Teks tidak boleh diubah; atribusi Tanzil Project dengan tautan
   ke https://tanzil.net dan blok pemberitahuan hak cipta wajib
   dipertahankan (berkas aset saat ini salinan apa adanya termasuk
   blok pemberitahuannya). Jangan mengedit berkas teks Arab untuk
   alasan apa pun tanpa meninjau syarat ini.
3. **Metadata surah Tanzil — CC BY.** Atribusi dipertahankan di
   `CREDITS.md` dan layar kredit aplikasi.
4. **Audio muadzin — CC0 / CC BY / CC BY-SA dari Wikimedia
   Commons.** Empat rekaman: Aaqib Azeez (CC0), Beautiful Adhan
   (CC0), Azan oleh Andrewler (**CC BY-SA 4.0** — berkas hasil
   konversi mono/penyesuaian volume dibagikan dengan lisensi yang
   sama), dan Masjid Nabawi oleh ejaz215 (**CC BY 3.0**). Atribusi
   pengunggah/perekam, judul asli, sumber, dan lisensi wajib tetap
   tampil di `CREDITS.md` dan layar kredit aplikasi. Jangan
   menambahkan rekaman muadzin terkenal dari agregator yang haknya
   tidak jelas.
5. **Do'a dan dzikir:** teks Arab klasik dari Al-Qur'an/hadits
   dengan rujukan per do'a; **transliterasi dan terjemahan ditulis
   sendiri** untuk Qiblatku, tidak menyalin kompilasi berhak cipta.
   Hal yang sama untuk arti Asmaul Husna dan terjemahan hadits
   harian. Pertahankan pendekatan ini untuk konten baru.
6. **Ikon antarmuka Lucide — lisensi ISC** (sebagian turunan Feather
   berlisensi MIT). Berkas lisensi ada di `assets/icons/lucide/`;
   pertahankan pemberitahuan lisensinya.
7. **Ikon, logo, dan ilustrasi** dibuat khusus untuk proyek ini;
   antarmuka terinspirasi gaya referensi pengguna tetapi aset dan
   kode orisinal. Aset toko di `assets/play-store/` turunan aset
   tersebut.

Sebelum submit, periksa layar kredit di dalam aplikasi benar-benar
menampilkan atribusi poin 2–6, bukan hanya `CREDITS.md` di repo.

---

## 7. Matriks pengujian perangkat kecil dan Android lama

Uji pada perangkat asli sejauh mungkin; emulator melengkapi untuk
API yang tidak tersedia. Catat hasil per sel (lolos/gagal + tangkapan
layar) sebelum menyatakan siap rilis. Lebar layar diuji pada
320dp, 360dp, dan 412dp (pengaturan lebar terkecil/`wm density`
atau perangkat yang sesuai), tema terang dan gelap, serta skala
huruf besar.

| Area uji | API 26 (Android 8) | API 29 (Android 10) | API 31 (Android 12) | API 34 (Android 14) |
|---|---|---|---|---|
| Instalasi bersih + buka pertama | Wajib | Wajib | Wajib | Wajib |
| Lebar 320/360/412dp, terang & gelap, huruf besar | 320dp prioritas | 360dp | 360dp | 320 + 412dp |
| GPS + nama tempat (geocoder) + koordinat manual | Wajib | Wajib | Wajib | Wajib |
| Adzan saat aplikasi ditutup (uji adzan 1 menit) | Wajib | Wajib | Wajib (izin alarm eksak manual) | Wajib (izin notifikasi + alarm eksak) |
| Pengingat, iqamah, pengingat puasa/tracker | Wajib | Sampel | Sampel | Wajib |
| Restart HP → alarm terjadwal ulang | Wajib | — | Wajib | Wajib |
| Widget kecil & jadwal ditambah + diperbarui | Wajib | Wajib | Wajib | Wajib |
| Al-Qur'an/do'a teks Arab RTL, tema gelap baca | Wajib | Sampel | Sampel | Wajib |
| Cadangan ekspor/impor lewat pemilih berkas | Sampel | Wajib | Sampel | Wajib |
| Pembaruan dari versi sebelumnya (data utuh) | Wajib | — | Wajib | Wajib |

Dimensi tambahan di luar tabel API:

- **Launcher berbeda untuk widget:** launcher bawaan Pixel/AOSP,
  Samsung One UI, Xiaomi MIUI/HyperOS, Oppo/ColorOS, Vivo/Funtouch
  (sejauh perangkat tersedia). Periksa widget bisa ditambahkan dari
  menu launcher dan dari tombol Widget Kecil/Widget Jadwal di
  Pengaturan, ilustrasi pagi/siang/sore/malam tampil, teks tidak
  terpotong pada ukuran minimum (110×110dp dan 250×110dp), dan
  ketuk widget membuka layar yang benar. Ingat pelajaran v0.4:
  layout widget hanya boleh memakai kelas yang didukung
  RemoteViews.
- **Hemat baterai OEM agresif:** uji di Xiaomi, Oppo, Vivo, Samsung
  dengan pembatasan baterai bawaan, lalu dengan Qiblatku
  dibebaskan dari pembatasan. Adzan/pengingat/iqamah harus berbunyi
  tepat waktu dalam keadaan yang dijanjikan panduan izin aplikasi;
  catat merek/model dan pengaturan yang dibutuhkan.
- **Force stop:** hentikan paksa aplikasi dari Pengaturan HP, lalu
  lewati satu waktu uji — adzan memang **tidak** berbunyi (batasan
  Android). Periksa aplikasi menjelaskan hal ini dengan jujur dan
  alarm kembali normal setelah aplikasi dibuka lagi. Uji juga:
  HP mati saat waktu sholat, mode senyap/Jangan Ganggu, jam dan
  zona waktu diubah, lokasi diganti, dan metode perhitungan diganti
  (tidak ada alarm ganda/sisa).
- **Layar kecil pengguna:** satu perangkat kecil asli (kelas
  320–360dp) wajib jadi acuan akhir tampilan; pratinjau mockup di
  repo tidak menggantikan tangkapan layar perangkat.

---

## 8. Dukungan multi-ABI (armeabi-v7a) — sudah dikerjakan

Kondisi v1.0.0: APK memuat **arm64-v8a dan armeabi-v7a**. Inti Rust
dikompilasi untuk `aarch64-linux-android` dan
`armv7-linux-androideabi` (cargo-ndk, platform 26), simbol JNI
terverifikasi di kedua `.so`, `abiFilters` Gradle memuat kedua ABI,
dan jalur manual mengemas keduanya. Yang belum teruji adalah
memuat `.so` armeabi-v7a di perangkat/emulator 32-bit asli.
Langkah reproduksinya:

1. Tambahkan target Rust 32-bit ARM:

   ```bash
   rustup target add armv7-linux-androideabi
   # arm64 yang sudah ada: aarch64-linux-android
   ```

2. Kompilasi inti Rust untuk kedua ABI dengan cargo-ndk, keluaran
   ke `jniLibs` per ABI:

   ```bash
   cargo ndk -t arm64-v8a -t armeabi-v7a \
     -o app/src/main/jniLibs build --release
   # hasil: jniLibs/arm64-v8a/libqiblatku_core.so
   #        jniLibs/armeabi-v7a/libqiblatku_core.so
   ```

   (Nama berkas `.so` mengikuti nama crate inti Rust yang ada;
   periksa skrip build saat mengerjakan.)
3. Nyatakan ABI di Gradle. Untuk **App Bundle**, cukup batasi ABI
   yang dibundel; Play mengirim hanya `.so` sesuai perangkat
   pengguna, jadi ukuran unduhan per perangkat tetap ramping:

   ```groovy
   android {
       defaultConfig {
           ndk {
               abiFilters 'arm64-v8a', 'armeabi-v7a'
           }
       }
       bundle {
           abi { enableSplit = true }
       }
   }
   ```

   Alternatif untuk APK langsung (di luar Play): `splits { abi {
   ... } }` menghasilkan APK per ABI dengan versionCode berbeda.
   Untuk Play, App Bundle lebih disarankan daripada splits APK.
4. Periksa tidak ada kode 64-bit-saja di inti Rust (mis. asumsi
   ukuran pointer/`usize` pada antarmuka JNI) dan unit test Rust
   tetap lolos; uji `.so` armeabi-v7a benar-benar termuat di
   perangkat/emulator 32-bit (jadwal dan kiblat tampil, bukan
   hanya aplikasi terbuka).
5. Opsional hanya untuk emulator pengembang: `x86_64`. Jangan
   membundel x86/x86_64 ke rilis produksi tanpa alasan; itu
   membesarkan bundle tanpa pengguna nyata.
6. Setelah AAB multi-ABI diunggah, periksa di Play Console →
   App bundle explorer bahwa kedua ABI terdaftar dan perangkat
   armeabi-v7a tidak lagi tersisih dari katalog perangkat.

Untuk AAB, Play mengirim hanya `.so` sesuai perangkat, jadi
ukuran unduhan per perangkat tetap ramping meski APK langsung
memuat kedua ABI.

---

## 9. Daftar periksa sebelum submit

- [ ] Build `bundleRelease` (AAB) bertanda tangan upload key rilis,
      versionCode naik, target API memenuhi syarat Play saat submit.
- [ ] Uji internal lewat Play (bukan hanya sideload): instalasi
      bersih, pembaruan, adzan tertutup, widget, izin.
- [ ] Matriks bagian 7 dijalankan dan hasilnya dicatat, termasuk
      launcher berbeda, hemat baterai OEM, dan force stop.
- [ ] Listing: nama, deskripsi pendek 77 karakter, deskripsi panjang
      sesuai fitur build final, ikon 512, grafis fitur 1024×500,
      tangkapan layar perangkat asli.
- [ ] URL kebijakan privasi publik aktif dan isinya sama dengan
      `docs/PRIVACY.md` final (penanda `[ISI: ...]` sudah diganti).
- [ ] Formulir keamanan data sesuai bagian 4; deklarasi alarm eksak
      dan foreground service sesuai bagian 5 (video demo bila diminta).
- [ ] Layar kredit aplikasi menampilkan atribusi lisensi bagian 6.
- [ ] Keputusan komersial/non-komersial sudah diambil dan konsisten
      dengan lisensi terjemahan Kemenag.
- [ ] Email kontak pengembang aktif dan dipantau untuk laporan
      pengguna/peninjau.

---

## 10. Sisa yang membutuhkan pemilik produk

Hal-hal berikut tidak bisa diselesaikan dari repo dan menunggu
pemilik:

1. **Akun pengembang Google Play** — pendaftaran, biaya, verifikasi
   identitas, nama pengembang tampil, dan penyelesaian syarat
   pengujian tertutup akun baru bila berlaku.
2. **Kunci rilis (upload keystore)** — kunci rilis Qiblatku sudah
   dibuat dan disimpan di luar repo beserta berkas kredensialnya
   (izin berkas 600; lokasi dan sidik jari sertifikat dicatat di
   README/PRD, kata sandi tidak pernah ditulis di repo/dokumen).
   Pemilik tetap wajib membuat cadangan terenkripsi keystore +
   kredensial di tempat aman miliknya: kehilangan kunci/kata sandi
   berarti aplikasi yang sama tidak bisa diperbarui lagi. Untuk
   Play, kunci ini dipakai sebagai upload key dengan Play App
   Signing.
3. **Keputusan komersial dan terjemahan Al-Qur'an** — tetap gratis
   tanpa iklan/pembayaran (terjemahan Kemenag via Tanzil boleh
   dipakai non-komersial), atau komersial (wajib ganti terjemahan
   atau minta izin tertulis dulu). Keputusan ini menentukan
   pengaturan harga/iklan di Play Console.
4. **URL kebijakan privasi publik** — `docs/PRIVACY.md` harus
   diterbitkan di URL publik yang stabil (mis. halaman web pemilik
   atau repositori publik) dan penanda `[ISI: nama/email kontak
   pemilik]` serta `[ISI: tanggal berlaku]` diganti isi sebenarnya
   sebelum URL dimasukkan ke Play Console.
5. **Tangkapan layar perangkat asli** — minimal 2, disarankan 4–8
   layar utama dari HP nyata (termasuk HP kecil), tanpa data pribadi
   yang terlihat.
6. Keputusan pendukung: nama tampil pengembang, email kontak
   publik, dan negara/wilayah distribusi awal.
