package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji v1.1 (stabilisasi) dan v1.2 (murottal). */
class V11V12LogicTest {

    // ---- v1.1 panduan baterai per merek ----

    @Test
    fun batteryGuidePicksBrandSteps() {
        assertEquals("Samsung", V11Logic.batteryGuide("samsung", "samsung").brandLabel)
        assertEquals(
            "Xiaomi / Redmi / POCO",
            V11Logic.batteryGuide("Xiaomi", "Redmi").brandLabel
        )
        assertEquals(
            "Oppo / Realme / OnePlus",
            V11Logic.batteryGuide("OPPO", "realme").brandLabel
        )
        assertEquals("Vivo / iQOO", V11Logic.batteryGuide("vivo", "vivo").brandLabel)
        assertEquals(
            "Infinix / Tecno / itel",
            V11Logic.batteryGuide("Infinix", "Infinix").brandLabel
        )
        assertEquals(
            "Android lainnya",
            V11Logic.batteryGuide("Google", "Pixel").brandLabel
        )
        assertEquals(
            "Android lainnya",
            V11Logic.batteryGuide(null, null).brandLabel
        )
        // Setiap panduan punya langkah bahasa awam yang cukup.
        for (brand in listOf("samsung", "xiaomi", "oppo", "vivo", "infinix", "lain")) {
            val guide = V11Logic.batteryGuide(brand, brand)
            assertTrue(guide.steps.size >= 3)
            assertTrue(guide.steps.all { it.isNotBlank() })
        }
    }

    @Test
    fun permissionSummaryMissingLabels() {
        val ok = V11Logic.PermissionSummary(true, true, true, true)
        assertTrue(ok.allImportantOk())
        assertTrue(ok.missingLabels().isEmpty())

        val missing = V11Logic.PermissionSummary(false, false, false, false)
        assertFalse(missing.allImportantOk())
        assertEquals(4, missing.missingLabels().size)

        // Lokasi tidak wajib (manual/demo tetap jalan).
        val noGps = V11Logic.PermissionSummary(true, true, true, false)
        assertTrue(noGps.allImportantOk())
    }

    @Test
    fun diagnosticReportHasNoPrivateData() {
        val report = V11Logic.diagnosticReport(
            appVersion = "1.2.0",
            versionCode = 10,
            androidVersion = "14",
            sdkInt = 34,
            manufacturer = "Xiaomi",
            model = "Redmi Contoh",
            permissions = V11Logic.PermissionSummary(true, true, false, true),
            crashSummary = "Tidak ada catatan gangguan.",
            generatedAtLabel = "27 Desember 2026"
        )
        assertTrue(report.contains("Versi aplikasi: 1.2.0"))
        assertTrue(report.contains("Xiaomi Redmi Contoh"))
        assertTrue(report.contains("Bebas hemat baterai: tidak"))
        assertTrue(report.contains("tidak memuat lokasi"))
        // Tidak ada koordinat atau nama tempat dalam laporan.
        assertFalse(report.contains("-6."))
        assertFalse(report.contains("106."))
    }

    // ---- v1.2 antrean dan basmalah audio ----

    @Test
    fun basmalahHeaderQueueRules() {
        // Al-Baqarah: basmalah pembuka (0) lalu ayat 1..286.
        val baqarah = MurottalLogic.queue(2, 1)
        assertEquals(287, baqarah.size)
        assertTrue(baqarah.first().isBasmalahHeader)
        assertEquals(1, baqarah[1].ayah)
        assertEquals(286, baqarah.last().ayah)

        // Al-Fatihah: basmalah adalah ayat 1, tanpa item tambahan.
        val fatihah = MurottalLogic.queue(1, 1)
        assertEquals(7, fatihah.size)
        assertEquals(1, fatihah.first().ayah)

        // At-Taubah: tanpa basmalah pembuka.
        val taubah = MurottalLogic.queue(9, 1)
        assertEquals(129, taubah.size)
        assertEquals(1, taubah.first().ayah)

        // Mulai dari tengah surah: tidak ada basmalah pembuka.
        val middle = MurottalLogic.queue(2, 255, 257)
        assertEquals(listOf(255, 256, 257), middle.map { it.ayah })
    }

