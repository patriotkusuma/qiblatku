package id.qiblatku.app

/**
 * Data Belajar Qiblatku (logika murni, tanpa Android, agar dapat diuji
 * dengan unit test JVM): Asmaul Husna, hadits harian, dan rujukan ayat
 * harian.
 *
 * Pendekatan sumber (sejalan dengan DuaData): teks Arab adalah teks
 * klasik yang masyhur; ejaan Latin dan arti/terjemahan Bahasa Indonesia
 * ditulis sendiri untuk proyek ini, tidak menyalin kompilasi atau
 * terjemahan berhak cipta dari aplikasi/situs lain. Setiap hadits
 * mencantumkan perawi (dan nomor bila yakin) agar dapat ditelusuri.
 * Urutan Asmaul Husna mengikuti urutan baku yang masyhur
 * (Ar-Rahman sampai Ash-Shabur).
 */
data class AsmaulHusna(
    val number: Int,
    val arabic: String,
    val latin: String,
    val meaning: String
)

/** Alias agar [BelajarData.HadithDaily] juga dapat dirujuk tanpa kualifikasi objek. */
typealias HadithDaily = BelajarData.HadithDaily

object BelajarData {

    /** Ke-99 Asmaul Husna, urut baku, teks Arab berharakat. */
    val ASMAUL_HUSNA: List<AsmaulHusna> = listOf(
        AsmaulHusna(1, "الرَّحْمَنُ", "Ar-Rahman", "Yang Maha Pengasih"),
        AsmaulHusna(2, "الرَّحِيمُ", "Ar-Rahim", "Yang Maha Penyayang"),
        AsmaulHusna(3, "الْمَلِكُ", "Al-Malik", "Yang Maha Merajai"),
        AsmaulHusna(4, "الْقُدُّوسُ", "Al-Quddus", "Yang Maha Suci"),
        AsmaulHusna(5, "السَّلَامُ", "As-Salam", "Yang Maha Memberi Kesejahteraan"),
        AsmaulHusna(6, "الْمُؤْمِنُ", "Al-Mu'min", "Yang Maha Memberi Keamanan"),
        AsmaulHusna(7, "الْمُهَيْمِنُ", "Al-Muhaimin", "Yang Maha Mengawasi dan Memelihara"),
        AsmaulHusna(8, "الْعَزِيزُ", "Al-'Aziz", "Yang Maha Perkasa"),
        AsmaulHusna(9, "الْجَبَّارُ", "Al-Jabbar", "Yang Maha Memaksakan Kehendak"),
        AsmaulHusna(10, "الْمُتَكَبِّرُ", "Al-Mutakabbir", "Yang Maha Memiliki Kebesaran"),
        AsmaulHusna(11, "الْخَالِقُ", "Al-Khaliq", "Yang Maha Pencipta"),
        AsmaulHusna(12, "الْبَارِئُ", "Al-Bari'", "Yang Maha Mengadakan dari Ketiadaan"),
        AsmaulHusna(13, "الْمُصَوِّرُ", "Al-Mushawwir", "Yang Maha Membentuk Rupa"),
        AsmaulHusna(14, "الْغَفَّارُ", "Al-Ghaffar", "Yang Maha Pengampun"),
        AsmaulHusna(15, "الْقَهَّارُ", "Al-Qahhar", "Yang Maha Menundukkan"),
        AsmaulHusna(16, "الْوَهَّابُ", "Al-Wahhab", "Yang Maha Pemberi Karunia"),
        AsmaulHusna(17, "الرَّزَّاقُ", "Ar-Razzaq", "Yang Maha Pemberi Rezeki"),
        AsmaulHusna(18, "الْفَتَّاحُ", "Al-Fattah", "Yang Maha Membuka dan Pemberi Keputusan"),
        AsmaulHusna(19, "الْعَلِيمُ", "Al-'Alim", "Yang Maha Mengetahui"),
        AsmaulHusna(20, "الْقَابِضُ", "Al-Qabidh", "Yang Maha Menyempitkan Rezeki"),
        AsmaulHusna(21, "الْبَاسِطُ", "Al-Basith", "Yang Maha Melapangkan Rezeki"),
        AsmaulHusna(22, "الْخَافِضُ", "Al-Khafidh", "Yang Maha Merendahkan"),
        AsmaulHusna(23, "الرَّافِعُ", "Ar-Rafi'", "Yang Maha Meninggikan"),
        AsmaulHusna(24, "الْمُعِزُّ", "Al-Mu'izz", "Yang Maha Memuliakan"),
        AsmaulHusna(25, "الْمُذِلُّ", "Al-Mudzill", "Yang Maha Menghinakan"),
        AsmaulHusna(26, "السَّمِيعُ", "As-Sami'", "Yang Maha Mendengar"),
        AsmaulHusna(27, "الْبَصِيرُ", "Al-Bashir", "Yang Maha Melihat"),
        AsmaulHusna(28, "الْحَكَمُ", "Al-Hakam", "Yang Maha Menetapkan Hukum"),
        AsmaulHusna(29, "الْعَدْلُ", "Al-'Adl", "Yang Maha Adil"),
        AsmaulHusna(30, "اللَّطِيفُ", "Al-Lathif", "Yang Maha Lembut"),
        AsmaulHusna(31, "الْخَبِيرُ", "Al-Khabir", "Yang Maha Mengetahui dengan Teliti"),
        AsmaulHusna(32, "الْحَلِيمُ", "Al-Halim", "Yang Maha Penyantun"),
        AsmaulHusna(33, "الْعَظِيمُ", "Al-'Azhim", "Yang Maha Agung"),
        AsmaulHusna(34, "الْغَفُورُ", "Al-Ghafur", "Yang Maha Pengampun"),
        AsmaulHusna(35, "الشَّكُورُ", "Asy-Syakur", "Yang Maha Menghargai Syukur Hamba-Nya"),
        AsmaulHusna(36, "الْعَلِيُّ", "Al-'Aliyy", "Yang Maha Tinggi"),
        AsmaulHusna(37, "الْكَبِيرُ", "Al-Kabir", "Yang Maha Besar"),
        AsmaulHusna(38, "الْحَفِيظُ", "Al-Hafizh", "Yang Maha Menjaga"),
        AsmaulHusna(39, "الْمُقِيتُ", "Al-Muqit", "Yang Maha Pemberi Kecukupan"),
        AsmaulHusna(40, "الْحَسِيبُ", "Al-Hasib", "Yang Maha Membuat Perhitungan"),
        AsmaulHusna(41, "الْجَلِيلُ", "Al-Jalil", "Yang Maha Luhur"),
        AsmaulHusna(42, "الْكَرِيمُ", "Al-Karim", "Yang Maha Mulia dan Dermawan"),
        AsmaulHusna(43, "الرَّقِيبُ", "Ar-Raqib", "Yang Maha Mengawasi"),
        AsmaulHusna(44, "الْمُجِيبُ", "Al-Mujib", "Yang Maha Mengabulkan Doa"),
        AsmaulHusna(45, "الْوَاسِعُ", "Al-Wasi'", "Yang Maha Luas"),
        AsmaulHusna(46, "الْحَكِيمُ", "Al-Hakim", "Yang Maha Bijaksana"),
        AsmaulHusna(47, "الْوَدُودُ", "Al-Wadud", "Yang Maha Mencintai"),
        AsmaulHusna(48, "الْمَجِيدُ", "Al-Majid", "Yang Maha Mulia"),
        AsmaulHusna(49, "الْبَاعِثُ", "Al-Ba'its", "Yang Maha Membangkitkan"),
        AsmaulHusna(50, "الشَّهِيدُ", "Asy-Syahid", "Yang Maha Menyaksikan"),
        AsmaulHusna(51, "الْحَقُّ", "Al-Haqq", "Yang Maha Benar"),
        AsmaulHusna(52, "الْوَكِيلُ", "Al-Wakil", "Yang Maha Memelihara dan Menjamin Urusan"),
        AsmaulHusna(53, "الْقَوِيُّ", "Al-Qawiyy", "Yang Maha Kuat"),
        AsmaulHusna(54, "الْمَتِينُ", "Al-Matin", "Yang Maha Kokoh"),
        AsmaulHusna(55, "الْوَلِيُّ", "Al-Waliyy", "Yang Maha Melindungi dan Menolong"),
        AsmaulHusna(56, "الْحَمِيدُ", "Al-Hamid", "Yang Maha Terpuji"),
        AsmaulHusna(57, "الْمُحْصِي", "Al-Muhshi", "Yang Maha Menghitung Segala Sesuatu"),
        AsmaulHusna(58, "الْمُبْدِئُ", "Al-Mubdi'", "Yang Maha Memulai Penciptaan"),
        AsmaulHusna(59, "الْمُعِيدُ", "Al-Mu'id", "Yang Maha Menghidupkan Kembali"),
        AsmaulHusna(60, "الْمُحْيِي", "Al-Muhyi", "Yang Maha Menghidupkan"),
        AsmaulHusna(61, "الْمُمِيتُ", "Al-Mumit", "Yang Maha Mematikan"),
        AsmaulHusna(62, "الْحَيُّ", "Al-Hayy", "Yang Maha Hidup"),
        AsmaulHusna(63, "الْقَيُّومُ", "Al-Qayyum", "Yang Maha Berdiri Sendiri dan Mengurus Makhluk-Nya"),
        AsmaulHusna(64, "الْوَاجِدُ", "Al-Wajid", "Yang Maha Kaya, Tidak Kekurangan Apa Pun"),
        // الْمَاجِدُ dibedakan ejaannya dari nomor 48 (الْمَجِيدُ) agar tidak rancu.
        AsmaulHusna(65, "الْمَاجِدُ", "Al-Maajid", "Yang Maha Agung dan Mulia"),
        AsmaulHusna(66, "الْوَاحِدُ", "Al-Wahid", "Yang Maha Esa"),
        AsmaulHusna(67, "الْأَحَدُ", "Al-Ahad", "Yang Maha Tunggal"),
        AsmaulHusna(68, "الصَّمَدُ", "Ash-Shamad", "Yang Maha Dibutuhkan, Tempat Bergantung Segala Sesuatu"),
        AsmaulHusna(69, "الْقَادِرُ", "Al-Qadir", "Yang Maha Kuasa Menentukan"),
        AsmaulHusna(70, "الْمُقْتَدِرُ", "Al-Muqtadir", "Yang Maha Berkuasa Mutlak"),
        AsmaulHusna(71, "الْمُقَدِّمُ", "Al-Muqaddim", "Yang Maha Mendahulukan"),
        AsmaulHusna(72, "الْمُؤَخِّرُ", "Al-Mu'akhkhir", "Yang Maha Mengakhirkan"),
        AsmaulHusna(73, "الْأَوَّلُ", "Al-Awwal", "Yang Maha Awal"),
        AsmaulHusna(74, "الْآخِرُ", "Al-Akhir", "Yang Maha Akhir"),
        AsmaulHusna(75, "الظَّاهِرُ", "Az-Zhahir", "Yang Maha Nyata"),
        AsmaulHusna(76, "الْبَاطِنُ", "Al-Bathin", "Yang Maha Tersembunyi"),
        AsmaulHusna(77, "الْوَالِي", "Al-Wali", "Yang Maha Menguasai Segala Urusan"),
        AsmaulHusna(78, "الْمُتَعَالِي", "Al-Muta'ali", "Yang Maha Tinggi, Suci dari Segala Kekurangan"),
        AsmaulHusna(79, "الْبَرُّ", "Al-Barr", "Yang Maha Melimpahkan Kebajikan"),
        AsmaulHusna(80, "التَّوَّابُ", "At-Tawwab", "Yang Maha Menerima Tobat"),
        AsmaulHusna(81, "الْمُنْتَقِمُ", "Al-Muntaqim", "Yang Maha Memberi Balasan kepada yang Durhaka"),
        AsmaulHusna(82, "الْعَفُوُّ", "Al-'Afuww", "Yang Maha Pemaaf dan Menghapus Kesalahan"),
        AsmaulHusna(83, "الرَّؤُوفُ", "Ar-Ra'uf", "Yang Maha Pengasih dan Penyantun"),
        AsmaulHusna(84, "مَالِكُ الْمُلْكِ", "Malikul Mulk", "Yang Maha Merajai Kerajaan, Pemilik Segala Kekuasaan"),
        AsmaulHusna(85, "ذُو الْجَلَالِ وَالْإِكْرَامِ", "Dzul Jalali wal Ikram", "Yang Maha Memiliki Keagungan dan Kemuliaan"),
        AsmaulHusna(86, "الْمُقْسِطُ", "Al-Muqsith", "Yang Maha Adil dan Pemberi Keadilan"),
        AsmaulHusna(87, "الْجَامِعُ", "Al-Jami'", "Yang Maha Mengumpulkan"),
        AsmaulHusna(88, "الْغَنِيُّ", "Al-Ghaniyy", "Yang Maha Kaya"),
        AsmaulHusna(89, "الْمُغْنِي", "Al-Mughni", "Yang Maha Memberi Kekayaan dan Kecukupan"),
        AsmaulHusna(90, "الْمَانِعُ", "Al-Mani'", "Yang Maha Mencegah dan Melindungi"),
        AsmaulHusna(91, "الضَّارُّ", "Adh-Dharr", "Yang Maha Memberi Mudarat dengan Kehendak-Nya"),
        AsmaulHusna(92, "النَّافِعُ", "An-Nafi'", "Yang Maha Memberi Manfaat"),
        AsmaulHusna(93, "النُّورُ", "An-Nur", "Yang Maha Memberi Cahaya"),
        AsmaulHusna(94, "الْهَادِي", "Al-Hadi", "Yang Maha Memberi Petunjuk"),
        AsmaulHusna(95, "الْبَدِيعُ", "Al-Badi'", "Yang Maha Menciptakan Tanpa Contoh Sebelumnya"),
        AsmaulHusna(96, "الْبَاقِي", "Al-Baqi", "Yang Maha Kekal"),
        AsmaulHusna(97, "الْوَارِثُ", "Al-Warits", "Yang Maha Mewarisi Segala Sesuatu"),
        AsmaulHusna(98, "الرَّشِيدُ", "Ar-Rasyid", "Yang Maha Membimbing kepada Kebenaran"),
        AsmaulHusna(99, "الصَّبُورُ", "Ash-Shabur", "Yang Maha Sabar")
    )

