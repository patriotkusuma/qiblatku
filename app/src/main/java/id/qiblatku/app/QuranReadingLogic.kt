package id.qiblatku.app

/**
 * Logika baca Al-Qur'an v2.1 (murni, tanpa Android, teruji JVM):
 * penanda warna hukum tajwid, tema baca, dan mode Pemula/Anak.
 *
 * Penanda warna HANYA tampilan: teks mushaf Tanzil verbatim tidak
 * diubah sama sekali, yang dihitung hanya rentang huruf yang
 * diwarnai. Hukum yang terbaca pasti dari tulisan ditandai
 * (nun sakinah/tanwin, mim sakinah, mad bertanda, qalqalah
 * bersukun, huruf isti'la/ra/lam jalalah tafkhim, tanda waqaf).
 * Hukum yang bergantung pada cara berhenti atau konteks lisan
 * (mis. mad 'aridh saat waqaf, tafkhim ra sakinah setelah kasrah
 * pada kata tertentu, saktah, imalah) TIDAK diklaim pasti oleh
 * penanda ini; keterangan itu ditampilkan jujur di legenda dan
 * pengguna diarahkan ke pelajaran tajwid serta guru/talaqqi.
 */
object TajwidHighlight {

    /** Kelompok hukum yang diwarnai, dengan warna terang/gelap. */
    enum class Group(
        val id: String,
        val label: String,
        val plain: String,
        val lessonId: String,
        val lightHex: String,
        val darkHex: String
    ) {
        NUN(
            "nun", "Nun sakinah & tanwin",
            "Nun mati atau tanwin bertemu huruf berikutnya: bisa " +
                "jelas, melebur, berubah jadi mim, atau samar.",
            "nun-sakinah", "#C0392B", "#FF9D8A"
        ),
        MIM(
            "mim", "Mim sakinah",
            "Mim mati bertemu huruf berikutnya: samar di bibir, " +
                "melebur, atau jelas.",
            "mim-sakinah", "#7D3C98", "#D2A6E8"
        ),
        MAD(
            "mad", "Mad (panjang)",
            "Bacaan dipanjangkan, umumnya dua ketukan; tanda " +
                "maddah berarti lebih panjang.",
            "mad", "#1A6FB5", "#8FC7F2"
        ),
        QALQALAH(
            "qalqalah", "Qalqalah (pantulan)",
            "Huruf qaf, tha, ba, jim, dal yang mati dipantulkan " +
                "ringan.",
            "qalqalah", "#B9770E", "#F5C86B"
        ),
        TAFKHIM(
            "tafkhim", "Tafkhim (tebal)",
            "Huruf dibaca tebal dengan mulut penuh, misalnya " +
                "huruf isti'la, ra berfathah/dammah, dan lam " +
                "pada lafaz Allah setelah fathah/dammah.",
            "tafkhim-tarqiq", "#1E8449", "#7ED6A5"
        ),
        WAQAF(
            "waqaf", "Tanda waqaf (berhenti)",
            "Tanda kecil di mushaf yang memandu boleh atau " +
                "sebaiknya berhenti di situ.",
            "waqaf", "#616A6B", "#C9D1D1"
        )
    }

    /** Satu rentang huruf yang diwarnai pada teks ayat. */
    data class Span(
        val start: Int,
        val end: Int,
        val group: Group,
        /** Nama hukum spesifik, mis. "Ikhfa" atau "Idgham bigunnah". */
        val rule: String
    )

    // Kode huruf Arab yang dipakai aturan.
    private const val HAMZAH = 0x0621
    private const val ALIF_MADDAH = 0x0622
    private const val ALIF_HAMZAH_ABOVE = 0x0623
    private const val WAW_HAMZAH = 0x0624
    private const val ALIF_HAMZAH_BELOW = 0x0625
    private const val YA_HAMZAH = 0x0626
    private const val ALIF = 0x0627
    private const val BA = 0x0628
    private const val TA = 0x062A
    private const val TSA = 0x062B
    private const val JIM = 0x062C
    private const val HA = 0x062D
    private const val KHA = 0x062E
    private const val DAL = 0x062F
    private const val DZAL = 0x0630
    private const val RA = 0x0631
    private const val ZAI = 0x0632
    private const val SIN = 0x0633
    private const val SYIN = 0x0634
    private const val SHAD = 0x0635
    private const val DHAD = 0x0636
    private const val THA = 0x0637
    private const val ZHA = 0x0638
    private const val AIN = 0x0639
    private const val GHAIN = 0x063A
    private const val FA = 0x0641
    private const val QAF = 0x0642
    private const val KAF = 0x0643
    private const val LAM = 0x0644
    private const val MIM = 0x0645
    private const val NUN = 0x0646
    private const val HA2 = 0x0647
    private const val WAW = 0x0648
    private const val ALIF_MAKSURA = 0x0649
    private const val YA = 0x064A
    private const val WASLA = 0x0671

