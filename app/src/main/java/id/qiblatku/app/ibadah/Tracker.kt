package id.qiblatku.app.ibadah

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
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
 * Do'a harian, dzikir/tasbih, catatan ibadah, tracker sholat dan kebiasaan.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Layar Tracker sholat (v0.2)
// =====================================================================

internal fun MainActivity.store(): TrackerStore =
    state.trackerStore ?: TrackerStore(this).also { state.trackerStore = it }

internal fun MainActivity.buildTracker(): View {
    val (scroll, col) = scrollColumn()
    val store = store()
    val today = LocalDate.now()
    if (state.trackerDate.isAfter(today)) state.trackerDate = today
    if (state.trackerMonth.isAfter(YearMonth.from(today))) state.trackerMonth = YearMonth.from(today)

    // Data setahun terakhir untuk streak/statistik + bulan kalender yang dibuka.
    val logs = store.logsBetween(today.minusDays(370), today).toMutableMap()
    logs.putAll(
        store.logsBetween(state.trackerMonth.atDay(1), state.trackerMonth.atEndOfMonth())
    )
    val todayStatuses = TrackerLogic.dayStatus(logs, today)
    val doneToday = TrackerLogic.doneCount(todayStatuses)
    val streak = TrackerLogic.streak(logs, today)
    val week = TrackerLogic.weeklyStats(logs, today)
    val month = TrackerLogic.monthlyStats(logs, today)

    col.addView(text("Tracker Sholat", 22f, ink, bold = true))
    col.addView(
        text(TrackerLogic.encouragement(doneToday, streak), 13f, muted)
    )
    col.addView(spacer(14))

    // --- Ringkasan: tiga kolom sama lebar ---
    val summary = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(10), dp(14), dp(10), dp(14))
    }
    fun summaryCell(iconRes: Int, value: String, label: String): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        cell.addView(
            icon(iconRes, 22, teal, label),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        cell.addView(spacer(4))
        cell.addView(text(value, 18f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        cell.addView(text(label, 11f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 2
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        return cell
    }
    summary.addView(
        summaryCell(R.drawable.ic_flame, "$streak hari", "Rentetan"),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    summary.addView(
        summaryCell(R.drawable.ic_calendar, "${week.percent}%", "7 hari"),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    summary.addView(
        summaryCell(R.drawable.ic_tracker, "${month.percent}%", "Bulan ini"),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    col.addView(summary)
    if (week.mostMissedPosition >= 0 && week.mostMissedCount > 0) {
        col.addView(spacer(8))
        col.addView(
            text(
                "Yang paling sering belum ditandai minggu ini: " +
                    "${TrackerLogic.POSITION_NAMES[week.mostMissedPosition]} " +
                    "(${week.mostMissedCount} kali). Tidak apa-apa, " +
                    "kita jaga pelan-pelan.",
                12f, muted
            )
        )
    }
    col.addView(spacer(16))

    // --- Kebiasaan ibadah (v1.4): target, ringkasan, pencapaian ---
    col.addView(buildHabitCard(store, logs, today, streak))
    col.addView(spacer(16))

    // --- Pemilih tanggal ---
    val dateCard = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }
    dateCard.addView(navArrowButton(R.drawable.ic_chevron_left, "Hari sebelumnya") {
        if (state.trackerDate.isAfter(today.minusDays(TrackerLogic.MAX_EDIT_DAYS_AGO))) {
            state.trackerDate = state.trackerDate.minusDays(1)
            state.trackerMonth = YearMonth.from(state.trackerDate)
            showScreen(Screen.TRACKER)
        } else {
            toast("Hanya 30 hari terakhir yang dapat diubah")
        }
    }, LinearLayout.LayoutParams(dp(44), dp(44)))
    val dateTexts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    dateTexts.addView(text(trackerDateLabel(state.trackerDate, today), 15.5f, ink, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }, LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ))
    val editedNote = when {
        state.trackerDate == today -> "Hari ini"
        state.trackerDate == today.minusDays(1) -> "Kemarin"
        store.hasAnyLog(state.trackerDate) -> "Sudah ditandai (dapat diubah)"
        else -> "Belum ada tanda"
    }
    dateTexts.addView(text(editedNote, 12f, muted).apply {
        gravity = Gravity.CENTER
        maxLines = 1
    }, LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ))
    dateCard.addView(
        dateTexts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    dateCard.addView(navArrowButton(R.drawable.ic_chevron_right, "Hari berikutnya") {
        if (state.trackerDate.isBefore(today)) {
            state.trackerDate = state.trackerDate.plusDays(1)
            state.trackerMonth = YearMonth.from(state.trackerDate)
            showScreen(Screen.TRACKER)
        }
    }, LinearLayout.LayoutParams(dp(44), dp(44)))
    col.addView(dateCard)
    col.addView(spacer(12))

    // --- Tandai lima sholat ---
    val editable = TrackerLogic.isEditable(state.trackerDate, today)
    val markCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    val dayStatuses = TrackerLogic.dayStatus(logs, state.trackerDate)
    val dayTimes = timesForDate(state.trackerDate)
    for (pos in 0..4) {
        val idx = state.obligatoryIdx[pos]
        if (pos > 0) markCard.addView(spacer(14))
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            iconCircle(state.prayerIcons[idx], 36, 19, themed("#EAF4F2"), teal),
            LinearLayout.LayoutParams(dp(36), dp(36))
        )
        val nameBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        nameBox.addView(text(prayerNames[idx], 15.5f, ink, bold = true).apply {
            maxLines = 1
        })
        nameBox.addView(text(formatMinutes(dayTimes[idx]), 12f, muted).apply {
            maxLines = 1
        })
        head.addView(
            nameBox,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        head.addView(text(
            TrackerLogic.STATUS_LABELS[dayStatuses[pos]], 12.5f,
            statusColor(dayStatuses[pos]), bold = true
        ).apply { maxLines = 1 })
        markCard.addView(head)
        markCard.addView(spacer(8))
        // Empat pilihan status sama lebar: Sudah | Jamaah | Qadha | Kosong
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val chipStatuses = listOf(
            TrackerLogic.STATUS_SUDAH, TrackerLogic.STATUS_BERJAMAAH,
            TrackerLogic.STATUS_QADHA, TrackerLogic.STATUS_KOSONG
        )
        for ((chipPos, status) in chipStatuses.withIndex()) {
            val selected = dayStatuses[pos] == status
            val chip = TextView(this).apply {
                text = TrackerLogic.STATUS_LABELS[status]
                textSize = 12.5f
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else muted)
                background = roundedBg(
                    if (selected) statusBgColor(status)
                    else themed("#F4EBD8"),
                    13f
                )
                contentDescription =
                    "Tandai ${prayerNames[idx]}: ${TrackerLogic.STATUS_LABELS[status]}"
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (!editable) {
                        toast("Tanggal ini sudah lewat 30 hari, tidak dapat diubah")
                    } else if (dayStatuses[pos] != status) {
                        store.setStatus(state.trackerDate, pos, status)
                        state.pendingTrackerPopPos = pos
                        showScreen(Screen.TRACKER)
                    }
                }
            }
            val lp = LinearLayout.LayoutParams(0, dp(44), 1f)
            when (chipPos) {
                0 -> lp.setMargins(0, 0, dp(3), 0)
                chipStatuses.lastIndex -> lp.setMargins(dp(3), 0, 0, 0)
                else -> lp.setMargins(dp(3), 0, dp(3), 0)
            }
            chipRow.addView(chip, lp)
            // Centang/status yang baru dipilih muncul membesar.
            if (selected && pos == state.pendingTrackerPopPos) {
                popIn(chip)
            }
        }
        markCard.addView(chipRow)
    }
    col.addView(markCard)
    state.pendingTrackerPopPos = -1
    col.addView(spacer(16))

    // --- Kalender bulanan ---
    col.addView(buildTrackerCalendar(logs, today))
    col.addView(spacer(16))

    // --- Catatan qadha ---
    val qadhaCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    qadhaCard.addView(sectionHeader(R.drawable.ic_notes, "Catatan qadha"))
    qadhaCard.addView(spacer(4))
    qadhaCard.addView(
        text(
            "Jumlah sholat yang ingin kamu qadha. Menandai status " +
                "Qadha di atas mengurangi catatan ini satu.",
            12f, muted
        )
    )
    qadhaCard.addView(spacer(6))
    val debts = store.allQadhaDebts()
    for (pos in 0..4) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
        }
        row.addView(
            text(TrackerLogic.POSITION_NAMES[pos], 15f, ink).apply { maxLines = 1 },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(stepperButton("-1", "Kurangi qadha ${TrackerLogic.POSITION_NAMES[pos]}") {
            store.setQadhaDebt(pos, debts[pos] - 1)
            showScreen(Screen.TRACKER)
        }, LinearLayout.LayoutParams(dp(48), dp(44)))
        row.addView(
            text("${debts[pos]}", 16f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            },
            LinearLayout.LayoutParams(dp(44), ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        row.addView(stepperButton("+1", "Tambah qadha ${TrackerLogic.POSITION_NAMES[pos]}") {
            store.setQadhaDebt(pos, debts[pos] + 1)
            showScreen(Screen.TRACKER)
        }, LinearLayout.LayoutParams(dp(48), dp(44)))
        qadhaCard.addView(row)
    }
    col.addView(qadhaCard)
    col.addView(spacer(16))

    // --- Pengingat lembut + catatan privasi ---
    val settings = AdhanSettings(this)
    val reminderCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(10), dp(16), dp(14))
    }
    reminderCard.addView(
        switchRow(
            "Ingatkan menandai sholat malam hari",
            settings.trackerReminderEnabled
        ) { on ->
            settings.trackerReminderEnabled = on
            ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.TRACKER)
        }
    )
    if (settings.trackerReminderEnabled) {
        val timeLabels = listOf("20.00", "21.00", "21.30")
        val timeValues = listOf(20 * 60, 21 * 60, 21 * 60 + 30)
        val selectedLabel = timeLabels[
            timeValues.indexOf(settings.trackerReminderMinutes)
                .coerceAtLeast(0)
        ]
        reminderCard.addView(mosqueChipRow(
            timeLabels, selectedLabel
        ) { label ->
            settings.trackerReminderMinutes =
                timeValues[timeLabels.indexOf(label)]
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.TRACKER)
        })
        reminderCard.addView(spacer(6))
    }
    reminderCard.addView(
        switchRow(
            "Ingatkan catatan qadha tiap Minggu",
            settings.qadhaReminderEnabled
        ) { on ->
            settings.qadhaReminderEnabled = on
            ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
        }
    )
    reminderCard.addView(
        text(
            "Catatan tracker tersimpan hanya di HP ini, tidak dikirim " +
                "ke mana pun. Hari lampau dapat diubah sampai 30 hari.",
            12f, muted
        )
    )
    col.addView(reminderCard)
    return scroll
}

