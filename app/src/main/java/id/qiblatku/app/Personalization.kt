package id.qiblatku.app

import android.content.Context
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Personalisasi v0.5 (PRD 5.9-5.10): metode perhitungan, banyak lokasi,
 * tema, dan ukuran huruf.
 *
 * Berkas ini hanya berisi definisi dan logika murni plus penyimpanan
 * pengaturan; pemakaian di antarmuka/penjadwalan dilakukan di tempat lain.
 * Parameter perhitungan diteruskan ke inti Rust lewat
 * [RustBridge.prayerTimesCalc].
 */

/**
 * Parameter perhitungan jadwal yang siap diteruskan ke Rust.
 *
 * @param fajrAngle sudut matahari di bawah ufuk untuk Subuh (derajat).
 * @param ishaAngle sudut matahari di bawah ufuk untuk Isya (derajat);
 *   diabaikan bila [ishaAfterMaghribMin] terisi.
 * @param ishaAfterMaghribMin bila terisi (mis. Makkah = 90), Isya dihitung
 *   dari waktu Maghrib mentah ditambah menit tersebut.
 * @param asrFactor faktor bayangan Ashar: 1.0 Syafi'i, 2.0 Hanafi.
 * @param ihtiyath penyesuaian menit per sholat, urutan
 *   [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya].
 */
data class CalcParams(
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaAfterMaghribMin: Int?,
    val asrFactor: Double,
    val ihtiyath: IntArray
) {
    init {
        require(ihtiyath.size == 6) { "ihtiyath harus 6 nilai (Subuh sampai Isya)" }
    }

    // IntArray di dalam data class butuh equals/hashCode manual agar
    // perbandingan berdasarkan isi, bukan referensi.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CalcParams) return false
        return fajrAngle == other.fajrAngle &&
            ishaAngle == other.ishaAngle &&
            ishaAfterMaghribMin == other.ishaAfterMaghribMin &&
            asrFactor == other.asrFactor &&
            ihtiyath.contentEquals(other.ihtiyath)
    }

    override fun hashCode(): Int {
        var result = fajrAngle.hashCode()
        result = 31 * result + ishaAngle.hashCode()
        result = 31 * result + (ishaAfterMaghribMin ?: 0)
        result = 31 * result + asrFactor.hashCode()
        result = 31 * result + ihtiyath.contentHashCode()
        return result
    }

    override fun toString(): String =
        "CalcParams(fajrAngle=$fajrAngle, ishaAngle=$ishaAngle, " +
            "ishaAfterMaghribMin=$ishaAfterMaghribMin, asrFactor=$asrFactor, " +
            "ihtiyath=${ihtiyath.contentToString()})"
}

/** Definisi satu metode perhitungan yang dapat dipilih pengguna. */
data class CalcMethodDef(
    val id: String,
    val label: String,
    val detail: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaAfterMaghribMin: Int?,
    val defaultIhtiyath: IntArray
) {
    init {
        require(defaultIhtiyath.size == 6) { "ihtiyath bawaan harus 6 nilai" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CalcMethodDef) return false
        return id == other.id &&
            label == other.label &&
            detail == other.detail &&
            fajrAngle == other.fajrAngle &&
            ishaAngle == other.ishaAngle &&
            ishaAfterMaghribMin == other.ishaAfterMaghribMin &&
            defaultIhtiyath.contentEquals(other.defaultIhtiyath)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + label.hashCode()
        result = 31 * result + detail.hashCode()
        result = 31 * result + fajrAngle.hashCode()
        result = 31 * result + ishaAngle.hashCode()
        result = 31 * result + (ishaAfterMaghribMin ?: 0)
        result = 31 * result + defaultIhtiyath.contentHashCode()
        return result
    }

    override fun toString(): String =
        "CalcMethodDef(id=$id, label=$label, fajrAngle=$fajrAngle, " +
            "ishaAngle=$ishaAngle, ishaAfterMaghribMin=$ishaAfterMaghribMin, " +
            "defaultIhtiyath=${defaultIhtiyath.contentToString()})"
}

/** Logika murni metode perhitungan: daftar metode, validasi, label. */
object CalcLogic {

    /** Nama sholat sesuai urutan array Rust (indeks 0..5). */
    val PRAYER_NAMES = listOf("Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")

    const val METHOD_KEMENAG = "kemenag"
    const val METHOD_CUSTOM = "kustom"

