# Qiblatku v2.1.4

Permintaan pemilik: beberapa pilihan qari murottal,
termasuk yang berirama jiharkah.

## Yang ditambah

- **Enam pilihan qari murottal**, semuanya murattal Hafs
  lengkap 114 surah dari MP3Quran, sumber yang sama dengan
  audio dan data waktu ayat/kata yang sudah dipakai:
  Mishary Rashid Alafasy, Mahmoud Khalil Al-Husary,
  **Sa'ad Al-Ghamidi berirama jiharkah**, Abdulrahman
  As-Sudais, Muhammad Siddiq Al-Minshawi, dan Maher
  Al-Muaiqly.
- **Kartu qari bahasa awam** di panel murottal dan di
  Pengaturan (Tampilan dan bahasa): nama qari, irama bila
  terverifikasi, tempo bacaan pelan atau sedang, dan
  cocok untuk siapa, misalnya belajar tajwid dan anak,
  pemula dan hafalan, atau mendengar harian.
- Label irama hanya untuk yang terverifikasi sumbernya:
  modul Maqomat Learning (Soulful Quran) menyebut Syeikh
  Sa'ad Al-Ghamidi di antara imam yang sering membawakan
  irama jiharkah versi tempo cepat. Qari lain tidak
  dilabeli irama agar tidak menebak.
- **Sorotan ayat dan kata per kata tetap jalan** untuk
  semua qari karena data waktu ayat dan katanya tersedia
  di sumber yang sama. Pilihan qari tersimpan, unduhan
  offline terpisah per qari dan unduhan lama tidak hilang.
- Murottal anak-anak tetap jujur: suaranya qari dewasa
  Mahmoud Khalil Al-Husary tempo pelan berulang, bukan
  suara anak.

## Yang tidak berubah

Kalimat ayat tetap utuh menyambung, warna tajwid per kata
utuh, Arab dari kanan, alert tajwid menyertakan potongan
ayat, tombol kembali mengikuti riwayat, penanda, terakhir
dibaca, kemajuan tajwid, tema baca, mode
Biasa/Pemula/Anak, dan seluruh data lama tetap ada. Pasang
menimpa v2.1.3 tanpa menghapus data.

## Verifikasi

- 186 unit test Kotlin dan 10 unit test Rust lolos,
  termasuk 5 uji baru v2.1.4: qari lama tetap dan baru
  lengkap, jiharkah hanya yang terverifikasi, pilihan
  tersimpan dan cadangan aman, URL audio dan data waktu
  per qari, unduhan per qari tidak tercampur.
- Katalog MP3Quran API v4 diperiksa 28 Desember 2026:
  keempat qari baru lengkap 114 surah, data waktu ayat dan
  kata tersedia (contoh Al-Ikhlash terverifikasi).
- APK release versionCode 23, versionName 2.1.4,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.1.3), dan zipalign.
- Pratinjau 320dp terang/gelap pilihan qari diinspeksi
  visual (`assets/branding/qiblatku-preview-qari-v214-320dp*.png`).
- Belum teruji di HP pemilik: bunyi dan ketepatan sorotan
  kata qari baru di POCO M3.
