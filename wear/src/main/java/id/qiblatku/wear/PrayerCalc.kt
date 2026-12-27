package id.qiblatku.wear

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Perhitungan jadwal sholat dan arah kiblat untuk aplikasi jam.
 *
 * Kotlin murni (tanpa Android, tanpa pustaka luar) agar bisa diuji di JVM
 * biasa. Ini port ringkas dari inti Rust aplikasi HP
 * (rust-core/src/lib.rs) dengan parameter yang sama persis:
 *
 * - Gaya PrayTimes: posisi matahari (deklinasi + equation of time)
 *   dihitung dari Julian date, lalu diiterasi dua kali.
 * - Metode Kemenag RI: sudut Subuh 20 derajat, Isya 18 derajat,
 *   Ashar faktor bayangan 1 (Syafi'i), Maghrib/Syuruq pada sudut
 *   0,833 derajat (refraksi + radius matahari).
 * - Ihtiyath +2 menit untuk Subuh, Dzuhur, Ashar, Maghrib, Isya lalu
 *   dibulatkan ke atas; Syuruq -2 menit dibulatkan ke bawah karena
 *   Syuruq adalah batas akhir waktu Subuh.
 * - Kiblat: bearing awal lingkaran besar ke Ka'bah
 *   (21,4225 LU, 39,8262 BT) dari utara searah jarum jam.
 *
 * Karena port ini memakai rumus dan parameter yang sama, hasilnya
 * untuk tanggal dan koordinat yang sama harus sama persis dengan
 * aplikasi HP (diuji di PrayerCalcTest terhadap nilai regresi Rust).
 */
object PrayerCalc {

    /** Lokasi contoh bawaan, sama dengan lokasi demo aplikasi HP. */
    const val CONTOH_LAT = -6.23
    const val CONTOH_LNG = 106.72
    const val CONTOH_NAMA = "Ciledug, Tangerang"

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262
    private const val FAJR_ANGLE = 20.0
    private const val ISHA_ANGLE = 18.0
    private const val SUNSET_ANGLE = 0.833
    private const val ASR_FACTOR = 1.0

    /** Ihtiyath menit: [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]. */
    private val IHTIYATH = doubleArrayOf(2.0, -2.0, 2.0, 2.0, 2.0, 2.0)

    /** Nama lima waktu sholat (Syuruq tidak termasuk). */
    val NAMA_SHOLAT = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")

    /**
     * Jadwal satu hari dalam menit sejak tengah malam waktu setempat.
     * Urutan hasil: [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya].
     *
     * @param tzHours offset zona waktu dari UTC dalam jam (WIB = 7).
     */
    fun prayerTimes(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double, tzHours: Double
    ): IntArray {
        // Julian date digeser ke bujur setempat, seperti PrayTimes.
        val jd = julianDate(year, month, day) - lng / (15.0 * 24.0)

        // Perkiraan awal (pecahan hari), lalu diiterasi agar posisi
        // matahari dievaluasi mendekati waktu masing-masing sholat.
        var t = doubleArrayOf(
            5.0 / 24.0, 6.0 / 24.0, 12.0 / 24.0,
            13.0 / 24.0, 18.0 / 24.0, 18.0 / 24.0
        )

        repeat(2) {
            val eqt = sunPosition(jd + t[2]).second
            val noon = fixHour(12.0 + tzHours - lng / 15.0 - eqt)

            fun angleTime(angle: Double, portion: Double, afterNoon: Boolean): Double {
                val decl = sunPosition(jd + portion).first
                val cosH = (-sin(rad(angle)) - sin(rad(decl)) * sin(rad(lat))) /
                    (cos(rad(decl)) * cos(rad(lat)))
                val h = deg(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0
                return if (afterNoon) noon + h else noon - h
            }

            val declAsr = sunPosition(jd + t[3]).first
            val asrAngle = -deg(atan(1.0 / (ASR_FACTOR + tan(rad(abs(lat - declAsr))))))

            val hours = doubleArrayOf(
                angleTime(FAJR_ANGLE, t[0], false),
                angleTime(SUNSET_ANGLE, t[1], false),
                noon,
                angleTime(asrAngle, t[3], true),
                angleTime(SUNSET_ANGLE, t[4], true),
                angleTime(ISHA_ANGLE, t[5], true)
            )
            t = DoubleArray(6) { fixHour(hours[it]) / 24.0 }
        }

        return IntArray(6) { index ->
            val adjusted = t[index] * 24.0 * 60.0 + IHTIYATH[index]
            if (index == 1) floor(adjusted).toInt() else ceil(adjusted).toInt()
        }
    }

    /** Lima waktu sholat saja (tanpa Syuruq), urutan sama dengan [NAMA_SHOLAT]. */
    fun fivePrayerTimes(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double, tzHours: Double
    ): IntArray {
        val all = prayerTimes(year, month, day, lat, lng, tzHours)
        return intArrayOf(all[0], all[2], all[3], all[4], all[5])
    }

    /**
     * Arah kiblat dari (lat, lng): derajat dari utara searah jarum jam
     * (0 = utara, 90 = timur, 295 kira-kira barat laut untuk Jakarta).
     */
    fun qiblaBearing(lat: Double, lng: Double): Double {
        val dLng = rad(KAABA_LNG - lng)
        val latR = rad(lat)
        val kaabaLatR = rad(KAABA_LAT)
        val y = sin(dLng)
        val x = cos(latR) * tan(kaabaLatR) - sin(latR) * cos(dLng)
        return fixAngle(deg(atan2(y, x)))
    }

    /** Nama arah mata angin sederhana untuk derajat bearing. */
    fun arahMataAngin(bearing: Double): String {
        val nama = arrayOf(
            "utara", "timur laut", "timur", "tenggara",
            "selatan", "barat daya", "barat", "barat laut"
        )
        val idx = ((fixAngle(bearing) / 45.0).roundToInt()) % 8
        return nama[idx]
    }

    /** Format menit sejak tengah malam menjadi "04.16" (gaya Indonesia). */
    fun formatJam(minutes: Int): String {
        val m = ((minutes % 1440) + 1440) % 1440
        return "%02d.%02d".format(m / 60, m % 60)
    }

    /**
     * Sholat berikutnya dari daftar lima waktu.
     *
     * @param todayTimes lima waktu hari ini (menit sejak tengah malam)
     * @param tomorrowFajr Subuh besok (menit sejak tengah malam besok)
     * @param nowMinutes menit sekarang sejak tengah malam
     * @return pasangan (indeks sholat 0..4, sisa menit sampai waktunya;
     *         0 berarti waktunya sekarang)
     */
    fun nextPrayer(todayTimes: IntArray, tomorrowFajr: Int, nowMinutes: Int): Pair<Int, Int> {
        for (i in todayTimes.indices) {
            if (todayTimes[i] >= nowMinutes) return i to (todayTimes[i] - nowMinutes)
        }
        // Semua waktu hari ini sudah lewat: berikutnya Subuh besok.
        return 0 to (1440 - nowMinutes + tomorrowFajr)
    }

    /** Teks hitung mundur awam: "lagi 1 jam 23 menit", "lagi 12 menit". */
    fun formatSisa(sisaMenit: Int): String = when {
        sisaMenit <= 0 -> "waktunya sekarang"
        sisaMenit < 60 -> "lagi $sisaMenit menit"
        sisaMenit % 60 == 0 -> "lagi ${sisaMenit / 60} jam"
        else -> "lagi ${sisaMenit / 60} jam ${sisaMenit % 60} menit"
    }

    // -- Posisi matahari gaya PrayTimes ------------------------------------

    private fun rad(deg: Double): Double = Math.toRadians(deg)
    private fun deg(rad: Double): Double = Math.toDegrees(rad)

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** Deklinasi matahari (derajat) dan equation of time (jam). */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2.0 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(
            deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0
        )
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        val eqt = q / 15.0 - ra
        return decl to eqt
    }
}
