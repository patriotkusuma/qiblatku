package id.qiblatku.app.quran

import android.content.Intent
import android.graphics.Color
import android.view.View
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
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Baca Al-Qur'an, murottal, cari ayat, mushaf, tafsir. Ayat selalu utuh dan menyambung.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Rentang kata aktif murottal pada teks ayat ini, atau null. */
internal fun MainActivity.activeWordRange(
    surah: Int, ayah: Int, value: String
): IntRange? {
    if (!quranWordHighlightOn()) return null
    if (MurottalState.surah != surah ||
        MurottalState.ayah != ayah ||
        MurottalState.wordPosition < 1 ||
        !(MurottalState.playing || MurottalState.paused)
    ) {
        return null
    }
    return MurottalLogic.wordRanges(value)
        .getOrNull(MurottalState.wordPosition - 1)
}

/**
 * Sorot kata yang sedang dibaca di tempat (v2.1.3), tanpa
 * membangun ulang layar: hanya kartu ayat aktif dan kartu
 * sebelumnya yang digambar ulang teksnya. Layar mengikuti
 * baris kata aktif hanya bila baris itu keluar pandangan
 * dan pengguna tidak sedang menggulir menjauh.
 */
internal fun MainActivity.refreshWordHighlight() {
    if (state.screen != Screen.QURAN_READ) return
    val colors = readingColors()
    val arabicAyahs = quranArabic()[state.readingSurah].orEmpty()
    for ((ayah, view) in state.quranAyahTexts) {
        val value = QuranData.displayAyahText(
            state.readingSurah, ayah,
            arabicAyahs.getOrNull(ayah - 1).orEmpty()
        )
        if (value.isEmpty()) continue
        view.text = arabicSpannable(
            value, colors.dark, state.readingSurah, ayah,
            activeWordRange(state.readingSurah, ayah, value)
        )
        view.movementMethod =
            android.text.method.LinkMovementMethod.getInstance()
        view.highlightColor = Color.TRANSPARENT
    }
    state.quranBasmalahText?.let { view ->
        val range = activeWordRange(
            state.readingSurah, 0, QuranData.BASMALAH
        )
        view.text = arabicSpannable(
            QuranData.BASMALAH, true, state.readingSurah, 0, range
        )
    }
    followActiveWordLine()
}

/** Geser layar seperlunya agar baris kata aktif terlihat. */
internal fun MainActivity.followActiveWordLine() {
    if (!state.quranFollowAyah || !MurottalState.playing) return
    if (MurottalState.surah != state.readingSurah) return
    val ayah = MurottalState.ayah
    if (ayah < 1) return
    val view = state.quranAyahTexts[ayah] ?: return
    val card = state.quranAyahCards[ayah] ?: return
    val scroll = state.quranScrollView ?: return
    val value = QuranData.displayAyahText(
        state.readingSurah, ayah,
        quranArabic()[state.readingSurah]
            .orEmpty().getOrNull(ayah - 1).orEmpty()
    )
    val range = activeWordRange(state.readingSurah, ayah, value)
        ?: return
    val layout = view.layout ?: return
    val line = layout.getLineForOffset(range.first)
    val lineKey = "${state.readingSurah}:$ayah:$line"
    if (lineKey == state.lastWordLineKey) return
    state.lastWordLineKey = lineKey
    val lineTop = card.top + view.top + layout.getLineTop(line)
    val lineBottom = card.top + view.top +
        layout.getLineBottom(line)
    val visibleTop = scroll.scrollY + dp(90)
    val visibleBottom = scroll.scrollY + scroll.height - dp(90)
    if (lineTop < visibleTop || lineBottom > visibleBottom) {
        state.quranProgrammaticScroll = true
        scroll.smoothScrollTo(
            0, (lineTop - dp(110)).coerceAtLeast(0)
        )
        scroll.postDelayed(
            { state.quranProgrammaticScroll = false }, 500
        )
    }
}

/**
 * Perbarui panel murottal dan sorotan ayat TANPA membangun ulang
 * layar Al-Qur'an, agar posisi gulir pengguna tidak hilang.
 */
internal fun MainActivity.updateMurottalInPlace(ayahChanged: Boolean) {
    // v2.2: di layar baca yang diperbarui bilah putar ringkas
    // di bawah; di halaman rincian, kartu rincian lengkapnya.
    if (state.screen == Screen.MUROTTAL_DETAIL) {
        val detailBox = state.murottalDetailBox ?: return
        detailBox.removeAllViews()
        detailBox.addView(
            buildMurottalCard(QuranData.surah(state.readingSurah))
        )
        return
    }
    val box = state.quranMurottalBox ?: return
    val scroll = state.quranScrollView
    val oldBoxHeight = box.height
    val oldScrollY = scroll?.scrollY ?: 0
    box.removeAllViews()
    box.addView(buildMurottalMiniBar(QuranData.surah(state.readingSurah)))
    // Panel yang berubah tinggi menggeser daftar ayat di
    // bawahnya; kompensasikan agar ayat di layar tidak berpindah.
    box.post {
        val delta = box.height - oldBoxHeight
        if (delta != 0 && scroll != null && oldScrollY > 0) {
            state.quranProgrammaticScroll = true
            scroll.scrollTo(0, (oldScrollY + delta).coerceAtLeast(0))
            scroll.postDelayed(
                { state.quranProgrammaticScroll = false }, 200
            )
        }
    }
    refreshQuranAyahHighlights()
    refreshWordHighlight()
    val playingAyah = MurottalState.ayah
    if (ayahChanged && state.quranFollowAyah &&
        MurottalState.surah == state.readingSurah && playingAyah >= 1 &&
        scroll != null && !quranAyahVisible(playingAyah)
    ) {
        val card = state.quranAyahCards[playingAyah]
        if (card != null) {
            state.quranProgrammaticScroll = true
            scroll.smoothScrollTo(
                0, (card.top - dp(90)).coerceAtLeast(0)
            )
            scroll.postDelayed(
                { state.quranProgrammaticScroll = false }, 700
            )
        }
    }
    updateQuranBackButton()
}

