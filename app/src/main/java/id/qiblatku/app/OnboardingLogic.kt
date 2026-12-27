package id.qiblatku.app

/**
 * Logika murni splash animasi dan panduan interaktif pertama kali (v2.0).
 *
 * Keputusan pemilik produk: panduan ditampilkan sekali, termasuk bagi
 * pengguna lama yang memperbarui ke v2.0.0 sebagai pengenalan fitur,
 * selalu dapat dilewati, dan dapat diulang dari Bantuan & tentang.
 */
object OnboardingLogic {
    const val PREF_GUIDE_DONE = "guide_v20_done"
    const val STEP_COUNT = 7

    /** Splash hanya sekali per proses dan tidak menunda deep link. */
    fun shouldShowSplash(
        shownThisProcess: Boolean,
        hasDeepLink: Boolean
    ): Boolean = !shownThisProcess && !hasDeepLink

    /** Durasi splash; hormati kurangi-animasi sistem (skala 0). */
    fun splashDurationMs(animatorScale: Float): Long =
        if (animatorScale <= 0f) 0L else 1500L

    fun shouldShowGuide(done: Boolean): Boolean = !done

    /** Langkah berikutnya, dibatasi di langkah terakhir. */
    fun nextStep(step: Int): Int = (step + 1).coerceAtMost(STEP_COUNT - 1)

    fun prevStep(step: Int): Int = (step - 1).coerceAtLeast(0)

    fun isLast(step: Int): Boolean = step >= STEP_COUNT - 1
}
