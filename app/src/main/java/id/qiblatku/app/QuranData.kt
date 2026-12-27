package id.qiblatku.app

/**
 * Metadata Al-Qur'an untuk fitur Belajar Qiblatku (logika murni, tanpa
 * Android, agar dapat diuji dengan unit test JVM).
 *
 * Sumber dan lisensi teks yang dipakai fitur ini:
 * - Teks Arab: Tanzil Quran Text (Uthmani), versi 1.1, lisensi
 *   Creative Commons Attribution (CC BY) 3.0, dari tanzil.net,
 *   varian dengan tanda waqaf (pause marks), tanda sajdah, dan
 *   tanda rubu' (diunduh dengan opsi marks/sajdah/rub Tanzil).
 *   Berkas aset dipakai verbatim (tidak diubah sama sekali), sesuai
 *   syarat lisensinya; berkas ini hanya memuat metadata dan parser-nya.
 *   Koreksi v1.0.1: berkas sebelumnya diunduh tanpa tanda waqaf,
 *   sehingga orang awam merasa tanda bacanya kurang.
 * - Terjemahan Bahasa Indonesia: terjemahan Kementerian Agama Republik
 *   Indonesia yang didistribusikan melalui Tanzil, untuk pemakaian
 *   non-komersial.
 * - Metadata surah (nama Arab, jumlah ayat, Makkiyah/Madaniyah):
 *   Tanzil quran-data.xml, lisensi CC BY.
 * Nama Latin memakai ejaan Indonesia yang umum dan arti nama surah
 * memakai arti baku Bahasa Indonesia.
 */
data class SurahInfo(
    val number: Int,
    val latinName: String,
    val arabicName: String,
    val meaning: String,
    val ayahCount: Int,
    /** "Makkiyah" atau "Madaniyah". */
    val revelation: String
)

object QuranData {

    /** Jumlah seluruh ayat Al-Qur'an menurut metadata Tanzil. */
    const val TOTAL_AYAHS: Int = 6236

    /**
     * Basmalah persis seperti tertulis di berkas Tanzil Uthmani.
     *
     * Koreksi pengguna v1.0.1 ("basmallah itu malah masuk ayat"):
     * berkas Tanzil menempelkan basmalah di awal teks ayat 1 semua
     * surah kecuali At-Taubah (9), termasuk surah yang basmalahnya
     * bukan ayat. Penomoran ayatnya sendiri sudah benar (total
     * 6236), tetapi tampilannya membuat basmalah terbaca sebagai
     * bagian ayat 1. Karena itu basmalah dipisahkan saat TAMPIL:
     * menjadi kepala surah tanpa nomor, dan ayat 1 tampil bersih.
     * Berkas aset tidak diubah (verbatim). Pengecualian:
     * - Al-Fatihah (1): basmalah adalah ayat 1, tetap bernomor.
     * - At-Taubah (9): tanpa basmalah.
     * - An-Naml ayat 30: basmalah di tengah ayat, tidak disentuh
     *   (pemisahan hanya untuk awalan ayat 1).
     * Penanda ayat dan terakhir dibaca tidak perlu dimigrasi karena
     * nomor ayat tidak pernah bergeser.
     */
    // Ditulis sebagai escape Unicode agar urutan harakatnya persis
    // sama dengan berkas Tanzil (syaddah sebelum fathah).
    const val BASMALAH: String =
        "\u0628\u0650\u0633\u0652\u0645\u0650 \u0671\u0644\u0644\u0651\u064E\u0647\u0650 \u0671\u0644\u0631\u0651\u064E\u062D\u0652\u0645\u064E\u0670\u0646\u0650 \u0671\u0644\u0631\u0651\u064E\u062D\u0650\u064A\u0645\u0650"

    /** True bila surah diawali basmalah kepala surah (bukan ayat). */
    fun hasBasmalahHeader(surahNumber: Int): Boolean =
        surahNumber != 1 && surahNumber != 9

    /**
     * Teks ayat untuk ditampilkan: awalan basmalah pada ayat 1
     * surah berkepala basmalah dilepas (ditampilkan terpisah tanpa
     * nomor). Ayat lain, Al-Fatihah ayat 1, dan An-Naml ayat 30
     * dikembalikan apa adanya.
     */
    fun displayAyahText(surahNumber: Int, ayahNumber: Int, raw: String): String {
        if (ayahNumber != 1 || !hasBasmalahHeader(surahNumber)) return raw
        if (!raw.startsWith(BASMALAH)) return raw
        return raw.removePrefix(BASMALAH).trimStart()
    }

