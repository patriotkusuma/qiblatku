package id.qiblatku.app.home

import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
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
 * Beranda: kartu jadwal, ilustrasi waktu, ubin menu, kartu Al-Qur'an.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Layar Beranda
// =====================================================================



/** Peringatan Beranda bila adzan berisiko tidak berbunyi. */
internal fun MainActivity.buildAdhanWarningCard(): View? {
    val summary = permissionSummary()
    if (summary.allImportantOk()) return null
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#FFF3D6"), 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(sectionHeader(R.drawable.ic_bell_ring, "Adzan belum siap berbunyi"))
    card.addView(spacer(6))
    card.addView(text(
        "Masih perlu: " + summary.missingLabels().joinToString(", ") +
            ". Di HP Xiaomi/POCO, nyalakan juga Mulai otomatis " +
            "untuk Qiblatku dan kunci Qiblatku di aplikasi terakhir.",
        13f, themed("#6B4E0E")
    ))
    card.addView(spacer(10))
    card.addView(actionButton(
        "Perbaiki izin adzan", R.drawable.ic_shield, tealBg, Color.WHITE
    ) { showScreen(Screen.HELP) })
    return card
}

internal fun MainActivity.adhanLogLabel(): String {
    fun stamp(millis: Long): String {
        if (millis <= 0L) return "belum ada"
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            java.util.Locale.US, "%02d/%02d %02d:%02d",
            cal.get(java.util.Calendar.DAY_OF_MONTH),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.HOUR_OF_DAY),
            cal.get(java.util.Calendar.MINUTE)
        )
    }
    val next = if (AdhanLog.nextAt(this) > 0L) {
        "Adzan berikutnya ${AdhanLog.nextName(this)} pukul " +
            stamp(AdhanLog.nextAt(this)) +
            if (AdhanLog.nextExact(this)) " (tepat waktu)." else
                " (belum tepat waktu, izinkan alarm tepat waktu)."
    } else {
        "Adzan berikutnya belum terjadwal."
    }
    val last = when {
        AdhanLog.playedAt(this) >= AdhanLog.failedAt(this) &&
            AdhanLog.playedAt(this) > 0L ->
            "Terakhir berbunyi ${stamp(AdhanLog.playedAt(this))}."
        AdhanLog.failedAt(this) > 0L ->
            "Terakhir gagal berbunyi ${stamp(AdhanLog.failedAt(this))}. " +
                "Periksa izin dan hemat baterai di bawah."
        AdhanLog.firedAt(this) > 0L ->
            "Terakhir waktunya tiba ${stamp(AdhanLog.firedAt(this))}."
        else -> "Belum ada adzan yang tercatat berbunyi."
    }
    return "$next $last"
}

/**
 * Kartu Al-Qur'an di Beranda (v2.3.1): satu kartu ringkas
 * sesudah kartu jadwal. Ketuk kartu/tombol melanjutkan ayat
 * terakhir dibaca, chip surah pilihan cepat membuka surahnya,
 * baris ayat hari ini membuka ayat itu. Semua masuk riwayat
 * navigasi, jadi tombol kembali pulang ke Beranda.
 */
