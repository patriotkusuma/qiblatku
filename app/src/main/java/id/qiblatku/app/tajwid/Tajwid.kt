package id.qiblatku.app.tajwid

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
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
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Belajar tajwid: pelajaran, kuis, contoh, warna kata utuh.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/**
 * Alert informasi tajwid (revisi v2.1.2): potongan ayat
 * yang ditekan tampil utuh menyambung dari kanan dengan
 * kata hukum berwarna, nama hukum bahasa awam, cara
 * membaca langkah demi langkah, contoh lain, tombol
 * dengar ayat ini tetap di tempat, dan tautan pelajaran.
 * Dari legenda, contoh ayat pelajaran terkait yang tampil.
 */
internal fun MainActivity.showTajwidRuleDialog(
    group: TajwidHighlight.Group, rule: String,
    ayahText: String? = null, wordStart: Int = -1,
    wordEnd: Int = -1, surah: Int = 0, ayah: Int = 0
) {
    val lesson = TajwidData.lesson(group.lessonId)
    val colors = readingColors()
    val ruleColor = Color.parseColor(
        if (colors.dark) group.darkHex else group.lightHex
    )
    // Potongan ayat: dari kata yang ditekan, atau contoh
    // pertama pelajaran terkait bila dari legenda.
    val example = lesson?.examples?.firstOrNull()
    val excerpt: TajwidHighlight.Excerpt?
    val excerptSurah: Int
    val excerptAyah: Int
    if (ayahText != null && wordStart >= 0) {
        excerpt = TajwidHighlight.excerptAround(
            ayahText, wordStart, wordEnd
        )
        excerptSurah = surah
        excerptAyah = ayah
    } else if (example != null) {
        val at = example.arabic.indexOf(example.highlight)
        excerpt = TajwidHighlight.excerptAround(
            example.arabic,
            if (at >= 0) at else 0,
            if (at >= 0) at + example.highlight.length else 1
        )
        excerptSurah = example.surah
        excerptAyah = example.ayah
    } else {
        excerpt = null
        excerptSurah = 0
        excerptAyah = 0
    }

    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    // Chip nama kelompok hukum dengan titik warnanya.
    val chipRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val chip = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(colors.bg, 999f)
        setPadding(dp(12), dp(7), dp(12), dp(7))
    }
    chip.addView(
        View(this).apply {
            background = roundedBg(ruleColor, 999f)
        },
        LinearLayout.LayoutParams(dp(14), dp(14))
    )
    chip.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    chip.addView(text(group.label, 12.5f, colors.ink, bold = true))
    chipRow.addView(chip)
    box.addView(chipRow)
    box.addView(spacer(10))
    box.addView(
        text(Lang.tr(group.plain), 14.5f, ink)
            .apply { setLineSpacing(0f, 1.5f) }
    )

    if (excerpt != null && excerpt.text.isNotBlank()) {
        box.addView(spacer(14))
        box.addView(text(
            if (excerpt.wholeAyah) {
                "Ayatnya"
            } else {
                "Potongan ayatnya"
            },
            12f, colors.accent, bold = true
        ))
        box.addView(spacer(6))
        val ayahCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(colors.bg, 20f)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        // Kalimat utuh menyambung dari kanan; hanya kata
        // hukumnya yang berwarna, tanpa kotak pemotong.
        val excerptView = arabicText(
            excerpt.text, 28f, colors.ink
        )
        if (excerpt.highlightEnd > excerpt.highlightStart) {
            val spannable =
                android.text.SpannableString(excerpt.text)
            spannable.setSpan(
                android.text.style.ForegroundColorSpan(ruleColor),
                excerpt.highlightStart, excerpt.highlightEnd,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            excerptView.text = spannable
        }
        ayahCard.addView(excerptView)
        if (excerptSurah in 1..114 && excerptAyah >= 1) {
            val info = QuranData.surah(excerptSurah)
            ayahCard.addView(spacer(8))
            ayahCard.addView(text(
                "QS. ${info.latinName} ayat $excerptAyah",
                12.5f, colors.muted, bold = true
            ))
        }
        box.addView(ayahCard)
    }

    box.addView(spacer(14))
    box.addView(sectionHeader(
        R.drawable.ic_headphones, "Cara membacanya"
    ))
    for ((index, step) in
        TajwidHighlight.howToRead(group, rule).withIndex()) {
        box.addView(spacer(8))
        box.addView(tajwidPointRow(
            index + 1, Lang.tr(step), teal, "#EAF4F2"
        ))
    }

    // Contoh lain dari pelajaran terkait, bila ada.
    val other = lesson?.examples?.firstOrNull {
        it.surah != excerptSurah || it.ayah != excerptAyah
    }
    if (other != null) {
        box.addView(spacer(14))
        box.addView(text(
            "Contoh lain", 12f, colors.accent, bold = true
        ))
        box.addView(spacer(6))
        val otherCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(colors.bg, 20f)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }
        val otherView = arabicText(other.arabic, 24f, colors.ink)
        val at = other.arabic.indexOf(other.highlight)
        if (at >= 0 && other.highlight.isNotBlank()) {
            val word = TajwidHighlight.expandToWord(
                other.arabic, at, at + other.highlight.length
            )
            if (!word.isEmpty()) {
                val spannable =
                    android.text.SpannableString(other.arabic)
                spannable.setSpan(
                    android.text.style.ForegroundColorSpan(
                        ruleColor
                    ),
                    word.first, word.last + 1,
                    android.text.Spannable
                        .SPAN_EXCLUSIVE_EXCLUSIVE
                )
                otherView.text = spannable
            }
        }
        otherCard.addView(otherView)
        otherCard.addView(spacer(6))
        val otherInfo = QuranData.surah(other.surah)
        otherCard.addView(text(
            "${other.transliteration} • QS. " +
                "${otherInfo.latinName} ayat ${other.ayah}",
            12.5f, colors.muted
        ).apply { setLineSpacing(0f, 1.4f) })
        box.addView(otherCard)
    }

    box.addView(spacer(12))
    box.addView(
        text(
            Lang.tr(
                "Warna hanya membantu melihat hukum yang " +
                    "terbaca dari tulisan. Bacaan yang " +
                    "bergantung pada tempat berhenti tetap " +
                    "perlu dicek ke guru."
            ),
            12f, muted
        ).apply { setLineSpacing(0f, 1.45f) }
    )

    // Dengar ayat ini tetap di tempat: audio diputar di
    // alert ini juga, tanpa pindah layar; ketuk lagi
    // untuk berhenti.
    if (excerptSurah in 1..114 && excerptAyah >= 1) {
        box.addView(spacer(14))
        var listening = false
        lateinit var listenBtn: Button
        fun refreshListen() {
            val active = listening &&
                MurottalState.surah == excerptSurah &&
                MurottalState.ayah == excerptAyah &&
                (MurottalState.playing || MurottalState.loading ||
                    MurottalState.paused)
            listenBtn.text = Lang.tr(
                if (active) {
                    "Berhenti"
                } else {
                    "Dengar ayat ini"
                }
            )
        }
        listenBtn = actionButton(
            "Dengar ayat ini", R.drawable.ic_play,
            tealBg, Color.WHITE
        ) {
            val active = listening &&
                MurottalState.surah == excerptSurah &&
                MurottalState.ayah == excerptAyah &&
                (MurottalState.playing || MurottalState.loading ||
                    MurottalState.paused)
            if (active) {
                MurottalService.send(
                    this,
                    Intent(this, MurottalService::class.java)
                        .setAction(MurottalService.ACTION_STOP)
                )
                listening = false
            } else {
                listening = true
                playMurottal(
                    excerptSurah, excerptAyah,
                    excerptAyah, excerptAyah,
                    sessionRepeats = 1,
                    touchReadingPosition = false
                )
            }
            listenBtn.postDelayed({ refreshListen() }, 600)
        }
        box.addView(listenBtn)
    }

    val scroll = ScrollView(this).apply { addView(box) }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr(rule))
        .setView(scroll)
        .setPositiveButton(
            Lang.tr("Buka pelajaran tajwid")
        ) { _, _ ->
            if (lesson != null) {
                state.tajwidLessonId = lesson.id
                state.tajwidLessonPage = 0
                showScreen(Screen.TAJWID_LESSON)
            }
        }
        .setNegativeButton(Lang.tr("Tutup"), null)
        .show()
}

