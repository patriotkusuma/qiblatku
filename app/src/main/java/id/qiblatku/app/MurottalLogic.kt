package id.qiblatku.app

import java.util.Locale
import kotlin.math.roundToLong

/**
 * Logika murni pemutar murottal v1.2 (tanpa Android, teruji JVM):
 * antrean putar per ayat, aturan basmalah audio, ulang ayat/rentang
 * untuk hafalan, kecepatan, dan penamaan berkas unduhan offline.
 *
 * Basmalah audio konsisten dengan tampilan v1.0.1:
 * - Surah selain Al-Fatihah dan At-Taubah: basmalah pembuka diputar
 *   sebagai item kepala surah (ayah = 0), bukan ayat bernomor.
 * - Al-Fatihah: basmalah adalah ayat 1, tidak ada item tambahan.
 * - At-Taubah: tanpa basmalah pembuka.
 * Berkas audio basmalah memakai berkas ayat 1 Al-Fatihah dari sumber
 * yang sama, sehingga tidak ada rekaman tambahan yang perlu diunduh.
 */
object MurottalLogic {

    /** Satu item antrean. ayah 0 = basmalah pembuka (bukan ayat). */
    data class QueueItem(val surah: Int, val ayah: Int) {
        val isBasmalahHeader: Boolean get() = ayah == 0
    }

    val SPEEDS: List<Float> = listOf(0.75f, 1.0f, 1.25f, 1.5f)

    /** Keadaan tombol putar pada kartu satu ayat (v1.4.1). */
    enum class AyahButton { PLAY, PAUSE, RESUME }

    /**
     * Tombol ayat berubah mengikuti keadaan audio: ayat yang sedang
     * diputar menunjukkan jeda, ayat yang dijeda menunjukkan putar
     * lagi, ayat lain selalu putar. Tombol berhenti hanya tampil
     * pada ayat aktif (sedang diputar, disiapkan, atau dijeda).
     */
    fun ayahButton(
        cardSurah: Int, cardAyah: Int,
        stateSurah: Int, stateAyah: Int,
        playing: Boolean, loading: Boolean, paused: Boolean
    ): AyahButton {
        val active = cardSurah == stateSurah && cardAyah == stateAyah
        return when {
            active && (playing || loading) -> AyahButton.PAUSE
            active && paused -> AyahButton.RESUME
            else -> AyahButton.PLAY
        }
    }

    fun ayahIsActive(
        cardSurah: Int, cardAyah: Int,
        stateSurah: Int, stateAyah: Int,
        playing: Boolean, loading: Boolean, paused: Boolean
    ): Boolean = cardSurah == stateSurah && cardAyah == stateAyah &&
        (playing || loading || paused)

    /** Pilihan jumlah ulangan; 0 berarti tanpa batas sampai dihentikan. */
    val REPEAT_CHOICES: List<Int> = listOf(1, 3, 5, 10, 0)

    fun speedLabel(speed: Float): String = when (speed) {
        0.75f -> "0,75x"
        1.0f -> "1x"
        1.25f -> "1,25x"
        1.5f -> "1,5x"
        else -> String.format(Locale("in", "ID"), "%.2fx", speed)
    }

    fun repeatLabel(repeats: Int): String = when (repeats) {
        1 -> "1 kali (tanpa ulang)"
        0 -> "Terus sampai dihentikan"
        else -> "$repeats kali"
    }

    /**
     * Antrean putar satu surah mulai ayat [fromAyah] sampai akhir,
     * atau rentang [fromAyah]..[toAyah] bila [toAyah] diisi.
     * Basmalah pembuka hanya disertakan bila mulai dari ayat 1 dan
     * surah memang berkepala basmalah.
     */
    fun queue(
        surah: Int,
        fromAyah: Int,
        toAyah: Int? = null,
        includeBasmalahHeader: Boolean = true
    ): List<QueueItem> {
        val info = QuranData.surah(surah)
        val start = fromAyah.coerceIn(1, info.ayahCount)
        val end = (toAyah ?: info.ayahCount).coerceIn(start, info.ayahCount)
        val items = mutableListOf<QueueItem>()
        if (includeBasmalahHeader && start == 1 &&
            QuranData.hasBasmalahHeader(surah)
        ) {
            items.add(QueueItem(surah, 0))
        }
        for (ayah in start..end) items.add(QueueItem(surah, ayah))
        return items
    }

