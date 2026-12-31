package id.qiblatku.app

import android.content.Context

/**
 * Bahasa antarmuka v2.0: Bahasa Indonesia (bawaan) dan English.
 *
 * Teks UI ditulis dalam Bahasa Indonesia di kode; [tr] menerjemahkannya
 * saat bahasa Inggris dipilih. Label pendek memakai kamus persis,
 * kalimat memakai penggantian frasa UI yang dikenal. Konten keagamaan
 * (arti do'a, terjemahan ayat, arti Asmaul Husna, judul do'a) tidak
 * diterjemahkan: teks yang sama persis dengan konten dilindungi, dan
 * kalimat tanpa frasa UI yang dikenal dibiarkan apa adanya.
 */
object Lang {
    const val PREF_KEY = "app_language"
    const val ID = "id"
    const val EN = "en"

    @Volatile
    var english: Boolean = false

    fun init(context: Context) {
        english = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .getString(PREF_KEY, ID) == EN
    }

    fun setEnglish(context: Context, value: Boolean) {
        english = value
        context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .edit().putString(PREF_KEY, if (value) EN else ID).apply()
    }

    /** Nama sholat mengikuti bahasa; indeks 0..5 seperti array Rust. */
    fun prayerName(index: Int): String =
        if (english) listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")[index]
        else listOf("Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")[index]

    fun prayerNames(): List<String> = (0..5).map { prayerName(it) }

    fun tr(s: String): String {
        if (!english || s.isBlank()) return s
        exact[s]?.let { return it }
        if (s in protectedContent) return s
        var out = s
        var changed = false
        for ((id, en) in phrases) {
            if (out.contains(id)) {
                out = out.replace(id, en)
                changed = true
            }
        }
        if (!changed) return s
        for ((id, en) in words) {
            out = out.replace(Regex("\\b" + Regex.escape(id) + "\\b"), en)
        }
        return out
    }

    /** Konten keagamaan yang tetap Bahasa Indonesia apa adanya. */
    private val protectedContent: Set<String> by lazy {
        val set = mutableSetOf<String>()
        runCatching {
            for (dua in DuaData.ALL) {
                set += dua.title; set += dua.translation; set += dua.category
            }
            set += DuaData.CATEGORIES
            for (name in BelajarData.ASMAUL_HUSNA) {
                set += name.meaning; set += name.latin
            }
            for (hadith in BelajarData.HADITHS) set += hadith.translation
        }
        set
    }

    private val exact: Map<String, String> = LANG_EXACT

    private val phrases: List<Pair<String, String>> = LANG_PHRASES

    private val words: List<Pair<String, String>> = listOf(
        "Subuh" to "Fajr", "Syuruq" to "Sunrise", "Dzuhur" to "Dhuhr",
        "Ashar" to "Asr", "Isya" to "Isha",
        "Senin" to "Monday", "Selasa" to "Tuesday", "Rabu" to "Wednesday",
        "Kamis" to "Thursday", "Jumat" to "Friday", "Sabtu" to "Saturday",
        "Minggu" to "Sunday",
        "Januari" to "January", "Februari" to "February", "Maret" to "March",
        "April" to "April", "Mei" to "May", "Juni" to "June",
        "Juli" to "July", "Agustus" to "August", "September" to "September",
        "Oktober" to "October", "November" to "November",
        "Desember" to "December",
        "Ramadhan" to "Ramadan", "sholat" to "prayer", "Sholat" to "Prayer",
        "masjid" to "mosque", "Masjid" to "Mosque",
        "musholla" to "prayer room", "Musholla" to "Prayer room",
        "lokasi" to "location", "Lokasi" to "Location",
        "kamu" to "you", "Kamu" to "You", "HP" to "phone"
    )
}
