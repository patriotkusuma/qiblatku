package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v2.1.4: pilihan qari murottal termasuk irama jiharkah. */
class V214ReciterTest {

    @Test
    fun qariLamaTetapDanBaruLengkap() {
        val ids = MurottalLogic.RECITERS.map { it.id }
        // Enam qari v2.1.4 tetap di urutan depan (v2.2.1
        // menambah jadi 20 di belakangnya).
        assertEquals(
            listOf("alafasy", "husary", "ghamdi", "sudais",
                "minshawi", "maher"),
            ids.take(6)
        )
        assertEquals(ids.size, ids.toSet().size)
        for (reciter in MurottalLogic.RECITERS) {
            assertTrue(reciter.code.endsWith("/r1"))
            assertTrue(reciter.audioBase.startsWith("https://server"))
            assertTrue(reciter.audioBase.endsWith("/"))
            assertTrue(reciter.keterangan.contains("Tempo"))
        }
    }

    @Test
    fun jiharkahHanyaYangTerverifikasi() {
        val jiharkah = MurottalLogic.RECITERS
            .filter { it.irama == "jiharkah" }
        assertEquals(listOf("ghamdi"), jiharkah.map { it.id })
        assertTrue(jiharkah.single().keterangan
            .contains("Irama jiharkah"))
        // Qari lain tidak dilabeli irama tebakan.
        for (reciter in MurottalLogic.RECITERS) {
            if (reciter.id != "ghamdi") assertNull(reciter.irama)
        }
    }

    @Test
    fun pilihanTersimpanDanCadanganAman() {
        assertEquals("ghamdi", MurottalLogic.reciter("ghamdi").id)
        assertEquals("maher", MurottalLogic.reciter("maher").id)
        assertEquals("alafasy", MurottalLogic.reciter(null).id)
        assertEquals("alafasy", MurottalLogic.reciter("tidak-ada").id)
        // Preset anak tetap jujur qari dewasa Al-Husary.
        assertEquals("husary", MurottalLogic.KidsPreset.RECITER_ID)
        assertTrue(MurottalLogic.KidsPreset.DESC
            .contains("bukan suara anak"))
    }

    @Test
    fun urlAudioDanWaktuPerQari() {
        for (reciter in MurottalLogic.RECITERS) {
            assertEquals(
                reciter.audioBase + "112.mp3",
                MurottalLogic.surahAudioUrl(reciter, 112)
            )
            assertTrue(MurottalLogic.ayahTimingsUrl(reciter, 112)
                .contains("/recitations/${reciter.code}/surahs/112/"))
            assertTrue(MurottalLogic.wordTimingsUrl(reciter, 112)
                .endsWith("/word-timings"))
        }
    }

    @Test
    fun unduhanPerQariTidakTercampur() {
        val names = MurottalLogic.RECITERS.flatMap { reciter ->
            listOf(
                MurottalLogic.downloadFileName(reciter, 112),
                MurottalLogic.timingsFileName(reciter, 112),
                MurottalLogic.wordTimingsFileName(reciter, 112)
            )
        }
        assertEquals(names.size, names.toSet().size)
        assertNotEquals(
            MurottalLogic.downloadFileName(
                MurottalLogic.reciter("ghamdi"), 112),
            MurottalLogic.downloadFileName(
                MurottalLogic.reciter("alafasy"), 112)
        )
    }
}
