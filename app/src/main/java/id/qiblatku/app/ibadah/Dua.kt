package id.qiblatku.app.ibadah

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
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

internal fun MainActivity.buildDua(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Do'a Harian") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    col.addView(text(
        "${DuaData.ALL.size} do'a pilihan, bisa dibaca tanpa internet dengan " +
            "teks Arab, transliterasi, terjemahan, dan rujukan.",
        12.5f, muted
    ))
    col.addView(spacer(12))
    col.addView(searchBox("Cari do'a...", state.duaQuery) { query ->
        state.duaQuery = query
        refreshDuaList()
    })
    col.addView(spacer(12))

    // Chip kategori: dua baris, empat kolom sama lebar.
    for (rowCats in DuaData.CATEGORIES.chunked(4)) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (cat in rowCats) {
            val selected = cat == state.duaCategory
            val chip = TextView(this).apply {
                // Label chip dipendekkan agar muat empat kolom di 320dp.
                text = if (cat == "Kebaikan Dunia-Akhirat") "Kebaikan" else cat
                textSize = 11.5f
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else teal)
                background = roundedBg(
                    if (selected) tealBg else themed("#EAF4F2"), 14f
                )
                contentDescription = Lang.tr("Kategori $cat")
                isClickable = true
                isFocusable = true
                setPadding(dp(4), dp(6), dp(4), dp(6))
                setOnClickListener {
                    state.duaCategory = cat
                    showScreen(Screen.DOA)
                }
            }
            val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
            lp.setMargins(dp(3), dp(3), dp(3), dp(3))
            row.addView(chip, lp)
        }
        col.addView(row)
    }
    col.addView(spacer(10))

    val listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    state.duaListBox = listBox
    col.addView(listBox)
    refreshDuaList()
    return scroll
}

internal fun MainActivity.refreshDuaList() {
    val box = state.duaListBox ?: return
    box.removeAllViews()
    val store = store()
    val favorites = store.favoriteDuaIds()

    // Terakhir dibaca (hanya pada tampilan awal tanpa pencarian).
    if (state.duaQuery.isBlank() && state.duaCategory == "Semua") {
        val recent = store.recentDuaIds(3).mapNotNull { DuaData.byId(it) }
        if (recent.isNotEmpty()) {
            box.addView(sectionHeader(R.drawable.ic_history, "Terakhir dibaca"))
            box.addView(spacer(8))
            for (dua in recent) {
                box.addView(duaRow(dua, dua.id in favorites))
                box.addView(spacer(8))
            }
            box.addView(spacer(6))
        }
    }

    val results = DuaData.search(state.duaQuery, state.duaCategory, favorites)
    if (results.isEmpty()) {
        box.addView(text(
            when {
                state.duaCategory == "Favorit" && state.duaQuery.isBlank() ->
                    "Belum ada do'a favorit. Ketuk ikon bintang pada " +
                        "do'a untuk menyimpannya di sini."
                else -> "Tidak ada do'a yang cocok dengan pencarian."
            },
            13.5f, muted
        ).apply { gravity = Gravity.CENTER })
        return
    }
    for (dua in results) {
        box.addView(duaRow(dua, dua.id in favorites))
        box.addView(spacer(8))
    }
}

