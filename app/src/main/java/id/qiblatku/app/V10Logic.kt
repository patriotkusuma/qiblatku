package id.qiblatku.app

import android.content.Context
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import kotlin.math.roundToLong

/**
 * Logika murni v1.0 (PRD 5.12-5.13): mode Ramadhan dan kalkulator
 * zakat, plus penyimpanan pengaturannya di SharedPreferences
 * "qiblatku" yang sama dengan pengaturan lain (ikut cadangan JSON).
 */

// =====================================================================
// Mode Ramadhan
// =====================================================================

/** Cara mode Ramadhan ditentukan pengguna. */
enum class RamadanMode(val id: String, val label: String) {
    OTOMATIS("otomatis", "Otomatis"),
    NYALA("nyala", "Selalu nyala"),
    MATI("mati", "Mati");

    companion object {
        fun fromId(id: String?): RamadanMode =
            entries.firstOrNull { it.id == id } ?: OTOMATIS
    }
}

object RamadanLogic {

    /** Status puasa satu hari pada tracker Ramadhan. */
    const val FAST_KOSONG = 0
    const val FAST_PUASA = 1
    const val FAST_TIDAK = 2
    const val FAST_QADHA = 3

    /** Status tarawih satu malam. */
    const val TARAWIH_BELUM = 0
    const val TARAWIH_SUDAH = 1
    const val TARAWIH_TIDAK = 2

    /** Pilihan menit pengingat sahur sebelum imsak; 0 = mati. */
    val SAHUR_CHOICES = listOf(0, 15, 30, 45, 60)

    /** Batas wajar jeda imsak dari Subuh (menit). */
    const val MIN_IMSAK_OFFSET = 0
    const val MAX_IMSAK_OFFSET = 20

    /**
     * Apakah mode Ramadhan aktif pada [date]: otomatis mengikuti bulan
     * Hijriah perangkat (Ramadhan = bulan 9), nyala/mati manual untuk
     * uji dan perbedaan penetapan resmi (dapat berbeda 1 hari).
     */
    fun isActive(date: LocalDate, mode: RamadanMode): Boolean = when (mode) {
        RamadanMode.NYALA -> true
        RamadanMode.MATI -> false
        RamadanMode.OTOMATIS -> BelajarLogic.hijriOf(date).month == 9
    }

    /**
     * Mode Ramadhan otomatis mengikuti acuan kalender pilihan
     * pengguna (v2.4.0): bila paket data penetapan mencakup [date],
     * awal/akhir Ramadhan mengikuti penetapan acuan itu; bila belum
     * mencakup, perhitungan Hijriah perangkat menjadi cadangan
     * berlabel perkiraan. Nyala/mati manual tetap menang.
     */
    fun isActive(
        date: LocalDate, mode: RamadanMode, acuan: AcuanKalender
    ): Boolean = when (mode) {
        RamadanMode.NYALA -> true
        RamadanMode.MATI -> false
        RamadanMode.OTOMATIS ->
            PenetapanLogic.ramadanStatus(acuan, date)
                ?: (BelajarLogic.hijriOf(date).month == 9)
    }

    /** Menit imsak: Subuh dikurangi jeda (awal 10 menit). */
    fun imsakMinutes(subuhMinutes: Int, offsetMinutes: Int): Int =
        subuhMinutes - offsetMinutes.coerceIn(MIN_IMSAK_OFFSET, MAX_IMSAK_OFFSET)

