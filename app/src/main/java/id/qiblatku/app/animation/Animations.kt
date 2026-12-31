package id.qiblatku.app.animation

import android.content.Context
import android.os.PowerManager
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
import id.qiblatku.app.hafalan.*
import id.qiblatku.app.halal.*
import id.qiblatku.app.help.*
import id.qiblatku.app.home.*
import id.qiblatku.app.ibadah.*
import id.qiblatku.app.location.*
import id.qiblatku.app.mosque.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.onboarding.*
import id.qiblatku.app.prayer.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Animasi halus dan saklarnya.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Animasi halus boleh jalan sekarang (v2.7.3). */
internal fun MainActivity.animationsEnabled(): Boolean {
    val scale = try {
        android.provider.Settings.Global.getFloat(
            contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    } catch (_: Exception) {
        1f
    }
    val powerSave = try {
        (getSystemService(Context.POWER_SERVICE) as? PowerManager)
            ?.isPowerSaveMode == true
    } catch (_: Exception) {
        false
    }
    return AnimationLogic.enabled(
        PersonalizationSettings(this).smoothAnimations,
        scale, powerSave
    )
}

/** Halaman masuk: memudar dan naik halus, kartu berurutan. */
internal fun MainActivity.animatePageEnter(view: View?, scr: Screen) {
    if (view == null || !animationsEnabled()) return
    // Pindah surah bergeser seperti membalik halaman.
    val slideX = if (scr == Screen.QURAN_READ &&
        state.pendingSurahSlide != 0
    ) {
        state.pendingSurahSlide * dp(36).toFloat()
    } else {
        0f
    }
    state.pendingSurahSlide = 0
    view.alpha = 0f
    view.translationX = slideX
    view.translationY = if (slideX == 0f) dp(14).toFloat() else 0f
    view.animate().alpha(1f).translationX(0f).translationY(0f)
        .setDuration(AnimationLogic.PAGE_ENTER_MS)
        .setInterpolator(
            android.view.animation.DecelerateInterpolator()
        )
        .start()
    // Kartu-kartu pertama masuk berurutan sangat singkat.
    val column = (view as? ScrollView)?.getChildAt(0)
        as? LinearLayout ?: return
    var shown = 0
    for (i in 0 until column.childCount) {
        if (shown >= 8) break
        val child = column.getChildAt(i)
        if (child.height == 0 && child.layoutParams?.height == dp(0)) {
            continue
        }
        child.alpha = 0f
        child.translationY = dp(10).toFloat()
        child.animate().alpha(1f).translationY(0f)
            .setStartDelay(AnimationLogic.staggerDelayMs(shown))
            .setDuration(240L)
            .setInterpolator(
                android.view.animation.DecelerateInterpolator()
            )
            .start()
        shown++
    }
}

/** Denyut lembut sekali, misalnya lingkaran dzikir. */
internal fun MainActivity.pulseView(view: View, scale: Float) {
    if (!animationsEnabled()) return
    view.animate().cancel()
    view.scaleX = 1f
    view.scaleY = 1f
    view.animate().scaleX(scale).scaleY(scale)
        .setDuration(110L)
        .withEndAction {
            view.animate().scaleX(1f).scaleY(1f)
                .setDuration(160L).start()
        }
        .start()
}

/** Muncul membesar kecil, misalnya centang dan bintang. */
internal fun MainActivity.popIn(view: View, delayMs: Long = 0L) {
    if (!animationsEnabled()) return
    view.alpha = 0f
    view.scaleX = 0.6f
    view.scaleY = 0.6f
    view.animate().alpha(1f).scaleX(1f).scaleY(1f)
        .setStartDelay(delayMs)
        .setDuration(260L)
        .setInterpolator(
            android.view.animation.OvershootInterpolator(1.4f)
        )
        .start()
}
