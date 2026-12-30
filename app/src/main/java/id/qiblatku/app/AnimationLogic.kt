package id.qiblatku.app

import kotlin.math.abs
import kotlin.math.sin

/**
 * Logika murni animasi halus v2.7.3.
 *
 * Semua animasi bersifat hiasan ringan: tidak mengubah data, tidak
 * menggeser posisi gulir, dan berhenti bila pengguna mematikannya,
 * sistem mematikan animasi, atau hemat baterai sedang menyala.
 */
object AnimationLogic {

    /** Animasi hanya jalan bila semua syarat mengizinkan. */
    fun enabled(
        userEnabled: Boolean,
        systemAnimatorScale: Float,
        powerSaveMode: Boolean
    ): Boolean = userEnabled && systemAnimatorScale > 0f && !powerSaveMode

    /** Durasi masuk halaman, singkat agar tidak terasa menunggu. */
    const val PAGE_ENTER_MS = 260L

    /** Jeda antar kartu saat masuk halaman, dibatasi agar ringan. */
    fun staggerDelayMs(index: Int): Long =
        (index.coerceIn(0, 7) * 35L)

    /**
     * Posisi matahari/bulan di langit kartu Beranda sebagai pecahan
     * 0..1 dari kiri ke kanan mengikuti jam setempat. Malam memakai
     * bulan dengan lintasan yang sama.
     */
    fun skyBodyFraction(minutesOfDay: Int): Float {
        val minutes = minutesOfDay.coerceIn(0, 24 * 60 - 1)
        // Matahari terbit kira-kira 05.30, terbenam 18.30; di luar
        // itu bulan melintas 18.30 sampai 05.30.
        return if (minutes in 330..1110) {
            (minutes - 330) / 780f
        } else {
            val night = if (minutes > 1110) minutes - 1110
            else minutes + (24 * 60 - 1110)
            night / 660f
        }.coerceIn(0f, 1f)
    }

    /** Tinggi busur langit 0..1, tertinggi di tengah lintasan. */
    fun skyBodyHeight(fraction: Float): Float =
        sin(fraction.coerceIn(0f, 1f) * Math.PI).toFloat()
            .coerceIn(0f, 1f)

    /** Geseran awan yang sangat pelan, berputar tiap 90 detik. */
    fun cloudOffsetFraction(elapsedMs: Long): Float {
        val cycle = 90_000L
        return ((elapsedMs % cycle) + cycle) % cycle / cycle.toFloat()
    }

    /** Sudah tepat menghadap kiblat (toleransi sama seperti UI lama). */
    fun compassAligned(diffDeg: Float): Boolean = abs(diffDeg) <= 5f

    /** Getar halus hanya sekali saat baru masuk keadaan tepat kiblat. */
    fun shouldVibrateCompass(wasAligned: Boolean, aligned: Boolean): Boolean =
        aligned && !wasAligned

    /** Arah geser pindah surah: maju ke kanan, mundur ke kiri. */
    fun surahSlideDirection(fromSurah: Int, toSurah: Int): Int = when {
        toSurah > fromSurah -> 1
        toSurah < fromSurah -> -1
        else -> 0
    }

    /** Pecahan kemajuan yang aman untuk batang/lingkaran kemajuan. */
    fun progressFraction(percent: Int): Float =
        percent.coerceIn(0, 100) / 100f

    /** Skala denyut lingkaran dzikir dan hitung mundur, tetap lembut. */
    fun pulseScale(): Float = 1.035f

    /** Skala denyut hitung mundur, lebih kecil agar angka tetap tenang. */
    fun countdownPulseScale(): Float = 1.012f
}
