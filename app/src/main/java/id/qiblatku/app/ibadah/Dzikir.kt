package id.qiblatku.app.ibadah

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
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
// Layar Dzikir / tasbih digital (v0.3)
// =====================================================================

internal fun MainActivity.dzikirPrefs() = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

internal fun MainActivity.dzikirVibrateOn(): Boolean =
    dzikirPrefs().getBoolean("dzikir_vibrate", true)

internal fun MainActivity.dzikirKeepScreenOn(): Boolean =
    dzikirPrefs().getBoolean("dzikir_keep_screen", true)

/** Pulihkan sesi dzikir agar hitungan tidak hilang saat aplikasi ditutup. */
internal fun MainActivity.restoreDzikirState() {
    val prefs = dzikirPrefs()
    state.dzikirSession = DzikirLogic.Session(
        presetId = prefs.getString("dzikir_preset", "subhanallah") ?: "subhanallah",
        target = DzikirLogic.sanitizeTarget(prefs.getInt("dzikir_target", 33)),
        count = prefs.getInt("dzikir_count", 0).coerceAtLeast(0),
        rounds = prefs.getInt("dzikir_rounds", 0).coerceAtLeast(0)
    )
    state.dzikirSequenceMode = prefs.getBoolean("dzikir_sequence_mode", false)
    state.dzikirSequence = DzikirLogic.SequenceState(
        stepIndex = prefs.getInt("dzikir_seq_step", 0)
            .coerceIn(0, DzikirLogic.AFTER_PRAYER_SEQUENCE.size),
        count = prefs.getInt("dzikir_seq_count", 0).coerceAtLeast(0),
        isDone = prefs.getBoolean("dzikir_seq_done", false)
    )
}

internal fun MainActivity.saveDzikirState() {
    dzikirPrefs().edit()
        .putString("dzikir_preset", state.dzikirSession.presetId)
        .putInt("dzikir_target", state.dzikirSession.target)
        .putInt("dzikir_count", state.dzikirSession.count)
        .putInt("dzikir_rounds", state.dzikirSession.rounds)
        .putBoolean("dzikir_sequence_mode", state.dzikirSequenceMode)
        .putInt("dzikir_seq_step", state.dzikirSequence.stepIndex)
        .putInt("dzikir_seq_count", state.dzikirSequence.count)
        .putBoolean("dzikir_seq_done", state.dzikirSequence.isDone)
        .apply()
}

internal fun MainActivity.vibrate(pattern: LongArray) {
    if (!dzikirVibrateOn()) return
    val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(pattern, -1)
    }
}

internal fun MainActivity.buildDzikir(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Dzikir") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    val todayTotal = store().dzikirDayTotal(LocalDate.now())
    col.addView(text(
        "Total dzikir hari ini: $todayTotal. Ketuk lingkaran besar " +
            "untuk menghitung.",
        12.5f, muted
    ))
    col.addView(spacer(12))

    // Pilihan mode: Tasbih | Setelah Sholat (dua separuh sama lebar)
    val modeRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#F1E4C8"), 26f)
        setPadding(dp(5), dp(5), dp(5), dp(5))
    }
    fun modeSegment(label: String, selected: Boolean, action: () -> Unit): View =
        TextView(this).apply {
            text = Lang.tr(label)
            textSize = 14f
            gravity = Gravity.CENTER
            maxLines = 1
            typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(if (selected) ink else muted)
            if (selected) background = roundedBg(cardColor, 21f)
            contentDescription = label
            isClickable = true
            setOnClickListener { action() }
        }
    modeRow.addView(
        modeSegment("Tasbih", !state.dzikirSequenceMode) {
            state.dzikirSequenceMode = false
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        },
        LinearLayout.LayoutParams(0, dp(44), 1f)
    )
    modeRow.addView(View(this), LinearLayout.LayoutParams(dp(6), 1))
    modeRow.addView(
        modeSegment("Setelah Sholat", state.dzikirSequenceMode) {
            state.dzikirSequenceMode = true
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        },
        LinearLayout.LayoutParams(0, dp(44), 1f)
    )
    col.addView(modeRow)
    col.addView(spacer(14))

    if (state.dzikirSequenceMode) {
        buildDzikirSequence(col)
    } else {
        buildDzikirTasbih(col)
    }

    col.addView(spacer(16))
    col.addView(sectionHeader(R.drawable.ic_settings, "Pengaturan dzikir"))
    col.addView(spacer(6))
    col.addView(switchRow("Getar tiap ketukan", dzikirVibrateOn()) { on ->
        dzikirPrefs().edit().putBoolean("dzikir_vibrate", on).apply()
    })
    col.addView(switchRow("Layar tetap menyala", dzikirKeepScreenOn()) { on ->
        dzikirPrefs().edit().putBoolean("dzikir_keep_screen", on).apply()
        showScreen(Screen.DZIKIR)
    })
    return scroll
}

