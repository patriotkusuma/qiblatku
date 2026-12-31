package id.qiblatku.app.developer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.hafalan.*
import id.qiblatku.app.halal.*
import id.qiblatku.app.help.*
import id.qiblatku.app.home.*
import id.qiblatku.app.ibadah.*
import id.qiblatku.app.location.*
import id.qiblatku.app.mosque.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.onboarding.*
import id.qiblatku.app.prayer.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Profil dan kontak pengembang untuk silaturahmi dan koreksi. Tanpa donasi.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Tentang pengembang & kontak kolaborasi (v2.2.2)
//
// Keputusan pemilik: tidak ada donasi di Qiblatku. Halaman ini
// memperkenalkan pengembang dan membuka jalur kritik, saran,
// koreksi isi (termasuk dari ustadz/guru), dan kolaborasi,
// dibingkai silaturahmi. Semua tautan dibuka atas ketukan
// pengguna; tidak ada yang terkirim otomatis.
// =====================================================================

/** Gradasi teal ke hijau tua senada kartu jadwal Qiblatku. */
internal fun MainActivity.developerGradient(radiusDp: Float): GradientDrawable =
    GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(tealBg, darkGreen)
    ).apply {
        cornerRadius = radiusDp * resources.displayMetrics.density
    }

/** Kartu pintu masuk menonjol di Bantuan & tentang. */
internal fun MainActivity.developerEntryCard(): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = developerGradient(22f)
        setPadding(dp(14), dp(14), dp(12), dp(14))
        minimumHeight = dp(80)
        isClickable = true
        isFocusable = true
        contentDescription = Lang.tr("Tentang pengembang")
        setOnClickListener { showScreen(Screen.DEVELOPER) }
    }
    val logoRing = FrameLayout(this).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#FBF3E2"))
            setStroke(dp(3), gold)
        }
        addView(
            ImageView(this@developerEntryCard).apply {
                setImageResource(R.drawable.qiblatku_logo)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = Lang.tr("Logo Qiblatku")
            },
            FrameLayout.LayoutParams(dp(38), dp(38), Gravity.CENTER)
        )
    }
    card.addView(logoRing, LinearLayout.LayoutParams(dp(54), dp(54)))
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    texts.addView(text(
        "Tentang pengembang", 16f, Color.WHITE, bold = true
    ))
    texts.addView(text(
        "Kenalan dan hubungi Patriot Kusuma Sejati",
        12.5f, goldOnGreen
    ))
    texts.addView(text(
        "Kritik, saran, koreksi isi, dan kolaborasi",
        12f, Color.WHITE
    ))
    card.addView(
        texts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    card.addView(
        icon(R.drawable.ic_chevron_right, 22, Color.WHITE, null),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    return card
}

internal fun MainActivity.developerChip(label: String): View =
    text(label, 10.5f, Color.WHITE, bold = true).apply {
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.argb(46, 255, 255, 255))
            cornerRadius = 999f
            setStroke(dp(1), Color.argb(90, 242, 179, 61))
        }
        setPadding(dp(9), dp(5), dp(9), dp(5))
    }

