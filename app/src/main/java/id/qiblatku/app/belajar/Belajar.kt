package id.qiblatku.app.belajar

import android.content.Intent
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.time.LocalDate
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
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
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Menu Belajar, mode Biasa/Pemula/Anak, bintang dan langkah harian.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Baris menu Belajar: ikon lingkaran, judul, keterangan, panah. */
internal fun MainActivity.belajarMenuRow(
    iconRes: Int, title: String, subtitle: String,
    bgColor: String, tint: Int, action: () -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        minimumHeight = dp(64)
        contentDescription = title
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
    }
    row.addView(
        iconCircle(iconRes, 44, 22, themed(bgColor), tint),
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    texts.addView(text(title, 15.5f, ink, bold = true).apply { maxLines = 1 })
    texts.addView(text(subtitle, 12f, muted).apply {
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    })
    row.addView(
        texts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    row.addView(
        icon(R.drawable.ic_chevron_right, 22, muted, null),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    return row
}

/** Pilihan mode Belajar: Biasa, Pemula, Anak (sama lebar). */
internal fun MainActivity.learnModeSelector(): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(6), dp(6), dp(6), dp(6))
    }
    val current = learnMode()
    for ((index, mode) in LearnMode.entries.withIndex()) {
        val selected = mode == current
        val chip = text(
            mode.label, 14f,
            if (selected) Color.WHITE else teal, bold = true
        ).apply {
            gravity = Gravity.CENTER
            background = roundedBg(
                if (selected) tealBg else Color.TRANSPARENT, 14f
            )
            setPadding(dp(6), dp(10), dp(6), dp(10))
            minimumHeight = dp(48)
            contentDescription = "Mode ${mode.label}"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                readingPrefs().edit()
                    .putString("belajar_mode", mode.id).apply()
                // Pemula dan Anak terbantu warna tajwid;
                // nyalakan sekali saat mode dipilih, tetap
                // bisa dimatikan di layar baca.
                if (mode != LearnMode.BIASA) {
                    readingPrefs().edit()
                        .putBoolean("quran_tajwid_highlight", true)
                        .apply()
                }
                showScreen(Screen.BELAJAR)
            }
        }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(
            if (index == 0) 0 else dp(3), 0,
            if (index == LearnMode.entries.lastIndex) 0 else dp(3), 0
        )
        row.addView(chip, lp)
    }
    return row
}

internal fun MainActivity.learnStepsDone(): MutableSet<String> =
    readingPrefs().getStringSet("learn_steps_done", emptySet())
        ?.toMutableSet() ?: mutableSetOf()

internal fun MainActivity.totalStars(): Int = KidsLearning.starsEarned(
    learnStepsDone().size, tajwidDoneIds().size
)

/** Kartu bintang capaian sederhana, tanpa emoji. */
internal fun MainActivity.starsCard(title: String): View {
    val total = totalStars()
    val filled = KidsLearning.filledStars(total)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#FFF3D6"), 22f)
        setPadding(dp(18), dp(14), dp(18), dp(14))
    }
    card.addView(text(title, 15.5f, ink, bold = true))
    card.addView(spacer(8))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    for (i in 1..5) {
        val star = icon(
            R.drawable.ic_star, 30,
            if (i <= filled) themed("#C98A1B")
            else themed("#C9BFA9"),
            null
        )
        row.addView(
            star,
            LinearLayout.LayoutParams(dp(34), dp(34))
        )
        if (i <= filled) popIn(star, (i - 1) * 90L)
    }
    row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    row.addView(text("$total bintang", 14f, ink, bold = true))
    card.addView(row)
    card.addView(spacer(6))
    card.addView(text(
        KidsLearning.encouragement(total), 13f, muted
    ))
    return card
}

