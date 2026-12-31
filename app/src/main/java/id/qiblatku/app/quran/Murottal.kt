package id.qiblatku.app.quran

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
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

internal fun MainActivity.restoreMurottalPrefs() {
    val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
    if (MurottalState.surah == 0) {
        MurottalState.surah = prefs.getInt("murottal_surah", 0)
        MurottalState.ayah = prefs.getInt("murottal_ayah", 1)
    }
    MurottalState.reciterId =
        prefs.getString("murottal_reciter", "alafasy") ?: "alafasy"
    MurottalState.speed = prefs.getFloat("murottal_speed", 1.0f)
    MurottalState.repeats = prefs.getInt("murottal_repeats", 1)
}

// =====================================================================
// Murottal Al-Qur'an (v1.2) + Bantuan & tentang (v1.1)
// =====================================================================

internal fun MainActivity.murottalPrefs() =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

internal fun MainActivity.currentReciter(): MurottalLogic.Reciter =
    MurottalLogic.reciter(MurottalState.reciterId)

internal fun MainActivity.playMurottal(
    surah: Int, ayah: Int, rangeFrom: Int, rangeTo: Int,
    sessionRepeats: Int? = null,
    tajwidLessonId: String? = null,
    touchReadingPosition: Boolean = true
) {
    // Ayat yang diketuk adalah titik mulai; layar tetap di ayat
    // itu, tidak kembali ke awal surah (bug v1.2.0). Contoh
    // tajwid tidak menyentuh posisi baca Al-Qur'an.
    if (touchReadingPosition && surah == state.readingSurah &&
        ayah >= 1
    ) {
        state.readingAyah = ayah
    }
    val reciter = currentReciter()
    val downloaded = MurottalDownloads.isDownloaded(this, reciter, surah)
    if (!downloaded && !MurottalDownloads.isOnline(this)) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Tidak ada internet"))
            .setMessage(
                "Surah ini belum diunduh dan HP sedang tidak " +
                    "terhubung ke internet. Sambungkan internet " +
                    "untuk memutar, atau unduh surah ini dulu " +
                    "saat ada Wi-Fi agar bisa didengar tanpa internet."
            )
            .setPositiveButton(Lang.tr("Mengerti"), null)
            .show()
        if (tajwidLessonId != null) {
            state.tajwidActiveKey = null
            refreshTajwidExamples()
        }
        return
    }
    MurottalService.send(
        this,
        Intent(this, MurottalService::class.java).apply {
            action = MurottalService.ACTION_PLAY
            putExtra(MurottalService.EXTRA_SURAH, surah)
            putExtra(MurottalService.EXTRA_AYAH, ayah)
            putExtra(MurottalService.EXTRA_RECITER, reciter.id)
            putExtra(MurottalService.EXTRA_RANGE_FROM, rangeFrom)
            putExtra(MurottalService.EXTRA_RANGE_TO, rangeTo)
            if (sessionRepeats != null) {
                putExtra(
                    MurottalService.EXTRA_SESSION_REPEATS,
                    sessionRepeats
                )
            }
            if (tajwidLessonId != null) {
                putExtra(
                    MurottalService.EXTRA_TAJWID_LESSON,
                    tajwidLessonId
                )
            }
        }
    )
}

internal fun MainActivity.murottalControlButton(
    iconRes: Int, label: String, primary: Boolean, onClick: () -> Unit
): View {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        background = roundedBg(
            if (primary) tealBg else themed("#EAF4F2"), 16f
        )
        setPadding(dp(4), dp(8), dp(4), dp(8))
        contentDescription = label
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }
    box.addView(
        icon(iconRes, 24, if (primary) Color.WHITE else teal, null),
        LinearLayout.LayoutParams(dp(24), dp(24))
    )
    box.addView(spacer(2))
    box.addView(text(
        label, 11.5f, if (primary) Color.WHITE else teal, bold = true
    ).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    return box
}

/** Dropdown pilihan qari (v2.2.1): tombol ringkas
 *  menampilkan qari sekarang, ketuk membuka lembar
 *  pilihan senada Qiblatku dengan cari nama dan daftar
 *  gulir 20 qari. Dipakai rincian murottal dan
 *  Pengaturan agar pilihannya sama, tidak menumpuk. */