internal fun MainActivity.buildDeveloper(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Tentang pengembang") {
        goBackOr(Screen.HELP)
    })
    col.addView(spacer(12))

    // Kartu hero: logo Qiblatku dalam cincin emas di atas
    // gradasi teal-hijau, nama dan peran di tengah simetris.
    val hero = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = developerGradient(26f)
        setPadding(dp(16), dp(22), dp(16), dp(20))
    }
    val logoRing = FrameLayout(this).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#FBF3E2"))
            setStroke(dp(3), gold)
        }
        addView(
            ImageView(this@buildDeveloper).apply {
                setImageResource(R.drawable.qiblatku_logo)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = Lang.tr("Logo Qiblatku")
            },
            FrameLayout.LayoutParams(dp(62), dp(62), Gravity.CENTER)
        )
    }
    hero.addView(logoRing, LinearLayout.LayoutParams(dp(86), dp(86)))
    hero.addView(spacer(12))
    hero.addView(text(
        DeveloperLogic.NAME, 21f, Color.WHITE, bold = true
    ).apply { gravity = Gravity.CENTER })
    hero.addView(spacer(3))
    hero.addView(text(
        "Pengembang Qiblatku • Software engineer, Yogyakarta",
        12.5f, goldOnGreen, bold = true
    ).apply { gravity = Gravity.CENTER })
    hero.addView(spacer(12))
    val chips = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }
    for ((index, label) in listOf(
        "Gratis", "Tanpa iklan", "Tanpa akun"
    ).withIndex()) {
        if (index > 0) {
            chips.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        }
        chips.addView(developerChip(label))
    }
    hero.addView(chips)
    hero.addView(spacer(14))
    hero.addView(text(
        "Assalamu'alaikum. Qiblatku saya bangun agar jadwal " +
            "sholat, Al-Qur'an, dan belajar tajwid mudah dipakai " +
            "siapa saja, termasuk di HP sederhana, tanpa iklan " +
            "dan tanpa akun. Semoga bermanfaat dan menjadi " +
            "amal jariyah bagi kita semua.",
        13f, Color.WHITE
    ).apply {
        gravity = Gravity.CENTER
        setLineSpacing(0f, 1.3f)
    })
    col.addView(hero)
    col.addView(spacer(14))

    // Undangan silaturahmi dan koreksi isi.
    val invite = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    invite.addView(sectionHeader(R.drawable.ic_users, "Mari silaturahmi"))
    invite.addView(spacer(6))
    invite.addView(text(
        "Kritik, saran, dan koreksi isi sangat saya sambut. " +
            "Khusus untuk para ustadz dan guru: bila ada materi " +
            "yang keliru atau bisa diperbaiki, mohon berkenan " +
            "mengabari saya langsung. Itu bantuan besar agar " +
            "aplikasi ini makin benar dan bermanfaat.",
        13f, muted
    ).apply { setLineSpacing(0f, 1.3f) })
    invite.addView(spacer(8))
    invite.addView(text(
        "Pengembang, desainer, dan penerjemah yang ingin " +
            "berkolaborasi juga dipersilakan menghubungi saya.",
        13f, muted
    ).apply { setLineSpacing(0f, 1.3f) })
    col.addView(invite)
    col.addView(spacer(16))

    col.addView(text("Hubungi saya", 16f, ink, bold = true))
    col.addView(spacer(4))
    col.addView(text(
        "Ketuk kartu untuk membuka. Email terisi subjek dan " +
            "contoh isi, tinggal dilengkapi.",
        12.5f, muted
    ))
    col.addView(spacer(10))
    for (contact in DeveloperLogic.CONTACTS) {
        col.addView(developerContactCard(contact))
        col.addView(spacer(10))
    }
    col.addView(spacer(6))

    // Penegasan tanpa donasi.
    val noDonation = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(themed("#FFF3D6"), 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    noDonation.addView(
        iconCircle(
            R.drawable.ic_heart, 48, 24,
            themed("#F7E3B8"), themed("#9A6B12")
        ),
        LinearLayout.LayoutParams(dp(48), dp(48))
    )
    val noDonationTexts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, 0, 0)
    }
    noDonationTexts.addView(text(
        "Gratis, tanpa donasi", 15f, ink, bold = true
    ))
    noDonationTexts.addView(text(
        "Qiblatku tidak menerima donasi lewat aplikasi. " +
            "Dukungan terbaik adalah kritik, saran, koreksi " +
            "isi, dan doa.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.3f) })
    noDonation.addView(
        noDonationTexts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    col.addView(noDonation)
    col.addView(spacer(16))
    col.addView(text(
        if (Lang.english) {
            "Qiblatku v${appVersionName()} • Made in Yogyakarta"
        } else {
            "Qiblatku v${appVersionName()} • Dibuat di Yogyakarta"
        },
        12f, muted
    ).apply { gravity = Gravity.CENTER })
    return scroll
}

/** Satu kartu kontak yang bisa diketuk. */
internal fun MainActivity.developerContactCard(
    contact: DeveloperLogic.Contact
): View {
    val (iconRes, softBg, tint, desc) = when (contact.id) {
        "email" -> ContactStyle(
            R.drawable.ic_mail, themed("#EAF4F2"), teal,
            "Kritik, saran, koreksi isi, kolaborasi"
        )
        "github" -> ContactStyle(
            R.drawable.ic_github, themed("#F1E4C8"), ink,
            "Profil dan proyek lain"
        )
        "repo" -> ContactStyle(
            R.drawable.ic_code, themed("#DFF3E4"), greenText,
            "Kode sumber Qiblatku, silakan berkolaborasi"
        )
        "instagram" -> ContactStyle(
            R.drawable.ic_instagram, themed("#F7E3E3"),
            themed("#9B2C2C"), "Sapaan dan kabar terbaru"
        )
        else -> ContactStyle(
            R.drawable.ic_globe, themed("#E3D9F7"),
            themed("#5B4B8A"), "Profil dan tulisan pribadi"
        )
    }
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(12), dp(8), dp(12))
        minimumHeight = dp(76)
        isClickable = true
        isFocusable = true
        contentDescription = Lang.tr(
            "${contact.title}: ${contact.value}"
        )
        setOnClickListener {
            if (contact.id == "email") {
                openDeveloperEmail()
            } else {
                openExternalUrl(contact.url)
            }
        }
    }
    card.addView(
        iconCircle(iconRes, 48, 24, softBg, tint),
        LinearLayout.LayoutParams(dp(48), dp(48))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(6), 0)
    }
    texts.addView(text(contact.title, 15f, ink, bold = true))
    // Alamat email panjang diberi titik patah tak terlihat
    // setelah @ agar tidak terpotong di layar 320dp.
    val shownValue = if (contact.id == "email") {
        contact.value.replace("@", "@\u200B")
    } else {
        contact.value
    }
    texts.addView(text(shownValue, 12.5f, teal, bold = true).apply {
        maxLines = 2
    })
    texts.addView(text(desc, 11.5f, muted).apply { maxLines = 2 })
    card.addView(
        texts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    if (contact.id == "email") {
        val copyButton = FrameLayout(this).apply {
            background = roundedBg(themed("#FFF3D6"), 999f)
            isClickable = true
            isFocusable = true
            contentDescription = Lang.tr("Salin alamat email")
            setOnClickListener { copyDeveloperEmail() }
            addView(
                icon(
                    R.drawable.ic_copy, 20, themed("#9A6B12"), null
                ),
                FrameLayout.LayoutParams(
                    dp(20), dp(20), Gravity.CENTER
                )
            )
        }
        card.addView(
            copyButton, LinearLayout.LayoutParams(dp(44), dp(44))
        )
    } else {
        val chevronBox = FrameLayout(this).apply {
            addView(
                icon(R.drawable.ic_chevron_right, 22, muted, null),
                FrameLayout.LayoutParams(
                    dp(22), dp(22), Gravity.CENTER
                )
            )
        }
        card.addView(
            chevronBox, LinearLayout.LayoutParams(dp(44), dp(44))
        )
    }
    return card
}

