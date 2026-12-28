# Qiblatku v2.1.3

Permintaan pemilik: highlight saat murottal dibuat kata per
kata, agar bacaan mudah diikuti pemula dan anak-anak.

## Yang ditambah

- **Sorotan kata per kata saat murottal.** Kata yang sedang
  dibaca tersorot lembut dan bergerak mengikuti bacaan qari,
  di dalam kalimat ayat yang tetap utuh menyambung dari
  kanan. Sorotan hanya membantu: huruf tidak dipecah, batas
  sorotan selalu di spasi, dan tidak ada kotak yang memotong
  ayat. Basmalah pembuka ikut tersorot kata per kata tanpa
  menjadi ayat bernomor.
- **Data waktu kata asli.** Sorotan memakai data waktu kata
  dari MP3Quran, sumber yang sama dengan audio murottal dan
  data waktu ayatnya, untuk kedua qari: Mishary Rashid
  Alafasy dan Mahmoud Khalil Al-Husary (termasuk Murottal
  anak-anak). Kata yang diulang qari akan disorot lagi saat
  diulang. Waktu kata itu dibuat otomatis oleh sumbernya
  sehingga bisa sedikit meleset; keterangan itu tampil jujur
  di panel murottal.
- **Perkiraan bila data asli tidak ada.** Bila data waktu
  kata belum dapat dimuat, sorotan diperkirakan dari lama
  ayat dibagi menurut panjang kata, dan panel murottal
  menyatakannya sebagai perkiraan, bukan kata pasti.
- **Saklar Sorotan kata saat murottal** di panel murottal,
  bawaan menyala dan bisa dimatikan. Jeda membekukan
  sorotan di kata terakhir, lanjut meneruskannya, tempo
  0,75x sampai 1,5x tetap sinkron, dan pada ayat panjang
  layar mengikuti baris kata yang sedang dibaca tanpa
  melawan guliran pengguna.
- Data waktu kata ikut tersimpan saat surah diunduh, jadi
  sorotan kata tetap jalan saat didengar tanpa internet,
  dan ikut terhapus bila unduhan dihapus.

## Yang tidak berubah

Kalimat ayat tetap utuh menyambung, warna tajwid per kata
utuh, teks mushaf Tanzil verbatim, basmalah kepala surah
bukan ayat, Arab dari kanan dengan jarak baris rapat,
tombol kembali mengikuti riwayat, murottal tetap di ayat
dengan jeda/berhenti per ayat, penanda, terakhir dibaca,
kemajuan tajwid, tema baca, mode Biasa/Pemula/Anak, dan
seluruh data lama tetap ada. Pasang menimpa v2.1.2 tanpa
menghapus data.

## Verifikasi

- 181 unit test Kotlin dan 10 unit test Rust lolos,
  termasuk 10 uji baru v2.1.3: parse data waktu kata asli (rapi dan rapat,
  basmalah ayat 0, isti'adzah dibuang), pemetaan posisi
  audio ke kata di awal/tengah/akhir ayat, jeda napas,
  kata diulang dan tumpang tindih idgham, rentang kata
  utuh berbatas spasi dengan tanda waqaf bukan kata,
  basmalah empat kata, dan perkiraan berbobot panjang kata
  untuk ayat pendek dan panjang.
- APK release versionCode 22, versionName 2.1.3,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.1.2), dan zipalign.
- Pratinjau 320dp terang/gelap layar baca dengan sorotan
  kata saat murottal diinspeksi visual
  (`assets/branding/qiblatku-preview-murottal-kata-v213-320dp*.png`):
  kata aktif tersorot lembut, kalimat ayat utuh dari kanan.
- Belum teruji di HP pemilik: ketepatan sorotan kata
  terhadap bunyi bacaan kedua qari di POCO M3.
