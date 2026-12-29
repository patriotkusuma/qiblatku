package id.qiblatku.app

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.util.Locale

/**
 * Halal dan tempat v2.7.0.
 *
 * Cek sertifikat: API resmi terbuka BPJPH tidak ditemukan riset
 * PRD-V2.1 Bagian 6 dan pencarian ulang 30 Desember 2026, jadi
 * Qiblatku TIDAK mengintegrasikan API dan TIDAK scraping database
 * halal. Yang disediakan hanya tautan keluar ke halaman pencarian
 * sertifikat resmi BPJPH (https://bpjph.halal.go.id/cari/sertifikat,
 * terverifikasi dari hasil pencarian 30 Desember 2026: halaman
 * "Cek Produk Halal" dengan kolom Nama Produk, Pelaku Usaha, dan
 * Nomor Sertifikat, terbuka untuk umum tanpa akun). Hasil resmi
 * ada di situs itu; aplikasi tidak pernah menyatakan produk halal
 * atau tidak halal dari data sendiri. Catatan hasil cek adalah
 * catatan manual pengguna, tersimpan lokal, ikut cadangan lewat
 * SharedPreferences.
 *
 * Tempat makan: OpenStreetMap lewat Overpass, hanya tempat yang
 * di data peta bertanda jelas diet:halal=yes atau diet:halal=only.
 * Itu data komunitas, BUKAN sertifikat halal; label di UI
 * mengatakannya apa adanya. Atribusi ODbL sama seperti masjid.
 * Pencarian hanya atas ketukan pengguna, satu kueri kecil.
 */
object HalalLogic {

    const val BPJPH_SEARCH_URL = "https://bpjph.halal.go.id/cari/sertifikat"
    const val SIMAS_URL = "https://simas.kemenag.go.id/?hl=id-ID"
    const val ATTRIBUTION = "Data tempat dari OpenStreetMap"
    const val MAX_RESULTS = 60
    const val QUERY_LIMIT = 200

    // ---- Catatan hasil cek manual pengguna ----

    enum class HasilCek(val label: String) {
        DITEMUKAN_COCOK("Ditemukan dan cocok"),
        TIDAK_DITEMUKAN("Tidak ditemukan"),
        BELUM_YAKIN("Belum yakin");

        companion object {
            fun fromName(name: String): HasilCek =
                entries.firstOrNull { it.name == name } ?: BELUM_YAKIN
        }
    }

    data class HalalNote(
        val id: Long,
        val product: String,
        val certificate: String,
        /** Tanggal cek format yyyy-MM-dd. */
        val checkedDate: String,
        val result: HasilCek,
        val favorite: Boolean
    )

