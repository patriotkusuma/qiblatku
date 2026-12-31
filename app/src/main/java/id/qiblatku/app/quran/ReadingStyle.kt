package id.qiblatku.app.quran

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs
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

internal fun MainActivity.quranArabicSize(): Float {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    return prefs.getFloat("quran_arabic_size", 26f).coerceIn(20f, 40f)
}

internal fun MainActivity.quranShowTranslation(): Boolean =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        .getBoolean("quran_show_translation", true)

/**
 * Font Arab Amiri Quran (OFL 1.1, dibundel di assets/fonts).
 * Koreksi v1.0.1: font serif bawaan perangkat merender harakat
 * dan tanda waqaf kecil-kecil/tidak konsisten sehingga terasa
 * "kurang tanda baca"; Amiri Quran dirancang untuk teks mushaf.
 */
internal fun MainActivity.arabicTypeface(): Typeface =
    state.arabicTypefaceCache ?: try {
        Typeface.createFromAsset(assets, "fonts/amiri_quran.ttf")
    } catch (_: Exception) {
        Typeface.create("serif", Typeface.NORMAL)
    }.also { state.arabicTypefaceCache = it }

/** Teks Arab kanan-ke-kiri dengan harakat dan tanda waqaf utuh. */
internal fun MainActivity.arabicText(value: String, sizeSp: Float, color: Int = ink): TextView =
    TextView(this).apply {
        text = value
        textSize = sizeSp
        setTextColor(color)
        typeface = arabicTypeface()
        // Tulisan Arab selalu dari kanan (revisi v2.1.2):
        // arah kanan-ke-kiri dan rata kanan fisik, bukan
        // END yang bisa berbalik mengikuti bahasa HP.
        layoutDirection = View.LAYOUT_DIRECTION_RTL
        textDirection = View.TEXT_DIRECTION_RTL
        gravity = Gravity.RIGHT
        // Ayat tampil utuh, tidak kepotong kotak (v2.1.1):
        // tanpa batas baris, tanpa titik-titik pemotong, tanpa
        // pemenggalan kata. Jarak baris kini lebih rapat
        // (v2.1.2, bawaan 1,45) agar tidak terlalu tinggi,
        // harakat dan waqaf tetap utuh berkat bantalan font.
        maxLines = Int.MAX_VALUE
        ellipsize = null
        breakStrategy = android.text.Layout.BREAK_STRATEGY_SIMPLE
        hyphenationFrequency =
            android.text.Layout.HYPHENATION_FREQUENCY_NONE
        setLineSpacing(0f, readingLineSpacing())
        includeFontPadding = true
        setPadding(0, dp(2), 0, dp(2))
    }

// =====================================================================
// Tema baca, warna tajwid, mode Pemula/Anak (v2.1)
// Warna tajwid hanya tampilan; teks mushaf tidak diubah.
// =====================================================================

internal fun MainActivity.readingPrefs() =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

internal fun MainActivity.readingTheme(): ReadingTheme =
    ReadingThemes.byId(readingPrefs().getString("reading_theme", null))

internal fun MainActivity.readingLineSpacing(): Float =
    ReadingThemes.migrateLineSpacing(
        if (readingPrefs().contains("quran_line_spacing")) {
            readingPrefs().getFloat("quran_line_spacing", 0f)
        } else {
            null
        }
    )

internal fun MainActivity.quranLatinSize(): Float =
    readingPrefs().getFloat("quran_latin_size", 14.5f)
        .let { value ->
            ReadingThemes.LATIN_SIZES.minByOrNull {
                kotlin.math.abs(it - value)
            } ?: 14.5f
        }

internal fun MainActivity.quranHighlightOn(): Boolean =
    readingPrefs().getBoolean("quran_tajwid_highlight", false)

/** Saklar sorotan kata per kata saat murottal (v2.1.3). */
internal fun MainActivity.quranWordHighlightOn(): Boolean =
    readingPrefs().getBoolean("quran_word_highlight", true)