    /** Item berikutnya setelah surah selesai: surah berikutnya ayat 1. */
    fun nextSurahQueue(surah: Int): List<QueueItem> =
        if (surah in 1 until 114) queue(surah + 1, 1) else emptyList()

    /**
     * Mesin ulang rentang: antrean dasar diputar [repeats] putaran
     * (0 = tanpa batas). [advance] dipanggil saat satu item selesai;
     * mengembalikan item berikutnya atau null bila selesai.
     */
    class RepeatPlayer(
        val items: List<QueueItem>,
        val repeats: Int
    ) {
        var index: Int = 0
            private set
        var round: Int = 1
            private set

        val current: QueueItem? get() = items.getOrNull(index)

        /** Maju satu item; null berarti seluruh putaran selesai. */
        fun advance(): QueueItem? {
            if (items.isEmpty()) return null
            if (index < items.lastIndex) {
                index++
                return current
            }
            // Akhir satu putaran.
            if (repeats != 0 && round >= repeats) return null
            round++
            index = 0
            return current
        }

        /** Mundur satu item dalam putaran yang sama. */
        fun previous(): QueueItem? {
            if (index > 0) index--
            return current
        }

        /** Lompat ke ayat tertentu bila ada di antrean. */
        fun jumpTo(surah: Int, ayah: Int): QueueItem? {
            val found = items.indexOfFirst { it.surah == surah && it.ayah == ayah }
            if (found >= 0) index = found
            return current
        }

        fun roundLabel(): String = when {
            repeats == 1 -> ""
            repeats == 0 -> "Putaran $round"
            else -> "Putaran $round dari $repeats"
        }
    }

    /** Nama berkas unduhan satu ayat, mis. 002001.mp3 / 001001.mp3. */
    fun ayahFileName(surah: Int, ayah: Int): String {
        // Basmalah pembuka memakai berkas ayat 1 Al-Fatihah.
        val (s, a) = if (ayah == 0) 1 to 1 else surah to ayah
        return String.format(Locale.US, "%03d%03d.mp3", s, a)
    }

    /** Folder unduhan per surah di penyimpanan aplikasi. */
    fun surahFolderName(surah: Int): String =
        String.format(Locale.US, "surah-%03d", surah)

    /** Berkas yang perlu ada agar satu surah lengkap offline. */
    fun surahFiles(surah: Int): List<String> {
        val info = QuranData.surah(surah)
        val files = mutableListOf<String>()
        if (QuranData.hasBasmalahHeader(surah)) {
            files.add(ayahFileName(surah, 0))
        }
        for (ayah in 1..info.ayahCount) files.add(ayahFileName(surah, ayah))
        return files.distinct()
    }

