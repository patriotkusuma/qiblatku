package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** Kalender penetapan Indonesia dan imsakiyah (v2.4.0). */
class V240PenetapanTest {

    private val akhir2026: LocalDate = LocalDate.of(2026, 12, 29)

    @Test
    fun paketBerversiBertanggalDanBersumber() {
        assertEquals(1, PenetapanLogic.PAKET_VERSI)
        assertEquals(LocalDate.of(2026, 12, 29), PenetapanLogic.PAKET_TANGGAL)
        assertTrue(
            PenetapanLogic.paketLabel().contains("29 Desember 2026")
        )
        assertTrue(PenetapanLogic.PAKET.all { it.sumber.isNotBlank() })
        assertEquals(12, PenetapanLogic.PAKET.size)
    }

    @Test
    fun pemerintah1447Resmi1448Perkiraan() {
        val ramadan47 = PenetapanLogic.PAKET.first {
            it.acuan == AcuanKalender.PEMERINTAH &&
                it.jenis == JenisPenetapan.RAMADHAN && it.hijriYear == 1447
        }
        assertEquals(LocalDate.of(2026, 2, 19), ramadan47.date)
        assertTrue(ramadan47.resmi)
        assertEquals("Resmi", ramadan47.labelResmi())

        val terdekat = PenetapanLogic.nearestAll(
            AcuanKalender.PEMERINTAH, akhir2026
        )
        assertEquals(
            listOf(
                LocalDate.of(2027, 2, 8),
                LocalDate.of(2027, 3, 10),
                LocalDate.of(2027, 5, 8)
            ),
            terdekat.map { it.date }
        )
        // Belum sidang isbat: tidak boleh berlabel Resmi.
        assertTrue(terdekat.all { !it.resmi })
        assertTrue(terdekat.all { it.labelResmi() == "Perkiraan" })
        assertTrue(terdekat.all { it.sumber.contains("sidang isbat") })
    }

    @Test
    fun khgt1447Dan1448Resmi() {
        val terdekat = PenetapanLogic.nearestAll(
            AcuanKalender.KHGT, akhir2026
        )
        assertEquals(
            listOf(
                LocalDate.of(2027, 2, 8),
                LocalDate.of(2027, 3, 9),
                LocalDate.of(2027, 5, 7)
            ),
            terdekat.map { it.date }
        )
        assertTrue(terdekat.all { it.resmi })
        assertTrue(terdekat.all { it.labelResmi() == "Resmi" })

        val ramadan47 = PenetapanLogic.PAKET.first {
            it.acuan == AcuanKalender.KHGT &&
                it.jenis == JenisPenetapan.RAMADHAN && it.hijriYear == 1447
        }
        assertEquals(LocalDate.of(2026, 2, 18), ramadan47.date)
        assertTrue(ramadan47.sumber.contains("Maklumat"))
    }

    @Test
    fun acuanPerkiraanSelaluBerlabelPerkiraan() {
        val terdekat = PenetapanLogic.nearestAll(
            AcuanKalender.PERKIRAAN, akhir2026
        )
        assertTrue(terdekat.all { !it.resmi && !it.dariPaket })
        assertTrue(terdekat.all { it.labelResmi() == "Perkiraan" })
    }

    @Test
    fun paketHabisJatuhKePerhitunganBerlabel() {
        val sesudahPaket = LocalDate.of(2027, 6, 1)
        val ramadan = PenetapanLogic.nearest(
            AcuanKalender.PEMERINTAH, JenisPenetapan.RAMADHAN, sesudahPaket
        )
        assertFalse(ramadan.dariPaket)
        assertFalse(ramadan.resmi)
        assertTrue(!ramadan.date.isBefore(sesudahPaket))
    }

    @Test
    fun modeRamadhanMengikutiAcuan() {
        // 18 Februari 2026: KHGT sudah Ramadhan, Pemerintah belum.
        val sehariSebelum = LocalDate.of(2026, 2, 18)
        assertEquals(
            false,
            PenetapanLogic.ramadanStatus(
                AcuanKalender.PEMERINTAH, sehariSebelum
            )
        )
        assertEquals(
            true,
            PenetapanLogic.ramadanStatus(AcuanKalender.KHGT, sehariSebelum)
        )
        assertFalse(
            RamadanLogic.isActive(
                sehariSebelum, RamadanMode.OTOMATIS,
                AcuanKalender.PEMERINTAH
            )
        )
        assertTrue(
            RamadanLogic.isActive(
                sehariSebelum, RamadanMode.OTOMATIS, AcuanKalender.KHGT
            )
        )
        // Awal dan akhir Ramadhan pemerintah 1447 H.
        assertTrue(
            RamadanLogic.isActive(
                LocalDate.of(2026, 2, 19), RamadanMode.OTOMATIS,
                AcuanKalender.PEMERINTAH
            )
        )
        assertTrue(
            RamadanLogic.isActive(
                LocalDate.of(2026, 3, 20), RamadanMode.OTOMATIS,
                AcuanKalender.PEMERINTAH
            )
        )
        assertFalse(
            RamadanLogic.isActive(
                LocalDate.of(2026, 3, 21), RamadanMode.OTOMATIS,
                AcuanKalender.PEMERINTAH
            )
        )
        // Manual tetap menang atas acuan.
        assertTrue(
            RamadanLogic.isActive(
                sehariSebelum, RamadanMode.NYALA,
                AcuanKalender.PEMERINTAH
            )
        )
        assertFalse(
            RamadanLogic.isActive(
                LocalDate.of(2026, 2, 19), RamadanMode.MATI,
                AcuanKalender.PEMERINTAH
            )
        )
    }