internal fun MainActivity.learnMode(): LearnMode =
    LearnMode.parse(readingPrefs().getString("belajar_mode", null))

/** Warna tema baca yang sudah diselesaikan ke tema aplikasi. */
internal class ReadingColors(
    val bg: Int, val card: Int, val ink: Int,
    val muted: Int, val accent: Int, val dark: Boolean
)

internal fun MainActivity.readingColors(): ReadingColors {
    val theme = readingTheme()
    if (theme.bgHex == null) {
        return ReadingColors(cream, cardColor, ink, muted, teal, state.isDark)
    }
    return ReadingColors(
        Color.parseColor(theme.bgHex),
        Color.parseColor(theme.cardHex),
        Color.parseColor(theme.inkHex),
        Color.parseColor(theme.mutedHex),
        Color.parseColor(theme.accentHex),
        theme.dark
    )
}

/**
 * Teks Arab dengan warna hukum tajwid per kata utuh (v2.1.1):
 * kalimat ayat tetap utuh menyambung, warna hanya membantu
 * melihat kata yang memuat hukumnya, bukan memecah huruf demi
 * huruf dan tanpa kotak. Ketuk kata berwarna untuk penjelasan
 * singkat dan tautan pelajaran terkait.
 */
internal fun MainActivity.highlightedArabicText(
    value: String, sizeSp: Float, baseColor: Int, darkBg: Boolean,
    surah: Int = 0, ayah: Int = 0
): TextView {
    val view = arabicText(value, sizeSp, baseColor)
    view.text = arabicSpannable(
        value, darkBg, surah, ayah, null, forceTajwid = true
    )
    view.movementMethod =
        android.text.method.LinkMovementMethod.getInstance()
    view.highlightColor = Color.TRANSPARENT
    return view
}

/**
 * Isi teks Arab satu ayat: warna tajwid per kata utuh bila
 * menyala, ditambah sorotan lembut pada kata yang sedang
 * dibaca murottal (v2.1.3) bila [activeWord] terisi.
 * Sorotan kata hanya warna latar lembut dan tinta tegas pada
 * kata utuh berbatas spasi; kalimat ayat tetap utuh
 * menyambung dari kanan, huruf tidak dipecah, dan tidak ada
 * kotak yang memotong ayat.
 */
