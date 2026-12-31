package id.qiblatku.app.prayer

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.util.Locale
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

// =====================================================================
// Layar Jadwal Bulanan (v0.3)
// =====================================================================

internal fun MainActivity.buildMonthly(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Jadwal Bulanan") { goBackOr(Screen.JADWAL) })
    col.addView(spacer(6))
    col.addView(locationHeader())
    col.addView(spacer(12))

    // Navigasi bulan: panah | label bulan | panah (simetris)
    val nav = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }
    nav.addView(
        navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
            state.monthlyMonth = state.monthlyMonth.minusMonths(1)
            showScreen(Screen.JADWAL_BULANAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    nav.addView(
        text(V03Logic.monthLabel(state.monthlyMonth), 17f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    nav.addView(
        navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
            state.monthlyMonth = state.monthlyMonth.plusMonths(1)
            showScreen(Screen.JADWAL_BULANAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    col.addView(nav)
    col.addView(spacer(12))

    val rows = V03Logic.monthSchedule(state.monthlyMonth) { date ->
        timesForDate(date)
    }
    col.addView(monthlyTable(rows))
    col.addView(spacer(14))

    // Tombol bagikan lebar penuh bertumpuk agar label tidak
    // terpotong pada layar 320dp.
    col.addView(actionButton(
        "Bagikan Gambar", R.drawable.ic_share, tealBg, Color.WHITE
    ) { shareMonthlyImage(rows) })
    col.addView(spacer(10))
    col.addView(actionButton(
        "Bagikan Teks", R.drawable.ic_notes,
        themed("#EAF4F2"), teal
    ) {
        shareText(
            V03Logic.monthScheduleText(
                state.monthlyMonth, locationTitle(), rows,
                PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())
            ),
            "Bagikan jadwal bulanan"
        )
    })
    col.addView(spacer(12))
    col.addView(text(
        "Metode: ${PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())}, " +
            "dihitung langsung di HP ini. " +
            "Gambar dibuat di perangkat, tanpa unggahan.",
        12f, muted
    ))
    return scroll
}

/** Tabel jadwal bulanan: tujuh kolom (tanggal + enam waktu). */
internal fun MainActivity.monthlyTable(rows: List<V03Logic.MonthRow>): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(8), dp(12), dp(8), dp(12))
    }
    val headers = listOf("Tgl", "Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")
    fun tableRow(
        values: List<String>, bold: Boolean, color: Int, bg: Int?,
        header: Boolean = false
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            if (bg != null) background = roundedBg(bg, 12f)
            setPadding(dp(2), dp(7), dp(2), dp(7))
        }
        for ((index, value) in values.withIndex()) {
            val weight = if (index == 0) 0.9f else 1f
            row.addView(
                text(
                    value,
                    (when {
                        header && compact -> 10f
                        compact -> 10.5f
                        else -> 12f
                    }) / PersonalizationSettings(this).fontScale
                        .coerceAtLeast(1f),
                    color, bold = bold
                ).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, weight
                )
            )
        }
        return row
    }
    card.addView(tableRow(headers, bold = true, color = teal, bg = null, header = true))
    val today = LocalDate.now()
    for (row in rows) {
        val isToday = row.date == today
        val dayLabel = "${row.date.dayOfMonth} " +
            V03Logic.DAY_SHORT[row.date.dayOfWeek.value - 1]
        val values = listOf(dayLabel) + row.times.map { formatMinutes(it) }
        card.addView(tableRow(
            values,
            bold = isToday,
            color = if (isToday) greenText else ink,
            bg = if (isToday) themed("#DFF3E4") else null
        ))
    }
    return card
}

/** Bagikan teks lewat pemilih aplikasi Android. */
internal fun MainActivity.shareText(content: String, chooserTitle: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, content)
    }
    startActivity(Intent.createChooser(intent, chooserTitle))
}

