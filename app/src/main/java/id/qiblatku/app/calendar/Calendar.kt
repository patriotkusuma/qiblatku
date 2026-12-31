package id.qiblatku.app.calendar

import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.time.LocalDate
import java.time.YearMonth
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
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
 * Kalender Masehi/Hijriah, penetapan, imsakiyah, Asmaul Husna.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Label tanggal Masehi singkat, mis. "Senin, 28 Des 2026". */
internal fun MainActivity.gregorianLabel(date: LocalDate): String {
    val days = listOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    )
    val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    return "${days[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} " +
        "${months[date.monthValue - 1]} ${date.year}"
}

internal fun MainActivity.gregorianMonthShort(date: LocalDate): String = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)[date.monthValue - 1]

/**
 * Kalender ganda Masehi & Hijriah (v1.0.1).
 *
 * Koreksi pengguna: kalender yang hanya Hijriah membuat orang
 * awam bingung. Sekarang Masehi adalah tampilan awal dan paling
 * menonjol, Hijriah menjadi pilihan kedua; setiap sel selalu
 * menampilkan kedua tanggal (utama besar, pasangan kecil),
 * kepala menyebut kedua kalender, dan ketuk tanggal memberi
 * rincian bahasa sederhana.
 */
internal fun MainActivity.buildHijriCalendar(): View {
    val today = LocalDate.now()
    val todayHijri = BelajarLogic.hijriOf(today)
    if (state.calGregorianYear == 0) {
        state.calGregorianYear = today.year
        state.calGregorianMonth = today.monthValue
    }
    if (state.hijriYear == 0) {
        state.hijriYear = todayHijri.year
        state.hijriMonth = todayHijri.month
    }
    val selected = state.calendarSelectedDate ?: today
    val days = if (state.calendarGregorianMode) {
        BelajarLogic.gregorianMonthDays(state.calGregorianYear, state.calGregorianMonth)
    } else {
        BelajarLogic.hijriMonthDays(state.hijriYear, state.hijriMonth)
    }
    val firstDate = days.first().date
    val lastDate = days.last().date
    val leadingBlanks = firstDate.dayOfWeek.value - 1
    val primaryTitle = if (state.calendarGregorianMode) {
        "${BelajarLogic.GREGORIAN_MONTHS[state.calGregorianMonth - 1]} " +
            "${state.calGregorianYear}"
    } else {
        "${BelajarLogic.HIJRI_MONTHS[state.hijriMonth - 1]} ${state.hijriYear} H"
    }
    val secondaryTitle = if (state.calendarGregorianMode) {
        "Bertepatan dengan " +
            BelajarLogic.hijriRangeLabel(firstDate, lastDate)
    } else {
        "Bertepatan dengan " +
            BelajarLogic.gregorianRangeLabel(firstDate, lastDate)
    }

    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Kalender") { goBackOr(Screen.BELAJAR) })
    col.addView(spacer(6))
    col.addView(text(
        "Hari ini ${BelajarLogic.gregorianFullLabel(today)}, " +
            "bertepatan dengan ${todayHijri.label()}. Tanggal " +
            "Hijriah hasil perhitungan dapat berbeda 1 hari " +
            "dari penetapan resmi.",
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(14))

    // Penetapan awal bulan Indonesia (v2.4.0): pilihan acuan,
    // kartu penetapan terdekat, imsakiyah, pengingat sidang
    // isbat. Kalender Masehi-Hijriah lama tetap di bawahnya.
    col.addView(buildPenetapanSection(today))
    col.addView(spacer(18))
    col.addView(sectionHeader(
        R.drawable.ic_calendar, "Kalender Masehi & Hijriah"
    ))
    col.addView(spacer(10))

    // Pilihan tampilan: Masehi (awal) | Hijriah, sama lebar.
    col.addView(segmentedRow(
        listOf("Masehi", "Hijriah"),
        if (state.calendarGregorianMode) 0 else 1
    ) { index ->
        state.calendarGregorianMode = index == 0
        showScreen(Screen.HIJRI_CALENDAR)
    })
    col.addView(spacer(12))

    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(14), dp(14), dp(14), dp(14))
    }
    // Kepala bulan: panah kiri | nama bulan di tengah | panah kanan
    val headRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    headRow.addView(
        navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
            shiftCalendarMonth(-1)
            showScreen(Screen.HIJRI_CALENDAR)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    val titleBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    titleBox.addView(text(primaryTitle, 17f, ink, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
    })
    titleBox.addView(text(secondaryTitle, 11.5f, muted).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    headRow.addView(
        titleBox,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    headRow.addView(
        navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
            shiftCalendarMonth(1)
            showScreen(Screen.HIJRI_CALENDAR)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    card.addView(headRow)
    card.addView(spacer(10))

    // Nama hari: 7 kolom sama lebar, Senin sebagai awal.
    val dayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val dayRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    for (name in dayNames) {
        dayRow.addView(
            text(name, 11.5f, muted, bold = true).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
    }
    card.addView(dayRow)
    card.addView(spacer(6))

    // Grid: angka besar tanggal utama, angka kecil pasangannya.
    val cells = mutableListOf<BelajarLogic.CalendarDay?>()
    repeat(leadingBlanks) { cells += null }
    cells += days
    while (cells.size % 7 != 0) cells += null
    for (rowCells in cells.chunked(7)) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (day in rowCells) {
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(dp(2), dp(2), dp(2), dp(2))
            row.addView(
                calendarDayCell(day, today, selected), lp
            )
        }
        card.addView(row)
    }
    card.addView(spacer(10))
    card.addView(text(
        if (state.calendarGregorianMode) {
            "Angka besar tanggal Masehi, angka kecil tanggal " +
                "Hijriah. Sel hijau tua: hari ini. Titik emas: " +
                "hari penting Islam. Sel hijau muda: Ayyamul " +
                "Bidh, puasa sunnah tanggal 13-15 Hijriah. " +
                "Ketuk tanggal untuk melihat rinciannya."
        } else {
            "Angka besar tanggal Hijriah, angka kecil tanggal " +
                "Masehi. Sel hijau tua: hari ini. Titik emas: " +
                "hari penting Islam. Sel hijau muda: Ayyamul " +
                "Bidh, puasa sunnah tanggal 13-15 Hijriah. " +
                "Ketuk tanggal untuk melihat rinciannya."
        },
        11.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(card)
    col.addView(spacer(14))

    // Rincian tanggal terpilih, bahasa sederhana.
    col.addView(calendarDetailCard(selected, today))
    col.addView(spacer(14))

    val important = days.filter { it.importantName != null }
    if (important.isNotEmpty()) {
        col.addView(sectionHeader(
            R.drawable.ic_star, "Hari penting bulan ini"
        ))
        col.addView(spacer(8))
        for (day in important) {
            col.addView(belajarMenuRow(
                R.drawable.ic_star, day.importantName.orEmpty(),
                "${BelajarLogic.gregorianFullLabel(day.date)} • " +
                    day.hijri.label(),
                "#FFF3D6", themed("#9A6B12")
            ) {
                state.calendarSelectedDate = day.date
                showScreen(Screen.HIJRI_CALENDAR)
            })
            col.addView(spacer(8))
        }
    }
    col.addView(actionButton(
        "Hari Ini", R.drawable.ic_calendar, tealBg, Color.WHITE
    ) {
        state.calGregorianYear = today.year
        state.calGregorianMonth = today.monthValue
        state.hijriYear = todayHijri.year
        state.hijriMonth = todayHijri.month
        state.calendarSelectedDate = today
        showScreen(Screen.HIJRI_CALENDAR)
    })
    return scroll
}

/** Geser bulan kalender sesuai mode tampilan yang aktif. */
internal fun MainActivity.shiftCalendarMonth(delta: Int) {
    if (state.calendarGregorianMode) {
        val ym = java.time.YearMonth.of(state.calGregorianYear, state.calGregorianMonth)
            .plusMonths(delta.toLong())
        state.calGregorianYear = ym.year
        state.calGregorianMonth = ym.monthValue
    } else {
        var month = state.hijriMonth + delta
        var year = state.hijriYear
        if (month < 1) {
            month = 12
            year -= 1
        } else if (month > 12) {
            month = 1
            year += 1
        }
        state.hijriMonth = month
        state.hijriYear = year
    }
}

/** Satu sel kalender ganda; ketuk untuk rincian tanggal. */
internal fun MainActivity.calendarDayCell(
    day: BelajarLogic.CalendarDay?,
    today: LocalDate,
    selected: LocalDate
): View {
    if (day == null) return View(this)
    val isToday = day.date == today
    val isSelected = day.date == selected
    val primary = if (state.calendarGregorianMode) {
        day.date.dayOfMonth
    } else {
        day.hijri.day
    }
    val secondary = if (state.calendarGregorianMode) {
        day.hijri.day
    } else {
        day.date.dayOfMonth
    }
    val cell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = roundedBg(
            when {
                isToday -> tealBg
                isSelected -> themed("#FFF3D6")
                day.isAyyamulBidh -> themed("#DFF3E4")
                else -> themed("#FBF3E2")
            }, 14f
        )
        setPadding(dp(2), dp(7), dp(2), dp(7))
        minimumHeight = dp(52)
        contentDescription =
            "${BelajarLogic.gregorianFullLabel(day.date)}, " +
                day.hijri.label() +
                (day.importantName?.let { ", $it" } ?: "") +
                if (isToday) ", hari ini" else ""
        isClickable = true
        isFocusable = true
        setOnClickListener {
            state.calendarSelectedDate = day.date
            showScreen(Screen.HIJRI_CALENDAR)
        }
    }
    cell.addView(text(
        primary.toString(), 15f,
        if (isToday) Color.WHITE else ink,
        bold = isToday || isSelected || day.importantName != null
    ).apply { gravity = Gravity.CENTER })
    cell.addView(text(
        secondary.toString(), 10f,
        if (isToday) themed("#CFE8D8") else muted
    ).apply { gravity = Gravity.CENTER })
    if (day.importantName != null) {
        val dot = View(this).apply {
            background = roundedBg(gold, 3f)
        }
        val dotLp = LinearLayout.LayoutParams(dp(6), dp(6))
        dotLp.setMargins(0, dp(3), 0, 0)
        cell.addView(dot, dotLp)
    }
    return cell
}

/** Kartu rincian satu tanggal: kedua kalender + keterangan. */
internal fun MainActivity.calendarDetailCard(date: LocalDate, today: LocalDate): View {
    val day = BelajarLogic.calendarDay(date)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#EAF4F2"), 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(text(
        if (date == today) "HARI INI" else "TANGGAL DIPILIH",
        11.5f, teal, bold = true
    ))
    card.addView(spacer(6))
    card.addView(text(
        BelajarLogic.gregorianFullLabel(date), 17f, ink, bold = true
    ))
    card.addView(spacer(2))
    card.addView(text(
        "Bertepatan dengan ${day.hijri.label()} " +
            "(kalender Islam).",
        13f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    val notes = mutableListOf<String>()
    day.importantName?.let { notes += "Hari penting: $it." }
    if (day.isAyyamulBidh) {
        notes += "Ayyamul Bidh: puasa sunnah tanggal 13-15 " +
            "Hijriah."
    }
    BelajarLogic.fastingReason(date)?.let {
        if (!day.isAyyamulBidh || it != "Ayyamul Bidh") {
            notes += "Puasa sunnah: $it."
        }
    }
    if (notes.isNotEmpty()) {
        card.addView(spacer(6))
        card.addView(text(notes.joinToString(" "), 13f, greenText).apply {
            setLineSpacing(0f, 1.35f)
        })
    }
    return card
}
