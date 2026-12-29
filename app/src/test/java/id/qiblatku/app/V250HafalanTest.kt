package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** Hafalan dan murajaah SRS (v2.5.0). */
class V250HafalanTest {

    private val hariIni: LocalDate = LocalDate.of(2026, 12, 29)

    private fun stateAlIkhlas(): HafalanLogic.State =
        HafalanLogic.tambahTarget(
            HafalanLogic.kosong(), 112, 1, 4, hariIni
        )

    @Test
    fun targetSurahDanRentangTersimpan() {
        val state = stateAlIkhlas()
        assertEquals(1, state.targets.size)
        assertEquals(4, state.targets[0].jumlahAyat)
        assertEquals(4, state.ayat.size)
        // Target baru langsung masuk murajaah hari ini.
        assertEquals(4, HafalanLogic.murajaahHariIni(state, hariIni).size)

        // Rentang dibalik dan melebihi jumlah ayat dipotong aman.
        val rentang = HafalanLogic.tambahTarget(
            HafalanLogic.kosong(), 36, 5, 1, hariIni
        )
        assertEquals(1, rentang.targets[0].dari)
        assertEquals(5, rentang.targets[0].sampai)
        val lewat = HafalanLogic.tambahTarget(
            HafalanLogic.kosong(), 112, 1, 99, hariIni
        )
        assertEquals(4, lewat.targets[0].sampai)

        // Target persis sama tidak digandakan.
        val ganda = HafalanLogic.tambahTarget(state, 112, 1, 4, hariIni)
        assertEquals(1, ganda.targets.size)
    }

    @Test
    fun lancarIntervalNaik3571430() {
        var state = stateAlIkhlas()
        val jeda = mutableListOf<Long>()
        var hari = hariIni
        repeat(5) {
            state = HafalanLogic.nilai(
                state, 112, 1, HafalanLogic.Penilaian.LANCAR, hari
            )
            val ayat = state.ayat[112 to 1]!!
            jeda += ayat.jatuhTempoEpochDay - hari.toEpochDay()
            hari = LocalDate.ofEpochDay(ayat.jatuhTempoEpochDay)
        }
        assertEquals(listOf(3L, 7L, 14L, 30L, 30L), jeda)
    }

