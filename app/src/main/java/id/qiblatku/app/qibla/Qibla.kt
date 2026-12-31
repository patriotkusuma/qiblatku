package id.qiblatku.app.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import kotlin.math.abs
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
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Kompas kiblat dan sensor arah.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Layar Kiblat
// =====================================================================


internal fun MainActivity.buildKiblat(): View {
    val (scroll, col) = scrollColumn()
    val qibla = RustBridge.qibla(state.lat, state.lng)
    val bearing = qibla[0]

    col.addView(text("Arah Kiblat", 22f, ink, bold = true))
    col.addView(spacer(6))
    col.addView(locationHeader())
    col.addView(spacer(12))

    state.compassWasAligned = false
    val compass = CompassView(this).apply {
        darkTheme = state.isDark
        smoothMotion = animationsEnabled()
        qiblaBearing = bearing.toFloat()
        heading = currentHeading()
    }
    state.compassView = compass
    val compassSize = minOf(screenWidthDp - pagePad * 2, 300)
    val compassHolder = LinearLayout(this).apply {
        gravity = Gravity.CENTER
        addView(compass, LinearLayout.LayoutParams(dp(compassSize), dp(compassSize)))
    }
    col.addView(compassHolder)
    col.addView(spacer(12))

    state.headingStatusView = text("", 15f, ink, bold = true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(8), 0, dp(8), 0)
    }
    col.addView(state.headingStatusView)
    col.addView(spacer(12))

    // Kartu info
    val info = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(10), dp(16), dp(10))
    }
    info.addView(infoRow(R.drawable.ic_compass, "Bearing kiblat", "${formatDeg(bearing)} dari utara"))
    info.addView(infoRow(R.drawable.ic_mosque, "Jarak ke Ka'bah", formatKm(qibla[1])))
    info.addView(infoRow(R.drawable.ic_map_pin, "Koordinat", coordsLabel()))
    col.addView(info)
    col.addView(spacer(16))

    // Simulasi manual (cadangan bila sensor tidak ada / tidak akurat)
    col.addView(sectionHeader(R.drawable.ic_compass, "Simulasi arah perangkat"))
    col.addView(spacer(4))
    col.addView(
        text(
            if (hasCompassSensor())
                "Geser untuk mencoba manual, atau pakai sensor kompas perangkat."
            else
                "Perangkat ini tidak terdeteksi punya sensor kompas — gunakan geseran ini untuk simulasi arah hadap.",
            12f, muted
        )
    )
    val seek = SeekBar(this).apply {
        max = 359
        progress = currentHeading().roundToInt().coerceIn(0, 359)
        setPadding(dp(8), dp(12), dp(8), dp(12))
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                if (fromUser) {
                    state.useManualHeading = true
                    state.manualHeading = value.toFloat()
                    updateCompassUi()
                }
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }
    state.headingSeek = seek
    col.addView(seek)
    if (hasCompassSensor()) {
        col.addView(actionButton(
            "Gunakan sensor kompas", R.drawable.ic_locate,
            cardColor, teal
        ) {
            state.useManualHeading = false
            updateCompassUi()
            toast("Mode sensor kompas aktif")
        })
        col.addView(spacer(10))
    }
    val tipRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    tipRow.addView(
        icon(R.drawable.ic_info, 16, muted, null),
        LinearLayout.LayoutParams(dp(16), dp(16))
    )
    tipRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    tipRow.addView(
        text(
            "Tips: pegang HP mendatar, jauhkan dari benda logam/magnet, " +
                "dan kalibrasi dengan gerakan angka 8 bila arah terasa meleset.",
            12f, muted
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    col.addView(tipRow)
    return scroll
}

internal fun MainActivity.currentHeading(): Float =
    if (state.useManualHeading) state.manualHeading else (state.deviceHeading ?: state.manualHeading)

internal fun MainActivity.updateCompassUi() {
    val compass = state.compassView ?: return
    val heading = currentHeading()
    compass.heading = heading
    val bearing = compass.qiblaBearing
    val diff = CompassView.angleDiff(bearing, heading)
    val status = state.headingStatusView ?: return
    val source = when {
        state.useManualHeading -> "simulasi manual"
        state.deviceHeading != null -> "sensor kompas"
        else -> "menunggu sensor"
    }
    status.text = when {
        abs(diff) <= 5f ->
            "Sudah menghadap kiblat (${formatDeg(heading.toDouble())}, $source)"
        diff > 0 ->
            "Putar ke kanan ${diff.roundToInt()}° lagi • arah hadap ${formatDeg(heading.toDouble())} ($source)"
        else ->
            "Putar ke kiri ${abs(diff).roundToInt()}° lagi • arah hadap ${formatDeg(heading.toDouble())} ($source)"
    }
    val aligned = AnimationLogic.compassAligned(diff)
    status.setTextColor(if (aligned) greenText else ink)
    // Getar halus sekali saat baru tepat menghadap kiblat.
    if (animationsEnabled() &&
        AnimationLogic.shouldVibrateCompass(state.compassWasAligned, aligned)
    ) {
        try {
            val vibrator = getSystemService(
                Context.VIBRATOR_SERVICE
            ) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(
                        35L, VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(35L)
            }
        } catch (_: Exception) {
            // Getar hanya penanda tambahan, bukan keharusan.
        }
        pulseView(status, 1.04f)
    }
    state.compassWasAligned = aligned
    state.headingSeek?.let {
        if (!state.useManualHeading) it.progress = heading.roundToInt().coerceIn(0, 359)
    }
}

// =====================================================================
// Sensor kompas
// =====================================================================

internal fun MainActivity.setupSensors() {
    state.sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
    state.rotationSensor = state.sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    state.accelSensor = state.sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    state.magnetSensor = state.sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
}

internal fun MainActivity.hasCompassSensor(): Boolean =
    state.rotationSensor != null || (state.accelSensor != null && state.magnetSensor != null)

internal fun MainActivity.registerSensors() {
    val sm = state.sensorManager ?: return
    if (state.rotationSensor != null) {
        sm.registerListener(this, state.rotationSensor, SensorManager.SENSOR_DELAY_UI)
    } else {
        state.accelSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        state.magnetSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }
}

internal fun MainActivity.handleSensorChanged(event: SensorEvent) {
    val rotationMatrix = FloatArray(9)
    val orientation = FloatArray(3)
    val ok = when (event.sensor.type) {
        Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            true
        }
        Sensor.TYPE_ACCELEROMETER -> {
            state.gravityValues = event.values.clone()
            computeFromAccelMagnet(rotationMatrix)
        }
        Sensor.TYPE_MAGNETIC_FIELD -> {
            state.magnetValues = event.values.clone()
            computeFromAccelMagnet(rotationMatrix)
        }
        else -> false
    }
    if (!ok) return
    SensorManager.getOrientation(rotationMatrix, orientation)
    var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
    if (azimuth < 0) azimuth += 360f
    // Perhalus gerakan jarum (tangani loncatan 359° -> 0°).
    val prev = state.deviceHeading
    state.deviceHeading = if (prev == null) azimuth else {
        val delta = CompassView.angleDiff(azimuth, prev)
        (prev + delta * 0.25f + 360f) % 360f
    }
    if (state.screen == Screen.KIBLAT && !state.useManualHeading) updateCompassUi()
    if (state.screen == Screen.GUIDE) {
        val map = state.guideMapView
        val shown = map?.headingDeg
        if (map != null && state.deviceHeading != null &&
            (shown == null ||
                abs(CompassView.angleDiff(state.deviceHeading!!, shown)) > 3f)
        ) {
            map.headingDeg = state.deviceHeading
            map.invalidate()
        }
    }
}

internal fun MainActivity.computeFromAccelMagnet(rotationMatrix: FloatArray): Boolean {
    val g = state.gravityValues ?: return false
    val m = state.magnetValues ?: return false
    return SensorManager.getRotationMatrix(rotationMatrix, null, g, m)
}

internal fun MainActivity.handleAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE && state.screen == Screen.KIBLAT) {
        toast("Kompas kurang akurat — coba gerakan angka 8 untuk kalibrasi")
    }
}