    /** Batas wajar sudut kustom Subuh/Isya (derajat). */
    const val MIN_ANGLE = 10.0
    const val MAX_ANGLE = 25.0

    /** Batas wajar penyesuaian ihtiyath per sholat (menit). */
    const val MIN_IHTIYATH = -30
    const val MAX_IHTIYATH = 30

    private val IHTIYATH_KEMENAG = intArrayOf(2, -2, 2, 2, 2, 2)
    private val IHTIYATH_NOL = intArrayOf(0, 0, 0, 0, 0, 0)

    /**
     * Metode yang tersedia. Hanya Kemenag yang membawa ihtiyath bawaan;
     * metode lain mulai dari nol agar hasilnya murni mengikuti metode
     * tersebut (pengguna tetap dapat menyesuaikan per sholat).
     * Untuk Makkah, ishaAngle tidak dipakai (Isya = Maghrib + 90 menit).
     * Untuk Kustom, sudut di sini hanya nilai awal; sudut sebenarnya
     * berasal dari pengaturan pengguna.
     */
    val METHODS: List<CalcMethodDef> = listOf(
        CalcMethodDef(
            id = METHOD_KEMENAG,
            label = "Kemenag RI",
            detail = "Sudut Subuh 20°, Isya 18°, ihtiyath bawaan +2 menit (Syuruq -2 menit)",
            fajrAngle = 20.0,
            ishaAngle = 18.0,
            ishaAfterMaghribMin = null,
            defaultIhtiyath = IHTIYATH_KEMENAG.copyOf()
        ),
        CalcMethodDef(
            id = "mwl",
            label = "Muslim World League",
            detail = "Sudut Subuh 18°, Isya 17°, tanpa ihtiyath bawaan",
            fajrAngle = 18.0,
            ishaAngle = 17.0,
            ishaAfterMaghribMin = null,
            defaultIhtiyath = IHTIYATH_NOL.copyOf()
        ),
        CalcMethodDef(
            id = "isna",
            label = "ISNA Amerika Utara",
            detail = "Sudut Subuh 15°, Isya 15°, tanpa ihtiyath bawaan",
            fajrAngle = 15.0,
            ishaAngle = 15.0,
            ishaAfterMaghribMin = null,
            defaultIhtiyath = IHTIYATH_NOL.copyOf()
        ),
        CalcMethodDef(
            id = "mesir",
            label = "Mesir",
            detail = "Sudut Subuh 19,5°, Isya 17,5°, tanpa ihtiyath bawaan",
            fajrAngle = 19.5,
            ishaAngle = 17.5,
            ishaAfterMaghribMin = null,
            defaultIhtiyath = IHTIYATH_NOL.copyOf()
        ),
        CalcMethodDef(
            id = "makkah",
            label = "Makkah Umm al-Qura",
            detail = "Sudut Subuh 18,5°, Isya 90 menit setelah Maghrib (120 menit saat Ramadhan), tanpa ihtiyath bawaan",
            fajrAngle = 18.5,
            ishaAngle = 18.0,
            ishaAfterMaghribMin = 90,
            defaultIhtiyath = IHTIYATH_NOL.copyOf()
        ),
        CalcMethodDef(
            id = METHOD_CUSTOM,
            label = "Kustom",
            detail = "Sudut Subuh dan Isya ditentukan sendiri (10° sampai 25°)",
            fajrAngle = 20.0,
            ishaAngle = 18.0,
            ishaAfterMaghribMin = null,
            defaultIhtiyath = IHTIYATH_NOL.copyOf()
        )
    )

    /** Metode berdasarkan id; id tak dikenal jatuh ke Kemenag (bawaan). */
    fun methodById(id: String?): CalcMethodDef =
        METHODS.firstOrNull { it.id == id } ?: METHODS[0]