    private const val TANWIN_FATHAH = 0x064B
    private const val TANWIN_DAMMAH = 0x064C
    private const val TANWIN_KASRAH = 0x064D
    private const val FATHAH = 0x064E
    private const val DAMMAH = 0x064F
    private const val KASRAH = 0x0650
    private const val SHADDAH = 0x0651
    private const val SUKUN = 0x0652
    private const val MADDAH = 0x0653
    private const val DAGGER_ALIF = 0x0670
    private const val SMALL_MEEM_HIGH = 0x06E2
    private const val SMALL_MEEM_LOW = 0x06ED
    private const val SMALL_WAW = 0x06E5
    private const val SMALL_YA = 0x06E6
    private const val ROUNDED_ZERO = 0x06DF
    private const val UPRIGHT_ZERO = 0x06E0

    private val IZHAR_LETTERS = setOf(
        HAMZAH, ALIF_MADDAH, ALIF_HAMZAH_ABOVE, WAW_HAMZAH,
        ALIF_HAMZAH_BELOW, YA_HAMZAH, HA2, AIN, HA, GHAIN, KHA
    )
    private val IDGHAM_GHUNNAH = setOf(YA, NUN, MIM, WAW)
    private val IDGHAM_NO_GHUNNAH = setOf(LAM, RA)
    private val IKHFA_LETTERS = setOf(
        TA, TSA, JIM, DAL, DZAL, ZAI, SIN, SYIN, SHAD, DHAD,
        THA, ZHA, FA, QAF, KAF
    )
    private val QALQALAH_LETTERS = setOf(QAF, THA, BA, JIM, DAL)
    private val ISTILA_LETTERS = setOf(KHA, SHAD, DHAD, GHAIN, THA, QAF, ZHA)

    /** Gugus satu huruf dasar beserta tanda bacanya. */
    private class Cluster(
        val start: Int,
        val end: Int,
        val letter: Int,
        val marks: Set<Int>,
        val word: Int,
        val waqafMark: Boolean = false
    ) {
        fun has(mark: Int): Boolean = mark in marks
        val tanwin: Boolean
            get() = TANWIN_FATHAH in marks || TANWIN_DAMMAH in marks ||
                TANWIN_KASRAH in marks
        /** Tanpa harakat vokal dan tanpa syaddah: huruf mati. */
        val sakinah: Boolean
            get() = FATHAH !in marks && DAMMAH !in marks &&
                KASRAH !in marks && SHADDAH !in marks && !tanwin
    }

    private fun isMark(code: Int): Boolean =
        code in 0x064B..0x065F || code == DAGGER_ALIF ||
            code in 0x06D6..0x06ED || code == 0x0640

    private fun isWaqafMark(code: Int): Boolean = code in 0x06D6..0x06DC

    private fun isBaseLetter(code: Int): Boolean =
        code in 0x0621..0x064A && code != 0x0640 || code == WASLA

    private fun clustersOf(text: String): List<Cluster> {
        val clusters = mutableListOf<Cluster>()
        var word = 0
        var i = 0
        while (i < text.length) {
            val code = text[i].code
            when {
                code == 0x20 -> {
                    word++
                    i++
                }
                isWaqafMark(code) -> {
                    clusters += Cluster(
                        i, i + 1, code, emptySet(), word,
                        waqafMark = true
                    )
                    i++
                }
                isBaseLetter(code) -> {
                    var j = i + 1
                    val marks = mutableSetOf<Int>()
                    while (j < text.length && isMark(text[j].code) &&
                        !isWaqafMark(text[j].code)
                    ) {
                        marks += text[j].code
                        j++
                    }
                    clusters += Cluster(i, j, code, marks, word)
                    i = j
                }
                else -> i++
            }
        }
        return clusters
    }

    /**
     * Huruf berikutnya yang benar-benar dibaca: lewati tanda
     * waqaf, hamzah washal, lam syamsiyah bersyaddah sesudah
     * washal, dan alif bertanda nol kecil (tidak dibaca).
     */
    private fun nextPronounced(
        clusters: List<Cluster>, from: Int
    ): Cluster? {
        var idx = from + 1
        var skippedWasla = false
        while (idx < clusters.size) {
            val c = clusters[idx]
            when {
                c.waqafMark -> idx++
                c.letter == WASLA -> {
                    skippedWasla = true
                    idx++
                }
                skippedWasla && c.letter == LAM && c.has(SHADDAH) ->
                    idx++
                c.letter == ALIF &&
                    (c.has(ROUNDED_ZERO) || c.has(UPRIGHT_ZERO)) -> idx++
                // Alif/alif maksura sesudah tanwin fathah adalah
                // penopang tanwin (mad 'iwadh saat berhenti),
                // bukan huruf berikutnya saat disambung.
                (c.letter == ALIF || c.letter == ALIF_MAKSURA) &&
                    prevLetter(clusters, idx)?.tanwin == true &&
                    prevLetter(clusters, idx)?.word == c.word -> idx++
                else -> return c
            }
            if (!c.waqafMark && c.letter != WASLA &&
                !(skippedWasla && c.letter == LAM && c.has(SHADDAH))
            ) {
                skippedWasla = false
            }
        }
        return null
    }

