package id.qiblatku.app

/**
 * Data pelajaran tajwid Qiblatku (logika murni, tanpa Android, agar dapat
 * diuji dengan unit test JVM).
 *
 * Sumber isi (ditulis ulang bahasa awam, tidak menyalin teksnya):
 * matan dan syarah klasik yang penulisnya telah wafat berabad-abad lalu
 * sehingga teks aslinya domain publik — ar-Ri'ayah li-Tajwid al-Qira'ah
 * karya Makki ibn Abi Thalib (w. 437 H), at-Tahdid fi al-Itqan wa
 * at-Tajwid dan at-Taysir karya Abu 'Amr ad-Dani (w. 444 H), 'Ilal
 * al-Wuquf karya Muhammad ibn Tayfur as-Sajawandi (w. 560 H), Hirz
 * al-Amani (asy-Syathibiyyah) karya al-Qasim ibn Firruh asy-Syathibi
 * (w. 590 H), Muqaddimah al-Jazariyyah, at-Tamhid fi 'Ilm at-Tajwid,
 * an-Nasyr fi al-Qira'at al-'Asyr, Thayyibat an-Nasyr, dan ad-Durrah
 * al-Mudhiyyah karya Ibn al-Jazari (w. 833 H), ad-Daqa'iq al-Muhkamah
 * karya Zakariya al-Anshari (w. 926 H), al-Minah al-Fikriyyah karya
 * Mulla 'Ali al-Qari (w. 1014 H), serta Tuhfatul Athfal (selesai
 * ditulis 1198 H) dan syarahnya Fath al-Aqfal karya Sulaiman
 * al-Jamzuri (wafat setelah 1208 H; tahun pastinya tidak tercatat).
 * Edisi cetak, tahqiq, dan terjemahan modern karya-karya itu dapat
 * berhak cipta; aplikasi ini tidak menyalinnya.
 *
 * Rujukan silang resmi Indonesia (disebut sebagai acuan tanda dan
 * istilah, teksnya tidak disalin): Mushaf Standar Indonesia yang
 * ditetapkan Keputusan Menteri Agama No. 25 Tahun 1984 dan ditashih
 * Lajnah Pentashihan Mushaf Al-Qur'an (LPMQ) Kementerian Agama RI,
 * serta Pedoman Tajwid Transliterasi Al-Qur'an (LPMQ, 2007) untuk
 * transliterasi. Kaidah yang diajarkan adalah riwayat Hafs 'an
 * 'Ashim, riwayat mushaf cetakan Indonesia. Contoh ayat adalah
 * potongan ayat nyata; nomor surah dan ayat dicantumkan agar dapat
 * ditelusuri di mushaf. ID pelajaran lama tidak berubah agar
 * kemajuan pengguna lama tetap terbaca.
 */

/** Satu contoh potongan ayat yang mengandung hukum yang dibahas. */
data class TajwidExample(
    /** Potongan ayat berharakat. */
    val arabic: String,
    /** Bagian dari [arabic] yang mengandung hukum, untuk disorot di UI. */
    val highlight: String,
    /** Cara baca potongan itu dengan huruf Latin. */
    val transliteration: String,
    val surah: Int,
    val ayah: Int
)

/** Satu pelajaran tajwid dwibahasa (Indonesia dan Inggris). */
data class TajwidLesson(
    val id: String,
    /** Tahap belajar 1..4 untuk peta belajar bertahap. */
    val stage: Int,
    val title: String,
    val titleEn: String,
    val summary: String,
    val summaryEn: String,
    /** Penjelasan Bahasa Indonesia, 3-6 paragraf awam. */
    val body: List<String>,
    /** Penjelasan Bahasa Inggris ringkas, 2-4 paragraf. */
    val bodyEn: List<String>,
    /** Huruf-huruf yang terkait dengan pelajaran ini, dipisah spasi. */
    val letters: String,
    val examples: List<TajwidExample>,
    /** Sumber isi pelajaran ini (ringkas, tampil di UI). */
    val source: String,
    val sourceEn: String
)

/** Satu soal kuis pilihan ganda mengenali hukum pada potongan ayat. */
data class TajwidQuiz(
    val id: String,
    /** Pelajaran pemilik soal ini, untuk kuis per bab. */
    val lessonId: String,
    val question: String,
    val questionEn: String,
    /** Potongan ayat yang ditanyakan. */
    val arabic: String,
    val options: List<String>,
    val optionsEn: List<String>,
    /** Indeks jawaban benar di dalam [options] dan [optionsEn]. */
    val answerIndex: Int,
    val explanation: String,
    val explanationEn: String,
    val surah: Int,
    val ayah: Int
)

/** Satu istilah glosarium tajwid bahasa awam. */
data class TajwidTerm(
    val term: String,
    val termEn: String,
    val meaning: String,
    val meaningEn: String
)

/**
 * Logika murni pemutaran contoh ayat tajwid (v2.0.3).
 *
 * Akar bug v2.0.2: tombol "Dengar contoh ayat ini" memanggil
 * openQuran() sebelum memutar audio, sehingga pengguna terlempar ke
 * layar Al-Qur'an. Perbaikannya: contoh diputar di tempat dengan
 * mesin murottal yang sama, tanpa navigasi apa pun. Objek ini
 * memutuskan keadaan tombol dan kapan audio contoh harus berhenti,
 * supaya keputusan itu teruji unit test dan tidak bergantung pada
 * layar Al-Qur'an. Kunci contoh berbentuk "idPelajaran#indeks".
 */
object TajwidPlaybackLogic {

    enum class ExampleButton { PLAY, PAUSE, RESUME }

    fun exampleKey(lessonId: String, exampleIndex: Int): String =
        "$lessonId#$exampleIndex"

    /**
     * Kartu contoh aktif hanya bila audio yang berjalan memang milik
     * kartu itu (kunci kepemilikan cocok) dan mesin murottal sedang
     * menyiapkan, memutar, atau menjeda ayat contoh tersebut.
     * Audio murottal dari layar Al-Qur'an tidak pernah mengaktifkan
     * kartu tajwid.
     */
    fun isActive(
        ownedKey: String?, cardKey: String,
        cardSurah: Int, cardAyah: Int,
        stateSurah: Int, stateAyah: Int,
        playing: Boolean, loading: Boolean, paused: Boolean
    ): Boolean = ownedKey != null && ownedKey == cardKey &&
        cardSurah == stateSurah &&
        // Ayat 0 pada data waktu adalah basmalah pembuka surah,
        // bukan ayat bernomor; contoh ayat 1 tetap aktif saat
        // basmalah pembukanya berbunyi.
        (stateAyah == cardAyah || (cardAyah == 1 && stateAyah == 0)) &&
        (playing || loading || paused)

    /** Tombol utama kartu: putar, jeda, atau lanjutkan. */
    fun buttonFor(
        ownedKey: String?, cardKey: String,
        cardSurah: Int, cardAyah: Int,
        stateSurah: Int, stateAyah: Int,
        playing: Boolean, loading: Boolean, paused: Boolean,
        finished: Boolean
    ): ExampleButton {
        if (finished) return ExampleButton.PLAY
        val active = isActive(
            ownedKey, cardKey, cardSurah, cardAyah,
            stateSurah, stateAyah, playing, loading, paused
        )
        return when {
            active && (playing || loading) -> ExampleButton.PAUSE
            active && paused -> ExampleButton.RESUME
            else -> ExampleButton.PLAY
        }
    }

    /** Tombol berhenti hanya tampil pada kartu yang aktif. */
    fun showStop(
        ownedKey: String?, cardKey: String,
        cardSurah: Int, cardAyah: Int,
        stateSurah: Int, stateAyah: Int,
        playing: Boolean, loading: Boolean, paused: Boolean,
        finished: Boolean
    ): Boolean = !finished && isActive(
        ownedKey, cardKey, cardSurah, cardAyah,
        stateSurah, stateAyah, playing, loading, paused
    )

    /**
     * Audio contoh berhenti bila pengguna meninggalkan layar
     * pelajaran tajwid (ke daftar, kuis, pelajaran lain, atau layar
     * lain). Membangun ulang layar pelajaran yang sama, misalnya
     * setelah menandai selesai, tidak menghentikan audio.
     */
    fun shouldStopWhenLeaving(
        ownedKey: String?,
        fromLessonScreen: Boolean,
        toSameLessonScreen: Boolean
    ): Boolean = ownedKey != null && fromLessonScreen &&
        !toSameLessonScreen

    /**
     * Rentang putar contoh selalu satu ayat persis, supaya selesai
     * dengan sendirinya dan tidak menyeberang ke ayat berikutnya.
     */
    fun exampleRange(ayah: Int): Pair<Int, Int> = ayah to ayah
}

object TajwidData {

    /** Nama tahap belajar, indeks 1..4. */
    val STAGES: List<Pair<String, String>> = listOf(
        "Tahap 1 — Dasar huruf" to "Stage 1 — Letter basics",
        "Tahap 2 — Hukum pertemuan huruf" to
            "Stage 2 — Rules where letters meet",
        "Tahap 3 — Panjang, tebal, dan tipis" to
            "Stage 3 — Length, heaviness, and lightness",
        "Tahap 4 — Berhenti, tanda mushaf, dan praktik" to
            "Stage 4 — Stopping, mushaf signs, and practice"
    )

