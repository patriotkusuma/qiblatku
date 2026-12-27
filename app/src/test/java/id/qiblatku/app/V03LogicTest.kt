package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * Unit test logika v0.3: do'a harian, dzikir, migrasi skema database,
 * jadwal bulanan, pencarian catatan, dan ilustrasi widget.
 */
class V03LogicTest {

    // ---------------- Do'a harian ----------------

    @Test
    fun duaDataLengkapDanBersumber() {
        assertTrue("minimal 24 do'a", DuaData.ALL.size >= 24)
        assertEquals(
            "id do'a unik",
            DuaData.ALL.size, DuaData.ALL.map { it.id }.toSet().size
        )
        for (dua in DuaData.ALL) {
            assertTrue(dua.title, dua.arabic.isNotBlank())
            assertTrue(dua.title, dua.transliteration.isNotBlank())
            assertTrue(dua.title, dua.translation.isNotBlank())
            assertTrue(dua.title, dua.source.isNotBlank())
            assertTrue(
                "kategori dikenal: ${dua.title}",
                dua.category in DuaData.CATEGORIES
            )
        }
        // Setiap kategori isi (selain Semua/Favorit) punya do'a.
        for (cat in DuaData.CATEGORIES.drop(2)) {
            assertTrue(cat, DuaData.search("", cat).isNotEmpty())
        }
    }

    @Test
    fun pencarianDoa() {
        // Judul, tidak peka huruf besar/kecil.
        assertTrue(DuaData.search("KURSI", "Semua").any { it.id == "ayat-kursi" })
        // Isi terjemahan.
        assertTrue(
            DuaData.search("kebaikan di dunia", "Semua")
                .any { it.id == "rabbana-atina" }
        )
        // Transliterasi tanpa apostrof.
        assertTrue(
            DuaData.search("astaghfirullah", "Semua")
                .any { it.id == "antas-salam" }
        )
        // Rujukan.
        assertTrue(
            DuaData.search("Al-Baqarah: 255", "Semua")
                .any { it.id == "ayat-kursi" }
        )
        // Kategori membatasi hasil.
        assertTrue(
            DuaData.search("masjid", "Makan & Minum")
                .none { it.id == "masuk-masjid" }
        )
        assertTrue(DuaData.search("xyz-tidak-ada", "Semua").isEmpty())
    }

    @Test
    fun favoritDoa() {
        val favorites = setOf("ayat-kursi", "rabbana-atina")
        val result = DuaData.search("", "Favorit", favorites)
        assertEquals(favorites, result.map { it.id }.toSet())
        assertTrue(DuaData.search("", "Favorit", emptySet()).isEmpty())
        // Pencarian tetap bekerja di dalam favorit.
        assertEquals(
            listOf("ayat-kursi"),
            DuaData.search("kursi", "Favorit", favorites).map { it.id }
        )
    }

    // ---------------- Dzikir ----------------

    @Test
    fun sesiDzikirTargetDanPutaran() {
        var session = DzikirLogic.Session("subhanallah", 33)
        repeat(32) { session = session.tap() }
        assertEquals(32, session.count)
        assertFalse(session.isComplete)
        assertEquals(1, session.remaining)
        session = session.tap()
        assertTrue(session.isComplete)
        // Ketukan berlebih tidak melewati target.
        assertEquals(33, session.tap().count)
        // Putaran berikutnya.
        session = session.nextRound()
        assertEquals(0, session.count)
        assertEquals(1, session.rounds)
        // Kurang satu tidak di bawah nol.
        assertEquals(0, session.decrement().count)
        session = session.tap().tap().decrement()
        assertEquals(1, session.count)
        assertEquals(0, session.reset().count)
    }

    @Test
    fun targetKustomDibatasiWajar() {
        assertEquals(1, DzikirLogic.sanitizeTarget(0))
        assertEquals(1, DzikirLogic.sanitizeTarget(-50))
        assertEquals(500, DzikirLogic.sanitizeTarget(500))
        assertEquals(100_000, DzikirLogic.sanitizeTarget(999_999))
    }

    @Test
    fun rangkaianSetelahSholat() {
        var state = DzikirLogic.SequenceState()
        assertEquals("subhanallah" to 33, state.current)
        repeat(33) { state = state.tap() }
        assertEquals("alhamdulillah" to 33, state.current)
        assertEquals(0, state.count)
        repeat(33) { state = state.tap() }
        assertEquals("allahu-akbar" to 33, state.current)
        repeat(33) { state = state.tap() }
        assertEquals("la-ilaha-illallah" to 1, state.current)
        state = state.tap()
        assertTrue(state.isDone)
        // Ketukan setelah selesai tidak mengubah apa-apa.
        assertEquals(state, state.tap())
        // Kurang satu dari selesai kembali ke langkah terakhir.
        val back = state.decrement()
        assertFalse(back.isDone)
        assertEquals(3, back.stepIndex)
        assertEquals(0, back.count)
        // Kurang satu menyeberang langkah sebelumnya.
        var early = DzikirLogic.SequenceState(stepIndex = 1, count = 0)
        early = early.decrement()
        assertEquals(0, early.stepIndex)
        assertEquals(32, early.count)
    }