    private fun prevLetter(
        clusters: List<Cluster>, from: Int
    ): Cluster? {
        var idx = from - 1
        while (idx >= 0) {
            val c = clusters[idx]
            if (!c.waqafMark) return c
            idx--
        }
        return null
    }

    private fun nunRule(next: Cluster?, smallMeem: Boolean): String =
        when {
            next == null -> "Nun sakinah (berhenti)"
            smallMeem || next.letter == BA -> "Iqlab"
            next.letter in IZHAR_LETTERS -> "Izhar"
            next.letter in IDGHAM_GHUNNAH -> "Idgham bigunnah"
            next.letter in IDGHAM_NO_GHUNNAH -> "Idgham bilaghunnah"
            next.letter in IKHFA_LETTERS -> "Ikhfa"
            else -> "Nun sakinah"
        }

    /**
     * Hitung rentang warna untuk satu teks ayat. Teks tidak
     * diubah; rentang selalu di dalam batas teks dan tidak
     * tumpang tindih. Urutan prioritas bila satu huruf memenuhi
     * dua hukum: waqaf, nun/tanwin, mim, qalqalah, mad, tafkhim
     * (mis. tha bersukun diwarnai qalqalah, bukan tafkhim).
     */
    fun analyze(text: String): List<Span> {
        if (text.isBlank()) return emptyList()
        val clusters = clustersOf(text)
        val lastLetter = clusters.lastOrNull { !it.waqafMark }
        // Kandidat per gugus: prioritas lebih kecil menang.
        val chosen = mutableMapOf<Int, Pair<Int, Span>>()
        fun offer(index: Int, priority: Int, span: Span) {
            val old = chosen[index]
            if (old == null || priority < old.first) {
                chosen[index] = priority to span
            }
        }

        for ((index, c) in clusters.withIndex()) {
            if (c.waqafMark) {
                offer(
                    index, 0,
                    Span(c.start, c.end, Group.WAQAF, "Tanda waqaf")
                )
                continue
            }
            val next = nextPronounced(clusters, index)
            val prev = prevLetter(clusters, index)
            val prevSameWord = prev?.takeIf { it.word == c.word }

            // Nun sakinah dan tanwin.
            val smallMeem = c.has(SMALL_MEEM_HIGH) ||
                c.has(SMALL_MEEM_LOW)
            if (c.letter == NUN && c.sakinah) {
                offer(
                    index, 1,
                    Span(
                        c.start, c.end, Group.NUN,
                        nunRule(next, smallMeem)
                    )
                )
            } else if (c.tanwin && next != null) {
                offer(
                    index, 1,
                    Span(
                        c.start, c.end, Group.NUN,
                        nunRule(next, smallMeem)
                    )
                )
            }

            // Mim sakinah.
            if (c.letter == MIM && c.sakinah) {
                val rule = when {
                    next == null -> "Izhar syafawi (berhenti)"
                    next.letter == BA -> "Ikhfa syafawi"
                    next.letter == MIM -> "Idgham mitslain"
                    else -> "Izhar syafawi"
                }
                offer(index, 2, Span(c.start, c.end, Group.MIM, rule))
            }

            // Qalqalah: bersukun, atau huruf akhir ayat (berhenti).
            if (c.letter in QALQALAH_LETTERS &&
                (c.has(SUKUN) || c === lastLetter)
            ) {
                offer(
                    index, 3,
                    Span(
                        c.start, c.end, Group.QALQALAH,
                        if (c.has(SUKUN)) "Qalqalah"
                        else "Qalqalah (bila berhenti)"
                    )
                )
            }

            // Mad.
            val madRule: String? = when {
                c.has(MADDAH) -> "Mad panjang (tanda maddah)"
                c.has(DAGGER_ALIF) -> "Mad (alif kecil)"
                c.has(SMALL_WAW) || c.has(SMALL_YA) ->
                    "Mad shilah (waw/ya kecil)"
                c.letter == ALIF_MADDAH -> "Mad badal"
                c.letter == ALIF && prevSameWord != null &&
                    !c.has(ROUNDED_ZERO) && !c.has(UPRIGHT_ZERO) &&
                    !prevSameWord.tanwin &&
                    prevSameWord.has(FATHAH) -> "Mad thabi'i"
                c.letter == ALIF_MAKSURA && prevSameWord != null &&
                    !prevSameWord.tanwin &&
                    prevSameWord.has(FATHAH) -> "Mad thabi'i"
                c.letter == WAW && c.sakinah &&
                    prevSameWord?.has(DAMMAH) == true -> "Mad thabi'i"
                c.letter == YA && c.sakinah &&
                    prevSameWord?.has(KASRAH) == true -> "Mad thabi'i"
                else -> null
            }
            if (madRule != null) {
                offer(index, 4, Span(c.start, c.end, Group.MAD, madRule))
            }

            // Tafkhim.
            val tafkhimRule: String? = when {
                c.letter in ISTILA_LETTERS -> "Tafkhim (huruf tebal)"
                c.letter == RA && (c.has(FATHAH) || c.has(DAMMAH) ||
                    c.has(TANWIN_FATHAH) || c.has(TANWIN_DAMMAH)) ->
                    "Ra tafkhim"
                c.letter == RA && c.sakinah && prev != null &&
                    (prev.has(FATHAH) || prev.has(DAMMAH)) ->
                    "Ra tafkhim"
                c.letter == LAM && c.has(SHADDAH) &&
                    prevSameWord?.letter == LAM &&
                    next?.letter == HA2 && next.word == c.word &&
                    lamJalalahTafkhim(clusters, index) ->
                    "Lam jalalah tafkhim"
                else -> null
            }
            if (tafkhimRule != null) {
                offer(
                    index, 5,
                    Span(c.start, c.end, Group.TAFKHIM, tafkhimRule)
                )
            }
        }
        return chosen.values.map { it.second }.sortedBy { it.start }
    }