internal fun MainActivity.reciterChoiceCards(onChosen: () -> Unit): View {
    val current = currentReciter()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(themed("#DFF3E4"), 18f)
        setPadding(dp(12), dp(10), dp(12), dp(10))
        minimumHeight = dp(60)
        isClickable = true
        isFocusable = true
        contentDescription = Lang.tr(
            "Pilih qari, sekarang ${current.displayName}"
        )
        setOnClickListener { showReciterDropdown(onChosen) }
    }
    row.addView(
        iconCircle(
            R.drawable.ic_headphones, 40, 20, tealBg, Color.WHITE
        ),
        LinearLayout.LayoutParams(dp(40), dp(40))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(8), 0)
    }
    texts.addView(text(current.displayName, 15f, ink, bold = true))
    texts.addView(text(current.keterangan, 11.5f, muted).apply {
        setLineSpacing(0f, 1.3f)
    })
    row.addView(
        texts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    row.addView(
        icon(R.drawable.ic_chevron_down, 22, teal, "Buka pilihan qari"),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    return row
}

/** Lembar dropdown qari: cari nama, daftar gulir,
 *  tanda terpilih, keterangan singkat bahasa awam. */
internal fun MainActivity.showReciterDropdown(onChosen: () -> Unit) {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    val search = EditText(this).apply {
        hint = Lang.tr("Cari nama qari atau jiharkah")
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = roundedBg(themed("#F1E4C8"), 14f)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        isSingleLine = true
    }
    box.addView(search)
    box.addView(spacer(10))
    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    val scroll = ScrollView(this).apply { addView(listBox) }
    box.addView(
        scroll,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(380)
        )
    )
    lateinit var dialog: Dialog
    fun rebuild(query: String) {
        listBox.removeAllViews()
        val found = MurottalLogic.searchReciters(query)
        if (found.isEmpty()) {
            listBox.addView(text(
                Lang.tr("Tidak ada qari dengan nama itu."),
                14f, muted
            ).apply { setPadding(dp(4), dp(12), dp(4), dp(12)) })
            return
        }
        for (choice in found) {
            val selected = choice.id == MurottalState.reciterId
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundedBg(
                    if (selected) themed("#DFF3E4")
                    else themed("#F4F8F7"), 16f
                )
                setPadding(dp(12), dp(9), dp(12), dp(9))
                minimumHeight = dp(54)
                isClickable = true
                isFocusable = true
                contentDescription = Lang.tr(
                    "Qari ${choice.displayName}, " +
                        choice.keterangan
                )
                setOnClickListener {
                    MurottalState.reciterId = choice.id
                    murottalPrefs().edit()
                        .putString("murottal_reciter", choice.id)
                        .apply()
                    state.murottalDownloadStatus = null
                    dialog.dismiss()
                    onChosen()
                }
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 0, dp(8), 0)
            }
            texts.addView(
                text(choice.displayName, 14.5f, ink, bold = selected)
            )
            texts.addView(
                text(choice.keterangan, 11.5f, muted).apply {
                    setLineSpacing(0f, 1.3f)
                }
            )
            row.addView(
                texts,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            if (selected) {
                row.addView(
                    icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
                    LinearLayout.LayoutParams(dp(20), dp(20))
                )
            }
            listBox.addView(row)
            listBox.addView(spacer(6))
        }
    }
    rebuild("")
    search.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(
            s: CharSequence?, a: Int, b: Int, c: Int
        ) {}
        override fun onTextChanged(
            s: CharSequence?, a: Int, b: Int, c: Int
        ) {}
        override fun afterTextChanged(s: Editable?) {
            rebuild(s?.toString() ?: "")
        }
    })
    dialog = QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Pilih qari"))
        .setView(box)
        .setNegativeButton(Lang.tr("Tutup"), null)
        .create()
    dialog.show()
}

