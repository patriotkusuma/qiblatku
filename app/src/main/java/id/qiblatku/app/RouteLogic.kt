package id.qiblatku.app

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Panduan ke masjid di dalam Qiblatku (v2.3.0).
 *
 * Keputusan pemilik 2026-12-28: peta harus punya UI ilustrasi
 * sendiri di dalam aplikasi dan panduan perjalanan tidak boleh
 * memaksa membuka aplikasi peta lain. Ubin tile.openstreetmap.org
 * tetap TIDAK dipakai (kebijakan ubin OSM); sebagai gantinya jalan
 * digambar sendiri di canvas dari geometri OpenStreetMap yang
 * diambil sekali lewat Overpass, dan rute mengikuti jalan diminta
 * ke OSRM FOSSGIS (routing.openstreetmap.de, profil routed-foot /
 * routed-car). Syarat layanan rute: pemakaian wajar non-komersial,
 * sekitar maks 1 permintaan/detik, User-Agent pengenal aplikasi,
 * atribusi OpenStreetMap. Qiblatku gratis non-komersial tanpa
 * donasi; rute hanya diminta saat pengguna menekan mulai panduan,
 * mengganti cara jalan, atau menghitung ulang — tidak ada polling.
 * Rute dan jalan terakhir di-cache agar panduan tetap berjalan
 * saat sinyal hilang di tengah jalan.
 */
object RouteLogic {

    data class GeoPoint(val lat: Double, val lng: Double)

    enum class TravelMode(val profile: String) {
        FOOT("routed-foot"),
        VEHICLE("routed-car")
    }

    data class Step(
        val type: String,
        val modifier: String,
        val name: String,
        val distanceM: Double,
        val durationS: Double,
        val location: GeoPoint,
        /** Jarak dari titik awal rute ke awal langkah ini. */
        val startAlongM: Double
    )

    data class Route(
        val distanceM: Double,
        val durationS: Double,
        val points: List<GeoPoint>,
        val steps: List<Step>
    )

    enum class AreaKind { ROAD, WATER, PARK }

    data class RoadWay(
        val name: String,
        val highway: String,
        val kind: AreaKind,
        val points: List<GeoPoint>
    ) {
        /** Lebar garis relatif menurut kelas jalan. */
        val widthFactor: Float
            get() = when (highway) {
                "motorway", "trunk", "primary" -> 2.6f
                "secondary", "tertiary" -> 2.1f
                "residential", "unclassified", "living_street" -> 1.5f
                "service", "track" -> 1.1f
                "footway", "path", "pedestrian", "steps" -> 0.8f
                else -> 1.2f
            }

        val isMajor: Boolean
            get() = highway in setOf(
                "motorway", "trunk", "primary", "secondary",
                "tertiary", "residential"
            )
    }

    data class BBox(
        val south: Double, val west: Double,
        val north: Double, val east: Double
    )

    // ---- URL & kueri ----

    fun routeUrl(mode: TravelMode, from: GeoPoint, to: GeoPoint): String {
        fun coord(p: GeoPoint): String = String.format(
            Locale.US, "%.6f,%.6f", p.lng, p.lat
        )
        return "https://routing.openstreetmap.de/${mode.profile}" +
            "/route/v1/driving/${coord(from)};${coord(to)}" +
            "?overview=full&geometries=geojson&steps=true"
    }

    /** Kotak peta di sekitar pengguna-tujuan dengan bantalan wajar. */
    fun bboxFor(from: GeoPoint, to: GeoPoint): BBox {
        val midLat = (from.lat + to.lat) / 2.0
        val latPad = max(abs(from.lat - to.lat) * 0.35, 300.0 / 110540.0)
        val lngMeters = 111320.0 * cos(Math.toRadians(midLat))
        val lngPad = max(
            abs(from.lng - to.lng) * 0.35, 300.0 / max(lngMeters, 1.0)
        )
        // Batasi kotak agar unduhan tetap ringan di HP sederhana.
        val maxLatSpan = 6000.0 / 110540.0
        val maxLngSpan = 6000.0 / max(lngMeters, 1.0)
        var south = min(from.lat, to.lat) - latPad
        var north = max(from.lat, to.lat) + latPad
        var west = min(from.lng, to.lng) - lngPad
        var east = max(from.lng, to.lng) + lngPad
        if (north - south > maxLatSpan) {
            val mid = (north + south) / 2.0
            south = mid - maxLatSpan / 2.0
            north = mid + maxLatSpan / 2.0
        }
        if (east - west > maxLngSpan) {
            val mid = (east + west) / 2.0
            west = mid - maxLngSpan / 2.0
            east = mid + maxLngSpan / 2.0
        }
        return BBox(south, west, north, east)
    }

