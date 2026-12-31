package id.qiblatku.app.backup

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import java.io.File
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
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
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Cadangan dan pemulihan data, termasuk cadangan terenkripsi.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

/** Kartu ekspor/impor cadangan data lokal. */
internal fun MainActivity.buildBackupCard(): View {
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

internal fun MainActivity.passwordField(hint: String): EditText = EditText(this).apply {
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
internal fun MainActivity.promptNewBackupPassword(share: Boolean) {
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
                    state.pendingBackupPassword = a.toCharArray()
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
                        state.pendingBackupPassword?.fill('\u0000')
                        state.pendingBackupPassword = null
                        toast("Tidak ada aplikasi pemilih berkas")
                    }
                }
            }
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.shareEncryptedBackup(password: CharArray) {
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
internal fun MainActivity.promptBackupPassword(encryptedText: String) {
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
internal fun MainActivity.collectBackup(): BackupData {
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

internal fun MainActivity.exportBackupToDocument() {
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

internal fun MainActivity.shareBackupFile() {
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

internal fun MainActivity.importBackupFromDocument() {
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
internal fun MainActivity.handleBackupImport(uri: android.net.Uri) {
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

internal fun MainActivity.confirmBackupRestore(data: BackupData) {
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
internal fun MainActivity.applyBackup(data: BackupData) {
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
        state.trackerStore = null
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

internal fun MainActivity.handleActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
    if (requestCode == REQ_BACKUP_EXPORT && resultCode == Activity.RESULT_OK) {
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
        resultCode == Activity.RESULT_OK
    ) {
        val uri = data?.data
        val password = state.pendingBackupPassword
        state.pendingBackupPassword = null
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
    if (requestCode == REQ_BACKUP_IMPORT && resultCode == Activity.RESULT_OK) {
        val uri = data?.data ?: return
        handleBackupImport(uri)
        return
    }
    if (requestCode == REQ_CUSTOM_AUDIO && resultCode == Activity.RESULT_OK) {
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
