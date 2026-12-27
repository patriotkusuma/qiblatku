package id.qiblatku.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test v0.5: metode perhitungan, ihtiyath, validasi, lokasi, tema
 * (logika murni Personalization.kt; penyimpanan SharedPreferences dan
 * perhitungan Rust diuji di tempat lain).
 */
class V05CalcTest {

    private fun params(methodId: String) =
        CalcLogic.params(methodId, 20.0, 18.0, 1, emptyMap())

    @Test
    fun daftarMetodeLengkapDanUnik() {
        assertEquals(
            listOf("kemenag", "mwl", "isna", "mesir", "makkah", "kustom"),
            CalcLogic.METHODS.map { it.id }
        )
        for (method in CalcLogic.METHODS) {
            assertTrue(method.label.isNotBlank())
            assertTrue(method.detail.isNotBlank())
            assertEquals(6, method.defaultIhtiyath.size)
        }
        // Id tak dikenal jatuh ke Kemenag (bawaan aman).
        assertEquals("kemenag", CalcLogic.methodById("tidak-ada").id)
        assertEquals("kemenag", CalcLogic.methodById(null).id)
    }

    @Test
    fun paramsKemenagSesuaiPerilakuLama() {
        val p = params("kemenag")
        assertEquals(20.0, p.fajrAngle, 0.0)
        assertEquals(18.0, p.ishaAngle, 0.0)
        assertNull(p.ishaAfterMaghribMin)
        assertEquals(1.0, p.asrFactor, 0.0)
        assertArrayEquals(intArrayOf(2, -2, 2, 2, 2, 2), p.ihtiyath)
    }

    @Test
    fun paramsMetodeLainSudutDanIhtiyathNol() {
        val mwl = params("mwl")
        assertEquals(18.0, mwl.fajrAngle, 0.0)
        assertEquals(17.0, mwl.ishaAngle, 0.0)
        assertNull(mwl.ishaAfterMaghribMin)
        assertArrayEquals(IntArray(6), mwl.ihtiyath)

        val isna = params("isna")
        assertEquals(15.0, isna.fajrAngle, 0.0)
        assertEquals(15.0, isna.ishaAngle, 0.0)
        assertArrayEquals(IntArray(6), isna.ihtiyath)

        val mesir = params("mesir")
        assertEquals(19.5, mesir.fajrAngle, 0.0)
        assertEquals(17.5, mesir.ishaAngle, 0.0)
        assertArrayEquals(IntArray(6), mesir.ihtiyath)

        val makkah = params("makkah")
        assertEquals(18.5, makkah.fajrAngle, 0.0)
        assertEquals(90, makkah.ishaAfterMaghribMin)
        assertArrayEquals(IntArray(6), makkah.ihtiyath)
    }

    @Test
    fun paramsKustomMemakaiSudutPengguna() {
        val p = CalcLogic.params("kustom", 16.5, 14.0, 2, emptyMap())
        assertEquals(16.5, p.fajrAngle, 0.0)
        assertEquals(14.0, p.ishaAngle, 0.0)
        assertNull(p.ishaAfterMaghribMin)
        assertEquals(2.0, p.asrFactor, 0.0)
        assertArrayEquals(IntArray(6), p.ihtiyath)

        // Sudut kustom tidak bocor ke metode baku.
        val mwl = CalcLogic.params("mwl", 16.5, 14.0, 1, emptyMap())
        assertEquals(18.0, mwl.fajrAngle, 0.0)
        assertEquals(17.0, mwl.ishaAngle, 0.0)
    }

    @Test
    fun overrideIhtiyathMenimpaBawaanPerIndeks() {
        // Kemenag: Subuh diubah jadi +5, Isya jadi 0; sisanya tetap bawaan.
        val p = CalcLogic.params("kemenag", 20.0, 18.0, 1, mapOf(0 to 5, 5 to 0))
        assertArrayEquals(intArrayOf(5, -2, 2, 2, 2, 0), p.ihtiyath)

        // Metode tanpa ihtiyath bawaan: hanya indeks yang diatur berubah.
        val mwl = CalcLogic.params("mwl", 20.0, 18.0, 1, mapOf(1 to -3, 4 to 1))
        assertArrayEquals(intArrayOf(0, -3, 0, 0, 1, 0), mwl.ihtiyath)

        // Indeks di luar 0..5 diabaikan, bukan menyebabkan galat.
        val aman = CalcLogic.params("kemenag", 20.0, 18.0, 1, mapOf(6 to 9, -1 to 9))
        assertArrayEquals(intArrayOf(2, -2, 2, 2, 2, 2), aman.ihtiyath)

        // Mengubah hasil tidak mengubah definisi metode (salinan array).
        p.ihtiyath[0] = 99
        assertEquals(2, CalcLogic.methodById("kemenag").defaultIhtiyath[0])
    }

    @Test
    fun calcParamsEqualsBerdasarkanIsi() {
        val a = CalcParams(20.0, 18.0, null, 1.0, intArrayOf(2, -2, 2, 2, 2, 2))
        val b = CalcParams(20.0, 18.0, null, 1.0, intArrayOf(2, -2, 2, 2, 2, 2))
        val c = CalcParams(20.0, 18.0, null, 1.0, intArrayOf(2, -2, 2, 2, 2, 3))
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        assertFalse(a == c)
    }