    @Test
    fun raguBesokDanUlangHariIni() {
        var state = stateAlIkhlas()
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.LANCAR, hariIni
        )
        state = HafalanLogic.nilai(
            state, 112, 2, HafalanLogic.Penilaian.RAGU, hariIni
        )
        state = HafalanLogic.nilai(
            state, 112, 3, HafalanLogic.Penilaian.ULANG, hariIni
        )
        assertEquals(
            hariIni.toEpochDay() + 1,
            state.ayat[112 to 2]!!.jatuhTempoEpochDay
        )
        assertEquals(
            hariIni.toEpochDay(),
            state.ayat[112 to 3]!!.jatuhTempoEpochDay
        )
        // Ayat lancar keluar dari daftar hari ini; ragu dan ulang
        // (besok/hari ini) sesuai jadwalnya.
        val due = HafalanLogic.murajaahHariIni(state, hariIni)
            .map { it.ayah }
        assertEquals(listOf(3, 4), due)
        val dueBesok = HafalanLogic.murajaahHariIni(
            state, hariIni.plusDays(1)
        ).map { it.ayah }
        assertEquals(listOf(2, 3, 4), dueBesok)
        assertEquals(
            "murajaah lagi besok",
            HafalanLogic.labelJatuhTempo(
                hariIni.toEpochDay() + 1, hariIni
            )
        )
    }

    @Test
    fun raguMenurunkanTahapUlangMengaturUlang() {
        var state = stateAlIkhlas()
        // Dua kali lancar: tahap 2 (jeda berikutnya 14 hari).
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.LANCAR, hariIni
        )
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.LANCAR,
            hariIni.plusDays(3)
        )
        assertEquals(2, state.ayat[112 to 1]!!.tahap)
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.RAGU,
            hariIni.plusDays(10)
        )
        assertEquals(1, state.ayat[112 to 1]!!.tahap)
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.ULANG,
            hariIni.plusDays(11)
        )
        assertEquals(0, state.ayat[112 to 1]!!.tahap)
    }

    @Test
    fun kemajuanPerSurahDanRuntunan() {
        var state = stateAlIkhlas()
        state = HafalanLogic.tambahTarget(state, 1, 1, 7, hariIni)
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.LANCAR, hariIni
        )
        state = HafalanLogic.nilai(
            state, 112, 2, HafalanLogic.Penilaian.LANCAR, hariIni
        )
        state = HafalanLogic.nilai(
            state, 112, 3, HafalanLogic.Penilaian.RAGU, hariIni
        )
        val kemajuan = HafalanLogic.kemajuanPerSurah(state)
        assertEquals(listOf(1, 112), kemajuan.map { it.surah })
        val ikhlas = kemajuan.first { it.surah == 112 }
        assertEquals(4, ikhlas.totalAyat)
        assertEquals(2, ikhlas.lancar)
        assertEquals(3, ikhlas.sudahDinilai)
        assertEquals(50, ikhlas.persenLancar)

        // Runtunan: latihan tiga hari berturut-turut termasuk hari ini.
        var runtun = HafalanLogic.kosong()
        runtun = HafalanLogic.tambahTarget(runtun, 112, 1, 4, hariIni)
        for (mundur in listOf(2L, 1L, 0L)) {
            runtun = HafalanLogic.nilai(
                runtun, 112, 1, HafalanLogic.Penilaian.RAGU,
                hariIni.minusDays(mundur)
            )
        }
        assertEquals(3, HafalanLogic.runtunanHari(runtun, hariIni))
        // Hari ini belum latihan: runtunan kemarin tetap dihitung.
        assertEquals(
            3, HafalanLogic.runtunanHari(runtun, hariIni.plusDays(1))
        )
        // Lewat dua hari tanpa latihan: runtunan putus.
        assertEquals(
            0, HafalanLogic.runtunanHari(runtun, hariIni.plusDays(2))
        )
    }

    @Test
    fun hapusTargetMembersihkanAyatYatim() {
        var state = stateAlIkhlas()
        state = HafalanLogic.tambahTarget(state, 112, 1, 2, hariIni)
        val idUtama = state.targets.first { it.sampai == 4 }.id
        state = HafalanLogic.hapusTarget(state, idUtama)
        assertEquals(1, state.targets.size)
        assertEquals(2, state.ayat.size)
    }

    @Test
    fun petunjukKataAwalTidakMengubahAyat() {
        val ayat = "قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        assertEquals("قُلْ …", HafalanLogic.petunjukKataAwal(ayat))
        assertEquals("", HafalanLogic.petunjukKataAwal("  "))
    }

    @Test
    fun encodeDecodePulangPergiDanRusakAman() {
        var state = stateAlIkhlas()
        state = HafalanLogic.nilai(
            state, 112, 1, HafalanLogic.Penilaian.LANCAR, hariIni
        ).copy(pengingatAktif = true, menitPengingat = 20 * 60)
        val pulih = HafalanLogic.decode(HafalanLogic.encode(state))
        assertEquals(state.targets, pulih.targets)
        assertEquals(state.ayat, pulih.ayat)
        assertEquals(state.hariLatihan, pulih.hariLatihan)
        assertTrue(pulih.pengingatAktif)
        assertEquals(20 * 60, pulih.menitPengingat)

        // Data rusak/kosong tidak melempar dan tidak mengarang data.
        assertEquals(
            HafalanLogic.kosong(), HafalanLogic.decode(null)
        )
        assertEquals(
            HafalanLogic.kosong(), HafalanLogic.decode("")
        )
        val rusak = HafalanLogic.decode(
            "v1\nT|rusak|999|1|2|0\nA|112|99|0|0|-1|-\nbaris aneh"
        )
        assertTrue(rusak.targets.isEmpty())
        assertTrue(rusak.ayat.isEmpty())
    }

    @Test
    fun pengingatBerikutnyaSelaluKeDepan() {
        val zone = ZoneId.of("Asia/Jakarta")
        val pagi = hariIni.atTime(6, 0).atZone(zone)
            .toInstant().toEpochMilli()
        val berikut = HafalanLogic.pengingatBerikutnyaMillis(
            pagi, HafalanLogic.MENIT_PENGINGAT_BAWAAN, zone
        )
        assertTrue(berikut > pagi)
        assertTrue(berikut - pagi <= 24 * 60 * 60 * 1000L)
        val jam = java.time.Instant.ofEpochMilli(berikut)
            .atZone(zone).toLocalTime()
        assertEquals(19, jam.hour)
        assertEquals(30, jam.minute)
        assertEquals("19.30", HafalanLogic.labelJamPengingat(1170))
        assertEquals("05.00", HafalanLogic.labelJamPengingat(300))
    }

    @Test
    fun teksPengingatMenyemangatiTanpaKlaimKoreksi() {
        val (judul, isi) = HafalanLogic.teksPengingat(3)
        assertTrue(judul.isNotBlank())
        assertTrue(isi.contains("3 ayat"))
        assertFalse(isi.contains("AI"))
        assertNull(
            HafalanLogic.jatuhTempoBerikutnya(
                HafalanLogic.kosong(), hariIni
            )
        )
    }
}
