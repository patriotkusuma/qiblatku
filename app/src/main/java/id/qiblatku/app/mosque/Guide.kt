package id.qiblatku.app.mosque

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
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

internal fun MainActivity.openMosqueRoute(place: MosqueLogic.Place) {
    val uri = android.net.Uri.parse(
        "geo:${place.lat},${place.lng}?q=" +
            android.net.Uri.encode("${place.lat},${place.lng}(${place.displayName})")
    )
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Aplikasi peta tidak ditemukan"))
            .setMessage(
                "${place.displayName} berada " +
                    "${MosqueLogic.formatDistance(place.distanceM)} " +
                    "ke arah ${MosqueLogic.cardinal(place.bearingDeg)} " +
                    "dari lokasimu. Panduan di dalam Qiblatku tetap " +
                    "bisa dipakai tanpa aplikasi peta lain."
            )
            .setPositiveButton(Lang.tr("Mengerti"), null)
            .show()
    }
}

// =====================================================================
// Panduan ke masjid di dalam aplikasi (v2.3.0)
//
// Peta ilustrasi digambar sendiri dari jalan OpenStreetMap,
// rute mengikuti jalan dari OSRM, panduan hidup selama layar
// terbuka. Lokasi hanya dipakai selama layar ini terbuka;
// keluar layar menghentikannya. Bila rute gagal diambil,
// panduan arah lurus tetap ditampilkan dengan label jujur.
// =====================================================================

internal fun MainActivity.openGuide(place: MosqueLogic.Place) {
    state.guideKindLabel = null
    state.guideReturnScreen = Screen.MASJID
    if (state.guidePlace?.id != place.id) {
        state.guideRoute = null
        state.guideRoads = emptyList()
        state.guideFallback = false
        state.guideArrived = false
        state.guideOffRoute = false
        state.guideStarted = false
    }
    state.guidePlace = place
    state.guideUserPoint = RouteLogic.GeoPoint(
        state.mosqueCenterLat ?: state.lat, state.mosqueCenterLng ?: state.lng
    )
    showScreen(Screen.GUIDE)
}

internal fun MainActivity.guidePalette(): GuideMapView.Palette =
    GuideMapView.Palette(
        background = themed("#EAF4F2"),
        park = themed("#D6F0DC"),
        water = if (state.isDark) {
            Color.parseColor("#1E3A4A")
        } else {
            Color.parseColor("#BFE0EE")
        },
        roadCasing = if (state.isDark) {
            Color.parseColor("#4A4436")
        } else {
            Color.parseColor("#D8CFBC")
        },
        road = if (state.isDark) {
            Color.parseColor("#3A352A")
        } else {
            Color.WHITE
        },
        roadMajor = if (state.isDark) {
            Color.parseColor("#57492A")
        } else {
            Color.parseColor("#F7E3B8")
        },
        route = tealBg,
        routeCasing = gold,
        routePassed = muted,
        userDot = Color.parseColor("#1D6FD1"),
        destPin = tealBg,
        gold = gold,
        ink = ink,
        muted = muted,
        labelHalo = if (state.isDark) {
            Color.parseColor("#242019")
        } else {
            Color.parseColor("#FBF3E2")
        }
    )

