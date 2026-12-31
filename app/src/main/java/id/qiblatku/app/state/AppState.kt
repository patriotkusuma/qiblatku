package id.qiblatku.app.state

import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorManager
import android.location.LocationListener
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import java.time.LocalDate
import java.time.YearMonth
import id.qiblatku.app.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*

/**
 * Seluruh keadaan layar Qiblatku yang dulu menumpuk di MainActivity.
 * MainActivity hanya memegang satu AppState; fungsi fitur di berkas
 * per tanggung jawab membaca dan mengubahnya lewat state.*.
 * Keadaan ini hanya hidup selama Activity hidup, sama seperti dulu.
 */
internal class AppState {

    // ---- Warna (tema terang/gelap/sistem, v0.5) ----
    // isDark ditentukan di attachBaseContext dari pengaturan pengguna
    // (Terang/Gelap/Ikuti sistem); mengubah tema/skala huruf membuat
    // Activity dibuat ulang (recreate) agar seluruh layar konsisten.
    internal var isDark = false

    internal var screen = Screen.HOME
    internal val navStack = NavigationStack<NavSnapshot>()
    internal lateinit var content: FrameLayout
    internal lateinit var rootLayout: FrameLayout
    internal val navItems = mutableMapOf<Screen, Triple<LinearLayout, ImageView, TextView>>()
    // ---- Lokasi (default: demo Ciledug, BUKAN diasumsikan rumah pengguna) ----
    internal var lat = -6.23

    internal var lng = 106.72
    internal var locationName = "Ciledug, Kota Tangerang"
    internal var isDemoLocation = true
    /** Sumber lokasi: "GPS", "Manual", atau "Demo". */
    internal var locationSource = "Demo"

    internal var locationAccuracyM: Float? = null
    internal var placeNameResolved = false
    internal var placeNameOverride = false
    internal var locationNote: String? = null
    internal var geocodeToken = 0
    /** Nama tampilan lokasi aktif yang dapat diubah pengguna (v0.5). */
    internal var locationDisplayName = ""

    /** Pembaruan lokasi otomatis saat aplikasi dibuka sudah dicoba. */
    internal var autoLocationAttempted = false

    /** Permintaan GPS yang sedang berjalan berasal dari pembaruan otomatis. */
    internal var gpsSilent = false

    /** Satu permintaan GPS hanya boleh diterapkan sekali. */
    internal var gpsRequestInFlight = false

    /**
     * Lokasi aktif dipakai tanpa disimpan (daftar penuh oleh lokasi
     * pilihan pengguna): baris simpanan lama tidak boleh tertimpa.
     */
    internal var temporaryAutoLocation = false

    // ---- Kompas ----
    internal var sensorManager: SensorManager? = null

    internal var rotationSensor: Sensor? = null
    internal var accelSensor: Sensor? = null
    internal var magnetSensor: Sensor? = null
    internal var gravityValues: FloatArray? = null
    internal var magnetValues: FloatArray? = null
    internal var deviceHeading: Float? = null
    internal var manualHeading = 0f
    internal var useManualHeading = false
    internal var compassView: CompassView? = null
    internal var compassWasAligned = false
    internal var skyMotionView: SkyMotionView? = null
    internal var lastCountdownText: String? = null
    internal var pendingSurahSlide = 0
    internal var lastGlowingAyah = -1
    internal var pendingTrackerPopPos = -1
    internal var pendingDzikirPulse = false
    internal var headingStatusView: TextView? = null
    internal var headingSeek: SeekBar? = null
    // ---- Hitung mundur ----
    internal var countdownView: TextView? = null

    internal var iqamahBanner: LinearLayout? = null
    internal var iqamahBannerText: TextView? = null
    internal var ramadanBannerText: TextView? = null
    // ---- Tracker sholat (v0.2) ----
    internal var trackerStore: TrackerStore? = null

    // ---- Do'a, dzikir, catatan, jadwal bulanan (v0.3) ----
    internal var duaQuery = ""

    internal var duaCategory = "Semua"
    internal var selectedDuaId: String? = null
    internal var duaListBox: LinearLayout? = null
    internal var dzikirSession = DzikirLogic.Session("subhanallah", 33)
    internal var dzikirSequenceMode = false
    internal var dzikirSequence = DzikirLogic.SequenceState()
    internal var noteQuery = ""
    internal var noteListBox: LinearLayout? = null
    internal var editingNoteId: Long? = null
    internal var monthlyMonth: YearMonth = YearMonth.now()
    // ---- Belajar / Al-Qur'an (v0.4) ----
    internal var quranQuery = ""