    /**
     * Susun parameter akhir dari pilihan pengguna.
     *
     * [customFajr]/[customIsha] hanya dipakai untuk metode Kustom.
     * [asrFactor] 1 = Syafi'i, 2 = Hanafi.
     * [ihtiyathOverrides] menimpa ihtiyath bawaan metode per indeks
     * sholat 0..5; indeks di luar rentang diabaikan.
     */
    fun params(
        methodId: String,
        customFajr: Double,
        customIsha: Double,
        asrFactor: Int,
        ihtiyathOverrides: Map<Int, Int>,
        ramadanActive: Boolean = false
    ): CalcParams {
        val method = methodById(methodId)
        val ihtiyath = method.defaultIhtiyath.copyOf()
        for ((index, value) in ihtiyathOverrides) {
            if (index in 0..5) ihtiyath[index] = value
        }
        val isCustom = method.id == METHOD_CUSTOM
        return CalcParams(
            fajrAngle = if (isCustom) customFajr else method.fajrAngle,
            ishaAngle = if (isCustom) customIsha else method.ishaAngle,
            // Makkah Umm al-Qura: Isya Maghrib+90 menit, dan +120 menit
            // selama mode Ramadhan aktif (PRD 5.12).
            ishaAfterMaghribMin = when {
                isCustom -> null
                method.id == "makkah" && ramadanActive -> 120
                else -> method.ishaAfterMaghribMin
            },
            asrFactor = asrFactor.toDouble(),
            ihtiyath = ihtiyath
        )
    }

    /** Sudut kustom wajar: 10,0° sampai 25,0° (NaN ditolak). */
    fun validateAngle(v: Double): Boolean = v in MIN_ANGLE..MAX_ANGLE

    /** Ihtiyath wajar: -30 sampai +30 menit. */
    fun validateIhtiyath(v: Int): Boolean = v in MIN_IHTIYATH..MAX_IHTIYATH

    /** Format sudut gaya Indonesia: 20, 18,5 (tanpa nol di belakang koma). */
    fun formatAngle(v: Double): String {
        val text = if (v == v.toLong().toDouble()) {
            v.toLong().toString()
        } else {
            // Satu angka di belakang koma cukup untuk sudut metode yang ada.
            String.format(java.util.Locale.US, "%.1f", v).trimEnd('0').trimEnd('.')
        }
        return text.replace('.', ',')
    }

    /**
     * Label ringkas metode terpilih, mis.
     * "Kemenag RI (Subuh 20°, Isya 18°, Ashar Syafi'i)" atau
     * "Makkah Umm al-Qura (Subuh 18,5°, Isya Maghrib+90 menit, Ashar Hanafi)".
     */
    fun methodLabel(
        methodId: String,
        customFajr: Double,
        customIsha: Double,
        asrFactor: Int,
        ramadanActive: Boolean = false
    ): String {
        val method = methodById(methodId)
        val p = params(
            methodId, customFajr, customIsha, asrFactor, emptyMap(), ramadanActive
        )
        val ishaPart = if (p.ishaAfterMaghribMin != null) {
            "Isya Maghrib+${p.ishaAfterMaghribMin} menit"
        } else {
            "Isya ${formatAngle(p.ishaAngle)}°"
        }
        val asrPart = if (asrFactor == 2) "Ashar Hanafi" else "Ashar Syafi'i"
        return "${method.label} (Subuh ${formatAngle(p.fajrAngle)}°, $ishaPart, $asrPart)"
    }
}

/**
 * Satu lokasi tersimpan (PRD 5.9: banyak lokasi, satu aktif).
 *
 * @param displayName nama tampilan pilihan pengguna (mis. "Rumah", "Kantor").
 * @param placeName nama tempat hasil pencarian koordinat (reverse geocode),
 *   boleh kosong bila belum terisi.
 * @param source asal lokasi: "gps", "manual", atau "peta" (bebas, untuk label).
 * @param accuracyM akurasi GPS dalam meter bila dari GPS.
 * @param placeResolved nama tempat sudah berhasil dicari.
 * @param placeOverride nama tempat diubah manual oleh pengguna, jangan
 *   ditimpa hasil pencarian otomatis.
 * @param note catatan bebas pengguna.
 */
data class LocationEntry(
    val id: Long,
    val displayName: String,
    val placeName: String,
    val lat: Double,
    val lng: Double,
    val source: String,
    val accuracyM: Float?,
    val placeResolved: Boolean,
    val placeOverride: Boolean,
    val note: String?
)