internal fun MainActivity.buildGuide(): View {
    val place = state.guidePlace ?: return buildMasjid()
    val dest = RouteLogic.GeoPoint(place.lat, place.lng)
    val user = state.guideUserPoint ?: RouteLogic.GeoPoint(state.lat, state.lng)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(cream)
        setPadding(dp(pagePad), dp(14), dp(pagePad), dp(16))
    }
    root.addView(screenHeader("Panduan perjalanan") {
        goBackOr(state.guideReturnScreen)
    })
    root.addView(spacer(6))
    val kindLabel = state.guideKindLabel
        ?: if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
            "Musholla"
        } else {
            "Masjid"
        }
    root.addView(text(place.displayName, 17f, ink, bold = true))
    root.addView(text(
        "$kindLabel • ${MosqueLogic.formatDistance(place.distanceM)} " +
            "dari titik awal",
        12.5f, muted
    ))
    root.addView(spacer(10))

    if (state.guideStarted) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = when {
                state.guideArrived -> roundedBg(darkGreen, 20f)
                state.guideOffRoute || state.guideFallback ->
                    roundedBg(themed("#FFF3D6"), 20f)
                else -> developerGradient(20f)
            }
            setPadding(dp(14), dp(12), dp(14), dp(12))
            minimumHeight = dp(72)
        }
        val onCard = if (state.guideOffRoute || state.guideFallback) {
            ink
        } else {
            Color.WHITE
        }
        card.addView(
            iconCircle(
                if (state.guideArrived) {
                    R.drawable.ic_check
                } else {
                    R.drawable.ic_navigation
                },
                48, 24,
                if (state.guideOffRoute || state.guideFallback) {
                    themed("#F7E3B8")
                } else {
                    Color.argb(46, 255, 255, 255)
                },
                if (state.guideOffRoute || state.guideFallback) {
                    themed("#9A6B12")
                } else {
                    Color.WHITE
                }
            ),
            LinearLayout.LayoutParams(dp(48), dp(48))
        )
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        val instruction = text("", 16f, onCard, bold = true).apply {
            setLineSpacing(0f, 1.2f)
        }
        state.guideInstructionView = instruction
        texts.addView(instruction)
        val stats = text(
            "", 12.5f,
            if (state.guideOffRoute || state.guideFallback) {
                muted
            } else {
                goldOnGreen
            }
        )
        state.guideStatsView = stats
        texts.addView(stats)
        card.addView(
            texts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        root.addView(card)
        root.addView(spacer(10))
    }

    val map = GuideMapView(this).apply {
        palette = guidePalette()
        roads = state.guideRoads
        route = state.guideRoute
        userPoint = user
        destPoint = dest
        destLabel = place.displayName
        headingDeg = state.deviceHeading
        fallbackStraight = state.guideFallback || state.guideRoute == null
        northLabel = if (Lang.english) "N" else "U"
        contentDescription = Lang.tr("Peta panduan ke masjid")
        onUserPanned = { /* tombol Ikuti saya tetap tersedia */ }
    }
    state.guideMapView = map
    map.minimumHeight = dp(240)
    root.addView(
        map,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )
    )
    root.addView(spacer(10))

    val bottom = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    bottom.addView(text("Cara jalan", 13f, muted, bold = true))
    bottom.addView(spacer(6))
    bottom.addView(mosqueChipRow(
        listOf("Jalan kaki", "Motor atau mobil"),
        if (state.guideMode == RouteLogic.TravelMode.FOOT) {
            "Jalan kaki"
        } else {
            "Motor atau mobil"
        }
    ) { label ->
        val picked = if (label == "Jalan kaki") {
            RouteLogic.TravelMode.FOOT
        } else {
            RouteLogic.TravelMode.VEHICLE
        }
        if (picked != state.guideMode) {
            state.guideMode = picked
            if (state.guideStarted && !state.guideLoading) {
                fetchGuideRoute()
            } else {
                showScreen(Screen.GUIDE, recordHistory = false)
            }
        }
    })
    bottom.addView(spacer(10))
    if (!state.guideStarted) {
        bottom.addView(text(
            "Titik awal dan tujuan dikirim ke layanan rute " +
                "OpenStreetMap hanya saat kamu menekan Mulai " +
                "panduan, agar jalannya bisa digambar. Selama " +
                "panduan, posisimu hanya dibaca di HP ini dan " +
                "berhenti begitu kamu keluar layar ini.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.3f) })
        bottom.addView(spacer(10))
        bottom.addView(actionButton(
            "Mulai panduan", R.drawable.ic_navigation,
            tealBg, Color.WHITE
        ) { startGuide() })
        bottom.addView(spacer(4))
        bottom.addView(text(
            "Buka di aplikasi peta lain", 13f, teal, bold = true
        ).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(44)
            setPadding(0, dp(12), 0, dp(8))
            isClickable = true
            isFocusable = true
            setOnClickListener { openMosqueRoute(place) }
        })
    } else {
        if (state.guideLoading) {
            bottom.addView(text(
                "Mengambil rute dan gambar jalan...",
                13f, muted, bold = true
            ).apply { gravity = Gravity.CENTER })
            bottom.addView(spacer(10))
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val followBtn = compactActionButton(
            "Ikuti saya", R.drawable.ic_locate
        ) {
            state.guideMapView?.follow(
                if (state.guideMode == RouteLogic.TravelMode.FOOT) {
                    2.2
                } else {
                    4.0
                }
            )
        }
        val recalcBtn = compactActionButton(
            if (state.guideFallback) "Coba rute lagi" else "Hitung ulang",
            R.drawable.ic_reset
        ) {
            if (!state.guideLoading) fetchGuideRoute()
        }
        val doneBtn = compactActionButton(
            "Selesai", R.drawable.ic_check
        ) {
            goBackOr(state.guideReturnScreen)
        }
        val buttons = listOf(followBtn, recalcBtn, doneBtn)
        buttons.forEachIndexed { index, button ->
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
            row.addView(button, lp)
        }
        bottom.addView(row)
        bottom.addView(spacer(8))
        bottom.addView(text(
            "Peta dan rute dari OpenStreetMap. Bila jalan di " +
                "lapangan berbeda, utamakan keadaan sebenarnya.",
            11.5f, muted
        ).apply { gravity = Gravity.CENTER })
    }
    root.addView(bottom)
    if (state.guideStarted) {
        startGuideLocation()
        refreshGuideUi()
    }
    return root
}

internal fun MainActivity.startGuide() {
    if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) !=
        PackageManager.PERMISSION_GRANTED &&
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        requestPermissions(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            REQ_LOCATION
        )
        toast("Izinkan lokasi, lalu ketuk Mulai panduan lagi")
        return
    }
    state.guideStarted = true
    state.guideArrived = false
    state.guideOffRoute = false
    showScreen(Screen.GUIDE, recordHistory = false)
    fetchGuideRoute()
}