    /**
     * Lam pada lafaz Allah dibaca tebal bila huruf sebelum kata
     * itu berfathah/dammah atau bacaan dimulai dari kata itu;
     * setelah kasrah dibaca tipis sehingga tidak diwarnai.
     */
    private fun lamJalalahTafkhim(
        clusters: List<Cluster>, lamIndex: Int
    ): Boolean {
        val word = clusters[lamIndex].word
        var idx = lamIndex - 1
        while (idx >= 0 && clusters[idx].word == word) idx--
        if (idx < 0) return true
        val before = clusters[idx]
        if (before.waqafMark) return true
        return !before.has(KASRAH) && !before.has(TANWIN_KASRAH)
    }

    /** Kelompok yang benar-benar muncul pada teks, urut legenda. */
    fun groupsIn(text: String): List<Group> {
        val found = analyze(text).map { it.group }.toSet()
        return Group.entries.filter { it in found }
    }

    /**
     * Rentang tampilan satu kata utuh (v2.1.1, aturan pemilik):
     * kalimat ayat harus tetap utuh menyambung, highlight hanya
     * membantu, bukan memecah huruf demi huruf. Karena itu warna
     * diterapkan pada kata utuh yang memuat hukumnya, bukan pada
     * gugus huruf di tengah kata: batas warna selalu di spasi
     * (tempat huruf memang tidak menyambung), bentuk huruf Arab
     * tidak terpisah, dan tidak ada kotak per huruf/kata.
     */
    data class WordSpan(
        val start: Int,
        val end: Int,
        /** Kelompok warna kata ini (hukum terpenting di kata itu). */
        val group: Group,
        /** Semua hukum yang ditemukan di kata ini, untuk penjelasan. */
        val rules: List<String>
    )

    /** Perluas rentang ke batas kata utuh terdekat (spasi). */
    fun expandToWord(text: String, start: Int, end: Int): IntRange {
        if (text.isEmpty()) return 0..0
        var s = start.coerceIn(0, text.length)
        var e = end.coerceIn(s, text.length)
        while (s > 0 && text[s - 1] != ' ') s--
        while (e < text.length && text[e] != ' ') e++
        return s until e
    }