    internal var quranListBox: LinearLayout? = null
    internal var readingSurah = 1
    internal var readingAyah = 1
    // Hafalan dan murajaah (v2.5.0): sesi ayat demi ayat.
    internal var hafalanSesiJudul = "Hafalan"

    internal var hafalanSesiAyat: List<Pair<Int, Int>> = emptyList()
    internal var hafalanSesiIndex = 0
    internal var hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
    // Al-Qur'an mendalam (v2.6.0): cari ayat, mushaf, tafsir.
    internal var quranSearchQuery = ""

    internal var quranSearchBox: LinearLayout? = null
    internal var quranSearchToken = 0
    internal var mushafPage = 1
    internal var tafsirSurah = 1
    internal var tafsirAyah = 1
    internal var tafsirDownloading = false
    internal var tafsirStatus: String? = null
    // Murottal v1.2: keadaan unduhan surah yang sedang dibuka.
    internal var murottalDownloadStatus: String? = null

    internal var murottalDownloading = false
    // Bug v1.2.0: layar Al-Qur'an dibangun ulang setiap perubahan
    // status murottal sehingga guliran kembali ke atas. Referensi
    // guliran + kartu ayat disimpan agar posisi pengguna
    // dipertahankan dan ayat yang dibaca dibuat terlihat.
    internal var quranScrollView: ScrollView? = null

    internal val quranAyahCards = mutableMapOf<Int, View>()
    internal val quranAyahLabels = mutableMapOf<Int, TextView>()
    // Tombol putar/jeda + berhenti per ayat (v1.4.1), diperbarui
    // di tempat agar keadaan tombol sinkron tanpa render ulang.
    internal val quranAyahPlayBtns = mutableMapOf<Int, FrameLayout>()

    internal val quranAyahPlayIcons = mutableMapOf<Int, ImageView>()
    internal val quranAyahStopBtns = mutableMapOf<Int, FrameLayout>()
    internal var quranMurottalBox: LinearLayout? = null
    internal var murottalDetailBox: LinearLayout? = null
    internal var quranBackToAyahBtn: View? = null
    internal var quranFollowAyah = true
    internal var quranProgrammaticScroll = false
    internal var lastMurottalUiKey: String? = null
    internal var lastMurottalUiAyah: Int = -1
    // Sorotan kata per kata saat murottal (v2.1.3): teks Arab
    // tiap kartu ayat dan basmalah kepala surah disimpan agar
    // kata aktif dapat disorot di tempat tanpa render ulang.
    internal val quranAyahTexts = mutableMapOf<Int, TextView>()

    internal var quranBasmalahText: TextView? = null
    internal var lastWordUiKey: String? = null
    internal var lastWordLineKey: String? = null
    // Masjid terdekat v1.3.
    internal var mosqueRadiusM = 2000

    internal var mosqueFilter = "Semua"
    internal var mosquePlaces: List<MosqueLogic.Place> = emptyList()
    internal var mosqueStatus: String? = null
    internal var mosqueSearching = false
    internal var mosqueCacheAtMs: Long = 0
    internal var mosqueCenterLabel: String? = null
    internal var mosqueCenterLat: Double? = null
    internal var mosqueCenterLng: Double? = null
    // Panduan ke masjid dalam aplikasi (v2.3.0).
    internal var guidePlace: MosqueLogic.Place? = null

    internal var guideMode = RouteLogic.TravelMode.FOOT
    internal var guideStarted = false
    internal var guideLoading = false
    internal var guideRoute: RouteLogic.Route? = null
    internal var guideRoads: List<RouteLogic.RoadWay> = emptyList()
    internal var guideFallback = false
    internal var guideUserPoint: RouteLogic.GeoPoint? = null
    internal var guideArrived = false
    internal var guideOffRoute = false
    internal var guideMapView: GuideMapView? = null
    internal var guideInstructionView: TextView? = null
    internal var guideStatsView: TextView? = null
    internal var guideLocationListener: LocationListener? = null
    internal var guideKindLabel: String? = null
    internal var guideReturnScreen = Screen.MASJID
    // Halal dan tempat makan (v2.7.0).
    internal var foodFilter = "Semua"