/** Lingkaran ketuk besar simetris di tengah dengan hitungan. */
internal fun MainActivity.dzikirTapCircle(
    count: Int, target: Int, done: Boolean, onTap: () -> Unit
): View {
    val size = minOf(screenWidthDp - pagePad * 2, 250)
    val circle = FrameLayout(this).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(
                if (done) Color.parseColor("#1F7A44")
                else tealBg
            )
            setStroke(dp(6), themed("#F2B33D"))
        }
        contentDescription = Lang.tr("Ketuk untuk menghitung dzikir, ") +
            "hitungan $count dari $target"
        isClickable = true
        isFocusable = true
        setOnClickListener {
            // Lingkaran berdenyut tiap ketukan; layar dibangun
            // ulang untuk hitungan baru, jadi denyut diteruskan
            // ke lingkaran berikutnya.
            state.pendingDzikirPulse = true
            pulseView(this, AnimationLogic.pulseScale())
            onTap()
        }
    }
    if (state.pendingDzikirPulse) {
        state.pendingDzikirPulse = false
        circle.post {
            pulseView(circle, AnimationLogic.pulseScale())
        }
    }
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
    }
    texts.addView(text("$count", 56f, Color.WHITE, bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
    })
    texts.addView(text(
        if (done) "Target tercapai" else "dari $target",
        14f, themed("#E3F1FC"), bold = done
    ).apply {
        gravity = Gravity.CENTER
        maxLines = 1
    })
    circle.addView(
        texts,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )
    )
    val wrapper = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        addView(circle, LinearLayout.LayoutParams(dp(size), dp(size)))
    }
    return wrapper
}

/** Baris tombol Kurang | Ulang (dua separuh sama lebar, 48dp). */
internal fun MainActivity.dzikirControlRow(
    onDecrement: () -> Unit, onReset: () -> Unit
): View {
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val minus = compactActionButton("Kurang satu", R.drawable.ic_minus) {
        onDecrement()
    }
    val reset = compactActionButton("Ulang", R.drawable.ic_reset) { onReset() }
    val lp1 = LinearLayout.LayoutParams(0, dp(48), 1f)
    lp1.setMargins(0, 0, dp(5), 0)
    val lp2 = LinearLayout.LayoutParams(0, dp(48), 1f)
    lp2.setMargins(dp(5), 0, 0, 0)
    row.addView(minus, lp1)
    row.addView(reset, lp2)
    return row
}