    fun roadsQuery(box: BBox): String {
        fun n(v: Double): String = String.format(Locale.US, "%.6f", v)
        val bbox = "(${n(box.south)},${n(box.west)}," +
            "${n(box.north)},${n(box.east)})"
        return "[out:json][timeout:25];(" +
            "way[\"highway\"]$bbox;" +
            "way[\"natural\"=\"water\"]$bbox;" +
            "way[\"leisure\"=\"park\"]$bbox;" +
            ");out geom 400;"
    }

    // ---- Proyeksi lokal (meter timur/utara dari titik asal) ----

    fun toLocalMeters(point: GeoPoint, origin: GeoPoint): Pair<Double, Double> {
        val east = (point.lng - origin.lng) * 111320.0 *
            cos(Math.toRadians(origin.lat))
        val north = (point.lat - origin.lat) * 110540.0
        return east to north
    }

    fun fromLocalMeters(
        eastM: Double, northM: Double, origin: GeoPoint
    ): GeoPoint {
        val lat = origin.lat + northM / 110540.0
        val lng = origin.lng + eastM /
            (111320.0 * cos(Math.toRadians(origin.lat)))
        return GeoPoint(lat, lng)
    }

    fun distanceM(a: GeoPoint, b: GeoPoint): Double {
        val (x, y) = toLocalMeters(b, a)
        return hypot(x, y)
    }

    // ---- Kemajuan di sepanjang rute ----

    data class Progress(
        val alongM: Double,
        val remainingM: Double,
        val offRouteM: Double,
        val snapped: GeoPoint
    )

    /** Titik rute terdekat dari pengguna dan sisa jarak mengikuti rute. */
    fun progressOnRoute(route: Route, user: GeoPoint): Progress {
        if (route.points.size < 2) {
            return Progress(
                0.0, route.distanceM,
                route.points.firstOrNull()?.let { distanceM(user, it) }
                    ?: 0.0,
                route.points.firstOrNull() ?: user
            )
        }
        var bestAlong = 0.0
        var bestOff = Double.MAX_VALUE
        var bestSnapped = route.points.first()
        var along = 0.0
        for (i in 0 until route.points.size - 1) {
            val a = route.points[i]
            val b = route.points[i + 1]
            val segLen = distanceM(a, b)
            val (ax, ay) = toLocalMeters(a, user)
            val (bx, by) = toLocalMeters(b, user)
            val dx = bx - ax
            val dy = by - ay
            val len2 = dx * dx + dy * dy
            val t = if (len2 <= 0.0) 0.0 else
                (-(ax * dx + ay * dy) / len2).coerceIn(0.0, 1.0)
            val px = ax + dx * t
            val py = ay + dy * t
            val off = hypot(px, py)
            if (off < bestOff) {
                bestOff = off
                bestAlong = along + segLen * t
                bestSnapped = fromLocalMeters(px, py, user)
            }
            along += segLen
        }
        val total = max(along, route.distanceM)
        return Progress(
            alongM = bestAlong,
            remainingM = max(0.0, total - bestAlong),
            offRouteM = bestOff,
            snapped = bestSnapped
        )
    }

    data class Instruction(
        val step: Step?,
        val distanceToManeuverM: Double,
        val text: String
    )

    /** Petunjuk belokan berikutnya dalam bahasa awam. */
    fun nextInstruction(
        route: Route, progress: Progress, english: Boolean
    ): Instruction {
        val upcoming = route.steps.firstOrNull { step ->
            step.type != "depart" &&
                step.startAlongM > progress.alongM + 5.0
        }
        if (upcoming == null) {
            val arrive = route.steps.lastOrNull { it.type == "arrive" }
            return Instruction(
                arrive, progress.remainingM,
                instructionText(
                    arrive, progress.remainingM, english
                )
            )
        }
        val dist = max(0.0, upcoming.startAlongM - progress.alongM)
        return Instruction(
            upcoming, dist, instructionText(upcoming, dist, english)
        )
    }

