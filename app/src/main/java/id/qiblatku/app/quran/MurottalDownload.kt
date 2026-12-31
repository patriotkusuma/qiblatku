package id.qiblatku.app.quran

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
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Baca Al-Qur'an, murottal, cari ayat, mushaf, tafsir. Ayat selalu utuh dan menyambung.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.confirmMurottalDownload(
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
    state.murottalDownloadStatus = "Memeriksa ukuran unduhan..."
    updateMurottalInPlace(false)
    kotlin.concurrent.thread(name = "murottal-size") {
        val size = MurottalDownloads.remoteSize(
            MurottalLogic.surahAudioUrl(reciter, info.number)
        )
        runOnUiThread {
            state.murottalDownloadStatus = null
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
            if (state.screen == Screen.QURAN_READ ||
                state.screen == Screen.MUROTTAL_DETAIL) {
                updateMurottalInPlace(false)
            }
        }
    }
}

internal fun MainActivity.startMurottalDownload(
    info: SurahInfo, reciter: MurottalLogic.Reciter
) {
    state.murottalDownloading = true
    state.murottalDownloadStatus = "Mengunduh ${info.latinName}..."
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
                state.murottalDownloadStatus = label
                if (state.screen == Screen.QURAN_READ ||
                    state.screen == Screen.MUROTTAL_DETAIL
                ) {
                    updateMurottalInPlace(false)
                }
            }
        }
        runOnUiThread {
            state.murottalDownloading = false
            state.murottalDownloadStatus = error
                ?: "${info.latinName} selesai diunduh."
            toast(state.murottalDownloadStatus ?: "")
            if (state.screen == Screen.QURAN_READ ||
                state.screen == Screen.MUROTTAL_DETAIL) {
                updateMurottalInPlace(false)
            }
        }
    }
}

internal fun MainActivity.showMurottalDownloadsDialog() {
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
