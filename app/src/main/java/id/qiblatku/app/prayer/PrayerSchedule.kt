package id.qiblatku.app.prayer

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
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
import id.qiblatku.app.onboarding.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Jadwal sholat harian dan bulanan, hitung mundur, iqamah.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal val MainActivity.prayerNames: List<String>
    get() = Lang.prayerNames()

// =====================================================================
// Layar Jadwal
// =====================================================================


internal fun MainActivity.buildJadwal(): View {
    val (scroll, col) = scrollColumn()
    col.addView(text("Jadwal Sholat", 22f, ink, bold = true))
    col.addView(spacer(6))
    col.addView(locationHeader())
    col.addView(text(dateLabel(), 12.5f, muted).apply {
        setPadding(dp(24), dp(2), 0, 0)
    })
    col.addView(spacer(14))

    col.addView(scheduleCard("Hari ini", todayTimes(), highlightNext = true))
    col.addView(spacer(14))
    col.addView(scheduleCard("Besok", timesForOffset(1), highlightNext = false))
    col.addView(spacer(14))
    col.addView(actionButton(
        "Jadwal Bulanan", R.drawable.ic_calendar, tealBg, Color.WHITE
    ) { showScreen(Screen.JADWAL_BULANAN) })
    col.addView(spacer(14))
    col.addView(
        text(
            "Metode: ${PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())}, " +
                "dihitung langsung di HP ini. " +
                "Zona waktu mengikuti HP ini.",
            12f, muted
        )
    )
    return scroll
}

internal fun MainActivity.scheduleCard(title: String, times: IntArray, highlightNext: Boolean): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(8))
    }
    card.addView(text(title, 16f, ink, bold = true))
    card.addView(spacer(6))
    val next = if (highlightNext) nextPrayer() else null
    for ((pos, idx) in prayerNames.indices.withIndex()) {
        val isNext = next != null && next.dayOffset == 0 && next.index == idx
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            if (isNext) background = roundedBg(themed("#DFF3E4"), 16f)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        val iconCircle = FrameLayout(this).apply {
            background = roundedBg(
                if (isNext) themed("#BFE8CC") else themed("#EAF4F2"),
                19f
            )
            addView(
                icon(state.prayerIcons[idx], 20, if (isNext) greenText else teal, prayerNames[idx]),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        row.addView(iconCircle, LinearLayout.LayoutParams(dp(38), dp(38)))
        val nameBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        nameBox.addView(text(prayerNames[idx], 15.5f, ink, bold = isNext).apply {
            maxLines = 1
        })
        if (isNext) {
            nameBox.addView(text("Berikutnya", 11.5f, greenText, bold = true))
        }
        row.addView(nameBox, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(text(
            formatMinutes(times[idx]), 16f,
            if (isNext) greenText else ink, bold = true
        ).apply { maxLines = 1 })
        card.addView(row)
        if (pos < prayerNames.lastIndex) {
            val divider = View(this).apply {
                setBackgroundColor(themed("#F0E6D2"))
            }
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
            )
            lp.setMargins(dp(60), dp(2), dp(10), dp(2))
            card.addView(divider, lp)
        }
    }
    return card
}

// =====================================================================
// Perhitungan waktu (inti Rust) & hitung mundur
// =====================================================================

internal fun MainActivity.tzHours(): Double {
    val tz = TimeZone.getDefault()
    return tz.getOffset(System.currentTimeMillis()) / 3_600_000.0
}

internal fun MainActivity.timesForOffset(dayOffset: Int): IntArray {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, dayOffset)
    val date = LocalDate.of(
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
    return RustBridge.prayerTimesCalc(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
        state.lat, state.lng, tzHours(),
        PersonalizationSettings(this)
            .params(RamadanSettings(this).isActive(date))
    )
}

internal fun MainActivity.todayTimes(): IntArray = timesForOffset(0)

internal data class NextPrayer(val index: Int, val dayOffset: Int, val minutes: Int)

internal fun MainActivity.nextPrayer(): NextPrayer? {
    val now = Calendar.getInstance()
    val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val today = todayTimes()
    for (idx in state.obligatoryIdx) {
        if (today[idx] > nowMinutes) return NextPrayer(idx, 0, today[idx])
    }
    val tomorrow = timesForOffset(1)
    return NextPrayer(0, 1, tomorrow[0])
}

internal fun MainActivity.updateCountdown() {
    refreshPrayerCardImage()
    updateIqamahBanner()
    updateRamadanBanner()
    val view = state.countdownView ?: return
    val next = nextPrayer() ?: return
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, next.dayOffset)
        set(Calendar.HOUR_OF_DAY, next.minutes / 60)
        set(Calendar.MINUTE, next.minutes % 60)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    var diffSec = ((target.timeInMillis - now.timeInMillis) / 1000).coerceAtLeast(0)
    val h = diffSec / 3600; diffSec %= 3600
    val m = diffSec / 60
    val s = diffSec % 60
    val newText =
        String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    if (newText != state.lastCountdownText) {
        state.lastCountdownText = newText
        view.text = newText
        // Berdenyut sangat lembut tiap detik berganti.
        pulseView(view, AnimationLogic.countdownPulseScale())
    }
    state.countdownLabelView?.text =
        "menuju ${prayerNames[next.index]} pukul ${formatMinutes(next.minutes)}" +
            if (next.dayOffset == 1) " (besok)" else ""
}

/** Tampilkan/sembunyikan banner iqamah sesuai jeda yang sedang berjalan. */
internal fun MainActivity.updateIqamahBanner() {
    val banner = state.iqamahBanner ?: return
    val settings = AdhanSettings(this)
    val current = ScheduleLogic.currentIqamah(
        System.currentTimeMillis(), todayTimes(), settings.iqamahGapsMap()
    )
    if (current == null) {
        if (banner.visibility != View.GONE) banner.visibility = View.GONE
        return
    }
    val (idx, iqamahAt) = current
    val remainSec = ((iqamahAt - System.currentTimeMillis()) / 1000)
        .coerceAtLeast(0)
    val mm = remainSec / 60
    val ss = remainSec % 60
    state.iqamahBannerText?.text =
        "Iqamah ${prayerNames[idx]} dalam " +
            String.format(Locale.US, "%02d:%02d", mm, ss) +
            " — pukul ${formatMinutes(todayTimes()[idx] + settings.iqamahGap(idx))}"
    if (banner.visibility != View.VISIBLE) banner.visibility = View.VISIBLE
}
