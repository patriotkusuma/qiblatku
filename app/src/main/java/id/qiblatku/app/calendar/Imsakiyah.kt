package id.qiblatku.app.calendar

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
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

// =====================================================================
// Kalender penetapan Indonesia & imsakiyah (v2.4.0)
// =====================================================================

/** Chip label jujur: hijau "Resmi", emas "Perkiraan". */
internal fun MainActivity.resmiChip(entry: PenetapanLogic.Penetapan): View =
    text(entry.labelResmi(), 11.5f,
        if (entry.resmi) Color.WHITE else onGold, bold = true
    ).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        background = roundedBg(
            if (entry.resmi) darkGreen else gold, 12f
        )
        setPadding(dp(10), dp(5), dp(10), dp(5))
        contentDescription = "Label ${entry.labelResmi()}"
    }

/** Satu kartu penetapan terdekat: judul, tanggal, label, sumber. */
internal fun MainActivity.penetapanCard(entry: PenetapanLogic.Penetapan): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        minimumHeight = dp(104)
        contentDescription = "${entry.judul()}, " +
            "${BelajarLogic.gregorianFullLabel(entry.date)}, " +
            "${entry.labelResmi()}. Sumber: ${entry.sumber}"
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val iconRes = when (entry.jenis) {
        JenisPenetapan.RAMADHAN -> R.drawable.ic_moon_star
        JenisPenetapan.SYAWAL -> R.drawable.ic_star
        JenisPenetapan.DZULHIJJAH -> R.drawable.ic_mosque
    }
    head.addView(
        iconCircle(iconRes, 40, 20, themed("#DFF3E4"), greenText),
        LinearLayout.LayoutParams(dp(40), dp(40))
    )
    val titles = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(8), 0)
    }
    titles.addView(text(entry.judul(), 15f, ink, bold = true).apply {
        // Dua baris agar "Awal Ramadhan 1448 H" tidak terpotong
        // chip label pada layar 320dp.
        maxLines = 2
        setLineSpacing(0f, 1.15f)
    })
    titles.addView(text(
        BelajarLogic.gregorianFullLabel(entry.date), 13f, muted
    ).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END })
    head.addView(
        titles,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    head.addView(resmiChip(entry))
    card.addView(head)
    card.addView(spacer(6))
    card.addView(text("Sumber: ${entry.sumber}.", 11.5f, muted).apply {
        setLineSpacing(0f, 1.35f)
    })
    return card
}

/**
 * Bagian penetapan di layar Kalender: pilihan acuan ringkas,
 * tiga kartu penetapan terdekat, tombol imsakiyah, dan saklar
 * pengingat sidang isbat pemerintah.
 */