    private fun atMinutes(nowMillis: Long, dayOffset: Int, minutes: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        cal.set(Calendar.HOUR_OF_DAY, minutes / 60)
        cal.set(Calendar.MINUTE, minutes % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Peristiwa Ramadhan berikutnya untuk hitung mundur. */
    data class RamadanEvent(val label: String, val triggerMillis: Long)

    /**
     * Hitung mundur Ramadhan berikutnya: sebelum imsak menuju imsak
     * (akhir sahur), siang hari menuju berbuka (Maghrib), setelah
     * berbuka menuju imsak besok. Null bila mode tidak aktif hari ini
     * dan besok, atau besok sudah bukan Ramadhan setelah berbuka.
     */
    fun nextEvent(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        imsakOffset: Int,
        activeToday: Boolean,
        activeTomorrow: Boolean
    ): RamadanEvent? {
        if (activeToday) {
            val imsakAt = atMinutes(
                nowMillis, 0, imsakMinutes(todayTimes[0], imsakOffset)
            )
            if (nowMillis < imsakAt) return RamadanEvent("Imsak", imsakAt)
            val maghribAt = atMinutes(nowMillis, 0, todayTimes[4])
            if (nowMillis < maghribAt) return RamadanEvent("Berbuka", maghribAt)
        }
        if (activeTomorrow) {
            val imsakAt = atMinutes(
                nowMillis, 1, imsakMinutes(tomorrowTimes[0], imsakOffset)
            )
            if (imsakAt > nowMillis) return RamadanEvent("Imsak", imsakAt)
        }
        return null
    }

    /**
     * Alarm pengingat sahur berikutnya: [sahurMinutes] sebelum imsak
     * pada hari Ramadhan aktif (hari ini atau besok), selalu setelah
     * [nowMillis]. Null bila pengingat mati atau tidak ada hari aktif.
     */
    fun nextSahurReminder(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        imsakOffset: Int,
        sahurMinutes: Int,
        activeToday: Boolean,
        activeTomorrow: Boolean
    ): Long? {
        if (sahurMinutes <= 0) return null
        if (activeToday) {
            val at = atMinutes(
                nowMillis, 0, imsakMinutes(todayTimes[0], imsakOffset)
            ) - sahurMinutes * 60_000L
            if (at > nowMillis) return at
        }
        if (activeTomorrow) {
            val at = atMinutes(
                nowMillis, 1, imsakMinutes(tomorrowTimes[0], imsakOffset)
            ) - sahurMinutes * 60_000L
            if (at > nowMillis) return at
        }
        return null
    }

    /**
     * Alarm pengingat berbuka berikutnya: tepat Maghrib pada hari
     * Ramadhan aktif (hari ini atau besok). Null bila tidak aktif.
     */
    fun nextBerbukaReminder(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        activeToday: Boolean,
        activeTomorrow: Boolean
    ): Long? {
        if (activeToday) {
            val at = atMinutes(nowMillis, 0, todayTimes[4])
            if (at > nowMillis) return at
        }
        if (activeTomorrow) {
            val at = atMinutes(nowMillis, 1, tomorrowTimes[4])
            if (at > nowMillis) return at
        }
        return null
    }

    /**
     * Penyesuaian catatan qadha puasa saat status hari berubah:
     * menandai Qadha mengurangi utang satu, membatalkan tanda Qadha
     * mengembalikannya satu, tidak pernah di bawah nol.
     */
    fun adjustedQadhaDebt(debt: Int, oldStatus: Int, newStatus: Int): Int {
        var result = debt
        if (newStatus == FAST_QADHA && oldStatus != FAST_QADHA) result -= 1
        if (oldStatus == FAST_QADHA && newStatus != FAST_QADHA) result += 1
        return result.coerceAtLeast(0)
    }
}

/** Pengaturan mode Ramadhan dan zakat (SharedPreferences "qiblatku"). */
class RamadanSettings(private val context: Context) {
    private val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    var mode: RamadanMode
        get() = RamadanMode.fromId(prefs.getString(KEY_MODE, RamadanMode.OTOMATIS.id))
        set(value) = prefs.edit().putString(KEY_MODE, value.id).apply()

    /** Jeda imsak sebelum Subuh dalam menit (awal 10, batas 0-20). */
    var imsakOffset: Int
        get() = prefs.getInt(KEY_IMSAK_OFFSET, 10)
            .coerceIn(RamadanLogic.MIN_IMSAK_OFFSET, RamadanLogic.MAX_IMSAK_OFFSET)
        set(value) = prefs.edit().putInt(
            KEY_IMSAK_OFFSET,
            value.coerceIn(RamadanLogic.MIN_IMSAK_OFFSET, RamadanLogic.MAX_IMSAK_OFFSET)
        ).apply()

    /** Menit pengingat sahur sebelum imsak; 0 = mati (awal 30). */
    var sahurReminderMinutes: Int
        get() = prefs.getInt(KEY_SAHUR_MINUTES, 30)
        set(value) = prefs.edit().putInt(KEY_SAHUR_MINUTES, value).apply()

    /** Pengingat berbuka saat Maghrib (awal nyala selama Ramadhan). */
    var berbukaReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_BERBUKA, true)
        set(value) = prefs.edit().putBoolean(KEY_BERBUKA, value).apply()

    fun isActive(date: LocalDate = LocalDate.now()): Boolean =
        RamadanLogic.isActive(date, mode, acuan)

    /** Acuan kalender pilihan pengguna (layar Kalender, v2.4.0). */
    val acuan: AcuanKalender
        get() = PenetapanSettings(context).acuan

    companion object {
        private const val KEY_MODE = "ramadan_mode"
        private const val KEY_IMSAK_OFFSET = "ramadan_imsak_offset"
        private const val KEY_SAHUR_MINUTES = "ramadan_sahur_minutes"
        private const val KEY_BERBUKA = "ramadan_berbuka_reminder"
    }
}

// =====================================================================
// Kalkulator zakat
// =====================================================================

/**
 * Perhitungan zakat bantu hitung (PRD 5.13). Ini perkiraan dengan
 * asumsi yang ditampilkan terbuka di aplikasi, bukan fatwa.
 *
 * Asumsi: nisab setara 85 gram emas, kadar 2,5%, zakat penghasilan
 * dibandingkan dengan nisab bulanan (nisab tahunan dibagi 12) untuk
 * pembayaran bulanan, zakat tabungan/emas mensyaratkan haul, dan
 * zakat fitrah 2,5 kg beras per jiwa (dapat diubah).
 */
object ZakatLogic {

