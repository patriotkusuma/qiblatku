package id.qiblatku.app

import java.security.MessageDigest

/**
 * Al-Qur'an mendalam offline (v2.6.0, PRD-V2.1 bagian 4.4)
 * sebagai logika murni tanpa Android agar dapat diuji di JVM:
 * pencarian ayat, mushaf per halaman, dan paket tafsir unduhan.
 *
 * Sumber dan lisensi:
 * - Teks Arab dan terjemahan yang dicari adalah teks yang sudah
 *   dibundel (Tanzil Uthmani CC BY 3.0 verbatim dan terjemahan
 *   Kementerian Agama RI via Tanzil, non-komersial). Pencarian
 *   hanya menormalisasi salinan untuk pencocokan; teks tampil
 *   tidak pernah diubah.
 * - Awal halaman mushaf Madinah 604 halaman dan awal 30 juz dari
 *   metadata Tanzil `quran-data.xml` v1.0 (lisensi CC BY,
 *   (C) 2008-2009 Tanzil.info, https://tanzil.net). Hanya nomor
 *   surah/ayat awal tiap halaman dan juz yang disalin ke tabel
 *   di bawah; teks ayatnya tetap dari berkas Tanzil yang sama.
 * - Tafsir Jalalayn Bahasa Indonesia (karya Jalaluddin
 *   al-Mahalli dan Jalaluddin as-Suyuti): teks dari Tanzil
 *   (`id.jalalayn`, https://tanzil.net/trans/) yang ketentuan
 *   Tanzilnya hanya untuk penggunaan non-komersial; penggunaan
 *   lain memerlukan izin penerjemah atau penerbit. Qiblatku
 *   gratis tanpa iklan, pembayaran, dan donasi. Berkas JSON per
 *   surah diambil atas tindakan pengguna dari repositori
 *   spa5k/tafsir_api tag persis v1.4.1 (edisi
 *   `in-tafsir-jalalayn`); README repositori itu menyatakan
 *   ketentuan yang sama di bagian Text licenses dan lisensi MIT
 *   repositori tidak menggantikan ketentuan teksnya. Ukuran dan
 *   SHA-256 tiap berkas surah di bawah diukur dari tag tersebut
 *   pada 29 Desember 2026 agar ukuran tampil sebelum unduh dan
 *   hasil unduhan dapat diverifikasi. Tafsir Kemenag dan
 *   Quraish Shihab tidak diambil karena tidak ada lisensi jelas
 *   untuk bundel/unduhan di aplikasi ini.
 */
object QuranDeepLogic {

    // ---------------------------------------------------------
    // Pencarian ayat offline
    // ---------------------------------------------------------

    /** Batas hasil pencarian yang ditampilkan sekali jalan. */
    const val BATAS_HASIL_CARI = 60

    /** Panjang minimum kata pencarian agar hasil tidak membanjir. */
    const val MIN_PANJANG_CARI = 3

    data class HasilCari(
        val surah: Int,
        val ayat: Int,
        /** Potongan terjemahan di sekitar kata yang ditemukan. */
        val potonganArti: String,
        /** Potongan teks Arab (utuh bila ayatnya pendek). */
        val potonganArab: String,
        val cocokArti: Boolean,
        val cocokArab: Boolean
    )

    data class HasilPencarian(
        val hasil: List<HasilCari>,
        /** Jumlah seluruh ayat yang cocok, bisa melebihi batas tampil. */
        val totalCocok: Int,
        /** Kata pencarian terlalu pendek untuk dicari. */
        val terlaluPendek: Boolean
    )

    /**
     * Normalisasi HANYA untuk pencocokan pencarian: huruf kecil,
     * harakat dan tanda baca Arab dibuang, varian alif/ya/ta
     * marbutah disamakan, tanda baca Latin dibuang, spasi
     * dirapikan. Teks tampil tidak pernah memakai hasil ini.
     */
    fun normalisasiCari(
        teks: String, daggerSebagaiAlif: Boolean = false
    ): String {
        val sb = StringBuilder(teks.length)
        var spasiTerakhir = true
        for (ch in teks.lowercase()) {
            val c = when (ch) {
                // Varian alif dan hamzah disamakan agar pencarian
                // gundul menemukan teks berharakat Utsmani.
                '\u0622', '\u0623', '\u0625', '\u0671' -> '\u0627'
                '\u0649' -> '\u064A' // alif maqsurah -> ya
                '\u0629' -> '\u0647' // ta marbutah -> ha
                '\u0624' -> '\u0648' // waw berhamzah -> waw
                '\u0626' -> '\u064A' // ya berhamzah -> ya
                else -> ch
            }
            when {
                // Alif kecil di atas huruf (dagger alif) pada
                // ejaan Utsmani kadang ditulis alif penuh pada
                // ejaan biasa (mis. Malik), kadang tidak (mis.
                // Ar-Rahman); pencarian mencoba kedua bentuk.
                c.code == 0x0670 && daggerSebagaiAlif -> {
                    sb.append('\u0627')
                    spasiTerakhir = false
                }
                // Harakat, tanda waqaf/sajdah/rubu', tatweel,
                // dan tanda baca Arab lain dibuang.
                c.code in 0x064B..0x065F || c.code == 0x0670 ||
                    c.code in 0x06D6..0x06ED || c.code == 0x0640 ||
                    c.code in 0x0610..0x061A -> Unit
                c.isLetterOrDigit() -> {
                    sb.append(c)
                    spasiTerakhir = false
                }
                else -> if (!spasiTerakhir) {
                    sb.append(' ')
                    spasiTerakhir = true
                }
            }
        }
        return sb.toString().trim()
    }

