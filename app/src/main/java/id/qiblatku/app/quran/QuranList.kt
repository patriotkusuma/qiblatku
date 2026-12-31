package id.qiblatku.app.quran

import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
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
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Baca Al-Qur'an, murottal, cari ayat, mushaf, tafsir. Ayat selalu utuh dan menyambung.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Buka pembaca Al-Qur'an pada surah dan ayat tertentu. */
internal fun MainActivity.openQuran(surah: Int, ayah: Int) {
    // Pindah halaman/surah di dalam layar baca: catat halaman
    // baca sebelumnya agar tombol kembali ke situ dulu.
    if (state.screen == Screen.QURAN_READ &&
        (surah != state.readingSurah ||
            (ayah - 1) / state.quranPageSize != (state.readingAyah - 1) / state.quranPageSize)
    ) {
        pushHistory()
    }
    // Arah geser seperti membalik halaman saat pindah surah.
    state.pendingSurahSlide = AnimationLogic.surahSlideDirection(
        state.readingSurah, surah.coerceIn(1, 114)
    )
    state.readingSurah = surah.coerceIn(1, 114)
    state.readingAyah = ayah.coerceIn(1, QuranData.surah(state.readingSurah).ayahCount)
    store().setQuranLastRead(state.readingSurah, state.readingAyah)
    showScreen(Screen.QURAN_READ)
    if (state.readingAyah > 1) scrollQuranToAyahAfterLayout(state.readingAyah)
}

internal fun MainActivity.buildQuranList(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Al-Qur'an") { goBackOr(Screen.BELAJAR) })
    col.addView(spacer(6))
    col.addView(text(
        "114 surah, teks Arab Utsmani dan terjemahan Bahasa " +
            "Indonesia, bisa dibaca tanpa internet.",
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(12))

    val lastRead = store().quranLastRead()
    if (lastRead != null) {
        val info = QuranData.surah(lastRead.first)
        col.addView(belajarMenuRow(
            R.drawable.ic_history, "Lanjutkan membaca",
            "${info.latinName} ayat ${lastRead.second} " +
                "dari ${info.ayahCount} ayat",
            "#DFF3E4", greenText
        ) { openQuran(lastRead.first, lastRead.second) })
        col.addView(spacer(10))
    }

    val bookmarks = store().quranBookmarks()
    if (bookmarks.isNotEmpty()) {
        col.addView(sectionHeader(R.drawable.ic_pin, "Penanda ayat"))
        col.addView(spacer(8))
        for ((surah, ayah) in bookmarks.take(10)) {
            val info = QuranData.surah(surah)
            col.addView(belajarMenuRow(
                R.drawable.ic_pin, "${info.latinName} ayat $ayah",
                "Surah ke-$surah • ${info.meaning}",
                "#FFF3D6", themed("#9A6B12")
            ) { openQuran(surah, ayah) })
            col.addView(spacer(8))
        }
        col.addView(spacer(4))
    }

    col.addView(quranDeepStrip())
    col.addView(spacer(12))
    col.addView(searchBox("Cari surah, arti, atau nomor...", state.quranQuery) { query ->
        state.quranQuery = query
        refreshQuranList()
    })
    col.addView(spacer(12))
    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.quranListBox = listBox
    col.addView(listBox)
    refreshQuranList()
    return scroll
}

internal fun MainActivity.refreshQuranList() {
    val box = state.quranListBox ?: return
    box.removeAllViews()
    val results = QuranData.searchSurahs(state.quranQuery)
    if (results.isEmpty()) {
        box.addView(text(
            "Surah tidak ditemukan. Coba nama atau nomor lain.",
            13f, muted
        ).apply { gravity = Gravity.CENTER })
        return
    }
    for (info in results) {
        box.addView(surahRow(info))
        box.addView(spacer(8))
    }
}

/** Satu baris surah: nomor, nama Latin + keterangan, nama Arab. */
internal fun MainActivity.surahRow(
    info: SurahInfo, onPick: (() -> Unit)? = null
): View {
    val sedangDibaca = onPick != null && info.number == state.readingSurah
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(
            if (sedangDibaca) themed("#FFF3D6") else cardColor, 18f
        )
        setPadding(dp(14), dp(10), dp(14), dp(10))
        minimumHeight = dp(60)
        contentDescription = Lang.tr("Surah ${info.latinName}")
        isClickable = true
        isFocusable = true
        setOnClickListener {
            if (onPick != null) onPick() else openQuran(info.number, 1)
        }
    }
    val numberBadge = FrameLayout(this).apply {
        background = roundedBg(themed("#EAF4F2"), 22f)
        addView(
            text(info.number.toString(), 14f, teal, bold = true).apply {
                gravity = Gravity.CENTER
            },
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER
            )
        )
    }
    row.addView(numberBadge, LinearLayout.LayoutParams(dp(44), dp(44)))
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    texts.addView(text(info.latinName, 15.5f, ink, bold = true).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    texts.addView(text(
        if (sedangDibaca) {
            "Sedang dibaca • ${info.ayahCount} ayat"
        } else {
            "${info.meaning} • ${info.ayahCount} ayat • ${info.revelation}"
        },
        11.5f, muted
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    row.addView(
        texts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(arabicText(info.arabicName, 19f, greenText))
    return row
}
