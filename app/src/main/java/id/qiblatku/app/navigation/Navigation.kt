package id.qiblatku.app.navigation

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.ViewGroup
import android.widget.FrameLayout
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
 * Navigasi bawah, pindah layar, riwayat tombol kembali.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.navSnapshot(): NavSnapshot = NavSnapshot(
    screen = state.screen,
    settingsGroup = state.settingsGroup,
    tajwidLessonId = state.tajwidLessonId,
    tajwidLessonPage = state.tajwidLessonPage,
    tajwidQuizLessonId = state.tajwidQuizLessonId,
    tajwidQuizIndex = state.tajwidQuizIndex,
    readingSurah = state.readingSurah,
    readingAyah = state.readingAyah,
    selectedDuaId = state.selectedDuaId,
    editingNoteId = state.editingNoteId,
    hafalanSesiJudul = state.hafalanSesiJudul,
    hafalanSesiAyat = state.hafalanSesiAyat,
    hafalanSesiIndex = state.hafalanSesiIndex,
    hafalanSembunyi = state.hafalanSembunyi,
    mushafPage = state.mushafPage,
    tafsirSurah = state.tafsirSurah,
    tafsirAyah = state.tafsirAyah
)

/** Catat halaman sekarang sebelum pindah di dalam layar sama. */
internal fun MainActivity.pushHistory() {
    state.navStack.push(navSnapshot())
}

/**
 * Kembali ke halaman sebelumnya persis seperti ditinggalkan.
 * Mengembalikan false bila riwayat kosong (halaman awal).
 */
internal fun MainActivity.goBack(): Boolean {
    val prev = state.navStack.pop() ?: return false
    state.settingsGroup = prev.settingsGroup
    state.tajwidLessonId = prev.tajwidLessonId
    state.tajwidLessonPage = prev.tajwidLessonPage
    state.tajwidQuizLessonId = prev.tajwidQuizLessonId
    state.tajwidQuizIndex = prev.tajwidQuizIndex
    state.readingSurah = prev.readingSurah
    state.readingAyah = prev.readingAyah
    state.selectedDuaId = prev.selectedDuaId
    state.editingNoteId = prev.editingNoteId
    state.hafalanSesiJudul = prev.hafalanSesiJudul
    state.hafalanSesiAyat = prev.hafalanSesiAyat
    state.hafalanSesiIndex = prev.hafalanSesiIndex
    state.hafalanSembunyi = prev.hafalanSembunyi
    state.mushafPage = prev.mushafPage
    state.tafsirSurah = prev.tafsirSurah
    state.tafsirAyah = prev.tafsirAyah
    showScreen(prev.screen, recordHistory = false)
    if (prev.screen == Screen.QURAN_READ && prev.readingAyah > 1) {
        scrollQuranToAyahAfterLayout(prev.readingAyah)
    }
    return true
}

/** Kembali mengikuti riwayat; tanpa riwayat pakai tujuan cadangan. */
internal fun MainActivity.goBackOr(fallback: Screen) {
    if (!goBack()) showScreen(fallback, recordHistory = false)
}