    /**
     * Cari kata/frasa di terjemahan Indonesia dan teks Arab.
     * [arab] dan [arti] adalah peta surah -> daftar ayat seperti
     * hasil QuranData.parseAyahLines. Hasil urut mushaf, dibatasi
     * [batas] tampil, total cocok tetap dilaporkan.
     */
    fun cariAyat(
        kata: String,
        arab: Map<Int, List<String>>,
        arti: Map<Int, List<String>>,
        batas: Int = BATAS_HASIL_CARI
    ): HasilPencarian {
        val q = normalisasiCari(kata)
        if (q.replace(" ", "").length < MIN_PANJANG_CARI) {
            return HasilPencarian(emptyList(), 0, terlaluPendek = true)
        }
        val hasil = mutableListOf<HasilCari>()
        var total = 0
        for (info in QuranData.SURAHS) {
            val arabAyat = arab[info.number].orEmpty()
            val artiAyat = arti[info.number].orEmpty()
            for (ayat in 1..info.ayahCount) {
                val teksArab = QuranData.displayAyahText(
                    info.number, ayat, arabAyat.getOrNull(ayat - 1).orEmpty()
                )
                val teksArti = artiAyat.getOrNull(ayat - 1).orEmpty()
                val cocokArab = teksArab.isNotEmpty() && run {
                    val qAlif = normalisasiCari(kata, daggerSebagaiAlif = true)
                    val teksBiasa = normalisasiCari(teksArab)
                    val teksAlif = normalisasiCari(
                        teksArab, daggerSebagaiAlif = true
                    )
                    teksBiasa.contains(q) || teksAlif.contains(q) ||
                        teksBiasa.contains(qAlif) ||
                        teksAlif.contains(qAlif)
                }
                val cocokArti = teksArti.isNotEmpty() &&
                    normalisasiCari(teksArti).contains(q)
                if (!cocokArab && !cocokArti) continue
                total++
                if (hasil.size < batas) {
                    hasil += HasilCari(
                        surah = info.number,
                        ayat = ayat,
                        potonganArti = potongan(teksArti, q),
                        potonganArab = potonganArab(teksArab),
                        cocokArti = cocokArti,
                        cocokArab = cocokArab
                    )
                }
            }
        }
        return HasilPencarian(hasil, total, terlaluPendek = false)
    }

    /** Potongan teks di sekitar kecocokan pertama (untuk arti). */
    internal fun potongan(teks: String, kataNormal: String): String {
        if (teks.isEmpty()) return ""
        val normal = normalisasiCari(teks)
        val idx = normal.indexOf(kataNormal)
        if (idx < 0 || teks.length <= 160) return teks
        // Petakan posisi normal ke posisi asli secara kasar:
        // normalisasi hanya membuang tanda baca/harakat, jadi
        // posisi asli tidak pernah lebih kecil dari posisi normal.
        val mulai = (idx - 60).coerceAtLeast(0)
        val akhir = (idx + kataNormal.length + 90)
            .coerceAtMost(teks.length)
        val awalan = if (mulai > 0) "..." else ""
        val akhiran = if (akhir < teks.length) "..." else ""
        return awalan + teks.substring(mulai, akhir).trim() + akhiran
    }

    /**
     * Potongan Arab untuk hasil cari: ayat pendek tampil utuh,
     * ayat panjang dipotong di batas kata dengan tanda titik
     * tiga. Ini hanya pratinjau hasil cari; layar baca selalu
     * menampilkan ayat utuh menyambung.
     */
    internal fun potonganArab(teks: String): String {
        if (teks.length <= 220) return teks
        val potong = teks.substring(0, 220)
        val spasi = potong.lastIndexOf(' ')
        return (if (spasi > 80) potong.substring(0, spasi) else potong)
            .trim() + " ..."
    }

    // ---------------------------------------------------------
    // Mushaf per halaman (604 halaman, metadata Tanzil CC BY)
    // ---------------------------------------------------------

    const val TOTAL_HALAMAN = 604
    const val TOTAL_JUZ = 30

