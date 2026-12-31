package id.qiblatku.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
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
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.zakat.*

/**
 * Menambahkan widget Beranda dari dalam aplikasi.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/**
 * Minta launcher menambahkan widget (API 26+). Bila launcher tidak
 * mendukung, jelaskan langkah manualnya.
 */
internal fun MainActivity.requestPinWidget(providerClass: Class<*>, label: String) {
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