    /** Hadits pendek untuk ditampilkan bergiliran setiap hari. */
    data class HadithDaily(
        val arabic: String,
        val translation: String,
        val source: String
    )

    /** Hadits-hadits pendek yang masyhur; terjemahan ditulis sendiri. */
    val HADITHS: List<HadithDaily> = listOf(
        HadithDaily(
            "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            "Sesungguhnya setiap amal tergantung niatnya, dan setiap orang hanya mendapatkan apa yang ia niatkan.",
            "HR. Bukhari no. 1; Muslim no. 1907"
        ),
        HadithDaily(
            "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            "Kesucian (kebersihan) adalah separuh keimanan.",
            "HR. Muslim no. 223"
        ),
        HadithDaily(
            "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            "Senyummu di hadapan saudaramu adalah sedekah bagimu.",
            "HR. Tirmidzi no. 1956"
        ),
        HadithDaily(
            "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            "Sebaik-baik kalian adalah orang yang belajar Al-Qur'an dan mengajarkannya.",
            "HR. Bukhari no. 5027"
        ),
        HadithDaily(
            "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            "Mudahkanlah dan jangan mempersulit; berilah kabar gembira dan jangan membuat orang lari.",
            "HR. Bukhari no. 69; Muslim no. 1734"
        ),
        HadithDaily(
            "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            "Tidak sempurna iman salah seorang di antara kalian hingga ia mencintai untuk saudaranya apa yang ia cintai untuk dirinya sendiri.",
            "HR. Bukhari no. 13; Muslim no. 45"
        ),
        HadithDaily(
            "الْمُسْلِمُ أَخُو الْمُسْلِمِ، لَا يَظْلِمُهُ وَلَا يُسْلِمُهُ",
            "Seorang muslim adalah saudara bagi muslim lainnya; ia tidak menzaliminya dan tidak membiarkannya (dalam kesulitan).",
            "HR. Bukhari no. 2442; Muslim no. 2580"
        ),
        HadithDaily(
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            "Barang siapa beriman kepada Allah dan hari akhir, hendaklah ia berkata yang baik atau diam.",
            "HR. Bukhari no. 6018; Muslim no. 47"
        ),
        HadithDaily(
            "الدِّينُ النَّصِيحَةُ",
            "Agama itu adalah nasihat (ketulusan).",
            "HR. Muslim no. 55"
        ),
        HadithDaily(
            "إِنَّ اللَّهَ جَمِيلٌ يُحِبُّ الْجَمَالَ",
            "Sesungguhnya Allah itu indah dan menyukai keindahan.",
            "HR. Muslim no. 91"
        ),
        HadithDaily(
            "الْيَدُ الْعُلْيَا خَيْرٌ مِنَ الْيَدِ السُّفْلَى",
            "Tangan di atas (yang memberi) lebih baik daripada tangan di bawah (yang menerima).",
            "HR. Bukhari no. 1429; Muslim no. 1033"
        ),
        HadithDaily(
            "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            "Doa adalah ibadah itu sendiri.",
            "HR. Abu Dawud; Tirmidzi"
        ),
        HadithDaily(
            "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ",
            "Orang yang kuat bukanlah yang menang bergulat, melainkan yang mampu mengendalikan dirinya ketika marah.",
            "HR. Bukhari no. 6114; Muslim no. 2609"
        ),
        HadithDaily(
            "لَا تَغْضَبْ",
            "Jangan marah.",
            "HR. Bukhari no. 6116"
        ),
        HadithDaily(
            "الْحَيَاءُ مِنَ الْإِيمَانِ",
            "Rasa malu adalah bagian dari keimanan.",
            "HR. Bukhari no. 6118; Muslim no. 36"
        ),
        HadithDaily(
            "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            "Barang siapa menempuh jalan untuk mencari ilmu, Allah akan memudahkan baginya jalan menuju surga.",
            "HR. Muslim no. 2699"
        ),
        HadithDaily(
            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            "Orang-orang yang penyayang akan disayangi oleh Ar-Rahman. Sayangilah yang ada di bumi, niscaya yang di langit menyayangi kalian.",
            "HR. Abu Dawud no. 4941; Tirmidzi no. 1924"
        ),
        HadithDaily(
            "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            "Bertakwalah kepada Allah di mana pun engkau berada; iringilah keburukan dengan kebaikan, niscaya kebaikan itu menghapusnya; dan pergaulilah manusia dengan akhlak yang baik.",
            "HR. Tirmidzi no. 1987"
        )
    )