    @Test
    fun presetDzikirLengkap() {
        assertTrue(DzikirLogic.PRESETS.size >= 6)
        for (preset in DzikirLogic.PRESETS) {
            assertTrue(preset.title, preset.arabic.isNotBlank())
            assertTrue(preset.title, preset.meaning.isNotBlank())
            assertTrue(preset.title, preset.source.isNotBlank())
            assertTrue(preset.defaultTarget > 0)
        }
        for ((id, _) in DzikirLogic.AFTER_PRAYER_SEQUENCE) {
            assertEquals(id, DzikirLogic.preset(id).id)
        }
    }

    // ---------------- Migrasi skema ----------------

    @Test
    fun migrasiV1KeV2HanyaMenambahTabel() {
        val steps = StoreSchema.migrationSql(1, 2)
        assertTrue(steps.isNotEmpty())
        val joined = steps.joinToString(" ").uppercase()
        assertFalse("tidak boleh DROP", joined.contains("DROP"))
        assertFalse("tidak boleh DELETE", joined.contains("DELETE"))
        assertFalse(
            "tidak menyentuh tabel tracker lama",
            joined.contains("PRAYER_LOG") || joined.contains("QADHA_DEBT")
        )
        for (table in listOf(
            "NOTES", "DUA_FAVORITE", "DUA_RECENT", "DZIKIR_HISTORY"
        )) {
            assertTrue(table, joined.contains("CREATE TABLE IF NOT EXISTS $table"))
        }
        assertTrue(StoreSchema.DB_VERSION >= 2) // naik ke v3 di v0.4
        // Instalasi baru membuat semua tabel.
        val createAll = StoreSchema.createAllSql().joinToString(" ").uppercase()
        for (table in listOf(
            "PRAYER_LOG", "QADHA_DEBT", "NOTES", "DUA_FAVORITE",
            "DUA_RECENT", "DZIKIR_HISTORY"
        )) {
            assertTrue(table, createAll.contains(table))
        }
        // Sudah versi terkini: tidak ada langkah.
        assertTrue(StoreSchema.migrationSql(2, 2).isEmpty())
        assertTrue(StoreSchema.migrationSql(3, 3).isEmpty())
    }

    // ---------------- Jadwal bulanan ----------------

    @Test
    fun jadwalBulananSamaDenganHarian() {
        // Fungsi perhitungan contoh yang deterministik per tanggal.
        fun fakeTimes(date: LocalDate): IntArray {
            val base = 240 + date.dayOfMonth
            return intArrayOf(base, base + 80, 720, 930, 1090, 1170)
        }
        val month = YearMonth.of(2026, 12)
        val rows = V03Logic.monthSchedule(month, ::fakeTimes)
        assertEquals(31, rows.size)
        for (row in rows) {
            assertTrue(
                "tanggal ${row.date}",
                row.times.contentEquals(fakeTimes(row.date))
            )
        }
        // Februari tahun kabisat.
        assertEquals(
            29,
            V03Logic.monthSchedule(YearMonth.of(2028, 2), ::fakeTimes).size
        )
    }

    @Test
    fun teksJadwalBulanan() {
        val month = YearMonth.of(2026, 12)
        val rows = V03Logic.monthSchedule(month) {
            intArrayOf(256, 336, 716, 923, 1090, 1167)
        }
        val text = V03Logic.monthScheduleText(
            month, "Ciledug, Kota Tangerang", rows
        )
        assertTrue(text.contains("Jadwal Sholat Desember 2026"))
        assertTrue(text.contains("Ciledug, Kota Tangerang"))
        assertTrue(text.contains("Kemenag"))
        assertTrue(text.contains("04:16"))
        assertTrue(text.contains("19:27"))
        // 31 baris tanggal + 5 baris kepala.
        assertEquals(36, text.lines().size)
    }

    // ---------------- Catatan & widget ----------------

    @Test
    fun pencarianCatatan() {
        val notes = listOf(
            Note(1, "Target hafalan", "Juz 30 selesai", false, 1L, 2L),
            Note(2, "Kajian Jumat", "Tema sabar", true, 3L, 4L),
            Note(3, "", "Belanja untuk sedekah", false, 5L, 6L)
        )
        assertEquals(3, V03Logic.searchNotes(notes, "").size)
        assertEquals(
            listOf(1L),
            V03Logic.searchNotes(notes, "HAFALAN").map { it.id }
        )
        assertEquals(
            listOf(2L),
            V03Logic.searchNotes(notes, "sabar").map { it.id }
        )
        assertTrue(V03Logic.searchNotes(notes, "tidak-ada").isEmpty())
    }

    @Test
    fun ilustrasiWidgetMenurutWaktu() {
        // Periode dari jadwal: Subuh 04:16, Dzuhur 11:56, Ashar 15:23,
        // Maghrib 18:10 (menit sejak tengah malam).
        fun periodAt(hour: Int, minute: Int): String =
            V03Logic.widgetArtKey(
                ScheduleLogic.timeOfDayPeriod(
                    hour * 60 + minute, 256, 716, 923, 1090
                )
            )
        assertEquals("malam", periodAt(3, 0))   // sebelum Subuh
        assertEquals("pagi", periodAt(6, 0))    // Subuh-Dzuhur
        assertEquals("siang", periodAt(13, 0))  // Dzuhur-Ashar
        assertEquals("sore", periodAt(16, 30))  // Ashar-Maghrib
        assertEquals("malam", periodAt(20, 0))  // setelah Maghrib
        assertEquals("malam", V03Logic.widgetArtKey("tidak-dikenal"))
    }
}