    /** Format ukuran bahasa awam: B, KB, MB dengan koma desimal. */
    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale("in", "ID"), "%.0f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale("in", "ID"), "%.1f MB", mb)
    }

    /**
     * Perkiraan ukuran unduhan satu surah sebelum mengunduh, dari
     * rata-rata ukuran per ayat sumber terpilih. Ditampilkan sebagai
     * perkiraan; ukuran pasti tampil saat unduhan berjalan/selesai.
     */
    fun estimateSurahBytes(surah: Int, avgBytesPerAyah: Long): Long =
        surahFiles(surah).size * avgBytesPerAyah

    /** Peringatan kuota untuk unduhan di atas ambang (bawaan 20 MB). */
    fun isLargeDownload(bytes: Long, thresholdBytes: Long = 20L * 1024 * 1024): Boolean =
        bytes > thresholdBytes

    /** Persen progres unduhan 0..100, aman untuk total tak diketahui. */
    fun progressPercent(doneFiles: Int, totalFiles: Int): Int {
        if (totalFiles <= 0) return 100
        return ((doneFiles.toDouble() / totalFiles) * 100).roundToLong()
            .toInt().coerceIn(0, 100)
    }

    /** Label posisi putar untuk notifikasi dan layar pemutar. */
    fun positionLabel(item: QueueItem): String {
        val info = QuranData.surah(item.surah)
        return if (item.isBasmalahHeader) {
            "${info.latinName} • Basmalah pembuka"
        } else {
            "${info.latinName} • Ayat ${item.ayah} dari ${info.ayahCount}"
        }
    }

    // ---- Sumber audio terpilih v1.2: MP3Quran.net ----
    //
    // Gerbang lisensi diperiksa 27 Desember 2026 dari halaman resmi
    // sumbernya. Ketentuan MP3Quran (https://www.mp3quran.net/ar/privacy)
    // menyatakan semua hak tersedia bagi semua orang dan setiap
    // pengunjung atau pengembang boleh menyalin materi apa pun atau
    // memakai tautan apa pun dari situsnya. Karena itu aplikasi gratis
    // non-komersial ini memutar dan mengunduhkan berkas langsung dari
    // server MP3Quran (tidak membundel audio ke APK dan tidak
    // menghosting ulang), dengan kredit qari + MP3Quran di aplikasi
    // dan CREDITS.md. Catatan jujur: izin umum itu tidak merinci hak
    // qari/penerbit rekaman; bila ada keberatan pemegang hak, sumber
    // harus diganti. Alternatif Quran Foundation mempunyai syarat
    // tertulis yang lebih rinci tetapi mewajibkan pendaftaran
    // pengembang, Content Sync, dan kebijakan privasi publik, jadi
    // dicatat sebagai jalur masa depan di PRD-LANJUTAN.md.

    data class Reciter(
        val id: String,
        val displayName: String,
        val code: String,
        val audioBase: String,
        /** Perkiraan byte per detik audio untuk label ukuran awal. */
        val approxBytesPerSecond: Long
    )

    val RECITERS: List<Reciter> = listOf(
        Reciter(
            id = "alafasy",
            displayName = "Mishary Rashid Alafasy",
            code = "mishary-alafasy/r1",
            audioBase = "https://server8.mp3quran.net/afs/",
            approxBytesPerSecond = 16_000
        ),
        Reciter(
            id = "husary",
            displayName = "Mahmoud Khalil Al-Husary",
            code = "mahmoud-husary/r1",
            audioBase = "https://server13.mp3quran.net/husr/",
            approxBytesPerSecond = 25_000
        )
    )

    fun reciter(id: String?): Reciter =
        RECITERS.firstOrNull { it.id == id } ?: RECITERS.first()

    /**
     * Murottal anak-anak (v2.1.1): belum ditemukan sumber qari
     * anak dengan ketentuan pakai yang jelas seperti MP3Quran,
     * jadi mode dengar anak memakai qari yang sudah berizin di
     * aplikasi ini dengan cara dengar ramah anak: bacaan
     * Al-Husary yang pelan dan jelas, tempo diperlambat, surah
     * pendek diulang tiga kali untuk ditirukan. Keadaan ini
     * dinyatakan jujur di UI bahasa awam, tidak diklaim sebagai
     * suara anak. Bila kelak ada sumber qari anak berizin jelas,
     * preset ini tinggal diganti qari-nya.
     */
    object KidsPreset {
        const val RECITER_ID = "husary"
        const val SPEED = 0.75f
        const val REPEATS = 3
        const val LABEL = "Murottal anak-anak"
        const val DESC =
            "Bacaan pelan dan jelas untuk ditirukan anak: tempo " +
                "diperlambat dan surah pendek diulang tiga kali. " +
                "Suaranya qari dewasa Mahmoud Khalil Al-Husary, " +
                "bukan suara anak."
    }

    /** URL berkas MP3 satu surah penuh dari server MP3Quran. */
    fun surahAudioUrl(reciter: Reciter, surah: Int): String =
        reciter.audioBase + String.format(Locale.US, "%03d.mp3", surah)

    /** URL data waktu ayat (ayah 0 = basmalah, -1 = isti'adzah). */
    fun ayahTimingsUrl(reciter: Reciter, surah: Int): String =
        "https://api.mp3quran.net/v4/recitations/${reciter.code}" +
            "/surahs/$surah/ayah-timings"

    /** Nama berkas unduhan offline satu surah di penyimpanan aplikasi. */
    fun downloadFileName(reciter: Reciter, surah: Int): String =
        String.format(Locale.US, "%s-%03d.mp3", reciter.id, surah)

    fun timingsFileName(reciter: Reciter, surah: Int): String =
        String.format(Locale.US, "%s-%03d-timings.json", reciter.id, surah)

    /** Waktu satu ayat di dalam berkas surah, milidetik. */
    data class AyahTiming(val ayah: Int, val startMs: Long, val endMs: Long)

    /**
     * Mem-parse jawaban API ayah-timings MP3Quran:
     * {"data":{"surah":112,"complete":true,
     *  "ayahs":[[0,233,7110],[1,7200,9710],...]}}
     * Parser sengaja sederhana dan toleran: hanya mengambil tripel
     * angka di dalam larik "ayahs". Ayah -1 (isti'adzah) dibuang
     * karena tidak ditampilkan; ayah 0 (basmalah) dipertahankan.
     */
    fun parseAyahTimings(json: String): List<AyahTiming> {
        val ayahsStart = json.indexOf("\"ayahs\"")
        if (ayahsStart < 0) return emptyList()
        val slice = json.substring(ayahsStart)
        val triple = Regex("""\[\s*(-?\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*]""")
        return triple.findAll(slice).mapNotNull { match ->
            val ayah = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
            val start = match.groupValues[2].toLongOrNull() ?: return@mapNotNull null
            val end = match.groupValues[3].toLongOrNull() ?: return@mapNotNull null
            if (ayah < 0 || end <= start) null else AyahTiming(ayah, start, end)
        }.sortedBy { it.startMs }.toList()
    }

    /** Ayat yang sedang berbunyi pada posisi [positionMs], atau null. */
    fun ayahAtPosition(timings: List<AyahTiming>, positionMs: Long): Int? {
        var current: AyahTiming? = null
        for (timing in timings) {
            if (positionMs >= timing.startMs) current = timing else break
        }
        return current?.ayah
    }

    fun timingFor(timings: List<AyahTiming>, ayah: Int): AyahTiming? =
        timings.firstOrNull { it.ayah == ayah }

    /**
     * Target seek (ms) untuk mulai tepat pada [ayah] yang diketuk.
     * Mulai dari ayat 1 pada surah berkepala basmalah berarti mulai
     * pada basmalah pembuka (ayat 0 pada data waktu), kecuali
     * Al-Fatihah yang basmalahnya ayat 1 dan At-Taubah tanpa
     * basmalah. Null berarti data waktu ayat itu tidak ada: pemutar
     * TIDAK boleh diam-diam mulai dari awal surah (bug v1.2.0).
     */
    fun seekTargetMs(timings: List<AyahTiming>, surah: Int, ayah: Int): Long? {
        if (ayah == 1 && QuranData.hasBasmalahHeader(surah)) {
            timingFor(timings, 0)?.let { return it.startMs }
        }
        return timingFor(timings, ayah)?.startMs
    }

    /**
     * Selama seek ke [pendingSeekMs] belum selesai, MediaPlayer masih
     * melaporkan posisi lama (sering 0). Posisi seperti itu tidak
     * boleh dipakai memperbarui ayat aktif, karena layar akan
     * melompat ke basmalah/ayat 1 (bug v1.2.0). Posisi diterima bila
     * sudah mencapai sekitar target seek.
     */
    fun shouldAcceptPosition(pendingSeekMs: Long?, positionMs: Long): Boolean =
        pendingSeekMs == null || positionMs >= pendingSeekMs - 1500L

    /**
     * Target gulir agar kartu ayat yang sedang dibaca terlihat,
     * atau null bila kartu sudah terlihat (posisi gulir pengguna
     * dipertahankan, tidak kembali ke atas).
     */
    fun scrollTargetForCard(
        cardTop: Int, cardBottom: Int, scrollY: Int, viewportHeight: Int,
        topMargin: Int, bottomMargin: Int
    ): Int? {
        if (viewportHeight <= 0) return null
        val visibleTop = scrollY + topMargin
        val visibleBottom = scrollY + viewportHeight - bottomMargin
        return if (cardTop >= visibleTop && cardBottom <= visibleBottom) {
            null
        } else {
            (cardTop - topMargin).coerceAtLeast(0)
        }
    }

    /**
     * Keputusan saat posisi melewati akhir rentang ulang:
     * kembali ke awal rentang, atau selesai setelah putaran terakhir.
     */
    fun repeatDecision(
        positionMs: Long,
        rangeEndMs: Long,
        round: Int,
        repeats: Int
    ): String = when {
        positionMs < rangeEndMs -> "lanjut"
        repeats != 0 && round >= repeats -> "selesai"
        else -> "ulang"
    }
}
