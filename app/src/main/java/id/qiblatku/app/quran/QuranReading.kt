package id.qiblatku.app.quran

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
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

internal fun MainActivity.loadQuranAsset(fileName: String): Map<Int, List<String>> =
    try {
        assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
            QuranData.parseAyahLines(reader.lineSequence())
        }
    } catch (_: Exception) {
        emptyMap()
    }

internal fun MainActivity.quranArabic(): Map<Int, List<String>> =
    state.quranArabicCache ?: loadQuranAsset("quran_uthmani.txt")
        .also { state.quranArabicCache = it }

internal fun MainActivity.quranTranslation(): Map<Int, List<String>> =
    state.quranTranslationCache ?: loadQuranAsset("quran_id.txt")
        .also { state.quranTranslationCache = it }

/** Gulir ke kartu ayat setelah layout benar-benar selesai. */
internal fun MainActivity.scrollQuranToAyahAfterLayout(ayah: Int) {
    val scroll = state.quranScrollView ?: return
    scroll.viewTreeObserver.addOnGlobalLayoutListener(
        object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val card = state.quranAyahCards[ayah]
                if (scroll.height == 0 || card == null ||
                    card.height == 0
                ) {
                    return
                }
                scroll.viewTreeObserver
                    .removeOnGlobalLayoutListener(this)
                state.quranProgrammaticScroll = true
                scroll.scrollTo(0, (card.top - dp(90)).coerceAtLeast(0))
                scroll.postDelayed(
                    { state.quranProgrammaticScroll = false }, 350
                )
            }
        }
    )
}

/** Ayat aktif terlihat di layar saat ini? */
internal fun MainActivity.quranAyahVisible(ayah: Int): Boolean {
    val scroll = state.quranScrollView ?: return false
    val card = state.quranAyahCards[ayah] ?: return false
    val top = scroll.scrollY
    val bottom = top + scroll.height
    return card.bottom > top + dp(60) && card.top < bottom - dp(60)
}

