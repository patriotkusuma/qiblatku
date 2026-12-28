package id.qiblatku.app

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Masjid dan musholla terdekat v1.3.
 *
 * Sumber data: OpenStreetMap melalui Overpass API publik
 * (https://overpass-api.de/api/interpreter). Data OpenStreetMap
 * berlisensi Open Database License (ODbL) 1.0; atribusi wajib
 * "© OpenStreetMap contributors" dan keterangan lisensi ditampilkan
 * di layar fitur, CREDITS.md, dan layar kredit. Kebijakan pemakaian
 * instans Overpass utama (wiki.openstreetmap.org/wiki/Overpass_API):
 * pemakaian di bawah 10.000 kueri/hari dan unduhan di bawah 1 GB/hari
 * dianggap tidak mengganggu pengguna lain. Qiblatku jauh di bawah itu:
 * satu kueri kecil hanya saat pengguna menekan tombol cari, radius
 * dibatasi, hasil dibatasi 60, di-cache lokal, tanpa permintaan latar.
 * User-Agent aplikasi dikirim pada setiap permintaan.
 *
 * Peta ubin tile.openstreetmap.org TIDAK dipakai: kebijakan ubin OSM
 * meminta pemakaian ringan dari server donasi dan melarang unduhan
 * massal; sebagai gantinya Qiblatku menggambar peta ilustrasinya
 * sendiri dari geometri OpenStreetMap dan memandu pengguna ke
 * masjid di dalam aplikasi (v2.3.0, lihat RouteLogic).
 */
object MosqueLogic {

    const val ATTRIBUTION = "Data masjid dari OpenStreetMap"
    const val ENDPOINT = "https://overpass-api.de/api/interpreter"

    /** Layanan cadangan bila layanan utama gagal menjawab. */
    // Cadangan lz4/z adalah instans resmi yang sama dan teruji
    // menjawab cepat; instans komunitas lain teruji lambat/timeout
    // sehingga tidak dipakai agar pengguna tidak menunggu lama.
    val ENDPOINTS = listOf(
        ENDPOINT,
        "https://lz4.overpass-api.de/api/interpreter",
        "https://z.overpass-api.de/api/interpreter"
    )
    const val USER_AGENT =
        "Qiblatku (Android; aplikasi jadwal sholat gratis; " +
            "github.com/patriotkusuma/qiblatku)"
    val RADIUS_CHOICES_M = listOf(1000, 2000, 5000, 10000, 20000)
    const val MAX_RESULTS = 60
    const val QUERY_LIMIT = 200

    enum class Kind { MASJID, MUSHOLLA }

    data class Place(
        val id: String,
        val name: String,
        val kind: Kind,
        val lat: Double,
        val lng: Double,
        val address: String,
        val distanceM: Double,
        val bearingDeg: Double
    ) {
        val displayName: String
            get() = name.ifBlank {
                if (kind == Kind.MUSHOLLA) {
                    "Musholla"
                } else {
                    "Masjid"
                }
            }
    }

    /**
     * Kueri pencarian masjid/musholla.
     *
     * Bug v1.3.0 (laporan pengguna: radius 10 km kosong): pencarian
     * hanya menerima tag lengkap amenity=place_of_worship +
     * religion=muslim atau building=mosque. Di Indonesia banyak
     * masjid/musholla di data peta hanya bernama "Masjid ...",
     * "Musholla ...", "Langgar ..." tanpa tag lengkap, sehingga
     * tidak ikut terambil. Kueri kini juga menerima nama khas
     * Indonesia dan building=religious beragama muslim; hasil
     * disaring lagi saat parsing agar tempat ibadah agama lain
     * tidak ikut tampil.
     */
    fun overpassQuery(lat: Double, lng: Double, radiusM: Int): String {
        val r = radiusM.coerceIn(500, 20000)
        val la = String.format(Locale.US, "%.6f", lat)
        val lo = String.format(Locale.US, "%.6f", lng)
        val around = "(around:$r,$la,$lo)"
        val names = "masjid|musholla|mushola|musala|langgar|surau"
        return "[out:json][timeout:30];(" +
            "nwr[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"]$around;" +
            "nwr[\"building\"=\"mosque\"]$around;" +
            "nwr[\"building\"=\"religious\"][\"religion\"=\"muslim\"]$around;" +
            "nwr[\"amenity\"=\"place_of_worship\"]" +
            "[\"name\"~\"$names\",i]$around;" +
            "nwr[\"name\"~\"^($names)( |$)\",i]$around;" +
            ");out center tags $QUERY_LIMIT;"
    }

    /** Benar bila jawaban memuat minimal satu elemen tempat. */
    fun responseHasElements(json: String): Boolean =
        Regex("\"elements\"\\s*:\\s*\\[\\s*\\{").containsMatchIn(json)

    /** Benar bila jawaban layanan menandakan kegagalan, bukan kosong. */
    fun responseHasError(json: String): Boolean {
        val remark = Regex("\"remark\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
            .find(json)?.groupValues?.get(1)?.lowercase() ?: return false
        return "error" in remark || "timed out" in remark ||
            "too many" in remark || "rate" in remark
    }

    fun classify(name: String, tags: Map<String, String>): Kind {
        val hay = (name + " " + (tags["building"] ?: "")).lowercase()
        return if (
            hay.contains("musholla") || hay.contains("mushola") ||
            hay.contains("musala") || hay.contains("langgar") ||
            hay.contains("surau")
        ) {
            Kind.MUSHOLLA
        } else {
            Kind.MASJID
        }
    }

    /** Arah mata angin bahasa awam dari bearing derajat. */
    fun cardinal(bearingDeg: Double): String {
        val names = listOf(
            "utara", "timur laut", "timur", "tenggara",
            "selatan", "barat daya", "barat", "barat laut"
        )
        val idx = (((bearingDeg % 360.0) + 360.0) % 360.0 / 45.0)
            .roundToInt() % 8
        return names[idx]
    }

    fun bearingDeg(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLng = Math.toRadians(lng2 - lng1)
        val y = sin(dLng) * cos(Math.toRadians(lat2))
        val x = cos(Math.toRadians(lat1)) * sin(Math.toRadians(lat2)) -
            sin(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * cos(dLng)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    fun formatDistance(distanceM: Double): String = when {
        distanceM < 1000 -> "${distanceM.roundToInt()} m"
        else -> String.format(Locale("in", "ID"), "%.1f km", distanceM / 1000.0)
    }

    fun filterPlaces(places: List<Place>, filter: String): List<Place> =
        when (filter) {
            "Masjid" -> places.filter { it.kind == Kind.MASJID }
            "Musholla" -> places.filter { it.kind == Kind.MUSHOLLA }
            else -> places
        }

    private fun tagValue(tagsJson: String, key: String): String {
        val pattern = Regex(
            "\"" + Regex.escape(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\""
        )
        val raw = pattern.find(tagsJson)?.groupValues?.get(1) ?: return ""
        return raw.replace("\\\"", "\"").replace("\\\\", "\\")
            .replace("\\/", "/").trim()
    }

    /**
     * Mem-parse jawaban Overpass JSON tanpa pustaka tambahan.
     * Elemen node memakai lat/lon; way/relation memakai center.
     */
    fun parseOverpass(json: String, fromLat: Double, fromLng: Double): List<Place> {
        val places = mutableListOf<Place>()
        // Pisah per elemen. BUG v1.3/v1.4 (masjid selalu nihil di
        // HP pengguna): jawaban layanan berbentuk JSON rapi dengan
        // baris baru, misalnya {\n  "type": "node", ...}, sedangkan
        // pola lama menuntut {"type" menempel tanpa jarak sehingga
        // 60 elemen nyata ter-parse menjadi 0. Cari penanda type
        // di mana pun, lalu mundur ke kurung kurawal pembukanya.
        val elementStarts = Regex("\"type\"\\s*:\\s*\"(node|way|relation)\"")
            .findAll(json).map { match ->
                val brace = json.lastIndexOf('{', match.range.first)
                if (brace >= 0) brace else match.range.first
            }.toList()
        for ((index, start) in elementStarts.withIndex()) {
            val end = elementStarts.getOrNull(index + 1) ?: json.length
            val chunk = json.substring(start, end)
            val type = Regex("\"type\"\\s*:\\s*\"(\\w+)\"")
                .find(chunk)?.groupValues?.get(1) ?: continue
            val id = Regex("\"id\"\\s*:\\s*(\\d+)")
                .find(chunk)?.groupValues?.get(1) ?: continue
            val centerLat = Regex(
                "\"center\"\\s*:\\s*\\{\\s*\"lat\"\\s*:\\s*(-?[0-9.]+)"
            ).find(chunk)?.groupValues?.get(1)?.toDoubleOrNull()
            val centerLon = Regex(
                "\"center\"\\s*:\\s*\\{[^}]*\"lon\"\\s*:\\s*(-?[0-9.]+)"
            ).find(chunk)?.groupValues?.get(1)?.toDoubleOrNull()
            val lat = centerLat ?: Regex("\"lat\"\\s*:\\s*(-?[0-9.]+)")
                .find(chunk)?.groupValues?.get(1)?.toDoubleOrNull() ?: continue
            val lng = centerLon ?: Regex("\"lon\"\\s*:\\s*(-?[0-9.]+)")
                .find(chunk)?.groupValues?.get(1)?.toDoubleOrNull() ?: continue
            val tagsStart = chunk.indexOf("\"tags\"")
            val tagsJson = if (tagsStart >= 0) chunk.substring(tagsStart) else ""
            val name = tagValue(tagsJson, "name")
            val religion = tagValue(tagsJson, "religion").lowercase()
            // Nama khas Indonesia tidak boleh menarik tempat ibadah
            // agama lain yang kebetulan berdekatan namanya.
            if (religion.isNotBlank() && religion != "muslim") continue
            val lowerName = name.lowercase()
            if (listOf("gereja", "pura ", "vihara", "klenteng", "kuil")
                    .any { lowerName.startsWith(it) }
            ) {
                continue
            }
            val tags = mapOf(
                "building" to tagValue(tagsJson, "building"),
                "amenity" to tagValue(tagsJson, "amenity")
            )
            val addressParts = listOf(
                tagValue(tagsJson, "addr:full"),
                tagValue(tagsJson, "addr:street"),
                tagValue(tagsJson, "addr:suburb"),
                tagValue(tagsJson, "addr:city")
            ).filter { it.isNotBlank() }.distinct()
            places.add(
                Place(
                    id = "$type/$id",
                    name = name,
                    kind = classify(name, tags),
                    lat = lat,
                    lng = lng,
                    address = addressParts.joinToString(", "),
                    distanceM = LocationLogic.haversineKm(
                        fromLat, fromLng, lat, lng
                    ) * 1000.0,
                    bearingDeg = bearingDeg(fromLat, fromLng, lat, lng)
                )
            )
        }
        // Buang duplikat nama+posisi yang sama (node di dalam way),
        // urut terdekat, batasi jumlah.
        return places
            .distinctBy {
                it.displayName.lowercase() + "|" +
                    String.format(Locale.US, "%.4f,%.4f", it.lat, it.lng)
            }
            .sortedBy { it.distanceM }
            .take(MAX_RESULTS)
    }

    // ---- Cache lokal hasil terakhir (offline terbatas) ----

    data class Cache(
        val fetchedAtMs: Long,
        val centerLat: Double,
        val centerLng: Double,
        val radiusM: Int,
        val centerLabel: String,
        val places: List<Place>
    )

    private fun esc(value: String): String = value
        .replace("\\", "\\\\").replace("\t", " ").replace("\n", " ")

    fun serializeCache(cache: Cache): String {
        val sb = StringBuilder()
        sb.append(cache.fetchedAtMs).append('\t')
            .append(cache.centerLat).append('\t')
            .append(cache.centerLng).append('\t')
            .append(cache.radiusM).append('\t')
            .append(esc(cache.centerLabel)).append('\n')
        for (place in cache.places) {
            sb.append(esc(place.id)).append('\t')
                .append(esc(place.name)).append('\t')
                .append(place.kind.name).append('\t')
                .append(place.lat).append('\t')
                .append(place.lng).append('\t')
                .append(esc(place.address)).append('\n')
        }
        return sb.toString()
    }

    fun parseCache(text: String): Cache? {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return null
        val head = lines.first().split('\t')
        if (head.size < 5) return null
        val fetchedAt = head[0].toLongOrNull() ?: return null
        val centerLat = head[1].toDoubleOrNull() ?: return null
        val centerLng = head[2].toDoubleOrNull() ?: return null
        val radius = head[3].toIntOrNull() ?: return null
        val places = lines.drop(1).mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 6) return@mapNotNull null
            val lat = parts[3].toDoubleOrNull() ?: return@mapNotNull null
            val lng = parts[4].toDoubleOrNull() ?: return@mapNotNull null
            Place(
                id = parts[0],
                name = parts[1],
                kind = if (parts[2] == "MUSHOLLA") Kind.MUSHOLLA else Kind.MASJID,
                lat = lat,
                lng = lng,
                address = parts[5],
                distanceM = LocationLogic.haversineKm(
                    centerLat, centerLng, lat, lng
                ) * 1000.0,
                bearingDeg = bearingDeg(centerLat, centerLng, lat, lng)
            )
        }.sortedBy { it.distanceM }
        return Cache(fetchedAt, centerLat, centerLng, radius, head[4], places)
    }
}

/** Pencarian jaringan + berkas hasil terakhir masjid terdekat. */
object MosqueSearch {

    /** Hasil pencarian: berhasil (boleh kosong) atau gagal terhubung. */
    sealed class Result {
        data class Success(val places: List<MosqueLogic.Place>) : Result()
        object Failure : Result()
    }

    fun cacheFile(filesDir: File): File = File(filesDir, "masjid-cache.txt")

    fun loadCache(filesDir: File): MosqueLogic.Cache? = try {
        val file = cacheFile(filesDir)
        if (file.exists()) {
            MosqueLogic.parseCache(file.readText(Charsets.UTF_8))
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    fun saveCache(filesDir: File, cache: MosqueLogic.Cache) {
        // Hasil kosong tidak menimpa hasil baik sebelumnya.
        if (cache.places.isEmpty()) return
        try {
            cacheFile(filesDir).writeText(
                MosqueLogic.serializeCache(cache), Charsets.UTF_8
            )
        } catch (_: Exception) {
        }
    }

    /**
     * Cari masjid terdekat. Layanan utama dicoba lebih dulu; bila
     * gagal menjawab (termasuk jawaban berisi tanda kegagalan),
     * layanan cadangan dicoba. Kegagalan TIDAK pernah dilaporkan
     * sebagai "tidak ada masjid".
     */
    fun search(lat: Double, lng: Double, radiusM: Int): Result {
        for ((index, endpoint) in MosqueLogic.ENDPOINTS.withIndex()) {
            val places = searchOnce(endpoint, lat, lng, radiusM, index == 0)
            if (places != null) return Result.Success(places)
        }
        return Result.Failure
    }

    private fun searchOnce(
        endpoint: String, lat: Double, lng: Double,
        radiusM: Int, primary: Boolean
    ): List<MosqueLogic.Place>? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(endpoint).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = if (primary) 15_000 else 10_000
            connection.readTimeout = if (primary) 35_000 else 25_000
            connection.doOutput = true
            connection.setRequestProperty("User-Agent", MosqueLogic.USER_AGENT)
            connection.setRequestProperty(
                "Content-Type", "application/x-www-form-urlencoded"
            )
            connection.setRequestProperty("Accept", "application/json")
            val body = "data=" + URLEncoder.encode(
                MosqueLogic.overpassQuery(lat, lng, radiusM), "UTF-8"
            )
            val bodyBytes = body.toByteArray(Charsets.UTF_8)
            connection.setFixedLengthStreamingMode(bodyBytes.size)
            connection.outputStream.use { it.write(bodyBytes) }
            if (connection.responseCode !in 200..299) {
                null
            } else {
                val json = connection.inputStream
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (MosqueLogic.responseHasError(json) ||
                    !json.contains("\"elements\"")
                ) {
                    null
                } else {
                    val places = MosqueLogic.parseOverpass(json, lat, lng)
                    // Ada elemen tetapi tidak satu pun ter-parse:
                    // itu kegagalan membaca data, bukan "tidak ada
                    // masjid"; coba layanan berikutnya.
                    if (places.isEmpty() &&
                        MosqueLogic.responseHasElements(json)
                    ) {
                        null
                    } else {
                        places
                    }
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
