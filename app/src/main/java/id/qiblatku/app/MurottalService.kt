package id.qiblatku.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Keadaan pemutar murottal yang dibaca layar Al-Qur'an.
 * Layanan memperbaruinya; layar memasang [listener] untuk menggambar
 * ulang sorotan ayat dan tombol putar/jeda.
 */
object MurottalState {
    var surah: Int = 0
    var ayah: Int = -1
    var reciterId: String = "alafasy"
    var playing: Boolean = false
    var loading: Boolean = false
    var paused: Boolean = false
    var speed: Float = 1.0f
    var repeats: Int = 1
    var round: Int = 1
    var rangeFrom: Int = 1
    var rangeTo: Int = 0 // 0 = sampai akhir surah
    var errorMessage: String? = null
    /**
     * True sesaat setelah rentang putar selesai dengan sendirinya
     * (bukan dijeda pengguna). Layar tajwid memakainya untuk
     * mengembalikan tombol contoh ke keadaan putar; layar Al-Qur'an
     * mengabaikannya. Dibersihkan pada putar/jeda/lanjut/berhenti
     * berikutnya.
     */
    var finishedRange: Boolean = false
    /**
     * Posisi kata yang sedang dibaca dalam ayat aktif (mulai 1,
     * 0 = tidak ada sorotan kata), untuk sorotan kata per kata
     * v2.1.3. Ayatnya tetap [ayah] (0 = basmalah pembuka).
     */
    var wordPosition: Int = 0
    /**
     * True bila sorotan kata memakai data waktu kata asli dari
     * sumber audio, false bila perkiraan dari lama ayat, null
     * bila belum diketahui. UI menyatakannya jujur bahasa awam.
     */
    var wordTimingReal: Boolean? = null
    var listener: (() -> Unit)? = null

    fun notifyChanged() {
        Handler(Looper.getMainLooper()).post { listener?.invoke() }
    }
}

/** Berkas unduhan murottal offline di penyimpanan privat aplikasi. */
object MurottalDownloads {

    fun dir(context: Context): File =
        File(context.filesDir, "murottal").apply { mkdirs() }

    fun audioFile(context: Context, reciter: MurottalLogic.Reciter, surah: Int): File =
        File(dir(context), MurottalLogic.downloadFileName(reciter, surah))

    fun timingsFile(context: Context, reciter: MurottalLogic.Reciter, surah: Int): File =
        File(dir(context), MurottalLogic.timingsFileName(reciter, surah))

    fun wordTimingsFile(
        context: Context, reciter: MurottalLogic.Reciter, surah: Int
    ): File =
        File(dir(context), MurottalLogic.wordTimingsFileName(reciter, surah))

    fun isDownloaded(context: Context, reciter: MurottalLogic.Reciter, surah: Int): Boolean {
        val file = audioFile(context, reciter, surah)
        return file.exists() && file.length() > 0
    }

    fun downloadedSurahs(context: Context): List<Pair<MurottalLogic.Reciter, Int>> {
        val result = mutableListOf<Pair<MurottalLogic.Reciter, Int>>()
        for (reciter in MurottalLogic.RECITERS) {
            for (surah in 1..114) {
                if (isDownloaded(context, reciter, surah)) result.add(reciter to surah)
            }
        }
        return result
    }

    fun totalBytes(context: Context): Long =
        dir(context).listFiles()?.sumOf { it.length() } ?: 0L

    fun delete(context: Context, reciter: MurottalLogic.Reciter, surah: Int) {
        audioFile(context, reciter, surah).delete()
        timingsFile(context, reciter, surah).delete()
        wordTimingsFile(context, reciter, surah).delete()
    }

    fun deleteAll(context: Context) {
        dir(context).listFiles()?.forEach { it.delete() }
    }