/** Langkah baca hari ini dengan kotak centang besar. */
internal fun MainActivity.dailyStepsCard(
    mode: LearnMode, steps: List<Pair<String, String>>
): View {
    val today = LocalDate.now().toString()
    val done = learnStepsDone()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(14), dp(18), dp(14))
    }
    card.addView(sectionHeader(
        R.drawable.ic_check, "Langkah baca hari ini"
    ))
    card.addView(spacer(4))
    card.addView(text(
        "Sedikit tapi rutin lebih baik. Centang yang sudah " +
            "dilakukan, dapat satu bintang tiap langkah.",
        12.5f, muted
    ))
    for ((stepId, label) in steps) {
        val key = "$today:${mode.id}:$stepId"
        val isDone = key in done
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            contentDescription = label
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val updated = learnStepsDone()
                if (key in updated) updated.remove(key)
                else updated.add(key)
                readingPrefs().edit()
                    .putStringSet("learn_steps_done", updated)
                    .apply()
                showScreen(Screen.BELAJAR)
            }
        }
        val box = FrameLayout(this).apply {
            background = roundedBg(
                if (isDone) tealBg else themed("#EAF4F2"), 10f
            )
            if (isDone) {
                addView(
                    icon(R.drawable.ic_check, 20, Color.WHITE, null),
                    FrameLayout.LayoutParams(
                        dp(20), dp(20), Gravity.CENTER
                    )
                )
            }
        }
        row.addView(box, LinearLayout.LayoutParams(dp(32), dp(32)))
        if (isDone) popIn(box)
        row.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
        row.addView(
            text(label, 14.5f, ink, bold = isDone),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        card.addView(row)
    }
    return card
}

/**
 * Terapkan preset Murottal anak-anak (v2.1.1): qari berizin
 * yang bacaannya pelan dan jelas, tempo diperlambat, ulangan
 * tiga kali. Bukan suara anak, dinyatakan jujur di UI.
 */
internal fun MainActivity.applyKidsMurottalPreset() {
    val preset = MurottalLogic.KidsPreset
    MurottalState.reciterId = preset.RECITER_ID
    MurottalState.speed = preset.SPEED
    MurottalState.repeats = preset.REPEATS
    murottalPrefs().edit()
        .putString("murottal_reciter", preset.RECITER_ID)
        .putFloat("murottal_speed", preset.SPEED)
        .putInt("murottal_repeats", preset.REPEATS)
        .apply()
    MurottalService.send(
        this,
        Intent(this, MurottalService::class.java).apply {
            action = MurottalService.ACTION_SET_SPEED
            putExtra(MurottalService.EXTRA_SPEED, preset.SPEED)
        }
    )
    MurottalService.send(
        this,
        Intent(this, MurottalService::class.java).apply {
            action = MurottalService.ACTION_SET_REPEAT
            putExtra(MurottalService.EXTRA_REPEATS, preset.REPEATS)
        }
    )
}

/** Kartu Murottal anak-anak untuk mode Pemula dan Anak. */
internal fun MainActivity.kidsMurottalCard(): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(themed("#EAF4F2"), 22f)
        setPadding(dp(18), dp(14), dp(18), dp(14))
    }
    card.addView(sectionHeader(
        R.drawable.ic_headphones, MurottalLogic.KidsPreset.LABEL
    ))
    card.addView(spacer(4))
    card.addView(text(
        MurottalLogic.KidsPreset.DESC +
            " Ketuk tombol putar besar pada surah pendek di " +
            "bawah untuk mulai mendengar sambil melihat ayatnya.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.4f) })
    return card
}

/** Kisi kartu surah pendek besar, dua kolom sama lebar. */
internal fun MainActivity.shortSurahGrid(bigPlay: Boolean): View {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    val colors = listOf(
        "#DFF3E4", "#FFF3D6", "#E3D9F7", "#FDE8E8",
        "#EAF4F2", "#FFF8E6"
    )
    val surahs = KidsLearning.SHORT_SURAHS
    var i = 0
    while (i < surahs.size) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (col in 0..1) {
            val number = surahs.getOrNull(i + col)
            if (number == null) {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            } else {
                val info = QuranData.surah(number)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    background = roundedBg(
                        themed(colors[(i + col) % colors.size]), 20f
                    )
                    setPadding(dp(12), dp(12), dp(12), dp(12))
                    contentDescription = "Surah ${info.latinName}"
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { openQuran(number, 1) }
                }
                card.addView(arabicText(
                    info.arabicName, 24f, greenText
                ).apply { gravity = Gravity.CENTER })
                card.addView(text(
                    info.latinName, 14.5f, ink, bold = true
                ).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                })
                card.addView(text(
                    "${info.ayahCount} ayat", 12f, muted
                ).apply { gravity = Gravity.CENTER })
                if (bigPlay) {
                    card.addView(spacer(8))
                    val play = FrameLayout(this).apply {
                        background = roundedBg(tealBg, 999f)
                        contentDescription =
                            "Dengar surah ${info.latinName}"
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            // Murottal anak-anak: tempo pelan,
                            // surah pendek diulang tiga kali,
                            // layar tetap di ayat yang dibaca.
                            applyKidsMurottalPreset()
                            openQuran(number, 1)
                            playMurottal(
                                number, 1, 1, info.ayahCount,
                                sessionRepeats =
                                    MurottalLogic.KidsPreset.REPEATS
                            )
                        }
                        addView(
                            icon(
                                R.drawable.ic_play, 26,
                                Color.WHITE, null
                            ),
                            FrameLayout.LayoutParams(
                                dp(26), dp(26), Gravity.CENTER
                            )
                        )
                    }
                    card.addView(
                        play,
                        LinearLayout.LayoutParams(dp(56), dp(56))
                    )
                }
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                lp.setMargins(
                    if (col == 0) 0 else dp(5), 0,
                    if (col == 0) dp(5) else 0, 0
                )
                row.addView(card, lp)
            }
        }
        box.addView(row)
        if (i + 2 < surahs.size) box.addView(spacer(10))
        i += 2
    }
    return box
}

