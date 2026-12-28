package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v2.2.2: profil pengembang dan kontak kolaborasi, tanpa donasi. */
class V222DeveloperTest {

    @Test
    fun kontakLengkapDanUnik() {
        val ids = DeveloperLogic.CONTACTS.map { it.id }
        assertEquals(
            listOf("email", "github", "repo", "instagram", "site"), ids
        )
        assertEquals(ids.size, ids.toSet().size)
        for (contact in DeveloperLogic.CONTACTS) {
            assertTrue(contact.title.isNotBlank())
            assertTrue(contact.value.isNotBlank())
            assertTrue(
                contact.url.startsWith("https://") ||
                    contact.url.startsWith("mailto:")
            )
        }
    }

    @Test
    fun alamatKontakBenar() {
        assertEquals(
            "patriot.kusumasejati@gmail.com", DeveloperLogic.EMAIL
        )
        assertEquals(
            "https://github.com/patriotkusuma", DeveloperLogic.GITHUB_URL
        )
        assertEquals(
            "https://github.com/patriotkusuma/qiblatku",
            DeveloperLogic.REPO_URL
        )
        assertEquals(
            "https://instagram.com/patriotkusuma",
            DeveloperLogic.INSTAGRAM_URL
        )
        assertEquals(
            "https://patriotkusuma.my.id", DeveloperLogic.SITE_URL
        )
    }

    @Test
    fun subjekDanTemplateEmail() {
        assertEquals(
            "Kritik, saran, atau kolaborasi Qiblatku",
            DeveloperLogic.emailSubject(english = false)
        )
        val body = DeveloperLogic.emailBody(english = false)
        assertTrue(body.contains("Nama saya:"))
        assertTrue(body.contains("kritik / saran / koreksi isi / kolaborasi"))
        assertTrue(body.contains("Isi pesan:"))
        assertTrue(
            DeveloperLogic.emailSubject(english = true)
                .contains("Qiblatku")
        )
        assertTrue(
            DeveloperLogic.emailBody(english = true)
                .contains("content correction")
        )
    }

    @Test
    fun mailtoUriTerkodeRapi() {
        val uri = DeveloperLogic.mailtoUri(english = false)
        assertTrue(
            uri.startsWith(
                "mailto:patriot.kusumasejati@gmail.com?subject="
            )
        )
        assertTrue(uri.contains("&body="))
        // Spasi terkode %20, bukan +, agar terbaca semua aplikasi email.
        assertFalse(uri.contains("+"))
        assertTrue(uri.contains("Kritik%2C%20saran"))
    }
}