    /** Normalisasi nomor sertifikat: rapatkan spasi, huruf besar. */
    fun normalizeCertificate(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").uppercase(Locale.ROOT)

    /** Pesan kesalahan bahasa awam, atau null bila catatan layak simpan. */
    fun validateNote(product: String, checkedDate: String): String? {
        if (product.trim().isBlank()) {
            return "Isi dulu nama produknya, ya."
        }
        val date = try {
            LocalDate.parse(checkedDate.trim())
        } catch (_: Exception) {
            null
        }
        if (date == null) {
            return "Tanggal cek belum benar. Contoh: 2026-12-30."
        }
        return null
    }

    /** Favorit dulu, lalu tanggal cek terbaru. */
    fun sortNotes(notes: List<HalalNote>): List<HalalNote> =
        notes.sortedWith(
            compareByDescending<HalalNote> { it.favorite }
                .thenByDescending { it.checkedDate }
                .thenByDescending { it.id }
        )

    private fun esc(value: String): String = value
        .replace("\\", "\\\\").replace("\t", " ").replace("\n", " ")

    fun serializeNotes(notes: List<HalalNote>): String =
        notes.joinToString("\n") { note ->
            listOf(
                note.id.toString(), esc(note.product),
                esc(note.certificate), note.checkedDate,
                note.result.name, if (note.favorite) "1" else "0"
            ).joinToString("\t")
        }

    /** Baris rusak dilewati, tidak menggagalkan seluruh catatan. */
    fun parseNotes(text: String): List<HalalNote> =
        text.lines().filter { it.isNotBlank() }.mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 6) return@mapNotNull null
            val id = parts[0].toLongOrNull() ?: return@mapNotNull null
            if (validateNote(parts[1], parts[3]) != null) {
                return@mapNotNull null
            }
            HalalNote(
                id = id,
                product = parts[1],
                certificate = parts[2],
                checkedDate = parts[3],
                result = HasilCek.fromName(parts[4]),
                favorite = parts[5] == "1"
            )
        }

    // ---- Tempat makan bertanda halal di data peta ----

    data class FoodPlace(
        val id: String,
        val name: String,
        val kindLabel: String,
        val lat: Double,
        val lng: Double,
        val address: String,
        /** Nilai tanda diet:halal di data peta: "yes" atau "only". */
        val halalTag: String,
        val distanceM: Double,
        val bearingDeg: Double
    ) {
        val displayName: String
            get() = name.ifBlank { kindLabel }
    }

    fun kindLabel(amenity: String, shop: String): String = when {
        amenity == "restaurant" -> "Rumah makan"
        amenity == "cafe" -> "Kafe"
        amenity == "fast_food" -> "Makanan cepat saji"
        amenity == "food_court" -> "Pusat kuliner"
        shop == "bakery" -> "Toko roti"
        shop == "butcher" -> "Toko daging"
        shop == "supermarket" -> "Supermarket"
        shop == "convenience" -> "Toko kelontong"
        else -> "Tempat makan"
    }

    /**
     * Kueri Overpass tempat makan/toko yang di data peta bertanda
     * jelas diet:halal=yes|only. Tanpa tanda itu tidak ditampilkan,
     * agar aplikasi tidak menebak-nebak kehalalan tempat.
     */
    fun overpassQuery(lat: Double, lng: Double, radiusM: Int): String {
        val r = radiusM.coerceIn(500, 20000)
        val la = String.format(Locale.US, "%.6f", lat)
        val lo = String.format(Locale.US, "%.6f", lng)
        val around = "(around:$r,$la,$lo)"
        val halal = "[\"diet:halal\"~\"^(yes|only)$\"]"
        return "[out:json][timeout:30];(" +
            "nwr[\"amenity\"~\"^(restaurant|cafe|fast_food|food_court)$\"]" +
            "$halal$around;" +
            "nwr[\"shop\"~\"^(bakery|butcher|supermarket|convenience)$\"]" +
            "$halal$around;" +
            ");out center tags $QUERY_LIMIT;"
    }

    private fun tagValue(tagsJson: String, key: String): String {
        val pattern = Regex(
            "\"" + Regex.escape(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\""
        )
        val raw = pattern.find(tagsJson)?.groupValues?.get(1) ?: return ""
        return raw.replace("\\\"", "\"").replace("\\\\", "\\")
            .replace("\\/", "/").trim()
    }

    fun parseOverpass(
        json: String, fromLat: Double, fromLng: Double
    ): List<FoodPlace> {
        val places = mutableListOf<FoodPlace>()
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
            val halalTag = tagValue(tagsJson, "diet:halal").lowercase()
            // Hanya tanda jelas; selain yes/only tidak ditampilkan.
            if (halalTag != "yes" && halalTag != "only") continue
            val addressParts = listOf(
                tagValue(tagsJson, "addr:full"),
                tagValue(tagsJson, "addr:street"),
                tagValue(tagsJson, "addr:suburb"),
                tagValue(tagsJson, "addr:city")
            ).filter { it.isNotBlank() }.distinct()
            places.add(
                FoodPlace(
                    id = "$type/$id",
                    name = tagValue(tagsJson, "name"),
                    kindLabel = kindLabel(
                        tagValue(tagsJson, "amenity"),
                        tagValue(tagsJson, "shop")
                    ),
                    lat = lat,
                    lng = lng,
                    address = addressParts.joinToString(", "),
                    halalTag = halalTag,
                    distanceM = LocationLogic.haversineKm(
                        fromLat, fromLng, lat, lng
                    ) * 1000.0,
                    bearingDeg = MosqueLogic.bearingDeg(
                        fromLat, fromLng, lat, lng
                    )
                )
            )
        }
        return places
            .distinctBy {
                it.displayName.lowercase() + "|" +
                    String.format(Locale.US, "%.4f,%.4f", it.lat, it.lng)
            }
            .sortedBy { it.distanceM }
            .take(MAX_RESULTS)
    }

    /** Saringan layar tempat makan: Semua, Makan, Kafe, Favorit. */
    fun filterFood(
        places: List<FoodPlace>, filter: String, favorites: Set<String>
    ): List<FoodPlace> = when (filter) {
        "Makan" -> places.filter {
            it.kindLabel == "Rumah makan" ||
                it.kindLabel == "Makanan cepat saji" ||
                it.kindLabel == "Pusat kuliner"
        }
        "Kafe" -> places.filter { it.kindLabel == "Kafe" }
        "Favorit" -> places.filter { it.id in favorites }
        else -> places
    }

    /** Halaman tempat itu di OpenStreetMap untuk koreksi data. */
    fun osmPlaceUrl(id: String): String {
        val parts = id.split("/")
        return if (parts.size == 2 &&
            parts[0] in listOf("node", "way", "relation") &&
            parts[1].all { it.isDigit() }
        ) {
            "https://www.openstreetmap.org/${parts[0]}/${parts[1]}"
        } else {
            "https://www.openstreetmap.org/"
        }
    }

    // ---- Cache lokal hasil terakhir tempat makan ----

    data class FoodCache(
        val fetchedAtMs: Long,
        val centerLat: Double,
        val centerLng: Double,
        val radiusM: Int,
        val centerLabel: String,
        val places: List<FoodPlace>
    )

    fun serializeFoodCache(cache: FoodCache): String {
        val sb = StringBuilder()
        sb.append(cache.fetchedAtMs).append('\t')
            .append(cache.centerLat).append('\t')
            .append(cache.centerLng).append('\t')
            .append(cache.radiusM).append('\t')
            .append(esc(cache.centerLabel)).append('\n')
        for (place in cache.places) {
            sb.append(esc(place.id)).append('\t')
                .append(esc(place.name)).append('\t')
                .append(esc(place.kindLabel)).append('\t')
                .append(place.lat).append('\t')
                .append(place.lng).append('\t')
                .append(esc(place.address)).append('\t')
                .append(place.halalTag).append('\n')
        }
        return sb.toString()
    }

    fun parseFoodCache(text: String): FoodCache? {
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
            if (parts.size < 7) return@mapNotNull null
            val lat = parts[3].toDoubleOrNull() ?: return@mapNotNull null
            val lng = parts[4].toDoubleOrNull() ?: return@mapNotNull null
            if (parts[6] != "yes" && parts[6] != "only") {
                return@mapNotNull null
            }
            FoodPlace(
                id = parts[0],
                name = parts[1],
                kindLabel = parts[2],
                lat = lat,
                lng = lng,
                address = parts[5],
                halalTag = parts[6],
                distanceM = LocationLogic.haversineKm(
                    centerLat, centerLng, lat, lng
                ) * 1000.0,
                bearingDeg = MosqueLogic.bearingDeg(
                    centerLat, centerLng, lat, lng
                )
            )
        }.sortedBy { it.distanceM }
        return FoodCache(
            fetchedAt, centerLat, centerLng, radius, head[4], places
        )
    }
}