/** Legenda warna tajwid: chip warna + nama, ketuk untuk penjelasan. */
internal fun MainActivity.tajwidLegendCard(colors: ReadingColors): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(colors.card, 20f)
        setPadding(dp(16), dp(12), dp(16), dp(12))
    }
    card.addView(text(
        "Arti warna tajwid", 14.5f, colors.ink, bold = true
    ))
    card.addView(spacer(4))
    card.addView(text(
        "Warna pada kata membantu melihat hukumnya, ayatnya " +
            "tetap utuh menyambung. Ketuk kata berwarna untuk " +
            "penjelasan singkatnya.",
        12f, colors.muted
    ))
    card.addView(spacer(8))
    val groups = TajwidHighlight.Group.entries
    var i = 0
    while (i < groups.size) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (col in 0..1) {
            val group = groups.getOrNull(i + col)
            if (group == null) {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            } else {
                val chip = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = roundedBg(colors.bg, 14f)
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    minimumHeight = dp(44)
                    contentDescription = group.label
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        showTajwidRuleDialog(group, group.label)
                    }
                }
                val dot = View(this).apply {
                    background = roundedBg(
                        Color.parseColor(
                            if (colors.dark) group.darkHex
                            else group.lightHex
                        ),
                        999f
                    )
                }
                chip.addView(
                    dot, LinearLayout.LayoutParams(dp(16), dp(16))
                )
                chip.addView(View(this),
                    LinearLayout.LayoutParams(dp(8), 1))
                chip.addView(
                    text(
                        group.label, 12f, colors.ink, bold = true
                    ).apply { maxLines = 2 },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                lp.setMargins(
                    if (col == 0) 0 else dp(4), 0,
                    if (col == 0) dp(4) else 0, 0
                )
                row.addView(chip, lp)
            }
        }
        card.addView(row)
        if (i + 2 < groups.size) card.addView(spacer(8))
        i += 2
    }
    return card
}

