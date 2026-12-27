package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji v1.4.1: masjid nihil karena parser, tombol per ayat murottal.
 */
class V141LogicTest {

    @Test
    fun parsePrettyPrintedOverpassResponse() {
        // Bentuk jawaban layanan sebenarnya: JSON rapi berbaris baru.
        // Pola lama menuntut {"type" menempel sehingga hasilnya 0
        // dan aplikasi menampilkan nihil padahal masjid ada.
        val json = """
        {
          "version": 0.6,
          "elements": [

        {
          "type": "node",
          "id": 111,
          "lat": -7.7500000,
          "lon": 110.4180000,
          "tags": {
            "amenity": "place_of_worship",
            "name": "Masjid",
            "religion": "muslim"
          }
        },
        {
          "type": "way",
          "id": 222,
          "center": { "lat": -7.7480000, "lon": 110.4150000 },
          "tags": {
            "building": "mosque",
            "name": "Masjid Al Mujahidin"
          }
        },
        {
          "type": "way",
          "id": 333,
          "center": { "lat": -7.7460000, "lon": 110.4120000 },
          "tags": { "name": "Musholla An-Nuur" }
        }
          ]
        }
        """.trimIndent()
        val places = MosqueLogic.parseOverpass(json, -7.752, 110.417)
        assertEquals(3, places.size)
        assertTrue(places.any { it.name == "Masjid Al Mujahidin" })
        assertTrue(
            places.any {
                it.name == "Musholla An-Nuur" &&
                    it.kind == MosqueLogic.Kind.MUSHOLLA
            }
        )
        assertTrue(MosqueLogic.responseHasElements(json))
        assertFalse(
            MosqueLogic.responseHasElements(
                "{ \"elements\": [] }"
            )
        )
    }

    @Test
    fun ayahButtonFollowsPlaybackState() {
        // Ayat yang sedang diputar: tombol menjadi jeda.
        assertEquals(
            MurottalLogic.AyahButton.PAUSE,
            MurottalLogic.ayahButton(3, 20, 3, 20, true, false, false)
        )
        // Sedang disiapkan juga jeda, agar bisa dihentikan.
        assertEquals(
            MurottalLogic.AyahButton.PAUSE,
            MurottalLogic.ayahButton(3, 20, 3, 20, false, true, false)
        )
        // Dijeda pada ayat itu: putar lagi.
        assertEquals(
            MurottalLogic.AyahButton.RESUME,
            MurottalLogic.ayahButton(3, 20, 3, 20, false, false, true)
        )
        // Ayat lain selalu putar.
        assertEquals(
            MurottalLogic.AyahButton.PLAY,
            MurottalLogic.ayahButton(3, 21, 3, 20, true, false, false)
        )
        // Berhenti total: semua kembali putar, tidak ada ayat aktif.
        assertEquals(
            MurottalLogic.AyahButton.PLAY,
            MurottalLogic.ayahButton(3, 20, 3, 20, false, false, false)
        )
        assertTrue(
            MurottalLogic.ayahIsActive(3, 20, 3, 20, true, false, false)
        )
        assertTrue(
            MurottalLogic.ayahIsActive(3, 20, 3, 20, false, false, true)
        )
        assertFalse(
            MurottalLogic.ayahIsActive(3, 20, 3, 20, false, false, false)
        )
        assertFalse(
            MurottalLogic.ayahIsActive(3, 21, 3, 20, true, false, false)
        )
    }
}
