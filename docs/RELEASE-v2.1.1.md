# Qiblatku v2.1.1

Revisi penting Al-Qur'an dari pemilik: ayat selalu utuh,
tombol kembali mengikuti halaman sebelumnya, dan Murottal
anak-anak.

## Yang diperbaiki dan ditambah

- **Kalimat ayat utuh menyambung.** Walaupun warna tajwid
  menyala, kalimat Al-Qur'an tidak dipecah huruf demi huruf,
  termasuk mode Belajar, Pemula, dan Anak. Warna sekarang
  diterapkan pada **kata utuh** yang memuat hukumnya, tanpa
  kotak latar dan tanpa huruf tebal sebagian kata, sehingga
  bentuk huruf Arab tetap menyambung seperti mushaf. Highlight
  hanya membantu melihat kata yang memuat hukumnya; ketuk kata
  berwarna untuk penjelasan hukum di kata itu dan tautan
  pelajaran tajwid terkait. Contoh ayat di pelajaran tajwid
  juga disorot per kata utuh.
- **Ayat tidak kepotong kotak.** Kartu ayat menyesuaikan tinggi
  ayat, ayat panjang terbaca penuh, teks Arab tanpa batas
  baris dan tanpa pemenggalan kata, jarak baris minimum 1,9
  agar harakat dan tanda waqaf tidak terpotong.
- **Tombol kembali mengikuti riwayat.** Tombol kembali HP dan
  tombol kembali di aplikasi mengikuti halaman dan tab
  sebelumnya persis beserta konteksnya: dari mode Pemula
  kembali ke Pemula (bug lama melompat ke Al-Qur'an), dari
  Anak ke Anak, dari tajwid ke tajwid, dari kelompok
  pengaturan ke daftar pengaturan, dari halaman baca ke
  halaman baca sebelumnya.
- **Murottal anak-anak** di mode Pemula dan Anak serta panel
  murottal layar baca: bacaan pelan dan jelas untuk ditirukan
  anak, tempo diperlambat 0,75x, surah pendek diulang tiga
  kali, tombol dengar besar, layar tetap di ayat yang dibaca
  dengan jeda/berhenti per ayat. Jujur: belum ada sumber qari
  anak dengan ketentuan pakai yang jelas, jadi suaranya qari
  dewasa Mahmoud Khalil Al-Husary yang sudah berizin di
  aplikasi ini, bukan suara anak; keterangan itu tampil di
  aplikasi.

## Yang tidak berubah

Teks mushaf Tanzil verbatim, basmalah kepala surah bukan ayat,
penanda ayat, terakhir dibaca, kemajuan dan skor kuis tajwid,
tema baca, mode Biasa/Pemula/Anak, dan seluruh data lama tetap
ada. Pasang menimpa v2.1.0 tanpa menghapus data.

## Verifikasi

- 166 unit test Kotlin dan 10 unit test Rust lolos, termasuk
  7 uji baru v2.1.1: batas warna selalu di spasi/tepi teks
  (kata utuh, tidak tumpang tindih), perluasan sorotan contoh
  ke kata utuh, jarak baris minimum 1,9, kembali dari Pemula
  ke Pemula, kembali mengikuti tab dan halaman bersarang
  (pengaturan, tajwid, kuis), segarkan layar sama tidak
  dicatat, dan preset Murottal anak memakai qari berizin serta
  dinyatakan bukan suara anak.
- APK release versionCode 20, versionName 2.1.1,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.1.0), dan zipalign.
- Pratinjau 320dp terang/gelap ayat panjang utuh berwarna,
  mode Anak, dan mode Pemula dengan kartu Murottal anak-anak
  diinspeksi visual
  (`assets/branding/qiblatku-preview-*-v211-320dp*.png`):
  tidak ada ayat kepotong kotak dan huruf menyambung.
- Belum teruji di perangkat pengguna: tampilan ayat utuh,
  tombol kembali dari Pemula, dan Murottal anak-anak di
  POCO M3.

SHA-256 APK: 5755074cf452fe461a999cb5205acbe45a7ab18af4ee8531f473ad2a17058273