internal fun MainActivity.duaRow(dua: Dua, isFavorite: Boolean): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(14), dp(10), dp(8), dp(10))
        contentDescription = Lang.tr("Buka do'a ${dua.title}")
        isClickable = true
        setOnClickListener {
            state.selectedDuaId = dua.id
            store().markDuaRead(dua.id)
            showScreen(Screen.DOA_DETAIL)
        }
    }
    card.addView(
        iconCircle(R.drawable.ic_doa, 40, 20, themed("#E3F2E6"), greenText),
        LinearLayout.LayoutParams(dp(40), dp(40))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(6), 0)
    }
    texts.addView(text(dua.title, 15f, ink, bold = true).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    texts.addView(text("${dua.category} • ${dua.source}", 11.5f, muted).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    card.addView(
        texts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    val star = FrameLayout(this).apply {
        contentDescription = if (isFavorite) {
            "Hapus ${dua.title} dari favorit"
        } else {
            "Jadikan ${dua.title} favorit"
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            store().toggleFavoriteDua(dua.id)
            refreshDuaList()
        }
        addView(
            icon(
                R.drawable.ic_star, 22,
                if (isFavorite) themed("#C98A1B") else muted, null
            ),
            FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
        )
    }
    card.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
    return card
}

internal fun MainActivity.duaArabicSize(): Float {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    return prefs.getFloat("dua_arabic_size", 26f).coerceIn(20f, 40f)
}

internal fun MainActivity.buildDuaDetail(): View {
    val dua = state.selectedDuaId?.let { DuaData.byId(it) }
        ?: return buildDua()
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader(dua.title) { goBackOr(Screen.DOA) })
    col.addView(spacer(8))
    col.addView(text("${dua.category} • ${dua.source}", 12.5f, muted).apply {
        setPadding(dp(54), 0, 0, 0)
    })
    col.addView(spacer(14))

    val colors = readingColors()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(colors.card, 22f)
        setPadding(dp(18), dp(18), dp(18), dp(18))
    }
    // Teks Arab: kanan-ke-kiri, harakat utuh, ukuran dapat diperbesar.
    card.addView(TextView(this).apply {
        text = dua.arabic
        textSize = duaArabicSize()
        setTextColor(colors.ink)
        typeface = arabicTypeface()
        layoutDirection = View.LAYOUT_DIRECTION_RTL
        textDirection = View.TEXT_DIRECTION_RTL
        gravity = Gravity.RIGHT
        setLineSpacing(0f, readingLineSpacing())
        includeFontPadding = true
    })
    card.addView(spacer(16))
    card.addView(text("Transliterasi", 12f, colors.accent, bold = true))
    card.addView(spacer(4))
    card.addView(text(dua.transliteration, quranLatinSize(), colors.ink).apply {
        setLineSpacing(0f, 1.35f)
    })
    card.addView(spacer(14))
    card.addView(text("Terjemahan", 12f, colors.accent, bold = true))
    card.addView(spacer(4))
    card.addView(text(dua.translation, quranLatinSize(), colors.ink).apply {
        setLineSpacing(0f, 1.35f)
    })
    if (dua.note != null) {
        card.addView(spacer(14))
        card.addView(text("Catatan", 12f, colors.accent, bold = true))
        card.addView(spacer(4))
        card.addView(text(dua.note, 13f, colors.muted).apply {
            setLineSpacing(0f, 1.3f)
        })
    }
    card.addView(spacer(14))
    card.addView(text("Rujukan: ${dua.source}", 12.5f, colors.muted, bold = true))
    col.addView(card)
    col.addView(spacer(14))

    // Baris aksi: favorit | ukuran huruf | bagikan (tiga kolom sama lebar)
    val isFavorite = dua.id in store().favoriteDuaIds()
    val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    fun actionCell(
        iconRes: Int, label: String, tint: Int, action: () -> Unit
    ): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = roundedBg(cardColor, 16f)
            setPadding(dp(4), dp(10), dp(4), dp(10))
            contentDescription = label
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        cell.addView(
            icon(iconRes, 22, tint, null),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        cell.addView(spacer(4))
        cell.addView(text(label, 11.5f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        return cell
    }
    val cells = listOf(
        actionCell(
            R.drawable.ic_star,
            if (isFavorite) "Favorit" else "Favoritkan",
            if (isFavorite) themed("#C98A1B") else muted
        ) {
            store().toggleFavoriteDua(dua.id)
            showScreen(Screen.DOA_DETAIL)
        },
        actionCell(R.drawable.ic_plus, "Huruf Arab", teal) {
            showArabicSizeDialog()
        },
        actionCell(R.drawable.ic_share, "Bagikan", teal) {
            shareText(
                "${dua.title}\n\n${dua.arabic}\n\n${dua.transliteration}\n\n" +
                    "${dua.translation}\n\n(${dua.source})",
                "Bagikan do'a"
            )
        }
    )
    for ((index, cell) in cells.withIndex()) {
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        when (index) {
            0 -> lp.setMargins(0, 0, dp(4), 0)
            1 -> lp.setMargins(dp(4), 0, dp(4), 0)
            else -> lp.setMargins(dp(4), 0, 0, 0)
        }
        actions.addView(cell, lp)
    }
    col.addView(actions)
    col.addView(spacer(10))
    col.addView(compactActionButton(
        "Tema baca: ${readingTheme().name}", R.drawable.ic_star
    ) {
        showReadingThemeDialog { showScreen(Screen.DOA_DETAIL) }
    })
    return scroll
}

internal fun MainActivity.showArabicSizeDialog() {
    val sizes = listOf(22f, 26f, 30f, 34f, 38f)
    val labels = sizes.map { "Ukuran ${it.toInt()}" }.toTypedArray()
    val current = sizes.indexOfFirst { it == duaArabicSize() }.coerceAtLeast(0)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Ukuran huruf Arab"))
        .setSingleChoiceItems(labels, current) { dialog, which ->
            dialog.dismiss()
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
                .putFloat("dua_arabic_size", sizes[which]).apply()
            showScreen(Screen.DOA_DETAIL)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}
