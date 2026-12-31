package id.qiblatku.app.settings

import android.graphics.Color
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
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
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Hub Pengaturan dan kelompoknya.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Layar Pengaturan: adzan otomatis & pilihan muadzin
// =====================================================================

internal enum class SettingsGroup { ADHAN, LOCATION, APPEARANCE, DATA, HELP }

/** Layar utama Pengaturan: lima kelompok besar, satu ketuk masuk. */
internal fun MainActivity.buildSettingsHub(): View {
    val (scroll, col) = scrollColumn()
    val settings = AdhanSettings(this)
    val personal = PersonalizationSettings(this)
    col.addView(text("Pengaturan", 22f, ink, bold = true))
    col.addView(text("Pilih yang mau diatur", 13f, muted))
    col.addView(spacer(12))

    val search = EditText(this).apply {
        hint = Lang.tr("Cari pengaturan, misalnya adzan")
        setText(state.settingsQuery)
        setSelection(text.length)
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = roundedBg(cardColor, 16f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        minHeight = dp(52)
        isSingleLine = true
        contentDescription = Lang.tr("Cari pengaturan")
    }
    col.addView(search)
    col.addView(spacer(14))
    val listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(listBox)

    val voiceName = MuadzinVoices.ALL.firstOrNull { it.id == settings.voiceId }
        ?.displayName ?: "Berkas saya"
    data class GroupRow(
        val group: SettingsGroup, val iconRes: Int, val title: String,
        val desc: String, val value: String, val keywords: String
    )
    val rows = listOf(
        GroupRow(
            SettingsGroup.ADHAN, R.drawable.ic_bell, "Adzan dan pengingat",
            "Muadzin, pengingat, iqamah, izin",
            if (settings.masterEnabled) "Aktif" else "Mati",
            "adzan muadzin suara pengingat iqamah izin uji bunyi getar poco xiaomi baterai"
        ),
        GroupRow(
            SettingsGroup.LOCATION, R.drawable.ic_map_pin, "Lokasi dan jadwal",
            "Tempat dan cara hitung jadwal",
            state.locationName,
            "lokasi tempat kota gps jadwal metode hitung kemenag mazhab ashar ihtiyath sudut"
        ),
        GroupRow(
            SettingsGroup.APPEARANCE, R.drawable.ic_moon, "Tampilan dan bahasa",
            "Tema, huruf, animasi, bahasa, qari murottal",
            personal.themeMode.label,
            "tampilan tema gelap terang huruf besar bahasa inggris animasi halus gerakan widget layar utama qari murottal jiharkah suara bacaan"
        ),
        GroupRow(
            SettingsGroup.DATA, R.drawable.ic_shield, "Data dan cadangan",
            "Simpan dan pulihkan data ibadahmu",
            "Di HP ini",
            "data cadangan simpan pulihkan ekspor impor kata sandi pindah hp"
        ),
        GroupRow(
            SettingsGroup.HELP, R.drawable.ic_help, "Bantuan dan tentang",
            "Panduan, tentang aplikasi, kontak pengembang",
            "v${appVersionName()}",
            "bantuan panduan tentang izin versi sumber kredit masalah " +
                "pengembang kontak kolaborasi kritik saran email " +
                "instagram github ustadz silaturahmi donasi patriot"
        )
    )
    fun render() {
        listBox.removeAllViews()
        val q = state.settingsQuery.trim().lowercase()
        val shown = rows.filter {
            q.isEmpty() || it.title.lowercase().contains(q) ||
                it.desc.lowercase().contains(q) || it.keywords.contains(q)
        }
        if (shown.isEmpty()) {
            listBox.addView(text(
                "Tidak ketemu. Coba kata lain, misalnya adzan atau tema.",
                13f, muted
            ))
        }
        for (row in shown) {
            listBox.addView(settingsGroupRow(row.iconRes, row.title, row.desc, row.value) {
                pushHistory()
                state.settingsGroup = row.group
                showScreen(Screen.SETTINGS)
            })
            listBox.addView(spacer(10))
        }
        // Suara muadzin terpilih, sekilas tanpa masuk sublayar.
        if (q.isEmpty()) {
            listBox.addView(text("Muadzin sekarang: $voiceName", 12f, muted))
        }
    }
    search.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun afterTextChanged(s: Editable?) {
            state.settingsQuery = s?.toString().orEmpty()
            render()
        }
    })
    render()
    return scroll
}

