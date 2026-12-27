# Qiblatku v2.0.4

Tampilan teks Belajar Tajwid dirombak agar tidak menumpuk.
Pengguna melaporkan teks pelajaran terasa terlalu menumpuk;
sekarang satu pelajaran dibuka per halaman bagian pendek.

## Yang berubah

- Satu pelajaran dibuka per bagian: **Inti pelajaran** (satu
  kalimat besar, huruf pelajaran dalam kisi, peta isi),
  **Pelajari pelan-pelan** (materi poin kalimat pendek bernomor
  di kartu), **Contoh ayat** satu per halaman (Arab besar
  bersorot, chip Fokus hukum, transliterasi, cara membaca
  langkah demi langkah, tombol dengar di tempat dengan
  jeda/lanjut dan berhenti), **Ingat ini** (inti plus
  kesalahan umum yang disebut materi), lalu **Latihan
  sekarang** (langkah latihan, kuis bab, tandai selesai,
  sumber pelajaran, pelajaran sebelum/berikutnya).
- Penanda **Bagian x dari y** dengan batang segmen dan tombol
  Kembali/Lanjut sama lebar di setiap halaman.
- Tipografi lebih lega: poin 15sp jarak baris 1,55, inti 19sp,
  Arab contoh 34sp berharakat, jarak antar kartu cukup di
  layar 320dp, terang dan gelap terbaca.
- Warna aksen per tahap belajar, ikon per bab, chip tahap dan
  chip hukum senada desain Qiblatku, tanpa emoji.
- Daftar pelajaran kartu ringkas: pita tahap berwarna dengan
  kemajuan tahap, ikon bab, judul, satu-dua baris isi, chip
  jumlah contoh ayat dan status selesai.
- Glosarium dibuka tiga istilah per halaman.

## Yang tidak berubah

Materi 21 pelajaran dalam 4 tahap, 41 soal kuis termasuk kuis
per bab, glosarium 28 istilah, sumber klasik per pelajaran,
kemajuan dan skor kuis pengguna, serta tombol dengar contoh
yang tetap di layar tajwid (tidak terlempar ke Al-Qur'an).
Paragraf materi hanya dipecah tampilannya menjadi poin
kalimat; isinya utuh, dibuktikan unit test gabungan poin sama
dengan paragraf asli.

## Verifikasi

- 146 unit test Kotlin dan 10 unit test Rust lolos, termasuk uji baru v2.0.4:
  poin kalimat tidak mengurangi materi, poin cukup pendek
  untuk layar kecil, halaman pelajaran urut dan lengkap,
  peringatan kesalahan umum tertangkap, halaman dijaga dalam
  rentang.
- APK release versionCode 18, versionName 2.0.4,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.0.3), dan zipalign.
- Pratinjau 320dp terang/gelap daftar, inti, materi, contoh,
  dan kuis diinspeksi visual
  (`assets/branding/qiblatku-preview-tajwid-*-v204-320dp*.png`).
- Belum teruji di perangkat pengguna: tampilan akhir dan
  bunyi audio contoh di POCO M3.

Pasang menimpa v2.0.3 tanpa menghapus data.

SHA-256 APK: 62509a5056fede0c571e1bcb2d1d6536bae070f6767e9bb72823414942a36cde
