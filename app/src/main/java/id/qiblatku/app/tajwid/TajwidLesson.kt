package id.qiblatku.app.tajwid

import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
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

internal class TajwidExampleHolder(
    val card: LinearLayout,
    val controls: LinearLayout,
    val status: TextView,
    val lessonId: String,
    val index: Int,
    val example: TajwidExample
)

/**
 * Pelajaran tajwid per halaman bagian (v2.0.4): inti satu
 * kalimat besar, materi poin pendek, contoh ayat satu per
 * halaman, ingat ini, lalu latihan dan kuis. Satu layar
 * tidak menumpuk semua teks; tombol Kembali/Lanjut dan
 * penanda Bagian x dari y memandu pembaca. Materi 21
 * pelajaran, kemajuan, dan kuis tidak berubah.
 */
internal fun MainActivity.buildTajwidLesson(): View {
    val lesson = state.tajwidLessonId?.let { TajwidData.lesson(it) }
        ?: TajwidData.LESSONS.first()
    if (state.tajwidLessonPageForId != lesson.id) {
        state.tajwidLessonPageForId = lesson.id
        state.tajwidLessonPage = 0
    }
    state.tajwidDisplayedLessonId = lesson.id
    tajwidPrefs().edit().putString("tajwid_last", lesson.id).apply()
    val paragraphs =
        if (Lang.english) lesson.bodyEn else lesson.body
    val isGlossary = lesson.id == "glosarium"
    val pages = TajwidReadingLogic.pages(
        paragraphs.size,
        lesson.examples.size,
        if (isGlossary) TajwidData.GLOSSARY.size else 0
    )
    val page = TajwidReadingLogic.clampPage(
        state.tajwidLessonPage, pages.size
    )
    state.tajwidLessonPage = page
    val kind = pages[page]
    val (stageBg, stageAccent) = tajwidStageColors(lesson.stage)
    val lessonNumber = TajwidData.LESSONS.indexOf(lesson) + 1
    val stageName = TajwidData.STAGES.getOrNull(lesson.stage - 1)
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader(
        if (Lang.english) lesson.titleEn else lesson.title
    ) { showScreen(Screen.TAJWID) })
    col.addView(spacer(10))
    // Chip pelajaran + tahap, lalu penanda kemajuan bagian.
    val chips = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    chips.addView(tajwidChip(
        if (Lang.english) {
            "Lesson $lessonNumber of ${TajwidData.LESSONS.size}"
        } else {
            "Pelajaran $lessonNumber dari ${TajwidData.LESSONS.size}"
        },
        stageBg, stageAccent
    ))
    chips.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
    chips.addView(tajwidChip(
        if (Lang.english) {
            stageName?.second ?: ""
        } else {
            stageName?.first ?: ""
        },
        "#FFF3D6", themed("#9A6B12")
    ))
    col.addView(chips)
    col.addView(spacer(12))
    val pageTitle = when (kind) {
        TajwidReadingLogic.PageKind.INTI ->
            if (Lang.english) "The main idea" else "Inti pelajaran"
        TajwidReadingLogic.PageKind.MATERI -> {
            val n = pages.take(page + 1).count {
                it == TajwidReadingLogic.PageKind.MATERI
            }
            if (Lang.english) {
                "Learn it step by step ($n)"
            } else {
                "Pelajari pelan-pelan ($n)"
            }
        }
        TajwidReadingLogic.PageKind.CONTOH -> {
            val n = pages.take(page + 1).count {
                it == TajwidReadingLogic.PageKind.CONTOH
            }
            if (Lang.english) {
                "Verse example $n"
            } else {
                "Contoh ayat $n"
            }
        }
        TajwidReadingLogic.PageKind.ISTILAH ->
            if (Lang.english) "Terms to know" else "Istilah yang perlu tahu"
        TajwidReadingLogic.PageKind.INGAT ->
            if (Lang.english) "Remember this" else "Ingat ini"
        TajwidReadingLogic.PageKind.LATIHAN ->
            if (Lang.english) "Practise now" else "Latihan sekarang"
    }
    col.addView(text(pageTitle, 20f, ink, bold = true))
    col.addView(spacer(4))
    col.addView(text(
        if (Lang.english) {
            "Part ${page + 1} of ${pages.size}"
        } else {
            "Bagian ${page + 1} dari ${pages.size}"
        },
        12.5f, muted, bold = true
    ))
    col.addView(spacer(8))
    // Batang kemajuan bagian: segmen sama lebar.
    val segments = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    for (i in pages.indices) {
        if (i > 0) {
            segments.addView(
                View(this), LinearLayout.LayoutParams(dp(4), 1)
            )
        }
        segments.addView(
            View(this).apply {
                background = roundedBg(
                    if (i <= page) stageAccent else themed("#F0E6D2"),
                    999f
                )
            },
            LinearLayout.LayoutParams(0, dp(6), 1f)
        )
    }
    col.addView(segments)
    col.addView(spacer(16))

    when (kind) {
        TajwidReadingLogic.PageKind.INTI -> {
            val hero = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(themed(stageBg), 24f)
                setPadding(dp(18), dp(18), dp(18), dp(18))
            }
            hero.addView(iconCircle(
                tajwidLessonIcon(lesson.id), 52, 26,
                cardColor, stageAccent
            ), LinearLayout.LayoutParams(dp(52), dp(52)))
            hero.addView(spacer(12))
            hero.addView(text(
                if (Lang.english) lesson.summaryEn else lesson.summary,
                19f, ink, bold = true
            ).apply { setLineSpacing(0f, 1.5f) })
            col.addView(hero)
            if (lesson.letters.isNotBlank()) {
                col.addView(spacer(14))
                col.addView(sectionHeader(
                    R.drawable.ic_book,
                    if (Lang.english) {
                        "Letters in this lesson"
                    } else {
                        "Huruf di pelajaran ini"
                    }
                ))
                col.addView(spacer(10))
                // Huruf dalam kisi baris tujuh agar pelajaran
                // berhuruf banyak tidak menumpuk satu baris.
                val letters = lesson.letters.split(" ")
                    .filter { it.isNotBlank() }
                val letterGrid = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                }
                for ((rowIndex, chunk) in
                    letters.chunked(7).withIndex()) {
                    if (rowIndex > 0) {
                        letterGrid.addView(spacer(8))
                    }
                    val letterRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                    }
                    val columns = maxOf(chunk.size, 4)
                    for (column in 0 until columns) {
                        if (column > 0) {
                            letterRow.addView(
                                View(this),
                                LinearLayout.LayoutParams(dp(8), 1)
                            )
                        }
                        val letter = chunk.getOrNull(column)
                        if (letter == null) {
                            letterRow.addView(
                                View(this),
                                LinearLayout.LayoutParams(
                                    0,
                                    ViewGroup.LayoutParams
                                        .WRAP_CONTENT,
                                    1f
                                )
                            )
                        } else {
                            val chip = arabicText(
                                letter, 24f, stageAccent
                            ).apply {
                                gravity = Gravity.CENTER
                                background =
                                    roundedBg(cardColor, 16f)
                                setPadding(
                                    dp(6), dp(2), dp(6), dp(6)
                                )
                            }
                            letterRow.addView(
                                chip,
                                LinearLayout.LayoutParams(
                                    0,
                                    ViewGroup.LayoutParams
                                        .WRAP_CONTENT,
                                    1f
                                )
                            )
                        }
                    }
                    letterGrid.addView(letterRow)
                }
                col.addView(letterGrid)
            }
            col.addView(spacer(14))
            col.addView(text(
                if (Lang.english) {
                    "This lesson is split into short parts. " +
                        "Tap Next and read one part at a time."
                } else {
                    "Pelajaran ini dibagi jadi bagian-bagian " +
                        "pendek. Ketuk Lanjut dan baca satu " +
                        "bagian setiap kali."
                },
                13.5f, muted
            ).apply { setLineSpacing(0f, 1.5f) })
            col.addView(spacer(12))
            val roadmap = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val quizCount = TajwidData.quizForLesson(lesson.id).size
            val roadmapItems = listOf(
                if (Lang.english) {
                    "${paragraphs.size} short parts"
                } else {
                    "${paragraphs.size} bagian materi"
                },
                if (isGlossary) {
                    if (Lang.english) {
                        "${TajwidData.GLOSSARY.size} terms"
                    } else {
                        "${TajwidData.GLOSSARY.size} istilah"
                    }
                } else if (Lang.english) {
                    "${lesson.examples.size} examples"
                } else {
                    "${lesson.examples.size} contoh ayat"
                },
                if (Lang.english) {
                    "$quizCount quiz questions"
                } else {
                    "$quizCount soal kuis"
                }
            )
            for ((index, item) in roadmapItems.withIndex()) {
                if (index > 0) {
                    roadmap.addView(
                        View(this),
                        LinearLayout.LayoutParams(dp(8), 1)
                    )
                }
                roadmap.addView(
                    text(item, 12f, stageAccent, bold = true).apply {
                        gravity = Gravity.CENTER
                        background = roundedBg(themed(stageBg), 14f)
                        setPadding(dp(6), dp(10), dp(6), dp(10))
                    },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            }
            col.addView(roadmap)
        }
        TajwidReadingLogic.PageKind.MATERI -> {
            val index = pages.take(page + 1).count {
                it == TajwidReadingLogic.PageKind.MATERI
            } - 1
            val points = TajwidReadingLogic.points(
                paragraphs.getOrElse(index) { "" }
            )
            if (points.isNotEmpty()) {
                val lead = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(themed(stageBg), 22f)
                    setPadding(dp(18), dp(16), dp(18), dp(16))
                }
                lead.addView(text(
                    points.first(), 16.5f, ink, bold = true
                ).apply { setLineSpacing(0f, 1.55f) })
                col.addView(lead)
                for ((pointIndex, point) in
                    points.drop(1).withIndex()) {
                    col.addView(spacer(10))
                    col.addView(tajwidPointRow(
                        pointIndex + 2, point, stageAccent, stageBg
                    ))
                }
            }
        }
        TajwidReadingLogic.PageKind.CONTOH -> {
            val index = pages.take(page + 1).count {
                it == TajwidReadingLogic.PageKind.CONTOH
            } - 1
            val example = lesson.examples.getOrNull(index)
            if (example != null) {
                state.tajwidExampleHolders.clear()
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(readingColors().card, 24f)
                    setPadding(dp(18), dp(16), dp(18), dp(16))
                }
                card.addView(tajwidHighlightedArabic(example))
                card.addView(spacer(10))
                if (example.highlight.isNotBlank()) {
                    val focusRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    focusRow.addView(tajwidChip(
                        if (Lang.english) "Focus" else "Fokus hukum",
                        "#FFF3D6", themed("#9A6B12")
                    ))
                    focusRow.addView(
                        View(this),
                        LinearLayout.LayoutParams(dp(10), 1)
                    )
                    focusRow.addView(arabicText(
                        example.highlight, 22f, themed("#8A5A00")
                    ))
                    card.addView(focusRow)
                    card.addView(spacer(8))
                }
                card.addView(text(
                    example.transliteration, quranLatinSize(),
                    readingColors().ink
                ).apply { setLineSpacing(0f, 1.5f) })
                card.addView(spacer(4))
                val info = QuranData.surah(example.surah)
                card.addView(text(
                    "QS. ${info.latinName} " +
                        (if (Lang.english) "verse" else "ayat") +
                        " ${example.ayah}",
                    12.5f, muted, bold = true
                ))
                val status = text("", 12.5f, teal, bold = true)
                card.addView(spacer(8))
                card.addView(status)
                card.addView(spacer(8))
                val controls = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                }
                card.addView(controls)
                val holder = TajwidExampleHolder(
                    card, controls, status, lesson.id, index, example
                )
                state.tajwidExampleHolders.add(holder)
                fillTajwidExampleControls(holder)
                col.addView(card)
                col.addView(spacer(14))
                col.addView(sectionHeader(
                    R.drawable.ic_headphones,
                    if (Lang.english) {
                        "How to read it"
                    } else {
                        "Cara membacanya"
                    }
                ))
                val steps = if (Lang.english) {
                    listOf(
                        "Look at the highlighted part first.",
                        "Tap listen and hear it right here.",
                        "Repeat it slowly out loud, twice.",
                        "Read once more without the Latin text."
                    )
                } else {
                    listOf(
                        "Lihat dulu bagian yang disorot.",
                        "Ketuk dengar, dengarkan di sini.",
                        "Tirukan pelan-pelan dengan suara, dua kali.",
                        "Baca sekali lagi tanpa melihat tulisan Latin."
                    )
                }
                for ((stepIndex, step) in steps.withIndex()) {
                    col.addView(spacer(10))
                    col.addView(tajwidPointRow(
                        stepIndex + 1, step, stageAccent, stageBg
                    ))
                }
            }
        }
        TajwidReadingLogic.PageKind.ISTILAH -> {
            val termPage = pages.take(page + 1).count {
                it == TajwidReadingLogic.PageKind.ISTILAH
            } - 1
            val terms = TajwidData.GLOSSARY.drop(
                termPage * TajwidReadingLogic.TERMS_PER_PAGE
            ).take(TajwidReadingLogic.TERMS_PER_PAGE)
            for ((index, term) in terms.withIndex()) {
                if (index > 0) col.addView(spacer(10))
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(cardColor, 20f)
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                }
                card.addView(tajwidChip(
                    if (Lang.english) term.termEn else term.term,
                    stageBg, stageAccent
                ))
                card.addView(spacer(8))
                card.addView(text(
                    if (Lang.english) term.meaningEn else term.meaning,
                    14.5f, ink
                ).apply { setLineSpacing(0f, 1.55f) })
                col.addView(card)
            }
        }
        TajwidReadingLogic.PageKind.INGAT -> {
            val hero = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(themed(stageBg), 24f)
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            hero.addView(iconCircle(
                R.drawable.ic_star, 44, 22, cardColor, stageAccent
            ), LinearLayout.LayoutParams(dp(44), dp(44)))
            hero.addView(spacer(10))
            hero.addView(text(
                if (Lang.english) lesson.summaryEn else lesson.summary,
                17f, ink, bold = true
            ).apply { setLineSpacing(0f, 1.55f) })
            col.addView(hero)
            val warnings = TajwidReadingLogic.warnings(paragraphs)
            if (warnings.isNotEmpty()) {
                col.addView(spacer(14))
                col.addView(sectionHeader(
                    R.drawable.ic_bell_ring,
                    if (Lang.english) {
                        "Common mistakes to avoid"
                    } else {
                        "Kesalahan umum, hindari ini"
                    }
                ))
                for ((index, warning) in warnings.withIndex()) {
                    col.addView(spacer(10))
                    col.addView(tajwidPointRow(
                        index + 1, warning,
                        themed("#9B2C2C"), "#F7E3E3"
                    ))
                }
            }
        }
        TajwidReadingLogic.PageKind.LATIHAN -> {
            val steps = if (Lang.english) {
                listOf(
                    "Read the examples aloud slowly once more.",
                    "Take the quiz for this lesson below.",
                    "Mark the lesson done when it feels clear.",
                    "Check your reading with a teacher when you can."
                )
            } else {
                listOf(
                    "Baca lagi contoh ayatnya pelan-pelan bersuara.",
                    "Kerjakan kuis bab ini di bawah.",
                    "Tandai selesai bila sudah terasa jelas.",
                    "Periksakan bacaanmu ke guru bila sempat."
                )
            }
            for ((index, step) in steps.withIndex()) {
                if (index > 0) col.addView(spacer(10))
                col.addView(tajwidPointRow(
                    index + 1, step, stageAccent, stageBg
                ))
            }
            val lessonQuiz = TajwidData.quizForLesson(lesson.id)
            if (lessonQuiz.isNotEmpty()) {
                col.addView(spacer(14))
                col.addView(actionButton(
                    if (Lang.english) {
                        "Quiz for this lesson (${lessonQuiz.size} questions)"
                    } else {
                        "Kuis bab ini (${lessonQuiz.size} soal)"
                    },
                    R.drawable.ic_flask, themed("#E3D9F7"),
                    themed("#5B4B8A")
                ) {
                    state.tajwidQuizLessonId = lesson.id
                    state.tajwidQuizIndex = 0
                    state.tajwidQuizScore = 0
                    state.tajwidQuizAnswered = null
                    showScreen(Screen.TAJWID_QUIZ)
                })
            }
            col.addView(spacer(10))
            val isDone = lesson.id in tajwidDoneIds()
            col.addView(actionButton(
                when {
                    isDone && Lang.english -> "Done — tap to undo"
                    isDone -> "Sudah selesai — ketuk untuk membatalkan"
                    Lang.english -> "Mark as done"
                    else -> "Tandai selesai"
                },
                R.drawable.ic_check,
                if (isDone) cardColor else darkGreen,
                if (isDone) teal else Color.WHITE
            ) {
                val updated = tajwidDoneIds().toMutableSet()
                if (isDone) {
                    updated.remove(lesson.id)
                } else {
                    updated.add(lesson.id)
                }
                tajwidPrefs().edit()
                    .putStringSet("tajwid_done_ids", updated).apply()
                showScreen(Screen.TAJWID_LESSON)
            })
            col.addView(spacer(14))
            val sourceCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(themed("#EAF4F2"), 18f)
                setPadding(dp(16), dp(12), dp(16), dp(12))
            }
            sourceCard.addView(text(
                if (Lang.english) {
                    "Sources for this lesson"
                } else {
                    "Sumber pelajaran ini"
                },
                13f, teal, bold = true
            ))
            sourceCard.addView(spacer(4))
            sourceCard.addView(text(
                if (Lang.english) lesson.sourceEn else lesson.source,
                12.5f, ink
            ).apply { setLineSpacing(0f, 1.45f) })
            col.addView(sourceCard)
            val position = TajwidData.LESSONS.indexOf(lesson)
            val prev = TajwidData.LESSONS.getOrNull(position - 1)
            val next = TajwidData.LESSONS.getOrNull(position + 1)
            if (prev != null || next != null) {
                col.addView(spacer(10))
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                if (prev != null) {
                    row.addView(
                        actionButton(
                            if (Lang.english) {
                                "Previous lesson"
                            } else {
                                "Pelajaran sebelumnya"
                            },
                            R.drawable.ic_chevron_left, cardColor, teal
                        ) {
                            state.tajwidLessonId = prev.id
                            showScreen(Screen.TAJWID_LESSON)
                        },
                        LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                        )
                    )
                } else {
                    row.addView(
                        View(this),
                        LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                        )
                    )
                }
                row.addView(
                    View(this), LinearLayout.LayoutParams(dp(10), 1)
                )
                if (next != null) {
                    row.addView(
                        actionButton(
                            if (Lang.english) {
                                "Next lesson"
                            } else {
                                "Pelajaran berikutnya"
                            },
                            R.drawable.ic_chevron_right, tealBg,
                            Color.WHITE
                        ) {
                            state.tajwidLessonId = next.id
                            showScreen(Screen.TAJWID_LESSON)
                        },
                        LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                        )
                    )
                } else {
                    row.addView(
                        View(this),
                        LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                        )
                    )
                }
                col.addView(row)
            }
        }
    }

    // Navigasi bagian: Kembali dan Lanjut sama lebar.
    col.addView(spacer(18))
    val nav = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    nav.addView(
        actionButton(
            if (Lang.english) "Back" else "Kembali",
            R.drawable.ic_chevron_left, cardColor, teal
        ) {
            stopTajwidAudio()
            if (!goBack()) {
                if (page > 0) {
                    state.tajwidLessonPage = page - 1
                    showScreen(Screen.TAJWID_LESSON, recordHistory = false)
                } else {
                    showScreen(Screen.TAJWID, recordHistory = false)
                }
            }
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    nav.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    if (page < pages.lastIndex) {
        nav.addView(
            actionButton(
                if (Lang.english) "Next part" else "Lanjut",
                R.drawable.ic_chevron_right, tealBg, Color.WHITE
            ) {
                stopTajwidAudio()
                pushHistory()
                state.tajwidLessonPage = page + 1
                showScreen(Screen.TAJWID_LESSON)
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
    } else {
        nav.addView(
            actionButton(
                if (Lang.english) {
                    "Back to lessons"
                } else {
                    "Ke daftar pelajaran"
                },
                R.drawable.ic_book, tealBg, Color.WHITE
            ) {
                stopTajwidAudio()
                showScreen(Screen.TAJWID)
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
    }
    col.addView(nav)
    return scroll
}

/**
 * Isi tombol satu kartu contoh mengikuti keadaan audio.
 * Putar/jeda/lanjut dan berhenti bekerja di tempat; tidak ada
 * navigasi ke layar Al-Qur'an dari sini (perbaikan v2.0.3).
 */
internal fun MainActivity.fillTajwidExampleControls(holder: TajwidExampleHolder) {
    val example = holder.example
    val key = TajwidPlaybackLogic.exampleKey(holder.lessonId, holder.index)
    val finished = MurottalState.finishedRange &&
        state.tajwidActiveKey == key
    if (finished) state.tajwidFinishedKey = key
    val button = TajwidPlaybackLogic.buttonFor(
        state.tajwidActiveKey, key, example.surah, example.ayah,
        MurottalState.surah, MurottalState.ayah,
        MurottalState.playing, MurottalState.loading,
        MurottalState.paused, finished
    )
    val active = TajwidPlaybackLogic.isActive(
        state.tajwidActiveKey, key, example.surah, example.ayah,
        MurottalState.surah, MurottalState.ayah,
        MurottalState.playing, MurottalState.loading,
        MurottalState.paused
    ) && !finished
    holder.card.background = roundedBg(
        if (active) themed("#DFF3E4") else cardColor, 22f
    )
    holder.status.text = when {
        finished ->
            if (Lang.english) {
                "Finished. Tap listen to hear it again."
            } else {
                "Selesai. Ketuk dengar untuk mendengar lagi."
            }
        active && MurottalState.loading ->
            if (Lang.english) {
                "Preparing audio..."
            } else {
                "Menyiapkan audio..."
            }
        active && MurottalState.playing ->
            if (Lang.english) {
                "Playing this verse now."
            } else {
                "Sedang memutar ayat ini."
            }
        active && MurottalState.paused ->
            if (Lang.english) {
                "Paused. Tap continue to resume."
            } else {
                "Dijeda. Ketuk lanjut untuk meneruskan."
            }
        state.tajwidActiveKey == key &&
            MurottalState.errorMessage != null ->
            MurottalState.errorMessage ?: ""
        else -> ""
    }
    holder.controls.removeAllViews()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val primaryLabel = when (button) {
        TajwidPlaybackLogic.ExampleButton.PAUSE ->
            if (Lang.english) "Pause" else "Jeda"
        TajwidPlaybackLogic.ExampleButton.RESUME ->
            if (Lang.english) "Continue" else "Lanjut dengar"
        TajwidPlaybackLogic.ExampleButton.PLAY ->
            if (Lang.english) {
                "Listen to this verse"
            } else {
                "Dengar contoh ayat ini"
            }
    }
    val primaryIcon = when (button) {
        TajwidPlaybackLogic.ExampleButton.PAUSE -> R.drawable.ic_pause
        else -> R.drawable.ic_play
    }
    row.addView(
        actionButton(primaryLabel, primaryIcon, tealBg, Color.WHITE) {
            when (button) {
                TajwidPlaybackLogic.ExampleButton.PAUSE ->
                    MurottalService.send(
                        this,
                        Intent(this, MurottalService::class.java)
                            .setAction(MurottalService.ACTION_PAUSE)
                    )
                TajwidPlaybackLogic.ExampleButton.RESUME ->
                    MurottalService.send(
                        this,
                        Intent(this, MurottalService::class.java)
                            .setAction(MurottalService.ACTION_RESUME)
                    )
                TajwidPlaybackLogic.ExampleButton.PLAY ->
                    playTajwidExample(holder)
            }
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f
        )
    )
    if (TajwidPlaybackLogic.showStop(
            state.tajwidActiveKey, key, example.surah, example.ayah,
            MurottalState.surah, MurottalState.ayah,
            MurottalState.playing, MurottalState.loading,
            MurottalState.paused, finished
        )
    ) {
        row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        row.addView(
            actionButton(
                if (Lang.english) "Stop" else "Berhenti",
                R.drawable.ic_stop, cardColor,
                themed("#9B2C2C")
            ) { stopTajwidAudio() },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
    }
    holder.controls.addView(row)
}

/** Perbarui semua kartu contoh di tempat, tanpa membangun ulang layar. */
internal fun MainActivity.refreshTajwidExamples() {
    if (state.screen != Screen.TAJWID_LESSON) return
    for (holder in state.tajwidExampleHolders) {
        fillTajwidExampleControls(holder)
    }
}

/**
 * Putar ayat contoh di layar tajwid ini juga. Memakai mesin
 * murottal yang sama dengan rentang satu ayat dan ulangan satu
 * kali, tanpa membuka layar Al-Qur'an dan tanpa mengubah
 * posisi baca atau pengaturan ulangan hafalan pengguna.
 */
internal fun MainActivity.playTajwidExample(holder: TajwidExampleHolder) {
    val example = holder.example
    state.tajwidActiveKey = TajwidPlaybackLogic.exampleKey(
        holder.lessonId, holder.index
    )
    state.tajwidFinishedKey = null
    val (rangeFrom, rangeTo) =
        TajwidPlaybackLogic.exampleRange(example.ayah)
    playMurottal(
        example.surah, example.ayah, rangeFrom, rangeTo,
        sessionRepeats = 1,
        tajwidLessonId = holder.lessonId,
        touchReadingPosition = false
    )
    refreshTajwidExamples()
}

/** Hentikan audio contoh tajwid bila sedang dimiliki layar ini. */
internal fun MainActivity.stopTajwidAudio() {
    if (state.tajwidActiveKey == null) return
    state.tajwidActiveKey = null
    state.tajwidFinishedKey = null
    if (MurottalState.playing || MurottalState.loading ||
        MurottalState.paused
    ) {
        MurottalService.send(
            this,
            Intent(this, MurottalService::class.java)
                .setAction(MurottalService.ACTION_STOP)
        )
    }
    refreshTajwidExamples()
}