    @Test
    fun validasiSudutDanIhtiyath() {
        assertTrue(CalcLogic.validateAngle(10.0))
        assertTrue(CalcLogic.validateAngle(20.0))
        assertTrue(CalcLogic.validateAngle(25.0))
        assertFalse(CalcLogic.validateAngle(9.9))
        assertFalse(CalcLogic.validateAngle(25.1))
        assertFalse(CalcLogic.validateAngle(Double.NaN))

        assertTrue(CalcLogic.validateIhtiyath(-30))
        assertTrue(CalcLogic.validateIhtiyath(0))
        assertTrue(CalcLogic.validateIhtiyath(30))
        assertFalse(CalcLogic.validateIhtiyath(-31))
        assertFalse(CalcLogic.validateIhtiyath(31))
    }

    @Test
    fun methodLabelRingkasBahasaIndonesia() {
        assertEquals(
            "Kemenag RI (Subuh 20°, Isya 18°, Ashar Syafi'i)",
            CalcLogic.methodLabel("kemenag", 20.0, 18.0, 1)
        )
        assertEquals(
            "Muslim World League (Subuh 18°, Isya 17°, Ashar Hanafi)",
            CalcLogic.methodLabel("mwl", 20.0, 18.0, 2)
        )
        assertEquals(
            "Mesir (Subuh 19,5°, Isya 17,5°, Ashar Syafi'i)",
            CalcLogic.methodLabel("mesir", 20.0, 18.0, 1)
        )
        assertEquals(
            "Makkah Umm al-Qura (Subuh 18,5°, Isya Maghrib+90 menit, Ashar Syafi'i)",
            CalcLogic.methodLabel("makkah", 20.0, 18.0, 1)
        )
        assertEquals(
            "Kustom (Subuh 16,5°, Isya 14°, Ashar Hanafi)",
            CalcLogic.methodLabel("kustom", 16.5, 14.0, 2)
        )
    }

    @Test
    fun haversineDanAmbangJauh() {
        // Titik yang sama: jarak nol, tidak jauh.
        assertEquals(0.0, LocationLogic.haversineKm(-6.23, 106.72, -6.23, 106.72), 0.001)
        assertFalse(LocationLogic.isFarFromActive(-6.23, 106.72, -6.23, 106.72))

        // Ciledug ke Jakarta pusat sekitar 14 km: belum melewati ambang 25 km.
        val keJakarta = LocationLogic.haversineKm(-6.23, 106.72, -6.2088, 106.8456)
        assertTrue("jarak Ciledug-Jakarta: $keJakarta", keJakarta in 10.0..20.0)
        assertFalse(LocationLogic.isFarFromActive(-6.23, 106.72, -6.2088, 106.8456))

        // Ciledug ke Bogor sekitar 45 km: melewati ambang, tawarkan perbarui.
        val keBogor = LocationLogic.haversineKm(-6.23, 106.72, -6.5971, 106.8060)
        assertTrue("jarak Ciledug-Bogor: $keBogor", keBogor in 35.0..55.0)
        assertTrue(LocationLogic.isFarFromActive(-6.23, 106.72, -6.5971, 106.8060))

        // Varian dengan LocationEntry aktif.
        val aktif = LocationEntry(
            id = 1L, displayName = "Rumah", placeName = "Ciledug, Kota Tangerang",
            lat = -6.23, lng = 106.72, source = "gps", accuracyM = 12f,
            placeResolved = true, placeOverride = false, note = null
        )
        assertTrue(LocationLogic.isFarFromActive(aktif, -6.5971, 106.8060))
        assertFalse(LocationLogic.isFarFromActive(aktif, -6.24, 106.73))
    }

    @Test
    fun validasiKoordinat() {
        assertTrue(LocationLogic.validateCoordinates(-6.23, 106.72))
        assertTrue(LocationLogic.validateCoordinates(90.0, 180.0))
        assertTrue(LocationLogic.validateCoordinates(-90.0, -180.0))
        assertFalse(LocationLogic.validateCoordinates(90.1, 106.72))
        assertFalse(LocationLogic.validateCoordinates(-6.23, 180.1))
        assertFalse(LocationLogic.validateCoordinates(Double.NaN, 106.72))
        assertFalse(LocationLogic.validateCoordinates(-6.23, Double.NaN))
    }

    @Test
    fun temaModeIdDanLabel() {
        assertEquals("terang", ThemeMode.TERANG.id)
        assertEquals("gelap", ThemeMode.GELAP.id)
        assertEquals("sistem", ThemeMode.SISTEM.id)
        assertEquals(ThemeMode.TERANG, ThemeMode.fromId("terang"))
        assertEquals(ThemeMode.GELAP, ThemeMode.fromId("gelap"))
        assertEquals(ThemeMode.SISTEM, ThemeMode.fromId("sistem"))
        assertEquals(ThemeMode.SISTEM, ThemeMode.fromId(null))
        assertEquals(ThemeMode.SISTEM, ThemeMode.fromId("tidak-ada"))
        for (mode in ThemeMode.values()) {
            assertTrue(mode.label.isNotBlank())
        }
        // Pilihan skala huruf yang ditawarkan.
        assertEquals(listOf(0.9f, 1.0f, 1.15f, 1.3f), PersonalizationSettings.FONT_SCALE_OPTIONS)
    }
}