internal fun MainActivity.handleCreate(savedInstanceState: Bundle?) {
    // Ticker hitung mundur tiap detik selama layar tampil.
    state.ticker = object : Runnable {
        override fun run() {
            updateCountdown()
            state.handler.postDelayed(this, 1000)
        }
    }
    // Catatan crash lokal v1.1 (hanya di perangkat, tanpa unggahan).
    CrashLog.install(this)
    restoreMurottalPrefs()
    loadLocation()
    ensureSavedLocationsMigrated()
    restoreDzikirState()
    setupSensors()

    val column = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(cream)
    }
    state.content = FrameLayout(this)
    column.addView(
        state.content,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )
    )
    column.addView(buildBottomNav())
    state.rootLayout = FrameLayout(this).apply {
        setBackgroundColor(cream)
        addView(
            column,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
    setContentView(state.rootLayout)
    AdhanScheduler.scheduleAll(this)
    showScreen(screenFromIntent(intent))
    maybeShowSplashAndGuide(intent)
    // Nama tempat belum teratasi (mis. dari versi lama): cari sekarang.
    if (!state.isDemoLocation && !state.placeNameOverride && !state.placeNameResolved) {
        resolvePlaceNameAsync()
    }
    // Lokasi otomatis (v2.7.1): sesudah layar pertama tampil,
    // perbarui lokasi tanpa pengguna harus memencet apa pun.
    state.handler.postDelayed({ maybeAutoUpdateLocation() }, 1200L)
}

internal fun MainActivity.handleNewIntent(intent: android.content.Intent) {
    setIntent(intent)
    showScreen(screenFromIntent(intent))
}

/** Layar tujuan dari widget/notifikasi (extra EXTRA_SCREEN). */
internal fun MainActivity.screenFromIntent(intent: android.content.Intent?): Screen =
    when (intent?.getStringExtra(EXTRA_SCREEN)) {
        SCREEN_KIBLAT -> Screen.KIBLAT
        SCREEN_TRACKER -> Screen.TRACKER
        SCREEN_JADWAL -> Screen.JADWAL
        SCREEN_SETTINGS -> Screen.SETTINGS
        SCREEN_BELAJAR -> Screen.BELAJAR
        SCREEN_HAFALAN -> Screen.HAFALAN
        SCREEN_RAMADAN -> Screen.RAMADAN
        SCREEN_KALENDER -> Screen.HIJRI_CALENDAR
        SCREEN_ZAKAT -> Screen.ZAKAT
        SCREEN_TAJWID_LESSON -> {
            val lessonId = intent
                ?.getStringExtra(MurottalService.EXTRA_TAJWID_LESSON)
            if (lessonId != null &&
                TajwidData.lesson(lessonId) != null
            ) {
                state.tajwidLessonId = lessonId
            }
            Screen.TAJWID_LESSON
        }
        SCREEN_QURAN -> {
            val surah = intent.getIntExtra(MurottalService.EXTRA_SURAH, 0)
            if (surah in 1..114) {
                state.readingSurah = surah
                state.readingAyah = intent
                    .getIntExtra(MurottalService.EXTRA_AYAH, 1)
                    .coerceIn(1, QuranData.surah(surah).ayahCount)
            }
            Screen.QURAN_READ
        }
        else -> Screen.HOME
    }

internal fun MainActivity.handleResume() {
    registerSensors()
    state.handler.post(state.ticker)
    // Sorotan ayat murottal mengikuti ayat yang sedang dibaca,
    // TANPA mengembalikan guliran ke atas (bug v1.2.0): posisi
    // gulir dipertahankan, dan layar hanya digeser seperlunya
    // bila ayat yang dibaca keluar dari pandangan.
    MurottalState.listener = {
        if (state.screen == Screen.TAJWID_LESSON) {
            // Contoh tajwid diperbarui di tempat; layar tidak
            // dibangun ulang dan tidak pindah ke Al-Qur'an.
            refreshTajwidExamples()
        }
        if (state.screen == Screen.MUROTTAL_DETAIL) {
            updateMurottalInPlace(false)
        }
        if (state.screen == Screen.QURAN_READ) {
            val playingSurah = MurottalState.surah
            val playingAyah = MurottalState.ayah
            val uiKey = listOf(
                playingSurah, playingAyah, MurottalState.playing,
                MurottalState.loading, MurottalState.paused, MurottalState.errorMessage,
                MurottalState.reciterId, MurottalState.speed,
                MurottalState.repeats, MurottalState.round,
                MurottalState.rangeFrom, MurottalState.rangeTo
            ).joinToString("|")
            val wordKey = listOf(
                playingSurah, playingAyah,
                MurottalState.wordPosition,
                MurottalState.wordTimingReal,
                MurottalState.playing, MurottalState.paused
            ).joinToString("|")
            if (uiKey == state.lastMurottalUiKey &&
                wordKey != state.lastWordUiKey
            ) {
                // Hanya kata yang berganti: sorot kata baru di
                // tempat, panel dan guliran tidak disentuh
                // kecuali baris kata aktif keluar pandangan.
                state.lastWordUiKey = wordKey
                refreshWordHighlight()
            }
            if (uiKey != state.lastMurottalUiKey) {
                state.lastWordUiKey = wordKey
                val ayahChanged = playingAyah != state.lastMurottalUiAyah
                state.lastMurottalUiKey = uiKey
                state.lastMurottalUiAyah = playingAyah
                val pageChanged = playingSurah in 1..114 &&
                    playingAyah >= 1 &&
                    (playingSurah != state.readingSurah ||
                        (playingAyah - 1) / state.quranPageSize !=
                        (state.readingAyah - 1) / state.quranPageSize)
                if (pageChanged) {
                    // Audio menyeberang halaman/surah: bangun
                    // halaman baru sekali, lalu gulir ke ayat
                    // aktif SETELAH layout selesai.
                    state.readingSurah = playingSurah
                    state.readingAyah = playingAyah
                    state.quranFollowAyah = true
                    showScreen(Screen.QURAN_READ)
                    scrollQuranToAyahAfterLayout(playingAyah)
                } else {
                    // Bug video pengguna (Ali 'Imran ayat 20):
                    // v1.3.0 membangun ulang seluruh layar pada
                    // setiap perubahan status lalu memulihkan
                    // guliran dengan scroll.post. Perubahan
                    // beruntun (menyiapkan -> memutar) membuat
                    // posisi tersimpan tertimpa nol dari layar
                    // baru yang belum ter-layout, sehingga layar
                    // menetap di atas. Sekarang layar TIDAK
                    // dibangun ulang: panel dan sorotan ayat
                    // diperbarui di tempat, guliran pengguna
                    // tidak disentuh kecuali ayat berganti dan
                    // keluar pandangan.
                    updateMurottalInPlace(ayahChanged)
                }
            }
        }
    }
    showScreen(state.screen) // segarkan jadwal/tanggal
}

internal fun MainActivity.handlePause() {
    MurottalState.listener = null
    stopGuideLocation()
    stopPreview()
    state.sensorManager?.unregisterListener(this)
    state.handler.removeCallbacks(state.ticker)
}

// =====================================================================
// Kerangka & navigasi bawah
// =====================================================================


internal fun MainActivity.buildBottomNav(): View {
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(darkGreen, 26f)
        setPadding(dp(6), dp(6), dp(6), dp(6))
        gravity = Gravity.CENTER_VERTICAL
    }
    val items = listOf(
        Triple(Screen.HOME, R.drawable.ic_home, "Beranda"),
        Triple(Screen.JADWAL, R.drawable.ic_mosque, "Jadwal"),
        Triple(Screen.KIBLAT, R.drawable.ic_compass, "Kiblat"),
        Triple(Screen.SETTINGS, R.drawable.ic_settings, "Atur")
    )
    for ((scr, iconRes, label) in items) {
        val icon = icon(iconRes, 22, Color.WHITE, label)
        val text = text(label, 12f, Color.WHITE).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(7), dp(2), dp(7))
            contentDescription = label
            setOnClickListener { showScreen(scr) }
            addView(icon, LinearLayout.LayoutParams(dp(22), dp(22)))
            addView(spacer(3))
            addView(
                text,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        state.navItems[scr] = Triple(item, icon, text)
        val lp = LinearLayout.LayoutParams(0, dp(60), 1f)
        lp.setMargins(dp(3), 0, dp(3), 0)
        bar.addView(item, lp)
    }
    val wrapper = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(pagePad), dp(6), dp(pagePad), dp(10))
        setBackgroundColor(cream)
        addView(bar)
        // Hormati area navigation bar sistem (gestur/tombol).
        setOnApplyWindowInsetsListener { v, insets ->
            @Suppress("DEPRECATION")
            v.setPadding(
                dp(pagePad), dp(6), dp(pagePad),
                dp(10) + insets.systemWindowInsetBottom
            )
            insets
        }
    }
    return wrapper
}

