package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lokasi otomatis v2.7.1: radius satu kabupaten, tanpa menumpuk simpanan. */
class V271AutoLocationTest {

    private fun entry(
        id: Long, lat: Double, lng: Double, source: String = "GPS",
        displayName: String = "", placeName: String = "Tempat $id"
    ) = LocationEntry(
        id = id, displayName = displayName, placeName = placeName,
        lat = lat, lng = lng, source = source, accuracyM = null,
        placeResolved = true, placeOverride = false, note = null
    )

    @Test
    fun radiusSatuKabupatenDuaPuluhKm() {
        assertEquals(20.0, LocationLogic.AUTO_MATCH_RADIUS_KM, 0.0)
        assertEquals(12, LocationLogic.MAX_SAVED_LOCATIONS)
    }

    @Test
    fun dekatSimpananTidakTambahBaru() {
        // Rumah di Yogyakarta; titik sekarang sekitar 5 km dari sana.
        val rumah = entry(1, -7.7956, 110.3695, displayName = "Rumah")
        val decision = LocationLogic.decideAutoLocation(
            listOf(rumah), -7.75, 110.39, activeId = 1
        )
        assertEquals(AutoLocationAction.USE_SAVED, decision.action)
        assertEquals(1L, decision.entry!!.id)
        assertTrue(decision.distanceKm!! < LocationLogic.AUTO_MATCH_RADIUS_KM)
        val applied = LocationLogic.entryForAutoLocation(
            decision, -7.75, 110.39, 12f
        )!!
        // Baris yang sama diperhalus koordinatnya, nama pilihan tetap.
        assertEquals(1L, applied.id)
        assertEquals("Rumah", applied.displayName)
        assertEquals(-7.75, applied.lat, 0.0)
        assertEquals(12f, applied.accuracyM!!, 0.0f)
    }

    @Test
    fun jauhDariSemuaSimpananTambahBaru() {
        val rumah = entry(1, -7.7956, 110.3695)
        // Jakarta jauh di luar radius Yogyakarta.
        val decision = LocationLogic.decideAutoLocation(
            listOf(rumah), -6.2088, 106.8456, activeId = 1
        )
        assertEquals(AutoLocationAction.ADD_NEW, decision.action)
        assertNull(decision.entry)
        val applied = LocationLogic.entryForAutoLocation(
            decision, -6.2088, 106.8456, null
        )!!
        assertEquals(0L, applied.id)
        assertEquals("GPS", applied.source)
    }

    @Test
    fun daftarKosongTambahBaru() {
        val decision = LocationLogic.decideAutoLocation(
            emptyList(), -7.7956, 110.3695
        )
        assertEquals(AutoLocationAction.ADD_NEW, decision.action)
    }

    @Test
    fun hanyaLokasiContohDigantiBukanMenumpuk() {
        val demo = entry(7, -6.23, 106.72, source = "Demo")
        // Bahkan titik dekat contoh tidak dianggap cocok dengan contoh.
        val decision = LocationLogic.decideAutoLocation(
            listOf(demo), -6.24, 106.73, activeId = 7
        )
        assertEquals(AutoLocationAction.REPLACE_DEMO, decision.action)
        val applied = LocationLogic.entryForAutoLocation(
            decision, -6.24, 106.73, 9f
        )!!
        assertEquals(7L, applied.id)
        assertEquals("GPS", applied.source)
        assertEquals("", applied.displayName)
    }

    @Test
    fun izinDitolakLokasiDipertahankan() {
        val rumah = entry(1, -7.7956, 110.3695)
        val decision = LocationLogic.decideAutoLocation(
            listOf(rumah), -6.2088, 106.8456,
            permissionGranted = false, activeId = 1
        )
        assertEquals(AutoLocationAction.KEEP_CURRENT, decision.action)
        assertNull(
            LocationLogic.entryForAutoLocation(decision, -6.2088, 106.8456, null)
        )
    }

    @Test
    fun koordinatTidakWajarDipertahankan() {
        val decision = LocationLogic.decideAutoLocation(
            emptyList(), 91.0, 110.0
        )
        assertEquals(AutoLocationAction.KEEP_CURRENT, decision.action)
    }

    @Test
    fun daftarPenuhGantiSimpananOtomatisTertua() {
        val saved = (1L..12L).map { id ->
            entry(id, -7.0 - id, 110.0)
        }
        val decision = LocationLogic.decideAutoLocation(
            saved, 3.0, 95.0, activeId = 12
        )
        assertEquals(AutoLocationAction.REPLACE_OLDEST_AUTO, decision.action)
        assertEquals(1L, decision.entry!!.id)
    }

    @Test
    fun daftarPenuhManualDipakaiTanpaMenambah() {
        val saved = (1L..12L).map { id ->
            entry(id, -7.0 - id, 110.0, source = "Manual")
        }
        val decision = LocationLogic.decideAutoLocation(
            saved, 3.0, 95.0, activeId = 12
        )
        assertEquals(AutoLocationAction.USE_WITHOUT_SAVING, decision.action)
        assertNull(LocationLogic.entryForAutoLocation(decision, 3.0, 95.0, null))
    }

    @Test
    fun simpananTerdekatYangDipakai() {
        val jauh = entry(1, -7.9, 110.4)
        val dekat = entry(2, -7.79, 110.37)
        val decision = LocationLogic.decideAutoLocation(
            listOf(jauh, dekat), -7.7956, 110.3695
        )
        assertEquals(AutoLocationAction.USE_SAVED, decision.action)
        assertEquals(2L, decision.entry!!.id)
    }
}
