package id.qiblatku.app.help

import android.graphics.Color
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.ImageView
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
 * Bantuan, tentang aplikasi, kredit sumber.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Tentang, tanggal, dan pembantu UI
// =====================================================================

internal fun MainActivity.showAboutDialog() {
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(24), dp(16), dp(24), dp(8))
    }
    val logo = ImageView(this).apply {
        setImageResource(R.drawable.qiblatku_logo)
        contentDescription = Lang.tr("Logo Qiblatku")
    }
    layout.addView(logo, LinearLayout.LayoutParams(dp(110), dp(110)))
    layout.addView(text("Qiblatku", 24f, ink, bold = true))
    layout.addView(text("Jadwal Sholat & Arah Kiblat", 14f, teal, bold = true))
    layout.addView(spacer(10))
    layout.addView(
        text(
            "Teman ibadah harianmu: jadwal sholat, arah kiblat, " +
                "Al-Qur'an, do'a, dan pengingat adzan.",
            13f, muted
        ).apply { gravity = Gravity.CENTER }
    )
    QiblatDialogBuilder(this)
        .setView(layout)
        .setPositiveButton(Lang.tr("Tutup"), null)
        .show()
}

/**
 * Versi aplikasi yang sebenarnya dari paket terpasang, agar
 * tulisan versi di Bantuan dan laporan diagnostik tidak basi
 * lagi setiap rilis (sebelumnya tertulis tangan dan tertinggal).
 */
internal fun MainActivity.appVersionName(): String = try {
    packageManager.getPackageInfo(packageName, 0).versionName
        ?: "?"
} catch (_: Exception) {
    "?"
}

internal fun MainActivity.appVersionCode(): Int = try {
    @Suppress("DEPRECATION")
    packageManager.getPackageInfo(packageName, 0).versionCode
} catch (_: Exception) {
    0
}