internal fun MainActivity.refreshNav() {
    for ((scr, triple) in state.navItems) {
        val (item, icon, label) = triple
        // Layar turunan diakses dari Beranda/Jadwal; sorot induknya.
        val effective = when (state.screen) {
            Screen.TRACKER, Screen.DOA, Screen.DOA_DETAIL,
            Screen.DZIKIR, Screen.CATATAN, Screen.NOTE_EDIT,
            Screen.BELAJAR, Screen.QURAN_LIST, Screen.QURAN_READ,
            Screen.MUROTTAL_DETAIL,
            Screen.ASMAUL, Screen.HIJRI_CALENDAR,
            Screen.RAMADAN, Screen.ZAKAT, Screen.MASJID,
            Screen.TAJWID, Screen.TAJWID_LESSON,
            Screen.TAJWID_QUIZ, Screen.GUIDE,
            Screen.HAFALAN, Screen.HAFALAN_SESI,
            Screen.QURAN_SEARCH, Screen.QURAN_MUSHAF,
            Screen.QURAN_TAFSIR, Screen.HALAL, Screen.MAKANAN -> Screen.HOME
            Screen.HELP, Screen.DEVELOPER -> Screen.SETTINGS
            Screen.JADWAL_BULANAN -> Screen.JADWAL
            else -> state.screen
        }
        if (scr == effective) {
            item.background = roundedBg(gold, 20f)
            icon.imageTintList = ColorStateList.valueOf(onGold)
            label.setTextColor(onGold)
            label.typeface = Typeface.DEFAULT_BOLD
        } else {
            item.background = null
            icon.imageTintList = ColorStateList.valueOf(Color.WHITE)
            label.setTextColor(Color.WHITE)
            label.typeface = Typeface.DEFAULT
        }
    }
}