    val LESSONS: List<TajwidLesson> = listOf(
        TajwidLesson(
            id = "pengantar", stage = 1,
            title = "Pengantar Tajwid dan Riwayat Hafs",
            titleEn = "Introduction to Tajwid and the Hafs Reading",
            summary = "Apa itu tajwid, mengapa bacaan perlu dijaga, dan riwayat apa yang dipakai mushaf Indonesia.",
            summaryEn = "What tajwid is, why recitation is guarded, and which reading Indonesian mushafs use.",
            body = listOf(
                "Tajwid artinya membaguskan. Dalam membaca Al-Qur'an, tajwid adalah cara mengucapkan setiap huruf dari tempat keluarnya yang benar, memberi huruf itu sifat dan panjang-pendeknya yang semestinya, tanpa berlebihan dan tanpa mengurangi. Tujuannya sederhana: bacaan kita terdengar sebagaimana bacaan itu diterima dan diajarkan turun-temurun, bukan sekadar membaca tulisan Arab apa adanya.",
                "Al-Qur'an sampai kepada kita bukan hanya lewat tulisan, melainkan juga lewat bacaan yang didengar dan ditirukan dari guru ke murid, bersambung sampai kepada Nabi Muhammad shallallahu 'alaihi wa sallam. Karena itu ada beberapa riwayat bacaan yang sah. Yang paling luas dipakai di dunia, termasuk di Indonesia, adalah riwayat Hafs dari Imam 'Ashim. Mushaf cetakan Indonesia yang distandarkan Kementerian Agama RI memakai riwayat Hafs ini, jadi pelajaran di aplikasi ini mengikuti riwayat tersebut.",
                "Belajar tajwid tidak harus langsung menghafal istilah Arab yang banyak. Pelajaran di aplikasi ini disusun bertahap: dasar huruf, hukum pertemuan huruf, panjang dan tebal-tipis, lalu berhenti dan praktik. Selesaikan satu tahap sebelum beralih, dan tandai selesai setelah berlatih membaca contohnya dengan suara terdengar.",
                "Satu hal penting: tajwid adalah ilmu bunyi, bukan hanya ilmu tulisan. Aplikasi dapat menunjukkan kaidah dan contoh, tetapi telinga dan lidah tetap perlu dilatih di hadapan guru yang mendengar dan membetulkan bacaan kita (talaqqi). Anggap pelajaran ini peta jalannya, dan guru sebagai penunjuk jalan yang memastikan kita tidak salah arah.",
                "Dalam contoh-contoh di pelajaran ini, bagian ayat yang mengandung hukum akan disorot, dan setiap contoh disertai nomor surah dan ayatnya. Ketuk tombol dengar untuk mendengar ayat contohnya tanpa meninggalkan layar pelajaran. Biasakan juga membuka mushaf dan menemukan sendiri potongan itu; kebiasaan kecil ini membuat kaidah lebih mudah melekat."
            ),
            bodyEn = listOf(
                "Tajwid means to make something good. In Qur'an recitation it is the art of pronouncing every letter from its correct place of articulation, giving each letter its proper qualities and length, without exaggeration or neglect.",
                "The Qur'an reached us through recitation heard and imitated from teacher to student, not through writing alone, so several authentic readings exist. The most widespread, and the one used in Indonesian printed mushafs standardized by the Ministry of Religious Affairs, is the reading of Hafs from Imam 'Asim. These lessons follow that reading.",
                "The lessons are staged: letter basics, rules where letters meet, length and heaviness, then stopping and practice. An app can show the rules, but your ear and tongue still need a teacher who listens and corrects you (talaqqi)."
            ),
            letters = "ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي",
            examples = listOf(
                TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "اللَّهِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            ),
            source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); Mushaf Standar Indonesia, KMA No. 25/1984 (rujukan silang).",
            sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); Indonesian Standard Mushaf, Ministerial Decree 25/1984 (cross-reference)."
        ),
        TajwidLesson(
            id = "makhraj", stage = 1,
            title = "Makhraj: Tempat Keluarnya Huruf",
            titleEn = "Makhraj: Where Letters Come From",
            summary = "Lima daerah umum tempat huruf keluar: rongga mulut, tenggorokan, lidah, bibir, dan rongga hidung.",
            summaryEn = "The five general areas letters come from: mouth cavity, throat, tongue, lips, and nasal cavity.",
            body = listOf(
                "Makhraj adalah tempat keluarnya bunyi huruf. Kalau tempatnya tepat, huruf terdengar jelas dan tidak tertukar dengan huruf lain; misalnya ح yang keluar dari tengah tenggorokan terdengar berbeda dari ه yang keluar dari pangkal tenggorokan. Para ulama membagi makhraj menjadi belasan titik yang rinci, tetapi untuk permulaan cukup kenali lima daerah umumnya.",
                "Pertama, rongga mulut (al-jauf): tempat keluar huruf mad, yaitu alif setelah fathah, wau mati setelah dhammah, dan ya mati setelah kasrah, seperti bunyi panjang pada قَالَ dan فِي. Bunyinya mengalir bebas tanpa hambatan, itulah sebabnya huruf mad dapat dipanjangkan.",
                "Kedua, tenggorokan (al-halq), tempat enam huruf: ء dan ه dari pangkal tenggorokan (paling bawah, dekat dada), ع dan ح dari tengah tenggorokan, serta غ dan خ dari ujung tenggorokan (paling atas, dekat mulut). Enam huruf inilah yang kelak menjadi huruf izhar pada hukum nun sakinah.",
                "Ketiga, lidah (al-lisan), daerah tersibuk: delapan belas huruf keluar dari berbagai bagian lidah, dari pangkalnya untuk ق dan ك, tengahnya untuk ج ش ي, tepinya untuk ض dan ل, sampai ujungnya untuk ن ر ت د ط ص س ز ث ذ ظ. Keempat, bibir (asy-syafatan): ف dari bibir bawah yang menyentuh gigi seri atas, sedangkan ب م و dari kedua bibir. Kelima, rongga hidung (al-khaisyum): tempat keluar dengung (ghunnah) yang menyertai nun dan mim yang bertasydid.",
                "Cara melatihnya: ucapkan huruf satu per satu dengan harakat fathah, misalnya بَ تَ ثَ, sambil merasakan bagian mulut mana yang bergerak. Lalu bandingkan huruf yang mirip, seperti س dan ص, atau ذ dan ز. Sedikit demi sedikit, dengan koreksi guru, tempat keluar huruf akan terasa dengan sendirinya."
            ),
            bodyEn = listOf(
                "Makhraj is the place a letter's sound comes from. When it is right, letters stay distinct: ح from the middle of the throat sounds different from ه from its deepest part. Scholars detail many points, but beginners only need the five general areas.",
                "They are: the mouth cavity, for the lengthening letters alif, waw, and ya; the throat, for ء ه ع ح غ خ; the tongue, the busiest area with eighteen letters from its back (ق ك) to its tip; the lips, for ف ب م و; and the nasal cavity, where the hum (ghunnah) of doubled nun and mim resonates.",
                "Practice by pronouncing letters one by one with a fathah and noticing what moves, then compare similar letters such as س and ص. A teacher's correction makes the places click much faster."
            ),
            letters = "ء ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي",
            examples = listOf(
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1),
                TajwidExample("إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "أَعْطَيْنَاكَ", "innaa a'thainaakal-kautsar", 108, 1)
            ),
            source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki ibn Abi Thalib, w. 437 H); at-Tahdid (ad-Dani, w. 444 H).",
            sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki ibn Abi Talib, d. 437 AH); at-Tahdid (ad-Dani, d. 444 AH)."
        ),
        TajwidLesson(
            id = "sifat-huruf", stage = 1,
            title = "Sifat Huruf: Watak Bunyi Setiap Huruf",
            titleEn = "Letter Qualities: Each Letter's Character",
            summary = "Hams dan jahr, syiddah dan rakhawah, serta sifat khusus seperti shafir, tafasyi, dan istithalah.",
            summaryEn = "Breath and voice, strength and softness, and special qualities such as whistling and spreading.",
            body = listOf(
                "Kalau makhraj adalah alamat huruf, sifat adalah wataknya: bagaimana bunyi huruf itu berperilaku saat diucapkan. Dua huruf bisa keluar dari tempat yang hampir sama tetapi terdengar berbeda karena sifatnya; misalnya ت dan ط sama-sama dari ujung lidah, tetapi ط tebal dan menekan, sedangkan ت tipis dan berdesis. Para ulama menyebut tujuh belas sifat, sebagian berpasangan berlawanan dan sebagian berdiri sendiri.",
                "Pasangan pertama: hams (berdesis, napas ikut mengalir) lawannya jahr (suara jelas, napas tertahan). Huruf hams ada sepuluh: ف ح ث هـ ش خ ص س ك ت. Rasakan desis napas pada س dan ث; huruf lain bersifat jahr. Pasangan kedua soal aliran suara: syiddah (suara tertahan kuat, hurufnya أَجِدْ قَطٍ بَكَتْ), rakhawah (suara mengalir lunak, seperti pada س dan خ), dan di tengahnya bainiyah untuk lima huruf ل ن ع م ر.",
                "Pasangan ketiga: isti'la (pangkal lidah terangkat, bunyi tebal) untuk tujuh huruf خ ص ض غ ط ق ظ, lawannya istifal (lidah menurun, bunyi tipis) untuk huruf selebihnya. Pasangan keempat: ithbaq (lidah menempel ke langit-langit, sangat tebal) untuk ص ض ط ظ, lawannya infitah. Pasangan kelima: idzlaq (ringan dan cepat keluar) untuk ف ر م ن ل ب, lawannya ishmat untuk huruf selebihnya.",
                "Sifat yang berdiri sendiri: shafir, desis siulan pada ص س ز; qalqalah, pantulan pada ق ط ب ج د yang mati; lin, kelembutan wau dan ya mati setelah fathah seperti pada قُرَيْشٍ; inhiraf, lidah menyimpang sedikit pada ل dan ر; takrir, getaran ujung lidah pada ر yang dijaga agar tidak bergetar berlebihan; tafasyi, udara menyebar di mulut pada ش; istithalah, bunyi ض yang memanjang di tepi lidah; dan ghunnah, dengung nun dan mim.",
                "Untuk pemula, tidak perlu menghafal semua daftar sekaligus. Cukup latih tiga rasa: desis hams pada س, ketebalan ithbaq pada ط dan ص, dan dengung ghunnah pada نّ dan مّ. Sifat-sifat inilah yang kelak menjelaskan mengapa ada huruf yang melebur, samar, atau tetap jelas ketika bertemu huruf lain."
            ),
            bodyEn = listOf(
                "If makhraj is a letter's address, its qualities (sifat) are its character: how its sound behaves. ت and ط share almost the same place, but ط is heavy and pressing while ت is light and breathy. Scholars list seventeen qualities, some in opposing pairs, some standing alone.",
                "The pairs: hams (breathy: ف ح ث ه ش خ ص س ك ت) versus jahr (voiced); syiddah (sound held firmly: أ ج د ق ط ب ك ت) versus rakhawah (sound flowing softly), with bainiyah in between for ل ن ع م ر; isti'la (heavy, back of tongue raised: خ ص ض غ ط ق ظ) versus istifal (light); ithbaq (tongue pressed to the palate: ص ض ط ظ) versus infitah; and idzlaq (light and quick: ف ر م ن ل ب) versus ishmat.",
                "Standing alone: shafir, the whistle of ص س ز; qalqalah, the echo of silent ق ط ب ج د; lin, the softness of silent waw and ya after fathah; inhiraf in ل and ر; takrir, the controlled trill of ر; tafasyi, the spread of air in ش; istithalah, the lengthened edge-of-tongue ض; and ghunnah, the hum of nun and mim."
            ),
            letters = "ف ح ث ه ش خ ص س ك ت أ ج د ق ط ب ض ظ غ ل ن ع م ر ز و ي",
            examples = listOf(
                TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الصِّرَاطَ", "ihdinash-shiraathal-mustaqiim", 1, 6),
                TajwidExample("إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "الْكَوْثَرَ", "innaa a'thainaakal-kautsar", 108, 1),
                TajwidExample("وَلَا الضَّالِّينَ", "الضَّالِّينَ", "wa lad-dhaalliin", 1, 7),
                TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1)
            ),
            source = "Muqaddimah al-Jazariyyah dan at-Tamhid fi 'Ilm at-Tajwid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
            sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid fi 'Ilm at-Tajwid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
        ),
        TajwidLesson(
            id = "nun-sakinah", stage = 2,
            title = "Nun Sakinah dan Tanwin",
            titleEn = "Silent Nun and Tanwin",
            summary = "Lima hukum nun mati dan tanwin: izhar, idgham bighunnah, idgham bilaghunnah, iqlab, dan ikhfa.",
            summaryEn = "The five rules of silent nun and tanwin: izhar, idgham with and without ghunnah, iqlab, and ikhfa.",
            body = listOf(
                "Nun sakinah adalah huruf nun yang mati (نْ), dan tanwin adalah bunyi nun di akhir kata yang ditandai harakat ganda (ً ٍ ٌ). Keduanya berperilaku sama: bunyinya berubah-ubah tergantung huruf sesudahnya. Ada lima hukum yang perlu dikenal, dan semuanya ditentukan oleh huruf yang datang setelah nun atau tanwin itu.",
                "Pertama, izhar (jelas): bila sesudahnya huruf tenggorokan yang enam, yaitu ء ه ع ح غ خ, bunyi nun diucapkan jelas apa adanya, tanpa dengung yang dipanjangkan. Contohnya أَنْعَمْتَ, nun dibaca terang sebelum ع. Kedua, idgham (melebur): nun dilebur ke huruf sesudahnya. Bila hurufnya ي ن م و, peleburan disertai dengung (ghunnah) sekitar dua harakat, disebut idgham bighunnah, seperti مَن يَقُولُ yang dibaca may-yaquul dengan dengung. Bila hurufnya ل atau ر, nun melebur tanpa dengung, disebut idgham bilaghunnah, seperti هُدًى لِّلْمُتَّقِينَ.",
                "Ketiga, iqlab (menukar): bila sesudahnya huruf ب, bunyi nun diganti menjadi bunyi mim yang samar disertai dengung, dan kedua bibir merapat ringan tanpa ditekan. Contohnya مِنْ بَعْدِ yang dibaca mim-ba'di dengan dengung. Di mushaf, hukum ini biasanya ditandai mim kecil di atas nun atau tanwin.",
                "Keempat, ikhfa (samar): bila sesudahnya salah satu dari lima belas huruf ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ, bunyi nun disamarkan, tidak jelas dan tidak pula melebur penuh, sambil berdengung sekitar dua harakat dan lidah bersiap ke huruf berikutnya. Contohnya أَنْزَلْنَاهُ, nun sebelum ز dibaca samar berdengung. Kelima belas huruf ini adalah sisa huruf hijaiyah setelah dikurangi huruf izhar, idgham, dan iqlab. Perhatikan: bila nun dan huruf sesudahnya berada dalam satu kata yang sama, nun tetap dibaca jelas; hal itu dibahas pada pelajaran idgham sebagai izhar mutlaq.",
                "Kunci menghafalnya bukan menghafal daftar sekaligus, melainkan mengenali huruf sesudah nun atau tanwin setiap kali membaca. Dengung (ghunnah) pada idgham bighunnah, iqlab, dan ikhfa lamanya kira-kira dua harakat, yaitu selama dua ketukan jari, tidak lebih. Latih telinga dengan contoh-contoh di bawah, lalu cari contoh lain di surah pendek yang sudah hafal."
            ),
            bodyEn = listOf(
                "A silent nun (نْ) and tanwin (the doubled vowel marks ً ٍ ٌ, which sound like a nun) behave the same way: their sound changes depending on the letter that follows. There are five rules.",
                "Izhar (clear): before the six throat letters ء ه ع ح غ خ, pronounce the nun plainly, as in أَنْعَمْتَ. Idgham (merging): the nun merges into ي ن م و with a hum of about two beats (idgham bighunnah, as in مَن يَقُولُ), or into ل and ر without a hum (idgham bilaghunnah, as in هُدًى لِّلْمُتَّقِينَ).",
                "Iqlab (converting): before ب, the nun becomes a light mim sound with a hum, as in مِنْ بَعْدِ. Ikhfa (hiding): before the remaining fifteen letters ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ, the nun is veiled with a two-beat hum, as in أَنْزَلْنَاهُ.",
                "The trick is not memorizing lists at once but noticing the letter after every silent nun or tanwin as you read."
            ),
            letters = "ء ه ع ح غ خ ي ن م و ل ر ب ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ",
            examples = listOf(
                TajwidExample("صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ", "أَنْعَمْتَ", "shiraathal-ladziina an'amta 'alaihim", 1, 7),
                TajwidExample("وَمِنَ النَّاسِ مَن يَقُولُ", "مَن يَقُولُ", "wa minan-naasi may-yaquul", 2, 8),
                TajwidExample("هُدًى لِّلْمُتَّقِينَ", "هُدًى لِّلْمُتَّقِينَ", "hudal-lil-muttaqiin", 2, 2),
                TajwidExample("مِنْ بَعْدِ مِيثَاقِهِ", "مِنْ بَعْدِ", "mim-ba'di miitsaaqih", 2, 27),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            ),
            source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
            sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
        ),
        TajwidLesson(
            id = "mim-sakinah", stage = 2,
            title = "Mim Sakinah",
            titleEn = "Silent Mim",
            summary = "Tiga hukum mim mati: ikhfa syafawi, idgham mitslain, dan izhar syafawi.",
            summaryEn = "The three rules of silent mim: ikhfa syafawi, idgham mitslain, and izhar syafawi.",
            body = listOf(
                "Mim sakinah adalah huruf mim yang mati (مْ). Hukumnya lebih sederhana daripada nun sakinah, hanya tiga, dan semuanya ditentukan oleh huruf sesudahnya. Karena mim keluar dari bibir, dua dari tiga hukum ini menyandang nama syafawi, yang artinya berkaitan dengan bibir.",
                "Pertama, ikhfa syafawi: bila sesudah mim mati ada huruf ب, bunyi mim disamarkan dengan dengung sekitar dua harakat, kedua bibir merapat ringan tanpa ditekan kuat, lalu langsung masuk ke huruf ba. Contohnya تَرْمِيهِم بِحِجَارَةٍ. Kedua, idgham mitslain (melebur dua huruf yang sama): bila sesudahnya huruf م juga, mim pertama melebur ke mim kedua dan dibaca bertasydid dengan dengung, seperti لَهُم مَّا yang dibaca lahum-maa.",
                "Ketiga, izhar syafawi: bila sesudahnya huruf selain ب dan م, mim dibaca jelas apa adanya, misalnya أَلَمْ نَشْرَحْ dan عَلَيْهِمْ وَلَا. Hati-hati terutama sebelum huruf و dan ف, karena ketiganya sama-sama keluar dari bibir sehingga mim mudah ikut samar atau melebur; jaga agar mim tetap terdengar terang sebelum kedua huruf itu.",
                "Ringkasnya: mim mati bertemu ba dibaca samar berdengung, bertemu mim melebur berdengung, bertemu huruf lain dibaca jelas. Tiga kaidah ini muncul sangat sering, terutama pada kata-kata seperti لَهُمْ, عَلَيْهِمْ, dan هُمْ, jadi menguasainya terasa sekali manfaatnya dalam bacaan sehari-hari."
            ),
            bodyEn = listOf(
                "A silent mim (مْ) has only three rules, decided by the letter after it. Because mim comes from the lips, two of them carry the name syafawi, meaning lip-related.",
                "Ikhfa syafawi: before ب, veil the mim with a two-beat hum and lightly closed lips, as in تَرْمِيهِم بِحِجَارَةٍ. Idgham mitslain: before another م, merge the two into one doubled mim with a hum, as in لَهُم مَّا. Izhar syafawi: before any other letter, pronounce the mim clearly, as in أَلَمْ نَشْرَحْ; take extra care before و and ف, which share the lips and tempt the mim to blur."
            ),
            letters = "م ب و ف",
            examples = listOf(
                TajwidExample("تَرْمِيهِم بِحِجَارَةٍ مِنْ سِجِّيلٍ", "تَرْمِيهِم بِحِجَارَةٍ", "tarmiihim-bihijaaratim-min sijjiil", 105, 4),
                TajwidExample("لَهُم مَّا يَشَاءُونَ عِنْدَ رَبِّهِمْ", "لَهُم مَّا", "lahum-maa yasyaa'uuna 'inda rabbihim", 42, 22),
                TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "أَلَمْ نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1),
                TajwidExample("عَلَيْهِمْ وَلَا الضَّالِّينَ", "عَلَيْهِمْ وَلَا", "'alaihim wa lad-dhaalliin", 1, 7)
            ),
            source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
            sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
        ),
        TajwidLesson(
            id = "idgham", stage = 2,
            title = "Idgham: Meleburkan Huruf yang Bertemu",
            titleEn = "Idgham: Merging Letters That Meet",
            summary = "Mutamatsilain, mutajanisain, dan mutaqaribain, plus izhar mutlaq yang tidak boleh dilebur.",
            summaryEn = "Identical, same-place, and near-place letters that merge, plus izhar mutlaq which must not merge.",
            body = listOf(
                "Idgham artinya memasukkan: huruf pertama yang mati dilebur ke huruf kedua sehingga keduanya dibaca sebagai satu huruf bertasydid. Pelajaran nun dan mim sudah memperkenalkan sebagian; pelajaran ini melengkapinya untuk pertemuan huruf-huruf lain. Ada tiga kelompok, dibedakan dari seberapa mirip kedua huruf itu.",
                "Pertama, idgham mutamatsilain: dua huruf yang sama persis, yang pertama mati. Contohnya اضْرِب بِّعَصَاكَ, ba mati melebur ke ba berikutnya; dan يُدْرِككُّمُ, kaf melebur ke kaf. Hukum mim bertemu mim pada pelajaran sebelumnya juga termasuk kelompok ini. Kedua, idgham mutajanisain: dua huruf yang tempat keluarnya sama tetapi sifatnya berbeda. Pasangan yang dilebur dalam riwayat Hafs antara lain د bertemu ت seperti قَد تَّبَيَّنَ, ت bertemu ط seperti وَقَالَت طَّائِفَةٌ, ط bertemu ت seperti بَسَطتَ (sifat tebal tha tetap dijaga), ذ bertemu ظ seperti إِذ ظَّلَمُوا, ث bertemu ذ seperti يَلْهَث ذَّٰلِكَ, dan ب bertemu م seperti ارْكَب مَّعَنَا.",
                "Ketiga, idgham mutaqaribain: dua huruf yang tempat keluarnya berdekatan. Dalam riwayat Hafs yang masyhur hanya dua pasangan: ل bertemu ر, seperti وَقُل رَّبِّ, dan ق bertemu ك, seperti أَلَمْ نَخْلُقكُّم, yang peleburan qaf-nya boleh sempurna atau menyisakan sedikit sifat qalqalah qaf. Pengecualian terkenal: بَلْ رَانَ tidak dilebur, melainkan dibaca dengan saktah, jeda napas sejenak tanpa mengambil napas baru; dibahas pada pelajaran bacaan khusus Hafs.",
                "Sebaliknya, ada pertemuan yang justru tidak boleh dilebur: izhar mutlaq. Bila nun mati bertemu و atau ي dalam satu kata yang sama, nun dibaca jelas, seperti الدُّنْيَا, بُنْيَانٌ, قِنْوَانٌ, dan صِنْوَانٌ. Alasannya, bila dilebur kata itu akan terdengar seperti kata lain dan maknanya kabur. Idgham hanya berlaku bila nun dan huruf berikutnya berada di dua kata berbeda, seperti مَن يَقُولُ.",
                "Catatan agar tidak tertukar: idgham kabir, yaitu melebur huruf berharakat dengan huruf berikutnya, adalah ciri riwayat lain (Abu 'Amr), bukan riwayat Hafs. Dalam bacaan Hafs, huruf berharakat selalu dibaca apa adanya."
            ),
            bodyEn = listOf(
                "Idgham means inserting: a silent first letter merges into the next, and both are read as one doubled letter. There are three groups, by how alike the two letters are.",
                "Mutamatsilain: two identical letters, as in اضْرِب بِّعَصَاكَ. Mutajanisain: same place of articulation, different qualities, such as د into ت in قَد تَّبَيَّنَ, ت into ط in وَقَالَت طَّائِفَةٌ, ذ into ظ in إِذ ظَّلَمُوا, and ب into م in ارْكَب مَّعَنَا. Mutaqaribain: nearby places; in Hafs only ل into ر, as in وَقُل رَّبِّ, and ق into ك, as in أَلَمْ نَخْلُقكُّم. The famous exception بَلْ رَانَ is not merged but read with a brief saktah pause.",
                "The opposite case is izhar mutlaq: a silent nun before و or ي inside one word stays clear, as in الدُّنْيَا and بُنْيَانٌ, so the word is not mistaken for another. Merging a vowelled letter (idgham kabir) belongs to another reading, not Hafs."
            ),
            letters = "ب ك د ت ط ذ ظ ث ل ر ق ن و ي م",
            examples = listOf(
                TajwidExample("فَقُلْنَا اضْرِب بِّعَصَاكَ الْحَجَرَ", "اضْرِب بِّعَصَاكَ", "faqulnaa idhrib-bi'ashaakal-hajar", 2, 60),
                TajwidExample("قَد تَّبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ", "قَد تَّبَيَّنَ", "qat-tabayyanar-rusydu minal-ghayy", 2, 256),
                TajwidExample("وَقُل رَّبِّ ارْحَمْهُمَا", "وَقُل رَّبِّ", "wa qur-rabbir-hamhumaa", 17, 24),
                TajwidExample("أَلَمْ نَخْلُقكُّم مِّن مَّاءٍ مَّهِينٍ", "نَخْلُقكُّم", "alam nakhluqkum-mim-maa'im-mahiin", 77, 20),
                TajwidExample("وَمَا الْحَيَاةُ الدُّنْيَا إِلَّا لَعِبٌ وَلَهْوٌ", "الدُّنْيَا", "wa mal-hayaatud-dunyaa illaa la'ibuw-wa lahw", 6, 32)
            ),
            source = "Muqaddimah al-Jazariyyah dan an-Nasyr fi al-Qira'at al-'Asyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H); Tuhfatul Athfal (al-Jamzuri).",
            sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr fi al-Qira'at al-'Ashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH); Tuhfatul Athfal (al-Jamzuri)."
        ),
        TajwidLesson(
            id = "hamzah-washal-lam", stage = 2,
            title = "Hamzah Washal dan Lam Ta'rif",
            titleEn = "Connecting Hamzah and the Definite Lam",
            summary = "Alif yang gugur saat disambung, cara memulai dengannya, dan lam qamariyah serta syamsiyah.",
            summaryEn = "The alif that drops when connecting, how to start with it, and moon versus sun lam.",
            body = listOf(
                "Hamzah washal adalah alif di awal kata yang hanya dibaca bila kita memulai bacaan dari kata itu, dan gugur bila kata sebelumnya disambung. Di mushaf ia ditulis dengan tanda seperti kepala shad kecil di atas alif. Contohnya الْحَمْدُ: bila dimulai dibaca alhamdu, tetapi pada بِسْمِ اللَّهِ الرَّحْمَٰنِ kata الرَّحْمَٰنِ disambung sehingga alifnya tidak dibaca, cukup ar-rahmaan. Hamzah washal muncul pada kata sandang al-, pada sejumlah kata benda seperti ابْن dan اسْم, dan pada kata kerja perintah serta bentuk-bentuk tertentu seperti اهْدِنَا dan اسْتَغْفِرْ.",
                "Bila memulai dari hamzah washal, harakatnya ditentukan begini: pada kata sandang al- selalu fathah (al-); pada kata benda selain itu kasrah, seperti اِبْن dan اِسْم; pada kata kerja, lihat huruf ketiga: bila dhammah, hamzah dibaca dhammah, seperti اُنْصُرْ dan اُدْعُ, selain itu kasrah, seperti اِهْدِنَا dan اِقْرَأْ. Ada pengecualian yang harakat ketiganya dhammah tetapi asalnya kasrah, seperti اِمْشُوا, اِقْضُوا, dan اِبْنُوا, yang tetap dimulai kasrah; ini rincian yang dibetulkan guru saat talaqqi.",
                "Lam ta'rif adalah lam pada kata sandang al-. Bila huruf sesudahnya termasuk huruf qamariyah yang empat belas, lam dibaca jelas; ini disebut izhar qamariyah, seperti الْقَمَرُ, الْكِتَابُ, dan الْحَمْدُ. Huruf qamariyah mudah diingat dari rangkaian bunyi ib ghi hajjaka wa khaf 'aqiimah: ا ب غ ح ج ك و خ ف ع ق ي م هـ.",
                "Bila huruf sesudah lam termasuk huruf syamsiyah yang empat belas, lam melebur ke huruf itu dan hurufnya bertasydid; ini disebut idgham syamsiyah, seperti الشَّمْسُ dibaca asy-syams dan النَّاسُ dibaca an-naas. Huruf syamsiyah adalah ت ث د ذ ر ز س ش ص ض ط ظ ل ن. Nama qamariyah dan syamsiyah diambil dari contoh الْقَمَرُ (bulan, lam jelas) dan الشَّمْسُ (matahari, lam melebur).",
                "Jangan tertukar dengan lam sukun pada kata kerja dan kata perintah, seperti قُلْ dan الْتَقَى: lam seperti itu dibaca jelas apa adanya, kecuali bila bertemu ل atau ر yang melebur, seperti قُل رَّبِّ pada pelajaran idgham."
            ),
            bodyEn = listOf(
                "Hamzah washal is an alif at a word's start that is pronounced only when you begin from that word, and drops when connected to the previous word, as in الرَّحْمَٰنِ read ar-rahmaan after بِسْمِ اللَّهِ. It appears in the definite article al-, in nouns like ابْن and اسْم, and in verb forms like اهْدِنَا.",
                "When starting with it: the article takes fathah (al-), other nouns take kasrah (اِبْن), and verbs follow their third letter: dhammah gives dhammah (اُنْصُرْ), otherwise kasrah (اِهْدِنَا, اِقْرَأْ), with a few exceptions such as اِمْشُوا that a teacher will correct.",
                "The lam of al- is read clearly before the fourteen moon letters (izhar qamariyah, as in الْقَمَرُ and الْكِتَابُ) and merges into the fourteen sun letters ت ث د ذ ر ز س ش ص ض ط ظ ل ن (idgham syamsiyah, as in الشَّمْسُ read asy-syams and النَّاسُ read an-naas)."
            ),
            letters = "ا ب غ ح ج ك و خ ف ع ق ي م ه ت ث د ذ ر ز س ش ص ض ط ظ ل ن",
            examples = listOf(
                TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "اهْدِنَا", "ihdinash-shiraathal-mustaqiim", 1, 6),
                TajwidExample("اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ", "اقْرَأْ بِاسْمِ", "iqra' bismi rabbikal-ladzii khalaq", 96, 1),
                TajwidExample("اقْتَرَبَتِ السَّاعَةُ وَانشَقَّ الْقَمَرُ", "الْقَمَرُ", "iqtarabatis-saa'atu wansyaqqal-qamar", 54, 1),
                TajwidExample("وَالشَّمْسِ وَضُحَاهَا", "وَالشَّمْسِ", "wasy-syamsi wa dhuaahaa", 91, 1),
                TajwidExample("قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "النَّاسِ", "qul a'uudzu birabbin-naas", 114, 1)
            ),
            source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
            sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
        ),
        TajwidLesson(
            id = "mad", stage = 3,
            title = "Mad: Panjang Pendek Bacaan",
            titleEn = "Mad: Lengthening the Vowel",
            summary = "Mad thabi'i dua harakat, dan mad-mad cabang yang lebih panjang karena hamzah atau sukun.",
            summaryEn = "Natural lengthening of two beats, and the longer branches caused by hamzah or sukun.",
            body = listOf(
                "Mad artinya memanjangkan bunyi. Huruf mad ada tiga: alif setelah fathah, wau mati setelah dhammah, dan ya mati setelah kasrah. Panjang dasarnya, yang disebut mad thabi'i atau mad asli, adalah dua harakat, kira-kira selama dua ketukan jari, seperti bunyi aa pada قَالَ dan ii pada فِي. Mad thabi'i tidak boleh kurang dari dua harakat dan tidak boleh ditambah-tambah.",
                "Bila sesudah huruf mad ada hamzah dalam satu kata yang sama, mad dipanjangkan empat sampai lima harakat; ini mad wajib muttashil, contohnya السَّمَاءِ. Bila hamzah berada di awal kata berikutnya, namanya mad jaiz munfashil, boleh dibaca dua, empat, atau lima harakat, contohnya بِمَا أُنزِلَ. Dalam riwayat Hafs jalur yang masyhur, munfashil umumnya dibaca empat atau lima harakat bila muttashil dibaca lima; yang penting konsisten dan mengikuti guru.",
                "Bila sesudah huruf mad ada huruf bertasydid atau huruf mati yang asli dalam satu kata, mad dipanjangkan enam harakat; ini mad lazim, contoh paling terkenal الضَّالِّينَ di akhir Al-Fatihah. Enam harakat adalah panjang maksimum, jadi jangan sampai الضَّالِّينَ dibaca terburu-buru seperti mad biasa.",
                "Ada pula mad yang muncul karena berhenti. Mad 'aridh lissukun terjadi bila kita berhenti pada akhir kata yang huruf sebelum terakhirnya adalah huruf mad, seperti berhenti pada نَسْتَعِينُ; boleh dibaca dua, empat, atau enam harakat. Mirip dengannya mad layyin: huruf wau atau ya mati yang didahului fathah lalu kita berhenti sesudahnya, seperti قُرَيْشٍ, juga boleh dua, empat, atau enam harakat. Cabang mad lain seperti badal dan shilah dibahas pada pelajaran berikutnya.",
                "Kesalahan yang paling sering adalah tidak konsisten: mad yang sama kadang dua, kadang empat harakat tanpa sebab. Gunakan ketukan jari atau tepukan ringan saat berlatih, dan jaga agar bacaan dalam satu majelis memakai ukuran yang sama."
            ),
            bodyEn = listOf(
                "Mad means lengthening. Its letters are alif after fathah, silent waw after dhammah, and silent ya after kasrah. The natural length, mad thabi'i, is two beats, as in قَالَ; never shorten or stretch it without cause.",
                "A hamzah after the mad letter in the same word gives mad wajib muttashil, four to five beats, as in السَّمَاءِ. A hamzah starting the next word gives mad jaiz munfashil, two, four, or five beats, as in بِمَا أُنزِلَ. A doubled or originally silent letter after mad in one word gives mad lazim, a full six beats, as in الضَّالِّينَ.",
                "Stopping creates two more: mad 'aridh lissukun, when you stop after a mad letter as in نَسْتَعِينُ, and mad layyin, stopping after a silent waw or ya preceded by fathah as in قُرَيْشٍ; both may be two, four, or six beats. Whatever you choose, stay consistent."
            ),
            letters = "ا و ي ء",
            examples = listOf(
                TajwidExample("وَإِذْ قَالَ رَبُّكَ لِلْمَلَائِكَةِ", "قَالَ", "wa idz qaala rabbuka lil-malaa'ikah", 2, 30),
                TajwidExample("أَوْ كَصَيِّبٍ مِنَ السَّمَاءِ", "السَّمَاءِ", "au kashayyibim-minas-samaa'", 2, 19),
                TajwidExample("بِمَا أُنزِلَ إِلَيْكَ", "بِمَا أُنزِلَ", "bimaa unzila ilaika", 2, 4),
                TajwidExample("وَلَا الضَّالِّينَ", "الضَّالِّينَ", "wa lad-dhaalliin", 1, 7),
                TajwidExample("إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نَسْتَعِينُ", "iyyaaka na'budu wa iyyaaka nasta'iin", 1, 5),
                TajwidExample("لِإِيلَافِ قُرَيْشٍ", "قُرَيْشٍ", "li-iilaafi quraiisy", 106, 1)
            ),
            source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
            sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
        ),
        TajwidLesson(
            id = "mad-cabang", stage = 3,
            title = "Mad Cabang: Badal, Shilah, Lazim, dan Lainnya",
            titleEn = "Mad Branches: Badal, Shilah, Lazim, and More",
            summary = "Mad badal, shilah qashirah dan thawilah, 'iwadh, tamkin, farq, serta mad lazim kalimi dan harfi.",
            summaryEn = "Mad badal, short and long shilah, 'iwadh, tamkin, farq, and word and letter lazim.",
            body = listOf(
                "Selain mad pokok pada pelajaran sebelumnya, ada cabang-cabang mad yang panjangnya kembali ke kaidah yang sama. Mad badal terjadi bila hamzah mendahului huruf mad dalam satu kata, seperti آمَنُوا, أُوتُوا, dan إِيمَانًا; dibaca dua harakat seperti mad thabi'i, karena huruf madnya adalah pengganti hamzah kedua yang dilunakkan. Jangan dipanjangkan seperti muttashil hanya karena ada hamzah di dekatnya.",
                "Mad shilah berkaitan dengan ha kata ganti (ha dhamir) yang berharakat dhammah atau kasrah dan diapit dua huruf berharakat: bunyinya disambung memanjang seperti wau atau ya kecil. Bila sesudahnya bukan hamzah, panjangnya dua harakat, disebut shilah qashirah, seperti لَهُ مَا pada ayat kursi. Bila sesudahnya hamzah, panjangnya mengikuti munfashil, disebut shilah thawilah, seperti بِهِ أَن يُوصَلَ. Ha pada kata seperti فِيهِ dan عَلَيْهِ tidak dipanjangkan karena huruf sebelumnya mati, dan ada pengecualian terkenal يَرْضَهُ لَكُمْ yang tidak disambung panjang.",
                "Mad 'iwadh adalah pengganti tanwin fathah saat berhenti: kata seperti عَلِيمًا dan كَثِيرًا berhenti dibaca 'aliimaa, kaatsiiraa sepanjang dua harakat, kecuali ta marbuthah yang berhenti menjadi ha mati. Mad tamkin adalah ya bertasydid yang diikuti ya mati, seperti حُيِّيتُم dan النَّبِيِّينَ; kedua ya harus terdengar jelas dan dipanjangkan dua harakat, jangan sampai melebur menjadi satu ya. Mad farq adalah mad pada kata tanya آلذَّكَرَيْنِ dan sejenisnya yang hanya ada enam tempat; dibaca enam harakat untuk membedakannya dari kalimat berita, atau hamzah keduanya dilunakkan (tashil), dan yang masyhur dalam pengajaran adalah enam harakat.",
                "Mad lazim terbagi lagi. Lazim kalimi mutsaqqal: huruf mad bertemu huruf bertasydid dalam kata, seperti الضَّالِّينَ dan الْحَاقَّةُ, enam harakat. Lazim kalimi mukhaffaf: huruf mad bertemu huruf mati asli tanpa tasydid, hanya pada kata آلْآنَ di surah Yunus, enam harakat. Lazim harfi: pada huruf-huruf pembuka surah yang ejaannya tiga huruf dan tengahnya huruf mad, seperti لام pada الم dan سين pada يس, enam harakat; huruf 'ain pada كهيعص dan عسق boleh empat atau enam harakat. Huruf pembuka yang ejaannya dua huruf, seperti حا pada حم dan طا pada طه, dibaca dua harakat.",
                "Ringkasnya untuk dihafal urutannya: thabi'i, badal, shilah qashirah, 'iwadh, dan tamkin dua harakat; muttashil dan munfashil empat sampai lima; lazim dan farq enam; 'aridh dan layyin saat berhenti boleh dua, empat, atau enam. Ukuran yang dipilih harus sama sepanjang satu bacaan."
            ),
            bodyEn = listOf(
                "Mad badal is a hamzah before a mad letter in one word, as in آمَنُوا and إِيمَانًا, read two beats like natural mad. Mad shilah lengthens a pronoun ha between two vowelled letters: two beats when no hamzah follows (qashirah, as in لَهُ مَا), and like munfashil when a hamzah follows (thawilah, as in بِهِ أَن يُوصَلَ).",
                "Mad 'iwadh replaces tanwin fathah when stopping, as in عَلِيمًا read 'aliimaa. Mad tamkin keeps both ya sounds clear in حُيِّيتُم and النَّبِيِّينَ for two beats. Mad farq, in آلذَّكَرَيْنِ and five similar places, is read six beats to mark it as a question.",
                "Mad lazim is six beats: in words with a doubled letter after mad (الضَّالِّينَ), in the single word آلْآنَ, and in surah-opening letters spelled with three letters whose middle is a mad letter, as in الم and يس; the 'ain of كهيعص may be four or six."
            ),
            letters = "ا و ي ء ه ل م س ع",
            examples = listOf(
                TajwidExample("إِنَّ الَّذِينَ آمَنُوا وَالَّذِينَ هَادُوا", "آمَنُوا", "innal-ladziina aamanuu wal-ladziina haaduu", 2, 62),
                TajwidExample("لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ", "لَهُ مَا", "lahuu maa fis-samaawaati wa maa fil-ardh", 2, 255),
                TajwidExample("وَيَقْطَعُونَ مَا أَمَرَ اللَّهُ بِهِ أَن يُوصَلَ", "بِهِ أَن", "wa yaqtha'uuna maa amarallaahu bihii an yuushal", 2, 27),
                TajwidExample("وَإِذَا حُيِّيتُم بِتَحِيَّةٍ فَحَيُّوا بِأَحْسَنَ مِنْهَا", "حُيِّيتُم", "wa idzaa huyyiitum bitahiyyatin fahayyuu bi-ahsana minhaa", 4, 86),
                TajwidExample("الْحَاقَّةُ مَا الْحَاقَّةُ", "الْحَاقَّةُ", "al-haaqqah, mal-haaqqah", 69, 1),
                TajwidExample("الم ذَٰلِكَ الْكِتَابُ", "الم", "alif-laaam-miiim, dzaalikal-kitaab", 2, 1)
            ),
            source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H).",
            sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH)."
        ),
        TajwidLesson(
            id = "qalqalah-tafkhim", stage = 3,
            title = "Qalqalah, Tafkhim, dan Tarqiq: Gambaran Umum",
            titleEn = "Qalqalah, Heavy and Light Letters: Overview",
            summary = "Huruf yang memantul, serta kapan lam jalalah dan ra dibaca tebal atau tipis.",
            summaryEn = "The echoing letters, and when the lam of Allah's name and the letter ra are heavy or light.",
            body = listOf(
                "Qalqalah adalah bunyi pantulan atau getaran ringan yang muncul ketika huruf-huruf tertentu dalam keadaan mati. Hurufnya lima: ق ط ب ج د, mudah diingat dengan rangkaian bunyi quthbu-jadin. Pantulannya kecil saja, sekadar membuka kembali tempat keluar huruf, bukan menambah harakat baru; misalnya ق pada الْفَلَقِ saat kita berhenti di akhir ayat.",
                "Qalqalah yang pantulannya lebih terasa disebut qalqalah kubra, yaitu ketika huruf qalqalah mati karena berhenti (waqaf) di akhir kata, apalagi bila bertasydid. Yang lebih ringan disebut qalqalah shughra, yaitu ketika huruf qalqalah mati di tengah kata atau di tengah bacaan, seperti د pada قَدْ أَفْلَحَ dan ب pada يَبْعَثُهُمُ. Keduanya sama-sama dipantulkan, hanya kadarnya berbeda. Rinciannya ada pada pelajaran qalqalah berikutnya.",
                "Selain pantulan, huruf juga punya sifat tebal (tafkhim) dan tipis (tarqiq). Huruf-huruf isti'la, yaitu خ ص ض غ ط ق ظ, selalu dibaca tebal dengan pangkal lidah terangkat. Huruf lain umumnya tipis, kecuali lam pada lafaz Allah (lam jalalah) dan huruf ra yang dapat berubah-ubah tergantung harakat di sekitarnya.",
                "Lam jalalah dibaca tebal bila huruf sebelumnya berharakat fathah atau dhammah, seperti pada قُلْ هُوَ اللَّهُ: lam didahului dhammah sehingga dibaca tebal, huwallaah. Sebaliknya, lam dibaca tipis bila huruf sebelumnya berharakat kasrah, seperti pada بِسْمِ اللَّهِ dan بِاللَّهِ: bismillaah, billaah. Jadi perhatikan harakat sebelum lafaz Allah, bukan harakat lam itu sendiri.",
                "Huruf ra dibaca tebal bila ia berharakat fathah atau dhammah, seperti رَبِّ pada رَبِّ الْعَالَمِينَ, dan dibaca tipis bila berharakat kasrah, seperti رِزْقًا. Bila ra mati, lihat harakat huruf sebelumnya: bila fathah atau dhammah dibaca tebal, bila kasrah dibaca tipis, dengan beberapa pengecualian yang dipelajari pada pelajaran ra tersendiri."
            ),
            bodyEn = listOf(
                "Qalqalah is the slight echo released when five letters, ق ط ب ج د, are silent. The echo is small, just reopening the articulation point, not adding a new vowel, as with the ق of الْفَلَقِ when you stop at the verse end. It is stronger (kubra) when stopping, lighter (shughra) mid-word.",
                "Letters also have heaviness (tafkhim) and lightness (tarqiq). The seven isti'la letters خ ص ض غ ط ق ظ are always heavy. Most others are light, except the lam in Allah's name and the letter ra, which change with context.",
                "The lam of Allah is heavy after fathah or dhammah, as in هُوَ اللَّهُ, and light after kasrah, as in بِسْمِ اللَّهِ and بِاللَّهِ. Ra is heavy with fathah or dhammah, as in رَبِّ, and light with kasrah; a silent ra follows the vowel before it."
            ),
            letters = "ق ط ب ج د خ ص ض غ ظ ل ر",
            examples = listOf(
                TajwidExample("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "الْفَلَقِ", "qul a'uudzu birabbil-falaq", 113, 1),
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "اللَّهُ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("مَن يَقُولُ آمَنَّا بِاللَّهِ", "بِاللَّهِ", "may-yaquulu aamannaa billaah", 2, 8),
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2)
            ),
            source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
            sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
        ),
        TajwidLesson(
            id = "qalqalah", stage = 3,
            title = "Qalqalah: Pantulan Huruf yang Mati",
            titleEn = "Qalqalah: The Echo of Silent Letters",
            summary = "Lima huruf qalqalah, beda shughra dan kubra, dan kesalahan menambah harakat.",
            summaryEn = "The five qalqalah letters, small versus great echo, and the mistake of adding a vowel.",
            body = listOf(
                "Qalqalah adalah pantulan bunyi yang muncul ketika huruf ق ط ب ج د dalam keadaan mati, baik mati asli di tengah kata maupun mati karena berhenti di akhir kata. Kelima huruf ini bersifat syiddah dan jahr: suaranya tertahan kuat, sehingga tanpa pantulan kecil bunyinya akan terasa terputus dan tidak jelas. Pantulan itu membuka kembali tempat keluar huruf sesaat, tanpa menambah harakat baru dan tanpa bunyi hamzah.",
                "Qalqalah shughra terjadi bila hurufnya mati di tengah bacaan, pantulannya ringan, seperti د pada قَدْ أَفْلَحَ, ج pada يَجْعَلْ, dan ب pada ابْن. Qalqalah kubra terjadi bila hurufnya mati karena berhenti di akhir kata, pantulannya lebih jelas, seperti ق pada الْفَلَقِ dan د pada أَحَدٌ saat berhenti. Bila huruf qalqalah di akhir kata bertasydid lalu kita berhenti, seperti ب pada وَتَبَّ, pantulannya paling kuat karena hurufnya ditekan lebih dahulu baru dilepas.",
                "Kesalahan yang sering terjadi ada tiga. Pertama, menambah harakat setelah pantulan, misalnya membaca قَدْ menjadi qada; pantulan bukan vokal. Kedua, memantulkan huruf yang berharakat, misalnya ba pada بَ; qalqalah hanya untuk huruf mati. Ketiga, mencampur pantulan dengan hamzah atau dengung; qalqalah murni bunyi huruf itu sendiri yang dilepas.",
                "Latihan sederhana: baca surah Al-Ikhlas dan Al-Falaq perlahan, berhenti di akhir setiap ayat, dan rasakan pantulan د, ق, dan ب. Lalu baca قَدْ أَفْلَحَ الْمُؤْمِنُونَ tanpa berhenti dan rasakan pantulan د yang lebih ringan di tengah bacaan. Perbedaan kadar inilah inti pelajaran ini."
            ),
            bodyEn = listOf(
                "Qalqalah is the echo released when ق ط ب ج د are silent, whether originally silent mid-word or silenced by stopping. These letters hold their sound firmly, so a small release keeps them clear. The echo adds no new vowel and no hamzah sound.",
                "The small echo (shughra) occurs mid-recitation, as in قَدْ أَفْلَحَ. The great echo (kubra) occurs when stopping, as in الْفَلَقِ and أَحَدٌ, and is strongest with a doubled letter such as the ب of وَتَبَّ.",
                "Avoid three mistakes: adding a vowel after the echo, echoing a vowelled letter, and mixing the echo with hamzah or hum. Practice by stopping at the ends of Al-Ikhlas and Al-Falaq, then reading قَدْ أَفْلَحَ without stopping."
            ),
            letters = "ق ط ب ج د",
            examples = listOf(
                TajwidExample("قَدْ أَفْلَحَ الْمُؤْمِنُونَ", "قَدْ", "qad aflahal-mu'minuun", 23, 1),
                TajwidExample("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "الْفَلَقِ", "qul a'uudzu birabbil-falaq", 113, 1),
                TajwidExample("لَمْ يَلِدْ وَلَمْ يُولَدْ", "يَلِدْ", "lam yalid wa lam yuulad", 112, 3),
                TajwidExample("تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "وَتَبَّ", "tabbat yadaa abii lahabiw-wa tabb", 111, 1),
                TajwidExample("أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "يَجْعَلْ", "alam yaj'al kaidahum fii tadhliil", 105, 2)
            ),
            source = "Muqaddimah al-Jazariyyah dan at-Tamhid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
            sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
        ),
        TajwidLesson(
            id = "tafkhim-tarqiq", stage = 3,
            title = "Tafkhim dan Tarqiq: Tebal dan Tipis",
            titleEn = "Tafkhim and Tarqiq: Heavy and Light",
            summary = "Huruf isti'la yang selalu tebal, tingkatan ketebalan, dan huruf mad yang mengikuti tetangganya.",
            summaryEn = "The always-heavy isti'la letters, degrees of heaviness, and mad letters following their neighbours.",
            body = listOf(
                "Tafkhim adalah menebalkan bunyi huruf dengan mengangkat pangkal lidah, tarqiq adalah menipiskannya dengan menurunkan lidah. Tujuh huruf isti'la, yaitu خ ص ض غ ط ق ظ, selalu tebal dalam keadaan apa pun. Empat di antaranya, ص ض ط ظ, lebih tebal lagi karena lidah juga menempel ke langit-langit (ithbaq). Huruf selebihnya pada dasarnya tipis, kecuali lam jalalah dan ra yang punya kaidah sendiri.",
                "Ketebalan huruf isti'la bertingkat mengikuti harakatnya. Paling tebal bila berharakat fathah dan diikuti alif, seperti طَا pada طَالُوتَ dan صَا pada الصَّابِرِينَ. Di bawahnya fathah tanpa alif, lalu dhammah, lalu mati, dan paling ringan ketebalannya bila berharakat kasrah, seperti قِ pada قِيلَ; tetapi tetap tebal, tidak boleh menjadi tipis seperti ك. Sebaliknya huruf tipis jangan ikut menebal hanya karena berdekatan dengan huruf tebal; misalnya س pada الصِّرَاطَ tetap tipis walaupun ص dan ط tebal.",
                "Huruf mad mengikuti tetangganya. Alif selalu mengikuti huruf sebelumnya: tebal setelah huruf tebal, seperti قَالَ, dan tipis setelah huruf tipis, seperti كَانَ. Wau dan ya mad pada dasarnya tipis, kecuali bunyi panjang setelah huruf tebal yang ikut terasa berat secara alami; yang dijaga adalah jangan sampai wau dan ya dibaca seperti huruf tebal tersendiri.",
                "Dengung ghunnah pun mengikuti huruf sesudahnya: dengung ikhfa sebelum huruf isti'la terdengar lebih tebal, seperti pada مِنْ قَبْلِ, dan lebih tipis sebelum huruf tipis, seperti pada مِنْ تَحْتِهَا. Ini kehalusan yang biasanya baru terasa setelah kaidah pokoknya mantap, dan dibetulkan guru saat talaqqi.",
                "Latihan: bandingkan pasangan kata سَارَ dan صَارَ, تِين dan طِين, serta كَالَ dan قَالَ, dengan suara terdengar. Perbedaan tebal-tipis yang konsisten inilah yang membuat bacaan terdengar mantap dan huruf tidak tertukar makna."
            ),
            bodyEn = listOf(
                "Tafkhim is heaviness from raising the back of the tongue; tarqiq is lightness from lowering it. The seven isti'la letters خ ص ض غ ط ق ظ are always heavy, and ص ض ط ظ are heaviest because the tongue also presses the palate. Other letters are light by default, except the lam of Allah's name and ra.",
                "Heaviness has degrees: strongest with fathah followed by alif, as in طَالُوتَ, then fathah, dhammah, silence, and lightest with kasrah, as in قِيلَ, yet still heavy. Light letters must not thicken next to heavy ones; the س near الصِّرَاطَ stays light.",
                "Alif follows the letter before it: heavy in قَالَ, light in كَانَ. Even the ikhfa hum thickens before heavy letters, as in مِنْ قَبْلِ. Compare سَارَ with صَارَ and كَالَ with قَالَ out loud."
            ),
            letters = "خ ص ض غ ط ق ظ ا و ي",
            examples = listOf(
                TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الصِّرَاطَ", "ihdinash-shiraathal-mustaqiim", 1, 6),
                TajwidExample("وَإِذْ قَالَ رَبُّكَ لِلْمَلَائِكَةِ", "قَالَ", "wa idz qaala rabbuka lil-malaa'ikah", 2, 30),
                TajwidExample("وَكَانَ اللَّهُ عَلِيمًا حَكِيمًا", "وَكَانَ", "wa kaanallaahu 'aliiman hakiimaa", 4, 17),
                TajwidExample("مِنْ قَبْلِ أَنْ نَطْمِسَ وُجُوهًا", "مِنْ قَبْلِ", "min qabli an nathmisa wujuuhan", 4, 47)
            ),
            source = "Muqaddimah al-Jazariyyah dan at-Tamhid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
            sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
        ),
        TajwidLesson(
            id = "lam-jalalah", stage = 3,
            title = "Lam Jalalah: Lam pada Lafaz Allah",
            titleEn = "Lam Jalalah: The Lam in Allah's Name",
            summary = "Kapan lam pada lafaz Allah dan Allahumma dibaca tebal dan kapan tipis.",
            summaryEn = "When the lam in Allah and Allahumma is read heavy and when light.",
            body = listOf(
                "Lam jalalah adalah lam bertasydid pada lafaz اللَّه dan اللَّهُمَّ. Satu-satunya lam dalam Al-Qur'an yang dapat dibaca tebal adalah lam ini; lam lain selalu tipis. Penentunya bukan harakat lam itu sendiri, melainkan harakat huruf sebelum lafaz Allah.",
                "Bila huruf sebelumnya berharakat fathah atau dhammah, lam dibaca tebal, seperti هُوَ اللَّهُ, نَصْرُ اللَّهِ, dan إِنَّ اللَّهَ. Bila huruf sebelumnya berharakat kasrah, lam dibaca tipis, seperti بِسْمِ اللَّهِ, بِاللَّهِ, dan لِلَّهِ. Kaidah yang sama berlaku untuk اللَّهُمَّ: قُلِ اللَّهُمَّ lamnya tipis karena huruf sebelumnya kasrah, walaupun kasrah itu kasrah tambahan untuk menyambung dua huruf mati.",
                "Bila kita memulai bacaan langsung dari lafaz Allah, lam dibaca tebal, karena hamzah washalnya dimulai fathah. Contohnya memulai dari اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ pada ayat kursi dibaca allaahu laa ilaaha illaa huu dengan lam tebal.",
                "Kesalahan umum: menebalkan lam pada بِسْمِ اللَّهِ karena terbiasa mendengar lafaz Allah yang tebal, atau menipiskan lam pada هُوَ اللَّهُ. Ingat kuncinya satu kalimat: lihat harakat sebelum lafaz Allah; fathah dan dhammah tebal, kasrah tipis."
            ),
            bodyEn = listOf(
                "Lam jalalah is the doubled lam in اللَّه and اللَّهُمَّ, the only lam in the Qur'an that can be heavy. What decides it is not the lam's own vowel but the vowel of the letter before Allah's name.",
                "After fathah or dhammah it is heavy, as in هُوَ اللَّهُ and نَصْرُ اللَّهِ. After kasrah it is light, as in بِسْمِ اللَّهِ, بِاللَّهِ, and لِلَّهِ, including قُلِ اللَّهُمَّ. Starting directly from Allah's name, as in اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ, the lam is heavy."
            ),
            letters = "ل",
            examples = listOf(
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "اللَّهُ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "اللَّهِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
                TajwidExample("إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "نَصْرُ اللَّهِ", "idzaa jaa'a nashrullaahi wal-fath", 110, 1),
                TajwidExample("قُلِ اللَّهُمَّ مَالِكَ الْمُلْكِ", "قُلِ اللَّهُمَّ", "qulillaahumma maalikal-mulk", 3, 26),
                TajwidExample("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", "اللَّهُ", "allaahu laa ilaaha illaa huwal-hayyul-qayyuum", 2, 255)
            ),
            source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
            sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
        ),
        TajwidLesson(
            id = "ra", stage = 3,
            title = "Huruf Ra: Tebal dan Tipis",
            titleEn = "The Letter Ra: Heavy and Light",
            summary = "Ra berharakat, ra mati, pengecualian huruf isti'la, dan ra saat berhenti.",
            summaryEn = "Vowelled ra, silent ra, the isti'la exception, and ra when stopping.",
            body = listOf(
                "Huruf ra adalah huruf yang paling sering berubah tebal-tipisnya. Kaidah pokoknya: ra berharakat fathah atau dhammah dibaca tebal, seperti رَبِّ dan رُزِقْنَا; ra berharakat kasrah dibaca tipis, seperti رِزْقًا dan بِرِزْقِهِ. Ini berlaku juga saat ra bertasydid.",
                "Bila ra mati, lihat huruf sebelumnya. Bila sebelumnya fathah atau dhammah, ra tebal, seperti مَرْيَمَ dan قُرْآن. Bila sebelumnya kasrah asli dalam kata yang sama dan sesudah ra tidak ada huruf isti'la, ra tipis, seperti فِرْعَوْنَ dan شِرْعَةً. Bila sesudah ra ada huruf isti'la dalam kata yang sama, ra kembali tebal, seperti قِرْطَاسٍ dan إِرْصَادًا. Kata فِرْقَةٍ istimewa: dalam riwayat Hafs boleh dibaca tebal maupun tipis karena huruf isti'la sesudahnya berharakat kasrah.",
                "Bila ra mati didahului hamzah washal, ra dibaca tebal, seperti ارْجِعِي dan ارْتَابُوا, karena kasrah hamzah washal bukan kasrah asli kata itu. Bila ra mati didahului huruf mati lain, lihat huruf sebelum huruf mati itu, seperti pada الْقَدْرِ saat berhenti: dal mati, sebelumnya qaf fathah, maka ra tebal. Sebaliknya خَبِيرٌ saat berhenti ra tipis karena sebelumnya ya mad setelah kasrah.",
                "Getaran ujung lidah pada ra (takrir) dijaga secukupnya: ra yang bertasydid tidak digetarkan berulang-ulang sampai terdengar seperti beberapa ra. Cukup satu tekanan mantap, tebal atau tipisnya mengikuti kaidah di atas.",
                "Latihan: baca bergantian رَبِّ الْعَالَمِينَ yang tebal, رِزْقًا yang tipis, فِرْعَوْنَ yang tipis, dan قِرْطَاسٍ yang tebal, lalu periksakan kepada guru karena telinga sendiri sering tidak menangkap bedanya."
            ),
            bodyEn = listOf(
                "Ra changes heaviness most often. With fathah or dhammah it is heavy, as in رَبِّ; with kasrah it is light, as in رِزْقًا, doubled or not.",
                "A silent ra follows the letter before it: heavy after fathah or dhammah, as in مَرْيَمَ, light after an original kasrah in the same word, as in فِرْعَوْنَ, unless an isti'la letter follows in that word, as in قِرْطَاسٍ, where it is heavy again. فِرْقَةٍ may be read either way in Hafs. A silent ra after hamzah washal is heavy, as in ارْجِعِي.",
                "When stopping, look further back if needed: الْقَدْرِ is heavy, خَبِيرٌ is light. Keep ra's trill controlled, one firm contact, even when doubled."
            ),
            letters = "ر ق ط ص",
            examples = listOf(
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("كُلَّمَا رُزِقُوا مِنْهَا مِن ثَمَرَةٍ رِّزْقًا", "رِّزْقًا", "kullamaa ruziqquu minhaa min tsamaratir-rizqaa", 2, 25),
                TajwidExample("إِلَىٰ فِرْعَوْنَ وَمَلَئِهِ", "فِرْعَوْنَ", "ilaa fir'auna wa mala'ih", 11, 97),
                TajwidExample("وَلَوْ نَزَّلْنَا عَلَيْكَ كِتَابًا فِي قِرْطَاسٍ", "قِرْطَاسٍ", "wa lau nazzalnaa 'alaika kitaaban fii qirthaas", 6, 7),
                TajwidExample("ارْجِعِي إِلَىٰ رَبِّكِ رَاضِيَةً مَّرْضِيَّةً", "ارْجِعِي", "irji'ii ilaa rabbiki raadhiyatam-mardhiyyah", 89, 28)
            ),
            source = "Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H); ar-Ri'ayah (Makki, w. 437 H).",
            sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH); ar-Ri'ayah (Makki, d. 437 AH)."
        ),
        TajwidLesson(
            id = "waqaf", stage = 4,
            title = "Tanda Waqaf: Berhenti dan Memulai",
            titleEn = "Waqf Signs: Stopping and Starting",
            summary = "Arti tanda-tanda berhenti di mushaf dan cara berhenti serta memulai bacaan dengan benar.",
            summaryEn = "What the stopping signs in the mushaf mean, and how to stop and resume correctly.",
            body = listOf(
                "Waqaf artinya berhenti sejenak di akhir kata untuk mengambil napas, dengan niat melanjutkan bacaan. Mushaf Indonesia memberi tanda-tanda kecil di atas kata untuk menolong pembaca memilih tempat berhenti yang tidak merusak makna. Mengenal tanda ini membuat bacaan lebih tenang dan makna ayat tetap utuh.",
                "Tanda yang paling penting: مـ (mim kecil) artinya wajib berhenti, karena menyambungnya dapat mengubah makna. لا artinya jangan berhenti di situ, lanjutkan bacaan. ج artinya boleh berhenti dan boleh lanjut, keduanya sama baik. صلى artinya lebih baik lanjut, tetapi berhenti pun boleh. قلى artinya lebih baik berhenti, tetapi lanjut pun boleh. Terakhir, tanda ۛ yang muncul berpasangan disebut mu'anaqah: boleh berhenti pada salah satu dari dua tempat itu, tetapi tidak pada keduanya.",
                "Contoh mu'anaqah yang terkenal ada di awal Al-Baqarah: لَا رَيْبَ ۛ فِيهِ ۛ هُدًى. Kita boleh berhenti setelah رَيْبَ lalu mulai dari فِيهِ, atau menyambung sampai فِيهِ lalu berhenti di sana; yang tidak boleh adalah berhenti di kedua tempat itu. Contoh قلى ada pada بَشَرٌ ۗ لِسَانُ الَّذِي di surah An-Nahl, berhenti di sana lebih baik agar tidak tercampur ucapan orang kafir dengan penjelasan Allah. Contoh صلى ada pada إِنَّ اللَّهَ مَعَنَا ۖ فَأَنْزَلَ di surah At-Taubah, lebih baik disambung. Contoh مـ ada pada يَسْمَعُونَ ۘ وَالْمَوْتَىٰ di surah Al-An'am, wajib berhenti agar tidak disangka orang mati ikut mendengar.",
                "Cara berhenti: matikan harakat huruf terakhir kata tempat berhenti, kecuali tanwin fathah yang diganti bunyi alif panjang dua harakat, dan ta marbuthah yang berubah menjadi ha mati. Cara memulai lagi: mulailah dari kata yang maknanya utuh; bila terpaksa berhenti di tengah kalimat karena napas habis, ulangi dari beberapa kata sebelumnya yang masih berkaitan, jangan mulai dari kata yang menggantung.",
                "Berhenti di akhir ayat selalu baik, mengikuti sunnah membaca ayat demi ayat. Dan ingat, berhenti bukan sekadar soal napas: tempat berhenti yang salah dapat memotong makna, karena itu tanda-tanda waqaf adalah penolong yang patut dipatuhi, terutama bagi pemula."
            ),
            bodyEn = listOf(
                "Waqf means pausing at the end of a word to breathe, intending to continue. Indonesian mushafs print small signs above words to help you stop without breaking the meaning.",
                "The main signs: مـ means you must stop; لا means do not stop; ج means either is fine; صلى means continuing is better; قلى means stopping is better; and the paired sign ۛ (mu'anaqah) means stop at one of the two places, not both, as in لَا رَيْبَ ۛ فِيهِ ۛ at the start of Al-Baqarah.",
                "When stopping, silence the final vowel, except tanwin fathah which becomes a two-beat alif, and ta marbuthah which becomes a silent ha. When resuming after running out of breath, restart from a few words back where the meaning is whole. Stopping at verse ends is always good."
            ),
            letters = "مـ لا ج صلى قلى ۛ",
            examples = listOf(
                TajwidExample("ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "لَا رَيْبَ ۛ فِيهِ ۛ", "dzaalikal-kitaabu laa raiba fiih, hudal-lil-muttaqiin", 2, 2),
                TajwidExample("إِنَّمَا يُعَلِّمُهُ بَشَرٌ ۗ لِسَانُ الَّذِي يُلْحِدُونَ إِلَيْهِ أَعْجَمِيٌّ", "بَشَرٌ ۗ", "innamaa yu'allimuhuu basyar, lisaanul-ladzii yulhiduuna ilaihi a'jamiyy", 16, 103),
                TajwidExample("لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا ۖ فَأَنْزَلَ اللَّهُ سَكِينَتَهُ عَلَيْهِ", "مَعَنَا ۖ", "laa tahzan innallaaha ma'anaa, fa-anzalallaahu sakiinatahuu 'alaih", 9, 40),
                TajwidExample("إِنَّمَا يَسْتَجِيبُ الَّذِينَ يَسْمَعُونَ ۘ وَالْمَوْتَىٰ يَبْعَثُهُمُ اللَّهُ", "يَسْمَعُونَ ۘ", "innamaa yastajiibul-ladziina yasma'uun, wal-mautaa yab'atsuhumullaah", 6, 36)
            ),
            source = "'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); tanda waqaf Mushaf Standar Indonesia, LPMQ Kemenag RI (rujukan silang).",
            sourceEn = "'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); waqf signs of the Indonesian Standard Mushaf, LPMQ (cross-reference)."
        ),
        TajwidLesson(
            id = "tanda-mushaf", stage = 4,
            title = "Tanda-Tanda Kecil di Mushaf",
            titleEn = "The Small Signs in the Mushaf",
            summary = "Alif kecil, wau dan ya kecil, tanda mad, saktah, imalah, isymam, tashil, sajdah, dan juz.",
            summaryEn = "Small alif, waw and ya, mad sign, saktah, imalah, isymam, tashil, sajdah, and juz marks.",
            body = listOf(
                "Mushaf memakai tanda-tanda kecil untuk menolong pembaca. Alif kecil di atas huruf, seperti pada الرَّحْمَٰنِ dan ذَٰلِكَ, dibaca panjang dua harakat walaupun alifnya tidak ditulis penuh. Wau kecil dan ya kecil, seperti pada لَهُۥ dan بِهِۦ, menandakan mad shilah ha kata ganti. Tanda seperti gelombang kecil di atas huruf mad adalah tanda mad yang dipanjangkan lebih dari dua harakat, seperti pada السَّمَآءِ dan الضَّآلِّينَ dalam sebagian cetakan.",
                "Sukun yang ditulis sebagai lingkaran kecil berarti huruf itu mati dan dibaca jelas. Sebaliknya, nun atau tanwin yang tidak diberi sukun dan huruf sesudahnya bertasydid menandakan idgham, sedangkan nun tanpa sukun dan huruf sesudahnya tanpa tasydid menandakan ikhfa. Mim kecil di atas nun atau tanwin menandakan iqlab. Jadi ketiadaan tanda pun adalah tanda.",
                "Tanda khusus bacaan Hafs: saktah ditandai huruf sin kecil atau tanda ۜ di atas kata, seperti pada عِوَجَا ۜ قَيِّمًا; titik belah ketupat di bawah huruf menandakan imalah pada مَجْر۪ىٰهَا; titik di atas nun menandakan isymam pada تَأْمَنَّا; dan titik di atas hamzah kedua menandakan tashil pada أَأَعْجَمِيٌّ. Lingkaran kecil di atas alif, seperti سَلَاسِلَا۟, berarti alif itu hanya dibaca saat berhenti dan gugur saat disambung. Keempat bacaan khusus ini dibahas pada pelajaran tersendiri.",
                "Tanda lain di tepi dan di tengah halaman: ۩ menandakan ayat sajdah, tempat disunnahkan sujud tilawah; ۞ menandakan awal juz atau hizb; dan tanda ع di tepi halaman menandakan ruku', bagian bacaan yang utuh temanya. Nomor ayat berada dalam lingkaran atau ornamen di akhir ayat; basmalah di awal surah bukan ayat bernomor, kecuali Al-Fatihah ayat pertama.",
                "Perlu diketahui, rincian tanda dapat sedikit berbeda antara mushaf cetakan Indonesia standar Kementerian Agama dan mushaf Madinah, misalnya bentuk tanda waqaf dan tanda mad. Isi bacaannya sama; yang berbeda hanya cara menandainya. Bila ragu pada satu tanda, tanyakan kepada guru sambil menunjukkan mushaf yang dipakai."
            ),
            bodyEn = listOf(
                "Small signs help the reader. A small alif, as in الرَّحْمَٰنِ, is read as a two-beat length. Small waw and ya, as in لَهُۥ and بِهِۦ, mark mad shilah. A small wave over a mad letter marks lengthening beyond two beats.",
                "A small circle for sukun means the letter is silent and clear. A nun or tanwin with no sukun before a doubled letter signals idgham, and before an undoubled letter signals ikhfa. A small mim over nun or tanwin signals iqlab. The absence of a sign is itself a sign.",
                "Special Hafs marks: saktah, as in عِوَجَا ۜ قَيِّمًا; a diamond dot for imalah in مَجْر۪ىٰهَا; a dot for isymam in تَأْمَنَّا; a dot for tashil in أَأَعْجَمِيٌّ; and a small circle over an alif read only when stopping, as in سَلَاسِلَا۟. ۩ marks a sajdah verse and ۞ a juz or hizb. Sign details may differ slightly between Indonesian standard mushafs and Madinah mushafs; the recitation is the same."
            ),
            letters = "ٰ ۥ ۦ ٓ ۜ ۟ ۩ ۞",
            examples = listOf(
                TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "الرَّحْمَٰنِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
                TajwidExample("وَلَمْ يَجْعَل لَّهُ عِوَجَا ۜ", "عِوَجَا ۜ", "wa lam yaj'al lahuu 'iwajaa", 18, 1),
                TajwidExample("إِنَّا أَعْتَدْنَا لِلْكَافِرِينَ سَلَاسِلَا وَأَغْلَالًا", "سَلَاسِلَا", "innaa a'tadnaa lil-kaafiriina salaasilaa wa aghlaalaa", 76, 4),
                TajwidExample("ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ", "ذَٰلِكَ", "dzaalikal-kitaabu laa raiba fiih", 2, 2)
            ),
            source = "Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); 'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Mushaf Standar Indonesia dan Pedoman Tajwid Transliterasi Al-Qur'an, LPMQ Kemenag RI 2007 (rujukan silang tanda dan transliterasi).",
            sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); 'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Indonesian Standard Mushaf and LPMQ transliteration guide 2007 (cross-reference for signs and transliteration)."
        ),
        TajwidLesson(
            id = "waqaf-ibtida", stage = 4,
            title = "Waqaf dan Ibtida: Berhenti dan Memulai dengan Benar",
            titleEn = "Waqf and Ibtida: Stopping and Starting Well",
            summary = "Tingkatan waqaf, cara memulai lagi, dan berhenti karena napas habis.",
            summaryEn = "Levels of stopping, how to resume, and stopping when breath runs out.",
            body = listOf(
                "Para ulama membagi waqaf menurut utuh tidaknya makna. Waqaf tam: makna kalimat selesai sempurna dan tidak berkaitan dengan sesudahnya, seperti berhenti di akhir surah atau akhir kisah. Waqaf kafi: makna selesai tetapi masih berkaitan tema dengan sesudahnya, seperti berhenti pada أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ lalu memulai وَأُولَٰئِكَ هُمُ الْمُفْلِحُونَ. Waqaf hasan: kata yang berhenti padanya baik, tetapi makna belum selesai, seperti berhenti pada الْحَمْدُ لِلَّهِ; berhenti di sini boleh, tetapi memulai lagi sebaiknya mengulang dari kata sebelumnya agar makna utuh, kecuali berhenti di akhir ayat yang tetap baik untuk dilanjutkan dari ayat berikutnya. Waqaf qabih: berhenti yang merusak makna, seperti berhenti pada بِسْمِ saja atau pada لَا إِلَٰهَ tanpa menyambung إِلَّا اللَّه; ini yang harus dihindari.",
                "Ibtida adalah memulai bacaan, baik di awal maupun setelah berhenti. Mulailah dari kata yang maknanya utuh dan dapat berdiri sendiri. Bila kata itu diawali hamzah washal, baca hamzahnya dengan harakat yang benar seperti pada pelajaran hamzah washal. Bila terpaksa berhenti di tengah kalimat karena napas habis, itu waqaf idhthirari, berhenti karena terpaksa; hukumnya boleh, tetapi saat melanjutkan ulangi dari beberapa kata sebelumnya yang masih berkaitan, jangan mulai dari kata yang menggantung seperti kata sambung atau sifat tanpa yang disifati.",
                "Ada pula waqaf ikhtibari, berhenti untuk keperluan belajar, misalnya guru meminta murid berhenti pada kata tertentu untuk memeriksa cara berhenti atau menulis mushaf; dan waqaf intizhari, berhenti untuk mengumpulkan beberapa cara baca dalam ilmu qira'at. Keduanya bukan untuk bacaan harian biasa.",
                "Cara berhenti pada akhir kata mengikuti kaidah yang sudah dikenal: harakat terakhir dimatikan, tanwin fathah menjadi alif panjang, ta marbuthah menjadi ha mati, dan alif maqsurah tetap dibaca panjang dua harakat. Cara canggih seperti rawm, yaitu menyisakan sebagian kecil bunyi harakat, dan isymam, yaitu isyarat bibir untuk dhammah tanpa bunyi, adalah penyempurnaan yang dipelajari langsung dari guru; pemula cukup berhenti dengan sukun yang bersih.",
                "Latihan: baca satu halaman, tandai tempat berhenti pilihan sebelum membaca, lalu baca dengan berhenti hanya di tanda itu dan di akhir ayat. Bila napas tidak cukup, pendekkan jarak berhenti pada bacaan berikutnya; jangan memaksakan napas sampai bacaan terengah dan huruf-hurufnya rusak."
            ),
            bodyEn = listOf(
                "Scholars grade stops by completeness of meaning. Tam: fully complete. Kafi: complete but still linked in theme, as at أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ. Hasan: the word is fine but the meaning is unfinished, as at الْحَمْدُ لِلَّهِ; resume by repeating from earlier. Qabih: a stop that corrupts meaning, such as stopping at لَا إِلَٰهَ without إِلَّا اللَّه; avoid it.",
                "Ibtida is starting, at the beginning or after a stop. Start where the meaning stands on its own, pronouncing hamzah washal correctly. If breath forces a stop mid-sentence, that is allowed, but resume a few words back where the meaning connects.",
                "Stop cleanly: silence the final vowel, turn tanwin fathah into a two-beat alif, and ta marbuthah into a silent ha. Refinements such as rawm and isymam at stops are learned face to face with a teacher."
            ),
            letters = "مـ لا ج صلى قلى",
            examples = listOf(
                TajwidExample("أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ ۖ وَأُولَٰئِكَ هُمُ الْمُفْلِحُونَ", "رَّبِّهِمْ ۖ", "ulaa'ika 'alaa hudam-mir-rabbihim, wa ulaa'ika humul-muflihuun", 2, 5),
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الْحَمْدُ لِلَّهِ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ", "لَا إِلَٰهَ إِلَّا", "allaahu laa ilaaha illaa huu", 2, 255),
                TajwidExample("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "يُسْرًا", "fa inna ma'al-'usri yusraa", 94, 5)
            ),
            source = "'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); at-Tahdid (ad-Dani, w. 444 H).",
            sourceEn = "'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); at-Tahdid (ad-Dani, d. 444 AH)."
        ),
        TajwidLesson(
            id = "bacaan-khusus-hafs", stage = 4,
            title = "Bacaan Khusus Riwayat Hafs",
            titleEn = "Special Readings in the Hafs Transmission",
            summary = "Empat saktah, imalah, isymam, tashil, dan alif yang hanya dibaca saat berhenti.",
            summaryEn = "The four saktahs, imalah, isymam, tashil, and alifs read only when stopping.",
            body = listOf(
                "Ada beberapa tempat dalam Al-Qur'an yang dibaca dengan cara khusus dalam riwayat Hafs dan ditandai di mushaf. Yang pertama saktah: berhenti sejenak tanpa mengambil napas baru, kira-kira selama dua harakat, lalu melanjutkan. Dalam jalur asy-Syathibiyyah yang masyhur diajarkan, saktah Hafs ada empat tempat: pada عِوَجَا ۜ قَيِّمًا di awal Al-Kahfi, مَرْقَدِنَا ۜ هَٰذَا di Yasin, مَنْ ۜ رَاقٍ di Al-Qiyamah, dan بَلْ ۜ رَانَ di Al-Muthaffifin. Dua tempat terakhir sekaligus mencegah idgham yang akan mengaburkan kata, sehingga مَنْ رَاقٍ tidak dibaca mar-raaq dan بَلْ رَانَ tidak dibaca bar-raan.",
                "Yang kedua imalah: memiringkan bunyi fathah ke arah kasrah dan alif ke arah ya, hanya pada satu kata dalam riwayat Hafs, yaitu مَجْرَاهَا pada surah Hud ayat 41, dibaca majreehaa dengan e miring. Kata lain yang berakhiran alif maqsurah tidak diimalahkan dalam riwayat Hafs.",
                "Yang ketiga isymam: pada kata تَأْمَنَّا di surah Yusuf ayat 11, nun pertama yang mati dilebur ke nun kedua, dan bibir diberi isyarat membulat seperti hendak mengucapkan dhammah tanpa mengeluarkan bunyi, untuk menunjukkan harakat asalnya. Cara lain yang juga sah adalah rawm, menyisakan sepertiga bunyi dhammah nun pertama. Yang keempat tashil: hamzah kedua dilunakkan di antara hamzah dan alif pada kata أَأَعْجَمِيٌّ di surah Fushshilat ayat 44. Ketiganya adalah kehalusan bunyi yang hampir mustahil tepat tanpa mendengar contoh guru; dengarkan contoh ayatnya dan tirukan perlahan.",
                "Selain itu ada alif yang ditulis tetapi hanya dibaca saat berhenti dan gugur saat disambung, ditandai lingkaran kecil di atasnya, seperti سَلَاسِلَا di Al-Insan, قَوَارِيرَا, الظُّنُونَا di Al-Ahzab, dan أَنَا yang alifnya gugur saat disambung kecuali pada tempat-tempat tertentu. Sebaliknya, kata يَبْصُطُ dan بَصْطَةً dibaca dengan sin walaupun ditulis dengan shad kecil di atasnya, dan kata ضَعْفٍ di surah Ar-Rum boleh dibaca dengan fathah atau dhammah pada dhad-nya.",
                "Catatan penting: naql, yaitu memindahkan harakat hamzah ke huruf mati sebelumnya, adalah ciri riwayat Warsy, bukan Hafs, jadi jangan memindahkan cara baca itu ke bacaan Hafs. Bila mendengar qari membaca berbeda pada tempat-tempat ini, kemungkinan besar ia membaca riwayat lain yang juga sah; bacaan kita tetap mengikuti satu riwayat yang dipelajari dari guru."
            ),
            bodyEn = listOf(
                "A few places are read specially in Hafs and marked in the mushaf. Saktah is a brief pause without taking a new breath, about two beats. In the widely taught Shatibiyyah route there are four: عِوَجَا ۜ قَيِّمًا in Al-Kahf, مَرْقَدِنَا ۜ هَٰذَا in Yasin, مَنْ ۜ رَاقٍ in Al-Qiyamah, and بَلْ ۜ رَانَ in Al-Mutaffifin, the last two also preventing a merging that would blur the word.",
                "Imalah tilts fathah toward kasrah in one Hafs word only, مَجْرَاهَا in Hud 41. Isymam rounds the lips silently in تَأْمَنَّا in Yusuf 11, showing the original dhammah; rawm, keeping a third of that vowel, is also valid. Tashil softens the second hamzah in أَأَعْجَمِيٌّ in Fussilat 44. These subtleties need a teacher's example.",
                "Some written alifs are read only when stopping, as in سَلَاسِلَا and الظُّنُونَا. يَبْصُطُ and بَصْطَةً are read with sin. Naql, moving a hamzah's vowel to the letter before it, belongs to Warsh, not Hafs, so do not transfer it."
            ),
            letters = "س ع ن ب ل ر م ج ي ء",
            examples = listOf(
                TajwidExample("وَلَمْ يَجْعَل لَّهُ عِوَجَا ۜ", "عِوَجَا ۜ", "wa lam yaj'al lahuu 'iwajaa", 18, 1),
                TajwidExample("وَقِيلَ مَنْ ۜ رَاقٍ", "مَنْ ۜ رَاقٍ", "wa qiila man raaq", 75, 27),
                TajwidExample("كَلَّا بَلْ ۜ رَانَ عَلَىٰ قُلُوبِهِمْ", "بَلْ ۜ رَانَ", "kallaa bal raana 'alaa quluubihim", 83, 14),
                TajwidExample("بِسْمِ اللَّهِ مَجْرَاهَا وَمُرْسَاهَا", "مَجْرَاهَا", "bismillaahi majreehaa wa mursaahaa", 11, 41),
                TajwidExample("قَالُوا يَا أَبَانَا مَا لَكَ لَا تَأْمَنَّا عَلَىٰ يُوسُفَ", "تَأْمَنَّا", "qaaluu yaa abaanaa maa laka laa ta'mannaa 'alaa yuusuf", 12, 11),
                TajwidExample("أَأَعْجَمِيٌّ وَعَرَبِيٌّ", "أَأَعْجَمِيٌّ", "a-a'jamiyyuw-wa 'arabiyy", 41, 44)
            ),
            source = "Hirz al-Amani (asy-Syathibi, w. 590 H); an-Nasyr dan Thayyibat an-Nasyr (Ibn al-Jazari, w. 833 H); at-Taysir (ad-Dani, w. 444 H).",
            sourceEn = "Hirz al-Amani (ash-Shatibi, d. 590 AH); an-Nashr and Tayyibat an-Nashr (Ibn al-Jazari, d. 833 AH); at-Taysir (ad-Dani, d. 444 AH)."
        ),
        TajwidLesson(
            id = "latihan-baca", stage = 4,
            title = "Latihan Baca Bertahap",
            titleEn = "Step-by-Step Reading Practice",
            summary = "Rencana latihan harian: dengar, tirukan, rekam, dan periksa satu kaidah setiap sesi.",
            summaryEn = "A daily practice plan: listen, imitate, record, and check one rule per session.",
            body = listOf(
                "Latihan yang baik itu singkat, rutin, dan terarah. Sepuluh menit sehari membaca tartil satu halaman sambil memperhatikan satu kaidah saja jauh lebih bermanfaat daripada membaca banyak halaman terburu-buru. Susun sesi begini: dua menit mendengar contoh ayat pelajaran yang sedang dipelajari sambil mengikuti mushaf, lima menit membaca ayat yang sama dengan suara terdengar, dua menit membaca halaman lain dan menandai hukum yang sama, satu menit mencatat kata yang masih salah.",
                "Urutan latihan mengikuti tahap pelajaran. Tahap dasar: ucapkan huruf berharakat fathah satu per satu dan bandingkan pasangan mirip seperti س dan ص. Tahap pertemuan huruf: baca surah pendek dan berhenti sejenak setiap menemukan nun mati, tanwin, atau mim mati untuk menyebut hukumnya dalam hati sebelum melanjutkan. Tahap panjang dan tebal-tipis: pakai ketukan jari untuk mad dan baca pasangan kata tebal-tipis bergantian. Tahap berhenti: tandai tempat berhenti sebelum membaca satu halaman.",
                "Rekam bacaan sendiri seminggu sekali dan dengarkan kembali sambil memegang mushaf; kesalahan yang tidak terasa saat membaca sering terdengar jelas saat diputar ulang. Bandingkan dengan bacaan qari pada ayat yang sama, bukan untuk meniru lagunya, melainkan untuk memeriksa makhraj, panjang mad, dan tempat berhenti.",
                "Tanda kemajuan yang sehat: huruf yang dulu tertukar mulai berbeda bunyinya, mad yang sama panjangnya konsisten, berhenti tidak lagi memotong makna, dan kita mulai mengenali hukum bacaan sebelum membacanya. Bila satu kaidah masih sering salah setelah dua pekan, kembali ke pelajarannya dan latih contohnya saja, jangan memaksa lanjut.",
                "Jaga adab dan niat: berwudu bila mampu, membaca dengan tartil dan suara yang baik tanpa dibuat-buat, serta merenungi makna ayat. Tujuan latihan bukan cepat khatam atau memamerkan suara, melainkan bacaan yang benar dan hati yang hadir."
            ),
            bodyEn = listOf(
                "Good practice is short, regular, and focused. Ten minutes a day reading one page slowly while watching a single rule beats many rushed pages. A simple session: two minutes listening to the lesson examples while following the mushaf, five minutes reading aloud, two minutes finding the same rule on another page, one minute noting words still missed.",
                "Follow the lesson stages: pronounce letters and compare similar pairs; pause at every silent nun, tanwin, and mim to name its rule; tap a finger for mad lengths; and mark stopping places before reading a page.",
                "Record yourself weekly and listen back with the mushaf open. Healthy progress means letters stop swapping, mad lengths stay consistent, stops no longer cut meaning, and you recognize rules before reading them."
            ),
            letters = "ن م ا و ي ق ط ب ج د",
            examples = listOf(
                TajwidExample("قَدْ أَفْلَحَ الْمُؤْمِنُونَ", "قَدْ أَفْلَحَ", "qad aflahal-mu'minuun", 23, 1),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1),
                TajwidExample("وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا", "وَرَتِّلِ الْقُرْآنَ", "wa rattilil-qur'aana tartiilaa", 73, 4)
            ),
            source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); at-Tahdid (ad-Dani, w. 444 H). Rencana sesi disusun proyek dari kaidah-kaidah itu.",
            sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); at-Tahdid (ad-Dani, d. 444 AH). The session plan is the project's own arrangement of those rules."
        ),
        TajwidLesson(
            id = "latihan-talaqqi", stage = 4,
            title = "Latihan dan Talaqqi dengan Guru",
            titleEn = "Practice and Learning Face to Face with a Teacher",
            summary = "Cara berlatih yang efektif dan mengapa bacaan tetap perlu disetorkan kepada guru.",
            summaryEn = "How to practice effectively and why recitation still needs a teacher's ear.",
            body = listOf(
                "Tajwid pada akhirnya adalah keterampilan, seperti berenang: membaca teorinya saja tidak cukup. Latihan yang efektif itu singkat tetapi rutin. Misalnya sepuluh menit sehari membaca satu halaman dengan tartil, perlahan dan jelas, sambil memperhatikan satu kaidah saja, jauh lebih bermanfaat daripada membaca banyak halaman terburu-buru tanpa perhatian.",
                "Urutan latihan yang disarankan: pertama, dengarkan bacaan qari yang bacaannya jelas sambil mengikuti mushaf dengan mata. Kedua, tirukan ayat demi ayat dengan suara yang terdengar oleh telinga sendiri, jangan hanya dalam hati. Ketiga, rekam bacaan sendiri sesekali dan dengarkan kembali; banyak kesalahan yang baru terdengar saat diputar ulang. Keempat, tandai kata-kata yang sering salah dan ulangi khusus kata itu.",
                "Namun ada batas latihan mandiri: telinga kita sering tidak menangkap kesalahan sendiri, terutama makhraj huruf yang mirip. Di sinilah talaqqi berperan, yaitu membaca di hadapan guru yang mendengar, membetulkan, dan memberi contoh. Inilah cara Al-Qur'an diajarkan sejak masa Nabi, dan sanad bacaan para guru bersambung dengan cara itu. Carilah guru di masjid atau majelis terdekat, atau kelas daring dengan guru yang benar-benar menyimak bacaan, bukan hanya memberi materi.",
                "Saat menyetor bacaan, jangan malu dikoreksi; koreksi adalah inti talaqqi. Catat koreksi guru, misalnya huruf tertentu yang masih tertukar atau mad yang kurang panjang, lalu latih khusus hal itu sebelum pertemuan berikutnya. Kemajuan tajwid biasanya terasa setelah beberapa pekan latihan yang jujur seperti ini.",
                "Terakhir, jaga adab membaca: berwudu bila mampu, menghadap kiblat, membaca dengan tartil dan suara yang baik tanpa dibuat-buat, serta merenungi makna ayat yang dibaca. Tujuan tajwid bukan memamerkan suara, melainkan menjaga bacaan dan menghadirkan hati di hadapan kalam Allah."
            ),
            bodyEn = listOf(
                "Tajwid is a skill, like swimming: theory alone is not enough. Short daily practice beats rare long sessions. Read one page slowly and clearly for ten minutes, focusing on a single rule at a time.",
                "A good routine: listen to a clear reciter while following the mushaf, imitate verse by verse out loud, record yourself now and then, and drill the words you often miss.",
                "But self-practice has limits, because we rarely hear our own mistakes. Talaqqi, reciting before a teacher who listens and corrects, is how the Qur'an has always been taught. Find a teacher at a nearby mosque or an online class where your recitation is actually heard, note every correction, and drill it before the next session."
            ),
            letters = "ن م ق ط ب ج د ا و ي",
            examples = listOf(
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الْحَمْدُ لِلَّهِ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "إِنَّا أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            ),
            source = "Muqaddimah al-Jazariyyah dan Munjid al-Muqri'in (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H).",
            sourceEn = "Muqaddimah al-Jazariyyah and Munjid al-Muqri'in (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH)."
        ),
        TajwidLesson(
            id = "glosarium", stage = 4,
            title = "Glosarium Istilah Tajwid",
            titleEn = "Tajwid Glossary",
            summary = "Arti istilah-istilah tajwid dengan bahasa awam, untuk dibuka kapan saja saat lupa.",
            summaryEn = "Plain-language meanings of tajwid terms, to open whenever one slips your mind.",
            body = listOf(
                "Halaman ini mengumpulkan istilah yang dipakai di semua pelajaran, dengan arti bahasa awam. Buka kembali kapan pun menemukan istilah yang lupa; tidak perlu dihafal sekaligus. Istilah diurutkan mengikuti urutan belajar: huruf dan bunyinya, pertemuan huruf, panjang bacaan, lalu berhenti.",
                "Setiap istilah disertai arti singkatnya. Bila ingin contoh ayatnya, cari istilah itu pada kolom pencarian daftar pelajaran; pelajaran yang membahasnya akan muncul.",
                "Mengenal nama hukum membantu saat bertanya kepada guru: sebutkan istilahnya dan contoh katanya, misalnya ikhfa pada أَنْزَلْنَاهُ, dan guru dapat langsung menunjukkan cara membacanya."
            ),
            bodyEn = listOf(
                "This page gathers the terms used across all lessons in plain language. Reopen it whenever a term slips your mind; there is no need to memorize it at once.",
                "Knowing a rule's name helps when asking a teacher: name the rule and its example word, and the teacher can show you the sound right away."
            ),
            letters = "ن م ا و ي ق ل ر",
            examples = listOf(
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1),
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ", "qul huwallaahu ahad", 112, 1)
            ),
            source = "Istilah dari Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H), Tuhfatul Athfal (al-Jamzuri), dan 'Ilal al-Wuquf (as-Sajawandi, w. 560 H); arti awam ditulis proyek.",
            sourceEn = "Terms from Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH), Tuhfatul Athfal (al-Jamzuri), and 'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); plain meanings written by the project."
        )
    )

    val GLOSSARY: List<TajwidTerm> = listOf(
        TajwidTerm("Makhraj", "Makhraj", "Tempat keluarnya bunyi huruf.", "The place a letter's sound comes from."),
        TajwidTerm("Sifat huruf", "Letter qualities", "Watak bunyi huruf, misalnya tebal, tipis, berdesis, atau memantul.", "A letter's sound character: heavy, light, breathy, echoing, and so on."),
        TajwidTerm("Ghunnah", "Ghunnah", "Dengung dari rongga hidung pada nun dan mim, lamanya sekitar dua harakat.", "The nasal hum of nun and mim, about two beats."),
        TajwidTerm("Harakat", "Beat (harakah)", "Satuan panjang bacaan, kira-kira satu ketukan jari.", "A unit of recitation length, about one finger tap."),
        TajwidTerm("Sakinah / sukun", "Silent (sukun)", "Huruf mati, tidak berharakat.", "A letter with no vowel."),
        TajwidTerm("Tanwin", "Tanwin", "Bunyi nun di akhir kata, ditandai harakat ganda.", "The nun sound at a word's end, marked by doubled vowel signs."),
        TajwidTerm("Izhar", "Izhar", "Membaca nun atau mim mati dengan jelas.", "Pronouncing a silent nun or mim clearly."),
        TajwidTerm("Idgham", "Idgham", "Melebur huruf pertama ke huruf berikutnya menjadi satu huruf bertasydid.", "Merging one letter into the next as a doubled letter."),
        TajwidTerm("Iqlab", "Iqlab", "Nun mati atau tanwin bertemu ba berubah menjadi bunyi mim samar berdengung.", "Silent nun or tanwin before ba becoming a veiled mim hum."),
        TajwidTerm("Ikhfa", "Ikhfa", "Menyamarkan bunyi nun atau mim mati sambil berdengung.", "Veiling a silent nun or mim with a hum."),
        TajwidTerm("Hamzah washal", "Hamzah washal", "Alif awal kata yang hanya dibaca bila memulai dari kata itu.", "An initial alif pronounced only when starting from that word."),
        TajwidTerm("Qamariyah", "Moon letters", "Huruf sesudah lam al- yang membuat lam dibaca jelas, seperti الْقَمَرُ.", "Letters after al- that keep the lam clear, as in الْقَمَرُ."),
        TajwidTerm("Syamsiyah", "Sun letters", "Huruf sesudah lam al- yang membuat lam melebur, seperti الشَّمْسُ.", "Letters after al- that absorb the lam, as in الشَّمْسُ."),
        TajwidTerm("Mad", "Mad", "Memanjangkan bunyi huruf mad: alif, wau mati, atau ya mati.", "Lengthening a mad letter: alif, silent waw, or silent ya."),
        TajwidTerm("Mad thabi'i", "Natural mad", "Mad dasar dua harakat tanpa sebab tambahan.", "The basic two-beat lengthening with no extra cause."),
        TajwidTerm("Qalqalah", "Qalqalah", "Pantulan ringan huruf ق ط ب ج د yang mati.", "The light echo of silent ق ط ب ج د."),
        TajwidTerm("Tafkhim", "Tafkhim", "Menebalkan bunyi huruf dengan mengangkat pangkal lidah.", "Making a letter heavy by raising the back of the tongue."),
        TajwidTerm("Tarqiq", "Tarqiq", "Menipiskan bunyi huruf dengan menurunkan lidah.", "Making a letter light by lowering the tongue."),
        TajwidTerm("Lam jalalah", "Lam jalalah", "Lam bertasydid pada lafaz Allah, tebal atau tipis mengikuti harakat sebelumnya.", "The doubled lam in Allah's name, heavy or light by the vowel before it."),
        TajwidTerm("Waqaf", "Waqf", "Berhenti sejenak di akhir kata untuk bernapas, dengan niat melanjutkan.", "Pausing at a word's end to breathe, intending to continue."),
        TajwidTerm("Ibtida", "Ibtida", "Memulai bacaan, di awal atau setelah berhenti, dari kata yang maknanya utuh.", "Starting recitation where the meaning stands on its own."),
        TajwidTerm("Saktah", "Saktah", "Jeda sangat singkat tanpa mengambil napas baru, pada tempat tertentu.", "A very brief pause without a new breath, at specific places."),
        TajwidTerm("Imalah", "Imalah", "Memiringkan fathah ke arah kasrah, hanya pada مَجْرَاهَا dalam riwayat Hafs.", "Tilting fathah toward kasrah, only in مَجْرَاهَا in Hafs."),
        TajwidTerm("Isymam", "Isymam", "Isyarat bibir membulat tanpa bunyi, pada تَأْمَنَّا.", "Rounding the lips silently, in تَأْمَنَّا."),
        TajwidTerm("Tashil", "Tashil", "Melunakkan hamzah kedua di antara hamzah dan alif, pada أَأَعْجَمِيٌّ.", "Softening the second hamzah, in أَأَعْجَمِيٌّ."),
        TajwidTerm("Tartil", "Tartil", "Membaca perlahan, jelas, dan tertib sesuai kaidah.", "Reading slowly, clearly, and in order by the rules."),
        TajwidTerm("Talaqqi", "Talaqqi", "Belajar membaca langsung di hadapan guru yang mendengar dan membetulkan.", "Learning recitation face to face with a teacher who corrects you."),
        TajwidTerm("Riwayat Hafs", "Hafs reading", "Cara baca dari Imam 'Ashim melalui Hafs, yang dipakai mushaf Indonesia.", "The reading of Imam 'Asim through Hafs, used in Indonesian mushafs.")
    )

    val QUIZ: List<TajwidQuiz> = listOf(
        TajwidQuiz("kuis-pengantar-hafs", "pengantar",
            "Riwayat bacaan yang dipakai mushaf cetakan Indonesia adalah...",
            "The reading used in Indonesian printed mushafs is...",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            listOf("Riwayat Hafs dari Imam 'Ashim", "Riwayat Warsy dari Imam Nafi'", "Riwayat Qalun dari Imam Nafi'", "Riwayat ad-Duri dari Imam Abu 'Amr"),
            listOf("Hafs from Imam 'Asim", "Warsh from Imam Nafi'", "Qalun from Imam Nafi'", "ad-Duri from Imam Abu 'Amr"),
            0,
            "Mushaf Indonesia mengikuti riwayat Hafs dari Imam 'Ashim, dan pelajaran di aplikasi ini mengikutinya.",
            "Indonesian mushafs follow Hafs from Imam 'Asim, and so do these lessons.", 1, 1),
        TajwidQuiz("kuis-makhraj-tenggorokan", "makhraj",
            "Huruf ع dan ح keluar dari daerah...",
            "The letters ع and ح come from...",
            "أَنْعَمْتَ عَلَيْهِمْ",
            listOf("Bibir", "Tengah tenggorokan", "Ujung lidah", "Rongga hidung"),
            listOf("The lips", "The middle of the throat", "The tip of the tongue", "The nasal cavity"),
            1,
            "ع dan ح keluar dari tengah tenggorokan; ء dan ه dari pangkalnya, غ dan خ dari ujungnya.",
            "ع and ح come from the middle of the throat; ء and ه from its deepest part, غ and خ from its top.", 1, 7),
        TajwidQuiz("kuis-makhraj-bibir", "makhraj",
            "Huruf yang keluar dari kedua bibir adalah...",
            "The letters that come from both lips are...",
            "قُلْ هُوَ اللَّهُ أَحَدٌ",
            listOf("ف dan ث", "ق dan ك", "ب, م, dan و", "ن dan ر"),
            listOf("ف and ث", "ق and ك", "ب, م, and و", "ن and ر"),
            2,
            "ب, م, dan و keluar dari kedua bibir; ف dari bibir bawah menyentuh gigi seri atas.",
            "ب, م, and و come from both lips; ف from the lower lip against the upper front teeth.", 112, 1),
        TajwidQuiz("kuis-sifat-hams", "sifat-huruf",
            "Sifat hams berarti huruf dibaca dengan...",
            "The quality hams means the letter is read with...",
            "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ",
            listOf("Dengung dari hidung", "Pantulan bunyi", "Desis napas yang mengalir", "Bunyi yang ditebalkan"),
            listOf("A nasal hum", "An echo", "Flowing breath hiss", "A heavy sound"),
            2,
            "Huruf hams seperti ش, ح, dan س dibaca dengan desis napas yang ikut mengalir.",
            "Hams letters such as ش, ح, and س are read with flowing breath.", 94, 1),
        TajwidQuiz("kuis-sifat-ithbaq", "sifat-huruf",
            "Huruf ص, ض, ط, dan ظ bersifat ithbaq, artinya...",
            "The letters ص, ض, ط, and ظ have ithbaq, meaning...",
            "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            listOf("Lidah menempel ke langit-langit dan bunyi sangat tebal", "Bunyi berdesis seperti siulan", "Bunyi memantul saat mati", "Udara menyebar di mulut"),
            listOf("The tongue presses the palate and the sound is very heavy", "The sound whistles", "The sound echoes when silent", "Air spreads in the mouth"),
            0,
            "Ithbaq adalah lidah menempel ke langit-langit sehingga bunyi ص, ض, ط, ظ sangat tebal.",
            "Ithbaq presses the tongue to the palate, making ص, ض, ط, ظ very heavy.", 1, 6),
        TajwidQuiz("kuis-izhar", "nun-sakinah",
            "Nun mati pada potongan ayat ini bertemu huruf ع. Hukum bacaannya adalah...",
            "The silent nun in this phrase is followed by the letter ع. Its rule is...",
            "أَنْعَمْتَ عَلَيْهِمْ",
            listOf("Izhar", "Ikhfa", "Iqlab", "Idgham bighunnah"),
            listOf("Izhar (clear)", "Ikhfa (hidden)", "Iqlab (converted)", "Idgham with ghunnah"),
            0,
            "ع adalah huruf tenggorokan, jadi nun dibaca jelas apa adanya. Ini hukum izhar.",
            "ع is a throat letter, so the nun is pronounced clearly. This is izhar.", 1, 7),
        TajwidQuiz("kuis-idgham-bighunnah", "nun-sakinah",
            "Nun mati pada مَنْ bertemu huruf ي. Hukum bacaannya adalah...",
            "The silent nun of مَنْ is followed by ي. Its rule is...",
            "مَن يَقُولُ",
            listOf("Izhar", "Iqlab", "Idgham bighunnah", "Ikhfa syafawi"),
            listOf("Izhar (clear)", "Iqlab (converted)", "Idgham with ghunnah", "Ikhfa syafawi"),
            2,
            "ي adalah salah satu huruf idgham bighunnah (ي ن م و), jadi nun melebur ke ya disertai dengung dua harakat.",
            "ي is one of the idgham bighunnah letters (ي ن م و), so the nun merges into the ya with a two-beat hum.", 2, 8),
        TajwidQuiz("kuis-idgham-bilaghunnah", "nun-sakinah",
            "Tanwin pada هُدًى bertemu huruf ل. Hukum bacaannya adalah...",
            "The tanwin of هُدًى is followed by ل. Its rule is...",
            "هُدًى لِّلْمُتَّقِينَ",
            listOf("Idgham bighunnah", "Idgham bilaghunnah", "Ikhfa", "Izhar syafawi"),
            listOf("Idgham with ghunnah", "Idgham without ghunnah", "Ikhfa (hidden)", "Izhar syafawi"),
            1,
            "ل dan ر adalah huruf idgham bilaghunnah: tanwin melebur ke lam tanpa dengung.",
            "ل and ر take idgham without ghunnah: the tanwin merges into the lam with no hum.", 2, 2),
        TajwidQuiz("kuis-iqlab", "nun-sakinah",
            "Nun mati pada مِنْ bertemu huruf ب. Hukum bacaannya adalah...",
            "The silent nun of مِنْ is followed by ب. Its rule is...",
            "مِنْ بَعْدِ",
            listOf("Ikhfa", "Izhar", "Idgham mitslain", "Iqlab"),
            listOf("Ikhfa (hidden)", "Izhar (clear)", "Idgham mitslain", "Iqlab (converted)"),
            3,
            "Nun mati bertemu ba berubah menjadi bunyi mim yang samar disertai dengung. Ini hukum iqlab.",
            "A silent nun before ba turns into a veiled mim sound with a hum. This is iqlab.", 2, 27),
        TajwidQuiz("kuis-ikhfa", "nun-sakinah",
            "Nun mati pada أَنْزَلْنَاهُ bertemu huruf ز. Hukum bacaannya adalah...",
            "The silent nun in أَنْزَلْنَاهُ is followed by ز. Its rule is...",
            "إِنَّا أَنْزَلْنَاهُ",
            listOf("Ikhfa", "Izhar", "Iqlab", "Idgham bilaghunnah"),
            listOf("Ikhfa (hidden)", "Izhar (clear)", "Iqlab (converted)", "Idgham without ghunnah"),
            0,
            "ز adalah salah satu dari lima belas huruf ikhfa, jadi nun dibaca samar disertai dengung dua harakat.",
            "ز is one of the fifteen ikhfa letters, so the nun is veiled with a two-beat hum.", 97, 1),
        TajwidQuiz("kuis-ikhfa-syafawi", "mim-sakinah",
            "Mim mati pada تَرْمِيهِمْ bertemu huruf ب. Hukum bacaannya adalah...",
            "The silent mim of تَرْمِيهِمْ is followed by ب. Its rule is...",
            "تَرْمِيهِم بِحِجَارَةٍ",
            listOf("Izhar syafawi", "Idgham mitslain", "Ikhfa syafawi", "Iqlab"),
            listOf("Izhar syafawi", "Idgham mitslain", "Ikhfa syafawi", "Iqlab (converted)"),
            2,
            "Mim mati bertemu ba dibaca samar dengan dengung dan bibir merapat ringan. Ini ikhfa syafawi.",
            "A silent mim before ba is veiled with a hum and lightly closed lips. This is ikhfa syafawi.", 105, 4),
        TajwidQuiz("kuis-idgham-mitslain", "mim-sakinah",
            "Mim mati pada لَهُمْ bertemu huruf م. Hukum bacaannya adalah...",
            "The silent mim of لَهُمْ is followed by م. Its rule is...",
            "لَهُم مَّا يَشَاءُونَ",
            listOf("Ikhfa syafawi", "Idgham mitslain", "Izhar syafawi", "Idgham bilaghunnah"),
            listOf("Ikhfa syafawi", "Idgham mitslain", "Izhar syafawi", "Idgham without ghunnah"),
            1,
            "Dua mim bertemu: mim pertama melebur ke mim kedua dan dibaca bertasydid dengan dengung. Ini idgham mitslain.",
            "Two mims meet: the first merges into the second as a doubled mim with a hum. This is idgham mitslain.", 42, 22),
        TajwidQuiz("kuis-izhar-syafawi", "mim-sakinah",
            "Mim mati pada أَلَمْ bertemu huruf ن. Hukum bacaannya adalah...",
            "The silent mim of أَلَمْ is followed by ن. Its rule is...",
            "أَلَمْ نَشْرَحْ",
            listOf("Ikhfa syafawi", "Idgham mitslain", "Iqlab", "Izhar syafawi"),
            listOf("Ikhfa syafawi", "Idgham mitslain", "Iqlab (converted)", "Izhar syafawi"),
            3,
            "Mim mati bertemu huruf selain ba dan mim dibaca jelas. Ini izhar syafawi.",
            "A silent mim before any letter other than ba or mim is pronounced clearly. This is izhar syafawi.", 94, 1),
        TajwidQuiz("kuis-idgham-mutajanisain", "idgham",
            "Dal mati pada قَدْ bertemu huruf ت. Peleburan ini disebut...",
            "The silent dal of قَدْ meets ت. This merging is called...",
            "قَد تَّبَيَّنَ الرُّشْدُ",
            listOf("Idgham mutamatsilain", "Idgham mutajanisain", "Ikhfa", "Izhar mutlaq"),
            listOf("Idgham mutamatsilain", "Idgham mutajanisain", "Ikhfa", "Izhar mutlaq"),
            1,
            "د dan ت tempat keluarnya sama tetapi sifatnya berbeda, jadi peleburannya idgham mutajanisain.",
            "د and ت share a place of articulation but differ in quality, so this is idgham mutajanisain.", 2, 256),
        TajwidQuiz("kuis-izhar-mutlaq", "idgham",
            "Nun mati pada الدُّنْيَا bertemu ي dalam satu kata. Nun dibaca...",
            "The silent nun of الدُّنْيَا meets ي in one word. The nun is read...",
            "وَمَا الْحَيَاةُ الدُّنْيَا",
            listOf("Melebur dengan dengung", "Samar dengan dengung", "Jelas apa adanya", "Berubah menjadi mim"),
            listOf("Merged with a hum", "Veiled with a hum", "Clearly as it is", "Changed into mim"),
            2,
            "Nun mati bertemu ya dalam satu kata adalah izhar mutlaq: nun tetap jelas agar kata tidak kabur.",
            "A silent nun before ya in one word is izhar mutlaq: it stays clear so the word is not blurred.", 6, 32),
        TajwidQuiz("kuis-lam-qamariyah", "hamzah-washal-lam",
            "Lam pada الْقَمَرُ dibaca jelas. Hukumnya disebut...",
            "The lam of الْقَمَرُ is read clearly. This is called...",
            "وَانشَقَّ الْقَمَرُ",
            listOf("Idgham syamsiyah", "Izhar qamariyah", "Ikhfa syafawi", "Idgham mutaqaribain"),
            listOf("Idgham syamsiyah", "Izhar qamariyah", "Ikhfa syafawi", "Idgham mutaqaribain"),
            1,
            "ق adalah huruf qamariyah, jadi lam ta'rif dibaca jelas: izhar qamariyah.",
            "ق is a moon letter, so the lam is read clearly: izhar qamariyah.", 54, 1),
        TajwidQuiz("kuis-lam-syamsiyah", "hamzah-washal-lam",
            "Lam pada الشَّمْسِ melebur ke huruf ش. Hukumnya disebut...",
            "The lam of الشَّمْسِ merges into ش. This is called...",
            "وَالشَّمْسِ وَضُحَاهَا",
            listOf("Izhar qamariyah", "Iqlab", "Idgham syamsiyah", "Izhar mutlaq"),
            listOf("Izhar qamariyah", "Iqlab", "Idgham syamsiyah", "Izhar mutlaq"),
            2,
            "ش adalah huruf syamsiyah, jadi lam melebur dan syin bertasydid: idgham syamsiyah, dibaca asy-syams.",
            "ش is a sun letter, so the lam merges and the shin doubles: idgham syamsiyah, read asy-syams.", 91, 1),
        TajwidQuiz("kuis-mad-lazim", "mad",
            "Berapa harakat panjang mad pada kata الضَّالِّينَ?",
            "How many beats is the mad in the word الضَّالِّينَ?",
            "وَلَا الضَّالِّينَ",
            listOf("Dua harakat", "Empat harakat", "Enam harakat", "Lima harakat"),
            listOf("Two beats", "Four beats", "Six beats", "Five beats"),
            2,
            "Huruf mad bertemu huruf bertasydid dalam satu kata adalah mad lazim, dibaca enam harakat.",
            "A mad letter followed by a doubled letter in one word is mad lazim, read for six beats.", 1, 7),
        TajwidQuiz("kuis-mad-wajib-muttashil", "mad",
            "Mad pada kata السَّمَاءِ, yang huruf madnya bertemu hamzah dalam satu kata, disebut...",
            "The mad in السَّمَاءِ, where the mad letter meets a hamzah in one word, is called...",
            "مِنَ السَّمَاءِ",
            listOf("Mad thabi'i", "Mad wajib muttashil", "Mad jaiz munfashil", "Mad layyin"),
            listOf("Mad thabi'i", "Mad wajib muttashil", "Mad jaiz munfashil", "Mad layyin"),
            1,
            "Huruf mad bertemu hamzah dalam satu kata adalah mad wajib muttashil, dibaca empat sampai lima harakat.",
            "A mad letter meeting a hamzah in the same word is mad wajib muttashil, read for four to five beats.", 2, 19),
        TajwidQuiz("kuis-mad-jaiz-munfashil", "mad",
            "Mad pada بِمَا yang bertemu hamzah di awal kata berikutnya disebut...",
            "The mad of بِمَا meeting a hamzah at the start of the next word is called...",
            "بِمَا أُنزِلَ",
            listOf("Mad jaiz munfashil", "Mad lazim", "Mad wajib muttashil", "Mad 'aridh lissukun"),
            listOf("Mad jaiz munfashil", "Mad lazim", "Mad wajib muttashil", "Mad 'aridh lissukun"),
            0,
            "Huruf mad di akhir kata bertemu hamzah di awal kata berikutnya adalah mad jaiz munfashil, boleh dua, empat, atau lima harakat.",
            "A mad letter at a word's end meeting a hamzah starting the next word is mad jaiz munfashil: two, four, or five beats.", 2, 4),
        TajwidQuiz("kuis-mad-badal", "mad-cabang",
            "Mad pada آمَنُوا, yang hamzahnya mendahului huruf mad, disebut...",
            "The mad in آمَنُوا, where hamzah precedes the mad letter, is called...",
            "إِنَّ الَّذِينَ آمَنُوا",
            listOf("Mad badal", "Mad wajib muttashil", "Mad lazim", "Mad shilah"),
            listOf("Mad badal", "Mad wajib muttashil", "Mad lazim", "Mad shilah"),
            0,
            "Hamzah sebelum huruf mad dalam satu kata adalah mad badal, dibaca dua harakat.",
            "A hamzah before a mad letter in one word is mad badal, read two beats.", 2, 62),
        TajwidQuiz("kuis-mad-shilah", "mad-cabang",
            "Ha kata ganti pada لَهُ مَا dipanjangkan dua harakat. Mad ini disebut...",
            "The pronoun ha in لَهُ مَا is lengthened two beats. This mad is called...",
            "لَهُ مَا فِي السَّمَاوَاتِ",
            listOf("Mad 'iwadh", "Mad shilah qashirah", "Mad tamkin", "Mad farq"),
            listOf("Mad 'iwadh", "Mad shilah qashirah", "Mad tamkin", "Mad farq"),
            1,
            "Ha dhamir diapit dua huruf berharakat dan sesudahnya bukan hamzah adalah mad shilah qashirah, dua harakat.",
            "A pronoun ha between two vowelled letters with no hamzah after it is mad shilah qashirah, two beats.", 2, 255),
        TajwidQuiz("kuis-qalqalah", "qalqalah-tafkhim",
            "Huruf ق pada الْفَلَقِ ketika berhenti di akhir ayat dibaca dengan pantulan. Sifat ini disebut...",
            "The ق of الْفَلَقِ echoes when stopping at the verse end. This quality is called...",
            "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
            listOf("Ghunnah", "Qalqalah", "Tafkhim", "Ikhfa"),
            listOf("Ghunnah (hum)", "Qalqalah (echo)", "Tafkhim (heaviness)", "Ikhfa (hiding)"),
            1,
            "ق adalah salah satu huruf qalqalah (ق ط ب ج د); saat mati karena berhenti, bunyinya dipantulkan ringan.",
            "ق is one of the qalqalah letters (ق ط ب ج د); when silenced by stopping, it is released with a light echo.", 113, 1),
        TajwidQuiz("kuis-qalqalah-kubra", "qalqalah",
            "Pantulan ba bertasydid pada وَتَبَّ saat berhenti disebut qalqalah...",
            "The echo of the doubled ba in وَتَبَّ when stopping is qalqalah...",
            "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ",
            listOf("Shughra", "Kubra", "Bighunnah", "Syafawi"),
            listOf("Shughra (small)", "Kubra (great)", "With ghunnah", "Syafawi"),
            1,
            "Huruf qalqalah yang mati karena berhenti, apalagi bertasydid, pantulannya paling jelas: qalqalah kubra.",
            "A qalqalah letter silenced by stopping, especially doubled, echoes most clearly: qalqalah kubra.", 111, 1),
        TajwidQuiz("kuis-tafkhim-isti-la", "tafkhim-tarqiq",
            "Huruf yang selalu dibaca tebal adalah huruf...",
            "The letters always read heavy are...",
            "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            listOf("Hams", "Qamariyah", "Isti'la: خ ص ض غ ط ق ظ", "Syamsiyah"),
            listOf("Hams", "Moon letters", "Isti'la: خ ص ض غ ط ق ظ", "Sun letters"),
            2,
            "Tujuh huruf isti'la خ ص ض غ ط ق ظ selalu tebal dalam keadaan apa pun.",
            "The seven isti'la letters خ ص ض غ ط ق ظ are always heavy.", 1, 6),
        TajwidQuiz("kuis-tafkhim-alif", "tafkhim-tarqiq",
            "Alif pada قَالَ dibaca tebal karena...",
            "The alif in قَالَ is heavy because...",
            "وَإِذْ قَالَ رَبُّكَ",
            listOf("Alif selalu tebal", "Alif mengikuti huruf sebelumnya yang tebal", "Ada hamzah sesudahnya", "Dibaca saat berhenti"),
            listOf("Alif is always heavy", "Alif follows the heavy letter before it", "A hamzah follows it", "It is read when stopping"),
            1,
            "Alif mengikuti huruf sebelumnya: tebal setelah qaf yang tebal pada قَالَ, tipis setelah kaf pada كَانَ.",
            "Alif follows the letter before it: heavy after qaf in قَالَ, light after kaf in كَانَ.", 2, 30),
        TajwidQuiz("kuis-lam-jalalah-tebal", "lam-jalalah",
            "Lam pada هُوَ اللَّهُ dibaca tebal karena huruf sebelumnya berharakat...",
            "The lam in هُوَ اللَّهُ is heavy because the letter before it has...",
            "قُلْ هُوَ اللَّهُ أَحَدٌ",
            listOf("Kasrah", "Dhammah", "Sukun", "Tanwin"),
            listOf("Kasrah", "Dhammah", "Sukun", "Tanwin"),
            1,
            "Lam jalalah tebal bila huruf sebelumnya fathah atau dhammah; pada هُوَ huruf sebelumnya dhammah.",
            "Lam jalalah is heavy after fathah or dhammah; in هُوَ the preceding vowel is dhammah.", 112, 1),
        TajwidQuiz("kuis-lam-jalalah-tipis", "lam-jalalah",
            "Lam pada بِسْمِ اللَّهِ dibaca tipis karena huruf sebelumnya berharakat...",
            "The lam in بِسْمِ اللَّهِ is light because the letter before it has...",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ",
            listOf("Fathah", "Dhammah", "Kasrah", "Sukun"),
            listOf("Fathah", "Dhammah", "Kasrah", "Sukun"),
            2,
            "Lam jalalah tipis bila huruf sebelumnya kasrah, seperti mim pada بِسْمِ.",
            "Lam jalalah is light after kasrah, as with the mim of بِسْمِ.", 1, 1),
        TajwidQuiz("kuis-ra-tipis", "ra",
            "Ra mati pada فِرْعَوْنَ dibaca tipis karena...",
            "The silent ra in فِرْعَوْنَ is light because...",
            "إِلَىٰ فِرْعَوْنَ وَمَلَئِهِ",
            listOf("Sesudahnya huruf isti'la", "Sebelumnya kasrah asli dan sesudahnya bukan huruf isti'la", "Sebelumnya dhammah", "Ra selalu tipis saat mati"),
            listOf("An isti'la letter follows it", "An original kasrah precedes it and no isti'la letter follows", "A dhammah precedes it", "Silent ra is always light"),
            1,
            "Ra mati setelah kasrah asli dalam kata yang sama dan tanpa huruf isti'la sesudahnya dibaca tipis.",
            "A silent ra after an original kasrah in the same word, with no isti'la letter after it, is light.", 11, 97),
        TajwidQuiz("kuis-ra-tebal", "ra",
            "Ra mati pada قِرْطَاسٍ dibaca tebal karena...",
            "The silent ra in قِرْطَاسٍ is heavy because...",
            "كِتَابًا فِي قِرْطَاسٍ",
            listOf("Sebelumnya fathah", "Sesudahnya huruf isti'la dalam kata yang sama", "Ra bertasydid", "Dibaca saat berhenti"),
            listOf("A fathah precedes it", "An isti'la letter follows it in the same word", "The ra is doubled", "It is read when stopping"),
            1,
            "Walaupun sebelumnya kasrah, huruf tha yang isti'la sesudah ra dalam kata yang sama membuat ra tebal.",
            "Although a kasrah precedes it, the isti'la letter tha after the ra in the same word makes it heavy.", 6, 7),
        TajwidQuiz("kuis-waqaf-muanaqah", "waqaf",
            "Tanda ۛ yang muncul berpasangan pada potongan ayat ini artinya...",
            "The paired sign ۛ in this phrase means...",
            "لَا رَيْبَ ۛ فِيهِ ۛ",
            listOf("Wajib berhenti di kedua tempat", "Tidak boleh berhenti sama sekali", "Lebih baik lanjut di kedua tempat", "Boleh berhenti pada salah satu tempat, tidak pada keduanya"),
            listOf("You must stop at both places", "You must not stop at all", "Continuing at both places is better", "Stop at one of the two places, not both"),
            3,
            "Tanda ۛ disebut mu'anaqah: pilih berhenti di salah satu dari dua tempat itu, jangan berhenti di keduanya.",
            "The sign ۛ is mu'anaqah: stop at one of the two places, not at both.", 2, 2),
        TajwidQuiz("kuis-waqaf-lazim", "waqaf",
            "Tanda mim kecil مـ di atas kata artinya...",
            "The small mim sign مـ above a word means...",
            "يَسْمَعُونَ ۘ وَالْمَوْتَىٰ",
            listOf("Lebih baik lanjut", "Boleh berhenti atau lanjut", "Wajib berhenti", "Jangan berhenti"),
            listOf("Continuing is better", "Either is fine", "You must stop", "Do not stop"),
            2,
            "Tanda مـ adalah waqaf lazim: wajib berhenti karena menyambungnya dapat mengubah makna.",
            "The sign مـ is waqf lazim: you must stop, because connecting could change the meaning.", 6, 36),
        TajwidQuiz("kuis-tanda-alif-kecil", "tanda-mushaf",
            "Alif kecil di atas huruf pada الرَّحْمَٰنِ dibaca...",
            "The small alif in الرَّحْمَٰنِ is read...",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ",
            listOf("Tidak dibaca sama sekali", "Panjang dua harakat", "Enam harakat", "Dengan dengung"),
            listOf("Not read at all", "Two beats long", "Six beats", "With a hum"),
            1,
            "Alif kecil menandakan mad dua harakat walaupun alifnya tidak ditulis penuh.",
            "A small alif marks a two-beat lengthening although the alif is not written in full.", 1, 1),
        TajwidQuiz("kuis-tanda-iqlab", "tanda-mushaf",
            "Mim kecil di atas nun mati atau tanwin menandakan hukum...",
            "A small mim over a silent nun or tanwin marks the rule of...",
            "مِنْ بَعْدِ مِيثَاقِهِ",
            listOf("Ikhfa", "Izhar", "Iqlab", "Idgham"),
            listOf("Ikhfa", "Izhar", "Iqlab", "Idgham"),
            2,
            "Mim kecil adalah tanda iqlab: nun atau tanwin berubah menjadi bunyi mim samar berdengung sebelum ba.",
            "The small mim marks iqlab: nun or tanwin becomes a veiled mim hum before ba.", 2, 27),
        TajwidQuiz("kuis-waqaf-qabih", "waqaf-ibtida",
            "Berhenti pada لَا إِلَٰهَ tanpa menyambung إِلَّا اللَّه disebut waqaf...",
            "Stopping at لَا إِلَٰهَ without connecting إِلَّا اللَّه is a ... stop.",
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ",
            listOf("Tam", "Kafi", "Hasan", "Qabih"),
            listOf("Tam (complete)", "Kafi (sufficient)", "Hasan (good)", "Qabih (bad)"),
            3,
            "Berhenti yang merusak makna disebut waqaf qabih dan harus dihindari.",
            "A stop that corrupts the meaning is waqf qabih and must be avoided.", 2, 255),
        TajwidQuiz("kuis-ibtida", "waqaf-ibtida",
            "Bila napas habis di tengah kalimat, cara melanjutkan yang benar adalah...",
            "If breath runs out mid-sentence, the right way to resume is...",
            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            listOf("Mulai dari kata berikutnya apa adanya", "Ulangi dari beberapa kata sebelumnya yang maknanya utuh", "Mulai dari awal surah", "Lompat ke ayat berikutnya"),
            listOf("Start from the next word as it is", "Repeat from a few words back where the meaning is whole", "Start from the surah's beginning", "Skip to the next verse"),
            1,
            "Berhenti karena terpaksa boleh, tetapi memulai lagi harus dari kata yang maknanya utuh dan berkaitan.",
            "A forced stop is allowed, but resume where the meaning is whole and connected.", 94, 5),
        TajwidQuiz("kuis-saktah", "bacaan-khusus-hafs",
            "Pada مَنْ ۜ رَاقٍ, jeda singkat tanpa mengambil napas baru disebut...",
            "In مَنْ ۜ رَاقٍ, the brief pause without a new breath is called...",
            "وَقِيلَ مَنْ ۜ رَاقٍ",
            listOf("Saktah", "Imalah", "Tashil", "Isymam"),
            listOf("Saktah", "Imalah", "Tashil", "Isymam"),
            0,
            "Saktah adalah jeda sejenak tanpa napas baru; pada مَنْ رَاقٍ ia juga mencegah idgham yang mengaburkan kata.",
            "Saktah is a brief pause without a new breath; in مَنْ رَاقٍ it also prevents a blurring merge.", 75, 27),
        TajwidQuiz("kuis-imalah", "bacaan-khusus-hafs",
            "Satu-satunya kata yang dibaca imalah dalam riwayat Hafs adalah...",
            "The only word read with imalah in Hafs is...",
            "بِسْمِ اللَّهِ مَجْرَاهَا",
            listOf("مُرْسَاهَا", "مَجْرَاهَا", "ضُحَاهَا", "هُدَاهَا"),
            listOf("مُرْسَاهَا", "مَجْرَاهَا", "ضُحَاهَا", "هُدَاهَا"),
            1,
            "Imalah dalam riwayat Hafs hanya pada مَجْرَاهَا di surah Hud ayat 41, dibaca majreehaa.",
            "Imalah in Hafs occurs only in مَجْرَاهَا in Hud 41, read majreehaa.", 11, 41),
        TajwidQuiz("kuis-latihan-tartil", "latihan-baca",
            "Latihan yang paling bermanfaat untuk pemula adalah...",
            "The most useful practice for a beginner is...",
            "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            listOf("Membaca banyak halaman secepat mungkin", "Sepuluh menit tartil sambil memperhatikan satu kaidah", "Menghafal istilah tanpa membaca", "Meniru lagu qari terkenal"),
            listOf("Reading many pages as fast as possible", "Ten minutes of tartil watching one rule", "Memorizing terms without reading", "Imitating a famous reciter's tune"),
            1,
            "Latihan singkat, rutin, dan terarah pada satu kaidah lebih bermanfaat daripada membaca banyak tanpa perhatian.",
            "Short, regular practice focused on one rule beats reading a lot without attention.", 73, 4),
        TajwidQuiz("kuis-talaqqi", "latihan-talaqqi",
            "Talaqqi artinya...",
            "Talaqqi means...",
            "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            listOf("Menghafal matan tajwid", "Membaca di hadapan guru yang mendengar dan membetulkan", "Mendengar murottal sambil tidur", "Membaca tanpa suara dalam hati"),
            listOf("Memorizing tajwid poems", "Reciting before a teacher who listens and corrects", "Listening to murottal while sleeping", "Reading silently in the heart"),
            1,
            "Talaqqi adalah membaca di hadapan guru yang menyimak dan membetulkan bacaan kita.",
            "Talaqqi is reciting before a teacher who listens and corrects your recitation.", 1, 2),
        TajwidQuiz("kuis-glosarium-ghunnah", "glosarium",
            "Ghunnah adalah...",
            "Ghunnah is...",
            "إِنَّا أَنْزَلْنَاهُ",
            listOf("Pantulan huruf mati", "Dengung dari rongga hidung", "Bunyi huruf yang ditebalkan", "Jeda tanpa napas baru"),
            listOf("The echo of a silent letter", "The hum from the nasal cavity", "A heavy letter sound", "A pause without a new breath"),
            1,
            "Ghunnah adalah dengung nun dan mim dari rongga hidung, lamanya sekitar dua harakat.",
            "Ghunnah is the nasal hum of nun and mim, about two beats.", 97, 1)
    )

    /** Pelajaran dengan [id] tertentu, atau null bila tidak ada. */
    fun lesson(id: String): TajwidLesson? = LESSONS.firstOrNull { it.id == id }

    /** Pelajaran-pelajaran pada tahap [stage], urut sesuai peta belajar. */
    fun lessonsInStage(stage: Int): List<TajwidLesson> =
        LESSONS.filter { it.stage == stage }

    /** Soal kuis milik satu pelajaran, untuk kuis per bab. */
    fun quizForLesson(lessonId: String): List<TajwidQuiz> =
        QUIZ.filter { it.lessonId == lessonId }

    /** Persen kemajuan 0..100 dari pelajaran yang selesai. */
    fun progressPercent(doneIds: Set<String>): Int {
        if (LESSONS.isEmpty()) return 100
        val done = LESSONS.count { it.id in doneIds }
        return done * 100 / LESSONS.size
    }

    /**
     * Mencari pelajaran yang judul, ringkasan, isi, huruf, atau
     * sumbernya memuat [query] (tidak peka huruf besar-kecil).
     * Query kosong mengembalikan semua pelajaran.
     */
    fun search(query: String): List<TajwidLesson> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return LESSONS
        return LESSONS.filter { lesson ->
            lesson.id.contains(q) ||
                lesson.title.lowercase().contains(q) ||
                lesson.titleEn.lowercase().contains(q) ||
                lesson.summary.lowercase().contains(q) ||
                lesson.summaryEn.lowercase().contains(q) ||
                lesson.letters.contains(q) ||
                lesson.source.lowercase().contains(q) ||
                lesson.body.any { it.lowercase().contains(q) } ||
                lesson.bodyEn.any { it.lowercase().contains(q) }
        }
    }
}