    fun isWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Ukuran berkas dari server (HEAD), -1 bila tidak diketahui. */
    fun remoteSize(url: String): Long {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("User-Agent", "Qiblatku/1.2")
            if (connection.responseCode in 200..299) {
                connection.contentLengthLong
            } else {
                -1L
            }
        } catch (_: Exception) {
            -1L
        } finally {
            connection?.disconnect()
        }
    }

    @Volatile
    var cancelRequested: Boolean = false

    /**
     * Mengunduh satu surah (audio + data waktu ayat) di utas latar.
     * [onProgress] menerima (byte selesai, total byte atau -1).
     * Mengembalikan null bila berhasil, atau pesan kesalahan awam.
     */
    fun download(
        context: Context,
        reciter: MurottalLogic.Reciter,
        surah: Int,
        onProgress: (Long, Long) -> Unit
    ): String? {
        cancelRequested = false
        val target = audioFile(context, reciter, surah)
        val partial = File(target.parentFile, target.name + ".part")
        var connection: HttpURLConnection? = null
        try {
            // Data waktu ayat dulu (kecil), agar sorotan siap offline.
            val timingsJson = fetchText(MurottalLogic.ayahTimingsUrl(reciter, surah))
            if (timingsJson != null &&
                MurottalLogic.parseAyahTimings(timingsJson).isNotEmpty()
            ) {
                timingsFile(context, reciter, surah)
                    .writeText(timingsJson, Charsets.UTF_8)
            }
            // Data waktu kata juga (kecil), agar sorotan kata per
            // kata tetap jalan saat didengar tanpa internet.
            val wordJson = fetchText(
                MurottalLogic.wordTimingsUrl(reciter, surah)
            )
            if (wordJson != null &&
                MurottalLogic.parseWordTimings(wordJson).isNotEmpty()
            ) {
                wordTimingsFile(context, reciter, surah)
                    .writeText(wordJson, Charsets.UTF_8)
            }
            connection = URL(MurottalLogic.surahAudioUrl(reciter, surah))
                .openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "Qiblatku/1.2")
            if (connection.responseCode !in 200..299) {
                return "Server audio menjawab ${connection.responseCode}. " +
                    "Coba lagi nanti."
            }
            val total = connection.contentLengthLong
            var done = 0L
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        if (cancelRequested) {
                            partial.delete()
                            return "Unduhan dibatalkan."
                        }
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        done += read
                        onProgress(done, total)
                    }
                }
            }
            if (total > 0 && done < total) {
                partial.delete()
                return "Unduhan terputus di tengah jalan. Periksa " +
                    "koneksi lalu coba lagi."
            }
            if (target.exists()) target.delete()
            if (!partial.renameTo(target)) {
                partial.copyTo(target, overwrite = true)
                partial.delete()
            }
            return null
        } catch (_: Exception) {
            partial.delete()
            return "Unduhan gagal. Periksa koneksi internet lalu coba lagi."
        } finally {
            connection?.disconnect()
        }
    }

    fun fetchText(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", "Qiblatku/1.2")
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}

/**
 * Layanan latar depan pemutar murottal v1.2.
 *
 * Satu berkas MP3 per surah dari MP3Quran.net diputar (streaming atau
 * unduhan offline), dan data waktu ayat dipakai untuk menyorot ayat,
 * melompat per ayat, dan mengulang rentang untuk hafalan. Basmalah
 * pembuka adalah ayat 0 pada data waktu, bukan ayat bernomor.
 * Adzan selalu didahulukan: layanan adzan meminta fokus audio dan
 * penerima adzan mengirim perintah jeda ke layanan ini.
 */
class MurottalService : Service() {