internal fun MainActivity.showScreen(scr: Screen, recordHistory: Boolean = true) {
    val previousScreen = state.screen
    // Tombol kembali mengikuti halaman/tab sebelumnya (v2.1.1):
    // catat halaman sekarang sebelum pindah layar. Segarkan
    // layar yang sama tidak dicatat.
    if (recordHistory && scr != state.screen) {
        state.navStack.push(navSnapshot())
    }
    // Pindah dari layar pelajaran tajwid menghentikan audio
    // contohnya; membangun ulang pelajaran yang sama tidak.
    val toSameLesson = scr == Screen.TAJWID_LESSON &&
        state.tajwidLessonId != null &&
        state.tajwidLessonId == state.tajwidDisplayedLessonId
    if (TajwidPlaybackLogic.shouldStopWhenLeaving(
            state.tajwidActiveKey,
            state.screen == Screen.TAJWID_LESSON,
            toSameLesson
        )
    ) {
        stopTajwidAudio()
    }
    // Keluar layar panduan menghentikan pemakaian lokasi;
    // tidak ada pelacakan latar (v2.3.0).
    if (state.screen == Screen.GUIDE && scr != Screen.GUIDE) {
        stopGuideLocation()
        state.guideStarted = false
    }
    state.screen = scr
    state.compassView = null
    if (scr != Screen.KIBLAT) state.compassWasAligned = false
    state.skyMotionView = null
    state.headingStatusView = null
    state.headingSeek = null
    state.countdownView = null
    state.countdownLabelView = null
    state.iqamahBanner = null
    state.iqamahBannerText = null
    state.ramadanBannerText = null
    state.prayerCardImage = null
    state.currentPeriod = null
    val view = when (scr) {
        Screen.HOME -> buildHome()
        Screen.JADWAL -> buildJadwal()
        Screen.KIBLAT -> buildKiblat()
        Screen.SETTINGS -> buildSettings()
        Screen.TRACKER -> buildTracker()
        Screen.DOA -> buildDua()
        Screen.DOA_DETAIL -> buildDuaDetail()
        Screen.DZIKIR -> buildDzikir()
        Screen.CATATAN -> buildNotes()
        Screen.NOTE_EDIT -> buildNoteEditor()
        Screen.JADWAL_BULANAN -> buildMonthly()
        Screen.BELAJAR -> buildBelajar()
        Screen.QURAN_LIST -> buildQuranList()
        Screen.QURAN_READ -> buildQuranRead()
        Screen.MUROTTAL_DETAIL -> buildMurottalDetail()
        Screen.ASMAUL -> buildAsmaul()
        Screen.HIJRI_CALENDAR -> buildHijriCalendar()
        Screen.RAMADAN -> buildRamadan()
        Screen.IMSAKIYAH -> buildImsakiyah()
        Screen.ZAKAT -> buildZakat()
        Screen.HELP -> buildHelp()
        Screen.DEVELOPER -> buildDeveloper()
        Screen.GUIDE -> buildGuide()
        Screen.MASJID -> buildMasjid()
        Screen.TAJWID -> buildTajwid()
        Screen.TAJWID_LESSON -> buildTajwidLesson()
        Screen.TAJWID_QUIZ -> buildTajwidQuiz()
        Screen.HAFALAN -> buildHafalan()
        Screen.HAFALAN_SESI -> buildHafalanSesi()
        Screen.QURAN_SEARCH -> buildQuranSearch()
        Screen.QURAN_MUSHAF -> buildQuranMushaf()
        Screen.QURAN_TAFSIR -> buildQuranTafsir()
        Screen.HALAL -> buildHalal()
        Screen.MAKANAN -> buildMakanan()
    }
    // Layar dzikir dan panduan perjalanan menahan layar menyala.
    if ((scr == Screen.DZIKIR && dzikirKeepScreenOn()) ||
        (scr == Screen.GUIDE && state.guideStarted)
    ) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    state.content.removeAllViews()
    state.content.addView(
        applyWideLayout(view),
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    refreshNav()
    updateCountdown()
    updateCompassUi()
    // Kartu masuk bergeser dan memudar saat benar-benar pindah
    // halaman; segarkan layar yang sama tidak dianimasikan agar
    // guliran dan posisi baca tidak terasa melompat.
    if (scr != previousScreen) {
        animatePageEnter(state.content.getChildAt(0), scr)
    }
}

internal fun MainActivity.handleBackPressed(): Boolean {
    // Kembali mengikuti halaman dan tab sebelumnya persis
    // (v2.1.1). Peta cadangan di bawah hanya dipakai bila
    // riwayat kosong, misalnya aplikasi dibuat ulang sistem.
    if (goBack()) return true
    when (state.screen) {
        Screen.DOA_DETAIL -> showScreen(Screen.DOA, recordHistory = false)
        Screen.NOTE_EDIT -> showScreen(Screen.CATATAN, recordHistory = false)
        Screen.DOA, Screen.DZIKIR, Screen.CATATAN, Screen.TRACKER,
        Screen.BELAJAR, Screen.RAMADAN, Screen.ZAKAT, Screen.MASJID,
        Screen.HALAL, Screen.MAKANAN ->
            showScreen(Screen.HOME, recordHistory = false)
        Screen.QURAN_LIST, Screen.ASMAUL, Screen.HIJRI_CALENDAR,
        Screen.TAJWID, Screen.HAFALAN ->
            showScreen(Screen.BELAJAR, recordHistory = false)
        Screen.HAFALAN_SESI ->
            showScreen(Screen.HAFALAN, recordHistory = false)
        Screen.IMSAKIYAH ->
            showScreen(Screen.HIJRI_CALENDAR, recordHistory = false)
        Screen.TAJWID_LESSON, Screen.TAJWID_QUIZ ->
            showScreen(Screen.TAJWID, recordHistory = false)
        Screen.QURAN_READ ->
            showScreen(Screen.QURAN_LIST, recordHistory = false)
        Screen.HELP -> showScreen(Screen.SETTINGS, recordHistory = false)
        Screen.SETTINGS -> if (state.settingsGroup != null) {
            state.settingsGroup = null
            showScreen(Screen.SETTINGS, recordHistory = false)
        } else return false
        Screen.JADWAL_BULANAN ->
            showScreen(Screen.JADWAL, recordHistory = false)
        else -> return false
    }
    return true
}

internal enum class Screen {
    HOME, JADWAL, KIBLAT, SETTINGS, TRACKER,
    DOA, DOA_DETAIL, DZIKIR, CATATAN, NOTE_EDIT, JADWAL_BULANAN,
    BELAJAR, QURAN_LIST, QURAN_READ, MUROTTAL_DETAIL, ASMAUL, HIJRI_CALENDAR,
    RAMADAN, ZAKAT, HELP, MASJID, TAJWID, TAJWID_LESSON, TAJWID_QUIZ,
    DEVELOPER, GUIDE, IMSAKIYAH, HAFALAN, HAFALAN_SESI,
    QURAN_SEARCH, QURAN_MUSHAF, QURAN_TAFSIR, HALAL, MAKANAN
}

/**
 * Potret satu halaman untuk tombol kembali (v2.1.1): layar
 * beserta konteksnya, agar kembali mengikuti halaman dan tab
 * sebelumnya persis (mis. Belajar mode Pemula, kelompok
 * pengaturan, halaman pelajaran tajwid, surah/ayat terakhir).
 */
internal data class NavSnapshot(
    val screen: Screen,
    val settingsGroup: SettingsGroup?,
    val tajwidLessonId: String?,
    val tajwidLessonPage: Int,
    val tajwidQuizLessonId: String?,
    val tajwidQuizIndex: Int,
    val readingSurah: Int,
    val readingAyah: Int,
    val selectedDuaId: String?,
    val editingNoteId: Long?,
    val hafalanSesiJudul: String,
    val hafalanSesiAyat: List<Pair<Int, Int>>,
    val hafalanSesiIndex: Int,
    val hafalanSembunyi: HafalanLogic.Sembunyi,
    val mushafPage: Int,
    val tafsirSurah: Int,
    val tafsirAyah: Int
)

/** Kunci extra intent layar tujuan (widget, notifikasi, murottal). */
internal const val EXTRA_SCREEN = "extra_screen"
internal const val SCREEN_HOME = "home"
internal const val SCREEN_JADWAL = "jadwal"
internal const val SCREEN_KIBLAT = "kiblat"
internal const val SCREEN_SETTINGS = "settings"
internal const val SCREEN_TRACKER = "tracker"
internal const val SCREEN_BELAJAR = "belajar"
internal const val SCREEN_RAMADAN = "ramadan"
internal const val SCREEN_KALENDER = "kalender"
internal const val SCREEN_ZAKAT = "zakat"
internal const val SCREEN_QURAN = "quran"
internal const val SCREEN_TAJWID_LESSON = "tajwid_lesson"
internal const val SCREEN_HAFALAN = "hafalan"

/** Kode permintaan izin/intent Activity. */
internal const val REQ_LOCATION = 1001
internal const val REQ_NOTIFICATIONS = 1002
internal const val REQ_CUSTOM_AUDIO = 1003
internal const val REQ_BACKUP_EXPORT = 1004
internal const val REQ_BACKUP_IMPORT = 1005
internal const val REQ_BACKUP_EXPORT_ENCRYPTED = 1006
