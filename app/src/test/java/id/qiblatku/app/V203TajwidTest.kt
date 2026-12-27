package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test v2.0.3: perluasan materi tajwid dan perbaikan bug
 * tombol dengar contoh yang terlempar ke layar Al-Qur'an.
 */
class V203TajwidTest {

    @Test
    fun idPelajaranLamaTidakBerubahAgarKemajuanTerbaca() {
        val ids = TajwidData.LESSONS.map { it.id }.toSet()
        val lama = setOf(
            "pengantar", "makhraj", "nun-sakinah", "mim-sakinah",
            "mad", "qalqalah-tafkhim", "waqaf", "latihan-talaqqi"
        )
        assertTrue(ids.containsAll(lama))
        assertEquals(21, TajwidData.LESSONS.size)
    }

    @Test
    fun pelajaranBaruYangKurangSudahAda() {
        val ids = TajwidData.LESSONS.map { it.id }.toSet()
        val baru = setOf(
            "sifat-huruf", "idgham", "hamzah-washal-lam",
            "mad-cabang", "qalqalah", "tafkhim-tarqiq",
            "lam-jalalah", "ra", "tanda-mushaf", "waqaf-ibtida",
            "bacaan-khusus-hafs", "latihan-baca", "glosarium"
        )
        assertTrue(ids.containsAll(baru))
    }

    @Test
    fun setiapPelajaranPunyaTahapDanSumber() {
        for (lesson in TajwidData.LESSONS) {
            assertTrue(lesson.id, lesson.stage in 1..4)
            assertTrue(lesson.id, lesson.source.isNotBlank())
            assertTrue(lesson.id, lesson.sourceEn.isNotBlank())
            assertTrue(lesson.id, lesson.examples.size >= 2)
            for (example in lesson.examples) {
                assertTrue(
                    lesson.id,
                    example.arabic.contains(example.highlight)
                )
                assertTrue(lesson.id, example.surah in 1..114)
                assertTrue(
                    lesson.id,
                    example.ayah in
                        1..QuranData.surah(example.surah).ayahCount
                )
            }
        }
        for (stage in 1..4) {
            assertTrue(TajwidData.lessonsInStage(stage).isNotEmpty())
        }
        assertEquals(
            TajwidData.LESSONS.size,
            (1..4).sumOf { TajwidData.lessonsInStage(it).size }
        )
    }

    @Test
    fun kuisPerBabUntukSetiapPelajaran() {
        assertTrue(TajwidData.QUIZ.size >= 40)
        for (lesson in TajwidData.LESSONS) {
            assertTrue(
                lesson.id,
                TajwidData.quizForLesson(lesson.id).isNotEmpty()
            )
        }
        for (quiz in TajwidData.QUIZ) {
            assertTrue(
                quiz.id,
                TajwidData.lesson(quiz.lessonId) != null
            )
            assertTrue(
                quiz.id,
                quiz.ayah in 1..QuranData.surah(quiz.surah).ayahCount
            )
        }
    }

    @Test
    fun glosariumCukupDanDwibahasa() {
        assertTrue(TajwidData.GLOSSARY.size >= 25)
        for (term in TajwidData.GLOSSARY) {
            assertTrue(term.term.isNotBlank())
            assertTrue(term.termEn.isNotBlank())
            assertTrue(term.meaning.isNotBlank())
            assertTrue(term.meaningEn.isNotBlank())
        }
    }

    @Test
    fun kemajuanMenghitungPelajaranSelesai() {
        assertEquals(0, TajwidData.progressPercent(emptySet()))
        assertEquals(
            100,
            TajwidData.progressPercent(
                TajwidData.LESSONS.map { it.id }.toSet()
            )
        )
        // Id lama dari versi sebelumnya tetap terhitung.
        val lama = setOf("pengantar", "makhraj", "waqaf")
        assertEquals(14, TajwidData.progressPercent(lama))
    }

