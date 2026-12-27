package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Uji mode Ramadhan, imsak, Makkah +120, zakat, migrasi, cadangan (v1.0). */
class V10LogicTest {

    // 1 Ramadhan 1448 H (Umm al-Qura) jatuh sekitar 18 Februari 2027.
    private val ramadanDay: LocalDate =
        BelajarLogic.gregorianOf(1448, 9, 1)
    private val outsideDay: LocalDate =
        BelajarLogic.gregorianOf(1448, 8, 15)

    @Test
    fun modeOtomatisMengikutiBulanHijriah() {
        assertTrue(RamadanLogic.isActive(ramadanDay, RamadanMode.OTOMATIS))
        assertFalse(RamadanLogic.isActive(outsideDay, RamadanMode.OTOMATIS))
        assertTrue(RamadanLogic.isActive(outsideDay, RamadanMode.NYALA))
        assertFalse(RamadanLogic.isActive(ramadanDay, RamadanMode.MATI))
    }

    @Test
    fun imsakSubuhDikurangiJeda() {
        assertEquals(246, RamadanLogic.imsakMinutes(256, 10))
        assertEquals(256, RamadanLogic.imsakMinutes(256, 0))
        assertEquals(236, RamadanLogic.imsakMinutes(256, 20))
        // Di luar batas 0-20 dipotong.
        assertEquals(236, RamadanLogic.imsakMinutes(256, 99))
        assertEquals(256, RamadanLogic.imsakMinutes(256, -5))
    }

    @Test
    fun peristiwaBerikutnyaImsakDanBerbuka() {
        val times = intArrayOf(256, 337, 716, 923, 1090, 1167)
        val dayStart = ramadanDay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        fun at(minute: Int) = dayStart + minute * 60_000L
        // 03.00: berikutnya imsak 04.06 (246).
        val beforeImsak = RamadanLogic.nextEvent(
            at(180), times, times, 10, true, true
        )
        assertEquals("Imsak", beforeImsak?.label)
        assertEquals(at(246), beforeImsak?.triggerMillis)
        // 12.00: berikutnya berbuka 18.10 (1090).
        val noon = RamadanLogic.nextEvent(
            at(720), times, times, 10, true, true
        )
        assertEquals("Berbuka", noon?.label)
        assertEquals(at(1090), noon?.triggerMillis)
        // 20.00: imsak besok.
        val night = RamadanLogic.nextEvent(
            at(1200), times, times, 10, true, true
        )
        assertEquals("Imsak", night?.label)
        assertEquals(at(246) + 86_400_000L, night?.triggerMillis)
        // Mode mati: tidak ada peristiwa.
        assertNull(
            RamadanLogic.nextEvent(at(720), times, times, 10, false, false)
        )
    }

    @Test
    fun pengingatSahurDanBerbukaHanyaRamadhan() {
        val times = intArrayOf(256, 337, 716, 923, 1090, 1167)
        val dayStart = ramadanDay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val sahur = RamadanLogic.nextSahurReminder(
            dayStart, times, times, 10, 30, true, true
        )
        // Imsak 246 - 30 menit = 216 (03.36).
        assertEquals(dayStart + 216 * 60_000L, sahur)
        val berbuka = RamadanLogic.nextBerbukaReminder(
            dayStart, times, times, true, true
        )
        assertEquals(dayStart + 1090 * 60_000L, berbuka)
        // Di luar Ramadhan tidak dijadwalkan; menit 0 = mati.
        assertNull(
            RamadanLogic.nextSahurReminder(
                dayStart, times, times, 10, 30, false, false
            )
        )
        assertNull(
            RamadanLogic.nextSahurReminder(
                dayStart, times, times, 10, 0, true, true
            )
        )
        assertNull(
            RamadanLogic.nextBerbukaReminder(
                dayStart, times, times, false, false
            )
        )
    }

    @Test
    fun qadhaPuasaBerkurangSaatDitandai() {
        assertEquals(
            4, RamadanLogic.adjustedQadhaDebt(
                5, RamadanLogic.FAST_KOSONG, RamadanLogic.FAST_QADHA
            )
        )
        assertEquals(
            6, RamadanLogic.adjustedQadhaDebt(
                5, RamadanLogic.FAST_QADHA, RamadanLogic.FAST_PUASA
            )
        )
        assertEquals(
            5, RamadanLogic.adjustedQadhaDebt(
                5, RamadanLogic.FAST_QADHA, RamadanLogic.FAST_QADHA
            )
        )
        assertEquals(
            0, RamadanLogic.adjustedQadhaDebt(
                0, RamadanLogic.FAST_KOSONG, RamadanLogic.FAST_QADHA
            )
        )
    }

