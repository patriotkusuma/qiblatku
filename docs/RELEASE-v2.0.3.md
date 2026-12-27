# Qiblatku v2.0.3

Belajar Tajwid jauh lebih kaya, dan tombol dengar contoh ayat
diperbaiki.

## Yang kurang sebelumnya, sekarang ditambah

Sebelumnya hanya 8 pelajaran: pengantar, makhraj, nun sakinah,
mim sakinah, mad, qalqalah/tafkhim/lam/ra gabungan, waqaf, dan
latihan talaqqi. Sekarang 21 pelajaran bertahap dalam 4 tahap:

- Tahap 1 — Dasar huruf: pengantar, makhraj, sifat huruf (baru).
- Tahap 2 — Hukum pertemuan huruf: nun sakinah, mim sakinah,
  idgham mutamatsilain/mutajanisain/mutaqaribain dan izhar
  mutlaq (baru), hamzah washal dan lam ta'rif
  qamariyah/syamsiyah (baru).
- Tahap 3 — Panjang, tebal, dan tipis: mad, mad cabang
  thabi'i/muttasil/munfasil/lazim/'aridh/lin/badal/shilah dan
  lainnya (baru), gambaran umum qalqalah-tafkhim, qalqalah
  (baru, diperdalam), tafkhim-tarqiq (baru), lam jalalah
  (baru), ra (baru).
- Tahap 4 — Berhenti, tanda mushaf, dan praktik: waqaf,
  tanda-tanda kecil mushaf (baru), waqaf-ibtida (baru),
  bacaan khusus Hafs — saktah, imalah, isymam, tashil (baru),
  latihan baca bertahap (baru), latihan talaqqi, glosarium
  28 istilah bahasa awam (baru).

41 soal kuis, termasuk kuis per bab di setiap pelajaran, peta
belajar dengan batang kemajuan dan capaian sederhana, contoh
Arab besar dengan sorotan bagian hukum, dan navigasi
sebelumnya/berikutnya. ID delapan pelajaran lama tidak berubah,
jadi kemajuan yang sudah ditandai tetap terbaca.

## Sumber

Isi ditulis ulang bahasa awam dari matan dan syarah klasik
domain publik: Makki ibn Abi Thalib (w. 437 H), Abu 'Amr
ad-Dani (w. 444 H), as-Sajawandi (w. 560 H), asy-Syathibi
(w. 590 H), Ibn al-Jazari (w. 833 H), Zakariya al-Anshari
(w. 926 H), Mulla 'Ali al-Qari (w. 1014 H), dan al-Jamzuri
(Tuhfatul Athfal selesai 1198 H, syarahnya Fath al-Aqfal).
Setiap pelajaran menyebut sumbernya sendiri di aplikasi.
Mushaf Standar Indonesia (KMA No. 25/1984, LPMQ Kemenag RI)
dan Pedoman Tajwid Transliterasi Al-Qur'an (LPMQ, 2007) hanya
rujukan silang tanda dan transliterasi; teksnya tidak disalin.
Rincian ada di CREDITS.md.

## Perbaikan bug tombol dengar

Akar bug: tombol "Dengar contoh ayat ini" membuka layar
Al-Qur'an lebih dulu baru memutar audio, sehingga pengguna
terlempar dari pelajaran. Sekarang contoh ayat diputar di
layar tajwid itu juga dengan mesin murottal yang sama:
kartu aktif disorot, ada tombol jeda/lanjut dan berhenti,
audio selesai normal setelah satu ayat, dan berhenti saat
pindah pelajaran atau membuka kuis. Ketukan notifikasi audio
contoh juga kembali ke pelajaran, bukan ke Al-Qur'an.
Posisi baca Al-Qur'an dan pengaturan ulangan hafalan tidak
diubah oleh audio contoh.

## Verifikasi

- 140 unit test Kotlin dan 10 unit test Rust lolos, termasuk
  uji regresi logika tombol contoh, ID pelajaran lama, kuis
  per bab, dan contoh ayat dalam rentang surah/ayat sah.
- APK release versionCode 17, versionName 2.0.3,
  debuggable=false, terverifikasi aapt2, apksigner (skema
  v2+v3, sertifikat sama dengan v2.0.2), dan zipalign.
- Pratinjau 320dp terang/gelap daftar, pelajaran, kuis, dan
  keadaan sedang memutar diinspeksi visual
  (`assets/branding/qiblatku-preview-tajwid-*-v203-320dp*.png`).
- Belum teruji di perangkat pengguna: bunyi audio contoh di
  POCO M3 dan tampilan akhir di layar pengguna.

Pasang menimpa v2.0.2 tanpa menghapus data.

SHA-256 APK: 0f284c3d0aaea13f64f2e8293502e2e163113c05c2c5c1ecb76ab758956ac5ab