/** Gambar jadwal bulanan dibuat di perangkat lalu dibagikan. */
internal fun MainActivity.shareMonthlyImage(rows: List<V03Logic.MonthRow>) {
    try {
        val bitmap = drawMonthlyBitmap(rows)
        val dir = File(cacheDir, "shared").apply { mkdirs() }
        val fileName = "jadwal-${state.monthlyMonth.year}-" +
            String.format(Locale.US, "%02d", state.monthlyMonth.monthValue) + ".png"
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = ShareProvider.uriFor(fileName)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Bagikan jadwal bulanan"))
    } catch (e: Exception) {
        toast("Gagal membuat gambar jadwal. Coba Bagikan Teks.")
    }
}

internal fun MainActivity.drawMonthlyBitmap(rows: List<V03Logic.MonthRow>): Bitmap {
    val width = 1080
    val headerH = 250
    val rowH = 58
    val footerH = 90
    val height = headerH + rowH * (rows.size + 1) + footerH
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = Color.parseColor("#FBF3E2")
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

    // Kepala biru dengan judul, nama tempat, dan metode.
    paint.color = Color.parseColor("#1D5FA8")
    canvas.drawRoundRect(
        RectF(36f, 36f, width - 36f, headerH - 24f), 36f, 36f, paint
    )
    paint.color = Color.WHITE
    paint.typeface = Typeface.DEFAULT_BOLD
    paint.textSize = 52f
    canvas.drawText(
        "Jadwal Sholat ${V03Logic.monthLabel(state.monthlyMonth)}",
        72f, 118f, paint
    )
    paint.typeface = Typeface.DEFAULT
    paint.textSize = 36f
    paint.color = Color.parseColor("#E3F1FC")
    val place = if (locationTitle().length > 42) {
        locationTitle().take(42) + "..."
    } else {
        locationTitle()
    }
    canvas.drawText(place, 72f, 172f, paint)
    paint.textSize = 30f
    val methodText = "Metode " +
        PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive()) + " • Qiblatku"
    canvas.drawText(
        if (methodText.length > 58) methodText.take(58) + "..."
        else methodText,
        72f, 214f, paint
    )

    // Kolom: tanggal lebih sempit, enam waktu sama lebar.
    val left = 48f
    val dateColW = 150f
    val timeColW = (width - left * 2 - dateColW) / 6f
    fun colCenter(index: Int): Float =
        if (index == 0) left + dateColW / 2
        else left + dateColW + timeColW * (index - 0.5f)

    paint.textAlign = Paint.Align.CENTER
    var y = headerH + rowH * 0.68f
    paint.color = Color.parseColor("#0B6B74")
    paint.typeface = Typeface.DEFAULT_BOLD
    paint.textSize = 34f
    val headers = listOf(
        "Tgl", "Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya"
    )
    for ((index, header) in headers.withIndex()) {
        canvas.drawText(header, colCenter(index), y, paint)
    }

    val today = LocalDate.now()
    paint.textSize = 34f
    for ((rowIndex, row) in rows.withIndex()) {
        val top = headerH + rowH * (rowIndex + 1)
        val isToday = row.date == today
        if (isToday) {
            paint.color = Color.parseColor("#DFF3E4")
            canvas.drawRoundRect(
                RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                20f, 20f, paint
            )
        } else if (rowIndex % 2 == 1) {
            paint.color = Color.parseColor("#F6ECD8")
            canvas.drawRoundRect(
                RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                20f, 20f, paint
            )
        }
        paint.color = Color.parseColor(if (isToday) "#1F5C46" else "#2E2A23")
        paint.typeface =
            if (isToday) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val baseline = top + rowH * 0.68f
        val dayLabel = "${row.date.dayOfMonth} " +
            V03Logic.DAY_SHORT[row.date.dayOfWeek.value - 1]
        canvas.drawText(dayLabel, colCenter(0), baseline, paint)
        for ((index, minutes) in row.times.withIndex()) {
            canvas.drawText(
                formatMinutes(minutes), colCenter(index + 1), baseline, paint
            )
        }
    }

    paint.color = Color.parseColor("#665A46")
    paint.typeface = Typeface.DEFAULT
    paint.textSize = 28f
    canvas.drawText(
        "Qiblatku — Jadwal Sholat & Arah Kiblat",
        width / 2f, height - 36f, paint
    )
    return bitmap
}