    /** Tanda waqaf mushaf (U+06D6..U+06DC) ada di teks ini? */
    fun hasWaqafMarks(text: String): Boolean =
        text.any { it.code in 0x06D6..0x06DC }

    /** Ke-114 surah, urut menurut mushaf. */
    val SURAHS: List<SurahInfo> = listOf(
        SurahInfo(1, "Al-Fatihah", "الفاتحة", "Pembuka", 7, "Makkiyah"),
        SurahInfo(2, "Al-Baqarah", "البقرة", "Sapi Betina", 286, "Madaniyah"),
        SurahInfo(3, "Ali 'Imran", "آل عمران", "Keluarga Imran", 200, "Madaniyah"),
        SurahInfo(4, "An-Nisa'", "النساء", "Wanita", 176, "Madaniyah"),
        SurahInfo(5, "Al-Ma'idah", "المائدة", "Hidangan", 120, "Madaniyah"),
        SurahInfo(6, "Al-An'am", "الأنعام", "Binatang Ternak", 165, "Makkiyah"),
        SurahInfo(7, "Al-A'raf", "الأعراف", "Tempat-tempat Tinggi", 206, "Makkiyah"),
        SurahInfo(8, "Al-Anfal", "الأنفال", "Harta Rampasan Perang", 75, "Madaniyah"),
        SurahInfo(9, "At-Taubah", "التوبة", "Pengampunan", 129, "Madaniyah"),
        SurahInfo(10, "Yunus", "يونس", "Nabi Yunus", 109, "Makkiyah"),
        SurahInfo(11, "Hud", "هود", "Nabi Hud", 123, "Makkiyah"),
        SurahInfo(12, "Yusuf", "يوسف", "Nabi Yusuf", 111, "Makkiyah"),
        SurahInfo(13, "Ar-Ra'd", "الرعد", "Guruh", 43, "Madaniyah"),
        SurahInfo(14, "Ibrahim", "ابراهيم", "Nabi Ibrahim", 52, "Makkiyah"),
        SurahInfo(15, "Al-Hijr", "الحجر", "Al-Hijr", 99, "Makkiyah"),
        SurahInfo(16, "An-Nahl", "النحل", "Lebah", 128, "Makkiyah"),
        SurahInfo(17, "Al-Isra'", "الإسراء", "Memperjalankan di Malam Hari", 111, "Makkiyah"),
        SurahInfo(18, "Al-Kahf", "الكهف", "Gua", 110, "Makkiyah"),
        SurahInfo(19, "Maryam", "مريم", "Maryam", 98, "Makkiyah"),
        SurahInfo(20, "Thaha", "طه", "Thaha", 135, "Makkiyah"),
        SurahInfo(21, "Al-Anbiya'", "الأنبياء", "Para Nabi", 112, "Makkiyah"),
        SurahInfo(22, "Al-Hajj", "الحج", "Haji", 78, "Madaniyah"),
        SurahInfo(23, "Al-Mu'minun", "المؤمنون", "Orang-orang Mukmin", 118, "Makkiyah"),
        SurahInfo(24, "An-Nur", "النور", "Cahaya", 64, "Madaniyah"),
        SurahInfo(25, "Al-Furqan", "الفرقان", "Pembeda", 77, "Makkiyah"),
        SurahInfo(26, "Asy-Syu'ara'", "الشعراء", "Para Penyair", 227, "Makkiyah"),
        SurahInfo(27, "An-Naml", "النمل", "Semut", 93, "Makkiyah"),
        SurahInfo(28, "Al-Qashash", "القصص", "Kisah-kisah", 88, "Makkiyah"),
        SurahInfo(29, "Al-'Ankabut", "العنكبوت", "Laba-laba", 69, "Makkiyah"),
        SurahInfo(30, "Ar-Rum", "الروم", "Bangsa Romawi", 60, "Makkiyah"),
        SurahInfo(31, "Luqman", "لقمان", "Luqman", 34, "Makkiyah"),
        SurahInfo(32, "As-Sajdah", "السجدة", "Sujud", 30, "Makkiyah"),
        SurahInfo(33, "Al-Ahzab", "الأحزاب", "Golongan-golongan yang Bersekutu", 73, "Madaniyah"),
        SurahInfo(34, "Saba'", "سبإ", "Kaum Saba'", 54, "Makkiyah"),
        SurahInfo(35, "Fathir", "فاطر", "Pencipta", 45, "Makkiyah"),
        SurahInfo(36, "Yasin", "يس", "Yasin", 83, "Makkiyah"),
        SurahInfo(37, "Ash-Shaffat", "الصافات", "Barisan-barisan", 182, "Makkiyah"),
        SurahInfo(38, "Shad", "ص", "Shad", 88, "Makkiyah"),
        SurahInfo(39, "Az-Zumar", "الزمر", "Rombongan-rombongan", 75, "Makkiyah"),
        SurahInfo(40, "Ghafir", "غافر", "Maha Pengampun", 85, "Makkiyah"),
        SurahInfo(41, "Fushshilat", "فصلت", "Dijelaskan", 54, "Makkiyah"),
        SurahInfo(42, "Asy-Syura", "الشورى", "Musyawarah", 53, "Makkiyah"),
        SurahInfo(43, "Az-Zukhruf", "الزخرف", "Perhiasan", 89, "Makkiyah"),
        SurahInfo(44, "Ad-Dukhan", "الدخان", "Kabut", 59, "Makkiyah"),
        SurahInfo(45, "Al-Jatsiyah", "الجاثية", "Berlutut", 37, "Makkiyah"),
        SurahInfo(46, "Al-Ahqaf", "الأحقاف", "Bukit Pasir", 35, "Makkiyah"),
        SurahInfo(47, "Muhammad", "محمد", "Nabi Muhammad", 38, "Madaniyah"),
        SurahInfo(48, "Al-Fath", "الفتح", "Kemenangan", 29, "Madaniyah"),
        SurahInfo(49, "Al-Hujurat", "الحجرات", "Kamar-kamar", 18, "Madaniyah"),
        SurahInfo(50, "Qaf", "ق", "Qaf", 45, "Makkiyah"),
        SurahInfo(51, "Adz-Dzariyat", "الذاريات", "Angin yang Menerbangkan", 60, "Makkiyah"),
        SurahInfo(52, "Ath-Thur", "الطور", "Bukit", 49, "Makkiyah"),
        SurahInfo(53, "An-Najm", "النجم", "Bintang", 62, "Makkiyah"),
        SurahInfo(54, "Al-Qamar", "القمر", "Bulan", 55, "Makkiyah"),
        SurahInfo(55, "Ar-Rahman", "الرحمن", "Maha Pengasih", 78, "Madaniyah"),
        SurahInfo(56, "Al-Waqi'ah", "الواقعة", "Hari Kiamat", 96, "Makkiyah"),
        SurahInfo(57, "Al-Hadid", "الحديد", "Besi", 29, "Madaniyah"),
        SurahInfo(58, "Al-Mujadilah", "المجادلة", "Wanita yang Mengajukan Gugatan", 22, "Madaniyah"),
        SurahInfo(59, "Al-Hasyr", "الحشر", "Pengusiran", 24, "Madaniyah"),
        SurahInfo(60, "Al-Mumtahanah", "الممتحنة", "Perempuan yang Diuji", 13, "Madaniyah"),
        SurahInfo(61, "Ash-Shaff", "الصف", "Barisan", 14, "Madaniyah"),
        SurahInfo(62, "Al-Jumu'ah", "الجمعة", "Hari Jumat", 11, "Madaniyah"),
        SurahInfo(63, "Al-Munafiqun", "المنافقون", "Orang-orang Munafik", 11, "Madaniyah"),
        SurahInfo(64, "At-Taghabun", "التغابن", "Hari Ditampakkannya Kesalahan-kesalahan", 18, "Madaniyah"),
        SurahInfo(65, "Ath-Thalaq", "الطلاق", "Talak", 12, "Madaniyah"),
        SurahInfo(66, "At-Tahrim", "التحريم", "Pengharaman", 12, "Madaniyah"),
        SurahInfo(67, "Al-Mulk", "الملك", "Kerajaan", 30, "Makkiyah"),
        SurahInfo(68, "Al-Qalam", "القلم", "Pena", 52, "Makkiyah"),
        SurahInfo(69, "Al-Haqqah", "الحاقة", "Hari Kiamat yang Pasti Terjadi", 52, "Makkiyah"),
        SurahInfo(70, "Al-Ma'arij", "المعارج", "Tempat-tempat Naik", 44, "Makkiyah"),
        SurahInfo(71, "Nuh", "نوح", "Nabi Nuh", 28, "Makkiyah"),
        SurahInfo(72, "Al-Jinn", "الجن", "Jin", 28, "Makkiyah"),
        SurahInfo(73, "Al-Muzzammil", "المزمل", "Orang yang Berselimut", 20, "Makkiyah"),
        SurahInfo(74, "Al-Muddatstsir", "المدثر", "Orang yang Berkemul", 56, "Makkiyah"),
        SurahInfo(75, "Al-Qiyamah", "القيامة", "Hari Kiamat", 40, "Makkiyah"),
        SurahInfo(76, "Al-Insan", "الانسان", "Manusia", 31, "Madaniyah"),
        SurahInfo(77, "Al-Mursalat", "المرسلات", "Malaikat-malaikat yang Diutus", 50, "Makkiyah"),
        SurahInfo(78, "An-Naba'", "النبإ", "Berita Besar", 40, "Makkiyah"),
        SurahInfo(79, "An-Nazi'at", "النازعات", "Malaikat yang Mencabut dengan Keras", 46, "Makkiyah"),
        SurahInfo(80, "'Abasa", "عبس", "Bermuka Masam", 42, "Makkiyah"),
        SurahInfo(81, "At-Takwir", "التكوير", "Menggulung", 29, "Makkiyah"),
        SurahInfo(82, "Al-Infithar", "الإنفطار", "Terbelah", 19, "Makkiyah"),
        SurahInfo(83, "Al-Muthaffifin", "المطففين", "Orang-orang yang Curang", 36, "Makkiyah"),
        SurahInfo(84, "Al-Insyiqaq", "الإنشقاق", "Terbelah", 25, "Makkiyah"),
        SurahInfo(85, "Al-Buruj", "البروج", "Gugusan Bintang", 22, "Makkiyah"),
        SurahInfo(86, "Ath-Thariq", "الطارق", "Yang Datang di Malam Hari", 17, "Makkiyah"),
        SurahInfo(87, "Al-A'la", "الأعلى", "Yang Paling Tinggi", 19, "Makkiyah"),
        SurahInfo(88, "Al-Ghasyiyah", "الغاشية", "Hari Pembalasan", 26, "Makkiyah"),
        SurahInfo(89, "Al-Fajr", "الفجر", "Fajar", 30, "Makkiyah"),
        SurahInfo(90, "Al-Balad", "البلد", "Negeri", 20, "Makkiyah"),
        SurahInfo(91, "Asy-Syams", "الشمس", "Matahari", 15, "Makkiyah"),
        SurahInfo(92, "Al-Lail", "الليل", "Malam", 21, "Makkiyah"),
        SurahInfo(93, "Adh-Dhuha", "الضحى", "Waktu Dhuha", 11, "Makkiyah"),
        SurahInfo(94, "Asy-Syarh", "الشرح", "Kelapangan", 8, "Makkiyah"),
        SurahInfo(95, "At-Tin", "التين", "Buah Tin", 8, "Makkiyah"),
        SurahInfo(96, "Al-'Alaq", "العلق", "Segumpal Darah", 19, "Makkiyah"),
        SurahInfo(97, "Al-Qadr", "القدر", "Kemuliaan", 5, "Makkiyah"),
        SurahInfo(98, "Al-Bayyinah", "البينة", "Bukti yang Nyata", 8, "Madaniyah"),
        SurahInfo(99, "Az-Zalzalah", "الزلزلة", "Kegoncangan", 8, "Madaniyah"),
        SurahInfo(100, "Al-'Adiyat", "العاديات", "Kuda Perang yang Berlari Kencang", 11, "Makkiyah"),
        SurahInfo(101, "Al-Qari'ah", "القارعة", "Hari Kiamat", 11, "Makkiyah"),
        SurahInfo(102, "At-Takatsur", "التكاثر", "Bermegah-megahan", 8, "Makkiyah"),
        SurahInfo(103, "Al-'Ashr", "العصر", "Masa", 3, "Makkiyah"),
        SurahInfo(104, "Al-Humazah", "الهمزة", "Pengumpat", 9, "Makkiyah"),
        SurahInfo(105, "Al-Fil", "الفيل", "Gajah", 5, "Makkiyah"),
        SurahInfo(106, "Quraisy", "قريش", "Suku Quraisy", 4, "Makkiyah"),
        SurahInfo(107, "Al-Ma'un", "الماعون", "Barang-barang yang Berguna", 7, "Makkiyah"),
        SurahInfo(108, "Al-Kautsar", "الكوثر", "Nikmat yang Banyak", 3, "Makkiyah"),
        SurahInfo(109, "Al-Kafirun", "الكافرون", "Orang-orang Kafir", 6, "Makkiyah"),
        SurahInfo(110, "An-Nashr", "النصر", "Pertolongan", 3, "Madaniyah"),
        SurahInfo(111, "Al-Lahab", "المسد", "Gejolak Api", 5, "Makkiyah"),
        SurahInfo(112, "Al-Ikhlash", "الإخلاص", "Ikhlas", 4, "Makkiyah"),
        SurahInfo(113, "Al-Falaq", "الفلق", "Waktu Subuh", 5, "Makkiyah"),
        SurahInfo(114, "An-Nas", "الناس", "Manusia", 6, "Makkiyah"),
    )

