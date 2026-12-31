package id.qiblatku.app.calendar

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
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

internal fun MainActivity.buildAsmaul(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Asmaul Husna") { goBackOr(Screen.BELAJAR) })
    col.addView(spacer(6))
    col.addView(text(
        "99 nama Allah yang indah beserta artinya.",
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(12))
    col.addView(searchBox("Cari nama atau arti...", state.asmaulQuery) { query ->
        state.asmaulQuery = query
        refreshAsmaulList()
    })
    col.addView(spacer(12))
    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.asmaulListBox = listBox
    col.addView(listBox)
    refreshAsmaulList()
    return scroll
}

internal fun MainActivity.refreshAsmaulList() {
    val box = state.asmaulListBox ?: return
    box.removeAllViews()
    val results = BelajarData.searchAsmaul(state.asmaulQuery)
    if (results.isEmpty()) {
        box.addView(text(
            "Nama tidak ditemukan. Coba kata lain.",
            13f, muted
        ).apply { gravity = Gravity.CENTER })
        return
    }
    // Grid simetris 3 kolom; sel kosong di baris terakhir agar
    // kolom tetap sama lebar.
    for (rowItems in results.chunked(3)) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (item in rowItems) {
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
            )
            lp.setMargins(dp(3), 0, dp(3), 0)
            row.addView(asmaulCell(item), lp)
        }
        repeat(3 - rowItems.size) {
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(dp(3), 0, dp(3), 0)
            row.addView(View(this), lp)
        }
        box.addView(row)
        box.addView(spacer(8))
    }
}

/** Sel Asmaul Husna: nomor, teks Arab, latin, arti — semua di tengah. */
internal fun MainActivity.asmaulCell(item: AsmaulHusna): View {
    val cell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(6), dp(12), dp(6), dp(12))
        minimumHeight = dp(118)
        contentDescription = Lang.tr("${item.latin}, ${item.meaning}")
    }
    cell.addView(text(item.number.toString(), 11f, muted, bold = true).apply {
        gravity = Gravity.CENTER
    })
    cell.addView(spacer(2))
    cell.addView(arabicText(item.arabic, 20f, greenText).apply {
        gravity = Gravity.CENTER
    })
    cell.addView(spacer(4))
    cell.addView(text(item.latin, 12.5f, ink, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 2
    })
    cell.addView(spacer(2))
    cell.addView(text(item.meaning, 11f, muted).apply {
        gravity = Gravity.CENTER
        maxLines = 3
    })
    return cell
}
