package id.qiblatku.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

/**
 * Penyimpanan lokal Qiblatku (tracker, catatan, favorit do'a, riwayat
 * dzikir).
 *
 * Keputusan penyimpanan v0.2 (dicatat juga di PRD): SQLite langsung lewat
 * framework Android (`SQLiteOpenHelper`), tanpa pustaka tambahan, agar
 * build tetap ringan dan tanpa AndroidX. Skema dan migrasi ada di
 * [StoreSchema]; migrasi hanya menambah tabel dan tidak boleh menghapus
 * data pengguna (v1 tracker -> v2 catatan/favorit/dzikir pada v0.3).
 *
 * Semua data hanya di perangkat; tidak ada yang dikirim ke mana pun.
 */

/** Catatan satu hari Ramadhan: puasa, tarawih, dan jumlah rakaat. */
data class RamadanDay(
    val fastStatus: Int = RamadanLogic.FAST_KOSONG,
    val tarawihStatus: Int = RamadanLogic.TARAWIH_BELUM,
    val tarawihRakaat: Int = 0
)

/** Satu catatan ibadah. Tanggal diturunkan dari [createdAt]/[updatedAt]. */
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val pinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
class TrackerStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        StoreSchema.createAllSql().forEach { db.execSQL(it) }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Migrasi hanya menambah tabel (lihat StoreSchema); sengaja tidak
        // ada DROP TABLE agar data tracker/catatan pengguna tidak hilang.
        StoreSchema.migrationSql(oldVersion, newVersion).forEach { db.execSQL(it) }
    }

    /** Semua catatan dalam rentang tanggal inklusif. */
    fun logsBetween(from: LocalDate, to: LocalDate): Map<LocalDate, IntArray> {
        val result = mutableMapOf<LocalDate, IntArray>()
        readableDatabase.query(
            "prayer_log", arrayOf("date", "position", "status"),
            "date >= ? AND date <= ?",
            arrayOf(from.toString(), to.toString()),
            null, null, "date ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val date = LocalDate.parse(cursor.getString(0))
                val position = cursor.getInt(1)
                val status = cursor.getInt(2)
                if (position in 0..4) {
                    result.getOrPut(date) { TrackerLogic.emptyDay() }[position] = status
                }
            }
        }
        return result
    }

    /** Status satu hari (semua kosong bila belum ada catatan). */
    fun dayStatus(date: LocalDate): IntArray =
        logsBetween(date, date)[date] ?: TrackerLogic.emptyDay()

    /** Apakah hari lampau ini pernah diubah/ditandai (untuk penanda "diubah"). */
    fun hasAnyLog(date: LocalDate): Boolean {
        readableDatabase.query(
            "prayer_log", arrayOf("position"), "date = ?",
            arrayOf(date.toString()), null, null, null
        ).use { cursor -> return cursor.moveToFirst() }
    }

    /**
     * Simpan status satu sholat pada satu tanggal, sekaligus menyesuaikan
     * catatan utang qadha. Status kosong menghapus baris agar data tetap
     * ramping dan "belum ditandai" tidak dibedakan dari "kosong".
     */
    fun setStatus(date: LocalDate, position: Int, newStatus: Int) {
        val oldStatus = dayStatus(date)[position]
        if (oldStatus == newStatus) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (newStatus == TrackerLogic.STATUS_KOSONG) {
                db.delete(
                    "prayer_log", "date = ? AND position = ?",
                    arrayOf(date.toString(), position.toString())
                )
            } else {
                val values = ContentValues().apply {
                    put("date", date.toString())
                    put("position", position)
                    put("status", newStatus)
                    put("updated_at", System.currentTimeMillis())
                }
                db.insertWithOnConflict(
                    "prayer_log", null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            val newDebt = TrackerLogic.adjustedQadhaDebt(
                qadhaDebt(position), oldStatus, newStatus
            )
            writeQadhaDebt(db, position, newDebt)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun qadhaDebt(position: Int): Int {
        readableDatabase.query(
            "qadha_debt", arrayOf("count"), "position = ?",
            arrayOf(position.toString()), null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun allQadhaDebts(): IntArray = IntArray(5) { qadhaDebt(it) }

    /** Ubah catatan utang qadha secara manual (tidak di bawah nol). */
    fun setQadhaDebt(position: Int, count: Int) {
        writeQadhaDebt(writableDatabase, position, count.coerceAtLeast(0))
    }

    private fun writeQadhaDebt(db: SQLiteDatabase, position: Int, count: Int) {
        val values = ContentValues().apply {
            put("position", position)
            put("count", count.coerceAtLeast(0))
        }
        db.insertWithOnConflict(
            "qadha_debt", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // =====================================================================
    // Catatan ibadah (v0.3)
    // =====================================================================

    /** Semua catatan: yang disematkan dulu, lalu yang terbaru diubah. */
    fun notes(): List<Note> {
        val result = mutableListOf<Note>()
        readableDatabase.query(
            "notes",
            arrayOf("id", "title", "body", "pinned", "created_at", "updated_at"),
            null, null, null, null, "pinned DESC, updated_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += Note(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    body = cursor.getString(2),
                    pinned = cursor.getInt(3) != 0,
                    createdAt = cursor.getLong(4),
                    updatedAt = cursor.getLong(5)
                )
            }
        }
        return result
    }

    /** Buat catatan baru; mengembalikan id-nya. */
    fun insertNote(title: String, body: String): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("title", title)
            put("body", body)
            put("pinned", 0)
            put("created_at", now)
            put("updated_at", now)
        }
        return writableDatabase.insert("notes", null, values)
    }

    /** Simpan perubahan catatan (simpan otomatis dari editor). */
    fun updateNote(id: Long, title: String, body: String) {
        val values = ContentValues().apply {
            put("title", title)
            put("body", body)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("notes", values, "id = ?", arrayOf(id.toString()))
    }

    fun setNotePinned(id: Long, pinned: Boolean) {
        val values = ContentValues().apply {
            put("pinned", if (pinned) 1 else 0)
        }
        writableDatabase.update("notes", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteNote(id: Long) {
        writableDatabase.delete("notes", "id = ?", arrayOf(id.toString()))
    }

    // =====================================================================
    // Favorit & terakhir dibaca do'a (v0.3)
    // =====================================================================

    fun favoriteDuaIds(): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.query(
            "dua_favorite", arrayOf("dua_id"), null, null, null, null, null
        ).use { cursor ->
            while (cursor.moveToNext()) result += cursor.getString(0)
        }
        return result
    }

    /** Nyalakan/matikan favorit; mengembalikan keadaan setelah diubah. */
    fun toggleFavoriteDua(duaId: String): Boolean {
        val db = writableDatabase
        return if (duaId in favoriteDuaIds()) {
            db.delete("dua_favorite", "dua_id = ?", arrayOf(duaId))
            false
        } else {
            val values = ContentValues().apply {
                put("dua_id", duaId)
                put("added_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict(
                "dua_favorite", null, values, SQLiteDatabase.CONFLICT_REPLACE
            )
            true
        }
    }

    fun markDuaRead(duaId: String) {
        val values = ContentValues().apply {
            put("dua_id", duaId)
            put("read_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(
            "dua_recent", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    /** Id do'a yang terakhir dibaca, terbaru dulu (maksimal [limit]). */
    fun recentDuaIds(limit: Int = 5): List<String> {
        val result = mutableListOf<String>()
        readableDatabase.query(
            "dua_recent", arrayOf("dua_id"), null, null, null, null,
            "read_at DESC", limit.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) result += cursor.getString(0)
        }
        return result
    }

    // =====================================================================
    // Riwayat dzikir harian (v0.3)
    // =====================================================================

    /** Tambah total dzikir hari ini untuk satu preset. */
    fun addDzikirTotal(date: LocalDate, presetId: String, delta: Int) {
        if (delta == 0) return
        val db = writableDatabase
        val current = dzikirTotal(date, presetId)
        val values = ContentValues().apply {
            put("date", date.toString())
            put("preset_id", presetId)
            put("total", (current + delta).coerceAtLeast(0))
        }
        db.insertWithOnConflict(
            "dzikir_history", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun dzikirTotal(date: LocalDate, presetId: String): Int {
        readableDatabase.query(
            "dzikir_history", arrayOf("total"),
            "date = ? AND preset_id = ?",
            arrayOf(date.toString(), presetId), null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    /** Total semua dzikir pada satu tanggal. */
    fun dzikirDayTotal(date: LocalDate): Int {
        readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(total), 0) FROM dzikir_history WHERE date = ?",
            arrayOf(date.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    // =====================================================================
    // Penanda ayat & terakhir dibaca Al-Qur'an (v0.4)
    // =====================================================================

    /** Semua penanda ayat: pasangan (surah, ayat), terbaru dulu. */
    fun quranBookmarks(): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        readableDatabase.query(
            "quran_bookmark", arrayOf("surah", "ayah"),
            null, null, null, null, "created_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += cursor.getInt(0) to cursor.getInt(1)
            }
        }
        return result
    }

    fun isQuranBookmarked(surah: Int, ayah: Int): Boolean {
        readableDatabase.query(
            "quran_bookmark", arrayOf("surah"),
            "surah = ? AND ayah = ?",
            arrayOf(surah.toString(), ayah.toString()),
            null, null, null
        ).use { cursor -> return cursor.moveToFirst() }
    }

    /** Nyalakan/matikan penanda ayat; mengembalikan keadaan sesudahnya. */
    fun toggleQuranBookmark(surah: Int, ayah: Int): Boolean {
        val db = writableDatabase
        return if (isQuranBookmarked(surah, ayah)) {
            db.delete(
                "quran_bookmark", "surah = ? AND ayah = ?",
                arrayOf(surah.toString(), ayah.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put("surah", surah)
                put("ayah", ayah)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict(
                "quran_bookmark", null, values, SQLiteDatabase.CONFLICT_REPLACE
            )
            true
        }
    }

    /** Simpan posisi terakhir dibaca (satu baris, selalu ditimpa). */
    fun setQuranLastRead(surah: Int, ayah: Int) {
        val values = ContentValues().apply {
            put("id", 1)
            put("surah", surah)
            put("ayah", ayah)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(
            "quran_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    /** Posisi terakhir dibaca (surah, ayat), atau null bila belum pernah. */
    fun quranLastRead(): Pair<Int, Int>? {
        readableDatabase.query(
            "quran_progress", arrayOf("surah", "ayah"),
            "id = 1", null, null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) {
                cursor.getInt(0) to cursor.getInt(1)
            } else {
                null
            }
        }
    }


    // =====================================================================
    // Banyak lokasi tersimpan (v0.5)
    // =====================================================================

    /** Semua lokasi tersimpan, yang paling dulu dibuat di atas. */
    fun savedLocations(): List<LocationEntry> {
        val result = mutableListOf<LocationEntry>()
        readableDatabase.query(
            "saved_location",
            arrayOf(
                "id", "display_name", "place_name", "lat", "lng", "source",
                "accuracy", "place_resolved", "place_override", "note"
            ),
            null, null, null, null, "created_at ASC, id ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += LocationEntry(
                    id = cursor.getLong(0),
                    displayName = cursor.getString(1) ?: "",
                    placeName = cursor.getString(2) ?: "",
                    lat = cursor.getDouble(3),
                    lng = cursor.getDouble(4),
                    source = cursor.getString(5) ?: "Manual",
                    accuracyM = if (cursor.isNull(6)) null else cursor.getFloat(6),
                    placeResolved = cursor.getInt(7) != 0,
                    placeOverride = cursor.getInt(8) != 0,
                    note = if (cursor.isNull(9)) null else cursor.getString(9)
                )
            }
        }
        return result
    }

    fun savedLocation(id: Long): LocationEntry? =
        savedLocations().firstOrNull { it.id == id }

    /** Simpan lokasi baru; mengembalikan id-nya. */
    fun insertSavedLocation(entry: LocationEntry): Long {
        val values = locationValues(entry).apply {
            put("created_at", System.currentTimeMillis())
        }
        return writableDatabase.insert("saved_location", null, values)
    }

    /** Perbarui lokasi tersimpan yang sudah ada (mis. nama tempat hasil geocode). */
    fun updateSavedLocation(entry: LocationEntry) {
        writableDatabase.update(
            "saved_location", locationValues(entry),
            "id = ?", arrayOf(entry.id.toString())
        )
    }

    fun deleteSavedLocation(id: Long) {
        writableDatabase.delete("saved_location", "id = ?", arrayOf(id.toString()))
    }

    private fun locationValues(entry: LocationEntry): ContentValues =
        ContentValues().apply {
            put("display_name", entry.displayName)
            put("place_name", entry.placeName)
            put("lat", entry.lat)
            put("lng", entry.lng)
            put("source", entry.source)
            if (entry.accuracyM != null) put("accuracy", entry.accuracyM)
            else putNull("accuracy")
            put("place_resolved", if (entry.placeResolved) 1 else 0)
            put("place_override", if (entry.placeOverride) 1 else 0)
            if (entry.note != null) put("note", entry.note) else putNull("note")
        }

    // =====================================================================
    // Tracker puasa/tarawih Ramadhan (v1.0, skema v5)
    // =====================================================================

    /** Catatan Ramadhan satu tanggal (kosong bila belum ditandai). */
    fun ramadanDay(date: LocalDate): RamadanDay {
        readableDatabase.query(
            "ramadan_log",
            arrayOf("fast_status", "tarawih_status", "tarawih_rakaat"),
            "date = ?", arrayOf(date.toString()), null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) {
                RamadanDay(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2))
            } else {
                RamadanDay()
            }
        }
    }

    /** Semua catatan Ramadhan dalam rentang tanggal inklusif. */
    fun ramadanBetween(from: LocalDate, to: LocalDate): Map<LocalDate, RamadanDay> {
        val result = mutableMapOf<LocalDate, RamadanDay>()
        readableDatabase.query(
            "ramadan_log",
            arrayOf("date", "fast_status", "tarawih_status", "tarawih_rakaat"),
            "date >= ? AND date <= ?",
            arrayOf(from.toString(), to.toString()),
            null, null, "date ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result[LocalDate.parse(cursor.getString(0))] = RamadanDay(
                    cursor.getInt(1), cursor.getInt(2), cursor.getInt(3)
                )
            }
        }
        return result
    }

    /**
     * Simpan catatan Ramadhan satu tanggal, sekaligus menyesuaikan
     * catatan qadha puasa bila status puasa berubah ke/dari Qadha.
     * Hari yang seluruhnya kosong dihapus agar data tetap ramping.
     */
    fun setRamadanDay(date: LocalDate, day: RamadanDay) {
        val old = ramadanDay(date)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val empty = day.fastStatus == RamadanLogic.FAST_KOSONG &&
                day.tarawihStatus == RamadanLogic.TARAWIH_BELUM &&
                day.tarawihRakaat <= 0
            if (empty) {
                db.delete("ramadan_log", "date = ?", arrayOf(date.toString()))
            } else {
                val values = ContentValues().apply {
                    put("date", date.toString())
                    put("fast_status", day.fastStatus)
                    put("tarawih_status", day.tarawihStatus)
                    put("tarawih_rakaat", day.tarawihRakaat.coerceAtLeast(0))
                    put("updated_at", System.currentTimeMillis())
                }
                db.insertWithOnConflict(
                    "ramadan_log", null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            val newDebt = RamadanLogic.adjustedQadhaDebt(
                ramadanQadhaDebt(), old.fastStatus, day.fastStatus
            )
            writeRamadanQadhaDebt(db, newDebt)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun ramadanQadhaDebt(): Int {
        readableDatabase.query(
            "ramadan_qadha", arrayOf("count"), "id = 1", null, null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    /** Ubah catatan qadha puasa secara manual (tidak di bawah nol). */
    fun setRamadanQadhaDebt(count: Int) {
        writeRamadanQadhaDebt(writableDatabase, count.coerceAtLeast(0))
    }

    private fun writeRamadanQadhaDebt(db: SQLiteDatabase, count: Int) {
        val values = ContentValues().apply {
            put("id", 1)
            put("count", count.coerceAtLeast(0))
        }
        db.insertWithOnConflict(
            "ramadan_qadha", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // =====================================================================
    // Ekspor / impor semua tabel untuk cadangan (v0.5)
    // =====================================================================

    /**
     * Semua isi tabel pada daftar putih [BackupLogic.TABLE_COLUMNS],
     * sebagai baris peta kolom -> nilai (String/Long/Double/null).
     */
    fun exportTables(): Map<String, List<Map<String, Any?>>> {
        val db = readableDatabase
        val result = linkedMapOf<String, List<Map<String, Any?>>>()
        for ((table, columns) in BackupLogic.TABLE_COLUMNS) {
            val rows = mutableListOf<Map<String, Any?>>()
            db.query(
                table, columns.toTypedArray(), null, null, null, null, null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val row = linkedMapOf<String, Any?>()
                    for ((index, column) in columns.withIndex()) {
                        row[column] = when (cursor.getType(index)) {
                            android.database.Cursor.FIELD_TYPE_INTEGER ->
                                cursor.getLong(index)
                            android.database.Cursor.FIELD_TYPE_FLOAT ->
                                cursor.getDouble(index)
                            android.database.Cursor.FIELD_TYPE_STRING ->
                                cursor.getString(index)
                            else -> null
                        }
                    }
                    rows += row
                }
            }
            result[table] = rows
        }
        return result
    }

    /**
     * Ganti seluruh isi tabel daftar putih dengan isi cadangan, dalam
     * satu transaksi: bila ada baris yang gagal, data lama tetap utuh.
     * Pemanggil wajib memvalidasi cadangan lebih dulu (BackupLogic.decode).
     */
    fun importTables(tables: Map<String, List<Map<String, Any?>>>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for ((table, columns) in BackupLogic.TABLE_COLUMNS) {
                db.delete(table, null, null)
                for (row in tables[table].orEmpty()) {
                    val values = ContentValues()
                    for (column in columns) {
                        when (val value = row[column]) {
                            null -> values.putNull(column)
                            is String -> values.put(column, value)
                            is Boolean -> values.put(column, if (value) 1L else 0L)
                            is Long -> values.put(column, value)
                            is Int -> values.put(column, value.toLong())
                            is Double -> values.put(column, value)
                            is Float -> values.put(column, value.toDouble())
                            else -> throw IllegalArgumentException(
                                "Nilai cadangan tidak dikenal pada tabel $table"
                            )
                        }
                    }
                    db.insertOrThrow(table, null, values)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DB_NAME = "qiblatku_tracker.db"
        private const val DB_VERSION = StoreSchema.DB_VERSION
    }
}
