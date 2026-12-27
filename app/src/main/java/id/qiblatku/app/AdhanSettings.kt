package id.qiblatku.app

import android.content.Context

/** Pilihan suara muadzin yang dibundel (lisensi terverifikasi, lihat CREDITS.md). */
data class MuadzinVoice(
    val id: String,
    val displayName: String,
    val detail: String,
    val rawResId: Int,
    val durationLabel: String
)

object MuadzinVoices {
    val ALL = listOf(
        MuadzinVoice(
            "aaqib", "Aaqib Azeez", "Suara adzan yang jernih",
            R.raw.adhan_aaqib, "1:27"
        ),
        MuadzinVoice(
            "beautiful", "Beautiful Adhan", "Suara adzan yang merdu",
            R.raw.adhan_beautiful, "2:34"
        ),
        MuadzinVoice(
            "azan", "Azan (Andrewler)", "Suara adzan klasik",
            R.raw.adhan_azan, "3:03"
        ),
        MuadzinVoice(
            "prophet_mosque", "Masjid Nabawi, Madinah", "Rekaman dari Masjid Nabawi",
            R.raw.adhan_prophet_mosque, "3:07"
        )
    )

    fun byId(id: String?): MuadzinVoice = ALL.firstOrNull { it.id == id } ?: ALL[0]
}

/**
 * Pengaturan adzan otomatis, disimpan di SharedPreferences "qiblatku"
 * (sama dengan penyimpanan lokasi).
 */
class AdhanSettings(context: Context) {
    private val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    /** Saklar utama adzan otomatis. */
    var masterEnabled: Boolean
        get() = prefs.getBoolean(KEY_MASTER, true)
        set(value) = prefs.edit().putBoolean(KEY_MASTER, value).apply()

    /** Adzan per sholat (indeks sesuai array Rust: 0 Subuh, 2 Dzuhur, 3 Ashar, 4 Maghrib, 5 Isya). */
    fun isPrayerEnabled(prayerIndex: Int): Boolean =
        prefs.getBoolean(KEY_PRAYER_PREFIX + prayerIndex, true)

    fun setPrayerEnabled(prayerIndex: Int, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PRAYER_PREFIX + prayerIndex, enabled).apply()
    }

    fun enabledPrayers(): Set<Int> =
        ScheduleLogic.OBLIGATORY.filter { isPrayerEnabled(it) }.toSet()

    // ---- Pengingat sebelum adzan & iqamah (v0.2) ----

    /**
     * Menit pengingat sebelum adzan per sholat (0 = mati).
     * Nilai awal 10 menit agar fitur langsung terasa; dapat dimatikan
     * per sholat di Pengaturan. Terpisah dari saklar adzan: mematikan
     * adzan tidak mematikan pengingat/iqamah, dan sebaliknya.
     */
    fun reminderMinutes(prayerIndex: Int): Int =
        prefs.getInt(KEY_REMINDER_PREFIX + prayerIndex, DEFAULT_REMINDER_MINUTES)

    fun setReminderMinutes(prayerIndex: Int, minutes: Int) {
        prefs.edit().putInt(KEY_REMINDER_PREFIX + prayerIndex, minutes).apply()
    }

    fun reminderMinutesMap(): Map<Int, Int> =
        ScheduleLogic.OBLIGATORY.associateWith { reminderMinutes(it) }

    /** Jeda iqamah per sholat dalam menit setelah adzan (0 = mati). */
    fun iqamahGap(prayerIndex: Int): Int = prefs.getInt(
        KEY_IQAMAH_PREFIX + prayerIndex, ScheduleLogic.defaultIqamahGap(prayerIndex)
    )

    fun setIqamahGap(prayerIndex: Int, minutes: Int) {
        prefs.edit().putInt(KEY_IQAMAH_PREFIX + prayerIndex, minutes).apply()
    }

    fun iqamahGapsMap(): Map<Int, Int> =
        ScheduleLogic.OBLIGATORY.associateWith { iqamahGap(it) }

    /** Getar pada pengingat/iqamah (menghormati mode senyap perangkat). */
    var reminderVibrate: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_VIBRATE, true)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER_VIBRATE, value).apply()

    /** Pengingat lembut malam hari untuk menandai tracker (awal: mati). */
    var trackerReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_TRACKER_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_TRACKER_REMINDER, value).apply()

    /** Jam pengingat menandai tracker, menit dari tengah malam. */
    var trackerReminderMinutes: Int
        get() = prefs.getInt(KEY_TRACKER_REMINDER_MINUTES, 21 * 60)
            .coerceIn(18 * 60, 23 * 60)
        set(value) = prefs.edit()
            .putInt(KEY_TRACKER_REMINDER_MINUTES, value).apply()

    /** Pengingat qadha pekanan Minggu 19.30 (awal: mati). */
    var qadhaReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_QADHA_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_QADHA_REMINDER, value).apply()

    /**
     * Pengingat puasa sunnah (Senin-Kamis, Ayyamul Bidh) pukul 19.30
     * malam sebelumnya (v0.4; awal: mati, diaktifkan dari layar Belajar).
     */
    var fastingReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_FASTING_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_FASTING_REMINDER, value).apply()

    /** ID suara muadzin terpilih, atau "custom" untuk berkas pilihan pengguna. */
    var voiceId: String
        get() = prefs.getString(KEY_VOICE, MuadzinVoices.ALL[0].id) ?: MuadzinVoices.ALL[0].id
        set(value) = prefs.edit().putString(KEY_VOICE, value).apply()

    /** URI berkas audio pilihan pengguna (bonus), bila ada. */
    var customAudioUri: String?
        get() = prefs.getString(KEY_CUSTOM_URI, null)
        set(value) = prefs.edit().putString(KEY_CUSTOM_URI, value).apply()

    var customAudioName: String?
        get() = prefs.getString(KEY_CUSTOM_NAME, null)
        set(value) = prefs.edit().putString(KEY_CUSTOM_NAME, value).apply()

    companion object {
        private const val KEY_MASTER = "adhan_master"
        private const val KEY_PRAYER_PREFIX = "adhan_prayer_"
        private const val KEY_VOICE = "adhan_voice"
        private const val KEY_CUSTOM_URI = "adhan_custom_uri"
        private const val KEY_CUSTOM_NAME = "adhan_custom_name"
        private const val KEY_REMINDER_PREFIX = "reminder_minutes_"
        private const val KEY_IQAMAH_PREFIX = "iqamah_gap_"
        private const val KEY_REMINDER_VIBRATE = "reminder_vibrate"
        private const val KEY_TRACKER_REMINDER = "tracker_reminder"
        private const val KEY_TRACKER_REMINDER_MINUTES = "tracker_reminder_minutes"
        private const val KEY_QADHA_REMINDER = "qadha_reminder"
        private const val KEY_FASTING_REMINDER = "fasting_reminder"
        const val DEFAULT_REMINDER_MINUTES = 10
        const val VOICE_CUSTOM = "custom"
    }
}