    fun instructionText(
        step: Step?, distanceToManeuverM: Double, english: Boolean
    ): String {
        if (step == null || step.type == "arrive") {
            return if (english) {
                "Arrive at your destination"
            } else {
                "Sampai di tujuan"
            }
        }
        val action = when {
            step.type == "depart" ->
                if (english) "Start going" else "Mulai jalan"
            step.type == "roundabout" || step.type == "rotary" ->
                if (english) "Enter the roundabout"
                else "Masuk bundaran"
            step.type == "merge" ->
                if (english) "Merge onto the road"
                else "Gabung ke jalan utama"
            step.modifier.contains("uturn") ->
                if (english) "Make a U-turn" else "Putar balik"
            step.modifier.contains("sharp left") ->
                if (english) "Turn sharply left" else "Belok tajam ke kiri"
            step.modifier.contains("sharp right") ->
                if (english) "Turn sharply right" else "Belok tajam ke kanan"
            step.modifier.contains("slight left") ->
                if (english) "Keep slightly left" else "Ambil kiri sedikit"
            step.modifier.contains("slight right") ->
                if (english) "Keep slightly right" else "Ambil kanan sedikit"
            step.modifier.contains("left") ->
                if (english) "Turn left" else "Belok kiri"
            step.modifier.contains("right") ->
                if (english) "Turn right" else "Belok kanan"
            else ->
                if (english) "Continue straight" else "Lurus terus"
        }
        val road = if (step.name.isNotBlank() && step.type != "depart") {
            if (english) " onto ${step.name}" else " ke ${step.name}"
        } else {
            ""
        }
        val dist = distanceToManeuverM
        return when {
            dist <= 15.0 ->
                if (english) "$action$road now" else "$action$road sekarang"
            else -> {
                val label = MosqueLogic.formatDistance(
                    (dist / 5.0).roundToInt() * 5.0
                )
                if (english) {
                    "$action$road in $label"
                } else {
                    "$action$road dalam $label"
                }
            }
        }
    }

    fun isArrived(user: GeoPoint, dest: GeoPoint): Boolean =
        distanceM(user, dest) <= 30.0

    fun isOffRoute(progress: Progress): Boolean =
        progress.offRouteM > 50.0 && progress.remainingM > 60.0

    /** Perkiraan menit tersisa mengikuti kecepatan rata-rata rute. */
    fun etaMinutes(route: Route, progress: Progress): Int {
        if (route.distanceM <= 0.0) return 0
        val seconds = route.durationS *
            (progress.remainingM / route.distanceM)
        return max(1, (seconds / 60.0).roundToInt())
    }

    // ---- Parsing OSRM & Overpass (bentuk respons sungguhan) ----

    fun parseOsrm(json: String): Route? {
        val root = MiniJson.parse(json) as? Map<*, *> ?: return null
        if (root["code"] != "Ok") return null
        val routes = root["routes"] as? List<*> ?: return null
        val route = routes.firstOrNull() as? Map<*, *> ?: return null
        val geometry = route["geometry"] as? Map<*, *> ?: return null
        val coords = geometry["coordinates"] as? List<*> ?: return null
        val points = coords.mapNotNull { pair ->
            val list = pair as? List<*> ?: return@mapNotNull null
            val lng = (list.getOrNull(0) as? Number)?.toDouble()
                ?: return@mapNotNull null
            val lat = (list.getOrNull(1) as? Number)?.toDouble()
                ?: return@mapNotNull null
            GeoPoint(lat, lng)
        }
        if (points.size < 2) return null
        val steps = mutableListOf<Step>()
        var along = 0.0
        val legs = route["legs"] as? List<*> ?: emptyList<Any>()
        for (legAny in legs) {
            val leg = legAny as? Map<*, *> ?: continue
            val legSteps = leg["steps"] as? List<*> ?: continue
            for (stepAny in legSteps) {
                val step = stepAny as? Map<*, *> ?: continue
                val maneuver = step["maneuver"] as? Map<*, *>
                val loc = maneuver?.get("location") as? List<*>
                val locLng = (loc?.getOrNull(0) as? Number)?.toDouble()
                val locLat = (loc?.getOrNull(1) as? Number)?.toDouble()
                val distance = (step["distance"] as? Number)
                    ?.toDouble() ?: 0.0
                steps.add(
                    Step(
                        type = maneuver?.get("type") as? String ?: "",
                        modifier = maneuver?.get("modifier") as? String
                            ?: "",
                        name = step["name"] as? String ?: "",
                        distanceM = distance,
                        durationS = (step["duration"] as? Number)
                            ?.toDouble() ?: 0.0,
                        location = if (locLat != null && locLng != null) {
                            GeoPoint(locLat, locLng)
                        } else {
                            points.first()
                        },
                        startAlongM = along
                    )
                )
                along += distance
            }
        }
        return Route(
            distanceM = (route["distance"] as? Number)?.toDouble()
                ?: along,
            durationS = (route["duration"] as? Number)?.toDouble() ?: 0.0,
            points = points,
            steps = steps
        )
    }