/** Keputusan lokasi otomatis v2.7.1 untuk satu titik GPS sekarang. */
enum class AutoLocationAction {
    /** Titik masih dalam radius satu lokasi tersimpan: pakai itu, jangan tambah. */
    USE_SAVED,
    /** Titik jauh dari semua simpanan: tambah simpanan baru. */
    ADD_NEW,
    /** Belum ada simpanan nyata: lokasi contoh diganti titik sekarang. */
    REPLACE_DEMO,
    /** Daftar penuh: simpanan GPS otomatis tertua yang tidak aktif diganti. */
    REPLACE_OLDEST_AUTO,
    /** Daftar penuh oleh lokasi pilihan pengguna: pakai tanpa menambah. */
    USE_WITHOUT_SAVING,
    /** Izin belum ada atau koordinat tidak wajar: lokasi sekarang dipertahankan. */
    KEEP_CURRENT
}

/** Hasil keputusan lokasi otomatis beserta simpanan yang terkait. */
data class AutoLocationDecision(
    val action: AutoLocationAction,
    val entry: LocationEntry? = null,
    val distanceKm: Double? = null
)

/** Logika murni lokasi: jarak, radius otomatis, dan validasi koordinat. */
object LocationLogic {

    /** Ambang lama mode perjalanan, dipertahankan untuk pemanggil lama. */
    const val FAR_THRESHOLD_KM = 25.0

    /**
     * Radius pencocokan lokasi otomatis: 20 km, kira-kira satu
     * kabupaten/kota. Di dalam radius ini titik sekarang dianggap
     * daerah yang sama dengan simpanan terdekat, jadi tidak dibuat
     * simpanan baru setiap berpindah kecamatan.
     */
    const val AUTO_MATCH_RADIUS_KM = 20.0

    /** Batas simpanan agar daftar tidak menumpuk tanpa akhir. */
    const val MAX_SAVED_LOCATIONS = 12

    private const val EARTH_RADIUS_KM = 6371.0

    /** Jarak lingkaran besar (haversine) dalam kilometer. */
    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        return EARTH_RADIUS_KM * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    /**
     * Benar bila titik baru berjarak lebih dari [FAR_THRESHOLD_KM] dari
     * lokasi aktif, sehingga layak ditawari pembaruan lokasi (tanpa
     * pelacakan latar belakang terus-menerus).
     */
    fun isFarFromActive(
        activeLat: Double,
        activeLng: Double,
        newLat: Double,
        newLng: Double
    ): Boolean = haversineKm(activeLat, activeLng, newLat, newLng) > FAR_THRESHOLD_KM

    /** Varian [isFarFromActive] dengan lokasi aktif sebagai [LocationEntry]. */
    fun isFarFromActive(active: LocationEntry, newLat: Double, newLng: Double): Boolean =
        isFarFromActive(active.lat, active.lng, newLat, newLng)

    /** Koordinat wajar: lintang -90..90, bujur -180..180 (NaN ditolak). */
    fun validateCoordinates(lat: Double, lng: Double): Boolean =
        lat in -90.0..90.0 && lng in -180.0..180.0

    private fun isDemo(entry: LocationEntry): Boolean =
        entry.source.equals("Demo", ignoreCase = true)

    private fun isAutoGps(entry: LocationEntry): Boolean =
        entry.source.equals("GPS", ignoreCase = true)

    /** Simpanan nyata terdekat dari titik sekarang, bila ada. */
    fun nearestSaved(
        saved: List<LocationEntry>, lat: Double, lng: Double
    ): Pair<LocationEntry, Double>? =
        saved.filterNot(::isDemo)
            .map { it to haversineKm(it.lat, it.lng, lat, lng) }
            .minByOrNull { it.second }

    /**
     * Putuskan apa yang dilakukan titik GPS sekarang terhadap daftar
     * tersimpan, tanpa menyentuh penyimpanan. Lokasi contoh tidak
     * pernah dianggap cocok: titik nyata pertama menggantikannya,
     * sehingga contoh lama tidak menumpuk di daftar.
     */
    fun decideAutoLocation(
        saved: List<LocationEntry>,
        lat: Double,
        lng: Double,
        permissionGranted: Boolean = true,
        activeId: Long = -1L
    ): AutoLocationDecision {
        if (!permissionGranted || !validateCoordinates(lat, lng)) {
            return AutoLocationDecision(AutoLocationAction.KEEP_CURRENT)
        }
        val nearest = nearestSaved(saved, lat, lng)
        if (nearest != null && nearest.second <= AUTO_MATCH_RADIUS_KM) {
            return AutoLocationDecision(
                AutoLocationAction.USE_SAVED, nearest.first, nearest.second
            )
        }
        val demo = saved.firstOrNull(::isDemo)
        if (demo != null) {
            return AutoLocationDecision(
                AutoLocationAction.REPLACE_DEMO, demo, nearest?.second
            )
        }
        val real = saved.filterNot(::isDemo)
        if (real.size < MAX_SAVED_LOCATIONS) {
            return AutoLocationDecision(
                AutoLocationAction.ADD_NEW, null, nearest?.second
            )
        }
        val oldestAuto = real
            .filter { isAutoGps(it) && it.id != activeId }
            .minByOrNull { it.id }
        if (oldestAuto != null) {
            return AutoLocationDecision(
                AutoLocationAction.REPLACE_OLDEST_AUTO,
                oldestAuto, nearest?.second
            )
        }
        return AutoLocationDecision(
            AutoLocationAction.USE_WITHOUT_SAVING, null, nearest?.second
        )
    }

