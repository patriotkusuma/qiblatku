package id.qiblatku.app

import java.net.URLEncoder

/**
 * Profil dan kontak pengembang Qiblatku (v2.2.2).
 *
 * Keputusan pemilik 2026-12-28: Qiblatku tidak menerima donasi.
 * Sebagai gantinya ada halaman "Tentang pengembang" agar siapa pun
 * — termasuk ustadz/guru yang ingin mengoreksi isi, juga
 * pengembang/desainer/penerjemah yang ingin berkolaborasi — bisa
 * menghubungi pengembang langsung, sekalian silaturahmi.
 *
 * Logika murni tanpa Android agar bisa diuji unit.
 */
object DeveloperLogic {

    const val NAME = "Patriot Kusuma Sejati"
    const val EMAIL = "patriot.kusumasejati@gmail.com"
    const val GITHUB_URL = "https://github.com/patriotkusuma"
    const val REPO_URL = "https://github.com/patriotkusuma/qiblatku"
    const val INSTAGRAM_URL = "https://instagram.com/patriotkusuma"
    const val SITE_URL = "https://patriotkusuma.my.id"

    /** Satu kartu kontak di halaman pengembang. */
    data class Contact(
        val id: String,
        val title: String,
        val value: String,
        val url: String
    )

    /**
     * Urutan kartu kontak: email paling atas karena jalur utama
     * kritik, saran, koreksi isi, dan kolaborasi.
     */
    val CONTACTS: List<Contact> = listOf(
        Contact("email", "Email", EMAIL, "mailto:$EMAIL"),
        Contact("github", "GitHub", "@patriotkusuma", GITHUB_URL),
        Contact(
            "repo", "Kode Qiblatku",
            "patriotkusuma/qiblatku", REPO_URL
        ),
        Contact(
            "instagram", "Instagram", "@patriotkusuma", INSTAGRAM_URL
        ),
        Contact("site", "Situs pribadi", "patriotkusuma.my.id", SITE_URL)
    )

    fun emailSubject(english: Boolean): String =
        if (english) {
            "Feedback, suggestion, or collaboration for Qiblatku"
        } else {
            "Kritik, saran, atau kolaborasi Qiblatku"
        }

    /** Badan email awal yang sopan; pengguna tinggal mengisi. */
    fun emailBody(english: Boolean): String =
        if (english) {
            "Assalamu'alaikum Patriot,\n\n" +
                "My name is: \n" +
                "Type: feedback / suggestion / content correction / " +
                "collaboration\n\n" +
                "Message:\n\n\n" +
                "Thank you."
        } else {
            "Assalamu'alaikum Patriot,\n\n" +
                "Nama saya: \n" +
                "Jenis: kritik / saran / koreksi isi / kolaborasi\n\n" +
                "Isi pesan:\n\n\n" +
                "Terima kasih."
        }

    /**
     * URI mailto lengkap dengan subjek dan badan terisi, untuk
     * aplikasi email yang hanya menghormati URI (bukan extra).
     */
    fun mailtoUri(english: Boolean): String {
        fun enc(value: String): String =
            URLEncoder.encode(value, "UTF-8").replace("+", "%20")
        return "mailto:$EMAIL" +
            "?subject=${enc(emailSubject(english))}" +
            "&body=${enc(emailBody(english))}"
    }
}