internal fun MainActivity.buildDzikirTasbih(col: LinearLayout) {
    val preset = DzikirLogic.preset(state.dzikirSession.presetId)

    // Pilihan preset: grid 2 kolom sama lebar.
    for (rowPresets in DzikirLogic.PRESETS.chunked(2)) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (item in rowPresets) {
            val selected = item.id == state.dzikirSession.presetId
            val chip = TextView(this).apply {
                text = item.title
                textSize = 13f
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else teal)
                background = roundedBg(
                    if (selected) tealBg else themed("#EAF4F2"), 14f
                )
                contentDescription = Lang.tr("Dzikir ${item.title}")
                isClickable = true
                setOnClickListener {
                    state.dzikirSession = DzikirLogic.Session(
                        item.id, item.defaultTarget
                    )
                    saveDzikirState()
                    showScreen(Screen.DZIKIR)
                }
            }
            val lp = LinearLayout.LayoutParams(0, dp(46), 1f)
            lp.setMargins(dp(3), dp(3), dp(3), dp(3))
            row.addView(chip, lp)
        }
        col.addView(row)
    }
    col.addView(spacer(12))

    // Kartu bacaan
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    card.addView(TextView(this).apply {
        text = preset.arabic
        textSize = 28f
        setTextColor(ink)
        typeface = arabicTypeface()
        layoutDirection = View.LAYOUT_DIRECTION_RTL
        textDirection = View.TEXT_DIRECTION_RTL
        gravity = Gravity.CENTER
        setLineSpacing(0f, 1.45f)
        includeFontPadding = true
    })
    card.addView(spacer(8))
    card.addView(text(preset.meaning, 13.5f, muted).apply {
        gravity = Gravity.CENTER
    })
    card.addView(spacer(6))
    card.addView(text(preset.source, 11.5f, muted, bold = true).apply {
        gravity = Gravity.CENTER
    })
    col.addView(card)
    col.addView(spacer(14))

    // Pilihan target: 33 | 100 | Kustom (tiga kolom sama lebar)
    val targetRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val targetOptions = listOf("33", "100", "Kustom")
    for ((index, label) in targetOptions.withIndex()) {
        val selected = when (label) {
            "33" -> state.dzikirSession.target == 33
            "100" -> state.dzikirSession.target == 100
            else -> state.dzikirSession.target !in DzikirLogic.TARGET_CHOICES
        }
        val chip = TextView(this).apply {
            text = if (label == "Kustom" && selected) {
                "Kustom ${state.dzikirSession.target}"
            } else {
                label
            }
            textSize = 13.5f
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(if (selected) Color.WHITE else teal)
            background = roundedBg(
                if (selected) darkGreen else themed("#EAF4F2"), 14f
            )
            contentDescription = Lang.tr("Target $label")
            isClickable = true
            setOnClickListener {
                if (label == "Kustom") {
                    showCustomTargetDialog()
                } else {
                    state.dzikirSession = state.dzikirSession.copy(
                        target = label.toInt(), count = 0, rounds = 0
                    )
                    saveDzikirState()
                    showScreen(Screen.DZIKIR)
                }
            }
        }
        val lp = LinearLayout.LayoutParams(0, dp(46), 1f)
        lp.setMargins(dp(3), 0, dp(3), 0)
        targetRow.addView(chip, lp)
    }
    col.addView(targetRow)
    col.addView(spacer(16))

    col.addView(dzikirTapCircle(
        state.dzikirSession.count, state.dzikirSession.target, state.dzikirSession.isComplete
    ) {
        if (state.dzikirSession.isComplete) {
            state.dzikirSession = state.dzikirSession.nextRound()
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        } else {
            state.dzikirSession = state.dzikirSession.tap()
            store().addDzikirTotal(
                LocalDate.now(), state.dzikirSession.presetId, 1
            )
            saveDzikirState()
            if (state.dzikirSession.isComplete) {
                vibrate(longArrayOf(0, 120, 80, 200))
                toast("Target ${preset.title} tercapai. Ketuk lingkaran " +
                    "untuk putaran berikutnya.")
            } else {
                vibrate(longArrayOf(0, 25))
            }
            showScreen(Screen.DZIKIR)
        }
    })
    if (state.dzikirSession.rounds > 0) {
        col.addView(spacer(8))
        col.addView(text(
            "Putaran selesai: ${state.dzikirSession.rounds}",
            13f, greenText, bold = true
        ).apply { gravity = Gravity.CENTER })
    }
    col.addView(spacer(14))
    col.addView(dzikirControlRow(
        onDecrement = {
            if (state.dzikirSession.count > 0) {
                state.dzikirSession = state.dzikirSession.decrement()
                store().addDzikirTotal(
                    LocalDate.now(), state.dzikirSession.presetId, -1
                )
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            }
        },
        onReset = {
            state.dzikirSession = state.dzikirSession.reset()
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        }
    ))
}