    /** Surah nomor [number] (1..114); melempar IllegalArgumentException bila di luar rentang. */
    fun surah(number: Int): SurahInfo {
        require(number in 1..SURAHS.size) { "Nomor surah di luar rentang 1..114: $number" }
        return SURAHS[number - 1]
    }

    /**
     * Pencarian surah yang toleran: huruf besar/kecil, tanda baca,
     * apostrof, tanda hubung, dan spasi diabaikan, sehingga "baqarah",
     * "Al-Baqarah", dan "al baqarah" sama-sama menemukan Al-Baqarah.
     * Yang dicocokkan: nama Latin, arti nama, dan nama Arab (harakat
     * diabaikan). Query berupa angka murni dicocokkan persis dengan
     * nomor surah (mis. "2" hanya menemukan Al-Baqarah). Query kosong
     * (atau hanya tanda baca/spasi) mengembalikan semua surah.
     */
    fun searchSurahs(query: String): List<SurahInfo> {
        val q = normalize(query)
        if (q.isEmpty()) return SURAHS
        if (q.all { it.isDigit() }) {
            val n = q.toIntOrNull() ?: return emptyList()
            return SURAHS.filter { it.number == n }
        }
        return SURAHS.filter {
            normalize(it.latinName).contains(q) ||
                normalize(it.meaning).contains(q) ||
                normalize(it.arabicName).contains(q)
        }
    }