    /**
     * Warna tampilan per kata utuh: hasil [analyze] yang diperluas
     * ke kata utuhnya lalu digabung per kata. Satu kata satu warna
     * (prioritas nun/tanwin, mim, qalqalah, mad, tafkhim, waqaf),
     * semua hukumnya tetap tercatat untuk penjelasan ketuk kata.
     * Rentang tidak tumpang tindih dan selalu berbatas spasi/tepi
     * teks, sehingga kalimat ayat tampil utuh menyambung.
     */
    fun wordSpans(text: String): List<WordSpan> {
        if (text.isBlank()) return emptyList()
        val priority = listOf(
            Group.NUN, Group.MIM, Group.QALQALAH,
            Group.MAD, Group.TAFKHIM, Group.WAQAF
        )
        val byWord = linkedMapOf<IntRange, MutableList<Span>>()
        for (span in analyze(text)) {
            val word = expandToWord(text, span.start, span.end)
            if (word.isEmpty()) continue
            byWord.getOrPut(word) { mutableListOf() } += span
        }
        return byWord.entries.map { (word, spans) ->
            val main = spans.minByOrNull {
                priority.indexOf(it.group)
            } ?: spans.first()
            WordSpan(
                start = word.first,
                end = word.last + 1,
                group = main.group,
                rules = spans.map { it.rule }.distinct()
            )
        }.sortedBy { it.start }
    }

    /**
     * Potongan ayat untuk alert informasi tajwid (v2.1.2):
     * kata yang ditekan selalu tampil di dalam kalimatnya,
     * utuh menyambung dari kanan, tidak berdiri sendiri dan
     * tidak terpotong di tengah kata. Ayat pendek tampil
     * seluruhnya; ayat panjang dipotong per kata utuh di
     * sekitar kata yang ditekan.
     */
    data class Excerpt(
        val text: String,
        /** Rentang kata hukum di dalam [text]. */
        val highlightStart: Int,
        val highlightEnd: Int,
        /** True bila potongan ini seluruh ayat. */
        val wholeAyah: Boolean
    )

    fun excerptAround(
        text: String, start: Int, end: Int, maxWords: Int = 11
    ): Excerpt {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Excerpt("", 0, 0, true)
        // Kata-kata beserta posisi awalnya di teks asli.
        val words = mutableListOf<IntRange>()
        var i = 0
        while (i < text.length) {
            if (text[i] == ' ') {
                i++
                continue
            }
            var j = i
            while (j < text.length && text[j] != ' ') j++
            words += i until j
            i = j
        }
        if (words.isEmpty()) return Excerpt(trimmed, 0, 0, true)
        val word = expandToWord(text, start, end)
        val target = words.indexOfFirst {
            it.first <= word.first && word.last <= it.last
        }.coerceAtLeast(0)
        if (words.size <= maxWords) {
            val offset = text.indexOf(trimmed)
            return Excerpt(
                trimmed,
                (word.first - offset).coerceAtLeast(0),
                (word.last + 1 - offset).coerceAtMost(trimmed.length),
                wholeAyah = true
            )
        }
        var from = (target - maxWords / 2).coerceAtLeast(0)
        var to = (from + maxWords).coerceAtMost(words.size)
        from = (to - maxWords).coerceAtLeast(0)
        val cutStart = words[from].first
        val cutEnd = words[to - 1].last + 1
        return Excerpt(
            text.substring(cutStart, cutEnd),
            word.first - cutStart,
            word.last + 1 - cutStart,
            wholeAyah = false
        )
    }

    /**
     * Cara membaca satu hukum, bahasa awam langkah demi
     * langkah, untuk alert informasi tajwid. Nama hukum
     * spesifik didahulukan; kelompoknya jadi cadangan.
     */
    fun howToRead(group: Group, rule: String): List<String> {
        val r = rule.lowercase()
        return when {
            "ikhfa" in r -> listOf(
                "Nun mati atau tanwin dibaca samar, lidah tidak " +
                    "menempel penuh.",
                "Sertai dengung ringan dari hidung, kira-kira " +
                    "dua ketukan.",
                "Lalu masuk ke huruf berikutnya dengan lembut."
            )
            "iqlab" in r -> listOf(
                "Nun mati atau tanwin berubah bunyi menjadi mim.",
                "Bibir menutup ringan dengan dengung dari hidung.",
                "Lalu lanjut ke huruf ba berikutnya."
            )
            "idgham" in r && "bigunnah" in r -> listOf(
                "Nun mati atau tanwin melebur ke huruf berikutnya.",
                "Bunyinya masuk sambil berdengung dari hidung, " +
                    "kira-kira dua ketukan.",
                "Huruf nunnya tidak dibaca terpisah."
            )
            "idgham" in r -> listOf(
                "Huruf pertama melebur penuh ke huruf berikutnya.",
                "Baca huruf berikutnya dengan tekanan, tanpa " +
                    "dengung tambahan.",
                "Huruf yang melebur tidak dibaca terpisah."
            )
            "izhar" in r -> listOf(
                "Nun mati atau tanwin dibaca jelas apa adanya.",
                "Tanpa dengung yang dipanjangkan.",
                "Lalu lanjut ke huruf berikutnya dengan terang."
            )
            group == Group.NUN -> listOf(
                "Perhatikan nun mati atau tanwin pada kata ini.",
                "Bunyinya mengikuti huruf sesudahnya: jelas, " +
                    "melebur, berubah, atau samar.",
                "Dengarkan contohnya, lalu tirukan pelan-pelan."
            )
            group == Group.MIM -> listOf(
                "Perhatikan mim mati pada kata ini.",
                "Bila bertemu ba, bibir samar dengan dengung; " +
                    "bertemu mim, melebur; selain itu dibaca jelas.",
                "Dengarkan contohnya, lalu tirukan pelan-pelan."
            )
            group == Group.MAD -> listOf(
                "Bunyi vokal pada kata ini dipanjangkan.",
                "Umumnya dua ketukan; tanda maddah berarti " +
                    "lebih panjang.",
                "Jaga panjangnya rata, jangan dipotong pendek."
            )
            group == Group.QALQALAH -> listOf(
                "Huruf mati ini dipantulkan ringan.",
                "Pantulan kecil saja, jangan ditambah vokal " +
                    "baru seperti a, i, atau u.",
                "Contohnya bunyi qaf, tha, ba, jim, dal yang mati."
            )
            group == Group.TAFKHIM -> listOf(
                "Huruf ini dibaca tebal dengan mulut penuh.",
                "Pangkal lidah terangkat, bunyinya berat.",
                "Bandingkan dengan huruf tipis di sekitarnya."
            )
            else -> listOf(
                "Tanda kecil ini memandu tempat berhenti.",
                "Berhenti di situ diperbolehkan atau dianjurkan " +
                    "sesuai tandanya.",
                "Bila lanjut, sambung bacaan dengan tenang."
            )
        }
    }
}

