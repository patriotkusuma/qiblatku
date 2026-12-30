package id.qiblatku.app

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.DialogInterface
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.icu.util.IslamicCalendar
import android.location.Location
import android.location.Address
import android.location.Geocoder
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Qiblatku — Jadwal Sholat & Arah Kiblat (prototipe).
 *
 * UI: Kotlin + framework Android langsung (tanpa AndroidX/Compose),
 * gaya hangat & playful terinspirasi referensi pengguna, aset orisinal.
 * Perhitungan: inti Rust lewat [RustBridge] (offline).
 */
class MainActivity : Activity(), SensorEventListener, LocationListener {

    // ---- Warna (tema terang/gelap/sistem, v0.5) ----
    // isDark ditentukan di attachBaseContext dari pengaturan pengguna
    // (Terang/Gelap/Ikuti sistem); mengubah tema/skala huruf membuat
    // Activity dibuat ulang (recreate) agar seluruh layar konsisten.
    private var isDark = false
    private val cream: Int
        get() = Color.parseColor(if (isDark) "#171512" else "#FBF3E2")
    private val cardColor: Int
        get() = Color.parseColor(if (isDark) "#242019" else "#FFFFFF")
    private val ink: Int
        get() = Color.parseColor(if (isDark) "#F3ECDC" else "#2E2A23")
    private val muted: Int
        get() = Color.parseColor(if (isDark) "#B4A88F" else "#665A46")
    /** Teal untuk teks/ikon di atas latar terang/gelap (kontras >= 4.5:1). */
    private val teal: Int
        get() = Color.parseColor(if (isDark) "#2FA8B5" else "#0B6B74")
    /** Teal untuk latar tombol berteks putih (putih di atasnya >= 4.5:1). */
    private val tealBg: Int
        get() = Color.parseColor("#0B6B74")
    /** Hijau untuk latar kartu/tombol berteks putih. */
    private val darkGreen: Int
        get() = Color.parseColor(if (isDark) "#256B4F" else "#1F5C46")
    /** Hijau untuk teks/ikon di atas latar terang/gelap. */
    private val greenText: Int
        get() = Color.parseColor(if (isDark) "#8BD8B0" else "#1F5C46")
    private val gold: Int
        get() = themed("#F2B33D")
    /** Teks/ikon gelap di atas latar emas (navigasi terpilih). */
    private val onGold: Int
        get() = Color.parseColor("#2E2A23")
    /** Emas muda untuk label di atas kartu hijau gelap. */
    private val goldOnGreen: Int
        get() = Color.parseColor("#FFD97A")

    /**
     * Warna permukaan/aksen yang mengikuti tema: pada tema gelap warna
     * lembut terang dipetakan ke padanan gelapnya yang tetap terbaca;
     * warna lain (ilustrasi, tombol berwarna, teks di atas kartu biru)
     * tidak berubah.
     */
    private fun themed(hex: String): Int {
        if (!isDark) {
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

    private enum class Screen {
        HOME, JADWAL, KIBLAT, SETTINGS, TRACKER,
        DOA, DOA_DETAIL, DZIKIR, CATATAN, NOTE_EDIT, JADWAL_BULANAN,
        BELAJAR, QURAN_LIST, QURAN_READ, MUROTTAL_DETAIL, ASMAUL, HIJRI_CALENDAR,
        RAMADAN, ZAKAT, HELP, MASJID, TAJWID, TAJWID_LESSON, TAJWID_QUIZ,
        DEVELOPER, GUIDE, IMSAKIYAH, HAFALAN, HAFALAN_SESI,
        QURAN_SEARCH, QURAN_MUSHAF, QURAN_TAFSIR, HALAL, MAKANAN
    }

    private var screen = Screen.HOME

    /**
     * Potret satu halaman untuk tombol kembali (v2.1.1): layar
     * beserta konteksnya, agar kembali mengikuti halaman dan tab
     * sebelumnya persis (mis. Belajar mode Pemula, kelompok
     * pengaturan, halaman pelajaran tajwid, surah/ayat terakhir).
     */
    private data class NavSnapshot(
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

    private val navStack = NavigationStack<NavSnapshot>()

    private fun navSnapshot(): NavSnapshot = NavSnapshot(
        screen = screen,
        settingsGroup = settingsGroup,
        tajwidLessonId = tajwidLessonId,
        tajwidLessonPage = tajwidLessonPage,
        tajwidQuizLessonId = tajwidQuizLessonId,
        tajwidQuizIndex = tajwidQuizIndex,
        readingSurah = readingSurah,
        readingAyah = readingAyah,
        selectedDuaId = selectedDuaId,
        editingNoteId = editingNoteId,
        hafalanSesiJudul = hafalanSesiJudul,
        hafalanSesiAyat = hafalanSesiAyat,
        hafalanSesiIndex = hafalanSesiIndex,
        hafalanSembunyi = hafalanSembunyi,
        mushafPage = mushafPage,
        tafsirSurah = tafsirSurah,
        tafsirAyah = tafsirAyah
    )

    /** Catat halaman sekarang sebelum pindah di dalam layar sama. */
    private fun pushHistory() {
        navStack.push(navSnapshot())
    }

    /**
     * Kembali ke halaman sebelumnya persis seperti ditinggalkan.
     * Mengembalikan false bila riwayat kosong (halaman awal).
     */
    private fun goBack(): Boolean {
        val prev = navStack.pop() ?: return false
        settingsGroup = prev.settingsGroup
        tajwidLessonId = prev.tajwidLessonId
        tajwidLessonPage = prev.tajwidLessonPage
        tajwidQuizLessonId = prev.tajwidQuizLessonId
        tajwidQuizIndex = prev.tajwidQuizIndex
        readingSurah = prev.readingSurah
        readingAyah = prev.readingAyah
        selectedDuaId = prev.selectedDuaId
        editingNoteId = prev.editingNoteId
        hafalanSesiJudul = prev.hafalanSesiJudul
        hafalanSesiAyat = prev.hafalanSesiAyat
        hafalanSesiIndex = prev.hafalanSesiIndex
        hafalanSembunyi = prev.hafalanSembunyi
        mushafPage = prev.mushafPage
        tafsirSurah = prev.tafsirSurah
        tafsirAyah = prev.tafsirAyah
        showScreen(prev.screen, recordHistory = false)
        if (prev.screen == Screen.QURAN_READ && prev.readingAyah > 1) {
            scrollQuranToAyahAfterLayout(prev.readingAyah)
        }
        return true
    }

    /** Kembali mengikuti riwayat; tanpa riwayat pakai tujuan cadangan. */
    private fun goBackOr(fallback: Screen) {
        if (!goBack()) showScreen(fallback, recordHistory = false)
    }
    private lateinit var content: FrameLayout
    private lateinit var rootLayout: FrameLayout
    private val navItems = mutableMapOf<Screen, Triple<LinearLayout, ImageView, TextView>>()

    // ---- Lokasi (default: demo Ciledug, BUKAN diasumsikan rumah pengguna) ----
    private var lat = -6.23
    private var lng = 106.72
    private var locationName = "Ciledug, Kota Tangerang"
    private var isDemoLocation = true
    /** Sumber lokasi: "GPS", "Manual", atau "Demo". */
    private var locationSource = "Demo"
    private var locationAccuracyM: Float? = null
    private var placeNameResolved = false
    private var placeNameOverride = false
    private var locationNote: String? = null
    private var geocodeToken = 0
    /** Nama tampilan lokasi aktif yang dapat diubah pengguna (v0.5). */
    private var locationDisplayName = ""
    /** Pembaruan lokasi otomatis saat aplikasi dibuka sudah dicoba. */
    private var autoLocationAttempted = false
    /** Permintaan GPS yang sedang berjalan berasal dari pembaruan otomatis. */
    private var gpsSilent = false
    /** Satu permintaan GPS hanya boleh diterapkan sekali. */
    private var gpsRequestInFlight = false
    /**
     * Lokasi aktif dipakai tanpa disimpan (daftar penuh oleh lokasi
     * pilihan pengguna): baris simpanan lama tidak boleh tertimpa.
     */
    private var temporaryAutoLocation = false

    // ---- Kompas ----
    private var sensorManager: SensorManager? = null
    private var rotationSensor: Sensor? = null
    private var accelSensor: Sensor? = null
    private var magnetSensor: Sensor? = null
    private var gravityValues: FloatArray? = null
    private var magnetValues: FloatArray? = null
    private var deviceHeading: Float? = null
    private var manualHeading = 0f
    private var useManualHeading = false
    private var compassView: CompassView? = null
    private var compassWasAligned = false
    private var skyMotionView: SkyMotionView? = null
    private var lastCountdownText: String? = null
    private var pendingSurahSlide = 0
    private var lastGlowingAyah = -1
    private var pendingTrackerPopPos = -1
    private var pendingDzikirPulse = false
    private var headingStatusView: TextView? = null
    private var headingSeek: SeekBar? = null

    // ---- Hitung mundur ----
    private var countdownView: TextView? = null
    private var iqamahBanner: LinearLayout? = null
    private var iqamahBannerText: TextView? = null
    private var ramadanBannerText: TextView? = null

    // ---- Tracker sholat (v0.2) ----
    private var trackerStore: TrackerStore? = null

    // ---- Do'a, dzikir, catatan, jadwal bulanan (v0.3) ----
    private var duaQuery = ""
    private var duaCategory = "Semua"
    private var selectedDuaId: String? = null
    private var duaListBox: LinearLayout? = null
    private var dzikirSession = DzikirLogic.Session("subhanallah", 33)
    private var dzikirSequenceMode = false
    private var dzikirSequence = DzikirLogic.SequenceState()
    private var noteQuery = ""
    private var noteListBox: LinearLayout? = null
    private var editingNoteId: Long? = null
    private var monthlyMonth: YearMonth = YearMonth.now()
    // ---- Belajar / Al-Qur'an (v0.4) ----
    private var quranQuery = ""
    private var quranListBox: LinearLayout? = null
    private var readingSurah = 1
    private var readingAyah = 1
    // Hafalan dan murajaah (v2.5.0): sesi ayat demi ayat.
    private var hafalanSesiJudul = "Hafalan"
    private var hafalanSesiAyat: List<Pair<Int, Int>> = emptyList()
    private var hafalanSesiIndex = 0
    private var hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
    // Al-Qur'an mendalam (v2.6.0): cari ayat, mushaf, tafsir.
    private var quranSearchQuery = ""
    private var quranSearchBox: LinearLayout? = null
    private var quranSearchToken = 0
    private var mushafPage = 1
    private var tafsirSurah = 1
    private var tafsirAyah = 1
    private var tafsirDownloading = false
    private var tafsirStatus: String? = null
    // Murottal v1.2: keadaan unduhan surah yang sedang dibuka.
    private var murottalDownloadStatus: String? = null
    private var murottalDownloading = false
    // Bug v1.2.0: layar Al-Qur'an dibangun ulang setiap perubahan
    // status murottal sehingga guliran kembali ke atas. Referensi
    // guliran + kartu ayat disimpan agar posisi pengguna
    // dipertahankan dan ayat yang dibaca dibuat terlihat.
    private var quranScrollView: ScrollView? = null
    private val quranAyahCards = mutableMapOf<Int, View>()
    private val quranAyahLabels = mutableMapOf<Int, TextView>()
    // Tombol putar/jeda + berhenti per ayat (v1.4.1), diperbarui
    // di tempat agar keadaan tombol sinkron tanpa render ulang.
    private val quranAyahPlayBtns = mutableMapOf<Int, FrameLayout>()
    private val quranAyahPlayIcons = mutableMapOf<Int, ImageView>()
    private val quranAyahStopBtns = mutableMapOf<Int, FrameLayout>()
    private var quranMurottalBox: LinearLayout? = null
    private var murottalDetailBox: LinearLayout? = null
    private var quranBackToAyahBtn: View? = null
    private var quranFollowAyah = true
    private var quranProgrammaticScroll = false
    private var lastMurottalUiKey: String? = null
    private var lastMurottalUiAyah: Int = -1
    // Sorotan kata per kata saat murottal (v2.1.3): teks Arab
    // tiap kartu ayat dan basmalah kepala surah disimpan agar
    // kata aktif dapat disorot di tempat tanpa render ulang.
    private val quranAyahTexts = mutableMapOf<Int, TextView>()
    private var quranBasmalahText: TextView? = null
    private var lastWordUiKey: String? = null
    private var lastWordLineKey: String? = null
    // Masjid terdekat v1.3.
    private var mosqueRadiusM = 2000
    private var mosqueFilter = "Semua"
    private var mosquePlaces: List<MosqueLogic.Place> = emptyList()
    private var mosqueStatus: String? = null
    private var mosqueSearching = false
    private var mosqueCacheAtMs: Long = 0
    private var mosqueCenterLabel: String? = null
    private var mosqueCenterLat: Double? = null
    private var mosqueCenterLng: Double? = null
    // Panduan ke masjid dalam aplikasi (v2.3.0).
    private var guidePlace: MosqueLogic.Place? = null
    private var guideMode = RouteLogic.TravelMode.FOOT
    private var guideStarted = false
    private var guideLoading = false
    private var guideRoute: RouteLogic.Route? = null
    private var guideRoads: List<RouteLogic.RoadWay> = emptyList()
    private var guideFallback = false
    private var guideUserPoint: RouteLogic.GeoPoint? = null
    private var guideArrived = false
    private var guideOffRoute = false
    private var guideMapView: GuideMapView? = null
    private var guideInstructionView: TextView? = null
    private var guideStatsView: TextView? = null
    private var guideLocationListener: LocationListener? = null
    private var guideKindLabel: String? = null
    private var guideReturnScreen = Screen.MASJID
    // Halal dan tempat makan (v2.7.0).
    private var foodFilter = "Semua"
    private var foodPlaces: List<HalalLogic.FoodPlace> = emptyList()
    private var foodStatus: String? = null
    private var foodSearching = false
    private var foodCacheAtMs: Long = 0
    private var halalDraftProduct = ""
    private var halalDraftCertificate = ""
    private var halalDraftDate = ""
    private var halalDraftResult = HalalLogic.HasilCek.BELUM_YAKIN
    private var asmaulQuery = ""
    private var asmaulListBox: LinearLayout? = null
    private var hijriYear = 0
    private var hijriMonth = 0
    // Kalender ganda v1.0.1: Masehi tampil lebih dulu agar orang
    // awam tidak bingung; Hijriah tetap tersedia sebagai pilihan.
    private var calendarGregorianMode = true
    private var calGregorianYear = 0
    private var calGregorianMonth = 0
    private var calendarSelectedDate: LocalDate? = null

    private var ramadanDate: LocalDate = LocalDate.now()
    private var zakatTab = "penghasilan"
    private var zakatIncome = "10000000"
    private var zakatWealth = "100000000"
    private var zakatPersons = "4"
    private var zakatKgPerPerson = "2,5"
    private var zakatMonthly = true
    private var zakatHaul = true
    private var trackerDate: LocalDate = LocalDate.now()
    private var trackerMonth: YearMonth = YearMonth.now()
    private var prayerCardImage: ImageView? = null
    private var currentPeriod: String? = null
    private var countdownLabelView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            updateCountdown()
            handler.postDelayed(this, 1000)
        }
    }

    private val prayerNames: List<String>
        get() = Lang.prayerNames()
    private val prayerIcons = listOf(
        R.drawable.ic_sunrise, R.drawable.ic_sun, R.drawable.ic_sun_medium,
        R.drawable.ic_cloud_sun, R.drawable.ic_sunset, R.drawable.ic_moon_star
    )
    /** Indeks sholat wajib (tanpa Syuruq) untuk hitung mundur. */
    private val obligatoryIdx = listOf(0, 2, 3, 4, 5)

    override fun attachBaseContext(newBase: Context) {
        // Tema dan skala huruf aplikasi diterapkan sejak awal agar
        // seluruh layar (termasuk dialog) konsisten. Skala huruf
        // pengguna mengalikan skala huruf sistem, bukan menimpanya.
        Lang.init(newBase)
        val settings = PersonalizationSettings(newBase)
        val systemDark = (newBase.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        isDark = when (settings.themeMode) {
            ThemeMode.GELAP -> true
            ThemeMode.TERANG -> false
            ThemeMode.SISTEM -> systemDark
        }
        val config = Configuration(newBase.resources.configuration)
        config.fontScale = (config.fontScale * settings.fontScale)
            .coerceIn(0.7f, 1.8f)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Mode Ikuti sistem: buat ulang saat tema sistem berubah.
        if (PersonalizationSettings(this).themeMode == ThemeMode.SISTEM) {
            recreate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Tema dialog/jendela mengikuti tema aplikasi terpilih.
        setTheme(
            if (isDark) R.style.Theme_Qiblatku_Dark else R.style.Theme_Qiblatku
        )
        super.onCreate(savedInstanceState)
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
        content = FrameLayout(this)
        column.addView(
            content,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )
        column.addView(buildBottomNav())
        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(cream)
            addView(
                column,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
        setContentView(rootLayout)
        AdhanScheduler.scheduleAll(this)
        showScreen(screenFromIntent(intent))
        maybeShowSplashAndGuide(intent)
        // Nama tempat belum teratasi (mis. dari versi lama): cari sekarang.
        if (!isDemoLocation && !placeNameOverride && !placeNameResolved) {
            resolvePlaceNameAsync()
        }
        // Lokasi otomatis (v2.7.1): sesudah layar pertama tampil,
        // perbarui lokasi tanpa pengguna harus memencet apa pun.
        handler.postDelayed({ maybeAutoUpdateLocation() }, 1200L)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        showScreen(screenFromIntent(intent))
    }

    /** Layar tujuan dari widget/notifikasi (extra EXTRA_SCREEN). */
    private fun screenFromIntent(intent: android.content.Intent?): Screen =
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
                    tajwidLessonId = lessonId
                }
                Screen.TAJWID_LESSON
            }
            SCREEN_QURAN -> {
                val surah = intent.getIntExtra(MurottalService.EXTRA_SURAH, 0)
                if (surah in 1..114) {
                    readingSurah = surah
                    readingAyah = intent
                        .getIntExtra(MurottalService.EXTRA_AYAH, 1)
                        .coerceIn(1, QuranData.surah(surah).ayahCount)
                }
                Screen.QURAN_READ
            }
            else -> Screen.HOME
        }

    private fun restoreMurottalPrefs() {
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

    override fun onResume() {
        super.onResume()
        registerSensors()
        handler.post(ticker)
        // Sorotan ayat murottal mengikuti ayat yang sedang dibaca,
        // TANPA mengembalikan guliran ke atas (bug v1.2.0): posisi
        // gulir dipertahankan, dan layar hanya digeser seperlunya
        // bila ayat yang dibaca keluar dari pandangan.
        MurottalState.listener = {
            if (screen == Screen.TAJWID_LESSON) {
                // Contoh tajwid diperbarui di tempat; layar tidak
                // dibangun ulang dan tidak pindah ke Al-Qur'an.
                refreshTajwidExamples()
            }
            if (screen == Screen.MUROTTAL_DETAIL) {
                updateMurottalInPlace(false)
            }
            if (screen == Screen.QURAN_READ) {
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
                if (uiKey == lastMurottalUiKey &&
                    wordKey != lastWordUiKey
                ) {
                    // Hanya kata yang berganti: sorot kata baru di
                    // tempat, panel dan guliran tidak disentuh
                    // kecuali baris kata aktif keluar pandangan.
                    lastWordUiKey = wordKey
                    refreshWordHighlight()
                }
                if (uiKey != lastMurottalUiKey) {
                    lastWordUiKey = wordKey
                    val ayahChanged = playingAyah != lastMurottalUiAyah
                    lastMurottalUiKey = uiKey
                    lastMurottalUiAyah = playingAyah
                    val pageChanged = playingSurah in 1..114 &&
                        playingAyah >= 1 &&
                        (playingSurah != readingSurah ||
                            (playingAyah - 1) / quranPageSize !=
                            (readingAyah - 1) / quranPageSize)
                    if (pageChanged) {
                        // Audio menyeberang halaman/surah: bangun
                        // halaman baru sekali, lalu gulir ke ayat
                        // aktif SETELAH layout selesai.
                        readingSurah = playingSurah
                        readingAyah = playingAyah
                        quranFollowAyah = true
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
        showScreen(screen) // segarkan jadwal/tanggal
    }

    override fun onPause() {
        super.onPause()
        MurottalState.listener = null
        stopGuideLocation()
        stopPreview()
        sensorManager?.unregisterListener(this)
        handler.removeCallbacks(ticker)
    }

    // =====================================================================
    // Kerangka & navigasi bawah
    // =====================================================================


    private fun buildBottomNav(): View {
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
            navItems[scr] = Triple(item, icon, text)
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

    private fun refreshNav() {
        for ((scr, triple) in navItems) {
            val (item, icon, label) = triple
            // Layar turunan diakses dari Beranda/Jadwal; sorot induknya.
            val effective = when (screen) {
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
                else -> screen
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

    private fun showScreen(scr: Screen, recordHistory: Boolean = true) {
        val previousScreen = screen
        // Tombol kembali mengikuti halaman/tab sebelumnya (v2.1.1):
        // catat halaman sekarang sebelum pindah layar. Segarkan
        // layar yang sama tidak dicatat.
        if (recordHistory && scr != screen) {
            navStack.push(navSnapshot())
        }
        // Pindah dari layar pelajaran tajwid menghentikan audio
        // contohnya; membangun ulang pelajaran yang sama tidak.
        val toSameLesson = scr == Screen.TAJWID_LESSON &&
            tajwidLessonId != null &&
            tajwidLessonId == tajwidDisplayedLessonId
        if (TajwidPlaybackLogic.shouldStopWhenLeaving(
                tajwidActiveKey,
                screen == Screen.TAJWID_LESSON,
                toSameLesson
            )
        ) {
            stopTajwidAudio()
        }
        // Keluar layar panduan menghentikan pemakaian lokasi;
        // tidak ada pelacakan latar (v2.3.0).
        if (screen == Screen.GUIDE && scr != Screen.GUIDE) {
            stopGuideLocation()
            guideStarted = false
        }
        screen = scr
        compassView = null
        if (scr != Screen.KIBLAT) compassWasAligned = false
        skyMotionView = null
        headingStatusView = null
        headingSeek = null
        countdownView = null
        countdownLabelView = null
        iqamahBanner = null
        iqamahBannerText = null
        ramadanBannerText = null
        prayerCardImage = null
        currentPeriod = null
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
            (scr == Screen.GUIDE && guideStarted)
        ) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        content.removeAllViews()
        content.addView(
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
            animatePageEnter(content.getChildAt(0), scr)
        }
    }

    /** Animasi halus boleh jalan sekarang (v2.7.3). */
    private fun animationsEnabled(): Boolean {
        val scale = try {
            android.provider.Settings.Global.getFloat(
                contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        val powerSave = try {
            (getSystemService(Context.POWER_SERVICE) as? PowerManager)
                ?.isPowerSaveMode == true
        } catch (_: Exception) {
            false
        }
        return AnimationLogic.enabled(
            PersonalizationSettings(this).smoothAnimations,
            scale, powerSave
        )
    }

    /** Halaman masuk: memudar dan naik halus, kartu berurutan. */
    private fun animatePageEnter(view: View?, scr: Screen) {
        if (view == null || !animationsEnabled()) return
        // Pindah surah bergeser seperti membalik halaman.
        val slideX = if (scr == Screen.QURAN_READ &&
            pendingSurahSlide != 0
        ) {
            pendingSurahSlide * dp(36).toFloat()
        } else {
            0f
        }
        pendingSurahSlide = 0
        view.alpha = 0f
        view.translationX = slideX
        view.translationY = if (slideX == 0f) dp(14).toFloat() else 0f
        view.animate().alpha(1f).translationX(0f).translationY(0f)
            .setDuration(AnimationLogic.PAGE_ENTER_MS)
            .setInterpolator(
                android.view.animation.DecelerateInterpolator()
            )
            .start()
        // Kartu-kartu pertama masuk berurutan sangat singkat.
        val column = (view as? ScrollView)?.getChildAt(0)
            as? LinearLayout ?: return
        var shown = 0
        for (i in 0 until column.childCount) {
            if (shown >= 8) break
            val child = column.getChildAt(i)
            if (child.height == 0 && child.layoutParams?.height == dp(0)) {
                continue
            }
            child.alpha = 0f
            child.translationY = dp(10).toFloat()
            child.animate().alpha(1f).translationY(0f)
                .setStartDelay(AnimationLogic.staggerDelayMs(shown))
                .setDuration(240L)
                .setInterpolator(
                    android.view.animation.DecelerateInterpolator()
                )
                .start()
            shown++
        }
    }

    /** Denyut lembut sekali, misalnya lingkaran dzikir. */
    private fun pulseView(view: View, scale: Float) {
        if (!animationsEnabled()) return
        view.animate().cancel()
        view.scaleX = 1f
        view.scaleY = 1f
        view.animate().scaleX(scale).scaleY(scale)
            .setDuration(110L)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f)
                    .setDuration(160L).start()
            }
            .start()
    }

    /** Muncul membesar kecil, misalnya centang dan bintang. */
    private fun popIn(view: View, delayMs: Long = 0L) {
        if (!animationsEnabled()) return
        view.alpha = 0f
        view.scaleX = 0.6f
        view.scaleY = 0.6f
        view.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setStartDelay(delayMs)
            .setDuration(260L)
            .setInterpolator(
                android.view.animation.OvershootInterpolator(1.4f)
            )
            .start()
    }


    // =====================================================================
    // Splash animasi & panduan interaktif pertama kali (v2.0)
    // =====================================================================

    private fun maybeShowSplashAndGuide(intent: Intent?) {
        val deepLink = intent?.hasExtra(EXTRA_SCREEN) == true
        if (!OnboardingLogic.shouldShowSplash(splashShownThisProcess, deepLink)) {
            return
        }
        splashShownThisProcess = true
        val scale = try {
            android.provider.Settings.Global.getFloat(
                contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        val duration = if (animationsEnabled()) {
            OnboardingLogic.splashDurationMs(scale)
        } else {
            0L
        }
        if (duration <= 0L) {
            maybeShowGuide()
            return
        }
        val overlay = FrameLayout(this).apply {
            setBackgroundColor(cream)
            isClickable = true
            contentDescription = Lang.tr("Logo Qiblatku")
        }
        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val logoBox = FrameLayout(this)
        val compass = icon(R.drawable.ic_compass, 150, gold, null).apply {
            alpha = 0.35f
        }
        logoBox.addView(
            compass,
            FrameLayout.LayoutParams(dp(150), dp(150), Gravity.CENTER)
        )
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.qiblatku_logo)
            contentDescription = Lang.tr("Logo Qiblatku")
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        logoBox.addView(
            logo,
            FrameLayout.LayoutParams(dp(118), dp(118), Gravity.CENTER)
        )
        center.addView(logoBox, LinearLayout.LayoutParams(dp(170), dp(170)))
        center.addView(spacer(14))
        val name = text("Qiblatku", 30f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            alpha = 0f
        }
        center.addView(name)
        center.addView(spacer(4))
        val tagline = text(
            "Jadwal Sholat & Arah Kiblat", 14f, teal, bold = true
        ).apply {
            gravity = Gravity.CENTER
            alpha = 0f
        }
        center.addView(tagline)
        overlay.addView(
            center,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        rootLayout.addView(
            overlay,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        var dismissed = false
        fun dismiss() {
            if (dismissed) return
            dismissed = true
            rootLayout.removeView(overlay)
            maybeShowGuide()
        }
        overlay.setOnClickListener { dismiss() }
        // Kubah dan kompas logo bergerak masuk: kompas berputar
        // mengecil ke tempatnya, kubah naik membesar lembut.
        compass.rotation = -70f
        compass.scaleX = 1.18f
        compass.scaleY = 1.18f
        compass.animate().rotation(25f).scaleX(1f).scaleY(1f)
            .alpha(0.5f)
            .setDuration(duration)
            .setInterpolator(
                android.view.animation.DecelerateInterpolator()
            )
            .start()
        logo.scaleX = 0.72f
        logo.scaleY = 0.72f
        logo.translationY = dp(26).toFloat()
        logo.alpha = 0f
        logo.animate().scaleX(1f).scaleY(1f).translationY(0f)
            .alpha(1f)
            .setDuration(duration * 2 / 3)
            .setInterpolator(
                android.view.animation.OvershootInterpolator(1.2f)
            )
            .start()
        name.translationY = dp(12).toFloat()
        name.animate().alpha(1f).translationY(0f)
            .setStartDelay(duration / 4)
            .setDuration(duration / 2).start()
        tagline.translationY = dp(12).toFloat()
        tagline.animate().alpha(1f).translationY(0f)
            .setStartDelay(duration / 3)
            .setDuration(duration / 2).start()
        overlay.postDelayed({ dismiss() }, duration)
    }

    private fun guideDone(): Boolean =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .getBoolean(OnboardingLogic.PREF_GUIDE_DONE, false)

    private fun maybeShowGuide() {
        if (OnboardingLogic.shouldShowGuide(guideDone())) {
            showGuide(0)
        }
    }

    private data class GuideStep(
        val targetTag: String?,
        val titleId: String,
        val titleEn: String,
        val bodyId: String,
        val bodyEn: String
    )

    private fun guideSteps(): List<GuideStep> = listOf(
        GuideStep(
            "tour_prayer",
            "Jadwal dan hitung mundur",
            "Schedule and countdown",
            "Kartu ini menunjukkan sholat berikutnya, jamnya, dan " +
                "hitung mundur. Ilustrasinya berubah pagi, siang, " +
                "sore, dan malam.",
            "This card shows the next prayer, its time, and a " +
                "countdown. Its illustration changes morning, " +
                "midday, afternoon, and night."
        ),
        GuideStep(
            "tour_location",
            "Lokasi dan nama tempat",
            "Location and place name",
            "Jadwal mengikuti lokasi aktifmu. Ketuk menu Lokasi " +
                "untuk memakai GPS atau menyimpan lokasi lain.",
            "Times follow your active location. Tap Location to " +
                "use GPS or save another place."
        ),
        GuideStep(
            "tour_kiblat",
            "Arah kiblat",
            "Qibla direction",
            "Kompas kiblat mengikuti gerakan HP. Pegang HP " +
                "mendatar dan jauhkan dari benda logam.",
            "The qibla compass follows your phone. Hold it flat " +
                "and away from metal objects."
        ),
        GuideStep(
            "tour_masjid",
            "Masjid terdekat",
            "Nearest mosque",
            "Cari masjid dan musholla di sekitarmu, lengkap " +
                "dengan jarak dan tombol rute.",
            "Find mosques and prayer rooms near you, with " +
                "distance and a route button."
        ),
        GuideStep(
            "tour_tracker",
            "Tracker ibadah",
            "Worship tracker",
            "Tandai sholat yang sudah dikerjakan, lihat " +
                "kebiasaan pekan ini, dan catatan qadha.",
            "Mark prayers you have done, see this week's " +
                "habits, and your qadha notes."
        ),
        GuideStep(
            "tour_belajar",
            "Belajar dan Al-Qur'an",
            "Learn and the Qur'an",
            "Baca Al-Qur'an tanpa internet, dengarkan murottal " +
                "per ayat, dan belajar tajwid bertahap.",
            "Read the Qur'an offline, listen to recitation per " +
                "verse, and learn tajwid step by step."
        ),
        GuideStep(
            "tour_settings",
            "Izin agar adzan berbunyi",
            "Permissions so the adhan sounds",
            "Izinkan notifikasi dan alarm tepat waktu, lalu " +
                "bebaskan Qiblatku dari hemat baterai agar adzan " +
                "berbunyi meski aplikasi ditutup. Panduan lengkap " +
                "ada di Bantuan & tentang.",
            "Allow notifications and exact alarms, then exempt " +
                "Qiblatku from battery saving so the adhan sounds " +
                "even when the app is closed. The full guide is " +
                "in Help & About."
        )
    )

    /** Tur sorotan interaktif di atas UI sungguhan. */
    fun showGuide(step: Int) {
        if (screen != Screen.HOME) showScreen(Screen.HOME)
        val steps = guideSteps()
        val current = steps[step.coerceIn(0, steps.size - 1)]
        val overlay = object : FrameLayout(this) {
            var hole: android.graphics.RectF? = null
            override fun dispatchDraw(canvas: Canvas) {
                val paint = Paint().apply {
                    color = Color.argb(165, 20, 18, 12)
                }
                val h = hole
                if (h == null) {
                    canvas.drawRect(
                        0f, 0f, width.toFloat(), height.toFloat(), paint
                    )
                } else {
                    canvas.drawRect(0f, 0f, width.toFloat(), h.top, paint)
                    canvas.drawRect(
                        0f, h.bottom, width.toFloat(), height.toFloat(), paint
                    )
                    canvas.drawRect(0f, h.top, h.left, h.bottom, paint)
                    canvas.drawRect(
                        h.right, h.top, width.toFloat(), h.bottom, paint
                    )
                    val ring = Paint().apply {
                        color = gold
                        style = Paint.Style.STROKE
                        strokeWidth = dp(3).toFloat()
                        isAntiAlias = true
                    }
                    canvas.drawRoundRect(
                        h, dp(18).toFloat(), dp(18).toFloat(), ring
                    )
                }
                super.dispatchDraw(canvas)
            }
        }
        overlay.isClickable = true
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(text(
            if (Lang.english) {
                "Step ${step + 1} of ${steps.size}"
            } else {
                "Langkah ${step + 1} dari ${steps.size}"
            },
            12f, teal, bold = true
        ))
        card.addView(spacer(6))
        card.addView(text(
            if (Lang.english) current.titleEn else current.titleId,
            18f, ink, bold = true
        ))
        card.addView(spacer(6))
        card.addView(text(
            if (Lang.english) current.bodyEn else current.bodyId,
            14f, muted
        ))
        card.addView(spacer(14))
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        fun finish() {
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(OnboardingLogic.PREF_GUIDE_DONE, true)
                .apply()
            rootLayout.removeView(overlay)
        }
        val skipBtn = smallButton("Lewati") { finish() }
        buttons.addView(
            skipBtn,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
            )
        )
        buttons.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )
        if (step > 0) {
            val backBtn = smallButton("Kembali") {
                rootLayout.removeView(overlay)
                showGuide(OnboardingLogic.prevStep(step))
            }
            buttons.addView(
                backBtn,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
                )
            )
            buttons.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        }
        val nextBtn = smallButton(
            if (OnboardingLogic.isLast(step)) "Selesai" else "Berikutnya"
        ) {
            rootLayout.removeView(overlay)
            if (OnboardingLogic.isLast(step)) {
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(OnboardingLogic.PREF_GUIDE_DONE, true)
                    .apply()
            } else {
                showGuide(OnboardingLogic.nextStep(step))
            }
        }
        buttons.addView(
            nextBtn,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
            )
        )
        card.addView(buttons)
        val cardLp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        )
        cardLp.setMargins(dp(16), dp(16), dp(16), dp(16))
        overlay.addView(card, cardLp)
        if (animationsEnabled()) {
            card.alpha = 0f
            card.translationY = dp(36).toFloat()
            card.animate().alpha(1f).translationY(0f)
                .setDuration(320L)
                .setInterpolator(
                    android.view.animation.DecelerateInterpolator()
                )
                .start()
        }
        rootLayout.addView(
            overlay,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        // Sorot target sungguhan setelah layout; gulir seperlunya.
        overlay.post {
            val target = current.targetTag?.let {
                content.findViewWithTag<View>(it)
            }
            if (target != null) {
                val scroll = content.getChildAt(0) as? ScrollView
                if (scroll != null) {
                    var y = 0
                    var v: View? = target
                    while (v != null && v !== scroll) {
                        y += v.top
                        v = v.parent as? View
                    }
                    val desired = (y - dp(90)).coerceAtLeast(0)
                    if (kotlin.math.abs(scroll.scrollY - desired) > dp(40)) {
                        scroll.scrollTo(0, desired)
                    }
                }
                overlay.post {
                    val loc = IntArray(2)
                    target.getLocationOnScreen(loc)
                    val rootLoc = IntArray(2)
                    overlay.getLocationOnScreen(rootLoc)
                    val pad = dp(6).toFloat()
                    overlay.hole = android.graphics.RectF(
                        loc[0] - rootLoc[0] - pad,
                        loc[1] - rootLoc[1] - pad,
                        loc[0] - rootLoc[0] + target.width + pad,
                        loc[1] - rootLoc[1] + target.height + pad
                    )
                    overlay.invalidate()
                }
            }
        }
    }

    private fun scrollColumn(): Pair<ScrollView, LinearLayout> {
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // Satu grid margin untuk semua layar; padding bawah lega agar
            // konten terakhir tidak tertutup navigasi bawah.
            setPadding(dp(pagePad), dp(14), dp(pagePad), dp(28))
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(cream)
            isFillViewport = true
            clipToPadding = false
            addView(
                column,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        return scroll to column
    }

    // =====================================================================
    // Layar Beranda
    // =====================================================================



    /** Peringatan Beranda bila adzan berisiko tidak berbunyi. */
    private fun buildAdhanWarningCard(): View? {
        val summary = permissionSummary()
        if (summary.allImportantOk()) return null
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(themed("#FFF3D6"), 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        card.addView(sectionHeader(R.drawable.ic_bell_ring, "Adzan belum siap berbunyi"))
        card.addView(spacer(6))
        card.addView(text(
            "Masih perlu: " + summary.missingLabels().joinToString(", ") +
                ". Di HP Xiaomi/POCO, nyalakan juga Mulai otomatis " +
                "untuk Qiblatku dan kunci Qiblatku di aplikasi terakhir.",
            13f, themed("#6B4E0E")
        ))
        card.addView(spacer(10))
        card.addView(actionButton(
            "Perbaiki izin adzan", R.drawable.ic_shield, tealBg, Color.WHITE
        ) { showScreen(Screen.HELP) })
        return card
    }

    private fun adhanLogLabel(): String {
        fun stamp(millis: Long): String {
            if (millis <= 0L) return "belum ada"
            val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
            return String.format(
                java.util.Locale.US, "%02d/%02d %02d:%02d",
                cal.get(java.util.Calendar.DAY_OF_MONTH),
                cal.get(java.util.Calendar.MONTH) + 1,
                cal.get(java.util.Calendar.HOUR_OF_DAY),
                cal.get(java.util.Calendar.MINUTE)
            )
        }
        val next = if (AdhanLog.nextAt(this) > 0L) {
            "Adzan berikutnya ${AdhanLog.nextName(this)} pukul " +
                stamp(AdhanLog.nextAt(this)) +
                if (AdhanLog.nextExact(this)) " (tepat waktu)." else
                    " (belum tepat waktu, izinkan alarm tepat waktu)."
        } else {
            "Adzan berikutnya belum terjadwal."
        }
        val last = when {
            AdhanLog.playedAt(this) >= AdhanLog.failedAt(this) &&
                AdhanLog.playedAt(this) > 0L ->
                "Terakhir berbunyi ${stamp(AdhanLog.playedAt(this))}."
            AdhanLog.failedAt(this) > 0L ->
                "Terakhir gagal berbunyi ${stamp(AdhanLog.failedAt(this))}. " +
                    "Periksa izin dan hemat baterai di bawah."
            AdhanLog.firedAt(this) > 0L ->
                "Terakhir waktunya tiba ${stamp(AdhanLog.firedAt(this))}."
            else -> "Belum ada adzan yang tercatat berbunyi."
        }
        return "$next $last"
    }

    /**
     * Kartu Al-Qur'an di Beranda (v2.3.1): satu kartu ringkas
     * sesudah kartu jadwal. Ketuk kartu/tombol melanjutkan ayat
     * terakhir dibaca, chip surah pilihan cepat membuka surahnya,
     * baris ayat hari ini membuka ayat itu. Semua masuk riwayat
     * navigasi, jadi tombol kembali pulang ke Beranda.
     */
    private fun buildHomeQuranCard(): View {
        val lastRead = store().quranLastRead()
        val target = HomeQuran.continueTarget(lastRead)
        val targetInfo = QuranData.surah(target.first)
        val hasLast = HomeQuran.hasLastRead(lastRead)
        val card = LinearLayout(this).apply {
            tag = "tour_quran_home"
            orientation = LinearLayout.VERTICAL
            background = roundedBg(darkGreen, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            contentDescription = Lang.tr(
                if (hasLast) {
                    "Al-Qur'an, lanjutkan membaca ${targetInfo.latinName} " +
                        "ayat ${target.second}"
                } else {
                    "Al-Qur'an, mulai membaca"
                }
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { openQuran(target.first, target.second) }
        }
        // Kepala: ikon + Al-Qur'an | nama Arab surah tujuan (kanan)
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            icon(R.drawable.ic_book, 22, goldOnGreen, "Al-Qur'an"),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        head.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        head.addView(text("Al-Qur'an", 17f, Color.WHITE, bold = true).apply {
            maxLines = 1
        })
        head.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )
        head.addView(arabicText(targetInfo.arabicName, 20f, Color.WHITE))
        card.addView(head)
        card.addView(spacer(6))
        card.addView(text(
            if (hasLast) {
                "Terakhir dibaca: ${targetInfo.latinName} ayat ${target.second}"
            } else {
                "114 surah dengan terjemahan Bahasa Indonesia"
            },
            14.5f, Color.WHITE, bold = true
        ).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        card.addView(spacer(2))
        card.addView(text(
            if (hasLast) {
                "Ketuk untuk melanjutkan dari ayat terakhir."
            } else {
                "Ketuk untuk mulai membaca dari Al-Fatihah."
            },
            12.5f, themed("#CFE8D8")
        ).apply { maxLines = 1 })
        card.addView(spacer(12))
        card.addView(actionButton(
            if (hasLast) "Lanjutkan membaca" else "Baca Al-Qur'an",
            R.drawable.ic_book, gold, onGold
        ) { openQuran(target.first, target.second) })
        card.addView(spacer(10))
        // Surah pilihan cepat: empat chip sama lebar.
        val quick = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((index, surahNo) in HomeQuran.quickSurahs.withIndex()) {
            val info = QuranData.surah(surahNo)
            val chip = text(info.latinName, 11.5f, Color.WHITE, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                background = roundedBg(Color.parseColor("#33755A"), 14f)
                setPadding(dp(4), dp(10), dp(4), dp(10))
                contentDescription = Lang.tr("Baca ${info.latinName}")
                isClickable = true
                isFocusable = true
                setOnClickListener { openQuran(surahNo, 1) }
            }
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            when (index) {
                0 -> lp.setMargins(0, 0, dp(3), 0)
                HomeQuran.quickSurahs.lastIndex ->
                    lp.setMargins(dp(3), 0, 0, 0)
                else -> lp.setMargins(dp(3), 0, dp(3), 0)
            }
            quick.addView(chip, lp)
        }
        card.addView(quick)
        card.addView(spacer(8))
        // Semua surah: satu ketuk dari Beranda ke daftar 114 surah
        // (v2.7.2), tanpa harus lewat menu Belajar.
        val allSurah = text("Semua surah (114)", 13f, Color.WHITE, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            background = roundedBg(Color.parseColor("#33755A"), 14f)
            setPadding(dp(4), dp(11), dp(4), dp(11))
            contentDescription = Lang.tr("Semua surah")
            isClickable = true
            isFocusable = true
            setOnClickListener { showScreen(Screen.QURAN_LIST) }
        }
        card.addView(allSurah)
        card.addView(spacer(4))
        // Ayat hari ini ringkas satu baris, ketuk membuka ayatnya.
        val (verseSurah, verseAyah) =
            BelajarData.verseForDay(LocalDate.now().dayOfYear)
        val verseInfo = QuranData.surah(verseSurah)
        val verseRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(2))
            contentDescription = Lang.tr(
                "Ayat hari ini, QS. ${verseInfo.latinName} ayat $verseAyah"
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { openQuran(verseSurah, verseAyah) }
        }
        verseRow.addView(text("Ayat hari ini", 12f, goldOnGreen, bold = true).apply {
            maxLines = 1
        })
        verseRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        verseRow.addView(text(
            "QS. ${verseInfo.latinName} ayat $verseAyah",
            12.5f, Color.WHITE
        ).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        verseRow.addView(
            icon(R.drawable.ic_chevron_right, 18, Color.WHITE, null),
            LinearLayout.LayoutParams(dp(18), dp(18))
        )
        card.addView(verseRow)
        return card
    }

    private fun buildHome(): View {
        val (scroll, col) = scrollColumn()

        // Kepala: logo | salam + tanggal | tombol lonceng (satu garis dasar)
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.qiblatku_logo)
            contentDescription = Lang.tr("Logo Qiblatku")
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(48), dp(48)))
        val headerText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        headerText.addView(text("Assalamu'alaikum", 19f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        headerText.addView(text(dateLabel(), 12f, muted).apply {
            maxLines = 2
        })
        header.addView(
            headerText,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val bell = FrameLayout(this).apply {
            tag = "tour_settings"
            background = roundedBg(themed("#F7E3B8"), 16f)
            contentDescription = Lang.tr("Pengaturan adzan")
            isClickable = true
            setOnClickListener { showScreen(Screen.SETTINGS) }
            addView(
                icon(R.drawable.ic_bell, 22, ink, "Pengaturan adzan"),
                FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
            )
        }
        header.addView(bell, LinearLayout.LayoutParams(dp(44), dp(44)))
        col.addView(header)
        buildAdhanWarningCard()?.let { warning ->
            col.addView(spacer(12))
            col.addView(warning)
        }
        col.addView(spacer(14))

        // Pil Ibadah / Belajar: dua separuh sama lebar, ikon + label di tengah
        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(themed("#F1E4C8"), 26f)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            gravity = Gravity.CENTER_VERTICAL
        }
        fun segment(iconRes: Int, label: String, selected: Boolean, action: () -> Unit): View {
            val seg = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                if (selected) background = roundedBg(cardColor, 21f)
                contentDescription = label
                setOnClickListener { action() }
                addView(icon(iconRes, 20, if (selected) ink else muted, label),
                    LinearLayout.LayoutParams(dp(20), dp(20)))
                addView(View(this@MainActivity), LinearLayout.LayoutParams(dp(8), 1))
                addView(text(label, 15f, if (selected) ink else muted, bold = selected).apply {
                    maxLines = 1
                })
            }
            return seg
        }
        pill.addView(
            segment(R.drawable.ic_mosque, "Ibadah", true) {},
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )
        pill.addView(View(this), LinearLayout.LayoutParams(dp(6), 1))
        pill.addView(
            segment(R.drawable.ic_book, "Belajar", false) {
                showScreen(Screen.BELAJAR)
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )
        col.addView(pill)
        col.addView(spacer(14))

        // Kartu biru jadwal
        col.addView(buildPrayerCard())

        // Banner hitung mundur iqamah (hanya tampil saat jeda iqamah berjalan)
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(themed("#FFF3D6"), 18f)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            visibility = View.GONE
        }
        banner.addView(
            icon(R.drawable.ic_timer, 22, themed("#9A6B12"), "Iqamah"),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        banner.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        val bannerText = text("", 14.5f, themed("#6B4E0E"), bold = true).apply {
            maxLines = 2
        }
        banner.addView(
            bannerText,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        iqamahBanner = banner
        iqamahBannerText = bannerText
        // Margin atas pada banner sendiri agar tidak ada celah ganda
        // saat banner tersembunyi.
        val bannerLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        bannerLp.setMargins(0, dp(12), 0, 0)
        col.addView(banner, bannerLp)

        // Kartu Ramadhan (v1.0): imsak, Subuh, berbuka + hitung mundur.
        if (RamadanSettings(this).isActive()) {
            col.addView(spacer(12))
            col.addView(buildRamadanHomeCard())
        }
        col.addView(spacer(12))

        // Kartu Al-Qur'an (v2.3.1): langsung sesudah kartu jadwal,
        // satu kartu ringkas, tidak menumpuk menu lain.
        col.addView(buildHomeQuranCard())
        col.addView(spacer(12))

        // Tombol kiblat besar
        val qibla = RustBridge.qibla(lat, lng)
        val qiblaBtn = LinearLayout(this).apply {
            tag = "tour_kiblat"
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(darkGreen, 22f)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            contentDescription = Lang.tr("Buka arah kiblat")
            setOnClickListener { showScreen(Screen.KIBLAT) }
            addView(
                icon(R.drawable.ic_navigation, 24, Color.WHITE, null),
                LinearLayout.LayoutParams(dp(24), dp(24))
            )
            addView(View(this@MainActivity), LinearLayout.LayoutParams(dp(12), 1))
            val texts = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
            }
            texts.addView(text(
                "Arah Kiblat ${qibla[0].roundToInt()}°",
                16f, Color.WHITE, bold = true
            ).apply { maxLines = 1 })
            texts.addView(text(
                "${formatKm(qibla[1])} ke Ka'bah",
                12.5f, themed("#CFE8D8")
            ).apply { maxLines = 1 })
            addView(
                texts,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                icon(R.drawable.ic_chevron_right, 22, Color.WHITE, null),
                LinearLayout.LayoutParams(dp(22), dp(22))
            )
        }
        col.addView(qiblaBtn)
        col.addView(spacer(20))

        // Menu: grid simetris 4 kolom, label di tengah bawah ubin
        col.addView(text("Menu", 17f, ink, bold = true))
        col.addView(spacer(10))
        val tiles = listOf(
            Tile(R.drawable.ic_compass, "Kiblat", "#1E7FA8") { showScreen(Screen.KIBLAT) },
            Tile(R.drawable.ic_mosque, "Jadwal", "#4A6FC4") { showScreen(Screen.JADWAL) },
            Tile(R.drawable.ic_map_pin, "Lokasi", "#D96F1E") { showLocationDialog() },
            Tile(R.drawable.ic_doa, "Do'a", "#3E8E4F") { showScreen(Screen.DOA) },
            Tile(R.drawable.ic_dzikir, "Dzikir", "#B07D10") { showScreen(Screen.DZIKIR) },
            Tile(R.drawable.ic_tracker, "Tracker", "#7E5FC7") { showScreen(Screen.TRACKER) },
            Tile(R.drawable.ic_notes, "Catatan", "#D95F36") { showScreen(Screen.CATATAN) },
            Tile(R.drawable.ic_moon_star, "Ramadhan", "#256B4F") { showScreen(Screen.RAMADAN) },
            Tile(R.drawable.ic_doa, "Zakat", "#0B6B74") { showScreen(Screen.ZAKAT) },
            Tile(R.drawable.ic_book, "Belajar", "#4A6FC4") { showScreen(Screen.BELAJAR) },
            Tile(R.drawable.ic_calendar, "Kalender", "#7E5FC7") { showScreen(Screen.HIJRI_CALENDAR) },
            Tile(R.drawable.ic_mosque, "Tempat", "#0B6B74") { showScreen(Screen.MASJID) }
        )
        for ((rowIndex, rowTiles) in tiles.chunked(4).withIndex()) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (tile in rowTiles) {
                row.addView(
                    buildTile(tile),
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                )
            }
            col.addView(row)
            if (rowIndex < 2) col.addView(spacer(14))
        }
        col.addView(spacer(16))

        // Kartu info kecil: tiga kolom sama lebar, tepi sejajar grid
        val info = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val infos = listOf(
            arrayOf("mosque", "Kemenag", "Subuh 20° • Isya 18°", "#F7E3B8"),
            arrayOf("offline", "Tanpa internet", "Jadwal dihitung di HP", "#E3D9F7"),
            arrayOf("pin", locationSource, locationName, "#D6F0DC")
        )
        for ((index, item) in infos.withIndex()) {
            val (kind, title, sub, color) = item
            val iconRes = when (kind) {
                "mosque" -> R.drawable.ic_mosque
                "offline" -> R.drawable.ic_offline
                else -> R.drawable.ic_map_pin
            }
            val card = LinearLayout(this).apply {
                if (index == 2) tag = "tour_location"
                orientation = LinearLayout.VERTICAL
                background = roundedBg(themed(color), 18f)
                setPadding(dp(11), dp(11), dp(11), dp(11))
            }
            card.addView(icon(iconRes, 20, ink, title),
                LinearLayout.LayoutParams(dp(20), dp(20)))
            card.addView(spacer(6))
            card.addView(text(title, 13f, ink, bold = true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            card.addView(text(sub, 11f, muted).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            })
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            when (index) {
                0 -> lp.setMargins(0, 0, dp(4), 0)
                1 -> lp.setMargins(dp(4), 0, dp(4), 0)
                else -> lp.setMargins(dp(4), 0, 0, 0)
            }
            info.addView(card, lp)
        }
        col.addView(info)
        return scroll
    }

    private data class Tile(val iconRes: Int, val label: String, val color: String, val action: () -> Unit)

    private fun buildTile(tile: Tile): View {
        val boxSize = if (compact) 56 else 64
        val box = LinearLayout(this).apply {
            tag = "tour_" + tile.label.lowercase()
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(3), 0, dp(3), 0)
            contentDescription = tile.label
            setOnClickListener { tile.action() }
        }
        val iconBox = FrameLayout(this).apply {
            background = roundedBg(Color.parseColor(tile.color), 18f)
            addView(
                icon(tile.iconRes, 28, Color.WHITE, tile.label),
                FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER)
            )
        }
        box.addView(iconBox, LinearLayout.LayoutParams(dp(boxSize), dp(boxSize)))
        box.addView(spacer(6))
        box.addView(text(tile.label, 12.5f, ink).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        return box
    }



    /** Periode ilustrasi saat ini menurut waktu sholat lokasi terpilih. */
    private fun currentTimePeriod(): String {
        val today = todayTimes()
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        return ScheduleLogic.timeOfDayPeriod(
            nowMinutes, today[0], today[2], today[3], today[4]
        )
    }

    private fun periodDrawable(period: String): Int =
        if (RamadanSettings(this).isActive()) {
            // Mode Ramadhan: ilustrasi khusus berlentera (v1.0).
            R.drawable.card_ramadan
        } else {
            when (period) {
                "pagi" -> R.drawable.card_pagi
                "siang" -> R.drawable.card_siang
                "sore" -> R.drawable.card_sore
                else -> R.drawable.card_malam
            }
        }

    /** Ganti ilustrasi kartu bila periode berubah (dipanggil ticker tiap detik). */
    private fun refreshPrayerCardImage() {
        val image = prayerCardImage ?: return
        val period = currentTimePeriod()
        if (period != currentPeriod) {
            currentPeriod = period
            image.setImageResource(periodDrawable(period))
            image.contentDescription =
                if (RamadanSettings(this).isActive()) {
                    "Ilustrasi masjid malam Ramadhan berlentera"
                } else {
                    "Ilustrasi masjid waktu $period"
                }
            skyMotionView?.period =
                if (RamadanSettings(this).isActive()) "ramadan"
                else period
        }
    }

    private fun buildPrayerCard(): View {
        // Kartu: ilustrasi waktu hari sebagai latar (masjid di kanan),
        // scrim biru gelap di kiri agar teks putih tetap terbaca,
        // konten di atasnya. Sudut membulat dipotong rapi.
        val frame = FrameLayout(this).apply {
            tag = "tour_prayer"
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(themed("#1D5FA8"), themed("#2E86C9"))
            ).apply { cornerRadius = dp(26).toFloat() }
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(
                        0, 0, view.width, view.height, dp(26).toFloat()
                    )
                }
            }
        }
        val period = currentTimePeriod()
        currentPeriod = period
        val illustration = ImageView(this).apply {
            setImageResource(periodDrawable(period))
            contentDescription = Lang.tr("Ilustrasi masjid waktu $period")
            scaleType = ImageView.ScaleType.MATRIX
            // Center-crop yang diratakan ke kanan-bawah: masjid dan bukit
            // selalu terlihat, langit kosong di kiri untuk teks.
            addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                val drawable = (v as ImageView).drawable ?: return@addOnLayoutChangeListener
                val iw = drawable.intrinsicWidth.toFloat()
                val ih = drawable.intrinsicHeight.toFloat()
                if (iw <= 0 || ih <= 0 || v.width == 0 || v.height == 0) {
                    return@addOnLayoutChangeListener
                }
                val scale = maxOf(v.width / iw, v.height / ih)
                val matrix = Matrix()
                matrix.setScale(scale, scale)
                matrix.postTranslate(v.width - iw * scale, v.height - ih * scale)
                v.imageMatrix = matrix
            }
        }
        prayerCardImage = illustration
        frame.addView(
            illustration,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        // Langit bergerak pelan di atas ilustrasi, di bawah scrim
        // dan teks: awan berjalan, matahari/bulan mengikuti jam.
        val skyPeriod = period
        val sky = SkyMotionView(this).apply {
            this.period =
                if (RamadanSettings(this@MainActivity).isActive()) {
                    "ramadan"
                } else {
                    skyPeriod
                }
            motionEnabled = animationsEnabled()
            visibility = if (animationsEnabled()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        skyMotionView = sky
        frame.addView(
            sky,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        // Scrim kiri-ke-kanan untuk keterbacaan teks di atas langit terang.
        val scrim = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    themed("#BF0B3557"),
                    themed("#730B3557"),
                    themed("#000B3557")
                )
            )
        }
        frame.addView(
            scrim,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        frame.addView(
            card,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        val lightBlue = themed("#E3F1FC")
        val textShadow = themed("#73000000")

        // Baris lokasi: pin + nama tempat (hasil reverse-geocode)
        val locRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        locRow.addView(
            icon(R.drawable.ic_map_pin, 18, Color.WHITE, null),
            LinearLayout.LayoutParams(dp(18), dp(18))
        )
        locRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        locRow.addView(
            text(locationTitle(), 15f, Color.WHITE, bold = true).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                setShadowLayer(5f, 0f, 1.5f, textShadow)
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        card.addView(locRow)
        // Baris sekunder: koordinat + akurasi / catatan, sejajar nama tempat
        card.addView(text(coordsLabel(), 11.5f, lightBlue).apply {
            setPadding(dp(26), dp(2), 0, 0)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setShadowLayer(4f, 0f, 1f, textShadow)
        })
        if (isDemoLocation) {
            card.addView(
                text(
                    "Lokasi contoh — ketuk menu Lokasi untuk memakai lokasimu",
                    11.5f, lightBlue
                ).apply {
                    setPadding(dp(26), dp(2), 0, 0)
                    setShadowLayer(4f, 0f, 1f, textShadow)
                }
            )
        }
        card.addView(spacer(10))

        // Hitung mundur besar (mengecil di layar sempit)
        countdownView = text("--:--:--", countdownTextSize(), Color.WHITE, bold = true).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            maxLines = 1
            setShadowLayer(7f, 0f, 2f, textShadow)
        }
        card.addView(countdownView)
        countdownLabelView = text("menuju ...", 14f, lightBlue).apply {
            setShadowLayer(4f, 0f, 1f, textShadow)
        }
        card.addView(countdownLabelView)
        card.addView(spacer(14))

        // Baris lima waktu: lima kolom sama lebar di strip gelap
        val today = todayTimes()
        val next = nextPrayer()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(themed("#D917497F"), 18f)
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        for (idx in obligatoryIdx) {
            val isNext = next != null && next.dayOffset == 0 && next.index == idx
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                if (isNext) {
                    background = GradientDrawable().apply {
                        setColor(themed("#1D5FA8"))
                        cornerRadius = dp(14).toFloat()
                        setStroke(dp(2), Color.WHITE)
                    }
                }
                setPadding(dp(1), dp(9), dp(1), dp(9))
                contentDescription = Lang.tr("${prayerNames[idx]} ${formatMinutes(today[idx])}")
                setOnClickListener { showScreen(Screen.JADWAL) }
            }
            cell.addView(
                icon(prayerIcons[idx], 20, Color.WHITE, prayerNames[idx]),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
            cell.addView(spacer(5))
            cell.addView(text(
                formatMinutes(today[idx]),
                if (compact) 12.5f else 14f, Color.WHITE, bold = true
            ).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            cell.addView(text(
                prayerNames[idx],
                if (compact) 10f else 11.5f, lightBlue
            ).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(2), 0, dp(2), 0)
            row.addView(cell, lp)
        }
        card.addView(row)
        return frame
    }

    private fun countdownTextSize(): Float = when {
        screenWidthDp <= 340 -> 36f
        screenWidthDp <= 380 -> 42f
        else -> 46f
    }

    // =====================================================================
    // Layar Jadwal
    // =====================================================================


    private fun buildJadwal(): View {
        val (scroll, col) = scrollColumn()
        col.addView(text("Jadwal Sholat", 22f, ink, bold = true))
        col.addView(spacer(6))
        col.addView(locationHeader())
        col.addView(text(dateLabel(), 12.5f, muted).apply {
            setPadding(dp(24), dp(2), 0, 0)
        })
        col.addView(spacer(14))

        col.addView(scheduleCard("Hari ini", todayTimes(), highlightNext = true))
        col.addView(spacer(14))
        col.addView(scheduleCard("Besok", timesForOffset(1), highlightNext = false))
        col.addView(spacer(14))
        col.addView(actionButton(
            "Jadwal Bulanan", R.drawable.ic_calendar, tealBg, Color.WHITE
        ) { showScreen(Screen.JADWAL_BULANAN) })
        col.addView(spacer(14))
        col.addView(
            text(
                "Metode: ${PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())}, " +
                    "dihitung langsung di HP ini. " +
                    "Zona waktu mengikuti HP ini.",
                12f, muted
            )
        )
        return scroll
    }

    /** Baris lokasi: pin + nama tempat, koordinat di baris bawahnya. */
    private fun locationHeader(): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(
            icon(R.drawable.ic_map_pin, 16, teal, null),
            LinearLayout.LayoutParams(dp(16), dp(16))
        )
        row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        row.addView(
            text(locationTitle(), 14f, ink, bold = true).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        box.addView(row)
        box.addView(text(coordsLabel(), 12f, muted).apply {
            setPadding(dp(24), dp(2), 0, 0)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        return box
    }

    private fun scheduleCard(title: String, times: IntArray, highlightNext: Boolean): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(8))
        }
        card.addView(text(title, 16f, ink, bold = true))
        card.addView(spacer(6))
        val next = if (highlightNext) nextPrayer() else null
        for ((pos, idx) in prayerNames.indices.withIndex()) {
            val isNext = next != null && next.dayOffset == 0 && next.index == idx
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (isNext) background = roundedBg(themed("#DFF3E4"), 16f)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            }
            val iconCircle = FrameLayout(this).apply {
                background = roundedBg(
                    if (isNext) themed("#BFE8CC") else themed("#EAF4F2"),
                    19f
                )
                addView(
                    icon(prayerIcons[idx], 20, if (isNext) greenText else teal, prayerNames[idx]),
                    FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
                )
            }
            row.addView(iconCircle, LinearLayout.LayoutParams(dp(38), dp(38)))
            val nameBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
            }
            nameBox.addView(text(prayerNames[idx], 15.5f, ink, bold = isNext).apply {
                maxLines = 1
            })
            if (isNext) {
                nameBox.addView(text("Berikutnya", 11.5f, greenText, bold = true))
            }
            row.addView(nameBox, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(text(
                formatMinutes(times[idx]), 16f,
                if (isNext) greenText else ink, bold = true
            ).apply { maxLines = 1 })
            card.addView(row)
            if (pos < prayerNames.lastIndex) {
                val divider = View(this).apply {
                    setBackgroundColor(themed("#F0E6D2"))
                }
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
                )
                lp.setMargins(dp(60), dp(2), dp(10), dp(2))
                card.addView(divider, lp)
            }
        }
        return card
    }

    // =====================================================================
    // Layar Kiblat
    // =====================================================================


    private fun buildKiblat(): View {
        val (scroll, col) = scrollColumn()
        val qibla = RustBridge.qibla(lat, lng)
        val bearing = qibla[0]

        col.addView(text("Arah Kiblat", 22f, ink, bold = true))
        col.addView(spacer(6))
        col.addView(locationHeader())
        col.addView(spacer(12))

        compassWasAligned = false
        val compass = CompassView(this).apply {
            darkTheme = isDark
            smoothMotion = animationsEnabled()
            qiblaBearing = bearing.toFloat()
            heading = currentHeading()
        }
        compassView = compass
        val compassSize = minOf(screenWidthDp - pagePad * 2, 300)
        val compassHolder = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(compass, LinearLayout.LayoutParams(dp(compassSize), dp(compassSize)))
        }
        col.addView(compassHolder)
        col.addView(spacer(12))

        headingStatusView = text("", 15f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
        }
        col.addView(headingStatusView)
        col.addView(spacer(12))

        // Kartu info
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }
        info.addView(infoRow(R.drawable.ic_compass, "Bearing kiblat", "${formatDeg(bearing)} dari utara"))
        info.addView(infoRow(R.drawable.ic_mosque, "Jarak ke Ka'bah", formatKm(qibla[1])))
        info.addView(infoRow(R.drawable.ic_map_pin, "Koordinat", coordsLabel()))
        col.addView(info)
        col.addView(spacer(16))

        // Simulasi manual (cadangan bila sensor tidak ada / tidak akurat)
        col.addView(sectionHeader(R.drawable.ic_compass, "Simulasi arah perangkat"))
        col.addView(spacer(4))
        col.addView(
            text(
                if (hasCompassSensor())
                    "Geser untuk mencoba manual, atau pakai sensor kompas perangkat."
                else
                    "Perangkat ini tidak terdeteksi punya sensor kompas — gunakan geseran ini untuk simulasi arah hadap.",
                12f, muted
            )
        )
        val seek = SeekBar(this).apply {
            max = 359
            progress = currentHeading().roundToInt().coerceIn(0, 359)
            setPadding(dp(8), dp(12), dp(8), dp(12))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) {
                        useManualHeading = true
                        manualHeading = value.toFloat()
                        updateCompassUi()
                    }
                }

                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        headingSeek = seek
        col.addView(seek)
        if (hasCompassSensor()) {
            col.addView(actionButton(
                "Gunakan sensor kompas", R.drawable.ic_locate,
                cardColor, teal
            ) {
                useManualHeading = false
                updateCompassUi()
                toast("Mode sensor kompas aktif")
            })
            col.addView(spacer(10))
        }
        val tipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        tipRow.addView(
            icon(R.drawable.ic_info, 16, muted, null),
            LinearLayout.LayoutParams(dp(16), dp(16))
        )
        tipRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        tipRow.addView(
            text(
                "Tips: pegang HP mendatar, jauhkan dari benda logam/magnet, " +
                    "dan kalibrasi dengan gerakan angka 8 bila arah terasa meleset.",
                12f, muted
            ),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        col.addView(tipRow)
        return scroll
    }

    private fun infoRow(iconRes: Int, label: String, value: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(7))
        }
        row.addView(
            icon(iconRes, 20, teal, label),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        row.addView(
            text(label, 14.5f, muted),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(text(value, 14.5f, ink, bold = true).apply {
            gravity = Gravity.END
        })
        return row
    }

    private fun currentHeading(): Float =
        if (useManualHeading) manualHeading else (deviceHeading ?: manualHeading)

    private fun updateCompassUi() {
        val compass = compassView ?: return
        val heading = currentHeading()
        compass.heading = heading
        val bearing = compass.qiblaBearing
        val diff = CompassView.angleDiff(bearing, heading)
        val status = headingStatusView ?: return
        val source = when {
            useManualHeading -> "simulasi manual"
            deviceHeading != null -> "sensor kompas"
            else -> "menunggu sensor"
        }
        status.text = when {
            abs(diff) <= 5f ->
                "Sudah menghadap kiblat (${formatDeg(heading.toDouble())}, $source)"
            diff > 0 ->
                "Putar ke kanan ${diff.roundToInt()}° lagi • arah hadap ${formatDeg(heading.toDouble())} ($source)"
            else ->
                "Putar ke kiri ${abs(diff).roundToInt()}° lagi • arah hadap ${formatDeg(heading.toDouble())} ($source)"
        }
        val aligned = AnimationLogic.compassAligned(diff)
        status.setTextColor(if (aligned) greenText else ink)
        // Getar halus sekali saat baru tepat menghadap kiblat.
        if (animationsEnabled() &&
            AnimationLogic.shouldVibrateCompass(compassWasAligned, aligned)
        ) {
            try {
                val vibrator = getSystemService(
                    Context.VIBRATOR_SERVICE
                ) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(
                            35L, VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(35L)
                }
            } catch (_: Exception) {
                // Getar hanya penanda tambahan, bukan keharusan.
            }
            pulseView(status, 1.04f)
        }
        compassWasAligned = aligned
        headingSeek?.let {
            if (!useManualHeading) it.progress = heading.roundToInt().coerceIn(0, 359)
        }
    }

    // =====================================================================
    // Sensor kompas
    // =====================================================================

    private fun setupSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }

    private fun hasCompassSensor(): Boolean =
        rotationSensor != null || (accelSensor != null && magnetSensor != null)

    private fun registerSensors() {
        val sm = sensorManager ?: return
        if (rotationSensor != null) {
            sm.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            magnetSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val ok = when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                gravityValues = event.values.clone()
                computeFromAccelMagnet(rotationMatrix)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                magnetValues = event.values.clone()
                computeFromAccelMagnet(rotationMatrix)
            }
            else -> false
        }
        if (!ok) return
        SensorManager.getOrientation(rotationMatrix, orientation)
        var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
        if (azimuth < 0) azimuth += 360f
        // Perhalus gerakan jarum (tangani loncatan 359° -> 0°).
        val prev = deviceHeading
        deviceHeading = if (prev == null) azimuth else {
            val delta = CompassView.angleDiff(azimuth, prev)
            (prev + delta * 0.25f + 360f) % 360f
        }
        if (screen == Screen.KIBLAT && !useManualHeading) updateCompassUi()
        if (screen == Screen.GUIDE) {
            val map = guideMapView
            val shown = map?.headingDeg
            if (map != null && deviceHeading != null &&
                (shown == null ||
                    abs(CompassView.angleDiff(deviceHeading!!, shown)) > 3f)
            ) {
                map.headingDeg = deviceHeading
                map.invalidate()
            }
        }
    }

    private fun computeFromAccelMagnet(rotationMatrix: FloatArray): Boolean {
        val g = gravityValues ?: return false
        val m = magnetValues ?: return false
        return SensorManager.getRotationMatrix(rotationMatrix, null, g, m)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE && screen == Screen.KIBLAT) {
            toast("Kompas kurang akurat — coba gerakan angka 8 untuk kalibrasi")
        }
    }

    // =====================================================================
    // Lokasi: GPS & manual
    // =====================================================================


    private fun loadLocation() {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        if (prefs.contains("lat")) {
            lat = prefs.getFloat("lat", lat.toFloat()).toDouble()
            lng = prefs.getFloat("lng", lng.toFloat()).toDouble()
            locationName = prefs.getString("name", locationName) ?: locationName
            isDemoLocation = prefs.getBoolean("demo", true)
            locationSource = prefs.getString("source", if (isDemoLocation) "Demo" else "Manual")
                ?: "Demo"
            locationAccuracyM =
                if (prefs.contains("accuracy")) prefs.getFloat("accuracy", 0f) else null
            placeNameResolved = prefs.getBoolean("place_resolved", false)
            placeNameOverride = prefs.getBoolean("place_override", false)
            locationNote = prefs.getString("place_note", null)
            locationDisplayName = prefs.getString("display_name", "") ?: ""
        }
    }

    /**
     * Migrasi v0.5: lokasi aktif dari versi lama (SharedPreferences)
     * menjadi lokasi tersimpan pertama di SQLite, tanpa kehilangan.
     * Cermin lokasi aktif di SharedPreferences tetap dipertahankan
     * agar scheduler/widget membaca sumber yang sama.
     */
    private fun ensureSavedLocationsMigrated() {
        try {
            val store = store()
            var locations = store.savedLocations()
            val settings = PersonalizationSettings(this)
            if (locations.isEmpty()) {
                val id = store.insertSavedLocation(
                    LocationEntry(
                        id = 0,
                        displayName = locationDisplayName,
                        placeName = locationName,
                        lat = lat, lng = lng,
                        source = locationSource,
                        accuracyM = locationAccuracyM,
                        placeResolved = placeNameResolved,
                        placeOverride = placeNameOverride,
                        note = locationNote
                    )
                )
                settings.activeLocationId = id
                locations = store.savedLocations()
            } else if (locations.none { it.id == settings.activeLocationId }) {
                // Id aktif hilang (mis. setelah impor cadangan): pakai
                // lokasi yang cocok dengan cermin prefs, atau yang pertama.
                val match = locations.firstOrNull {
                    kotlin.math.abs(it.lat - lat) < 0.0001 &&
                        kotlin.math.abs(it.lng - lng) < 0.0001
                } ?: locations.first()
                settings.activeLocationId = match.id
                applyLocationEntry(match, save = false)
            }
        } catch (_: Exception) {
            // Migrasi gagal tidak boleh membuat aplikasi gagal dibuka;
            // cermin prefs tetap dipakai seperti versi lama.
        }
    }

    /** Terapkan satu lokasi tersimpan sebagai lokasi aktif. */
    private fun applyLocationEntry(
        entry: LocationEntry, save: Boolean = true,
        temporary: Boolean = false
    ) {
        temporaryAutoLocation = temporary
        lat = entry.lat
        lng = entry.lng
        locationName = entry.placeName
        locationDisplayName = entry.displayName
        isDemoLocation = entry.source == "Demo"
        locationSource = entry.source
        locationAccuracyM = entry.accuracyM
        placeNameResolved = entry.placeResolved
        placeNameOverride = entry.placeOverride
        locationNote = entry.note
        geocodeToken++
        if (save) {
            PersonalizationSettings(this).activeLocationId = entry.id
            saveLocation()
            PrayerWidgets.updateAll(this)
        }
    }

    /** Simpan lokasi baru lalu jadikan aktif. */
    private fun addAndActivateLocation(entry: LocationEntry): Long {
        val id = store().insertSavedLocation(entry)
        applyLocationEntry(entry.copy(id = id))
        return id
    }

    private fun saveLocation() {
        val editor = getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
            .putFloat("lat", lat.toFloat())
            .putFloat("lng", lng.toFloat())
            .putString("name", locationName)
            .putString("display_name", locationDisplayName)
            .putBoolean("demo", isDemoLocation)
            .putString("source", locationSource)
            .putBoolean("place_resolved", placeNameResolved)
            .putBoolean("place_override", placeNameOverride)
        if (locationAccuracyM != null) {
            editor.putFloat("accuracy", locationAccuracyM!!)
        } else {
            editor.remove("accuracy")
        }
        if (locationNote != null) {
            editor.putString("place_note", locationNote)
        } else {
            editor.remove("place_note")
        }
        editor.apply()
        // Perbarui baris lokasi aktif di SQLite agar daftar lokasi
        // selalu sama dengan lokasi yang sedang dipakai.
        try {
            val activeId = PersonalizationSettings(this).activeLocationId
            if (activeId > 0 && !temporaryAutoLocation) {
                store().updateSavedLocation(
                    LocationEntry(
                        id = activeId,
                        displayName = locationDisplayName,
                        placeName = locationName,
                        lat = lat, lng = lng,
                        source = locationSource,
                        accuracyM = locationAccuracyM,
                        placeResolved = placeNameResolved,
                        placeOverride = placeNameOverride,
                        note = locationNote
                    )
                )
            }
        } catch (_: Exception) {
        }
        // Lokasi berubah -> jadwal alarm adzan ikut berubah.
        AdhanScheduler.scheduleAll(this)
    }

    /** Judul lokasi untuk kartu/daftar, mis. "Ciledug, Kota Tangerang (demo)". */
    private fun locationTitle(): String =
        locationDisplayName.ifBlank { locationName } +
            if (isDemoLocation) " (contoh)" else ""

    /** Baris sekunder: "-6,2300, 106,7200 • akurasi ±12 m". */
    private fun coordsLabel(): String {
        val coords = String.format(Locale("in", "ID"), "%.4f, %.4f", lat, lng)
        val parts = mutableListOf(coords)
        locationAccuracyM?.let { parts.add("akurasi ±${it.roundToInt()} m") }
        locationNote?.let { parts.add(it) }
        return parts.joinToString(" • ")
    }

    /**
     * Reverse-geocode koordinat menjadi nama tempat yang mudah dibaca
     * (kecamatan, kota/kabupaten, provinsi) memakai Geocoder Android.
     * Berjalan di thread latar; butuh jaringan di sebagian perangkat.
     * Perhitungan jadwal/kiblat sendiri tetap offline.
     */
    private fun resolvePlaceNameAsync() {
        if (isDemoLocation || placeNameOverride) return
        val token = ++geocodeToken
        val targetLat = lat
        val targetLng = lng
        Thread {
            var resolved: String? = null
            try {
                if (Geocoder.isPresent()) {
                    @Suppress("DEPRECATION")
                    val addresses = Geocoder(this, Locale("in", "ID"))
                        .getFromLocation(targetLat, targetLng, 1)
                    resolved = addresses?.firstOrNull()?.let { formatPlaceName(it) }
                }
            } catch (_: Exception) {
                resolved = null
            }
            runOnUiThread {
                if (token != geocodeToken) return@runOnUiThread
                if (resolved != null) {
                    locationName = resolved
                    placeNameResolved = true
                    locationNote = null
                } else {
                    // Jujur soal kegagalan: koordinat tetap ditampilkan.
                    if (locationName.isBlank() ||
                        locationName == "Lokasi GPS" || locationName == "Lokasi manual"
                    ) {
                        locationNote = "nama tempat belum tersedia"
                    }
                    placeNameResolved = false
                }
                saveLocation()
                refreshLocationScreens()
            }
        }.start()
    }

    private fun formatPlaceName(address: Address): String? {
        val rawParts = listOfNotNull(
            address.subLocality,
            address.locality,
            address.subAdminArea,
            address.adminArea
        ).map { it.trim() }.filter { it.isNotEmpty() }
        val parts = mutableListOf<String>()
        for (part in rawParts) {
            val duplicate = parts.any {
                it.equals(part, ignoreCase = true) ||
                    it.contains(part, ignoreCase = true) ||
                    part.contains(it, ignoreCase = true)
            }
            if (!duplicate) parts.add(part)
        }
        if (parts.isNotEmpty()) return parts.joinToString(", ")
        return address.featureName?.takeIf { it.isNotBlank() }
            ?: address.thoroughfare?.takeIf { it.isNotBlank() }
    }

    /**
     * Daftar lokasi tersimpan (v0.5): ketuk untuk mengaktifkan,
     * ikon pensil untuk mengubah nama tampilan, ikon tempat sampah
     * untuk menghapus lokasi yang tidak aktif.
     */
    private fun showLocationDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(8))
        }
        layout.addView(text(locationTitle(), 16f, ink, bold = true))
        layout.addView(text(coordsLabel(), 12.5f, muted))
        layout.addView(text("Sumber: $locationSource", 12.5f, muted))
        layout.addView(spacer(8))
        layout.addView(text(
            Lang.tr(
                "Lokasi diperbarui otomatis saat aplikasi dibuka. " +
                    "Daerah yang sama dalam kira-kira 20 km, sekitar " +
                    "satu kabupaten, memakai simpanan yang sudah ada. " +
                    "Simpanan baru hanya dibuat bila kamu jauh dari " +
                    "semua simpanan, paling banyak 12."
            ),
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        layout.addView(spacer(10))
        layout.addView(text("Lokasi tersimpan", 13f, muted, bold = true))
        layout.addView(spacer(4))

        lateinit var dialog: Dialog
        val activeId = PersonalizationSettings(this).activeLocationId
        val locations = try {
            store().savedLocations()
        } catch (_: Exception) {
            emptyList()
        }
        for (entry in locations) {
            val isActive = entry.id == activeId
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(8), dp(6), dp(8))
                background = roundedBg(
                    if (isActive) themed("#DFF3E4") else themed("#EAF4F2"), 16f
                )
                contentDescription = Lang.tr("Pakai lokasi ") +
                    entry.displayName.ifBlank { entry.placeName }
                setOnClickListener {
                    if (!isActive) {
                        dialog.dismiss()
                        applyLocationEntry(entry)
                        showScreen(screen)
                        toast("Lokasi aktif: ${locationTitle()}")
                        if (!entry.placeResolved && !entry.placeOverride &&
                            entry.source != "Demo"
                        ) {
                            resolvePlaceNameAsync()
                        }
                    }
                }
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            texts.addView(
                text(
                    entry.displayName.ifBlank { entry.placeName } +
                        if (entry.source == "Demo") " (contoh)" else "",
                    15f, ink, bold = true
                ).apply {
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
            )
            texts.addView(
                text(
                    entry.placeName + " • " + entry.source + " • " +
                        String.format(
                            Locale("in", "ID"), "%.4f, %.4f", entry.lat, entry.lng
                        ),
                    11.5f, muted
                ).apply {
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
            )
            row.addView(
                texts,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            if (isActive) {
                row.addView(
                    icon(R.drawable.ic_check, 20, greenText, "Lokasi aktif"),
                    LinearLayout.LayoutParams(dp(20), dp(20))
                )
            }
            val editBtn = FrameLayout(this).apply {
                contentDescription = Lang.tr("Ubah nama lokasi ") +
                    entry.displayName.ifBlank { entry.placeName }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    dialog.dismiss()
                    showRenameLocationDialog(entry)
                }
                addView(
                    icon(R.drawable.ic_edit, 20, teal, null),
                    FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
                )
            }
            row.addView(editBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
            if (!isActive) {
                val deleteBtn = FrameLayout(this).apply {
                    contentDescription = Lang.tr("Hapus lokasi ") +
                        entry.displayName.ifBlank { entry.placeName }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        dialog.dismiss()
                        confirmDeleteLocation(entry)
                    }
                    addView(
                        icon(R.drawable.ic_trash, 20, themed("#D64545"), null),
                        FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
                    )
                }
                row.addView(deleteBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
            }
            layout.addView(row)
            layout.addView(spacer(6))
        }

        fun option(iconRes: Int, label: String, action: () -> Unit): View {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4), dp(12), dp(4), dp(12))
                contentDescription = label
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    dialog.dismiss()
                    action()
                }
                addView(icon(iconRes, 22, teal, label),
                    LinearLayout.LayoutParams(dp(22), dp(22)))
                addView(View(this@MainActivity), LinearLayout.LayoutParams(dp(12), 1))
                addView(
                    text(label, 15.5f, ink).apply {
                        maxLines = 2
                        ellipsize = TextUtils.TruncateAt.END
                    },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            }
            return row
        }
        layout.addView(option(R.drawable.ic_locate, "Perbarui lokasi sekarang") {
            requestGps()
        })
        layout.addView(option(R.drawable.ic_edit, "Tambah lokasi manual") {
            showManualLocationDialog(createNew = true)
        })
        layout.addView(option(R.drawable.ic_map_pin, "Ubah koordinat lokasi aktif") {
            showManualLocationDialog(createNew = false)
        })
        layout.addView(option(R.drawable.ic_reset, "Kembali ke lokasi contoh") {
            val demo = try {
                store().savedLocations().firstOrNull { it.source == "Demo" }
            } catch (_: Exception) {
                null
            }
            if (demo != null) {
                applyLocationEntry(demo)
            } else {
                addAndActivateLocation(
                    LocationEntry(
                        id = 0, displayName = "",
                        placeName = "Ciledug, Kota Tangerang",
                        lat = -6.23, lng = 106.72, source = "Demo",
                        accuracyM = null, placeResolved = false,
                        placeOverride = false, note = null
                    )
                )
            }
            showScreen(screen)
            toast("Kembali ke lokasi contoh")
        })
        val scroll = ScrollView(this).apply { addView(layout) }
        dialog = QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Lokasi tersimpan"))
            .setView(scroll)
            .setNegativeButton(Lang.tr("Tutup"), null)
            .create()
        dialog.show()
    }

    /** Ubah nama tampilan satu lokasi tersimpan. */
    private fun showRenameLocationDialog(entry: LocationEntry) {
        val input = EditText(this).apply {
            hint = "Nama tampilan (mis. Rumah, Kantor)"
            setText(entry.displayName)
            setSelection(text.length)
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(text("Nama tempat: ${entry.placeName}", 12.5f, muted))
            addView(input)
            addView(text(
                "Kosongkan untuk memakai nama tempat lagi.",
                12f, muted
            ).apply { setPadding(0, dp(8), 0, 0) })
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Nama lokasi"))
            .setView(layout)
            .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
                val updated = entry.copy(
                    displayName = input.text.toString().trim()
                )
                try {
                    store().updateSavedLocation(updated)
                } catch (_: Exception) {
                }
                if (updated.id ==
                    PersonalizationSettings(this).activeLocationId
                ) {
                    locationDisplayName = updated.displayName
                    saveLocation()
                    PrayerWidgets.updateAll(this)
                }
                showScreen(screen)
                toast("Nama lokasi disimpan")
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Hapus lokasi non-aktif setelah konfirmasi. */
    private fun confirmDeleteLocation(entry: LocationEntry) {
        val name = entry.displayName.ifBlank { entry.placeName }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus lokasi?"))
            .setMessage(
                "Lokasi \"$name\" akan dihapus dari daftar tersimpan. " +
                    "Lokasi aktif tidak berubah."
            )
            .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
                try {
                    store().deleteSavedLocation(entry.id)
                } catch (_: Exception) {
                }
                toast("Lokasi $name dihapus")
                showLocationDialog()
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun showManualLocationDialog(createNew: Boolean) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val nameInput = EditText(this).apply {
            hint = "Nama lokasi (kosongkan untuk otomatis)"
            if (!createNew && placeNameOverride) setText(locationName)
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val latInput = EditText(this).apply {
            hint = "Lintang (mis. -6.2088)"
            setText(if (createNew) "" else lat.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val lngInput = EditText(this).apply {
            hint = "Bujur (mis. 106.8456)"
            setText(if (createNew) "" else lng.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setTextColor(ink)
            setHintTextColor(muted)
        }
        layout.addView(nameInput)
        layout.addView(latInput)
        layout.addView(lngInput)
        layout.addView(text(
            "Bila nama dikosongkan, nama tempat dicari otomatis dari koordinat.",
            12f, muted
        ).apply { setPadding(0, dp(8), 0, 0) })
        QiblatDialogBuilder(this)
            .setTitle(
                if (createNew) "Tambah lokasi manual" else "Koordinat manual"
            )
            .setView(layout)
            .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
                val newLat = latInput.text.toString().toDoubleOrNull()
                val newLng = lngInput.text.toString().toDoubleOrNull()
                if (newLat == null || newLng == null ||
                    !LocationLogic.validateCoordinates(newLat, newLng)
                ) {
                    toast("Koordinat tidak valid")
                } else {
                    val typedName = nameInput.text.toString().trim()
                    val entry = LocationEntry(
                        id = 0,
                        displayName = "",
                        placeName = typedName.ifEmpty { "Lokasi manual" },
                        lat = newLat, lng = newLng, source = "Manual",
                        accuracyM = null,
                        placeResolved = typedName.isNotEmpty(),
                        placeOverride = typedName.isNotEmpty(),
                        note = null
                    )
                    if (createNew) {
                        addAndActivateLocation(entry)
                    } else {
                        applyLocationEntry(
                            entry.copy(
                                id = PersonalizationSettings(this)
                                    .activeLocationId,
                                displayName = locationDisplayName
                            )
                        )
                    }
                    showScreen(screen)
                    toast(
                        if (createNew) "Lokasi baru ditambahkan dan dipakai"
                        else "Lokasi diperbarui"
                    )
                    if (typedName.isEmpty()) resolvePlaceNameAsync()
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun hasLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Segarkan hanya layar yang isinya bergantung lokasi aktif. */
    private fun refreshLocationScreens() {
        if (screen in setOf(
                Screen.HOME, Screen.JADWAL, Screen.KIBLAT,
                Screen.JADWAL_BULANAN, Screen.MASJID, Screen.MAKANAN,
                Screen.IMSAKIYAH, Screen.RAMADAN
            )
        ) {
            showScreen(screen)
        }
    }

    /**
     * Lokasi otomatis saat aplikasi dibuka (v2.7.1). Izin sudah ada:
     * langsung perbarui diam-diam, pengguna tidak perlu memencet.
     * Izin belum ada: minta sekali dengan bahasa awam, tidak
     * memaksa, dan tidak mengulang setiap aplikasi dibuka.
     */
    private fun maybeAutoUpdateLocation() {
        if (autoLocationAttempted || isFinishing) return
        autoLocationAttempted = true
        if (hasLocationPermission()) {
            startGps(silent = true)
            return
        }
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        if (prefs.getBoolean("auto_location_asked", false) || !guideDone()) {
            return
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Lokasi otomatis"))
            .setMessage(
                Lang.tr(
                    "Qiblatku bisa menyesuaikan jadwal, kiblat, dan " +
                        "adzan dengan tempatmu saat aplikasi dibuka, " +
                        "tanpa kamu pencet apa pun. Lokasi hanya " +
                        "dibaca saat aplikasi dibuka dan disimpan di " +
                        "HP ini. Daerah yang sama dalam kira-kira " +
                        "20 km, sekitar satu kabupaten, memakai " +
                        "simpanan yang sudah ada, jadi daftar lokasi " +
                        "tidak menumpuk."
                )
            )
            .setPositiveButton(Lang.tr("Izinkan lokasi")) { _, _ ->
                prefs.edit().putBoolean("auto_location_asked", true).apply()
                requestPermissions(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    REQ_LOCATION
                )
            }
            .setNegativeButton(Lang.tr("Nanti saja")) { _, _ ->
                prefs.edit().putBoolean("auto_location_asked", true).apply()
            }
            .show()
    }

    /** Tombol manual tetap ada sebagai pilihan, bukan kewajiban. */
    private fun requestGps() {
        if (!hasLocationPermission()) {
            gpsSilent = false
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQ_LOCATION
            )
            return
        }
        startGps(silent = false)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_LOCATION) {
            if (grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
                startGps(silent = false)
            } else {
                // Izin ditolak: tidak memaksa, lokasi sekarang tetap dipakai.
                toast(
                    "Tidak apa-apa, jadwal tetap memakai lokasi saat ini"
                )
            }
        }
    }

    private fun startGps(silent: Boolean) {
        if (gpsRequestInFlight) return
        gpsSilent = silent
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(
            LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER
        ).filter { lm.isProviderEnabled(it) }
        if (providers.isEmpty()) {
            if (!silent) toast("GPS/lokasi perangkat belum aktif")
            return
        }
        if (!silent) toast("Mencari lokasi GPS...")
        // Titik tersimpan HP hanya dipakai bila masih segar; titik
        // lama dari kota lain tidak boleh membuat simpanan keliru.
        val fresh = providers.mapNotNull { provider ->
            try {
                lm.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            }
        }.filter {
            System.currentTimeMillis() - it.time <= 5 * 60 * 1000L
        }.maxByOrNull { it.time }
        if (fresh != null) {
            applyLocation(fresh)
            return
        }
        gpsRequestInFlight = true
        var requested = false
        for (provider in providers) {
            try {
                @Suppress("DEPRECATION")
                lm.requestSingleUpdate(provider, this, Looper.getMainLooper())
                requested = true
            } catch (_: SecurityException) {
            }
        }
        if (!requested) gpsRequestInFlight = false
        // Jangan menggantung selamanya bila GPS tidak kunjung menjawab.
        handler.postDelayed({ gpsRequestInFlight = false }, 60_000L)
    }

    /**
     * Terapkan titik GPS sekarang (v2.7.1): cocokkan dengan daftar
     * tersimpan dalam radius kira-kira 20 km (satu kabupaten).
     * Dekat simpanan yang ada: pakai simpanan itu, tidak tambah
     * baru. Jauh dari semua: tambah simpanan baru, atau ganti
     * lokasi contoh/tertua agar daftar tidak menumpuk. Jadwal,
     * kiblat, adzan, masjid, dan makanan mengikuti lokasi aktif
     * ini karena semuanya membaca lokasi aktif yang sama.
     */
    private fun applyLocation(location: Location) {
        if (gpsRequestInFlight) {
            gpsRequestInFlight = false
            try {
                (getSystemService(Context.LOCATION_SERVICE) as LocationManager)
                    .removeUpdates(this)
            } catch (_: Exception) {
            }
        }
        val silent = gpsSilent
        gpsSilent = false
        val saved = try {
            store().savedLocations()
        } catch (_: Exception) {
            emptyList()
        }
        val activeId = PersonalizationSettings(this).activeLocationId
        val decision = LocationLogic.decideAutoLocation(
            saved, location.latitude, location.longitude,
            permissionGranted = true, activeId = activeId
        )
        val accuracy =
            if (location.hasAccuracy()) location.accuracy else null
        val entry = LocationLogic.entryForAutoLocation(
            decision, location.latitude, location.longitude, accuracy
        )
        when (decision.action) {
            AutoLocationAction.KEEP_CURRENT -> return
            AutoLocationAction.ADD_NEW -> {
                if (entry != null) addAndActivateLocation(entry)
            }
            AutoLocationAction.REPLACE_DEMO -> {
                if (entry != null) applyLocationEntry(entry)
                // Contoh lain yang tersisa dibersihkan agar tidak menumpuk.
                saved.filter {
                    it.source.equals("Demo", ignoreCase = true) &&
                        it.id != entry?.id
                }.forEach {
                    try {
                        store().deleteSavedLocation(it.id)
                    } catch (_: Exception) {
                    }
                }
            }
            AutoLocationAction.USE_SAVED,
            AutoLocationAction.REPLACE_OLDEST_AUTO -> {
                if (entry != null) applyLocationEntry(entry)
            }
            AutoLocationAction.USE_WITHOUT_SAVING -> {
                applyLocationEntry(
                    LocationEntry(
                        id = activeId, displayName = "",
                        placeName = "Lokasi GPS",
                        lat = location.latitude, lng = location.longitude,
                        source = "GPS", accuracyM = accuracy,
                        placeResolved = false, placeOverride = false,
                        note = null
                    ),
                    temporary = true
                )
            }
        }
        PrayerWidgets.updateAll(this)
        if (silent) {
            refreshLocationScreens()
        } else {
            showScreen(screen)
            toast(
                when (decision.action) {
                    AutoLocationAction.ADD_NEW ->
                        "Lokasi baru disimpan, mencari nama tempat..."
                    AutoLocationAction.USE_SAVED ->
                        "Lokasi ${locationTitle()} dipakai"
                    else -> "Lokasi sekarang dipakai, mencari nama tempat..."
                }
            )
        }
        if (!placeNameOverride) resolvePlaceNameAsync()
    }

    override fun onLocationChanged(location: Location) = applyLocation(location)
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}

    // =====================================================================
    // Perhitungan waktu (inti Rust) & hitung mundur
    // =====================================================================

    private fun tzHours(): Double {
        val tz = TimeZone.getDefault()
        return tz.getOffset(System.currentTimeMillis()) / 3_600_000.0
    }

    private fun timesForOffset(dayOffset: Int): IntArray {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        val date = LocalDate.of(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return RustBridge.prayerTimesCalc(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            lat, lng, tzHours(),
            PersonalizationSettings(this)
                .params(RamadanSettings(this).isActive(date))
        )
    }

    private fun todayTimes(): IntArray = timesForOffset(0)

    private data class NextPrayer(val index: Int, val dayOffset: Int, val minutes: Int)

    private fun nextPrayer(): NextPrayer? {
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val today = todayTimes()
        for (idx in obligatoryIdx) {
            if (today[idx] > nowMinutes) return NextPrayer(idx, 0, today[idx])
        }
        val tomorrow = timesForOffset(1)
        return NextPrayer(0, 1, tomorrow[0])
    }

    private fun updateCountdown() {
        refreshPrayerCardImage()
        updateIqamahBanner()
        updateRamadanBanner()
        val view = countdownView ?: return
        val next = nextPrayer() ?: return
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, next.dayOffset)
            set(Calendar.HOUR_OF_DAY, next.minutes / 60)
            set(Calendar.MINUTE, next.minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        var diffSec = ((target.timeInMillis - now.timeInMillis) / 1000).coerceAtLeast(0)
        val h = diffSec / 3600; diffSec %= 3600
        val m = diffSec / 60
        val s = diffSec % 60
        val newText =
            String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        if (newText != lastCountdownText) {
            lastCountdownText = newText
            view.text = newText
            // Berdenyut sangat lembut tiap detik berganti.
            pulseView(view, AnimationLogic.countdownPulseScale())
        }
        countdownLabelView?.text =
            "menuju ${prayerNames[next.index]} pukul ${formatMinutes(next.minutes)}" +
                if (next.dayOffset == 1) " (besok)" else ""
    }

    /** Tampilkan/sembunyikan banner iqamah sesuai jeda yang sedang berjalan. */
    private fun updateIqamahBanner() {
        val banner = iqamahBanner ?: return
        val settings = AdhanSettings(this)
        val current = ScheduleLogic.currentIqamah(
            System.currentTimeMillis(), todayTimes(), settings.iqamahGapsMap()
        )
        if (current == null) {
            if (banner.visibility != View.GONE) banner.visibility = View.GONE
            return
        }
        val (idx, iqamahAt) = current
        val remainSec = ((iqamahAt - System.currentTimeMillis()) / 1000)
            .coerceAtLeast(0)
        val mm = remainSec / 60
        val ss = remainSec % 60
        iqamahBannerText?.text =
            "Iqamah ${prayerNames[idx]} dalam " +
                String.format(Locale.US, "%02d:%02d", mm, ss) +
                " — pukul ${formatMinutes(todayTimes()[idx] + settings.iqamahGap(idx))}"
        if (banner.visibility != View.VISIBLE) banner.visibility = View.VISIBLE
    }

    // =====================================================================
    // Tentang, tanggal, dan pembantu UI
    // =====================================================================

    private fun showAboutDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(16), dp(24), dp(8))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.qiblatku_logo)
            contentDescription = Lang.tr("Logo Qiblatku")
        }
        layout.addView(logo, LinearLayout.LayoutParams(dp(110), dp(110)))
        layout.addView(text("Qiblatku", 24f, ink, bold = true))
        layout.addView(text("Jadwal Sholat & Arah Kiblat", 14f, teal, bold = true))
        layout.addView(spacer(10))
        layout.addView(
            text(
                "Teman ibadah harianmu: jadwal sholat, arah kiblat, " +
                    "Al-Qur'an, do'a, dan pengingat adzan.",
                13f, muted
            ).apply { gravity = Gravity.CENTER }
        )
        QiblatDialogBuilder(this)
            .setView(layout)
            .setPositiveButton(Lang.tr("Tutup"), null)
            .show()
    }

    private fun dateLabel(): String {
        val days = if (Lang.english) {
            listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        } else {
            listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        }
        val months = if (Lang.english) {
            listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        } else {
            listOf(
                "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
            )
        }
        val cal = Calendar.getInstance()
        val gregorian = "${days[cal.get(Calendar.DAY_OF_WEEK) - 1]}, " +
            "${cal.get(Calendar.DAY_OF_MONTH)} ${months[cal.get(Calendar.MONTH)]} " +
            "${cal.get(Calendar.YEAR)}"
        return try {
            val hijriMonths = listOf(
                "Muharram", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
                "Jumadilakhir", "Rajab", "Syaban", "Ramadhan", "Syawal",
                "Zulkaidah", "Zulhijah"
            ).map { Lang.tr(it) }
            val islamic = IslamicCalendar()
            val hijri = "${islamic.get(Calendar.DAY_OF_MONTH)} " +
                "${hijriMonths[islamic.get(Calendar.MONTH)]} " +
                "${islamic.get(Calendar.YEAR)} H"
            "$gregorian • $hijri"
        } catch (_: Exception) {
            gregorian
        }
    }

    private fun formatMinutes(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

    private fun formatKm(km: Double): String =
        String.format(Locale("in", "ID"), "%,.0f km", km)

    private fun formatDeg(deg: Double): String =
        String.format(Locale.US, "%.1f°", deg)

    /** Lebar layar dalam dp (320 = HP kecil, 360-412 = umum). */
    private val screenWidthDp: Int
        get() = resources.configuration.screenWidthDp.takeIf { it > 0 } ?: 360

    private val compact: Boolean
        get() = screenWidthDp <= 360

    /** Layar lebar tablet/lipat (>= 600dp): dua kolom simetris. */
    private val wide: Boolean
        get() = screenWidthDp >= 600

    private val twoColumnScreens = setOf(
        Screen.HOME, Screen.JADWAL, Screen.BELAJAR, Screen.TRACKER,
        Screen.HIJRI_CALENDAR, Screen.SETTINGS
    )

    /** Margin tepi layar yang sama untuk semua kartu/seksi. */
    private val pagePad: Int
        get() = when {
            compact -> 16
            wide && screen !in twoColumnScreens ->
                ((screenWidthDp - 720) / 2).coerceIn(24, 160)
            wide -> 24
            else -> 20
        }

    /**
     * Tablet/lipat: isi layar utama dibagi dua kolom sama lebar
     * (separuh pertama kiri, separuh kedua kanan) agar tidak sekadar
     * diperbesar. Layar kecil tidak disentuh.
     */
    private fun applyWideLayout(view: View): View {
        if (!wide || screen !in twoColumnScreens) return view
        val scroll = view as? ScrollView ?: return view
        val column = scroll.getChildAt(0) as? LinearLayout ?: return view
        if (column.childCount < 4) return view
        val children = (0 until column.childCount).map { column.getChildAt(it) }
        column.removeAllViews()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val split = (children.size + 1) / 2
        children.forEachIndexed { index, child ->
            val target = if (index < split) left else right
            target.addView(
                child,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        val leftLp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        leftLp.setMargins(0, 0, dp(8), 0)
        val rightLp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        rightLp.setMargins(dp(8), 0, 0, 0)
        row.addView(left, leftLp)
        row.addView(right, rightLp)
        column.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        return view
    }

    /** Ikon vektor Lucide (res/drawable/ic_*.xml) dengan tint. */
    private fun icon(resId: Int, sizeDp: Int, tint: Int, description: String?): ImageView =
        ImageView(this).apply {
            setImageResource(resId)
            imageTintList = ColorStateList.valueOf(tint)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = description?.let { Lang.tr(it) }
            // Ukuran diatur pemanggil lewat LayoutParams; ini cadangan.
            layoutParams = ViewGroup.LayoutParams(dp(sizeDp), dp(sizeDp))
        }

    /** Ikon di dalam lingkaran/kotak membulat berwarna lembut. */
    private fun iconCircle(
        resId: Int, boxDp: Int, iconDp: Int, bgColor: Int, tint: Int
    ): FrameLayout = FrameLayout(this).apply {
        background = roundedBg(bgColor, boxDp / 2f)
        addView(
            icon(resId, iconDp, tint, null),
            FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER)
        )
    }

    /** Judul seksi: ikon + teks, satu garis dasar. */
    private fun sectionHeader(iconRes: Int, label: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(icon(iconRes, 20, teal, label),
            LinearLayout.LayoutParams(dp(20), dp(20)))
        row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        row.addView(text(label, 16f, ink, bold = true))
        return row
    }

    /** Tombol lebar penuh dengan ikon vektor di kiri label. */
    private fun actionButton(
        label: String, iconRes: Int, bgColor: Int, fgColor: Int,
        onClick: () -> Unit
    ): Button = Button(this).apply {
        text = Lang.tr(label)
        isAllCaps = false
        textSize = 14.5f
        setTextColor(fgColor)
        typeface = Typeface.DEFAULT_BOLD
        background = roundedBg(bgColor, 16f)
        minHeight = dp(52)
        minimumHeight = dp(52)
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(16), dp(10), dp(16), dp(10))
        val drawable = getDrawable(iconRes)?.mutate()
        drawable?.setTint(fgColor)
        drawable?.setBounds(0, 0, dp(20), dp(20))
        setCompoundDrawables(drawable, null, null, null)
        compoundDrawablePadding = dp(8)
        gravity = Gravity.CENTER
        setOnClickListener { onClick() }
    }

    /** Tombol kecil (mis. "Pilih") dengan target sentuh >= 44dp. */
    private fun smallButton(label: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = Lang.tr(label)
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(tealBg, 14f)
            minHeight = dp(44)
            minimumHeight = dp(44)
            minWidth = 0
            minimumWidth = 0
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setOnClickListener { onClick() }
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).roundToInt()

    private fun roundedBg(color: Int, radiusDp: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp * resources.displayMetrics.density
        }

    private fun text(
        value: String, sizeSp: Float, color: Int, bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = Lang.tr(value)
        textSize = sizeSp
        setTextColor(color)
        includeFontPadding = false
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun spacer(heightDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, Lang.tr(message), Toast.LENGTH_SHORT).show()
    }

    /**
     * Versi aplikasi yang sebenarnya dari paket terpasang, agar
     * tulisan versi di Bantuan dan laporan diagnostik tidak basi
     * lagi setiap rilis (sebelumnya tertulis tangan dan tertinggal).
     */
    private fun appVersionName(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName
            ?: "?"
    } catch (_: Exception) {
        "?"
    }

    private fun appVersionCode(): Int = try {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0).versionCode
    } catch (_: Exception) {
        0
    }

    /**
     * Alert informasi Qiblatku (revisi v2.1.2): semua dialog
     * aplikasi memakai cangkang ini, bukan dialog bawaan
     * Android yang terasa asing. Kepala berikon lingkaran
     * lembut, judul jelas, isi ringkas bahasa awam, tombol
     * besar sama gaya dengan layar lain, terang/gelap
     * mengikuti tema. API Builder-nya sengaja mirip yang
     * lama agar semua pemanggil ikut terdesain ulang.
     */
    private inner class QiblatDialogBuilder(
        @Suppress("UNUSED_PARAMETER") context: Context
    ) {
        private var title: String? = null
        private var message: String? = null
        private var content: View? = null
        private var positive: Pair<String, DialogInterface.OnClickListener?>? = null
        private var neutral: Pair<String, DialogInterface.OnClickListener?>? = null
        private var negative: Pair<String, DialogInterface.OnClickListener?>? = null
        private var choiceLabels: Array<String>? = null
        private var choiceCurrent: Int = -1
        private var choiceListener: DialogInterface.OnClickListener? = null
        private var itemsListener: DialogInterface.OnClickListener? = null

        fun setTitle(value: CharSequence?): QiblatDialogBuilder =
            apply { title = value?.toString() }

        fun setMessage(value: CharSequence?): QiblatDialogBuilder =
            apply { message = value?.toString() }

        fun setView(view: View?): QiblatDialogBuilder =
            apply { content = view }

        fun setPositiveButton(
            label: CharSequence?,
            listener: DialogInterface.OnClickListener?
        ): QiblatDialogBuilder = apply {
            positive = (label?.toString() ?: "") to listener
        }

        fun setNeutralButton(
            label: CharSequence?,
            listener: DialogInterface.OnClickListener?
        ): QiblatDialogBuilder = apply {
            neutral = (label?.toString() ?: "") to listener
        }

        fun setNegativeButton(
            label: CharSequence?,
            listener: DialogInterface.OnClickListener?
        ): QiblatDialogBuilder = apply {
            negative = (label?.toString() ?: "") to listener
        }

        fun setSingleChoiceItems(
            labels: Array<String>, current: Int,
            listener: DialogInterface.OnClickListener
        ): QiblatDialogBuilder = apply {
            choiceLabels = labels
            choiceCurrent = current
            choiceListener = listener
        }

        fun setItems(
            labels: Array<String>,
            listener: DialogInterface.OnClickListener
        ): QiblatDialogBuilder = apply {
            choiceLabels = labels
            choiceCurrent = -1
            itemsListener = listener
        }

        fun create(): Dialog {
            val dialog = Dialog(this@MainActivity)
            dialog.setContentView(buildShell(dialog))
            dialog.window?.apply {
                setBackgroundDrawable(
                    android.graphics.drawable.ColorDrawable(
                        Color.TRANSPARENT
                    )
                )
                val width = minOf(
                    resources.displayMetrics.widthPixels - dp(32),
                    dp(420)
                )
                setLayout(
                    width,
                    WindowManager.LayoutParams.WRAP_CONTENT
                )
                setGravity(Gravity.CENTER)
                setDimAmount(0.45f)
                setSoftInputMode(
                    WindowManager.LayoutParams
                        .SOFT_INPUT_ADJUST_RESIZE
                )
            }
            return dialog
        }

        fun show(): Dialog = create().also { it.show() }

        /** Ikon kepala mengikuti isi alert, bahasa awam. */
        private fun headerIcon(): Int {
            val t = (title ?: "").lowercase()
            return when {
                "hapus" in t -> R.drawable.ic_trash
                "lokasi" in t || "koordinat" in t ->
                    R.drawable.ic_map_pin
                "baterai" in t -> R.drawable.ic_battery
                "cadangan" in t || "pulihkan" in t ->
                    R.drawable.ic_download
                "internet" in t || "wi-fi" in t -> R.drawable.ic_wifi
                "murottal" in t || "kecepatan" in t ->
                    R.drawable.ic_headphones
                "ulang" in t -> R.drawable.ic_repeat
                "unduh" in t -> R.drawable.ic_download
                "tema" in t -> R.drawable.ic_sun_medium
                "huruf" in t || "tajwid" in t -> R.drawable.ic_book
                "target" in t -> R.drawable.ic_star
                "catatan" in t -> R.drawable.ic_notes
                "sudut" in t || "ihtiyath" in t ->
                    R.drawable.ic_compass
                "bulan" in t || "rakaat" in t -> R.drawable.ic_moon
                "nama" in t -> R.drawable.ic_edit
                "peta" in t -> R.drawable.ic_map_pin
                "cari" in t -> R.drawable.ic_search
                else -> R.drawable.ic_info
            }
        }

        private fun buildShell(dialog: Dialog): View {
            val danger = (title ?: "").contains("Hapus") ||
                (positive?.first ?: "").contains("Hapus")
            val root = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 28f)
                setPadding(dp(20), dp(18), dp(20), dp(18))
            }
            // Kepala: ikon lingkaran, judul, tombol tutup.
            val head = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            if (!title.isNullOrBlank()) {
                head.addView(
                    iconCircle(
                        headerIcon(), 48, 24,
                        themed(if (danger) "#F7E3E3" else "#EAF4F2"),
                        if (danger) themed("#9B2C2C") else teal
                    ),
                    LinearLayout.LayoutParams(dp(48), dp(48))
                )
                head.addView(
                    View(this@MainActivity),
                    LinearLayout.LayoutParams(dp(12), 1)
                )
                head.addView(
                    text(title ?: "", 18f, ink, bold = true)
                        .apply { setLineSpacing(0f, 1.3f) },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            } else {
                head.addView(
                    View(this@MainActivity),
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
            }
            val close = FrameLayout(this@MainActivity).apply {
                background = roundedBg(themed("#F1E4C8"), 14f)
                contentDescription = Lang.tr("Tutup")
                isClickable = true
                isFocusable = true
                setOnClickListener { dialog.dismiss() }
                addView(
                    icon(R.drawable.ic_close, 20, muted, null),
                    FrameLayout.LayoutParams(
                        dp(20), dp(20), Gravity.CENTER
                    )
                )
            }
            head.addView(close, LinearLayout.LayoutParams(dp(44), dp(44)))
            root.addView(head)

            if (!message.isNullOrBlank()) {
                root.addView(spacer(12))
                val body = text(message ?: "", 14.5f, ink).apply {
                    setLineSpacing(0f, 1.5f)
                }
                val scroll = ScrollView(this@MainActivity).apply {
                    addView(body)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                root.addView(scroll)
                scroll.post {
                    val maxH = dp(340)
                    if (scroll.height > maxH) {
                        scroll.layoutParams =
                            LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                maxH
                            )
                    }
                }
            }

            content?.let { view ->
                root.addView(spacer(8))
                (view.parent as? ViewGroup)?.removeView(view)
                if (view is ScrollView) {
                    view.layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(430)
                    )
                } else if (view is EditText) {
                    view.background =
                        roundedBg(themed("#F1E4C8"), 14f)
                    view.setPadding(dp(14), dp(12), dp(14), dp(12))
                    view.layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                root.addView(view)
            }

            choiceLabels?.let { labels ->
                root.addView(spacer(12))
                val list = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                }
                for ((index, label) in labels.withIndex()) {
                    val selected = index == choiceCurrent
                    val row = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = roundedBg(
                            if (selected) themed("#DFF3E4")
                            else themed("#EAF4F2"), 16f
                        )
                        setPadding(dp(14), dp(10), dp(14), dp(10))
                        minimumHeight = dp(52)
                        contentDescription = label
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            dialog.dismiss()
                            (choiceListener ?: itemsListener)
                                ?.onClick(dialog, index)
                        }
                    }
                    row.addView(
                        text(label, 14.5f, ink, bold = selected)
                            .apply { setLineSpacing(0f, 1.35f) },
                        LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                        )
                    )
                    if (selected) {
                        row.addView(
                            icon(
                                R.drawable.ic_check, 22,
                                greenText, "Terpilih"
                            ),
                            LinearLayout.LayoutParams(dp(22), dp(22))
                        )
                    }
                    list.addView(row)
                    if (index < labels.lastIndex) {
                        list.addView(spacer(8))
                    }
                }
                val scroll = ScrollView(this@MainActivity).apply {
                    addView(list)
                }
                root.addView(scroll)
                scroll.post {
                    val maxH = dp(380)
                    if (scroll.height > maxH) {
                        scroll.layoutParams =
                            LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                maxH
                            )
                    }
                }
            }

            val buttons = listOfNotNull(
                positive?.let { it to true },
                neutral?.let { it to false },
                negative?.let { it to false }
            )
            if (buttons.isNotEmpty()) {
                root.addView(spacer(16))
                for ((index, entry) in buttons.withIndex()) {
                    val (button, isPrimary) = entry
                    val (label, listener) = button
                    val isDanger = label.contains("Hapus")
                    val btn = actionButton(
                        label,
                        when {
                            isDanger -> R.drawable.ic_trash
                            isPrimary -> R.drawable.ic_check
                            else -> R.drawable.ic_close
                        },
                        when {
                            isDanger -> themed("#B3261E")
                            isPrimary -> tealBg
                            else -> themed("#EAF4F2")
                        },
                        if (isPrimary || isDanger) {
                            Color.WHITE
                        } else {
                            teal
                        }
                    ) {
                        dialog.dismiss()
                        listener?.onClick(
                            dialog,
                            DialogInterface.BUTTON_POSITIVE
                        )
                    }
                    root.addView(btn)
                    if (index < buttons.lastIndex) {
                        root.addView(spacer(10))
                    }
                }
            }
            return root
        }
    }

    // =====================================================================
    // Layar Do'a harian (v0.3)
    // =====================================================================

    /** Judul layar dengan tombol kembali (target sentuh 44dp). */
    private fun screenHeader(title: String, back: (() -> Unit)?): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        if (back != null) {
            row.addView(
                navArrowButton(R.drawable.ic_chevron_left, "Kembali") { back() },
                LinearLayout.LayoutParams(dp(44), dp(44))
            )
            row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        }
        row.addView(
            text(title, 22f, ink, bold = true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        return row
    }

    /** Kotak pencarian simetris dengan ikon kaca pembesar. */
    private fun searchBox(hint: String, initial: String, onChange: (String) -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 16f)
            setPadding(dp(14), 0, dp(8), 0)
        }
        row.addView(
            icon(R.drawable.ic_search, 20, muted, null),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        val input = EditText(this).apply {
            setText(initial)
            setSelection(text.length)
            this.hint = Lang.tr(hint)
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = null
            inputType = InputType.TYPE_CLASS_TEXT
            maxLines = 1
            setPadding(dp(10), dp(12), dp(6), dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    onChange(s?.toString() ?: "")
                }
            })
        }
        row.addView(
            input,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        return row
    }

    private fun buildDua(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Do'a Harian") { goBackOr(Screen.HOME) })
        col.addView(spacer(6))
        col.addView(text(
            "${DuaData.ALL.size} do'a pilihan, bisa dibaca tanpa internet dengan " +
                "teks Arab, transliterasi, terjemahan, dan rujukan.",
            12.5f, muted
        ))
        col.addView(spacer(12))
        col.addView(searchBox("Cari do'a...", duaQuery) { query ->
            duaQuery = query
            refreshDuaList()
        })
        col.addView(spacer(12))

        // Chip kategori: dua baris, empat kolom sama lebar.
        for (rowCats in DuaData.CATEGORIES.chunked(4)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (cat in rowCats) {
                val selected = cat == duaCategory
                val chip = TextView(this).apply {
                    // Label chip dipendekkan agar muat empat kolom di 320dp.
                    text = if (cat == "Kebaikan Dunia-Akhirat") "Kebaikan" else cat
                    textSize = 11.5f
                    gravity = Gravity.CENTER
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    setTextColor(if (selected) Color.WHITE else teal)
                    background = roundedBg(
                        if (selected) tealBg else themed("#EAF4F2"), 14f
                    )
                    contentDescription = Lang.tr("Kategori $cat")
                    isClickable = true
                    isFocusable = true
                    setPadding(dp(4), dp(6), dp(4), dp(6))
                    setOnClickListener {
                        duaCategory = cat
                        showScreen(Screen.DOA)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
                lp.setMargins(dp(3), dp(3), dp(3), dp(3))
                row.addView(chip, lp)
            }
            col.addView(row)
        }
        col.addView(spacer(10))

        val listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        duaListBox = listBox
        col.addView(listBox)
        refreshDuaList()
        return scroll
    }

    private fun refreshDuaList() {
        val box = duaListBox ?: return
        box.removeAllViews()
        val store = store()
        val favorites = store.favoriteDuaIds()

        // Terakhir dibaca (hanya pada tampilan awal tanpa pencarian).
        if (duaQuery.isBlank() && duaCategory == "Semua") {
            val recent = store.recentDuaIds(3).mapNotNull { DuaData.byId(it) }
            if (recent.isNotEmpty()) {
                box.addView(sectionHeader(R.drawable.ic_history, "Terakhir dibaca"))
                box.addView(spacer(8))
                for (dua in recent) {
                    box.addView(duaRow(dua, dua.id in favorites))
                    box.addView(spacer(8))
                }
                box.addView(spacer(6))
            }
        }

        val results = DuaData.search(duaQuery, duaCategory, favorites)
        if (results.isEmpty()) {
            box.addView(text(
                when {
                    duaCategory == "Favorit" && duaQuery.isBlank() ->
                        "Belum ada do'a favorit. Ketuk ikon bintang pada " +
                            "do'a untuk menyimpannya di sini."
                    else -> "Tidak ada do'a yang cocok dengan pencarian."
                },
                13.5f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        for (dua in results) {
            box.addView(duaRow(dua, dua.id in favorites))
            box.addView(spacer(8))
        }
    }

    private fun duaRow(dua: Dua, isFavorite: Boolean): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(14), dp(10), dp(8), dp(10))
            contentDescription = Lang.tr("Buka do'a ${dua.title}")
            isClickable = true
            setOnClickListener {
                selectedDuaId = dua.id
                store().markDuaRead(dua.id)
                showScreen(Screen.DOA_DETAIL)
            }
        }
        card.addView(
            iconCircle(R.drawable.ic_doa, 40, 20, themed("#E3F2E6"), greenText),
            LinearLayout.LayoutParams(dp(40), dp(40))
        )
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(6), 0)
        }
        texts.addView(text(dua.title, 15f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        texts.addView(text("${dua.category} • ${dua.source}", 11.5f, muted).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        card.addView(
            texts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val star = FrameLayout(this).apply {
            contentDescription = if (isFavorite) {
                "Hapus ${dua.title} dari favorit"
            } else {
                "Jadikan ${dua.title} favorit"
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                store().toggleFavoriteDua(dua.id)
                refreshDuaList()
            }
            addView(
                icon(
                    R.drawable.ic_star, 22,
                    if (isFavorite) themed("#C98A1B") else muted, null
                ),
                FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
            )
        }
        card.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
        return card
    }

    private fun duaArabicSize(): Float {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        return prefs.getFloat("dua_arabic_size", 26f).coerceIn(20f, 40f)
    }

    private fun buildDuaDetail(): View {
        val dua = selectedDuaId?.let { DuaData.byId(it) }
            ?: return buildDua()
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader(dua.title) { goBackOr(Screen.DOA) })
        col.addView(spacer(8))
        col.addView(text("${dua.category} • ${dua.source}", 12.5f, muted).apply {
            setPadding(dp(54), 0, 0, 0)
        })
        col.addView(spacer(14))

        val colors = readingColors()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(colors.card, 22f)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        // Teks Arab: kanan-ke-kiri, harakat utuh, ukuran dapat diperbesar.
        card.addView(TextView(this).apply {
            text = dua.arabic
            textSize = duaArabicSize()
            setTextColor(colors.ink)
            typeface = arabicTypeface()
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            textDirection = View.TEXT_DIRECTION_RTL
            gravity = Gravity.RIGHT
            setLineSpacing(0f, readingLineSpacing())
            includeFontPadding = true
        })
        card.addView(spacer(16))
        card.addView(text("Transliterasi", 12f, colors.accent, bold = true))
        card.addView(spacer(4))
        card.addView(text(dua.transliteration, quranLatinSize(), colors.ink).apply {
            setLineSpacing(0f, 1.35f)
        })
        card.addView(spacer(14))
        card.addView(text("Terjemahan", 12f, colors.accent, bold = true))
        card.addView(spacer(4))
        card.addView(text(dua.translation, quranLatinSize(), colors.ink).apply {
            setLineSpacing(0f, 1.35f)
        })
        if (dua.note != null) {
            card.addView(spacer(14))
            card.addView(text("Catatan", 12f, colors.accent, bold = true))
            card.addView(spacer(4))
            card.addView(text(dua.note, 13f, colors.muted).apply {
                setLineSpacing(0f, 1.3f)
            })
        }
        card.addView(spacer(14))
        card.addView(text("Rujukan: ${dua.source}", 12.5f, colors.muted, bold = true))
        col.addView(card)
        col.addView(spacer(14))

        // Baris aksi: favorit | ukuran huruf | bagikan (tiga kolom sama lebar)
        val isFavorite = dua.id in store().favoriteDuaIds()
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun actionCell(
            iconRes: Int, label: String, tint: Int, action: () -> Unit
        ): View {
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = roundedBg(cardColor, 16f)
                setPadding(dp(4), dp(10), dp(4), dp(10))
                contentDescription = label
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
            }
            cell.addView(
                icon(iconRes, 22, tint, null),
                LinearLayout.LayoutParams(dp(22), dp(22))
            )
            cell.addView(spacer(4))
            cell.addView(text(label, 11.5f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            })
            return cell
        }
        val cells = listOf(
            actionCell(
                R.drawable.ic_star,
                if (isFavorite) "Favorit" else "Favoritkan",
                if (isFavorite) themed("#C98A1B") else muted
            ) {
                store().toggleFavoriteDua(dua.id)
                showScreen(Screen.DOA_DETAIL)
            },
            actionCell(R.drawable.ic_plus, "Huruf Arab", teal) {
                showArabicSizeDialog()
            },
            actionCell(R.drawable.ic_share, "Bagikan", teal) {
                shareText(
                    "${dua.title}\n\n${dua.arabic}\n\n${dua.transliteration}\n\n" +
                        "${dua.translation}\n\n(${dua.source})",
                    "Bagikan do'a"
                )
            }
        )
        for ((index, cell) in cells.withIndex()) {
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            when (index) {
                0 -> lp.setMargins(0, 0, dp(4), 0)
                1 -> lp.setMargins(dp(4), 0, dp(4), 0)
                else -> lp.setMargins(dp(4), 0, 0, 0)
            }
            actions.addView(cell, lp)
        }
        col.addView(actions)
        col.addView(spacer(10))
        col.addView(compactActionButton(
            "Tema baca: ${readingTheme().name}", R.drawable.ic_star
        ) {
            showReadingThemeDialog { showScreen(Screen.DOA_DETAIL) }
        })
        return scroll
    }

    private fun showArabicSizeDialog() {
        val sizes = listOf(22f, 26f, 30f, 34f, 38f)
        val labels = sizes.map { "Ukuran ${it.toInt()}" }.toTypedArray()
        val current = sizes.indexOfFirst { it == duaArabicSize() }.coerceAtLeast(0)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Ukuran huruf Arab"))
            .setSingleChoiceItems(labels, current) { dialog, which ->
                dialog.dismiss()
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
                    .putFloat("dua_arabic_size", sizes[which]).apply()
                showScreen(Screen.DOA_DETAIL)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    // =====================================================================
    // Layar Dzikir / tasbih digital (v0.3)
    // =====================================================================

    private fun dzikirPrefs() = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    private fun dzikirVibrateOn(): Boolean =
        dzikirPrefs().getBoolean("dzikir_vibrate", true)

    private fun dzikirKeepScreenOn(): Boolean =
        dzikirPrefs().getBoolean("dzikir_keep_screen", true)

    /** Pulihkan sesi dzikir agar hitungan tidak hilang saat aplikasi ditutup. */
    private fun restoreDzikirState() {
        val prefs = dzikirPrefs()
        dzikirSession = DzikirLogic.Session(
            presetId = prefs.getString("dzikir_preset", "subhanallah") ?: "subhanallah",
            target = DzikirLogic.sanitizeTarget(prefs.getInt("dzikir_target", 33)),
            count = prefs.getInt("dzikir_count", 0).coerceAtLeast(0),
            rounds = prefs.getInt("dzikir_rounds", 0).coerceAtLeast(0)
        )
        dzikirSequenceMode = prefs.getBoolean("dzikir_sequence_mode", false)
        dzikirSequence = DzikirLogic.SequenceState(
            stepIndex = prefs.getInt("dzikir_seq_step", 0)
                .coerceIn(0, DzikirLogic.AFTER_PRAYER_SEQUENCE.size),
            count = prefs.getInt("dzikir_seq_count", 0).coerceAtLeast(0),
            isDone = prefs.getBoolean("dzikir_seq_done", false)
        )
    }

    private fun saveDzikirState() {
        dzikirPrefs().edit()
            .putString("dzikir_preset", dzikirSession.presetId)
            .putInt("dzikir_target", dzikirSession.target)
            .putInt("dzikir_count", dzikirSession.count)
            .putInt("dzikir_rounds", dzikirSession.rounds)
            .putBoolean("dzikir_sequence_mode", dzikirSequenceMode)
            .putInt("dzikir_seq_step", dzikirSequence.stepIndex)
            .putInt("dzikir_seq_count", dzikirSequence.count)
            .putBoolean("dzikir_seq_done", dzikirSequence.isDone)
            .apply()
    }

    private fun vibrate(pattern: LongArray) {
        if (!dzikirVibrateOn()) return
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }

    private fun buildDzikir(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Dzikir") { goBackOr(Screen.HOME) })
        col.addView(spacer(6))
        val todayTotal = store().dzikirDayTotal(LocalDate.now())
        col.addView(text(
            "Total dzikir hari ini: $todayTotal. Ketuk lingkaran besar " +
                "untuk menghitung.",
            12.5f, muted
        ))
        col.addView(spacer(12))

        // Pilihan mode: Tasbih | Setelah Sholat (dua separuh sama lebar)
        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(themed("#F1E4C8"), 26f)
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        fun modeSegment(label: String, selected: Boolean, action: () -> Unit): View =
            TextView(this).apply {
                text = Lang.tr(label)
                textSize = 14f
                gravity = Gravity.CENTER
                maxLines = 1
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) ink else muted)
                if (selected) background = roundedBg(cardColor, 21f)
                contentDescription = label
                isClickable = true
                setOnClickListener { action() }
            }
        modeRow.addView(
            modeSegment("Tasbih", !dzikirSequenceMode) {
                dzikirSequenceMode = false
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            },
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )
        modeRow.addView(View(this), LinearLayout.LayoutParams(dp(6), 1))
        modeRow.addView(
            modeSegment("Setelah Sholat", dzikirSequenceMode) {
                dzikirSequenceMode = true
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            },
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )
        col.addView(modeRow)
        col.addView(spacer(14))

        if (dzikirSequenceMode) {
            buildDzikirSequence(col)
        } else {
            buildDzikirTasbih(col)
        }

        col.addView(spacer(16))
        col.addView(sectionHeader(R.drawable.ic_settings, "Pengaturan dzikir"))
        col.addView(spacer(6))
        col.addView(switchRow("Getar tiap ketukan", dzikirVibrateOn()) { on ->
            dzikirPrefs().edit().putBoolean("dzikir_vibrate", on).apply()
        })
        col.addView(switchRow("Layar tetap menyala", dzikirKeepScreenOn()) { on ->
            dzikirPrefs().edit().putBoolean("dzikir_keep_screen", on).apply()
            showScreen(Screen.DZIKIR)
        })
        return scroll
    }

    /** Lingkaran ketuk besar simetris di tengah dengan hitungan. */
    private fun dzikirTapCircle(
        count: Int, target: Int, done: Boolean, onTap: () -> Unit
    ): View {
        val size = minOf(screenWidthDp - pagePad * 2, 250)
        val circle = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(
                    if (done) Color.parseColor("#1F7A44")
                    else tealBg
                )
                setStroke(dp(6), themed("#F2B33D"))
            }
            contentDescription = Lang.tr("Ketuk untuk menghitung dzikir, ") +
                "hitungan $count dari $target"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                // Lingkaran berdenyut tiap ketukan; layar dibangun
                // ulang untuk hitungan baru, jadi denyut diteruskan
                // ke lingkaran berikutnya.
                pendingDzikirPulse = true
                pulseView(this, AnimationLogic.pulseScale())
                onTap()
            }
        }
        if (pendingDzikirPulse) {
            pendingDzikirPulse = false
            circle.post {
                pulseView(circle, AnimationLogic.pulseScale())
            }
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        texts.addView(text("$count", 56f, Color.WHITE, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        texts.addView(text(
            if (done) "Target tercapai" else "dari $target",
            14f, themed("#E3F1FC"), bold = done
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        circle.addView(
            texts,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(circle, LinearLayout.LayoutParams(dp(size), dp(size)))
        }
        return wrapper
    }

    /** Baris tombol Kurang | Ulang (dua separuh sama lebar, 48dp). */
    private fun dzikirControlRow(
        onDecrement: () -> Unit, onReset: () -> Unit
    ): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val minus = compactActionButton("Kurang satu", R.drawable.ic_minus) {
            onDecrement()
        }
        val reset = compactActionButton("Ulang", R.drawable.ic_reset) { onReset() }
        val lp1 = LinearLayout.LayoutParams(0, dp(48), 1f)
        lp1.setMargins(0, 0, dp(5), 0)
        val lp2 = LinearLayout.LayoutParams(0, dp(48), 1f)
        lp2.setMargins(dp(5), 0, 0, 0)
        row.addView(minus, lp1)
        row.addView(reset, lp2)
        return row
    }

    private fun buildDzikirTasbih(col: LinearLayout) {
        val preset = DzikirLogic.preset(dzikirSession.presetId)

        // Pilihan preset: grid 2 kolom sama lebar.
        for (rowPresets in DzikirLogic.PRESETS.chunked(2)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (item in rowPresets) {
                val selected = item.id == dzikirSession.presetId
                val chip = TextView(this).apply {
                    text = item.title
                    textSize = 13f
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    setTextColor(if (selected) Color.WHITE else teal)
                    background = roundedBg(
                        if (selected) tealBg else themed("#EAF4F2"), 14f
                    )
                    contentDescription = Lang.tr("Dzikir ${item.title}")
                    isClickable = true
                    setOnClickListener {
                        dzikirSession = DzikirLogic.Session(
                            item.id, item.defaultTarget
                        )
                        saveDzikirState()
                        showScreen(Screen.DZIKIR)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(46), 1f)
                lp.setMargins(dp(3), dp(3), dp(3), dp(3))
                row.addView(chip, lp)
            }
            col.addView(row)
        }
        col.addView(spacer(12))

        // Kartu bacaan
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(TextView(this).apply {
            text = preset.arabic
            textSize = 28f
            setTextColor(ink)
            typeface = arabicTypeface()
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            textDirection = View.TEXT_DIRECTION_RTL
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.45f)
            includeFontPadding = true
        })
        card.addView(spacer(8))
        card.addView(text(preset.meaning, 13.5f, muted).apply {
            gravity = Gravity.CENTER
        })
        card.addView(spacer(6))
        card.addView(text(preset.source, 11.5f, muted, bold = true).apply {
            gravity = Gravity.CENTER
        })
        col.addView(card)
        col.addView(spacer(14))

        // Pilihan target: 33 | 100 | Kustom (tiga kolom sama lebar)
        val targetRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val targetOptions = listOf("33", "100", "Kustom")
        for ((index, label) in targetOptions.withIndex()) {
            val selected = when (label) {
                "33" -> dzikirSession.target == 33
                "100" -> dzikirSession.target == 100
                else -> dzikirSession.target !in DzikirLogic.TARGET_CHOICES
            }
            val chip = TextView(this).apply {
                text = if (label == "Kustom" && selected) {
                    "Kustom ${dzikirSession.target}"
                } else {
                    label
                }
                textSize = 13.5f
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else teal)
                background = roundedBg(
                    if (selected) darkGreen else themed("#EAF4F2"), 14f
                )
                contentDescription = Lang.tr("Target $label")
                isClickable = true
                setOnClickListener {
                    if (label == "Kustom") {
                        showCustomTargetDialog()
                    } else {
                        dzikirSession = dzikirSession.copy(
                            target = label.toInt(), count = 0, rounds = 0
                        )
                        saveDzikirState()
                        showScreen(Screen.DZIKIR)
                    }
                }
            }
            val lp = LinearLayout.LayoutParams(0, dp(46), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            targetRow.addView(chip, lp)
        }
        col.addView(targetRow)
        col.addView(spacer(16))

        col.addView(dzikirTapCircle(
            dzikirSession.count, dzikirSession.target, dzikirSession.isComplete
        ) {
            if (dzikirSession.isComplete) {
                dzikirSession = dzikirSession.nextRound()
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            } else {
                dzikirSession = dzikirSession.tap()
                store().addDzikirTotal(
                    LocalDate.now(), dzikirSession.presetId, 1
                )
                saveDzikirState()
                if (dzikirSession.isComplete) {
                    vibrate(longArrayOf(0, 120, 80, 200))
                    toast("Target ${preset.title} tercapai. Ketuk lingkaran " +
                        "untuk putaran berikutnya.")
                } else {
                    vibrate(longArrayOf(0, 25))
                }
                showScreen(Screen.DZIKIR)
            }
        })
        if (dzikirSession.rounds > 0) {
            col.addView(spacer(8))
            col.addView(text(
                "Putaran selesai: ${dzikirSession.rounds}",
                13f, greenText, bold = true
            ).apply { gravity = Gravity.CENTER })
        }
        col.addView(spacer(14))
        col.addView(dzikirControlRow(
            onDecrement = {
                if (dzikirSession.count > 0) {
                    dzikirSession = dzikirSession.decrement()
                    store().addDzikirTotal(
                        LocalDate.now(), dzikirSession.presetId, -1
                    )
                    saveDzikirState()
                    showScreen(Screen.DZIKIR)
                }
            },
            onReset = {
                dzikirSession = dzikirSession.reset()
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            }
        ))
    }

    private fun showCustomTargetDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Mis. 500"
            setText(dzikirSession.target.toString())
            setSelection(text.length)
            setTextColor(ink)
            setHintTextColor(muted)
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Target kustom (1-100.000)"))
            .setView(input)
            .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value == null || value < 1) {
                    toast("Target harus angka mulai dari 1.")
                } else {
                    dzikirSession = dzikirSession.copy(
                        target = DzikirLogic.sanitizeTarget(value),
                        count = 0, rounds = 0
                    )
                    saveDzikirState()
                    showScreen(Screen.DZIKIR)
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun buildDzikirSequence(col: LinearLayout) {
        val state = dzikirSequence
        // Kemajuan langkah: empat sel sama lebar.
        val stepsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((index, step) in DzikirLogic.AFTER_PRAYER_SEQUENCE.withIndex()) {
            val preset = DzikirLogic.preset(step.first)
            val status = when {
                state.isDone || index < state.stepIndex -> "Selesai"
                index == state.stepIndex -> "${state.count}/${step.second}"
                else -> "0/${step.second}"
            }
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = roundedBg(
                    when {
                        state.isDone || index < state.stepIndex ->
                            themed("#DFF3E4")
                        index == state.stepIndex -> themed("#FFF3D6")
                        else -> cardColor
                    }, 14f
                )
                setPadding(dp(4), dp(8), dp(4), dp(8))
            }
            cell.addView(text(preset.title, 11f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            cell.addView(text(status, 11f, muted).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            })
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            stepsRow.addView(cell, lp)
        }
        col.addView(stepsRow)
        col.addView(spacer(14))

        if (state.isDone) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                background = roundedBg(themed("#DFF3E4"), 22f)
                setPadding(dp(18), dp(20), dp(18), dp(20))
            }
            card.addView(
                icon(R.drawable.ic_check, 36, greenText, "Selesai"),
                LinearLayout.LayoutParams(dp(36), dp(36))
            )
            card.addView(spacer(8))
            card.addView(text(
                "Dzikir setelah sholat selesai. Semoga diterima.",
                15f, greenText, bold = true
            ).apply { gravity = Gravity.CENTER })
            col.addView(card)
            col.addView(spacer(14))
            col.addView(actionButton(
                "Mulai Lagi", R.drawable.ic_reset, tealBg, Color.WHITE
            ) {
                dzikirSequence = DzikirLogic.SequenceState()
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            })
            return
        }

        val step = state.current ?: return
        val preset = DzikirLogic.preset(step.first)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(TextView(this).apply {
            text = preset.arabic
            textSize = 28f
            setTextColor(ink)
            typeface = arabicTypeface()
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            textDirection = View.TEXT_DIRECTION_RTL
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.45f)
            includeFontPadding = true
        })
        card.addView(spacer(8))
        card.addView(text(preset.meaning, 13.5f, muted).apply {
            gravity = Gravity.CENTER
        })
        card.addView(spacer(6))
        card.addView(text(preset.source, 11.5f, muted, bold = true).apply {
            gravity = Gravity.CENTER
        })
        col.addView(card)
        col.addView(spacer(16))

        col.addView(dzikirTapCircle(state.count, step.second, done = false) {
            val before = dzikirSequence
            dzikirSequence = dzikirSequence.tap()
            store().addDzikirTotal(LocalDate.now(), step.first, 1)
            saveDzikirState()
            when {
                dzikirSequence.isDone -> {
                    vibrate(longArrayOf(0, 120, 80, 200))
                    toast("Dzikir setelah sholat selesai.")
                }
                dzikirSequence.stepIndex != before.stepIndex ->
                    vibrate(longArrayOf(0, 80, 60, 80))
                else -> vibrate(longArrayOf(0, 25))
            }
            showScreen(Screen.DZIKIR)
        })
        col.addView(spacer(14))
        col.addView(dzikirControlRow(
            onDecrement = {
                val before = dzikirSequence
                dzikirSequence = dzikirSequence.decrement()
                if (dzikirSequence != before) {
                    val affected = if (before.isDone) {
                        DzikirLogic.AFTER_PRAYER_SEQUENCE.last().first
                    } else if (before.count > 0) {
                        step.first
                    } else {
                        DzikirLogic.AFTER_PRAYER_SEQUENCE[
                            dzikirSequence.stepIndex
                        ].first
                    }
                    store().addDzikirTotal(LocalDate.now(), affected, -1)
                    saveDzikirState()
                    showScreen(Screen.DZIKIR)
                }
            },
            onReset = {
                dzikirSequence = DzikirLogic.SequenceState()
                saveDzikirState()
                showScreen(Screen.DZIKIR)
            }
        ))
    }

    // =====================================================================
    // Layar Catatan ibadah (v0.3)
    // =====================================================================

    /** Tanggal Masehi + Hijriah untuk satu waktu (catatan). */
    private fun noteDateLabel(millis: Long): String {
        val date = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault()).toLocalDate()
        val gregorian = trackerDateLabel(date, LocalDate.now())
            .removeSuffix(" (hari ini)")
        return try {
            val hijriMonths = listOf(
                "Muharram", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
                "Jumadilakhir", "Rajab", "Syaban", "Ramadhan", "Syawal",
                "Zulkaidah", "Zulhijah"
            )
            val islamic = IslamicCalendar().apply { timeInMillis = millis }
            val hijri = "${islamic.get(Calendar.DAY_OF_MONTH)} " +
                "${hijriMonths[islamic.get(Calendar.MONTH)]} " +
                "${islamic.get(Calendar.YEAR)} H"
            "$gregorian • $hijri"
        } catch (_: Exception) {
            gregorian
        }
    }

    private fun buildNotes(): View {
        val (scroll, col) = scrollColumn()
        // Bersihkan catatan kosong sisa editor yang ditinggalkan.
        store().notes()
            .filter { it.title.isBlank() && it.body.isBlank() }
            .forEach { store().deleteNote(it.id) }

        col.addView(screenHeader("Catatan") { goBackOr(Screen.HOME) })
        col.addView(spacer(6))
        col.addView(text(
            "Catatan target, kajian, dan pengingat ibadah. Tersimpan " +
                "lokal di HP, tanpa akun.",
            12.5f, muted
        ))
        col.addView(spacer(12))
        col.addView(searchBox("Cari catatan...", noteQuery) { query ->
            noteQuery = query
            refreshNotesList()
        })
        col.addView(spacer(12))
        col.addView(actionButton(
            "Catatan Baru", R.drawable.ic_plus, tealBg, Color.WHITE
        ) {
            editingNoteId = store().insertNote("", "")
            showScreen(Screen.NOTE_EDIT)
        })
        col.addView(spacer(14))

        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        noteListBox = listBox
        col.addView(listBox)
        refreshNotesList()
        return scroll
    }

    private fun refreshNotesList() {
        val box = noteListBox ?: return
        box.removeAllViews()
        val notes = V03Logic.searchNotes(store().notes(), noteQuery)
        if (notes.isEmpty()) {
            box.addView(text(
                if (noteQuery.isBlank()) {
                    "Belum ada catatan. Ketuk Catatan Baru untuk mulai."
                } else {
                    "Tidak ada catatan yang cocok dengan pencarian."
                },
                13.5f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        for (note in notes) {
            box.addView(noteRow(note))
            box.addView(spacer(8))
        }
    }

    private fun noteRow(note: Note): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(14), dp(10), dp(4), dp(10))
            contentDescription = Lang.tr(
                "Buka catatan " + note.title.ifBlank { "tanpa judul" }
            )
            isClickable = true
            setOnClickListener {
                editingNoteId = note.id
                showScreen(Screen.NOTE_EDIT)
            }
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(text(
            note.title.ifBlank { "Tanpa judul" }, 15f, ink, bold = true
        ).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        if (note.body.isNotBlank()) {
            texts.addView(text(note.body, 12.5f, muted).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            })
        }
        texts.addView(text(noteDateLabel(note.updatedAt), 11f, muted).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        card.addView(
            texts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        fun iconAction(
            iconRes: Int, description: String, tint: Int, action: () -> Unit
        ): View = FrameLayout(this).apply {
            contentDescription = description
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            addView(
                icon(iconRes, 20, tint, null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        card.addView(
            iconAction(
                R.drawable.ic_pin,
                if (note.pinned) "Lepas sematan" else "Sematkan catatan",
                if (note.pinned) themed("#C98A1B") else muted
            ) {
                store().setNotePinned(note.id, !note.pinned)
                showScreen(Screen.CATATAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        card.addView(
            iconAction(R.drawable.ic_share, "Bagikan catatan", teal) {
                shareText(noteShareText(note), "Bagikan catatan")
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        // Hapus catatan ada di editor agar baris daftar tetap lega
        // di layar kecil (teks tidak terjepit tiga ikon).
        return card
    }

    private fun noteShareText(note: Note): String {
        val sb = StringBuilder()
        if (note.title.isNotBlank()) sb.appendLine(note.title)
        sb.appendLine(noteDateLabel(note.createdAt))
        if (note.body.isNotBlank()) {
            sb.appendLine()
            sb.append(note.body)
        }
        return sb.toString().trim()
    }

    private fun confirmDeleteNote(note: Note) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus catatan?"))
            .setMessage(
                "\"${note.title.ifBlank { "Tanpa judul" }}\" akan dihapus " +
                    "dari HP ini. Tindakan ini tidak dapat dibatalkan."
            )
            .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
                store().deleteNote(note.id)
                toast("Catatan dihapus.")
                showScreen(Screen.CATATAN)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun buildNoteEditor(): View {
        val note = store().notes().firstOrNull { it.id == editingNoteId }
            ?: return buildNotes()
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Catatan") { goBackOr(Screen.CATATAN) })
        col.addView(spacer(6))
        col.addView(text(
            "Dibuat ${noteDateLabel(note.createdAt)} • tersimpan otomatis",
            12f, muted
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(spacer(12))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(8), dp(16), dp(16))
        }
        val titleInput = EditText(this).apply {
            setText(note.title)
            hint = "Judul catatan"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
            setHintTextColor(muted)
            background = null
            maxLines = 2
            setPadding(0, dp(10), 0, dp(6))
        }
        val bodyInput = EditText(this).apply {
            setText(note.body)
            hint = "Tulis catatan di sini..."
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = null
            gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 8
            setPadding(0, dp(6), 0, dp(6))
            setLineSpacing(0f, 1.35f)
        }
        // Simpan otomatis setiap perubahan agar tidak hilang saat
        // aplikasi ditutup paksa oleh sistem.
        val autosave = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                store().updateNote(
                    note.id,
                    titleInput.text.toString(),
                    bodyInput.text.toString()
                )
            }
        }
        titleInput.addTextChangedListener(autosave)
        bodyInput.addTextChangedListener(autosave)
        card.addView(titleInput)
        val divider = View(this).apply {
            setBackgroundColor(themed("#F0E6D2"))
        }
        card.addView(
            divider,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
        )
        card.addView(bodyInput)
        col.addView(card)
        col.addView(spacer(14))

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val pinBtn = compactActionButton(
            if (note.pinned) "Lepas Sematan" else "Sematkan", R.drawable.ic_pin
        ) {
            store().setNotePinned(note.id, !note.pinned)
            showScreen(Screen.NOTE_EDIT)
        }
        val shareBtn = compactActionButton("Bagikan", R.drawable.ic_share) {
            val current = store().notes().firstOrNull { it.id == note.id } ?: note
            shareText(noteShareText(current), "Bagikan catatan")
        }
        val lp1 = LinearLayout.LayoutParams(0, dp(48), 1f)
        lp1.setMargins(0, 0, dp(5), 0)
        val lp2 = LinearLayout.LayoutParams(0, dp(48), 1f)
        lp2.setMargins(dp(5), 0, 0, 0)
        row.addView(pinBtn, lp1)
        row.addView(shareBtn, lp2)
        col.addView(row)
        col.addView(spacer(10))
        col.addView(actionButton(
            "Hapus Catatan", R.drawable.ic_trash,
            themed("#F7E3E3"), themed("#9B2C2C")
        ) { confirmDeleteNote(note) })
        return scroll
    }

    // =====================================================================
    // Layar Jadwal Bulanan (v0.3)
    // =====================================================================

    private fun buildMonthly(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Jadwal Bulanan") { goBackOr(Screen.JADWAL) })
        col.addView(spacer(6))
        col.addView(locationHeader())
        col.addView(spacer(12))

        // Navigasi bulan: panah | label bulan | panah (simetris)
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        nav.addView(
            navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
                monthlyMonth = monthlyMonth.minusMonths(1)
                showScreen(Screen.JADWAL_BULANAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        nav.addView(
            text(V03Logic.monthLabel(monthlyMonth), 17f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        nav.addView(
            navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
                monthlyMonth = monthlyMonth.plusMonths(1)
                showScreen(Screen.JADWAL_BULANAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        col.addView(nav)
        col.addView(spacer(12))

        val rows = V03Logic.monthSchedule(monthlyMonth) { date ->
            timesForDate(date)
        }
        col.addView(monthlyTable(rows))
        col.addView(spacer(14))

        // Tombol bagikan lebar penuh bertumpuk agar label tidak
        // terpotong pada layar 320dp.
        col.addView(actionButton(
            "Bagikan Gambar", R.drawable.ic_share, tealBg, Color.WHITE
        ) { shareMonthlyImage(rows) })
        col.addView(spacer(10))
        col.addView(actionButton(
            "Bagikan Teks", R.drawable.ic_notes,
            themed("#EAF4F2"), teal
        ) {
            shareText(
                V03Logic.monthScheduleText(
                    monthlyMonth, locationTitle(), rows,
                    PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())
                ),
                "Bagikan jadwal bulanan"
            )
        })
        col.addView(spacer(12))
        col.addView(text(
            "Metode: ${PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive())}, " +
                "dihitung langsung di HP ini. " +
                "Gambar dibuat di perangkat, tanpa unggahan.",
            12f, muted
        ))
        return scroll
    }

    /** Tabel jadwal bulanan: tujuh kolom (tanggal + enam waktu). */
    private fun monthlyTable(rows: List<V03Logic.MonthRow>): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        val headers = listOf("Tgl", "Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")
        fun tableRow(
            values: List<String>, bold: Boolean, color: Int, bg: Int?,
            header: Boolean = false
        ): View {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (bg != null) background = roundedBg(bg, 12f)
                setPadding(dp(2), dp(7), dp(2), dp(7))
            }
            for ((index, value) in values.withIndex()) {
                val weight = if (index == 0) 0.9f else 1f
                row.addView(
                    text(
                        value,
                        (when {
                            header && compact -> 10f
                            compact -> 10.5f
                            else -> 12f
                        }) / PersonalizationSettings(this).fontScale
                            .coerceAtLeast(1f),
                        color, bold = bold
                    ).apply {
                        gravity = Gravity.CENTER
                        maxLines = 1
                    },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, weight
                    )
                )
            }
            return row
        }
        card.addView(tableRow(headers, bold = true, color = teal, bg = null, header = true))
        val today = LocalDate.now()
        for (row in rows) {
            val isToday = row.date == today
            val dayLabel = "${row.date.dayOfMonth} " +
                V03Logic.DAY_SHORT[row.date.dayOfWeek.value - 1]
            val values = listOf(dayLabel) + row.times.map { formatMinutes(it) }
            card.addView(tableRow(
                values,
                bold = isToday,
                color = if (isToday) greenText else ink,
                bg = if (isToday) themed("#DFF3E4") else null
            ))
        }
        return card
    }

    /** Bagikan teks lewat pemilih aplikasi Android. */
    private fun shareText(content: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
        }
        startActivity(Intent.createChooser(intent, chooserTitle))
    }

    /** Gambar jadwal bulanan dibuat di perangkat lalu dibagikan. */
    private fun shareMonthlyImage(rows: List<V03Logic.MonthRow>) {
        try {
            val bitmap = drawMonthlyBitmap(rows)
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val fileName = "jadwal-${monthlyMonth.year}-" +
                String.format(Locale.US, "%02d", monthlyMonth.monthValue) + ".png"
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = ShareProvider.uriFor(fileName)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Bagikan jadwal bulanan"))
        } catch (e: Exception) {
            toast("Gagal membuat gambar jadwal. Coba Bagikan Teks.")
        }
    }

    private fun drawMonthlyBitmap(rows: List<V03Logic.MonthRow>): Bitmap {
        val width = 1080
        val headerH = 250
        val rowH = 58
        val footerH = 90
        val height = headerH + rowH * (rows.size + 1) + footerH
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.color = Color.parseColor("#FBF3E2")
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Kepala biru dengan judul, nama tempat, dan metode.
        paint.color = Color.parseColor("#1D5FA8")
        canvas.drawRoundRect(
            RectF(36f, 36f, width - 36f, headerH - 24f), 36f, 36f, paint
        )
        paint.color = Color.WHITE
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 52f
        canvas.drawText(
            "Jadwal Sholat ${V03Logic.monthLabel(monthlyMonth)}",
            72f, 118f, paint
        )
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 36f
        paint.color = Color.parseColor("#E3F1FC")
        val place = if (locationTitle().length > 42) {
            locationTitle().take(42) + "..."
        } else {
            locationTitle()
        }
        canvas.drawText(place, 72f, 172f, paint)
        paint.textSize = 30f
        val methodText = "Metode " +
            PersonalizationSettings(this).methodLabel(RamadanSettings(this).isActive()) + " • Qiblatku"
        canvas.drawText(
            if (methodText.length > 58) methodText.take(58) + "..."
            else methodText,
            72f, 214f, paint
        )

        // Kolom: tanggal lebih sempit, enam waktu sama lebar.
        val left = 48f
        val dateColW = 150f
        val timeColW = (width - left * 2 - dateColW) / 6f
        fun colCenter(index: Int): Float =
            if (index == 0) left + dateColW / 2
            else left + dateColW + timeColW * (index - 0.5f)

        paint.textAlign = Paint.Align.CENTER
        var y = headerH + rowH * 0.68f
        paint.color = Color.parseColor("#0B6B74")
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 34f
        val headers = listOf(
            "Tgl", "Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya"
        )
        for ((index, header) in headers.withIndex()) {
            canvas.drawText(header, colCenter(index), y, paint)
        }

        val today = LocalDate.now()
        paint.textSize = 34f
        for ((rowIndex, row) in rows.withIndex()) {
            val top = headerH + rowH * (rowIndex + 1)
            val isToday = row.date == today
            if (isToday) {
                paint.color = Color.parseColor("#DFF3E4")
                canvas.drawRoundRect(
                    RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                    20f, 20f, paint
                )
            } else if (rowIndex % 2 == 1) {
                paint.color = Color.parseColor("#F6ECD8")
                canvas.drawRoundRect(
                    RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                    20f, 20f, paint
                )
            }
            paint.color = Color.parseColor(if (isToday) "#1F5C46" else "#2E2A23")
            paint.typeface =
                if (isToday) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val baseline = top + rowH * 0.68f
            val dayLabel = "${row.date.dayOfMonth} " +
                V03Logic.DAY_SHORT[row.date.dayOfWeek.value - 1]
            canvas.drawText(dayLabel, colCenter(0), baseline, paint)
            for ((index, minutes) in row.times.withIndex()) {
                canvas.drawText(
                    formatMinutes(minutes), colCenter(index + 1), baseline, paint
                )
            }
        }

        paint.color = Color.parseColor("#665A46")
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 28f
        canvas.drawText(
            "Qiblatku — Jadwal Sholat & Arah Kiblat",
            width / 2f, height - 36f, paint
        )
        return bitmap
    }

    // =====================================================================
    // Layar Tracker sholat (v0.2)
    // =====================================================================

    private fun store(): TrackerStore =
        trackerStore ?: TrackerStore(this).also { trackerStore = it }

    private fun buildTracker(): View {
        val (scroll, col) = scrollColumn()
        val store = store()
        val today = LocalDate.now()
        if (trackerDate.isAfter(today)) trackerDate = today
        if (trackerMonth.isAfter(YearMonth.from(today))) trackerMonth = YearMonth.from(today)

        // Data setahun terakhir untuk streak/statistik + bulan kalender yang dibuka.
        val logs = store.logsBetween(today.minusDays(370), today).toMutableMap()
        logs.putAll(
            store.logsBetween(trackerMonth.atDay(1), trackerMonth.atEndOfMonth())
        )
        val todayStatuses = TrackerLogic.dayStatus(logs, today)
        val doneToday = TrackerLogic.doneCount(todayStatuses)
        val streak = TrackerLogic.streak(logs, today)
        val week = TrackerLogic.weeklyStats(logs, today)
        val month = TrackerLogic.monthlyStats(logs, today)

        col.addView(text("Tracker Sholat", 22f, ink, bold = true))
        col.addView(
            text(TrackerLogic.encouragement(doneToday, streak), 13f, muted)
        )
        col.addView(spacer(14))

        // --- Ringkasan: tiga kolom sama lebar ---
        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(10), dp(14), dp(10), dp(14))
        }
        fun summaryCell(iconRes: Int, value: String, label: String): View {
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
            }
            cell.addView(
                icon(iconRes, 22, teal, label),
                LinearLayout.LayoutParams(dp(22), dp(22))
            )
            cell.addView(spacer(4))
            cell.addView(text(value, 18f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            cell.addView(text(label, 11f, muted).apply {
                gravity = Gravity.CENTER
                maxLines = 2
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            return cell
        }
        summary.addView(
            summaryCell(R.drawable.ic_flame, "$streak hari", "Rentetan"),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        summary.addView(
            summaryCell(R.drawable.ic_calendar, "${week.percent}%", "7 hari"),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        summary.addView(
            summaryCell(R.drawable.ic_tracker, "${month.percent}%", "Bulan ini"),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        col.addView(summary)
        if (week.mostMissedPosition >= 0 && week.mostMissedCount > 0) {
            col.addView(spacer(8))
            col.addView(
                text(
                    "Yang paling sering belum ditandai minggu ini: " +
                        "${TrackerLogic.POSITION_NAMES[week.mostMissedPosition]} " +
                        "(${week.mostMissedCount} kali). Tidak apa-apa, " +
                        "kita jaga pelan-pelan.",
                    12f, muted
                )
            )
        }
        col.addView(spacer(16))

        // --- Kebiasaan ibadah (v1.4): target, ringkasan, pencapaian ---
        col.addView(buildHabitCard(store, logs, today, streak))
        col.addView(spacer(16))

        // --- Pemilih tanggal ---
        val dateCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        dateCard.addView(navArrowButton(R.drawable.ic_chevron_left, "Hari sebelumnya") {
            if (trackerDate.isAfter(today.minusDays(TrackerLogic.MAX_EDIT_DAYS_AGO))) {
                trackerDate = trackerDate.minusDays(1)
                trackerMonth = YearMonth.from(trackerDate)
                showScreen(Screen.TRACKER)
            } else {
                toast("Hanya 30 hari terakhir yang dapat diubah")
            }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        val dateTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        dateTexts.addView(text(trackerDateLabel(trackerDate, today), 15.5f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        val editedNote = when {
            trackerDate == today -> "Hari ini"
            trackerDate == today.minusDays(1) -> "Kemarin"
            store.hasAnyLog(trackerDate) -> "Sudah ditandai (dapat diubah)"
            else -> "Belum ada tanda"
        }
        dateTexts.addView(text(editedNote, 12f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        dateCard.addView(
            dateTexts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        dateCard.addView(navArrowButton(R.drawable.ic_chevron_right, "Hari berikutnya") {
            if (trackerDate.isBefore(today)) {
                trackerDate = trackerDate.plusDays(1)
                trackerMonth = YearMonth.from(trackerDate)
                showScreen(Screen.TRACKER)
            }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        col.addView(dateCard)
        col.addView(spacer(12))

        // --- Tandai lima sholat ---
        val editable = TrackerLogic.isEditable(trackerDate, today)
        val markCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        val dayStatuses = TrackerLogic.dayStatus(logs, trackerDate)
        val dayTimes = timesForDate(trackerDate)
        for (pos in 0..4) {
            val idx = obligatoryIdx[pos]
            if (pos > 0) markCard.addView(spacer(14))
            val head = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            head.addView(
                iconCircle(prayerIcons[idx], 36, 19, themed("#EAF4F2"), teal),
                LinearLayout.LayoutParams(dp(36), dp(36))
            )
            val nameBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(8), 0)
            }
            nameBox.addView(text(prayerNames[idx], 15.5f, ink, bold = true).apply {
                maxLines = 1
            })
            nameBox.addView(text(formatMinutes(dayTimes[idx]), 12f, muted).apply {
                maxLines = 1
            })
            head.addView(
                nameBox,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            head.addView(text(
                TrackerLogic.STATUS_LABELS[dayStatuses[pos]], 12.5f,
                statusColor(dayStatuses[pos]), bold = true
            ).apply { maxLines = 1 })
            markCard.addView(head)
            markCard.addView(spacer(8))
            // Empat pilihan status sama lebar: Sudah | Jamaah | Qadha | Kosong
            val chipRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val chipStatuses = listOf(
                TrackerLogic.STATUS_SUDAH, TrackerLogic.STATUS_BERJAMAAH,
                TrackerLogic.STATUS_QADHA, TrackerLogic.STATUS_KOSONG
            )
            for ((chipPos, status) in chipStatuses.withIndex()) {
                val selected = dayStatuses[pos] == status
                val chip = TextView(this).apply {
                    text = TrackerLogic.STATUS_LABELS[status]
                    textSize = 12.5f
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    setTextColor(if (selected) Color.WHITE else muted)
                    background = roundedBg(
                        if (selected) statusBgColor(status)
                        else themed("#F4EBD8"),
                        13f
                    )
                    contentDescription =
                        "Tandai ${prayerNames[idx]}: ${TrackerLogic.STATUS_LABELS[status]}"
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        if (!editable) {
                            toast("Tanggal ini sudah lewat 30 hari, tidak dapat diubah")
                        } else if (dayStatuses[pos] != status) {
                            store.setStatus(trackerDate, pos, status)
                            pendingTrackerPopPos = pos
                            showScreen(Screen.TRACKER)
                        }
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(44), 1f)
                when (chipPos) {
                    0 -> lp.setMargins(0, 0, dp(3), 0)
                    chipStatuses.lastIndex -> lp.setMargins(dp(3), 0, 0, 0)
                    else -> lp.setMargins(dp(3), 0, dp(3), 0)
                }
                chipRow.addView(chip, lp)
                // Centang/status yang baru dipilih muncul membesar.
                if (selected && pos == pendingTrackerPopPos) {
                    popIn(chip)
                }
            }
            markCard.addView(chipRow)
        }
        col.addView(markCard)
        pendingTrackerPopPos = -1
        col.addView(spacer(16))

        // --- Kalender bulanan ---
        col.addView(buildTrackerCalendar(logs, today))
        col.addView(spacer(16))

        // --- Catatan qadha ---
        val qadhaCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        qadhaCard.addView(sectionHeader(R.drawable.ic_notes, "Catatan qadha"))
        qadhaCard.addView(spacer(4))
        qadhaCard.addView(
            text(
                "Jumlah sholat yang ingin kamu qadha. Menandai status " +
                    "Qadha di atas mengurangi catatan ini satu.",
                12f, muted
            )
        )
        qadhaCard.addView(spacer(6))
        val debts = store.allQadhaDebts()
        for (pos in 0..4) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(52)
            }
            row.addView(
                text(TrackerLogic.POSITION_NAMES[pos], 15f, ink).apply { maxLines = 1 },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            row.addView(stepperButton("-1", "Kurangi qadha ${TrackerLogic.POSITION_NAMES[pos]}") {
                store.setQadhaDebt(pos, debts[pos] - 1)
                showScreen(Screen.TRACKER)
            }, LinearLayout.LayoutParams(dp(48), dp(44)))
            row.addView(
                text("${debts[pos]}", 16f, ink, bold = true).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                },
                LinearLayout.LayoutParams(dp(44), ViewGroup.LayoutParams.WRAP_CONTENT)
            )
            row.addView(stepperButton("+1", "Tambah qadha ${TrackerLogic.POSITION_NAMES[pos]}") {
                store.setQadhaDebt(pos, debts[pos] + 1)
                showScreen(Screen.TRACKER)
            }, LinearLayout.LayoutParams(dp(48), dp(44)))
            qadhaCard.addView(row)
        }
        col.addView(qadhaCard)
        col.addView(spacer(16))

        // --- Pengingat lembut + catatan privasi ---
        val settings = AdhanSettings(this)
        val reminderCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(10), dp(16), dp(14))
        }
        reminderCard.addView(
            switchRow(
                "Ingatkan menandai sholat malam hari",
                settings.trackerReminderEnabled
            ) { on ->
                settings.trackerReminderEnabled = on
                ensureNotificationPermission()
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.TRACKER)
            }
        )
        if (settings.trackerReminderEnabled) {
            val timeLabels = listOf("20.00", "21.00", "21.30")
            val timeValues = listOf(20 * 60, 21 * 60, 21 * 60 + 30)
            val selectedLabel = timeLabels[
                timeValues.indexOf(settings.trackerReminderMinutes)
                    .coerceAtLeast(0)
            ]
            reminderCard.addView(mosqueChipRow(
                timeLabels, selectedLabel
            ) { label ->
                settings.trackerReminderMinutes =
                    timeValues[timeLabels.indexOf(label)]
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.TRACKER)
            })
            reminderCard.addView(spacer(6))
        }
        reminderCard.addView(
            switchRow(
                "Ingatkan catatan qadha tiap Minggu",
                settings.qadhaReminderEnabled
            ) { on ->
                settings.qadhaReminderEnabled = on
                ensureNotificationPermission()
                AdhanScheduler.scheduleAll(this)
            }
        )
        reminderCard.addView(
            text(
                "Catatan tracker tersimpan hanya di HP ini, tidak dikirim " +
                    "ke mana pun. Hari lampau dapat diubah sampai 30 hari.",
                12f, muted
            )
        )
        col.addView(reminderCard)
        return scroll
    }

    /** Latar status terpilih (teks putih di atasnya >= 4.5:1). */
    private fun statusBgColor(status: Int): Int = Color.parseColor(
        when (status) {
            TrackerLogic.STATUS_SUDAH -> "#1F7A44"
            TrackerLogic.STATUS_BERJAMAAH -> "#0B6B74"
            TrackerLogic.STATUS_QADHA -> "#8A5A00"
            else -> "#6B6152"
        }
    )

    private fun statusColor(status: Int): Int = when (status) {
        TrackerLogic.STATUS_SUDAH -> themed("#2E9E5B")
        TrackerLogic.STATUS_BERJAMAAH -> teal
        TrackerLogic.STATUS_QADHA -> themed("#C98A1B")
        else -> themed("#9A8F7A")
    }

    private fun navArrowButton(iconRes: Int, description: String, onClick: () -> Unit): View =
        FrameLayout(this).apply {
            background = roundedBg(themed("#EAF4F2"), 14f)
            contentDescription = description
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
            addView(
                icon(iconRes, 22, teal, description),
                FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)
            )
        }

    private fun stepperButton(label: String, description: String, onClick: () -> Unit): View =
        TextView(this).apply {
            text = Lang.tr(label)
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(teal)
            background = roundedBg(themed("#EAF4F2"), 14f)
            contentDescription = description
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

    private fun trackerDateLabel(date: LocalDate, today: LocalDate): String {
        val days = listOf(
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
        )
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val base = "${days[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} " +
            "${months[date.monthValue - 1]} ${date.year}"
        return if (date == today) "$base (hari ini)" else base
    }

    /** Jadwal sholat untuk tanggal tertentu (inti Rust, lokasi aktif). */
    private fun timesForDate(date: LocalDate): IntArray {
        val zone = java.time.ZoneId.systemDefault()
        val offsetHours = zone.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        return RustBridge.prayerTimesCalc(
            date.year, date.monthValue, date.dayOfMonth, lat, lng, offsetHours,
            PersonalizationSettings(this)
                .params(RamadanSettings(this).isActive(date))
        )
    }


    private fun habitTarget(): HabitLogic.WeeklyTarget {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        return HabitLogic.WeeklyTarget(
            completeDays = prefs.getInt("habit_target_complete", 5),
            jamaahCount = prefs.getInt("habit_target_jamaah", 7),
            dzikirDays = prefs.getInt("habit_target_dzikir", 5)
        )
    }

    private fun buildHabitCard(
        store: TrackerStore,
        logs: Map<LocalDate, IntArray>,
        today: LocalDate,
        streak: Int
    ): View {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        val target = habitTarget()
        val weekFrom = HabitLogic.weekStart(today)
        val monthFrom = today.withDayOfMonth(1)
        fun dzikirMap(from: LocalDate): Map<LocalDate, Int> {
            val map = mutableMapOf<LocalDate, Int>()
            var cursor = from
            while (!cursor.isAfter(today)) {
                val total = store.dzikirDayTotal(cursor)
                if (total > 0) map[cursor] = total
                cursor = cursor.plusDays(1)
            }
            return map
        }
        val weekSummary = HabitLogic.summarize(
            logs, dzikirMap(weekFrom), store.notes().size,
            store.ramadanBetween(weekFrom, today),
            weekFrom, weekFrom.plusDays(6), today
        )
        val monthSummary = HabitLogic.summarize(
            logs, dzikirMap(monthFrom), store.notes().size,
            store.ramadanBetween(monthFrom, today),
            monthFrom, today, today
        )
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        card.addView(sectionHeader(R.drawable.ic_flame, "Kebiasaan pekan ini"))
        card.addView(spacer(6))
        card.addView(text(
            "Sholat tercatat ${weekSummary.donePrayers} dari " +
                "${weekSummary.totalPrayers} (${weekSummary.percent}%) • " +
                "Hari lengkap ${weekSummary.completeDays} • " +
                "Berjamaah ${weekSummary.jamaahCount} kali",
            13.5f, ink
        ).apply { setLineSpacing(0f, 1.35f) })
        card.addView(spacer(4))
        card.addView(text(
            "Dzikir ${weekSummary.dzikirTotal} hitungan dalam " +
                "${weekSummary.dzikirDays} hari • Bulan ini " +
                "${monthSummary.percent}% tercatat" +
                if (monthSummary.fastDays > 0 ||
                    monthSummary.tarawihDays > 0
                ) {
                    " • Puasa ${monthSummary.fastDays} hari, " +
                        "tarawih ${monthSummary.tarawihDays} malam"
                } else {
                    ""
                },
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        card.addView(spacer(10))
        card.addView(hafalanProgressBar(weekSummary.percent))
        val targetLines = HabitLogic.targetLines(weekSummary, target)
        if (targetLines.isNotEmpty()) {
            card.addView(spacer(8))
            for (line in targetLines) {
                card.addView(text(line, 13f, teal, bold = true))
                card.addView(spacer(2))
            }
        } else {
            card.addView(spacer(8))
            card.addView(text(
                "Target mingguan sedang mati. Nyalakan bila ingin " +
                    "punya sasaran kecil yang menyemangati.",
                12.5f, muted
            ))
        }
        val showAchievements =
            prefs.getBoolean("habit_show_achievements", true)
        if (showAchievements) {
            val totalComplete = logs.values.count {
                TrackerLogic.isComplete(it)
            }
            val totalJamaah = logs.values.sumOf { statuses ->
                statuses.count { it == TrackerLogic.STATUS_BERJAMAAH }
            }
            val achievements = HabitLogic.achievements(
                streak, totalComplete, totalJamaah, weekSummary, target
            )
            if (achievements.isNotEmpty()) {
                card.addView(spacer(8))
                val achievementRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val star = icon(
                    R.drawable.ic_star, 20, themed("#C98A1B"),
                    "Pencapaian"
                )
                achievementRow.addView(
                    star, LinearLayout.LayoutParams(dp(20), dp(20))
                )
                achievementRow.addView(
                    View(this), LinearLayout.LayoutParams(dp(8), 1)
                )
                achievementRow.addView(text(
                    achievements.joinToString(" • "),
                    12.5f, themed("#8A5A00"), bold = true
                ).apply { setLineSpacing(0f, 1.35f) },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    ))
                card.addView(achievementRow)
                // Bintang capaian muncul kecil membesar.
                popIn(star, 180L)
            }
        }
        card.addView(spacer(10))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val targetBtn = compactActionButton(
            "Atur target", R.drawable.ic_edit
        ) { showHabitTargetDialog() }
        val shareBtn = compactActionButton(
            "Bagikan ringkasan", R.drawable.ic_share
        ) {
            shareText(
                HabitLogic.shareText(
                    "pekan ini", weekSummary, target, streak
                ),
                "Bagikan ringkasan ibadah"
            )
        }
        val hlp1 = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        hlp1.setMargins(0, 0, dp(4), 0)
        val hlp2 = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        hlp2.setMargins(dp(4), 0, 0, 0)
        row.addView(targetBtn, hlp1)
        row.addView(shareBtn, hlp2)
        card.addView(row)
        card.addView(spacer(8))
        card.addView(compactActionButton(
            "Bagikan sebagai gambar", R.drawable.ic_share
        ) {
            shareHabitImage(weekSummary, target, streak)
        })
        card.addView(switchRow(
            "Tampilkan pencapaian", showAchievements
        ) { on ->
            prefs.edit().putBoolean("habit_show_achievements", on).apply()
            showScreen(Screen.TRACKER)
        })
        return card
    }

    private fun showHabitTargetDialog() {
        val current = habitTarget()
        var complete = current.completeDays
        var jamaah = current.jamaahCount
        var dzikir = current.dzikirDays
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun stepperRow(
            label: String, value: () -> Int, max: Int,
            onChange: (Int) -> Unit
        ): View {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(52)
            }
            row.addView(
                text(label, 14f, ink),
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            val valueText = text("${value()}", 16f, ink, bold = true)
                .apply { gravity = Gravity.CENTER }
            row.addView(stepperButton("-", "Kurangi $label") {
                onChange((value() - 1).coerceAtLeast(0))
                valueText.text = "${value()}"
            }, LinearLayout.LayoutParams(dp(48), dp(44)))
            row.addView(
                valueText,
                LinearLayout.LayoutParams(
                    dp(44), ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            row.addView(stepperButton("+", "Tambah $label") {
                onChange((value() + 1).coerceAtMost(max))
                valueText.text = "${value()}"
            }, LinearLayout.LayoutParams(dp(48), dp(44)))
            return row
        }
        layout.addView(text(
            "Sasaran kecil pilihanmu sendiri untuk satu pekan " +
                "(Senin sampai Minggu). Isi 0 untuk mematikan.",
            12.5f, muted
        ))
        layout.addView(spacer(8))
        layout.addView(stepperRow(
            "Hari lima waktu lengkap", { complete }, 7
        ) { complete = it })
        layout.addView(stepperRow(
            "Sholat berjamaah (kali)", { jamaah }, 35
        ) { jamaah = it })
        layout.addView(stepperRow(
            "Hari berdzikir", { dzikir }, 7
        ) { dzikir = it })
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Target mingguan"))
            .setView(layout)
            .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("habit_target_complete", complete)
                    .putInt("habit_target_jamaah", jamaah)
                    .putInt("habit_target_dzikir", dzikir)
                    .apply()
                showScreen(Screen.TRACKER)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun shareHabitImage(
        summary: HabitLogic.Summary,
        target: HabitLogic.WeeklyTarget,
        streak: Int
    ) {
        try {
            val lines = HabitLogic.shareText(
                "pekan ini", summary, target, streak
            ).lines()
            val width = 1080
            val height = 320 + lines.size * 64
            val bitmap = Bitmap.createBitmap(
                width, height, Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.color = Color.parseColor("#FBF3E2")
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.color = Color.parseColor("#0B6B74")
            canvas.drawRoundRect(
                RectF(36f, 36f, width - 36f, 220f), 36f, 36f, paint
            )
            paint.color = Color.WHITE
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = 54f
            canvas.drawText("Ringkasan Ibadah", 72f, 128f, paint)
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 36f
            paint.color = Color.parseColor("#CFE8D8")
            canvas.drawText("Pekan ini • Qiblatku", 72f, 184f, paint)
            paint.color = Color.parseColor("#2E2A23")
            paint.textSize = 38f
            var y = 310f
            for (line in lines.drop(1)) {
                canvas.drawText(line, 72f, y, paint)
                y += 64f
            }
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "ringkasan-ibadah.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, ShareProvider.uriFor(file.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Bagikan ringkasan ibadah"))
        } catch (_: Exception) {
            toast("Gagal membuat gambar. Coba Bagikan ringkasan.")
        }
    }

    /** Kalender satu bulan: tujuh kolom sama lebar, Senin sebagai awal. */
    private fun buildTrackerCalendar(
        logs: Map<LocalDate, IntArray>, today: LocalDate
    ): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
            trackerMonth = trackerMonth.minusMonths(1)
            showScreen(Screen.TRACKER)
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        head.addView(
            text(
                "${months[trackerMonth.monthValue - 1]} ${trackerMonth.year}",
                16f, ink, bold = true
            ).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        head.addView(navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
            if (trackerMonth.isBefore(YearMonth.from(today))) {
                trackerMonth = trackerMonth.plusMonths(1)
                showScreen(Screen.TRACKER)
            }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(head)
        card.addView(spacer(8))

        val weekdayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (label in listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")) {
            weekdayRow.addView(
                text(label, 11f, muted, bold = true).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        card.addView(weekdayRow)
        card.addView(spacer(4))

        val firstDay = trackerMonth.atDay(1)
        val leadingBlanks = firstDay.dayOfWeek.value - 1 // Senin = 1
        val daysInMonth = trackerMonth.lengthOfMonth()
        val totalCells = leadingBlanks + daysInMonth
        val weeks = (totalCells + 6) / 7
        for (week in 0 until weeks) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (dow in 0..6) {
                val cellIndex = week * 7 + dow
                val dayOfMonth = cellIndex - leadingBlanks + 1
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
                lp.setMargins(dp(2), dp(2), dp(2), dp(2))
                if (dayOfMonth !in 1..daysInMonth) {
                    row.addView(View(this), lp)
                    continue
                }
                val date = trackerMonth.atDay(dayOfMonth)
                val done = TrackerLogic.doneCount(TrackerLogic.dayStatus(logs, date))
                val isToday = date == today
                val isSelected = date == trackerDate
                val isFuture = date.isAfter(today)
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = when {
                        isSelected -> roundedBg(tealBg, 12f)
                        done == 5 -> roundedBg(themed("#DFF3E4"), 12f)
                        isToday -> GradientDrawable().apply {
                            setColor(Color.TRANSPARENT)
                            cornerRadius = dp(12).toFloat()
                            setStroke(dp(2), teal)
                        }
                        else -> null
                    }
                    contentDescription =
                        "${trackerDateLabel(date, today)}: $done dari 5 ditandai"
                    if (!isFuture) {
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            trackerDate = date
                            showScreen(Screen.TRACKER)
                        }
                    }
                }
                val dayColor = when {
                    isSelected -> Color.WHITE
                    isFuture -> themed("#C9BFA9")
                    else -> ink
                }
                cell.addView(text("$dayOfMonth", 13.5f, dayColor, bold = isToday || done == 5).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                }, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                cell.addView(text(
                    if (isFuture) "" else "$done/5", 10f,
                    if (isSelected) Color.WHITE else muted
                ).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                }, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                row.addView(cell, lp)
            }
            card.addView(row)
        }
        card.addView(spacer(6))
        card.addView(
            text(
                "Ketuk tanggal untuk melihat/mengubah tanda (30 hari terakhir).",
                11.5f, muted
            ).apply { gravity = Gravity.CENTER }
        )
        return card
    }

    // =====================================================================
    // Layar Pengaturan: adzan otomatis & pilihan muadzin
    // =====================================================================

    private enum class SettingsGroup { ADHAN, LOCATION, APPEARANCE, DATA, HELP }
    private var settingsGroup: SettingsGroup? = null
    private var settingsQuery: String = ""

    private var previewPlayer: android.media.MediaPlayer? = null
    private var previewVoiceId: String? = null

    private fun stopPreview() {
        try {
            previewPlayer?.stop()
        } catch (_: Exception) {
        }
        previewPlayer?.release()
        previewPlayer = null
        previewVoiceId = null
    }


    /** Layar utama Pengaturan: lima kelompok besar, satu ketuk masuk. */
    private fun buildSettingsHub(): View {
        val (scroll, col) = scrollColumn()
        val settings = AdhanSettings(this)
        val personal = PersonalizationSettings(this)
        col.addView(text("Pengaturan", 22f, ink, bold = true))
        col.addView(text("Pilih yang mau diatur", 13f, muted))
        col.addView(spacer(12))

        val search = EditText(this).apply {
            hint = Lang.tr("Cari pengaturan, misalnya adzan")
            setText(settingsQuery)
            setSelection(text.length)
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = roundedBg(cardColor, 16f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            minHeight = dp(52)
            isSingleLine = true
            contentDescription = Lang.tr("Cari pengaturan")
        }
        col.addView(search)
        col.addView(spacer(14))
        val listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(listBox)

        val voiceName = MuadzinVoices.ALL.firstOrNull { it.id == settings.voiceId }
            ?.displayName ?: "Berkas saya"
        data class GroupRow(
            val group: SettingsGroup, val iconRes: Int, val title: String,
            val desc: String, val value: String, val keywords: String
        )
        val rows = listOf(
            GroupRow(
                SettingsGroup.ADHAN, R.drawable.ic_bell, "Adzan dan pengingat",
                "Muadzin, pengingat, iqamah, izin",
                if (settings.masterEnabled) "Aktif" else "Mati",
                "adzan muadzin suara pengingat iqamah izin uji bunyi getar poco xiaomi baterai"
            ),
            GroupRow(
                SettingsGroup.LOCATION, R.drawable.ic_map_pin, "Lokasi dan jadwal",
                "Tempat dan cara hitung jadwal",
                locationName,
                "lokasi tempat kota gps jadwal metode hitung kemenag mazhab ashar ihtiyath sudut"
            ),
            GroupRow(
                SettingsGroup.APPEARANCE, R.drawable.ic_moon, "Tampilan dan bahasa",
                "Tema, huruf, animasi, bahasa, qari murottal",
                personal.themeMode.label,
                "tampilan tema gelap terang huruf besar bahasa inggris animasi halus gerakan widget layar utama qari murottal jiharkah suara bacaan"
            ),
            GroupRow(
                SettingsGroup.DATA, R.drawable.ic_shield, "Data dan cadangan",
                "Simpan dan pulihkan data ibadahmu",
                "Di HP ini",
                "data cadangan simpan pulihkan ekspor impor kata sandi pindah hp"
            ),
            GroupRow(
                SettingsGroup.HELP, R.drawable.ic_help, "Bantuan dan tentang",
                "Panduan, tentang aplikasi, kontak pengembang",
                "v${appVersionName()}",
                "bantuan panduan tentang izin versi sumber kredit masalah " +
                    "pengembang kontak kolaborasi kritik saran email " +
                    "instagram github ustadz silaturahmi donasi patriot"
            )
        )
        fun render() {
            listBox.removeAllViews()
            val q = settingsQuery.trim().lowercase()
            val shown = rows.filter {
                q.isEmpty() || it.title.lowercase().contains(q) ||
                    it.desc.lowercase().contains(q) || it.keywords.contains(q)
            }
            if (shown.isEmpty()) {
                listBox.addView(text(
                    "Tidak ketemu. Coba kata lain, misalnya adzan atau tema.",
                    13f, muted
                ))
            }
            for (row in shown) {
                listBox.addView(settingsGroupRow(row.iconRes, row.title, row.desc, row.value) {
                    pushHistory()
                    settingsGroup = row.group
                    showScreen(Screen.SETTINGS)
                })
                listBox.addView(spacer(10))
            }
            // Suara muadzin terpilih, sekilas tanpa masuk sublayar.
            if (q.isEmpty()) {
                listBox.addView(text("Muadzin sekarang: $voiceName", 12f, muted))
            }
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                settingsQuery = s?.toString().orEmpty()
                render()
            }
        })
        render()
        return scroll
    }

    private fun settingsGroupRow(
        iconRes: Int, title: String, desc: String, value: String, onClick: () -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 20f)
            setPadding(dp(14), dp(14), dp(12), dp(14))
            minimumHeight = dp(72)
            isClickable = true
            contentDescription = Lang.tr(title)
            setOnClickListener { onClick() }
        }
        row.addView(
            iconCircle(iconRes, 48, 24, themed("#EAF4F2"), teal),
            LinearLayout.LayoutParams(dp(48), dp(48))
        )
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        texts.addView(text(title, 15.5f, ink, bold = true))
        texts.addView(text(desc, 12.5f, muted))
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val valueText = text(value, 12.5f, teal, bold = true).apply {
            gravity = Gravity.END
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        row.addView(valueText, LinearLayout.LayoutParams(dp(66), ViewGroup.LayoutParams.WRAP_CONTENT))
        row.addView(
            icon(R.drawable.ic_chevron_right, 20, muted, null),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        return row
    }

    private fun settingsGroupHeader(group: SettingsGroup): View {
        val (title, desc) = when (group) {
            SettingsGroup.ADHAN -> "Adzan dan pengingat" to
                "Atur bunyi adzan, pengingat, dan iqamah"
            SettingsGroup.LOCATION -> "Lokasi dan jadwal" to
                "Tempat dan cara hitung jadwal"
            SettingsGroup.APPEARANCE -> "Tampilan dan bahasa" to
                "Tema, huruf, bahasa, dan qari murottal"
            SettingsGroup.DATA -> "Data dan cadangan" to
                "Simpan dan pulihkan data ibadahmu"
            SettingsGroup.HELP -> "Bantuan dan tentang" to
                "Panduan dan tentang Qiblatku"
        }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardColor, 16f)
            setPadding(dp(10), dp(10), dp(14), dp(10))
            minimumHeight = dp(48)
            isClickable = true
            contentDescription = Lang.tr("Kembali ke Pengaturan")
            setOnClickListener {
                if (!goBack()) {
                    settingsGroup = null
                    showScreen(Screen.SETTINGS, recordHistory = false)
                }
            }
        }
        back.addView(
            icon(R.drawable.ic_chevron_left, 20, teal, null),
            LinearLayout.LayoutParams(dp(20), dp(20))
        )
        back.addView(text("Pengaturan", 14f, teal, bold = true))
        top.addView(back)
        box.addView(top)
        box.addView(spacer(12))
        box.addView(text(title, 22f, ink, bold = true))
        box.addView(text(desc, 13f, muted))
        return box
    }

    private fun buildSettings(): View {
        val group = settingsGroup
        if (group == null) return buildSettingsHub()
        val (scroll, col) = scrollColumn()
        val settings = AdhanSettings(this)

        col.addView(settingsGroupHeader(group))
        col.addView(spacer(14))

        if (group == SettingsGroup.ADHAN) {
        // --- Saklar utama + per sholat ---
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(10))
        }
        card.addView(sectionHeader(R.drawable.ic_bell, "Adzan otomatis"))
        card.addView(spacer(4))
        card.addView(
            text(
                "Adzan berbunyi sendiri saat waktu sholat tiba, " +
                    "meskipun aplikasi ditutup.",
                12f, muted
            )
        )
        card.addView(spacer(6))
        card.addView(switchRow("Aktifkan adzan otomatis", settings.masterEnabled) { on ->
            settings.masterEnabled = on
            AdhanScheduler.scheduleAll(this)
            toast(if (on) "Adzan otomatis aktif" else "Adzan otomatis mati")
            showScreen(Screen.SETTINGS)
        })
        for (idx in obligatoryIdx) {
            card.addView(switchRow("Adzan ${prayerNames[idx]}", settings.isPrayerEnabled(idx)) { on ->
                settings.setPrayerEnabled(idx, on)
                AdhanScheduler.scheduleAll(this)
            })
        }
        col.addView(card)
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.ADHAN) {
        // --- Pengingat sebelum adzan & iqamah (v0.2) ---
        val reminderCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        reminderCard.addView(sectionHeader(R.drawable.ic_bell_ring, "Pengingat & iqamah"))
        reminderCard.addView(spacer(4))
        reminderCard.addView(
            text(
                "Pengingat ringan sebelum adzan dan jeda iqamah setelah " +
                    "adzan, diatur per sholat. Terpisah dari saklar adzan " +
                    "di atas. Ketuk angka untuk mengubah.",
                12f, muted
            )
        )
        reminderCard.addView(spacer(8))
        // Kepala kolom: sejajar dengan dua tombol pilihan di tiap baris.
        val headRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        headRow.addView(
            text("Sholat", 12f, muted, bold = true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        headRow.addView(
            text("Sebelum", 12f, muted, bold = true).apply { gravity = Gravity.CENTER },
            LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        headRow.addView(
            text("Iqamah", 12f, muted, bold = true).apply { gravity = Gravity.CENTER },
            LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        reminderCard.addView(headRow)
        reminderCard.addView(spacer(4))
        for (idx in obligatoryIdx) {
            reminderCard.addView(reminderRow(idx, settings))
        }
        reminderCard.addView(spacer(4))
        reminderCard.addView(
            switchRow("Getar pengingat & iqamah", settings.reminderVibrate) { on ->
                settings.reminderVibrate = on
            }
        )
        reminderCard.addView(spacer(8))
        val testRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val testReminderBtn = compactActionButton(
            "Uji pengingat", R.drawable.ic_bell_ring
        ) {
            ensureNotificationPermission()
            AdhanScheduler.scheduleTestReminder(this@MainActivity)
            toast("Pengingat uji muncul 15 detik lagi")
        }
        val testIqamahBtn = compactActionButton(
            "Uji iqamah", R.drawable.ic_timer
        ) {
            ensureNotificationPermission()
            AdhanScheduler.scheduleTestIqamah(this@MainActivity)
            toast("Hitung mundur iqamah uji 1 menit dimulai")
        }
        val lpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lpLeft.setMargins(0, 0, dp(4), 0)
        val lpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lpRight.setMargins(dp(4), 0, 0, 0)
        testRow.addView(testReminderBtn, lpLeft)
        testRow.addView(testIqamahBtn, lpRight)
        reminderCard.addView(testRow)
        col.addView(reminderCard)
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.LOCATION) {
        // --- Metode perhitungan (v0.5) ---
        col.addView(buildMethodCard())
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.LOCATION) {
        // --- Lokasi tersimpan (v0.5) ---
        col.addView(buildLocationCard())
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.APPEARANCE) {
        // --- Tampilan: tema & ukuran huruf (v0.5) ---
        col.addView(buildAppearanceCard())
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.APPEARANCE) {
        // --- Qari murottal (v2.1.4) ---
        val qariCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(8))
        }
        qariCard.addView(sectionHeader(R.drawable.ic_headphones, "Qari murottal"))
        qariCard.addView(spacer(4))
        qariCard.addView(text(
            "Suara bacaan Al-Qur'an yang diputar. Pilihan ini " +
                "juga ada di panel murottal saat membaca surah.",
            12f, muted
        ))
        qariCard.addView(spacer(10))
        qariCard.addView(reciterChoiceCards { showScreen(Screen.SETTINGS) })
        col.addView(qariCard)
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.DATA) {
        // --- Cadangan & pulihkan data (v0.5) ---
        col.addView(buildBackupCard())
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.ADHAN) {
        // --- Pilihan muadzin ---
        col.addView(sectionHeader(R.drawable.ic_mic, "Suara muadzin"))
        col.addView(spacer(8))
        for (voice in MuadzinVoices.ALL) {
            col.addView(voiceRow(voice, settings))
            col.addView(spacer(8))
        }
        // Berkas sendiri (bonus)
        val customSelected = settings.voiceId == AdhanSettings.VOICE_CUSTOM
        val customRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (customSelected) themed("#DFF3E4") else cardColor, 20f
            )
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        customRow.addView(iconCircle(
            R.drawable.ic_file_audio, 40, 20,
            themed("#EAF4F2"), teal
        ), LinearLayout.LayoutParams(dp(40), dp(40)))
        val customText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        customText.addView(text("Berkas saya", 15.5f, ink, bold = true))
        customText.addView(
            text(settings.customAudioName ?: "Pilih rekaman adzan dari HP kamu", 12f, muted)
                .apply {
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                }
        )
        customRow.addView(
            customText,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        if (customSelected) {
            customRow.addView(
                icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
            customRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        }
        customRow.addView(smallButton("Pilih") { pickCustomAudio() })
        col.addView(customRow)
        col.addView(spacer(8))
        col.addView(
            text(
                "Pilih suara adzan yang kamu suka, atau pakai berkas suara dari HP.",
                12f, muted
            )
        )
        col.addView(spacer(16))

        }
        if (group == SettingsGroup.ADHAN) {
        // --- Uji & izin ---
        val permCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        permCard.addView(sectionHeader(R.drawable.ic_flask, "Uji & izin"))
        permCard.addView(spacer(4))
        permCard.addView(
            text(
                "Tekan tombol uji, lalu tutup aplikasi. Adzan harus " +
                    "berbunyi sendiri sekitar 1 menit kemudian.",
                12f, muted
            )
        )
        permCard.addView(spacer(10))
        permCard.addView(actionButton(
            "Uji adzan 1 menit lagi", R.drawable.ic_timer, tealBg, Color.WHITE
        ) {
            ensureNotificationPermission()
            AdhanScheduler.scheduleTest(this@MainActivity)
            toast("Adzan uji dijadwalkan 1 menit lagi — silakan tutup aplikasi")
        })
        permCard.addView(spacer(12))
        for (row in permissionRows()) permCard.addView(row)
        permCard.addView(spacer(10))
        permCard.addView(actionButton(
            "Izinkan notifikasi", R.drawable.ic_bell, cardColor, teal
        ) { ensureNotificationPermission() })
        permCard.addView(spacer(8))
        permCard.addView(actionButton(
            "Izinkan alarm tepat waktu", R.drawable.ic_alarm, cardColor, teal
        ) { openExactAlarmSettings() })
        permCard.addView(spacer(8))
        permCard.addView(actionButton(
            "Bebaskan dari hemat baterai", R.drawable.ic_battery, cardColor, teal
        ) { openBatterySettings() })
        permCard.addView(spacer(10))
        permCard.addView(
            text(
                "Bila aplikasi dihentikan paksa dari pengaturan HP, atau " +
                    "HP mati, adzan tidak bisa berbunyi sampai aplikasi " +
                    "dibuka lagi.",
                12f, muted
            )
        )
        col.addView(permCard)
        col.addView(spacer(14))

        }
        if (group == SettingsGroup.APPEARANCE) {
        // --- Widget layar utama (v0.4: tombol tambah langsung) ---
        val widgetCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        widgetCard.addView(sectionHeader(R.drawable.ic_home, "Widget layar utama"))
        widgetCard.addView(spacer(4))
        widgetCard.addView(
            text(
                "Widget berilustrasi pagi/siang/sore/malam dengan jadwal " +
                    "sholat berikutnya. Ketuk tombol di bawah untuk " +
                    "menambahkannya, atau tekan lama layar utama HP, " +
                    "pilih Widget, lalu cari Qiblatku.",
                12f, muted
            )
        )
        widgetCard.addView(spacer(10))
        val widgetBtnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val addSmallBtn = compactActionButton("Widget Kecil", R.drawable.ic_plus) {
            requestPinWidget(PrayerWidgetSmall::class.java, "Qiblatku Kecil")
        }
        val addMediumBtn = compactActionButton("Widget Jadwal", R.drawable.ic_plus) {
            requestPinWidget(PrayerWidgetMedium::class.java, "Qiblatku Jadwal")
        }
        val wlpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        wlpLeft.setMargins(0, 0, dp(4), 0)
        val wlpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        wlpRight.setMargins(dp(4), 0, 0, 0)
        widgetBtnRow.addView(addSmallBtn, wlpLeft)
        widgetBtnRow.addView(addMediumBtn, wlpRight)
        widgetCard.addView(widgetBtnRow)
        col.addView(widgetCard)
        col.addView(spacer(14))

        }
        if (group == SettingsGroup.HELP) {
        col.addView(actionButton(
            "Tentang pengembang", R.drawable.ic_developer,
            tealBg, Color.WHITE
        ) { showScreen(Screen.DEVELOPER) })
        col.addView(spacer(8))
        col.addView(actionButton(
            "Bantuan & tentang", R.drawable.ic_help, cardColor, ink
        ) { showScreen(Screen.HELP) })
        col.addView(spacer(8))
        col.addView(actionButton(
            "Sumber & terima kasih", R.drawable.ic_info, cardColor, ink
        ) { showCreditsDialog() })
        }
        return scroll
    }


    // =====================================================================
    // Personalisasi (v0.5): metode, lokasi, tampilan, cadangan
    // =====================================================================

    /** Jadwal/alarm/widget dihitung ulang setelah pengaturan berubah. */
    private fun refreshAfterCalcChange(message: String) {
        AdhanScheduler.scheduleAll(this)
        PrayerWidgets.updateAll(this)
        toast(message)
        showScreen(Screen.SETTINGS)
    }

    /** Kartu pilihan metode perhitungan, mazhab Ashar, dan ihtiyath. */
    private fun buildMethodCard(): View {
        val personal = PersonalizationSettings(this)
        val cardView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        cardView.addView(sectionHeader(R.drawable.ic_clock, "Metode perhitungan"))
        cardView.addView(spacer(4))
        cardView.addView(text(
            "Metode aktif: ${personal.methodLabel(RamadanSettings(this).isActive())}. Perubahan langsung " +
                "menghitung ulang jadwal, alarm, dan widget.",
            12f, muted
        ))
        cardView.addView(spacer(8))
        for (method in CalcLogic.METHODS) {
            val selected = personal.methodId == method.id
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(52)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                background = roundedBg(
                    if (selected) themed("#DFF3E4") else themed("#EAF4F2"), 16f
                )
                contentDescription = Lang.tr("Metode ${method.label}")
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (method.id == "kustom") {
                        showCustomAnglesDialog()
                    } else if (!selected) {
                        personal.methodId = method.id
                        refreshAfterCalcChange("Metode ${method.label} dipakai")
                    }
                }
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            texts.addView(text(method.label, 15f, ink, bold = true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            texts.addView(text(
                if (method.id == "kustom") {
                    "Subuh ${trimAngle(personal.customFajrAngle.toDouble())}°, " +
                        "Isya ${trimAngle(personal.customIshaAngle.toDouble())}° — ketuk untuk mengubah"
                } else {
                    method.detail
                },
                11.5f, muted
            ).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            })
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
            cardView.addView(row)
            cardView.addView(spacer(6))
        }
        cardView.addView(text(
            "Catatan: Isya Makkah adalah Maghrib + 90 menit. Pada bulan " +
                "Ramadhan sebagian kalender memakai +120 menit; mode " +
                "Ramadhan menyusul di versi berikutnya.",
            11.5f, muted
        ))
        cardView.addView(spacer(10))
        cardView.addView(text("Mazhab Ashar", 13f, muted, bold = true))
        cardView.addView(spacer(6))
        cardView.addView(segmentedRow(
            listOf("Syafi'i (faktor 1)", "Hanafi (faktor 2)"),
            if (personal.asrFactor == 2) 1 else 0
        ) { index ->
            personal.asrFactor = if (index == 1) 2 else 1
            refreshAfterCalcChange(
                if (index == 1) "Ashar Hanafi dipakai" else "Ashar Syafi'i dipakai"
            )
        })
        cardView.addView(spacer(12))
        cardView.addView(text(
            "Penyesuaian ihtiyath per sholat (menit, menimpa bawaan metode)",
            13f, muted, bold = true
        ))
        cardView.addView(spacer(4))
        val method = CalcLogic.methodById(personal.methodId)
        for (idx in 0..5) {
            val override = personal.ihtiyathOverride(idx)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(48)
            }
            row.addView(
                text(prayerNames[idx], 15f, ink),
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            val label = if (override == null) {
                "Bawaan (${signedMinutes(method.defaultIhtiyath[idx])})"
            } else {
                signedMinutes(override) + " mnt"
            }
            row.addView(
                choiceChip(label, "Ihtiyath ${prayerNames[idx]}") {
                    showIhtiyathDialog(idx)
                },
                LinearLayout.LayoutParams(dp(132), dp(44))
            )
            cardView.addView(row)
        }
        return cardView
    }

    private fun trimAngle(value: Double): String =
        if (value == value.toInt().toDouble()) value.toInt().toString()
        else String.format(Locale.US, "%.1f", value)

    private fun signedMinutes(value: Int): String =
        if (value > 0) "+$value" else value.toString()

    /** Baris pilihan sama lebar (segmented) untuk tema/mazhab/ukuran huruf. */
    private fun segmentedRow(
        labels: List<String>, selectedIndex: Int,
        labelSize: Float = 13f,
        onSelect: (Int) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(themed("#F1E4C8"), 22f)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        for ((index, label) in labels.withIndex()) {
            val selected = index == selectedIndex
            val cell = TextView(this).apply {
                text = Lang.tr(label)
                textSize = labelSize
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(if (selected) ink else muted)
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                if (selected) background = roundedBg(cardColor, 18f)
                contentDescription = label
                isClickable = true
                isFocusable = true
                setPadding(dp(4), dp(10), dp(4), dp(10))
                setOnClickListener { if (!selected) onSelect(index) }
            }
            row.addView(
                cell,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
        }
        return row
    }

    /** Dialog sudut kustom Subuh/Isya dengan validasi batas wajar. */
    private fun showCustomAnglesDialog() {
        val personal = PersonalizationSettings(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        fun angleInput(hint: String, value: Double): EditText = EditText(this).apply {
            this.hint = hint
            setText(trimAngle(value))
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val fajrInput = angleInput("Sudut Subuh (10-25)", personal.customFajrAngle.toDouble())
        val ishaInput = angleInput("Sudut Isya (10-25)", personal.customIshaAngle.toDouble())
        layout.addView(text("Sudut matahari di bawah ufuk, dalam derajat.", 12f, muted))
        layout.addView(fajrInput)
        layout.addView(ishaInput)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Sudut kustom"))
            .setView(layout)
            .setPositiveButton(Lang.tr("Pakai")) { _, _ ->
                val fajr = fajrInput.text.toString().replace(',', '.').toDoubleOrNull()
                val isha = ishaInput.text.toString().replace(',', '.').toDoubleOrNull()
                if (fajr == null || isha == null ||
                    !CalcLogic.validateAngle(fajr) ||
                    !CalcLogic.validateAngle(isha)
                ) {
                    toast("Sudut harus antara 10 dan 25 derajat")
                } else {
                    personal.customFajrAngle = fajr.toFloat()
                    personal.customIshaAngle = isha.toFloat()
                    personal.methodId = "kustom"
                    refreshAfterCalcChange("Metode kustom dipakai")
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Dialog penyesuaian ihtiyath satu sholat. */
    private fun showIhtiyathDialog(idx: Int) {
        val personal = PersonalizationSettings(this)
        val method = CalcLogic.methodById(personal.methodId)
        val choices = listOf<Int?>(null, -10, -5, -2, 0, 2, 5, 10)
        val labels = choices.map { choice ->
            if (choice == null) {
                "Bawaan metode (${signedMinutes(method.defaultIhtiyath[idx])} menit)"
            } else {
                "${signedMinutes(choice)} menit"
            }
        }.toTypedArray()
        val current = personal.ihtiyathOverride(idx)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Ihtiyath ${prayerNames[idx]}"))
            .setSingleChoiceItems(labels, choices.indexOf(current)) { dialog, which ->
                dialog.dismiss()
                personal.setIhtiyathOverride(idx, choices[which])
                refreshAfterCalcChange("Ihtiyath ${prayerNames[idx]} disimpan")
            }
            .setNeutralButton(Lang.tr("Nilai lain...")) { _, _ ->
                showIhtiyathCustomDialog(idx)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun showIhtiyathCustomDialog(idx: Int) {
        val personal = PersonalizationSettings(this)
        val input = EditText(this).apply {
            hint = "Menit (-30 sampai 30)"
            setText((personal.ihtiyathOverride(idx) ?: 0).toString())
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_SIGNED
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(input)
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Ihtiyath ${prayerNames[idx]}"))
            .setView(layout)
            .setPositiveButton(Lang.tr("Simpan")) { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value == null || !CalcLogic.validateIhtiyath(value)) {
                    toast("Ihtiyath harus antara -30 dan 30 menit")
                } else {
                    personal.setIhtiyathOverride(idx, value)
                    refreshAfterCalcChange("Ihtiyath ${prayerNames[idx]} disimpan")
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Kartu ringkasan lokasi aktif + tombol daftar lokasi tersimpan. */
    private fun buildLocationCard(): View {
        val cardView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        cardView.addView(sectionHeader(R.drawable.ic_map_pin, "Lokasi tersimpan"))
        cardView.addView(spacer(4))
        val count = try {
            store().savedLocations().size
        } catch (_: Exception) {
            1
        }
        cardView.addView(text(
            "Aktif: ${locationTitle()} • $count lokasi tersimpan. " +
                "Lokasi diperbarui otomatis saat aplikasi dibuka; " +
                "daerah yang sama dalam kira-kira 20 km memakai " +
                "simpanan yang sudah ada, jadi daftar tidak menumpuk. " +
                "Jadwal, adzan, dan widget mengikuti lokasi aktif.",
            12f, muted
        ))
        cardView.addView(spacer(10))
        cardView.addView(actionButton(
            "Kelola lokasi tersimpan", R.drawable.ic_map_pin, tealBg, Color.WHITE
        ) { showLocationDialog() })
        return cardView
    }

    /** Kartu tema terang/gelap/sistem dan ukuran huruf aplikasi. */
    private fun buildAppearanceCard(): View {
        val personal = PersonalizationSettings(this)
        val cardView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        cardView.addView(sectionHeader(R.drawable.ic_moon, "Tampilan"))
        cardView.addView(spacer(4))
        cardView.addView(text(
            "Tema berlaku di semua layar; ilustrasi kartu dan widget " +
                "tetap tampil. Ukuran huruf mengalikan ukuran huruf sistem.",
            12f, muted
        ))
        cardView.addView(spacer(10))
        cardView.addView(text("Tema", 13f, muted, bold = true))
        cardView.addView(spacer(6))
        val modes = listOf(ThemeMode.TERANG, ThemeMode.GELAP, ThemeMode.SISTEM)
        cardView.addView(segmentedRow(
            modes.map { it.label },
            modes.indexOf(personal.themeMode)
        ) { index ->
            personal.themeMode = modes[index]
            toast("Tema ${modes[index].label} dipakai")
            recreate()
        })
        cardView.addView(spacer(12))
        cardView.addView(text("Ukuran huruf aplikasi", 13f, muted, bold = true))
        cardView.addView(spacer(6))
        val scales = listOf(0.9f, 1.0f, 1.15f, 1.3f)
        val scaleLabels = listOf("90%", "100%", "115%", "130%")
        val currentScale = scales.minByOrNull {
            kotlin.math.abs(it - personal.fontScale)
        } ?: 1.0f
        cardView.addView(segmentedRow(
            scaleLabels, scales.indexOf(currentScale)
        ) { index ->
            personal.fontScale = scales[index]
            toast("Ukuran huruf ${scaleLabels[index]} dipakai")
            recreate()
        })
        cardView.addView(spacer(6))
        cardView.addView(switchRow(
            "Animasi halus", personal.smoothAnimations
        ) { on ->
            personal.smoothAnimations = on
            toast(
                if (on) "Animasi halus menyala"
                else "Animasi halus mati"
            )
            showScreen(Screen.SETTINGS)
        })
        cardView.addView(text(
            "Gerakan lembut di Beranda, kompas, Al-Qur'an, dan " +
                "halaman lain. Matikan bila ingin tampilan diam. " +
                "Animasi juga berhenti sendiri saat hemat baterai " +
                "menyala.",
            12f, muted
        ))
        cardView.addView(spacer(12))
        cardView.addView(text("Bahasa aplikasi", 13f, muted, bold = true))
        cardView.addView(spacer(4))
        cardView.addView(text(
            "Pilih bahasa tampilan aplikasi. " +
                "Terjemahan ayat dan arti do'a tetap Bahasa Indonesia.",
            12f, muted
        ))
        cardView.addView(spacer(6))
        cardView.addView(segmentedRow(
            listOf("Bahasa Indonesia", "English"),
            if (Lang.english) 1 else 0
        ) { index ->
            Lang.setEnglish(this, index == 1)
            PrayerWidgets.updateAll(this)
            recreate()
        })
        return cardView
    }

    /** Kartu ekspor/impor cadangan data lokal. */
    private fun buildBackupCard(): View {
        val cardView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        cardView.addView(sectionHeader(R.drawable.ic_shield, "Cadangan data"))
        cardView.addView(spacer(4))
        cardView.addView(text(
            "Satu berkas cadangan berisi pengaturan, lokasi tersimpan, " +
                "tracker, catatan, favorit, riwayat dzikir, dan penanda " +
                "Al-Qur'an. Berkas hanya disimpan/dibagikan olehmu; " +
                "aplikasi tidak mengunggah apa pun.",
            12f, muted
        ))
        cardView.addView(spacer(10))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val exportBtn = compactActionButton("Ekspor", R.drawable.ic_share) {
            exportBackupToDocument()
        }
        val importBtn = compactActionButton("Impor", R.drawable.ic_plus) {
            importBackupFromDocument()
        }
        val lpLeft = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpLeft.setMargins(0, 0, dp(4), 0)
        val lpRight = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpRight.setMargins(dp(4), 0, 0, 0)
        row.addView(exportBtn, lpLeft)
        row.addView(importBtn, lpRight)
        cardView.addView(row)
        cardView.addView(spacer(8))
        cardView.addView(actionButton(
            "Bagikan berkas cadangan", R.drawable.ic_share, cardColor, teal
        ) { shareBackupFile() })
        cardView.addView(spacer(14))
        cardView.addView(text("Cadangan terenkripsi", 13f, muted, bold = true))
        cardView.addView(spacer(4))
        cardView.addView(text(
            "Cadangan dikunci kata sandi pilihanmu, lalu kamu simpan " +
                "sendiri di tempat pilihanmu, misalnya penyimpanan " +
                "pribadimu. Tanpa akun dan tanpa unggahan otomatis. " +
                "Kata sandi tidak dapat dipulihkan bila lupa.",
            12f, muted
        ))
        cardView.addView(spacer(10))
        val encRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val encExport = compactActionButton(
            "Ekspor terkunci", R.drawable.ic_shield
        ) { promptNewBackupPassword(share = false) }
        val encShare = compactActionButton(
            "Bagikan terkunci", R.drawable.ic_share
        ) { promptNewBackupPassword(share = true) }
        val lpL = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpL.setMargins(0, 0, dp(4), 0)
        val lpR = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpR.setMargins(dp(4), 0, 0, 0)
        encRow.addView(encExport, lpL)
        encRow.addView(encShare, lpR)
        cardView.addView(encRow)
        return cardView
    }

    private var pendingBackupPassword: CharArray? = null

    private fun passwordField(hint: String): EditText = EditText(this).apply {
        this.hint = Lang.tr(hint)
        inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        setTextColor(ink)
        setHintTextColor(muted)
        textSize = 15f
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = roundedBg(themed("#F1E4C8"), 14f)
    }

    /** Minta kata sandi baru (dua kali) untuk cadangan terenkripsi. */
    private fun promptNewBackupPassword(share: Boolean) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        box.addView(text(
            "Buat kata sandi minimal 6 karakter. Kata sandi ini " +
                "tidak dapat dipulihkan bila lupa, jadi simpan baik-baik.",
            13f, muted
        ))
        box.addView(spacer(10))
        val first = passwordField("Kata sandi baru")
        val second = passwordField("Ulangi kata sandi")
        box.addView(first)
        box.addView(spacer(8))
        box.addView(second)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Cadangan terenkripsi"))
            .setView(box)
            .setPositiveButton(Lang.tr("Lanjut")) { _, _ ->
                val a = first.text.toString()
                val b = second.text.toString()
                when {
                    a.length < EncryptedBackup.MIN_PASSWORD_LENGTH ->
                        toast("Kata sandi minimal 6 karakter.")
                    a != b -> toast("Kata sandi tidak sama. Coba lagi.")
                    share -> shareEncryptedBackup(a.toCharArray())
                    else -> {
                        pendingBackupPassword = a.toCharArray()
                        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
                            .apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TITLE,
                                    "qiblatku-cadangan-terenkripsi.txt"
                                )
                            }
                        try {
                            startActivityForResult(
                                intent, REQ_BACKUP_EXPORT_ENCRYPTED
                            )
                        } catch (_: Exception) {
                            pendingBackupPassword?.fill('\u0000')
                            pendingBackupPassword = null
                            toast("Tidak ada aplikasi pemilih berkas")
                        }
                    }
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun shareEncryptedBackup(password: CharArray) {
        try {
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "qiblatku-cadangan-terenkripsi.txt")
            file.writeText(
                EncryptedBackup.encrypt(
                    BackupLogic.encode(collectBackup()), password
                )
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, ShareProvider.uriFor(file.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(
                Intent.createChooser(
                    intent, Lang.tr("Bagikan cadangan Qiblatku")
                )
            )
        } catch (_: Exception) {
            toast("Gagal membuat berkas cadangan")
        } finally {
            password.fill('\u0000')
        }
    }

    /** Minta kata sandi untuk membuka cadangan terenkripsi. */
    private fun promptBackupPassword(encryptedText: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        box.addView(text(
            "Berkas ini terkunci. Masukkan kata sandi yang kamu " +
                "buat saat mengekspor cadangan ini.",
            13f, muted
        ))
        box.addView(spacer(10))
        val field = passwordField("Kata sandi cadangan")
        box.addView(field)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Cadangan terenkripsi"))
            .setView(box)
            .setPositiveButton(Lang.tr("Buka")) { _, _ ->
                val password = field.text.toString().toCharArray()
                try {
                    val plain = EncryptedBackup.decrypt(
                        encryptedText, password
                    )
                    confirmBackupRestore(BackupLogic.decode(plain))
                } catch (e: IllegalArgumentException) {
                    toast(
                        e.message
                            ?: "Cadangan tidak dapat dibuka. Kata sandi " +
                                "mungkin salah atau berkas rusak."
                    )
                } finally {
                    password.fill('\u0000')
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Kumpulkan seluruh data lokal menjadi satu cadangan. */
    private fun collectBackup(): BackupData {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        val prefMap = linkedMapOf<String, Any>()
        for ((key, value) in prefs.all) {
            if (value != null) prefMap[key] = value
        }
        return BackupData(
            version = BackupLogic.VERSION,
            exportedAtMillis = System.currentTimeMillis(),
            prefs = prefMap,
            tables = store().exportTables()
        )
    }

    private fun exportBackupToDocument() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "qiblatku-cadangan.json")
        }
        try {
            startActivityForResult(intent, REQ_BACKUP_EXPORT)
        } catch (_: Exception) {
            toast("Tidak ada aplikasi pemilih berkas")
        }
    }

    private fun shareBackupFile() {
        try {
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "qiblatku-cadangan.json")
            file.writeText(BackupLogic.encode(collectBackup()))
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, ShareProvider.uriFor(file.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Bagikan cadangan Qiblatku"))
        } catch (_: Exception) {
            toast("Gagal membuat berkas cadangan")
        }
    }

    private fun importBackupFromDocument() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        try {
            startActivityForResult(intent, REQ_BACKUP_IMPORT)
        } catch (_: Exception) {
            toast("Tidak ada aplikasi pemilih berkas")
        }
    }

    /**
     * Baca dan validasi berkas cadangan, tampilkan ringkasan, dan hanya
     * menimpa data setelah pengguna mengonfirmasi. Berkas rusak ditolak
     * tanpa mengubah data saat ini.
     */
    private fun handleBackupImport(uri: android.net.Uri) {
        val data = try {
            val text = contentResolver.openInputStream(uri)?.use { input ->
                val bytes = input.readBytes()
                if (bytes.size > 20 * 1024 * 1024) {
                    throw IllegalArgumentException("Berkas cadangan terlalu besar")
                }
                String(bytes, Charsets.UTF_8)
            } ?: throw IllegalArgumentException("Berkas tidak dapat dibaca")
            if (EncryptedBackup.isEncrypted(text)) {
                promptBackupPassword(text)
                return
            }
            BackupLogic.decode(text)
        } catch (e: IllegalArgumentException) {
            toast(e.message ?: "Berkas cadangan tidak valid")
            return
        } catch (_: Exception) {
            toast("Berkas cadangan tidak dapat dibaca")
            return
        }
        confirmBackupRestore(data)
    }

    private fun confirmBackupRestore(data: BackupData) {
        val summary = BackupLogic.summaryLines(data).joinToString("\n")
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Pulihkan cadangan ini?"))
            .setMessage(
                Lang.tr(
                    summary + "\n\nData saat ini akan diganti dengan isi " +
                        "cadangan. Tindakan ini tidak dapat dibatalkan."
                )
            )
            .setPositiveButton(Lang.tr("Pulihkan")) { _, _ -> applyBackup(data) }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Terapkan cadangan yang sudah divalidasi dan dikonfirmasi. */
    private fun applyBackup(data: BackupData) {
        try {
            // Database dulu dalam satu transaksi; bila gagal, pengaturan
            // lama belum berubah.
            store().importTables(data.tables)
            val editor = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit().clear()
            for ((key, value) in data.prefs) {
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(
                        key, value.map { it.toString() }.toSet()
                    )
                }
            }
            editor.apply()
            trackerStore = null
            loadLocation()
            ensureSavedLocationsMigrated()
            loadLocation()
            AdhanScheduler.scheduleAll(this)
            PrayerWidgets.updateAll(this)
            toast("Cadangan dipulihkan")
            // Tema/ukuran huruf dari cadangan diterapkan lewat pembuatan
            // ulang Activity.
            recreate()
        } catch (_: Exception) {
            toast("Gagal memulihkan cadangan; data lama tidak berubah")
        }
    }

    /** Satu baris pengingat/iqamah per sholat: nama + dua tombol pilihan sama lebar. */
    private fun reminderRow(idx: Int, settings: AdhanSettings): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(0, dp(4), 0, dp(4))
        }
        row.addView(
            text(prayerNames[idx], 15f, ink).apply { maxLines = 1 },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(choiceChip(
            minutesLabel(settings.reminderMinutes(idx)),
            "Pengingat sebelum adzan ${prayerNames[idx]}"
        ) {
            showMinutesDialog(
                "Pengingat sebelum ${prayerNames[idx]}",
                ScheduleLogic.REMINDER_CHOICES,
                settings.reminderMinutes(idx)
            ) { chosen ->
                settings.setReminderMinutes(idx, chosen)
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.SETTINGS)
            }
        }, LinearLayout.LayoutParams(dp(72), dp(44)))
        row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        row.addView(choiceChip(
            minutesLabel(settings.iqamahGap(idx)),
            "Jeda iqamah ${prayerNames[idx]}"
        ) {
            showMinutesDialog(
                "Jeda iqamah ${prayerNames[idx]}",
                ScheduleLogic.IQAMAH_CHOICES,
                settings.iqamahGap(idx)
            ) { chosen ->
                settings.setIqamahGap(idx, chosen)
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.SETTINGS)
            }
        }, LinearLayout.LayoutParams(dp(72), dp(44)))
        return row
    }

    private fun minutesLabel(minutes: Int): String =
        if (minutes <= 0) "Mati" else "$minutes mnt"

    /** Tombol pilihan kecil (chip) dengan target sentuh 44dp, label di tengah. */
    private fun choiceChip(label: String, description: String, onClick: () -> Unit): View =
        TextView(this).apply {
            text = Lang.tr(label)
            textSize = 13.5f
            setTextColor(teal)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(themed("#EAF4F2"), 14f)
            contentDescription = description
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

    private fun showMinutesDialog(
        title: String, choices: List<Int>, current: Int, onChosen: (Int) -> Unit
    ) {
        val labels = choices.map { minutesLabel(it) }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(title)
            .setSingleChoiceItems(labels, choices.indexOf(current)) { dialog, which ->
                dialog.dismiss()
                onChosen(choices[which])
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Tombol separuh lebar (uji pengingat/iqamah): padding ramping agar
     *  ikon + label muat di layar 320dp tanpa terpotong. */
    private fun compactActionButton(
        label: String, iconRes: Int, onClick: () -> Unit
    ): Button = Button(this).apply {
        text = Lang.tr(label)
        isAllCaps = false
        textSize = 13.5f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = roundedBg(tealBg, 16f)
        minHeight = dp(52)
        minimumHeight = dp(52)
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(8), dp(10), dp(8), dp(10))
        val drawable = getDrawable(iconRes)?.mutate()
        drawable?.setTint(Color.WHITE)
        drawable?.setBounds(0, 0, dp(18), dp(18))
        setCompoundDrawables(drawable, null, null, null)
        compoundDrawablePadding = dp(6)
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        setOnClickListener { onClick() }
    }

    private fun switchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
            setPadding(0, dp(4), 0, dp(4))
        }
        row.addView(
            text(label, 15f, ink).apply { setPadding(0, 0, dp(12), 0) },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(android.widget.Switch(this).apply {
            isChecked = checked
            contentDescription = label
            setOnCheckedChangeListener { _, on -> onChange(on) }
        })
        return row
    }

    private fun voiceRow(voice: MuadzinVoice, settings: AdhanSettings): View {
        val selected = settings.voiceId == voice.id
        val playing = previewVoiceId == voice.id
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (selected) themed("#DFF3E4") else cardColor, 20f
            )
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener {
                settings.voiceId = voice.id
                toast("Muadzin dipilih: ${voice.displayName}")
                showScreen(Screen.SETTINGS)
            }
        }
        row.addView(iconCircle(
            R.drawable.ic_mic, 40, 20,
            if (selected) themed("#BFE8CC") else themed("#EAF4F2"),
            if (selected) greenText else teal
        ), LinearLayout.LayoutParams(dp(40), dp(40)))
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        texts.addView(
            text("${voice.displayName} • ${voice.durationLabel}", 15.5f, ink, bold = true)
                .apply {
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                }
        )
        texts.addView(text(voice.detail, 12f, muted).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (selected) {
            row.addView(
                icon(R.drawable.ic_check, 20, greenText, "Terpilih"),
                LinearLayout.LayoutParams(dp(20), dp(20))
            )
            row.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        }
        val playBtn = FrameLayout(this).apply {
            background = roundedBg(
                if (playing) Color.parseColor("#B3261E") else tealBg, 14f
            )
            contentDescription = Lang.tr(if (playing) "Berhenti" else "Dengar ${voice.displayName}")
            isClickable = true
            setOnClickListener {
                if (playing) {
                    stopPreview()
                    showScreen(Screen.SETTINGS)
                } else {
                    playPreview(voice)
                }
            }
            addView(
                icon(
                    if (playing) R.drawable.ic_stop else R.drawable.ic_play,
                    20, Color.WHITE, contentDescription?.toString()
                ),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        row.addView(playBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        return row
    }

    private fun playPreview(voice: MuadzinVoice) {
        stopPreview()
        try {
            val mp = android.media.MediaPlayer()
            val afd = resources.openRawResourceFd(voice.rawResId)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnCompletionListener {
                stopPreview()
                if (screen == Screen.SETTINGS) showScreen(Screen.SETTINGS)
            }
            mp.prepare()
            mp.start()
            previewPlayer = mp
            previewVoiceId = voice.id
            showScreen(Screen.SETTINGS)
        } catch (_: Exception) {
            toast("Gagal memutar pratinjau")
        }
    }

    private fun pickCustomAudio() {
        val intent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        try {
            startActivityForResult(intent, REQ_CUSTOM_AUDIO)
        } catch (_: Exception) {
            toast("Tidak ada aplikasi pemilih berkas")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_BACKUP_EXPORT && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(
                        BackupLogic.encode(collectBackup())
                            .toByteArray(Charsets.UTF_8)
                    )
                } ?: throw IllegalStateException("stream kosong")
                toast("Cadangan disimpan")
            } catch (_: Exception) {
                toast("Gagal menyimpan cadangan")
            }
            return
        }
        if (requestCode == REQ_BACKUP_EXPORT_ENCRYPTED &&
            resultCode == RESULT_OK
        ) {
            val uri = data?.data
            val password = pendingBackupPassword
            pendingBackupPassword = null
            if (uri != null && password != null) {
                try {
                    contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(
                            EncryptedBackup.encrypt(
                                BackupLogic.encode(collectBackup()),
                                password
                            ).toByteArray(Charsets.UTF_8)
                        )
                    } ?: throw IllegalStateException("stream kosong")
                    toast("Cadangan terenkripsi disimpan")
                } catch (_: Exception) {
                    toast("Gagal menyimpan cadangan")
                } finally {
                    password.fill('\u0000')
                }
            }
            return
        }
        if (requestCode == REQ_BACKUP_IMPORT && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            handleBackupImport(uri)
            return
        }
        if (requestCode == REQ_CUSTOM_AUDIO && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val settings = AdhanSettings(this)
            settings.customAudioUri = uri.toString()
            settings.customAudioName = uri.lastPathSegment ?: "Berkas audio saya"
            settings.voiceId = AdhanSettings.VOICE_CUSTOM
            toast("Berkas adzan saya dipilih")
            showScreen(Screen.SETTINGS)
        }
    }


    private fun permissionRows(): List<View> {
        val green = themed("#2E9E5B")
        val red = themed("#D64545")
        val amber = themed("#D98E04")
        fun row(label: String, ok: Boolean?, status: String): View {
            val (iconRes, tint) = when (ok) {
                true -> R.drawable.ic_check to green
                false -> R.drawable.ic_close to red
                null -> R.drawable.ic_info to amber
            }
            val r = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(36)
                setPadding(0, dp(3), 0, dp(3))
            }
            r.addView(icon(iconRes, 18, tint, status),
                LinearLayout.LayoutParams(dp(18), dp(18)))
            r.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
            r.addView(
                text(label, 14f, ink),
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            r.addView(text(status, 13f, tint, bold = true).apply {
                gravity = Gravity.END
                setPadding(dp(8), 0, 0, 0)
            })
            return r
        }
        val notifOk: Boolean? = if (android.os.Build.VERSION.SDK_INT >= 33) {
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true
        val exactOk = AdhanScheduler.canScheduleExact(this)
        val batteryOk: Boolean? = try {
            val pm = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            pm.isIgnoringBatteryOptimizations(packageName)
        } catch (_: Exception) {
            null
        }
        return listOf(
            row("Notifikasi", notifOk, if (notifOk == true) "Diizinkan" else "Belum diizinkan"),
            row(
                "Alarm tepat waktu", exactOk,
                if (exactOk) "Tepat waktu" else "Belum — bisa terlambat"
            ),
            row(
                "Hemat baterai", if (batteryOk == true) true else null,
                when (batteryOk) {
                    true -> "Bebas pembatasan"
                    false -> "Masih dibatasi"
                    null -> "Tidak diketahui"
                }
            )
        )
    }

    private fun ensureNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
        }
    }

    private fun openExactAlarmSettings() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            try {
                startActivity(
                    android.content.Intent(
                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        android.net.Uri.parse("package:$packageName")
                    )
                )
                return
            } catch (_: Exception) {
            }
        }
        toast("Alarm tepat waktu sudah tersedia di perangkat ini")
    }

    private fun openBatterySettings() {
        try {
            startActivity(
                android.content.Intent(
                    android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    android.net.Uri.parse("package:$packageName")
                )
            )
        } catch (_: Exception) {
            try {
                startActivity(
                    android.content.Intent(
                        android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                    )
                )
            } catch (_: Exception) {
                toast("Buka Pengaturan HP > Baterai > Qiblatku > Tidak dibatasi")
            }
        }
    }

    // =====================================================================
    // Layar Belajar / Al-Qur'an (v0.4)
    //
    // Teks Arab: Tanzil Uthmani v1.1 (CC BY 3.0, verbatim, tanzil.net).
    // Terjemahan: Kementerian Agama RI via Tanzil (non-komersial).
    // Berkas aset dibaca apa adanya; teks ayat tidak diubah.
    // =====================================================================

    private var quranArabicCache: Map<Int, List<String>>? = null
    private var quranTranslationCache: Map<Int, List<String>>? = null

    private fun loadQuranAsset(fileName: String): Map<Int, List<String>> =
        try {
            assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
                QuranData.parseAyahLines(reader.lineSequence())
            }
        } catch (_: Exception) {
            emptyMap()
        }

    private fun quranArabic(): Map<Int, List<String>> =
        quranArabicCache ?: loadQuranAsset("quran_uthmani.txt")
            .also { quranArabicCache = it }

    private fun quranTranslation(): Map<Int, List<String>> =
        quranTranslationCache ?: loadQuranAsset("quran_id.txt")
            .also { quranTranslationCache = it }

    private fun quranArabicSize(): Float {
        val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        return prefs.getFloat("quran_arabic_size", 26f).coerceIn(20f, 40f)
    }

    private fun quranShowTranslation(): Boolean =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .getBoolean("quran_show_translation", true)

    private var arabicTypefaceCache: Typeface? = null

    /**
     * Font Arab Amiri Quran (OFL 1.1, dibundel di assets/fonts).
     * Koreksi v1.0.1: font serif bawaan perangkat merender harakat
     * dan tanda waqaf kecil-kecil/tidak konsisten sehingga terasa
     * "kurang tanda baca"; Amiri Quran dirancang untuk teks mushaf.
     */
    private fun arabicTypeface(): Typeface =
        arabicTypefaceCache ?: try {
            Typeface.createFromAsset(assets, "fonts/amiri_quran.ttf")
        } catch (_: Exception) {
            Typeface.create("serif", Typeface.NORMAL)
        }.also { arabicTypefaceCache = it }

    /** Teks Arab kanan-ke-kiri dengan harakat dan tanda waqaf utuh. */
    private fun arabicText(value: String, sizeSp: Float, color: Int = ink): TextView =
        TextView(this).apply {
            text = value
            textSize = sizeSp
            setTextColor(color)
            typeface = arabicTypeface()
            // Tulisan Arab selalu dari kanan (revisi v2.1.2):
            // arah kanan-ke-kiri dan rata kanan fisik, bukan
            // END yang bisa berbalik mengikuti bahasa HP.
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            textDirection = View.TEXT_DIRECTION_RTL
            gravity = Gravity.RIGHT
            // Ayat tampil utuh, tidak kepotong kotak (v2.1.1):
            // tanpa batas baris, tanpa titik-titik pemotong, tanpa
            // pemenggalan kata. Jarak baris kini lebih rapat
            // (v2.1.2, bawaan 1,45) agar tidak terlalu tinggi,
            // harakat dan waqaf tetap utuh berkat bantalan font.
            maxLines = Int.MAX_VALUE
            ellipsize = null
            breakStrategy = android.text.Layout.BREAK_STRATEGY_SIMPLE
            hyphenationFrequency =
                android.text.Layout.HYPHENATION_FREQUENCY_NONE
            setLineSpacing(0f, readingLineSpacing())
            includeFontPadding = true
            setPadding(0, dp(2), 0, dp(2))
        }

    // =====================================================================
    // Tema baca, warna tajwid, mode Pemula/Anak (v2.1)
    // Warna tajwid hanya tampilan; teks mushaf tidak diubah.
    // =====================================================================

    private fun readingPrefs() =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    private fun readingTheme(): ReadingTheme =
        ReadingThemes.byId(readingPrefs().getString("reading_theme", null))

    private fun readingLineSpacing(): Float =
        ReadingThemes.migrateLineSpacing(
            if (readingPrefs().contains("quran_line_spacing")) {
                readingPrefs().getFloat("quran_line_spacing", 0f)
            } else {
                null
            }
        )

    private fun quranLatinSize(): Float =
        readingPrefs().getFloat("quran_latin_size", 14.5f)
            .let { value ->
                ReadingThemes.LATIN_SIZES.minByOrNull {
                    kotlin.math.abs(it - value)
                } ?: 14.5f
            }

    private fun quranHighlightOn(): Boolean =
        readingPrefs().getBoolean("quran_tajwid_highlight", false)

    /** Saklar sorotan kata per kata saat murottal (v2.1.3). */
    private fun quranWordHighlightOn(): Boolean =
        readingPrefs().getBoolean("quran_word_highlight", true)

    private fun learnMode(): LearnMode =
        LearnMode.parse(readingPrefs().getString("belajar_mode", null))

    /** Warna tema baca yang sudah diselesaikan ke tema aplikasi. */
    private class ReadingColors(
        val bg: Int, val card: Int, val ink: Int,
        val muted: Int, val accent: Int, val dark: Boolean
    )

    private fun readingColors(): ReadingColors {
        val theme = readingTheme()
        if (theme.bgHex == null) {
            return ReadingColors(cream, cardColor, ink, muted, teal, isDark)
        }
        return ReadingColors(
            Color.parseColor(theme.bgHex),
            Color.parseColor(theme.cardHex),
            Color.parseColor(theme.inkHex),
            Color.parseColor(theme.mutedHex),
            Color.parseColor(theme.accentHex),
            theme.dark
        )
    }

    /**
     * Teks Arab dengan warna hukum tajwid per kata utuh (v2.1.1):
     * kalimat ayat tetap utuh menyambung, warna hanya membantu
     * melihat kata yang memuat hukumnya, bukan memecah huruf demi
     * huruf dan tanpa kotak. Ketuk kata berwarna untuk penjelasan
     * singkat dan tautan pelajaran terkait.
     */
    private fun highlightedArabicText(
        value: String, sizeSp: Float, baseColor: Int, darkBg: Boolean,
        surah: Int = 0, ayah: Int = 0
    ): TextView {
        val view = arabicText(value, sizeSp, baseColor)
        view.text = arabicSpannable(
            value, darkBg, surah, ayah, null, forceTajwid = true
        )
        view.movementMethod =
            android.text.method.LinkMovementMethod.getInstance()
        view.highlightColor = Color.TRANSPARENT
        return view
    }

    /**
     * Isi teks Arab satu ayat: warna tajwid per kata utuh bila
     * menyala, ditambah sorotan lembut pada kata yang sedang
     * dibaca murottal (v2.1.3) bila [activeWord] terisi.
     * Sorotan kata hanya warna latar lembut dan tinta tegas pada
     * kata utuh berbatas spasi; kalimat ayat tetap utuh
     * menyambung dari kanan, huruf tidak dipecah, dan tidak ada
     * kotak yang memotong ayat.
     */
    private fun arabicSpannable(
        value: String, darkBg: Boolean,
        surah: Int, ayah: Int, activeWord: IntRange?,
        forceTajwid: Boolean = false
    ): CharSequence {
        // Contoh tajwid selalu berwarna; layar baca mengikuti
        // saklar Warna tajwid pengguna.
        val tajwidOn = forceTajwid || quranHighlightOn()
        if (!tajwidOn && activeWord == null) return value
        val spannable = android.text.SpannableString(value)
        if (tajwidOn) {
            for (span in TajwidHighlight.wordSpans(value)) {
                val color = Color.parseColor(
                    if (darkBg) span.group.darkHex
                    else span.group.lightHex
                )
                spannable.setSpan(
                    android.text.style.ForegroundColorSpan(color),
                    span.start, span.end,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                val group = span.group
                val rules = span.rules
                val spanStart = span.start
                val spanEnd = span.end
                spannable.setSpan(
                    object : android.text.style.ClickableSpan() {
                        override fun onClick(widget: View) {
                            // Alert menyertakan potongan ayat yang
                            // ditekan, utuh menyambung dari kanan.
                            showTajwidRuleDialog(
                                group, rules.joinToString(", "),
                                ayahText = value,
                                wordStart = spanStart, wordEnd = spanEnd,
                                surah = surah, ayah = ayah
                            )
                        }

                        override fun updateDrawState(
                            ds: android.text.TextPaint
                        ) {
                            ds.isUnderlineText = false
                        }
                    },
                    span.start, span.end,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        if (activeWord != null && !activeWord.isEmpty()) {
            val colors = readingColors()
            val anak = readingTheme().id == "anak"
            val bg = when {
                colors.dark -> Color.parseColor("#14532D")
                anak -> Color.parseColor("#FFD9A8")
                else -> Color.parseColor("#FCE9A8")
            }
            val fg = if (colors.dark) {
                Color.parseColor("#EAF7EE")
            } else {
                Color.parseColor("#4A2F00")
            }
            spannable.setSpan(
                android.text.style.BackgroundColorSpan(bg),
                activeWord.first, activeWord.last + 1,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.setSpan(
                android.text.style.ForegroundColorSpan(fg),
                activeWord.first, activeWord.last + 1,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        return spannable
    }

    /** Rentang kata aktif murottal pada teks ayat ini, atau null. */
    private fun activeWordRange(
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
    private fun refreshWordHighlight() {
        if (screen != Screen.QURAN_READ) return
        val colors = readingColors()
        val arabicAyahs = quranArabic()[readingSurah].orEmpty()
        for ((ayah, view) in quranAyahTexts) {
            val value = QuranData.displayAyahText(
                readingSurah, ayah,
                arabicAyahs.getOrNull(ayah - 1).orEmpty()
            )
            if (value.isEmpty()) continue
            view.text = arabicSpannable(
                value, colors.dark, readingSurah, ayah,
                activeWordRange(readingSurah, ayah, value)
            )
            view.movementMethod =
                android.text.method.LinkMovementMethod.getInstance()
            view.highlightColor = Color.TRANSPARENT
        }
        quranBasmalahText?.let { view ->
            val range = activeWordRange(
                readingSurah, 0, QuranData.BASMALAH
            )
            view.text = arabicSpannable(
                QuranData.BASMALAH, true, readingSurah, 0, range
            )
        }
        followActiveWordLine()
    }

    /** Geser layar seperlunya agar baris kata aktif terlihat. */
    private fun followActiveWordLine() {
        if (!quranFollowAyah || !MurottalState.playing) return
        if (MurottalState.surah != readingSurah) return
        val ayah = MurottalState.ayah
        if (ayah < 1) return
        val view = quranAyahTexts[ayah] ?: return
        val card = quranAyahCards[ayah] ?: return
        val scroll = quranScrollView ?: return
        val value = QuranData.displayAyahText(
            readingSurah, ayah,
            quranArabic()[readingSurah]
                .orEmpty().getOrNull(ayah - 1).orEmpty()
        )
        val range = activeWordRange(readingSurah, ayah, value)
            ?: return
        val layout = view.layout ?: return
        val line = layout.getLineForOffset(range.first)
        val lineKey = "$readingSurah:$ayah:$line"
        if (lineKey == lastWordLineKey) return
        lastWordLineKey = lineKey
        val lineTop = card.top + view.top + layout.getLineTop(line)
        val lineBottom = card.top + view.top +
            layout.getLineBottom(line)
        val visibleTop = scroll.scrollY + dp(90)
        val visibleBottom = scroll.scrollY + scroll.height - dp(90)
        if (lineTop < visibleTop || lineBottom > visibleBottom) {
            quranProgrammaticScroll = true
            scroll.smoothScrollTo(
                0, (lineTop - dp(110)).coerceAtLeast(0)
            )
            scroll.postDelayed(
                { quranProgrammaticScroll = false }, 500
            )
        }
    }

    /**
     * Alert informasi tajwid (revisi v2.1.2): potongan ayat
     * yang ditekan tampil utuh menyambung dari kanan dengan
     * kata hukum berwarna, nama hukum bahasa awam, cara
     * membaca langkah demi langkah, contoh lain, tombol
     * dengar ayat ini tetap di tempat, dan tautan pelajaran.
     * Dari legenda, contoh ayat pelajaran terkait yang tampil.
     */
    private fun showTajwidRuleDialog(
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
                    tajwidLessonId = lesson.id
                    tajwidLessonPage = 0
                    showScreen(Screen.TAJWID_LESSON)
                }
            }
            .setNegativeButton(Lang.tr("Tutup"), null)
            .show()
    }

    /** Legenda warna tajwid: chip warna + nama, ketuk untuk penjelasan. */
    private fun tajwidLegendCard(colors: ReadingColors): View {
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

    /** Dialog Tema baca: tema, huruf Arab/latin, jarak baris. */
    private fun showReadingThemeDialog(after: () -> Unit) {
        val prefs = readingPrefs()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        lateinit var dialog: Dialog
        box.addView(text("Tema warna", 13f, muted, bold = true))
        box.addView(spacer(6))
        for (theme in ReadingThemes.ALL) {
            val selected = readingTheme().id == theme.id
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundedBg(
                    if (selected) themed("#DFF3E4") else cardColor, 16f
                )
                setPadding(dp(12), dp(10), dp(12), dp(10))
                minimumHeight = dp(52)
                contentDescription = theme.name
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    prefs.edit().putString("reading_theme", theme.id)
                        .apply()
                    dialog.dismiss()
                    after()
                }
            }
            val swatch = View(this).apply {
                background = roundedBg(
                    Color.parseColor(theme.bgHex ?: "#FBF3E2"), 999f
                )
            }
            row.addView(swatch, LinearLayout.LayoutParams(dp(28), dp(28)))
            row.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            texts.addView(text(theme.name, 14.5f, ink, bold = true))
            texts.addView(text(theme.desc, 12f, muted))
            row.addView(
                texts,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            if (selected) {
                row.addView(
                    icon(R.drawable.ic_check, 22, greenText, null),
                    LinearLayout.LayoutParams(dp(22), dp(22))
                )
            }
            box.addView(row)
            box.addView(spacer(6))
        }
        box.addView(spacer(4))
        box.addView(text("Ukuran huruf Arab", 13f, muted, bold = true))
        box.addView(spacer(6))
        box.addView(choiceRow(
            listOf(22f, 26f, 30f, 34f, 38f).map { it.toInt().toString() },
            listOf(22f, 26f, 30f, 34f, 38f).indexOfFirst {
                it == quranArabicSize()
            }.coerceAtLeast(0)
        ) { which ->
            prefs.edit()
                .putFloat(
                    "quran_arabic_size",
                    listOf(22f, 26f, 30f, 34f, 38f)[which]
                ).apply()
            dialog.dismiss()
            after()
        })
        box.addView(spacer(10))
        box.addView(text(
            "Ukuran huruf arti (latin)", 13f, muted, bold = true
        ))
        box.addView(spacer(6))
        box.addView(choiceRow(
            ReadingThemes.LATIN_SIZES.map {
                ReadingThemes.latinSizeLabel(it)
            },
            ReadingThemes.LATIN_SIZES.indexOf(quranLatinSize())
                .coerceAtLeast(0)
        ) { which ->
            prefs.edit()
                .putFloat(
                    "quran_latin_size",
                    ReadingThemes.LATIN_SIZES[which]
                ).apply()
            dialog.dismiss()
            after()
        })
        box.addView(spacer(10))
        box.addView(text("Jarak baris Arab", 13f, muted, bold = true))
        box.addView(spacer(6))
        box.addView(choiceRow(
            ReadingThemes.LINE_SPACINGS.map {
                ReadingThemes.lineSpacingLabel(it)
            },
            ReadingThemes.LINE_SPACINGS.indexOf(readingLineSpacing())
                .coerceAtLeast(0)
        ) { which ->
            prefs.edit()
                .putFloat(
                    "quran_line_spacing",
                    ReadingThemes.LINE_SPACINGS[which]
                ).apply()
            dialog.dismiss()
            after()
        })
        val scroll = ScrollView(this).apply { addView(box) }
        dialog = QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Tema baca"))
            .setView(scroll)
            .setNegativeButton(Lang.tr("Tutup"), null)
            .create()
        dialog.show()
    }

    /** Baris pilihan sama lebar untuk dialog tema baca. */
    private fun choiceRow(
        labels: List<String>, selected: Int, onPick: (Int) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((index, label) in labels.withIndex()) {
            val chip = text(
                label, 12.5f,
                if (index == selected) Color.WHITE else teal,
                bold = true
            ).apply {
                gravity = Gravity.CENTER
                background = roundedBg(
                    if (index == selected) tealBg else themed("#EAF4F2"),
                    14f
                )
                setPadding(dp(4), dp(10), dp(4), dp(10))
                minimumHeight = dp(44)
                maxLines = 1
                isClickable = true
                isFocusable = true
                setOnClickListener { onPick(index) }
            }
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(
                if (index == 0) 0 else dp(3), 0,
                if (index == labels.lastIndex) 0 else dp(3), 0
            )
            row.addView(chip, lp)
        }
        return row
    }

    /** Baris menu Belajar: ikon lingkaran, judul, keterangan, panah. */
    private fun belajarMenuRow(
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
    private fun learnModeSelector(): View {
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

    private fun learnStepsDone(): MutableSet<String> =
        readingPrefs().getStringSet("learn_steps_done", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

    private fun totalStars(): Int = KidsLearning.starsEarned(
        learnStepsDone().size, tajwidDoneIds().size
    )

    /** Kartu bintang capaian sederhana, tanpa emoji. */
    private fun starsCard(title: String): View {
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
    private fun dailyStepsCard(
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
    private fun applyKidsMurottalPreset() {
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
    private fun kidsMurottalCard(): View {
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
    private fun shortSurahGrid(bigPlay: Boolean): View {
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
    private fun beginnerSection(): View {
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
                tajwidLessonId = step.lessonId
                tajwidLessonPage = 0
                showScreen(Screen.TAJWID_LESSON)
            })
            box.addView(spacer(8))
        }
        return box
    }

    /** Bagian mode Anak: kartu besar, bintang, huruf hijaiyah. */
    private fun kidsSection(): View {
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

    private fun buildBelajar(): View {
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

    /** Label tanggal Masehi singkat, mis. "Senin, 28 Des 2026". */
    private fun gregorianLabel(date: LocalDate): String {
        val days = listOf(
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
        )
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        return "${days[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} " +
            "${months[date.monthValue - 1]} ${date.year}"
    }

    private fun gregorianMonthShort(date: LocalDate): String = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )[date.monthValue - 1]

    /** Buka pembaca Al-Qur'an pada surah dan ayat tertentu. */
    private fun openQuran(surah: Int, ayah: Int) {
        // Pindah halaman/surah di dalam layar baca: catat halaman
        // baca sebelumnya agar tombol kembali ke situ dulu.
        if (screen == Screen.QURAN_READ &&
            (surah != readingSurah ||
                (ayah - 1) / quranPageSize != (readingAyah - 1) / quranPageSize)
        ) {
            pushHistory()
        }
        // Arah geser seperti membalik halaman saat pindah surah.
        pendingSurahSlide = AnimationLogic.surahSlideDirection(
            readingSurah, surah.coerceIn(1, 114)
        )
        readingSurah = surah.coerceIn(1, 114)
        readingAyah = ayah.coerceIn(1, QuranData.surah(readingSurah).ayahCount)
        store().setQuranLastRead(readingSurah, readingAyah)
        showScreen(Screen.QURAN_READ)
        if (readingAyah > 1) scrollQuranToAyahAfterLayout(readingAyah)
    }

    // =====================================================================
    // Hafalan dan murajaah terjadwal (v2.5.0)
    // Pengguna menilai sendiri kelancarannya; aplikasi hanya
    // menjadwalkan pengulangan berikutnya. Tidak ada klaim koreksi
    // bacaan otomatis. Data lokal di SharedPreferences dan ikut
    // cadangan JSON/terenkripsi yang sudah ada.
    // =====================================================================

    private fun hafalanState(): HafalanLogic.State =
        HafalanLogic.decode(
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .getString(HafalanLogic.PREFS_KEY, null)
        )

    private fun saveHafalanState(state: HafalanLogic.State) {
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
            .putString(HafalanLogic.PREFS_KEY, HafalanLogic.encode(state))
            .apply()
    }

    /** Batang kemajuan sederhana selebar kartu. */
    private fun hafalanProgressBar(persen: Int): View {
        val track = FrameLayout(this).apply {
            background = roundedBg(themed("#EAF4F2"), 6f)
        }
        val isi = View(this).apply {
            background = roundedBg(darkGreen, 6f)
        }
        track.addView(
            isi,
            FrameLayout.LayoutParams(0, dp(8))
        )
        track.post {
            val lebar = (track.width *
                AnimationLogic.progressFraction(persen)).toInt()
            if (animationsEnabled() && lebar > 0) {
                // Batang kemajuan terisi bergerak dari kosong.
                val animator = android.animation.ValueAnimator
                    .ofInt(0, lebar)
                animator.duration = 650L
                animator.interpolator =
                    android.view.animation.DecelerateInterpolator()
                animator.addUpdateListener { anim ->
                    isi.layoutParams = FrameLayout.LayoutParams(
                        anim.animatedValue as Int, dp(8)
                    )
                }
                animator.start()
            } else {
                isi.layoutParams = FrameLayout.LayoutParams(lebar, dp(8))
            }
        }
        track.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
        )
        return track
    }

    /** Tombol pilihan sama lebar dalam satu baris (simetris 320dp). */
    private fun hafalanChoiceRow(
        labels: List<String>, selectedIndex: Int,
        onChosen: (Int) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }
        for ((index, label) in labels.withIndex()) {
            val selected = index == selectedIndex
            val chip = text(
                label, 13.5f,
                if (selected) Color.WHITE else teal, bold = true
            ).apply {
                gravity = Gravity.CENTER
                background = roundedBg(
                    if (selected) tealBg else Color.TRANSPARENT, 14f
                )
                setPadding(dp(4), dp(10), dp(4), dp(10))
                minimumHeight = dp(48)
                maxLines = 2
                contentDescription = label
                isClickable = true
                isFocusable = true
                setOnClickListener { onChosen(index) }
            }
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(
                if (index == 0) 0 else dp(3), 0,
                if (index == labels.lastIndex) 0 else dp(3), 0
            )
            row.addView(chip, lp)
        }
        return row
    }

    private fun buildHafalan(): View {
        val (scroll, col) = scrollColumn()
        val today = LocalDate.now()
        val state = hafalanState()
        val due = HafalanLogic.murajaahHariIni(state, today)
        val runtunan = HafalanLogic.runtunanHari(state, today)

        col.addView(screenHeader("Hafalan & Murajaah") {
            goBackOr(Screen.BELAJAR)
        })
        col.addView(spacer(6))
        col.addView(text(
            "Hafal ayat demi ayat, lalu ulangi pada jadwalnya. " +
                "Kamu menilai sendiri kelancarannya; aplikasi ini " +
                "tidak mengoreksi bacaan. Setor dan talaqqi dengan " +
                "guru tetap yang terbaik.",
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(14))

        // Kartu murajaah hari ini: isi utama langsung terlihat.
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(darkGreen, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        hero.addView(text(
            "MURAJAAH HARI INI", 11.5f, goldOnGreen, bold = true
        ))
        hero.addView(spacer(6))
        hero.addView(text(
            when {
                state.targets.isEmpty() -> "Belum ada target hafalan"
                due.isNotEmpty() -> "${due.size} ayat menunggu diulang"
                else -> "Sudah selesai untuk hari ini"
            },
            19f, Color.WHITE, bold = true
        ))
        hero.addView(spacer(4))
        hero.addView(text(
            when {
                state.targets.isEmpty() ->
                    "Pilih surah pertamamu di bawah, mulai dari " +
                        "yang pendek saja."
                due.isNotEmpty() ->
                    "Sedikit saja cukup, yang penting istiqamah." +
                        if (runtunan > 0) {
                            " Runtunan latihanmu $runtunan hari."
                        } else {
                            ""
                        }
                else -> {
                    val berikut = HafalanLogic
                        .jatuhTempoBerikutnya(state, today)
                    if (berikut != null) {
                        "Murajaah berikutnya " +
                            "${gregorianLabel(berikut)}. " +
                            "Istirahat dulu, hafalanmu terjaga."
                    } else {
                        "Istirahat dulu, hafalanmu terjaga."
                    }
                }
            },
            13f, themed("#CFE8D8")
        ).apply { setLineSpacing(0f, 1.35f) })
        if (due.isNotEmpty()) {
            hero.addView(spacer(12))
            hero.addView(actionButton(
                "Mulai murajaah", R.drawable.ic_repeat,
                gold, onGold
            ) {
                mulaiSesiHafalan(
                    "Murajaah hari ini",
                    due.map { it.surah to it.ayah }
                )
            })
        }
        col.addView(hero)
        col.addView(spacer(16))

        // Target hafalan.
        col.addView(text("Target hafalan", 17f, ink, bold = true))
        col.addView(spacer(10))
        if (state.targets.isEmpty()) {
            val mulai = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val btnFatihah = compactActionButton(
                "Al-Fatihah", R.drawable.ic_book
            ) { tambahTargetHafalan(1, 1, 7) }
            val btnIkhlas = compactActionButton(
                "Al-Ikhlas", R.drawable.ic_book
            ) { tambahTargetHafalan(112, 1, 4) }
            mulai.addView(
                btnFatihah,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                ).apply { setMargins(0, 0, dp(5), 0) }
            )
            mulai.addView(
                btnIkhlas,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                ).apply { setMargins(dp(5), 0, 0, 0) }
            )
            col.addView(mulai)
            col.addView(spacer(10))
        }
        for (target in state.targets) {
            col.addView(hafalanTargetCard(state, target))
            col.addView(spacer(10))
        }
        col.addView(actionButton(
            "Tambah target hafalan", R.drawable.ic_plus,
            tealBg, Color.WHITE
        ) { pilihSurahTarget() })
        col.addView(spacer(16))

        // Kemajuan per surah.
        val kemajuan = HafalanLogic.kemajuanPerSurah(state)
        if (kemajuan.isNotEmpty()) {
            col.addView(text("Kemajuan per surah", 17f, ink, bold = true))
            col.addView(spacer(10))
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 22f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            for ((index, item) in kemajuan.withIndex()) {
                if (index > 0) card.addView(spacer(12))
                val info = QuranData.surah(item.surah)
                val baris = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                baris.addView(
                    text(info.latinName, 14.5f, ink, bold = true),
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
                baris.addView(text(
                    "${item.lancar} dari ${item.totalAyat} ayat lancar",
                    12.5f, muted
                ))
                card.addView(baris)
                card.addView(spacer(6))
                card.addView(hafalanProgressBar(item.persenLancar))
            }
            if (runtunan > 0) {
                card.addView(spacer(12))
                card.addView(text(
                    "Runtunan latihan: $runtunan hari berturut-turut. " +
                        "Teruskan pelan-pelan.",
                    13f, ink
                ).apply { setLineSpacing(0f, 1.35f) })
            }
            col.addView(card)
            col.addView(spacer(16))
        }

        // Pengingat harian opsional.
        val reminderCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        reminderCard.addView(
            sectionHeader(R.drawable.ic_bell, "Pengingat murajaah")
        )
        reminderCard.addView(spacer(6))
        reminderCard.addView(text(
            "Pengingat lembut sekali sehari pada jam pilihanmu. " +
                "Bisa dimatikan kapan saja.",
            13f, ink
        ).apply { setLineSpacing(0f, 1.35f) })
        reminderCard.addView(switchRow(
            "Ingatkan murajaah tiap hari", state.pengingatAktif
        ) { on ->
            saveHafalanState(hafalanState().copy(pengingatAktif = on))
            if (on) ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
            toast(
                if (on) "Pengingat murajaah aktif"
                else "Pengingat murajaah mati"
            )
            showScreen(Screen.HAFALAN)
        })
        if (state.pengingatAktif) {
            reminderCard.addView(spacer(4))
            reminderCard.addView(hafalanChoiceRow(
                HafalanLogic.PILIHAN_JAM_PENGINGAT.map {
                    HafalanLogic.labelJamPengingat(it)
                },
                HafalanLogic.PILIHAN_JAM_PENGINGAT
                    .indexOf(state.menitPengingat)
            ) { index ->
                saveHafalanState(
                    hafalanState().copy(
                        menitPengingat =
                            HafalanLogic.PILIHAN_JAM_PENGINGAT[index]
                    )
                )
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.HAFALAN)
            })
        }
        col.addView(reminderCard)

        if (state.targets.isNotEmpty()) {
            col.addView(spacer(16))
            col.addView(actionButton(
                "Hapus data hafalan", R.drawable.ic_trash,
                themed("#F7E3E3"), themed("#9B2C2C")
            ) { konfirmasiHapusDataHafalan() })
        }
        return scroll
    }

    private fun hafalanTargetCard(
        state: HafalanLogic.State, target: HafalanLogic.Target
    ): View {
        val info = QuranData.surah(target.surah)
        val kemajuan = HafalanLogic.kemajuanTarget(state, target)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        val kepala = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        kepala.addView(
            iconCircle(
                R.drawable.ic_book, 44, 22,
                themed("#DFF3E4"), greenText
            ),
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        val judul = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        judul.addView(text(
            info.latinName, 15.5f, ink, bold = true
        ).apply { maxLines = 1 })
        judul.addView(text(
            if (target.dari == 1 && target.sampai == info.ayahCount) {
                "Seluruh surah, ${info.ayahCount} ayat"
            } else {
                "Ayat ${target.dari} sampai ${target.sampai}"
            },
            12.5f, muted
        ).apply { maxLines = 1 })
        kepala.addView(
            judul,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val hapus = icon(
            R.drawable.ic_trash, 22, muted, "Hapus target ${info.latinName}"
        ).apply {
            isClickable = true
            isFocusable = true
            setPadding(dp(11), dp(11), dp(11), dp(11))
            setOnClickListener { konfirmasiHapusTarget(target) }
        }
        kepala.addView(hapus, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(kepala)
        card.addView(spacer(10))
        card.addView(hafalanProgressBar(kemajuan.persenLancar))
        card.addView(spacer(6))
        card.addView(text(
            "${kemajuan.lancar} dari ${kemajuan.totalAyat} ayat " +
                "lancar (${kemajuan.persenLancar}%)",
            12.5f, muted
        ))
        card.addView(spacer(10))
        card.addView(actionButton(
            "Hafalkan ayat demi ayat", R.drawable.ic_play,
            tealBg, Color.WHITE
        ) {
            mulaiSesiHafalan(
                "Hafalan ${info.latinName}", target.ayatList()
            )
        })
        return card
    }

    private fun mulaiSesiHafalan(
        judul: String, ayat: List<Pair<Int, Int>>
    ) {
        if (ayat.isEmpty()) return
        hafalanSesiJudul = judul
        hafalanSesiAyat = ayat
        hafalanSesiIndex = 0
        hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
        showScreen(Screen.HAFALAN_SESI)
    }

    private fun tambahTargetHafalan(surah: Int, dari: Int, sampai: Int) {
        saveHafalanState(
            HafalanLogic.tambahTarget(
                hafalanState(), surah, dari, sampai, LocalDate.now()
            )
        )
        toast(
            "Target ${QuranData.surah(surah).latinName} ditambahkan"
        )
        showScreen(Screen.HAFALAN)
    }

    private fun pilihSurahTarget() {
        val labels = QuranData.SURAHS.map {
            "${it.number}. ${it.latinName} (${it.ayahCount} ayat)"
        }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Pilih surah target"))
            .setItems(labels) { _, which ->
                pilihRentangTarget(QuranData.SURAHS[which].number)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun pilihRentangTarget(surah: Int) {
        val info = QuranData.surah(surah)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        box.addView(text(
            "${info.latinName} punya ${info.ayahCount} ayat. " +
                "Pilih rentang ayat yang ingin dihafal, atau " +
                "seluruh surah.",
            13.5f, ink
        ).apply { setLineSpacing(0f, 1.35f) })
        box.addView(spacer(12))
        fun numberField(label: String, value: Int): EditText {
            box.addView(text(label, 13f, muted, bold = true))
            val field = EditText(this).apply {
                setText(value.toString())
                setSelection(text.length)
                textSize = 16f
                setTextColor(ink)
                setHintTextColor(muted)
                background = roundedBg(themed("#EAF4F2"), 14f)
                inputType = InputType.TYPE_CLASS_NUMBER
                maxLines = 1
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(12), dp(12), dp(12))
                minimumHeight = dp(52)
            }
            box.addView(field)
            box.addView(spacer(10))
            return field
        }
        val dariField = numberField("Dari ayat", 1)
        val sampaiField = numberField("Sampai ayat", info.ayahCount)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Target ${info.latinName}"))
            .setView(box)
            .setPositiveButton(Lang.tr("Simpan target")) { _, _ ->
                val dari = dariField.text.toString().toIntOrNull() ?: 1
                val sampai = sampaiField.text.toString().toIntOrNull()
                    ?: info.ayahCount
                tambahTargetHafalan(surah, dari, sampai)
            }
            .setNeutralButton(Lang.tr("Seluruh surah")) { _, _ ->
                tambahTargetHafalan(surah, 1, info.ayahCount)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun konfirmasiHapusTarget(target: HafalanLogic.Target) {
        val info = QuranData.surah(target.surah)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus target ${info.latinName}?"))
            .setMessage(
                "Target ayat ${target.dari} sampai ${target.sampai} " +
                    "dan jadwal murajaahnya dihapus dari HP ini. " +
                    "Target lain tidak berubah."
            )
            .setPositiveButton(Lang.tr("Hapus target")) { _, _ ->
                saveHafalanState(
                    HafalanLogic.hapusTarget(hafalanState(), target.id)
                )
                AdhanScheduler.scheduleAll(this)
                toast("Target ${info.latinName} dihapus")
                showScreen(Screen.HAFALAN)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun konfirmasiHapusDataHafalan() {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus data hafalan?"))
            .setMessage(
                "Semua target hafalan, jadwal murajaah, kemajuan, " +
                    "dan runtunan latihan dihapus dari HP ini. " +
                    "Data lain seperti jadwal dan catatan tidak " +
                    "berubah. Tindakan ini tidak dapat dibatalkan."
            )
            .setPositiveButton(Lang.tr("Hapus data hafalan")) { _, _ ->
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                    .edit().remove(HafalanLogic.PREFS_KEY).apply()
                AdhanScheduler.scheduleAll(this)
                toast("Data hafalan dihapus")
                showScreen(Screen.HAFALAN)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun buildHafalanSesi(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader(hafalanSesiJudul) {
            goBackOr(Screen.HAFALAN)
        })
        col.addView(spacer(12))

        if (hafalanSesiAyat.isEmpty() ||
            hafalanSesiIndex >= hafalanSesiAyat.size
        ) {
            val selesai = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(darkGreen, 22f)
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            val doneStar = icon(
                R.drawable.ic_star, 34, gold, "Sesi selesai"
            )
            selesai.addView(
                doneStar, LinearLayout.LayoutParams(dp(34), dp(34))
            )
            popIn(doneStar, 120L)
            selesai.addView(spacer(8))
            selesai.addView(text(
                "Sesi selesai", 19f, Color.WHITE, bold = true
            ))
            selesai.addView(spacer(6))
            selesai.addView(text(
                "Barakallahu fiik. Jadwal murajaah berikutnya " +
                    "sudah diatur mengikuti penilaianmu.",
                13.5f, themed("#CFE8D8")
            ).apply { setLineSpacing(0f, 1.35f) })
            col.addView(selesai)
            col.addView(spacer(14))
            col.addView(actionButton(
                "Kembali ke Hafalan", R.drawable.ic_chevron_left,
                tealBg, Color.WHITE
            ) { goBackOr(Screen.HAFALAN) })
            return scroll
        }

        val (surah, ayah) = hafalanSesiAyat[hafalanSesiIndex]
        val info = QuranData.surah(surah)
        val total = hafalanSesiAyat.size

        col.addView(text(
            "Ayat ${hafalanSesiIndex + 1} dari $total",
            13f, muted, bold = true
        ))
        col.addView(spacer(6))
        col.addView(
            hafalanProgressBar(
                (hafalanSesiIndex + 1) * 100 / total
            )
        )
        col.addView(spacer(14))

        // Kartu ayat: utuh menyambung dari kanan saat ditampilkan;
        // mode sembunyi hanya menyembunyikan tampilan.
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(text(
            "QS. ${info.latinName} ayat $ayah",
            12.5f, teal, bold = true
        ))
        card.addView(spacer(10))
        val rawArabic = quranArabic()[surah]?.getOrNull(ayah - 1)
        val displayArabic = rawArabic?.let {
            QuranData.displayAyahText(surah, ayah, it)
        }
        when (hafalanSembunyi) {
            HafalanLogic.Sembunyi.TAMPIL -> {
                if (ayah == 1 && QuranData.hasBasmalahHeader(surah)) {
                    card.addView(
                        arabicText(QuranData.BASMALAH, 24f, muted)
                    )
                    card.addView(spacer(6))
                }
                if (displayArabic != null) {
                    card.addView(arabicText(displayArabic, 30f, ink))
                }
                val translation =
                    quranTranslation()[surah]?.getOrNull(ayah - 1)
                if (translation != null) {
                    card.addView(spacer(10))
                    card.addView(text(translation, 13.5f, muted).apply {
                        setLineSpacing(0f, 1.4f)
                    })
                }
            }
            HafalanLogic.Sembunyi.PETUNJUK -> {
                if (displayArabic != null) {
                    card.addView(arabicText(
                        HafalanLogic.petunjukKataAwal(displayArabic),
                        30f, ink
                    ))
                }
                card.addView(spacer(10))
                card.addView(text(
                    "Itu kata awalnya. Coba lanjutkan dari ingatan, " +
                        "lalu ketuk Tampil untuk memeriksa.",
                    13.5f, muted
                ).apply { setLineSpacing(0f, 1.35f) })
            }
            HafalanLogic.Sembunyi.SEMBUNYI -> {
                card.addView(
                    iconCircle(
                        R.drawable.ic_book, 52, 26,
                        themed("#EAF4F2"), teal
                    ),
                    LinearLayout.LayoutParams(dp(52), dp(52)).apply {
                        gravity = Gravity.CENTER_HORIZONTAL
                    }
                )
                card.addView(spacer(10))
                card.addView(text(
                    "Ayat disembunyikan. Bacakan dari ingatan, " +
                        "lalu ketuk Tampil untuk memeriksa.",
                    14f, ink
                ).apply {
                    gravity = Gravity.CENTER
                    setLineSpacing(0f, 1.35f)
                })
            }
        }
        col.addView(card)
        col.addView(spacer(12))

        col.addView(hafalanChoiceRow(
            HafalanLogic.Sembunyi.entries.map { it.label },
            hafalanSembunyi.ordinal
        ) { index ->
            hafalanSembunyi = HafalanLogic.Sembunyi.entries[index]
            showScreen(Screen.HAFALAN_SESI)
        })
        col.addView(spacer(12))

        // Dengar murottal ayat ini berulang, atau berhenti.
        val dengarRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        dengarRow.addView(
            compactActionButton("Dengar ayat", R.drawable.ic_headphones) {
                playMurottal(
                    surah, ayah, ayah, ayah,
                    sessionRepeats = 3,
                    touchReadingPosition = false
                )
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(0, 0, dp(5), 0) }
        )
        dengarRow.addView(
            compactActionButton("Berhenti", R.drawable.ic_stop) {
                MurottalService.send(
                    this,
                    Intent(this, MurottalService::class.java).apply {
                        action = MurottalService.ACTION_STOP
                    }
                )
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(dp(5), 0, 0, 0) }
        )
        col.addView(dengarRow)
        col.addView(spacer(16))

        col.addView(text(
            "Bagaimana hafalanmu untuk ayat ini?",
            16f, ink, bold = true
        ))
        col.addView(spacer(4))
        col.addView(text(
            "Nilai dengan jujur untuk dirimu sendiri. " +
                "Jadwal murajaah berikutnya mengikuti pilihanmu.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(10))

        val nilaiRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val pilihan = listOf(
            Triple(
                HafalanLogic.Penilaian.LANCAR,
                themed("#DFF3E4"), greenText
            ),
            Triple(
                HafalanLogic.Penilaian.RAGU,
                themed("#FFF3D6"), themed("#9A6B12")
            ),
            Triple(
                HafalanLogic.Penilaian.ULANG,
                themed("#F7E3E3"), themed("#9B2C2C")
            )
        )
        for ((index, item) in pilihan.withIndex()) {
            val (penilaian, bg, fg) = item
            val btn = text(penilaian.label, 13.5f, fg, bold = true)
                .apply {
                    gravity = Gravity.CENTER
                    background = roundedBg(bg, 16f)
                    setPadding(dp(6), dp(12), dp(6), dp(12))
                    minimumHeight = dp(56)
                    maxLines = 2
                    contentDescription = penilaian.label
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        nilaiAyatHafalan(surah, ayah, penilaian)
                    }
                }
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(
                if (index == 0) 0 else dp(4), 0,
                if (index == pilihan.lastIndex) 0 else dp(4), 0
            )
            nilaiRow.addView(btn, lp)
        }
        col.addView(nilaiRow)
        col.addView(spacer(12))

        // Pindah ayat tanpa menilai.
        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        navRow.addView(
            compactActionButton(
                "Sebelumnya", R.drawable.ic_chevron_left
            ) {
                if (hafalanSesiIndex > 0) {
                    hafalanSesiIndex--
                    hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
                    showScreen(Screen.HAFALAN_SESI)
                }
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(0, 0, dp(5), 0) }
        )
        navRow.addView(
            compactActionButton("Lewati ayat", R.drawable.ic_chevron_right) {
                hafalanSesiIndex++
                hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
                showScreen(Screen.HAFALAN_SESI)
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(dp(5), 0, 0, 0) }
        )
        col.addView(navRow)
        return scroll
    }

    private fun nilaiAyatHafalan(
        surah: Int, ayah: Int, penilaian: HafalanLogic.Penilaian
    ) {
        val today = LocalDate.now()
        val state = HafalanLogic.nilai(
            hafalanState(), surah, ayah, penilaian, today
        )
        saveHafalanState(state)
        val jatuhTempo = state.ayat[surah to ayah]
            ?.jatuhTempoEpochDay ?: today.toEpochDay()
        toast(
            when (penilaian) {
                HafalanLogic.Penilaian.LANCAR ->
                    "Alhamdulillah, " +
                        HafalanLogic.labelJatuhTempo(jatuhTempo, today)
                HafalanLogic.Penilaian.RAGU ->
                    "Tidak apa-apa, " +
                        HafalanLogic.labelJatuhTempo(jatuhTempo, today)
                HafalanLogic.Penilaian.ULANG ->
                    "Pelan-pelan saja, " +
                        HafalanLogic.labelJatuhTempo(jatuhTempo, today)
            }
        )
        hafalanSesiIndex++
        hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
        showScreen(Screen.HAFALAN_SESI)
    }

    // =====================================================================
    // Belajar Tajwid (v2.0, diperluas v2.0.3)
    // Materi ditulis ulang bahasa awam dari matan dan syarah klasik
    // domain publik (Makki, ad-Dani, as-Sajawandi, asy-Syathibi,
    // Ibn al-Jazari, Zakariya al-Anshari, Mulla 'Ali al-Qari,
    // al-Jamzuri), riwayat Hafs; Mushaf Standar Indonesia dan
    // Pedoman Tajwid Transliterasi LPMQ Kemenag RI hanya rujukan
    // silang tanda/transliterasi, teksnya tidak disalin.
    //
    // Perbaikan bug v2.0.3: tombol dengar contoh TIDAK lagi membuka
    // layar Al-Qur'an. Contoh diputar di tempat dengan mesin
    // murottal yang sama, kartu aktif disorot, ada tombol
    // jeda/lanjut dan berhenti, dan audio berhenti saat pindah
    // pelajaran. Keputusan tombol ada di TajwidPlaybackLogic.
    // =====================================================================

    private var tajwidQuery = ""
    private var tajwidLessonId: String? = null
    /** Halaman bagian pelajaran tajwid yang sedang dibuka (v2.0.4). */
    private var tajwidLessonPage = 0
    private var tajwidLessonPageForId: String? = null
    private var tajwidDisplayedLessonId: String? = null
    private var tajwidQuizIndex = 0
    private var tajwidQuizScore = 0
    private var tajwidQuizAnswered: Int? = null
    private var tajwidQuizLessonId: String? = null
    /** Kunci contoh yang audionya milik layar tajwid, atau null. */
    private var tajwidActiveKey: String? = null
    private var tajwidFinishedKey: String? = null

    private class TajwidExampleHolder(
        val card: LinearLayout,
        val controls: LinearLayout,
        val status: TextView,
        val lessonId: String,
        val index: Int,
        val example: TajwidExample
    )

    private val tajwidExampleHolders = mutableListOf<TajwidExampleHolder>()

    private fun tajwidPrefs() =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    private fun tajwidDoneIds(): Set<String> =
        tajwidPrefs().getStringSet("tajwid_done_ids", emptySet())
            ?: emptySet()

    private fun tajwidLessonIcon(lessonId: String): Int = when (lessonId) {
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

    private fun tajwidAchievement(doneCount: Int, total: Int): String =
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
    private fun tajwidLessonRow(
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

    private fun buildTajwid(): View {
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
            tajwidQuery
        ) { query ->
            tajwidQuery = query
            refreshTajwidList()
        })
        col.addView(spacer(12))
        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        tajwidListBox = listBox
        col.addView(listBox)
        refreshTajwidList()
        return scroll
    }

    private var tajwidListBox: LinearLayout? = null

    private fun refreshTajwidList() {
        val col = tajwidListBox ?: return
        col.removeAllViews()
        val done = tajwidDoneIds()
        val last = tajwidPrefs().getString("tajwid_last", null)
        if (last != null && TajwidData.lesson(last) != null &&
            tajwidQuery.isBlank()
        ) {
            val lesson = TajwidData.lesson(last)!!
            col.addView(belajarMenuRow(
                R.drawable.ic_history,
                if (Lang.english) "Continue learning" else "Lanjutkan belajar",
                if (Lang.english) lesson.titleEn else lesson.title,
                "#DFF3E4", greenText
            ) {
                tajwidLessonId = lesson.id
                showScreen(Screen.TAJWID_LESSON)
            })
            col.addView(spacer(10))
        }
        val lessons = TajwidData.search(tajwidQuery)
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
                    tajwidLessonId = lesson.id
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
            tajwidQuizLessonId = null
            tajwidQuizIndex = 0
            tajwidQuizScore = 0
            tajwidQuizAnswered = null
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
    private fun tajwidHighlightedArabic(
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
    private fun tajwidStageColors(stage: Int): Pair<String, Int> =
        when (stage) {
            1 -> "#EAF4F2" to teal
            2 -> "#FFF3D6" to themed("#9A6B12")
            3 -> "#E3D9F7" to themed("#5B4B8A")
            else -> "#DFF3E4" to greenText
        }

    /** Chip kecil berisi label pendek, misalnya nama hukum/tahap. */
    private fun tajwidChip(label: String, bgHex: String, fg: Int): View =
        text(label, 11.5f, fg, bold = true).apply {
            background = roundedBg(themed(bgHex), 999f)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            maxLines = 1
        }

    /** Baris poin bernomor: lingkaran angka + teks lega. */
    private fun tajwidPointRow(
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

    /**
     * Pelajaran tajwid per halaman bagian (v2.0.4): inti satu
     * kalimat besar, materi poin pendek, contoh ayat satu per
     * halaman, ingat ini, lalu latihan dan kuis. Satu layar
     * tidak menumpuk semua teks; tombol Kembali/Lanjut dan
     * penanda Bagian x dari y memandu pembaca. Materi 21
     * pelajaran, kemajuan, dan kuis tidak berubah.
     */
    private fun buildTajwidLesson(): View {
        val lesson = tajwidLessonId?.let { TajwidData.lesson(it) }
            ?: TajwidData.LESSONS.first()
        if (tajwidLessonPageForId != lesson.id) {
            tajwidLessonPageForId = lesson.id
            tajwidLessonPage = 0
        }
        tajwidDisplayedLessonId = lesson.id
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
            tajwidLessonPage, pages.size
        )
        tajwidLessonPage = page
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
                    tajwidExampleHolders.clear()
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
                    tajwidExampleHolders.add(holder)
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
                        tajwidQuizLessonId = lesson.id
                        tajwidQuizIndex = 0
                        tajwidQuizScore = 0
                        tajwidQuizAnswered = null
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
                                tajwidLessonId = prev.id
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
                                tajwidLessonId = next.id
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
                        tajwidLessonPage = page - 1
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
                    tajwidLessonPage = page + 1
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
    private fun fillTajwidExampleControls(holder: TajwidExampleHolder) {
        val example = holder.example
        val key = TajwidPlaybackLogic.exampleKey(holder.lessonId, holder.index)
        val finished = MurottalState.finishedRange &&
            tajwidActiveKey == key
        if (finished) tajwidFinishedKey = key
        val button = TajwidPlaybackLogic.buttonFor(
            tajwidActiveKey, key, example.surah, example.ayah,
            MurottalState.surah, MurottalState.ayah,
            MurottalState.playing, MurottalState.loading,
            MurottalState.paused, finished
        )
        val active = TajwidPlaybackLogic.isActive(
            tajwidActiveKey, key, example.surah, example.ayah,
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
            tajwidActiveKey == key &&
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
                tajwidActiveKey, key, example.surah, example.ayah,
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
    private fun refreshTajwidExamples() {
        if (screen != Screen.TAJWID_LESSON) return
        for (holder in tajwidExampleHolders) {
            fillTajwidExampleControls(holder)
        }
    }

    /**
     * Putar ayat contoh di layar tajwid ini juga. Memakai mesin
     * murottal yang sama dengan rentang satu ayat dan ulangan satu
     * kali, tanpa membuka layar Al-Qur'an dan tanpa mengubah
     * posisi baca atau pengaturan ulangan hafalan pengguna.
     */
    private fun playTajwidExample(holder: TajwidExampleHolder) {
        val example = holder.example
        tajwidActiveKey = TajwidPlaybackLogic.exampleKey(
            holder.lessonId, holder.index
        )
        tajwidFinishedKey = null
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
    private fun stopTajwidAudio() {
        if (tajwidActiveKey == null) return
        tajwidActiveKey = null
        tajwidFinishedKey = null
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

    private fun tajwidQuizList(): List<TajwidQuiz> =
        tajwidQuizLessonId?.let { TajwidData.quizForLesson(it) }
            ?: TajwidData.QUIZ

    private fun buildTajwidQuiz(): View {
        val (scroll, col) = scrollColumn()
        val quizLesson = tajwidQuizLessonId?.let { TajwidData.lesson(it) }
        col.addView(screenHeader(
            if (Lang.english) "Quiz practice" else "Latihan kuis"
        ) {
            if (!goBack()) {
                if (quizLesson != null) {
                    tajwidLessonId = quizLesson.id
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
        if (total == 0 || tajwidQuizIndex >= total) {
            val bestKey = if (quizLesson != null) {
                "tajwid_quiz_best_${quizLesson.id}"
            } else {
                "tajwid_quiz_best"
            }
            val best = tajwidPrefs().getInt(bestKey, -1)
            if (total > 0 && tajwidQuizScore > best) {
                tajwidPrefs().edit()
                    .putInt(bestKey, tajwidQuizScore).apply()
            }
            col.addView(text(
                if (Lang.english) {
                    "Your score: $tajwidQuizScore of $total"
                } else {
                    "Skor kamu: $tajwidQuizScore dari $total"
                },
                20f, ink, bold = true
            ).apply { gravity = Gravity.CENTER })
            col.addView(spacer(8))
            col.addView(text(
                when {
                    total > 0 && tajwidQuizScore == total ->
                        if (Lang.english) {
                            "All correct. Try reading the examples " +
                                "aloud once more."
                        } else {
                            "Semua benar. Coba baca lagi contoh " +
                                "ayatnya dengan suara terdengar."
                        }
                    total > 0 && tajwidQuizScore * 2 >= total ->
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
                tajwidQuizIndex = 0
                tajwidQuizScore = 0
                tajwidQuizAnswered = null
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
                    tajwidLessonId = quizLesson.id
                    showScreen(Screen.TAJWID_LESSON)
                } else {
                    showScreen(Screen.TAJWID)
                }
            })
            return scroll
        }
        val quiz = quizzes[tajwidQuizIndex]
        col.addView(text(
            if (Lang.english) {
                "Question ${tajwidQuizIndex + 1} of $total • " +
                    "Score $tajwidQuizScore"
            } else {
                "Soal ${tajwidQuizIndex + 1} dari $total • " +
                    "Skor $tajwidQuizScore"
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
                0, dp(8), (tajwidQuizIndex + 1).toFloat()
            )
        )
        bar.addView(
            View(this),
            LinearLayout.LayoutParams(
                0, dp(8), (total - tajwidQuizIndex - 1).coerceAtLeast(0).toFloat()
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
            val answered = tajwidQuizAnswered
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
                if (tajwidQuizAnswered == null) {
                    tajwidQuizAnswered = index
                    if (index == quiz.answerIndex) tajwidQuizScore++
                    showScreen(Screen.TAJWID_QUIZ)
                }
            })
            col.addView(spacer(8))
        }
        if (tajwidQuizAnswered != null) {
            val correct = tajwidQuizAnswered == quiz.answerIndex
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
                if (tajwidQuizIndex + 1 >= total) {
                    if (Lang.english) "See score" else "Lihat skor"
                } else if (Lang.english) {
                    "Next question"
                } else {
                    "Soal berikutnya"
                },
                R.drawable.ic_chevron_right, tealBg, Color.WHITE
            ) {
                tajwidQuizIndex++
                tajwidQuizAnswered = null
                showScreen(Screen.TAJWID_QUIZ)
            })
        }
        return scroll
    }

    private fun buildQuranList(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Al-Qur'an") { goBackOr(Screen.BELAJAR) })
        col.addView(spacer(6))
        col.addView(text(
            "114 surah, teks Arab Utsmani dan terjemahan Bahasa " +
                "Indonesia, bisa dibaca tanpa internet.",
            12.5f, muted
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(spacer(12))

        val lastRead = store().quranLastRead()
        if (lastRead != null) {
            val info = QuranData.surah(lastRead.first)
            col.addView(belajarMenuRow(
                R.drawable.ic_history, "Lanjutkan membaca",
                "${info.latinName} ayat ${lastRead.second} " +
                    "dari ${info.ayahCount} ayat",
                "#DFF3E4", greenText
            ) { openQuran(lastRead.first, lastRead.second) })
            col.addView(spacer(10))
        }

        val bookmarks = store().quranBookmarks()
        if (bookmarks.isNotEmpty()) {
            col.addView(sectionHeader(R.drawable.ic_pin, "Penanda ayat"))
            col.addView(spacer(8))
            for ((surah, ayah) in bookmarks.take(10)) {
                val info = QuranData.surah(surah)
                col.addView(belajarMenuRow(
                    R.drawable.ic_pin, "${info.latinName} ayat $ayah",
                    "Surah ke-$surah • ${info.meaning}",
                    "#FFF3D6", themed("#9A6B12")
                ) { openQuran(surah, ayah) })
                col.addView(spacer(8))
            }
            col.addView(spacer(4))
        }

        col.addView(quranDeepStrip())
        col.addView(spacer(12))
        col.addView(searchBox("Cari surah, arti, atau nomor...", quranQuery) { query ->
            quranQuery = query
            refreshQuranList()
        })
        col.addView(spacer(12))
        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        quranListBox = listBox
        col.addView(listBox)
        refreshQuranList()
        return scroll
    }

    private fun refreshQuranList() {
        val box = quranListBox ?: return
        box.removeAllViews()
        val results = QuranData.searchSurahs(quranQuery)
        if (results.isEmpty()) {
            box.addView(text(
                "Surah tidak ditemukan. Coba nama atau nomor lain.",
                13f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        for (info in results) {
            box.addView(surahRow(info))
            box.addView(spacer(8))
        }
    }

    /** Satu baris surah: nomor, nama Latin + keterangan, nama Arab. */
    private fun surahRow(
        info: SurahInfo, onPick: (() -> Unit)? = null
    ): View {
        val sedangDibaca = onPick != null && info.number == readingSurah
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (sedangDibaca) themed("#FFF3D6") else cardColor, 18f
            )
            setPadding(dp(14), dp(10), dp(14), dp(10))
            minimumHeight = dp(60)
            contentDescription = Lang.tr("Surah ${info.latinName}")
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (onPick != null) onPick() else openQuran(info.number, 1)
            }
        }
        val numberBadge = FrameLayout(this).apply {
            background = roundedBg(themed("#EAF4F2"), 22f)
            addView(
                text(info.number.toString(), 14f, teal, bold = true).apply {
                    gravity = Gravity.CENTER
                },
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER
                )
            )
        }
        row.addView(numberBadge, LinearLayout.LayoutParams(dp(44), dp(44)))
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        texts.addView(text(info.latinName, 15.5f, ink, bold = true).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        texts.addView(text(
            if (sedangDibaca) {
                "Sedang dibaca • ${info.ayahCount} ayat"
            } else {
                "${info.meaning} • ${info.ayahCount} ayat • ${info.revelation}"
            },
            11.5f, muted
        ).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        row.addView(
            texts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(arabicText(info.arabicName, 19f, greenText))
        return row
    }

    // =====================================================================
    // Al-Qur'an mendalam offline (v2.6.0): cari ayat, mushaf per
    // halaman, tafsir Jalalayn Bahasa Indonesia paket unduhan.
    // Pencarian dan mushaf sepenuhnya offline dari teks yang sudah
    // ada. Tafsir diunduh per surah hanya atas ketukan pengguna,
    // ukuran tampil sebelum unduh, tersimpan lokal, dapat dihapus,
    // dan sesudah itu dibaca tanpa internet. Sumber dan ketentuan
    // tafsir dicatat di QuranDeepLogic dan CREDITS.md.
    // =====================================================================

    /** Strip tiga tombol sama lebar di daftar Al-Qur'an. */
    private fun quranDeepStrip(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val tombol = listOf(
            Triple("Cari ayat", R.drawable.ic_search) {
                showScreen(Screen.QURAN_SEARCH)
            },
            Triple("Mushaf", R.drawable.ic_book) {
                val terakhir = store().quranLastRead()
                if (terakhir != null) {
                    mushafPage = QuranDeepLogic.halamanDariAyat(
                        terakhir.first, terakhir.second
                    )
                }
                showScreen(Screen.QURAN_MUSHAF)
            },
            Triple("Tafsir", R.drawable.ic_notes) {
                val terakhir = store().quranLastRead()
                if (terakhir != null) {
                    tafsirSurah = terakhir.first
                    tafsirAyah = terakhir.second
                }
                showScreen(Screen.QURAN_TAFSIR)
            }
        )
        tombol.forEachIndexed { index, (label, ikon, aksi) ->
            val btn = compactActionButton(label, ikon) { aksi() }
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lp.setMargins(
                if (index == 0) 0 else dp(4), 0,
                if (index == tombol.lastIndex) 0 else dp(4), 0
            )
            row.addView(btn, lp)
        }
        return row
    }

    private fun buildQuranSearch(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Cari Ayat") { goBackOr(Screen.QURAN_LIST) })
        col.addView(spacer(6))
        col.addView(text(
            "Cari kata di arti Bahasa Indonesia atau teks Arab. " +
                "Teks Arab boleh tanpa harakat. Pencarian berjalan " +
                "di HP ini saja, tanpa internet.",
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(12))
        col.addView(searchBox(
            "Mis. sabar, bertakwa, atau الرحمن",
            quranSearchQuery
        ) { query ->
            quranSearchQuery = query
            val token = ++quranSearchToken
            quranSearchBox?.postDelayed({
                if (token == quranSearchToken &&
                    screen == Screen.QURAN_SEARCH
                ) {
                    refreshQuranSearch()
                }
            }, 250)
        })
        col.addView(spacer(12))
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        quranSearchBox = box
        col.addView(box)
        refreshQuranSearch()
        return scroll
    }

    private fun refreshQuranSearch() {
        val box = quranSearchBox ?: return
        box.removeAllViews()
        val kata = quranSearchQuery.trim()
        if (kata.isEmpty()) {
            box.addView(text(
                "Ketik kata yang ingin dicari, lalu ketuk hasilnya " +
                    "untuk membuka ayat itu.",
                13f, muted
            ).apply {
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.4f)
            })
            return
        }
        val pencarian = QuranDeepLogic.cariAyat(
            kata, quranArabic(), quranTranslation()
        )
        if (pencarian.terlaluPendek) {
            box.addView(text(
                "Kata pencariannya masih terlalu pendek. " +
                    "Ketik minimal 3 huruf.",
                13f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        if (pencarian.totalCocok == 0) {
            box.addView(text(
                "Tidak ditemukan ayat dengan kata \"$kata\". " +
                    "Coba kata lain, atau periksa ejaannya.",
                13f, muted
            ).apply {
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.4f)
            })
            return
        }
        box.addView(text(
            if (pencarian.totalCocok > pencarian.hasil.size) {
                "Ditemukan ${pencarian.totalCocok} ayat, " +
                    "menampilkan ${pencarian.hasil.size} pertama. " +
                    "Tambah kata agar hasilnya lebih sedikit."
            } else {
                "Ditemukan ${pencarian.totalCocok} ayat."
            },
            12.5f, muted, bold = true
        ))
        box.addView(spacer(10))
        for (hasil in pencarian.hasil) {
            box.addView(quranSearchResultCard(hasil, kata))
            box.addView(spacer(8))
        }
    }

    private fun quranSearchResultCard(
        hasil: QuranDeepLogic.HasilCari, kata: String
    ): View {
        val info = QuranData.surah(hasil.surah)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            contentDescription =
                "${info.latinName} ayat ${hasil.ayat}"
            isClickable = true
            isFocusable = true
            setOnClickListener { openQuran(hasil.surah, hasil.ayat) }
        }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            text(
                "${info.latinName} ${hasil.surah}:${hasil.ayat}",
                14.5f, teal, bold = true
            ),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        head.addView(text(
            when {
                hasil.cocokArti && hasil.cocokArab -> "Arti & Arab"
                hasil.cocokArab -> "Teks Arab"
                else -> "Arti"
            },
            11.5f, muted, bold = true
        ))
        card.addView(head)
        if (hasil.potonganArab.isNotEmpty()) {
            card.addView(spacer(4))
            card.addView(arabicText(hasil.potonganArab, 20f))
        }
        if (hasil.potonganArti.isNotEmpty()) {
            card.addView(spacer(6))
            val artiView = text(hasil.potonganArti, 13f, ink).apply {
                setLineSpacing(0f, 1.4f)
            }
            // Sorot kata yang dicari di potongan arti, bila
            // ejaannya sama persis dengan teks terjemahan.
            val idx = hasil.potonganArti.indexOf(kata, ignoreCase = true)
            if (idx >= 0) {
                val span = android.text.SpannableString(
                    hasil.potonganArti
                )
                span.setSpan(
                    android.text.style.ForegroundColorSpan(teal),
                    idx, idx + kata.length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                span.setSpan(
                    android.text.style.StyleSpan(Typeface.BOLD),
                    idx, idx + kata.length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                artiView.text = span
            }
            card.addView(artiView)
        }
        return card
    }

    private fun buildQuranMushaf(): View {
        val isi = QuranDeepLogic.isiHalaman(mushafPage)
        mushafPage = isi.halaman
        val colors = readingColors()
        val (scroll, col) = scrollColumn()
        scroll.setBackgroundColor(colors.bg)
        col.addView(screenHeader("Mushaf") { goBackOr(Screen.QURAN_LIST) })
        col.addView(spacer(6))
        col.addView(text(
            "Baca per halaman seperti mushaf cetak Madinah, " +
                "604 halaman. Ketuk ayat untuk membukanya di " +
                "layar baca biasa.",
            12.5f, colors.muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(12))

        val awal = isi.ayat.first()
        val akhir = isi.ayat.last()
        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (readingTheme().id == "bawaan") darkGreen
                else colors.accent, 20f
            )
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val stripTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        stripTexts.addView(text(
            "Halaman ${isi.halaman} dari 604",
            17f, Color.WHITE, bold = true
        ))
        stripTexts.addView(text(
            "Juz ${isi.juz} • ${QuranData.surah(awal.first).latinName} " +
                "ayat ${awal.second} sampai " +
                "${QuranData.surah(akhir.first).latinName} " +
                "ayat ${akhir.second}",
            12f, themed("#CFE8D8")
        ).apply { setLineSpacing(0f, 1.35f) })
        strip.addView(
            stripTexts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        strip.addView(text(
            isi.halaman.toString(), 22f, Color.WHITE, bold = true
        ).apply { gravity = Gravity.CENTER })
        col.addView(strip)
        col.addView(spacer(10))

        val lompatRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val lompatHalaman = compactActionButton(
            "Lompat halaman", R.drawable.ic_search
        ) { showMushafPageDialog() }
        val lompatJuz = compactActionButton(
            "Lompat juz", R.drawable.ic_list_music
        ) { showMushafJuzDialog() }
        val lpLeft = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpLeft.setMargins(0, 0, dp(4), 0)
        val lpRight = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpRight.setMargins(dp(4), 0, 0, 0)
        lompatRow.addView(lompatHalaman, lpLeft)
        lompatRow.addView(lompatJuz, lpRight)
        col.addView(lompatRow)
        col.addView(spacer(12))

        // Isi halaman: ayat utuh menyambung dari kanan, basmalah
        // kepala surah tanpa nomor, penanda ayat kecil di akhir.
        val halamanCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(colors.card, 22f)
            setPadding(dp(18), dp(14), dp(18), dp(16))
        }
        var surahSebelumnya = -1
        for ((surah, ayat) in isi.ayat) {
            val info = QuranData.surah(surah)
            if (surah != surahSebelumnya && ayat == 1) {
                if (surahSebelumnya != -1) halamanCard.addView(spacer(10))
                halamanCard.addView(arabicText(
                    info.arabicName, 22f, colors.accent
                ))
                halamanCard.addView(text(
                    "Surah ${info.latinName} • ${info.ayahCount} ayat",
                    11.5f, colors.muted, bold = true
                ).apply { gravity = Gravity.CENTER })
                if (QuranData.hasBasmalahHeader(surah)) {
                    halamanCard.addView(arabicText(
                        QuranData.BASMALAH, 20f, colors.ink
                    ))
                    halamanCard.addView(text(
                        "Basmalah pembuka surah, bukan ayat",
                        11f, colors.muted
                    ).apply { gravity = Gravity.CENTER })
                } else if (surah == 9) {
                    halamanCard.addView(text(
                        "Surah ini dimulai tanpa basmalah",
                        11f, colors.muted
                    ).apply { gravity = Gravity.CENTER })
                }
                halamanCard.addView(spacer(6))
            }
            surahSebelumnya = surah
            val teksArab = QuranData.displayAyahText(
                surah, ayat,
                quranArabic()[surah]?.getOrNull(ayat - 1).orEmpty()
            )
            val ayatView = arabicText(
                teksArab, quranArabicSize(), colors.ink
            )
            ayatView.contentDescription =
                "${info.latinName} ayat $ayat, ketuk untuk membuka"
            ayatView.isClickable = true
            ayatView.isFocusable = true
            ayatView.setOnClickListener {
                store().setQuranLastRead(surah, ayat)
                openQuran(surah, ayat)
            }
            halamanCard.addView(ayatView)
            halamanCard.addView(text(
                "$surah:$ayat", 11.5f, colors.accent, bold = true
            ).apply { gravity = Gravity.CENTER })
            halamanCard.addView(spacer(8))
        }
        col.addView(halamanCard)
        col.addView(spacer(12))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val prevBtn = compactActionButton(
            "Sebelumnya", R.drawable.ic_chevron_left
        ) {
            if (mushafPage > 1) {
                pushHistory()
                mushafPage--
                simpanTerakhirDariMushaf()
                showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
            }
        }
        val nextBtn = compactActionButton(
            "Berikutnya", R.drawable.ic_chevron_right
        ) {
            if (mushafPage < QuranDeepLogic.TOTAL_HALAMAN) {
                pushHistory()
                mushafPage++
                simpanTerakhirDariMushaf()
                showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
            }
        }
        val nlpLeft = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        nlpLeft.setMargins(0, 0, dp(4), 0)
        val nlpRight = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        nlpRight.setMargins(dp(4), 0, 0, 0)
        nav.addView(prevBtn, nlpLeft)
        nav.addView(nextBtn, nlpRight)
        col.addView(nav)
        col.addView(spacer(10))
        col.addView(text(
            "Nomor halaman dan juz mengikuti mushaf Madinah. " +
                "Terakhir dibaca ikut berpindah mengikuti halaman " +
                "yang dibuka.",
            12f, colors.muted
        ).apply { setLineSpacing(0f, 1.35f) })
        return scroll
    }

    /** Penanda terakhir dibaca mengikuti awal halaman mushaf. */
    private fun simpanTerakhirDariMushaf() {
        val awal = QuranDeepLogic.isiHalaman(mushafPage).ayat.first()
        store().setQuranLastRead(awal.first, awal.second)
    }

    private fun showMushafPageDialog() {
        var masukan = mushafPage.toString()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(numberInput("Nomor halaman (1 sampai 604)", masukan, false) {
                masukan = it
            })
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Lompat halaman"))
            .setView(layout)
            .setPositiveButton(Lang.tr("Buka")) { _, _ ->
                val halaman = masukan.trim().toIntOrNull()
                if (halaman == null || halaman !in 1..604) {
                    toast("Nomor halaman harus 1 sampai 604")
                } else {
                    pushHistory()
                    mushafPage = halaman
                    simpanTerakhirDariMushaf()
                    showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
                }
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun showMushafJuzDialog() {
        val labels = (1..30).map { juz ->
            val awal = QuranDeepLogic.AWAL_JUZ[juz - 1]
            "Juz $juz — ${QuranData.surah(awal.first).latinName} " +
                "ayat ${awal.second}"
        }.toTypedArray()
        val sekarang = QuranDeepLogic.isiHalaman(mushafPage).juz
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Lompat juz"))
            .setSingleChoiceItems(labels, sekarang - 1) { dialog, which ->
                dialog.dismiss()
                pushHistory()
                mushafPage = QuranDeepLogic.halamanAwalJuz(which + 1)
                simpanTerakhirDariMushaf()
                showScreen(Screen.QURAN_MUSHAF, recordHistory = false)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    // ---- Tafsir: berkas lokal per surah di penyimpanan aplikasi ----

    private fun tafsirFile(surah: Int): File {
        val dir = File(filesDir, "tafsir-jalalayn-id")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "surah-$surah.json")
    }

    /** Tafsir surah yang sudah terunduh dan utuh, atau null. */
    private fun tafsirTerunduh(surah: Int): List<QuranDeepLogic.AyatTafsir>? {
        val file = tafsirFile(surah)
        if (!file.exists()) return null
        return try {
            val data = file.readBytes()
            if (!QuranDeepLogic.tafsirUtuh(surah, data)) return null
            QuranDeepLogic.parseTafsir(
                data.toString(Charsets.UTF_8), surah
            ).ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    private fun unduhTafsir(surah: Int) {
        if (tafsirDownloading) return
        tafsirDownloading = true
        tafsirStatus = "Mengunduh tafsir " +
            "${QuranData.surah(surah).latinName}..."
        showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
        Thread {
            var berhasil = false
            for (url in QuranDeepLogic.urlTafsir(surah)) {
                try {
                    val connection = java.net.URL(url).openConnection()
                        as java.net.HttpURLConnection
                    connection.connectTimeout = 15000
                    connection.readTimeout = 30000
                    connection.setRequestProperty(
                        "User-Agent",
                        "Qiblatku/${appVersionName()} " +
                            "(+https://patriotkusuma.github.io/qiblatku/)"
                    )
                    val data = connection.inputStream.use { it.readBytes() }
                    connection.disconnect()
                    if (QuranDeepLogic.tafsirUtuh(surah, data) &&
                        QuranDeepLogic.parseTafsir(
                            data.toString(Charsets.UTF_8), surah
                        ).isNotEmpty()
                    ) {
                        val file = tafsirFile(surah)
                        val sementara = File(file.parentFile, file.name + ".tmp")
                        sementara.writeBytes(data)
                        if (file.exists()) file.delete()
                        berhasil = sementara.renameTo(file)
                        if (berhasil) break
                    }
                } catch (_: Exception) {
                    // Coba alamat cadangan berikutnya.
                }
            }
            runOnUiThread {
                tafsirDownloading = false
                tafsirStatus = if (berhasil) {
                    "Tafsir ${QuranData.surah(surah).latinName} " +
                        "tersimpan. Sekarang bisa dibaca tanpa internet."
                } else {
                    "Unduhan belum berhasil. Periksa internet, " +
                        "lalu coba lagi."
                }
                if (screen == Screen.QURAN_TAFSIR) {
                    showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
                }
            }
        }.start()
    }

    private fun buildQuranTafsir(): View {
        val info = QuranData.surah(tafsirSurah)
        tafsirAyah = tafsirAyah.coerceIn(1, info.ayahCount)
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Tafsir") { goBackOr(Screen.QURAN_LIST) })
        col.addView(spacer(6))
        col.addView(text(
            "Tafsir Jalalayn Bahasa Indonesia, penjelasan ringkas " +
                "per ayat karya Imam Jalaluddin al-Mahalli dan " +
                "Imam Jalaluddin as-Suyuti.",
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(12))

        // Pemilih surah: sebelum | nama surah | berikut (simetris).
        val pilihRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val prevSurah = compactActionButton(
            "Surah sebelum", R.drawable.ic_chevron_left
        ) {
            if (tafsirSurah > 1) {
                pushHistory()
                tafsirSurah--
                tafsirAyah = 1
                tafsirStatus = null
                showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
            }
        }
        val nextSurah = compactActionButton(
            "Surah berikut", R.drawable.ic_chevron_right
        ) {
            if (tafsirSurah < 114) {
                pushHistory()
                tafsirSurah++
                tafsirAyah = 1
                tafsirStatus = null
                showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
            }
        }
        val plpLeft = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        plpLeft.setMargins(0, 0, dp(4), 0)
        val plpRight = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        plpRight.setMargins(dp(4), 0, 0, 0)
        pilihRow.addView(prevSurah, plpLeft)
        pilihRow.addView(nextSurah, plpRight)
        col.addView(pilihRow)
        col.addView(spacer(10))
        col.addView(actionButton(
            "Pilih surah: ${info.latinName} (${info.number})",
            R.drawable.ic_list_music, cardColor, teal
        ) { showTafsirSurahDialog() })
        col.addView(spacer(12))

        val terunduh = tafsirTerunduh(tafsirSurah)
        if (terunduh == null) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 22f)
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            card.addView(sectionHeader(
                R.drawable.ic_download,
                "Tafsir ${info.latinName} belum diunduh"
            ))
            card.addView(spacer(8))
            card.addView(text(
                "Unduh sekali sebesar " +
                    "${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(tafsirSurah))} " +
                    "untuk ${info.ayahCount} ayat surah ini. " +
                    "Sesudah itu tafsirnya bisa dibaca tanpa " +
                    "internet dan dapat dihapus kapan saja. " +
                    "Unduhan memakai kuota internet.",
                13f, ink
            ).apply { setLineSpacing(0f, 1.4f) })
            card.addView(spacer(12))
            card.addView(actionButton(
                if (tafsirDownloading) "Sedang mengunduh..."
                else "Unduh tafsir ${info.latinName} " +
                    "(${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(tafsirSurah))})",
                R.drawable.ic_download, tealBg, Color.WHITE
            ) { unduhTafsir(tafsirSurah) })
            col.addView(card)
        } else {
            col.addView(text(
                "Tafsir ${info.latinName} sudah tersimpan di HP " +
                    "ini (${QuranDeepLogic.labelUkuran(QuranDeepLogic.ukuranTafsir(tafsirSurah))}). " +
                    "Bisa dibaca tanpa internet.",
                12.5f, muted, bold = true
            ).apply { setLineSpacing(0f, 1.35f) })
            col.addView(spacer(10))
            val byAyah = terunduh.associateBy { it.ayat }
            for (ayat in 1..info.ayahCount) {
                val tafsir = byAyah[ayat] ?: continue
                col.addView(tafsirAyahCard(info, ayat, tafsir.teks))
                col.addView(spacer(10))
            }
            col.addView(actionButton(
                "Hapus unduhan tafsir ${info.latinName}",
                R.drawable.ic_trash, themed("#F7E3E3"),
                themed("#9B2C2C")
            ) { confirmHapusTafsir(info) })
            col.addView(spacer(10))
        }
        tafsirStatus?.let { status ->
            col.addView(text(status, 12.5f, teal, bold = true).apply {
                setLineSpacing(0f, 1.35f)
            })
            col.addView(spacer(10))
        }
        col.addView(text(
            "Sumber teks: Tanzil (tanzil.net), Tafsir Jalalayn " +
                "Bahasa Indonesia. Ketentuan sumbernya: hanya " +
                "untuk penggunaan non-komersial; Qiblatku gratis " +
                "tanpa iklan dan pembayaran. Tafsir ini penjelasan " +
                "ringkas, bukan fatwa; untuk pendalaman, belajar " +
                "dengan guru tetap terbaik.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.4f) })
        return scroll
    }

    private fun tafsirAyahCard(
        info: SurahInfo, ayat: Int, teksTafsir: String
    ): View {
        val terpilih = ayat == tafsirAyah
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                if (terpilih) themed("#FFF8E6") else cardColor, 20f
            )
            setPadding(dp(18), dp(14), dp(18), dp(16))
        }
        card.addView(text(
            "${info.latinName} ${info.number}:$ayat",
            13f, teal, bold = true
        ))
        val teksArab = QuranData.displayAyahText(
            info.number, ayat,
            quranArabic()[info.number]?.getOrNull(ayat - 1).orEmpty()
        )
        if (ayat == 1 && QuranData.hasBasmalahHeader(info.number)) {
            card.addView(spacer(4))
            card.addView(arabicText(QuranData.BASMALAH, 20f))
            card.addView(text(
                "Basmalah pembuka surah, bukan ayat", 11f, muted
            ).apply { gravity = Gravity.CENTER })
        }
        if (teksArab.isNotEmpty()) {
            card.addView(spacer(4))
            card.addView(arabicText(teksArab, quranArabicSize()))
        }
        val arti = quranTranslation()[info.number]
            ?.getOrNull(ayat - 1).orEmpty()
        if (arti.isNotEmpty()) {
            card.addView(spacer(6))
            card.addView(text(arti, 13f, muted).apply {
                setLineSpacing(0f, 1.4f)
            })
        }
        card.addView(spacer(8))
        card.addView(text("Tafsirnya", 12.5f, teal, bold = true))
        card.addView(spacer(4))
        card.addView(text(teksTafsir, 14f, ink).apply {
            setLineSpacing(0f, 1.5f)
        })
        card.addView(spacer(8))
        card.addView(text(
            "Ketuk untuk membuka ayat ini di layar baca",
            11.5f, muted
        ))
        card.isClickable = true
        card.isFocusable = true
        card.contentDescription = "Tafsir ${info.latinName} ayat $ayat"
        card.setOnClickListener { openQuran(info.number, ayat) }
        return card
    }

    private fun showTafsirSurahDialog() {
        val labels = QuranData.SURAHS.map {
            "${it.number}. ${it.latinName} (${it.ayahCount} ayat)"
        }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Pilih surah"))
            .setSingleChoiceItems(labels, tafsirSurah - 1) { dialog, which ->
                dialog.dismiss()
                pushHistory()
                tafsirSurah = which + 1
                tafsirAyah = 1
                tafsirStatus = null
                showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun confirmHapusTafsir(info: SurahInfo) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus unduhan tafsir?"))
            .setMessage(
                "Tafsir ${info.latinName} yang tersimpan di HP ini " +
                    "akan dihapus. Ayat dan artinya tetap ada, dan " +
                    "tafsirnya bisa diunduh lagi kapan saja."
            )
            .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
                try {
                    tafsirFile(info.number).delete()
                } catch (_: Exception) {
                }
                tafsirStatus =
                    "Unduhan tafsir ${info.latinName} sudah dihapus."
                showScreen(Screen.QURAN_TAFSIR, recordHistory = false)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    /** Jumlah ayat per halaman pembaca, agar surah panjang tetap ringan. */
    private val quranPageSize = 20


    /** Gulir ke kartu ayat setelah layout benar-benar selesai. */
    private fun scrollQuranToAyahAfterLayout(ayah: Int) {
        val scroll = quranScrollView ?: return
        scroll.viewTreeObserver.addOnGlobalLayoutListener(
            object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val card = quranAyahCards[ayah]
                    if (scroll.height == 0 || card == null ||
                        card.height == 0
                    ) {
                        return
                    }
                    scroll.viewTreeObserver
                        .removeOnGlobalLayoutListener(this)
                    quranProgrammaticScroll = true
                    scroll.scrollTo(0, (card.top - dp(90)).coerceAtLeast(0))
                    scroll.postDelayed(
                        { quranProgrammaticScroll = false }, 350
                    )
                }
            }
        )
    }

    /** Ayat aktif terlihat di layar saat ini? */
    private fun quranAyahVisible(ayah: Int): Boolean {
        val scroll = quranScrollView ?: return false
        val card = quranAyahCards[ayah] ?: return false
        val top = scroll.scrollY
        val bottom = top + scroll.height
        return card.bottom > top + dp(60) && card.top < bottom - dp(60)
    }

    /**
     * Perbarui panel murottal dan sorotan ayat TANPA membangun ulang
     * layar Al-Qur'an, agar posisi gulir pengguna tidak hilang.
     */
    private fun updateMurottalInPlace(ayahChanged: Boolean) {
        // v2.2: di layar baca yang diperbarui bilah putar ringkas
        // di bawah; di halaman rincian, kartu rincian lengkapnya.
        if (screen == Screen.MUROTTAL_DETAIL) {
            val detailBox = murottalDetailBox ?: return
            detailBox.removeAllViews()
            detailBox.addView(
                buildMurottalCard(QuranData.surah(readingSurah))
            )
            return
        }
        val box = quranMurottalBox ?: return
        val scroll = quranScrollView
        val oldBoxHeight = box.height
        val oldScrollY = scroll?.scrollY ?: 0
        box.removeAllViews()
        box.addView(buildMurottalMiniBar(QuranData.surah(readingSurah)))
        // Panel yang berubah tinggi menggeser daftar ayat di
        // bawahnya; kompensasikan agar ayat di layar tidak berpindah.
        box.post {
            val delta = box.height - oldBoxHeight
            if (delta != 0 && scroll != null && oldScrollY > 0) {
                quranProgrammaticScroll = true
                scroll.scrollTo(0, (oldScrollY + delta).coerceAtLeast(0))
                scroll.postDelayed(
                    { quranProgrammaticScroll = false }, 200
                )
            }
        }
        refreshQuranAyahHighlights()
        refreshWordHighlight()
        val playingAyah = MurottalState.ayah
        if (ayahChanged && quranFollowAyah &&
            MurottalState.surah == readingSurah && playingAyah >= 1 &&
            scroll != null && !quranAyahVisible(playingAyah)
        ) {
            val card = quranAyahCards[playingAyah]
            if (card != null) {
                quranProgrammaticScroll = true
                scroll.smoothScrollTo(
                    0, (card.top - dp(90)).coerceAtLeast(0)
                )
                scroll.postDelayed(
                    { quranProgrammaticScroll = false }, 700
                )
            }
        }
        updateQuranBackButton()
    }

    /** Sorotan kartu ayat diperbarui di tempat, tanpa render ulang. */
    private fun refreshQuranAyahHighlights() {
        for ((ayah, card) in quranAyahCards) {
            val nowPlaying = MurottalState.surah == readingSurah &&
                MurottalState.ayah == ayah &&
                (MurottalState.playing || MurottalState.loading)
            val colors = readingColors()
            card.background = roundedBg(
                when {
                    nowPlaying || ayah == readingAyah ->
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
            quranAyahLabels[ayah]?.text = when {
                nowPlaying -> "$readingSurah:$ayah • Sedang dibaca"
                MurottalLogic.ayahIsActive(
                    readingSurah, ayah, MurottalState.surah,
                    MurottalState.ayah, MurottalState.playing,
                    MurottalState.loading, MurottalState.paused
                ) -> "$readingSurah:$ayah • Dijeda"
                else -> "$readingSurah:$ayah"
            }
            updateAyahButtons(ayah)
        }
        // Ayat yang baru aktif menyala lembut sekali; ayat tetap
        // utuh, hanya kartu ayatnya yang berdenyut sangat halus.
        val activeAyah = if (
            MurottalState.surah == readingSurah &&
            (MurottalState.playing || MurottalState.loading)
        ) {
            MurottalState.ayah
        } else {
            -1
        }
        if (activeAyah != lastGlowingAyah) {
            lastGlowingAyah = activeAyah
            if (activeAyah >= 1) {
                quranAyahCards[activeAyah]?.let { card ->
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
    private fun updateAyahButtons(ayah: Int) {
        val button = MurottalLogic.ayahButton(
            readingSurah, ayah, MurottalState.surah, MurottalState.ayah,
            MurottalState.playing, MurottalState.loading,
            MurottalState.paused
        )
        val active = MurottalLogic.ayahIsActive(
            readingSurah, ayah, MurottalState.surah, MurottalState.ayah,
            MurottalState.playing, MurottalState.loading,
            MurottalState.paused
        )
        quranAyahPlayIcons[ayah]?.setImageResource(
            if (button == MurottalLogic.AyahButton.PAUSE) {
                R.drawable.ic_pause
            } else {
                R.drawable.ic_play
            }
        )
        quranAyahPlayBtns[ayah]?.apply {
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
        quranAyahStopBtns[ayah]?.visibility =
            if (active) View.VISIBLE else View.GONE
    }

    /** Ketuk tombol ayat: putar, jeda, atau putar lagi di ayat itu. */
    private fun onAyahPlayTap(info: SurahInfo, ayah: Int) {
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

    private fun updateQuranBackButton() {
        val btn = quranBackToAyahBtn ?: return
        val playing = MurottalState.surah == readingSurah &&
            (MurottalState.playing || MurottalState.loading) &&
            MurottalState.ayah >= 1
        btn.visibility = if (playing && !quranFollowAyah) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    private fun buildQuranRead(): View {
        val info = QuranData.surah(readingSurah)
        val arabicAyahs = quranArabic()[readingSurah].orEmpty()
        val translationAyahs = quranTranslation()[readingSurah].orEmpty()
        val total = info.ayahCount
        val pageStart = ((readingAyah - 1) / quranPageSize) * quranPageSize + 1
        val pageEnd = minOf(pageStart + quranPageSize - 1, total)

        val colors = readingColors()
        val (scroll, col) = scrollColumn()
        scroll.setBackgroundColor(colors.bg)
        quranScrollView = scroll
        quranAyahCards.clear()
        quranAyahLabels.clear()
        quranAyahTexts.clear()
        quranBasmalahText = null
        lastWordLineKey = null
        quranAyahPlayBtns.clear()
        quranAyahPlayIcons.clear()
        quranAyahStopBtns.clear()
        quranFollowAyah = true
        // Pengguna menggulir manual menjauhi ayat yang dibaca:
        // berhenti mengikuti dan tawarkan tombol kembali, jangan
        // melawan guliran pengguna.
        scroll.setOnScrollChangeListener { _, _, _, _, _ ->
            if (!quranProgrammaticScroll &&
                MurottalState.surah == readingSurah &&
                (MurottalState.playing || MurottalState.loading) &&
                MurottalState.ayah >= 1
            ) {
                quranFollowAyah = quranAyahVisible(MurottalState.ayah)
                updateQuranBackButton()
            }
        }
        // v2.2 redesign: ayat langsung terlihat. Kepala surah
        // ringkas satu strip, semua pengaturan baca masuk satu
        // tombol Atur bacaan, murottal jadi bilah ringkas di
        // bawah (quranFrame). Tidak ada tumpukan kartu sebelum
        // ayat seperti tangkapan layar pengguna v2.1.4.
        col.addView(screenHeader(info.latinName) { goBackOr(Screen.QURAN_LIST) })
        col.addView(spacer(4))
        col.addView(text(
            "Surah ke-${info.number} \u2022 ${info.meaning} \u2022 " +
                "$total ayat \u2022 ${info.revelation}",
            12.5f, colors.muted
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(spacer(10))

        val headCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(
                if (readingTheme().id == "bawaan") darkGreen
                else colors.accent, 20f
            )
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }
        val headTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        headTexts.addView(arabicText(info.arabicName, 24f, Color.WHITE))
        if (pageStart == 1 && QuranData.hasBasmalahHeader(info.number)) {
            val basmalahView = arabicText(
                QuranData.BASMALAH, 20f, Color.WHITE
            )
            basmalahView.text = arabicSpannable(
                QuranData.BASMALAH, true, info.number, 0,
                activeWordRange(info.number, 0, QuranData.BASMALAH)
            )
            quranBasmalahText = basmalahView
            headTexts.addView(basmalahView)
            headTexts.addView(text(
                "Basmalah pembuka surah, bukan ayat",
                11f, themed("#CFE8D8")
            ))
        } else if (pageStart == 1 && info.number == 9) {
            headTexts.addView(text(
                "Surah ini dimulai tanpa basmalah",
                11f, themed("#CFE8D8")
            ))
        }
        headCard.addView(
            headTexts,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        headCard.addView(text(
            "Ayat $pageStart-$pageEnd\ndari $total",
            12f, Color.WHITE, bold = true
        ).apply { gravity = Gravity.CENTER })
        // Ketuk kepala surah juga membuka pemilih surah (v2.7.2).
        headCard.contentDescription =
            Lang.tr("Pindah surah, sekarang ${info.latinName}")
        headCard.isClickable = true
        headCard.isFocusable = true
        headCard.setOnClickListener { showSurahPickerSheet() }
        col.addView(headCard)
        col.addView(spacer(10))
        // Dua tombol sama lebar: pindah surah tanpa keluar layar
        // baca, dan atur bacaan. Ayat tetap langsung di bawahnya.
        val readActions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val pindahBtn = compactActionButton(
            "Pindah surah", R.drawable.ic_book
        ) { showSurahPickerSheet() }
        val aturBtn = actionButton(
            "Atur bacaan", R.drawable.ic_settings, colors.card, teal
        ) { showReadingSettingsSheet() }
        val lpPindah = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpPindah.setMargins(0, 0, dp(4), 0)
        val lpAtur = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpAtur.setMargins(dp(4), 0, 0, 0)
        readActions.addView(pindahBtn, lpPindah)
        readActions.addView(aturBtn, lpAtur)
        col.addView(readActions)
        col.addView(spacer(12))

        if (arabicAyahs.isEmpty()) {
            col.addView(text(
                "Teks Al-Qur'an belum dapat dimuat. Coba buka lagi " +
                    "aplikasinya.",
                13f, muted
            ))
            return quranFrame(scroll)
        }

        val bookmarks = store().quranBookmarks().toSet()
        for (ayah in pageStart..pageEnd) {
            val card = ayahCard(
                info, ayah,
                QuranData.displayAyahText(
                    info.number, ayah,
                    arabicAyahs.getOrNull(ayah - 1).orEmpty()
                ),
                translationAyahs.getOrNull(ayah - 1).orEmpty(),
                bookmarked = (readingSurah to ayah) in bookmarks,
                highlighted = ayah == readingAyah
            )
            quranAyahCards[ayah] = card
            col.addView(card)
            col.addView(spacer(10))
        }

        // Navigasi halaman: sebelumnya | keterangan | berikutnya (simetris)
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val prevBtn = compactActionButton("Sebelumnya", R.drawable.ic_chevron_left) {
            if (pageStart > 1) {
                openQuran(readingSurah, pageStart - quranPageSize)
            } else if (readingSurah > 1) {
                val prev = QuranData.surah(readingSurah - 1)
                openQuran(prev.number, prev.ayahCount)
            }
        }
        val nextBtn = compactActionButton("Berikutnya", R.drawable.ic_chevron_right) {
            if (pageEnd < total) {
                openQuran(readingSurah, pageEnd + 1)
            } else if (readingSurah < 114) {
                openQuran(readingSurah + 1, 1)
            }
        }
        val nlpLeft = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        nlpLeft.setMargins(0, 0, dp(4), 0)
        val nlpRight = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        nlpRight.setMargins(dp(4), 0, 0, 0)
        nav.addView(prevBtn, nlpLeft)
        nav.addView(nextBtn, nlpRight)
        col.addView(nav)
        col.addView(spacer(12))
        col.addView(text(
            "Ketuk tombol putar pada ayat untuk mendengar ayat itu; " +
                "tombolnya berubah menjadi jeda dan berhenti saat " +
                "ayat itu diputar. " +
                "Ketuk kartunya untuk menandai terakhir dibaca. " +
                "Ikon penanda menyimpan ayat ke daftar penanda.",
            12f, muted
        ))
        // Ruang agar ayat terakhir tidak tertutup bilah murottal.
        col.addView(spacer(96))
        return quranFrame(scroll)
    }

    /** Layar baca + tombol melayang kembali ke ayat yang dibaca. */
    private fun quranFrame(scroll: ScrollView): View {
        val frame = FrameLayout(this).apply {
            setBackgroundColor(readingColors().bg)
            addView(
                scroll,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
        val backBtn = compactActionButton(
            "Kembali ke ayat yang dibaca", R.drawable.ic_headphones
        ) {
            quranFollowAyah = true
            updateQuranBackButton()
            val ayah = MurottalState.ayah
            val card = quranAyahCards[ayah]
            val sc = quranScrollView
            if (card != null && sc != null) {
                quranProgrammaticScroll = true
                sc.smoothScrollTo(0, (card.top - dp(90)).coerceAtLeast(0))
                sc.postDelayed({ quranProgrammaticScroll = false }, 700)
            } else {
                scrollQuranToAyahAfterLayout(ayah)
            }
        }
        backBtn.visibility = View.GONE
        quranBackToAyahBtn = backBtn
        frame.addView(
            backBtn,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply { setMargins(dp(16), 0, dp(16), dp(92)) }
        )
        // Bilah murottal ringkas menempel bawah di atas navigasi
        // (v2.2): putar/jeda besar, ayat dan qari sekarang, tombol
        // rincian. Rincian lengkap di halaman sendiri.
        val miniBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        quranMurottalBox = miniBox
        miniBox.addView(
            buildMurottalMiniBar(QuranData.surah(readingSurah))
        )
        frame.addView(
            miniBox,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            ).apply { setMargins(dp(12), 0, dp(12), dp(12)) }
        )
        return frame
    }

    /** Bangun ulang layar baca sambil mempertahankan posisi gulir. */
    private fun rebuildQuranPreservingScroll() {
        val savedY = quranScrollView?.scrollY ?: 0
        showScreen(Screen.QURAN_READ)
        val scroll = quranScrollView ?: return
        scroll.viewTreeObserver.addOnGlobalLayoutListener(
            object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (scroll.height == 0) return
                    val content = scroll.getChildAt(0)
                    if (content == null || content.height == 0) return
                    scroll.viewTreeObserver
                        .removeOnGlobalLayoutListener(this)
                    quranProgrammaticScroll = true
                    scroll.scrollTo(0, savedY)
                    scroll.postDelayed(
                        { quranProgrammaticScroll = false }, 250
                    )
                }
            }
        )
    }

    /** Kartu satu ayat: nomor + putar + penanda, teks Arab, terjemahan. */
    private fun ayahCard(
        info: SurahInfo, ayah: Int, arabic: String, translation: String,
        bookmarked: Boolean, highlighted: Boolean
    ): View {
        val nowPlaying = MurottalState.surah == info.number &&
            MurottalState.ayah == ayah &&
            (MurottalState.playing || MurottalState.loading)
        val colors = readingColors()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                when {
                    nowPlaying -> if (readingTheme().id == "bawaan") {
                        themed("#DFF3E4")
                    } else {
                        colors.bg
                    }
                    highlighted -> if (readingTheme().id == "bawaan") {
                        themed("#FFF8E6")
                    } else {
                        colors.bg
                    }
                    else -> colors.card
                },
                20f
            )
            // Kartu menyesuaikan tinggi ayat, ayat panjang tampil
            // penuh dan tidak kepotong kotak (v2.1.1).
            setPadding(dp(18), dp(14), dp(18), dp(16))
            clipToPadding = false
            contentDescription = Lang.tr("${info.latinName} ayat $ayah")
            isClickable = true
            isFocusable = true
            setOnClickListener {
                readingAyah = ayah
                store().setQuranLastRead(readingSurah, ayah)
                toast("Terakhir dibaca: ${info.latinName} ayat $ayah")
                refreshQuranAyahHighlights()
            }
        }
        val headRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val ayahLabel = text(
            if (nowPlaying) {
                "${info.number}:$ayah • Sedang dibaca"
            } else {
                "${info.number}:$ayah"
            },
            12.5f, colors.accent, bold = true
        )
        quranAyahLabels[ayah] = ayahLabel
        headRow.addView(
            ayahLabel,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val playIcon = icon(
            if (nowPlaying) R.drawable.ic_pause else R.drawable.ic_play,
            20, Color.WHITE, null
        )
        val playBtn = FrameLayout(this).apply {
            background = roundedBg(tealBg, 14f)
            contentDescription = Lang.tr("Putar ayat $ayah")
            isClickable = true
            isFocusable = true
            setOnClickListener { onAyahPlayTap(info, ayah) }
            addView(
                playIcon,
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        quranAyahPlayBtns[ayah] = playBtn
        quranAyahPlayIcons[ayah] = playIcon
        headRow.addView(playBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        // Berhenti langsung dari kartu ayat yang sedang diputar,
        // tidak perlu naik ke panel atas (permintaan pengguna).
        val stopBtn = FrameLayout(this).apply {
            background = roundedBg(themed("#FDE8E8"), 14f)
            contentDescription = Lang.tr("Berhenti")
            isClickable = true
            isFocusable = true
            visibility = View.GONE
            setOnClickListener {
                MurottalService.send(
                    this@MainActivity,
                    Intent(this@MainActivity, MurottalService::class.java)
                        .setAction(MurottalService.ACTION_STOP)
                )
            }
            addView(
                icon(R.drawable.ic_stop, 20, themed("#B3261E"), null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        quranAyahStopBtns[ayah] = stopBtn
        headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        headRow.addView(stopBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        val tafsirBtn = FrameLayout(this).apply {
            background = roundedBg(themed("#EAF4F2"), 14f)
            contentDescription = "Tafsir ayat $ayah"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                tafsirSurah = info.number
                tafsirAyah = ayah
                tafsirStatus = null
                showScreen(Screen.QURAN_TAFSIR)
            }
            addView(
                icon(R.drawable.ic_notes, 20, teal, null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        headRow.addView(tafsirBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        headRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        val pinBtn = FrameLayout(this).apply {
            background = roundedBg(
                if (bookmarked) themed("#FFF3D6")
                else themed("#F1E4C8"), 14f
            )
            contentDescription = if (bookmarked) {
                "Hapus penanda ayat $ayah"
            } else {
                "Tandai ayat $ayah"
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val nowBookmarked = store().toggleQuranBookmark(readingSurah, ayah)
                toast(
                    if (nowBookmarked) "Ayat ditandai"
                    else "Penanda ayat dihapus"
                )
                rebuildQuranPreservingScroll()
            }
            addView(
                icon(
                    R.drawable.ic_pin, 20,
                    if (bookmarked) themed("#9A6B12") else muted, null
                ),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        headRow.addView(pinBtn, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(headRow)
        card.addView(spacer(6))
        val arabicView = if (quranHighlightOn()) {
            highlightedArabicText(
                arabic, quranArabicSize(), colors.ink, colors.dark,
                surah = info.number, ayah = ayah
            )
        } else {
            arabicText(arabic, quranArabicSize(), colors.ink)
        }
        // Kata yang sedang dibaca murottal tersorot lembut di
        // dalam kalimat ayat yang utuh (v2.1.3).
        arabicView.text = arabicSpannable(
            arabic, colors.dark, info.number, ayah,
            activeWordRange(info.number, ayah, arabic)
        )
        arabicView.movementMethod =
            android.text.method.LinkMovementMethod.getInstance()
        arabicView.highlightColor = Color.TRANSPARENT
        quranAyahTexts[ayah] = arabicView
        card.addView(arabicView)
        if (quranShowTranslation() && translation.isNotEmpty()) {
            card.addView(spacer(10))
            card.addView(
                text(translation, quranLatinSize(), colors.muted)
                    .apply { setLineSpacing(0f, 1.4f) }
            )
        }
        updateAyahButtons(ayah)
        return card
    }

    private fun showQuranArabicSizeDialog() {
        val sizes = listOf(22f, 26f, 30f, 34f, 38f)
        val labels = sizes.map { "Ukuran ${it.toInt()}" }.toTypedArray()
        val current = sizes.indexOfFirst { it == quranArabicSize() }.coerceAtLeast(0)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Ukuran huruf Arab Al-Qur'an"))
            .setSingleChoiceItems(labels, current) { dialog, which ->
                dialog.dismiss()
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
                    .putFloat("quran_arabic_size", sizes[which]).apply()
                rebuildQuranPreservingScroll()
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }


    // =====================================================================
    // Masjid dan musholla terdekat (v1.3, data OpenStreetMap/Overpass)
    // =====================================================================

    private fun mosquePrefs() =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    private fun mosqueFavorites(): MutableSet<String> =
        mosquePrefs().getStringSet("mosque_favorites", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

    private fun mosqueChip(label: String, selected: Boolean, onClick: () -> Unit): View =
        text(label, 13f, if (selected) Color.WHITE else teal, bold = true).apply {
            gravity = Gravity.CENTER
            background = roundedBg(
                if (selected) tealBg else themed("#EAF4F2"), 14f
            )
            setPadding(dp(6), dp(10), dp(6), dp(10))
            minimumHeight = dp(44)
            isClickable = true
            isFocusable = true
            contentDescription = label
            setOnClickListener { onClick() }
        }

    private fun mosqueChipRow(
        labels: List<String>, selected: String, onPick: (String) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        labels.forEachIndexed { index, label ->
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
            row.addView(mosqueChip(label, label == selected) { onPick(label) }, lp)
        }
        return row
    }

    /** Peta skematik posisi relatif (bukan ubin peta; lihat MosqueLogic). */
    private fun mosqueSchematicMap(places: List<MosqueLogic.Place>): View {
        val centerLat = mosqueCenterLat ?: lat
        val centerLng = mosqueCenterLng ?: lng
        val maxDist = maxOf(
            mosqueRadiusM.toDouble(),
            places.maxOfOrNull { it.distanceM } ?: 1.0
        )
        return object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val cx = width / 2f
                val cy = height / 2f
                val scale = (minOf(width, height) / 2f - dp(18)) / maxDist
                paint.style = Paint.Style.FILL
                paint.color = themed("#EAF4F2")
                canvas.drawRoundRect(
                    RectF(0f, 0f, width.toFloat(), height.toFloat()),
                    dp(20).toFloat(), dp(20).toFloat(), paint
                )
                // Lingkaran radius + arah mata angin sederhana.
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1).toFloat()
                paint.color = themed("#BFDCD6")
                for (fraction in listOf(0.33f, 0.66f, 1f)) {
                    canvas.drawCircle(
                        cx, cy,
                        (minOf(width, height) / 2f - dp(18)) * fraction, paint
                    )
                }
                paint.style = Paint.Style.FILL
                paint.color = muted
                paint.textSize = dp(12).toFloat()
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("U", cx, dp(16).toFloat(), paint)
                // Penanda masjid/musholla.
                for (place in places.take(30)) {
                    val dx = (place.lng - centerLng) * 111320.0 *
                        kotlin.math.cos(Math.toRadians(centerLat))
                    val dy = (place.lat - centerLat) * 110540.0
                    val x = cx + (dx * scale).toFloat()
                    val y = cy - (dy * scale).toFloat()
                    paint.color = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
                        themed("#D96F1E")
                    } else {
                        tealBg
                    }
                    canvas.drawCircle(x, y, dp(7).toFloat(), paint)
                    paint.color = Color.WHITE
                    canvas.drawCircle(x, y, dp(3).toFloat(), paint)
                }
                // Posisi pengguna di tengah.
                paint.color = themed("#C94F83")
                canvas.drawCircle(cx, cy, dp(9).toFloat(), paint)
                paint.color = Color.WHITE
                canvas.drawCircle(cx, cy, dp(4).toFloat(), paint)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(230)
            )
            contentDescription = Lang.tr("Gambar arah masjid terdekat")
        }
    }

    private fun buildMasjid(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Masjid Terdekat") { goBackOr(Screen.HOME) })
        col.addView(spacer(10))
        col.addView(tempatTabs(Screen.MASJID))
        col.addView(spacer(12))
        col.addView(text(
            "Cari masjid dan musholla di sekitar lokasimu.",
            13.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(12))

        val centerLabel = mosqueCenterLabel ?: locationTitle()
        val locationCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 20f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        locationCard.addView(text("Mencari dari", 12.5f, muted, bold = true))
        locationCard.addView(spacer(2))
        locationCard.addView(text(centerLabel, 16f, ink, bold = true))
        locationCard.addView(spacer(10))
        val locRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val gpsBtn = compactActionButton("GPS sekarang", R.drawable.ic_locate) {
            mosqueCenterLat = null
            mosqueCenterLng = null
            mosqueCenterLabel = null
            requestGps()
            toast("Lokasi GPS diperbarui, lalu ketuk Cari masjid")
            showScreen(Screen.MASJID)
        }
        val savedBtn = compactActionButton("Lokasi tersimpan", R.drawable.ic_map_pin) {
            showMosqueSavedLocationDialog()
        }
        val llp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        llp.setMargins(0, 0, dp(4), 0)
        val rlp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        rlp.setMargins(dp(4), 0, 0, 0)
        locRow.addView(gpsBtn, llp)
        locRow.addView(savedBtn, rlp)
        locationCard.addView(locRow)
        col.addView(locationCard)
        col.addView(spacer(12))

        col.addView(text("Jarak pencarian", 13f, muted, bold = true))
        col.addView(spacer(6))
        col.addView(mosqueChipRow(
            listOf("1 km", "2 km", "5 km", "10 km", "20 km"),
            "${mosqueRadiusM / 1000} km"
        ) { label ->
            mosqueRadiusM = label.removeSuffix(" km").toInt() * 1000
            showScreen(Screen.MASJID)
        })
        col.addView(spacer(12))
        col.addView(text("Tampilkan", 13f, muted, bold = true))
        col.addView(spacer(6))
        col.addView(mosqueChipRow(
            listOf("Semua", "Masjid", "Musholla", "Favorit"), mosqueFilter
        ) { label ->
            mosqueFilter = label
            showScreen(Screen.MASJID)
        })
        col.addView(spacer(14))

        val searchBtn = compactActionButton(
            if (mosqueSearching) "Mencari..." else "Cari masjid terdekat",
            R.drawable.ic_search
        ) {
            if (!mosqueSearching) confirmMosqueSearch()
        }
        col.addView(searchBtn)
        col.addView(spacer(8))
        col.addView(text(
            "Lokasimu hanya dipakai saat kamu menekan tombol cari.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })

        mosqueStatus?.let { status ->
            col.addView(spacer(12))
            col.addView(text(status, 13.5f, ink).apply {
                setLineSpacing(0f, 1.35f)
                background = roundedBg(themed("#FFF8E6"), 16f)
                setPadding(dp(14), dp(12), dp(14), dp(12))
            })
            if (!mosqueSearching) {
                col.addView(spacer(10))
                val retryRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                val retryBtn = compactActionButton(
                    "Coba lagi", R.drawable.ic_reset
                ) { confirmMosqueSearch() }
                val mapsBtn = compactActionButton(
                    "Cari di aplikasi peta", R.drawable.ic_map_pin
                ) { openMapsMosqueSearch() }
                val rlp1 = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                rlp1.setMargins(0, 0, dp(4), 0)
                val rlp2 = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                rlp2.setMargins(dp(4), 0, 0, 0)
                retryRow.addView(retryBtn, rlp1)
                retryRow.addView(mapsBtn, rlp2)
                col.addView(retryRow)
                if (mosqueRadiusM < 20000) {
                    col.addView(spacer(8))
                    col.addView(compactActionButton(
                        "Perbesar jarak jadi 20 km lalu cari",
                        R.drawable.ic_search
                    ) {
                        mosqueRadiusM = 20000
                        confirmMosqueSearch()
                    })
                }
            }
        }

        val visible = if (mosqueFilter == "Favorit") {
            val favs = mosqueFavorites()
            mosquePlaces.filter { it.id in favs }
        } else {
            MosqueLogic.filterPlaces(mosquePlaces, mosqueFilter)
        }
        if (visible.isNotEmpty()) {
            col.addView(spacer(16))
            col.addView(mosqueSchematicMap(visible))
            col.addView(spacer(6))
            col.addView(text(
                "Titik tengah adalah lokasimu. Ketuk Panduan ke " +
                    "sini pada masjid tujuan untuk dipandu sampai " +
                    "tujuan di dalam Qiblatku.",
                12f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
            col.addView(spacer(14))
            col.addView(text(
                "${visible.size} tempat terdekat", 17f, ink, bold = true
            ))
            col.addView(spacer(8))
            val favorites = mosqueFavorites()
            for (place in visible) {
                col.addView(mosquePlaceCard(place, place.id in favorites))
                col.addView(spacer(10))
            }
        } else if (!mosqueSearching && mosqueCacheAtMs > 0) {
            col.addView(spacer(16))
            col.addView(text(
                "Belum ada hasil untuk saringan ini. Coba tampilkan " +
                    "Semua, atau perbesar jarak pencarian lalu cari lagi.",
                13.5f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
        }

        col.addView(spacer(10))
        col.addView(text(MosqueLogic.ATTRIBUTION, 12f, muted, bold = true))
        if (mosqueCacheAtMs > 0) {
            col.addView(text(
                "Hasil diambil " + tanggalJam(mosqueCacheAtMs) + ".",
                12f, muted
            ))
        }
        col.addView(text(
            "Nama dan alamat bisa belum lengkap di sebagian daerah.",
            12f, muted
        ))
        col.addView(spacer(12))
        col.addView(compactActionButton(
            "Direktori masjid resmi SIMAS", R.drawable.ic_globe
        ) { openExternalUrl(HalalLogic.SIMAS_URL) })
        col.addView(spacer(6))
        col.addView(text(
            "SIMAS adalah direktori masjid dan musholla resmi " +
                "Kementerian Agama. Tombol ini membuka situsnya " +
                "di peramban HP-mu.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        return scroll
    }

    private fun mosquePlaceCard(place: MosqueLogic.Place, favorite: Boolean): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 20f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            isClickable = true
            isFocusable = true
            contentDescription = place.displayName
            setOnClickListener { showMosqueDetail(place) }
        }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            text(place.displayName, 16f, ink, bold = true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val star = FrameLayout(this).apply {
            background = roundedBg(
                if (favorite) themed("#FFF3D6") else themed("#F1E4C8"), 14f
            )
            contentDescription = if (favorite) {
                "Hapus dari favorit"
            } else {
                "Simpan ke favorit"
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val favorites = mosqueFavorites()
                if (favorite) favorites.remove(place.id) else favorites.add(place.id)
                mosquePrefs().edit()
                    .putStringSet("mosque_favorites", favorites).apply()
                toast(
                    if (favorite) "Dihapus dari favorit"
                    else "Disimpan ke favorit"
                )
                showScreen(Screen.MASJID)
            }
            addView(
                icon(
                    R.drawable.ic_star, 20,
                    if (favorite) themed("#9A6B12") else muted, null
                ),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(head)
        card.addView(spacer(4))
        val kindLabel = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
            "Musholla"
        } else {
            "Masjid"
        }
        card.addView(text(
            "$kindLabel • ${MosqueLogic.formatDistance(place.distanceM)} " +
                "ke arah ${MosqueLogic.cardinal(place.bearingDeg)}",
            13.5f, teal, bold = true
        ))
        if (place.address.isNotBlank()) {
            card.addView(spacer(3))
            card.addView(text(place.address, 13f, muted))
        }
        card.addView(spacer(10))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val routeBtn = compactActionButton(
            "Panduan ke sini", R.drawable.ic_navigation
        ) {
            openGuide(place)
        }
        val detailBtn = compactActionButton("Rincian", R.drawable.ic_info) {
            showMosqueDetail(place)
        }
        val llp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        llp.setMargins(0, 0, dp(4), 0)
        val rlp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        rlp.setMargins(dp(4), 0, 0, 0)
        row.addView(routeBtn, llp)
        row.addView(detailBtn, rlp)
        card.addView(row)
        return card
    }

    private fun showMosqueDetail(place: MosqueLogic.Place) {
        val kindLabel = if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
            "Musholla"
        } else {
            "Masjid"
        }
        val message = buildString {
            append(kindLabel)
            append(" • ")
            append(MosqueLogic.formatDistance(place.distanceM))
            append(" ke arah ")
            append(MosqueLogic.cardinal(place.bearingDeg))
            if (place.address.isNotBlank()) {
                append("\n\nAlamat di data peta: ")
                append(place.address)
            }
            append("\n\n")
            append(MosqueLogic.ATTRIBUTION)
            append(".")
        }
        QiblatDialogBuilder(this)
            .setTitle(place.displayName)
            .setMessage(message)
            .setPositiveButton(Lang.tr("Panduan ke sini")) { _, _ ->
                openGuide(place)
            }
            .setNeutralButton(Lang.tr("Arah kiblat")) { _, _ ->
                showScreen(Screen.KIBLAT)
            }
            .setNegativeButton(Lang.tr("Tutup"), null)
            .show()
    }

    private fun openMosqueRoute(place: MosqueLogic.Place) {
        val uri = android.net.Uri.parse(
            "geo:${place.lat},${place.lng}?q=" +
                android.net.Uri.encode("${place.lat},${place.lng}(${place.displayName})")
        )
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Aplikasi peta tidak ditemukan"))
                .setMessage(
                    "${place.displayName} berada " +
                        "${MosqueLogic.formatDistance(place.distanceM)} " +
                        "ke arah ${MosqueLogic.cardinal(place.bearingDeg)} " +
                        "dari lokasimu. Panduan di dalam Qiblatku tetap " +
                        "bisa dipakai tanpa aplikasi peta lain."
                )
                .setPositiveButton(Lang.tr("Mengerti"), null)
                .show()
        }
    }

    // =====================================================================
    // Panduan ke masjid di dalam aplikasi (v2.3.0)
    //
    // Peta ilustrasi digambar sendiri dari jalan OpenStreetMap,
    // rute mengikuti jalan dari OSRM, panduan hidup selama layar
    // terbuka. Lokasi hanya dipakai selama layar ini terbuka;
    // keluar layar menghentikannya. Bila rute gagal diambil,
    // panduan arah lurus tetap ditampilkan dengan label jujur.
    // =====================================================================

    private fun openGuide(place: MosqueLogic.Place) {
        guideKindLabel = null
        guideReturnScreen = Screen.MASJID
        if (guidePlace?.id != place.id) {
            guideRoute = null
            guideRoads = emptyList()
            guideFallback = false
            guideArrived = false
            guideOffRoute = false
            guideStarted = false
        }
        guidePlace = place
        guideUserPoint = RouteLogic.GeoPoint(
            mosqueCenterLat ?: lat, mosqueCenterLng ?: lng
        )
        showScreen(Screen.GUIDE)
    }

    private fun guidePalette(): GuideMapView.Palette =
        GuideMapView.Palette(
            background = themed("#EAF4F2"),
            park = themed("#D6F0DC"),
            water = if (isDark) {
                Color.parseColor("#1E3A4A")
            } else {
                Color.parseColor("#BFE0EE")
            },
            roadCasing = if (isDark) {
                Color.parseColor("#4A4436")
            } else {
                Color.parseColor("#D8CFBC")
            },
            road = if (isDark) {
                Color.parseColor("#3A352A")
            } else {
                Color.WHITE
            },
            roadMajor = if (isDark) {
                Color.parseColor("#57492A")
            } else {
                Color.parseColor("#F7E3B8")
            },
            route = tealBg,
            routeCasing = gold,
            routePassed = muted,
            userDot = Color.parseColor("#1D6FD1"),
            destPin = tealBg,
            gold = gold,
            ink = ink,
            muted = muted,
            labelHalo = if (isDark) {
                Color.parseColor("#242019")
            } else {
                Color.parseColor("#FBF3E2")
            }
        )

    private fun buildGuide(): View {
        val place = guidePlace ?: return buildMasjid()
        val dest = RouteLogic.GeoPoint(place.lat, place.lng)
        val user = guideUserPoint ?: RouteLogic.GeoPoint(lat, lng)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
            setPadding(dp(pagePad), dp(14), dp(pagePad), dp(16))
        }
        root.addView(screenHeader("Panduan perjalanan") {
            goBackOr(guideReturnScreen)
        })
        root.addView(spacer(6))
        val kindLabel = guideKindLabel
            ?: if (place.kind == MosqueLogic.Kind.MUSHOLLA) {
                "Musholla"
            } else {
                "Masjid"
            }
        root.addView(text(place.displayName, 17f, ink, bold = true))
        root.addView(text(
            "$kindLabel • ${MosqueLogic.formatDistance(place.distanceM)} " +
                "dari titik awal",
            12.5f, muted
        ))
        root.addView(spacer(10))

        if (guideStarted) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = when {
                    guideArrived -> roundedBg(darkGreen, 20f)
                    guideOffRoute || guideFallback ->
                        roundedBg(themed("#FFF3D6"), 20f)
                    else -> developerGradient(20f)
                }
                setPadding(dp(14), dp(12), dp(14), dp(12))
                minimumHeight = dp(72)
            }
            val onCard = if (guideOffRoute || guideFallback) {
                ink
            } else {
                Color.WHITE
            }
            card.addView(
                iconCircle(
                    if (guideArrived) {
                        R.drawable.ic_check
                    } else {
                        R.drawable.ic_navigation
                    },
                    48, 24,
                    if (guideOffRoute || guideFallback) {
                        themed("#F7E3B8")
                    } else {
                        Color.argb(46, 255, 255, 255)
                    },
                    if (guideOffRoute || guideFallback) {
                        themed("#9A6B12")
                    } else {
                        Color.WHITE
                    }
                ),
                LinearLayout.LayoutParams(dp(48), dp(48))
            )
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, 0, 0)
            }
            val instruction = text("", 16f, onCard, bold = true).apply {
                setLineSpacing(0f, 1.2f)
            }
            guideInstructionView = instruction
            texts.addView(instruction)
            val stats = text(
                "", 12.5f,
                if (guideOffRoute || guideFallback) {
                    muted
                } else {
                    goldOnGreen
                }
            )
            guideStatsView = stats
            texts.addView(stats)
            card.addView(
                texts,
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            root.addView(card)
            root.addView(spacer(10))
        }

        val map = GuideMapView(this).apply {
            palette = guidePalette()
            roads = guideRoads
            route = guideRoute
            userPoint = user
            destPoint = dest
            destLabel = place.displayName
            headingDeg = deviceHeading
            fallbackStraight = guideFallback || guideRoute == null
            northLabel = if (Lang.english) "N" else "U"
            contentDescription = Lang.tr("Peta panduan ke masjid")
            onUserPanned = { /* tombol Ikuti saya tetap tersedia */ }
        }
        guideMapView = map
        map.minimumHeight = dp(240)
        root.addView(
            map,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )
        root.addView(spacer(10))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        bottom.addView(text("Cara jalan", 13f, muted, bold = true))
        bottom.addView(spacer(6))
        bottom.addView(mosqueChipRow(
            listOf("Jalan kaki", "Motor atau mobil"),
            if (guideMode == RouteLogic.TravelMode.FOOT) {
                "Jalan kaki"
            } else {
                "Motor atau mobil"
            }
        ) { label ->
            val picked = if (label == "Jalan kaki") {
                RouteLogic.TravelMode.FOOT
            } else {
                RouteLogic.TravelMode.VEHICLE
            }
            if (picked != guideMode) {
                guideMode = picked
                if (guideStarted && !guideLoading) {
                    fetchGuideRoute()
                } else {
                    showScreen(Screen.GUIDE, recordHistory = false)
                }
            }
        })
        bottom.addView(spacer(10))
        if (!guideStarted) {
            bottom.addView(text(
                "Titik awal dan tujuan dikirim ke layanan rute " +
                    "OpenStreetMap hanya saat kamu menekan Mulai " +
                    "panduan, agar jalannya bisa digambar. Selama " +
                    "panduan, posisimu hanya dibaca di HP ini dan " +
                    "berhenti begitu kamu keluar layar ini.",
                12.5f, muted
            ).apply { setLineSpacing(0f, 1.3f) })
            bottom.addView(spacer(10))
            bottom.addView(actionButton(
                "Mulai panduan", R.drawable.ic_navigation,
                tealBg, Color.WHITE
            ) { startGuide() })
            bottom.addView(spacer(4))
            bottom.addView(text(
                "Buka di aplikasi peta lain", 13f, teal, bold = true
            ).apply {
                gravity = Gravity.CENTER
                minimumHeight = dp(44)
                setPadding(0, dp(12), 0, dp(8))
                isClickable = true
                isFocusable = true
                setOnClickListener { openMosqueRoute(place) }
            })
        } else {
            if (guideLoading) {
                bottom.addView(text(
                    "Mengambil rute dan gambar jalan...",
                    13f, muted, bold = true
                ).apply { gravity = Gravity.CENTER })
                bottom.addView(spacer(10))
            }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val followBtn = compactActionButton(
                "Ikuti saya", R.drawable.ic_locate
            ) {
                guideMapView?.follow(
                    if (guideMode == RouteLogic.TravelMode.FOOT) {
                        2.2
                    } else {
                        4.0
                    }
                )
            }
            val recalcBtn = compactActionButton(
                if (guideFallback) "Coba rute lagi" else "Hitung ulang",
                R.drawable.ic_reset
            ) {
                if (!guideLoading) fetchGuideRoute()
            }
            val doneBtn = compactActionButton(
                "Selesai", R.drawable.ic_check
            ) {
                goBackOr(guideReturnScreen)
            }
            val buttons = listOf(followBtn, recalcBtn, doneBtn)
            buttons.forEachIndexed { index, button ->
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
                row.addView(button, lp)
            }
            bottom.addView(row)
            bottom.addView(spacer(8))
            bottom.addView(text(
                "Peta dan rute dari OpenStreetMap. Bila jalan di " +
                    "lapangan berbeda, utamakan keadaan sebenarnya.",
                11.5f, muted
            ).apply { gravity = Gravity.CENTER })
        }
        root.addView(bottom)
        if (guideStarted) {
            startGuideLocation()
            refreshGuideUi()
        }
        return root
    }

    private fun startGuide() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQ_LOCATION
            )
            toast("Izinkan lokasi, lalu ketuk Mulai panduan lagi")
            return
        }
        guideStarted = true
        guideArrived = false
        guideOffRoute = false
        showScreen(Screen.GUIDE, recordHistory = false)
        fetchGuideRoute()
    }

    /** Minta rute + jalan sekali; gagal berarti panduan arah lurus. */
    private fun fetchGuideRoute() {
        val place = guidePlace ?: return
        val dest = RouteLogic.GeoPoint(place.lat, place.lng)
        val from = guideUserPoint ?: RouteLogic.GeoPoint(lat, lng)
        val mode = guideMode
        guideLoading = true
        showScreen(Screen.GUIDE, recordHistory = false)
        kotlin.concurrent.thread(name = "panduan-rute") {
            val route = RouteService.fetchRoute(mode, from, dest)
            val roads = RouteService.fetchRoads(
                RouteLogic.bboxFor(from, dest)
            )
            var usedRoute = route
            var usedRoads = roads
            var fallback = false
            if (route != null) {
                RouteService.saveCache(
                    filesDir,
                    RouteLogic.GuideCache(place.id, mode, route, roads)
                )
            } else {
                val cache = RouteService.loadCache(filesDir)
                if (cache != null && cache.destId == place.id &&
                    cache.mode == mode
                ) {
                    usedRoute = cache.route
                    if (usedRoads.isEmpty()) usedRoads = cache.roads
                } else {
                    fallback = true
                }
            }
            runOnUiThread {
                guideLoading = false
                if (screen != Screen.GUIDE || guidePlace?.id != place.id) {
                    return@runOnUiThread
                }
                guideRoute = usedRoute
                guideRoads = usedRoads
                guideFallback = fallback
                showScreen(Screen.GUIDE, recordHistory = false)
                guideMapView?.follow(
                    if (mode == RouteLogic.TravelMode.FOOT) 2.2 else 4.0
                )
                if (fallback) {
                    toast(
                        "Rute jalan belum bisa diambil, panduan arah " +
                            "lurus ditampilkan"
                    )
                }
            }
        }
    }

    private fun startGuideLocation() {
        if (guideLocationListener != null) return
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val lm = getSystemService(Context.LOCATION_SERVICE)
            as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                guideUserPoint = RouteLogic.GeoPoint(
                    location.latitude, location.longitude
                )
                if (screen == Screen.GUIDE) refreshGuideUi()
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(
                provider: String?, status: Int, extras: Bundle?
            ) {
            }

            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        guideLocationListener = listener
        try {
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?.let {
                    guideUserPoint = RouteLogic.GeoPoint(
                        it.latitude, it.longitude
                    )
                }
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 2000L, 2f, listener
                )
            }
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, 5000L, 5f, listener
                )
            }
        } catch (_: SecurityException) {
            guideLocationListener = null
        }
    }

    private fun stopGuideLocation() {
        val listener = guideLocationListener ?: return
        guideLocationListener = null
        try {
            val lm = getSystemService(Context.LOCATION_SERVICE)
                as LocationManager
            lm.removeUpdates(listener)
        } catch (_: Exception) {
        }
    }

    /** Perbarui petunjuk, sisa jarak, dan peta tanpa membangun ulang. */
    private fun refreshGuideUi() {
        val place = guidePlace ?: return
        val dest = RouteLogic.GeoPoint(place.lat, place.lng)
        val user = guideUserPoint ?: return
        val arrivedNow = guideStarted &&
            RouteLogic.isArrived(user, dest)
        val route = guideRoute
        var offRouteNow = false
        var instructionText: String
        var statsText: String
        if (guideLoading) {
            instructionText = Lang.tr("Mengambil rute...")
            statsText = Lang.tr("Sebentar, jalan sedang digambar")
        } else if (arrivedNow) {
            instructionText = Lang.tr("Sudah sampai. Selamat beribadah")
            statsText = place.displayName
        } else if (route != null && !guideFallback) {
            val progress = RouteLogic.progressOnRoute(route, user)
            offRouteNow = RouteLogic.isOffRoute(progress)
            val instruction = RouteLogic.nextInstruction(
                route, progress, Lang.english
            )
            instructionText = if (offRouteNow) {
                Lang.tr("Kamu keluar dari rute. Ketuk Hitung ulang")
            } else {
                instruction.text
            }
            val eta = RouteLogic.etaMinutes(route, progress)
            statsText = if (Lang.english) {
                "Remaining ${MosqueLogic.formatDistance(progress.remainingM)}" +
                    " • about $eta min"
            } else {
                "Sisa ${MosqueLogic.formatDistance(progress.remainingM)}" +
                    " • sekitar $eta menit"
            }
            guideMapView?.let { map ->
                map.snappedPoint = progress.snapped
                map.alongM = progress.alongM
            }
        } else {
            val straight = RouteLogic.distanceM(user, dest)
            val bearing = MosqueLogic.bearingDeg(
                user.lat, user.lng, dest.lat, dest.lng
            )
            instructionText = Lang.tr(
                "Ikuti panah putus-putus ke arah masjid"
            )
            statsText = if (Lang.english) {
                "Straight-line ${MosqueLogic.formatDistance(straight)}" +
                    " • ${MosqueLogic.cardinal(bearing)}" +
                    " • not a road route"
            } else {
                "Jarak lurus ${MosqueLogic.formatDistance(straight)}" +
                    " • ke arah ${MosqueLogic.cardinal(bearing)}" +
                    " • bukan rute jalan"
            }
        }
        guideInstructionView?.text = instructionText
        guideStatsView?.text = statsText
        guideMapView?.let { map ->
            map.userPoint = user
            map.headingDeg = deviceHeading
            map.invalidate()
        }
        if (arrivedNow != guideArrived || offRouteNow != guideOffRoute) {
            guideArrived = arrivedNow
            guideOffRoute = offRouteNow
            if (screen == Screen.GUIDE) {
                showScreen(Screen.GUIDE, recordHistory = false)
            }
        }
    }

    private fun showMosqueSavedLocationDialog(target: Screen = Screen.MASJID) {
        val locations = try {
            store().savedLocations()
        } catch (_: Exception) {
            emptyList()
        }
        if (locations.isEmpty()) {
            toast("Belum ada lokasi tersimpan")
            return
        }
        val labels = locations.map {
            it.displayName.ifBlank { it.placeName }.ifBlank { "Lokasi tersimpan" }
        }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Cari dari lokasi tersimpan"))
            .setItems(labels) { _, which ->
                val entry = locations[which]
                mosqueCenterLat = entry.lat
                mosqueCenterLng = entry.lng
                mosqueCenterLabel = labels[which]
                showScreen(target)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun confirmMosqueSearch() {
        if (mosquePrefs().getBoolean("mosque_privacy_ok", false)) {
            runMosqueSearch()
            return
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Sebelum mencari"))
            .setMessage(
                "Untuk mencari masjid terdekat, lokasimu dipakai " +
                    "sekali saat kamu menekan tombol cari. Qiblatku " +
                    "tidak mengikuti lokasimu di latar belakang."
            )
            .setPositiveButton(Lang.tr("Cari sekarang")) { _, _ ->
                mosquePrefs().edit().putBoolean("mosque_privacy_ok", true).apply()
                runMosqueSearch()
            }
            .setNegativeButton(Lang.tr("Nanti saja"), null)
            .show()
    }

    private fun openMapsMosqueSearch() {
        val centerLat = mosqueCenterLat ?: lat
        val centerLng = mosqueCenterLng ?: lng
        val uri = android.net.Uri.parse(
            "geo:$centerLat,$centerLng?q=" +
                android.net.Uri.encode("masjid")
        )
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            toast("Aplikasi peta tidak ditemukan di HP ini")
        }
    }

    private fun runMosqueSearch() {
        val centerLat = mosqueCenterLat ?: lat
        val centerLng = mosqueCenterLng ?: lng
        val centerLabel = mosqueCenterLabel ?: locationTitle()
        val radius = mosqueRadiusM
        mosqueSearching = true
        mosqueStatus = "Mencari masjid dan musholla di sekitar $centerLabel..."
        showScreen(Screen.MASJID)
        kotlin.concurrent.thread(name = "masjid-search") {
            val result = if (MurottalDownloads.isOnline(this)) {
                MosqueSearch.search(centerLat, centerLng, radius)
            } else {
                MosqueSearch.Result.Failure
            }
            runOnUiThread {
                mosqueSearching = false
                when (result) {
                    is MosqueSearch.Result.Success -> {
                        mosquePlaces = result.places
                        mosqueCacheAtMs = System.currentTimeMillis()
                        // Hasil kosong tidak menimpa hasil baik lama.
                        if (result.places.isNotEmpty()) {
                            MosqueSearch.saveCache(
                                filesDir,
                                MosqueLogic.Cache(
                                    mosqueCacheAtMs, centerLat, centerLng,
                                    radius, centerLabel, result.places
                                )
                            )
                        }
                        mosqueStatus = if (result.places.isEmpty()) {
                            "Belum ditemukan masjid atau musholla " +
                                "dalam ${radius / 1000} km dari " +
                                "$centerLabel. Coba perbesar jarak, " +
                                "atau cari lewat aplikasi peta."
                        } else {
                            null
                        }
                    }
                    is MosqueSearch.Result.Failure -> {
                        // Gagal terhubung BUKAN berarti tidak ada
                        // masjid; katakan apa adanya.
                        val cache = MosqueSearch.loadCache(filesDir)
                        val cacheNear = cache != null &&
                            LocationLogic.haversineKm(
                                centerLat, centerLng,
                                cache.centerLat, cache.centerLng
                            ) < 2.0 && cache.places.isNotEmpty()
                        if (cache != null && cacheNear) {
                            mosquePlaces = cache.places
                            mosqueCacheAtMs = cache.fetchedAtMs
                            val whenText = java.text.SimpleDateFormat(
                                "d MMMM yyyy HH:mm", Locale("in", "ID")
                            ).format(java.util.Date(cache.fetchedAtMs))
                            mosqueStatus =
                                "Belum bisa mengambil data terbaru. " +
                                    "Ini hasil pencarian terakhir dari " +
                                    "${cache.centerLabel} pada $whenText."
                        } else {
                            mosquePlaces = emptyList()
                            mosqueStatus =
                                "Belum bisa mencari sekarang. " +
                                    "Periksa internetmu, lalu ketuk " +
                                    "Coba lagi."
                        }
                    }
                }
                if (screen == Screen.MASJID) showScreen(Screen.MASJID)
            }
        }
    }

    // =====================================================================
    // Halal dan tempat makan (v2.7.0)
    //
    // Cek sertifikat hanya lewat tautan resmi BPJPH; aplikasi tidak
    // menentukan halal/tidak. Catatan hasil cek adalah catatan
    // manual pengguna di HP ini dan ikut cadangan. Tempat makan
    // dari OpenStreetMap hanya yang bertanda jelas halal di data
    // peta, berlabel jujur bukan sertifikat.
    // =====================================================================

    /** Tiga tab sama lebar: Masjid, Makanan, Cek Halal. */
    private fun tempatTabs(active: Screen): View {
        val labels = listOf(
            "Masjid" to Screen.MASJID,
            "Makanan" to Screen.MAKANAN,
            "Cek Halal" to Screen.HALAL
        )
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        labels.forEachIndexed { index, (label, target) ->
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
            row.addView(
                mosqueChip(label, target == active) {
                    if (target != active) {
                        showScreen(target, recordHistory = false)
                    }
                }, lp
            )
        }
        return row
    }

    private fun tanggalJam(millis: Long): String =
        java.text.SimpleDateFormat(
            "d MMMM yyyy HH:mm", Locale("in", "ID")
        ).format(java.util.Date(millis))

    private fun tanggalPanjang(iso: String): String = try {
        val date = java.time.LocalDate.parse(iso)
        date.format(
            java.time.format.DateTimeFormatter.ofPattern(
                "d MMMM yyyy", Locale("in", "ID")
            )
        )
    } catch (_: Exception) {
        iso
    }

    private fun halalNotes(): MutableList<HalalLogic.HalalNote> =
        HalalLogic.parseNotes(
            mosquePrefs().getString("halal_notes", "") ?: ""
        ).toMutableList()

    private fun saveHalalNotes(notes: List<HalalLogic.HalalNote>) {
        mosquePrefs().edit()
            .putString("halal_notes", HalalLogic.serializeNotes(notes))
            .apply()
    }

    private fun halalInput(
        hint: String, initial: String, onChange: (String) -> Unit
    ): View {
        val input = EditText(this).apply {
            setText(initial)
            setSelection(text.length)
            this.hint = Lang.tr(hint)
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = roundedBg(cardColor, 16f)
            inputType = InputType.TYPE_CLASS_TEXT
            maxLines = 1
            setPadding(dp(14), dp(12), dp(14), dp(12))
            minimumHeight = dp(52)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, a: Int, b: Int, c: Int
                ) {}
                override fun onTextChanged(
                    s: CharSequence?, a: Int, b: Int, c: Int
                ) {}
                override fun afterTextChanged(s: Editable?) {
                    onChange(s?.toString() ?: "")
                }
            })
        }
        return input
    }

    private fun halalCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 20f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }

    private fun buildHalal(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Cek Halal") { goBackOr(Screen.HOME) })
        col.addView(spacer(10))
        col.addView(tempatTabs(Screen.HALAL))
        col.addView(spacer(12))

        val intro = halalCard()
        intro.addView(sectionHeader(
            R.drawable.ic_shield, "Yang menentukan resmi: BPJPH"
        ))
        intro.addView(spacer(6))
        intro.addView(text(
            "Qiblatku tidak menentukan produk halal atau tidak. " +
                "Hasil resmi ada di situs BPJPH, lembaga pemerintah " +
                "yang menerbitkan sertifikat halal. Tombol di bawah " +
                "membuka halaman pencarian resminya di peramban " +
                "HP-mu, gratis dan tanpa akun.",
            13.5f, ink
        ).apply { setLineSpacing(0f, 1.4f) })
        intro.addView(spacer(12))
        intro.addView(actionButton(
            "Buka situs resmi BPJPH", R.drawable.ic_globe,
            tealBg, Color.WHITE
        ) { openExternalUrl(HalalLogic.BPJPH_SEARCH_URL) })
        intro.addView(spacer(6))
        intro.addView(text(
            "Alamat resminya: bpjph.halal.go.id/cari/sertifikat",
            12f, muted
        ))
        col.addView(intro)
        col.addView(spacer(12))

        val steps = halalCard()
        steps.addView(sectionHeader(
            R.drawable.ic_list_music, "Cara memeriksa di situs BPJPH"
        ))
        val langkah = listOf(
            "Lihat kemasan: nomor sertifikat tercetak di dekat " +
                "logo Halal Indonesia. Catat juga nama produk dan " +
                "nama produsennya.",
            "Di situs BPJPH, isi kolom Nomor Sertifikat bila ada. " +
                "Kalau tidak ada, isi Nama Produk dan Pelaku Usaha.",
            "Tekan Cari, lalu cocokkan hasilnya: nama produk, " +
                "produsen, dan nomor sertifikat harus sama persis " +
                "dengan kemasan.",
            "Kalau tidak ditemukan atau tidak cocok, jangan " +
                "langsung menyimpulkan. Tanyakan ke penjual atau " +
                "produsennya, atau periksa lagi ejaan namanya."
        )
        langkah.forEachIndexed { index, isi ->
            steps.addView(spacer(10))
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }
            row.addView(
                text(
                    "${index + 1}", 14f, Color.WHITE, bold = true
                ).apply {
                    gravity = Gravity.CENTER
                    background = roundedBg(tealBg, 14f)
                },
                LinearLayout.LayoutParams(dp(28), dp(28))
            )
            row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
            row.addView(
                text(isi, 13.5f, ink).apply {
                    setLineSpacing(0f, 1.4f)
                },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            steps.addView(row)
        }
        col.addView(steps)
        col.addView(spacer(12))

        val edu = halalCard()
        edu.addView(sectionHeader(
            R.drawable.ic_info, "Membaca label dan wajib halal"
        ))
        edu.addView(spacer(6))
        edu.addView(text(
            "Label halal resmi memuat logo Halal Indonesia dan " +
                "nomor sertifikat atau nomor registrasi. Logo saja " +
                "belum cukup; nomornya yang bisa diperiksa. " +
                "Kewajiban sertifikat halal berjalan bertahap: " +
                "makanan dan minuman usaha menengah dan besar " +
                "sudah wajib sejak 18 Oktober 2024, sedangkan " +
                "usaha mikro dan kecil sampai 17 Oktober 2028. " +
                "Jadi produk usaha kecil yang belum bersertifikat " +
                "belum tentu tidak halal.",
            13.5f, ink
        ).apply { setLineSpacing(0f, 1.4f) })
        edu.addView(spacer(6))
        edu.addView(text(
            "Sumber: BPJPH (bpjph.halal.go.id), dicek " +
                "30 Desember 2026.",
            12f, muted
        ))
        col.addView(edu)
        col.addView(spacer(16))

        col.addView(sectionHeader(
            R.drawable.ic_notes, "Catat hasil cekmu"
        ))
        col.addView(spacer(6))
        col.addView(text(
            "Sesudah memeriksa di situs BPJPH, catat hasilnya di " +
                "sini supaya tidak perlu memeriksa ulang. Catatan " +
                "ini tulisanmu sendiri, tersimpan hanya di HP ini " +
                "dan ikut cadangan Qiblatku.",
            13f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(10))
        if (halalDraftDate.isBlank()) {
            halalDraftDate = java.time.LocalDate.now().toString()
        }
        col.addView(halalInput(
            "Nama produk, contoh: Keripik Pisang",
            halalDraftProduct
        ) { halalDraftProduct = it })
        col.addView(spacer(8))
        col.addView(halalInput(
            "Nomor sertifikat (boleh kosong)",
            halalDraftCertificate
        ) { halalDraftCertificate = it })
        col.addView(spacer(8))
        col.addView(halalInput(
            "Tanggal cek, contoh: 2026-12-30",
            halalDraftDate
        ) { halalDraftDate = it })
        col.addView(spacer(10))
        col.addView(text(
            "Hasil menurut situs BPJPH", 13f, muted, bold = true
        ))
        col.addView(spacer(6))
        val hasilLabels = listOf(
            "Cocok" to HalalLogic.HasilCek.DITEMUKAN_COCOK,
            "Tidak ada" to HalalLogic.HasilCek.TIDAK_DITEMUKAN,
            "Belum yakin" to HalalLogic.HasilCek.BELUM_YAKIN
        )
        val hasilRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        hasilLabels.forEachIndexed { index, (label, hasil) ->
            val lp = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
            hasilRow.addView(
                mosqueChip(label, halalDraftResult == hasil) {
                    halalDraftResult = hasil
                    showScreen(Screen.HALAL)
                }, lp
            )
        }
        col.addView(hasilRow)
        col.addView(spacer(12))
        col.addView(actionButton(
            "Simpan catatan", R.drawable.ic_check, tealBg, Color.WHITE
        ) {
            val error = HalalLogic.validateNote(
                halalDraftProduct, halalDraftDate
            )
            if (error != null) {
                toast(error)
            } else {
                val notes = halalNotes()
                notes.add(
                    HalalLogic.HalalNote(
                        id = System.currentTimeMillis(),
                        product = halalDraftProduct.trim(),
                        certificate = HalalLogic.normalizeCertificate(
                            halalDraftCertificate
                        ),
                        checkedDate = halalDraftDate.trim(),
                        result = halalDraftResult,
                        favorite = false
                    )
                )
                saveHalalNotes(notes)
                halalDraftProduct = ""
                halalDraftCertificate = ""
                toast("Catatan hasil cek disimpan")
                showScreen(Screen.HALAL)
            }
        })

        val notes = HalalLogic.sortNotes(halalNotes())
        col.addView(spacer(18))
        col.addView(text(
            if (notes.isEmpty()) "Catatanmu" else
                "Catatanmu (${notes.size})",
            17f, ink, bold = true
        ))
        col.addView(spacer(8))
        if (notes.isEmpty()) {
            col.addView(text(
                "Belum ada catatan. Periksa produk di situs BPJPH, " +
                    "lalu catat hasilnya di atas.",
                13.5f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
        } else {
            for (note in notes) {
                col.addView(halalNoteCard(note))
                col.addView(spacer(10))
            }
        }
        col.addView(spacer(4))
        col.addView(text(
            "Catatan di atas adalah hasil pemeriksaanmu sendiri " +
                "di situs resmi BPJPH, bukan penentuan dari " +
                "Qiblatku. Bila ragu, periksa lagi di situs resminya.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        return scroll
    }

    private fun halalNoteCard(note: HalalLogic.HalalNote): View {
        val card = halalCard()
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            text(note.product, 16f, ink, bold = true),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val star = FrameLayout(this).apply {
            background = roundedBg(
                if (note.favorite) themed("#FFF3D6")
                else themed("#F1E4C8"), 14f
            )
            contentDescription = if (note.favorite) {
                "Hapus dari favorit"
            } else {
                "Simpan ke favorit"
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val notes = halalNotes()
                val idx = notes.indexOfFirst { it.id == note.id }
                if (idx >= 0) {
                    notes[idx] = note.copy(favorite = !note.favorite)
                    saveHalalNotes(notes)
                }
                toast(
                    if (note.favorite) "Dihapus dari favorit"
                    else "Disimpan ke favorit"
                )
                showScreen(Screen.HALAL)
            }
            addView(
                icon(
                    R.drawable.ic_star, 20,
                    if (note.favorite) themed("#9A6B12") else muted, null
                ),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(head)
        if (note.certificate.isNotBlank()) {
            card.addView(spacer(3))
            card.addView(text(
                "Nomor sertifikat: ${note.certificate}", 13f, muted
            ))
        }
        card.addView(spacer(3))
        card.addView(text(
            "Dicek ${tanggalPanjang(note.checkedDate)} • " +
                "menurut catatanmu: ${note.result.label} " +
                "di situs BPJPH",
            13.5f, teal, bold = true
        ).apply { setLineSpacing(0f, 1.35f) })
        card.addView(spacer(10))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val againBtn = compactActionButton(
            "Cek lagi di BPJPH", R.drawable.ic_globe
        ) { openExternalUrl(HalalLogic.BPJPH_SEARCH_URL) }
        val deleteBtn = compactActionButton(
            "Hapus", R.drawable.ic_trash
        ) {
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Hapus catatan ini?"))
                .setMessage(
                    "Catatan \"${note.product}\" akan dihapus " +
                        "dari HP ini."
                )
                .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
                    saveHalalNotes(
                        halalNotes().filter { it.id != note.id }
                    )
                    toast("Catatan dihapus")
                    showScreen(Screen.HALAL)
                }
                .setNegativeButton(Lang.tr("Batal"), null)
                .show()
        }
        val llp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        llp.setMargins(0, 0, dp(4), 0)
        val rlp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        rlp.setMargins(dp(4), 0, 0, 0)
        row.addView(againBtn, llp)
        row.addView(deleteBtn, rlp)
        card.addView(row)
        return card
    }

    // ---- Tempat makan bertanda halal di data peta ----

    private fun foodFavorites(): MutableSet<String> =
        mosquePrefs().getStringSet("food_favorites", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

    private fun buildMakanan(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Makanan Terdekat") {
            goBackOr(Screen.HOME)
        })
        col.addView(spacer(10))
        col.addView(tempatTabs(Screen.MAKANAN))
        col.addView(spacer(12))
        col.addView(text(
            "Tempat makan di sekitar yang di data peta bertanda " +
                "halal. Tanda itu dari data peta komunitas, bukan " +
                "sertifikat halal. Untuk memastikan, periksa " +
                "sertifikatnya di situs resmi BPJPH.",
            13.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(12))

        val centerLabel = mosqueCenterLabel ?: locationTitle()
        val locationCard = halalCard()
        locationCard.addView(text("Mencari dari", 12.5f, muted, bold = true))
        locationCard.addView(spacer(2))
        locationCard.addView(text(centerLabel, 16f, ink, bold = true))
        locationCard.addView(spacer(10))
        val locRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val gpsBtn = compactActionButton("GPS sekarang", R.drawable.ic_locate) {
            mosqueCenterLat = null
            mosqueCenterLng = null
            mosqueCenterLabel = null
            requestGps()
            toast("Lokasi GPS diperbarui, lalu ketuk Cari tempat makan")
            showScreen(Screen.MAKANAN)
        }
        val savedBtn = compactActionButton(
            "Lokasi tersimpan", R.drawable.ic_map_pin
        ) { showMosqueSavedLocationDialog(Screen.MAKANAN) }
        val llp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        llp.setMargins(0, 0, dp(4), 0)
        val rlp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        rlp.setMargins(dp(4), 0, 0, 0)
        locRow.addView(gpsBtn, llp)
        locRow.addView(savedBtn, rlp)
        locationCard.addView(locRow)
        col.addView(locationCard)
        col.addView(spacer(12))

        col.addView(text("Jarak pencarian", 13f, muted, bold = true))
        col.addView(spacer(6))
        col.addView(mosqueChipRow(
            listOf("1 km", "2 km", "5 km", "10 km", "20 km"),
            "${mosqueRadiusM / 1000} km"
        ) { label ->
            mosqueRadiusM = label.removeSuffix(" km").toInt() * 1000
            showScreen(Screen.MAKANAN)
        })
        col.addView(spacer(12))
        col.addView(text("Tampilkan", 13f, muted, bold = true))
        col.addView(spacer(6))
        col.addView(mosqueChipRow(
            listOf("Semua", "Makan", "Kafe", "Favorit"), foodFilter
        ) { label ->
            foodFilter = label
            showScreen(Screen.MAKANAN)
        })
        col.addView(spacer(14))
        col.addView(compactActionButton(
            if (foodSearching) "Mencari..." else "Cari tempat makan",
            R.drawable.ic_search
        ) {
            if (!foodSearching) confirmFoodSearch()
        })
        col.addView(spacer(8))
        col.addView(text(
            "Lokasimu hanya dipakai saat kamu menekan tombol cari.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })

        foodStatus?.let { status ->
            col.addView(spacer(12))
            col.addView(text(status, 13.5f, ink).apply {
                setLineSpacing(0f, 1.35f)
                background = roundedBg(themed("#FFF8E6"), 16f)
                setPadding(dp(14), dp(12), dp(14), dp(12))
            })
            if (!foodSearching) {
                col.addView(spacer(10))
                col.addView(compactActionButton(
                    "Coba lagi", R.drawable.ic_reset
                ) { confirmFoodSearch() })
            }
        }

        val favorites = foodFavorites()
        val visible = HalalLogic.filterFood(
            foodPlaces, foodFilter, favorites
        )
        if (visible.isNotEmpty()) {
            col.addView(spacer(16))
            col.addView(text(
                "${visible.size} tempat terdekat", 17f, ink, bold = true
            ))
            col.addView(spacer(8))
            for (place in visible) {
                col.addView(foodPlaceCard(place, place.id in favorites))
                col.addView(spacer(10))
            }
        } else if (!foodSearching && foodCacheAtMs > 0 &&
            foodStatus == null
        ) {
            col.addView(spacer(16))
            col.addView(text(
                "Belum ada hasil untuk saringan ini. Coba tampilkan " +
                    "Semua, atau perbesar jarak pencarian lalu cari lagi.",
                13.5f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
        }

        col.addView(spacer(10))
        col.addView(text(HalalLogic.ATTRIBUTION, 12f, muted, bold = true))
        if (foodCacheAtMs > 0) {
            col.addView(text(
                "Hasil diambil " + tanggalJam(foodCacheAtMs) + ".",
                12f, muted
            ))
        }
        col.addView(text(
            "Belum semua tempat tercatat di data peta, dan tanda " +
                "halal di data peta bukan sertifikat halal.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(spacer(12))
        col.addView(compactActionButton(
            "Periksa sertifikat di BPJPH", R.drawable.ic_shield
        ) { showScreen(Screen.HALAL) })
        return scroll
    }

    private fun foodPlaceCard(
        place: HalalLogic.FoodPlace, favorite: Boolean
    ): View {
        val card = halalCard()
        card.isClickable = true
        card.isFocusable = true
        card.contentDescription = place.displayName
        card.setOnClickListener { showFoodDetail(place) }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            text(place.displayName, 16f, ink, bold = true),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val star = FrameLayout(this).apply {
            background = roundedBg(
                if (favorite) themed("#FFF3D6") else themed("#F1E4C8"),
                14f
            )
            contentDescription = if (favorite) {
                "Hapus dari favorit"
            } else {
                "Simpan ke favorit"
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val favorites = foodFavorites()
                if (favorite) favorites.remove(place.id)
                else favorites.add(place.id)
                mosquePrefs().edit()
                    .putStringSet("food_favorites", favorites).apply()
                toast(
                    if (favorite) "Dihapus dari favorit"
                    else "Disimpan ke favorit"
                )
                showScreen(Screen.MAKANAN)
            }
            addView(
                icon(
                    R.drawable.ic_star, 20,
                    if (favorite) themed("#9A6B12") else muted, null
                ),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(head)
        card.addView(spacer(4))
        card.addView(text(
            "${place.kindLabel} • " +
                "${MosqueLogic.formatDistance(place.distanceM)} " +
                "ke arah ${MosqueLogic.cardinal(place.bearingDeg)}",
            13.5f, teal, bold = true
        ))
        if (place.address.isNotBlank()) {
            card.addView(spacer(3))
            card.addView(text(place.address, 13f, muted))
        }
        card.addView(spacer(6))
        card.addView(text(
            "Bertanda halal di data peta — bukan sertifikat halal.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        card.addView(spacer(10))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val routeBtn = compactActionButton(
            "Panduan ke sini", R.drawable.ic_navigation
        ) { openFoodGuide(place) }
        val detailBtn = compactActionButton("Rincian", R.drawable.ic_info) {
            showFoodDetail(place)
        }
        val llp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        llp.setMargins(0, 0, dp(4), 0)
        val rlp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        rlp.setMargins(dp(4), 0, 0, 0)
        row.addView(routeBtn, llp)
        row.addView(detailBtn, rlp)
        card.addView(row)
        return card
    }

    private fun showFoodDetail(place: HalalLogic.FoodPlace) {
        val message = buildString {
            append(place.kindLabel)
            append(" • ")
            append(MosqueLogic.formatDistance(place.distanceM))
            append(" ke arah ")
            append(MosqueLogic.cardinal(place.bearingDeg))
            if (place.address.isNotBlank()) {
                append("\n\nAlamat di data peta: ")
                append(place.address)
            }
            append(
                "\n\nTempat ini bertanda halal di data peta " +
                    "OpenStreetMap. Itu bukan sertifikat halal; " +
                    "untuk memastikan, tanyakan sertifikatnya " +
                    "atau periksa di situs resmi BPJPH."
            )
        }
        QiblatDialogBuilder(this)
            .setTitle(place.displayName)
            .setMessage(message)
            .setPositiveButton(Lang.tr("Panduan ke sini")) { _, _ ->
                openFoodGuide(place)
            }
            .setNeutralButton(Lang.tr("Koreksi data peta")) { _, _ ->
                openExternalUrl(HalalLogic.osmPlaceUrl(place.id))
            }
            .setNegativeButton(Lang.tr("Tutup"), null)
            .show()
    }

    private fun openFoodGuide(place: HalalLogic.FoodPlace) {
        val asPlace = MosqueLogic.Place(
            id = place.id,
            name = place.displayName,
            kind = MosqueLogic.Kind.MASJID,
            lat = place.lat,
            lng = place.lng,
            address = place.address,
            distanceM = place.distanceM,
            bearingDeg = place.bearingDeg
        )
        openGuide(asPlace)
        guideKindLabel = place.kindLabel
        guideReturnScreen = Screen.MAKANAN
        // openGuide sudah berpindah layar; gambar ulang agar label
        // jenis tempatnya benar sejak awal.
        showScreen(Screen.GUIDE, recordHistory = false)
    }

    private fun confirmFoodSearch() {
        if (mosquePrefs().getBoolean("food_privacy_ok", false)) {
            runFoodSearch()
            return
        }
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Sebelum mencari"))
            .setMessage(
                "Untuk mencari tempat makan terdekat, lokasimu " +
                    "dipakai sekali saat kamu menekan tombol cari. " +
                    "Qiblatku tidak mengikuti lokasimu di latar " +
                    "belakang."
            )
            .setPositiveButton(Lang.tr("Cari sekarang")) { _, _ ->
                mosquePrefs().edit()
                    .putBoolean("food_privacy_ok", true).apply()
                runFoodSearch()
            }
            .setNegativeButton(Lang.tr("Nanti saja"), null)
            .show()
    }

    private fun runFoodSearch() {
        val centerLat = mosqueCenterLat ?: lat
        val centerLng = mosqueCenterLng ?: lng
        val centerLabel = mosqueCenterLabel ?: locationTitle()
        val radius = mosqueRadiusM
        foodSearching = true
        foodStatus =
            "Mencari tempat makan bertanda halal di sekitar " +
                "$centerLabel..."
        showScreen(Screen.MAKANAN)
        kotlin.concurrent.thread(name = "makanan-search") {
            val result = if (MurottalDownloads.isOnline(this)) {
                FoodSearch.search(centerLat, centerLng, radius)
            } else {
                FoodSearch.Result.Failure
            }
            runOnUiThread {
                foodSearching = false
                when (result) {
                    is FoodSearch.Result.Success -> {
                        foodPlaces = result.places
                        foodCacheAtMs = System.currentTimeMillis()
                        if (result.places.isNotEmpty()) {
                            FoodSearch.saveCache(
                                filesDir,
                                HalalLogic.FoodCache(
                                    foodCacheAtMs, centerLat, centerLng,
                                    radius, centerLabel, result.places
                                )
                            )
                        }
                        foodStatus = if (result.places.isEmpty()) {
                            "Belum ada tempat makan bertanda halal " +
                                "di data peta dalam " +
                                "${radius / 1000} km dari " +
                                "$centerLabel. Itu bukan berarti " +
                                "tidak ada tempat halal di sana; " +
                                "data petanya saja yang belum " +
                                "mencatat. Coba perbesar jarak."
                        } else {
                            null
                        }
                    }
                    is FoodSearch.Result.Failure -> {
                        val cache = FoodSearch.loadCache(filesDir)
                        val cacheNear = cache != null &&
                            LocationLogic.haversineKm(
                                centerLat, centerLng,
                                cache.centerLat, cache.centerLng
                            ) < 2.0 && cache.places.isNotEmpty()
                        if (cache != null && cacheNear) {
                            foodPlaces = cache.places
                            foodCacheAtMs = cache.fetchedAtMs
                            foodStatus =
                                "Belum bisa mengambil data terbaru. " +
                                    "Ini hasil pencarian terakhir " +
                                    "dari ${cache.centerLabel} pada " +
                                    tanggalJam(cache.fetchedAtMs) + "."
                        } else {
                            foodPlaces = emptyList()
                            foodStatus =
                                "Belum bisa mencari sekarang. " +
                                    "Periksa internetmu, lalu ketuk " +
                                    "Coba lagi."
                        }
                    }
                }
                if (screen == Screen.MAKANAN) showScreen(Screen.MAKANAN)
            }
        }
    }

    // =====================================================================
    // Murottal Al-Qur'an (v1.2) + Bantuan & tentang (v1.1)
    // =====================================================================

    private fun murottalPrefs() =
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    private fun currentReciter(): MurottalLogic.Reciter =
        MurottalLogic.reciter(MurottalState.reciterId)

    private fun playMurottal(
        surah: Int, ayah: Int, rangeFrom: Int, rangeTo: Int,
        sessionRepeats: Int? = null,
        tajwidLessonId: String? = null,
        touchReadingPosition: Boolean = true
    ) {
        // Ayat yang diketuk adalah titik mulai; layar tetap di ayat
        // itu, tidak kembali ke awal surah (bug v1.2.0). Contoh
        // tajwid tidak menyentuh posisi baca Al-Qur'an.
        if (touchReadingPosition && surah == readingSurah &&
            ayah >= 1
        ) {
            readingAyah = ayah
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
                tajwidActiveKey = null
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

    private fun murottalControlButton(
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
    private fun reciterChoiceCards(onChosen: () -> Unit): View {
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
    private fun showReciterDropdown(onChosen: () -> Unit) {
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
                        murottalDownloadStatus = null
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
    private fun toggleMurottalMain(info: SurahInfo) {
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
            else -> playMurottal(info.number, readingAyah, readingAyah, 0)
        }
    }

    /**
     * Bilah putar murottal ringkas di bawah layar baca (v2.2).
     * Ayat tetap yang utama; bilah ini hanya putar/jeda besar,
     * ayat sekarang, qari sekarang, dan pintu ke rincian.
     */
    private fun buildMurottalMiniBar(info: SurahInfo): View {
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
            isThisSurah, MurottalState.ayah, readingAyah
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
    private fun buildMurottalDetail(): View {
        val info = QuranData.surah(readingSurah)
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
        murottalDetailBox = box
        box.addView(buildMurottalCard(info))
        col.addView(box)
        col.addView(spacer(12))
        col.addView(actionButton(
            "Kembali membaca", R.drawable.ic_book, cardColor, teal
        ) { goBackOr(Screen.QURAN_READ) })
        return scroll
    }

    /**
     * Lembar bawah Atur bacaan (v2.2): huruf Arab, arti tampil,
     * warna tajwid dan legendanya, tema baca, sorotan kata.
     * Semua pengaturan baca di satu tempat, layar baca bersih.
     */
    /**
     * Pemilih surah cepat dari dalam layar baca (v2.7.2): lembar
     * bawah berisi surah sebelumnya/berikutnya, lompat ayat surah
     * ini, dan pencarian 114 surah. Memilih surah membuka layar
     * baca surah itu; tombol kembali pulang ke halaman baca
     * sebelumnya persis (riwayat openQuran), penanda terakhir
     * dibaca mengikuti surah tujuan.
     */
    private fun showSurahPickerSheet() {
        val dialog = Dialog(this)
        val info = QuranData.surah(readingSurah)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 28f)
            setPadding(dp(20), dp(10), dp(20), dp(18))
        }
        val handle = View(this).apply {
            background = roundedBg(themed("#D8CFBC"), 999f)
        }
        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(handle, LinearLayout.LayoutParams(dp(44), dp(5)))
        })
        root.addView(spacer(12))
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            iconCircle(R.drawable.ic_book, 44, 22, themed("#EAF4F2"), teal),
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        head.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
        val headTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        headTexts.addView(text("Pindah surah", 18f, ink, bold = true))
        headTexts.addView(text(
            "Sekarang ${info.latinName} ayat $readingAyah",
            12f, muted
        ).apply { maxLines = 1 })
        head.addView(
            headTexts,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val close = FrameLayout(this).apply {
            background = roundedBg(themed("#F1E4C8"), 14f)
            contentDescription = Lang.tr("Tutup")
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
            addView(
                icon(R.drawable.ic_close, 20, muted, null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        head.addView(close, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(head)
        root.addView(spacer(12))

        // Surah sebelumnya | berikutnya, sama lebar.
        val prevNext = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val prevInfo = if (readingSurah > 1) {
            QuranData.surah(readingSurah - 1)
        } else null
        val nextInfo = if (readingSurah < 114) {
            QuranData.surah(readingSurah + 1)
        } else null
        val prevBtn = compactActionButton(
            prevInfo?.latinName ?: "Awal", R.drawable.ic_chevron_left
        ) {
            if (prevInfo != null) {
                dialog.dismiss()
                openQuran(prevInfo.number, 1)
            }
        }
        val nextBtn = compactActionButton(
            nextInfo?.latinName ?: "Akhir", R.drawable.ic_chevron_right
        ) {
            if (nextInfo != null) {
                dialog.dismiss()
                openQuran(nextInfo.number, 1)
            }
        }
        if (prevInfo == null) prevBtn.alpha = 0.45f
        if (nextInfo == null) nextBtn.alpha = 0.45f
        val lpPrev = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpPrev.setMargins(0, 0, dp(4), 0)
        val lpNext = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpNext.setMargins(dp(4), 0, 0, 0)
        prevNext.addView(prevBtn, lpPrev)
        prevNext.addView(nextBtn, lpNext)
        root.addView(prevNext)
        root.addView(spacer(12))

        // Lompat ayat di surah ini.
        val jumpRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val jumpInput = EditText(this).apply {
            hint = Lang.tr("Ayat 1-${info.ayahCount}")
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = roundedBg(themed("#F1E4C8"), 14f)
            inputType = InputType.TYPE_CLASS_NUMBER
            maxLines = 1
            setPadding(dp(14), dp(12), dp(14), dp(12))
            contentDescription = Lang.tr("Nomor ayat tujuan")
        }
        jumpRow.addView(
            jumpInput,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        jumpRow.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        jumpRow.addView(smallButton("Lompat") {
            val tujuan = jumpInput.text.toString().filter { it.isDigit() }
                .toIntOrNull()
            if (tujuan == null || tujuan !in 1..info.ayahCount) {
                toast("Ayatnya 1 sampai ${info.ayahCount}")
            } else {
                dialog.dismiss()
                openQuran(info.number, tujuan)
            }
        })
        root.addView(jumpRow)
        root.addView(spacer(12))

        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        fun refreshList(query: String) {
            listBox.removeAllViews()
            val results = QuranData.searchSurahs(query)
            if (results.isEmpty()) {
                listBox.addView(text(
                    "Surah tidak ditemukan. Coba nama atau nomor lain.",
                    13f, muted
                ).apply { gravity = Gravity.CENTER })
                return
            }
            for (surah in results) {
                listBox.addView(surahRow(surah) {
                    dialog.dismiss()
                    openQuran(surah.number, 1)
                })
                listBox.addView(spacer(8))
            }
        }
        root.addView(searchBox("Cari surah, arti, atau nomor...", "") { query ->
            refreshList(query)
        })
        root.addView(spacer(12))
        refreshList("")
        val listScroll = ScrollView(this).apply { addView(listBox) }
        root.addView(
            listScroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.heightPixels * 0.42).toInt()
            )
        )
        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawable(
                android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            )
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setDimAmount(0.45f)
        }
        dialog.show()
        // Gulir daftar ke surah yang sedang dibaca.
        listScroll.post {
            val index = QuranData.searchSurahs("")
                .indexOfFirst { it.number == readingSurah }
            if (index > 2) listScroll.scrollTo(0, dp(68) * (index - 1))
        }
    }

    private fun showReadingSettingsSheet() {
        val dialog = Dialog(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 28f)
            setPadding(dp(20), dp(10), dp(20), dp(18))
        }
        // Pegangan lembar bawah.
        val handle = View(this).apply {
            background = roundedBg(themed("#D8CFBC"), 999f)
        }
        val handleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(handle, LinearLayout.LayoutParams(dp(44), dp(5)))
        }
        root.addView(handleRow)
        root.addView(spacer(12))
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            iconCircle(
                R.drawable.ic_settings, 44, 22,
                themed("#EAF4F2"), teal
            ),
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        head.addView(View(this), LinearLayout.LayoutParams(dp(12), 1))
        head.addView(
            text("Atur bacaan", 18f, ink, bold = true),
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        val close = FrameLayout(this).apply {
            background = roundedBg(themed("#F1E4C8"), 14f)
            contentDescription = Lang.tr("Tutup")
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
            addView(
                icon(R.drawable.ic_close, 20, muted, null),
                FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
            )
        }
        head.addView(close, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(head)
        root.addView(spacer(8))

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        fun refreshBody() {
            body.removeAllViews()
            val colors = readingColors()
            body.addView(switchRow(
                "Arti ayat tampil", quranShowTranslation()
            ) { on ->
                getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                    .edit().putBoolean("quran_show_translation", on)
                    .apply()
                rebuildQuranPreservingScroll()
            })
            body.addView(switchRow(
                "Warna tajwid", quranHighlightOn()
            ) { on ->
                readingPrefs().edit()
                    .putBoolean("quran_tajwid_highlight", on).apply()
                rebuildQuranPreservingScroll()
                refreshBody()
            })
            if (quranHighlightOn()) {
                body.addView(tajwidLegendCard(colors))
                body.addView(spacer(8))
            }
            body.addView(switchRow(
                "Sorotan kata saat murottal", quranWordHighlightOn()
            ) { on ->
                readingPrefs().edit()
                    .putBoolean("quran_word_highlight", on).apply()
                refreshWordHighlight()
            })
            body.addView(text(
                "Kata yang sedang dibaca tersorot mengikuti " +
                    "bacaan qari, ayatnya tetap utuh menyambung.",
                11.5f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
            body.addView(spacer(12))
            val row = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val fontBtn = compactActionButton(
                "Huruf Arab", R.drawable.ic_plus
            ) { showQuranArabicSizeDialog() }
            val themeBtn = compactActionButton(
                "Tema baca", R.drawable.ic_sun
            ) {
                showReadingThemeDialog {
                    rebuildQuranPreservingScroll()
                }
            }
            val lpLeft = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lpLeft.setMargins(0, 0, dp(4), 0)
            val lpRight = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            lpRight.setMargins(dp(4), 0, 0, 0)
            row.addView(fontBtn, lpLeft)
            row.addView(themeBtn, lpRight)
            body.addView(row)
            body.addView(spacer(10))
            body.addView(text(
                "Tema sekarang: ${readingTheme().name}. " +
                    "Huruf Arab ukuran ${quranArabicSize().toInt()}.",
                12f, muted
            ))
        }
        refreshBody()
        val scroll = ScrollView(this).apply { addView(body) }
        root.addView(scroll)
        scroll.post {
            val maxH = (resources.displayMetrics.heightPixels * 0.72)
                .toInt()
            if (scroll.height > maxH) {
                scroll.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, maxH
                )
            }
        }
        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawable(
                android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            )
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setDimAmount(0.45f)
        }
        dialog.show()
    }

    private fun buildMurottalCard(info: SurahInfo): View {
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
                    this@MainActivity,
                    Intent(this@MainActivity, MurottalService::class.java)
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
                        this@MainActivity,
                        Intent(this@MainActivity, MurottalService::class.java)
                            .setAction(MurottalService.ACTION_PAUSE)
                    )
                } else if (isThisSurah && MurottalState.ayah >= 0 &&
                    !MurottalState.loading
                ) {
                    MurottalService.send(
                        this@MainActivity,
                        Intent(this@MainActivity, MurottalService::class.java)
                            .setAction(MurottalService.ACTION_RESUME)
                    )
                } else {
                    playMurottal(info.number, readingAyah, readingAyah, 0)
                }
            },
            Triple(R.drawable.ic_skip_forward, "Berikut") {
                MurottalService.send(
                    this@MainActivity,
                    Intent(this@MainActivity, MurottalService::class.java)
                        .setAction(MurottalService.ACTION_NEXT)
                )
            },
            Triple(R.drawable.ic_stop, "Berhenti") {
                MurottalService.send(
                    this@MainActivity,
                    Intent(this@MainActivity, MurottalService::class.java)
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
                murottalDownloadStatus = null
                toast("Unduhan ${info.latinName} dihapus")
                updateMurottalInPlace(false)
            })
        } else if (murottalDownloading) {
            card.addView(text(
                murottalDownloadStatus ?: "Mengunduh...",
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
            murottalDownloadStatus?.let { status ->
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

    private fun showMurottalSpeedDialog() {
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

    private fun showMurottalRepeatDialog(info: SurahInfo) {
        val fromInput = EditText(this).apply {
            setText(readingAyah.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Ayat awal"
            setTextColor(ink)
            setHintTextColor(muted)
        }
        val toInput = EditText(this).apply {
            setText(minOf(readingAyah + 4, info.ayahCount).toString())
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
                addView(View(this@MainActivity),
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
                    ?.coerceIn(1, info.ayahCount) ?: readingAyah
                val to = toInput.text.toString().toIntOrNull()
                    ?.coerceIn(from, info.ayahCount) ?: from
                MurottalService.send(
                    this,
                    Intent(this, MurottalService::class.java).apply {
                        action = MurottalService.ACTION_SET_REPEAT
                        putExtra(MurottalService.EXTRA_REPEATS, chosenRepeats)
                    }
                )
                readingAyah = from
                playMurottal(info.number, from, from, to)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }

    private fun confirmMurottalDownload(
        info: SurahInfo, reciter: MurottalLogic.Reciter
    ) {
        val wifiOnly = murottalPrefs().getBoolean("murottal_wifi_only", true)
        if (!MurottalDownloads.isOnline(this)) {
            toast("Tidak ada internet. Sambungkan dulu untuk mengunduh.")
            return
        }
        if (wifiOnly && !MurottalDownloads.isWifi(this)) {
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Belum terhubung Wi-Fi"))
                .setMessage(
                    "Pengaturanmu mengunduh hanya lewat Wi-Fi agar " +
                        "kuota aman. Sambungkan Wi-Fi, atau matikan " +
                        "pilihan \"Unduh hanya lewat Wi-Fi\" bila tetap " +
                        "ingin memakai kuota seluler."
                )
                .setPositiveButton(Lang.tr("Mengerti"), null)
                .show()
            return
        }
        murottalDownloadStatus = "Memeriksa ukuran unduhan..."
        updateMurottalInPlace(false)
        kotlin.concurrent.thread(name = "murottal-size") {
            val size = MurottalDownloads.remoteSize(
                MurottalLogic.surahAudioUrl(reciter, info.number)
            )
            runOnUiThread {
                murottalDownloadStatus = null
                val sizeLabel = if (size > 0) {
                    MurottalLogic.formatBytes(size)
                } else {
                    "ukuran belum diketahui"
                }
                val largeWarning = if (size > 0 &&
                    MurottalLogic.isLargeDownload(size)
                ) {
                    "\n\nUnduhan ini besar. Sebaiknya memakai Wi-Fi " +
                        "dan pastikan ruang penyimpanan cukup."
                } else {
                    ""
                }
                QiblatDialogBuilder(this)
                    .setTitle(Lang.tr("Unduh ${info.latinName}?"))
                    .setMessage(
                        "Bacaan ${reciter.displayName}, ukuran " +
                            "$sizeLabel. Setelah selesai, surah ini " +
                            "bisa didengar tanpa internet dan dapat " +
                            "dihapus kapan pun.$largeWarning"
                    )
                    .setPositiveButton(Lang.tr("Unduh")) { _, _ ->
                        startMurottalDownload(info, reciter)
                    }
                    .setNegativeButton(Lang.tr("Batal"), null)
                    .show()
                if (screen == Screen.QURAN_READ ||
                    screen == Screen.MUROTTAL_DETAIL) {
                    updateMurottalInPlace(false)
                }
            }
        }
    }

    private fun startMurottalDownload(
        info: SurahInfo, reciter: MurottalLogic.Reciter
    ) {
        murottalDownloading = true
        murottalDownloadStatus = "Mengunduh ${info.latinName}..."
        updateMurottalInPlace(false)
        kotlin.concurrent.thread(name = "murottal-download") {
            val error = MurottalDownloads.download(this, reciter, info.number) {
                    done, total ->
                val label = if (total > 0) {
                    "Mengunduh ${info.latinName}: " +
                        "${MurottalLogic.formatBytes(done)} dari " +
                        "${MurottalLogic.formatBytes(total)} " +
                        "(${MurottalLogic.progressPercent(
                            done.toInt().coerceAtLeast(0),
                            total.toInt().coerceAtLeast(1)
                        )}%)"
                } else {
                    "Mengunduh ${info.latinName}: " +
                        MurottalLogic.formatBytes(done)
                }
                runOnUiThread {
                    murottalDownloadStatus = label
                    if (screen == Screen.QURAN_READ ||
                        screen == Screen.MUROTTAL_DETAIL
                    ) {
                        updateMurottalInPlace(false)
                    }
                }
            }
            runOnUiThread {
                murottalDownloading = false
                murottalDownloadStatus = error
                    ?: "${info.latinName} selesai diunduh."
                toast(murottalDownloadStatus ?: "")
                if (screen == Screen.QURAN_READ ||
                    screen == Screen.MUROTTAL_DETAIL) {
                    updateMurottalInPlace(false)
                }
            }
        }
    }

    private fun showMurottalDownloadsDialog() {
        val downloaded = MurottalDownloads.downloadedSurahs(this)
        if (downloaded.isEmpty()) {
            toast("Belum ada unduhan murottal")
            return
        }
        val labels = downloaded.map { (reciter, surah) ->
            val size = MurottalDownloads.audioFile(this, reciter, surah).length()
            "${QuranData.surah(surah).latinName} • " +
                "${reciter.displayName.substringAfterLast(' ')} • " +
                MurottalLogic.formatBytes(size)
        }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Unduhan murottal"))
            .setMessage(
                "Ketuk satu unduhan untuk menghapusnya. Total: " +
                    MurottalLogic.formatBytes(
                        MurottalDownloads.totalBytes(this)
                    )
            )
            .setItems(labels) { _, which ->
                val (reciter, surah) = downloaded[which]
                MurottalDownloads.delete(this, reciter, surah)
                toast("Unduhan ${QuranData.surah(surah).latinName} dihapus")
                updateMurottalInPlace(false)
            }
            .setPositiveButton(Lang.tr("Hapus semua")) { _, _ ->
                MurottalDownloads.deleteAll(this)
                toast("Semua unduhan murottal dihapus")
                updateMurottalInPlace(false)
            }
            .setNegativeButton(Lang.tr("Tutup"), null)
            .show()
    }

    private fun permissionSummary(): V11Logic.PermissionSummary {
        val notifOk: Boolean? = if (Build.VERSION.SDK_INT >= 33) {
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val batteryOk: Boolean? = try {
            val pm = getSystemService(Context.POWER_SERVICE)
                as android.os.PowerManager
            pm.isIgnoringBatteryOptimizations(packageName)
        } catch (_: Exception) {
            null
        }
        val locationOk =
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        return V11Logic.PermissionSummary(
            notifications = notifOk,
            exactAlarm = AdhanScheduler.canScheduleExact(this),
            batteryUnrestricted = batteryOk,
            location = locationOk
        )
    }

    private fun showBatteryGuideDialog() {
        val brands = listOf(
            "Samsung", "Xiaomi / Redmi / POCO", "Oppo / Realme / OnePlus",
            "Vivo / iQOO", "Infinix / Tecno / itel", "Android lainnya"
        )
        val detected = V11Logic.batteryGuide(Build.MANUFACTURER, Build.BRAND)
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Panduan hemat baterai per merek"))
            .setMessage(
                "HP ini terdeteksi: ${Build.MANUFACTURER} ${Build.MODEL} " +
                    "(${detected.brandLabel}). Pilih merek untuk melihat " +
                    "langkahnya."
            )
            .setItems(brands.toTypedArray()) { _, which ->
                val guide = V11Logic.batteryGuide(brands[which], brands[which])
                val steps = guide.steps
                    .mapIndexed { index, step -> "${index + 1}. $step" }
                    .joinToString("\n\n")
                QiblatDialogBuilder(this)
                    .setTitle(Lang.tr("Hemat baterai ${guide.brandLabel}"))
                    .setMessage(Lang.tr("$steps\n\nCatatan: ${guide.note}"))
                    .setPositiveButton(Lang.tr("Buka pengaturan baterai")) { _, _ ->
                        openBatterySettings()
                    }
                    .setNegativeButton(Lang.tr("Tutup"), null)
                    .show()
            }
            .setNegativeButton(Lang.tr("Tutup"), null)
            .show()
    }

    private fun buildHelp(): View {
        val (scroll, col) = scrollColumn()
        val summary = permissionSummary()
        val guide = V11Logic.batteryGuide(Build.MANUFACTURER, Build.BRAND)

        col.addView(screenHeader("Bantuan & tentang") {
            goBackOr(Screen.SETTINGS)
        })
        col.addView(spacer(6))
        col.addView(text(
            "Qiblatku v${appVersionName()} • Jadwal Sholat & Arah Kiblat",
            15f, ink, bold = true
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(text(
            "Gratis, tanpa akun, tanpa iklan. Data ibadah tersimpan " +
                "di HP kamu. Internet hanya dipakai murottal saat " +
                "kamu memutar atau mengunduh audio.",
            12.5f, muted
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(spacer(14))
        col.addView(actionButton(
            "Lihat panduan lagi", R.drawable.ic_help, tealBg, Color.WHITE
        ) { showGuide(0) })
        col.addView(spacer(14))
        col.addView(developerEntryCard())
        col.addView(spacer(14))

        // Keadaan izin dan tombol perbaikannya.
        val permCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        permCard.addView(sectionHeader(R.drawable.ic_shield, "Keadaan izin"))
        permCard.addView(spacer(6))
        permCard.addView(text(
            if (summary.allImportantOk()) {
                "Semua izin penting sudah beres. Adzan siap berbunyi " +
                    "tepat waktu, termasuk saat aplikasi ditutup."
            } else {
                "Ada yang belum beres: " +
                    summary.missingLabels().joinToString(", ") +
                    ". Ketuk tombol di bawah untuk memperbaikinya."
            },
            12.5f, if (summary.allImportantOk()) greenText else muted,
            bold = summary.allImportantOk()
        ))
        permCard.addView(spacer(8))
        for (row in permissionRows()) permCard.addView(row)
        permCard.addView(spacer(10))
        permCard.addView(actionButton(
            "Izinkan notifikasi", R.drawable.ic_bell, cardColor, teal
        ) { ensureNotificationPermission() })
        permCard.addView(spacer(8))
        permCard.addView(actionButton(
            "Izinkan alarm tepat waktu", R.drawable.ic_alarm, cardColor, teal
        ) { openExactAlarmSettings() })
        permCard.addView(spacer(8))
        permCard.addView(actionButton(
            "Bebaskan dari hemat baterai", R.drawable.ic_battery,
            cardColor, teal
        ) { openBatterySettings() })
        permCard.addView(spacer(8))
        permCard.addView(actionButton(
            "Panduan hemat baterai ${guide.brandLabel}",
            R.drawable.ic_help, cardColor, ink
        ) { showBatteryGuideDialog() })
        permCard.addView(spacer(10))
        permCard.addView(text(adhanLogLabel(), 12.5f, muted))
        permCard.addView(spacer(10))
        permCard.addView(actionButton(
            "Uji adzan 1 menit lagi", R.drawable.ic_timer, tealBg, Color.WHITE
        ) {
            ensureNotificationPermission()
            AdhanScheduler.scheduleTest(this@MainActivity)
            toast("Adzan uji dijadwalkan 1 menit lagi — tutup aplikasi dari aplikasi terakhir")
            showScreen(Screen.HELP)
        })
        permCard.addView(spacer(10))
        permCard.addView(text(
            "Khusus Xiaomi/POCO (MIUI): Pengaturan > Aplikasi > " +
                "Kelola aplikasi > Qiblatku > Mulai otomatis: nyalakan. " +
                "Lalu Penghemat baterai: Tanpa batasan. Terakhir buka " +
                "aplikasi terakhir, tekan lama Qiblatku, lalu ketuk " +
                "ikon gembok agar tidak dibersihkan.",
            12.5f, muted
        ))
        permCard.addView(spacer(8))
        permCard.addView(text(
            "Bila aplikasi dihentikan paksa dari pengaturan HP, atau HP mati, adzan tidak bisa berbunyi sampai aplikasi dibuka lagi. Menutup dari aplikasi terakhir biasa tidak masalah.",
            12f, muted
        ))
        col.addView(permCard)
        col.addView(spacer(14))

        // Memperbarui lewat APK gratis.
        val updateCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        updateCard.addView(sectionHeader(R.drawable.ic_download, "Memperbarui aplikasi"))
        updateCard.addView(spacer(6))
        updateCard.addView(text(
            V11Logic.updateSteps
                .mapIndexed { index, step -> "${index + 1}. $step" }
                .joinToString("\n\n"),
            12.5f, muted
        ))
        col.addView(updateCard)
        col.addView(spacer(14))

        // Laporan masalah dan diagnostik sukarela.
        val reportCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        reportCard.addView(sectionHeader(R.drawable.ic_notes, "Laporkan masalah"))
        reportCard.addView(spacer(6))
        val crashSummary = CrashLog.summary(this)
        reportCard.addView(text(
            if (crashSummary.isEmpty()) {
                "Tidak ada catatan gangguan di HP ini. Bila ada " +
                    "masalah, bagikan laporan di bawah beserta " +
                    "tangkapan layar."
            } else {
                "Ada catatan gangguan tersimpan di HP ini. Kamu " +
                    "boleh membagikannya bila mau; tidak ada yang " +
                    "terkirim otomatis."
            },
            12.5f, muted
        ))
        reportCard.addView(spacer(10))
        reportCard.addView(actionButton(
            "Bagikan laporan masalah", R.drawable.ic_share,
            tealBg, Color.WHITE
        ) {
            val report = V11Logic.diagnosticReport(
                appVersion = appVersionName(),
                versionCode = appVersionCode(),
                androidVersion = Build.VERSION.RELEASE ?: "?",
                sdkInt = Build.VERSION.SDK_INT,
                manufacturer = Build.MANUFACTURER ?: "?",
                model = Build.MODEL ?: "?",
                permissions = summary,
                crashSummary = crashSummary,
                generatedAtLabel = dateLabel()
            )
            shareText(report, "Bagikan laporan masalah Qiblatku")
        })
        reportCard.addView(spacer(8))
        reportCard.addView(actionButton(
            "Bagikan contoh laporan masalah", R.drawable.ic_edit,
            cardColor, ink
        ) {
            shareText(
                V11Logic.bugReportTemplate(appVersionName()),
                "Bagikan contoh laporan masalah Qiblatku"
            )
        })
        if (crashSummary.isNotEmpty()) {
            reportCard.addView(spacer(8))
            reportCard.addView(actionButton(
                "Hapus catatan gangguan", R.drawable.ic_trash,
                cardColor, themed("#D64545")
            ) {
                CrashLog.clear(this)
                toast("Catatan gangguan dihapus")
                showScreen(Screen.HELP)
            })
        }
        reportCard.addView(spacer(10))
        reportCard.addView(text(
            "Laporan tidak memuat lokasi pribadi, data ibadah, " +
                "catatan, atau isi cadangan.",
            12f, muted
        ))
        col.addView(reportCard)
        col.addView(spacer(14))

        col.addView(actionButton(
            "Sumber & terima kasih", R.drawable.ic_info, cardColor, ink
        ) { showCreditsDialog() })
        col.addView(spacer(8))
        col.addView(text(
            "Terima kasih kepada semua penyedia sumber bacaan dan data.",
            12f, muted
        ))
        return scroll
    }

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
    private fun developerGradient(radiusDp: Float): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(tealBg, darkGreen)
        ).apply {
            cornerRadius = radiusDp * resources.displayMetrics.density
        }

    /** Kartu pintu masuk menonjol di Bantuan & tentang. */
    private fun developerEntryCard(): View {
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
                ImageView(this@MainActivity).apply {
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

    private fun developerChip(label: String): View =
        text(label, 10.5f, Color.WHITE, bold = true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.argb(46, 255, 255, 255))
                cornerRadius = 999f
                setStroke(dp(1), Color.argb(90, 242, 179, 61))
            }
            setPadding(dp(9), dp(5), dp(9), dp(5))
        }

    private fun buildDeveloper(): View {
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
                ImageView(this@MainActivity).apply {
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
    private fun developerContactCard(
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

    private data class ContactStyle(
        val iconRes: Int,
        val softBg: Int,
        val tint: Int,
        val desc: String
    )

    /** Buka tautan luar atas ketukan pengguna; gagal dengan sopan. */
    private fun openExternalUrl(url: String) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
            )
        } catch (_: Exception) {
            toast("Tidak ada aplikasi untuk membuka tautan ini di HP kamu")
        }
    }

    /** Email ke pengembang dengan subjek dan template terisi. */
    private fun openDeveloperEmail() {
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

    private fun copyDeveloperEmail() {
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

    private fun buildAsmaul(): View {
        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Asmaul Husna") { goBackOr(Screen.BELAJAR) })
        col.addView(spacer(6))
        col.addView(text(
            "99 nama Allah yang indah beserta artinya.",
            12.5f, muted
        ).apply { setPadding(dp(54), 0, 0, 0) })
        col.addView(spacer(12))
        col.addView(searchBox("Cari nama atau arti...", asmaulQuery) { query ->
            asmaulQuery = query
            refreshAsmaulList()
        })
        col.addView(spacer(12))
        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        asmaulListBox = listBox
        col.addView(listBox)
        refreshAsmaulList()
        return scroll
    }

    private fun refreshAsmaulList() {
        val box = asmaulListBox ?: return
        box.removeAllViews()
        val results = BelajarData.searchAsmaul(asmaulQuery)
        if (results.isEmpty()) {
            box.addView(text(
                "Nama tidak ditemukan. Coba kata lain.",
                13f, muted
            ).apply { gravity = Gravity.CENTER })
            return
        }
        // Grid simetris 3 kolom; sel kosong di baris terakhir agar
        // kolom tetap sama lebar.
        for (rowItems in results.chunked(3)) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (item in rowItems) {
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
                )
                lp.setMargins(dp(3), 0, dp(3), 0)
                row.addView(asmaulCell(item), lp)
            }
            repeat(3 - rowItems.size) {
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                lp.setMargins(dp(3), 0, dp(3), 0)
                row.addView(View(this), lp)
            }
            box.addView(row)
            box.addView(spacer(8))
        }
    }

    /** Sel Asmaul Husna: nomor, teks Arab, latin, arti — semua di tengah. */
    private fun asmaulCell(item: AsmaulHusna): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(cardColor, 18f)
            setPadding(dp(6), dp(12), dp(6), dp(12))
            minimumHeight = dp(118)
            contentDescription = Lang.tr("${item.latin}, ${item.meaning}")
        }
        cell.addView(text(item.number.toString(), 11f, muted, bold = true).apply {
            gravity = Gravity.CENTER
        })
        cell.addView(spacer(2))
        cell.addView(arabicText(item.arabic, 20f, greenText).apply {
            gravity = Gravity.CENTER
        })
        cell.addView(spacer(4))
        cell.addView(text(item.latin, 12.5f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 2
        })
        cell.addView(spacer(2))
        cell.addView(text(item.meaning, 11f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 3
        })
        return cell
    }

    // =====================================================================
    // Kalender penetapan Indonesia & imsakiyah (v2.4.0)
    // =====================================================================

    /** Chip label jujur: hijau "Resmi", emas "Perkiraan". */
    private fun resmiChip(entry: PenetapanLogic.Penetapan): View =
        text(entry.labelResmi(), 11.5f,
            if (entry.resmi) Color.WHITE else onGold, bold = true
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            background = roundedBg(
                if (entry.resmi) darkGreen else gold, 12f
            )
            setPadding(dp(10), dp(5), dp(10), dp(5))
            contentDescription = "Label ${entry.labelResmi()}"
        }

    /** Satu kartu penetapan terdekat: judul, tanggal, label, sumber. */
    private fun penetapanCard(entry: PenetapanLogic.Penetapan): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 20f)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            minimumHeight = dp(104)
            contentDescription = "${entry.judul()}, " +
                "${BelajarLogic.gregorianFullLabel(entry.date)}, " +
                "${entry.labelResmi()}. Sumber: ${entry.sumber}"
        }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val iconRes = when (entry.jenis) {
            JenisPenetapan.RAMADHAN -> R.drawable.ic_moon_star
            JenisPenetapan.SYAWAL -> R.drawable.ic_star
            JenisPenetapan.DZULHIJJAH -> R.drawable.ic_mosque
        }
        head.addView(
            iconCircle(iconRes, 40, 20, themed("#DFF3E4"), greenText),
            LinearLayout.LayoutParams(dp(40), dp(40))
        )
        val titles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        titles.addView(text(entry.judul(), 15f, ink, bold = true).apply {
            // Dua baris agar "Awal Ramadhan 1448 H" tidak terpotong
            // chip label pada layar 320dp.
            maxLines = 2
            setLineSpacing(0f, 1.15f)
        })
        titles.addView(text(
            BelajarLogic.gregorianFullLabel(entry.date), 13f, muted
        ).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END })
        head.addView(
            titles,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        head.addView(resmiChip(entry))
        card.addView(head)
        card.addView(spacer(6))
        card.addView(text("Sumber: ${entry.sumber}.", 11.5f, muted).apply {
            setLineSpacing(0f, 1.35f)
        })
        return card
    }

    /**
     * Bagian penetapan di layar Kalender: pilihan acuan ringkas,
     * tiga kartu penetapan terdekat, tombol imsakiyah, dan saklar
     * pengingat sidang isbat pemerintah.
     */
    private fun buildPenetapanSection(today: LocalDate): View {
        val settings = PenetapanSettings(this)
        val acuan = settings.acuan
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        box.addView(sectionHeader(
            R.drawable.ic_moon_star, "Penetapan awal bulan"
        ))
        box.addView(spacer(6))
        box.addView(text(
            "Pilih acuan tanggal Ramadhan, Idulfitri, dan Dzulhijjah. " +
                "Pilihan ini juga dipakai mode Ramadhan dan imsakiyah.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        box.addView(spacer(10))
        box.addView(segmentedRow(
            AcuanKalender.entries.map { it.label },
            AcuanKalender.entries.indexOf(acuan),
            // "Muhammadiyah" harus muat utuh pada 320dp.
            labelSize = 12f
        ) { index ->
            settings.acuan = AcuanKalender.entries[index]
            // Awal/akhir mode Ramadhan dapat bergeser mengikuti acuan.
            AdhanScheduler.scheduleAll(this)
            PrayerWidgets.updateAll(this)
            showScreen(Screen.HIJRI_CALENDAR)
        })
        box.addView(spacer(8))
        box.addView(text(
            when (acuan) {
                AcuanKalender.PEMERINTAH ->
                    "Mengikuti hasil sidang isbat Kementerian Agama. " +
                        "Tanggal yang belum ditetapkan berlabel Perkiraan " +
                        "sampai hasil sidang diumumkan."
                AcuanKalender.KHGT ->
                    "Mengikuti Kalender Hijriah Global Tunggal " +
                        "Muhammadiyah, yang ditetapkan jauh hari."
                AcuanKalender.PERKIRAAN ->
                    "Perhitungan kalender Hijriah di aplikasi. Dapat " +
                        "berbeda 1 hari dari penetapan resmi."
            },
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        box.addView(spacer(12))
        for ((index, entry) in
            PenetapanLogic.nearestAll(acuan, today).withIndex()) {
            if (index > 0) box.addView(spacer(8))
            box.addView(penetapanCard(entry))
        }
        box.addView(spacer(12))
        val period = PenetapanLogic.ramadanForImsakiyah(acuan, today)
        box.addView(actionButton(
            "Imsakiyah Ramadhan ${period.entry.hijriYear} H",
            R.drawable.ic_calendar, tealBg, Color.WHITE
        ) { showScreen(Screen.IMSAKIYAH) })
        box.addView(spacer(12))

        // Pengingat sidang isbat pemerintah.
        val reminderCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 20f)
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }
        reminderCard.addView(switchRow(
            "Pengingat sidang isbat", settings.isbatReminderEnabled
        ) { on ->
            settings.isbatReminderEnabled = on
            if (on) ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
            toast(
                if (on) "Pengingat sidang isbat aktif"
                else "Pengingat sidang isbat mati"
            )
            showScreen(Screen.HIJRI_CALENDAR)
        })
        val next = PenetapanLogic.nextIsbatReminder(
            System.currentTimeMillis()
        )
        reminderCard.addView(text(
            if (next != null) {
                "Kami ingatkan pukul 19.30, sehari sebelum perkiraan " +
                    "sidang isbat pemerintah. Berikutnya " +
                    "${BelajarLogic.gregorianFullLabel(
                        next.sidangPerkiraan.minusDays(1)
                    )} untuk ${next.entry.judul()}."
            } else {
                "Belum ada perkiraan sidang isbat berikutnya dalam " +
                    "paket data ini."
            },
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        box.addView(reminderCard)
        box.addView(spacer(10))
        box.addView(text(
            PenetapanLogic.paketLabel() +
                " Label Resmi hanya dipakai setelah penetapan terbit.",
            11.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        return box
    }

    /**
     * Layar imsakiyah sebulan Ramadhan terdekat menurut acuan
     * pilihan, untuk lokasi aktif: tanggal, imsak, Subuh, berbuka.
     * Dapat dibagikan sebagai teks dan gambar yang terbaca dicetak
     * hitam-putih.
     */
    private fun buildImsakiyah(): View {
        val (scroll, col) = scrollColumn()
        val today = LocalDate.now()
        val acuan = PenetapanSettings(this).acuan
        val ramadan = RamadanSettings(this)
        val period = PenetapanLogic.ramadanForImsakiyah(acuan, today)
        val entry = period.entry
        val rows = PenetapanLogic.imsakiyahRows(
            period, ramadan.imsakOffset
        ) { date -> timesForDate(date) }

        col.addView(screenHeader("Imsakiyah") {
            goBackOr(Screen.HIJRI_CALENDAR)
        })
        col.addView(spacer(12))

        // Ringkasan: bulan, tempat, awal Ramadhan + label + sumber.
        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(themed("#DFF3E4"), 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            text(
                "Ramadhan ${entry.hijriYear} H", 18f, ink, bold = true
            ).apply { maxLines = 1 },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        head.addView(resmiChip(entry))
        summary.addView(head)
        summary.addView(spacer(4))
        summary.addView(text(locationTitle(), 13.5f, greenText, bold = true))
        summary.addView(spacer(2))
        summary.addView(text(
            "Awal Ramadhan ${BelajarLogic.gregorianFullLabel(entry.date)} " +
                "menurut acuan ${acuan.label}.",
            13f, ink
        ).apply { setLineSpacing(0f, 1.35f) })
        summary.addView(spacer(2))
        summary.addView(text(
            "Sumber: ${entry.sumber}. ${PenetapanLogic.paketLabel()}",
            11.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        if (!entry.resmi) {
            summary.addView(spacer(6))
            summary.addView(text(
                "Awal Ramadhan masih perkiraan dan dapat berubah " +
                    "1 hari mengikuti penetapan resmi.",
                12.5f, themed("#9A6B12"), bold = true
            ).apply { setLineSpacing(0f, 1.35f) })
        }
        col.addView(summary)
        col.addView(spacer(14))

        // Tabel sebulan: lima kolom simetris.
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(10), dp(12), dp(10), dp(12))
        }
        fun tableRow(
            values: List<String>, bold: Boolean, color: Int, bg: Int?
        ): View {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (bg != null) background = roundedBg(bg, 12f)
                setPadding(dp(2), dp(7), dp(2), dp(7))
            }
            val weights = listOf(0.55f, 1.45f, 0.85f, 0.85f, 0.95f)
            for ((index, value) in values.withIndex()) {
                row.addView(
                    text(
                        value,
                        (if (compact) 11f else 12.5f) /
                            PersonalizationSettings(this).fontScale
                                .coerceAtLeast(1f),
                        color, bold = bold
                    ).apply {
                        gravity = Gravity.CENTER
                        maxLines = 1
                    },
                    LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT,
                        weights[index]
                    )
                )
            }
            return row
        }
        card.addView(tableRow(
            listOf("Hari", "Tanggal", "Imsak", "Subuh", "Berbuka"),
            bold = true, color = teal, bg = null
        ))
        val dayShort = listOf(
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
        )
        val monthShort = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        for (row in rows) {
            val isToday = row.date == today
            card.addView(tableRow(
                listOf(
                    row.dayIndex.toString(),
                    "${dayShort[row.date.dayOfWeek.value - 1]}, " +
                        "${row.date.dayOfMonth} " +
                        monthShort[row.date.monthValue - 1],
                    formatMinutes(row.imsakMinutes),
                    formatMinutes(row.subuhMinutes),
                    formatMinutes(row.berbukaMinutes)
                ),
                bold = isToday,
                color = if (isToday) greenText else ink,
                bg = if (isToday) themed("#DFF3E4") else null
            ))
        }
        col.addView(card)
        col.addView(spacer(14))
        col.addView(actionButton(
            "Bagikan Gambar", R.drawable.ic_share, tealBg, Color.WHITE
        ) { shareImsakiyahImage(period, rows) })
        col.addView(spacer(10))
        col.addView(actionButton(
            "Bagikan Teks", R.drawable.ic_notes,
            themed("#EAF4F2"), teal
        ) {
            shareText(
                PenetapanLogic.imsakiyahText(period, locationTitle(), rows),
                "Bagikan imsakiyah"
            )
        })
        col.addView(spacer(12))
        col.addView(text(
            "Jam untuk ${locationTitle()}. Imsak adalah Subuh " +
                "dikurangi ${ramadan.imsakOffset} menit sesuai " +
                "pengaturan Ramadhan. Gambar dibuat di perangkat " +
                "dengan warna hitam-putih agar terbaca saat dicetak.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        return scroll
    }

    /** Bagikan gambar imsakiyah hitam-putih dari cache aplikasi. */
    private fun shareImsakiyahImage(
        period: PenetapanLogic.RamadanPeriod,
        rows: List<PenetapanLogic.ImsakRow>
    ) {
        try {
            val bitmap = drawImsakiyahBitmap(period, rows)
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val fileName = "imsakiyah-${period.entry.hijriYear}.png"
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = ShareProvider.uriFor(fileName)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Bagikan imsakiyah"))
        } catch (e: Exception) {
            toast("Gagal membuat gambar imsakiyah. Coba Bagikan Teks.")
        }
    }

    /**
     * Gambar imsakiyah hitam di atas putih (terbaca dicetak
     * hitam-putih): kepala gelap, baris bergantian abu sangat muda,
     * teks selalu hitam.
     */
    private fun drawImsakiyahBitmap(
        period: PenetapanLogic.RamadanPeriod,
        rows: List<PenetapanLogic.ImsakRow>
    ): Bitmap {
        val entry = period.entry
        val width = 1080
        val headerH = 330
        val rowH = 58
        val footerH = 90
        val height = headerH + rowH * (rows.size + 1) + footerH
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val black = Color.parseColor("#1A1A1A")

        paint.color = Color.WHITE
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Kepala gelap: judul, tempat, awal + label, sumber.
        paint.color = black
        canvas.drawRoundRect(
            RectF(36f, 36f, width - 36f, headerH - 24f), 36f, 36f, paint
        )
        paint.color = Color.WHITE
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 54f
        canvas.drawText(
            "Imsakiyah Ramadhan ${entry.hijriYear} H", 72f, 116f, paint
        )
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 38f
        val place = locationTitle().let {
            if (it.length > 40) it.take(40) + "..." else it
        }
        canvas.drawText(place, 72f, 172f, paint)
        paint.textSize = 34f
        canvas.drawText(
            "Awal Ramadhan " +
                BelajarLogic.gregorianFullLabel(entry.date) +
                " (${entry.labelResmi()})",
            72f, 224f, paint
        )
        paint.textSize = 28f
        paint.color = Color.parseColor("#D9D9D9")
        val sumber = "Acuan ${entry.acuan.label} - ${entry.sumber}"
        canvas.drawText(
            if (sumber.length > 62) sumber.take(62) + "..." else sumber,
            72f, 270f, paint
        )

        // Kolom: hari sempit, tanggal lebar, tiga jam sama lebar.
        val left = 48f
        val colWidths = listOf(110f, 330f, 180f, 180f, 184f)
        fun colCenter(index: Int): Float =
            left + colWidths.take(index).sum() + colWidths[index] / 2

        paint.textAlign = Paint.Align.CENTER
        var y = headerH + rowH * 0.68f
        paint.color = black
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 34f
        val headers = listOf("Hari", "Tanggal", "Imsak", "Subuh", "Berbuka")
        for ((index, header) in headers.withIndex()) {
            canvas.drawText(header, colCenter(index), y, paint)
        }
        // Garis bawah kepala tabel.
        paint.strokeWidth = 3f
        canvas.drawLine(
            36f, headerH + rowH - 6f, width - 36f,
            headerH + rowH - 6f, paint
        )

        val today = LocalDate.now()
        val dayShort = listOf(
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
        )
        val monthShort = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November",
            "Desember"
        )
        paint.textSize = 34f
        for ((rowIndex, row) in rows.withIndex()) {
            val top = headerH + rowH * (rowIndex + 1)
            val isToday = row.date == today
            if (isToday || rowIndex % 2 == 1) {
                paint.color = Color.parseColor(
                    if (isToday) "#D9D9D9" else "#F0F0F0"
                )
                canvas.drawRoundRect(
                    RectF(36f, top + 4f, width - 36f, top + rowH - 4f),
                    20f, 20f, paint
                )
            }
            paint.color = black
            paint.typeface =
                if (isToday) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val baseline = top + rowH * 0.68f
            val values = listOf(
                row.dayIndex.toString(),
                "${dayShort[row.date.dayOfWeek.value - 1]}, " +
                    "${row.date.dayOfMonth} " +
                    monthShort[row.date.monthValue - 1],
                formatMinutes(row.imsakMinutes),
                formatMinutes(row.subuhMinutes),
                formatMinutes(row.berbukaMinutes)
            )
            for ((index, value) in values.withIndex()) {
                canvas.drawText(value, colCenter(index), baseline, paint)
            }
        }

        paint.color = Color.parseColor("#444444")
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 28f
        val catatan = if (entry.resmi) {
            "Qiblatku - Jadwal Sholat & Arah Kiblat"
        } else {
            "Awal Ramadhan masih perkiraan, dapat berubah 1 hari. " +
                "Qiblatku"
        }
        canvas.drawText(catatan, width / 2f, height - 36f, paint)
        return bitmap
    }

    /**
     * Kalender ganda Masehi & Hijriah (v1.0.1).
     *
     * Koreksi pengguna: kalender yang hanya Hijriah membuat orang
     * awam bingung. Sekarang Masehi adalah tampilan awal dan paling
     * menonjol, Hijriah menjadi pilihan kedua; setiap sel selalu
     * menampilkan kedua tanggal (utama besar, pasangan kecil),
     * kepala menyebut kedua kalender, dan ketuk tanggal memberi
     * rincian bahasa sederhana.
     */
    private fun buildHijriCalendar(): View {
        val today = LocalDate.now()
        val todayHijri = BelajarLogic.hijriOf(today)
        if (calGregorianYear == 0) {
            calGregorianYear = today.year
            calGregorianMonth = today.monthValue
        }
        if (hijriYear == 0) {
            hijriYear = todayHijri.year
            hijriMonth = todayHijri.month
        }
        val selected = calendarSelectedDate ?: today
        val days = if (calendarGregorianMode) {
            BelajarLogic.gregorianMonthDays(calGregorianYear, calGregorianMonth)
        } else {
            BelajarLogic.hijriMonthDays(hijriYear, hijriMonth)
        }
        val firstDate = days.first().date
        val lastDate = days.last().date
        val leadingBlanks = firstDate.dayOfWeek.value - 1
        val primaryTitle = if (calendarGregorianMode) {
            "${BelajarLogic.GREGORIAN_MONTHS[calGregorianMonth - 1]} " +
                "$calGregorianYear"
        } else {
            "${BelajarLogic.HIJRI_MONTHS[hijriMonth - 1]} $hijriYear H"
        }
        val secondaryTitle = if (calendarGregorianMode) {
            "Bertepatan dengan " +
                BelajarLogic.hijriRangeLabel(firstDate, lastDate)
        } else {
            "Bertepatan dengan " +
                BelajarLogic.gregorianRangeLabel(firstDate, lastDate)
        }

        val (scroll, col) = scrollColumn()
        col.addView(screenHeader("Kalender") { goBackOr(Screen.BELAJAR) })
        col.addView(spacer(6))
        col.addView(text(
            "Hari ini ${BelajarLogic.gregorianFullLabel(today)}, " +
                "bertepatan dengan ${todayHijri.label()}. Tanggal " +
                "Hijriah hasil perhitungan dapat berbeda 1 hari " +
                "dari penetapan resmi.",
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(14))

        // Penetapan awal bulan Indonesia (v2.4.0): pilihan acuan,
        // kartu penetapan terdekat, imsakiyah, pengingat sidang
        // isbat. Kalender Masehi-Hijriah lama tetap di bawahnya.
        col.addView(buildPenetapanSection(today))
        col.addView(spacer(18))
        col.addView(sectionHeader(
            R.drawable.ic_calendar, "Kalender Masehi & Hijriah"
        ))
        col.addView(spacer(10))

        // Pilihan tampilan: Masehi (awal) | Hijriah, sama lebar.
        col.addView(segmentedRow(
            listOf("Masehi", "Hijriah"),
            if (calendarGregorianMode) 0 else 1
        ) { index ->
            calendarGregorianMode = index == 0
            showScreen(Screen.HIJRI_CALENDAR)
        })
        col.addView(spacer(12))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        // Kepala bulan: panah kiri | nama bulan di tengah | panah kanan
        val headRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        headRow.addView(
            navArrowButton(R.drawable.ic_chevron_left, "Bulan sebelumnya") {
                shiftCalendarMonth(-1)
                showScreen(Screen.HIJRI_CALENDAR)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        titleBox.addView(text(primaryTitle, 17f, ink, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        })
        titleBox.addView(text(secondaryTitle, 11.5f, muted).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        headRow.addView(
            titleBox,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        headRow.addView(
            navArrowButton(R.drawable.ic_chevron_right, "Bulan berikutnya") {
                shiftCalendarMonth(1)
                showScreen(Screen.HIJRI_CALENDAR)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        card.addView(headRow)
        card.addView(spacer(10))

        // Nama hari: 7 kolom sama lebar, Senin sebagai awal.
        val dayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val dayRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (name in dayNames) {
            dayRow.addView(
                text(name, 11.5f, muted, bold = true).apply {
                    gravity = Gravity.CENTER
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        card.addView(dayRow)
        card.addView(spacer(6))

        // Grid: angka besar tanggal utama, angka kecil pasangannya.
        val cells = mutableListOf<BelajarLogic.CalendarDay?>()
        repeat(leadingBlanks) { cells += null }
        cells += days
        while (cells.size % 7 != 0) cells += null
        for (rowCells in cells.chunked(7)) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (day in rowCells) {
                val lp = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                lp.setMargins(dp(2), dp(2), dp(2), dp(2))
                row.addView(
                    calendarDayCell(day, today, selected), lp
                )
            }
            card.addView(row)
        }
        card.addView(spacer(10))
        card.addView(text(
            if (calendarGregorianMode) {
                "Angka besar tanggal Masehi, angka kecil tanggal " +
                    "Hijriah. Sel hijau tua: hari ini. Titik emas: " +
                    "hari penting Islam. Sel hijau muda: Ayyamul " +
                    "Bidh, puasa sunnah tanggal 13-15 Hijriah. " +
                    "Ketuk tanggal untuk melihat rinciannya."
            } else {
                "Angka besar tanggal Hijriah, angka kecil tanggal " +
                    "Masehi. Sel hijau tua: hari ini. Titik emas: " +
                    "hari penting Islam. Sel hijau muda: Ayyamul " +
                    "Bidh, puasa sunnah tanggal 13-15 Hijriah. " +
                    "Ketuk tanggal untuk melihat rinciannya."
            },
            11.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(card)
        col.addView(spacer(14))

        // Rincian tanggal terpilih, bahasa sederhana.
        col.addView(calendarDetailCard(selected, today))
        col.addView(spacer(14))

        val important = days.filter { it.importantName != null }
        if (important.isNotEmpty()) {
            col.addView(sectionHeader(
                R.drawable.ic_star, "Hari penting bulan ini"
            ))
            col.addView(spacer(8))
            for (day in important) {
                col.addView(belajarMenuRow(
                    R.drawable.ic_star, day.importantName.orEmpty(),
                    "${BelajarLogic.gregorianFullLabel(day.date)} • " +
                        day.hijri.label(),
                    "#FFF3D6", themed("#9A6B12")
                ) {
                    calendarSelectedDate = day.date
                    showScreen(Screen.HIJRI_CALENDAR)
                })
                col.addView(spacer(8))
            }
        }
        col.addView(actionButton(
            "Hari Ini", R.drawable.ic_calendar, tealBg, Color.WHITE
        ) {
            calGregorianYear = today.year
            calGregorianMonth = today.monthValue
            hijriYear = todayHijri.year
            hijriMonth = todayHijri.month
            calendarSelectedDate = today
            showScreen(Screen.HIJRI_CALENDAR)
        })
        return scroll
    }

    /** Geser bulan kalender sesuai mode tampilan yang aktif. */
    private fun shiftCalendarMonth(delta: Int) {
        if (calendarGregorianMode) {
            val ym = java.time.YearMonth.of(calGregorianYear, calGregorianMonth)
                .plusMonths(delta.toLong())
            calGregorianYear = ym.year
            calGregorianMonth = ym.monthValue
        } else {
            var month = hijriMonth + delta
            var year = hijriYear
            if (month < 1) {
                month = 12
                year -= 1
            } else if (month > 12) {
                month = 1
                year += 1
            }
            hijriMonth = month
            hijriYear = year
        }
    }

    /** Satu sel kalender ganda; ketuk untuk rincian tanggal. */
    private fun calendarDayCell(
        day: BelajarLogic.CalendarDay?,
        today: LocalDate,
        selected: LocalDate
    ): View {
        if (day == null) return View(this)
        val isToday = day.date == today
        val isSelected = day.date == selected
        val primary = if (calendarGregorianMode) {
            day.date.dayOfMonth
        } else {
            day.hijri.day
        }
        val secondary = if (calendarGregorianMode) {
            day.hijri.day
        } else {
            day.date.dayOfMonth
        }
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundedBg(
                when {
                    isToday -> tealBg
                    isSelected -> themed("#FFF3D6")
                    day.isAyyamulBidh -> themed("#DFF3E4")
                    else -> themed("#FBF3E2")
                }, 14f
            )
            setPadding(dp(2), dp(7), dp(2), dp(7))
            minimumHeight = dp(52)
            contentDescription =
                "${BelajarLogic.gregorianFullLabel(day.date)}, " +
                    day.hijri.label() +
                    (day.importantName?.let { ", $it" } ?: "") +
                    if (isToday) ", hari ini" else ""
            isClickable = true
            isFocusable = true
            setOnClickListener {
                calendarSelectedDate = day.date
                showScreen(Screen.HIJRI_CALENDAR)
            }
        }
        cell.addView(text(
            primary.toString(), 15f,
            if (isToday) Color.WHITE else ink,
            bold = isToday || isSelected || day.importantName != null
        ).apply { gravity = Gravity.CENTER })
        cell.addView(text(
            secondary.toString(), 10f,
            if (isToday) themed("#CFE8D8") else muted
        ).apply { gravity = Gravity.CENTER })
        if (day.importantName != null) {
            val dot = View(this).apply {
                background = roundedBg(gold, 3f)
            }
            val dotLp = LinearLayout.LayoutParams(dp(6), dp(6))
            dotLp.setMargins(0, dp(3), 0, 0)
            cell.addView(dot, dotLp)
        }
        return cell
    }

    /** Kartu rincian satu tanggal: kedua kalender + keterangan. */
    private fun calendarDetailCard(date: LocalDate, today: LocalDate): View {
        val day = BelajarLogic.calendarDay(date)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(themed("#EAF4F2"), 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        card.addView(text(
            if (date == today) "HARI INI" else "TANGGAL DIPILIH",
            11.5f, teal, bold = true
        ))
        card.addView(spacer(6))
        card.addView(text(
            BelajarLogic.gregorianFullLabel(date), 17f, ink, bold = true
        ))
        card.addView(spacer(2))
        card.addView(text(
            "Bertepatan dengan ${day.hijri.label()} " +
                "(kalender Islam).",
            13f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        val notes = mutableListOf<String>()
        day.importantName?.let { notes += "Hari penting: $it." }
        if (day.isAyyamulBidh) {
            notes += "Ayyamul Bidh: puasa sunnah tanggal 13-15 " +
                "Hijriah."
        }
        BelajarLogic.fastingReason(date)?.let {
            if (!day.isAyyamulBidh || it != "Ayyamul Bidh") {
                notes += "Puasa sunnah: $it."
            }
        }
        if (notes.isNotEmpty()) {
            card.addView(spacer(6))
            card.addView(text(notes.joinToString(" "), 13f, greenText).apply {
                setLineSpacing(0f, 1.35f)
            })
        }
        return card
    }

    // =====================================================================
    // Mode Ramadhan & kalkulator zakat (v1.0)
    // =====================================================================

    /** Kartu Ramadhan di Beranda: imsak, Subuh, berbuka sama lebar. */
    private fun buildRamadanHomeCard(): View {
        val settings = RamadanSettings(this)
        val today = todayTimes()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(themed("#DFF3E4"), 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            contentDescription = Lang.tr("Buka mode Ramadhan")
            isClickable = true
            isFocusable = true
            setOnClickListener { showScreen(Screen.RAMADAN) }
        }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(
            icon(R.drawable.ic_moon_star, 22, greenText, null),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        head.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        head.addView(text("Ramadhan", 16f, ink, bold = true).apply {
            maxLines = 1
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        head.addView(
            icon(R.drawable.ic_chevron_right, 22, muted, null),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        card.addView(head)
        card.addView(spacer(10))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val cells = listOf(
            "Imsak" to formatMinutes(
                RamadanLogic.imsakMinutes(today[0], settings.imsakOffset)
            ),
            "Subuh" to formatMinutes(today[0]),
            "Berbuka" to formatMinutes(today[4])
        )
        for ((index, cell) in cells.withIndex()) {
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                background = roundedBg(cardColor, 16f)
                setPadding(dp(4), dp(10), dp(4), dp(10))
            }
            box.addView(text(cell.second, 16f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            })
            box.addView(text(cell.first, 11.5f, muted).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            })
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            when (index) {
                0 -> lp.setMargins(0, 0, dp(4), 0)
                1 -> lp.setMargins(dp(4), 0, dp(4), 0)
                else -> lp.setMargins(dp(4), 0, 0, 0)
            }
            row.addView(box, lp)
        }
        card.addView(row)
        card.addView(spacer(8))
        val bannerText = text("", 13f, greenText, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        ramadanBannerText = bannerText
        card.addView(bannerText)
        return card
    }

    /** Perbarui teks hitung mundur imsak/berbuka di kartu Beranda. */
    private fun updateRamadanBanner() {
        val view = ramadanBannerText ?: return
        val settings = RamadanSettings(this)
        val today = LocalDate.now()
        val event = RamadanLogic.nextEvent(
            System.currentTimeMillis(), todayTimes(), timesForOffset(1),
            settings.imsakOffset,
            settings.isActive(today), settings.isActive(today.plusDays(1))
        )
        view.text = if (event == null) {
            "Semoga puasanya lancar"
        } else {
            val left = ScheduleLogic.countdownLabel(
                System.currentTimeMillis(), event.triggerMillis
            )
            "${event.label} $left"
        }
    }

    private fun buildRamadan(): View {
        val (scroll, col) = scrollColumn()
        val settings = RamadanSettings(this)
        val today = LocalDate.now()
        val active = settings.isActive(today)
        col.addView(screenHeader("Ramadhan") { goBackOr(Screen.HOME) })
        col.addView(spacer(6))
        col.addView(text(
            "Hari ini ${BelajarLogic.hijriOf(today).label()}. Mode " +
                if (active) {
                    "Ramadhan aktif."
                } else {
                    "Ramadhan tidak aktif; nyalakan manual di bawah " +
                        "untuk mencoba atau bila penetapan berbeda."
                } +
                " " + PenetapanLogic.modeSourceLabel(
                    PenetapanSettings(this).acuan, today
                ),
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(14))
        col.addView(buildRamadanHomeCard())
        col.addView(spacer(12))
        val imsakPeriod = PenetapanLogic.ramadanForImsakiyah(
            PenetapanSettings(this).acuan, today
        )
        col.addView(actionButton(
            "Imsakiyah Ramadhan ${imsakPeriod.entry.hijriYear} H",
            R.drawable.ic_calendar, tealBg, Color.WHITE
        ) { showScreen(Screen.IMSAKIYAH) })
        col.addView(spacer(16))

        // Pengaturan mode, imsak, pengingat sahur/berbuka
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        card.addView(sectionHeader(R.drawable.ic_moon_star, "Mode & pengingat"))
        card.addView(spacer(10))
        card.addView(segmentedRow(
            listOf("Otomatis", "Nyala", "Mati"),
            RamadanMode.entries.indexOf(settings.mode)
        ) { index ->
            settings.mode = RamadanMode.entries[index]
            AdhanScheduler.scheduleAll(this)
            PrayerWidgets.updateAll(this)
            showScreen(Screen.RAMADAN)
        })
        card.addView(spacer(6))
        card.addView(text(
            "Otomatis mengikuti acuan kalender pilihanmu di layar " +
                "Kalender (Pemerintah, Muhammadiyah, atau perkiraan). " +
                "Nyala/Mati manual untuk uji dan perbedaan penetapan.",
            12f, muted
        ))
        card.addView(spacer(8))
        card.addView(choiceRow(
            "Imsak sebelum Subuh", "${settings.imsakOffset} mnt",
            "Jeda imsak sebelum Subuh"
        ) {
            showMinutesDialog(
                "Imsak sebelum Subuh", listOf(0, 5, 10, 15, 20),
                settings.imsakOffset
            ) { chosen ->
                settings.imsakOffset = chosen
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.RAMADAN)
            }
        })
        card.addView(choiceRow(
            "Pengingat sahur", minutesLabel(settings.sahurReminderMinutes),
            "Pengingat sahur sebelum imsak"
        ) {
            showMinutesDialog(
                "Pengingat sahur sebelum imsak",
                RamadanLogic.SAHUR_CHOICES, settings.sahurReminderMinutes
            ) { chosen ->
                settings.sahurReminderMinutes = chosen
                ensureNotificationPermission()
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.RAMADAN)
            }
        })
        card.addView(switchRow(
            "Pengingat berbuka", settings.berbukaReminderEnabled
        ) { on ->
            settings.berbukaReminderEnabled = on
            ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
        })
        card.addView(text(
            "Pengingat sahur dan berbuka berbunyi meski aplikasi " +
                "ditutup, selama mode Ramadhan aktif.",
            12f, muted
        ))
        col.addView(card)
        col.addView(spacer(16))

        // Tracker puasa & tarawih
        col.addView(buildRamadanTracker())
        return scroll
    }

    /** Baris label + chip pilihan sama seperti Pengaturan. */
    private fun choiceRow(
        label: String, value: String, description: String, onClick: () -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
        }
        row.addView(
            text(label, 15f, ink).apply { maxLines = 2 },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(
            choiceChip(value, description, onClick),
            LinearLayout.LayoutParams(dp(92), dp(44))
        )
        return row
    }

    private fun buildRamadanTracker(): View {
        val store = store()
        val date = ramadanDate
        val day = store.ramadanDay(date)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        card.addView(sectionHeader(R.drawable.ic_tracker, "Tracker puasa"))
        card.addView(spacer(10))

        // Navigasi tanggal: panah | label | panah (simetris)
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(themed("#F1E4C8"), 18f)
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }
        nav.addView(
            navArrowButton(R.drawable.ic_chevron_left, "Hari sebelumnya") {
                ramadanDate = ramadanDate.minusDays(1)
                showScreen(Screen.RAMADAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        val dateBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        dateBox.addView(text(
            trackerDateLabel(date, LocalDate.now()), 15f, ink, bold = true
        ).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        dateBox.addView(text(
            BelajarLogic.hijriOf(date).label(), 11.5f, muted
        ).apply { gravity = Gravity.CENTER; maxLines = 1 })
        nav.addView(
            dateBox,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        nav.addView(
            navArrowButton(R.drawable.ic_chevron_right, "Hari berikutnya") {
                ramadanDate = ramadanDate.plusDays(1)
                showScreen(Screen.RAMADAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        card.addView(nav)
        card.addView(spacer(12))

        card.addView(text("Puasa hari ini", 13f, muted, bold = true))
        card.addView(spacer(6))
        card.addView(segmentedRow(
            listOf("Puasa", "Tidak", "Qadha", "Kosong"),
            when (day.fastStatus) {
                RamadanLogic.FAST_PUASA -> 0
                RamadanLogic.FAST_TIDAK -> 1
                RamadanLogic.FAST_QADHA -> 2
                else -> 3
            }
        ) { index ->
            val status = listOf(
                RamadanLogic.FAST_PUASA, RamadanLogic.FAST_TIDAK,
                RamadanLogic.FAST_QADHA, RamadanLogic.FAST_KOSONG
            )[index]
            store.setRamadanDay(date, day.copy(fastStatus = status))
            showScreen(Screen.RAMADAN)
        })
        card.addView(spacer(12))
        card.addView(text("Tarawih malam ini", 13f, muted, bold = true))
        card.addView(spacer(6))
        card.addView(segmentedRow(
            listOf("Sudah", "Tidak", "Belum"),
            when (day.tarawihStatus) {
                RamadanLogic.TARAWIH_SUDAH -> 0
                RamadanLogic.TARAWIH_TIDAK -> 1
                else -> 2
            }
        ) { index ->
            val status = listOf(
                RamadanLogic.TARAWIH_SUDAH, RamadanLogic.TARAWIH_TIDAK,
                RamadanLogic.TARAWIH_BELUM
            )[index]
            store.setRamadanDay(date, day.copy(tarawihStatus = status))
            showScreen(Screen.RAMADAN)
        })
        card.addView(spacer(8))
        card.addView(choiceRow(
            "Rakaat tarawih", "${day.tarawihRakaat} rakaat",
            "Jumlah rakaat tarawih"
        ) {
            val choices = listOf(0, 8, 11, 20, 23)
            val labels = choices.map { "$it rakaat" }.toTypedArray()
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Rakaat tarawih"))
                .setSingleChoiceItems(labels, choices.indexOf(day.tarawihRakaat)) {
                        dialog, which ->
                    dialog.dismiss()
                    store.setRamadanDay(
                        date,
                        day.copy(
                            tarawihRakaat = choices[which],
                            tarawihStatus = if (choices[which] > 0) {
                                RamadanLogic.TARAWIH_SUDAH
                            } else {
                                day.tarawihStatus
                            }
                        )
                    )
                    showScreen(Screen.RAMADAN)
                }
                .setNegativeButton(Lang.tr("Batal"), null)
                .show()
        })

        // Ringkasan bulan Ramadhan tahun Hijriah tanggal terpilih
        val hijri = BelajarLogic.hijriOf(date)
        val start = BelajarLogic.gregorianOf(hijri.year, 9, 1)
        val end = BelajarLogic.gregorianOf(
            hijri.year, 9, BelajarLogic.hijriMonthLength(hijri.year, 9)
        )
        val logs = store.ramadanBetween(start, end)
        val fastCount = logs.values.count {
            it.fastStatus == RamadanLogic.FAST_PUASA
        }
        val tarawihCount = logs.values.count {
            it.tarawihStatus == RamadanLogic.TARAWIH_SUDAH
        }
        card.addView(spacer(8))
        card.addView(text(
            "Ramadhan ${hijri.year} H: $fastCount hari puasa, " +
                "$tarawihCount malam tarawih tercatat. Pelan-pelan, " +
                "semoga istiqamah.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        card.addView(spacer(8))

        // Catatan qadha puasa dengan stepper simetris
        val debt = store.ramadanQadhaDebt()
        val debtRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
        }
        debtRow.addView(
            text("Catatan qadha puasa", 15f, ink).apply { maxLines = 2 },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        debtRow.addView(
            stepperButton("-", "Kurangi catatan qadha puasa") {
                store.setRamadanQadhaDebt(debt - 1)
                showScreen(Screen.RAMADAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        debtRow.addView(
            text("$debt hari", 15f, ink, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 1
            },
            LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        debtRow.addView(
            stepperButton("+", "Tambah catatan qadha puasa") {
                store.setRamadanQadhaDebt(debt + 1)
                showScreen(Screen.RAMADAN)
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )
        card.addView(debtRow)
        card.addView(text(
            "Menandai hari sebagai Qadha mengurangi catatan ini satu. " +
                "Tersimpan di HP ini dan ikut cadangan.",
            12f, muted
        ))
        return card
    }

    // ---- Kalkulator zakat ----

    private fun parseMoneyInput(value: String): Double =
        value.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0

    /** Masukan angka berlabel dengan target sentuh besar. */
    private fun numberInput(
        label: String, initial: String, decimal: Boolean,
        onChange: (String) -> Unit
    ): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        box.addView(text(label, 13f, muted, bold = true))
        box.addView(spacer(4))
        val input = EditText(this).apply {
            setText(initial)
            hint = "0"
            textSize = 16f
            setTextColor(ink)
            setHintTextColor(muted)
            background = roundedBg(themed("#F1E4C8"), 14f)
            inputType = InputType.TYPE_CLASS_NUMBER or
                if (decimal) InputType.TYPE_NUMBER_FLAG_DECIMAL else 0
            maxLines = 1
            setPadding(dp(14), dp(12), dp(14), dp(12))
            contentDescription = label
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, a: Int, b: Int, c: Int
                ) {}
                override fun onTextChanged(
                    s: CharSequence?, a: Int, b: Int, c: Int
                ) {}
                override fun afterTextChanged(s: Editable?) {
                    onChange(s?.toString() ?: "")
                }
            })
        }
        box.addView(input)
        return box
    }

    /**
     * Kartu hasil zakat (v2.7.2): hijau Qiblatku, angka hasil
     * menghitung naik dengan animasi halus, status wajib/belum,
     * lalu langkah hitung bernomor bahasa awam. Ukuran huruf
     * mengikuti pengaturan huruf aplikasi (sp).
     */
    private fun zakatResultCard(
        status: String,
        wajib: Boolean,
        duePrefix: String,
        dueAmount: Double,
        dueSuffix: String,
        steps: List<String>
    ): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(darkGreen, 24f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(
            text("Zakat yang dikeluarkan", 12.5f, goldOnGreen, bold = true)
                .apply { maxLines = 1 },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        topRow.addView(text(
            if (wajib) "Mencapai nisab" else "Belum wajib",
            11.5f, onGold, bold = true
        ).apply {
            maxLines = 1
            background = roundedBg(gold, 999f)
            setPadding(dp(10), dp(5), dp(10), dp(5))
        })
        card.addView(topRow)
        card.addView(spacer(6))
        val dueText = text(
            duePrefix + ZakatLogic.formatRupiah(dueAmount) + dueSuffix,
            26f, Color.WHITE, bold = true
        ).apply { maxLines = 2 }
        card.addView(dueText)
        // Animasi angka menghitung naik 0 -> hasil, sekali tampil.
        if (dueAmount > 0 && animationsEnabled()) {
            val animator = android.animation.ValueAnimator.ofFloat(
                0f, dueAmount.toFloat()
            )
            animator.duration = 900L
            animator.interpolator =
                android.view.animation.DecelerateInterpolator()
            animator.addUpdateListener { anim ->
                val value = (anim.animatedValue as Float).toDouble()
                dueText.text = duePrefix +
                    ZakatLogic.formatRupiah(value) + dueSuffix
            }
            dueText.post { animator.start() }
        }
        card.addView(spacer(6))
        card.addView(text(status, 13f, Color.WHITE).apply {
            setLineSpacing(0f, 1.35f)
        })
        card.addView(spacer(12))
        card.addView(text("Cara menghitungnya", 13f, goldOnGreen, bold = true))
        card.addView(spacer(6))
        for ((index, step) in steps.withIndex()) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            row.addView(text(
                (index + 1).toString(), 12f, onGold, bold = true
            ).apply {
                gravity = Gravity.CENTER
                background = roundedBg(gold, 999f)
            }, LinearLayout.LayoutParams(dp(24), dp(24)))
            row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
            row.addView(text(step, 13f, Color.WHITE).apply {
                setLineSpacing(0f, 1.35f)
            }, LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ))
            card.addView(row)
            if (index < steps.lastIndex) card.addView(spacer(8))
        }
        return card
    }

    private fun buildZakat(): View {
        val (scroll, col) = scrollColumn()
        val settings = ZakatSettings(this)
        col.addView(screenHeader("Zakat") { goBackOr(Screen.HOME) })
        col.addView(spacer(6))
        col.addView(text(
            "Bantu hitung zakat penghasilan, tabungan/emas, dan " +
                "fitrah mengikuti cara BAZNAS dan Kementerian Agama. " +
                "Hasilnya perkiraan, bukan fatwa.",
            12.5f, muted
        ).apply {
            setPadding(dp(54), 0, 0, 0)
            setLineSpacing(0f, 1.35f)
        })
        col.addView(spacer(14))

        val goldPrice = settings.goldPrice.toDouble()
        val nisab = ZakatLogic.nisabRupiah(goldPrice)

        // Kartu nisab ringkas di atas, senada kartu Al-Qur'an Beranda.
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(darkGreen, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        val heroHead = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        heroHead.addView(
            icon(R.drawable.ic_doa, 22, goldOnGreen, "Zakat"),
            LinearLayout.LayoutParams(dp(22), dp(22))
        )
        heroHead.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        heroHead.addView(text(
            "Nisab 85 gram emas", 16f, Color.WHITE, bold = true
        ).apply { maxLines = 1 })
        hero.addView(heroHead)
        hero.addView(spacer(6))
        hero.addView(text(
            ZakatLogic.formatRupiah(nisab) + " per tahun, atau " +
                ZakatLogic.formatRupiah(nisab / 12) + " per bulan. " +
                "Kadar zakatnya 2,5%. Harga emas acuan " +
                ZakatLogic.formatRupiah(goldPrice) + " per gram, " +
                "bisa diubah di bawah.",
            13f, themed("#CFE8D8")
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(hero)
        col.addView(spacer(14))

        col.addView(segmentedRow(
            listOf("Penghasilan", "Tabungan", "Fitrah"),
            listOf("penghasilan", "tabungan", "fitrah").indexOf(zakatTab)
        ) { index ->
            zakatTab = listOf("penghasilan", "tabungan", "fitrah")[index]
            showScreen(Screen.ZAKAT)
        })
        col.addView(spacer(14))

        var shareTextContent = ""
        when (zakatTab) {
            "tabungan" -> {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(cardColor, 22f)
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                }
                card.addView(sectionHeader(R.drawable.ic_doa, "Zakat tabungan/emas"))
                card.addView(spacer(4))
                card.addView(text(
                    "Untuk tabungan, emas, dan harta simpanan yang " +
                        "sudah dimiliki satu tahun (haul).",
                    12f, muted
                ).apply { setLineSpacing(0f, 1.35f) })
                card.addView(spacer(10))
                card.addView(numberInput(
                    "Total tabungan & emas (Rp)", zakatWealth, decimal = false
                ) { zakatWealth = it })
                card.addView(switchRow(
                    "Sudah mencapai haul (satu tahun)", zakatHaul
                ) { on ->
                    zakatHaul = on
                    showScreen(Screen.ZAKAT)
                })
                card.addView(actionButton(
                    "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
                ) { showScreen(Screen.ZAKAT) })
                col.addView(card)
                col.addView(spacer(12))
                val result = ZakatLogic.wealthZakat(
                    parseMoneyInput(zakatWealth), goldPrice, zakatHaul
                )
                val status = when {
                    !zakatHaul -> "Belum mencapai haul satu tahun, " +
                        "zakat belum wajib menurut hitungan ini."
                    result.wajib -> "Harta mencapai nisab dan haul, " +
                        "zakat wajib menurut hitungan ini."
                    else -> "Harta di bawah nisab, belum wajib zakat " +
                        "menurut hitungan ini."
                }
                shareTextContent = "Zakat tabungan/emas Qiblatku\n" +
                    "Harta: ${ZakatLogic.formatRupiah(result.base)}\n" +
                    "Nisab 85 gram emas: ${ZakatLogic.formatRupiah(result.nisab)}\n" +
                    "Zakat 2,5%: ${ZakatLogic.formatRupiah(result.due)}\n" +
                    "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                    "Perkiraan bantu hitung, bukan fatwa."
                col.addView(zakatResultCard(
                    status = status,
                    wajib = result.wajib,
                    duePrefix = "",
                    dueAmount = result.due,
                    dueSuffix = " per tahun",
                    steps = listOf(
                        "Harta simpananmu " +
                            ZakatLogic.formatRupiah(result.base) + ".",
                        "Nisabnya 85 gram emas: 85 x " +
                            ZakatLogic.formatRupiah(goldPrice) + " = " +
                            ZakatLogic.formatRupiah(nisab) + ".",
                        if (zakatHaul) {
                            "Harta sudah dimiliki satu tahun (haul)."
                        } else {
                            "Harta belum genap satu tahun (haul), " +
                                "jadi belum wajib."
                        },
                        "Zakatnya 2,5% x " +
                            ZakatLogic.formatRupiah(result.base) + " = " +
                            ZakatLogic.formatRupiah(result.due) + "."
                    )
                ))
            }
            "fitrah" -> {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(cardColor, 22f)
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                }
                card.addView(sectionHeader(R.drawable.ic_doa, "Zakat fitrah"))
                card.addView(spacer(4))
                card.addView(text(
                    "Untuk setiap jiwa, ditunaikan pada bulan Ramadhan " +
                        "sebelum sholat Idulfitri. Takarannya 2,5 kg " +
                        "beras per jiwa.",
                    12f, muted
                ).apply { setLineSpacing(0f, 1.35f) })
                card.addView(spacer(10))
                card.addView(numberInput(
                    "Jumlah jiwa", zakatPersons, decimal = false
                ) { zakatPersons = it })
                card.addView(spacer(10))
                card.addView(numberInput(
                    "Beras per jiwa (kg)", zakatKgPerPerson, decimal = true
                ) { zakatKgPerPerson = it })
                card.addView(spacer(12))
                card.addView(actionButton(
                    "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
                ) { showScreen(Screen.ZAKAT) })
                col.addView(card)
                col.addView(spacer(12))
                val persons = zakatPersons.filter { it.isDigit() }
                    .toIntOrNull() ?: 0
                val kgPerPerson = zakatKgPerPerson.replace(',', '.')
                    .toDoubleOrNull() ?: ZakatLogic.DEFAULT_FITRAH_KG
                val riceKg = ZakatLogic.fitrahRiceKg(persons, kgPerPerson)
                val money = ZakatLogic.fitrahMoney(
                    persons, settings.ricePrice.toDouble(), kgPerPerson
                )
                fun kgLabel(value: Double): String =
                    if (value == value.toLong().toDouble()) {
                        value.toLong().toString()
                    } else {
                        String.format(Locale.US, "%.1f", value)
                            .replace('.', ',')
                    }
                shareTextContent = "Zakat fitrah Qiblatku\n" +
                    "$persons jiwa x ${kgLabel(kgPerPerson)} kg = " +
                    "${kgLabel(riceKg)} kg beras, atau " +
                    "${ZakatLogic.formatRupiah(money)} " +
                    "(beras ${ZakatLogic.formatRupiah(settings.ricePrice.toDouble())}/kg).\n" +
                    "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                    "Perkiraan bantu hitung, bukan fatwa."
                col.addView(zakatResultCard(
                    status = "Fitrah ${kgLabel(riceKg)} kg beras untuk " +
                        "$persons jiwa, atau uang senilai harga " +
                        "berasnya.",
                    wajib = persons > 0,
                    duePrefix = "${kgLabel(riceKg)} kg beras atau ",
                    dueAmount = money,
                    dueSuffix = "",
                    steps = listOf(
                        "Jumlah jiwa yang ditanggung: $persons jiwa.",
                        "Tiap jiwa ${kgLabel(kgPerPerson)} kg beras, " +
                            "jadi $persons x ${kgLabel(kgPerPerson)} kg = " +
                            "${kgLabel(riceKg)} kg beras.",
                        "Bila dibayar uang: ${kgLabel(riceKg)} kg x " +
                            ZakatLogic.formatRupiah(
                                settings.ricePrice.toDouble()
                            ) + " per kg = " +
                            ZakatLogic.formatRupiah(money) + ".",
                        "Harga beras mengikuti harga setempat; " +
                            "penetapan daerah bisa berbeda."
                    )
                ))
            }
            else -> {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(cardColor, 22f)
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                }
                card.addView(sectionHeader(R.drawable.ic_doa, "Zakat penghasilan"))
                card.addView(spacer(4))
                card.addView(text(
                    "Untuk gaji, honor, dan penghasilan rutin. " +
                        "Dihitung dari penghasilan kotor sebelum " +
                        "dipotong pengeluaran.",
                    12f, muted
                ).apply { setLineSpacing(0f, 1.35f) })
                card.addView(spacer(10))
                card.addView(numberInput(
                    "Penghasilan per bulan (Rp)", zakatIncome, decimal = false
                ) { zakatIncome = it })
                card.addView(spacer(10))
                card.addView(segmentedRow(
                    listOf("Bulanan", "Tahunan"), if (zakatMonthly) 0 else 1
                ) { index ->
                    zakatMonthly = index == 0
                    showScreen(Screen.ZAKAT)
                })
                card.addView(spacer(12))
                card.addView(actionButton(
                    "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
                ) { showScreen(Screen.ZAKAT) })
                col.addView(card)
                col.addView(spacer(12))
                val result = ZakatLogic.incomeZakat(
                    parseMoneyInput(zakatIncome), goldPrice, zakatMonthly
                )
                val period = if (zakatMonthly) "bulan" else "tahun"
                val status = if (result.wajib) {
                    "Penghasilan mencapai nisab, zakat wajib " +
                        "menurut hitungan ini."
                } else {
                    "Penghasilan di bawah nisab, belum wajib zakat " +
                        "menurut hitungan ini."
                }
                shareTextContent = "Zakat penghasilan Qiblatku\n" +
                    "Penghasilan per $period: " +
                    "${ZakatLogic.formatRupiah(result.base)}\n" +
                    "Nisab per $period: ${ZakatLogic.formatRupiah(result.nisab)}\n" +
                    "Zakat 2,5%: ${ZakatLogic.formatRupiah(result.due)}\n" +
                    "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                    "Perkiraan bantu hitung, bukan fatwa."
                col.addView(zakatResultCard(
                    status = status,
                    wajib = result.wajib,
                    duePrefix = "",
                    dueAmount = result.due,
                    dueSuffix = " per $period",
                    steps = listOf(
                        "Penghasilanmu " +
                            ZakatLogic.formatRupiah(result.base) +
                            " per $period.",
                        "Nisabnya 85 gram emas: " +
                            ZakatLogic.formatRupiah(nisab) +
                            " per tahun, atau " +
                            ZakatLogic.formatRupiah(nisab / 12) +
                            " per bulan.",
                        if (result.wajib) {
                            "Penghasilan mencapai nisab per $period " +
                                "sebesar " +
                                ZakatLogic.formatRupiah(result.nisab) + "."
                        } else {
                            "Penghasilan belum mencapai nisab per " +
                                "$period sebesar " +
                                ZakatLogic.formatRupiah(result.nisab) + "."
                        },
                        "Zakatnya 2,5% x " +
                            ZakatLogic.formatRupiah(result.base) + " = " +
                            ZakatLogic.formatRupiah(result.due) +
                            " per $period."
                    )
                ))
            }
        }
        col.addView(spacer(12))
        // Salin | Bagikan, sama lebar.
        val copyShare = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val copyBtn = actionButton(
            "Salin hasil", R.drawable.ic_copy, themed("#EAF4F2"), teal
        ) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
            clipboard.setPrimaryClip(
                android.content.ClipData.newPlainText(
                    "Hasil zakat Qiblatku", shareTextContent
                )
            )
            toast("Hasil zakat disalin")
        }
        val shareBtn = actionButton(
            "Bagikan hasil", R.drawable.ic_share, themed("#EAF4F2"), teal
        ) { shareText(shareTextContent, "Bagikan hasil zakat") }
        val lpCopy = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpCopy.setMargins(0, 0, dp(4), 0)
        val lpShare = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lpShare.setMargins(dp(4), 0, 0, 0)
        copyShare.addView(copyBtn, lpCopy)
        copyShare.addView(shareBtn, lpShare)
        col.addView(copyShare)
        col.addView(spacer(16))

        // Harga acuan yang dapat diubah pengguna
        val priceCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        priceCard.addView(sectionHeader(R.drawable.ic_doa, "Harga acuan"))
        priceCard.addView(spacer(4))
        priceCard.addView(text(
            "Nilai awal contoh, bukan harga pasar terkini. " +
                "Periksa harga emas dan beras hari ini, lalu ubah " +
                "sesuai harga setempat.",
            12f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
        priceCard.addView(spacer(10))
        var goldInput = settings.goldPrice.toString()
        var riceInput = settings.ricePrice.toString()
        priceCard.addView(numberInput(
            "Harga emas per gram (Rp)", goldInput, decimal = false
        ) { goldInput = it })
        priceCard.addView(spacer(10))
        priceCard.addView(numberInput(
            "Harga beras per kg (Rp)", riceInput, decimal = false
        ) { riceInput = it })
        priceCard.addView(spacer(12))
        priceCard.addView(actionButton(
            "Simpan Harga & Hitung", R.drawable.ic_check, tealBg, Color.WHITE
        ) {
            settings.goldPrice = parseMoneyInput(goldInput).toLong()
            settings.ricePrice = parseMoneyInput(riceInput).toLong()
            toast("Harga acuan disimpan")
            showScreen(Screen.ZAKAT)
        })
        col.addView(priceCard)
        col.addView(spacer(16))

        // Sumber cara perhitungan, bahasa awam.
        val sourceCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        sourceCard.addView(sectionHeader(R.drawable.ic_info, "Sumber cara hitung"))
        sourceCard.addView(spacer(6))
        sourceCard.addView(text(
            "Mengikuti BAZNAS dan Kementerian Agama. Nisab zakat " +
                "penghasilan dan tabungan/emas setara 85 gram emas, " +
                "kadarnya 2,5%. BAZNAS menetapkan nisab penghasilan " +
                "tahun 2026 sebesar Rp91.681.728 per tahun atau " +
                "Rp7.640.144 per bulan (SK Ketua BAZNAS Nomor 15 " +
                "Tahun 2026, mengacu Peraturan Menteri Agama Nomor " +
                "31 Tahun 2019 dan Fatwa MUI Nomor 3 Tahun 2003). " +
                "Zakat tabungan/emas wajib bila mencapai nisab dan " +
                "haul satu tahun. Zakat fitrah 2,5 kg atau 3,5 liter " +
                "beras per jiwa; BAZNAS RI menetapkan Rp50.000 per " +
                "jiwa untuk 1447 H/2026 M, sedangkan penetapan " +
                "Kementerian Agama daerah mengikuti harga beras " +
                "setempat. Di aplikasi ini nisab rupiah mengikuti " +
                "harga emas acuan yang kamu isi, jadi bisa berbeda " +
                "dari angka tetap BAZNAS. Ini bantu hitung, bukan " +
                "fatwa; untuk kepastian tanyakan lembaga amil atau " +
                "ulama setempat.",
            12.5f, muted
        ).apply { setLineSpacing(0f, 1.4f) })
        col.addView(sourceCard)
        col.addView(spacer(16))

        // Pengingat zakat tahunan Hijriah
        val reminderCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        reminderCard.addView(sectionHeader(R.drawable.ic_bell, "Pengingat zakat"))
        reminderCard.addView(spacer(4))
        reminderCard.addView(text(
            "Notifikasi pukul 19.30 pada tanggal Hijriah pilihanmu, " +
                "setiap tahun.",
            12f, muted
        ))
        reminderCard.addView(switchRow(
            "Aktifkan pengingat zakat", settings.reminderEnabled
        ) { on ->
            settings.reminderEnabled = on
            ensureNotificationPermission()
            AdhanScheduler.scheduleAll(this)
        })
        reminderCard.addView(choiceRow(
            "Bulan Hijriah",
            BelajarLogic.HIJRI_MONTHS[settings.reminderMonth - 1],
            "Bulan Hijriah pengingat zakat"
        ) {
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Bulan Hijriah"))
                .setSingleChoiceItems(
                    BelajarLogic.HIJRI_MONTHS.toTypedArray(),
                    settings.reminderMonth - 1
                ) { dialog, which ->
                    dialog.dismiss()
                    settings.reminderMonth = which + 1
                    AdhanScheduler.scheduleAll(this)
                    showScreen(Screen.ZAKAT)
                }
                .setNegativeButton(Lang.tr("Batal"), null)
                .show()
        })
        reminderCard.addView(choiceRow(
            "Tanggal Hijriah", settings.reminderDay.toString(),
            "Tanggal Hijriah pengingat zakat"
        ) {
            val days = (1..30).map { it.toString() }.toTypedArray()
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Tanggal Hijriah"))
                .setSingleChoiceItems(days, settings.reminderDay - 1) {
                        dialog, which ->
                    dialog.dismiss()
                    settings.reminderDay = which + 1
                    AdhanScheduler.scheduleAll(this)
                    showScreen(Screen.ZAKAT)
                }
                .setNegativeButton(Lang.tr("Batal"), null)
                .show()
        })
        col.addView(reminderCard)
        return scroll
    }

    /**
     * Minta launcher menambahkan widget (API 26+). Bila launcher tidak
     * mendukung, jelaskan langkah manualnya.
     */
    private fun requestPinWidget(providerClass: Class<*>, label: String) {
        val manager = AppWidgetManager.getInstance(this)
        val supported = try {
            manager.isRequestPinAppWidgetSupported
        } catch (_: Exception) {
            false
        }
        if (!supported) {
            QiblatDialogBuilder(this)
                .setTitle(Lang.tr("Tambahkan $label"))
                .setMessage(
                    "Layar utama HP kamu tidak mendukung penambahan widget " +
                        "dari aplikasi. Cara manual: tekan lama layar " +
                        "utama, pilih Widget, cari Qiblatku, lalu seret " +
                        "$label ke layar utama."
                )
                .setPositiveButton(Lang.tr("Mengerti"), null)
                .show()
            return
        }
        val requested = try {
            manager.requestPinAppWidget(
                ComponentName(this, providerClass), null, null
            )
        } catch (_: Exception) {
            false
        }
        toast(
            if (requested) {
                "Ikuti petunjuk di layar untuk memasang $label"
            } else {
                "Tidak dapat meminta widget. Tekan lama layar utama, " +
                    "pilih Widget, lalu cari Qiblatku."
            }
        )
    }

    private fun showCreditsDialog() {
        val credits = """
            Terima kasih kepada:

            Suara adzan: Aaqib Azeez, Beautiful Adhan, Azan, dan
            rekaman Masjid Nabawi dari Wikimedia Commons
            (CC0 / CC BY / CC BY-SA).

            Teks Al-Qur'an: Tanzil Project (CC BY 3.0).
            Terjemahan: Kementerian Agama RI.
            Huruf Arab: Amiri Quran.

            Murottal: Mishary Rashid Alafasy, Mahmoud Khalil
            Al-Husary, Sa'ad Al-Ghamidi, Abdulrahman As-Sudais,
            Muhammad Siddiq Al-Minshawi, dan Maher Al-Muaiqly,
            melalui MP3Quran.net.

            Data masjid dan tempat makan: OpenStreetMap (ODbL).
            Cek sertifikat halal: situs resmi BPJPH.
            Direktori masjid: SIMAS Kementerian Agama.

            Tajwid: Tuhfatul Athfal (al-Jamzuri) dan
            Muqaddimah al-Jazariyyah (Ibn al-Jazari).

            Ikon: Lucide.
        """.trimIndent()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Sumber & terima kasih"))
            .setMessage(Lang.tr(credits))
            .setPositiveButton(Lang.tr("Tutup"), null)
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Kembali mengikuti halaman dan tab sebelumnya persis
        // (v2.1.1). Peta cadangan di bawah hanya dipakai bila
        // riwayat kosong, misalnya aplikasi dibuat ulang sistem.
        if (goBack()) return
        when (screen) {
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
            Screen.SETTINGS -> if (settingsGroup != null) {
                settingsGroup = null
                showScreen(Screen.SETTINGS, recordHistory = false)
            } else super.onBackPressed()
            Screen.JADWAL_BULANAN ->
                showScreen(Screen.JADWAL, recordHistory = false)
            else -> super.onBackPressed()
        }
    }

    companion object {
        private var splashShownThisProcess = false
        const val EXTRA_SCREEN = "extra_screen"
        const val SCREEN_HOME = "home"
        const val SCREEN_JADWAL = "jadwal"
        const val SCREEN_KIBLAT = "kiblat"
        const val SCREEN_SETTINGS = "settings"
        const val SCREEN_TRACKER = "tracker"
        const val SCREEN_BELAJAR = "belajar"
        const val SCREEN_RAMADAN = "ramadan"
        const val SCREEN_KALENDER = "kalender"
        const val SCREEN_ZAKAT = "zakat"
        const val SCREEN_QURAN = "quran"
        const val SCREEN_TAJWID_LESSON = "tajwid_lesson"
        const val SCREEN_HAFALAN = "hafalan"
        private const val REQ_LOCATION = 1001
        private const val REQ_NOTIFICATIONS = 1002
        private const val REQ_CUSTOM_AUDIO = 1003
        private const val REQ_BACKUP_EXPORT = 1004
        private const val REQ_BACKUP_IMPORT = 1005
        private const val REQ_BACKUP_EXPORT_ENCRYPTED = 1006
    }
}
