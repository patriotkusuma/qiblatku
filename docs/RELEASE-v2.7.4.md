# Qiblatku v2.7.4

Perapian kode besar-besaran, perilaku aplikasi tidak berubah.
Tidak ada fitur baru dan tidak ada perubahan tampilan.

- MainActivity yang tadinya 19.323 baris kini 92 baris: hanya
  titik masuk yang memegang keadaan (AppState) dan
  mendelegasikan siklus hidup ke berkas per tanggung jawab.
- Isi aplikasi dipecah ke folder per fitur: home (Beranda),
  prayer (jadwal), qibla (kiblat), location (lokasi), adhan
  (adzan dan metode hitung), settings (Pengaturan), backup
  (cadangan), ibadah (do'a, dzikir, catatan, tracker), quran
  (Al-Qur'an, murottal, sorotan kata), tajwid, belajar,
  hafalan, mosque (masjid dan panduan), halal, calendar
  (kalender, penetapan, imsakiyah, Asmaul Husna), ramadan,
  zakat, widget, help (bantuan), developer (pengembang), ui
  (tema, komponen, dialog), navigation, animation, onboarding,
  dan state (keadaan layar).
- Berkas data besar ikut dipecah: pelajaran tajwid per tahap,
  glosarium dan kuis tajwid, kamus terjemahan UI, serta
  keadaan dan unduhan murottal. Tidak ada lagi berkas di atas
  1.000 baris; terbesar 915 baris (QuranReadingLogic).
- Aturan produk tetap: ayat Al-Qur'an utuh dan menyambung,
  tanpa donasi, halaman pengembang untuk silaturahmi.

Pasang menimpa v2.7.3, data tetap, kunci rilis sama. Android 8
atau lebih baru, arm64-v8a atau armeabi-v7a.

SHA-256: `ff017eeacbb29d66c93019d90a64809cbcf7de67a71f130c838d88ab0b79891d`
