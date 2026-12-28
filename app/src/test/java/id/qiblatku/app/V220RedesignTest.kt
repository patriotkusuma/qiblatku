package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Test

/** v2.2: redesign layar baca tidak menumpuk dan widget tidak kosong. */
class V220RedesignTest {

    @Test
    fun labelBilahMurottalBahasaAwam() {
        assertEquals(
            "Menyiapkan audio...",
            ReadingLayoutLogic.miniBarStateLabel(true, false, true, false)
        )
        assertEquals(
            "Sedang dibaca",
            ReadingLayoutLogic.miniBarStateLabel(true, true, false, false)
        )
        assertEquals(
            "Dijeda",
            ReadingLayoutLogic.miniBarStateLabel(true, false, false, true)
        )
        assertEquals(
            "Ketuk putar untuk mendengar",
            ReadingLayoutLogic.miniBarStateLabel(false, true, false, false)
        )
    }

    @Test
    fun ayatBilahMengikutiYangDiputar() {
        assertEquals(20, ReadingLayoutLogic.miniBarAyah(true, 20, 1))
        assertEquals(5, ReadingLayoutLogic.miniBarAyah(false, 20, 5))
        assertEquals(1, ReadingLayoutLogic.miniBarAyah(true, 0, 0))
    }

    @Test
    fun varianIlustrasiWidgetPerUkuran() {
        assertEquals(
            "pagi_kecil",
            ReadingLayoutLogic.widgetArtVariant("pagi", false, true)
        )
        assertEquals(
            "sore_lebar",
            ReadingLayoutLogic.widgetArtVariant("sore", false, false)
        )
        assertEquals(
            "ramadan_kecil",
            ReadingLayoutLogic.widgetArtVariant("malam", true, true)
        )
        assertEquals(
            "malam_lebar",
            ReadingLayoutLogic.widgetArtVariant("tidak dikenal", false, false)
        )
    }
}
