package id.qiblatku.app.onboarding

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.location.Location
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import kotlin.math.abs
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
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
 * Splash dan panduan pertama kali.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Splash animasi & panduan interaktif pertama kali (v2.0)
// =====================================================================

internal fun MainActivity.maybeShowSplashAndGuide(intent: Intent?) {
    val deepLink = intent?.hasExtra(EXTRA_SCREEN) == true
    if (!OnboardingLogic.shouldShowSplash(splashShownThisProcess, deepLink)) {
        return
    }
    splashShownThisProcess = true
    val scale = try {
        android.provider.Settings.Global.getFloat(
            contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    } catch (_: Exception) {
        1f
    }
    val duration = if (animationsEnabled()) {
        OnboardingLogic.splashDurationMs(scale)
    } else {
        0L
    }
    if (duration <= 0L) {
        maybeShowGuide()
        return
    }
    val overlay = FrameLayout(this).apply {
        setBackgroundColor(cream)
        isClickable = true
        contentDescription = Lang.tr("Logo Qiblatku")
    }
    val center = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    val logoBox = FrameLayout(this)
    val compass = icon(R.drawable.ic_compass, 150, gold, null).apply {
        alpha = 0.35f
    }
    logoBox.addView(
        compass,
        FrameLayout.LayoutParams(dp(150), dp(150), Gravity.CENTER)
    )
    val logo = ImageView(this).apply {
        setImageResource(R.drawable.qiblatku_logo)
        contentDescription = Lang.tr("Logo Qiblatku")
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    logoBox.addView(
        logo,
        FrameLayout.LayoutParams(dp(118), dp(118), Gravity.CENTER)
    )
    center.addView(logoBox, LinearLayout.LayoutParams(dp(170), dp(170)))
    center.addView(spacer(14))
    val name = text("Qiblatku", 30f, ink, bold = true).apply {
        gravity = Gravity.CENTER
        alpha = 0f
    }
    center.addView(name)
    center.addView(spacer(4))
    val tagline = text(
        "Jadwal Sholat & Arah Kiblat", 14f, teal, bold = true
    ).apply {
        gravity = Gravity.CENTER
        alpha = 0f
    }
    center.addView(tagline)
    overlay.addView(
        center,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )
    )
    state.rootLayout.addView(
        overlay,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    var dismissed = false
    fun dismiss() {
        if (dismissed) return
        dismissed = true
        state.rootLayout.removeView(overlay)
        maybeShowGuide()
    }
    overlay.setOnClickListener { dismiss() }
    // Kubah dan kompas logo bergerak masuk: kompas berputar
    // mengecil ke tempatnya, kubah naik membesar lembut.
    compass.rotation = -70f
    compass.scaleX = 1.18f
    compass.scaleY = 1.18f
    compass.animate().rotation(25f).scaleX(1f).scaleY(1f)
        .alpha(0.5f)
        .setDuration(duration)
        .setInterpolator(
            android.view.animation.DecelerateInterpolator()
        )
        .start()
    logo.scaleX = 0.72f
    logo.scaleY = 0.72f
    logo.translationY = dp(26).toFloat()
    logo.alpha = 0f
    logo.animate().scaleX(1f).scaleY(1f).translationY(0f)
        .alpha(1f)
        .setDuration(duration * 2 / 3)
        .setInterpolator(
            android.view.animation.OvershootInterpolator(1.2f)
        )
        .start()
    name.translationY = dp(12).toFloat()
    name.animate().alpha(1f).translationY(0f)
        .setStartDelay(duration / 4)
        .setDuration(duration / 2).start()
    tagline.translationY = dp(12).toFloat()
    tagline.animate().alpha(1f).translationY(0f)
        .setStartDelay(duration / 3)
        .setDuration(duration / 2).start()
    overlay.postDelayed({ dismiss() }, duration)
}

internal fun MainActivity.guideDone(): Boolean =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        .getBoolean(OnboardingLogic.PREF_GUIDE_DONE, false)

internal fun MainActivity.maybeShowGuide() {
    if (OnboardingLogic.shouldShowGuide(guideDone())) {
        showGuide(0)
    }
}

internal data class GuideStep(
    val targetTag: String?,
    val titleId: String,
    val titleEn: String,
    val bodyId: String,
    val bodyEn: String
)

internal fun MainActivity.guideSteps(): List<GuideStep> = listOf(
    GuideStep(
        "tour_prayer",
        "Jadwal dan hitung mundur",
        "Schedule and countdown",
        "Kartu ini menunjukkan sholat berikutnya, jamnya, dan " +
            "hitung mundur. Ilustrasinya berubah pagi, siang, " +
            "sore, dan malam.",
        "This card shows the next prayer, its time, and a " +
            "countdown. Its illustration changes morning, " +
            "midday, afternoon, and night."
    ),
    GuideStep(
        "tour_location",
        "Lokasi dan nama tempat",
        "Location and place name",
        "Jadwal mengikuti lokasi aktifmu. Ketuk menu Lokasi " +
            "untuk memakai GPS atau menyimpan lokasi lain.",
        "Times follow your active location. Tap Location to " +
            "use GPS or save another place."
    ),
    GuideStep(
        "tour_kiblat",
        "Arah kiblat",
        "Qibla direction",
        "Kompas kiblat mengikuti gerakan HP. Pegang HP " +
            "mendatar dan jauhkan dari benda logam.",
        "The qibla compass follows your phone. Hold it flat " +
            "and away from metal objects."
    ),
    GuideStep(
        "tour_masjid",
        "Masjid terdekat",
        "Nearest mosque",
        "Cari masjid dan musholla di sekitarmu, lengkap " +
            "dengan jarak dan tombol rute.",
        "Find mosques and prayer rooms near you, with " +
            "distance and a route button."
    ),
    GuideStep(
        "tour_tracker",
        "Tracker ibadah",
        "Worship tracker",
        "Tandai sholat yang sudah dikerjakan, lihat " +
            "kebiasaan pekan ini, dan catatan qadha.",
        "Mark prayers you have done, see this week's " +
            "habits, and your qadha notes."
    ),
    GuideStep(
        "tour_belajar",
        "Belajar dan Al-Qur'an",
        "Learn and the Qur'an",
        "Baca Al-Qur'an tanpa internet, dengarkan murottal " +
            "per ayat, dan belajar tajwid bertahap.",
        "Read the Qur'an offline, listen to recitation per " +
            "verse, and learn tajwid step by step."
    ),
    GuideStep(
        "tour_settings",
        "Izin agar adzan berbunyi",
        "Permissions so the adhan sounds",
        "Izinkan notifikasi dan alarm tepat waktu, lalu " +
            "bebaskan Qiblatku dari hemat baterai agar adzan " +
            "berbunyi meski aplikasi ditutup. Panduan lengkap " +
            "ada di Bantuan & tentang.",
        "Allow notifications and exact alarms, then exempt " +
            "Qiblatku from battery saving so the adhan sounds " +
            "even when the app is closed. The full guide is " +
            "in Help & About."
    )
)

/** Tur sorotan interaktif di atas UI sungguhan. */
internal fun MainActivity.showGuide(step: Int) {
    if (state.screen != Screen.HOME) showScreen(Screen.HOME)
    val steps = guideSteps()
    val current = steps[step.coerceIn(0, steps.size - 1)]
    val overlay = object : FrameLayout(this) {
        var hole: android.graphics.RectF? = null
        override fun dispatchDraw(canvas: Canvas) {
            val paint = Paint().apply {
                color = Color.argb(165, 20, 18, 12)
            }
            val h = hole
            if (h == null) {
                canvas.drawRect(
                    0f, 0f, width.toFloat(), height.toFloat(), paint
                )
            } else {
                canvas.drawRect(0f, 0f, width.toFloat(), h.top, paint)
                canvas.drawRect(
                    0f, h.bottom, width.toFloat(), height.toFloat(), paint
                )
                canvas.drawRect(0f, h.top, h.left, h.bottom, paint)
                canvas.drawRect(
                    h.right, h.top, width.toFloat(), h.bottom, paint
                )
                val ring = Paint().apply {
                    color = gold
                    style = Paint.Style.STROKE
                    strokeWidth = dp(3).toFloat()
                    isAntiAlias = true
                }
                canvas.drawRoundRect(
                    h, dp(18).toFloat(), dp(18).toFloat(), ring
                )
            }
            super.dispatchDraw(canvas)
        }
    }
    overlay.isClickable = true
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    card.addView(text(
        if (Lang.english) {
            "Step ${step + 1} of ${steps.size}"
        } else {
            "Langkah ${step + 1} dari ${steps.size}"
        },
        12f, teal, bold = true
    ))
    card.addView(spacer(6))
    card.addView(text(
        if (Lang.english) current.titleEn else current.titleId,
        18f, ink, bold = true
    ))
    card.addView(spacer(6))
    card.addView(text(
        if (Lang.english) current.bodyEn else current.bodyId,
        14f, muted
    ))
    card.addView(spacer(14))
    val buttons = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    fun finish() {
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .edit()
            .putBoolean(OnboardingLogic.PREF_GUIDE_DONE, true)
            .apply()
        state.rootLayout.removeView(overlay)
    }
    val skipBtn = smallButton("Lewati") { finish() }
    buttons.addView(
        skipBtn,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
        )
    )
    buttons.addView(
        View(this),
        LinearLayout.LayoutParams(0, 1, 1f)
    )
    if (step > 0) {
        val backBtn = smallButton("Kembali") {
            state.rootLayout.removeView(overlay)
            showGuide(OnboardingLogic.prevStep(step))
        }
        buttons.addView(
            backBtn,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
            )
        )
        buttons.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    }
    val nextBtn = smallButton(
        if (OnboardingLogic.isLast(step)) "Selesai" else "Berikutnya"
    ) {
        state.rootLayout.removeView(overlay)
        if (OnboardingLogic.isLast(step)) {
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(OnboardingLogic.PREF_GUIDE_DONE, true)
                .apply()
        } else {
            showGuide(OnboardingLogic.nextStep(step))
        }
    }
    buttons.addView(
        nextBtn,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
        )
    )
    card.addView(buttons)
    val cardLp = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.BOTTOM
    )
    cardLp.setMargins(dp(16), dp(16), dp(16), dp(16))
    overlay.addView(card, cardLp)
    if (animationsEnabled()) {
        card.alpha = 0f
        card.translationY = dp(36).toFloat()
        card.animate().alpha(1f).translationY(0f)
            .setDuration(320L)
            .setInterpolator(
                android.view.animation.DecelerateInterpolator()
            )
            .start()
    }
    state.rootLayout.addView(
        overlay,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    // Sorot target sungguhan setelah layout; gulir seperlunya.
    overlay.post {
        val target = current.targetTag?.let {
            state.content.findViewWithTag<View>(it)
        }
        if (target != null) {
            val scroll = state.content.getChildAt(0) as? ScrollView
            if (scroll != null) {
                var y = 0
                var v: View? = target
                while (v != null && v !== scroll) {
                    y += v.top
                    v = v.parent as? View
                }
                val desired = (y - dp(90)).coerceAtLeast(0)
                if (kotlin.math.abs(scroll.scrollY - desired) > dp(40)) {
                    scroll.scrollTo(0, desired)
                }
            }
            overlay.post {
                val loc = IntArray(2)
                target.getLocationOnScreen(loc)
                val rootLoc = IntArray(2)
                overlay.getLocationOnScreen(rootLoc)
                val pad = dp(6).toFloat()
                overlay.hole = android.graphics.RectF(
                    loc[0] - rootLoc[0] - pad,
                    loc[1] - rootLoc[1] - pad,
                    loc[0] - rootLoc[0] + target.width + pad,
                    loc[1] - rootLoc[1] + target.height + pad
                )
                overlay.invalidate()
            }
        }
    }
}

/** Splash hanya sekali per proses aplikasi. */
internal var splashShownThisProcess = false