internal fun MainActivity.showCustomTargetDialog() {
    val input = EditText(this).apply {
        inputType = InputType.TYPE_CLASS_NUMBER
        hint = "Mis. 500"
        setText(state.dzikirSession.target.toString())
        setSelection(text.length)
        setTextColor(ink)
        setHintTextColor(muted)
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Target kustom (1-100.000)"))
        .setView(input)
        .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
            val value = input.text.toString().toIntOrNull()
            if (value == null || value < 1) {
                toast("Target harus angka mulai dari 1.")
            } else {
                state.dzikirSession = state.dzikirSession.copy(
                    target = DzikirLogic.sanitizeTarget(value),
                    count = 0, rounds = 0
                )
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.buildDzikirSequence(col: LinearLayout) {
    val sequence = state.dzikirSequence
    // Kemajuan langkah: empat sel sama lebar.
    val stepsRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    for ((index, step) in DzikirLogic.AFTER_PRAYER_SEQUENCE.withIndex()) {
        val preset = DzikirLogic.preset(step.first)
        val status = when {
            sequence.isDone || index < sequence.stepIndex -> "Selesai"
            index == sequence.stepIndex -> "${sequence.count}/${step.second}"
            else -> "0/${step.second}"
        }
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = roundedBg(
                when {
                    sequence.isDone || index < sequence.stepIndex ->
                        themed("#DFF3E4")
                    index == sequence.stepIndex -> themed("#FFF3D6")
                    else -> cardColor
                }, 14f
            )
            setPadding(dp(4), dp(8), dp(4), dp(8))
        }
        cell.addView(text(preset.title, 11f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        cell.addView(text(status, 11f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.setMargins(dp(3), 0, dp(3), 0)
        stepsRow.addView(cell, lp)
    }
    col.addView(stepsRow)
    col.addView(spacer(14))

    if (sequence.isDone) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(themed("#DFF3E4"), 22f)
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }
        card.addView(
            icon(R.drawable.ic_check, 36, greenText, "Selesai"),
            LinearLayout.LayoutParams(dp(36), dp(36))
        )
        card.addView(spacer(8))
        card.addView(text(
            "Dzikir setelah sholat selesai. Semoga diterima.",
            15f, greenText, bold = true
        ).apply { gravity = Gravity.CENTER })
        col.addView(card)
        col.addView(spacer(14))
        col.addView(actionButton(
            "Mulai Lagi", R.drawable.ic_reset, tealBg, Color.WHITE
        ) {
            state.dzikirSequence = DzikirLogic.SequenceState()
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        })
        return
    }

    val step = sequence.current ?: return
    val preset = DzikirLogic.preset(step.first)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    card.addView(TextView(this).apply {
        text = preset.arabic
        textSize = 28f
        setTextColor(ink)
        typeface = arabicTypeface()
        layoutDirection = View.LAYOUT_DIRECTION_RTL
        textDirection = View.TEXT_DIRECTION_RTL
        gravity = Gravity.CENTER
        setLineSpacing(0f, 1.45f)
        includeFontPadding = true
    })
    card.addView(spacer(8))
    card.addView(text(preset.meaning, 13.5f, muted).apply {
        gravity = Gravity.CENTER
    })
    card.addView(spacer(6))
    card.addView(text(preset.source, 11.5f, muted, bold = true).apply {
        gravity = Gravity.CENTER
    })
    col.addView(card)
    col.addView(spacer(16))

    col.addView(dzikirTapCircle(sequence.count, step.second, done = false) {
        val before = state.dzikirSequence
        state.dzikirSequence = state.dzikirSequence.tap()
        store().addDzikirTotal(LocalDate.now(), step.first, 1)
        saveDzikirState()
        when {
            state.dzikirSequence.isDone -> {
                vibrate(longArrayOf(0, 120, 80, 200))
                toast("Dzikir setelah sholat selesai.")
            }
            state.dzikirSequence.stepIndex != before.stepIndex ->
                vibrate(longArrayOf(0, 80, 60, 80))
            else -> vibrate(longArrayOf(0, 25))
        }
        showScreen(Screen.DZIKIR)
    })
    col.addView(spacer(14))
    col.addView(dzikirControlRow(
        onDecrement = {
            val before = state.dzikirSequence
            state.dzikirSequence = state.dzikirSequence.decrement()
            if (state.dzikirSequence != before) {
                val affected = if (before.isDone) {
                    DzikirLogic.AFTER_PRAYER_SEQUENCE.last().first
                } else if (before.count > 0) {
                    step.first
                } else {
                    DzikirLogic.AFTER_PRAYER_SEQUENCE[
                        state.dzikirSequence.stepIndex
                    ].first
                }
                store().addDzikirTotal(LocalDate.now(), affected, -1)
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            }
        },
        onReset = {
            state.dzikirSequence = DzikirLogic.SequenceState()
            saveDzikirState()
            showScreen(Screen.DZIKIR)
        }
    ))
}