    fun parseRoads(json: String): List<RoadWay> {
        val root = MiniJson.parse(json) as? Map<*, *> ?: return emptyList()
        val elements = root["elements"] as? List<*> ?: return emptyList()
        val roads = mutableListOf<RoadWay>()
        for (elementAny in elements) {
            val element = elementAny as? Map<*, *> ?: continue
            if (element["type"] != "way") continue
            val tags = element["tags"] as? Map<*, *> ?: emptyMap<Any, Any>()
            val geometry = element["geometry"] as? List<*> ?: continue
            val points = geometry.mapNotNull { nodeAny ->
                val node = nodeAny as? Map<*, *> ?: return@mapNotNull null
                val lat = (node["lat"] as? Number)?.toDouble()
                    ?: return@mapNotNull null
                val lng = (node["lon"] as? Number)?.toDouble()
                    ?: return@mapNotNull null
                GeoPoint(lat, lng)
            }
            if (points.size < 2) continue
            val highway = tags["highway"] as? String ?: ""
            val kind = when {
                highway.isNotBlank() -> AreaKind.ROAD
                tags["natural"] == "water" -> AreaKind.WATER
                tags["leisure"] == "park" -> AreaKind.PARK
                else -> continue
            }
            roads.add(
                RoadWay(
                    name = tags["name"] as? String ?: "",
                    highway = highway,
                    kind = kind,
                    points = points
                )
            )
        }
        // Area di bawah, jalan kecil, lalu jalan besar di atas.
        return roads.sortedWith(
            compareBy<RoadWay> { it.kind == AreaKind.ROAD }
                .thenBy { it.widthFactor }
        )
    }

    // ---- Cache rute & jalan terakhir (panduan saat sinyal hilang) ----

    data class GuideCache(
        val destId: String,
        val mode: TravelMode,
        val route: Route,
        val roads: List<RoadWay>
    )

    private fun esc(value: String): String = value
        .replace("\\", "\\\\").replace("\t", " ").replace("\n", " ")

    private fun pointsText(points: List<GeoPoint>): String =
        points.joinToString(";") {
            String.format(Locale.US, "%.6f,%.6f", it.lat, it.lng)
        }

    private fun parsePoints(text: String): List<GeoPoint> =
        text.split(';').mapNotNull { pair ->
            val parts = pair.split(',')
            if (parts.size != 2) return@mapNotNull null
            val lat = parts[0].toDoubleOrNull() ?: return@mapNotNull null
            val lng = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            GeoPoint(lat, lng)
        }

    fun serializeCache(cache: GuideCache): String {
        val sb = StringBuilder()
        sb.append("v1\t").append(esc(cache.destId)).append('\t')
            .append(cache.mode.name).append('\t')
            .append(cache.route.distanceM).append('\t')
            .append(cache.route.durationS).append('\n')
        sb.append("route\t").append(pointsText(cache.route.points))
            .append('\n')
        for (step in cache.route.steps) {
            sb.append("step\t").append(esc(step.type)).append('\t')
                .append(esc(step.modifier)).append('\t')
                .append(esc(step.name)).append('\t')
                .append(step.distanceM).append('\t')
                .append(step.durationS).append('\t')
                .append(step.location.lat).append('\t')
                .append(step.location.lng).append('\t')
                .append(step.startAlongM).append('\n')
        }
        for (road in cache.roads) {
            sb.append("road\t").append(esc(road.name)).append('\t')
                .append(esc(road.highway)).append('\t')
                .append(road.kind.name).append('\t')
                .append(pointsText(road.points)).append('\n')
        }
        return sb.toString()
    }

