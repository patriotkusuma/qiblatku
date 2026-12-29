package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Halal dan tempat v2.7.0: tautan resmi, catatan manual, tempat makan. */
class V270HalalTest {

    @Test
    fun tautanResmiPersis() {
        assertEquals(
            "https://bpjph.halal.go.id/cari/sertifikat",
            HalalLogic.BPJPH_SEARCH_URL
        )
        assertEquals(
            "https://simas.kemenag.go.id/?hl=id-ID",
            HalalLogic.SIMAS_URL
        )
    }

    @Test
    fun normalisasiNomorSertifikat() {
        assertEquals(
            "ID 1234 5678",
            HalalLogic.normalizeCertificate("  id   1234  5678 ")
        )
        assertEquals("", HalalLogic.normalizeCertificate("   "))
    }

    @Test
    fun validasiCatatan() {
        assertNull(HalalLogic.validateNote("Keripik Pisang", "2026-12-30"))
        assertTrue(
            HalalLogic.validateNote("  ", "2026-12-30")!!
                .contains("nama produk")
        )
        assertTrue(
            HalalLogic.validateNote("Keripik", "30-12-2026")!!
                .contains("Tanggal")
        )
        assertTrue(
            HalalLogic.validateNote("Keripik", "2026-13-40")!!
                .contains("Tanggal")
        )
    }

    @Test
    fun catatanBolakBalikDanBarisRusakDilewati() {
        val notes = listOf(
            HalalLogic.HalalNote(
                1L, "Keripik Pisang", "ID123", "2026-12-30",
                HalalLogic.HasilCek.DITEMUKAN_COCOK, true
            ),
            HalalLogic.HalalNote(
                2L, "Sambal Botol", "", "2026-12-29",
                HalalLogic.HasilCek.TIDAK_DITEMUKAN, false
            )
        )
        val parsed = HalalLogic.parseNotes(
            HalalLogic.serializeNotes(notes) + "\nbaris rusak"
        )
        assertEquals(notes, parsed)
        assertEquals(emptyList<HalalLogic.HalalNote>(),
            HalalLogic.parseNotes(""))
    }

    @Test
    fun urutanCatatanFavoritDuluLaluTerbaru() {
        val lama = HalalLogic.HalalNote(
            1L, "A", "", "2026-12-01",
            HalalLogic.HasilCek.BELUM_YAKIN, false
        )
        val baru = HalalLogic.HalalNote(
            2L, "B", "", "2026-12-30",
            HalalLogic.HasilCek.BELUM_YAKIN, false
        )
        val favoritLama = lama.copy(id = 3L, favorite = true)
        assertEquals(
            listOf(favoritLama, baru, lama),
            HalalLogic.sortNotes(listOf(lama, baru, favoritLama))
        )
    }

    @Test
    fun kueriHanyaTandaHalalJelas() {
        val q = HalalLogic.overpassQuery(-7.79, 110.36, 2000)
        assertTrue(q.contains("\"diet:halal\"~\"^(yes|only)$\""))
        assertTrue(q.contains("restaurant|cafe|fast_food|food_court"))
        assertTrue(q.contains("(around:2000,-7.790000,110.360000)"))
        // Radius dibatasi seperti masjid.
        assertTrue(
            HalalLogic.overpassQuery(0.0, 0.0, 99999)
                .contains("(around:20000,")
        )
    }

    private val contohJson = """
        {"elements":[
        {"type":"node","id":11,"lat":-7.791,"lon":110.361,
         "tags":{"name":"Warung Berkah","amenity":"restaurant",
         "diet:halal":"yes","addr:street":"Jl. Malioboro"}},
        {"type":"way","id":22,"center":{"lat":-7.792,"lon":110.362},
         "tags":{"name":"Kafe Senja","amenity":"cafe",
         "diet:halal":"only"}},
        {"type":"node","id":33,"lat":-7.793,"lon":110.363,
         "tags":{"name":"Warung Biasa","amenity":"restaurant"}},
        {"type":"node","id":44,"lat":-7.794,"lon":110.364,
         "tags":{"name":"Warung Ragu","amenity":"restaurant",
         "diet:halal":"no"}}
        ]}
    """.trimIndent()

    @Test
    fun parseHanyaYangBertandaYesAtauOnly() {
        val places = HalalLogic.parseOverpass(contohJson, -7.79, 110.36)
        assertEquals(2, places.size)
        assertEquals("Warung Berkah", places[0].displayName)
        assertEquals("Rumah makan", places[0].kindLabel)
        assertEquals("Jl. Malioboro", places[0].address)
        assertEquals("yes", places[0].halalTag)
        assertEquals("Kafe", places[1].kindLabel)
        assertEquals("only", places[1].halalTag)
        assertTrue(places[0].distanceM < places[1].distanceM)
    }

    @Test
    fun saringanTempatMakan() {
        val places = HalalLogic.parseOverpass(contohJson, -7.79, 110.36)
        assertEquals(2, HalalLogic.filterFood(places, "Semua", emptySet()).size)
        assertEquals(
            listOf("Warung Berkah"),
            HalalLogic.filterFood(places, "Makan", emptySet())
                .map { it.displayName }
        )
        assertEquals(
            listOf("Kafe Senja"),
            HalalLogic.filterFood(places, "Kafe", emptySet())
                .map { it.displayName }
        )
        assertEquals(
            listOf("Kafe Senja"),
            HalalLogic.filterFood(places, "Favorit", setOf("way/22"))
                .map { it.displayName }
        )
    }

    @Test
    fun cacheTempatMakanBolakBalik() {
        val places = HalalLogic.parseOverpass(contohJson, -7.79, 110.36)
        val cache = HalalLogic.FoodCache(
            123456L, -7.79, 110.36, 2000, "Yogyakarta", places
        )
        val parsed = HalalLogic.parseFoodCache(
            HalalLogic.serializeFoodCache(cache)
        )!!
        assertEquals(123456L, parsed.fetchedAtMs)
        assertEquals("Yogyakarta", parsed.centerLabel)
        assertEquals(places.map { it.id }, parsed.places.map { it.id })
        assertEquals(places.map { it.halalTag },
            parsed.places.map { it.halalTag })
        assertNull(HalalLogic.parseFoodCache("rusak"))
    }

    @Test
    fun tautanKoreksiOsm() {
        assertEquals(
            "https://www.openstreetmap.org/node/11",
            HalalLogic.osmPlaceUrl("node/11")
        )
        assertEquals(
            "https://www.openstreetmap.org/",
            HalalLogic.osmPlaceUrl("aneh")
        )
    }
}
