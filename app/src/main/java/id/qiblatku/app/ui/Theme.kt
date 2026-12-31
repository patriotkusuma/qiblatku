package id.qiblatku.app.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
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
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Tema warna dan komponen UI bersama (tombol, kartu, baris pilihan).
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal val MainActivity.cream: Int
    get() = Color.parseColor(if (state.isDark) "#171512" else "#FBF3E2")

internal val MainActivity.cardColor: Int
    get() = Color.parseColor(if (state.isDark) "#242019" else "#FFFFFF")

internal val MainActivity.ink: Int
    get() = Color.parseColor(if (state.isDark) "#F3ECDC" else "#2E2A23")

internal val MainActivity.muted: Int
    get() = Color.parseColor(if (state.isDark) "#B4A88F" else "#665A46")

/** Teal untuk teks/ikon di atas latar terang/gelap (kontras >= 4.5:1). */
internal val MainActivity.teal: Int
    get() = Color.parseColor(if (state.isDark) "#2FA8B5" else "#0B6B74")

/** Teal untuk latar tombol berteks putih (putih di atasnya >= 4.5:1). */
internal val MainActivity.tealBg: Int
    get() = Color.parseColor("#0B6B74")

/** Hijau untuk latar kartu/tombol berteks putih. */
internal val MainActivity.darkGreen: Int
    get() = Color.parseColor(if (state.isDark) "#256B4F" else "#1F5C46")

/** Hijau untuk teks/ikon di atas latar terang/gelap. */
internal val MainActivity.greenText: Int
    get() = Color.parseColor(if (state.isDark) "#8BD8B0" else "#1F5C46")

internal val MainActivity.gold: Int
    get() = themed("#F2B33D")

/** Teks/ikon gelap di atas latar emas (navigasi terpilih). */
internal val MainActivity.onGold: Int
    get() = Color.parseColor("#2E2A23")

/** Emas muda untuk label di atas kartu hijau gelap. */
internal val MainActivity.goldOnGreen: Int
    get() = Color.parseColor("#FFD97A")

/**
 * Warna permukaan/aksen yang mengikuti tema: pada tema gelap warna
 * lembut terang dipetakan ke padanan gelapnya yang tetap terbaca;
 * warna lain (ilustrasi, tombol berwarna, teks di atas kartu biru)
 * tidak berubah.
 */
internal fun MainActivity.themed(hex: String): Int {
    if (!state.isDark) {
        // Aksen status/teks tema terang digelapkan agar >= 4.5:1
        // di atas kartu putih/pastel (v0.5.1, audit kontras).
        val lightMapped = when (hex.uppercase()) {
            "#2E9E5B" -> "#1F7A44"
            "#D64545" -> "#B3261E"
            "#D98E04" -> "#9A6200"
            "#C98A1B", "#9A6B12" -> "#8A5A00"
            "#9A8F7A" -> "#665A46"
            else -> hex
        }
        return Color.parseColor(lightMapped)
    }
    val mapped = when (hex.uppercase()) {
        "#FBF3E2" -> "#171512"
        "#EAF4F2" -> "#22302C"
        "#DFF3E4" -> "#1E3A2A"
        "#FFF3D6", "#F7E3B8" -> "#3A2F16"
        "#FFF8E6" -> "#33291A"
        "#F1E4C8", "#F4EBD8" -> "#2C2620"
        "#F0E6D2" -> "#3A332A"
        "#F7E3E3" -> "#3D2222"
        "#E3F2E6", "#D6F0DC" -> "#223A2A"
        "#CFE8D8" -> "#FFFFFF"
        "#E3D9F7" -> "#322A4A"
        "#BFE8CC" -> "#2C5A3E"
        "#C9BFA9" -> "#A79B86"
        "#9A8F7A" -> "#A79B86"
        "#9A6B12", "#C98A1B" -> "#E8B34B"
        "#6B4E0E" -> "#F0CD8A"
        "#9B2C2C" -> "#F19A9A"
        "#5B4B8A" -> "#C4B5F0"
        "#4A4436" -> "#D8CFBC"
        "#2E9E5B" -> "#3FB96F"
        "#D64545" -> "#E56060"
        "#D98E04" -> "#E8A33D"
        else -> hex
    }
    return Color.parseColor(mapped)
}

internal fun MainActivity.attachContextConfig(newBase: Context): Configuration {
    // Tema dan skala huruf aplikasi diterapkan sejak awal agar
    // seluruh layar (termasuk dialog) konsisten. Skala huruf
    // pengguna mengalikan skala huruf sistem, bukan menimpanya.
    Lang.init(newBase)
    val settings = PersonalizationSettings(newBase)
    val systemDark = (newBase.resources.configuration.uiMode and
        Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    state.isDark = when (settings.themeMode) {
        ThemeMode.GELAP -> true
        ThemeMode.TERANG -> false
        ThemeMode.SISTEM -> systemDark
    }
    val config = Configuration(newBase.resources.configuration)
    config.fontScale = (config.fontScale * settings.fontScale)
        .coerceIn(0.7f, 1.8f)
    return config
}

/** Lebar layar dalam dp (320 = HP kecil, 360-412 = umum). */
internal val MainActivity.screenWidthDp: Int
    get() = resources.configuration.screenWidthDp.takeIf { it > 0 } ?: 360

internal val MainActivity.compact: Boolean
    get() = screenWidthDp <= 360

/** Layar lebar tablet/lipat (>= 600dp): dua kolom simetris. */
internal val MainActivity.wide: Boolean
    get() = screenWidthDp >= 600

/** Margin tepi layar yang sama untuk semua kartu/seksi. */
internal val MainActivity.pagePad: Int
    get() = when {
        compact -> 16
        wide && state.screen !in state.twoColumnScreens ->
            ((screenWidthDp - 720) / 2).coerceIn(24, 160)
        wide -> 24
        else -> 20
    }
