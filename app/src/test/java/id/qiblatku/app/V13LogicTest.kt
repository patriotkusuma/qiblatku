package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji v1.3 masjid dan musholla terdekat (OpenStreetMap/Overpass). */
class V13LogicTest {

    @Test
    fun overpassQueryIsBoundedAndPolite() {
        val query = MosqueLogic.overpassQuery(-6.23, 106.72, 2000)
        assertTrue(query.contains("place_of_worship"))
        assertTrue(query.contains("\"religion\"=\"muslim\""))
        assertTrue(query.contains("around:2000,-6.230000,106.720000"))
        assertTrue(query.contains("out center tags 200"))
        // Radius dibatasi agar tidak membebani server publik.
        assertTrue(
            MosqueLogic.overpassQuery(-6.23, 106.72, 999999)
                .contains("around:20000")
        )
        assertTrue(MosqueLogic.ATTRIBUTION.contains("OpenStreetMap"))
        assertFalse(MosqueLogic.ATTRIBUTION.contains("ODbL"))
        assertTrue(MosqueLogic.USER_AGENT.contains("Qiblatku"))
    }

    @Test
    fun parseOverpassNodesWaysAndClassify() {
        val json = """
            {"version":0.6,"elements":[
            {"type":"node","id":11,"lat":-6.2310,"lon":106.7210,
             "tags":{"amenity":"place_of_worship","religion":"muslim",
             "name":"Musholla Al-Ikhlas","addr:street":"Jl. Melati"}},
            {"type":"way","id":22,"center":{"lat":-6.2250,"lon":106.7150},
             "tags":{"amenity":"place_of_worship","religion":"muslim",
             "building":"mosque","name":"Masjid Agung"}},
            {"type":"node","id":33,"lat":-6.2400,"lon":106.7300,
             "tags":{"building":"mosque"}}
            ]}
        """.trimIndent()
        val places = MosqueLogic.parseOverpass(json, -6.23, 106.72)
        assertEquals(3, places.size)
        // Urut terdekat lebih dulu.
        assertTrue(places[0].distanceM <= places[1].distanceM)
        assertTrue(places[1].distanceM <= places[2].distanceM)
        val musholla = places.first { it.name.contains("Musholla") }
        assertEquals(MosqueLogic.Kind.MUSHOLLA, musholla.kind)
        assertEquals("Jl. Melati", musholla.address)
        val unnamed = places.first { it.name.isBlank() }
        assertEquals("Masjid", unnamed.displayName)
        assertEquals(
            1, MosqueLogic.filterPlaces(places, "Musholla").size
        )
        assertEquals(2, MosqueLogic.filterPlaces(places, "Masjid").size)
        assertEquals(3, MosqueLogic.filterPlaces(places, "Semua").size)
        assertTrue(MosqueLogic.parseOverpass("rusak", -6.23, 106.72).isEmpty())
    }

    @Test
    fun distanceBearingAndCardinal() {
        assertEquals("850 m", MosqueLogic.formatDistance(850.0))
        assertEquals("1,5 km", MosqueLogic.formatDistance(1500.0))
        assertEquals("utara", MosqueLogic.cardinal(0.0))
        assertEquals("timur", MosqueLogic.cardinal(90.0))
        assertEquals("selatan", MosqueLogic.cardinal(180.0))
        assertEquals("barat", MosqueLogic.cardinal(270.0))
        // Titik tepat di utara: bearing mendekati 0.
        val bearing = MosqueLogic.bearingDeg(-6.23, 106.72, -6.22, 106.72)
        assertTrue(bearing < 1.0 || bearing > 359.0)
    }

    @Test
    fun cacheRoundTripKeepsPlacesAndTimestamp() {
        val place = MosqueLogic.Place(
            id = "node/11", name = "Masjid Agung",
            kind = MosqueLogic.Kind.MASJID,
            lat = -6.225, lng = 106.715, address = "Jl. Raya",
            distanceM = 0.0, bearingDeg = 0.0
        )
        val cache = MosqueLogic.Cache(
            fetchedAtMs = 123456789L, centerLat = -6.23, centerLng = 106.72,
            radiusM = 2000, centerLabel = "Ciledug", places = listOf(place)
        )
        val parsed = MosqueLogic.parseCache(MosqueLogic.serializeCache(cache))
        assertEquals(123456789L, parsed?.fetchedAtMs)
        assertEquals("Ciledug", parsed?.centerLabel)
        assertEquals(1, parsed?.places?.size)
        assertEquals("Masjid Agung", parsed?.places?.first()?.name)
        assertTrue((parsed?.places?.first()?.distanceM ?: 0.0) > 0.0)
        assertNull(MosqueLogic.parseCache(""))
        assertNull(MosqueLogic.parseCache("rusak"))
    }
}