    @Test
    fun tombolContohMengikutiKeadaanAudioDiTempat() {
        val key = TajwidPlaybackLogic.exampleKey("nun-sakinah", 0)
        // Belum diputar: tombol dengar.
        assertEquals(
            TajwidPlaybackLogic.ExampleButton.PLAY,
            TajwidPlaybackLogic.buttonFor(
                null, key, 1, 7, 0, -1,
                playing = false, loading = false, paused = false,
                finished = false
            )
        )
        // Sedang memutar contoh ini: tombol jeda + berhenti tampil.
        assertEquals(
            TajwidPlaybackLogic.ExampleButton.PAUSE,
            TajwidPlaybackLogic.buttonFor(
                key, key, 1, 7, 1, 7,
                playing = true, loading = false, paused = false,
                finished = false
            )
        )
        assertTrue(
            TajwidPlaybackLogic.showStop(
                key, key, 1, 7, 1, 7,
                playing = true, loading = false, paused = false,
                finished = false
            )
        )
        // Dijeda: tombol lanjut.
        assertEquals(
            TajwidPlaybackLogic.ExampleButton.RESUME,
            TajwidPlaybackLogic.buttonFor(
                key, key, 1, 7, 1, 7,
                playing = false, loading = false, paused = true,
                finished = false
            )
        )
        // Selesai normal: kembali tombol dengar, tanpa berhenti.
        assertEquals(
            TajwidPlaybackLogic.ExampleButton.PLAY,
            TajwidPlaybackLogic.buttonFor(
                key, key, 1, 7, 1, 7,
                playing = false, loading = false, paused = true,
                finished = true
            )
        )
        assertFalse(
            TajwidPlaybackLogic.showStop(
                key, key, 1, 7, 1, 7,
                playing = false, loading = false, paused = true,
                finished = true
            )
        )
    }

    @Test
    fun audioQuranTidakMengaktifkanKartuTajwid() {
        val key = TajwidPlaybackLogic.exampleKey("nun-sakinah", 0)
        // Murottal dari layar Al-Qur'an pada ayat yang sama tidak
        // boleh menyorot kartu tajwid: kepemilikan harus cocok.
        assertFalse(
            TajwidPlaybackLogic.isActive(
                null, key, 1, 7, 1, 7,
                playing = true, loading = false, paused = false
            )
        )
        assertFalse(
            TajwidPlaybackLogic.isActive(
                TajwidPlaybackLogic.exampleKey("mim-sakinah", 0),
                key, 1, 7, 1, 7,
                playing = true, loading = false, paused = false
            )
        )
        // Basmalah pembuka (ayat 0 pada data waktu) tetap
        // mengaktifkan contoh ayat 1 surah berkepala basmalah.
        val keyAyah1 = TajwidPlaybackLogic.exampleKey("pengantar", 2)
        assertTrue(
            TajwidPlaybackLogic.isActive(
                keyAyah1, keyAyah1, 97, 1, 97, 0,
                playing = true, loading = false, paused = false
            )
        )
    }

    @Test
    fun pindahPelajaranMenghentikanAudioContoh() {
        val key = TajwidPlaybackLogic.exampleKey("nun-sakinah", 0)
        // Ke daftar/kuis/pelajaran lain: berhenti.
        assertTrue(
            TajwidPlaybackLogic.shouldStopWhenLeaving(
                key, fromLessonScreen = true,
                toSameLessonScreen = false
            )
        )
        // Membangun ulang pelajaran yang sama: tidak berhenti.
        assertFalse(
            TajwidPlaybackLogic.shouldStopWhenLeaving(
                key, fromLessonScreen = true,
                toSameLessonScreen = true
            )
        )
        // Tidak ada audio tajwid: tidak ada yang dihentikan,
        // murottal Al-Qur'an tidak diganggu.
        assertFalse(
            TajwidPlaybackLogic.shouldStopWhenLeaving(
                null, fromLessonScreen = true,
                toSameLessonScreen = false
            )
        )
    }

    @Test
    fun rentangContohSelaluSatuAyat() {
        assertEquals(7 to 7, TajwidPlaybackLogic.exampleRange(7))
        assertEquals(1 to 1, TajwidPlaybackLogic.exampleRange(1))
    }
}