    @Test
    fun makkahIsya120SaatRamadhan90DiLuar() {
        val ramadan = CalcLogic.params("makkah", 20.0, 18.0, 1, emptyMap(), ramadanActive = true)
        val normal = CalcLogic.params("makkah", 20.0, 18.0, 1, emptyMap(), ramadanActive = false)
        assertEquals(120, ramadan.ishaAfterMaghribMin)
        assertEquals(90, normal.ishaAfterMaghribMin)
        assertTrue(
            CalcLogic.methodLabel("makkah", 20.0, 18.0, 1, ramadanActive = true)
                .contains("120")
        )
    }

    @Test
    fun zakatPenghasilanContohAplikasi() {
        // Contoh yang ditampilkan aplikasi: Rp10.000.000/bulan,
        // emas Rp1.000.000/gram -> nisab tahunan Rp85.000.000,
        // zakat bulanan Rp250.000.
        val monthly = ZakatLogic.incomeZakat(10_000_000.0, 1_000_000.0, true)
        assertTrue(monthly.wajib)
        assertEquals(250_000.0, monthly.due, 0.001)
        assertEquals(85_000_000.0 / 12, monthly.nisab, 0.001)
        val yearly = ZakatLogic.incomeZakat(10_000_000.0, 1_000_000.0, false)
        assertTrue(yearly.wajib)
        assertEquals(3_000_000.0, yearly.due, 0.001)
        // Di bawah nisab: belum wajib.
        val below = ZakatLogic.incomeZakat(5_000_000.0, 1_000_000.0, true)
        assertFalse(below.wajib)
        assertEquals(0.0, below.due, 0.001)
    }

    @Test
    fun zakatTabunganContohAplikasi() {
        // Contoh aplikasi: harta Rp100.000.000, haul tercapai -> Rp2.500.000.
        val due = ZakatLogic.wealthZakat(100_000_000.0, 1_000_000.0, true)
        assertTrue(due.wajib)
        assertEquals(85_000_000.0, due.nisab, 0.001)
        assertEquals(2_500_000.0, due.due, 0.001)
        assertFalse(
            ZakatLogic.wealthZakat(100_000_000.0, 1_000_000.0, false).wajib
        )
        assertFalse(
            ZakatLogic.wealthZakat(50_000_000.0, 1_000_000.0, true).wajib
        )
    }

    @Test
    fun zakatFitrahContohAplikasi() {
        // Contoh aplikasi: 4 jiwa x 2,5 kg = 10 kg; beras Rp15.000 -> Rp150.000.
        assertEquals(10.0, ZakatLogic.fitrahRiceKg(4), 0.001)
        assertEquals(150_000.0, ZakatLogic.fitrahMoney(4, 15_000.0), 0.001)
    }

    @Test
    fun formatRupiahRapi() {
        assertEquals("Rp250.000", ZakatLogic.formatRupiah(250_000.0))
        assertEquals("Rp85.000.000", ZakatLogic.formatRupiah(85_000_000.0))
        assertEquals("Rp0", ZakatLogic.formatRupiah(0.0))
        assertEquals("Rp7.083.333", ZakatLogic.formatRupiah(85_000_000.0 / 12))
    }

    @Test
    fun pengingatZakatHijriahBerikutnya() {
        val now = outsideDay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val next = ZakatLogic.nextReminderMillis(now, 9, 1)
        val date = java.time.Instant.ofEpochMilli(next)
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val hijri = BelajarLogic.hijriOf(date)
        assertEquals(9, hijri.month)
        assertEquals(1, hijri.day)
        assertTrue(next > now)
        // Tanggal 30 pada bulan 29 hari dipotong ke hari terakhir.
        val clamped = ZakatLogic.nextReminderMillis(now, 2, 30)
        val clampedDate = java.time.Instant.ofEpochMilli(clamped)
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val clampedHijri = BelajarLogic.hijriOf(clampedDate)
        assertEquals(2, clampedHijri.month)
        assertTrue(clampedHijri.day in 29..30)
    }

    @Test
    fun migrasiV5MenambahTabelRamadhan() {
        assertEquals(5, StoreSchema.DB_VERSION)
        val migration = StoreSchema.migrationSql(4, 5)
        assertTrue(migration.any { it.contains("ramadan_log") })
        assertTrue(migration.any { it.contains("ramadan_qadha") })
        assertTrue(migration.none { it.contains("DROP", ignoreCase = true) })
        assertTrue(
            StoreSchema.createAllSql().any { it.contains("ramadan_log") }
        )
    }

    @Test
    fun cadanganMemuatDataRamadhan() {
        assertTrue(BackupLogic.TABLE_COLUMNS.containsKey("ramadan_log"))
        assertTrue(BackupLogic.TABLE_COLUMNS.containsKey("ramadan_qadha"))
    }
}
