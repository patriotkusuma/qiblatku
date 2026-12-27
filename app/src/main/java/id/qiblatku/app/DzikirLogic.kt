package id.qiblatku.app

/**
 * Logika murni dzikir/tasbih digital (v0.3), tanpa dependensi Android
 * agar bisa diuji unit test JVM. Teks Arab adalah bacaan dzikir klasik
 * yang masyhur; arti Bahasa Indonesia ditulis sendiri untuk proyek ini
 * (lihat CREDITS.md).
 */
data class DzikirPreset(
    val id: String,
    val title: String,
    val arabic: String,
    val meaning: String,
    val defaultTarget: Int,
    val source: String
)

object DzikirLogic {

    val PRESETS: List<DzikirPreset> = listOf(
        DzikirPreset(
            "subhanallah", "Subhanallah", "سُبْحَانَ اللَّهِ",
            "Mahasuci Allah.", 33, "HR. Muslim no. 595"
        ),
        DzikirPreset(
            "alhamdulillah", "Alhamdulillah", "الْحَمْدُ لِلَّهِ",
            "Segala puji bagi Allah.", 33, "HR. Muslim no. 595"
        ),
        DzikirPreset(
            "allahu-akbar", "Allahu Akbar", "اللَّهُ أَكْبَرُ",
            "Allah Mahabesar.", 33, "HR. Muslim no. 595"
        ),
        DzikirPreset(
            "astaghfirullah", "Istighfar", "أَسْتَغْفِرُ اللَّهَ",
            "Aku memohon ampun kepada Allah.", 100, "HR. Muslim no. 2702"
        ),
        DzikirPreset(
            "shalawat", "Shalawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ",
            "Ya Allah, limpahkanlah shalawat kepada Muhammad dan keluarga Muhammad.",
            100, "QS. Al-Ahzab: 56; HR. Bukhari no. 3370"
        ),
        DzikirPreset(
            "la-ilaha-illallah", "Tahlil",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "Tidak ada tuhan selain Allah semata, tidak ada sekutu bagi-Nya. Milik-Nya kerajaan dan pujian, dan Dia Mahakuasa atas segala sesuatu.",
            100, "HR. Bukhari no. 3293; Muslim no. 595"
        ),
        DzikirPreset(
            "subhanallahi-wa-bihamdih", "Subhanallahi wa Bihamdih",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            "Mahasuci Allah dan dengan memuji-Nya.", 100, "HR. Bukhari no. 6405; Muslim no. 2692"
        ),
        DzikirPreset(
            "la-haula", "Hauqalah",
            "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "Tidak ada daya dan kekuatan kecuali dengan pertolongan Allah.",
            100, "HR. Bukhari no. 6384"
        )
    )

    /** Rangkaian dzikir setelah sholat: tasbih, tahmid, takbir, lalu tahlil penutup. */
    val AFTER_PRAYER_SEQUENCE: List<Pair<String, Int>> = listOf(
        "subhanallah" to 33,
        "alhamdulillah" to 33,
        "allahu-akbar" to 33,
        "la-ilaha-illallah" to 1
    )

    val TARGET_CHOICES = listOf(33, 100)

    fun preset(id: String): DzikirPreset =
        PRESETS.firstOrNull { it.id == id } ?: PRESETS.first()

    /** Target kustom dibatasi wajar: 1 sampai 100.000. */
    fun sanitizeTarget(target: Int): Int = target.coerceIn(1, 100_000)

    /** Sesi hitungan satu dzikir. */
    data class Session(
        val presetId: String,
        val target: Int,
        val count: Int = 0,
        val rounds: Int = 0
    ) {
        val isComplete: Boolean get() = count >= target
        val remaining: Int get() = (target - count).coerceAtLeast(0)

        /** Satu ketukan; hitungan tidak melewati target. */
        fun tap(): Session =
            if (isComplete) this else copy(count = count + 1)

        fun decrement(): Session = copy(count = (count - 1).coerceAtLeast(0))

        fun reset(): Session = copy(count = 0)

        /** Mulai putaran berikutnya setelah target tercapai. */
        fun nextRound(): Session =
            if (isComplete) copy(count = 0, rounds = rounds + 1) else this
    }

    /**
     * Keadaan rangkaian dzikir setelah sholat: langkah ke berapa dan
     * hitungan pada langkah itu. [tap] mengembalikan keadaan baru;
     * [justFinishedStep] menandai ketukan yang menyelesaikan satu
     * langkah (untuk getar berbeda), [isDone] rangkaian selesai.
     */
    data class SequenceState(
        val stepIndex: Int = 0,
        val count: Int = 0,
        val isDone: Boolean = false
    ) {
        val current: Pair<String, Int>?
            get() = if (isDone) null else AFTER_PRAYER_SEQUENCE.getOrNull(stepIndex)

        fun tap(): SequenceState {
            val step = current ?: return this
            val nextCount = count + 1
            return if (nextCount >= step.second) {
                val nextStep = stepIndex + 1
                if (nextStep >= AFTER_PRAYER_SEQUENCE.size) {
                    copy(stepIndex = nextStep, count = 0, isDone = true)
                } else {
                    copy(stepIndex = nextStep, count = 0)
                }
            } else {
                copy(count = nextCount)
            }
        }

        fun decrement(): SequenceState = when {
            isDone -> copy(
                stepIndex = AFTER_PRAYER_SEQUENCE.lastIndex,
                count = AFTER_PRAYER_SEQUENCE.last().second - 1,
                isDone = false
            )
            count > 0 -> copy(count = count - 1)
            stepIndex > 0 -> copy(
                stepIndex = stepIndex - 1,
                count = AFTER_PRAYER_SEQUENCE[stepIndex - 1].second - 1
            )
            else -> this
        }
    }
}