/** Latar status terpilih (teks putih di atasnya >= 4.5:1). */
internal fun MainActivity.statusBgColor(status: Int): Int = Color.parseColor(
    when (status) {
        TrackerLogic.STATUS_SUDAH -> "#1F7A44"
        TrackerLogic.STATUS_BERJAMAAH -> "#0B6B74"
        TrackerLogic.STATUS_QADHA -> "#8A5A00"
        else -> "#6B6152"
    }
)

internal fun MainActivity.statusColor(status: Int): Int = when (status) {
    TrackerLogic.STATUS_SUDAH -> themed("#2E9E5B")
    TrackerLogic.STATUS_BERJAMAAH -> teal
    TrackerLogic.STATUS_QADHA -> themed("#C98A1B")
    else -> themed("#9A8F7A")
}

internal fun MainActivity.trackerDateLabel(date: LocalDate, today: LocalDate): String {
    val days = listOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    )
    val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    val base = "${days[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} " +
        "${months[date.monthValue - 1]} ${date.year}"
    return if (date == today) "$base (hari ini)" else base
}

/** Jadwal sholat untuk tanggal tertentu (inti Rust, lokasi aktif). */
internal fun MainActivity.timesForDate(date: LocalDate): IntArray {
    val zone = java.time.ZoneId.systemDefault()
    val offsetHours = zone.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
    return RustBridge.prayerTimesCalc(
        date.year, date.monthValue, date.dayOfMonth, state.lat, state.lng, offsetHours,
        PersonalizationSettings(this)
            .params(RamadanSettings(this).isActive(date))
    )
}

