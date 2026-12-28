# Qiblatku v2.1.0

Bagian Al-Qur'an dikembangkan agar lebih membantu pemula dan
anak-anak: warna tajwid, tema baca, dan mode Belajar
Biasa/Pemula/Anak.

## Yang baru

- **Warna tajwid** di layar baca Al-Qur'an: saklar
  **Warna tajwid: nyala/mati** mewarnai huruf menurut hukumnya —
  nun sakinah dan tanwin (izhar, idgham bigunnah/bilaghunnah,
  iqlab, ikhfa), mim sakinah (ikhfa syafawi, idgham mitslain,
  izhar syafawi), mad, qalqalah, tafkhim (huruf isti'la, ra,
  lam jalalah), dan tanda waqaf. Legenda **Arti warna tajwid**
  berbahasa awam tampil di atas daftar ayat; ketuk chip legenda
  atau huruf berwarna untuk penjelasan singkat dan tombol
  **Buka pelajaran tajwid** ke bab terkait.
- Pewarnaan hanya tampilan: teks mushaf Tanzil verbatim tidak
  diubah, harakat dan tanda waqaf utuh, basmalah kepala surah
  tetap bukan ayat. Hukum yang terbaca pasti dari tulisan yang
  ditandai; bacaan yang bergantung pada tempat berhenti atau
  konteks lisan (misalnya mad 'aridh saat waqaf, saktah, imalah)
  tidak diklaim pasti oleh warna ini dan keterangan itu tampil
  di penjelasan. Belajar terbaik tetap bersama guru/talaqqi.
- **Tema baca**: Bawaan aplikasi, Kertas krem, Hijau lembut,
  Biru malam, Kontras tinggi, dan Anak ceria, dengan pilihan
  ukuran huruf Arab, ukuran huruf arti (latin), dan jarak baris
  Arab. Pilihan tersimpan, ikut cadangan, dan berlaku di layar
  baca Al-Qur'an, rincian do'a, dan contoh ayat tajwid.
- **Mode Belajar Biasa/Pemula/Anak** di layar Belajar. Mode
  Biasa tetap seperti sebelumnya. Mode Pemula: langkah baca
  hari ini (baca 5 ayat, dengar murottal, satu pelajaran
  tajwid, baca arti), bintang capaian, surah pendek pilihan
  kartu besar, dan kenali huruf dan harakat bertahap yang
  terhubung ke pelajaran tajwid. Mode Anak: kartu besar
  berwarna, langkah lebih ringan, bintangku, surah pendekku
  dengan tombol dengar besar, dan huruf hijaiyah berkelompok
  empat huruf. Bahasa menyemangati, target ringan, tanpa emoji,
  tanpa peringkat. Memilih Pemula/Anak menyalakan warna tajwid
  sekali; tetap bisa dimatikan di layar baca.

## Yang tidak berubah

Penanda ayat, terakhir dibaca, kemajuan dan skor kuis tajwid,
pengaturan murottal, dan seluruh data lama tetap ada. Murottal
tetap di ayat yang diklik dengan tombol jeda/berhenti per ayat.
Mode biasa tetap tersedia untuk pengguna lama.

## Verifikasi

- 159 unit test Kotlin dan 10 unit test Rust lolos, termasuk
  13 uji baru v2.1: ikhfa, idgham bigunnah/bilaghunnah, izhar,
  iqlab, ikhfa syafawi, mad dan tafkhim, lam jalalah setelah
  kasrah tidak diwarnai tafkhim, qalqalah, basmalah kepala
  bukan ayat, rentang warna tidak tumpang tindih, tema baca,
  mode belajar dan bintang, dan setiap kelompok warna punya
  pelajaran tajwid terkait.
- APK release versionCode 19, versionName 2.1.0,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.0.4), dan zipalign.
- Pratinjau 320dp terang/gelap layar baca berwarna, legenda,
  dialog tema baca, mode Anak, dan mode Pemula diinspeksi
  visual (`assets/branding/qiblatku-preview-*-v210-320dp*.png`).
- Belum teruji di perangkat pengguna: ketuk huruf berwarna,
  tema baca, dan mode Anak/Pemula di POCO M3.

Pasang menimpa v2.0.4 tanpa menghapus data.

SHA-256 APK: 99a67b2cdd07a9cf3298d553faaf41fb363d02cf624c9516e3a26a0a41f10d07