internal fun MainActivity.tajwidPrefs() =
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

internal fun MainActivity.tajwidDoneIds(): Set<String> =
    tajwidPrefs().getStringSet("tajwid_done_ids", emptySet())
        ?: emptySet()

internal fun MainActivity.tajwidLessonIcon(lessonId: String): Int = when (lessonId) {
    "pengantar" -> R.drawable.ic_book
    "makhraj" -> R.drawable.ic_mic
    "sifat-huruf" -> R.drawable.ic_volume
    "nun-sakinah", "mim-sakinah" -> R.drawable.ic_headphones
    "idgham" -> R.drawable.ic_repeat
    "hamzah-washal-lam" -> R.drawable.ic_list_music
    "mad", "mad-cabang" -> R.drawable.ic_gauge
    "qalqalah-tafkhim", "qalqalah" -> R.drawable.ic_bell_ring
    "tafkhim-tarqiq", "lam-jalalah", "ra" -> R.drawable.ic_volume
    "waqaf", "waqaf-ibtida" -> R.drawable.ic_pause
    "tanda-mushaf" -> R.drawable.ic_pin
    "bacaan-khusus-hafs" -> R.drawable.ic_star
    "latihan-baca" -> R.drawable.ic_flame
    "latihan-talaqqi" -> R.drawable.ic_users
    "glosarium" -> R.drawable.ic_list_music
    else -> R.drawable.ic_book
}

internal fun MainActivity.tajwidAchievement(doneCount: Int, total: Int): String =
    when {
        doneCount == 0 ->
            if (Lang.english) "Just starting" else "Baru mulai"
        doneCount >= total ->
            if (Lang.english) {
                "All lessons done — keep reviewing with a teacher"
            } else {
                "Semua pelajaran selesai — tetap murajaah dengan guru"
            }
        doneCount * 2 >= total ->
            if (Lang.english) "Halfway there" else "Sudah separuh jalan"
        else ->
            if (Lang.english) "On your way" else "Sedang berjalan"
    }