internal data class ContactStyle(
    val iconRes: Int,
    val softBg: Int,
    val tint: Int,
    val desc: String
)

/** Buka tautan luar atas ketukan pengguna; gagal dengan sopan. */
internal fun MainActivity.openExternalUrl(url: String) {
    try {
        startActivity(
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
        )
    } catch (_: Exception) {
        toast("Tidak ada aplikasi untuk membuka tautan ini di HP kamu")
    }
}

/** Email ke pengembang dengan subjek dan template terisi. */
internal fun MainActivity.openDeveloperEmail() {
    val english = Lang.english
    val intent = Intent(
        Intent.ACTION_SENDTO,
        android.net.Uri.parse(DeveloperLogic.mailtoUri(english))
    ).apply {
        putExtra(
            Intent.EXTRA_SUBJECT,
            DeveloperLogic.emailSubject(english)
        )
        putExtra(Intent.EXTRA_TEXT, DeveloperLogic.emailBody(english))
    }
    try {
        startActivity(intent)
    } catch (_: Exception) {
        toast(
            "Tidak ada aplikasi email di HP ini. Ketuk ikon salin " +
                "untuk menyalin alamat emailnya"
        )
    }
}

internal fun MainActivity.copyDeveloperEmail() {
    try {
        val clipboard = getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as android.content.ClipboardManager
        clipboard.setPrimaryClip(
            android.content.ClipData.newPlainText(
                "Email pengembang Qiblatku", DeveloperLogic.EMAIL
            )
        )
        toast("Alamat email tersalin")
    } catch (_: Exception) {
        toast("Alamat email belum bisa disalin di HP ini")
    }
}