/**
 * Logika murni penyajian bacaan tajwid (v2.0.4): teks pelajaran
 * tidak lagi ditumpuk sebagai dinding paragraf. Satu pelajaran
 * dibuka per bagian pendek — inti, materi per paragraf yang
 * dipecah menjadi poin kalimat, contoh ayat satu per halaman,
 * ingat ini, lalu latihan. Materi tidak dikurangi: poin-poin
 * [points] bila digabung kembali sama dengan paragraf aslinya.
 */
object TajwidReadingLogic {

    /** Jenis halaman satu pelajaran, urut tampilnya. */
    enum class PageKind { INTI, MATERI, CONTOH, ISTILAH, INGAT, LATIHAN }

    /**
     * Pecah satu paragraf menjadi poin-poin kalimat pendek.
     * Kalimat sangat panjang dipecah lagi pada titik koma agar
     * satu poin tetap ringan dibaca di layar kecil. Isi tidak
     * berubah, hanya batas tampilnya.
     */
    fun points(paragraph: String): List<String> {
        val sentences = mutableListOf<String>()
        var start = 0
        var i = 0
        while (i < paragraph.length) {
            val c = paragraph[i]
            val next = paragraph.getOrNull(i + 1)
            // Akhir kalimat: titik/tanda seru/tanya diikuti spasi
            // dan huruf besar atau huruf Arab, bukan singkatan
            // seperti "QS." yang diikuti nama surah tetap kalimat
            // sama bila sesudahnya angka.
            if ((c == '.' || c == '!' || c == '?') && next == ' ') {
                val after = paragraph.getOrNull(i + 2)
                val boundary = after != null &&
                    (after.isUpperCase() || after in '؀'..'ۿ')
                if (boundary) {
                    sentences += paragraph.substring(start, i + 1).trim()
                    start = i + 2
                    i = start
                    continue
                }
            }
            i++
        }
        val tail = paragraph.substring(start).trim()
        if (tail.isNotEmpty()) sentences += tail
        // Kalimat kepanjangan dipecah pada titik koma/koma,
        // digabung kembali per potongan yang muat. Tanda baca
        // asli dipertahankan pada akhir tiap potongan.
        val result = mutableListOf<String>()
        for (sentence in sentences) {
            if (sentence.length <= 190) {
                result += sentence
                continue
            }
            val pieces = sentence.split(Regex("(?<=[;,]) "))
            var chunk = ""
            for (piece in pieces) {
                val candidate =
                    if (chunk.isEmpty()) piece else "$chunk $piece"
                if (candidate.length <= 190 || chunk.isEmpty()) {
                    chunk = candidate
                } else {
                    result += chunk.trim()
                    chunk = piece
                }
            }
            if (chunk.isNotBlank()) result += chunk.trim()
        }
        return result.filter { it.isNotBlank() }
    }