    private var player: MediaPlayer? = null
    private var timings: List<MurottalLogic.AyahTiming> = emptyList()
    // Sorotan kata per kata (v2.1.3): data waktu kata asli dari
    // sumber yang sama; kosong berarti sorotan diperkirakan dari
    // lama ayat dibagi bobot panjang kata [ayahWordWeights].
    private var wordTimings: List<MurottalLogic.WordTiming> = emptyList()
    private var ayahWordWeights: Map<Int, List<Int>> = emptyMap()
    // Bug v1.2.0: seekTo() bersifat asinkron. Memulai putar dan
    // membaca posisi sebelum seek selesai membuat audio terdengar
    // dari awal surah dan ayat aktif melompat ke basmalah/ayat 1.
    // Target seek yang belum selesai disimpan di sini; ticker
    // mengabaikan posisi lama sampai seek benar-benar sampai.
    private var pendingSeekMs: Long? = null
    private var startAfterSeek = false
    // Permintaan putar terbaru menang; hasil muat data waktu dari
    // ketukan lama tidak boleh menimpa ketukan yang lebih baru.
    private var playGeneration = 0
    // Ulangan khusus sesi ini (contoh tajwid selalu 1 kali) tanpa
    // mengubah pengaturan ulangan hafalan pengguna. Null berarti
    // mengikuti MurottalState.repeats.
    private var sessionRepeats: Int? = null
    // Id pelajaran tajwid pemilik audio sesi ini, agar ketukan
    // notifikasi kembali ke pelajaran itu, bukan ke Al-Qur'an.
    private var sessionTajwidLessonId: String? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain = false
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            tick()
            handler.postDelayed(this, 120)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> {
                val surah = intent.getIntExtra(EXTRA_SURAH, 1)
                val ayah = intent.getIntExtra(EXTRA_AYAH, 1)
                val reciterId = intent.getStringExtra(EXTRA_RECITER) ?: "alafasy"
                val rangeFrom = intent.getIntExtra(EXTRA_RANGE_FROM, ayah)
                val rangeTo = intent.getIntExtra(EXTRA_RANGE_TO, 0)
                val sessionRepeats = intent
                    .getIntExtra(EXTRA_SESSION_REPEATS, -1)
                    .takeIf { it >= 0 }
                playSurah(
                    surah, ayah, reciterId, rangeFrom, rangeTo,
                    sessionRepeats,
                    intent.getStringExtra(EXTRA_TAJWID_LESSON)
                )
            }
            ACTION_PAUSE -> pausePlayback(byUser = true)
            ACTION_RESUME -> resumePlayback()
            ACTION_TOGGLE -> if (MurottalState.playing) {
                pausePlayback(byUser = true)
            } else {
                resumePlayback()
            }
            ACTION_NEXT -> jumpAyah(1)
            ACTION_PREV -> jumpAyah(-1)
            ACTION_STOP -> stopPlayback()
            ACTION_SET_SPEED -> {
                MurottalState.speed = intent.getFloatExtra(EXTRA_SPEED, 1.0f)
                applySpeed()
                savePrefs()
                MurottalState.notifyChanged()
            }
            ACTION_SET_REPEAT -> {
                sessionRepeats = null
                MurottalState.repeats = intent.getIntExtra(EXTRA_REPEATS, 1)
                MurottalState.round = 1
                savePrefs()
                MurottalState.notifyChanged()
            }
        }
        return START_NOT_STICKY
    }

    private fun playSurah(
        surah: Int, ayah: Int, reciterId: String, rangeFrom: Int,
        rangeTo: Int, sessionRepeats: Int? = null,
        tajwidLessonId: String? = null
    ) {
        this.sessionRepeats = sessionRepeats
        sessionTajwidLessonId = tajwidLessonId
        MurottalState.finishedRange = false
        val reciter = MurottalLogic.reciter(reciterId)
        MurottalState.surah = surah
        MurottalState.ayah = ayah
        MurottalState.reciterId = reciter.id
        MurottalState.rangeFrom = rangeFrom
        MurottalState.rangeTo = rangeTo
        MurottalState.round = 1
        MurottalState.loading = true
        MurottalState.paused = false
        MurottalState.errorMessage = null
        MurottalState.wordPosition = 0
        MurottalState.wordTimingReal = null
        val generation = ++playGeneration
        startForegroundWithNotification()
        MurottalState.notifyChanged()

        thread(name = "murottal-load") {
            val loadedTimings = loadTimings(reciter, surah)
            val loadedWords = loadWordTimings(reciter, surah)
            val loadedWeights = loadAyahWordWeights(surah)
            handler.post {
                if (generation != playGeneration) return@post
                timings = loadedTimings
                wordTimings = loadedWords
                ayahWordWeights = loadedWeights
                MurottalState.wordTimingReal = loadedWords.isNotEmpty()
                startPlayer(reciter, surah, ayah)
            }
        }
    }

    private fun loadTimings(
        reciter: MurottalLogic.Reciter, surah: Int
    ): List<MurottalLogic.AyahTiming> {
        val cached = MurottalDownloads.timingsFile(this, reciter, surah)
        if (cached.exists()) {
            val parsed = try {
                MurottalLogic.parseAyahTimings(cached.readText(Charsets.UTF_8))
            } catch (_: Exception) {
                emptyList()
            }
            if (parsed.isNotEmpty()) return parsed
        }
        val json = MurottalDownloads.fetchText(
            MurottalLogic.ayahTimingsUrl(reciter, surah)
        ) ?: return emptyList()
        val parsed = MurottalLogic.parseAyahTimings(json)
        if (parsed.isNotEmpty()) {
            try {
                cached.writeText(json, Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }
        return parsed
    }

    /**
     * Data waktu kata asli satu surah: dari simpanan unduhan bila
     * ada, selain itu diambil sekali dari sumber audio lalu
     * disimpan. Kosong berarti sorotan kata memakai perkiraan.
     */
    private fun loadWordTimings(
        reciter: MurottalLogic.Reciter, surah: Int
    ): List<MurottalLogic.WordTiming> {
        val cached = MurottalDownloads.wordTimingsFile(this, reciter, surah)
        if (cached.exists()) {
            val parsed = try {
                MurottalLogic.parseWordTimings(
                    cached.readText(Charsets.UTF_8)
                )
            } catch (_: Exception) {
                emptyList()
            }
            if (parsed.isNotEmpty()) return parsed
        }
        val json = MurottalDownloads.fetchText(
            MurottalLogic.wordTimingsUrl(reciter, surah)
        ) ?: return emptyList()
        val parsed = MurottalLogic.parseWordTimings(json)
        if (parsed.isNotEmpty()) {
            try {
                cached.writeText(json, Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }
        return parsed
    }

    /**
     * Bobot panjang kata tiap ayat surah ini dari teks mushaf
     * yang dibundel, untuk sorotan perkiraan bila data waktu
     * kata asli tidak tersedia. Ayat 0 = basmalah pembuka;
     * ayat 1 memakai teks tampil bersih tanpa basmalah kepala.
     */
    private fun loadAyahWordWeights(surah: Int): Map<Int, List<Int>> {
        val weights = mutableMapOf<Int, List<Int>>()
        if (QuranData.hasBasmalahHeader(surah)) {
            weights[0] = MurottalLogic.wordWeights(QuranData.BASMALAH)
        }
        try {
            assets.open("quran_uthmani.txt")
                .bufferedReader(Charsets.UTF_8).useLines { lines ->
                    for (line in lines) {
                        val parts = line.split("|", limit = 3)
                        if (parts.size < 3) continue
                        if (parts[0].toIntOrNull() != surah) continue
                        val ayah = parts[1].toIntOrNull() ?: continue
                        val display = QuranData.displayAyahText(
                            surah, ayah, parts[2]
                        )
                        weights[ayah] =
                            MurottalLogic.wordWeights(display)
                    }
                }
        } catch (_: Exception) {
            // Tanpa bobot, sorotan perkiraan mati; sorotan ayat
            // dan pemutaran tetap jalan seperti sebelumnya.
        }
        return weights
    }

    /**
     * Kata yang sedang dibaca pada [positionMs]: dari data waktu
     * kata asli bila ada, selain itu perkiraan dari lama ayat
     * aktif. Mengembalikan (ayat, posisi kata) atau null.
     */
    private fun wordAt(positionMs: Long): Pair<Int, Int>? {
        if (wordTimings.isNotEmpty()) {
            val word = MurottalLogic.wordAtPosition(
                wordTimings, positionMs
            ) ?: return null
            return word.ayah to word.position
        }
        val ayahNow = MurottalLogic.ayahAtPosition(timings, positionMs)
            ?: return null
        val timing = MurottalLogic.timingFor(timings, ayahNow)
            ?: return null
        val weights = ayahWordWeights[ayahNow] ?: return null
        val position = MurottalLogic.estimatedWordPosition(
            weights, timing.startMs, timing.endMs, positionMs
        ) ?: return null
        return ayahNow to position
    }

    private fun startPlayer(reciter: MurottalLogic.Reciter, surah: Int, ayah: Int) {
        releasePlayer()
        requestAudioFocus()
        val local = MurottalDownloads.audioFile(this, reciter, surah)
        val source = if (local.exists() && local.length() > 0) {
            local.absolutePath
        } else {
            MurottalLogic.surahAudioUrl(reciter, surah)
        }
        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(source)
            mp.setOnSeekCompleteListener { seeked ->
                // Baru mulai berbunyi SETELAH seek sampai di ayat
                // tujuan, agar tidak terdengar dari awal surah.
                pendingSeekMs = null
                if (startAfterSeek && player === seeked) {
                    startAfterSeek = false
                    beginPlayback(seeked)
                }
            }
            mp.setOnPreparedListener { prepared ->
                val targetMs = MurottalLogic.seekTargetMs(timings, surah, ayah)
                if (targetMs == null && ayah > 1) {
                    // Tanpa data waktu ayat, jangan diam-diam memutar
                    // dari awal surah; beri tahu pengguna dengan jujur.
                    MurottalState.loading = false
                    MurottalState.playing = false
                    MurottalState.errorMessage =
                        "Data waktu ayat surah ini belum dapat dimuat, " +
                            "jadi murottal belum bisa mulai tepat di ayat " +
                            "$ayah. Sambungkan internet sekali lalu coba lagi."
                    updateNotification()
                    MurottalState.notifyChanged()
                    return@setOnPreparedListener
                }
                MurottalState.loading = false
                if (targetMs != null && targetMs > 0L) {
                    pendingSeekMs = targetMs
                    startAfterSeek = true
                    prepared.seekTo(
                        targetMs,
                        MediaPlayer.SEEK_CLOSEST
                    )
                } else {
                    pendingSeekMs = null
                    beginPlayback(prepared)
                }
            }
            mp.setOnCompletionListener { onSurahCompleted() }
            mp.setOnErrorListener { _, _, _ ->
                MurottalState.loading = false
                MurottalState.playing = false
                MurottalState.errorMessage =
                    "Audio tidak dapat diputar. Periksa koneksi internet, " +
                        "atau unduh surah ini dulu, lalu coba lagi."
                updateNotification()
                MurottalState.notifyChanged()
                true
            }
            player = mp
            mp.prepareAsync()
        } catch (_: Exception) {
            MurottalState.loading = false
            MurottalState.playing = false
            MurottalState.errorMessage =
                "Audio tidak dapat diputar. Periksa koneksi internet lalu coba lagi."
            MurottalState.notifyChanged()
        }
    }

    private fun beginPlayback(mp: MediaPlayer) {
        applySpeed()
        try {
            mp.start()
        } catch (_: Exception) {
            MurottalState.errorMessage =
                "Audio tidak dapat diputar. Ketuk putar sekali lagi."
            MurottalState.notifyChanged()
            return
        }
        MurottalState.playing = true
        MurottalState.paused = false
        savePrefs()
        updateNotification()
        MurottalState.notifyChanged()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    /** Seek dengan penjaga posisi lama sampai seek selesai. */
    private fun seekPlayerTo(mp: MediaPlayer, targetMs: Long) {
        pendingSeekMs = targetMs
        try {
            mp.seekTo(targetMs, MediaPlayer.SEEK_CLOSEST)
        } catch (_: Exception) {
            pendingSeekMs = null
        }
    }

    private fun tick() {
        val mp = player ?: return
        if (!MurottalState.playing) return
        val position = try {
            mp.currentPosition.toLong()
        } catch (_: Exception) {
            return
        }
        // Abaikan posisi lama selama seek ke ayat tujuan berjalan.
        if (!MurottalLogic.shouldAcceptPosition(pendingSeekMs, position)) {
            return
        }
        pendingSeekMs = null
        // Ulang rentang hafalan.
        val rangeTo = MurottalState.rangeTo
        if (rangeTo > 0) {
            val endTiming = MurottalLogic.timingFor(timings, rangeTo)
            val startTiming = MurottalLogic.timingFor(
                timings, MurottalState.rangeFrom
            )
            if (endTiming != null && startTiming != null) {
                when (
                    MurottalLogic.repeatDecision(
                        position, endTiming.endMs,
                        MurottalState.round,
                        sessionRepeats ?: MurottalState.repeats
                    )
                ) {
                    "ulang" -> {
                        MurottalState.round++
                        seekPlayerTo(mp, startTiming.startMs)
                        MurottalState.ayah = MurottalState.rangeFrom
                        MurottalState.wordPosition = 0
                        updateNotification()
                        MurottalState.notifyChanged()
                        return
                    }
                    "selesai" -> {
                        pausePlayback(byUser = true)
                        seekPlayerTo(mp, startTiming.startMs)
                        MurottalState.round = 1
                        MurottalState.finishedRange = true
                        MurottalState.notifyChanged()
                        return
                    }
                }
            }
        }
        val ayahNow = MurottalLogic.ayahAtPosition(timings, position)
        val wordNow = wordAt(position)
        val ayahChanged = ayahNow != null &&
            ayahNow != MurottalState.ayah
        // Kata hanya dipercaya bila ayatnya sama dengan ayat
        // aktif; di perbatasan ayat sorotan ayat yang memimpin.
        val wordPosition = if (wordNow != null &&
            (ayahNow == null || wordNow.first == ayahNow)
        ) {
            wordNow.second
        } else {
            0
        }
        val wordChanged = wordPosition != MurottalState.wordPosition
        if (ayahChanged) {
            MurottalState.ayah = ayahNow!!
            savePrefs()
            updateNotification()
        }
        if (wordChanged) MurottalState.wordPosition = wordPosition
        if (ayahChanged || wordChanged) {
            MurottalState.notifyChanged()
        }
    }

    private fun onSurahCompleted() {
        // Rentang ulang ditangani ticker; selesai surah penuh lanjut
        // ke surah berikutnya kecuali sedang mode rentang.
        if (MurottalState.rangeTo > 0) {
            pausePlayback(byUser = true)
            MurottalState.finishedRange = true
            MurottalState.notifyChanged()
            return
        }
        val next = MurottalState.surah + 1
        if (next <= 114) {
            playSurah(next, 1, MurottalState.reciterId, 1, 0)
        } else {
            stopPlayback()
        }
    }

    private fun jumpAyah(delta: Int) {
        val info = QuranData.surah(MurottalState.surah.coerceIn(1, 114))
        val target = (MurottalState.ayah + delta).coerceIn(0, info.ayahCount)
        val timing = MurottalLogic.timingFor(timings, target)
        val mp = player
        if (mp != null && timing != null) {
            try {
                seekPlayerTo(mp, timing.startMs)
                MurottalState.ayah = target
                MurottalState.wordPosition = 0
                if (!MurottalState.playing) resumePlayback()
                updateNotification()
                MurottalState.notifyChanged()
                return
            } catch (_: Exception) {
            }
        }
        playSurah(
            MurottalState.surah, target.coerceAtLeast(1),
            MurottalState.reciterId, MurottalState.rangeFrom,
            MurottalState.rangeTo, sessionRepeats,
            sessionTajwidLessonId
        )
    }

    private fun pausePlayback(byUser: Boolean) {
        MurottalState.finishedRange = false
        try {
            if (player?.isPlaying == true) player?.pause()
        } catch (_: Exception) {
        }
        MurottalState.playing = false
        MurottalState.paused = true
        if (byUser) resumeOnFocusGain = false
        savePrefs()
        updateNotification()
        MurottalState.notifyChanged()
    }

    private fun resumePlayback() {
        MurottalState.finishedRange = false
        val mp = player
        if (mp == null) {
            val prefs = getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            playSurah(
                prefs.getInt("murottal_surah", 1),
                prefs.getInt("murottal_ayah", 1),
                prefs.getString("murottal_reciter", "alafasy") ?: "alafasy",
                prefs.getInt("murottal_ayah", 1), 0
            )
            return
        }
        requestAudioFocus()
        try {
            applySpeed()
            mp.start()
            MurottalState.playing = true
        MurottalState.paused = false
            handler.removeCallbacks(ticker)
            handler.post(ticker)
        } catch (_: Exception) {
            MurottalState.errorMessage =
                "Audio tidak dapat dilanjutkan. Ketuk putar sekali lagi."
        }
        updateNotification()
        MurottalState.notifyChanged()
    }

    private fun stopPlayback() {
        MurottalState.finishedRange = false
        sessionRepeats = null
        sessionTajwidLessonId = null
        handler.removeCallbacks(ticker)
        releasePlayer()
        abandonAudioFocus()
        MurottalState.playing = false
        MurottalState.loading = false
        MurottalState.paused = false
        MurottalState.wordPosition = 0
        savePrefs()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        MurottalState.notifyChanged()
    }

    private fun releasePlayer() {
        pendingSeekMs = null
        startAfterSeek = false
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        player?.release()
        player = null
    }

    private fun applySpeed() {
        val mp = player ?: return
        try {
            mp.playbackParams = mp.playbackParams.setSpeed(MurottalState.speed)
        } catch (_: Exception) {
            // Sebagian perangkat lama menolak kecepatan tertentu;
            // pemutaran tetap jalan pada kecepatan normal.
        }
    }

    private fun requestAudioFocus() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    // Adzan/panggilan masuk didahulukan: murottal jeda.
                    if (MurottalState.playing) {
                        resumeOnFocusGain =
                            change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                        pausePlayback(byUser = false)
                    }
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    try {
                        player?.setVolume(0.3f, 0.3f)
                    } catch (_: Exception) {
                    }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    try {
                        player?.setVolume(1.0f, 1.0f)
                    } catch (_: Exception) {
                    }
                    if (resumeOnFocusGain) {
                        resumeOnFocusGain = false
                        resumePlayback()
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener(listener)
                .build()
            audioManager.requestAudioFocus(audioFocusRequest!!)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                listener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let {
                (getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                    .abandonAudioFocusRequest(it)
            }
        }
        audioFocusRequest = null
    }

    private fun savePrefs() {
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
            .putInt("murottal_surah", MurottalState.surah)
            .putInt("murottal_ayah", MurottalState.ayah.coerceAtLeast(1))
            .putString("murottal_reciter", MurottalState.reciterId)
            .putFloat("murottal_speed", MurottalState.speed)
            .putInt("murottal_repeats", MurottalState.repeats)
            .apply()
    }

    private fun startForegroundWithNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification() {
        if (MurottalState.surah == 0) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Murottal", NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol pemutar murottal Al-Qur'an"
                setSound(null, null)
            }
            manager.createNotificationChannel(channel)
        }
        val reciter = MurottalLogic.reciter(MurottalState.reciterId)
        val title = if (MurottalState.surah in 1..114) {
            MurottalLogic.positionLabel(
                MurottalLogic.QueueItem(MurottalState.surah, MurottalState.ayah)
            )
        } else {
            "Murottal Al-Qur'an"
        }
        val openIntent = PendingIntent.getActivity(
            this, 10,
            Intent(this, MainActivity::class.java).apply {
                val lessonId = sessionTajwidLessonId
                if (lessonId != null) {
                    // Audio contoh tajwid: kembali ke pelajaran,
                    // bukan terlempar ke layar Al-Qur'an.
                    putExtra(
                        MainActivity.EXTRA_SCREEN,
                        MainActivity.SCREEN_TAJWID_LESSON
                    )
                    putExtra(EXTRA_TAJWID_LESSON, lessonId)
                } else {
                    putExtra(
                        MainActivity.EXTRA_SCREEN,
                        MainActivity.SCREEN_QURAN
                    )
                }
                putExtra(EXTRA_SURAH, MurottalState.surah)
                putExtra(EXTRA_AYAH, MurottalState.ayah.coerceAtLeast(1))
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        fun actionIntent(action: String, code: Int): PendingIntent =
            PendingIntent.getService(
                this, code,
                Intent(this, MurottalService::class.java).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION") Notification.Builder(this)
        }
        return builder
            .setSmallIcon(R.drawable.ic_headphones)
            .setContentTitle(title)
            .setContentText(Lang.tr("Murottal ${reciter.displayName}"))
            .setContentIntent(openIntent)
            .setOngoing(MurottalState.playing)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(
                Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(
                        this, R.drawable.ic_skip_back
                    ), "Ayat sebelumnya", actionIntent(ACTION_PREV, 11)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(
                        this,
                        if (MurottalState.playing) R.drawable.ic_pause
                        else R.drawable.ic_play
                    ),
                    if (MurottalState.playing) "Jeda" else "Putar",
                    actionIntent(ACTION_TOGGLE, 12)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(
                        this, R.drawable.ic_skip_forward
                    ), "Ayat berikutnya", actionIntent(ACTION_NEXT, 13)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(
                        this, R.drawable.ic_stop
                    ), "Berhenti", actionIntent(ACTION_STOP, 14)
                ).build()
            )
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "id.qiblatku.app.MUROTTAL_PLAY"
        const val ACTION_PAUSE = "id.qiblatku.app.MUROTTAL_PAUSE"
        const val ACTION_RESUME = "id.qiblatku.app.MUROTTAL_RESUME"
        const val ACTION_TOGGLE = "id.qiblatku.app.MUROTTAL_TOGGLE"
        const val ACTION_NEXT = "id.qiblatku.app.MUROTTAL_NEXT"
        const val ACTION_PREV = "id.qiblatku.app.MUROTTAL_PREV"
        const val ACTION_STOP = "id.qiblatku.app.MUROTTAL_STOP"
        const val ACTION_SET_SPEED = "id.qiblatku.app.MUROTTAL_SPEED"
        const val ACTION_SET_REPEAT = "id.qiblatku.app.MUROTTAL_REPEAT"
        const val EXTRA_SURAH = "murottal_surah"
        const val EXTRA_AYAH = "murottal_ayah"
        const val EXTRA_RECITER = "murottal_reciter"
        const val EXTRA_RANGE_FROM = "murottal_range_from"
        const val EXTRA_RANGE_TO = "murottal_range_to"
        const val EXTRA_SPEED = "murottal_speed"
        const val EXTRA_REPEATS = "murottal_repeats"
        const val EXTRA_SESSION_REPEATS = "murottal_session_repeats"
        const val EXTRA_TAJWID_LESSON = "murottal_tajwid_lesson"
        private const val CHANNEL_ID = "murottal"
        private const val NOTIFICATION_ID = 1002

        fun send(context: Context, intent: Intent) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {
                // Layanan latar ditolak sistem; layar menampilkan
                // keadaan terakhir dan pengguna dapat mencoba lagi.
            }
        }
    }
}
