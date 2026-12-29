# Qiblatku v2.7.0

Halal dan tempat: cek sertifikat lewat jalur resmi BPJPH,
tempat makan bertanda halal di data peta, masjid tetap dipandu
di dalam aplikasi.

- Menu Beranda **Tempat** (dulu Masjid) kini bertab tiga sama
  lebar: **Masjid**, **Makanan**, **Cek Halal**. Tombol kembali
  mengikuti riwayat halaman sebelumnya.
- **Cek Halal**: Qiblatku tidak menentukan produk halal atau
  tidak. Layar ini menjelaskan dengan bahasa awam bahwa yang
  menentukan resmi adalah BPJPH, lalu tombol **Buka situs
  resmi BPJPH** membuka pencarian sertifikat resmi
  https://bpjph.halal.go.id/cari/sertifikat di peramban
  (gratis, tanpa akun; kolom Nama Produk, Pelaku Usaha, Nomor
  Sertifikat diisi di situs resmi itu). Ada panduan empat
  langkah memeriksa nomor sertifikat di dekat logo Halal
  Indonesia dan mencocokkan nama produk, produsen, dan nomor
  dengan kemasan, plus edukasi membaca label dan wajib halal
  bertahap bersumber BPJPH (dicek 30 Desember 2026: usaha
  menengah/besar wajib sejak 18 Oktober 2024, usaha mikro dan
  kecil sampai 17 Oktober 2028). API resmi terbuka BPJPH tidak
  ditemukan, jadi tidak ada integrasi API dan tidak ada
  scraping database halal.
- **Catatan hasil cek** manual pengguna: nama produk, nomor
  sertifikat, tanggal cek, dan hasil menurut situs resmi
  (ditemukan dan cocok / tidak ditemukan / belum yakin).
  Tersimpan hanya di HP, bisa difavoritkan, dihapus, dicek
  lagi di BPJPH, dan ikut cadangan Qiblatku. Catatan itu
  tulisan pengguna sendiri, bukan penentuan dari aplikasi.
- **Makanan Terdekat**: tempat makan dan toko dari
  OpenStreetMap (Overpass) yang di data peta bertanda jelas
  halal (`diet:halal=yes/only`), dicari hanya atas ketukan
  pengguna. Setiap kartu berlabel jujur "Bertanda halal di
  data peta — bukan sertifikat halal", dengan atribusi
  OpenStreetMap (ODbL) dan tanggal hasil. Ada saringan
  Semua/Makan/Kafe/Favorit, jarak 1–20 km, favorit lokal,
  panduan perjalanan di dalam aplikasi yang sama seperti
  masjid, rincian dengan tautan koreksi data peta, dan tombol
  ke Cek Halal untuk memastikan sertifikatnya. Hasil kosong
  dijelaskan apa adanya: belum tercatat di data peta, bukan
  berarti tidak ada tempat halal.
- **Masjid Terdekat** tetap seperti sebelumnya (peta ilustrasi
  dan panduan dalam aplikasi), ditambah saringan Favorit,
  tanggal hasil pencarian, dan tombol direktori resmi SIMAS
  Kementerian Agama (https://simas.kemenag.go.id/?hl=id-ID)
  yang membuka situsnya di peramban.
- Tanpa akun, tanpa server sendiri, tanpa donasi. Lokasi hanya
  dipakai saat pengguna menekan tombol cari.

Pasang menimpa v2.6.0, data tetap. Android 8 atau lebih baru,
arm64-v8a atau armeabi-v7a.

SHA-256: `e00973ce9714aa745e3c8f12153be53d691d05cc60e642f0dde3c2f092616fd7`