/** Bagian mode Pemula: langkah, surah pendek, huruf bertahap. */
internal fun MainActivity.beginnerSection(): View {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    box.addView(text(
        "Baru mulai membaca Al-Qur'an? Ikuti langkah kecil " +
            "ini. Warna tajwid membantu melihat hukum bacaan.",
        13.5f, ink
    ).apply { setLineSpacing(0f, 1.4f) })
    box.addView(spacer(12))
    box.addView(starsCard("Capaian belajarku"))
    box.addView(spacer(12))
    box.addView(dailyStepsCard(
        LearnMode.PEMULA, KidsLearning.BEGINNER_STEPS
    ))
    box.addView(spacer(14))
    box.addView(sectionHeader(
        R.drawable.ic_book, "Surah pendek pilihan"
    ))
    box.addView(spacer(4))
    box.addView(text(
        "Mulai dari surah yang pendek dan sering dibaca.",
        12.5f, muted
    ))
    box.addView(spacer(10))
    box.addView(kidsMurottalCard())
    box.addView(spacer(10))
    box.addView(shortSurahGrid(bigPlay = true))
    box.addView(spacer(14))
    box.addView(sectionHeader(
        R.drawable.ic_star, "Kenali huruf dan harakat"
    ))
    box.addView(spacer(10))
    for (step in KidsLearning.HARAKAT_STEPS) {
        box.addView(belajarMenuRow(
            R.drawable.ic_book, step.title,
            step.desc, "#EAF4F2", teal
        ) {
            state.tajwidLessonId = step.lessonId
            state.tajwidLessonPage = 0
            showScreen(Screen.TAJWID_LESSON)
        })
        box.addView(spacer(8))
    }
    return box
}