internal fun MainActivity.buildQuranRead(): View {
    val info = QuranData.surah(state.readingSurah)
    val arabicAyahs = quranArabic()[state.readingSurah].orEmpty()
    val translationAyahs = quranTranslation()[state.readingSurah].orEmpty()
    val total = info.ayahCount
    val pageStart = ((state.readingAyah - 1) / state.quranPageSize) * state.quranPageSize + 1
    val pageEnd = minOf(pageStart + state.quranPageSize - 1, total)

    val colors = readingColors()
    val (scroll, col) = scrollColumn()
    scroll.setBackgroundColor(colors.bg)
    state.quranScrollView = scroll
    state.quranAyahCards.clear()
    state.quranAyahLabels.clear()
    state.quranAyahTexts.clear()
    state.quranBasmalahText = null
    state.lastWordLineKey = null
    state.quranAyahPlayBtns.clear()
    state.quranAyahPlayIcons.clear()
    state.quranAyahStopBtns.clear()
    state.quranFollowAyah = true
    // Pengguna menggulir manual menjauhi ayat yang dibaca:
    // berhenti mengikuti dan tawarkan tombol kembali, jangan
    // melawan guliran pengguna.
    scroll.setOnScrollChangeListener { _, _, _, _, _ ->
        if (!state.quranProgrammaticScroll &&
            MurottalState.surah == state.readingSurah &&
            (MurottalState.playing || MurottalState.loading) &&
            MurottalState.ayah >= 1
        ) {
            state.quranFollowAyah = quranAyahVisible(MurottalState.ayah)
            updateQuranBackButton()
        }
    }
    // v2.2 redesign: ayat langsung terlihat. Kepala surah
    // ringkas satu strip, semua pengaturan baca masuk satu
    // tombol Atur bacaan, murottal jadi bilah ringkas di
    // bawah (quranFrame). Tidak ada tumpukan kartu sebelum
    // ayat seperti tangkapan layar pengguna v2.1.4.
    col.addView(screenHeader(info.latinName) { goBackOr(Screen.QURAN_LIST) })
    col.addView(spacer(4))
    col.addView(text(
        "Surah ke-${info.number} \u2022 ${info.meaning} \u2022 " +
            "$total ayat \u2022 ${info.revelation}",
        12.5f, colors.muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(10))

    val headCard = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(
            if (readingTheme().id == "bawaan") darkGreen
            else colors.accent, 20f
        )
        setPadding(dp(16), dp(10), dp(16), dp(10))
    }
    val headTexts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    headTexts.addView(arabicText(info.arabicName, 24f, Color.WHITE))
    if (pageStart == 1 && QuranData.hasBasmalahHeader(info.number)) {
        val basmalahView = arabicText(
            QuranData.BASMALAH, 20f, Color.WHITE
        )
        basmalahView.text = arabicSpannable(
            QuranData.BASMALAH, true, info.number, 0,
            activeWordRange(info.number, 0, QuranData.BASMALAH)
        )
        state.quranBasmalahText = basmalahView
        headTexts.addView(basmalahView)
        headTexts.addView(text(
            "Basmalah pembuka surah, bukan ayat",
            11f, themed("#CFE8D8")
        ))
    } else if (pageStart == 1 && info.number == 9) {
        headTexts.addView(text(
            "Surah ini dimulai tanpa basmalah",
            11f, themed("#CFE8D8")
        ))
    }
    headCard.addView(
        headTexts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    headCard.addView(text(
        "Ayat $pageStart-$pageEnd\ndari $total",
        12f, Color.WHITE, bold = true
    ).apply { gravity = Gravity.CENTER })
    // Ketuk kepala surah juga membuka pemilih surah (v2.7.2).
    headCard.contentDescription =
        Lang.tr("Pindah surah, sekarang ${info.latinName}")
    headCard.isClickable = true
    headCard.isFocusable = true
    headCard.setOnClickListener { showSurahPickerSheet() }
    col.addView(headCard)
    col.addView(spacer(10))
    // Dua tombol sama lebar: pindah surah tanpa keluar layar
    // baca, dan atur bacaan. Ayat tetap langsung di bawahnya.
    val readActions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val pindahBtn = compactActionButton(
        "Pindah surah", R.drawable.ic_book
    ) { showSurahPickerSheet() }
    val aturBtn = actionButton(
        "Atur bacaan", R.drawable.ic_settings, colors.card, teal
    ) { showReadingSettingsSheet() }
    val lpPindah = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpPindah.setMargins(0, 0, dp(4), 0)
    val lpAtur = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpAtur.setMargins(dp(4), 0, 0, 0)
    readActions.addView(pindahBtn, lpPindah)
    readActions.addView(aturBtn, lpAtur)
    col.addView(readActions)
    col.addView(spacer(12))

    if (arabicAyahs.isEmpty()) {
        col.addView(text(
            "Teks Al-Qur'an belum dapat dimuat. Coba buka lagi " +
                "aplikasinya.",
            13f, muted
        ))
        return quranFrame(scroll)
    }

    val bookmarks = store().quranBookmarks().toSet()
    for (ayah in pageStart..pageEnd) {
        val card = ayahCard(
            info, ayah,
            QuranData.displayAyahText(
                info.number, ayah,
                arabicAyahs.getOrNull(ayah - 1).orEmpty()
            ),
            translationAyahs.getOrNull(ayah - 1).orEmpty(),
            bookmarked = (state.readingSurah to ayah) in bookmarks,
            highlighted = ayah == state.readingAyah
        )
        state.quranAyahCards[ayah] = card
        col.addView(card)
        col.addView(spacer(10))
    }

    // Navigasi halaman: sebelumnya | keterangan | berikutnya (simetris)
    val nav = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val prevBtn = compactActionButton("Sebelumnya", R.drawable.ic_chevron_left) {
        if (pageStart > 1) {
            openQuran(state.readingSurah, pageStart - state.quranPageSize)
        } else if (state.readingSurah > 1) {
            val prev = QuranData.surah(state.readingSurah - 1)
            openQuran(prev.number, prev.ayahCount)
        }
    }
    val nextBtn = compactActionButton("Berikutnya", R.drawable.ic_chevron_right) {
        if (pageEnd < total) {
            openQuran(state.readingSurah, pageEnd + 1)
        } else if (state.readingSurah < 114) {
            openQuran(state.readingSurah + 1, 1)
        }
    }
    val nlpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    nlpLeft.setMargins(0, 0, dp(4), 0)
    val nlpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    nlpRight.setMargins(dp(4), 0, 0, 0)
    nav.addView(prevBtn, nlpLeft)
    nav.addView(nextBtn, nlpRight)
    col.addView(nav)
    col.addView(spacer(12))
    col.addView(text(
        "Ketuk tombol putar pada ayat untuk mendengar ayat itu; " +
            "tombolnya berubah menjadi jeda dan berhenti saat " +
            "ayat itu diputar. " +
            "Ketuk kartunya untuk menandai terakhir dibaca. " +
            "Ikon penanda menyimpan ayat ke daftar penanda.",
        12f, muted
    ))
    // Ruang agar ayat terakhir tidak tertutup bilah murottal.
    col.addView(spacer(96))
    return quranFrame(scroll)
}

/** Layar baca + tombol melayang kembali ke ayat yang dibaca. */
internal fun MainActivity.quranFrame(scroll: ScrollView): View {
    val frame = FrameLayout(this).apply {
        setBackgroundColor(readingColors().bg)
        addView(
            scroll,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
    val backBtn = compactActionButton(
        "Kembali ke ayat yang dibaca", R.drawable.ic_headphones
    ) {
        state.quranFollowAyah = true
        updateQuranBackButton()
        val ayah = MurottalState.ayah
        val card = state.quranAyahCards[ayah]
        val sc = state.quranScrollView
        if (card != null && sc != null) {
            state.quranProgrammaticScroll = true
            sc.smoothScrollTo(0, (card.top - dp(90)).coerceAtLeast(0))
            sc.postDelayed({ state.quranProgrammaticScroll = false }, 700)
        } else {
            scrollQuranToAyahAfterLayout(ayah)
        }
    }
    backBtn.visibility = View.GONE
    state.quranBackToAyahBtn = backBtn
    frame.addView(
        backBtn,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        ).apply { setMargins(dp(16), 0, dp(16), dp(92)) }
    )
    // Bilah murottal ringkas menempel bawah di atas navigasi
    // (v2.2): putar/jeda besar, ayat dan qari sekarang, tombol
    // rincian. Rincian lengkap di halaman sendiri.
    val miniBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.quranMurottalBox = miniBox
    miniBox.addView(
        buildMurottalMiniBar(QuranData.surah(state.readingSurah))
    )
    frame.addView(
        miniBox,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ).apply { setMargins(dp(12), 0, dp(12), dp(12)) }
    )
    return frame
}

/** Bangun ulang layar baca sambil mempertahankan posisi gulir. */
internal fun MainActivity.rebuildQuranPreservingScroll() {
    val savedY = state.quranScrollView?.scrollY ?: 0
    showScreen(Screen.QURAN_READ)
    val scroll = state.quranScrollView ?: return
    scroll.viewTreeObserver.addOnGlobalLayoutListener(
        object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (scroll.height == 0) return
                val content = scroll.getChildAt(0)
                if (content == null || content.height == 0) return
                scroll.viewTreeObserver
                    .removeOnGlobalLayoutListener(this)
                state.quranProgrammaticScroll = true
                scroll.scrollTo(0, savedY)
                scroll.postDelayed(
                    { state.quranProgrammaticScroll = false }, 250
                )
            }
        }
    )
}