    @Test
    fun diLuarPaketCadanganPerhitunganBerlabel() {
        val jauh = LocalDate.of(2028, 6, 1)
        assertNull(
            PenetapanLogic.ramadanStatus(AcuanKalender.PEMERINTAH, jauh)
        )
        assertEquals(
            BelajarLogic.hijriOf(jauh).month == 9,
            RamadanLogic.isActive(
                jauh, RamadanMode.OTOMATIS, AcuanKalender.PEMERINTAH
            )
        )
        assertTrue(
            PenetapanLogic.modeSourceLabel(AcuanKalender.PEMERINTAH, jauh)
                .contains("perkiraan")
        )
        assertTrue(
            PenetapanLogic.modeSourceLabel(
                AcuanKalender.PEMERINTAH, LocalDate.of(2027, 2, 8)
            ).contains("menunggu")
        )
        assertTrue(
            PenetapanLogic.modeSourceLabel(
                AcuanKalender.KHGT, LocalDate.of(2027, 2, 8)
            ).contains("resmi")
        )
    }

    @Test
    fun pengingatIsbatSehariSebelumPerkiraanSidang() {
        val zone = ZoneId.of("Asia/Jakarta")
        val now = akhir2026.atTime(12, 0).atZone(zone)
            .toInstant().toEpochMilli()
        val next = PenetapanLogic.nextIsbatReminder(now, zone)!!
        assertEquals(JenisPenetapan.RAMADHAN, next.entry.jenis)
        assertEquals(1448, next.entry.hijriYear)
        // Perkiraan 1 Ramadhan 8 Feb 2027, sidang malam 7 Feb,
        // pengingat 6 Feb pukul 19.30.
        assertEquals(LocalDate.of(2027, 2, 7), next.sidangPerkiraan)
        assertEquals(
            LocalDate.of(2027, 2, 6).atTime(19, 30).atZone(zone)
                .toInstant().toEpochMilli(),
            next.triggerMillis
        )
        assertTrue(
            PenetapanLogic.isbatReminderBody(next.entry)
                .contains("masih perkiraan")
        )
        // Sesudah pengingat Ramadhan lewat, berikutnya Syawal.
        val sesudah = LocalDate.of(2027, 2, 6).atTime(20, 0)
            .atZone(zone).toInstant().toEpochMilli()
        val berikut = PenetapanLogic.nextIsbatReminder(sesudah, zone)!!
        assertEquals(JenisPenetapan.SYAWAL, berikut.entry.jenis)
        assertEquals(LocalDate.of(2027, 3, 9), berikut.sidangPerkiraan)
        // Sesudah semua perkiraan pemerintah lewat: tidak ada lagi.
        val habis = LocalDate.of(2027, 6, 1).atTime(12, 0)
            .atZone(zone).toInstant().toEpochMilli()
        assertNull(PenetapanLogic.nextIsbatReminder(habis, zone))
    }

    @Test
    fun imsakiyahSebulanPerAcuan() {
        val pemerintah = PenetapanLogic.ramadanForImsakiyah(
            AcuanKalender.PEMERINTAH, akhir2026
        )
        assertEquals(LocalDate.of(2027, 2, 8), pemerintah.start)
        assertEquals(30, pemerintah.dayCount)
        assertFalse(pemerintah.entry.resmi)

        val khgt = PenetapanLogic.ramadanForImsakiyah(
            AcuanKalender.KHGT, akhir2026
        )
        assertEquals(LocalDate.of(2027, 2, 8), khgt.start)
        assertEquals(29, khgt.dayCount)
        assertTrue(khgt.entry.resmi)

        // Sedang Ramadhan: periode yang berjalan yang dipakai.
        val berjalan = PenetapanLogic.ramadanForImsakiyah(
            AcuanKalender.PEMERINTAH, LocalDate.of(2027, 2, 20)
        )
        assertEquals(pemerintah.start, berjalan.start)

        val rows = PenetapanLogic.imsakiyahRows(pemerintah, 10) {
            intArrayOf(270, 350, 720, 900, 1085, 1170)
        }
        assertEquals(30, rows.size)
        assertEquals(1, rows.first().dayIndex)
        assertEquals(LocalDate.of(2027, 2, 8), rows.first().date)
        assertEquals(260, rows.first().imsakMinutes)
        assertEquals(270, rows.first().subuhMinutes)
        assertEquals(1085, rows.first().berbukaMinutes)
        assertEquals(LocalDate.of(2027, 3, 9), rows.last().date)

        val teks = PenetapanLogic.imsakiyahText(
            pemerintah, "Ciledug, Kota Tangerang", rows
        )
        assertTrue(teks.contains("Imsakiyah Ramadhan 1448 H"))
        assertTrue(teks.contains("Perkiraan, acuan Pemerintah"))
        assertTrue(teks.contains("Sumber:"))
        assertTrue(teks.contains("29 Desember 2026"))
        assertTrue(teks.contains("dapat berubah 1 hari"))
    }

    @Test
    fun pilihanAcuanTersimpanDanNilaiRusakAman() {
        assertEquals(
            AcuanKalender.PEMERINTAH, AcuanKalender.fromId("pemerintah")
        )
        assertEquals(AcuanKalender.KHGT, AcuanKalender.fromId("khgt"))
        assertEquals(
            AcuanKalender.PERKIRAAN, AcuanKalender.fromId("perkiraan")
        )
        assertEquals(AcuanKalender.PEMERINTAH, AcuanKalender.fromId(null))
        assertEquals(
            AcuanKalender.PEMERINTAH, AcuanKalender.fromId("rusak")
        )
    }
}