internal fun MainActivity.settingsGroupRow(
    iconRes: Int, title: String, desc: String, value: String, onClick: () -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(14), dp(12), dp(14))
        minimumHeight = dp(72)
        isClickable = true
        contentDescription = Lang.tr(title)
        setOnClickListener { onClick() }
    }
    row.addView(
        iconCircle(iconRes, 48, 24, themed("#EAF4F2"), teal),
        LinearLayout.LayoutParams(dp(48), dp(48))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    texts.addView(text(title, 15.5f, ink, bold = true))
    texts.addView(text(desc, 12.5f, muted))
    row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    val valueText = text(value, 12.5f, teal, bold = true).apply {
        gravity = Gravity.END
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    row.addView(valueText, LinearLayout.LayoutParams(dp(66), ViewGroup.LayoutParams.WRAP_CONTENT))
    row.addView(
        icon(R.drawable.ic_chevron_right, 20, muted, null),
        LinearLayout.LayoutParams(dp(20), dp(20))
    )
    return row
}

internal fun MainActivity.settingsGroupHeader(group: SettingsGroup): View {
    val (title, desc) = when (group) {
        SettingsGroup.ADHAN -> "Adzan dan pengingat" to
            "Atur bunyi adzan, pengingat, dan iqamah"
        SettingsGroup.LOCATION -> "Lokasi dan jadwal" to
            "Tempat dan cara hitung jadwal"
        SettingsGroup.APPEARANCE -> "Tampilan dan bahasa" to
            "Tema, huruf, bahasa, dan qari murottal"
        SettingsGroup.DATA -> "Data dan cadangan" to
            "Simpan dan pulihkan data ibadahmu"
        SettingsGroup.HELP -> "Bantuan dan tentang" to
            "Panduan dan tentang Qiblatku"
    }
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val top = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val back = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 16f)
        setPadding(dp(10), dp(10), dp(14), dp(10))
        minimumHeight = dp(48)
        isClickable = true
        contentDescription = Lang.tr("Kembali ke Pengaturan")
        setOnClickListener {
            if (!goBack()) {
                state.settingsGroup = null
                showScreen(Screen.SETTINGS, recordHistory = false)
            }
        }
    }
    back.addView(
        icon(R.drawable.ic_chevron_left, 20, teal, null),
        LinearLayout.LayoutParams(dp(20), dp(20))
    )
    back.addView(text("Pengaturan", 14f, teal, bold = true))
    top.addView(back)
    box.addView(top)
    box.addView(spacer(12))
    box.addView(text(title, 22f, ink, bold = true))
    box.addView(text(desc, 13f, muted))
    return box
}

