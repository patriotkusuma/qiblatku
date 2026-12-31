package id.qiblatku.app.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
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
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Tema warna dan komponen UI bersama (tombol, kartu, baris pilihan).
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.scrollColumn(): Pair<ScrollView, LinearLayout> {
    val column = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        // Satu grid margin untuk semua layar; padding bawah lega agar
        // konten terakhir tidak tertutup navigasi bawah.
        setPadding(dp(pagePad), dp(14), dp(pagePad), dp(28))
    }
    val scroll = ScrollView(this).apply {
        setBackgroundColor(cream)
        isFillViewport = true
        clipToPadding = false
        addView(
            column,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }
    return scroll to column
}

internal fun MainActivity.infoRow(iconRes: Int, label: String, value: String): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(7), 0, dp(7))
    }
    row.addView(
        icon(iconRes, 20, teal, label),
        LinearLayout.LayoutParams(dp(20), dp(20))
    )
    row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    row.addView(
        text(label, 14.5f, muted),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(text(value, 14.5f, ink, bold = true).apply {
        gravity = Gravity.END
    })
    return row
}

/**
 * Tablet/lipat: isi layar utama dibagi dua kolom sama lebar
 * (separuh pertama kiri, separuh kedua kanan) agar tidak sekadar
 * diperbesar. Layar kecil tidak disentuh.
 */
internal fun MainActivity.applyWideLayout(view: View): View {
    if (!wide || state.screen !in state.twoColumnScreens) return view
    val scroll = view as? ScrollView ?: return view
    val column = scroll.getChildAt(0) as? LinearLayout ?: return view
    if (column.childCount < 4) return view
    val children = (0 until column.childCount).map { column.getChildAt(it) }
    column.removeAllViews()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val left = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    val right = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    val split = (children.size + 1) / 2
    children.forEachIndexed { index, child ->
        val target = if (index < split) left else right
        target.addView(
            child,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }
    val leftLp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    leftLp.setMargins(0, 0, dp(8), 0)
    val rightLp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    rightLp.setMargins(dp(8), 0, 0, 0)
    row.addView(left, leftLp)
    row.addView(right, rightLp)
    column.addView(
        row,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    )
    return view
}

/** Ikon vektor Lucide (res/drawable/ic_*.xml) dengan tint. */
internal fun MainActivity.icon(resId: Int, sizeDp: Int, tint: Int, description: String?): ImageView =
    ImageView(this).apply {
        setImageResource(resId)
        imageTintList = ColorStateList.valueOf(tint)
        scaleType = ImageView.ScaleType.FIT_CENTER
        contentDescription = description?.let { Lang.tr(it) }
        // Ukuran diatur pemanggil lewat LayoutParams; ini cadangan.
        layoutParams = ViewGroup.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

/** Ikon di dalam lingkaran/kotak membulat berwarna lembut. */
internal fun MainActivity.iconCircle(
    resId: Int, boxDp: Int, iconDp: Int, bgColor: Int, tint: Int
): FrameLayout = FrameLayout(this).apply {
    background = roundedBg(bgColor, boxDp / 2f)
    addView(
        icon(resId, iconDp, tint, null),
        FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER)
    )
}

/** Judul seksi: ikon + teks, satu garis dasar. */
internal fun MainActivity.sectionHeader(iconRes: Int, label: String): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    row.addView(icon(iconRes, 20, teal, label),
        LinearLayout.LayoutParams(dp(20), dp(20)))
    row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    row.addView(text(label, 16f, ink, bold = true))
    return row
}