    internal var foodPlaces: List<HalalLogic.FoodPlace> = emptyList()
    internal var foodStatus: String? = null
    internal var foodSearching = false
    internal var foodCacheAtMs: Long = 0
    internal var halalDraftProduct = ""
    internal var halalDraftCertificate = ""
    internal var halalDraftDate = ""
    internal var halalDraftResult = HalalLogic.HasilCek.BELUM_YAKIN
    internal var asmaulQuery = ""
    internal var asmaulListBox: LinearLayout? = null
    internal var hijriYear = 0
    internal var hijriMonth = 0
    // Kalender ganda v1.0.1: Masehi tampil lebih dulu agar orang
    // awam tidak bingung; Hijriah tetap tersedia sebagai pilihan.
    internal var calendarGregorianMode = true

    internal var calGregorianYear = 0
    internal var calGregorianMonth = 0
    internal var calendarSelectedDate: LocalDate? = null
    internal var ramadanDate: LocalDate = LocalDate.now()
    internal var zakatTab = "penghasilan"
    internal var zakatIncome = "10000000"
    internal var zakatWealth = "100000000"
    internal var zakatPersons = "4"
    internal var zakatKgPerPerson = "2,5"
    internal var zakatMonthly = true
    internal var zakatHaul = true
    internal var trackerDate: LocalDate = LocalDate.now()
    internal var trackerMonth: YearMonth = YearMonth.now()
    internal var prayerCardImage: ImageView? = null
    internal var currentPeriod: String? = null
    internal var countdownLabelView: TextView? = null
    internal val handler = Handler(Looper.getMainLooper())
    /** Ticker hitung mundur; diisi handleCreate karena
     *  memanggil extension MainActivity.updateCountdown. */
    internal lateinit var ticker: Runnable

    internal val prayerIcons = listOf(
        R.drawable.ic_sunrise, R.drawable.ic_sun, R.drawable.ic_sun_medium,
        R.drawable.ic_cloud_sun, R.drawable.ic_sunset, R.drawable.ic_moon_star
    )

    /** Indeks sholat wajib (tanpa Syuruq) untuk hitung mundur. */
    internal val obligatoryIdx = listOf(0, 2, 3, 4, 5)

    internal val twoColumnScreens = setOf(
        Screen.HOME, Screen.JADWAL, Screen.BELAJAR, Screen.TRACKER,
        Screen.HIJRI_CALENDAR, Screen.SETTINGS
    )

    internal var settingsGroup: SettingsGroup? = null
    internal var settingsQuery: String = ""
    internal var previewPlayer: android.media.MediaPlayer? = null
    internal var previewVoiceId: String? = null
    internal var pendingBackupPassword: CharArray? = null
    // =====================================================================
    // Layar Belajar / Al-Qur'an (v0.4)
    //
    // Teks Arab: Tanzil Uthmani v1.1 (CC BY 3.0, verbatim, tanzil.net).
    // Terjemahan: Kementerian Agama RI via Tanzil (non-komersial).
    // Berkas aset dibaca apa adanya; teks ayat tidak diubah.
    // =====================================================================

    internal var quranArabicCache: Map<Int, List<String>>? = null

    internal var quranTranslationCache: Map<Int, List<String>>? = null
    internal var arabicTypefaceCache: Typeface? = null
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

    internal var tajwidQuery = ""

    internal var tajwidLessonId: String? = null
    /** Halaman bagian pelajaran tajwid yang sedang dibuka (v2.0.4). */
    internal var tajwidLessonPage = 0

    internal var tajwidLessonPageForId: String? = null
    internal var tajwidDisplayedLessonId: String? = null
    internal var tajwidQuizIndex = 0
    internal var tajwidQuizScore = 0
    internal var tajwidQuizAnswered: Int? = null
    internal var tajwidQuizLessonId: String? = null
    /** Kunci contoh yang audionya milik layar tajwid, atau null. */
    internal var tajwidActiveKey: String? = null

    internal var tajwidFinishedKey: String? = null
    internal val tajwidExampleHolders = mutableListOf<TajwidExampleHolder>()
    internal var tajwidListBox: LinearLayout? = null
    /** Jumlah ayat per halaman pembaca, agar surah panjang tetap ringan. */
    internal val quranPageSize = 20

}