/** Minta rute + jalan sekali; gagal berarti panduan arah lurus. */
internal fun MainActivity.fetchGuideRoute() {
    val place = state.guidePlace ?: return
    val dest = RouteLogic.GeoPoint(place.lat, place.lng)
    val from = state.guideUserPoint ?: RouteLogic.GeoPoint(state.lat, state.lng)
    val mode = state.guideMode
    state.guideLoading = true
    showScreen(Screen.GUIDE, recordHistory = false)
    kotlin.concurrent.thread(name = "panduan-rute") {
        val route = RouteService.fetchRoute(mode, from, dest)
        val roads = RouteService.fetchRoads(
            RouteLogic.bboxFor(from, dest)
        )
        var usedRoute = route
        var usedRoads = roads
        var fallback = false
        if (route != null) {
            RouteService.saveCache(
                filesDir,
                RouteLogic.GuideCache(place.id, mode, route, roads)
            )
        } else {
            val cache = RouteService.loadCache(filesDir)
            if (cache != null && cache.destId == place.id &&
                cache.mode == mode
            ) {
                usedRoute = cache.route
                if (usedRoads.isEmpty()) usedRoads = cache.roads
            } else {
                fallback = true
            }
        }
        runOnUiThread {
            state.guideLoading = false
            if (state.screen != Screen.GUIDE || state.guidePlace?.id != place.id) {
                return@runOnUiThread
            }
            state.guideRoute = usedRoute
            state.guideRoads = usedRoads
            state.guideFallback = fallback
            showScreen(Screen.GUIDE, recordHistory = false)
            state.guideMapView?.follow(
                if (mode == RouteLogic.TravelMode.FOOT) 2.2 else 4.0
            )
            if (fallback) {
                toast(
                    "Rute jalan belum bisa diambil, panduan arah " +
                        "lurus ditampilkan"
                )
            }
        }
    }
}

