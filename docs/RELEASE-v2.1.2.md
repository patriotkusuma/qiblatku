# Qiblatku v2.1.2

Revisi pemilik: alert informasi didesain ulang, alert tajwid
menyertakan potongan ayatnya, tulisan Arab dari kanan, dan
jarak antar baris tidak lagi terlalu tinggi.

## Yang diperbaiki dan ditambah

- **Alert informasi senada Qiblatku.** Semua alert aplikasi
  — informasi, pilihan, dan isian — kini memakai cangkang
  Qiblatku sendiri: kepala berikon lingkaran lembut, judul
  jelas, isi ringkas bahasa awam, tombol besar, terang/gelap
  mengikuti tema. Tidak ada lagi dialog bawaan Android yang
  terasa asing.
- **Alert tajwid menyertakan potongan ayatnya.** Ketika kata
  berwarna atau legenda warna ditekan, alert menampilkan
  potongan ayat yang ditekan, tampil utuh menyambung dari
  kanan dengan kata hukum berwarna, nama hukum bahasa awam,
  cara membaca langkah demi langkah, contoh lain dari
  pelajaran terkait, tombol **Dengar ayat ini** yang memutar
  di tempat tanpa pindah layar, dan tombol **Buka pelajaran
  tajwid**. Dari legenda, contoh ayat pelajaran terkait yang
  tampil beserta rujukannya.
- **Tulisan Arab selalu dari kanan.** Layar baca, contoh
  tajwid, do'a, dzikir, dan alert memakai arah
  kanan-ke-kiri dengan rata kanan fisik, sehingga awal
  kalimat, nomor ayat, dan tanda baca tidak melompat ke
  kiri mengikuti bahasa HP.
- **Jarak antar baris Arab dikurangi.** Bawaan kini 1,45
  (sebelumnya 1,9 yang terasa terlalu tinggi); pilihan di
  tema baca menjadi Rapat/Nyaman/Lega (1,45/1,65/1,85).
  Nilai lama pengguna dipetakan ke pilihan baru setara
  kelegaannya, dan harakat serta tanda waqaf tetap utuh.

## Yang tidak berubah

Kalimat ayat tetap utuh menyambung dengan highlight per kata
utuh, teks mushaf Tanzil verbatim, basmalah kepala surah
bukan ayat, tombol kembali mengikuti riwayat, penanda ayat,
terakhir dibaca, kemajuan dan skor kuis tajwid, tema baca,
mode Biasa/Pemula/Anak, dan seluruh data lama tetap ada.
Pasang menimpa v2.1.1 tanpa menghapus data.

## Verifikasi

- 171 unit test Kotlin dan 10 unit test Rust lolos, termasuk
  5 uji baru v2.1.2: potongan ayat pendek tampil seluruhnya,
  potongan ayat panjang per kata utuh di sekitar kata yang
  ditekan (termasuk di awal dan akhir ayat), jarak baris baru
  lebih rapat dan nilai lama dipetakan, serta cara membaca
  tiap kelompok hukum tersedia.
- APK release versionCode 21, versionName 2.1.2,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.1.1), dan zipalign.
  Tidak ada lagi AlertDialog bawaan di kode aplikasi.
- Pratinjau 320dp terang/gelap alert tajwid dengan potongan
  ayat, layar baca ayat panjang jarak rapat, dan do'a Arab
  rata kanan diinspeksi visual
  (`assets/branding/qiblatku-preview-*-v212-320dp*.png`):
  Arab mulai dari kanan dan jarak baris tidak berlebihan.
- Belum teruji di perangkat pengguna: alert tajwid, dengar
  ayat di alert, dan jarak baris baru di POCO M3.

SHA-256 APK: 18bd95d73f8b8299eb53ceb08df0e58a0bacc5263c1547596c149f6bc7a8109f
