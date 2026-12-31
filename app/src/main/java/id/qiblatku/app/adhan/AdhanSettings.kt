package id.qiblatku.app.adhan

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.PowerManager
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.util.Locale
import id.qiblatku.app.*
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
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Pengaturan adzan, pengingat, metode hitung, izin, baterai.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.stopPreview() {
    try {
        state.previewPlayer?.stop()
    } catch (_: Exception) {
    }
    state.previewPlayer?.release()
    state.previewPlayer = null
    state.previewVoiceId = null
}

// =====================================================================
// Personalisasi (v0.5): metode, lokasi, tampilan, cadangan
// =====================================================================

/** Jadwal/alarm/widget dihitung ulang setelah pengaturan berubah. */
internal fun MainActivity.refreshAfterCalcChange(message: String) {
    AdhanScheduler.scheduleAll(this)
    PrayerWidgets.updateAll(this)
    toast(message)
    showScreen(Screen.SETTINGS)
}

/** Kartu pilihan metode perhitungan, mazhab Ashar, dan ihtiyath. */
internal fun MainActivity.buildMethodCard(): View {
    val personal = PersonalizationSettings(this)
    val cardView = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    cardView.addView(sectionHeader(R.drawable.ic_clock, "Metode perhitungan"))
    cardView.addView(spacer(4))
    cardView.addView(text(
        "Metode aktif: ${personal.methodLabel(RamadanSettings(this).isActive())}. Perubahan langsung " +
            "menghitung ulang jadwal, alarm, dan widget.",
        12f, muted
    ))
    cardView.addView(spacer(8))
    for (method in CalcLogic.METHODS) {
        val selected = personal.methodId == method.id
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = roundedBg(
                if (selected) themed("#DFF3E4") else themed("#EAF4F2"), 16f
            )
            contentDescription = Lang.tr("Metode ${method.label}")
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (method.id == "kustom") {
                    showCustomAnglesDialog()
                } else if (!selected) {
                    personal.methodId = method.id
                    refreshAfterCalcChange("Metode ${method.label} dipakai")
                }
            }
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(text(method.label, 15f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        texts.addView(text(
            if (method.id == "kustom") {
                "Subuh ${trimAngle(personal.customFajrAngle.toDouble())}°, " +
                    "Isya ${trimAngle(personal.customIshaAngle.toDouble())}° — ketuk untuk mengubah"
            } else {
                method.detail
            },
            11.5f, muted
        ).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        row.addView(
            texts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        if (selected) {
            row.addView(
                icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
        }
        cardView.addView(row)
        cardView.addView(spacer(6))
    }
    cardView.addView(text(
        "Catatan: Isya Makkah adalah Maghrib + 90 menit. Pada bulan " +
            "Ramadhan sebagian kalender memakai +120 menit; mode " +
            "Ramadhan menyusul di versi berikutnya.",
        11.5f, muted
    ))
    cardView.addView(spacer(10))
    cardView.addView(text("Mazhab Ashar", 13f, muted, bold = true))
    cardView.addView(spacer(6))
    cardView.addView(segmentedRow(
        listOf("Syafi'i (faktor 1)", "Hanafi (faktor 2)"),
        if (personal.asrFactor == 2) 1 else 0
    ) { index ->
        personal.asrFactor = if (index == 1) 2 else 1
        refreshAfterCalcChange(
            if (index == 1) "Ashar Hanafi dipakai" else "Ashar Syafi'i dipakai"
        )
    })
    cardView.addView(spacer(12))
    cardView.addView(text(
        "Penyesuaian ihtiyath per sholat (menit, menimpa bawaan metode)",
        13f, muted, bold = true
    ))
    cardView.addView(spacer(4))
    val method = CalcLogic.methodById(personal.methodId)
    for (idx in 0..5) {
        val override = personal.ihtiyathOverride(idx)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
        }
        row.addView(
            text(prayerNames[idx], 15f, ink),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val label = if (override == null) {
            "Bawaan (${signedMinutes(method.defaultIhtiyath[idx])})"
        } else {
            signedMinutes(override) + " mnt"
        }
        row.addView(
            choiceChip(label, "Ihtiyath ${prayerNames[idx]}") {
                showIhtiyathDialog(idx)
            },
            LinearLayout.LayoutParams(dp(132), dp(44))
        )
        cardView.addView(row)
    }
    return cardView
}

internal fun MainActivity.trimAngle(value: Double): String =
    if (value == value.toInt().toDouble()) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)

internal fun MainActivity.signedMinutes(value: Int): String =
    if (value > 0) "+$value" else value.toString()

/** Dialog sudut kustom Subuh/Isya dengan validasi batas wajar. */
internal fun MainActivity.showCustomAnglesDialog() {
    val personal = PersonalizationSettings(this)
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
    }
    fun angleInput(hint: String, value: Double): EditText = EditText(this).apply {
        this.hint = hint
        setText(trimAngle(value))
        inputType = InputType.TYPE_CLASS_NUMBER or
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val fajrInput = angleInput("Sudut Subuh (10-25)", personal.customFajrAngle.toDouble())
    val ishaInput = angleInput("Sudut Isya (10-25)", personal.customIshaAngle.toDouble())
    layout.addView(text("Sudut matahari di bawah ufuk, dalam derajat.", 12f, muted))
    layout.addView(fajrInput)
    layout.addView(ishaInput)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Sudut kustom"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Pakai")) { _, _ ->
            val fajr = fajrInput.text.toString().replace(',', '.').toDoubleOrNull()
            val isha = ishaInput.text.toString().replace(',', '.').toDoubleOrNull()
            if (fajr == null || isha == null ||
                !CalcLogic.validateAngle(fajr) ||
                !CalcLogic.validateAngle(isha)
            ) {
                toast("Sudut harus antara 10 dan 25 derajat")
            } else {
                personal.customFajrAngle = fajr.toFloat()
                personal.customIshaAngle = isha.toFloat()
                personal.methodId = "kustom"
                refreshAfterCalcChange("Metode kustom dipakai")
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

/** Dialog penyesuaian ihtiyath satu sholat. */
internal fun MainActivity.showIhtiyathDialog(idx: Int) {
    val personal = PersonalizationSettings(this)
    val method = CalcLogic.methodById(personal.methodId)
    val choices = listOf<Int?>(null, -10, -5, -2, 0, 2, 5, 10)
    val labels = choices.map { choice ->
        if (choice == null) {
            "Bawaan metode (${signedMinutes(method.defaultIhtiyath[idx])} menit)"
        } else {
            "${signedMinutes(choice)} menit"
        }
    }.toTypedArray()
    val current = personal.ihtiyathOverride(idx)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Ihtiyath ${prayerNames[idx]}"))
        .setSingleChoiceItems(labels, choices.indexOf(current)) { dialog, which ->
            dialog.dismiss()
            personal.setIhtiyathOverride(idx, choices[which])
            refreshAfterCalcChange("Ihtiyath ${prayerNames[idx]} disimpan")
        }
        .setNeutralButton(Lang.tr("Nilai lain...")) { _, _ ->
            showIhtiyathCustomDialog(idx)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.showIhtiyathCustomDialog(idx: Int) {
    val personal = PersonalizationSettings(this)
    val input = EditText(this).apply {
        hint = "Menit (-30 sampai 30)"
        setText((personal.ihtiyathOverride(idx) ?: 0).toString())
        inputType = InputType.TYPE_CLASS_NUMBER or
            InputType.TYPE_NUMBER_FLAG_SIGNED
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(input)
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Ihtiyath ${prayerNames[idx]}"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
            val value = input.text.toString().toIntOrNull()
            if (value == null || !CalcLogic.validateIhtiyath(value)) {
                toast("Ihtiyath harus antara -30 dan 30 menit")
            } else {
                personal.setIhtiyathOverride(idx, value)
                refreshAfterCalcChange("Ihtiyath ${prayerNames[idx]} disimpan")
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

/** Satu baris pengingat/iqamah per sholat: nama + dua tombol pilihan sama lebar. */
internal fun MainActivity.reminderRow(idx: Int, settings: AdhanSettings): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(52)
        setPadding(0, dp(4), 0, dp(4))
    }
    row.addView(
        text(prayerNames[idx], 15f, ink).apply { maxLines = 1 },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(choiceChip(
        minutesLabel(settings.reminderMinutes(idx)),
        "Pengingat sebelum adzan ${prayerNames[idx]}"
    ) {
        showMinutesDialog(
            "Pengingat sebelum ${prayerNames[idx]}",
            ScheduleLogic.REMINDER_CHOICES,
            settings.reminderMinutes(idx)
        ) { chosen ->
            settings.setReminderMinutes(idx, chosen)
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.SETTINGS)
        }
    }, LinearLayout.LayoutParams(dp(72), dp(44)))
    row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    row.addView(choiceChip(
        minutesLabel(settings.iqamahGap(idx)),
        "Jeda iqamah ${prayerNames[idx]}"
    ) {
        showMinutesDialog(
            "Jeda iqamah ${prayerNames[idx]}",
            ScheduleLogic.IQAMAH_CHOICES,
            settings.iqamahGap(idx)
        ) { chosen ->
            settings.setIqamahGap(idx, chosen)
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.SETTINGS)
        }
    }, LinearLayout.LayoutParams(dp(72), dp(44)))
    return row
}

internal fun MainActivity.minutesLabel(minutes: Int): String =
    if (minutes <= 0) "Mati" else "$minutes mnt"

internal fun MainActivity.showMinutesDialog(
    title: String, choices: List<Int>, current: Int, onChosen: (Int) -> Unit
) {
    val labels = choices.map { minutesLabel(it) }.toTypedArray()
    QiblatDialogBuilder(this)
        .setTitle(title)
        .setSingleChoiceItems(labels, choices.indexOf(current)) { dialog, which ->
            dialog.dismiss()
            onChosen(choices[which])
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.voiceRow(voice: MuadzinVoice, settings: AdhanSettings): View {
    val selected = settings.voiceId == voice.id
    val playing = state.previewVoiceId == voice.id
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(
            if (selected) themed("#DFF3E4") else cardColor, 20f
        )
        setPadding(dp(12), dp(12), dp(12), dp(12))
        setOnClickListener {
            settings.voiceId = voice.id
            toast("Muadzin dipilih: ${voice.displayName}")
            showScreen(Screen.SETTINGS)
        }
    }
    row.addView(iconCircle(
        R.drawable.ic_mic, 40, 20,
        if (selected) themed("#BFE8CC") else themed("#EAF4F2"),
        if (selected) greenText else teal
    ), LinearLayout.LayoutParams(dp(40), dp(40)))
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(8), 0)
    }
    texts.addView(
        text("${voice.displayName} • ${voice.durationLabel}", 15.5f, ink, bold = true)
            .apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }
    )
    texts.addView(text(voice.detail, 12f, muted).apply {
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    })
    row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    if (selected) {
        row.addView(
            icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    }
    val playBtn = FrameLayout(this).apply {
        background = roundedBg(
            if (playing) Color.parseColor("#B3261E") else tealBg, 14f
        )
        contentDescription = Lang.tr(if (playing) "Berhenti" else "Dengar ${voice.displayName}")
        isClickable = true
        setOnClickListener {
            if (playing) {
                stopPreview()
                showScreen(Screen.SETTINGS)
            } else {
                playPreview(voice)
            }
        }
        addView(
            icon(
                if (playing) R.drawable.ic_stop else R.drawable.ic_play,
                20, Color.WHITE, contentDescription?.toString()
            ),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    row.addView(playBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
    return row
}

internal fun MainActivity.playPreview(voice: MuadzinVoice) {
    stopPreview()
    try {
        val mp = android.media.MediaPlayer()
        val afd = resources.openRawResourceFd(voice.rawResId)
        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        mp.setOnCompletionListener {
            stopPreview()
            if (state.screen == Screen.SETTINGS) showScreen(Screen.SETTINGS)
        }
        mp.prepare()
        mp.start()
        state.previewPlayer = mp
        state.previewVoiceId = voice.id
        showScreen(Screen.SETTINGS)
    } catch (_: Exception) {
        toast("Gagal memutar pratinjau")
    }
}

internal fun MainActivity.pickCustomAudio() {
    val intent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(android.content.Intent.CATEGORY_OPENABLE)
        type = "audio/*"
    }
    try {
        startActivityForResult(intent, REQ_CUSTOM_AUDIO)
    } catch (_: Exception) {
        toast("Tidak ada aplikasi pemilih berkas")
    }
}

internal fun MainActivity.permissionRows(): List<View> {
    val green = themed("#2E9E5B")
    val red = themed("#D64545")
    val amber = themed("#D98E04")
    fun row(label: String, ok: Boolean?, status: String): View {
        val (iconRes, tint) = when (ok) {
            true -> R.drawable.ic_check to green
            false -> R.drawable.ic_close to red
            null -> R.drawable.ic_info to amber
        }
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(36)
            setPadding(0, dp(3), 0, dp(3))
        }
        r.addView(icon(iconRes, 18, tint, status),
            LinearLayout.LayoutParams(dp(18), dp(18)))
        r.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        r.addView(
            text(label, 14f, ink),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        r.addView(text(status, 13f, tint, bold = true).apply {
            gravity = Gravity.END
            setPadding(dp(8), 0, 0, 0)
        })
        return r
    }
    val notifOk: Boolean? = if (android.os.Build.VERSION.SDK_INT >= 33) {
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else true
    val exactOk = AdhanScheduler.canScheduleExact(this)
    val batteryOk: Boolean? = try {
        val pm = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        pm.isIgnoringBatteryOptimizations(packageName)
    } catch (_: Exception) {
        null
    }
    return listOf(
        row("Notifikasi", notifOk, if (notifOk == true) "Diizinkan" else "Belum diizinkan"),
        row(
            "Alarm tepat waktu", exactOk,
            if (exactOk) "Tepat waktu" else "Belum — bisa terlambat"
        ),
        row(
            "Hemat baterai", if (batteryOk == true) true else null,
            when (batteryOk) {
                true -> "Bebas pembatasan"
                false -> "Masih dibatasi"
                null -> "Tidak diketahui"
            }
        )
    )
}

internal fun MainActivity.ensureNotificationPermission() {
    if (android.os.Build.VERSION.SDK_INT >= 33 &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
    }
}

internal fun MainActivity.openExactAlarmSettings() {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        try {
            startActivity(
                android.content.Intent(
                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:$packageName")
                )
            )
            return
        } catch (_: Exception) {
        }
    }
    toast("Alarm tepat waktu sudah tersedia di perangkat ini")
}

internal fun MainActivity.openBatterySettings() {
    try {
        startActivity(
            android.content.Intent(
                android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                android.net.Uri.parse("package:$packageName")
            )
        )
    } catch (_: Exception) {
        try {
            startActivity(
                android.content.Intent(
                    android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                )
            )
        } catch (_: Exception) {
            toast("Buka Pengaturan HP > Baterai > Qiblatku > Tidak dibatasi")
        }
    }
}

internal fun MainActivity.permissionSummary(): V11Logic.PermissionSummary {
    val notifOk: Boolean? = if (Build.VERSION.SDK_INT >= 33) {
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
    val batteryOk: Boolean? = try {
        val pm = getSystemService(Context.POWER_SERVICE)
            as android.os.PowerManager
        pm.isIgnoringBatteryOptimizations(packageName)
    } catch (_: Exception) {
        null
    }
    val locationOk =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    return V11Logic.PermissionSummary(
        notifications = notifOk,
        exactAlarm = AdhanScheduler.canScheduleExact(this),
        batteryUnrestricted = batteryOk,
        location = locationOk
    )
}

internal fun MainActivity.showBatteryGuideDialog() {
    val brands = listOf(
        "Samsung", "Xiaomi / Redmi / POCO", "Oppo / Realme / OnePlus",
        "Vivo / iQOO", "Infinix / Tecno / itel", "Android lainnya"
    )
    val detected = V11Logic.batteryGuide(Build.MANUFACTURER, Build.BRAND)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Panduan hemat baterai per merek"))
        .setMessage(
            "HP ini terdeteksi: ${Build.MANUFACTURER} ${Build.MODEL} " +
                "(${detected.brandLabel}). Pilih merek untuk melihat " +
                "langkahnya."
        )
        .setItems(brands.toTypedArray()) { _, which ->
            val guide = V11Logic.batteryGuide(brands[which], brands[which])
            val steps = guide.steps
                .mapIndexed { index, step -> "${index + 1}. $step" }
                .joinToString("\n\n")
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Hemat baterai ${guide.brandLabel}"))
                .setMessage(Lang.tr("$steps\n\nCatatan: ${guide.note}"))
                .setPositiveButton(Lang.tr("Buka pengaturan baterai")) { _, _ ->
                    openBatterySettings()
                }
                .setNegativeButton(Lang.tr("Tutup"), null)
                .show()
        }
        .setNegativeButton(Lang.tr("Tutup"), null)
        .show()
}