/** Putar/jeda murottal utama dari bilah ringkas dan rincian. */
internal fun MainActivity.toggleMurottalMain(info: SurahInfo) {
    val isThisSurah = MurottalState.surah == info.number
    when {
        isThisSurah && MurottalState.playing ->
            MurottalService.send(
                this,
                Intent(this, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_PAUSE)
            )
        isThisSurah && MurottalState.ayah >= 0 &&
            !MurottalState.loading ->
            MurottalService.send(
                this,
                Intent(this, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_RESUME)
            )
        else -> playMurottal(info.number, state.readingAyah, state.readingAyah, 0)
    }
}

/**
 * Bilah putar murottal ringkas di bawah layar baca (v2.2).
 * Ayat tetap yang utama; bilah ini hanya putar/jeda besar,
 * ayat sekarang, qari sekarang, dan pintu ke rincian.
 */
internal fun MainActivity.buildMurottalMiniBar(info: SurahInfo): View {
    val reciter = currentReciter()
    val isThisSurah = MurottalState.surah == info.number
    val playing = isThisSurah && MurottalState.playing
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(10), dp(8), dp(10), dp(8))
        elevation = dp(6).toFloat()
    }
    val playBtn = FrameLayout(this).apply {
        background = roundedBg(gold, 999f)
        contentDescription = Lang.tr(
            if (playing) "Jeda murottal" else "Putar murottal"
        )
        isClickable = true
        isFocusable = true
        setOnClickListener { toggleMurottalMain(info) }
        addView(
            icon(
                if (playing) R.drawable.ic_pause
                else R.drawable.ic_play,
                26, onGold, null
            ),
            FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER)
        )
    }
    bar.addView(playBtn, LinearLayout.LayoutParams(dp(56), dp(56)))
    bar.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    val ayahNow = ReadingLayoutLogic.miniBarAyah(
        isThisSurah, MurottalState.ayah, state.readingAyah
    )
    val stateLabel = ReadingLayoutLogic.miniBarStateLabel(
        isThisSurah, playing,
        MurottalState.loading, MurottalState.paused
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isClickable = true
        isFocusable = true
        contentDescription = Lang.tr("Buka rincian murottal")
        setOnClickListener { showScreen(Screen.MUROTTAL_DETAIL) }
    }
    texts.addView(text(
        "${info.latinName} ayat $ayahNow",
        15f, Color.WHITE, bold = true
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    texts.addView(text(
        "${reciter.displayName} \u2022 $stateLabel",
        12f, themed("#CFE8D8")
    ).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })
    bar.addView(
        texts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    val detailBtn = text(
        "Rincian", 13f, Color.WHITE, bold = true
    ).apply {
        gravity = Gravity.CENTER
        background = roundedBg(themed("#1F5C46"), 14f)
        minHeight = dp(48)
        setPadding(dp(12), dp(8), dp(12), dp(8))
        contentDescription = Lang.tr("Buka rincian murottal")
        isClickable = true
        isFocusable = true
        setOnClickListener { showScreen(Screen.MUROTTAL_DETAIL) }
    }
    bar.addView(detailBtn)
    return bar
}

/**
 * Halaman rincian murottal (v2.2): pilih qari, murottal
 * anak-anak, tempo, ulang, sorotan kata, dan unduhan ada di
 * sini, bukan menumpuk di atas ayat layar baca.
 */
internal fun MainActivity.buildMurottalDetail(): View {
    val info = QuranData.surah(state.readingSurah)
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Murottal") {
        goBackOr(Screen.QURAN_READ)
    })
    col.addView(spacer(6))
    col.addView(text(
        "${info.latinName} \u2022 ${info.ayahCount} ayat. " +
            "Pilih qari dan atur dengar di sini; ayat tetap " +
            "di layar baca.",
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(14))
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.murottalDetailBox = box
    box.addView(buildMurottalCard(info))
    col.addView(box)
    col.addView(spacer(12))
    col.addView(actionButton(
        "Kembali membaca", R.drawable.ic_book, cardColor, teal
    ) { goBackOr(Screen.QURAN_READ) })
    return scroll
}