    /**
     * Kalimat peringatan/kesalahan umum dari isi pelajaran:
     * kalimat yang memuat kata jangan, tidak boleh, kesalahan,
     * atau hati-hati. Ditampilkan di halaman Ingat ini.
     */
    fun warnings(paragraphs: List<String>): List<String> {
        val markers = listOf(
            "jangan", "tidak boleh", "kesalahan", "hati-hati",
            "do not", "don't", "never", "mistake", "careful"
        )
        return paragraphs.flatMap { points(it) }
            .filter { point ->
                markers.any { point.lowercase().contains(it) }
            }
            .distinct()
            .take(4)
    }

    /**
     * Daftar jenis halaman satu pelajaran. Pelajaran glosarium
     * memakai halaman ISTILAH (beberapa istilah per halaman)
     * menggantikan halaman contoh.
     */
    fun pages(
        bodyCount: Int,
        exampleCount: Int,
        termCount: Int
    ): List<PageKind> {
        val result = mutableListOf(PageKind.INTI)
        repeat(bodyCount.coerceAtLeast(0)) { result += PageKind.MATERI }
        if (termCount > 0) {
            repeat(termPages(termCount)) { result += PageKind.ISTILAH }
        } else {
            repeat(exampleCount.coerceAtLeast(0)) {
                result += PageKind.CONTOH
            }
        }
        result += PageKind.INGAT
        result += PageKind.LATIHAN
        return result
    }

    /** Istilah per halaman glosarium: tiga agar tidak menumpuk. */
    const val TERMS_PER_PAGE = 3

    fun termPages(termCount: Int): Int =
        if (termCount <= 0) 0
        else (termCount + TERMS_PER_PAGE - 1) / TERMS_PER_PAGE

    /** Indeks halaman dijaga tetap dalam rentang sah. */
    fun clampPage(page: Int, total: Int): Int =
        if (total <= 0) 0 else page.coerceIn(0, total - 1)
}