/** Tombol lebar penuh dengan ikon vektor di kiri label. */
internal fun MainActivity.actionButton(
    label: String, iconRes: Int, bgColor: Int, fgColor: Int,
    onClick: () -> Unit
): Button = Button(this).apply {
    text = Lang.tr(label)
    isAllCaps = false
    textSize = 14.5f
    setTextColor(fgColor)
    typeface = Typeface.DEFAULT_BOLD
    background = roundedBg(bgColor, 16f)
    minHeight = dp(52)
    minimumHeight = dp(52)
    minWidth = 0
    minimumWidth = 0
    setPadding(dp(16), dp(10), dp(16), dp(10))
    val drawable = getDrawable(iconRes)?.mutate()
    drawable?.setTint(fgColor)
    drawable?.setBounds(0, 0, dp(20), dp(20))
    setCompoundDrawables(drawable, null, null, null)
    compoundDrawablePadding = dp(8)
    gravity = Gravity.CENTER
    setOnClickListener { onClick() }
}

/** Tombol kecil (mis. "Pilih") dengan target sentuh >= 44dp. */
internal fun MainActivity.smallButton(label: String, onClick: () -> Unit): Button =
    Button(this).apply {
        text = Lang.tr(label)
        isAllCaps = false
        textSize = 14f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = roundedBg(tealBg, 14f)
        minHeight = dp(44)
        minimumHeight = dp(44)
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(16), dp(8), dp(16), dp(8))
        setOnClickListener { onClick() }
    }

internal fun MainActivity.dp(value: Int): Int =
    (value * resources.displayMetrics.density).roundToInt()

internal fun MainActivity.roundedBg(color: Int, radiusDp: Float): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radiusDp * resources.displayMetrics.density
    }

internal fun MainActivity.text(
    value: String, sizeSp: Float, color: Int, bold: Boolean = false
): TextView = TextView(this).apply {
    text = Lang.tr(value)
    textSize = sizeSp
    setTextColor(color)
    includeFontPadding = false
    if (bold) typeface = Typeface.DEFAULT_BOLD
}

internal fun MainActivity.spacer(heightDp: Int): View = View(this).apply {
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)
    )
}

internal fun MainActivity.toast(message: String) {
    Toast.makeText(this, Lang.tr(message), Toast.LENGTH_SHORT).show()
}

// =====================================================================
// Layar Do'a harian (v0.3)
// =====================================================================

/** Judul layar dengan tombol kembali (target sentuh 44dp). */
internal fun MainActivity.screenHeader(title: String, back: (() -> Unit)?): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    if (back != null) {
        row.addView(
            navArrowButton(R.drawable.ic_chevron_left, "Kembali") { back() },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    }
    row.addView(
        text(title, 22f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    return row
}

/** Kotak pencarian simetris dengan ikon kaca pembesar. */
internal fun MainActivity.searchBox(hint: String, initial: String, onChange: (String) -> Unit): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 16f)
        setPadding(dp(14), 0, dp(8), 0)
    }
    row.addView(
        icon(R.drawable.ic_search, 20, muted, null),
        LinearLayout.LayoutParams(dp(20), dp(20))
    )
    val input = EditText(this).apply {
        setText(initial)
        setSelection(text.length)
        this.hint = Lang.tr(hint)
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = null
        inputType = InputType.TYPE_CLASS_TEXT
        maxLines = 1
        setPadding(dp(10), dp(12), dp(6), dp(12))
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                onChange(s?.toString() ?: "")
            }
        })
    }
    row.addView(
        input,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    return row
}

internal fun MainActivity.navArrowButton(iconRes: Int, description: String, onClick: () -> Unit): View =
    FrameLayout(this).apply {
        background = roundedBg(themed("#EAF4F2"), 14f)
        contentDescription = description
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
        addView(
            icon(iconRes, 22, teal, description),
            FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
        )
    }