/** Bagian mode Anak: kartu besar, bintang, huruf hijaiyah. */
internal fun MainActivity.kidsSection(): View {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    box.addView(text(
        "Ayo membaca Al-Qur'an dengan gembira. Pilih surah " +
            "pendek, dengar bacaannya, lalu ikuti pelan-pelan.",
        14f, ink
    ).apply { setLineSpacing(0f, 1.4f) })
    box.addView(spacer(12))
    box.addView(starsCard("Bintangku"))
    box.addView(spacer(12))
    box.addView(dailyStepsCard(
        LearnMode.ANAK, KidsLearning.KIDS_STEPS
    ))
    box.addView(spacer(14))
    box.addView(sectionHeader(
        R.drawable.ic_headphones, "Surah pendekku"
    ))
    box.addView(spacer(4))
    box.addView(text(
        "Ketuk kartu untuk membaca, ketuk tombol putar " +
            "besar untuk mendengar.",
        12.5f, muted
    ))
    box.addView(spacer(10))
    box.addView(kidsMurottalCard())
    box.addView(spacer(10))
    box.addView(shortSurahGrid(bigPlay = true))
    box.addView(spacer(14))
    box.addView(sectionHeader(
        R.drawable.ic_star, "Huruf hijaiyah"
    ))
    box.addView(spacer(4))
    box.addView(text(
        "Kenali empat huruf dulu, lalu lanjut kelompok " +
            "berikutnya.",
        12.5f, muted
    ))
    box.addView(spacer(10))
    val colors = listOf(
        "#DFF3E4", "#FFF3D6", "#E3D9F7", "#FDE8E8"
    )
    for ((groupIndex, group) in
        KidsLearning.HIJAIYAH_GROUPS.withIndex()) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((index, letter) in group.withIndex()) {
            val name = KidsLearning.HIJAIYAH_NAMES[letter] ?: ""
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                background = roundedBg(
                    themed(colors[(groupIndex + index) % colors.size]),
                    18f
                )
                setPadding(dp(6), dp(10), dp(6), dp(10))
                contentDescription = "Huruf $name"
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    toast("Huruf $name")
                }
            }
            cell.addView(arabicText(letter, 30f, greenText).apply {
                gravity = Gravity.CENTER
            })
            cell.addView(text(name, 12f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            })
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(
                if (index == 0) 0 else dp(4), 0,
                if (index == group.lastIndex) 0 else dp(4), 0
            )
            row.addView(cell, lp)
        }
        box.addView(row)
        box.addView(spacer(8))
    }
    box.addView(text(
        "Belajar paling baik tetap bersama orang tua atau " +
            "guru ngaji. Aplikasi ini teman berlatih di rumah.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.4f) })
    return box
}

internal fun MainActivity.buildBelajar(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Belajar") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    col.addView(text(
        "Al-Qur'an, Asmaul Husna, kalender Masehi & Hijriah, " +
            "dan pengingat " +
            "puasa sunnah. Semuanya bisa dibaca tanpa internet.",
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(14))
    // Mode Belajar (v2.1): Biasa untuk pengguna lama, Pemula
    // dan Anak dengan langkah kecil dan kartu besar berwarna.
    col.addView(learnModeSelector())
    col.addView(spacer(14))
    when (learnMode()) {
        LearnMode.PEMULA -> {
            col.addView(beginnerSection())
            col.addView(spacer(14))
        }
        LearnMode.ANAK -> {
            col.addView(kidsSection())
            col.addView(spacer(14))
        }
        LearnMode.BIASA -> Unit
    }

    val dayOfYear = LocalDate.now().dayOfYear

    // Ayat harian
    val (verseSurah, verseAyah) = BelajarData.verseForDay(dayOfYear)
    val verseInfo = QuranData.surah(verseSurah)
    val verseCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
        contentDescription = Lang.tr("Ayat harian, buka Al-Qur'an")
        isClickable = true
        isFocusable = true
        setOnClickListener { openQuran(verseSurah, verseAyah) }
    }
    verseCard.addView(text("AYAT HARIAN", 11.5f, goldOnGreen, bold = true))
    verseCard.addView(spacer(8))
    val arabicVerse = quranArabic()[verseSurah]?.getOrNull(verseAyah - 1)
    if (arabicVerse != null) {
        verseCard.addView(arabicText(
            QuranData.displayAyahText(verseSurah, verseAyah, arabicVerse),
            22f, Color.WHITE
        ))
        verseCard.addView(spacer(10))
    }
    val translationVerse =
        quranTranslation()[verseSurah]?.getOrNull(verseAyah - 1)
    if (translationVerse != null) {
        verseCard.addView(text(translationVerse, 13.5f, Color.WHITE).apply {
            setLineSpacing(0f, 1.35f)
        })
        verseCard.addView(spacer(8))
    }
    verseCard.addView(text(
        "QS. ${verseInfo.latinName} ayat $verseAyah",
        12f, themed("#CFE8D8"), bold = true
    ))
    col.addView(verseCard)
    col.addView(spacer(14))

    // Menu belajar
    val lastRead = store().quranLastRead()
    val lastReadLabel = if (lastRead != null) {
        val info = QuranData.surah(lastRead.first)
        "Terakhir: ${info.latinName} ayat ${lastRead.second}"
    } else {
        "114 surah dengan terjemahan Bahasa Indonesia"
    }
    col.addView(text("Pilih belajar", 17f, ink, bold = true))
    col.addView(spacer(10))
    col.addView(belajarMenuRow(
        R.drawable.ic_book, "Al-Qur'an", lastReadLabel,
        "#DFF3E4", greenText
    ) { showScreen(Screen.QURAN_LIST) })
    col.addView(spacer(10))
    col.addView(belajarMenuRow(
        R.drawable.ic_search, "Cari Ayat, Mushaf & Tafsir",
        "Cari kata, baca per halaman mushaf, tafsir Jalalayn",
        "#EAF4F2", teal
    ) { showScreen(Screen.QURAN_SEARCH) })
    col.addView(spacer(10))
    col.addView(belajarMenuRow(
        R.drawable.ic_star, "Asmaul Husna",
        "99 nama Allah dan artinya", "#FFF3D6",
        themed("#9A6B12")
    ) { showScreen(Screen.ASMAUL) })
    col.addView(spacer(10))
    col.addView(belajarMenuRow(
        R.drawable.ic_book, "Belajar Tajwid",
        if (Lang.english) {
            "Rules of recitation, step by step with a quiz"
        } else {
            "Hukum bacaan bertahap, lengkap dengan kuis"
        },
        "#EAF4F2", teal
    ) { goBackOr(Screen.TAJWID) })
    col.addView(spacer(10))
    val hafalanState = hafalanState()
    val murajaahCount = HafalanLogic.murajaahHariIni(
        hafalanState, LocalDate.now()
    ).size
    col.addView(belajarMenuRow(
        R.drawable.ic_repeat, "Hafalan & Murajaah",
        when {
            hafalanState.targets.isEmpty() ->
                "Hafal ayat demi ayat, diingatkan pelan-pelan"
            murajaahCount > 0 ->
                "$murajaahCount ayat murajaah hari ini"
            else -> "Murajaah hari ini sudah selesai"
        },
        "#EAF4F2", teal
    ) { showScreen(Screen.HAFALAN) })
    col.addView(spacer(10))
    val hijriToday = BelajarLogic.hijriOf(LocalDate.now())
    col.addView(belajarMenuRow(
        R.drawable.ic_calendar, "Kalender & Penetapan",
        "Penetapan Ramadhan, Syawal, Dzulhijjah dan imsakiyah • " +
            "hari ini ${hijriToday.label()}",
        "#E3D9F7", themed("#5B4B8A")
    ) { showScreen(Screen.HIJRI_CALENDAR) })
    col.addView(spacer(14))

    // Hadits harian
    val hadith = BelajarData.hadithForDay(dayOfYear)
    val hadithCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    hadithCard.addView(text("HADITS HARIAN", 11.5f, teal, bold = true))
    hadithCard.addView(spacer(8))
    hadithCard.addView(arabicText(hadith.arabic, 20f))
    hadithCard.addView(spacer(10))
    hadithCard.addView(text(hadith.translation, 13.5f, ink).apply {
        setLineSpacing(0f, 1.35f)
    })
    hadithCard.addView(spacer(8))
    hadithCard.addView(text(hadith.source, 12f, muted, bold = true))
    col.addView(hadithCard)
    col.addView(spacer(14))

    // Puasa sunnah
    val settings = AdhanSettings(this)
    val (nextFastDate, nextFastReason) =
        BelajarLogic.nextFastingDay(LocalDate.now())
    val fastCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    fastCard.addView(sectionHeader(R.drawable.ic_moon, "Puasa sunnah"))
    fastCard.addView(spacer(6))
    val todayReason = BelajarLogic.fastingReason(LocalDate.now())
    fastCard.addView(text(
        if (todayReason != null) {
            "Hari ini $todayReason. Semoga puasanya lancar."
        } else {
            "Berikutnya: $nextFastReason, ${gregorianLabel(nextFastDate)} " +
                "(${BelajarLogic.hijriOf(nextFastDate).label()})."
        },
        13f, ink
    ).apply { setLineSpacing(0f, 1.35f) })
    fastCard.addView(spacer(4))
    fastCard.addView(text(
        "Senin, Kamis, dan Ayyamul Bidh (13-15 Hijriah). " +
            "Pengingat berbunyi pukul 19.30 malam sebelumnya.",
        12f, muted
    ))
    fastCard.addView(switchRow(
        "Ingatkan puasa sunnah", settings.fastingReminderEnabled
    ) { on ->
        settings.fastingReminderEnabled = on
        ensureNotificationPermission()
        AdhanScheduler.scheduleAll(this)
        toast(
            if (on) "Pengingat puasa sunnah aktif"
            else "Pengingat puasa sunnah mati"
        )
    })
    col.addView(fastCard)
    col.addView(spacer(14))
    col.addView(text(
        "Terjemahan Al-Qur'an dari Kementerian Agama RI. " +
            "Tanggal Hijriah " +
            "hasil perhitungan dapat berbeda 1 hari dari " +
            "penetapan resmi.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return scroll
}