/** Tema warna layar baca (Al-Qur'an, do'a, contoh tajwid). */
data class ReadingTheme(
    val id: String,
    val name: String,
    val desc: String,
    /** Null berarti mengikuti tema aplikasi (bawaan). */
    val bgHex: String?,
    val cardHex: String?,
    val inkHex: String?,
    val mutedHex: String?,
    val accentHex: String?,
    /** Latar gelap: warna highlight memakai varian terang. */
    val dark: Boolean = false
)

object ReadingThemes {
    val ALL: List<ReadingTheme> = listOf(
        ReadingTheme(
            "bawaan", "Bawaan aplikasi",
            "Mengikuti tema terang/gelap aplikasi",
            null, null, null, null, null
        ),
        ReadingTheme(
            "kertas", "Kertas krem",
            "Seperti halaman mushaf kertas, hangat di mata",
            "#FBF3E2", "#FFFDF6", "#2E2A23", "#665A46", "#0B6B74"
        ),
        ReadingTheme(
            "hijau", "Hijau lembut",
            "Segar dan tenang untuk baca lama",
            "#E7F3EA", "#FFFFFF", "#173B2A", "#4E6B5A", "#1F7A44"
        ),
        ReadingTheme(
            "malam", "Biru malam",
            "Gelap lembut untuk baca malam hari",
            "#0E1B2E", "#16283F", "#EAF2FF", "#A9BCD6", "#7FB3E8",
            dark = true
        ),
        ReadingTheme(
            "kontras", "Kontras tinggi",
            "Hitam di atas putih, paling jelas terbaca",
            "#FFFFFF", "#FFFFFF", "#000000", "#333333", "#000000"
        ),
        ReadingTheme(
            "anak", "Anak ceria",
            "Warna cerah lembut, ramah untuk anak",
            "#FFF3E0", "#FFFFFF", "#33302A", "#7A6A55", "#C94F30"
        )
    )

    fun byId(id: String?): ReadingTheme =
        ALL.firstOrNull { it.id == id } ?: ALL.first()

    /** Pilihan ukuran huruf latin (terjemahan) dalam sp. */
    val LATIN_SIZES: List<Float> = listOf(13f, 14.5f, 16f, 18f)

    /**
     * Pilihan jarak baris teks Arab (revisi v2.1.2: jarak
     * 1,9 terasa terlalu tinggi menurut pemilik). Font Amiri
     * Quran sendiri sudah punya tinggi baris besar, jadi
     * pengali 1,45 sudah nyaman dan harakat serta tanda
     * waqaf tetap utuh dengan bantalan font; yang ingin
     * lebih lega bisa memilih 1,65 atau 1,85.
     */
    val LINE_SPACINGS: List<Float> = listOf(1.45f, 1.65f, 1.85f)

    /** Jarak baris bawaan untuk pengguna baru. */
    const val DEFAULT_LINE_SPACING: Float = 1.45f