internal fun MainActivity.buildSettings(): View {
    val group = state.settingsGroup
    if (group == null) return buildSettingsHub()
    val (scroll, col) = scrollColumn()
    val settings = AdhanSettings(this)

    col.addView(settingsGroupHeader(group))
    col.addView(spacer(14))

    if (group == SettingsGroup.ADHAN) {
    // --- Saklar utama + per sholat ---
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(10))
    }
    card.addView(sectionHeader(R.drawable.ic_bell, "Adzan otomatis"))
    card.addView(spacer(4))
    card.addView(
        text(
            "Adzan berbunyi sendiri saat waktu sholat tiba, " +
                "meskipun aplikasi ditutup.",
            12f, muted
        )
    )
    card.addView(spacer(6))
    card.addView(switchRow("Aktifkan adzan otomatis", settings.masterEnabled) { on ->
        settings.masterEnabled = on
        AdhanScheduler.scheduleAll(this)
        toast(if (on) "Adzan otomatis aktif" else "Adzan otomatis mati")
        showScreen(Screen.SETTINGS)
    })
    for (idx in state.obligatoryIdx) {
        card.addView(switchRow("Adzan ${prayerNames[idx]}", settings.isPrayerEnabled(idx)) { on ->
            settings.setPrayerEnabled(idx, on)
            AdhanScheduler.scheduleAll(this)
        })
    }
    col.addView(card)
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.ADHAN) {
    // --- Pengingat sebelum adzan & iqamah (v0.2) ---
    val reminderCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    reminderCard.addView(sectionHeader(R.drawable.ic_bell_ring, "Pengingat & iqamah"))
    reminderCard.addView(spacer(4))
    reminderCard.addView(
        text(
            "Pengingat ringan sebelum adzan dan jeda iqamah setelah " +
                "adzan, diatur per sholat. Terpisah dari saklar adzan " +
                "di atas. Ketuk angka untuk mengubah.",
            12f, muted
        )
    )
    reminderCard.addView(spacer(8))
    // Kepala kolom: sejajar dengan dua tombol pilihan di tiap baris.
    val headRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    headRow.addView(
        text("Sholat", 12f, muted, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    headRow.addView(
        text("Sebelum", 12f, muted, bold = true).apply { gravity = Gravity.CENTER },
        LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
    )
    headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    headRow.addView(
        text("Iqamah", 12f, muted, bold = true).apply { gravity = Gravity.CENTER },
        LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
    )
    reminderCard.addView(headRow)
    reminderCard.addView(spacer(4))
    for (idx in state.obligatoryIdx) {
        reminderCard.addView(reminderRow(idx, settings))
    }
    reminderCard.addView(spacer(4))
    reminderCard.addView(
        switchRow("Getar pengingat & iqamah", settings.reminderVibrate) { on ->
            settings.reminderVibrate = on
        }
    )
    reminderCard.addView(spacer(8))
    val testRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val testReminderBtn = compactActionButton(
        "Uji pengingat", R.drawable.ic_bell_ring
    ) {
        ensureNotificationPermission()
        AdhanScheduler.scheduleTestReminder(this@buildSettings)
        toast("Pengingat uji muncul 15 detik lagi")
    }
    val testIqamahBtn = compactActionButton(
        "Uji iqamah", R.drawable.ic_timer
    ) {
        ensureNotificationPermission()
        AdhanScheduler.scheduleTestIqamah(this@buildSettings)
        toast("Hitung mundur iqamah uji 1 menit dimulai")
    }
    val lpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    lpLeft.setMargins(0, 0, dp(4), 0)
    val lpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    lpRight.setMargins(dp(4), 0, 0, 0)
    testRow.addView(testReminderBtn, lpLeft)
    testRow.addView(testIqamahBtn, lpRight)
    reminderCard.addView(testRow)
    col.addView(reminderCard)
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.LOCATION) {
    // --- Metode perhitungan (v0.5) ---
    col.addView(buildMethodCard())
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.LOCATION) {
    // --- Lokasi tersimpan (v0.5) ---
    col.addView(buildLocationCard())
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.APPEARANCE) {
    // --- Tampilan: tema & ukuran huruf (v0.5) ---
    col.addView(buildAppearanceCard())
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.APPEARANCE) {
    // --- Qari murottal (v2.1.4) ---
    val qariCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(8))
    }
    qariCard.addView(sectionHeader(R.drawable.ic_headphones, "Qari murottal"))
    qariCard.addView(spacer(4))
    qariCard.addView(text(
        "Suara bacaan Al-Qur'an yang diputar. Pilihan ini " +
            "juga ada di panel murottal saat membaca surah.",
        12f, muted
    ))
    qariCard.addView(spacer(10))
    qariCard.addView(reciterChoiceCards { showScreen(Screen.SETTINGS) })
    col.addView(qariCard)
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.DATA) {
    // --- Cadangan & pulihkan data (v0.5) ---
    col.addView(buildBackupCard())
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.ADHAN) {
    // --- Pilihan muadzin ---
    col.addView(sectionHeader(R.drawable.ic_mic, "Suara muadzin"))
    col.addView(spacer(8))
    for (voice in MuadzinVoices.ALL) {
        col.addView(voiceRow(voice, settings))
        col.addView(spacer(8))
    }
    // Berkas sendiri (bonus)
    val customSelected = settings.voiceId == AdhanSettings.VOICE_CUSTOM
    val customRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(
            if (customSelected) themed("#DFF3E4") else cardColor, 20f
        )
        setPadding(dp(12), dp(12), dp(12), dp(12))
    }
    customRow.addView(iconCircle(
        R.drawable.ic_file_audio, 40, 20,
        themed("#EAF4F2"), teal
    ), LinearLayout.LayoutParams(dp(40), dp(40)))
    val customText = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(8), 0)
    }
    customText.addView(text("Berkas saya", 15.5f, ink, bold = true))
    customText.addView(
        text(settings.customAudioName ?: "Pilih rekaman adzan dari HP kamu", 12f, muted)
            .apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }
    )
    customRow.addView(
        customText,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    if (customSelected) {
        customRow.addView(
            icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        customRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    }
    customRow.addView(smallButton("Pilih") { pickCustomAudio() })
    col.addView(customRow)
    col.addView(spacer(8))
    col.addView(
        text(
            "Pilih suara adzan yang kamu suka, atau pakai berkas suara dari HP.",
            12f, muted
        )
    )
    col.addView(spacer(16))

    }
    if (group == SettingsGroup.ADHAN) {
    // --- Uji & izin ---
    val permCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    permCard.addView(sectionHeader(R.drawable.ic_flask, "Uji & izin"))
    permCard.addView(spacer(4))
    permCard.addView(
        text(
            "Tekan tombol uji, lalu tutup aplikasi. Adzan harus " +
                "berbunyi sendiri sekitar 1 menit kemudian.",
            12f, muted
        )
    )
    permCard.addView(spacer(10))
    permCard.addView(actionButton(
        "Uji adzan 1 menit lagi", R.drawable.ic_timer, tealBg, Color.WHITE
    ) {
        ensureNotificationPermission()
        AdhanScheduler.scheduleTest(this@buildSettings)
        toast("Adzan uji dijadwalkan 1 menit lagi — silakan tutup aplikasi")
    })
    permCard.addView(spacer(12))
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
        "Bebaskan dari hemat baterai", R.drawable.ic_battery, cardColor, teal
    ) { openBatterySettings() })
    permCard.addView(spacer(10))
    permCard.addView(
        text(
            "Bila aplikasi dihentikan paksa dari pengaturan HP, atau " +
                "HP mati, adzan tidak bisa berbunyi sampai aplikasi " +
                "dibuka lagi.",
            12f, muted
        )
    )
    col.addView(permCard)
    col.addView(spacer(14))

    }
    if (group == SettingsGroup.APPEARANCE) {
    // --- Widget layar utama (v0.4: tombol tambah langsung) ---
    val widgetCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    widgetCard.addView(sectionHeader(R.drawable.ic_home, "Widget layar utama"))
    widgetCard.addView(spacer(4))
    widgetCard.addView(
        text(
            "Widget berilustrasi pagi/siang/sore/malam dengan jadwal " +
                "sholat berikutnya. Ketuk tombol di bawah untuk " +
                "menambahkannya, atau tekan lama layar utama HP, " +
                "pilih Widget, lalu cari Qiblatku.",
            12f, muted
        )
    )
    widgetCard.addView(spacer(10))
    val widgetBtnRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val addSmallBtn = compactActionButton("Widget Kecil", R.drawable.ic_plus) {
        requestPinWidget(PrayerWidgetSmall::class.java, "Qiblatku Kecil")
    }
    val addMediumBtn = compactActionButton("Widget Jadwal", R.drawable.ic_plus) {
        requestPinWidget(PrayerWidgetMedium::class.java, "Qiblatku Jadwal")
    }
    val wlpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    wlpLeft.setMargins(0, 0, dp(4), 0)
    val wlpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    wlpRight.setMargins(dp(4), 0, 0, 0)
    widgetBtnRow.addView(addSmallBtn, wlpLeft)
    widgetBtnRow.addView(addMediumBtn, wlpRight)
    widgetCard.addView(widgetBtnRow)
    col.addView(widgetCard)
    col.addView(spacer(14))

    }
    if (group == SettingsGroup.HELP) {
    col.addView(actionButton(
        "Tentang pengembang", R.drawable.ic_developer,
        tealBg, Color.WHITE
    ) { showScreen(Screen.DEVELOPER) })
    col.addView(spacer(8))
    col.addView(actionButton(
        "Bantuan & tentang", R.drawable.ic_help, cardColor, ink
    ) { showScreen(Screen.HELP) })
    col.addView(spacer(8))
    col.addView(actionButton(
        "Sumber & terima kasih", R.drawable.ic_info, cardColor, ink
    ) { showCreditsDialog() })
    }
    return scroll
}

