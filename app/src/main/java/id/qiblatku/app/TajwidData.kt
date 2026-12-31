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

    /** 21 pelajaran dalam 4 tahap; isinya di TajwidLessons*.kt. */
    val LESSONS: List<TajwidLesson> =
        TAJWID_LESSONS_TAHAP_1_2 + TAJWID_LESSONS_TAHAP_3_4

    val GLOSSARY: List<TajwidTerm> = TAJWID_GLOSSARY

    val QUIZ: List<TajwidQuiz> = TAJWID_QUIZ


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