    /**
     * Nilai jarak baris tersimpan dari versi lama dipetakan
     * ke pilihan baru yang setara tingkat kelegaannya:
     * 1,9 menjadi 1,45, 2,2 menjadi 1,65, 2,5 menjadi 1,85.
     * Nilai baru diteruskan apa adanya.
     */
    fun migrateLineSpacing(stored: Float?): Float {
        if (stored == null) return DEFAULT_LINE_SPACING
        val pairs = listOf(
            1.45f to 1.45f, 1.65f to 1.65f, 1.85f to 1.85f,
            1.6f to 1.45f, 1.9f to 1.45f,
            2.2f to 1.65f, 2.5f to 1.85f
        )
        return pairs.minByOrNull {
            kotlin.math.abs(it.first - stored)
        }?.second ?: DEFAULT_LINE_SPACING
    }

    fun latinSizeLabel(size: Float): String = when (size) {
        13f -> "Kecil"
        16f -> "Besar"
        18f -> "Terbesar"
        else -> "Sedang"
    }

    fun lineSpacingLabel(spacing: Float): String = when (spacing) {
        1.65f -> "Nyaman"
        1.85f -> "Lega"
        else -> "Rapat"
    }
}

/** Mode tampilan Belajar: biasa, pemula, atau anak. */
enum class LearnMode(val id: String, val label: String) {
    BIASA("biasa", "Biasa"),
    PEMULA("pemula", "Pemula"),
    ANAK("anak", "Anak");

    companion object {
        fun parse(id: String?): LearnMode =
            entries.firstOrNull { it.id == id } ?: BIASA
    }
}

/** Materi mode Pemula dan Anak (langkah kecil, bahasa menyemangati). */
object KidsLearning {

    /** Surah pendek pilihan, urut dari yang paling ringan. */
    val SHORT_SURAHS: List<Int> =
        listOf(112, 113, 114, 108, 103, 110, 105, 106, 107, 109, 111, 1)

    /** Langkah baca hari ini untuk pemula. */
    val BEGINNER_STEPS: List<Pair<String, String>> = listOf(
        "baca" to "Baca 5 ayat pelan-pelan",
        "dengar" to "Dengar murottal 1 surah pendek",
        "tajwid" to "Selesaikan 1 pelajaran tajwid",
        "arti" to "Baca arti 1 ayat yang disukai"
    )

    /** Langkah baca hari ini untuk anak, target lebih ringan. */
    val KIDS_STEPS: List<Pair<String, String>> = listOf(
        "baca" to "Baca 3 ayat bersama orang tua",
        "dengar" to "Dengar 1 surah pendek",
        "huruf" to "Kenali 4 huruf hijaiyah",
        "ulang" to "Ulangi ayat favoritmu"
    )

    /**
     * Pengenalan huruf dan harakat bertahap untuk pemula:
     * judul, contoh Arab, penjelasan awam, pelajaran tajwid terkait.
     */
    data class HarakatStep(
        val title: String,
        val arabic: String,
        val desc: String,
        val lessonId: String
    )

    val HARAKAT_STEPS: List<HarakatStep> = listOf(
        HarakatStep(
            "Fathah, kasrah, dammah", "بَ بِ بُ",
            "Tiga harakat dasar: ba, bi, bu. Mulai dari sini.",
            "pengantar"
        ),
        HarakatStep(
            "Sukun (mati)", "بْ",
            "Tanda mati di atas huruf, dibaca tanpa vokal.",
            "pengantar"
        ),
        HarakatStep(
            "Tanwin", "بًا بٍ بٌ",
            "Harakat ganda di akhir kata: ban, bin, bun.",
            "nun-sakinah"
        ),
        HarakatStep(
            "Syaddah (dobel)", "بَّ",
            "Huruf dibaca dobel dan ditekan sebentar.",
            "pengantar"
        ),
        HarakatStep(
            "Mad (panjang)", "بَا بِي بُو",
            "Bunyi dipanjangkan dua ketukan: baa, bii, buu.",
            "mad"
        ),
        HarakatStep(
            "Tanda berhenti", "ۖ ۗ ۚ",
            "Tanda kecil yang memandu tempat berhenti.",
            "waqaf"
        )
    )

    /** Huruf hijaiyah berkelompok kecil untuk anak. */
    val HIJAIYAH_GROUPS: List<List<String>> = listOf(
        listOf("ا", "ب", "ت", "ث"),
        listOf("ج", "ح", "خ", "د"),
        listOf("ذ", "ر", "ز", "س"),
        listOf("ش", "ص", "ض", "ط"),
        listOf("ظ", "ع", "غ", "ف"),
        listOf("ق", "ك", "ل", "م"),
        listOf("ن", "و", "ه", "ي")
    )

