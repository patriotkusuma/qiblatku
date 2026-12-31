package id.qiblatku.app.quran

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.io.File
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

// =====================================================================
// Al-Qur'an mendalam offline (v2.6.0): cari ayat, mushaf per
// halaman, tafsir Jalalayn Bahasa Indonesia paket unduhan.
// Pencarian dan mushaf sepenuhnya offline dari teks yang sudah
// ada. Tafsir diunduh per surah hanya atas ketukan pengguna,
// ukuran tampil sebelum unduh, tersimpan lokal, dapat dihapus,
// dan sesudah itu dibaca tanpa internet. Sumber dan ketentuan
// tafsir dicatat di QuranDeepLogic dan CREDITS.md.
// =====================================================================

/** Strip tiga tombol sama lebar di daftar Al-Qur'an. */
internal fun MainActivity.quranDeepStrip(): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val tombol = listOf(
        Triple("Cari ayat", R.drawable.ic_search) {
            showScreen(Screen.QURAN_SEARCH)
        },
        Triple("Mushaf", R.drawable.ic_book) {
            val terakhir = store().quranLastRead()
            if (terakhir != null) {
                state.mushafPage = QuranDeepLogic.halamanDariAyat(
                    terakhir.first, terakhir.second
                )
            }
            showScreen(Screen.QURAN_MUSHAF)
        },
        Triple("Tafsir", R.drawable.ic_notes) {
            val terakhir = store().quranLastRead()
            if (terakhir != null) {
                state.tafsirSurah = terakhir.first
                state.tafsirAyah = terakhir.second
            }
            showScreen(Screen.QURAN_TAFSIR)
        }
    )
    tombol.forEachIndexed { index, (label, ikon, aksi) ->
        val btn = compactActionButton(label, ikon) { aksi() }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(
            if (index == 0) 0 else dp(4), 0,
            if (index == tombol.lastIndex) 0 else dp(4), 0
        )
        row.addView(btn, lp)
    }
    return row
}

internal fun MainActivity.buildQuranSearch(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Cari Ayat") { goBackOr(Screen.QURAN_LIST) })
    col.addView(spacer(6))
    col.addView(text(
        "Cari kata di arti Bahasa Indonesia atau teks Arab. " +
            "Teks Arab boleh tanpa harakat. Pencarian berjalan " +
            "di HP ini saja, tanpa internet.",
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(12))
    col.addView(searchBox(
        "Mis. sabar, bertakwa, atau الرحمن",
        state.quranSearchQuery
    ) { query ->
        state.quranSearchQuery = query
        val token = ++state.quranSearchToken
        state.quranSearchBox?.postDelayed({
            if (token == state.quranSearchToken &&
                state.screen == Screen.QURAN_SEARCH
            ) {
                refreshQuranSearch()
            }
        }, 250)
    })
    col.addView(spacer(12))
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.quranSearchBox = box
    col.addView(box)
    refreshQuranSearch()
    return scroll
}

internal fun MainActivity.refreshQuranSearch() {
    val box = state.quranSearchBox ?: return
    box.removeAllViews()
    val kata = state.quranSearchQuery.trim()
    if (kata.isEmpty()) {
        box.addView(text(
            "Ketik kata yang ingin dicari, lalu ketuk hasilnya " +
                "untuk membuka ayat itu.",
            13f, muted
        ).apply {
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.4f)
        })
        return
    }
    val pencarian = QuranDeepLogic.cariAyat(
        kata, quranArabic(), quranTranslation()
    )
    if (pencarian.terlaluPendek) {
        box.addView(text(
            "Kata pencariannya masih terlalu pendek. " +
                "Ketik minimal 3 huruf.",
            13f, muted
        ).apply { gravity = Gravity.CENTER })
        return
    }
    if (pencarian.totalCocok == 0) {
        box.addView(text(
            "Tidak ditemukan ayat dengan kata \"$kata\". " +
                "Coba kata lain, atau periksa ejaannya.",
            13f, muted
        ).apply {
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.4f)
        })
        return
    }
    box.addView(text(
        if (pencarian.totalCocok > pencarian.hasil.size) {
            "Ditemukan ${pencarian.totalCocok} ayat, " +
                "menampilkan ${pencarian.hasil.size} pertama. " +
                "Tambah kata agar hasilnya lebih sedikit."
        } else {
            "Ditemukan ${pencarian.totalCocok} ayat."
        },
        12.5f, muted, bold = true
    ))
    box.addView(spacer(10))
    for (hasil in pencarian.hasil) {
        box.addView(quranSearchResultCard(hasil, kata))
        box.addView(spacer(8))
    }
}