internal fun MainActivity.arabicSpannable(
    value: String, darkBg: Boolean,
    surah: Int, ayah: Int, activeWord: IntRange?,
    forceTajwid: Boolean = false
): CharSequence {
    // Contoh tajwid selalu berwarna; layar baca mengikuti
    // saklar Warna tajwid pengguna.
    val tajwidOn = forceTajwid || quranHighlightOn()
    if (!tajwidOn && activeWord == null) return value
    val spannable = android.text.SpannableString(value)
    if (tajwidOn) {
        for (span in TajwidHighlight.wordSpans(value)) {
            val color = Color.parseColor(
                if (darkBg) span.group.darkHex
                else span.group.lightHex
            )
            spannable.setSpan(
                android.text.style.ForegroundColorSpan(color),
                span.start, span.end,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            val group = span.group
            val rules = span.rules
            val spanStart = span.start
            val spanEnd = span.end
            spannable.setSpan(
                object : android.text.style.ClickableSpan() {
                    override fun onClick(widget: View) {
                        // Alert menyertakan potongan ayat yang
                        // ditekan, utuh menyambung dari kanan.
                        showTajwidRuleDialog(
                            group, rules.joinToString(", "),
                            ayahText = value,
                            wordStart = spanStart, wordEnd = spanEnd,
                            surah = surah, ayah = ayah
                        )
                    }

                    override fun updateDrawState(
                        ds: android.text.TextPaint
                    ) {
                        ds.isUnderlineText = false
                    }
                },
                span.start, span.end,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }
    if (activeWord != null && !activeWord.isEmpty()) {
        val colors = readingColors()
        val anak = readingTheme().id == "anak"
        val bg = when {
            colors.dark -> Color.parseColor("#14532D")
            anak -> Color.parseColor("#FFD9A8")
            else -> Color.parseColor("#FCE9A8")
        }
        val fg = if (colors.dark) {
            Color.parseColor("#EAF7EE")
        } else {
            Color.parseColor("#4A2F00")
        }
        spannable.setSpan(
            android.text.style.BackgroundColorSpan(bg),
            activeWord.first, activeWord.last + 1,
            android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            android.text.style.ForegroundColorSpan(fg),
            activeWord.first, activeWord.last + 1,
            android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    return spannable
}

/** Dialog Tema baca: tema, huruf Arab/latin, jarak baris. */
internal fun MainActivity.showReadingThemeDialog(after: () -> Unit) {
    val prefs = readingPrefs()
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(4))
    }
    lateinit var dialog: Dialog
    box.addView(text("Tema warna", 13f, muted, bold = true))
    box.addView(spacer(6))
    for (theme in ReadingThemes.ALL) {
        val selected = readingTheme().id == theme.id
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (selected) themed("#DFF3E4") else cardColor, 16f
            )
            setPadding(dp(12), dp(10), dp(12), dp(10))
            minimumHeight = dp(52)
            contentDescription = theme.name
            isClickable = true
            isFocusable = true
            setOnClickListener {
                prefs.edit().putString("reading_theme", theme.id)
                    .apply()
                dialog.dismiss()
                after()
            }
        }
        val swatch = View(this).apply {
            background = roundedBg(
                Color.parseColor(theme.bgHex ?: "#FBF3E2"), 999f
            )
        }
        row.addView(swatch, LinearLayout.LayoutParams(dp(28), dp(28)))
        row.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(text(theme.name, 14.5f, ink, bold = true))
        texts.addView(text(theme.desc, 12f, muted))
        row.addView(
            texts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        if (selected) {
            row.addView(
                icon(R.drawable.ic_check, 22, greenText, null),
                LinearLayout.LayoutParams(dp(22), dp(22))
            )
        }
        box.addView(row)
        box.addView(spacer(6))
    }
    box.addView(spacer(4))
    box.addView(text("Ukuran huruf Arab", 13f, muted, bold = true))
    box.addView(spacer(6))
    box.addView(choiceRow(
        listOf(22f, 26f, 30f, 34f, 38f).map { it.toInt().toString() },
        listOf(22f, 26f, 30f, 34f, 38f).indexOfFirst {
            it == quranArabicSize()
        }.coerceAtLeast(0)
    ) { which ->
        prefs.edit()
            .putFloat(
                "quran_arabic_size",
                listOf(22f, 26f, 30f, 34f, 38f)[which]
            ).apply()
        dialog.dismiss()
        after()
    })
    box.addView(spacer(10))
    box.addView(text(
        "Ukuran huruf arti (latin)", 13f, muted, bold = true
    ))
    box.addView(spacer(6))
    box.addView(choiceRow(
        ReadingThemes.LATIN_SIZES.map {
            ReadingThemes.latinSizeLabel(it)
        },
        ReadingThemes.LATIN_SIZES.indexOf(quranLatinSize())
            .coerceAtLeast(0)
    ) { which ->
        prefs.edit()
            .putFloat(
                "quran_latin_size",
                ReadingThemes.LATIN_SIZES[which]
            ).apply()
        dialog.dismiss()
        after()
    })
    box.addView(spacer(10))
    box.addView(text("Jarak baris Arab", 13f, muted, bold = true))
    box.addView(spacer(6))
    box.addView(choiceRow(
        ReadingThemes.LINE_SPACINGS.map {
            ReadingThemes.lineSpacingLabel(it)
        },
        ReadingThemes.LINE_SPACINGS.indexOf(readingLineSpacing())
            .coerceAtLeast(0)
    ) { which ->
        prefs.edit()
            .putFloat(
                "quran_line_spacing",
                ReadingThemes.LINE_SPACINGS[which]
            ).apply()
        dialog.dismiss()
        after()
    })
    val scroll = ScrollView(this).apply { addView(box) }
    dialog = QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Tema baca"))
        .setView(scroll)
        .setNegativeButton(Lang.tr("Tutup"), null)
        .create()
    dialog.show()
}

internal fun MainActivity.showQuranArabicSizeDialog() {
    val sizes = listOf(22f, 26f, 30f, 34f, 38f)
    val labels = sizes.map { "Ukuran ${it.toInt()}" }.toTypedArray()
    val current = sizes.indexOfFirst { it == quranArabicSize() }.coerceAtLeast(0)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Ukuran huruf Arab Al-Qur'an"))
        .setSingleChoiceItems(labels, current) { dialog, which ->
            dialog.dismiss()
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
                .putFloat("quran_arabic_size", sizes[which]).apply()
            rebuildQuranPreservingScroll()
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.showReadingSettingsSheet() {
    val dialog = Dialog(this)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 28f)
        setPadding(dp(20), dp(10), dp(20), dp(18))
    }
    // Pegangan lembar bawah.
    val handle = View(this).apply {
        background = roundedBg(themed("#D8CFBC"), 999f)
    }
    val handleRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        addView(handle, LinearLayout.LayoutParams(dp(44), dp(5)))
    }
    root.addView(handleRow)
    root.addView(spacer(12))
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        iconCircle(
            R.drawable.ic_settings, 44, 22,
            themed("#EAF4F2"), teal
        ),
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    head.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
    head.addView(
        text("Atur bacaan", 18f, ink, bold = true),
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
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
    root.addView(spacer(8))

    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    fun refreshBody() {
        body.removeAllViews()
        val colors = readingColors()
        body.addView(switchRow(
            "Arti ayat tampil", quranShowTranslation()
        ) { on ->
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit().putBoolean("quran_show_translation", on)
                .apply()
            rebuildQuranPreservingScroll()
        })
        body.addView(switchRow(
            "Warna tajwid", quranHighlightOn()
        ) { on ->
            readingPrefs().edit()
                .putBoolean("quran_tajwid_highlight", on).apply()
            rebuildQuranPreservingScroll()
            refreshBody()
        })
        if (quranHighlightOn()) {
            body.addView(tajwidLegendCard(colors))
            body.addView(spacer(8))
        }
        body.addView(switchRow(
            "Sorotan kata saat murottal", quranWordHighlightOn()
        ) { on ->
            readingPrefs().edit()
                .putBoolean("quran_word_highlight", on).apply()
            refreshWordHighlight()
        })
        body.addView(text(
            "Kata yang sedang dibaca tersorot mengikuti " +
                "bacaan qari, ayatnya tetap utuh menyambung.",
            11.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        body.addView(spacer(12))
        val row = LinearLayout(this@showReadingSettingsSheet).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val fontBtn = compactActionButton(
            "Huruf Arab", R.drawable.ic_plus
        ) { showQuranArabicSizeDialog() }
        val themeBtn = compactActionButton(
            "Tema baca", R.drawable.ic_sun
        ) {
            showReadingThemeDialog {
                rebuildQuranPreservingScroll()
            }
        }
        val lpLeft = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpLeft.setMargins(0, 0, dp(4), 0)
        val lpRight = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpRight.setMargins(dp(4), 0, 0, 0)
        row.addView(fontBtn, lpLeft)
        row.addView(themeBtn, lpRight)
        body.addView(row)
        body.addView(spacer(10))
        body.addView(text(
            "Tema sekarang: ${readingTheme().name}. " +
                "Huruf Arab ukuran ${quranArabicSize().toInt()}.",
            12f, muted
        ))
    }
    refreshBody()
    val scroll = ScrollView(this).apply { addView(body) }
    root.addView(scroll)
    scroll.post {
        val maxH = (resources.displayMetrics.heightPixels * 0.72)
            .toInt()
        if (scroll.height > maxH) {
            scroll.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, maxH
            )
        }
    }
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
}