    val HIJAIYAH_NAMES: Map<String, String> = mapOf(
        "ا" to "Alif", "ب" to "Ba", "ت" to "Ta", "ث" to "Tsa",
        "ج" to "Jim", "ح" to "Ha", "خ" to "Kha", "د" to "Dal",
        "ذ" to "Dzal", "ر" to "Ra", "ز" to "Zai", "س" to "Sin",
        "ش" to "Syin", "ص" to "Shad", "ض" to "Dhad", "ط" to "Tha",
        "ظ" to "Zha", "ع" to "Ain", "غ" to "Ghain", "ف" to "Fa",
        "ق" to "Qaf", "ك" to "Kaf", "ل" to "Lam", "م" to "Mim",
        "ن" to "Nun", "و" to "Waw", "ه" to "Ha", "ي" to "Ya"
    )

    /**
     * Bintang capaian: satu bintang per langkah harian selesai
     * dan per pelajaran tajwid selesai. Sederhana dan jujur,
     * tersimpan lokal, tanpa peringkat atau perbandingan.
     */
    fun starsEarned(dailyStepsDone: Int, tajwidLessonsDone: Int): Int =
        dailyStepsDone.coerceAtLeast(0) + tajwidLessonsDone.coerceAtLeast(0)

    /** Bintang terisi pada baris 5 bintang (berputar tiap 5). */
    fun filledStars(totalStars: Int): Int = when {
        totalStars <= 0 -> 0
        totalStars % 5 == 0 -> 5
        else -> totalStars % 5
    }

    fun encouragement(totalStars: Int): String = when {
        totalStars <= 0 -> "Mulai langkah pertamamu hari ini, pelan saja."
        totalStars < 5 -> "Bagus, teruskan sedikit demi sedikit."
        totalStars < 15 -> "Hebat, bacaanmu makin rajin."
        totalStars < 30 -> "Luar biasa, jaga kebiasaan baik ini."
        else -> "Masya Allah, istiqamah sekali. Teruskan."
    }
}

/**
 * Logika tampilan v2.2: layar baca tidak menumpuk kartu di atas
 * ayat. Pengaturan baca satu lembar bawah, murottal bilah ringkas
 * di bawah dan rincian halaman sendiri, widget berilustrasi
 * masjid besar per ukuran agar tidak terlihat kosong.
 */
object ReadingLayoutLogic {

    /** Label keadaan bilah murottal ringkas, bahasa awam. */
    fun miniBarStateLabel(
        isThisSurah: Boolean, playing: Boolean,
        loading: Boolean, paused: Boolean
    ): String = when {
        isThisSurah && loading -> "Menyiapkan audio..."
        isThisSurah && playing -> "Sedang dibaca"
        isThisSurah && paused -> "Dijeda"
        else -> "Ketuk putar untuk mendengar"
    }

    /** Ayat yang ditampilkan bilah: ayat diputar atau terakhir dibaca. */
    fun miniBarAyah(
        isThisSurah: Boolean, playingAyah: Int, readingAyah: Int
    ): Int = if (isThisSurah && playingAyah >= 1) {
        playingAyah
    } else {
        readingAyah.coerceAtLeast(1)
    }

    /**
     * Varian ilustrasi widget: kecil persegi masjid besar, lebar
     * untuk widget jadwal. Malam Ramadhan ilustrasi khusus.
     */
    fun widgetArtVariant(
        period: String, ramadanActive: Boolean, small: Boolean
    ): String {
        val key = if (ramadanActive && period == "malam") {
            "ramadan"
        } else {
            V03Logic.widgetArtKey(period)
        }
        return key + if (small) "_kecil" else "_lebar"
    }
}

/**
 * Kartu Al-Qur'an di Beranda (v2.3.1): satu kartu ringkas sesudah
 * kartu jadwal, tidak menumpuk. Logika murni agar teruji JVM.
 */
object HomeQuran {

    /** Surah pilihan cepat di kartu Beranda. */
    val quickSurahs: List<Int> = listOf(1, 18, 36, 67)

    /**
     * Tujuan tombol Baca/Lanjutkan: ayat terakhir dibaca bila ada
     * dan sah, selain itu awal Al-Fatihah. Nilai rusak dari
     * penyimpanan tidak boleh membuat Beranda gagal dibuka.
     */
    fun continueTarget(lastRead: Pair<Int, Int>?): Pair<Int, Int> {
        if (lastRead == null || lastRead.first !in 1..114) return 1 to 1
        val ayah = lastRead.second.coerceIn(
            1, QuranData.surah(lastRead.first).ayahCount
        )
        return lastRead.first to ayah
    }

    /** Ada bacaan terakhir yang bisa dilanjutkan. */
    fun hasLastRead(lastRead: Pair<Int, Int>?): Boolean =
        lastRead != null && lastRead.first in 1..114 && lastRead.second >= 1
}