    /**
     * Rujukan ayat harian (nomor surah, nomor ayat) yang masyhur,
     * ditampilkan bergiliran. Teks dan terjemahannya diambil dari data
     * Al-Qur'an terbundel (lihat QuranData), bukan ditulis ulang di sini.
     */
    val DAILY_VERSES: List<Pair<Int, Int>> = listOf(
        2 to 286,   // Allah tidak membebani seseorang melainkan sesuai kesanggupannya
        94 to 5,    // sesungguhnya beserta kesulitan ada kemudahan
        94 to 6,    // sesungguhnya beserta kesulitan ada kemudahan
        13 to 28,   // dengan mengingat Allah hati menjadi tenteram
        65 to 3,    // barang siapa bertawakal kepada Allah, Allah mencukupinya
        40 to 60,   // berdoalah kepada-Ku, niscaya Aku kabulkan
        2 to 152,   // ingatlah Aku, Aku pun mengingat kalian; bersyukurlah
        14 to 7,    // jika kalian bersyukur, nikmat akan ditambah
        3 to 139,   // jangan lemah dan jangan bersedih hati
        29 to 69,   // yang bersungguh-sungguh di jalan Kami, Kami tunjukkan jalan Kami
        2 to 186,   // Aku dekat; Aku kabulkan doa orang yang berdoa
        8 to 46,    // bersabarlah, sesungguhnya Allah beserta orang yang sabar
        93 to 3,    // Tuhanmu tidak meninggalkanmu dan tidak membencimu
        21 to 87,   // doa Nabi Yunus: tidak ada tuhan selain Engkau, Mahasuci Engkau
        2 to 45,    // mintalah pertolongan dengan sabar dan sholat
        39 to 53    // jangan berputus asa dari rahmat Allah
    )