/** Kartu ringkas satu pelajaran di daftar tajwid (v2.0.4). */
internal fun MainActivity.tajwidLessonRow(
    lesson: TajwidLesson, number: Int, isDone: Boolean,
    stageBg: String, stageAccent: Int, action: () -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        minimumHeight = dp(76)
        contentDescription =
            if (Lang.english) lesson.titleEn else lesson.title
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
    }
    row.addView(
        iconCircle(
            if (isDone) {
                R.drawable.ic_check
            } else {
                tajwidLessonIcon(lesson.id)
            },
            46, 23,
            themed(if (isDone) "#DFF3E4" else stageBg),
            if (isDone) greenText else stageAccent
        ),
        LinearLayout.LayoutParams(dp(46), dp(46))
    )
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    texts.addView(text(
        "$number. " +
            if (Lang.english) lesson.titleEn else lesson.title,
        15.5f, ink, bold = true
    ).apply {
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        setLineSpacing(0f, 1.3f)
    })
    texts.addView(spacer(3))
    texts.addView(text(
        if (Lang.english) lesson.summaryEn else lesson.summary,
        12.5f, muted
    ).apply {
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        setLineSpacing(0f, 1.35f)
    })
    texts.addView(spacer(7))
    val meta = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    meta.addView(tajwidChip(
        if (Lang.english) {
            "${lesson.examples.size} examples"
        } else {
            "${lesson.examples.size} contoh ayat"
        },
        stageBg, stageAccent
    ))
    meta.addView(View(this), LinearLayout.LayoutParams(dp(6), 1))
    meta.addView(tajwidChip(
        when {
            isDone && Lang.english -> "Done"
            isDone -> "Selesai"
            Lang.english -> "Not yet"
            else -> "Belum selesai"
        },
        if (isDone) "#DFF3E4" else "#FFF8E6",
        if (isDone) greenText else themed("#9A6B12")
    ))
    texts.addView(meta)
    row.addView(
        texts,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    row.addView(
        icon(R.drawable.ic_chevron_right, 22, muted, null),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    return row
}

internal fun MainActivity.buildTajwid(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Belajar Tajwid") {
        goBackOr(Screen.BELAJAR)
    })
    col.addView(spacer(6))
    col.addView(text(
        if (Lang.english) {
            "Step-by-step tajwid for the Hafs reading used in " +
                "Indonesian mushafs. Learning tajwid is best " +
                "with a teacher (talaqqi); this helps you " +
                "understand the rules and practise on your own."
        } else {
            "Tajwid bertahap untuk bacaan riwayat Hafs yang " +
                "dipakai mushaf Indonesia. Belajar tajwid " +
                "terbaik tetap talaqqi dengan guru; aplikasi " +
                "ini membantu memahami aturan dan latihan mandiri."
        },
        12.5f, muted
    ).apply { setPadding(dp(54), 0, 0, 0) })
    col.addView(spacer(12))

    // Kartu kemajuan: capaian sederhana dan batang kemajuan.
    val done = tajwidDoneIds()
    val total = TajwidData.LESSONS.size
    val doneCount = TajwidData.LESSONS.count { it.id in done }
    val percent = TajwidData.progressPercent(done)
    val hero = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    hero.addView(text(
        if (Lang.english) "YOUR LEARNING MAP" else "PETA BELAJARMU",
        11.5f, goldOnGreen, bold = true
    ))
    hero.addView(spacer(6))
    hero.addView(text(
        if (Lang.english) {
            "$doneCount of $total lessons done ($percent%)"
        } else {
            "$doneCount dari $total pelajaran selesai ($percent%)"
        },
        18f, Color.WHITE, bold = true
    ))
    hero.addView(spacer(4))
    hero.addView(text(
        tajwidAchievement(doneCount, total) +
            if (Lang.english) {
                " • ${TajwidData.QUIZ.size} quiz questions • " +
                    "${TajwidData.GLOSSARY.size} glossary terms"
            } else {
                " • ${TajwidData.QUIZ.size} soal kuis • " +
                    "${TajwidData.GLOSSARY.size} istilah glosarium"
            },
        12.5f, themed("#CFE8D8")
    ))
    hero.addView(spacer(10))
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#2C4A3E"), 8f)
    }
    val filled = View(this).apply {
        background = roundedBg(gold, 8f)
    }
    val empty = View(this)
    bar.addView(
        filled,
        LinearLayout.LayoutParams(0, dp(10), percent.coerceAtLeast(1).toFloat())
    )
    bar.addView(
        empty,
        LinearLayout.LayoutParams(
            0, dp(10), (100 - percent).coerceAtLeast(1).toFloat()
        )
    )
    hero.addView(bar)
    col.addView(hero)
    col.addView(spacer(12))
    col.addView(searchBox(
        if (Lang.english) "Search lessons..." else "Cari pelajaran...",
        state.tajwidQuery
    ) { query ->
        state.tajwidQuery = query
        refreshTajwidList()
    })
    col.addView(spacer(12))
    val listBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    state.tajwidListBox = listBox
    col.addView(listBox)
    refreshTajwidList()
    return scroll
}