internal fun MainActivity.quranSearchResultCard(
    hasil: QuranDeepLogic.HasilCari, kata: String
): View {
    val info = QuranData.surah(hasil.surah)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(16), dp(12), dp(16), dp(12))
        contentDescription =
            "${info.latinName} ayat ${hasil.ayat}"
        isClickable = true
        isFocusable = true
        setOnClickListener { openQuran(hasil.surah, hasil.ayat) }
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        text(
            "${info.latinName} ${hasil.surah}:${hasil.ayat}",
            14.5f, teal, bold = true
        ),
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    head.addView(text(
        when {
            hasil.cocokArti && hasil.cocokArab -> "Arti & Arab"
            hasil.cocokArab -> "Teks Arab"
            else -> "Arti"
        },
        11.5f, muted, bold = true
    ))
    card.addView(head)
    if (hasil.potonganArab.isNotEmpty()) {
        card.addView(spacer(4))
        card.addView(arabicText(hasil.potonganArab, 20f))
    }
    if (hasil.potonganArti.isNotEmpty()) {
        card.addView(spacer(6))
        val artiView = text(hasil.potonganArti, 13f, ink).apply {
            setLineSpacing(0f, 1.4f)
        }
        // Sorot kata yang dicari di potongan arti, bila
        // ejaannya sama persis dengan teks terjemahan.
        val idx = hasil.potonganArti.indexOf(kata, ignoreCase = true)
        if (idx >= 0) {
            val span = android.text.SpannableString(
                hasil.potonganArti
            )
            span.setSpan(
                android.text.style.ForegroundColorSpan(teal),
                idx, idx + kata.length,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            span.setSpan(
                android.text.style.StyleSpan(Typeface.BOLD),
                idx, idx + kata.length,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            artiView.text = span
        }
        card.addView(artiView)
    }
    return card
}

internal fun MainActivity.buildQuranMushaf(): View {
    val isi = QuranDeepLogic.isiHalaman(state.mushafPage)
    state.mushafPage = isi.halaman
    val colors = readingColors()
    val (scroll, col) = scrollColumn()
    scroll.setBackgroundColor(colors.bg)
    col.addView(screenHeader("Mushaf") { goBackOr(Screen.QURAN_LIST) })
    col.addView(spacer(6))
    col.addView(text(
        "Baca per halaman seperti mushaf cetak Madinah, " +
            "604 halaman. Ketuk ayat untuk membukanya di " +
            "layar baca biasa.",
        12.5f, colors.muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(12))

    val awal = isi.ayat.first()
    val akhir = isi.ayat.last()
    val strip = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(
            if (readingTheme().id == "bawaan") darkGreen
            else colors.accent, 20f
        )
        setPadding(dp(16), dp(12), dp(16), dp(12))
    }
    val stripTexts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    stripTexts.addView(text(
        "Halaman ${isi.halaman} dari 604",
        17f, Color.WHITE, bold = true
    ))
    stripTexts.addView(text(
        "Juz ${isi.juz} • ${QuranData.surah(awal.first).latinName} " +
            "ayat ${awal.second} sampai " +
            "${QuranData.surah(akhir.first).latinName} " +
            "ayat ${akhir.second}",
        12f, themed("#CFE8D8")
    ).apply { setLineSpacing(0f, 1.35f) })
    strip.addView(
        stripTexts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    strip.addView(text(
        isi.halaman.toString(), 22f, Color.WHITE, bold = true
    ).apply { gravity = Gravity.CENTER })
    col.addView(strip)
    col.addView(spacer(10))

    val lompatRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val lompatHalaman = compactActionButton(
        "Lompat halaman", R.drawable.ic_search
    ) { showMushafPageDialog() }
    val lompatJuz = compactActionButton(
        "Lompat juz", R.drawable.ic_list_music
    ) { showMushafJuzDialog() }
    val lpLeft = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpLeft.setMargins(0, 0, dp(4), 0)
    val lpRight = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpRight.setMargins(dp(4), 0, 0, 0)
    lompatRow.addView(lompatHalaman, lpLeft)
    lompatRow.addView(lompatJuz, lpRight)
    col.addView(lompatRow)
    col.addView(spacer(12))

    // Isi halaman: ayat utuh menyambung dari kanan, basmalah
    // kepala surah tanpa nomor, penanda ayat kecil di akhir.
    val halamanCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(colors.card, 22f)
        setPadding(dp(18), dp(14), dp(18), dp(16))
    }
    var surahSebelumnya = -1
    for ((surah, ayat) in isi.ayat) {
        val info = QuranData.surah(surah)
        if (surah != surahSebelumnya && ayat == 1) {
            if (surahSebelumnya != -1) halamanCard.addView(spacer(10))
            halamanCard.addView(arabicText(
                info.arabicName, 22f, colors.accent
            ))
            halamanCard.addView(text(
                "Surah ${info.latinName} • ${info.ayahCount} ayat",
                11.5f, colors.muted, bold = true
            ).apply { gravity = Gravity.CENTER })
            if (QuranData.hasBasmalahHeader(surah)) {
                halamanCard.addView(arabicText(
                    QuranData.BASMALAH, 20f, colors.ink
                ))
                halamanCard.addView(text(
                    "Basmalah pembuka surah, bukan ayat",
                    11f, colors.muted
                ).apply { gravity = Gravity.CENTER })
            } else if (surah == 9) {
                halamanCard.addView(text(
                    "Surah ini dimulai tanpa basmalah",
                    11f, colors.muted
                ).apply { gravity = Gravity.CENTER })
            }
            halamanCard.addView(spacer(6))
        }
        surahSebelumnya = surah
        val teksArab = QuranData.displayAyahText(
            surah, ayat,
            quranArabic()[surah]?.getOrNull(ayat - 1).orEmpty()
        )
        val ayatView = arabicText(
            teksArab, quranArabicSize(), colors.ink
        )
        ayatView.contentDescription =
            "${info.latinName} ayat $ayat, ketuk untuk membuka"
        ayatView.isClickable = true
        ayatView.isFocusable = true
        ayatView.setOnClickListener {
            store().setQuranLastRead(surah, ayat)
            openQuran(surah, ayat)
        }
        halamanCard.addView(ayatView)
        halamanCard.addView(text(
            "$surah:$ayat", 11.5f, colors.accent, bold = true
        ).apply { gravity = Gravity.CENTER })
        halamanCard.addView(spacer(8))
    }
    col.addView(halamanCard)
    col.addView(spacer(12))

    val nav = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val prevBtn = compactActionButton(
        "Sebelumnya", R.drawable.ic_chevron_left
    ) {
        if (state.mushafPage > 1) {
            pushHistory()
            state.mushafPage--
            simpanTerakhirDariMushaf()
            showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
        }
    }
    val nextBtn = compactActionButton(
        "Berikutnya", R.drawable.ic_chevron_right
    ) {
        if (state.mushafPage < QuranDeepLogic.TOTAL_HALAMAN) {
            pushHistory()
            state.mushafPage++
            simpanTerakhirDariMushaf()
            showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
        }
    }
    val nlpLeft = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    nlpLeft.setMargins(0, 0, dp(4), 0)
    val nlpRight = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    nlpRight.setMargins(dp(4), 0, 0, 0)
    nav.addView(prevBtn, nlpLeft)
    nav.addView(nextBtn, nlpRight)
    col.addView(nav)
    col.addView(spacer(10))
    col.addView(text(
        "Nomor halaman dan juz mengikuti mushaf Madinah. " +
            "Terakhir dibaca ikut berpindah mengikuti halaman " +
            "yang dibuka.",
        12f, colors.muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return scroll
}

/** Penanda terakhir dibaca mengikuti awal halaman mushaf. */
internal fun MainActivity.simpanTerakhirDariMushaf() {
    val awal = QuranDeepLogic.isiHalaman(state.mushafPage).ayat.first()
    store().setQuranLastRead(awal.first, awal.second)
}

internal fun MainActivity.showMushafPageDialog() {
    var masukan = state.mushafPage.toString()
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(numberInput("Nomor halaman (1 sampai 604)", masukan, false) {
            masukan = it
        })
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Lompat halaman"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Buka")) { _, _ ->
            val halaman = masukan.trim().toIntOrNull()
            if (halaman == null || halaman !in 1..604) {
                toast("Nomor halaman harus 1 sampai 604")
            } else {
                pushHistory()
                state.mushafPage = halaman
                simpanTerakhirDariMushaf()
                showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.showMushafJuzDialog() {
    val labels = (1..30).map { juz ->
        val awal = QuranDeepLogic.AWAL_JUZ[juz - 1]
        "Juz $juz — ${QuranData.surah(awal.first).latinName} " +
            "ayat ${awal.second}"
    }.toTypedArray()
    val sekarang = QuranDeepLogic.isiHalaman(state.mushafPage).juz
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Lompat juz"))
        .setSingleChoiceItems(labels, sekarang - 1) { dialog, which ->
            dialog.dismiss()
            pushHistory()
            state.mushafPage = QuranDeepLogic.halamanAwalJuz(which + 1)
            simpanTerakhirDariMushaf()
            showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

// ---- Tafsir: berkas lokal per surah di penyimpanan aplikasi ----

internal fun MainActivity.tafsirFile(surah: Int): File {
    val dir = File(filesDir, "tafsir-jalalayn-id")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, "surah-$surah.json")
}

/** Tafsir surah yang sudah terunduh dan utuh, atau null. */
internal fun MainActivity.tafsirTerunduh(surah: Int): List<QuranDeepLogic.AyatTafsir>? {
    val file = tafsirFile(surah)
    if (!file.exists()) return null
    return try {
        val data = file.readBytes()
        if (!QuranDeepLogic.tafsirUtuh(surah, data)) return null
        QuranDeepLogic.parseTafsir(
            data.toString(Charsets.UTF_8), surah
        ).ifEmpty { null }
    } catch (_: Exception) {
        null
    }
}

internal fun MainActivity.unduhTafsir(surah: Int) {
    if (state.tafsirDownloading) return
    state.tafsirDownloading = true
    state.tafsirStatus = "Mengunduh tafsir " +
        "${QuranData.surah(surah).latinName}..."
    showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
    Thread {
        var berhasil = false
        for (url in QuranDeepLogic.urlTafsir(surah)) {
            try {
                val connection = java.net.URL(url).openConnection()
                    as java.net.HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.setRequestProperty(
                    "User-Agent",
                    "Qiblatku/${appVersionName()} " +
                        "(+https://patriotkusuma.github.io/qiblatku/)"
                )
                val data = connection.inputStream.use { it.readBytes() }
                connection.disconnect()
                if (QuranDeepLogic.tafsirUtuh(surah, data) &&
                    QuranDeepLogic.parseTafsir(
                        data.toString(Charsets.UTF_8), surah
                    ).isNotEmpty()
                ) {
                    val file = tafsirFile(surah)
                    val sementara = File(file.parentFile, file.name + ".tmp")
                    sementara.writeBytes(data)
                    if (file.exists()) file.delete()
                    berhasil = sementara.renameTo(file)
                    if (berhasil) break
                }
            } catch (_: Exception) {
                // Coba alamat cadangan berikutnya.
            }
        }
        runOnUiThread {
            state.tafsirDownloading = false
            state.tafsirStatus = if (berhasil) {
                "Tafsir ${QuranData.surah(surah).latinName} " +
                    "tersimpan. Sekarang bisa dibaca tanpa internet."
            } else {
                "Unduhan belum berhasil. Periksa internet, " +
                    "lalu coba lagi."
            }
            if (state.screen == Screen.QURAN_TAFSIR) {
                showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
            }
        }
    }.start()
}

internal fun MainActivity.buildQuranTafsir(): View {
    val info = QuranData.surah(state.tafsirSurah)
    state.tafsirAyah = state.tafsirAyah.coerceIn(1, info.ayahCount)
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Tafsir") { goBackOr(Screen.QURAN_LIST) })
    col.addView(spacer(6))
    col.addView(text(
        "Tafsir Jalalayn Bahasa Indonesia, penjelasan ringkas " +
            "per ayat karya Imam Jalaluddin al-Mahalli dan " +
            "Imam Jalaluddin as-Suyuti.",
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(12))

    // Pemilih surah: sebelum | nama surah | berikut (simetris).
    val pilihRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val prevSurah = compactActionButton(
        "Surah sebelum", R.drawable.ic_chevron_left
    ) {
        if (state.tafsirSurah > 1) {
            pushHistory()
            state.tafsirSurah--
            state.tafsirAyah = 1
            state.tafsirStatus = null
            showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
        }
    }
    val nextSurah = compactActionButton(
        "Surah berikut", R.drawable.ic_chevron_right
    ) {
        if (state.tafsirSurah < 114) {
            pushHistory()
            state.tafsirSurah++
            state.tafsirAyah = 1
            state.tafsirStatus = null
            showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
        }
    }
    val plpLeft = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    plpLeft.setMargins(0, 0, dp(4), 0)
    val plpRight = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    plpRight.setMargins(dp(4), 0, 0, 0)
    pilihRow.addView(prevSurah, plpLeft)
    pilihRow.addView(nextSurah, plpRight)
    col.addView(pilihRow)
    col.addView(spacer(10))
    col.addView(actionButton(
        "Pilih surah: ${info.latinName} (${info.number})",
        R.drawable.ic_list_music, cardColor, teal
    ) { showTafsirSurahDialog() })
    col.addView(spacer(12))

    val terunduh = tafsirTerunduh(state.tafsirSurah)
    if (terunduh == null) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(sectionHeader(
            R.drawable.ic_download,
            "Tafsir ${info.latinName} belum diunduh"
        ))
        card.addView(spacer(8))
        card.addView(text(
            "Unduh sekali sebesar " +
                "${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(state.tafsirSurah))} " +
                "untuk ${info.ayahCount} ayat surah ini. " +
                "Sesudah itu tafsirnya bisa dibaca tanpa " +
                "internet dan dapat dihapus kapan saja. " +
                "Unduhan memakai kuota internet.",
            13f, ink
        ).apply { setLineSpacing(0f, 1.4f) })
        card.addView(spacer(12))
        card.addView(actionButton(
            if (state.tafsirDownloading) "Sedang mengunduh..."
            else "Unduh tafsir ${info.latinName} " +
                "(${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(state.tafsirSurah))})",
            R.drawable.ic_download, tealBg, Color.WHITE
        ) { unduhTafsir(state.tafsirSurah) })
        col.addView(card)
    } else {
        col.addView(text(
            "Tafsir ${info.latinName} sudah tersimpan di HP " +
                "ini (${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(state.tafsirSurah))}). " +
                "Bisa dibaca tanpa internet.",
            12.5f, muted, bold = true
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(10))
        val byAyah = terunduh.associateBy { it.ayat }
        for (ayat in 1..info.ayahCount) {
            val tafsir = byAyah[ayat] ?: continue
            col.addView(tafsirAyahCard(info, ayat, tafsir.teks))
            col.addView(spacer(10))
        }
        col.addView(actionButton(
            "Hapus unduhan tafsir ${info.latinName}",
            R.drawable.ic_trash, themed("#F7E3E3"),
            themed("#9B2C2C")
        ) { confirmHapusTafsir(info) })
        col.addView(spacer(10))
    }
    state.tafsirStatus?.let { status ->
        col.addView(text(status, 12.5f, teal, bold = true).apply {
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(10))
    }
    col.addView(text(
        "Sumber teks: Tanzil (tanzil.net), Tafsir Jalalayn " +
            "Bahasa Indonesia. Ketentuan sumbernya: hanya " +
            "untuk penggunaan non-komersial; Qiblatku gratis " +
            "tanpa iklan dan pembayaran. Tafsir ini penjelasan " +
            "ringkas, bukan fatwa; untuk pendalaman, belajar " +
            "dengan guru tetap terbaik.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.4f) })
    return scroll
}

internal fun MainActivity.tafsirAyahCard(
    info: SurahInfo, ayat: Int, teksTafsir: String
): View {
    val terpilih = ayat == state.tafsirAyah
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(
            if (terpilih) themed("#FFF8E6") else cardColor, 20f
        )
        setPadding(dp(18), dp(14), dp(18), dp(16))
    }
    card.addView(text(
        "${info.latinName} ${info.number}:$ayat",
        13f, teal, bold = true
    ))
    val teksArab = QuranData.displayAyahText(
        info.number, ayat,
        quranArabic()[info.number]?.getOrNull(ayat - 1).orEmpty()
    )
    if (ayat == 1 && QuranData.hasBasmalahHeader(info.number)) {
        card.addView(spacer(4))
        card.addView(arabicText(QuranData.BASMALAH, 20f))
        card.addView(text(
            "Basmalah pembuka surah, bukan ayat", 11f, muted
        ).apply { gravity = Gravity.CENTER })
    }
    if (teksArab.isNotEmpty()) {
        card.addView(spacer(4))
        card.addView(arabicText(teksArab, quranArabicSize()))
    }
    val arti = quranTranslation()[info.number]
        ?.getOrNull(ayat - 1).orEmpty()
    if (arti.isNotEmpty()) {
        card.addView(spacer(6))
        card.addView(text(arti, 13f, muted).apply {
            setLineSpacing(0f, 1.4f)
        })
    }
    card.addView(spacer(8))
    card.addView(text("Tafsirnya", 12.5f, teal, bold = true))
    card.addView(spacer(4))
    card.addView(text(teksTafsir, 14f, ink).apply {
        setLineSpacing(0f, 1.5f)
    })
    card.addView(spacer(8))
    card.addView(text(
        "Ketuk untuk membuka ayat ini di layar baca",
        11.5f, muted
    ))
    card.isClickable = true
    card.isFocusable = true
    card.contentDescription = "Tafsir ${info.latinName} ayat $ayat"
    card.setOnClickListener { openQuran(info.number, ayat) }
    return card
}

internal fun MainActivity.showTafsirSurahDialog() {
    val labels = QuranData.SURAHS.map {
        "${it.number}. ${it.latinName} (${it.ayahCount} ayat)"
    }.toTypedArray()
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Pilih surah"))
        .setSingleChoiceItems(labels, state.tafsirSurah - 1) { dialog, which ->
            dialog.dismiss()
            pushHistory()
            state.tafsirSurah = which + 1
            state.tafsirAyah = 1
            state.tafsirStatus = null
            showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.confirmHapusTafsir(info: SurahInfo) {
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Hapus unduhan tafsir?"))
        .setMessage(
            "Tafsir ${info.latinName} yang tersimpan di HP ini " +
                "akan dihapus. Ayat dan artinya tetap ada, dan " +
                "tafsirnya bisa diunduh lagi kapan saja."
        )
        .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
            try {
                tafsirFile(info.number).delete()
            } catch (_: Exception) {
            }
            state.tafsirStatus =
                "Unduhan tafsir ${info.latinName} sudah dihapus."
            showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}