    /** Awal tiap halaman mushaf: (surah, ayat), halaman 1..604. */
    val AWAL_HALAMAN: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 1, 2 to 6, 2 to 17, 2 to 25, 2 to 30,
        2 to 38, 2 to 49, 2 to 58, 2 to 62, 2 to 70, 2 to 77,
        2 to 84, 2 to 89, 2 to 94, 2 to 102, 2 to 106, 2 to 113,
        2 to 120, 2 to 127, 2 to 135, 2 to 142, 2 to 146, 2 to 154,
        2 to 164, 2 to 170, 2 to 177, 2 to 182, 2 to 187, 2 to 191,
        2 to 197, 2 to 203, 2 to 211, 2 to 216, 2 to 220, 2 to 225,
        2 to 231, 2 to 234, 2 to 238, 2 to 246, 2 to 249, 2 to 253,
        2 to 257, 2 to 260, 2 to 265, 2 to 270, 2 to 275, 2 to 282,
        2 to 283, 3 to 1, 3 to 10, 3 to 16, 3 to 23, 3 to 30,
        3 to 38, 3 to 46, 3 to 53, 3 to 62, 3 to 71, 3 to 78,
        3 to 84, 3 to 92, 3 to 101, 3 to 109, 3 to 116, 3 to 122,
        3 to 133, 3 to 141, 3 to 149, 3 to 154, 3 to 158, 3 to 166,
        3 to 174, 3 to 181, 3 to 187, 3 to 195, 4 to 1, 4 to 7,
        4 to 12, 4 to 15, 4 to 20, 4 to 24, 4 to 27, 4 to 34,
        4 to 38, 4 to 45, 4 to 52, 4 to 60, 4 to 66, 4 to 75,
        4 to 80, 4 to 87, 4 to 92, 4 to 95, 4 to 102, 4 to 106,
        4 to 114, 4 to 122, 4 to 128, 4 to 135, 4 to 141, 4 to 148,
        4 to 155, 4 to 163, 4 to 171, 4 to 176, 5 to 3, 5 to 6,
        5 to 10, 5 to 14, 5 to 18, 5 to 24, 5 to 32, 5 to 37,
        5 to 42, 5 to 46, 5 to 51, 5 to 58, 5 to 65, 5 to 71,
        5 to 77, 5 to 83, 5 to 90, 5 to 96, 5 to 104, 5 to 109,
        5 to 114, 6 to 1, 6 to 9, 6 to 19, 6 to 28, 6 to 36,
        6 to 45, 6 to 53, 6 to 60, 6 to 69, 6 to 74, 6 to 82,
        6 to 91, 6 to 95, 6 to 102, 6 to 111, 6 to 119, 6 to 125,
        6 to 132, 6 to 138, 6 to 143, 6 to 147, 6 to 152, 6 to 158,
        7 to 1, 7 to 12, 7 to 23, 7 to 31, 7 to 38, 7 to 44,
        7 to 52, 7 to 58, 7 to 68, 7 to 74, 7 to 82, 7 to 88,
        7 to 96, 7 to 105, 7 to 121, 7 to 131, 7 to 138, 7 to 144,
        7 to 150, 7 to 156, 7 to 160, 7 to 164, 7 to 171, 7 to 179,
        7 to 188, 7 to 196, 8 to 1, 8 to 9, 8 to 17, 8 to 26,
        8 to 34, 8 to 41, 8 to 46, 8 to 53, 8 to 62, 8 to 70,
        9 to 1, 9 to 7, 9 to 14, 9 to 21, 9 to 27, 9 to 32,
        9 to 37, 9 to 41, 9 to 48, 9 to 55, 9 to 62, 9 to 69,
        9 to 73, 9 to 80, 9 to 87, 9 to 94, 9 to 100, 9 to 107,
        9 to 112, 9 to 118, 9 to 123, 10 to 1, 10 to 7, 10 to 15,
        10 to 21, 10 to 26, 10 to 34, 10 to 43, 10 to 54, 10 to 62,
        10 to 71, 10 to 79, 10 to 89, 10 to 98, 10 to 107, 11 to 6,
        11 to 13, 11 to 20, 11 to 29, 11 to 38, 11 to 46, 11 to 54,
        11 to 63, 11 to 72, 11 to 82, 11 to 89, 11 to 98, 11 to 109,
        11 to 118, 12 to 5, 12 to 15, 12 to 23, 12 to 31, 12 to 38,
        12 to 44, 12 to 53, 12 to 64, 12 to 70, 12 to 79, 12 to 87,
        12 to 96, 12 to 104, 13 to 1, 13 to 6, 13 to 14, 13 to 19,
        13 to 29, 13 to 35, 13 to 43, 14 to 6, 14 to 11, 14 to 19,
        14 to 25, 14 to 34, 14 to 43, 15 to 1, 15 to 16, 15 to 32,
        15 to 52, 15 to 71, 15 to 91, 16 to 7, 16 to 15, 16 to 27,
        16 to 35, 16 to 43, 16 to 55, 16 to 65, 16 to 73, 16 to 80,
        16 to 88, 16 to 94, 16 to 103, 16 to 111, 16 to 119, 17 to 1,
        17 to 8, 17 to 18, 17 to 28, 17 to 39, 17 to 50, 17 to 59,
        17 to 67, 17 to 76, 17 to 87, 17 to 97, 17 to 105, 18 to 5,
        18 to 16, 18 to 21, 18 to 28, 18 to 35, 18 to 46, 18 to 54,
        18 to 62, 18 to 75, 18 to 84, 18 to 98, 19 to 1, 19 to 12,
        19 to 26, 19 to 39, 19 to 52, 19 to 65, 19 to 77, 19 to 96,
        20 to 13, 20 to 38, 20 to 52, 20 to 65, 20 to 77, 20 to 88,
        20 to 99, 20 to 114, 20 to 126, 21 to 1, 21 to 11, 21 to 25,
        21 to 36, 21 to 45, 21 to 58, 21 to 73, 21 to 82, 21 to 91,
        21 to 102, 22 to 1, 22 to 6, 22 to 16, 22 to 24, 22 to 31,
        22 to 39, 22 to 47, 22 to 56, 22 to 65, 22 to 73, 23 to 1,
        23 to 18, 23 to 28, 23 to 43, 23 to 60, 23 to 75, 23 to 90,
        23 to 105, 24 to 1, 24 to 11, 24 to 21, 24 to 28, 24 to 32,
        24 to 37, 24 to 44, 24 to 54, 24 to 59, 24 to 62, 25 to 3,
        25 to 12, 25 to 21, 25 to 33, 25 to 44, 25 to 56, 25 to 68,
        26 to 1, 26 to 20, 26 to 40, 26 to 61, 26 to 84, 26 to 112,
        26 to 137, 26 to 160, 26 to 184, 26 to 207, 27 to 1, 27 to 14,
        27 to 23, 27 to 36, 27 to 45, 27 to 56, 27 to 64, 27 to 77,
        27 to 89, 28 to 6, 28 to 14, 28 to 22, 28 to 29, 28 to 36,
        28 to 44, 28 to 51, 28 to 60, 28 to 71, 28 to 78, 28 to 85,
        29 to 7, 29 to 15, 29 to 24, 29 to 31, 29 to 39, 29 to 46,
        29 to 53, 29 to 64, 30 to 6, 30 to 16, 30 to 25, 30 to 33,
        30 to 42, 30 to 51, 31 to 1, 31 to 12, 31 to 20, 31 to 29,
        32 to 1, 32 to 12, 32 to 21, 33 to 1, 33 to 7, 33 to 16,
        33 to 23, 33 to 31, 33 to 36, 33 to 44, 33 to 51, 33 to 55,
        33 to 63, 34 to 1, 34 to 8, 34 to 15, 34 to 23, 34 to 32,
        34 to 40, 34 to 49, 35 to 4, 35 to 12, 35 to 19, 35 to 31,
        35 to 39, 35 to 45, 36 to 13, 36 to 28, 36 to 41, 36 to 55,
        36 to 71, 37 to 1, 37 to 25, 37 to 52, 37 to 77, 37 to 103,
        37 to 127, 37 to 154, 38 to 1, 38 to 17, 38 to 27, 38 to 43,
        38 to 62, 38 to 84, 39 to 6, 39 to 11, 39 to 22, 39 to 32,
        39 to 41, 39 to 48, 39 to 57, 39 to 68, 39 to 75, 40 to 8,
        40 to 17, 40 to 26, 40 to 34, 40 to 41, 40 to 50, 40 to 59,
        40 to 67, 40 to 78, 41 to 1, 41 to 12, 41 to 21, 41 to 30,
        41 to 39, 41 to 47, 42 to 1, 42 to 11, 42 to 16, 42 to 23,
        42 to 32, 42 to 45, 42 to 52, 43 to 11, 43 to 23, 43 to 34,
        43 to 48, 43 to 61, 43 to 74, 44 to 1, 44 to 19, 44 to 40,
        45 to 1, 45 to 14, 45 to 23, 45 to 33, 46 to 6, 46 to 15,
        46 to 21, 46 to 29, 47 to 1, 47 to 12, 47 to 20, 47 to 30,
        48 to 1, 48 to 10, 48 to 16, 48 to 24, 48 to 29, 49 to 5,
        49 to 12, 50 to 1, 50 to 16, 50 to 36, 51 to 7, 51 to 31,
        51 to 52, 52 to 15, 52 to 32, 53 to 1, 53 to 27, 53 to 45,
        54 to 7, 54 to 28, 54 to 50, 55 to 17, 55 to 41, 55 to 68,
        56 to 17, 56 to 51, 56 to 77, 57 to 4, 57 to 12, 57 to 19,
        57 to 25, 58 to 1, 58 to 7, 58 to 12, 58 to 22, 59 to 4,
        59 to 10, 59 to 17, 60 to 1, 60 to 6, 60 to 12, 61 to 6,
        62 to 1, 62 to 9, 63 to 5, 64 to 1, 64 to 10, 65 to 1,
        65 to 6, 66 to 1, 66 to 8, 67 to 1, 67 to 13, 67 to 27,
        68 to 16, 68 to 43, 69 to 9, 69 to 35, 70 to 11, 70 to 40,
        71 to 11, 72 to 1, 72 to 14, 73 to 1, 73 to 20, 74 to 18,
        74 to 48, 75 to 20, 76 to 6, 76 to 26, 77 to 20, 78 to 1,
        78 to 31, 79 to 16, 80 to 1, 81 to 1, 82 to 1, 83 to 7,
        83 to 35, 85 to 1, 86 to 1, 87 to 16, 89 to 1, 89 to 24,
        91 to 1, 92 to 15, 95 to 1, 97 to 1, 98 to 8, 100 to 10,
        103 to 1, 106 to 1, 109 to 1, 112 to 1
    )

    /** Awal tiap juz: (surah, ayat), juz 1..30. */
    val AWAL_JUZ: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148,
        5 to 82, 6 to 111, 7 to 88, 8 to 41, 9 to 93, 11 to 6,
        12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1,
        25 to 21, 27 to 56, 29 to 46, 33 to 31, 36 to 28, 39 to 32,
        41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
    )

    /** Posisi mutlak ayat (0-based) di seluruh mushaf. */
    fun posisiAyat(surah: Int, ayat: Int): Int {
        val s = surah.coerceIn(1, 114)
        val a = ayat.coerceIn(1, QuranData.surah(s).ayahCount)
        var posisi = 0
        for (i in 1 until s) posisi += QuranData.surah(i).ayahCount
        return posisi + a - 1
    }

    /** (surah, ayat) dari posisi mutlak 0-based. */
    fun ayatDariPosisi(posisi: Int): Pair<Int, Int> {
        var sisa = posisi.coerceIn(0, QuranData.TOTAL_AYAHS - 1)
        for (info in QuranData.SURAHS) {
            if (sisa < info.ayahCount) return info.number to (sisa + 1)
            sisa -= info.ayahCount
        }
        return 114 to QuranData.surah(114).ayahCount
    }

    /** Halaman mushaf (1..604) yang memuat ayat ini. */
    fun halamanDariAyat(surah: Int, ayat: Int): Int {
        val posisi = posisiAyat(surah, ayat)
        var halaman = 1
        for ((index, awal) in AWAL_HALAMAN.withIndex()) {
            if (posisiAyat(awal.first, awal.second) <= posisi) {
                halaman = index + 1
            } else break
        }
        return halaman
    }

    /** Juz (1..30) yang memuat ayat ini. */
    fun juzDariAyat(surah: Int, ayat: Int): Int {
        val posisi = posisiAyat(surah, ayat)
        var juz = 1
        for ((index, awal) in AWAL_JUZ.withIndex()) {
            if (posisiAyat(awal.first, awal.second) <= posisi) {
                juz = index + 1
            } else break
        }
        return juz
    }

    data class IsiHalaman(
        val halaman: Int,
        val juz: Int,
        /** Ayat-ayat halaman ini urut mushaf: (surah, ayat). */
        val ayat: List<Pair<Int, Int>>
    )

    /** Isi satu halaman mushaf; halaman di luar 1..604 dipotong aman. */
    fun isiHalaman(halaman: Int): IsiHalaman {
        val h = halaman.coerceIn(1, TOTAL_HALAMAN)
        val awal = AWAL_HALAMAN[h - 1]
        val posisiAwal = posisiAyat(awal.first, awal.second)
        val posisiAkhir = if (h < TOTAL_HALAMAN) {
            val berikut = AWAL_HALAMAN[h]
            posisiAyat(berikut.first, berikut.second) - 1
        } else {
            QuranData.TOTAL_AYAHS - 1
        }
        val ayat = (posisiAwal..posisiAkhir).map { ayatDariPosisi(it) }
        return IsiHalaman(h, juzDariAyat(awal.first, awal.second), ayat)
    }

    /** Halaman pertama juz ini (untuk lompat juz). */
    fun halamanAwalJuz(juz: Int): Int {
        val awal = AWAL_JUZ[juz.coerceIn(1, TOTAL_JUZ) - 1]
        return halamanDariAyat(awal.first, awal.second)
    }

    // ---------------------------------------------------------
    // Tafsir Jalalayn Bahasa Indonesia (paket unduhan per surah)
    // ---------------------------------------------------------

    /** Tag persis sumber berkas tafsir; jangan diganti longgar. */
    const val TAFSIR_TAG = "v1.4.1"
    const val TAFSIR_EDISI = "in-tafsir-jalalayn"

    /**
     * Alamat unduhan per surah, terpaku tag [TAFSIR_TAG].
     * jsDelivr tidak dipakai karena batas ukuran paket repo ini
     * membuat sebagian berkas ditolak (403) saat diperiksa
     * 29 Desember 2026; raw GitHub dan GitHack melayani berkas
     * yang sama dari tag yang sama.
     */
    fun urlTafsir(surah: Int): List<String> {
        val s = surah.coerceIn(1, 114)
        return listOf(
            "https://raw.githubusercontent.com/spa5k/tafsir_api/" +
                "$TAFSIR_TAG/tafsir/$TAFSIR_EDISI/$s.json",
            "https://rawcdn.githack.com/spa5k/tafsir_api/" +
                "$TAFSIR_TAG/tafsir/$TAFSIR_EDISI/$s.json"
        )
    }

    /** Ukuran berkas tafsir per surah (byte), surah 1..114. */
    val UKURAN_TAFSIR: List<Int> = listOf(
        3614, 239021, 123656, 129307, 97500, 107472, 110639, 46769,
        90669, 60854, 66034, 69371, 31874, 29070, 28030, 70142,
        66140, 67434, 42857, 56788, 51171, 47206, 44977, 52537,
        39731, 54651, 51101, 53322, 35030, 30554, 19741, 12756,
        43762, 32376, 24970, 33784, 50413, 36080, 35650, 39235,
        26882, 28510, 35118, 16433, 18029, 24249, 22385, 23446,
        16172, 19160, 18702, 15876, 21299, 23087, 16807, 21056,
        19749, 13754, 14245, 14274, 7686, 6908, 5857, 7563,
        10164, 11132, 14198, 15440, 13613, 10598, 9013, 13125,
        10666, 14309, 9272, 12894, 10902, 11607, 12291, 9116,
        6738, 4288, 8916, 6535, 6131, 4902, 4413, 5217,
        7988, 4821, 3676, 5999, 3312, 1636, 3036, 5319,
        2068, 3710, 2165, 3173, 2679, 2407, 794, 2265,
        2457, 1291, 1404, 966, 1421, 1268, 2268, 1153,
        1590, 2385
    )

    /** SHA-256 berkas tafsir per surah, surah 1..114. */
    val SHA256_TAFSIR: List<String> = listOf(
        "1ffc827bf5ed4808ed8fa8de3690ac46c6e95a3e4b29ff9d5633d3cc5d066eb4",
        "9a76afc5ae2854bfc6d33dfe4ef6bfdd7415654aa39b87230b3f83ede5764a5e",
        "7ea961ada035dbba48ebb9aeb533a3e42eb57d2d93736e96e66a67eebeada43b",
        "9200f4a37375c6f1903f7661ad7bdf9666ccdeac91c222b17086f2f69169a24c",
        "56207baf800ad81a918ab5a4fb70ccdb0b6f900ddc5d0517fd0a88302d17eb3a",
        "866a6064ddfebe6126732d23b6e823e2a459fa9cf10cf63491b319f908aa1dd0",
        "a5c1d417f9b557ba3659ff8d138887df1e2ab1614d39a02f0bcc3b621be98332",
        "7596dcc16ff2f1f569ef3435da1b26e20dde08d6b1efef1e4554ebe72b7101a1",
        "f5c370ff5acd9228f92ff16f6ec78f49a732586f0f06f95c5e3425b42493896b",
        "3040350eef90ffa459ce263a4ed03fa442d1490694b3a9e93fbe6b77ae7e084a",
        "3a48a479f37e0b4310a67561ffba63877ddfa66fa07bd57387e24b10c2c30fa1",
        "1b10e50ea6e80655680d65e229468b8fcde9def352c1b37d65d7696a7951a656",
        "62aee7c50d29c5c0ad79d97fb68796bedb88e902e2c18aa1e657179e9401e270",
        "c5ae9d212587f429dc71210702f79eede18651ecce6ae2a5116adf21ad2bfd9d",
        "48371e7c8069709b08e51605380e33157ae6c10387a5c9858b9e1f3131244c2a",
        "fa46bafcc0d9fbf115588a992b878941484b7e54c4b1889feeb29bbc7e621b44",
        "c254ecc2a7029c3e5d54438dd16d38036ca35f2c6bc1b6175214d1d1699f7e5c",
        "43b90dee193e4a3aebe56630668441c8c3d2b634a65a8a20a16fd54a4ff2c845",
        "8b885b6ebdcc78151b77bb30d65d32b0fa4cd0a7f8435c1238f74e1e416d670e",
        "3d126dcaa067e3b567f43a2f1e1fa6e4ec66a4228abdc65e219444246cbed0f9",
        "e76ad105ab6ce58b11bc8aa95e541aa7b08327ff9a615f497cf63f3ec5d250f9",
        "6b1485dd16008e4c9c283e3ed5278deabe33477ea64282a7449a441c27e619ab",
        "c0cd6ab4219b3c7e9f585ecbbf8ce7c8dbba9cdef334cc45c37a80e6a879a797",
        "e8e67b0b10b2a8ebc6601331309db257d434b6bfa2b6dfddc0dae1877094780e",
        "d81175277264cf3d6bbe171ffe3bec72fabf79bce0f7af324727c5ae905628b0",
        "27568a853b14fb425c0b793043bdc983f3400616b9c7e6b7ea406df687d09df9",
        "ece71562677780d19a73855003b7dd634d544ddde72a98c2faeef13ed7b965aa",
        "f7a70822373faaf17804377884c8a22717aea01027e02f77b28364ef122889d7",
        "d4ca4859462540e38900862d526ccfa54d26b9f3b737984a532d6eb6872b3ab6",
        "01eb5957e2c7f69fff53a90f386ef0d3078943deee7bcfeb4a2bec105039d4f4",
        "7fe3e7368492eb55abe1f1343c34813144d9a8b0012ff2ec0374da4d05ceb208",
        "cc5353f774d17ff1fd036e5c05870417833637965ff1308bb59fbd033cc257ec",
        "c3f67dffa6b841f419715f70ed29bd04649e257c99aaad29b0b57b6cb9071a59",
        "722e8bd3bdc9039f2fbb359fd06c744e65a6023bef02e1994cd678a620416705",
        "37f8b4813365360311122734fcc6be2907872111d044bb84477f695a6fc259a4",
        "15e8f2ab56da25fdc262fe7db33a53a49cb8e09adbdf14c510c9eff1be87e7c1",
        "4918b9018af8d0a4fb61cbfcad11580abb5aa749df4c07587817de656e2003a3",
        "bc8da39394107895838ee61c8075ffba827aa43c0097cf2a1a23fe730f76b7f3",
        "6833c6c314eb820a72ade8afc0885474c0e6844c10a9131b2a3fb6eeecb940f8",
        "37b135494b41657f18825ce5e4cbe8a4abc8e455ef9c9aa6bf1cdf2f31f18c23",
        "43d8250e9629e682968726b736b4b8923b340e4f2a47f44eb54818500f2a7f9e",
        "befb556e6542789716886e72a2b5b8cfef4350de85bc9ac21175bb58d9782d79",
        "35e64822f6ad3f56821a49824e0c195539fdcaf63e12b4adf15c6da0e5cfccc2",
        "95f982f6457d7094ccba03855b434c053cbc6a73bbf94ffe229961fb2a60e084",
        "2f1c5c891dd8e61c98ad8f6ca69680879b4a9f982086ffde6768a3fa4dafe8a4",
        "1f4bf1eb75912d233fb45d09872d470e5520be528227ea71eedcbfa9c6d678a3",
        "4238e44910c69831b808a2a7777093665d6c8b9fd1b65d5f180e7363fefe83dd",
        "7b095dad40fbaef3b53fa36ee8c2047305a4c33fe762d3b0912bff628ce1c413",
        "eb11e7d548d9f59e98aeecb65db8193e1e7dd46b0080e2d4f9b80429e24eada1",
        "c0ef771c0736e8f5f06a2307da88043a152b822923ccece3739744b5d94f0e7c",
        "dab86eec040c0495f5f9a6fcf20047607dd0716ecb4952c74c4cae3074709daa",
        "daf74ce594309c611a5d5acb893b0bc73c7b70ab0eacb1524181c27445cc10d0",
        "c5119533e3c6e62978e2370cc02f28da702d81999b81c93a4a14f6cd634e5ec8",
        "df0dd3b57463ce78e5665c4af97ffb3c0faa35fcce167ad7c51b36960c7c5c49",
        "5b8149caae7e4735832270b90289bd8397c287b63628cfb53157732a689a6289",
        "ee4b5d705dfc505e7dba7b6df0c4d296851126198aa177f850eab1458513b727",
        "09d18a91bb90570276dce8ffbff340a5bd76be86acf0cdbc7888c6af920a13ab",
        "696474296dd88957be7109414ec775c9d97fbf77a0cd4e2f1df1fb589d3026f1",
        "49e1265a612ca91b026b9b9e2e9f4d999b53ffede3171728e262d3c126020550",
        "0a36e414afa43377ff6f73f0e2a6d3daef49d148f41e3c6910f600b55e7fbb28",
        "44fdbef2c154a311776ce1b5caa9a939ddac1ac1024db254bf6c04b0e1a5a27d",
        "ad4e030dda1830ff358cea07b33ccfd1e3a0109be172d5c07151ccf82dd5bf03",
        "3a978f32f8d5da1e41f9f2e0710cc13906c4b30f3e450dfe6d99e1f94d6b9ab4",
        "69802ee3cbf0e0a5d982ff07cf003d5b1cb2860821cabe76dc2d528757921b61",
        "80bb2f4ad4c33ed7b906267a9b256fb0ed2c4f4c87a5ec80327931c5c11cf7a1",
        "2b11d05ed2ff65877dce9e9c2c10b922c7c76f80de7949f78917e7c41948c814",
        "e7e33f272d68fb1307174716a8e1f1b6d464388e50899d16d1a32c6903333d51",
        "c7de78facc7d432adc272e6ade7e5f7f44e56dd48635d6a36b0c554dc7484140",
        "e53a0b01fa8b9b0a4a141b46eba172c272afad74d4b15cbe25c9c1656a12d4d9",
        "c63c607b902a257fede5c21f5e18989c1dc31e5051606ea38e233ecad9159c30",
        "6118d8c96569d7886026d0b83f79d720b939810a95eeb839f4edc59f7d551df7",
        "c9d9dd14caabc146150d4df793a239fcda1ccafe2b645160cca523c20f6d5d67",
        "c4662eb798076839e2d78f2ea1f6fb788c4215bb90f570aa77b8c04f3b65c683",
        "276601badda58c28f0e3cbbdb8305cbbdaecaab9e58cdba03db7526e3136af74",
        "b3de9df2b7bc313bcad02f1fc4362337f662da7676e97b45a6c52232b727fa6e",
        "eda776ef51118203d328191462dd3b62852b4181dbb06ee5c8a82d670729b80a",
        "29921c66097e037788ebd186a98ee4fcd266a71924a9c9e1832d0f18fc0a67b3",
        "785db722ee02a7a9991b169602f07ad1a82e7b570daa7e7b2eec4617761d4b70",
        "d17e387952be55967fb8fa3e98331069262c122af53a9f734c5e9cb1fe7f4f7c",
        "86a736fd6e1eed060e23caac4d993a03ce21f4557541fb5a4a637745976a2ce7",
        "3f048670c4845c38f4560f51b819a9d4919a4e4cc55ace70a7465b972d25a22b",
        "825bd7c0697a6d75c2ef86a22a96839421c4780263cfb732063390c78311ce32",
        "245160f87d1c957f0ed868350ea153153852032b9fcb7d09b30fc0c0ddda81f8",
        "ded035f2117fcc3bf32ffa0be6e202ce8aafdb90f6587639e898325e0214d421",
        "8fd38adc7c0a9cb86d6aeb96ba7535e86d9447df10a5c3f8293ee90bd73457cf",
        "fbd05b0b186ebdf3a37c582e016d7130248d590f4292e22e085a9e9eacd3c85e",
        "65712c06eeebea3b0b2f3021c7682d36f6e4d612ea9797d278280828146b4178",
        "3a29ed4e6a25b4bab42386011423944cbb51f29a07df02ab352cfd3e831a789c",
        "06e9e0e9583f0ce65e8cb3701cbd4d5ccca159f4cb8f891c21f49eb02454ed1e",
        "c7bc477bd36d2f427ed809392a8ec6b4c6327aa211a320c2a345f97f59a32ac2",
        "c723592ec1d828216bf4fa04b8deebcfa96a66ac85f49cc16d0ee62c18533893",
        "ebadccdf287bff48b4295b742e132c396348b3b0064cc09963f0f4565336c5cd",
        "091211e0c3bd2b15fec80813bded871b327be60d313eb6034ff77c8ff51acd48",
        "25a6b1746dc072096c1daf285e69e415d21845f42ac9ce3ec0824280ee6b7388",
        "3cb86e38d6c31cc88436b3db908b5a4d4ddbf08b062565a058c44f09732adef2",
        "63388dd084d7b6c9deba77e0ace321371dbbc6d109e5ec0ea235ae2a00c01f23",
        "f236a7c25ae1cdf73d78165a88f02443a9de5be174066547f67b8f29e8aaaeb1",
        "dfb1c5fdaa7c601a09e31c58c0f193394c8a79d020127b0a69df70d46ac568e0",
        "8841d55aa81ad8d4acfcfc8845c082b29942e73c1dcf1b766701890e00012a69",
        "ca691560475368a30a884c6a9cb624b136e719e4966e7f6add57934bf4ae340f",
        "4c844c7ca518274b2ed2f8f73fb43118cfea8a655927c9ac3f6d1d7a6ecc9aaf",
        "612d4c7fadf9759ee06b6ee6f271212b9c1c3b78dbdd76a52b167e33dd00b9dc",
        "399533d74f7bdd3bb28fc9fc793b74dc61abc63ef917af452d921fbcadf11fc0",
        "df995b0e73ddc155a065c34d4b7a8050dd151a3f5f41b59ff066b4e1b4b9e35d",
        "2630ca62b86af8ee7e137ceb1cfefb0b5f4ecc51759feb15a4dd42fcf05e0b87",
        "211cfcc41ab0df83fabaf42b58ed29a81129a81173ecca80240da81b8f8101d0",
        "30a79f83927f7bd7f119e604b0f2fcee1125f7025399aa5531403aa4e38d2b5e",
        "64f29b38859aaf1d4da848b0be18075a8ba4e56d715ad056a9abc2dc63d5aecc",
        "91e5a5720e74b233d722b8f5085ab77eed4288728886dcddd0e289f7681ec4b5",
        "69a45b21e0b31336e3384c6c9daf3a3a74e4e958afc4535afdf20f4128a89978",
        "1700e7dcd0994159434b28d80f8f9ea6ae18ff0a196243b4bcdd013de38003e8",
        "7184d836a93163386d6047ea7b05738a1f7379a70389410918b0d8ad11449e72",
        "76389d385d3cc5104dab56d8fd00634cc8be5862292ac38f366679a5d05a61f8",
        "f9207ae20db56e50d21ca469a04350c90e52d0f465f0d354472c46c3720f2892"
    )

    fun ukuranTafsir(surah: Int): Int =
        UKURAN_TAFSIR[surah.coerceIn(1, 114) - 1]

    /** Label ukuran bahasa awam, mis. "3,6 KB" atau "239 KB". */
    fun labelUkuran(byte: Int): String = when {
        byte < 1024 -> "$byte B"
        byte < 100 * 1024 -> {
            val kb = byte / 1024.0
            String.format(java.util.Locale("in", "ID"), "%.1f KB", kb)
        }
        else -> "${(byte + 512) / 1024} KB"
    }

    fun sha256Hex(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data)
            .joinToString("") { "%02x".format(it) }

    /** Hasil unduhan cocok ukuran dan SHA-256 tag terpaku? */
    fun tafsirUtuh(surah: Int, data: ByteArray): Boolean {
        val s = surah.coerceIn(1, 114)
        return data.size == UKURAN_TAFSIR[s - 1] &&
            sha256Hex(data) == SHA256_TAFSIR[s - 1]
    }

    data class AyatTafsir(val ayat: Int, val teks: String)

    /**
     * Baca berkas JSON tafsir satu surah:
     * `[{"text": "...", "ayah": 1, "surah": 1}, ...]`.
     * Parser kecil khusus bentuk ini (tanpa pustaka JSON):
     * entri rusak, surah tidak cocok, ayat di luar rentang, dan
     * teks kosong diabaikan; ayat ganda memakai yang pertama.
     * Teks tafsir dikembalikan apa adanya.
     */
    fun parseTafsir(json: String, surah: Int): List<AyatTafsir> {
        val s = surah.coerceIn(1, 114)
        val maksAyat = QuranData.surah(s).ayahCount
        val hasil = sortedMapOf<Int, String>()
        var i = 0
        while (i < json.length) {
            val mulaiObjek = json.indexOf('{', i)
            if (mulaiObjek < 0) break
            val akhirObjek = akhirObjekJson(json, mulaiObjek)
            if (akhirObjek < 0) break
            val objek = json.substring(mulaiObjek, akhirObjek + 1)
            i = akhirObjek + 1
            val teks = nilaiStringJson(objek, "text") ?: continue
            val ayat = nilaiAngkaJson(objek, "ayah") ?: continue
            val surahObjek = nilaiAngkaJson(objek, "surah") ?: continue
            if (surahObjek != s || ayat !in 1..maksAyat) continue
            if (teks.isBlank() || ayat in hasil) continue
            hasil[ayat] = teks
        }
        return hasil.map { (ayat, teks) -> AyatTafsir(ayat, teks) }
    }

    /** Indeks kurung tutup objek JSON yang dimulai di [mulai]. */
    private fun akhirObjekJson(json: String, mulai: Int): Int {
        var dalamString = false
        var escape = false
        var kedalaman = 0
        for (i in mulai until json.length) {
            val c = json[i]
            if (dalamString) {
                when {
                    escape -> escape = false
                    c == '\\' -> escape = true
                    c == '"' -> dalamString = false
                }
            } else when (c) {
                '"' -> dalamString = true
                '{' -> kedalaman++
                '}' -> {
                    kedalaman--
                    if (kedalaman == 0) return i
                }
            }
        }
        return -1
    }

    /** Nilai string satu kunci di objek JSON datar, atau null. */
    private fun nilaiStringJson(objek: String, kunci: String): String? {
        val pola = "\"$kunci\""
        var i = objek.indexOf(pola)
        if (i < 0) return null
        i += pola.length
        while (i < objek.length && objek[i] in " \t\n\r:") i++
        if (i >= objek.length || objek[i] != '"') return null
        i++
        val sb = StringBuilder()
        while (i < objek.length) {
            val c = objek[i]
            when {
                c == '"' -> return sb.toString()
                c == '\\' && i + 1 < objek.length -> {
                    val e = objek[i + 1]
                    when (e) {
                        '"' -> { sb.append('"'); i += 2 }
                        '\\' -> { sb.append('\\'); i += 2 }
                        '/' -> { sb.append('/'); i += 2 }
                        'b' -> { sb.append('\b'); i += 2 }
                        'f' -> { sb.append('\u000C'); i += 2 }
                        'n' -> { sb.append('\n'); i += 2 }
                        'r' -> { sb.append('\r'); i += 2 }
                        't' -> { sb.append('\t'); i += 2 }
                        'u' -> {
                            val hex = objek.substring(
                                i + 2, minOf(i + 6, objek.length)
                            )
                            val kode = hex.toIntOrNull(16)
                            if (kode == null) return null
                            sb.append(kode.toChar())
                            i += 6
                        }
                        else -> return null
                    }
                }
                else -> { sb.append(c); i++ }
            }
        }
        return null
    }

    /** Nilai angka bulat satu kunci di objek JSON datar, atau null. */
    private fun nilaiAngkaJson(objek: String, kunci: String): Int? {
        val pola = "\"$kunci\""
        var i = objek.indexOf(pola)
        if (i < 0) return null
        i += pola.length
        while (i < objek.length && objek[i] in " \t\n\r:") i++
        val mulai = i
        if (i < objek.length && objek[i] == '-') i++
        while (i < objek.length && objek[i].isDigit()) i++
        if (i == mulai) return null
        return objek.substring(mulai, i).toIntOrNull()
    }
}