internal fun MainActivity.refreshTajwidList() {
    val col = state.tajwidListBox ?: return
    col.removeAllViews()
    val done = tajwidDoneIds()
    val last = tajwidPrefs().getString("tajwid_last", null)
    if (last != null && TajwidData.lesson(last) != null &&
        state.tajwidQuery.isBlank()
    ) {
        val lesson = TajwidData.lesson(last)!!
        col.addView(belajarMenuRow(
            R.drawable.ic_history,
            if (Lang.english) "Continue learning" else "Lanjutkan belajar",
            if (Lang.english) lesson.titleEn else lesson.title,
            "#DFF3E4", greenText
        ) {
            state.tajwidLessonId = lesson.id
            showScreen(Screen.TAJWID_LESSON)
        })
        col.addView(spacer(10))
    }
    val lessons = TajwidData.search(state.tajwidQuery)
    if (lessons.isEmpty()) {
        col.addView(text(
            if (Lang.english) {
                "No lessons match your search."
            } else {
                "Tidak ada pelajaran yang cocok dengan pencarian."
            },
            13.5f, muted
        ).apply { gravity = Gravity.CENTER })
        col.addView(spacer(10))
    }
    // Peta belajar bertahap: pita tahap berwarna lalu kartu
    // ringkas per pelajaran (v2.0.4, tidak menumpuk teks).
    for ((stageIndex, stageNames) in TajwidData.STAGES.withIndex()) {
        val stageLessons = lessons.filter { it.stage == stageIndex + 1 }
        if (stageLessons.isEmpty()) continue
        val stageDone = TajwidData.lessonsInStage(stageIndex + 1)
            .count { it.id in done }
        val stageTotal = TajwidData.lessonsInStage(stageIndex + 1).size
        val (stageBg, stageAccent) =
            tajwidStageColors(stageIndex + 1)
        val band = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(themed(stageBg), 16f)
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        band.addView(
            icon(R.drawable.ic_compass, 20, stageAccent, null),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        band.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        band.addView(
            text(
                if (Lang.english) {
                    stageNames.second
                } else {
                    stageNames.first
                },
                14.5f, ink, bold = true
            ),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        band.addView(tajwidChip(
            "$stageDone/$stageTotal", "#FFF8E6", stageAccent
        ))
        col.addView(band)
        col.addView(spacer(10))
        for (lesson in stageLessons) {
            val isDone = lesson.id in done
            val number = TajwidData.LESSONS.indexOf(lesson) + 1
            col.addView(tajwidLessonRow(
                lesson, number, isDone, stageBg, stageAccent
            ) {
                state.tajwidLessonId = lesson.id
                showScreen(Screen.TAJWID_LESSON)
            })
            col.addView(spacer(10))
        }
        col.addView(spacer(6))
    }
    val best = tajwidPrefs().getInt("tajwid_quiz_best", -1)
    col.addView(belajarMenuRow(
        R.drawable.ic_flask,
        if (Lang.english) "Quiz practice" else "Latihan kuis",
        if (best >= 0) {
            if (Lang.english) {
                "Best score $best of ${TajwidData.QUIZ.size}. " +
                    "Tap to practise again."
            } else {
                "Skor terbaik $best dari ${TajwidData.QUIZ.size}. " +
                    "Ketuk untuk latihan lagi."
            }
        } else if (Lang.english) {
            "Recognise the rule in verse fragments."
        } else {
            "Kenali hukum tajwid pada potongan ayat."
        },
        "#E3D9F7", themed("#5B4B8A")
    ) {
        state.tajwidQuizLessonId = null
        state.tajwidQuizIndex = 0
        state.tajwidQuizScore = 0
        state.tajwidQuizAnswered = null
        showScreen(Screen.TAJWID_QUIZ)
    })
    col.addView(spacer(14))
    col.addView(text(
        if (Lang.english) {
            "Content sources, rewritten in plain language: " +
                "classical works by Makki ibn Abi Talib " +
                "(d. 437 AH), ad-Dani (d. 444 AH), as-Sajawandi " +
                "(d. 560 AH), ash-Shatibi (d. 590 AH), Ibn " +
                "al-Jazari (d. 833 AH), Zakariya al-Ansari " +
                "(d. 926 AH), Mulla 'Ali al-Qari (d. 1014 AH), " +
                "and al-Jamzuri (Tuhfatul Athfal, completed " +
                "1198 AH). The Indonesian Standard Mushaf and " +
                "the LPMQ transliteration guide (2007) are " +
                "cross-references for signs and spelling only; " +
                "their text is not copied. Each lesson names " +
                "its own sources."
        } else {
            "Sumber isi, ditulis ulang bahasa awam: karya " +
                "klasik Makki ibn Abi Thalib (w. 437 H), " +
                "ad-Dani (w. 444 H), as-Sajawandi (w. 560 H), " +
                "asy-Syathibi (w. 590 H), Ibn al-Jazari " +
                "(w. 833 H), Zakariya al-Anshari (w. 926 H), " +
                "Mulla 'Ali al-Qari (w. 1014 H), dan al-Jamzuri " +
                "(Tuhfatul Athfal, selesai 1198 H). Mushaf " +
                "Standar Indonesia dan Pedoman Tajwid " +
                "Transliterasi LPMQ (2007) hanya rujukan " +
                "silang tanda dan ejaan; teksnya tidak " +
                "disalin. Setiap pelajaran menyebut " +
                "sumbernya sendiri."
        },
        12f, muted
    ).apply { setLineSpacing(0f, 1.4f) })
}

/**
 * Teks Arab besar contoh tajwid (v2.1.1): kalimat contoh
 * tampil utuh menyambung, sorotan mewarnai kata utuh yang
 * memuat hukumnya, tanpa kotak latar dan tanpa memecah huruf.
 */
internal fun MainActivity.tajwidHighlightedArabic(
    example: TajwidExample
): TextView {
    val colors = readingColors()
    val view = arabicText(example.arabic, 34f, colors.ink)
    val start = example.arabic.indexOf(example.highlight)
    if (start >= 0 && example.highlight.isNotBlank()) {
        val word = TajwidHighlight.expandToWord(
            example.arabic, start, start + example.highlight.length
        )
        if (!word.isEmpty()) {
            val spannable =
                android.text.SpannableString(example.arabic)
            spannable.setSpan(
                android.text.style.ForegroundColorSpan(
                    colors.accent
                ),
                word.first, word.last + 1,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            view.text = spannable
        }
    }
    return view
}

/** Warna lembut + aksen per tahap belajar tajwid. */
internal fun MainActivity.tajwidStageColors(stage: Int): Pair<String, Int> =
    when (stage) {
        1 -> "#EAF4F2" to teal
        2 -> "#FFF3D6" to themed("#9A6B12")
        3 -> "#E3D9F7" to themed("#5B4B8A")
        else -> "#DFF3E4" to greenText
    }

/** Chip kecil berisi label pendek, misalnya nama hukum/tahap. */
internal fun MainActivity.tajwidChip(label: String, bgHex: String, fg: Int): View =
    text(label, 11.5f, fg, bold = true).apply {
        background = roundedBg(themed(bgHex), 999f)
        setPadding(dp(10), dp(5), dp(10), dp(5))
        maxLines = 1
    }

/** Baris poin bernomor: lingkaran angka + teks lega. */
internal fun MainActivity.tajwidPointRow(
    number: Int, body: String, accent: Int, bgHex: String
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(14), dp(12), dp(14), dp(12))
    }
    val badge = text(number.toString(), 13f, accent, bold = true)
        .apply {
            gravity = Gravity.CENTER
            background = roundedBg(themed(bgHex), 999f)
        }
    row.addView(badge, LinearLayout.LayoutParams(dp(28), dp(28)))
    row.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
    row.addView(
        text(body, 15f, ink).apply { setLineSpacing(0f, 1.55f) },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    return row
}