internal fun MainActivity.buildHomeQuranCard(): View {
    val lastRead = store().quranLastRead()
    val target = HomeQuran.continueTarget(lastRead)
    val targetInfo = QuranData.surah(target.first)
    val hasLast = HomeQuran.hasLastRead(lastRead)
    val card = LinearLayout(this).apply {
        tag = "tour_quran_home"
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        contentDescription = Lang.tr(
            if (hasLast) {
                "Al-Qur'an, lanjutkan membaca ${targetInfo.latinName} " +
                    "ayat ${target.second}"
            } else {
                "Al-Qur'an, mulai membaca"
            }
        )
        isClickable = true
        isFocusable = true
        setOnClickListener { openQuran(target.first, target.second) }
    }
    // Kepala: ikon + Al-Qur'an | nama Arab surah tujuan (kanan)
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        icon(R.drawable.ic_book, 22, goldOnGreen, "Al-Qur'an"),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    head.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    head.addView(text("Al-Qur'an", 17f, Color.WHITE, bold = true).apply {
        maxLines = 1
    })
    head.addView(
        View(this),
        LinearLayout.LayoutParams(0, 1, 1f)
    )
    head.addView(arabicText(targetInfo.arabicName, 20f, Color.WHITE))
    card.addView(head)
    card.addView(spacer(6))
    card.addView(text(
        if (hasLast) {
            "Terakhir dibaca: ${targetInfo.latinName} ayat ${target.second}"
        } else {
            "114 surah dengan terjemahan Bahasa Indonesia"
        },
        14.5f, Color.WHITE, bold = true
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    card.addView(spacer(2))
    card.addView(text(
        if (hasLast) {
            "Ketuk untuk melanjutkan dari ayat terakhir."
        } else {
            "Ketuk untuk mulai membaca dari Al-Fatihah."
        },
        12.5f, themed("#CFE8D8")
    ).apply { maxLines = 1 })
    card.addView(spacer(12))
    card.addView(actionButton(
        if (hasLast) "Lanjutkan membaca" else "Baca Al-Qur'an",
        R.drawable.ic_book, gold, onGold
    ) { openQuran(target.first, target.second) })
    card.addView(spacer(10))
    // Surah pilihan cepat: empat chip sama lebar.
    val quick = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    for ((index, surahNo) in HomeQuran.quickSurahs.withIndex()) {
        val info = QuranData.surah(surahNo)
        val chip = text(info.latinName, 11.5f, Color.WHITE, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            background = roundedBg(Color.parseColor("#33755A"), 14f)
            setPadding(dp(4), dp(10), dp(4), dp(10))
            contentDescription = Lang.tr("Baca ${info.latinName}")
            isClickable = true
            isFocusable = true
            setOnClickListener { openQuran(surahNo, 1) }
        }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        when (index) {
            0 -> lp.setMargins(0, 0, dp(3), 0)
            HomeQuran.quickSurahs.lastIndex ->
                lp.setMargins(dp(3), 0, 0, 0)
            else -> lp.setMargins(dp(3), 0, dp(3), 0)
        }
        quick.addView(chip, lp)
    }
    card.addView(quick)
    card.addView(spacer(8))
    // Semua surah: satu ketuk dari Beranda ke daftar 114 surah
    // (v2.7.2), tanpa harus lewat menu Belajar.
    val allSurah = text("Semua surah (114)", 13f, Color.WHITE, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        background = roundedBg(Color.parseColor("#33755A"), 14f)
        setPadding(dp(4), dp(11), dp(4), dp(11))
        contentDescription = Lang.tr("Semua surah")
        isClickable = true
        isFocusable = true
        setOnClickListener { showScreen(Screen.QURAN_LIST) }
    }
    card.addView(allSurah)
    card.addView(spacer(4))
    // Ayat hari ini ringkas satu baris, ketuk membuka ayatnya.
    val (verseSurah, verseAyah) =
        BelajarData.verseForDay(LocalDate.now().dayOfYear)
    val verseInfo = QuranData.surah(verseSurah)
    val verseRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(6), 0, dp(2))
        contentDescription = Lang.tr(
            "Ayat hari ini, QS. ${verseInfo.latinName} ayat $verseAyah"
        )
        isClickable = true
        isFocusable = true
        setOnClickListener { openQuran(verseSurah, verseAyah) }
    }
    verseRow.addView(text("Ayat hari ini", 12f, goldOnGreen, bold = true).apply {
        maxLines = 1
    })
    verseRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    verseRow.addView(text(
        "QS. ${verseInfo.latinName} ayat $verseAyah",
        12.5f, Color.WHITE
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    verseRow.addView(
        icon(R.drawable.ic_chevron_right, 18, Color.WHITE, null),
        LinearLayout.LayoutParams(dp(18), dp(18))
    )
    card.addView(verseRow)
    return card
}

internal fun MainActivity.buildHome(): View {
    val (scroll, col) = scrollColumn()

    // Kepala: logo | salam + tanggal | tombol lonceng (satu garis dasar)
    val header = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val logo = ImageView(this).apply {
        setImageResource(R.drawable.qiblatku_logo)
        contentDescription = Lang.tr("Logo Qiblatku")
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    header.addView(logo, LinearLayout.LayoutParams(dp(48), dp(48)))
    val headerText = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(8), 0)
    }
    headerText.addView(text("Assalamu'alaikum", 19f, ink, bold = true).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    headerText.addView(text(dateLabel(), 12f, muted).apply {
        maxLines = 2
    })
    header.addView(
        headerText,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    val bell = FrameLayout(this).apply {
        tag = "tour_settings"
        background = roundedBg(themed("#F7E3B8"), 16f)
        contentDescription = Lang.tr("Pengaturan adzan")
        isClickable = true
        setOnClickListener { showScreen(Screen.SETTINGS) }
        addView(
            icon(R.drawable.ic_bell, 22, ink, "Pengaturan adzan"),
            FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
        )
    }
    header.addView(bell, LinearLayout.LayoutParams(dp(44), dp(44)))
    col.addView(header)
    buildAdhanWarningCard()?.let { warning ->
        col.addView(spacer(12))
        col.addView(warning)
    }
    col.addView(spacer(14))

    // Pil Ibadah / Belajar: dua separuh sama lebar, ikon + label di tengah
    val pill = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#F1E4C8"), 26f)
        setPadding(dp(5), dp(5), dp(5), dp(5))
        gravity = Gravity.CENTER_VERTICAL
    }
    fun segment(iconRes: Int, label: String, selected: Boolean, action: () -> Unit): View {
        val seg = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            if (selected) background = roundedBg(cardColor, 21f)
            contentDescription = label
            setOnClickListener { action() }
            addView(icon(iconRes, 20, if (selected) ink else muted, label),
                LinearLayout.LayoutParams(dp(20), dp(20)))
            addView(View(this@buildHome), LinearLayout.LayoutParams(dp(8), 1))
            addView(text(label, 15f, if (selected) ink else muted, bold = selected).apply {
                maxLines = 1
            })
        }
        return seg
    }
    pill.addView(
        segment(R.drawable.ic_mosque, "Ibadah", true) {},
        LinearLayout.LayoutParams(0, dp(42), 1f)
    )
    pill.addView(View(this), LinearLayout.LayoutParams(dp(6), 1))
    pill.addView(
        segment(R.drawable.ic_book, "Belajar", false) {
            showScreen(Screen.BELAJAR)
        },
        LinearLayout.LayoutParams(0, dp(42), 1f)
    )
    col.addView(pill)
    col.addView(spacer(14))

    // Kartu biru jadwal
    col.addView(buildPrayerCard())

    // Banner hitung mundur iqamah (hanya tampil saat jeda iqamah berjalan)
    val banner = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(themed("#FFF3D6"), 18f)
        setPadding(dp(14), dp(10), dp(14), dp(10))
        visibility = View.GONE
    }
    banner.addView(
        icon(R.drawable.ic_timer, 22, themed("#9A6B12"), "Iqamah"),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    banner.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    val bannerText = text("", 14.5f, themed("#6B4E0E"), bold = true).apply {
        maxLines = 2
    }
    banner.addView(
        bannerText,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    state.iqamahBanner = banner
    state.iqamahBannerText = bannerText
    // Margin atas pada banner sendiri agar tidak ada celah ganda
    // saat banner tersembunyi.
    val bannerLp = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
    bannerLp.setMargins(0, dp(12), 0, 0)
    col.addView(banner, bannerLp)

    // Kartu Ramadhan (v1.0): imsak, Subuh, berbuka + hitung mundur.
    if (RamadanSettings(this).isActive()) {
        col.addView(spacer(12))
        col.addView(buildRamadanHomeCard())
    }
    col.addView(spacer(12))

    // Kartu Al-Qur'an (v2.3.1): langsung sesudah kartu jadwal,
    // satu kartu ringkas, tidak menumpuk menu lain.
    col.addView(buildHomeQuranCard())
    col.addView(spacer(12))

    // Tombol kiblat besar
    val qibla = RustBridge.qibla(state.lat, state.lng)
    val qiblaBtn = LinearLayout(this).apply {
        tag = "tour_kiblat"
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(16), dp(12), dp(16), dp(12))
        contentDescription = Lang.tr("Buka arah kiblat")
        setOnClickListener { showScreen(Screen.KIBLAT) }
        addView(
            icon(R.drawable.ic_navigation, 24, Color.WHITE, null),
            LinearLayout.LayoutParams(dp(24), dp(24))
        )
        addView(View(this@buildHome), LinearLayout.LayoutParams(dp(12), 1))
        val texts = LinearLayout(this@buildHome).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(text(
            "Arah Kiblat ${qibla[0].roundToInt()}°",
            16f, Color.WHITE, bold = true
        ).apply { maxLines = 1 })
        texts.addView(text(
            "${formatKm(qibla[1])} ke Ka'bah",
            12.5f, themed("#CFE8D8")
        ).apply { maxLines = 1 })
        addView(
            texts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        addView(
            icon(R.drawable.ic_chevron_right, 22, Color.WHITE, null),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
    }
    col.addView(qiblaBtn)
    col.addView(spacer(20))

    // Menu: grid simetris 4 kolom, label di tengah bawah ubin
    col.addView(text("Menu", 17f, ink, bold = true))
    col.addView(spacer(10))
    val tiles = listOf(
        Tile(R.drawable.ic_compass, "Kiblat", "#1E7FA8") { showScreen(Screen.KIBLAT) },
        Tile(R.drawable.ic_mosque, "Jadwal", "#4A6FC4") { showScreen(Screen.JADWAL) },
        Tile(R.drawable.ic_map_pin, "Lokasi", "#D96F1E") { showLocationDialog() },
        Tile(R.drawable.ic_doa, "Do'a", "#3E8E4F") { showScreen(Screen.DOA) },
        Tile(R.drawable.ic_dzikir, "Dzikir", "#B07D10") { showScreen(Screen.DZIKIR) },
        Tile(R.drawable.ic_tracker, "Tracker", "#7E5FC7") { showScreen(Screen.TRACKER) },
        Tile(R.drawable.ic_notes, "Catatan", "#D95F36") { showScreen(Screen.CATATAN) },
        Tile(R.drawable.ic_moon_star, "Ramadhan", "#256B4F") { showScreen(Screen.RAMADAN) },
        Tile(R.drawable.ic_doa, "Zakat", "#0B6B74") { showScreen(Screen.ZAKAT) },
        Tile(R.drawable.ic_book, "Belajar", "#4A6FC4") { showScreen(Screen.BELAJAR) },
        Tile(R.drawable.ic_calendar, "Kalender", "#7E5FC7") { showScreen(Screen.HIJRI_CALENDAR) },
        Tile(R.drawable.ic_mosque, "Tempat", "#0B6B74") { showScreen(Screen.MASJID) }
    )
    for ((rowIndex, rowTiles) in tiles.chunked(4).withIndex()) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (tile in rowTiles) {
            row.addView(
                buildTile(tile),
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        col.addView(row)
        if (rowIndex < 2) col.addView(spacer(14))
    }
    col.addView(spacer(16))

    // Kartu info kecil: tiga kolom sama lebar, tepi sejajar grid
    val info = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val infos = listOf(
        arrayOf("mosque", "Kemenag", "Subuh 20° • Isya 18°", "#F7E3B8"),
        arrayOf("offline", "Tanpa internet", "Jadwal dihitung di HP", "#E3D9F7"),
        arrayOf("pin", state.locationSource, state.locationName, "#D6F0DC")
    )
    for ((index, item) in infos.withIndex()) {
        val (kind, title, sub, color) = item
        val iconRes = when (kind) {
            "mosque" -> R.drawable.ic_mosque
            "offline" -> R.drawable.ic_offline
            else -> R.drawable.ic_map_pin
        }
        val card = LinearLayout(this).apply {
            if (index == 2) tag = "tour_location"
            orientation = LinearLayout.VERTICAL
            background = roundedBg(themed(color), 18f)
            setPadding(dp(11), dp(11), dp(11), dp(11))
        }
        card.addView(icon(iconRes, 20, ink, title),
            LinearLayout.LayoutParams(dp(20), dp(20)))
        card.addView(spacer(6))
        card.addView(text(title, 13f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        card.addView(text(sub, 11f, muted).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        when (index) {
            0 -> lp.setMargins(0, 0, dp(4), 0)
            1 -> lp.setMargins(dp(4), 0, dp(4), 0)
            else -> lp.setMargins(dp(4), 0, 0, 0)
        }
        info.addView(card, lp)
    }
    col.addView(info)
    return scroll
}

internal data class Tile(val iconRes: Int, val label: String, val color: String, val action: () -> Unit)

internal fun MainActivity.buildTile(tile: Tile): View {
    val boxSize = if (compact) 56 else 64
    val box = LinearLayout(this).apply {
        tag = "tour_" + tile.label.lowercase()
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(3), 0, dp(3), 0)
        contentDescription = tile.label
        setOnClickListener { tile.action() }
    }
    val iconBox = FrameLayout(this).apply {
        background = roundedBg(Color.parseColor(tile.color), 18f)
        addView(
            icon(tile.iconRes, 28, Color.WHITE, tile.label),
            FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER)
        )
    }
    box.addView(iconBox, LinearLayout.LayoutParams(dp(boxSize), dp(boxSize)))
    box.addView(spacer(6))
    box.addView(text(tile.label, 12.5f, ink).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }, LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ))
    return box
}

/** Periode ilustrasi saat ini menurut waktu sholat lokasi terpilih. */
internal fun MainActivity.currentTimePeriod(): String {
    val today = todayTimes()
    val now = Calendar.getInstance()
    val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    return ScheduleLogic.timeOfDayPeriod(
        nowMinutes, today[0], today[2], today[3], today[4]
    )
}

internal fun MainActivity.periodDrawable(period: String): Int =
    if (RamadanSettings(this).isActive()) {
        // Mode Ramadhan: ilustrasi khusus berlentera (v1.0).
        R.drawable.card_ramadan
    } else {
        when (period) {
            "pagi" -> R.drawable.card_pagi
            "siang" -> R.drawable.card_siang
            "sore" -> R.drawable.card_sore
            else -> R.drawable.card_malam
        }
    }

/** Ganti ilustrasi kartu bila periode berubah (dipanggil ticker tiap detik). */
internal fun MainActivity.refreshPrayerCardImage() {
    val image = state.prayerCardImage ?: return
    val period = currentTimePeriod()
    if (period != state.currentPeriod) {
        state.currentPeriod = period
        image.setImageResource(periodDrawable(period))
        image.contentDescription =
            if (RamadanSettings(this).isActive()) {
                "Ilustrasi masjid malam Ramadhan berlentera"
            } else {
                "Ilustrasi masjid waktu $period"
            }
        state.skyMotionView?.period =
            if (RamadanSettings(this).isActive()) "ramadan"
            else period
    }
}

internal fun MainActivity.buildPrayerCard(): View {
    // Kartu: ilustrasi waktu hari sebagai latar (masjid di kanan),
    // scrim biru gelap di kiri agar teks putih tetap terbaca,
    // konten di atasnya. Sudut membulat dipotong rapi.
    val frame = FrameLayout(this).apply {
        tag = "tour_prayer"
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(themed("#1D5FA8"), themed("#2E86C9"))
        ).apply { cornerRadius = dp(26).toFloat() }
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0, 0, view.width, view.height, dp(26).toFloat()
                )
            }
        }
    }
    val period = currentTimePeriod()
    state.currentPeriod = period
    val illustration = ImageView(this).apply {
        setImageResource(periodDrawable(period))
        contentDescription = Lang.tr("Ilustrasi masjid waktu $period")
        scaleType = ImageView.ScaleType.MATRIX
        // Center-crop yang diratakan ke kanan-bawah: masjid dan bukit
        // selalu terlihat, langit kosong di kiri untuk teks.
        addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            val drawable = (v as ImageView).drawable ?: return@addOnLayoutChangeListener
            val iw = drawable.intrinsicWidth.toFloat()
            val ih = drawable.intrinsicHeight.toFloat()
            if (iw <= 0 || ih <= 0 || v.width == 0 || v.height == 0) {
                return@addOnLayoutChangeListener
            }
            val scale = maxOf(v.width / iw, v.height / ih)
            val matrix = Matrix()
            matrix.setScale(scale, scale)
            matrix.postTranslate(v.width - iw * scale, v.height - ih * scale)
            v.imageMatrix = matrix
        }
    }
    state.prayerCardImage = illustration
    frame.addView(
        illustration,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    // Langit bergerak pelan di atas ilustrasi, di bawah scrim
    // dan teks: awan berjalan, matahari/bulan mengikuti jam.
    val skyPeriod = period
    val sky = SkyMotionView(this).apply {
        this.period =
            if (RamadanSettings(this@buildPrayerCard).isActive()) {
                "ramadan"
            } else {
                skyPeriod
            }
        motionEnabled = animationsEnabled()
        visibility = if (animationsEnabled()) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }
    state.skyMotionView = sky
    frame.addView(
        sky,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    // Scrim kiri-ke-kanan untuk keterbacaan teks di atas langit terang.
    val scrim = View(this).apply {
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                themed("#BF0B3557"),
                themed("#730B3557"),
                themed("#000B3557")
            )
        )
    }
    frame.addView(
        scrim,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )

    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }
    frame.addView(
        card,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    )
    val lightBlue = themed("#E3F1FC")
    val textShadow = themed("#73000000")

    // Baris lokasi: pin + nama tempat (hasil reverse-geocode)
    val locRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    locRow.addView(
        icon(R.drawable.ic_map_pin, 18, Color.WHITE, null),
        LinearLayout.LayoutParams(dp(18), dp(18))
    )
    locRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    locRow.addView(
        text(locationTitle(), 15f, Color.WHITE, bold = true).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setShadowLayer(5f, 0f, 1.5f, textShadow)
        },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    card.addView(locRow)
    // Baris sekunder: koordinat + akurasi / catatan, sejajar nama tempat
    card.addView(text(coordsLabel(), 11.5f, lightBlue).apply {
        setPadding(dp(26), dp(2), 0, 0)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        setShadowLayer(4f, 0f, 1f, textShadow)
    })
    if (state.isDemoLocation) {
        card.addView(
            text(
                "Lokasi contoh — ketuk menu Lokasi untuk memakai lokasimu",
                11.5f, lightBlue
            ).apply {
                setPadding(dp(26), dp(2), 0, 0)
                setShadowLayer(4f, 0f, 1f, textShadow)
            }
        )
    }
    card.addView(spacer(10))

    // Hitung mundur besar (mengecil di layar sempit)
    state.countdownView = text("--:--:--", countdownTextSize(), Color.WHITE, bold = true).apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        maxLines = 1
        setShadowLayer(7f, 0f, 2f, textShadow)
    }
    card.addView(state.countdownView)
    state.countdownLabelView = text("menuju ...", 14f, lightBlue).apply {
        setShadowLayer(4f, 0f, 1f, textShadow)
    }
    card.addView(state.countdownLabelView)
    card.addView(spacer(14))

    // Baris lima waktu: lima kolom sama lebar di strip gelap
    val today = todayTimes()
    val next = nextPrayer()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#D917497F"), 18f)
        setPadding(dp(5), dp(5), dp(5), dp(5))
    }
    for (idx in state.obligatoryIdx) {
        val isNext = next != null && next.dayOffset == 0 && next.index == idx
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            if (isNext) {
                background = GradientDrawable().apply {
                    setColor(themed("#1D5FA8"))
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(2), Color.WHITE)
                }
            }
            setPadding(dp(1), dp(9), dp(1), dp(9))
            contentDescription = Lang.tr("${prayerNames[idx]} ${formatMinutes(today[idx])}")
            setOnClickListener { showScreen(Screen.JADWAL) }
        }
        cell.addView(
            icon(state.prayerIcons[idx], 20, Color.WHITE, prayerNames[idx]),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        cell.addView(spacer(5))
        cell.addView(text(
            formatMinutes(today[idx]),
            if (compact) 12.5f else 14f, Color.WHITE, bold = true
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        cell.addView(text(
            prayerNames[idx],
            if (compact) 10f else 11.5f, lightBlue
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.setMargins(dp(2), 0, dp(2), 0)
        row.addView(cell, lp)
    }
    card.addView(row)
    return frame
}

internal fun MainActivity.countdownTextSize(): Float = when {
    screenWidthDp <= 340 -> 36f
    screenWidthDp <= 380 -> 42f
    else -> 46f
}
