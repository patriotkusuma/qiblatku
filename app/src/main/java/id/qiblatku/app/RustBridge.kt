package id.qiblatku.app

/**
 * Jembatan ke inti Rust (rust-core/src/lib.rs) lewat JNI.
 * Semua perhitungan jadwal sholat & kiblat dilakukan offline di Rust.
 */
object RustBridge {
    init {
        System.loadLibrary("qiblat_core")
    }

    /**
     * Jadwal sholat satu hari.
     * @return IntArray [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]
     *         dalam menit sejak tengah malam waktu setempat.
     */
    external fun prayerTimes(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double, tzHours: Double
    ): IntArray

    /**
     * Jadwal sholat satu hari dengan parameter metode (v0.5).
     *
     * @param fajrAngle sudut Subuh (derajat di bawah ufuk).
     * @param ishaAngle sudut Isya (derajat); diabaikan bila
     *   [ishaAfterMaghribMin] >= 0.
     * @param ishaAfterMaghribMin -1 = Isya memakai sudut; nilai >= 0 =
     *   Isya dari Maghrib mentah ditambah menit tersebut (gaya Makkah).
     * @param asrFactor faktor bayangan Ashar: 1.0 Syafi'i, 2.0 Hanafi.
     * @param iht0 ihtiyath Subuh (menit); iht1 Syuruq, iht2 Dzuhur,
     *   iht3 Ashar, iht4 Maghrib, iht5 Isya.
     * @return IntArray [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]
     *         dalam menit sejak tengah malam waktu setempat.
     */
    external fun prayerTimesParams(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double, tzHours: Double,
        fajrAngle: Double, ishaAngle: Double, ishaAfterMaghribMin: Int,
        asrFactor: Double,
        iht0: Int, iht1: Int, iht2: Int, iht3: Int, iht4: Int, iht5: Int
    ): IntArray

    /**
     * Jadwal sholat dengan [CalcParams] (dari [PersonalizationSettings.params]
     * atau [CalcLogic.params]). Hasil sama seperti [prayerTimesParams].
     */
    fun prayerTimesCalc(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double, tzHours: Double,
        params: CalcParams
    ): IntArray = prayerTimesParams(
        year, month, day, lat, lng, tzHours,
        params.fajrAngle, params.ishaAngle, params.ishaAfterMaghribMin ?: -1,
        params.asrFactor,
        params.ihtiyath[0], params.ihtiyath[1], params.ihtiyath[2],
        params.ihtiyath[3], params.ihtiyath[4], params.ihtiyath[5]
    )

    /**
     * @return DoubleArray [bearing kiblat derajat dari utara, jarak ke Ka'bah km]
     */
    external fun qibla(lat: Double, lng: Double): DoubleArray
}
