package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Unit test v2.0: enkripsi cadangan dengan kata sandi pengguna. */
class V20CryptoTest {

    private val kataSandi = "kata-sandi-rahasia".toCharArray()

    @Test
    fun bolakBalikSamaPersisTermasukUnicode() {
        val asli = """
            {"format": "qiblatku-backup", "version": 1}
            بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ
            Catatan "penting" \ miring, tab	di sini, aksara é dan 漢字.
        """.trimIndent()

        val terenkripsi = EncryptedBackup.encrypt(asli, kataSandi)

        assertTrue(terenkripsi.startsWith(EncryptedBackup.HEADER + "\n"))
        // Isi asli tidak boleh terbaca di berkas terenkripsi.
        assertFalse(terenkripsi.contains("qiblatku-backup"))
        assertEquals(asli, EncryptedBackup.decrypt(terenkripsi, kataSandi))
    }

    @Test
    fun bolakBalikTeksKosong() {
        val terenkripsi = EncryptedBackup.encrypt("", kataSandi)
        assertEquals("", EncryptedBackup.decrypt(terenkripsi, kataSandi))
    }

    @Test
    fun isEncryptedBenarDanSalah() {
        val terenkripsi = EncryptedBackup.encrypt("isi cadangan", kataSandi)
        assertTrue(EncryptedBackup.isEncrypted(terenkripsi))
        assertTrue(EncryptedBackup.isEncrypted("\n  $terenkripsi"))

        assertFalse(EncryptedBackup.isEncrypted(""))
        assertFalse(EncryptedBackup.isEncrypted("   \n  "))
        assertFalse(
            EncryptedBackup.isEncrypted(
                """{"format": "qiblatku-backup", "version": 1}"""
            )
        )
        assertFalse(EncryptedBackup.isEncrypted("QIBLATKU-CADANGAN-TERENKRIPSI-2\nAAAA"))
        assertFalse(EncryptedBackup.isEncrypted("teks biasa saja"))
    }

    @Test
    fun kataSandiSalahDitolakDenganPesanAwam() {
        val terenkripsi = EncryptedBackup.encrypt("isi cadangan", kataSandi)

        try {
            EncryptedBackup.decrypt(terenkripsi, "kata-sandi-lain".toCharArray())
            fail("Kata sandi salah harus ditolak.")
        } catch (e: IllegalArgumentException) {
            val pesan = e.message ?: ""
            assertTrue(pesan.contains("Kata sandi"))
            // Detail teknis tidak boleh bocor ke pesan untuk pengguna.
            assertFalse(pesan.contains("GCM"))
            assertFalse(pesan.contains("AEAD"))
            assertFalse(pesan.contains("BadTag"))
            assertFalse(pesan.contains("PBKDF2"))
        }
    }

    @Test
    fun berkasDiubahSatuKarakterDitolak() {
        val terenkripsi = EncryptedBackup.encrypt("isi cadangan", kataSandi)

        // Ubah satu karakter Base64 di tengah muatan menjadi karakter
        // Base64 lain yang sah, seolah berkas rusak/berubah di jalan.
        val posisi = EncryptedBackup.HEADER.length + 20
        val asli = terenkripsi[posisi]
        val pengganti = if (asli == 'A') 'B' else 'A'
        val diubah = terenkripsi.substring(0, posisi) + pengganti +
            terenkripsi.substring(posisi + 1)
        assertNotEquals(terenkripsi, diubah)
        assertTrue(EncryptedBackup.isEncrypted(diubah))

        try {
            EncryptedBackup.decrypt(diubah, kataSandi)
            fail("Berkas yang diubah harus ditolak.")
        } catch (e: IllegalArgumentException) {
            assertTrue((e.message ?: "").contains("tidak dapat dibuka"))
        }
    }

    @Test
    fun berkasRusakDitolak() {
        // Muatan bukan Base64 yang sah.
        try {
            EncryptedBackup.decrypt(
                EncryptedBackup.HEADER + "\n!!!bukan-base64!!!",
                kataSandi
            )
            fail("Muatan rusak harus ditolak.")
        } catch (e: IllegalArgumentException) {
            assertTrue((e.message ?: "").contains("tidak dapat dibuka"))
        }

        // Muatan terpotong jauh lebih pendek dari salt + IV + penanda.
        try {
            EncryptedBackup.decrypt(EncryptedBackup.HEADER + "\nQUJD", kataSandi)
            fail("Muatan terpotong harus ditolak.")
        } catch (e: IllegalArgumentException) {
            assertTrue((e.message ?: "").contains("tidak dapat dibuka"))
        }

        // Bukan berkas terenkripsi sama sekali.
        try {
            EncryptedBackup.decrypt("""{"format": "qiblatku-backup"}""", kataSandi)
            fail("Berkas biasa harus ditolak.")
        } catch (e: IllegalArgumentException) {
            assertTrue((e.message ?: "").contains("bukan cadangan terenkripsi"))
        }
    }

    @Test
    fun kataSandiTerlaluPendekDitolak() {
        try {
            EncryptedBackup.encrypt("isi cadangan", "12345".toCharArray())
            fail("Kata sandi di bawah 6 karakter harus ditolak.")
        } catch (e: IllegalArgumentException) {
            assertTrue((e.message ?: "").contains("minimal 6 karakter"))
        }

        // Tepat 6 karakter diterima dan dapat dibuka kembali.
        val enam = "123456".toCharArray()
        val terenkripsi = EncryptedBackup.encrypt("isi cadangan", enam)
        assertEquals("isi cadangan", EncryptedBackup.decrypt(terenkripsi, enam))
    }

    @Test
    fun duaEnkripsiTeksSamaMenghasilkanBerkasBerbeda() {
        val pertama = EncryptedBackup.encrypt("isi cadangan yang sama", kataSandi)
        val kedua = EncryptedBackup.encrypt("isi cadangan yang sama", kataSandi)

        assertNotEquals(pertama, kedua)
        assertEquals(
            "isi cadangan yang sama",
            EncryptedBackup.decrypt(pertama, kataSandi)
        )
        assertEquals(
            "isi cadangan yang sama",
            EncryptedBackup.decrypt(kedua, kataSandi)
        )
    }
}