    /**
     * Baris simpanan hasil menerapkan titik sekarang sesuai keputusan.
     * Nama tampilan pilihan pengguna dipertahankan saat memakai
     * simpanan lama; nama tempat dicari ulang dari koordinat halus
     * kecuali pengguna mengunci namanya sendiri. Mengembalikan null
     * bila titik dipakai tanpa disimpan atau lokasi dipertahankan.
     */
    fun entryForAutoLocation(
        decision: AutoLocationDecision,
        lat: Double,
        lng: Double,
        accuracyM: Float?
    ): LocationEntry? = when (decision.action) {
        AutoLocationAction.USE_SAVED -> decision.entry?.copy(
            lat = lat, lng = lng, accuracyM = accuracyM,
            placeResolved = decision.entry.placeOverride,
            note = if (decision.entry.placeOverride) decision.entry.note else null
        )
        AutoLocationAction.ADD_NEW -> LocationEntry(
            id = 0, displayName = "", placeName = "Lokasi GPS",
            lat = lat, lng = lng, source = "GPS", accuracyM = accuracyM,
            placeResolved = false, placeOverride = false, note = null
        )
        AutoLocationAction.REPLACE_DEMO,
        AutoLocationAction.REPLACE_OLDEST_AUTO -> LocationEntry(
            id = decision.entry?.id ?: 0, displayName = "",
            placeName = "Lokasi GPS",
            lat = lat, lng = lng, source = "GPS", accuracyM = accuracyM,
            placeResolved = false, placeOverride = false, note = null
        )
        AutoLocationAction.USE_WITHOUT_SAVING,
        AutoLocationAction.KEEP_CURRENT -> null
    }
}

/** Mode tema aplikasi (PRD 5.10). */
enum class ThemeMode(val id: String, val label: String) {
    TERANG("terang", "Terang"),
    GELAP("gelap", "Gelap"),
    SISTEM("sistem", "Mengikuti sistem");

    companion object {
        /** Mode dari id tersimpan; tak dikenal/kosong jatuh ke [SISTEM]. */
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: SISTEM
    }
}

/**
 * Pengaturan personalisasi v0.5, disimpan di SharedPreferences "qiblatku"
 * (sama dengan pengaturan adzan dan lokasi).
 *
 * Kunci berawalan calc_ (perhitungan), ui_ (tampilan), dan
 * active_location_id. Nilai awal mempertahankan perilaku lama:
 * metode Kemenag, Ashar Syafi'i, tanpa penyesuaian ihtiyath tambahan,
 * tema mengikuti sistem, ukuran huruf normal.
 */
class PersonalizationSettings(context: Context) {
    private val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    /** Id metode terpilih (lihat [CalcLogic.METHODS]), awal "kemenag". */
    var methodId: String
        get() = prefs.getString(KEY_METHOD_ID, CalcLogic.METHOD_KEMENAG)
            ?: CalcLogic.METHOD_KEMENAG
        set(value) = prefs.edit().putString(KEY_METHOD_ID, value).apply()

    /** Sudut Subuh kustom (derajat), awal 20. */
    var customFajrAngle: Float
        get() = prefs.getFloat(KEY_CUSTOM_FAJR, 20f)
        set(value) = prefs.edit().putFloat(KEY_CUSTOM_FAJR, value).apply()

    /** Sudut Isya kustom (derajat), awal 18. */
    var customIshaAngle: Float
        get() = prefs.getFloat(KEY_CUSTOM_ISHA, 18f)
        set(value) = prefs.edit().putFloat(KEY_CUSTOM_ISHA, value).apply()