    fun parseCache(text: String): GuideCache? {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return null
        val head = lines.first().split('\t')
        if (head.size < 5 || head[0] != "v1") return null
        val mode = if (head[2] == "VEHICLE") {
            TravelMode.VEHICLE
        } else {
            TravelMode.FOOT
        }
        var routePoints: List<GeoPoint> = emptyList()
        val steps = mutableListOf<Step>()
        val roads = mutableListOf<RoadWay>()
        for (line in lines.drop(1)) {
            val parts = line.split('\t')
            when (parts.firstOrNull()) {
                "route" -> if (parts.size >= 2) {
                    routePoints = parsePoints(parts[1])
                }
                "step" -> if (parts.size >= 9) {
                    steps.add(
                        Step(
                            type = parts[1],
                            modifier = parts[2],
                            name = parts[3],
                            distanceM = parts[4].toDoubleOrNull() ?: 0.0,
                            durationS = parts[5].toDoubleOrNull() ?: 0.0,
                            location = GeoPoint(
                                parts[6].toDoubleOrNull() ?: 0.0,
                                parts[7].toDoubleOrNull() ?: 0.0
                            ),
                            startAlongM = parts[8].toDoubleOrNull() ?: 0.0
                        )
                    )
                }
                "road" -> if (parts.size >= 5) {
                    roads.add(
                        RoadWay(
                            name = parts[1],
                            highway = parts[2],
                            kind = when (parts[3]) {
                                "WATER" -> AreaKind.WATER
                                "PARK" -> AreaKind.PARK
                                else -> AreaKind.ROAD
                            },
                            points = parsePoints(parts[4])
                        )
                    )
                }
            }
        }
        if (routePoints.size < 2) return null
        return GuideCache(
            destId = head[1],
            mode = mode,
            route = Route(
                distanceM = head[3].toDoubleOrNull() ?: 0.0,
                durationS = head[4].toDoubleOrNull() ?: 0.0,
                points = routePoints,
                steps = steps
            ),
            roads = roads
        )
    }
}

/** Parser JSON kecil tanpa pustaka, cukup untuk OSRM/Overpass. */
object MiniJson {

    fun parse(text: String): Any? {
        val parser = Parser(text)
        val value = parser.readValue()
        parser.skipWhitespace()
        return if (parser.atEnd()) value else null
    }

    private class Parser(private val text: String) {
        private var index = 0

        fun atEnd(): Boolean = index >= text.length

        fun skipWhitespace() {
            while (index < text.length && text[index].isWhitespace()) {
                index++
            }
        }

        fun readValue(): Any? {
            skipWhitespace()
            if (atEnd()) return null
            return when (text[index]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> readLiteral("true", true)
                'f' -> readLiteral("false", false)
                'n' -> readLiteral("null", null)
                else -> readNumber()
            }
        }

        private fun readLiteral(word: String, value: Any?): Any? {
            return if (text.startsWith(word, index)) {
                index += word.length
                value
            } else {
                index = text.length
                null
            }
        }

        private fun readObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            index++ // {
            skipWhitespace()
            if (!atEnd() && text[index] == '}') {
                index++
                return map
            }
            while (!atEnd()) {
                skipWhitespace()
                val key = readString() ?: break
                skipWhitespace()
                if (!atEnd() && text[index] == ':') index++
                map[key] = readValue()
                skipWhitespace()
                if (!atEnd() && text[index] == ',') {
                    index++
                } else {
                    if (!atEnd() && text[index] == '}') index++
                    break
                }
            }
            return map
        }

        private fun readArray(): List<Any?> {
            val list = mutableListOf<Any?>()
            index++ // [
            skipWhitespace()
            if (!atEnd() && text[index] == ']') {
                index++
                return list
            }
            while (!atEnd()) {
                list.add(readValue())
                skipWhitespace()
                if (!atEnd() && text[index] == ',') {
                    index++
                } else {
                    if (!atEnd() && text[index] == ']') index++
                    break
                }
            }
            return list
        }

