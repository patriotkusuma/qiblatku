package id.qiblatku.app

import android.content.Context

/** Catatan sederhana adzan untuk layar Bantuan, bahasa awam. */
object AdhanLog {
    private fun prefs(context: Context) =
        context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    fun scheduled(context: Context, prayerName: String, at: Long, exact: Boolean) {
        prefs(context).edit()
            .putString("adhan_log_next_name", prayerName)
            .putLong("adhan_log_next_at", at)
            .putBoolean("adhan_log_next_exact", exact)
            .putLong("adhan_log_scheduled_at", System.currentTimeMillis())
            .apply()
    }

    fun fired(context: Context, prayerName: String) {
        prefs(context).edit()
            .putString("adhan_log_fired_name", prayerName)
            .putLong("adhan_log_fired_at", System.currentTimeMillis())
            .apply()
    }

    fun played(context: Context, prayerName: String) {
        prefs(context).edit()
            .putString("adhan_log_played_name", prayerName)
            .putLong("adhan_log_played_at", System.currentTimeMillis())
            .apply()
    }

    fun failed(context: Context, prayerName: String) {
        prefs(context).edit()
            .putString("adhan_log_failed_name", prayerName)
            .putLong("adhan_log_failed_at", System.currentTimeMillis())
            .apply()
    }

    fun nextName(context: Context): String =
        prefs(context).getString("adhan_log_next_name", "") ?: ""
    fun nextAt(context: Context): Long = prefs(context).getLong("adhan_log_next_at", 0L)
    fun nextExact(context: Context): Boolean =
        prefs(context).getBoolean("adhan_log_next_exact", false)
    fun firedName(context: Context): String =
        prefs(context).getString("adhan_log_fired_name", "") ?: ""
    fun firedAt(context: Context): Long = prefs(context).getLong("adhan_log_fired_at", 0L)
    fun playedAt(context: Context): Long = prefs(context).getLong("adhan_log_played_at", 0L)
    fun failedAt(context: Context): Long = prefs(context).getLong("adhan_log_failed_at", 0L)
}