internal fun MainActivity.habitTarget(): HabitLogic.WeeklyTarget {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    return HabitLogic.WeeklyTarget(
        completeDays = prefs.getInt("habit_target_complete", 5),
        jamaahCount = prefs.getInt("habit_target_jamaah", 7),
        dzikirDays = prefs.getInt("habit_target_dzikir", 5)
    )
}

internal fun MainActivity.buildHabitCard(
    store: TrackerStore,
    logs: Map<LocalDate, IntArray>,
    today: LocalDate,
    streak: Int
): View {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    val target = habitTarget()
    val weekFrom = HabitLogic.weekStart(today)
    val monthFrom = today.withDayOfMonth(1)
    fun dzikirMap(from: LocalDate): Map<LocalDate, Int> {
        val map = mutableMapOf<LocalDate, Int>()
        var cursor = from
        while (!cursor.isAfter(today)) {
            val total = store.dzikirDayTotal(cursor)
            if (total > 0) map[cursor] = total
            cursor = cursor.plusDays(1)
        }
        return map
    }
    val weekSummary = HabitLogic.summarize(
        logs, dzikirMap(weekFrom), store.notes().size,
        store.ramadanBetween(weekFrom, today),
        weekFrom, weekFrom.plusDays(6), today
    )
    val monthSummary = HabitLogic.summarize(
        logs, dzikirMap(monthFrom), store.notes().size,
        store.ramadanBetween(monthFrom, today),
        monthFrom, today, today
    )
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(sectionHeader(R.drawable.ic_flame, "Kebiasaan pekan ini"))
    card.addView(spacer(6))
    card.addView(text(
        "Sholat tercatat ${weekSummary.donePrayers} dari " +
            "${weekSummary.totalPrayers} (${weekSummary.percent}%) • " +
            "Hari lengkap ${weekSummary.completeDays} • " +
            "Berjamaah ${weekSummary.jamaahCount} kali",
        13.5f, ink
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(4))
    card.addView(text(
        "Dzikir ${weekSummary.dzikirTotal} hitungan dalam " +
            "${weekSummary.dzikirDays} hari • Bulan ini " +
            "${monthSummary.percent}% tercatat" +
            if (monthSummary.fastDays > 0 ||
                monthSummary.tarawihDays > 0
            ) {
                " • Puasa ${monthSummary.fastDays} hari, " +
                    "tarawih ${monthSummary.tarawihDays} malam"
            } else {
                ""
            },
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(10))
    card.addView(hafalanProgressBar(weekSummary.percent))
    val targetLines = HabitLogic.targetLines(weekSummary, target)
    if (targetLines.isNotEmpty()) {
        card.addView(spacer(8))
        for (line in targetLines) {
            card.addView(text(line, 13f, teal, bold = true))
            card.addView(spacer(2))
        }
    } else {
        card.addView(spacer(8))
        card.addView(text(
            "Target mingguan sedang mati. Nyalakan bila ingin " +
                "punya sasaran kecil yang menyemangati.",
            12.5f, muted
        ))
    }
    val showAchievements =
        prefs.getBoolean("habit_show_achievements", true)
    if (showAchievements) {
        val totalComplete = logs.values.count {
            TrackerLogic.isComplete(it)
        }
        val totalJamaah = logs.values.sumOf { statuses ->
            statuses.count { it == TrackerLogic.STATUS_BERJAMAAH }
        }
        val achievements = HabitLogic.achievements(
            streak, totalComplete, totalJamaah, weekSummary, target
        )
        if (achievements.isNotEmpty()) {
            card.addView(spacer(8))
            val achievementRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val star = icon(
                R.drawable.ic_star, 20, themed("#C98A1B"),
                "Pencapaian"
            )
            achievementRow.addView(
                star, LinearLayout.LayoutParams(dp(20), dp(20))
            )
            achievementRow.addView(
                View(this), LinearLayout.LayoutParams(dp(8), 1)
            )
            achievementRow.addView(text(
                achievements.joinToString(" • "),
                12.5f, themed("#8A5A00"), bold = true
            ).apply { setLineSpacing(0f, 1.35f) },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                ))
            card.addView(achievementRow)
            // Bintang capaian muncul kecil membesar.
            popIn(star, 180L)
        }
    }
    card.addView(spacer(10))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val targetBtn = compactActionButton(
        "Atur target", R.drawable.ic_edit
    ) { showHabitTargetDialog() }
    val shareBtn = compactActionButton(
        "Bagikan ringkasan", R.drawable.ic_share
    ) {
        shareText(
            HabitLogic.shareText(
                "pekan ini", weekSummary, target, streak
            ),
            "Bagikan ringkasan ibadah"
        )
    }
    val hlp1 = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    hlp1.setMargins(0, 0, dp(4), 0)
    val hlp2 = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    hlp2.setMargins(dp(4), 0, 0, 0)
    row.addView(targetBtn, hlp1)
    row.addView(shareBtn, hlp2)
    card.addView(row)
    card.addView(spacer(8))
    card.addView(compactActionButton(
        "Bagikan sebagai gambar", R.drawable.ic_share
    ) {
        shareHabitImage(weekSummary, target, streak)
    })
    card.addView(switchRow(
        "Tampilkan pencapaian", showAchievements
    ) { on ->
        prefs.edit().putBoolean("habit_show_achievements", on).apply()
        showScreen(Screen.TRACKER)
    })
    return card
}

internal fun MainActivity.showHabitTargetDialog() {
    val current = habitTarget()
    var complete = current.completeDays
    var jamaah = current.jamaahCount
    var dzikir = current.dzikirDays
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(4))
    }
    fun stepperRow(
        label: String, value: () -> Int, max: Int,
        onChange: (Int) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
        }
        row.addView(
            text(label, 14f, ink),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val valueText = text("${value()}", 16f, ink, bold = true)
            .apply { gravity = Gravity.CENTER }
        row.addView(stepperButton("-", "Kurangi $label") {
            onChange((value() - 1).coerceAtLeast(0))
            valueText.text = "${value()}"
        }, LinearLayout.LayoutParams(dp(48), dp(44)))
        row.addView(
            valueText,
            LinearLayout.LayoutParams(
                dp(44), ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        row.addView(stepperButton("+", "Tambah $label") {
            onChange((value() + 1).coerceAtMost(max))
            valueText.text = "${value()}"
        }, LinearLayout.LayoutParams(dp(48), dp(44)))
        return row
    }
    layout.addView(text(
        "Sasaran kecil pilihanmu sendiri untuk satu pekan " +
            "(Senin sampai Minggu). Isi 0 untuk mematikan.",
        12.5f, muted
    ))
    layout.addView(spacer(8))
    layout.addView(stepperRow(
        "Hari lima waktu lengkap", { complete }, 7
    ) { complete = it })
    layout.addView(stepperRow(
        "Sholat berjamaah (kali)", { jamaah }, 35
    ) { jamaah = it })
    layout.addView(stepperRow(
        "Hari berdzikir", { dzikir }, 7
    ) { dzikir = it })
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Target mingguan"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit()
                .putInt("habit_target_complete", complete)
                .putInt("habit_target_jamaah", jamaah)
                .putInt("habit_target_dzikir", dzikir)
                .apply()
            showScreen(Screen.TRACKER)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.shareHabitImage(
    summary: HabitLogic.Summary,
    target: HabitLogic.WeeklyTarget,
    streak: Int
) {
    try {
        val lines = HabitLogic.shareText(
            "pekan ini", summary, target, streak
        ).lines()
        val width = 1080
        val height = 320 + lines.size * 64
        val bitmap = Bitmap.createBitmap(
            width, height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.parseColor("#FBF3E2")
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.color = Color.parseColor("#0B6B74")
        canvas.drawRoundRect(
            RectF(36f, 36f, width - 36f, 220f), 36f, 36f, paint
        )
        paint.color = Color.WHITE
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 54f
        canvas.drawText("Ringkasan Ibadah", 72f, 128f, paint)
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 36f
        paint.color = Color.parseColor("#CFE8D8")
        canvas.drawText("Pekan ini • Qiblatku", 72f, 184f, paint)
        paint.color = Color.parseColor("#2E2A23")
        paint.textSize = 38f
        var y = 310f
        for (line in lines.drop(1)) {
            canvas.drawText(line, 72f, y, paint)
            y += 64f
        }
        val dir = File(cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "ringkasan-ibadah.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, ShareProvider.uriFor(file.name))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Bagikan ringkasan ibadah"))
    } catch (_: Exception) {
        toast("Gagal membuat gambar. Coba Bagikan ringkasan.")
    }
}

/** Kalender satu bulan: tujuh kolom sama lebar, Senin sebagai awal. */
internal fun MainActivity.buildTrackerCalendar(
    logs: Map<LocalDate, IntArray>, today: LocalDate
): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(12), dp(14), dp(12), dp(14))
    }
    val months = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
        state.trackerMonth = state.trackerMonth.minusMonths(1)
        showScreen(Screen.TRACKER)
    }, LinearLayout.LayoutParams(dp(44), dp(44)))
    head.addView(
        text(
            "${months[state.trackerMonth.monthValue - 1]} ${state.trackerMonth.year}",
            16f, ink, bold = true
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    head.addView(navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
        if (state.trackerMonth.isBefore(YearMonth.from(today))) {
            state.trackerMonth = state.trackerMonth.plusMonths(1)
            showScreen(Screen.TRACKER)
        }
    }, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(head)
    card.addView(spacer(8))

    val weekdayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    for (label in listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")) {
        weekdayRow.addView(
            text(label, 11f, muted, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
    }
    card.addView(weekdayRow)
    card.addView(spacer(4))

    val firstDay = state.trackerMonth.atDay(1)
    val leadingBlanks = firstDay.dayOfWeek.value - 1 // Senin = 1
    val daysInMonth = state.trackerMonth.lengthOfMonth()
    val totalCells = leadingBlanks + daysInMonth
    val weeks = (totalCells + 6) / 7
    for (week in 0 until weeks) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (dow in 0..6) {
            val cellIndex = week * 7 + dow
            val dayOfMonth = cellIndex - leadingBlanks + 1
            val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
            lp.setMargins(dp(2), dp(2), dp(2), dp(2))
            if (dayOfMonth !in 1..daysInMonth) {
                row.addView(View(this), lp)
                continue
            }
            val date = state.trackerMonth.atDay(dayOfMonth)
            val done = TrackerLogic.doneCount(TrackerLogic.dayStatus(logs, date))
            val isToday = date == today
            val isSelected = date == state.trackerDate
            val isFuture = date.isAfter(today)
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = when {
                    isSelected -> roundedBg(tealBg, 12f)
                    done == 5 -> roundedBg(themed("#DFF3E4"), 12f)
                    isToday -> GradientDrawable().apply {
                        setColor(Color.TRANSPARENT)
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(2), teal)
                    }
                    else -> null
                }
                contentDescription =
                    "${trackerDateLabel(date, today)}: $done dari 5 ditandai"
                if (!isFuture) {
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        state.trackerDate = date
                        showScreen(Screen.TRACKER)
                    }
                }
            }
            val dayColor = when {
                isSelected -> Color.WHITE
                isFuture -> themed("#C9BFA9")
                else -> ink
            }
            cell.addView(text("$dayOfMonth", 13.5f, dayColor, bold = isToday || done == 5).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            cell.addView(text(
                if (isFuture) "" else "$done/5", 10f,
                if (isSelected) Color.WHITE else muted
            ).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            row.addView(cell, lp)
        }
        card.addView(row)
    }
    card.addView(spacer(6))
    card.addView(
        text(
            "Ketuk tanggal untuk melihat/mengubah tanda (30 hari terakhir).",
            11.5f, muted
        ).apply { gravity = Gravity.CENTER }
    )
    return card
}
