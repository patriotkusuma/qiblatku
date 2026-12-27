package id.qiblatku.app

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileNotFoundException

/**
 * Penyedia berkas sederhana untuk membagikan gambar jadwal bulanan
 * (v0.3) tanpa AndroidX FileProvider dan tanpa izin penyimpanan.
 *
 * Hanya menyajikan berkas di cacheDir/shared/ milik aplikasi sendiri;
 * akses diberikan per-intent lewat FLAG_GRANT_READ_URI_PERMISSION.
 * Nama berkas divalidasi agar tidak bisa keluar dari folder tersebut.
 */
class ShareProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val name = uri.lastPathSegment ?: throw FileNotFoundException("nama kosong")
        if (name.contains("/") || name.contains("..")) {
            throw FileNotFoundException("nama tidak valid")
        }
        val dir = File(context!!.cacheDir, "shared")
        val file = File(dir, name)
        if (!file.exists()) throw FileNotFoundException(name)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = "image/png"

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0

    companion object {
        const val AUTHORITY = "id.qiblatku.app.share"

        fun uriFor(fileName: String): Uri =
            Uri.parse("content://$AUTHORITY/$fileName")
    }
}
