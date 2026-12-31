package id.qiblatku.app.ibadah

import android.graphics.Color
import android.graphics.Typeface
import android.icu.util.IslamicCalendar
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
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

// =====================================================================
// Layar Catatan ibadah (v0.3)
// =====================================================================

/** Tanggal Masehi + Hijriah untuk satu waktu (catatan). */
internal fun MainActivity.noteDateLabel(millis: Long): String {
    val date = Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault()).toLocalDate()
    val gregorian = trackerDateLabel(date, LocalDate.now())
        .removeSuffix(" (hari ini)")
    return try {
        val hijriMonths = listOf(
            "Muharram", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
            "Jumadilakhir", "Rajab", "Syaban", "Ramadhan", "Syawal",
            "Zulkaidah", "Zulhijah"
        )
        val islamic = IslamicCalendar().apply { timeInMillis = millis }
        val hijri = "${islamic.get(Calendar.DAY_OF_MONTH)} " +
            "${hijriMonths[islamic.get(Calendar.MONTH)]} " +
            "${islamic.get(Calendar.YEAR)} H"
        "$gregorian • $hijri"
    } catch (_: Exception) {
        gregorian
    }
}

internal fun MainActivity.buildNotes(): View {
    val (scroll, col) = scrollColumn()
    // Bersihkan catatan kosong sisa editor yang ditinggalkan.
    store().notes()
        .filter { it.title.isBlank() && it.body.isBlank() }
        .forEach { store().deleteNote(it.id) }

    col.addView(screenHeader("Catatan") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    col.addView(text(
        "Catatan target, kajian, dan pengingat ibadah. Tersimpan " +
            "lokal di HP, tanpa akun.",
        12.5f, muted
    ))
    col.addView(spacer(12))
    col.addView(searchBox("Cari catatan...", state.noteQuery) { query ->
        state.noteQuery = query
        refreshNotesList()
    })
    col.addView(spacer(12))
    col.addView(actionButton(
        "Catatan Baru", R.drawable.ic_plus, tealBg, Color.WHITE
    ) {
        state.editingNoteId = store().insertNote("", "")
        showScreen(Screen.NOTE_EDIT)
    })
    col.addView(spacer(14))

    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.noteListBox = listBox
    col.addView(listBox)
    refreshNotesList()
    return scroll
}

internal fun MainActivity.refreshNotesList() {
    val box = state.noteListBox ?: return
    box.removeAllViews()
    val notes = V03Logic.searchNotes(store().notes(), state.noteQuery)
    if (notes.isEmpty()) {
        box.addView(text(
            if (state.noteQuery.isBlank()) {
                "Belum ada catatan. Ketuk Catatan Baru untuk mulai."
            } else {
                "Tidak ada catatan yang cocok dengan pencarian."
            },
            13.5f, muted
        ).apply { gravity = Gravity.CENTER })
        return
    }
    for (note in notes) {
        box.addView(noteRow(note))
        box.addView(spacer(8))
    }
}

internal fun MainActivity.noteRow(note: Note): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(14), dp(10), dp(4), dp(10))
        contentDescription = Lang.tr(
            "Buka catatan " + note.title.ifBlank { "tanpa judul" }
        )
        isClickable = true
        setOnClickListener {
            state.editingNoteId = note.id
            showScreen(Screen.NOTE_EDIT)
        }
    }
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    texts.addView(text(
        note.title.ifBlank { "Tanpa judul" }, 15f, ink, bold = true
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    if (note.body.isNotBlank()) {
        texts.addView(text(note.body, 12.5f, muted).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
    }
    texts.addView(text(noteDateLabel(note.updatedAt), 11f, muted).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    card.addView(
        texts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    fun iconAction(
        iconRes: Int, description: String, tint: Int, action: () -> Unit
    ): View = FrameLayout(this).apply {
        contentDescription = description
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
        addView(
            icon(iconRes, 20, tint, null),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    card.addView(
        iconAction(
            R.drawable.ic_pin,
            if (note.pinned) "Lepas sematan" else "Sematkan catatan",
            if (note.pinned) themed("#C98A1B") else muted
        ) {
            store().setNotePinned(note.id, !note.pinned)
            showScreen(Screen.CATATAN)
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    card.addView(
        iconAction(R.drawable.ic_share, "Bagikan catatan", teal) {
            shareText(noteShareText(note), "Bagikan catatan")
        },
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    // Hapus catatan ada di editor agar baris daftar tetap lega
    // di layar kecil (teks tidak terjepit tiga ikon).
    return card
}

internal fun MainActivity.noteShareText(note: Note): String {
    val sb = StringBuilder()
    if (note.title.isNotBlank()) sb.appendLine(note.title)
    sb.appendLine(noteDateLabel(note.createdAt))
    if (note.body.isNotBlank()) {
        sb.appendLine()
        sb.append(note.body)
    }
    return sb.toString().trim()
}

internal fun MainActivity.confirmDeleteNote(note: Note) {
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Hapus catatan?"))
        .setMessage(
            "\"${note.title.ifBlank { "Tanpa judul" }}\" akan dihapus " +
                "dari HP ini. Tindakan ini tidak dapat dibatalkan."
        )
        .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
            store().deleteNote(note.id)
            toast("Catatan dihapus.")
            showScreen(Screen.CATATAN)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.buildNoteEditor(): View {
    val note = store().notes().firstOrNull { it.id == state.editingNoteId }
        ?: return buildNotes()
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Catatan") { goBackOr(Screen.CATATAN) })
    col.addView(spacer(6))
    col.addView(text(
        "Dibuat ${noteDateLabel(note.createdAt)} • tersimpan otomatis",
        12f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(12))

    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(8), dp(16), dp(16))
    }
    val titleInput = EditText(this).apply {
        setText(note.title)
        hint = "Judul catatan"
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(ink)
        setHintTextColor(muted)
        background = null
        maxLines = 2
        setPadding(0, dp(10), 0, dp(6))
    }
    val bodyInput = EditText(this).apply {
        setText(note.body)
        hint = "Tulis catatan di sini..."
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = null
        gravity = Gravity.TOP
        inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        minLines = 8
        setPadding(0, dp(6), 0, dp(6))
        setLineSpacing(0f, 1.35f)
    }
    // Simpan otomatis setiap perubahan agar tidak hilang saat
    // aplikasi ditutup paksa oleh sistem.
    val autosave = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun afterTextChanged(s: Editable?) {
            store().updateNote(
                note.id,
                titleInput.text.toString(),
                bodyInput.text.toString()
            )
        }
    }
    titleInput.addTextChangedListener(autosave)
    bodyInput.addTextChangedListener(autosave)
    card.addView(titleInput)
    val divider = View(this).apply {
        setBackgroundColor(themed("#F0E6D2"))
    }
    card.addView(
        divider,
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
    )
    card.addView(bodyInput)
    col.addView(card)
    col.addView(spacer(14))

    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val pinBtn = compactActionButton(
        if (note.pinned) "Lepas Sematan" else "Sematkan", R.drawable.ic_pin
    ) {
        store().setNotePinned(note.id, !note.pinned)
        showScreen(Screen.NOTE_EDIT)
    }
    val shareBtn = compactActionButton("Bagikan", R.drawable.ic_share) {
        val current = store().notes().firstOrNull { it.id == note.id } ?: note
        shareText(noteShareText(current), "Bagikan catatan")
    }
    val lp1 = LinearLayout.LayoutParams(0, dp(48), 1f)
    lp1.setMargins(0, 0, dp(5), 0)
    val lp2 = LinearLayout.LayoutParams(0, dp(48), 1f)
    lp2.setMargins(dp(5), 0, 0, 0)
    row.addView(pinBtn, lp1)
    row.addView(shareBtn, lp2)
    col.addView(row)
    col.addView(spacer(10))
    col.addView(actionButton(
        "Hapus Catatan", R.drawable.ic_trash,
        themed("#F7E3E3"), themed("#9B2C2C")
    ) { confirmDeleteNote(note) })
    return scroll
}