        private fun readString(): String? {
            if (atEnd() || text[index] != '"') return null
            index++
            val sb = StringBuilder()
            while (!atEnd()) {
                val c = text[index++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (atEnd()) break
                        when (val esc = text[index++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (index + 4 <= text.length) {
                                    val hex = text.substring(index, index + 4)
                                    hex.toIntOrNull(16)?.let {
                                        sb.append(it.toChar())
                                    }
                                    index += 4
                                }
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun readNumber(): Double? {
            val start = index
            while (!atEnd() && text[index] in "-+0123456789.eE") index++
            return text.substring(start, index).toDoubleOrNull()
        }
    }
}

/** Permintaan jaringan rute/jalan + cache berkas panduan terakhir. */
object RouteService {

    @Volatile
    private var lastRouteRequestMs = 0L

    fun cacheFile(filesDir: File): File = File(filesDir, "panduan-cache.txt")

    fun loadCache(filesDir: File): RouteLogic.GuideCache? = try {
        val file = cacheFile(filesDir)
        if (file.exists()) {
            RouteLogic.parseCache(file.readText(Charsets.UTF_8))
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    fun saveCache(filesDir: File, cache: RouteLogic.GuideCache) {
        try {
            cacheFile(filesDir).writeText(
                RouteLogic.serializeCache(cache), Charsets.UTF_8
            )
        } catch (_: Exception) {
        }
    }

    /**
     * Minta rute mengikuti jalan. Menghormati batas layanan sekitar
     * 1 permintaan/detik: permintaan beruntun ditahan seperlunya.
     */
    fun fetchRoute(
        mode: RouteLogic.TravelMode,
        from: RouteLogic.GeoPoint,
        to: RouteLogic.GeoPoint
    ): RouteLogic.Route? {
        synchronized(this) {
            val waitMs = 1100L -
                (System.currentTimeMillis() - lastRouteRequestMs)
            if (waitMs > 0) {
                try {
                    Thread.sleep(waitMs)
                } catch (_: InterruptedException) {
                }
            }
            lastRouteRequestMs = System.currentTimeMillis()
        }
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(RouteLogic.routeUrl(mode, from, to))
                .openConnection() as HttpURLConnection
            connection.connectTimeout = 12_000
            connection.readTimeout = 20_000
            connection.setRequestProperty(
                "User-Agent", MosqueLogic.USER_AGENT
            )
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) {
                null
            } else {
                val json = connection.inputStream
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                RouteLogic.parseOsrm(json)
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    /** Ambil geometri jalan/sungai/taman di kotak peta lewat Overpass. */
    fun fetchRoads(box: RouteLogic.BBox): List<RouteLogic.RoadWay> {
        for ((index, endpoint) in MosqueLogic.ENDPOINTS.withIndex()) {
            val roads = fetchRoadsOnce(endpoint, box, index == 0)
            if (roads != null) return roads
        }
        return emptyList()
    }

    private fun fetchRoadsOnce(
        endpoint: String, box: RouteLogic.BBox, primary: Boolean
    ): List<RouteLogic.RoadWay>? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(endpoint).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = if (primary) 12_000 else 9_000
            connection.readTimeout = if (primary) 30_000 else 20_000
            connection.doOutput = true
            connection.setRequestProperty(
                "User-Agent", MosqueLogic.USER_AGENT
            )
            connection.setRequestProperty(
                "Content-Type", "application/x-www-form-urlencoded"
            )
            connection.setRequestProperty("Accept", "application/json")
            val body = "data=" + URLEncoder.encode(
                RouteLogic.roadsQuery(box), "UTF-8"
            )
            val bodyBytes = body.toByteArray(Charsets.UTF_8)
            connection.setFixedLengthStreamingMode(bodyBytes.size)
            connection.outputStream.use { it.write(bodyBytes) }
            if (connection.responseCode !in 200..299) {
                null
            } else {
                val json = connection.inputStream
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (MosqueLogic.responseHasError(json)) {
                    null
                } else {
                    RouteLogic.parseRoads(json)
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