internal fun MainActivity.buildPenetapanSection(today: LocalDate): View {
    val settings = PenetapanSettings(this)
    val acuan = settings.acuan
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    box.addView(sectionHeader(
        R.drawable.ic_moon_star, "Penetapan awal bulan"
    ))
    box.addView(spacer(6))
    box.addView(text(
        "Pilih acuan tanggal Ramadhan, Idulfitri, dan Dzulhijjah. " +
            "Pilihan ini juga dipakai mode Ramadhan dan imsakiyah.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    box.addView(spacer(10))
    box.addView(segmentedRow(
        AcuanKalender.entries.map { it.label },
        AcuanKalender.entries.indexOf(acuan),
        // "Muhammadiyah" harus muat utuh pada 320dp.
        labelSize = 12f
    ) { index ->
        settings.acuan = AcuanKalender.entries[index]
        // Awal/akhir mode Ramadhan dapat bergeser mengikuti acuan.
        AdhanScheduler.scheduleAll(this)
        PrayerWidgets.updateAll(this)
        showScreen(Screen.HIJRI_CALENDAR)
    })
    box.addView(spacer(8))
    box.addView(text(
        when (acuan) {
            AcuanKalender.PEMERINTAH ->
                "Mengikuti hasil sidang isbat Kementerian Agama. " +
                    "Tanggal yang belum ditetapkan berlabel Perkiraan " +
                    "sampai hasil sidang diumumkan."
            AcuanKalender.KHGT ->
                "Mengikuti Kalender Hijriah Global Tunggal " +
                    "Muhammadiyah, yang ditetapkan jauh hari."
            AcuanKalender.PERKIRAAN ->
                "Perhitungan kalender Hijriah di aplikasi. Dapat " +
                    "berbeda 1 hari dari penetapan resmi."
        },
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    box.addView(spacer(12))
    for ((index, entry) in
        PenetapanLogic.nearestAll(acuan, today).withIndex()) {
        if (index > 0) box.addView(spacer(8))
        box.addView(penetapanCard(entry))
    }
    box.addView(spacer(12))
    val period = PenetapanLogic.ramadanForImsakiyah(acuan, today)
    box.addView(actionButton(
        "Imsakiyah Ramadhan ${period.entry.hijriYear} H",
        R.drawable.ic_calendar, tealBg, Color.WHITE
    ) { showScreen(Screen.IMSAKIYAH) })
    box.addView(spacer(12))

    // Pengingat sidang isbat pemerintah.
    val reminderCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(8), dp(14), dp(12))
    }
    reminderCard.addView(switchRow(
        "Pengingat sidang isbat", settings.isbatReminderEnabled
    ) { on ->
        settings.isbatReminderEnabled = on
        if (on) ensureNotificationPermission()
        AdhanScheduler.scheduleAll(this)
        toast(
            if (on) "Pengingat sidang isbat aktif"
            else "Pengingat sidang isbat mati"
        )
        showScreen(Screen.HIJRI_CALENDAR)
    })
    val next = PenetapanLogic.nextIsbatReminder(
        System.currentTimeMillis()
    )
    reminderCard.addView(text(
        if (next != null) {
            "Kami ingatkan pukul 19.30, sehari sebelum perkiraan " +
                "sidang isbat pemerintah. Berikutnya " +
                "${BelajarLogic.gregorianFullLabel(
                    next.sidangPerkiraan.minusDays(1)
                )} untuk ${next.entry.judul()}."
        } else {
            "Belum ada perkiraan sidang isbat berikutnya dalam " +
                "paket data ini."
        },
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    box.addView(reminderCard)
    box.addView(spacer(10))
    box.addView(text(
        PenetapanLogic.paketLabel() +
            " Label Resmi hanya dipakai setelah penetapan terbit.",
        11.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return box
}

/**
 * Layar imsakiyah sebulan Ramadhan terdekat menurut acuan
 * pilihan, untuk lokasi aktif: tanggal, imsak, Subuh, berbuka.
 * Dapat dibagikan sebagai teks dan gambar yang terbaca dicetak
 * hitam-putih.
 */
internal fun MainActivity.buildImsakiyah(): View {
    val (scroll, col) = scrollColumn()
    val today = LocalDate.now()
    val acuan = PenetapanSettings(this).acuan
    val ramadan = RamadanSettings(this)
    val period = PenetapanLogic.ramadanForImsakiyah(acuan, today)
    val entry = period.entry
    val rows = PenetapanLogic.imsakiyahRows(
        period, ramadan.imsakOffset
    ) { date -> timesForDate(date) }

    col.addView(screenHeader("Imsakiyah") {
        goBackOr(Screen.HIJRI_CALENDAR)
    })
    col.addView(spacer(12))

    // Ringkasan: bulan, tempat, awal Ramadhan + label + sumber.
    val summary = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#DFF3E4"), 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        text(
            "Ramadhan ${entry.hijriYear} H", 18f, ink, bold = true
        ).apply { maxLines = 1 },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    head.addView(resmiChip(entry))
    summary.addView(head)
    summary.addView(spacer(4))
    summary.addView(text(locationTitle(), 13.5f, greenText, bold = true))
    summary.addView(spacer(2))
    summary.addView(text(
        "Awal Ramadhan ${BelajarLogic.gregorianFullLabel(entry.date)} " +
            "menurut acuan ${acuan.label}.",
        13f, ink
    ).apply { setLineSpacing(0f, 1.35f) })
    summary.addView(spacer(2))
    summary.addView(text(
        "Sumber: ${entry.sumber}. ${PenetapanLogic.paketLabel()}",
        11.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    if (!entry.resmi) {
        summary.addView(spacer(6))
        summary.addView(text(
            "Awal Ramadhan masih perkiraan dan dapat berubah " +
                "1 hari mengikuti penetapan resmi.",
            12.5f, themed("#9A6B12"), bold = true
        ).apply { setLineSpacing(0f, 1.35f) })
    }
    col.addView(summary)
    col.addView(spacer(14))

    // Tabel sebulan: lima kolom simetris.
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(10), dp(12), dp(10), dp(12))
    }
    fun tableRow(
        values: List<String>, bold: Boolean, color: Int, bg: Int?
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            if (bg != null) background = roundedBg(bg, 12f)
            setPadding(dp(2), dp(7), dp(2), dp(7))
        }
        val weights = listOf(0.55f, 1.45f, 0.85f, 0.85f, 0.95f)
        for ((index, value) in values.withIndex()) {
            row.addView(
                text(
                    value,
                    (if (compact) 11f else 12.5f) /
                        PersonalizationSettings(this).fontScale
                            .coerceAtLeast(1f),
                    color, bold = bold
                ).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT,
                    weights[index]
                )
            )
        }
        return row
    }
    card.addView(tableRow(
        listOf("Hari", "Tanggal", "Imsak", "Subuh", "Berbuka"),
        bold = true, color = teal, bg = null
    ))
    val dayShort = listOf(
        "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    )
    val monthShort = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    for (row in rows) {
        val isToday = row.date == today
        card.addView(tableRow(
            listOf(
                row.dayIndex.toString(),
                "${dayShort[row.date.dayOfWeek.value - 1]}, " +
                    "${row.date.dayOfMonth} " +
                    monthShort[row.date.monthValue - 1],
                formatMinutes(row.imsakMinutes),
                formatMinutes(row.subuhMinutes),
                formatMinutes(row.berbukaMinutes)
            ),
            bold = isToday,
            color = if (isToday) greenText else ink,
            bg = if (isToday) themed("#DFF3E4") else null
        ))
    }
    col.addView(card)
    col.addView(spacer(14))
    col.addView(actionButton(
        "Bagikan Gambar", R.drawable.ic_share, tealBg, Color.WHITE
    ) { shareImsakiyahImage(period, rows) })
    col.addView(spacer(10))
    col.addView(actionButton(
        "Bagikan Teks", R.drawable.ic_notes,
        themed("#EAF4F2"), teal
    ) {
        shareText(
            PenetapanLogic.imsakiyahText(period, locationTitle(), rows),
            "Bagikan imsakiyah"
        )
    })
    col.addView(spacer(12))
    col.addView(text(
        "Jam untuk ${locationTitle()}. Imsak adalah Subuh " +
            "dikurangi ${ramadan.imsakOffset} menit sesuai " +
            "pengaturan Ramadhan. Gambar dibuat di perangkat " +
            "dengan warna hitam-putih agar terbaca saat dicetak.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return scroll
}

/** Bagikan gambar imsakiyah hitam-putih dari cache aplikasi. */
internal fun MainActivity.shareImsakiyahImage(
    period: PenetapanLogic.RamadanPeriod,
    rows: List<PenetapanLogic.ImsakRow>
) {
    try {
        val bitmap = drawImsakiyahBitmap(period, rows)
        val dir = File(cacheDir, "shared").apply { mkdirs() }
        val fileName = "imsakiyah-${period.entry.hijriYear}.png"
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
        startActivity(Intent.createChooser(intent, "Bagikan imsakiyah"))
    } catch (e: Exception) {
        toast("Gagal membuat gambar imsakiyah. Coba Bagikan Teks.")
    }
}

/**
 * Gambar imsakiyah hitam di atas putih (terbaca dicetak
 * hitam-putih): kepala gelap, baris bergantian abu sangat muda,
 * teks selalu hitam.
 */
internal fun MainActivity.drawImsakiyahBitmap(
    period: PenetapanLogic.RamadanPeriod,
    rows: List<PenetapanLogic.ImsakRow>
): Bitmap {
    val entry = period.entry
    val width = 1080
    val headerH = 330
    val rowH = 58
    val footerH = 90
    val height = headerH + rowH * (rows.size + 1) + footerH
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val black = Color.parseColor("#1A1A1A")

    paint.color = Color.WHITE
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

    // Kepala gelap: judul, tempat, awal + label, sumber.
    paint.color = black
    canvas.drawRoundRect(
        RectF(36f, 36f, width - 36f, headerH - 24f), 36f, 36f, paint
    )
    paint.color = Color.WHITE
    paint.typeface = Typeface.DEFAULT_BOLD
    paint.textSize = 54f
    canvas.drawText(
        "Imsakiyah Ramadhan ${entry.hijriYear} H", 72f, 116f, paint
    )
    paint.typeface = Typeface.DEFAULT
    paint.textSize = 38f
    val place = locationTitle().let {
        if (it.length > 40) it.take(40) + "..." else it
    }
    canvas.drawText(place, 72f, 172f, paint)
    paint.textSize = 34f
    canvas.drawText(
        "Awal Ramadhan " +
            BelajarLogic.gregorianFullLabel(entry.date) +
            " (${entry.labelResmi()})",
        72f, 224f, paint
    )
    paint.textSize = 28f
    paint.color = Color.parseColor("#D9D9D9")
    val sumber = "Acuan ${entry.acuan.label} - ${entry.sumber}"
    canvas.drawText(
        if (sumber.length > 62) sumber.take(62) + "..." else sumber,
        72f, 270f, paint
    )

    // Kolom: hari sempit, tanggal lebar, tiga jam sama lebar.
    val left = 48f
    val colWidths = listOf(110f, 330f, 180f, 180f, 184f)
    fun colCenter(index: Int): Float =
        left + colWidths.take(index).sum() + colWidths[index] / 2

    paint.textAlign = Paint.Align.CENTER
    var y = headerH + rowH * 0.68f
    paint.color = black
    paint.typeface = Typeface.DEFAULT_BOLD
    paint.textSize = 34f
    val headers = listOf("Hari", "Tanggal", "Imsak", "Subuh", "Berbuka")
    for ((index, header) in headers.withIndex()) {
        canvas.drawText(header, colCenter(index), y, paint)
    }
    // Garis bawah kepala tabel.
    paint.strokeWidth = 3f
    canvas.drawLine(
        36f, headerH + rowH - 6f, width - 36f,
        headerH + rowH - 6f, paint
    )

    val today = LocalDate.now()
    val dayShort = listOf(
        "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    )
    val monthShort = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November",
        "Desember"
    )
    paint.textSize = 34f
    for ((rowIndex, row) in rows.withIndex()) {
        val top = headerH + rowH * (rowIndex + 1)
        val isToday = row.date == today
        if (isToday || rowIndex % 2 == 1) {
            paint.color = Color.parseColor(
                if (isToday) "#D9D9D9" else "#F0F0F0"
            )
            canvas.drawRoundRect(
                RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                20f, 20f, paint
            )
        }
        paint.color = black
        paint.typeface =
            if (isToday) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val baseline = top + rowH * 0.68f
        val values = listOf(
            row.dayIndex.toString(),
            "${dayShort[row.date.dayOfWeek.value - 1]}, " +
                "${row.date.dayOfMonth} " +
                monthShort[row.date.monthValue - 1],
            formatMinutes(row.imsakMinutes),
            formatMinutes(row.subuhMinutes),
            formatMinutes(row.berbukaMinutes)
        )
        for ((index, value) in values.withIndex()) {
            canvas.drawText(value, colCenter(index), baseline, paint)
        }
    }

    paint.color = Color.parseColor("#444444")
    paint.typeface = Typeface.DEFAULT
    paint.textSize = 28f
    val catatan = if (entry.resmi) {
        "Qiblatku - Jadwal Sholat & Arah Kiblat"
    } else {
        "Awal Ramadhan masih perkiraan, dapat berubah 1 hari. " +
            "Qiblatku"
    }
    canvas.drawText(catatan, width / 2f, height - 36f, paint)
    return bitmap
}
