package id.qiblatku.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.location.Location
import android.location.LocationListener
import android.os.Bundle
import id.qiblatku.app.backup.*
import id.qiblatku.app.location.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.state.AppState
import id.qiblatku.app.ui.*

/**
 * Qiblatku — Jadwal Sholat & Arah Kiblat.
 *
 * MainActivity hanya titik masuk: memegang keadaan (AppState) dan
 * mendelegasikan siklus hidup ke berkas per tanggung jawab (home,
 * prayer, qibla, location, adhan, settings, backup, ibadah, quran,
 * tajwid, belajar, hafalan, mosque, halal, calendar, ramadan, zakat,
 * widget, help, developer, ui, navigation, animation, onboarding).
 * Perhitungan inti Rust lewat RustBridge (offline).
 */
class MainActivity : Activity(), SensorEventListener, LocationListener {

    internal val state = AppState()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            newBase.createConfigurationContext(attachContextConfig(newBase))
        )
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Mode Ikuti sistem: buat ulang saat tema sistem berubah.
        if (PersonalizationSettings(this).themeMode == ThemeMode.SISTEM) recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Tema dialog/jendela mengikuti tema aplikasi terpilih.
        setTheme(if (state.isDark) R.style.Theme_Qiblatku_Dark else R.style.Theme_Qiblatku)
        super.onCreate(savedInstanceState)
        handleCreate(savedInstanceState)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handleNewIntent(intent)
    }

    override fun onResume() { super.onResume(); handleResume() }

    override fun onPause() { super.onPause(); handlePause() }

    override fun onSensorChanged(event: SensorEvent) = handleSensorChanged(event)

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) =
        handleAccuracyChanged(sensor, accuracy)

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        handlePermissionResult(requestCode, permissions, grantResults)
    }

    override fun onLocationChanged(location: Location) = applyLocation(location)

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

    override fun onProviderEnabled(provider: String) {}

    override fun onProviderDisabled(provider: String) {}

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        handleActivityResult(requestCode, resultCode, data)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!handleBackPressed()) super.onBackPressed()
    }
}
