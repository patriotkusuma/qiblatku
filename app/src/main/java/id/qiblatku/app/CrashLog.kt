package id.qiblatku.app

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Catatan crash lokal v1.1: hanya tersimpan di perangkat pengguna,
 * tanpa analitik pihak ketiga dan tanpa unggahan otomatis.
 *
 * Pengguna dapat melihat ringkasannya di Bantuan & tentang dan
 * membagikannya secara sukarela lewat laporan diagnostik.
 * Catatan dibatasi ukurannya dan tidak memuat lokasi/data ibadah:
 * yang ditulis hanya waktu, utas, jenis pengecualian, pesan, dan
 * beberapa baris jejak tumpukan teratas.
 */
object CrashLog {

    private const val FILE_NAME = "crash-log.txt"
    private const val MAX_BYTES = 64 * 1024
    private const val MAX_ENTRIES = 10
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                append(appContext, thread.name, error)
            } catch (_: Exception) {
                // Pencatatan tidak boleh menghalangi penanganan bawaan.
            }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun append(context: Context, threadName: String, error: Throwable) {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val entry = buildString {
            appendLine("[$stamp] utas=$threadName")
            appendLine("${error.javaClass.name}: ${error.message ?: "(tanpa pesan)"}")
            error.stackTrace.take(8).forEach { frame ->
                appendLine("  at $frame")
            }
            appendLine("---")
        }
        val target = file(context)
        val old = if (target.exists()) {
            try {
                target.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                ""
            }
        } else {
            ""
        }
        var combined = old + entry
        // Simpan hanya entri terakhir agar berkas tidak membengkak.
        val entries = combined.split("---\n").filter { it.isNotBlank() }
        if (entries.size > MAX_ENTRIES) {
            combined = entries.takeLast(MAX_ENTRIES)
                .joinToString("---\n") { it.trimEnd() } + "\n---\n"
        }
        while (combined.toByteArray(Charsets.UTF_8).size > MAX_BYTES &&
            combined.contains("---\n")
        ) {
            combined = combined.substringAfter("---\n")
        }
        target.writeText(combined, Charsets.UTF_8)
    }

    /** Ringkasan entri terakhir untuk layar Bantuan/laporan. */
    fun summary(context: Context): String {
        val target = file(context)
        if (!target.exists()) return ""
        val text = try {
            target.readText(Charsets.UTF_8)
        } catch (_: Exception) {
            return ""
        }
        val entries = text.split("---\n").filter { it.isNotBlank() }
        if (entries.isEmpty()) return ""
        val last = entries.last().trim()
        return if (entries.size > 1) {
            "Ada ${entries.size} catatan gangguan. Terakhir:\n$last"
        } else {
            last
        }
    }

    fun hasEntries(context: Context): Boolean = summary(context).isNotEmpty()

    fun clear(context: Context) {
        try {
            file(context).delete()
        } catch (_: Exception) {
        }
    }
}