    @Test
    fun basmalahAudioFileIsFatihahAyahOne() {
        assertEquals("001001.mp3", MurottalLogic.ayahFileName(2, 0))
        assertEquals("002001.mp3", MurottalLogic.ayahFileName(2, 1))
        assertEquals("114006.mp3", MurottalLogic.ayahFileName(114, 6))
        // Berkas unduhan Al-Baqarah: basmalah + 286 ayat, tanpa ganda.
        val files = MurottalLogic.surahFiles(2)
        assertEquals(287, files.size)
        assertEquals(files.size, files.distinct().size)
        assertEquals(7, MurottalLogic.surahFiles(1).size)
        assertEquals(129, MurottalLogic.surahFiles(9).size)
    }

    @Test
    fun repeatRangePlayer() {
        val items = MurottalLogic.queue(112, 1, 2, includeBasmalahHeader = false)
        val player = MurottalLogic.RepeatPlayer(items, repeats = 3)
        val played = mutableListOf<Int>()
        var current = player.current
        while (current != null) {
            played.add(current.ayah)
            current = player.advance()
        }
        assertEquals(listOf(1, 2, 1, 2, 1, 2), played)
        assertNull(player.advance())

        // Tanpa batas: putaran terus bertambah.
        val endless = MurottalLogic.RepeatPlayer(items, repeats = 0)
        repeat(5) { endless.advance() }
        assertEquals(3, endless.round)

        // Mundur dan lompat.
        val p2 = MurottalLogic.RepeatPlayer(
            MurottalLogic.queue(36, 1, 5, includeBasmalahHeader = false), 1
        )
        p2.advance(); p2.advance()
        assertEquals(3, p2.current?.ayah)
        assertEquals(2, p2.previous()?.ayah)
        assertEquals(5, p2.jumpTo(36, 5)?.ayah)
    }

    @Test
    fun speedsAndLabels() {
        assertEquals(listOf(0.75f, 1.0f, 1.25f, 1.5f), MurottalLogic.SPEEDS)
        assertEquals("0,75x", MurottalLogic.speedLabel(0.75f))
        assertEquals("1x", MurottalLogic.speedLabel(1.0f))
        assertEquals("1,5x", MurottalLogic.speedLabel(1.5f))
        assertTrue(MurottalLogic.repeatLabel(0).contains("dihentikan"))
    }

    @Test
    fun downloadHelpers() {
        assertEquals("512 B", MurottalLogic.formatBytes(512))
        assertEquals("100 KB", MurottalLogic.formatBytes(100 * 1024))
        assertTrue(MurottalLogic.formatBytes(5 * 1024 * 1024).contains("MB"))
        assertEquals(50, MurottalLogic.progressPercent(5, 10))
        assertEquals(100, MurottalLogic.progressPercent(0, 0))
        assertTrue(MurottalLogic.isLargeDownload(21L * 1024 * 1024))
        assertFalse(MurottalLogic.isLargeDownload(1024))
        val estimate = MurottalLogic.estimateSurahBytes(112, 100_000)
        assertEquals(5 * 100_000L, estimate) // basmalah + 4 ayat
    }

    @Test
    fun mp3quranUrlsAndTimingsParsing() {
        val alafasy = MurottalLogic.reciter("alafasy")
        assertEquals(
            "https://server8.mp3quran.net/afs/036.mp3",
            MurottalLogic.surahAudioUrl(alafasy, 36)
        )
        assertTrue(
            MurottalLogic.ayahTimingsUrl(alafasy, 36)
                .contains("mishary-alafasy/r1/surahs/36/ayah-timings")
        )
        assertEquals("alafasy-036.mp3", MurottalLogic.downloadFileName(alafasy, 36))

        // Contoh nyata API MP3Quran Al-Ikhlash (diperiksa 27 Des 2026).
        val json = """{"data":{"surah":112,"complete":true,"ayahs":""" +
            """[[0,233,7110],[1,7200,9710],[2,10290,12310],""" +
            """[3,12960,15576],[4,16060,20610]]}}"""
        val timings = MurottalLogic.parseAyahTimings(json)
        assertEquals(5, timings.size)
        assertEquals(0, timings.first().ayah) // basmalah, bukan ayat
        assertEquals(0, MurottalLogic.ayahAtPosition(timings, 1000))
        assertEquals(2, MurottalLogic.ayahAtPosition(timings, 11000))
        assertEquals(4, MurottalLogic.ayahAtPosition(timings, 99999))
        assertNull(MurottalLogic.ayahAtPosition(timings, 100))
        assertEquals(7200L, MurottalLogic.timingFor(timings, 1)?.startMs)
        assertTrue(MurottalLogic.parseAyahTimings("rusak").isEmpty())
    }

