# Qiblatku v2.2.0

Redesign draf untuk dinilai pemilik, setelah laporan jujur
UI bikin pusing dan widget kosong kurang menarik. Tangkapan
layar pemilik menunjukkan layar An-Nisa' penuh tumpukan kartu
sebelum ayat terlihat.

## Yang berubah

- **Ayat langsung terlihat** di layar baca Al-Qur'an.
  Kepala surah ringkas satu strip berisi nama Arab,
  basmalah pembuka, dan rentang ayat.
- **Satu tombol Atur bacaan** membuka lembar bawah senada
  Qiblatku: arti ayat tampil, warna tajwid dan legendanya,
  sorotan kata saat murottal, huruf Arab, dan tema baca.
- **Murottal bilah putar ringkas** menempel bawah di atas
  navigasi: putar/jeda besar, ayat sekarang, qari sekarang,
  tombol Rincian. Kontrol per ayat tetap di kartu ayat.
- **Rincian murottal halaman sendiri**: pilih qari termasuk
  Sa'ad Al-Ghamidi berirama jiharkah, murottal anak-anak,
  tempo, ulang ayat, sorotan kata, dan unduhan offline.
  Tombol kembali dari rincian mengikuti halaman sebelumnya.
- Belajar diberi judul bagian Pilih belajar. Beranda dan
  Pengaturan sudah berkelompok dan dipertahankan.
- **Widget tidak kosong lagi**: ilustrasi masjid besar per
  ukuran widget pagi/siang/sore/malam/Ramadhan, sholat
  berikutnya besar, jam, hitung mundur, nama tempat, lima
  waktu pada widget jadwal, tombol Kiblat emas. Akar
  masalah sebelumnya: ilustrasi lama masjidnya kecil di
  kanan dengan langit kosong lebar, dan potongan persegi
  widget kecil memotong masjidnya sehingga tersisa langit.

## Yang tidak berubah

Kalimat ayat tetap utuh menyambung dari kanan, warna tajwid
per kata utuh, sorotan kata per kata, alert tajwid
menyertakan potongan ayat, penanda, terakhir dibaca,
kemajuan tajwid, tema baca, mode Biasa/Pemula/Anak, dan
seluruh data lama tetap ada. Pasang menimpa v2.1.4 tanpa
menghapus data.

## Verifikasi

- 189 unit test Kotlin dan 10 unit test Rust lolos,
  termasuk 3 uji baru v2.2: label bilah murottal bahasa
  awam, ayat bilah mengikuti yang diputar, varian ilustrasi
  widget per ukuran termasuk Ramadhan.
- APK release versionCode 24, versionName 2.2.0,
  debuggable=false, 7.149.137 byte, SHA-256
  `c02bcb6060c9424e360580c8c201ccc6fa7a070d8fa1b07233c608fbdabc91f6`,
  terverifikasi aapt2, apksigner skema v2+v3 sertifikat
  sama dengan v2.1.4, dan zipalign.
- Pratinjau 320dp terang/gelap layar baca baru, lembar Atur
  bacaan, rincian murottal, dan widget
  pagi/siang/sore/malam/Ramadhan diinspeksi visual
  (`assets/branding/qiblatku-preview-*-v220*.png`): ayat
  langsung terlihat, widget tidak kosong.
- Belum teruji di HP pemilik: tampilan akhir di POCO M3 dan
  widget di launcher pemilik. Ini draf redesign untuk
  dinilai pemilik.
