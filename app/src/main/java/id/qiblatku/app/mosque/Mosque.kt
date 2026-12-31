package id.qiblatku.app.mosque

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.util.Locale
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
 * Masjid terdekat dan peta ilustrasi panduan menuju masjid di dalam aplikasi.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Masjid dan musholla terdekat (v1.3, data OpenStreetMap/Overpass)
// =====================================================================

internal fun MainActivity.mosquePrefs() =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

internal fun MainActivity.mosqueFavorites(): MutableSet<String> =
    mosquePrefs().getStringSet("mosque_favorites", emptySet())
        ?.toMutableSet() ?: mutableSetOf()

internal fun MainActivity.mosqueChip(label: String, selected: Boolean, onClick: () -> Unit): View =
    text(label, 13f, if (selected) Color.WHITE else teal, bold = true).apply {
        gravity = Gravity.CENTER
        background = roundedBg(
            if (selected) tealBg else themed("#EAF4F2"), 14f
        )
        setPadding(dp(6), dp(10), dp(6), dp(10))
        minimumHeight = dp(44)
        isClickable = true
        isFocusable = true
        contentDescription = label
        setOnClickListener { onClick() }
    }

internal fun MainActivity.mosqueChipRow(
    labels: List<String>, selected: String, onPick: (String) -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    labels.forEachIndexed { index, label ->
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
        row.addView(mosqueChip(label, label == selected) { onPick(label) }, lp)
    }
    return row
}

/** Peta skematik posisi relatif (bukan ubin peta; lihat MosqueLogic). */
internal fun MainActivity.mosqueSchematicMap(places: List<MosqueLogic.Place>): View {
    val centerLat = state.mosqueCenterLat ?: state.lat
    val centerLng = state.mosqueCenterLng ?: state.lng
    val maxDist = maxOf(
        state.mosqueRadiusM.toDouble(),
        places.maxOfOrNull { it.distanceM } ?: 1.0
    )
    return object : View(this) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val scale = (minOf(width, height) / 2f - dp(18)) / maxDist
            paint.style = Paint.Style.FILL
            paint.color = themed("#EAF4F2")
            canvas.drawRoundRect(
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                dp(20).toFloat(), dp(20).toFloat(), paint
            )
            // Lingkaran radius + arah mata angin sederhana.
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1).toFloat()
            paint.color = themed("#BFDCD6")
            for (fraction in listOf(0.33f, 0.66f, 1f)) {
                canvas.drawCircle(
                    cx, cy,
                    (minOf(width, height) / 2f - dp(18)) * fraction, paint
                )
            }
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = dp(12).toFloat()
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("U", cx, dp(16).toFloat(), paint)
            // Penanda masjid/musholla.
            for (place in places.take(30)) {
                val dx = (place.lng - centerLng) * 111320.0 *
                    kotlin.math.cos(Math.toRadians(centerLat))
                val dy = (place.lat - centerLat) * 110540.0
                val x = cx + (dx * scale).toFloat()
                val y = cy - (dy * scale).toFloat()
                paint.color = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
                    themed("#D96F1E")
                } else {
                    tealBg
                }
                canvas.drawCircle(x, y, dp(7).toFloat(), paint)
                paint.color = Color.WHITE
                canvas.drawCircle(x, y, dp(3).toFloat(), paint)
            }
            // Posisi pengguna di tengah.
            paint.color = themed("#C94F83")
            canvas.drawCircle(cx, cy, dp(9).toFloat(), paint)
            paint.color = Color.WHITE
            canvas.drawCircle(cx, cy, dp(4).toFloat(), paint)
        }
    }.apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(230)
        )
        contentDescription = Lang.tr("Gambar arah masjid terdekat")
    }
}