internal fun MainActivity.stepperButton(label: String, description: String, onClick: () -> Unit): View =
    TextView(this).apply {
        text = Lang.tr(label)
        textSize = 15f
        gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(teal)
        background = roundedBg(themed("#EAF4F2"), 14f)
        contentDescription = description
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

/** Baris pilihan sama lebar (segmented) untuk tema/mazhab/ukuran huruf. */
internal fun MainActivity.segmentedRow(
    labels: List<String>, selectedIndex: Int,
    labelSize: Float = 13f,
    onSelect: (Int) -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#F1E4C8"), 22f)
        setPadding(dp(4), dp(4), dp(4), dp(4))
    }
    for ((index, label) in labels.withIndex()) {
        val selected = index == selectedIndex
        val cell = TextView(this).apply {
            text = Lang.tr(label)
            textSize = labelSize
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(if (selected) ink else muted)
            typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            if (selected) background = roundedBg(cardColor, 18f)
            contentDescription = label
            isClickable = true
            isFocusable = true
            setPadding(dp(4), dp(10), dp(4), dp(10))
            setOnClickListener { if (!selected) onSelect(index) }
        }
        row.addView(
            cell,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
    }
    return row
}

/** Tombol pilihan kecil (chip) dengan target sentuh 44dp, label di tengah. */
internal fun MainActivity.choiceChip(label: String, description: String, onClick: () -> Unit): View =
    TextView(this).apply {
        text = Lang.tr(label)
        textSize = 13.5f
        setTextColor(teal)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = roundedBg(themed("#EAF4F2"), 14f)
        contentDescription = description
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

/** Tombol separuh lebar (uji pengingat/iqamah): padding ramping agar
 *  ikon + label muat di layar 320dp tanpa terpotong. */
internal fun MainActivity.compactActionButton(
    label: String, iconRes: Int, onClick: () -> Unit
): Button = Button(this).apply {
    text = Lang.tr(label)
    isAllCaps = false
    textSize = 13.5f
    setTextColor(Color.WHITE)
    typeface = Typeface.DEFAULT_BOLD
    background = roundedBg(tealBg, 16f)
    minHeight = dp(52)
    minimumHeight = dp(52)
    minWidth = 0
    minimumWidth = 0
    setPadding(dp(8), dp(10), dp(8), dp(10))
    val drawable = getDrawable(iconRes)?.mutate()
    drawable?.setTint(Color.WHITE)
    drawable?.setBounds(0, 0, dp(18), dp(18))
    setCompoundDrawables(drawable, null, null, null)
    compoundDrawablePadding = dp(6)
    gravity = Gravity.CENTER
    maxLines = 1
    ellipsize = TextUtils.TruncateAt.END
    setOnClickListener { onClick() }
}

internal fun MainActivity.switchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(48)
        setPadding(0, dp(4), 0, dp(4))
    }
    row.addView(
        text(label, 15f, ink).apply { setPadding(0, 0, dp(12), 0) },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(android.widget.Switch(this).apply {
        isChecked = checked
        contentDescription = label
        setOnCheckedChangeListener { _, on -> onChange(on) }
    })
    return row
}

/** Baris pilihan sama lebar untuk dialog tema baca. */
internal fun MainActivity.choiceRow(
    labels: List<String>, selected: Int, onPick: (Int) -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    for ((index, label) in labels.withIndex()) {
        val chip = text(
            label, 12.5f,
            if (index == selected) Color.WHITE else teal,
            bold = true
        ).apply {
            gravity = Gravity.CENTER
            background = roundedBg(
                if (index == selected) tealBg else themed("#EAF4F2"),
                14f
            )
            setPadding(dp(4), dp(10), dp(4), dp(10))
            minimumHeight = dp(44)
            maxLines = 1
            isClickable = true
            isFocusable = true
            setOnClickListener { onPick(index) }
        }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(
            if (index == 0) 0 else dp(3), 0,
            if (index == labels.lastIndex) 0 else dp(3), 0
        )
        row.addView(chip, lp)
    }
    return row
}

/** Baris label + chip pilihan sama seperti Pengaturan. */
internal fun MainActivity.choiceRow(
    label: String, value: String, description: String, onClick: () -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(48)
    }
    row.addView(
        text(label, 15f, ink).apply { maxLines = 2 },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(
        choiceChip(value, description, onClick),
        LinearLayout.LayoutParams(dp(92), dp(44))
    )
    return row
}
