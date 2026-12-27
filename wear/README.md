# Qiblatku Jam (Wear OS)

Aplikasi pendamping Qiblatku untuk jam tangan Wear OS, berupa APK
terpisah dari aplikasi HP:

- Paket: `id.qiblatku.wear`
- Nama di jam: **Qiblatku Jam**
- Versi: 2.0.0 (versionCode 1), minSdk 26, targetSdk 34
- Hasil build: `dist/Qiblatku-Wear-v2.0.0-release.apk`
- Build: `tools/build-wear.sh` (manual: aapt2 + kotlinc + d8 +
  zipalign + apksigner, sama seperti `tools/build-manual.sh` untuk HP)

## Isi layar

Satu layar sederhana untuk layar jam kecil, bundar maupun persegi:

- Sholat berikutnya: nama, jam, dan hitung mundur ("lagi 1 jam
  23 menit").
- Daftar ringkas lima waktu hari ini (Subuh, Dzuhur, Ashar, Maghrib,
  Isya); sholat berikutnya disorot.
- Arah kiblat dalam derajat dari utara, plus nama arahnya
  (misalnya "295° dari utara (barat laut)").
- Tema gelap latar hitam hemat baterai, teks besar, tanpa emoji,
  diperbarui tiap menit. Bisa digeser (scroll) bila layar sangat
  kecil.

## Perhitungan

Jadwal dan kiblat dihitung langsung di jam dengan Kotlin murni
(`PrayerCalc.kt`), port ringkas gaya PrayTimes dari inti Rust
aplikasi HP dengan parameter yang sama persis:

- Metode Kemenag RI: sudut Subuh 20°, Isya 18°, Ashar Syafi'i
  (faktor bayangan 1), Maghrib/Syuruq sudut 0,833°.
- Ihtiyath +2 menit (Syuruq −2 menit), pembulatan sama seperti HP.
- Kiblat: bearing lingkaran besar ke Ka'bah (21,4225° LU,
  39,8262° BT).
- Zona waktu mengikuti jam itu sendiri.

Hasilnya diuji sama persis dengan nilai regresi Rust untuk lokasi
contoh (Ciledug, 26 Des 2026, WIB: Subuh 04.16, Dzuhur 11.56,
Ashar 15.23, Maghrib 18.10, Isya 19.27) lewat
`wear/src/test/java/id/qiblatku/wear/PrayerCalcTest.kt`, yang
dijalankan otomatis oleh `tools/build-wear.sh`.

## Keterbatasan (jujur)

- **Lokasi contoh, bukan lokasi pengguna.** Jadwal memakai lokasi
  bawaan contoh Ciledug, Tangerang (−6,23 / 106,72) — sama dengan
  lokasi demo aplikasi HP — dan dinyatakan di layar jam. Di tempat
  lain jadwalnya bisa meleset beberapa menit dan arah kiblatnya
  ikut meleset. Belum ada GPS dan belum ada pengaturan lokasi di jam.
- **Belum sinkron dengan HP.** Data lokasi/jadwal dari aplikasi HP
  tidak dapat dikirim ke jam karena itu butuh pustaka Wearable Data
  Layer (AndroidX/Wearable), yang tidak tersedia offline di mesin
  pengembangan ini. Karena alasan yang sama aplikasi ini memakai
  framework Android murni (Activity biasa) tanpa AndroidX: tidak ada
  Tile, watch face/complication, notifikasi adzan, atau getar
  pengingat di jam.
- **Belum teruji di jam fisik.** APK dibangun dan diverifikasi
  tanda tangannya di mesin pengembangan, dan perhitungan diuji di
  JVM, tetapi belum pernah dipasang/dijalankan di jam Wear OS
  sungguhan maupun emulator Wear OS. Tampilan di layar bundar
  tertentu mungkin perlu penyesuaian bantalan tepi.

## Catatan pemasangan

APK jam ditandatangani kunci rilis Qiblatku yang sama dengan
aplikasi HP, tetapi paketnya berbeda (`id.qiblatku.wear`), jadi
tidak menimpa aplikasi HP. Karena `uses-feature
android.hardware.type.watch` dinyatakan `required="true"`, APK ini
memang khusus jam dan tidak ditujukan untuk dipasang di HP.