internal fun MainActivity.buildMasjid(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Masjid Terdekat") { goBackOr(Screen.HOME) })
    col.addView(spacer(10))
    col.addView(tempatTabs(Screen.MASJID))
    col.addView(spacer(12))
    col.addView(text(
        "Cari masjid dan musholla di sekitar lokasimu.",
        13.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(spacer(12))

    val centerLabel = state.mosqueCenterLabel ?: locationTitle()
    val locationCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    locationCard.addView(text("Mencari dari", 12.5f, muted, bold = true))
    locationCard.addView(spacer(2))
    locationCard.addView(text(centerLabel, 16f, ink, bold = true))
    locationCard.addView(spacer(10))
    val locRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val gpsBtn = compactActionButton("GPS sekarang", R.drawable.ic_locate) {
        state.mosqueCenterLat = null
        state.mosqueCenterLng = null
        state.mosqueCenterLabel = null
        requestGps()
        toast("Lokasi GPS diperbarui, lalu ketuk Cari masjid")
        showScreen(Screen.MASJID)
    }
    val savedBtn = compactActionButton("Lokasi tersimpan", R.drawable.ic_map_pin) {
        showMosqueSavedLocationDialog()
    }
    val llp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    llp.setMargins(0, 0, dp(4), 0)
    val rlp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    rlp.setMargins(dp(4), 0, 0, 0)
    locRow.addView(gpsBtn, llp)
    locRow.addView(savedBtn, rlp)
    locationCard.addView(locRow)
    col.addView(locationCard)
    col.addView(spacer(12))

    col.addView(text("Jarak pencarian", 13f, muted, bold = true))
    col.addView(spacer(6))
    col.addView(mosqueChipRow(
        listOf("1 km", "2 km", "5 km", "10 km", "20 km"),
        "${state.mosqueRadiusM / 1000} km"
    ) { label ->
        state.mosqueRadiusM = label.removeSuffix(" km").toInt() * 1000
        showScreen(Screen.MASJID)
    })
    col.addView(spacer(12))
    col.addView(text("Tampilkan", 13f, muted, bold = true))
    col.addView(spacer(6))
    col.addView(mosqueChipRow(
        listOf("Semua", "Masjid", "Musholla", "Favorit"), state.mosqueFilter
    ) { label ->
        state.mosqueFilter = label
        showScreen(Screen.MASJID)
    })
    col.addView(spacer(14))

    val searchBtn = compactActionButton(
        if (state.mosqueSearching) "Mencari..." else "Cari masjid terdekat",
        R.drawable.ic_search
    ) {
        if (!state.mosqueSearching) confirmMosqueSearch()
    }
    col.addView(searchBtn)
    col.addView(spacer(8))
    col.addView(text(
        "Lokasimu hanya dipakai saat kamu menekan tombol cari.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })

    state.mosqueStatus?.let { status ->
        col.addView(spacer(12))
        col.addView(text(status, 13.5f, ink).apply {
            setLineSpacing(0f, 1.35f)
            background = roundedBg(themed("#FFF8E6"), 16f)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        })
        if (!state.mosqueSearching) {
            col.addView(spacer(10))
            val retryRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val retryBtn = compactActionButton(
                "Coba lagi", R.drawable.ic_reset
            ) { confirmMosqueSearch() }
            val mapsBtn = compactActionButton(
                "Cari di aplikasi peta", R.drawable.ic_map_pin
            ) { openMapsMosqueSearch() }
            val rlp1 = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            rlp1.setMargins(0, 0, dp(4), 0)
            val rlp2 = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            rlp2.setMargins(dp(4), 0, 0, 0)
            retryRow.addView(retryBtn, rlp1)
            retryRow.addView(mapsBtn, rlp2)
            col.addView(retryRow)
            if (state.mosqueRadiusM < 20000) {
                col.addView(spacer(8))
                col.addView(compactActionButton(
                    "Perbesar jarak jadi 20 km lalu cari",
                    R.drawable.ic_search
                ) {
                    state.mosqueRadiusM = 20000
                    confirmMosqueSearch()
                })
            }
        }
    }

    val visible = if (state.mosqueFilter == "Favorit") {
        val favs = mosqueFavorites()
        state.mosquePlaces.filter { it.id in favs }
    } else {
        MosqueLogic.filterPlaces(state.mosquePlaces, state.mosqueFilter)
    }
    if (visible.isNotEmpty()) {
        col.addView(spacer(16))
        col.addView(mosqueSchematicMap(visible))
        col.addView(spacer(6))
        col.addView(text(
            "Titik tengah adalah lokasimu. Ketuk Panduan ke " +
                "sini pada masjid tujuan untuk dipandu sampai " +
                "tujuan di dalam Qiblatku.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(14))
        col.addView(text(
            "${visible.size} tempat terdekat", 17f, ink, bold = true
        ))
        col.addView(spacer(8))
        val favorites = mosqueFavorites()
        for (place in visible) {
            col.addView(mosquePlaceCard(place, place.id in favorites))
            col.addView(spacer(10))
        }
    } else if (!state.mosqueSearching && state.mosqueCacheAtMs > 0) {
        col.addView(spacer(16))
        col.addView(text(
            "Belum ada hasil untuk saringan ini. Coba tampilkan " +
                "Semua, atau perbesar jarak pencarian lalu cari lagi.",
            13.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
    }

    col.addView(spacer(10))
    col.addView(text(MosqueLogic.ATTRIBUTION, 12f, muted, bold = true))
    if (state.mosqueCacheAtMs > 0) {
        col.addView(text(
            "Hasil diambil " + tanggalJam(state.mosqueCacheAtMs) + ".",
            12f, muted
        ))
    }
    col.addView(text(
        "Nama dan alamat bisa belum lengkap di sebagian daerah.",
        12f, muted
    ))
    col.addView(spacer(12))
    col.addView(compactActionButton(
        "Direktori masjid resmi SIMAS", R.drawable.ic_globe
    ) { openExternalUrl(HalalLogic.SIMAS_URL) })
    col.addView(spacer(6))
    col.addView(text(
        "SIMAS adalah direktori masjid dan musholla resmi " +
            "Kementerian Agama. Tombol ini membuka situsnya " +
            "di peramban HP-mu.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return scroll
}

internal fun MainActivity.mosquePlaceCard(place: MosqueLogic.Place, favorite: Boolean): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        isClickable = true
        isFocusable = true
        contentDescription = place.displayName
        setOnClickListener { showMosqueDetail(place) }
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        text(place.displayName, 16f, ink, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    val star = FrameLayout(this).apply {
        background = roundedBg(
            if (favorite) themed("#FFF3D6") else themed("#F1E4C8"), 14f
        )
        contentDescription = if (favorite) {
            "Hapus dari favorit"
        } else {
            "Simpan ke favorit"
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            val favorites = mosqueFavorites()
            if (favorite) favorites.remove(place.id) else favorites.add(place.id)
            mosquePrefs().edit()
                .putStringSet("mosque_favorites", favorites).apply()
            toast(
                if (favorite) "Dihapus dari favorit"
                else "Disimpan ke favorit"
            )
            showScreen(Screen.MASJID)
        }
        addView(
            icon(
                R.drawable.ic_star, 20,
                if (favorite) themed("#9A6B12") else muted, null
            ),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(head)
    card.addView(spacer(4))
    val kindLabel = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
        "Musholla"
    } else {
        "Masjid"
    }
    card.addView(text(
        "$kindLabel • ${MosqueLogic.formatDistance(place.distanceM)} " +
            "ke arah ${MosqueLogic.cardinal(place.bearingDeg)}",
        13.5f, teal, bold = true
    ))
    if (place.address.isNotBlank()) {
        card.addView(spacer(3))
        card.addView(text(place.address, 13f, muted))
    }
    card.addView(spacer(10))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val routeBtn = compactActionButton(
        "Panduan ke sini", R.drawable.ic_navigation
    ) {
        openGuide(place)
    }
    val detailBtn = compactActionButton("Rincian", R.drawable.ic_info) {
        showMosqueDetail(place)
    }
    val llp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    llp.setMargins(0, 0, dp(4), 0)
    val rlp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    rlp.setMargins(dp(4), 0, 0, 0)
    row.addView(routeBtn, llp)
    row.addView(detailBtn, rlp)
    card.addView(row)
    return card
}

internal fun MainActivity.showMosqueDetail(place: MosqueLogic.Place) {
    val kindLabel = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
        "Musholla"
    } else {
        "Masjid"
    }
    val message = buildString {
        append(kindLabel)
        append(" • ")
        append(MosqueLogic.formatDistance(place.distanceM))
        append(" ke arah ")
        append(MosqueLogic.cardinal(place.bearingDeg))
        if (place.address.isNotBlank()) {
            append("\n\nAlamat di data peta: ")
            append(place.address)
        }
        append("\n\n")
        append(MosqueLogic.ATTRIBUTION)
        append(".")
    }
    QiblatDialogBuilder(this)
        .setTitle(place.displayName)
        .setMessage(message)
        .setPositiveButton(Lang.tr("Panduan ke sini")) { _, _ ->
            openGuide(place)
        }
        .setNeutralButton(Lang.tr("Arah kiblat")) { _, _ ->
            showScreen(Screen.KIBLAT)
        }
        .setNegativeButton(Lang.tr("Tutup"), null)
        .show()
}

internal fun MainActivity.showMosqueSavedLocationDialog(target: Screen = Screen.MASJID) {
    val locations = try {
        store().savedLocations()
    } catch (_: Exception) {
        emptyList()
    }
    if (locations.isEmpty()) {
        toast("Belum ada lokasi tersimpan")
        return
    }
    val labels = locations.map {
        it.displayName.ifBlank { it.placeName }.ifBlank { "Lokasi tersimpan" }
    }.toTypedArray()
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Cari dari lokasi tersimpan"))
        .setItems(labels) { _, which ->
            val entry = locations[which]
            state.mosqueCenterLat = entry.lat
            state.mosqueCenterLng = entry.lng
            state.mosqueCenterLabel = labels[which]
            showScreen(target)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.confirmMosqueSearch() {
    if (mosquePrefs().getBoolean("mosque_privacy_ok", false)) {
        runMosqueSearch()
        return
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Sebelum mencari"))
        .setMessage(
            "Untuk mencari masjid terdekat, lokasimu dipakai " +
                "sekali saat kamu menekan tombol cari. Qiblatku " +
                "tidak mengikuti lokasimu di latar belakang."
        )
        .setPositiveButton(Lang.tr("Cari sekarang")) { _, _ ->
            mosquePrefs().edit().putBoolean("mosque_privacy_ok", true).apply()
            runMosqueSearch()
        }
        .setNegativeButton(Lang.tr("Nanti saja"), null)
        .show()
}

internal fun MainActivity.openMapsMosqueSearch() {
    val centerLat = state.mosqueCenterLat ?: state.lat
    val centerLng = state.mosqueCenterLng ?: state.lng
    val uri = android.net.Uri.parse(
        "geo:$centerLat,$centerLng?q=" +
            android.net.Uri.encode("masjid")
    )
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        toast("Aplikasi peta tidak ditemukan di HP ini")
    }
}

internal fun MainActivity.runMosqueSearch() {
    val centerLat = state.mosqueCenterLat ?: state.lat
    val centerLng = state.mosqueCenterLng ?: state.lng
    val centerLabel = state.mosqueCenterLabel ?: locationTitle()
    val radius = state.mosqueRadiusM
    state.mosqueSearching = true
    state.mosqueStatus = "Mencari masjid dan musholla di sekitar $centerLabel..."
    showScreen(Screen.MASJID)
    kotlin.concurrent.thread(name = "masjid-search") {
        val result = if (MurottalDownloads.isOnline(this)) {
            MosqueSearch.search(centerLat, centerLng, radius)
        } else {
            MosqueSearch.Result.Failure
        }
        runOnUiThread {
            state.mosqueSearching = false
            when (result) {
                is MosqueSearch.Result.Success -> {
                    state.mosquePlaces = result.places
                    state.mosqueCacheAtMs = System.currentTimeMillis()
                    // Hasil kosong tidak menimpa hasil baik lama.
                    if (result.places.isNotEmpty()) {
                        MosqueSearch.saveCache(
                            filesDir,
                            MosqueLogic.Cache(
                                state.mosqueCacheAtMs, centerLat, centerLng,
                                radius, centerLabel, result.places
                            )
                        )
                    }
                    state.mosqueStatus = if (result.places.isEmpty()) {
                        "Belum ditemukan masjid atau musholla " +
                            "dalam ${radius / 1000} km dari " +
                            "$centerLabel. Coba perbesar jarak, " +
                            "atau cari lewat aplikasi peta."
                    } else {
                        null
                    }
                }
                is MosqueSearch.Result.Failure -> {
                    // Gagal terhubung BUKAN berarti tidak ada
                    // masjid; katakan apa adanya.
                    val cache = MosqueSearch.loadCache(filesDir)
                    val cacheNear = cache != null &&
                        LocationLogic.haversineKm(
                            centerLat, centerLng,
                            cache.centerLat, cache.centerLng
                        ) < 2.0 && cache.places.isNotEmpty()
                    if (cache != null && cacheNear) {
                        state.mosquePlaces = cache.places
                        state.mosqueCacheAtMs = cache.fetchedAtMs
                        val whenText = java.text.SimpleDateFormat(
                            "d MMMM yyyy HH:mm", Locale("in", "ID")
                        ).format(java.util.Date(cache.fetchedAtMs))
                        state.mosqueStatus =
                            "Belum bisa mengambil data terbaru. " +
                                "Ini hasil pencarian terakhir dari " +
                                "${cache.centerLabel} pada $whenText."
                    } else {
                        state.mosquePlaces = emptyList()
                        state.mosqueStatus =
                            "Belum bisa mencari sekarang. " +
                                "Periksa internetmu, lalu ketuk " +
                                "Coba lagi."
                    }
                }
            }
            if (state.screen == Screen.MASJID) showScreen(Screen.MASJID)
        }
    }
}

// =====================================================================
// Halal dan tempat makan (v2.7.0)
//
// Cek sertifikat hanya lewat tautan resmi BPJPH; aplikasi tidak
// menentukan halal/tidak. Catatan hasil cek adalah catatan
// manual pengguna di HP ini dan ikut cadangan. Tempat makan
// dari OpenStreetMap hanya yang bertanda jelas halal di data
// peta, berlabel jujur bukan sertifikat.
// =====================================================================

/** Tiga tab sama lebar: Masjid, Makanan, Cek Halal. */
internal fun MainActivity.tempatTabs(active: Screen): View {
    val labels = listOf(
        "Masjid" to Screen.MASJID,
        "Makanan" to Screen.MAKANAN,
        "Cek Halal" to Screen.HALAL
    )
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    labels.forEachIndexed { index, (label, target) ->
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
        row.addView(
            mosqueChip(label, target == active) {
                if (target != active) {
                    showScreen(target, recordHistory = false)
                }
            }, lp
        )
    }
    return row
}