    /**
     * Mem-parse baris format Tanzil "surah|ayah|teks" menjadi peta
     * nomor surah -> daftar teks ayat yang urut menurut nomor ayat,
     * dengan kunci surah menaik.
     *
     * Baris kosong, baris komentar (diawali '#'), dan baris rusak
     * (bukan tiga kolom, nomor bukan angka, surah di luar 1..114,
     * ayat < 1, atau teks kosong) diabaikan. Bila satu ayat muncul
     * lebih dari sekali, kemunculan pertama yang dipakai.
     *
     * Teks ayat TIDAK diubah sama sekali (verbatim, termasuk spasi di
     * dalamnya), sesuai syarat lisensi teks Tanzil.
     */
    fun parseAyahLines(lines: Sequence<String>): Map<Int, List<String>> {
        val bySurah = mutableMapOf<Int, MutableMap<Int, String>>()
        for (line in lines) {
            if (line.isBlank() || line.trimStart().startsWith("#")) continue
            val parts = line.split("|", limit = 3)
            if (parts.size < 3) continue
            val surahNumber = parts[0].trim().toIntOrNull() ?: continue
            val ayahNumber = parts[1].trim().toIntOrNull() ?: continue
            val text = parts[2]
            if (surahNumber !in 1..SURAHS.size || ayahNumber < 1 || text.isEmpty()) continue
            val ayahs = bySurah.getOrPut(surahNumber) { mutableMapOf() }
            if (ayahNumber !in ayahs) ayahs[ayahNumber] = text
        }
        val result = LinkedHashMap<Int, List<String>>()
        for (surahNumber in bySurah.keys.sorted()) {
            val ayahs = bySurah.getValue(surahNumber)
            result[surahNumber] = ayahs.keys.sorted().map { ayahs.getValue(it) }
        }
        return result
    }

    /**
     * Menormalisasi teks untuk pencarian: huruf kecil, hanya huruf dan
     * angka yang dipertahankan (tanda baca, apostrof, tanda hubung,
     * spasi, dan harakat Arab dibuang).
     */
    internal fun normalize(text: String): String =
        text.lowercase().filter { it.isLetterOrDigit() }
}