    const val NISAB_GOLD_GRAMS = 85.0
    const val RATE = 0.025
    const val DEFAULT_FITRAH_KG = 2.5

    /** Contoh harga awal; pengguna wajib memeriksa harga terkini. */
    const val EXAMPLE_GOLD_PRICE = 1_000_000L
    const val EXAMPLE_RICE_PRICE = 15_000L

    data class ZakatResult(
        /** Nisab yang menjadi pembanding (rupiah). */
        val nisab: Double,
        /** Dasar hitung yang dibandingkan dengan nisab (rupiah). */
        val base: Double,
        /** Zakat yang dikeluarkan (rupiah), nol bila belum wajib. */
        val due: Double,
        val wajib: Boolean
    )

    fun nisabRupiah(goldPricePerGram: Double): Double =
        NISAB_GOLD_GRAMS * goldPricePerGram.coerceAtLeast(0.0)

    /**
     * Zakat penghasilan dari penghasilan per bulan. Bila [monthly],
     * nisab pembanding adalah nisab tahunan/12 dan zakatnya per
     * bulan; bila tidak, dasar dan zakatnya per tahun.
     */
    fun incomeZakat(
        monthlyIncome: Double,
        goldPricePerGram: Double,
        monthly: Boolean
    ): ZakatResult {
        val income = monthlyIncome.coerceAtLeast(0.0)
        val nisabYear = nisabRupiah(goldPricePerGram)
        return if (monthly) {
            val nisab = nisabYear / 12.0
            val wajib = income >= nisab && nisab > 0
            ZakatResult(nisab, income, if (wajib) income * RATE else 0.0, wajib)
        } else {
            val base = income * 12.0
            val wajib = base >= nisabYear && nisabYear > 0
            ZakatResult(nisabYear, base, if (wajib) base * RATE else 0.0, wajib)
        }
    }

    /** Zakat tabungan/emas; [haulReached] menandai harta sudah satu tahun. */
    fun wealthZakat(
        totalWealth: Double,
        goldPricePerGram: Double,
        haulReached: Boolean
    ): ZakatResult {
        val wealth = totalWealth.coerceAtLeast(0.0)
        val nisab = nisabRupiah(goldPricePerGram)
        val wajib = haulReached && wealth >= nisab && nisab > 0
        return ZakatResult(nisab, wealth, if (wajib) wealth * RATE else 0.0, wajib)
    }

    /** Zakat fitrah dalam kg beras untuk [persons] jiwa. */
    fun fitrahRiceKg(persons: Int, kgPerPerson: Double = DEFAULT_FITRAH_KG): Double =
        persons.coerceAtLeast(0) * kgPerPerson.coerceAtLeast(0.0)