/** Pencarian jaringan + berkas hasil terakhir tempat makan. */
object FoodSearch {

    sealed class Result {
        data class Success(val places: List<HalalLogic.FoodPlace>) : Result()
        object Failure : Result()
    }

    fun cacheFile(filesDir: File): File = File(filesDir, "makanan-cache.txt")

    fun loadCache(filesDir: File): HalalLogic.FoodCache? = try {
        val file = cacheFile(filesDir)
        if (file.exists()) {
            HalalLogic.parseFoodCache(file.readText(Charsets.UTF_8))
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    fun saveCache(filesDir: File, cache: HalalLogic.FoodCache) {
        if (cache.places.isEmpty()) return
        try {
            cacheFile(filesDir).writeText(
                HalalLogic.serializeFoodCache(cache), Charsets.UTF_8
            )
        } catch (_: Exception) {
        }
    }

    /** Sama seperti masjid: gagal terhubung tidak pernah jadi "kosong". */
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
    ): List<HalalLogic.FoodPlace>? {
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
                HalalLogic.overpassQuery(lat, lng, radiusM), "UTF-8"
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
                    // Elemen ada tetapi semua tersaring tanda halal:
                    // itu hasil sah "belum ada yang bertanda jelas".
                    HalalLogic.parseOverpass(json, lat, lng)
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