internal fun MainActivity.buildHelp(): View {
    val (scroll, col) = scrollColumn()
    val summary = permissionSummary()
    val guide = V11Logic.batteryGuide(Build.MANUFACTURER, Build.BRAND)

    col.addView(screenHeader("Bantuan & tentang") {
        goBackOr(Screen.SETTINGS)
    })
    col.addView(spacer(6))
    col.addView(text(
        "Qiblatku v${appVersionName()} • Jadwal Sholat & Arah Kiblat",
        15f, ink, bold = true
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(text(
        "Gratis, tanpa akun, tanpa iklan. Data ibadah tersimpan " +
            "di HP kamu. Internet hanya dipakai murottal saat " +
            "kamu memutar atau mengunduh audio.",
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(14))
    col.addView(actionButton(
        "Lihat panduan lagi", R.drawable.ic_help, tealBg, Color.WHITE
    ) { showGuide(0) })
    col.addView(spacer(14))
    col.addView(developerEntryCard())
    col.addView(spacer(14))

    // Keadaan izin dan tombol perbaikannya.
    val permCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    permCard.addView(sectionHeader(R.drawable.ic_shield, "Keadaan izin"))
    permCard.addView(spacer(6))
    permCard.addView(text(
        if (summary.allImportantOk()) {
            "Semua izin penting sudah beres. Adzan siap berbunyi " +
                "tepat waktu, termasuk saat aplikasi ditutup."
        } else {
            "Ada yang belum beres: " +
                summary.missingLabels().joinToString(", ") +
                ". Ketuk tombol di bawah untuk memperbaikinya."
        },
        12.5f, if (summary.allImportantOk()) greenText else muted,
        bold = summary.allImportantOk()
    ))
    permCard.addView(spacer(8))
    for (row in permissionRows()) permCard.addView(row)
    permCard.addView(spacer(10))
    permCard.addView(actionButton(
        "Izinkan notifikasi", R.drawable.ic_bell, cardColor, teal
    ) { ensureNotificationPermission() })
    permCard.addView(spacer(8))
    permCard.addView(actionButton(
        "Izinkan alarm tepat waktu", R.drawable.ic_alarm, cardColor, teal
    ) { openExactAlarmSettings() })
    permCard.addView(spacer(8))
    permCard.addView(actionButton(
        "Bebaskan dari hemat baterai", R.drawable.ic_battery,
        cardColor, teal
    ) { openBatterySettings() })
    permCard.addView(spacer(8))
    permCard.addView(actionButton(
        "Panduan hemat baterai ${guide.brandLabel}",
        R.drawable.ic_help, cardColor, ink
    ) { showBatteryGuideDialog() })
    permCard.addView(spacer(10))
    permCard.addView(text(adhanLogLabel(), 12.5f, muted))
    permCard.addView(spacer(10))
    permCard.addView(actionButton(
        "Uji adzan 1 menit lagi", R.drawable.ic_timer, tealBg, Color.WHITE
    ) {
        ensureNotificationPermission()
        AdhanScheduler.scheduleTest(this@buildHelp)
        toast("Adzan uji dijadwalkan 1 menit lagi — tutup aplikasi dari aplikasi terakhir")
        showScreen(Screen.HELP)
    })
    permCard.addView(spacer(10))
    permCard.addView(text(
        "Khusus Xiaomi/POCO (MIUI): Pengaturan > Aplikasi > " +
            "Kelola aplikasi > Qiblatku > Mulai otomatis: nyalakan. " +
            "Lalu Penghemat baterai: Tanpa batasan. Terakhir buka " +
            "aplikasi terakhir, tekan lama Qiblatku, lalu ketuk " +
            "ikon gembok agar tidak dibersihkan.",
        12.5f, muted
    ))
    permCard.addView(spacer(8))
    permCard.addView(text(
        "Bila aplikasi dihentikan paksa dari pengaturan HP, atau HP mati, adzan tidak bisa berbunyi sampai aplikasi dibuka lagi. Menutup dari aplikasi terakhir biasa tidak masalah.",
        12f, muted
    ))
    col.addView(permCard)
    col.addView(spacer(14))

    // Memperbarui lewat APK gratis.
    val updateCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    updateCard.addView(sectionHeader(R.drawable.ic_download, "Memperbarui aplikasi"))
    updateCard.addView(spacer(6))
    updateCard.addView(text(
        V11Logic.updateSteps
            .mapIndexed { index, step -> "${index + 1}. $step" }
            .joinToString("\n\n"),
        12.5f, muted
    ))
    col.addView(updateCard)
    col.addView(spacer(14))

    // Laporan masalah dan diagnostik sukarela.
    val reportCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    reportCard.addView(sectionHeader(R.drawable.ic_notes, "Laporkan masalah"))
    reportCard.addView(spacer(6))
    val crashSummary = CrashLog.summary(this)
    reportCard.addView(text(
        if (crashSummary.isEmpty()) {
            "Tidak ada catatan gangguan di HP ini. Bila ada " +
                "masalah, bagikan laporan di bawah beserta " +
                "tangkapan layar."
        } else {
            "Ada catatan gangguan tersimpan di HP ini. Kamu " +
                "boleh membagikannya bila mau; tidak ada yang " +
                "terkirim otomatis."
        },
        12.5f, muted
    ))
    reportCard.addView(spacer(10))
    reportCard.addView(actionButton(
        "Bagikan laporan masalah", R.drawable.ic_share,
        tealBg, Color.WHITE
    ) {
        val report = V11Logic.diagnosticReport(
            appVersion = appVersionName(),
            versionCode = appVersionCode(),
            androidVersion = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER ?: "?",
            model = Build.MODEL ?: "?",
            permissions = summary,
            crashSummary = crashSummary,
            generatedAtLabel = dateLabel()
        )
        shareText(report, "Bagikan laporan masalah Qiblatku")
    })
    reportCard.addView(spacer(8))
    reportCard.addView(actionButton(
        "Bagikan contoh laporan masalah", R.drawable.ic_edit,
        cardColor, ink
    ) {
        shareText(
            V11Logic.bugReportTemplate(appVersionName()),
            "Bagikan contoh laporan masalah Qiblatku"
        )
    })
    if (crashSummary.isNotEmpty()) {
        reportCard.addView(spacer(8))
        reportCard.addView(actionButton(
            "Hapus catatan gangguan", R.drawable.ic_trash,
            cardColor, themed("#D64545")
        ) {
            CrashLog.clear(this)
            toast("Catatan gangguan dihapus")
            showScreen(Screen.HELP)
        })
    }
    reportCard.addView(spacer(10))
    reportCard.addView(text(
        "Laporan tidak memuat lokasi pribadi, data ibadah, " +
            "catatan, atau isi cadangan.",
        12f, muted
    ))
    col.addView(reportCard)
    col.addView(spacer(14))

    col.addView(actionButton(
        "Sumber & terima kasih", R.drawable.ic_info, cardColor, ink
    ) { showCreditsDialog() })
    col.addView(spacer(8))
    col.addView(text(
        "Terima kasih kepada semua penyedia sumber bacaan dan data.",
        12f, muted
    ))
    return scroll
}

internal fun MainActivity.showCreditsDialog() {
    val credits = """
        Terima kasih kepada:

        Suara adzan: Aaqib Azeez, Beautiful Adhan, Azan, dan
        rekaman Masjid Nabawi dari Wikimedia Commons
        (CC0 / CC BY / CC BY-SA).

        Teks Al-Qur'an: Tanzil Project (CC BY 3.0).
        Terjemahan: Kementerian Agama RI.
        Huruf Arab: Amiri Quran.

        Murottal: Mishary Rashid Alafasy, Mahmoud Khalil
        Al-Husary, Sa'ad Al-Ghamidi, Abdulrahman As-Sudais,
        Muhammad Siddiq Al-Minshawi, dan Maher Al-Muaiqly,
        melalui MP3Quran.net.

        Data masjid dan tempat makan: OpenStreetMap (ODbL).
        Cek sertifikat halal: situs resmi BPJPH.
        Direktori masjid: SIMAS Kementerian Agama.

        Tajwid: Tuhfatul Athfal (al-Jamzuri) dan
        Muqaddimah al-Jazariyyah (Ibn al-Jazari).

        Ikon: Lucide.
    """.trimIndent()
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Sumber & terima kasih"))
        .setMessage(Lang.tr(credits))
        .setPositiveButton(Lang.tr("Tutup"), null)
        .show()
}