    /** Zakat fitrah dalam uang: kg beras dikali harga beras per kg. */
    fun fitrahMoney(
        persons: Int,
        ricePricePerKg: Double,
        kgPerPerson: Double = DEFAULT_FITRAH_KG
    ): Double = fitrahRiceKg(persons, kgPerPerson) * ricePricePerKg.coerceAtLeast(0.0)

    /** Format rupiah rapi: Rp1.234.567 (dibulatkan ke rupiah penuh). */
    fun formatRupiah(value: Double): String {
        val rounded = value.roundToLong()
        val sign = if (rounded < 0) "-" else ""
        val digits = kotlin.math.abs(rounded).toString()
        val grouped = StringBuilder()
        for ((index, ch) in digits.withIndex()) {
            if (index > 0 && (digits.length - index) % 3 == 0) grouped.append('.')
            grouped.append(ch)
        }
        return "${sign}Rp$grouped"
    }

    /** Jam pengingat zakat: pukul 19.30 setempat pada tanggal pilihan. */
    const val REMINDER_HOUR = 19
    const val REMINDER_MINUTE = 30

    /**
     * Pengingat zakat berikutnya pada tanggal/bulan Hijriah pilihan
     * pengguna (epoch millis, pukul 19.30 setempat). Tanggal yang
     * melebihi panjang bulan dipotong ke hari terakhir bulan itu.
     */
    fun nextReminderMillis(
        nowMillis: Long,
        hijriMonth: Int,
        hijriDay: Int,
        zone: ZoneId = ZoneId.systemDefault()
    ): Long {
        val month = hijriMonth.coerceIn(1, 12)
        val today = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(nowMillis), zone)
        val thisYear = BelajarLogic.hijriOf(today).year
        for (year in thisYear..thisYear + 2) {
            val day = hijriDay.coerceIn(1, BelajarLogic.hijriMonthLength(year, month))
            val date = BelajarLogic.gregorianOf(year, month, day)
            val trigger = date.atTime(REMINDER_HOUR, REMINDER_MINUTE)
                .atZone(zone).toInstant().toEpochMilli()
            if (trigger > nowMillis) return trigger
        }
        return nowMillis + 86_400_000L
    }
}

/** Pengaturan kalkulator zakat (SharedPreferences "qiblatku"). */
class ZakatSettings(context: Context) {
    private val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    /** Harga emas per gram pilihan pengguna (awal: contoh, periksa terkini). */
    var goldPrice: Long
        get() = prefs.getLong(KEY_GOLD_PRICE, ZakatLogic.EXAMPLE_GOLD_PRICE)
        set(value) = prefs.edit().putLong(KEY_GOLD_PRICE, value.coerceAtLeast(0)).apply()

    /** Harga beras per kg untuk zakat fitrah uang (awal: contoh). */
    var ricePrice: Long
        get() = prefs.getLong(KEY_RICE_PRICE, ZakatLogic.EXAMPLE_RICE_PRICE)
        set(value) = prefs.edit().putLong(KEY_RICE_PRICE, value.coerceAtLeast(0)).apply()

    var reminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER, value).apply()

    /** Bulan Hijriah pengingat zakat (1-12, awal Ramadhan). */
    var reminderMonth: Int
        get() = prefs.getInt(KEY_REMINDER_MONTH, 9).coerceIn(1, 12)
        set(value) = prefs.edit().putInt(KEY_REMINDER_MONTH, value.coerceIn(1, 12)).apply()

    /** Tanggal Hijriah pengingat zakat (1-30, awal 1). */
    var reminderDay: Int
        get() = prefs.getInt(KEY_REMINDER_DAY, 1).coerceIn(1, 30)
        set(value) = prefs.edit().putInt(KEY_REMINDER_DAY, value.coerceIn(1, 30)).apply()

    companion object {
        private const val KEY_GOLD_PRICE = "zakat_gold_price"
        private const val KEY_RICE_PRICE = "zakat_rice_price"
        private const val KEY_REMINDER = "zakat_reminder"
        private const val KEY_REMINDER_MONTH = "zakat_reminder_month"
        private const val KEY_REMINDER_DAY = "zakat_reminder_day"
    }
}