internal fun MainActivity.startGuideLocation() {
    if (state.guideLocationListener != null) return
    if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) !=
        PackageManager.PERMISSION_GRANTED &&
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    val lm = getSystemService(Context.LOCATION_SERVICE)
        as LocationManager
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            state.guideUserPoint = RouteLogic.GeoPoint(
                location.latitude, location.longitude
            )
            if (state.screen == Screen.GUIDE) refreshGuideUi()
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(
            provider: String?, status: Int, extras: Bundle?
        ) {
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }
    state.guideLocationListener = listener
    try {
        lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?.let {
                state.guideUserPoint = RouteLogic.GeoPoint(
                    it.latitude, it.longitude
                )
            }
        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            lm.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, 2000L, 2f, listener
            )
        }
        if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            lm.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER, 5000L, 5f, listener
            )
        }
    } catch (_: SecurityException) {
        state.guideLocationListener = null
    }
}

internal fun MainActivity.stopGuideLocation() {
    val listener = state.guideLocationListener ?: return
    state.guideLocationListener = null
    try {
        val lm = getSystemService(Context.LOCATION_SERVICE)
            as LocationManager
        lm.removeUpdates(listener)
    } catch (_: Exception) {
    }
}

/** Perbarui petunjuk, sisa jarak, dan peta tanpa membangun ulang. */
internal fun MainActivity.refreshGuideUi() {
    val place = state.guidePlace ?: return
    val dest = RouteLogic.GeoPoint(place.lat, place.lng)
    val user = state.guideUserPoint ?: return
    val arrivedNow = state.guideStarted &&
        RouteLogic.isArrived(user, dest)
    val route = state.guideRoute
    var offRouteNow = false
    var instructionText: String
    var statsText: String
    if (state.guideLoading) {
        instructionText = Lang.tr("Mengambil rute...")
        statsText = Lang.tr("Sebentar, jalan sedang digambar")
    } else if (arrivedNow) {
        instructionText = Lang.tr("Sudah sampai. Selamat beribadah")
        statsText = place.displayName
    } else if (route != null && !state.guideFallback) {
        val progress = RouteLogic.progressOnRoute(route, user)
        offRouteNow = RouteLogic.isOffRoute(progress)
        val instruction = RouteLogic.nextInstruction(
            route, progress, Lang.english
        )
        instructionText = if (offRouteNow) {
            Lang.tr("Kamu keluar dari rute. Ketuk Hitung ulang")
        } else {
            instruction.text
        }
        val eta = RouteLogic.etaMinutes(route, progress)
        statsText = if (Lang.english) {
            "Remaining ${MosqueLogic.formatDistance(progress.remainingM)}" +
                " • about $eta min"
        } else {
            "Sisa ${MosqueLogic.formatDistance(progress.remainingM)}" +
                " • sekitar $eta menit"
        }
        state.guideMapView?.let { map ->
            map.snappedPoint = progress.snapped
            map.alongM = progress.alongM
        }
    } else {
        val straight = RouteLogic.distanceM(user, dest)
        val bearing = MosqueLogic.bearingDeg(
            user.lat, user.lng, dest.lat, dest.lng
        )
        instructionText = Lang.tr(
            "Ikuti panah putus-putus ke arah masjid"
        )
        statsText = if (Lang.english) {
            "Straight-line ${MosqueLogic.formatDistance(straight)}" +
                " • ${MosqueLogic.cardinal(bearing)}" +
                " • not a road route"
        } else {
            "Jarak lurus ${MosqueLogic.formatDistance(straight)}" +
                " • ke arah ${MosqueLogic.cardinal(bearing)}" +
                " • bukan rute jalan"
        }
    }
    state.guideInstructionView?.text = instructionText
    state.guideStatsView?.text = statsText
    state.guideMapView?.let { map ->
        map.userPoint = user
        map.headingDeg = state.deviceHeading
        map.invalidate()
    }
    if (arrivedNow != state.guideArrived || offRouteNow != state.guideOffRoute) {
        state.guideArrived = arrivedNow
        state.guideOffRoute = offRouteNow
        if (state.screen == Screen.GUIDE) {
            showScreen(Screen.GUIDE, recordHistory = false)
        }
    }
}