/** Sorotan kartu ayat diperbarui di tempat, tanpa render ulang. */
internal fun MainActivity.refreshQuranAyahHighlights() {
    for ((ayah, card) in state.quranAyahCards) {
        val nowPlaying = MurottalState.surah == state.readingSurah &&
            MurottalState.ayah == ayah &&
            (MurottalState.playing || MurottalState.loading)
        val colors = readingColors()
        card.background = roundedBg(
            when {
                nowPlaying || ayah == state.readingAyah ->
                    if (readingTheme().id == "bawaan") {
                        if (nowPlaying) themed("#DFF3E4")
                        else themed("#FFF8E6")
                    } else {
                        colors.bg
                    }
                else -> colors.card
            },
            20f
        )
        state.quranAyahLabels[ayah]?.text = when {
            nowPlaying -> "${state.readingSurah}:$ayah • Sedang dibaca"
            MurottalLogic.ayahIsActive(
                state.readingSurah, ayah, MurottalState.surah,
                MurottalState.ayah, MurottalState.playing,
                MurottalState.loading, MurottalState.paused
            ) -> "${state.readingSurah}:$ayah • Dijeda"
            else -> "${state.readingSurah}:$ayah"
        }
        updateAyahButtons(ayah)
    }
    // Ayat yang baru aktif menyala lembut sekali; ayat tetap
    // utuh, hanya kartu ayatnya yang berdenyut sangat halus.
    val activeAyah = if (
        MurottalState.surah == state.readingSurah &&
        (MurottalState.playing || MurottalState.loading)
    ) {
        MurottalState.ayah
    } else {
        -1
    }
    if (activeAyah != state.lastGlowingAyah) {
        state.lastGlowingAyah = activeAyah
        if (activeAyah >= 1) {
            state.quranAyahCards[activeAyah]?.let { card ->
                pulseView(card, 1.008f)
            }
        }
    }
}

/**
 * Keadaan tombol satu ayat mengikuti audio (v1.4.1): ayat yang
 * sedang diputar tombolnya menjadi jeda dan muncul tombol
 * berhenti di kartunya, ayat yang dijeda tombolnya putar lagi,
 * ayat lain selalu putar. Diperbarui di tempat, layar tidak
 * dibangun ulang dan guliran tidak berpindah.
 */
internal fun MainActivity.updateAyahButtons(ayah: Int) {
    val button = MurottalLogic.ayahButton(
        state.readingSurah, ayah, MurottalState.surah, MurottalState.ayah,
        MurottalState.playing, MurottalState.loading,
        MurottalState.paused
    )
    val active = MurottalLogic.ayahIsActive(
        state.readingSurah, ayah, MurottalState.surah, MurottalState.ayah,
        MurottalState.playing, MurottalState.loading,
        MurottalState.paused
    )
    state.quranAyahPlayIcons[ayah]?.setImageResource(
        if (button == MurottalLogic.AyahButton.PAUSE) {
            R.drawable.ic_pause
        } else {
            R.drawable.ic_play
        }
    )
    state.quranAyahPlayBtns[ayah]?.apply {
        background = roundedBg(
            if (active) themed("#0B6B74") else tealBg, 14f
        )
        contentDescription = when (button) {
            MurottalLogic.AyahButton.PAUSE -> "Jeda ayat $ayah"
            MurottalLogic.AyahButton.RESUME ->
                "Putar lagi ayat $ayah"
            MurottalLogic.AyahButton.PLAY -> "Putar ayat $ayah"
        }
    }
    state.quranAyahStopBtns[ayah]?.visibility =
        if (active) View.VISIBLE else View.GONE
}

/** Ketuk tombol ayat: putar, jeda, atau putar lagi di ayat itu. */
internal fun MainActivity.onAyahPlayTap(info: SurahInfo, ayah: Int) {
    when (MurottalLogic.ayahButton(
        info.number, ayah, MurottalState.surah, MurottalState.ayah,
        MurottalState.playing, MurottalState.loading,
        MurottalState.paused
    )) {
        MurottalLogic.AyahButton.PAUSE -> MurottalService.send(
            this,
            Intent(this, MurottalService::class.java)
                .setAction(MurottalService.ACTION_PAUSE)
        )
        MurottalLogic.AyahButton.RESUME -> MurottalService.send(
            this,
            Intent(this, MurottalService::class.java)
                .setAction(MurottalService.ACTION_RESUME)
        )
        MurottalLogic.AyahButton.PLAY ->
            playMurottal(info.number, ayah, ayah, 0)
    }
}

internal fun MainActivity.updateQuranBackButton() {
    val btn = state.quranBackToAyahBtn ?: return
    val playing = MurottalState.surah == state.readingSurah &&
        (MurottalState.playing || MurottalState.loading) &&
        MurottalState.ayah >= 1
    btn.visibility = if (playing && !state.quranFollowAyah) {
        View.VISIBLE
    } else {
        View.GONE
    }
}