    /**
     * Hadits untuk hari ke-[dayOfYear] dalam setahun, berputar
     * deterministik modulo jumlah hadits. Aman untuk nilai berapa pun,
     * termasuk <= 0 (hari ke-1 menampilkan hadits pertama).
     */
    fun hadithForDay(dayOfYear: Int): HadithDaily =
        HADITHS[rotationIndex(dayOfYear, HADITHS.size)]

    /**
     * Rujukan ayat harian (surah, ayat) untuk hari ke-[dayOfYear],
     * berputar deterministik seperti [hadithForDay].
     */
    fun verseForDay(dayOfYear: Int): Pair<Int, Int> =
        DAILY_VERSES[rotationIndex(dayOfYear, DAILY_VERSES.size)]

    /**
     * Pencarian Asmaul Husna yang toleran seperti pencarian surah di
     * [QuranData.searchSurahs]: huruf besar/kecil, tanda baca, apostrof,
     * tanda hubung, dan spasi diabaikan; yang dicocokkan nama Latin,
     * arti, dan teks Arab (harakat diabaikan). Query angka murni
     * dicocokkan persis dengan nomor nama, dan query kosong
     * mengembalikan semua 99 nama.
     */
    fun searchAsmaul(query: String): List<AsmaulHusna> {
        val q = QuranData.normalize(query)
        if (q.isEmpty()) return ASMAUL_HUSNA
        if (q.all { it.isDigit() }) {
            val n = q.toIntOrNull() ?: return emptyList()
            return ASMAUL_HUSNA.filter { it.number == n }
        }
        return ASMAUL_HUSNA.filter {
            QuranData.normalize(it.latin).contains(q) ||
                QuranData.normalize(it.meaning).contains(q) ||
                QuranData.normalize(it.arabic).contains(q)
        }
    }

    /** Indeks rotasi 0-based untuk [dayOfYear] berapa pun, tanpa luapan Int. */
    private fun rotationIndex(dayOfYear: Int, size: Int): Int =
        Math.floorMod(dayOfYear.toLong() - 1L, size.toLong()).toInt()
}
