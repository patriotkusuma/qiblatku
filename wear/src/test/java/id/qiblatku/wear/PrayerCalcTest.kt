package id.qiblatku.wear

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji perhitungan jam terhadap nilai regresi inti Rust aplikasi HP
 * (rust-core/src/lib.rs): Ciledug (-6,23 / 106,72), 26 Des 2026, WIB.
 */
class PrayerCalcTest {

    @Test
    fun ciledug20261226SamaDenganRust() {
        val t = PrayerCalc.fivePrayerTimes(2026, 12, 26, -6.23, 106.72, 7.0)
        assertEquals("04.16", PrayerCalc.formatJam(t[0])) // Subuh
        assertEquals("11.56", PrayerCalc.formatJam(t[1])) // Dzuhur
        assertEquals("15.23", PrayerCalc.formatJam(t[2])) // Ashar
        assertEquals("18.10", PrayerCalc.formatJam(t[3])) // Maghrib
        assertEquals("19.27", PrayerCalc.formatJam(t[4])) // Isya
    }

    @Test
    fun urutanWaktuMasukAkal() {
        val t = PrayerCalc.prayerTimes(2026, 12, 27, -6.23, 106.72, 7.0)
        for (i in 0 until t.size - 1) {
            assertTrue("indeks $i", t[i] < t[i + 1])
        }
    }

    @Test
    fun kiblatJakartaBaratLaut() {
        val jakarta = PrayerCalc.qiblaBearing(-6.2088, 106.8456)
        assertTrue("bearing Jakarta: $jakarta", kotlin.math.abs(jakarta - 295.15) < 0.5)
        assertEquals("barat laut", PrayerCalc.arahMataAngin(jakarta))
        val ciledug = PrayerCalc.qiblaBearing(
            PrayerCalc.CONTOH_LAT, PrayerCalc.CONTOH_LNG
        )
        assertTrue("bearing Ciledug: $ciledug", ciledug in 294.0..296.0)
    }

    @Test
    fun sholatBerikutnyaDanSisa() {
        val hariIni = intArrayOf(256, 716, 923, 1090, 1167)
        // Pukul 10.00: berikutnya Dzuhur, sisa 116 menit.
        assertEquals(1 to 116, PrayerCalc.nextPrayer(hariIni, 257, 600))
        // Tepat waktunya Maghrib: sisa 0.
        assertEquals(3 to 0, PrayerCalc.nextPrayer(hariIni, 257, 1090))
        // Pukul 21.00, semua lewat: Subuh besok 04.17, sisa 437 menit.
        assertEquals(0 to 437, PrayerCalc.nextPrayer(hariIni, 257, 1260))
        // Dini hari sebelum Subuh: Subuh hari ini.
        assertEquals(0 to 56, PrayerCalc.nextPrayer(hariIni, 257, 200))
    }

    @Test
    fun formatSisaAwam() {
        assertEquals("waktunya sekarang", PrayerCalc.formatSisa(0))
        assertEquals("lagi 12 menit", PrayerCalc.formatSisa(12))
        assertEquals("lagi 2 jam", PrayerCalc.formatSisa(120))
        assertEquals("lagi 1 jam 23 menit", PrayerCalc.formatSisa(83))
    }
}