    @Test
    fun repeatRangeDecision() {
        assertEquals("lanjut", MurottalLogic.repeatDecision(500, 1000, 1, 3))
        assertEquals("ulang", MurottalLogic.repeatDecision(1000, 1000, 1, 3))
        assertEquals("selesai", MurottalLogic.repeatDecision(1000, 1000, 3, 3))
        assertEquals("ulang", MurottalLogic.repeatDecision(5000, 1000, 99, 0))
    }

    @Test
    fun positionLabels() {
        assertTrue(
            MurottalLogic.positionLabel(MurottalLogic.QueueItem(2, 0))
                .contains("Basmalah pembuka")
        )
        assertTrue(
            MurottalLogic.positionLabel(MurottalLogic.QueueItem(36, 1))
                .contains("Ayat 1 dari 83")
        )
    }

    // ---- Regresi bug v1.2.0: ketuk ayat kembali ke atas / tidak
    // mulai tepat di ayat yang diketuk ----

    @Test
    fun seekTargetStartsExactlyAtTappedAyah() {
        // Al-Kahf contoh: basmalah 0, ayat 1..12 berurutan.
        val timings = mutableListOf(MurottalLogic.AyahTiming(0, 200, 6000))
        for (ayah in 1..12) {
            timings.add(
                MurottalLogic.AyahTiming(
                    ayah, 6000L + (ayah - 1) * 10000L, 6000L + ayah * 10000L
                )
            )
        }
        // Ketuk ayat 10: seek tepat ke awal ayat 10, bukan awal surah.
        assertEquals(96000L, MurottalLogic.seekTargetMs(timings, 18, 10))
        // Ketuk ayat 1 surah berkepala basmalah: mulai basmalah pembuka.
        assertEquals(200L, MurottalLogic.seekTargetMs(timings, 18, 1))
        // Al-Fatihah: basmalah adalah ayat 1, seek ke ayat 1 itu.
        val fatihah = listOf(
            MurottalLogic.AyahTiming(1, 500, 6000),
            MurottalLogic.AyahTiming(2, 6500, 11000)
        )
        assertEquals(500L, MurottalLogic.seekTargetMs(fatihah, 1, 1))
        assertEquals(6500L, MurottalLogic.seekTargetMs(fatihah, 1, 2))
        // At-Taubah tanpa basmalah: ayat 1 langsung ayat 1.
        val taubah = listOf(MurottalLogic.AyahTiming(1, 300, 9000))
        assertEquals(300L, MurottalLogic.seekTargetMs(taubah, 9, 1))
        // Data waktu ayat tidak ada: null, pemutar tidak boleh
        // diam-diam mulai dari awal surah.
        assertNull(MurottalLogic.seekTargetMs(timings, 18, 50))
        assertNull(MurottalLogic.seekTargetMs(emptyList(), 18, 10))
    }

    @Test
    fun stalePositionDuringSeekIsIgnored() {
        // Selama seek ke 96 detik berjalan, posisi lama 0 tidak
        // boleh mengembalikan ayat aktif ke basmalah/ayat 1.
        assertFalse(MurottalLogic.shouldAcceptPosition(96000L, 0L))
        assertFalse(MurottalLogic.shouldAcceptPosition(96000L, 5000L))
        assertTrue(MurottalLogic.shouldAcceptPosition(96000L, 96000L))
        assertTrue(MurottalLogic.shouldAcceptPosition(96000L, 95100L))
        assertTrue(MurottalLogic.shouldAcceptPosition(null, 0L))
    }

    @Test
    fun scrollPositionKeptWhenAyahCardVisible() {
        // Kartu ayat yang diketuk terlihat: jangan gulir sama sekali.
        assertNull(
            MurottalLogic.scrollTargetForCard(
                cardTop = 1400, cardBottom = 1750, scrollY = 1200,
                viewportHeight = 900, topMargin = 90, bottomMargin = 120
            )
        )
        // Ayat berikutnya di bawah pandangan: gulir seperlunya saja.
        assertEquals(
            1910,
            MurottalLogic.scrollTargetForCard(
                cardTop = 2000, cardBottom = 2350, scrollY = 1200,
                viewportHeight = 900, topMargin = 90, bottomMargin = 120
            )
        )
        // Ayat sebelumnya di atas pandangan (tombol sebelumnya).
        assertEquals(
            410,
            MurottalLogic.scrollTargetForCard(
                cardTop = 500, cardBottom = 850, scrollY = 1200,
                viewportHeight = 900, topMargin = 90, bottomMargin = 120
            )
        )
        assertNull(
            MurottalLogic.scrollTargetForCard(0, 100, 0, 0, 90, 120)
        )
    }
}