/** Kartu tema terang/gelap/sistem dan ukuran huruf aplikasi. */
internal fun MainActivity.buildAppearanceCard(): View {
    val personal = PersonalizationSettings(this)
    val cardView = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    cardView.addView(sectionHeader(R.drawable.ic_moon, "Tampilan"))
    cardView.addView(spacer(4))
    cardView.addView(text(
        "Tema berlaku di semua layar; ilustrasi kartu dan widget " +
            "tetap tampil. Ukuran huruf mengalikan ukuran huruf sistem.",
        12f, muted
    ))
    cardView.addView(spacer(10))
    cardView.addView(text("Tema", 13f, muted, bold = true))
    cardView.addView(spacer(6))
    val modes = listOf(ThemeMode.TERANG, ThemeMode.GELAP, ThemeMode.SISTEM)
    cardView.addView(segmentedRow(
        modes.map { it.label },
        modes.indexOf(personal.themeMode)
    ) { index ->
        personal.themeMode = modes[index]
        toast("Tema ${modes[index].label} dipakai")
        recreate()
    })
    cardView.addView(spacer(12))
    cardView.addView(text("Ukuran huruf aplikasi", 13f, muted, bold = true))
    cardView.addView(spacer(6))
    val scales = listOf(0.9f, 1.0f, 1.15f, 1.3f)
    val scaleLabels = listOf("90%", "100%", "115%", "130%")
    val currentScale = scales.minByOrNull {
        kotlin.math.abs(it - personal.fontScale)
    } ?: 1.0f
    cardView.addView(segmentedRow(
        scaleLabels, scales.indexOf(currentScale)
    ) { index ->
        personal.fontScale = scales[index]
        toast("Ukuran huruf ${scaleLabels[index]} dipakai")
        recreate()
    })
    cardView.addView(spacer(6))
    cardView.addView(switchRow(
        "Animasi halus", personal.smoothAnimations
    ) { on ->
        personal.smoothAnimations = on
        toast(
            if (on) "Animasi halus menyala"
            else "Animasi halus mati"
        )
        showScreen(Screen.SETTINGS)
    })
    cardView.addView(text(
        "Gerakan lembut di Beranda, kompas, Al-Qur'an, dan " +
            "halaman lain. Matikan bila ingin tampilan diam. " +
            "Animasi juga berhenti sendiri saat hemat baterai " +
            "menyala.",
        12f, muted
    ))
    cardView.addView(spacer(12))
    cardView.addView(text("Bahasa aplikasi", 13f, muted, bold = true))
    cardView.addView(spacer(4))
    cardView.addView(text(
        "Pilih bahasa tampilan aplikasi. " +
            "Terjemahan ayat dan arti do'a tetap Bahasa Indonesia.",
        12f, muted
    ))
    cardView.addView(spacer(6))
    cardView.addView(segmentedRow(
        listOf("Bahasa Indonesia", "English"),
        if (Lang.english) 1 else 0
    ) { index ->
        Lang.setEnglish(this, index == 1)
        PrayerWidgets.updateAll(this)
        recreate()
    })
    return cardView
}
