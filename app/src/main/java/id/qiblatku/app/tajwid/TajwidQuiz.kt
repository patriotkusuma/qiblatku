package id.qiblatku.app.tajwid

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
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

internal fun MainActivity.tajwidQuizList(): List<TajwidQuiz> =
    state.tajwidQuizLessonId?.let { TajwidData.quizForLesson(it) }
        ?: TajwidData.QUIZ

internal fun MainActivity.buildTajwidQuiz(): View {
    val (scroll, col) = scrollColumn()
    val quizLesson = state.tajwidQuizLessonId?.let { TajwidData.lesson(it) }
    col.addView(screenHeader(
        if (Lang.english) "Quiz practice" else "Latihan kuis"
    ) {
        if (!goBack()) {
            if (quizLesson != null) {
                state.tajwidLessonId = quizLesson.id
                showScreen(Screen.TAJWID_LESSON, recordHistory = false)
            } else {
                showScreen(Screen.TAJWID, recordHistory = false)
            }
        }
    })
    col.addView(spacer(12))
    if (quizLesson != null) {
        col.addView(text(
            if (Lang.english) {
                "Lesson quiz: ${quizLesson.titleEn}"
            } else {
                "Kuis bab: ${quizLesson.title}"
            },
            13f, teal, bold = true
        ))
        col.addView(spacer(10))
    }
    val quizzes = tajwidQuizList()
    val total = quizzes.size
    if (total == 0 || state.tajwidQuizIndex >= total) {
        val bestKey = if (quizLesson != null) {
            "tajwid_quiz_best_${quizLesson.id}"
        } else {
            "tajwid_quiz_best"
        }
        val best = tajwidPrefs().getInt(bestKey, -1)
        if (total > 0 && state.tajwidQuizScore > best) {
            tajwidPrefs().edit()
                .putInt(bestKey, state.tajwidQuizScore).apply()
        }
        col.addView(text(
            if (Lang.english) {
                "Your score: ${state.tajwidQuizScore} of $total"
            } else {
                "Skor kamu: ${state.tajwidQuizScore} dari $total"
            },
            20f, ink, bold = true
        ).apply { gravity = Gravity.CENTER })
        col.addView(spacer(8))
        col.addView(text(
            when {
                total > 0 && state.tajwidQuizScore == total ->
                    if (Lang.english) {
                        "All correct. Try reading the examples " +
                            "aloud once more."
                    } else {
                        "Semua benar. Coba baca lagi contoh " +
                            "ayatnya dengan suara terdengar."
                    }
                total > 0 && state.tajwidQuizScore * 2 >= total ->
                    if (Lang.english) {
                        "Good progress. Review the explanations " +
                            "you missed, then try again."
                    } else {
                        "Kemajuan bagus. Baca lagi penjelasan " +
                            "yang belum tepat, lalu coba lagi."
                    }
                else ->
                    if (Lang.english) {
                        "Keep practising gently, and check " +
                            "your reading with a teacher when " +
                            "you can."
                    } else {
                        "Terus latihan pelan-pelan, dan " +
                            "periksakan bacaanmu ke guru bila " +
                            "sempat."
                    }
            },
            13.5f, muted
        ).apply { gravity = Gravity.CENTER })
        col.addView(spacer(16))
        col.addView(actionButton(
            if (Lang.english) "Practise again" else "Latihan lagi",
            R.drawable.ic_flask, tealBg, Color.WHITE
        ) {
            state.tajwidQuizIndex = 0
            state.tajwidQuizScore = 0
            state.tajwidQuizAnswered = null
            showScreen(Screen.TAJWID_QUIZ)
        })
        col.addView(spacer(10))
        col.addView(actionButton(
            if (Lang.english) {
                "Back to lessons"
            } else {
                "Kembali ke pelajaran"
            },
            R.drawable.ic_book, cardColor, teal
        ) {
            if (quizLesson != null) {
                state.tajwidLessonId = quizLesson.id
                showScreen(Screen.TAJWID_LESSON)
            } else {
                showScreen(Screen.TAJWID)
            }
        })
        return scroll
    }
    val quiz = quizzes[state.tajwidQuizIndex]
    col.addView(text(
        if (Lang.english) {
            "Question ${state.tajwidQuizIndex + 1} of $total • " +
                "Score ${state.tajwidQuizScore}"
        } else {
            "Soal ${state.tajwidQuizIndex + 1} dari $total • " +
                "Skor ${state.tajwidQuizScore}"
        },
        12.5f, teal, bold = true
    ))
    col.addView(spacer(8))
    // Batang kemajuan kuis.
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(themed("#EAF4F2"), 8f)
    }
    bar.addView(
        View(this).apply { background = roundedBg(tealBg, 8f) },
        LinearLayout.LayoutParams(
            0, dp(8), (state.tajwidQuizIndex + 1).toFloat()
        )
    )
    bar.addView(
        View(this),
        LinearLayout.LayoutParams(
            0, dp(8), (total - state.tajwidQuizIndex - 1).coerceAtLeast(0).toFloat()
        )
    )
    col.addView(bar)
    col.addView(spacer(10))
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    card.addView(arabicText(quiz.arabic, 30f))
    card.addView(spacer(8))
    card.addView(text(
        if (Lang.english) quiz.questionEn else quiz.question,
        15f, ink, bold = true
    ).apply { setLineSpacing(0f, 1.4f) })
    val quizInfo = QuranData.surah(quiz.surah)
    card.addView(spacer(6))
    card.addView(text(
        "QS. ${quizInfo.latinName} " +
            (if (Lang.english) "verse" else "ayat") +
            " ${quiz.ayah}",
        12.5f, muted, bold = true
    ))
    col.addView(card)
    col.addView(spacer(12))
    val options = if (Lang.english) quiz.optionsEn else quiz.options
    for ((index, option) in options.withIndex()) {
        val answered = state.tajwidQuizAnswered
        val isCorrect = index == quiz.answerIndex
        val bg = when {
            answered == null -> cardColor
            isCorrect -> themed("#DFF3E4")
            index == answered -> themed("#F7E3E3")
            else -> cardColor
        }
        val fg = when {
            answered != null && isCorrect -> greenText
            answered != null && index == answered ->
                themed("#9B2C2C")
            else -> ink
        }
        col.addView(actionButton(
            option,
            if (answered != null && isCorrect) {
                R.drawable.ic_check
            } else if (answered != null && index == answered) {
                R.drawable.ic_close
            } else {
                R.drawable.ic_chevron_right
            },
            bg, fg
        ) {
            if (state.tajwidQuizAnswered == null) {
                state.tajwidQuizAnswered = index
                if (index == quiz.answerIndex) state.tajwidQuizScore++
                showScreen(Screen.TAJWID_QUIZ)
            }
        })
        col.addView(spacer(8))
    }
    if (state.tajwidQuizAnswered != null) {
        val correct = state.tajwidQuizAnswered == quiz.answerIndex
        val feedback = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                if (correct) themed("#DFF3E4") else themed("#FFF3D6"),
                18f
            )
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        feedback.addView(text(
            (if (correct) {
                if (Lang.english) "Correct. " else "Benar. "
            } else {
                if (Lang.english) "Not yet. " else "Belum tepat. "
            }) + if (Lang.english) {
                quiz.explanationEn
            } else {
                quiz.explanation
            },
            14f, if (correct) greenText else ink
        ).apply { setLineSpacing(0f, 1.4f) })
        col.addView(feedback)
        col.addView(spacer(12))
        col.addView(actionButton(
            if (state.tajwidQuizIndex + 1 >= total) {
                if (Lang.english) "See score" else "Lihat skor"
            } else if (Lang.english) {
                "Next question"
            } else {
                "Soal berikutnya"
            },
            R.drawable.ic_chevron_right, tealBg, Color.WHITE
        ) {
            state.tajwidQuizIndex++
            state.tajwidQuizAnswered = null
            showScreen(Screen.TAJWID_QUIZ)
        })
    }
    return scroll
}
