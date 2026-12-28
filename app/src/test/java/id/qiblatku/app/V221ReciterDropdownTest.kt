package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v2.2.1: 20 qari, dropdown ringkas dengan cari nama. */
class V221ReciterDropdownTest {

    @Test
    fun duaPuluhQariUnikLengkap() {
        val ids = MurottalLogic.RECITERS.map { it.id }
        assertEquals(20, ids.size)
        assertEquals(20, ids.toSet().size)
        assertEquals(20, MurottalLogic.RECITERS
            .map { it.code }.toSet().size)
        for (reciter in MurottalLogic.RECITERS) {
            assertTrue(reciter.displayName.isNotBlank())
            assertTrue(reciter.code.endsWith("/r1"))
            assertTrue(reciter.audioBase
                .startsWith("https://server"))
            assertTrue(reciter.keterangan.contains("Tempo"))
        }
    }

    @Test
    fun cariDropdownKetemu() {
        assertEquals(20, MurottalLogic.searchReciters("").size)
        assertEquals(listOf("ghamdi"),
            MurottalLogic.searchReciters("jiharkah").map { it.id })
        assertEquals(listOf("ghamdi"),
            MurottalLogic.searchReciters("GHAMIDI").map { it.id })
        assertTrue(MurottalLogic.searchReciters("abdullah")
            .map { it.id }
            .containsAll(listOf("juhani", "basfar")))
        assertTrue(MurottalLogic.searchReciters("pelan")
            .map { it.id }.contains("husary"))
        assertTrue(MurottalLogic.searchReciters("tidakada")
            .isEmpty())
    }

    @Test
    fun pilihanBaruTersimpan() {
        for (id in listOf("shatri", "qatami", "tablawi")) {
            assertEquals(id, MurottalLogic.reciter(id).id)
        }
        assertEquals("husary", MurottalLogic.KidsPreset.RECITER_ID)
    }
}
