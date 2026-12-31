package id.qiblatku.app

import id.qiblatku.app.navigation.*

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