    /** Mazhab Ashar: 1 = Syafi'i (awal), 2 = Hanafi. */
    var asrFactor: Int
        get() = prefs.getInt(KEY_ASR_FACTOR, 1)
        set(value) = prefs.edit().putInt(KEY_ASR_FACTOR, value).apply()

    /**
     * Penyesuaian ihtiyath pengguna untuk sholat [index] (0..5),
     * atau null bila belum diatur (memakai ihtiyath bawaan metode).
     */
    fun ihtiyathOverride(index: Int): Int? {
        val key = KEY_IHTIYATH_PREFIX + index
        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    /** Atur penyesuaian ihtiyath; nilai null menghapus penyesuaian. */
    fun setIhtiyathOverride(index: Int, value: Int?) {
        val editor = prefs.edit()
        if (value == null) {
            editor.remove(KEY_IHTIYATH_PREFIX + index)
        } else {
            editor.putInt(KEY_IHTIYATH_PREFIX + index, value)
        }
        editor.apply()
    }

    /** Semua penyesuaian ihtiyath yang diatur pengguna, per indeks sholat. */
    fun ihtiyathOverrides(): Map<Int, Int> =
        (0..5).mapNotNull { index -> ihtiyathOverride(index)?.let { index to it } }.toMap()

    /**
     * Parameter perhitungan akhir sesuai pengaturan saat ini.
     * [ramadanActive] menggeser Isya Makkah menjadi Maghrib+120 menit.
     */
    fun params(ramadanActive: Boolean = false): CalcParams = CalcLogic.params(
        methodId = methodId,
        customFajr = customFajrAngle.toDouble(),
        customIsha = customIshaAngle.toDouble(),
        asrFactor = asrFactor,
        ihtiyathOverrides = ihtiyathOverrides(),
        ramadanActive = ramadanActive
    )

    /** Label ringkas metode terpilih untuk ditampilkan di Pengaturan. */
    fun methodLabel(ramadanActive: Boolean = false): String = CalcLogic.methodLabel(
        methodId = methodId,
        customFajr = customFajrAngle.toDouble(),
        customIsha = customIshaAngle.toDouble(),
        asrFactor = asrFactor,
        ramadanActive = ramadanActive
    )

    /** Mode tema terpilih, awal mengikuti sistem. */
    var themeMode: ThemeMode
        get() = ThemeMode.fromId(prefs.getString(KEY_THEME_MODE, ThemeMode.SISTEM.id))
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value.id).apply()

    /**
     * Skala ukuran huruf aplikasi, awal 1.0.
     * Pilihan yang ditawarkan: [FONT_SCALE_OPTIONS].
     */
    var fontScale: Float
        get() = prefs.getFloat(KEY_FONT_SCALE, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_FONT_SCALE, value).apply()

    /** Animasi halus menyala (v2.7.3), awal menyala. */
    var smoothAnimations: Boolean
        get() = prefs.getBoolean(KEY_SMOOTH_ANIMATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_SMOOTH_ANIMATIONS, value).apply()

    /** Id lokasi aktif; -1 berarti belum ada lokasi tersimpan yang aktif. */
    var activeLocationId: Long
        get() = prefs.getLong(KEY_ACTIVE_LOCATION_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_ACTIVE_LOCATION_ID, value).apply()

    companion object {
        /** Pilihan skala huruf: kecil, normal, besar, sangat besar. */
        val FONT_SCALE_OPTIONS = listOf(0.9f, 1.0f, 1.15f, 1.3f)

        private const val KEY_METHOD_ID = "calc_method_id"
        private const val KEY_CUSTOM_FAJR = "calc_custom_fajr_angle"
        private const val KEY_CUSTOM_ISHA = "calc_custom_isha_angle"
        private const val KEY_ASR_FACTOR = "calc_asr_factor"
        private const val KEY_IHTIYATH_PREFIX = "calc_ihtiyath_override_"
        private const val KEY_THEME_MODE = "ui_theme_mode"
        private const val KEY_FONT_SCALE = "ui_font_scale"
        private const val KEY_ACTIVE_LOCATION_ID = "active_location_id"
        private const val KEY_SMOOTH_ANIMATIONS = "ui_smooth_animations"
    }
}
