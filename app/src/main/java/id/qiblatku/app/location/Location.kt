package id.qiblatku.app.location

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.os.Looper
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Locale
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
 * Lokasi GPS, lokasi tersimpan, lokasi otomatis, nama tempat.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Baris lokasi: pin + nama tempat, koordinat di baris bawahnya. */
internal fun MainActivity.locationHeader(): View {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    row.addView(
        icon(R.drawable.ic_map_pin, 16, teal, null),
        LinearLayout.LayoutParams(dp(16), dp(16))
    )
    row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    row.addView(
        text(locationTitle(), 14f, ink, bold = true).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    box.addView(row)
    box.addView(text(coordsLabel(), 12f, muted).apply {
        setPadding(dp(24), dp(2), 0, 0)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    })
    return box
}

// =====================================================================
// Lokasi: GPS & manual
// =====================================================================


internal fun MainActivity.loadLocation() {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    if (prefs.contains("lat")) {
        state.lat = prefs.getFloat("lat", state.lat.toFloat()).toDouble()
        state.lng = prefs.getFloat("lng", state.lng.toFloat()).toDouble()
        state.locationName = prefs.getString("name", state.locationName) ?: state.locationName
        state.isDemoLocation = prefs.getBoolean("demo", true)
        state.locationSource = prefs.getString("source", if (state.isDemoLocation) "Demo" else "Manual")
            ?: "Demo"
        state.locationAccuracyM =
            if (prefs.contains("accuracy")) prefs.getFloat("accuracy", 0f) else null
        state.placeNameResolved = prefs.getBoolean("place_resolved", false)
        state.placeNameOverride = prefs.getBoolean("place_override", false)
        state.locationNote = prefs.getString("place_note", null)
        state.locationDisplayName = prefs.getString("display_name", "") ?: ""
    }
}

/**
 * Migrasi v0.5: lokasi aktif dari versi lama (SharedPreferences)
 * menjadi lokasi tersimpan pertama di SQLite, tanpa kehilangan.
 * Cermin lokasi aktif di SharedPreferences tetap dipertahankan
 * agar scheduler/widget membaca sumber yang sama.
 */
internal fun MainActivity.ensureSavedLocationsMigrated() {
    try {
        val store = store()
        var locations = store.savedLocations()
        val settings = PersonalizationSettings(this)
        if (locations.isEmpty()) {
            val id = store.insertSavedLocation(
                LocationEntry(
                    id = 0,
                    displayName = state.locationDisplayName,
                    placeName = state.locationName,
                    lat = state.lat, lng = state.lng,
                    source = state.locationSource,
                    accuracyM = state.locationAccuracyM,
                    placeResolved = state.placeNameResolved,
                    placeOverride = state.placeNameOverride,
                    note = state.locationNote
                )
            )
            settings.activeLocationId = id
            locations = store.savedLocations()
        } else if (locations.none { it.id == settings.activeLocationId }) {
            // Id aktif hilang (mis. setelah impor cadangan): pakai
            // lokasi yang cocok dengan cermin prefs, atau yang pertama.
            val match = locations.firstOrNull {
                kotlin.math.abs(it.lat - state.lat) < 0.0001 &&
                    kotlin.math.abs(it.lng - state.lng) < 0.0001
            } ?: locations.first()
            settings.activeLocationId = match.id
            applyLocationEntry(match, save = false)
        }
    } catch (_: Exception) {
        // Migrasi gagal tidak boleh membuat aplikasi gagal dibuka;
        // cermin prefs tetap dipakai seperti versi lama.
    }
}

/** Terapkan satu lokasi tersimpan sebagai lokasi aktif. */
internal fun MainActivity.applyLocationEntry(
    entry: LocationEntry, save: Boolean = true,
    temporary: Boolean = false
) {
    state.temporaryAutoLocation = temporary
    state.lat = entry.lat
    state.lng = entry.lng
    state.locationName = entry.placeName
    state.locationDisplayName = entry.displayName
    state.isDemoLocation = entry.source == "Demo"
    state.locationSource = entry.source
    state.locationAccuracyM = entry.accuracyM
    state.placeNameResolved = entry.placeResolved
    state.placeNameOverride = entry.placeOverride
    state.locationNote = entry.note
    state.geocodeToken++
    if (save) {
        PersonalizationSettings(this).activeLocationId = entry.id
        saveLocation()
        PrayerWidgets.updateAll(this)
    }
}

/** Simpan lokasi baru lalu jadikan aktif. */
internal fun MainActivity.addAndActivateLocation(entry: LocationEntry): Long {
    val id = store().insertSavedLocation(entry)
    applyLocationEntry(entry.copy(id = id))
    return id
}

internal fun MainActivity.saveLocation() {
    val editor = getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
        .putFloat("lat", state.lat.toFloat())
        .putFloat("lng", state.lng.toFloat())
        .putString("name", state.locationName)
        .putString("display_name", state.locationDisplayName)
        .putBoolean("demo", state.isDemoLocation)
        .putString("source", state.locationSource)
        .putBoolean("place_resolved", state.placeNameResolved)
        .putBoolean("place_override", state.placeNameOverride)
    if (state.locationAccuracyM != null) {
        editor.putFloat("accuracy", state.locationAccuracyM!!)
    } else {
        editor.remove("accuracy")
    }
    if (state.locationNote != null) {
        editor.putString("place_note", state.locationNote)
    } else {
        editor.remove("place_note")
    }
    editor.apply()
    // Perbarui baris lokasi aktif di SQLite agar daftar lokasi
    // selalu sama dengan lokasi yang sedang dipakai.
    try {
        val activeId = PersonalizationSettings(this).activeLocationId
        if (activeId > 0 && !state.temporaryAutoLocation) {
            store().updateSavedLocation(
                LocationEntry(
                    id = activeId,
                    displayName = state.locationDisplayName,
                    placeName = state.locationName,
                    lat = state.lat, lng = state.lng,
                    source = state.locationSource,
                    accuracyM = state.locationAccuracyM,
                    placeResolved = state.placeNameResolved,
                    placeOverride = state.placeNameOverride,
                    note = state.locationNote
                )
            )
        }
    } catch (_: Exception) {
    }
    // Lokasi berubah -> jadwal alarm adzan ikut berubah.
    AdhanScheduler.scheduleAll(this)
}

/** Judul lokasi untuk kartu/daftar, mis. "Ciledug, Kota Tangerang (demo)". */
internal fun MainActivity.locationTitle(): String =
    state.locationDisplayName.ifBlank { state.locationName } +
        if (state.isDemoLocation) " (contoh)" else ""

/** Baris sekunder: "-6,2300, 106,7200 • akurasi ±12 m". */
internal fun MainActivity.coordsLabel(): String {
    val coords = String.format(Locale("in", "ID"), "%.4f, %.4f", state.lat, state.lng)
    val parts = mutableListOf(coords)
    state.locationAccuracyM?.let { parts.add("akurasi ±${it.roundToInt()} m") }
    state.locationNote?.let { parts.add(it) }
    return parts.joinToString(" • ")
}

/**
 * Reverse-geocode koordinat menjadi nama tempat yang mudah dibaca
 * (kecamatan, kota/kabupaten, provinsi) memakai Geocoder Android.
 * Berjalan di thread latar; butuh jaringan di sebagian perangkat.
 * Perhitungan jadwal/kiblat sendiri tetap offline.
 */
internal fun MainActivity.resolvePlaceNameAsync() {
    if (state.isDemoLocation || state.placeNameOverride) return
    val token = ++state.geocodeToken
    val targetLat = state.lat
    val targetLng = state.lng
    Thread {
        var resolved: String? = null
        try {
            if (Geocoder.isPresent()) {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(this, Locale("in", "ID"))
                    .getFromLocation(targetLat, targetLng, 1)
                resolved = addresses?.firstOrNull()?.let { formatPlaceName(it) }
            }
        } catch (_: Exception) {
            resolved = null
        }
        runOnUiThread {
            if (token != state.geocodeToken) return@runOnUiThread
            if (resolved != null) {
                state.locationName = resolved
                state.placeNameResolved = true
                state.locationNote = null
            } else {
                // Jujur soal kegagalan: koordinat tetap ditampilkan.
                if (state.locationName.isBlank() ||
                    state.locationName == "Lokasi GPS" || state.locationName == "Lokasi manual"
                ) {
                    state.locationNote = "nama tempat belum tersedia"
                }
                state.placeNameResolved = false
            }
            saveLocation()
            refreshLocationScreens()
        }
    }.start()
}

internal fun MainActivity.formatPlaceName(address: Address): String? {
    val rawParts = listOfNotNull(
        address.subLocality,
        address.locality,
        address.subAdminArea,
        address.adminArea
    ).map { it.trim() }.filter { it.isNotEmpty() }
    val parts = mutableListOf<String>()
    for (part in rawParts) {
        val duplicate = parts.any {
            it.equals(part, ignoreCase = true) ||
                it.contains(part, ignoreCase = true) ||
                part.contains(it, ignoreCase = true)
        }
        if (!duplicate) parts.add(part)
    }
    if (parts.isNotEmpty()) return parts.joinToString(", ")
    return address.featureName?.takeIf { it.isNotBlank() }
        ?: address.thoroughfare?.takeIf { it.isNotBlank() }
}

/**
 * Daftar lokasi tersimpan (v0.5): ketuk untuk mengaktifkan,
 * ikon pensil untuk mengubah nama tampilan, ikon tempat sampah
 * untuk menghapus lokasi yang tidak aktif.
 */
internal fun MainActivity.showLocationDialog() {
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(12), dp(20), dp(8))
    }
    layout.addView(text(locationTitle(), 16f, ink, bold = true))
    layout.addView(text(coordsLabel(), 12.5f, muted))
    layout.addView(text("Sumber: ${state.locationSource}", 12.5f, muted))
    layout.addView(spacer(8))
    layout.addView(text(
        Lang.tr(
            "Lokasi diperbarui otomatis saat aplikasi dibuka. " +
                "Daerah yang sama dalam kira-kira 20 km, sekitar " +
                "satu kabupaten, memakai simpanan yang sudah ada. " +
                "Simpanan baru hanya dibuat bila kamu jauh dari " +
                "semua simpanan, paling banyak 12."
        ),
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    layout.addView(spacer(10))
    layout.addView(text("Lokasi tersimpan", 13f, muted, bold = true))
    layout.addView(spacer(4))

    lateinit var dialog: Dialog
    val activeId = PersonalizationSettings(this).activeLocationId
    val locations = try {
        store().savedLocations()
    } catch (_: Exception) {
        emptyList()
    }
    for (entry in locations) {
        val isActive = entry.id == activeId
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(8), dp(6), dp(8))
            background = roundedBg(
                if (isActive) themed("#DFF3E4") else themed("#EAF4F2"), 16f
            )
            contentDescription = Lang.tr("Pakai lokasi ") +
                entry.displayName.ifBlank { entry.placeName }
            setOnClickListener {
                if (!isActive) {
                    dialog.dismiss()
                    applyLocationEntry(entry)
                    showScreen(state.screen)
                    toast("Lokasi aktif: ${locationTitle()}")
                    if (!entry.placeResolved && !entry.placeOverride &&
                        entry.source != "Demo"
                    ) {
                        resolvePlaceNameAsync()
                    }
                }
            }
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(
            text(
                entry.displayName.ifBlank { entry.placeName } +
                    if (entry.source == "Demo") " (contoh)" else "",
                15f, ink, bold = true
            ).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
        )
        texts.addView(
            text(
                entry.placeName + " • " + entry.source + " • " +
                    String.format(
                        Locale("in", "ID"), "%.4f, %.4f", entry.lat, entry.lng
                    ),
                11.5f, muted
            ).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
        )
        row.addView(
            texts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        if (isActive) {
            row.addView(
                icon(R.drawable.ic_check, 20, greenText, "Lokasi aktif"),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
        }
        val editBtn = FrameLayout(this).apply {
            contentDescription = Lang.tr("Ubah nama lokasi ") +
                entry.displayName.ifBlank { entry.placeName }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                dialog.dismiss()
                showRenameLocationDialog(entry)
            }
            addView(
                icon(R.drawable.ic_edit, 20, teal, null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        row.addView(editBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        if (!isActive) {
            val deleteBtn = FrameLayout(this).apply {
                contentDescription = Lang.tr("Hapus lokasi ") +
                    entry.displayName.ifBlank { entry.placeName }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    dialog.dismiss()
                    confirmDeleteLocation(entry)
                }
                addView(
                    icon(R.drawable.ic_trash, 20, themed("#D64545"), null),
                    FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
                )
            }
            row.addView(deleteBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        }
        layout.addView(row)
        layout.addView(spacer(6))
    }

    fun option(iconRes: Int, label: String, action: () -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(12), dp(4), dp(12))
            contentDescription = label
            isClickable = true
            isFocusable = true
            setOnClickListener {
                dialog.dismiss()
                action()
            }
            addView(icon(iconRes, 22, teal, label),
                LinearLayout.LayoutParams(dp(22), dp(22)))
            addView(View(this@showLocationDialog), LinearLayout.LayoutParams(dp(12), 1))
            addView(
                text(label, 15.5f, ink).apply {
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
        }
        return row
    }
    layout.addView(option(R.drawable.ic_locate, "Perbarui lokasi sekarang") {
        requestGps()
    })
    layout.addView(option(R.drawable.ic_edit, "Tambah lokasi manual") {
        showManualLocationDialog(createNew = true)
    })
    layout.addView(option(R.drawable.ic_map_pin, "Ubah koordinat lokasi aktif") {
        showManualLocationDialog(createNew = false)
    })
    layout.addView(option(R.drawable.ic_reset, "Kembali ke lokasi contoh") {
        val demo = try {
            store().savedLocations().firstOrNull { it.source == "Demo" }
        } catch (_: Exception) {
            null
        }
        if (demo != null) {
            applyLocationEntry(demo)
        } else {
            addAndActivateLocation(
                LocationEntry(
                    id = 0, displayName = "",
                    placeName = "Ciledug, Kota Tangerang",
                    lat = -6.23, lng = 106.72, source = "Demo",
                    accuracyM = null, placeResolved = false,
                    placeOverride = false, note = null
                )
            )
        }
        showScreen(state.screen)
        toast("Kembali ke lokasi contoh")
    })
    val scroll = ScrollView(this).apply { addView(layout) }
    dialog = QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Lokasi tersimpan"))
        .setView(scroll)
        .setNegativeButton(Lang.tr("Tutup"), null)
        .create()
    dialog.show()
}

/** Ubah nama tampilan satu lokasi tersimpan. */
internal fun MainActivity.showRenameLocationDialog(entry: LocationEntry) {
    val input = EditText(this).apply {
        hint = "Nama tampilan (mis. Rumah, Kantor)"
        setText(entry.displayName)
        setSelection(text.length)
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(text("Nama tempat: ${entry.placeName}", 12.5f, muted))
        addView(input)
        addView(text(
            "Kosongkan untuk memakai nama tempat lagi.",
            12f, muted
        ).apply { setPadding(0, dp(8), 0, 0) })
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Nama lokasi"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
            val updated = entry.copy(
                displayName = input.text.toString().trim()
            )
            try {
                store().updateSavedLocation(updated)
            } catch (_: Exception) {
            }
            if (updated.id ==
                PersonalizationSettings(this).activeLocationId
            ) {
                state.locationDisplayName = updated.displayName
                saveLocation()
                PrayerWidgets.updateAll(this)
            }
            showScreen(state.screen)
            toast("Nama lokasi disimpan")
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

/** Hapus lokasi non-aktif setelah konfirmasi. */
internal fun MainActivity.confirmDeleteLocation(entry: LocationEntry) {
    val name = entry.displayName.ifBlank { entry.placeName }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Hapus lokasi?"))
        .setMessage(
            "Lokasi \"$name\" akan dihapus dari daftar tersimpan. " +
                "Lokasi aktif tidak berubah."
        )
        .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
            try {
                store().deleteSavedLocation(entry.id)
            } catch (_: Exception) {
            }
            toast("Lokasi $name dihapus")
            showLocationDialog()
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.showManualLocationDialog(createNew: Boolean) {
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
    }
    val nameInput = EditText(this).apply {
        hint = "Nama lokasi (kosongkan untuk otomatis)"
        if (!createNew && state.placeNameOverride) setText(state.locationName)
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val latInput = EditText(this).apply {
        hint = "Lintang (mis. -6.2088)"
        setText(if (createNew) "" else state.lat.toString())
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
            android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val lngInput = EditText(this).apply {
        hint = "Bujur (mis. 106.8456)"
        setText(if (createNew) "" else state.lng.toString())
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
            android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        setTextColor(ink)
        setHintTextColor(muted)
    }
    layout.addView(nameInput)
    layout.addView(latInput)
    layout.addView(lngInput)
    layout.addView(text(
        "Bila nama dikosongkan, nama tempat dicari otomatis dari koordinat.",
        12f, muted
    ).apply { setPadding(0, dp(8), 0, 0) })
    QiblatDialogBuilder(this)
        .setTitle(
            if (createNew) "Tambah lokasi manual" else "Koordinat manual"
        )
        .setView(layout)
        .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
            val newLat = latInput.text.toString().toDoubleOrNull()
            val newLng = lngInput.text.toString().toDoubleOrNull()
            if (newLat == null || newLng == null ||
                !LocationLogic.validateCoordinates(newLat, newLng)
            ) {
                toast("Koordinat tidak valid")
            } else {
                val typedName = nameInput.text.toString().trim()
                val entry = LocationEntry(
                    id = 0,
                    displayName = "",
                    placeName = typedName.ifEmpty { "Lokasi manual" },
                    lat = newLat, lng = newLng, source = "Manual",
                    accuracyM = null,
                    placeResolved = typedName.isNotEmpty(),
                    placeOverride = typedName.isNotEmpty(),
                    note = null
                )
                if (createNew) {
                    addAndActivateLocation(entry)
                } else {
                    applyLocationEntry(
                        entry.copy(
                            id = PersonalizationSettings(this)
                                .activeLocationId,
                            displayName = state.locationDisplayName
                        )
                    )
                }
                showScreen(state.screen)
                toast(
                    if (createNew) "Lokasi baru ditambahkan dan dipakai"
                    else "Lokasi diperbarui"
                )
                if (typedName.isEmpty()) resolvePlaceNameAsync()
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.hasLocationPermission(): Boolean =
    checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/** Segarkan hanya layar yang isinya bergantung lokasi aktif. */
internal fun MainActivity.refreshLocationScreens() {
    if (state.screen in setOf(
            Screen.HOME, Screen.JADWAL, Screen.KIBLAT,
            Screen.JADWAL_BULANAN, Screen.MASJID, Screen.MAKANAN,
            Screen.IMSAKIYAH, Screen.RAMADAN
        )
    ) {
        showScreen(state.screen)
    }
}

/**
 * Lokasi otomatis saat aplikasi dibuka (v2.7.1). Izin sudah ada:
 * langsung perbarui diam-diam, pengguna tidak perlu memencet.
 * Izin belum ada: minta sekali dengan bahasa awam, tidak
 * memaksa, dan tidak mengulang setiap aplikasi dibuka.
 */
internal fun MainActivity.maybeAutoUpdateLocation() {
    if (state.autoLocationAttempted || isFinishing) return
    state.autoLocationAttempted = true
    if (hasLocationPermission()) {
        startGps(silent = true)
        return
    }
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    if (prefs.getBoolean("auto_location_asked", false) || !guideDone()) {
        return
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Lokasi otomatis"))
        .setMessage(
            Lang.tr(
                "Qiblatku bisa menyesuaikan jadwal, kiblat, dan " +
                    "adzan dengan tempatmu saat aplikasi dibuka, " +
                    "tanpa kamu pencet apa pun. Lokasi hanya " +
                    "dibaca saat aplikasi dibuka dan disimpan di " +
                    "HP ini. Daerah yang sama dalam kira-kira " +
                    "20 km, sekitar satu kabupaten, memakai " +
                    "simpanan yang sudah ada, jadi daftar lokasi " +
                    "tidak menumpuk."
            )
        )
        .setPositiveButton(Lang.tr("Izinkan lokasi")) { _, _ ->
            prefs.edit().putBoolean("auto_location_asked", true).apply()
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQ_LOCATION
            )
        }
        .setNegativeButton(Lang.tr("Nanti saja")) { _, _ ->
            prefs.edit().putBoolean("auto_location_asked", true).apply()
        }
        .show()
}

/** Tombol manual tetap ada sebagai pilihan, bukan kewajiban. */
internal fun MainActivity.requestGps() {
    if (!hasLocationPermission()) {
        state.gpsSilent = false
        requestPermissions(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            REQ_LOCATION
        )
        return
    }
    startGps(silent = false)
}

internal fun MainActivity.handlePermissionResult(
    requestCode: Int, permissions: Array<out String>, grantResults: IntArray
) {
    if (requestCode == REQ_LOCATION) {
        if (grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            startGps(silent = false)
        } else {
            // Izin ditolak: tidak memaksa, lokasi sekarang tetap dipakai.
            toast(
                "Tidak apa-apa, jadwal tetap memakai lokasi saat ini"
            )
        }
    }
}

internal fun MainActivity.startGps(silent: Boolean) {
    if (state.gpsRequestInFlight) return
    state.gpsSilent = silent
    val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(
        LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER
    ).filter { lm.isProviderEnabled(it) }
    if (providers.isEmpty()) {
        if (!silent) toast("GPS/lokasi perangkat belum aktif")
        return
    }
    if (!silent) toast("Mencari lokasi GPS...")
    // Titik tersimpan HP hanya dipakai bila masih segar; titik
    // lama dari kota lain tidak boleh membuat simpanan keliru.
    val fresh = providers.mapNotNull { provider ->
        try {
            lm.getLastKnownLocation(provider)
        } catch (_: SecurityException) {
            null
        }
    }.filter {
        System.currentTimeMillis() - it.time <= 5 * 60 * 1000L
    }.maxByOrNull { it.time }
    if (fresh != null) {
        applyLocation(fresh)
        return
    }
    state.gpsRequestInFlight = true
    var requested = false
    for (provider in providers) {
        try {
            @Suppress("DEPRECATION")
            lm.requestSingleUpdate(provider, this, Looper.getMainLooper())
            requested = true
        } catch (_: SecurityException) {
        }
    }
    if (!requested) state.gpsRequestInFlight = false
    // Jangan menggantung selamanya bila GPS tidak kunjung menjawab.
    state.handler.postDelayed({ state.gpsRequestInFlight = false }, 60_000L)
}

/**
 * Terapkan titik GPS sekarang (v2.7.1): cocokkan dengan daftar
 * tersimpan dalam radius kira-kira 20 km (satu kabupaten).
 * Dekat simpanan yang ada: pakai simpanan itu, tidak tambah
 * baru. Jauh dari semua: tambah simpanan baru, atau ganti
 * lokasi contoh/tertua agar daftar tidak menumpuk. Jadwal,
 * kiblat, adzan, masjid, dan makanan mengikuti lokasi aktif
 * ini karena semuanya membaca lokasi aktif yang sama.
 */
internal fun MainActivity.applyLocation(location: Location) {
    if (state.gpsRequestInFlight) {
        state.gpsRequestInFlight = false
        try {
            (getSystemService(Context.LOCATION_SERVICE) as LocationManager)
                .removeUpdates(this)
        } catch (_: Exception) {
        }
    }
    val silent = state.gpsSilent
    state.gpsSilent = false
    val saved = try {
        store().savedLocations()
    } catch (_: Exception) {
        emptyList()
    }
    val activeId = PersonalizationSettings(this).activeLocationId
    val decision = LocationLogic.decideAutoLocation(
        saved, location.latitude, location.longitude,
        permissionGranted = true, activeId = activeId
    )
    val accuracy =
        if (location.hasAccuracy()) location.accuracy else null
    val entry = LocationLogic.entryForAutoLocation(
        decision, location.latitude, location.longitude, accuracy
    )
    when (decision.action) {
        AutoLocationAction.KEEP_CURRENT -> return
        AutoLocationAction.ADD_NEW -> {
            if (entry != null) addAndActivateLocation(entry)
        }
        AutoLocationAction.REPLACE_DEMO -> {
            if (entry != null) applyLocationEntry(entry)
            // Contoh lain yang tersisa dibersihkan agar tidak menumpuk.
            saved.filter {
                it.source.equals("Demo", ignoreCase = true) &&
                    it.id != entry?.id
            }.forEach {
                try {
                    store().deleteSavedLocation(it.id)
                } catch (_: Exception) {
                }
            }
        }
        AutoLocationAction.USE_SAVED,
        AutoLocationAction.REPLACE_OLDEST_AUTO -> {
            if (entry != null) applyLocationEntry(entry)
        }
        AutoLocationAction.USE_WITHOUT_SAVING -> {
            applyLocationEntry(
                LocationEntry(
                    id = activeId, displayName = "",
                    placeName = "Lokasi GPS",
                    lat = location.latitude, lng = location.longitude,
                    source = "GPS", accuracyM = accuracy,
                    placeResolved = false, placeOverride = false,
                    note = null
                ),
                temporary = true
            )
        }
    }
    PrayerWidgets.updateAll(this)
    if (silent) {
        refreshLocationScreens()
    } else {
        showScreen(state.screen)
        toast(
            when (decision.action) {
                AutoLocationAction.ADD_NEW ->
                    "Lokasi baru disimpan, mencari nama tempat..."
                AutoLocationAction.USE_SAVED ->
                    "Lokasi ${locationTitle()} dipakai"
                else -> "Lokasi sekarang dipakai, mencari nama tempat..."
            }
        )
    }
    if (!state.placeNameOverride) resolvePlaceNameAsync()
}

/** Kartu ringkasan lokasi aktif + tombol daftar lokasi tersimpan. */
internal fun MainActivity.buildLocationCard(): View {
    val cardView = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    cardView.addView(sectionHeader(R.drawable.ic_map_pin, "Lokasi tersimpan"))
    cardView.addView(spacer(4))
    val count = try {
        store().savedLocations().size
    } catch (_: Exception) {
        1
    }
    cardView.addView(text(
        "Aktif: ${locationTitle()} • $count lokasi tersimpan. " +
            "Lokasi diperbarui otomatis saat aplikasi dibuka; " +
            "daerah yang sama dalam kira-kira 20 km memakai " +
            "simpanan yang sudah ada, jadi daftar tidak menumpuk. " +
            "Jadwal, adzan, dan widget mengikuti lokasi aktif.",
        12f, muted
    ))
    cardView.addView(spacer(10))
    cardView.addView(actionButton(
        "Kelola lokasi tersimpan", R.drawable.ic_map_pin, tealBg, Color.WHITE
    ) { showLocationDialog() })
    return cardView
}