internal fun MainActivity.buildMurottalCard(info: SurahInfo): View {
    val reciter = currentReciter()
    val downloaded = MurottalDownloads.isDownloaded(this, reciter, info.number)
    val isThisSurah = MurottalState.surah == info.number
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(sectionHeader(R.drawable.ic_headphones, "Murottal"))
    card.addView(spacer(4))
    card.addView(text(
        "Dengarkan bacaan ${reciter.displayName}. Ayat dan " +
            "kata yang sedang dibaca akan tersorot dan layar " +
            "mengikutinya.",
        12f, muted
    ))
    card.addView(spacer(8))

    // Pilihan qari: kartu nama, irama, tempo, cocok untuk.
    card.addView(text("Pilih qari", 13f, ink, bold = true))
    card.addView(spacer(6))
    card.addView(reciterChoiceCards { updateMurottalInPlace(false) })
    card.addView(spacer(8))
    // Murottal anak-anak: preset tempo pelan + ulang tiga kali.
    card.addView(actionButton(
        MurottalLogic.KidsPreset.LABEL,
        R.drawable.ic_headphones, themed("#FFF3D6"),
        themed("#8A5A00")
    ) {
        applyKidsMurottalPreset()
        playMurottal(
            info.number, 1, 1, info.ayahCount,
            sessionRepeats = MurottalLogic.KidsPreset.REPEATS
        )
        updateMurottalInPlace(false)
    })
    card.addView(spacer(4))
    card.addView(text(
        MurottalLogic.KidsPreset.DESC, 11.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(10))

    // Keadaan putar surah ini.
    if (isThisSurah && (MurottalState.playing || MurottalState.loading)) {
        card.addView(text(
            if (MurottalState.loading) {
                "Menyiapkan audio..."
            } else {
                MurottalLogic.positionLabel(
                    MurottalLogic.QueueItem(info.number, MurottalState.ayah)
                ) + if (MurottalState.repeats != 1 &&
                    MurottalState.rangeTo > 0
                ) {
                    " • Putaran ${MurottalState.round}"
                } else {
                    ""
                }
            },
            13.5f, greenText, bold = true
        ).apply { gravity = Gravity.CENTER })
        card.addView(spacer(8))
    }
    MurottalState.errorMessage?.let { error ->
        if (isThisSurah) {
            card.addView(text(error, 12.5f, themed("#D64545")))
            card.addView(spacer(8))
        }
    }

    // Kontrol utama: sebelumnya | putar/jeda | berikutnya | berhenti.
    val controls = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val controlDefs = listOf(
        Triple(R.drawable.ic_skip_back, "Sebelum") {
            MurottalService.send(
                this@buildMurottalCard,
                Intent(this@buildMurottalCard, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_PREV)
            )
        },
        Triple(
            if (isThisSurah && MurottalState.playing) {
                R.drawable.ic_pause
            } else {
                R.drawable.ic_play
            },
            if (isThisSurah && MurottalState.playing) "Jeda" else "Putar"
        ) {
            if (isThisSurah && MurottalState.playing) {
                MurottalService.send(
                    this@buildMurottalCard,
                    Intent(this@buildMurottalCard, MurottalService::class.java)
                        .setAction(MurottalService.ACTION_PAUSE)
                )
            } else if (isThisSurah && MurottalState.ayah >= 0 &&
                !MurottalState.loading
            ) {
                MurottalService.send(
                    this@buildMurottalCard,
                    Intent(this@buildMurottalCard, MurottalService::class.java)
                        .setAction(MurottalService.ACTION_RESUME)
                )
            } else {
                playMurottal(info.number, state.readingAyah, state.readingAyah, 0)
            }
        },
        Triple(R.drawable.ic_skip_forward, "Berikut") {
            MurottalService.send(
                this@buildMurottalCard,
                Intent(this@buildMurottalCard, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_NEXT)
            )
        },
        Triple(R.drawable.ic_stop, "Berhenti") {
            MurottalService.send(
                this@buildMurottalCard,
                Intent(this@buildMurottalCard, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_STOP)
            )
        }
    )
    for ((index, def) in controlDefs.withIndex()) {
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(if (index == 0) 0 else dp(3), 0,
            if (index == controlDefs.lastIndex) 0 else dp(3), 0)
        controls.addView(
            murottalControlButton(def.first, def.second, index == 1, def.third),
            lp
        )
    }
    card.addView(controls)
    card.addView(spacer(8))

    // Putar dari awal surah (termasuk basmalah pembuka bila ada).
    card.addView(actionButton(
        "Putar dari awal surah", R.drawable.ic_play, cardColor, teal
    ) { playMurottal(info.number, 1, 1, 0) })
    card.addView(spacer(8))

    // Kecepatan dan ulang rentang: dua tombol sama lebar.
    val optionRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val speedBtn = compactActionButton(
        "Tempo ${MurottalLogic.speedLabel(MurottalState.speed)}",
        R.drawable.ic_gauge
    ) { showMurottalSpeedDialog() }
    val repeatBtn = compactActionButton(
        "Ulang ayat", R.drawable.ic_repeat
    ) { showMurottalRepeatDialog(info) }
    val olpLeft = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    olpLeft.setMargins(0, 0, dp(4), 0)
    val olpRight = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    olpRight.setMargins(dp(4), 0, 0, 0)
    optionRow.addView(speedBtn, olpLeft)
    optionRow.addView(repeatBtn, olpRight)
    card.addView(optionRow)
    // Sorotan kata per kata saat murottal (v2.1.3): kata
    // yang sedang dibaca tersorot lembut di dalam kalimat
    // ayat yang utuh, membantu pemula dan anak mengikuti
    // bacaan. Keterangan sumbernya jujur bahasa awam.
    card.addView(switchRow(
        "Sorotan kata saat murottal", quranWordHighlightOn()
    ) { on ->
        readingPrefs().edit()
            .putBoolean("quran_word_highlight", on).apply()
        refreshWordHighlight()
    })
    card.addView(text(
        when {
            !quranWordHighlightOn() ->
                "Sorotan kata mati. Ayat yang dibaca tetap " +
                    "tersorot seluruhnya."
            MurottalState.wordTimingReal == true ->
                "Kata yang sedang dibaca tersorot mengikuti " +
                    "bacaan qari. Waktu kata dibuat otomatis, " +
                    "jadi bisa sedikit meleset."
            MurottalState.wordTimingReal == false ->
                "Kata yang sedang dibaca tersorot mengikuti " +
                    "bacaan. Sorotannya perkiraan dari lama " +
                    "ayat, jadi bisa tidak tepat di kata " +
                    "yang sama."
            else ->
                "Kata yang sedang dibaca akan tersorot " +
                    "mengikuti bacaan qari."
        },
        11.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(12))

    // Unduhan offline.
    val wifiOnly = murottalPrefs().getBoolean("murottal_wifi_only", true)
    if (downloaded) {
        val size = MurottalDownloads.audioFile(this, reciter, info.number)
            .length()
        card.addView(text(
            "Sudah diunduh (${MurottalLogic.formatBytes(size)}). " +
                "Bisa didengar tanpa internet.",
            12.5f, greenText, bold = true
        ))
        card.addView(spacer(8))
        card.addView(actionButton(
            "Hapus unduhan surah ini", R.drawable.ic_trash, cardColor,
            themed("#D64545")
        ) {
            MurottalDownloads.delete(this, reciter, info.number)
            state.murottalDownloadStatus = null
            toast("Unduhan ${info.latinName} dihapus")
            updateMurottalInPlace(false)
        })
    } else if (state.murottalDownloading) {
        card.addView(text(
            state.murottalDownloadStatus ?: "Mengunduh...",
            12.5f, muted
        ))
        card.addView(spacer(8))
        card.addView(actionButton(
            "Batalkan unduhan", R.drawable.ic_close, cardColor,
            themed("#D64545")
        ) {
            MurottalDownloads.cancelRequested = true
        })
    } else {
        state.murottalDownloadStatus?.let { status ->
            card.addView(text(status, 12.5f, muted))
            card.addView(spacer(8))
        }
        card.addView(actionButton(
            "Unduh surah ini", R.drawable.ic_download,
            cardColor, teal
        ) { confirmMurottalDownload(info, reciter) })
    }
    card.addView(switchRow("Unduh hanya lewat Wi-Fi", wifiOnly) { on ->
        murottalPrefs().edit().putBoolean("murottal_wifi_only", on).apply()
    })
    val totalDownloaded = MurottalDownloads.totalBytes(this)
    if (totalDownloaded > 0) {
        card.addView(text(
            "Total unduhan murottal: " +
                MurottalLogic.formatBytes(totalDownloaded),
            12f, muted
        ))
        card.addView(spacer(6))
        card.addView(actionButton(
            "Kelola unduhan murottal", R.drawable.ic_list_music,
            cardColor, ink
        ) { showMurottalDownloadsDialog() })
    }
    card.addView(spacer(4))
    card.addView(text(
        "Adzan tetap didahulukan: murottal jeda saat adzan berbunyi.",
        11.5f, muted
    ))
    return card
}

internal fun MainActivity.showMurottalSpeedDialog() {
    val labels = MurottalLogic.SPEEDS
        .map { MurottalLogic.speedLabel(it) }.toTypedArray()
    val current = MurottalLogic.SPEEDS
        .indexOfFirst { it == MurottalState.speed }.coerceAtLeast(0)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Kecepatan murottal"))
        .setSingleChoiceItems(labels, current) { dialog, which ->
            dialog.dismiss()
            MurottalService.send(
                this,
                Intent(this, MurottalService::class.java).apply {
                    action = MurottalService.ACTION_SET_SPEED
                    putExtra(
                        MurottalService.EXTRA_SPEED,
                        MurottalLogic.SPEEDS[which]
                    )
                }
            )
            updateMurottalInPlace(false)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.showMurottalRepeatDialog(info: SurahInfo) {
    val fromInput = EditText(this).apply {
        setText(state.readingAyah.toString())
        inputType = InputType.TYPE_CLASS_NUMBER
        hint = "Ayat awal"
        setTextColor(ink)
        setHintTextColor(muted)
    }
    val toInput = EditText(this).apply {
        setText(minOf(state.readingAyah + 4, info.ayahCount).toString())
        inputType = InputType.TYPE_CLASS_NUMBER
        hint = "Ayat akhir"
        setTextColor(ink)
        setHintTextColor(muted)
    }
    var chosenRepeats = MurottalState.repeats
    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(4))
        addView(text(
            "Pilih rentang ayat yang diulang untuk hafalan, " +
                "misalnya ayat 1 sampai 5 diulang 5 kali.",
            13f, muted
        ))
        addView(spacer(8))
        addView(text("Ayat awal", 12.5f, muted, bold = true))
        addView(fromInput)
        addView(text("Ayat akhir", 12.5f, muted, bold = true))
        addView(toInput)
        addView(spacer(8))
        addView(text("Jumlah ulangan", 12.5f, muted, bold = true))
    }
    for (choice in MurottalLogic.REPEAT_CHOICES) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
            isClickable = true
            isFocusable = true
            contentDescription = MurottalLogic.repeatLabel(choice)
            setOnClickListener {
                chosenRepeats = choice
                toast("Ulangan: ${MurottalLogic.repeatLabel(choice)}")
            }
            addView(
                icon(
                    if (choice == chosenRepeats) {
                        R.drawable.ic_check
                    } else {
                        R.drawable.ic_repeat
                    },
                    20, teal, null
                ),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
            addView(View(this@showMurottalRepeatDialog),
                LinearLayout.LayoutParams(dp(10), 1))
            addView(text(MurottalLogic.repeatLabel(choice), 14.5f, ink))
        }
        layout.addView(row)
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Ulang ayat untuk hafalan"))
        .setView(layout)
        .setPositiveButton(Lang.tr("Mulai ulang")) { _, _ ->
            val from = fromInput.text.toString().toIntOrNull()
                ?.coerceIn(1, info.ayahCount) ?: state.readingAyah
            val to = toInput.text.toString().toIntOrNull()
                ?.coerceIn(from, info.ayahCount) ?: from
            MurottalService.send(
                this,
                Intent(this, MurottalService::class.java).apply {
                    action = MurottalService.ACTION_SET_REPEAT
                    putExtra(MurottalService.EXTRA_REPEATS, chosenRepeats)
                }
            )
            state.readingAyah = from
            playMurottal(info.number, from, from, to)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}
