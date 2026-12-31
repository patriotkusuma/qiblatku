package id.qiblatku.app.ramadan

import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.time.LocalDate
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
import id.qiblatku.app.prayer.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Mode Ramadhan: kartu Beranda, tracker puasa dan tarawih.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Mode Ramadhan & kalkulator zakat (v1.0)
// =====================================================================

/** Kartu Ramadhan di Beranda: imsak, Subuh, berbuka sama lebar. */
internal fun MainActivity.buildRamadanHomeCard(): View {
    val settings = RamadanSettings(this)
    val today = todayTimes()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#DFF3E4"), 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        contentDescription = Lang.tr("Buka mode Ramadhan")
        isClickable = true
        isFocusable = true
        setOnClickListener { showScreen(Screen.RAMADAN) }
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        icon(R.drawable.ic_moon_star, 22, greenText, null),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    head.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    head.addView(text("Ramadhan", 16f, ink, bold = true).apply {
        maxLines = 1
    }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    head.addView(
        icon(R.drawable.ic_chevron_right, 22, muted, null),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    card.addView(head)
    card.addView(spacer(10))
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val cells = listOf(
        "Imsak" to formatMinutes(
            RamadanLogic.imsakMinutes(today[0], settings.imsakOffset)
        ),
        "Subuh" to formatMinutes(today[0]),
        "Berbuka" to formatMinutes(today[4])
    )
    for ((index, cell) in cells.withIndex()) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(cardColor, 16f)
            setPadding(dp(4), dp(10), dp(4), dp(10))
        }
        box.addView(text(cell.second, 16f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        box.addView(text(cell.first, 11.5f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        when (index) {
            0 -> lp.setMargins(0, 0, dp(4), 0)
            1 -> lp.setMargins(dp(4), 0, dp(4), 0)
            else -> lp.setMargins(dp(4), 0, 0, 0)
        }
        row.addView(box, lp)
    }
    card.addView(row)
    card.addView(spacer(8))
    val bannerText = text("", 13f, greenText, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    state.ramadanBannerText = bannerText
    card.addView(bannerText)
    return card
}

/** Perbarui teks hitung mundur imsak/berbuka di kartu Beranda. */
internal fun MainActivity.updateRamadanBanner() {
    val view = state.ramadanBannerText ?: return
    val settings = RamadanSettings(this)
    val today = LocalDate.now()
    val event = RamadanLogic.nextEvent(
        System.currentTimeMillis(), todayTimes(), timesForOffset(1),
        settings.imsakOffset,
        settings.isActive(today), settings.isActive(today.plusDays(1))
    )
    view.text = if (event == null) {
        "Semoga puasanya lancar"
    } else {
        val left = ScheduleLogic.countdownLabel(
            System.currentTimeMillis(), event.triggerMillis
        )
        "${event.label} $left"
    }
}

internal fun MainActivity.buildRamadan(): View {
    val (scroll, col) = scrollColumn()
    val settings = RamadanSettings(this)
    val today = LocalDate.now()
    val active = settings.isActive(today)
    col.addView(screenHeader("Ramadhan") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    col.addView(text(
        "Hari ini ${BelajarLogic.hijriOf(today).label()}. Mode " +
            if (active) {
                "Ramadhan aktif."
            } else {
                "Ramadhan tidak aktif; nyalakan manual di bawah " +
                    "untuk mencoba atau bila penetapan berbeda."
            } +
            " " + PenetapanLogic.modeSourceLabel(
                PenetapanSettings(this).acuan, today
            ),
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(14))
    col.addView(buildRamadanHomeCard())
    col.addView(spacer(12))
    val imsakPeriod = PenetapanLogic.ramadanForImsakiyah(
        PenetapanSettings(this).acuan, today
    )
    col.addView(actionButton(
        "Imsakiyah Ramadhan ${imsakPeriod.entry.hijriYear} H",
        R.drawable.ic_calendar, tealBg, Color.WHITE
    ) { showScreen(Screen.IMSAKIYAH) })
    col.addView(spacer(16))

    // Pengaturan mode, imsak, pengingat sahur/berbuka
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(sectionHeader(R.drawable.ic_moon_star, "Mode & pengingat"))
    card.addView(spacer(10))
    card.addView(segmentedRow(
        listOf("Otomatis", "Nyala", "Mati"),
        RamadanMode.entries.indexOf(settings.mode)
    ) { index ->
        settings.mode = RamadanMode.entries[index]
        AdhanScheduler.scheduleAll(this)
        PrayerWidgets.updateAll(this)
        showScreen(Screen.RAMADAN)
    })
    card.addView(spacer(6))
    card.addView(text(
        "Otomatis mengikuti acuan kalender pilihanmu di layar " +
            "Kalender (Pemerintah, Muhammadiyah, atau perkiraan). " +
            "Nyala/Mati manual untuk uji dan perbedaan penetapan.",
        12f, muted
    ))
    card.addView(spacer(8))
    card.addView(choiceRow(
        "Imsak sebelum Subuh", "${settings.imsakOffset} mnt",
        "Jeda imsak sebelum Subuh"
    ) {
        showMinutesDialog(
            "Imsak sebelum Subuh", listOf(0, 5, 10, 15, 20),
            settings.imsakOffset
        ) { chosen ->
            settings.imsakOffset = chosen
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.RAMADAN)
        }
    })
    card.addView(choiceRow(
        "Pengingat sahur", minutesLabel(settings.sahurReminderMinutes),
        "Pengingat sahur sebelum imsak"
    ) {
        showMinutesDialog(
            "Pengingat sahur sebelum imsak",
            RamadanLogic.SAHUR_CHOICES, settings.sahurReminderMinutes
        ) { chosen ->
            settings.sahurReminderMinutes = chosen
            ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.RAMADAN)
        }
    })
    card.addView(switchRow(
        "Pengingat berbuka", settings.berbukaReminderEnabled
    ) { on ->
        settings.berbukaReminderEnabled = on
        ensureNotificationPermission()
        AdhanScheduler.scheduleAll(this)
    })
    card.addView(text(
        "Pengingat sahur dan berbuka berbunyi meski aplikasi " +
            "ditutup, selama mode Ramadhan aktif.",
        12f, muted
    ))
    col.addView(card)
    col.addView(spacer(16))

    // Tracker puasa & tarawih
    col.addView(buildRamadanTracker())
    return scroll
}

internal fun MainActivity.buildRamadanTracker(): View {
    val store = store()
    val date = state.ramadanDate
    val day = store.ramadanDay(date)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(sectionHeader(R.drawable.ic_tracker, "Tracker puasa"))
    card.addView(spacer(10))

    // Navigasi tanggal: panah | label | panah (simetris)
    val nav = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(themed("#F1E4C8"), 18f)
        setPadding(dp(6), dp(6), dp(6), dp(6))
    }
    nav.addView(
        navArrowButton(R.drawable.ic_chevron_left, "Hari sebelumnya") {
            state.ramadanDate = state.ramadanDate.minusDays(1)
            showScreen(Screen.RAMADAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    val dateBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    dateBox.addView(text(
        trackerDateLabel(date, LocalDate.now()), 15f, ink, bold = true
    ).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    dateBox.addView(text(
        BelajarLogic.hijriOf(date).label(), 11.5f, muted
    ).apply { gravity = Gravity.CENTER; maxLines = 1 })
    nav.addView(
        dateBox,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    nav.addView(
        navArrowButton(R.drawable.ic_chevron_right, "Hari berikutnya") {
            state.ramadanDate = state.ramadanDate.plusDays(1)
            showScreen(Screen.RAMADAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    card.addView(nav)
    card.addView(spacer(12))

    card.addView(text("Puasa hari ini", 13f, muted, bold = true))
    card.addView(spacer(6))
    card.addView(segmentedRow(
        listOf("Puasa", "Tidak", "Qadha", "Kosong"),
        when (day.fastStatus) {
            RamadanLogic.FAST_PUASA -> 0
            RamadanLogic.FAST_TIDAK -> 1
            RamadanLogic.FAST_QADHA -> 2
            else -> 3
        }
    ) { index ->
        val status = listOf(
            RamadanLogic.FAST_PUASA, RamadanLogic.FAST_TIDAK,
            RamadanLogic.FAST_QADHA, RamadanLogic.FAST_KOSONG
        )[index]
        store.setRamadanDay(date, day.copy(fastStatus = status))
        showScreen(Screen.RAMADAN)
    })
    card.addView(spacer(12))
    card.addView(text("Tarawih malam ini", 13f, muted, bold = true))
    card.addView(spacer(6))
    card.addView(segmentedRow(
        listOf("Sudah", "Tidak", "Belum"),
        when (day.tarawihStatus) {
            RamadanLogic.TARAWIH_SUDAH -> 0
            RamadanLogic.TARAWIH_TIDAK -> 1
            else -> 2
        }
    ) { index ->
        val status = listOf(
            RamadanLogic.TARAWIH_SUDAH, RamadanLogic.TARAWIH_TIDAK,
            RamadanLogic.TARAWIH_BELUM
        )[index]
        store.setRamadanDay(date, day.copy(tarawihStatus = status))
        showScreen(Screen.RAMADAN)
    })
    card.addView(spacer(8))
    card.addView(choiceRow(
        "Rakaat tarawih", "${day.tarawihRakaat} rakaat",
        "Jumlah rakaat tarawih"
    ) {
        val choices = listOf(0, 8, 11, 20, 23)
        val labels = choices.map { "$it rakaat" }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Rakaat tarawih"))
            .setSingleChoiceItems(labels, choices.indexOf(day.tarawihRakaat)) {
                    dialog, which ->
                dialog.dismiss()
                store.setRamadanDay(
                    date,
                    day.copy(
                        tarawihRakaat = choices[which],
                        tarawihStatus = if (choices[which] > 0) {
                            RamadanLogic.TARAWIH_SUDAH
                        } else {
                            day.tarawihStatus
                        }
                    )
                )
                showScreen(Screen.RAMADAN)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    })

    // Ringkasan bulan Ramadhan tahun Hijriah tanggal terpilih
    val hijri = BelajarLogic.hijriOf(date)
    val start = BelajarLogic.gregorianOf(hijri.year, 9, 1)
    val end = BelajarLogic.gregorianOf(
        hijri.year, 9, BelajarLogic.hijriMonthLength(hijri.year, 9)
    )
    val logs = store.ramadanBetween(start, end)
    val fastCount = logs.values.count {
        it.fastStatus == RamadanLogic.FAST_PUASA
    }
    val tarawihCount = logs.values.count {
        it.tarawihStatus == RamadanLogic.TARAWIH_SUDAH
    }
    card.addView(spacer(8))
    card.addView(text(
        "Ramadhan ${hijri.year} H: $fastCount hari puasa, " +
            "$tarawihCount malam tarawih tercatat. Pelan-pelan, " +
            "semoga istiqamah.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(8))

    // Catatan qadha puasa dengan stepper simetris
    val debt = store.ramadanQadhaDebt()
    val debtRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(48)
    }
    debtRow.addView(
        text("Catatan qadha puasa", 15f, ink).apply { maxLines = 2 },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    debtRow.addView(
        stepperButton("-", "Kurangi catatan qadha puasa") {
            store.setRamadanQadhaDebt(debt - 1)
            showScreen(Screen.RAMADAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    debtRow.addView(
        text("$debt hari", 15f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        },
        LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
    )
    debtRow.addView(
        stepperButton("+", "Tambah catatan qadha puasa") {
            store.setRamadanQadhaDebt(debt + 1)
            showScreen(Screen.RAMADAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    card.addView(debtRow)
    card.addView(text(
        "Menandai hari sebagai Qadha mengurangi catatan ini satu. " +
            "Tersimpan di HP ini dan ikut cadangan.",
        12f, muted
    ))
    return card
}