/** Kartu satu ayat: nomor + putar + penanda, teks Arab, terjemahan. */
internal fun MainActivity.ayahCard(
    info: SurahInfo, ayah: Int, arabic: String, translation: String,
    bookmarked: Boolean, highlighted: Boolean
): View {
    val nowPlaying = MurottalState.surah == info.number &&
        MurottalState.ayah == ayah &&
        (MurottalState.playing || MurottalState.loading)
    val colors = readingColors()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(
            when {
                nowPlaying -> if (readingTheme().id == "bawaan") {
                    themed("#DFF3E4")
                } else {
                    colors.bg
                }
                highlighted -> if (readingTheme().id == "bawaan") {
                    themed("#FFF8E6")
                } else {
                    colors.bg
                }
                else -> colors.card
            },
            20f
        )
        // Kartu menyesuaikan tinggi ayat, ayat panjang tampil
        // penuh dan tidak kepotong kotak (v2.1.1).
        setPadding(dp(18), dp(14), dp(18), dp(16))
        clipToPadding = false
        contentDescription = Lang.tr("${info.latinName} ayat $ayah")
        isClickable = true
        isFocusable = true
        setOnClickListener {
            state.readingAyah = ayah
            store().setQuranLastRead(state.readingSurah, ayah)
            toast("Terakhir dibaca: ${info.latinName} ayat $ayah")
            refreshQuranAyahHighlights()
        }
    }
    val headRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val ayahLabel = text(
        if (nowPlaying) {
            "${info.number}:$ayah • Sedang dibaca"
        } else {
            "${info.number}:$ayah"
        },
        12.5f, colors.accent, bold = true
    )
    state.quranAyahLabels[ayah] = ayahLabel
    headRow.addView(
        ayahLabel,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    val playIcon = icon(
        if (nowPlaying) R.drawable.ic_pause else R.drawable.ic_play,
        20, Color.WHITE, null
    )
    val playBtn = FrameLayout(this).apply {
        background = roundedBg(tealBg, 14f)
        contentDescription = Lang.tr("Putar ayat $ayah")
        isClickable = true
        isFocusable = true
        setOnClickListener { onAyahPlayTap(info, ayah) }
        addView(
            playIcon,
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    state.quranAyahPlayBtns[ayah] = playBtn
    state.quranAyahPlayIcons[ayah] = playIcon
    headRow.addView(playBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
    // Berhenti langsung dari kartu ayat yang sedang diputar,
    // tidak perlu naik ke panel atas (permintaan pengguna).
    val stopBtn = FrameLayout(this).apply {
        background = roundedBg(themed("#FDE8E8"), 14f)
        contentDescription = Lang.tr("Berhenti")
        isClickable = true
        isFocusable = true
        visibility = View.GONE
        setOnClickListener {
            MurottalService.send(
                this@ayahCard,
                Intent(this@ayahCard, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_STOP)
            )
        }
        addView(
            icon(R.drawable.ic_stop, 20, themed("#B3261E"), null),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    state.quranAyahStopBtns[ayah] = stopBtn
    headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    headRow.addView(stopBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
    headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    val tafsirBtn = FrameLayout(this).apply {
        background = roundedBg(themed("#EAF4F2"), 14f)
        contentDescription = "Tafsir ayat $ayah"
        isClickable = true
        isFocusable = true
        setOnClickListener {
            state.tafsirSurah = info.number
            state.tafsirAyah = ayah
            state.tafsirStatus = null
            showScreen(Screen.QURAN_TAFSIR)
        }
        addView(
            icon(R.drawable.ic_notes, 20, teal, null),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    headRow.addView(tafsirBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
    headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    val pinBtn = FrameLayout(this).apply {
        background = roundedBg(
            if (bookmarked) themed("#FFF3D6")
            else themed("#F1E4C8"), 14f
        )
        contentDescription = if (bookmarked) {
            "Hapus penanda ayat $ayah"
        } else {
            "Tandai ayat $ayah"
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            val nowBookmarked = store().toggleQuranBookmark(state.readingSurah, ayah)
            toast(
                if (nowBookmarked) "Ayat ditandai"
                else "Penanda ayat dihapus"
            )
            rebuildQuranPreservingScroll()
        }
        addView(
            icon(
                R.drawable.ic_pin, 20,
                if (bookmarked) themed("#9A6B12") else muted, null
            ),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    headRow.addView(pinBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(headRow)
    card.addView(spacer(6))
    val arabicView = if (quranHighlightOn()) {
        highlightedArabicText(
            arabic, quranArabicSize(), colors.ink, colors.dark,
            surah = info.number, ayah = ayah
        )
    } else {
        arabicText(arabic, quranArabicSize(), colors.ink)
    }
    // Kata yang sedang dibaca murottal tersorot lembut di
    // dalam kalimat ayat yang utuh (v2.1.3).
    arabicView.text = arabicSpannable(
        arabic, colors.dark, info.number, ayah,
        activeWordRange(info.number, ayah, arabic)
    )
    arabicView.movementMethod =
        android.text.method.LinkMovementMethod.getInstance()
    arabicView.highlightColor = Color.TRANSPARENT
    state.quranAyahTexts[ayah] = arabicView
    card.addView(arabicView)
    if (quranShowTranslation() && translation.isNotEmpty()) {
        card.addView(spacer(10))
        card.addView(
            text(translation, quranLatinSize(), colors.muted)
                .apply { setLineSpacing(0f, 1.4f) }
        )
    }
    updateAyahButtons(ayah)
    return card
}

/**
 * Lembar bawah Atur bacaan (v2.2): huruf Arab, arti tampil,
 * warna tajwid dan legendanya, tema baca, sorotan kata.
 * Semua pengaturan baca di satu tempat, layar baca bersih.
 */
/**
 * Pemilih surah cepat dari dalam layar baca (v2.7.2): lembar
 * bawah berisi surah sebelumnya/berikutnya, lompat ayat surah
 * ini, dan pencarian 114 surah. Memilih surah membuka layar
 * baca surah itu; tombol kembali pulang ke halaman baca
 * sebelumnya persis (riwayat openQuran), penanda terakhir
 * dibaca mengikuti surah tujuan.
 */
internal fun MainActivity.showSurahPickerSheet() {
    val dialog = Dialog(this)
    val info = QuranData.surah(state.readingSurah)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 28f)
        setPadding(dp(20), dp(10), dp(20), dp(18))
    }
    val handle = View(this).apply {
        background = roundedBg(themed("#D8CFBC"), 999f)
    }
    root.addView(LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        addView(handle, LinearLayout.LayoutParams(dp(44), dp(5)))
    })
    root.addView(spacer(12))
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        iconCircle(R.drawable.ic_book, 44, 22, themed("#EAF4F2"), teal),
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    head.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
    val headTexts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    headTexts.addView(text("Pindah surah", 18f, ink, bold = true))
    headTexts.addView(text(
        "Sekarang ${info.latinName} ayat ${state.readingAyah}",
        12f, muted
    ).apply { maxLines = 1 })
    head.addView(
        headTexts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    val close = FrameLayout(this).apply {
        background = roundedBg(themed("#F1E4C8"), 14f)
        contentDescription = Lang.tr("Tutup")
        isClickable = true
        isFocusable = true
        setOnClickListener { dialog.dismiss() }
        addView(
            icon(R.drawable.ic_close, 20, muted, null),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    head.addView(close, LinearLayout.LayoutParams(dp(44), dp(44)))
    root.addView(head)
    root.addView(spacer(12))

    // Surah sebelumnya | berikutnya, sama lebar.
    val prevNext = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val prevInfo = if (state.readingSurah > 1) {
        QuranData.surah(state.readingSurah - 1)
    } else null
    val nextInfo = if (state.readingSurah < 114) {
        QuranData.surah(state.readingSurah + 1)
    } else null
    val prevBtn = compactActionButton(
        prevInfo?.latinName ?: "Awal", R.drawable.ic_chevron_left
    ) {
        if (prevInfo != null) {
            dialog.dismiss()
            openQuran(prevInfo.number, 1)
        }
    }
    val nextBtn = compactActionButton(
        nextInfo?.latinName ?: "Akhir", R.drawable.ic_chevron_right
    ) {
        if (nextInfo != null) {
            dialog.dismiss()
            openQuran(nextInfo.number, 1)
        }
    }
    if (prevInfo == null) prevBtn.alpha = 0.45f
    if (nextInfo == null) nextBtn.alpha = 0.45f
    val lpPrev = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpPrev.setMargins(0, 0, dp(4), 0)
    val lpNext = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpNext.setMargins(dp(4), 0, 0, 0)
    prevNext.addView(prevBtn, lpPrev)
    prevNext.addView(nextBtn, lpNext)
    root.addView(prevNext)
    root.addView(spacer(12))

    // Lompat ayat di surah ini.
    val jumpRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val jumpInput = EditText(this).apply {
        hint = Lang.tr("Ayat 1-${info.ayahCount}")
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = roundedBg(themed("#F1E4C8"), 14f)
        inputType = InputType.TYPE_CLASS_NUMBER
        maxLines = 1
        setPadding(dp(14), dp(12), dp(14), dp(12))
        contentDescription = Lang.tr("Nomor ayat tujuan")
    }
    jumpRow.addView(
        jumpInput,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    jumpRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    jumpRow.addView(smallButton("Lompat") {
        val tujuan = jumpInput.text.toString().filter { it.isDigit() }
            .toIntOrNull()
        if (tujuan == null || tujuan !in 1..info.ayahCount) {
            toast("Ayatnya 1 sampai ${info.ayahCount}")
        } else {
            dialog.dismiss()
            openQuran(info.number, tujuan)
        }
    })
    root.addView(jumpRow)
    root.addView(spacer(12))

    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    fun refreshList(query: String) {
        listBox.removeAllViews()
        val results = QuranData.searchSurahs(query)
        if (results.isEmpty()) {
            listBox.addView(text(
                "Surah tidak ditemukan. Coba nama atau nomor lain.",
                13f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        for (surah in results) {
            listBox.addView(surahRow(surah) {
                dialog.dismiss()
                openQuran(surah.number, 1)
            })
            listBox.addView(spacer(8))
        }
    }
    root.addView(searchBox("Cari surah, arti, atau nomor...", "") { query ->
        refreshList(query)
    })
    root.addView(spacer(12))
    refreshList("")
    val listScroll = ScrollView(this).apply { addView(listBox) }
    root.addView(
        listScroll,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            (resources.displayMetrics.heightPixels * 0.42).toInt()
        )
    )
    dialog.setContentView(root)
    dialog.window?.apply {
        setBackgroundDrawable(
            android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
        )
        setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        setGravity(Gravity.BOTTOM)
        setDimAmount(0.45f)
    }
    dialog.show()
    // Gulir daftar ke surah yang sedang dibaca.
    listScroll.post {
        val index = QuranData.searchSurahs("")
            .indexOfFirst { it.number == state.readingSurah }
        if (index > 2) listScroll.scrollTo(0, dp(68) * (index - 1))
    }
}
