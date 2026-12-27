# Distribusi Gratis Qiblatku (Tanpa Play Store)

Rilis Play Store **ditunda oleh pemilik** karena biaya akun
pengembang. Selama masa itu Qiblatku dibagikan gratis sebagai berkas
APK release bertanda tangan kunci rilis yang sama. Dokumen ini adalah
panduan pemasangan dan pembaruan untuk pengguna, serta catatan kanal
distribusi gratis untuk pemilik. Prinsipnya **biaya nol**: tidak ada
akun berbayar, langganan, atau layanan berbayar yang menjadi syarat.

## Untuk pengguna: memasang dan memperbarui

1. Unduh berkas APK Qiblatku terbaru dari tautan resmi yang diberikan
   pengelola aplikasi. Periksa nomor versinya, misalnya
   `Qiblatku-v1.2.0-release.apk`.
2. Ketuk berkas APK itu, lalu pilih **Pasang** atau **Perbarui**.
   Data ibadah dan pengaturan tetap tersimpan karena tanda tangan
   rilisnya sama.
3. Bila HP bertanya izin memasang dari sumber ini, izinkan hanya
   untuk aplikasi yang dipakai mengunduh, misalnya peramban atau
   WhatsApp. Izin itu dapat dicabut lagi sesudahnya di Pengaturan HP.
4. Bila muncul peringatan **tanda tangan berbeda**, jangan
   lanjutkan. Itu berarti berkas bukan pembaruan resmi Qiblatku,
   atau versi lama di HP masih versi uji debug. Untuk versi debug
   lama urutannya: ekspor cadangan dari aplikasi lama, hapus
   aplikasi lama, pasang APK release, lalu impor cadangan.
5. Setelah terpasang, buka Qiblatku dan periksa nomor versi di
   Pengaturan → **Bantuan & tentang**.
6. Beri izin yang diminta agar adzan tepat waktu: notifikasi, alarm
   tepat waktu, dan bebas hemat baterai. Panduan per merek HP ada di
   Bantuan & tentang.

### Memverifikasi berkas (opsional, untuk yang teliti)

Setiap rilis resmi disertai nilai **SHA-256** berkas APK dan sidik
jari sertifikat penandatangan:

- Sidik jari sertifikat SHA-256 Qiblatku:
  `79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de`
- SHA-256 APK v1.2.0 dicantumkan pada catatan rilis yang menyertai
  tautan unduhan.

Bila SHA-256 berkas yang diunduh tidak sama dengan catatan rilis,
jangan pasang berkas itu; unduh ulang dari tautan resmi.

Syarat perangkat: Android 8 (API 26) atau lebih baru, prosesor
arm64-v8a atau armeabi-v7a. Ukuran APK sekitar 6-7 MB. Fitur inti
bekerja offline; internet hanya dipakai murottal saat pengguna
memutar atau mengunduh audio.

## Untuk pemilik: kanal gratis yang dievaluasi

Belum ada kanal yang dibuat atau didaftarkan atas nama pemilik;
keputusan kanal ada di tangan pemilik. Opsi berbiaya nol:

- **Tautan unduhan langsung** (yang dipakai sekarang): APK release
  dibagikan lewat tautan unduhan dengan masa berlaku dinyatakan,
  disertai catatan perubahan Bahasa Indonesia, ukuran berkas, dan
  SHA-256. Paling sederhana, tanpa akun baru.
- **GitHub Releases**: gratis untuk repo publik. Pemilik membuat
  repo publik https://github.com/patriotkusuma/qiblatku pada
  27 Desember 2026 dan meminta isinya serta release v2.0.0
  diunggah. Deskripsi repo: "Qiblatku — Jadwal Sholat & Arah
  Kiblat | Aplikasi Android jadwal sholat, kiblat, Al-Qur'an,
  murottal, tajwid, dan masjid terdekat"; topik: android, kotlin,
  rust, prayer-times, qibla, quran. APK tempatnya GitHub
  Releases, bukan isi repo. Status 27 Desember 2026: unggahan
  isi teks repo (kode sumber, README, PRD, CREDITS, docs) lewat
  konektor resmi GitHub ditolak 403 karena aplikasi GitHub Muse
  belum diberi akses ke repo ini; pemilik perlu memilih repo
  qiblatku pada pemasangan aplikasi itu, lalu unggahan diulang. Aset biner (ikon/ilustrasi PNG/WebP,
  audio adzan OGG, font TTF, pustaka Rust .so) belum terunggah
  karena jalur snapshot resmi hanya menerima berkas teks UTF-8;
  berkas itu tetap ada di repo Git lokal pemilik. Deskripsi dan
  topik repo serta GitHub Release beserta aset APK juga belum
  dapat dibuat lewat konektor resmi yang tersedia (tidak ada
  alat ubah deskripsi/buat release), jadi langkah manualnya:
  tempel deskripsi dan topik di atas pada halaman repo, lalu
  buat Release tag v2.0.0 dengan catatan docs/RELEASE-v2.0.0.md
  dan lampirkan kedua APK release. Sampai itu dilakukan, APK
  dibagikan lewat tautan unduhan resmi.
- **F-Droid**: gratis, tetapi mensyaratkan aplikasi perangkat lunak
  bebas sepenuhnya dan build dapat direproduksi dari sumber. Lisensi
  semua aset dan konten harus diaudit dulu, termasuk terjemahan
  Kemenag non-komersial, rekaman adzan CC BY-SA, font, dan
  ilustrasi; kemungkinan besar menuntut perubahan. Jangan
  menjanjikan diterima. Belum didaftarkan.

Setiap kanal wajib menyediakan: nomor versi, catatan perubahan
Bahasa Indonesia, ukuran berkas, SHA-256 APK, syarat Android
minimum, dan panduan pemasangan/pembaruan di atas.

## Rollback dan dukungan

- APK versi sebelumnya tetap disimpan pemilik agar dapat dibagikan
  lagi bila versi baru bermasalah. Catatan perubahan menyebut bila
  migrasi data tidak dapat mundur; sampai v1.2.0 migrasi hanya
  menambah dan data lama tetap utuh.
- Laporan masalah: pengguna dapat membagikan laporan diagnostik dan
  templat laporan bug dari Pengaturan → Bantuan & tentang. Laporan
  diagnostik tidak memuat lokasi pribadi atau data ibadah, dan
  hanya terkirim bila pengguna membagikannya sendiri.
- Jalur dukungan gratis (mis. WhatsApp/email) dipilih pemilik;
  belum ditetapkan di dokumen ini.

## Catatan kunci rilis

Semua APK release wajib ditandatangani kunci rilis yang sama
(sidik jari di atas). Keystore dan kredensialnya berada di luar
repo dan tidak pernah dibagikan. Pemilik wajib membuat cadangan
terenkripsi keystore + kredensial di tempat aman miliknya;
kehilangan kunci berarti aplikasi yang sama tidak dapat diperbarui
lagi.
