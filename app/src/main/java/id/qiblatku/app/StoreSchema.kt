package id.qiblatku.app

/**
 * Skema database lokal Qiblatku dan langkah migrasinya.
 *
 * Dipisah sebagai logika murni (daftar SQL) agar migrasi bisa diuji
 * tanpa Android: unit test memeriksa tidak ada DROP/DELETE terhadap
 * tabel lama, dan verifikasi rilis menjalankan SQL ini pada database
 * v1 contoh untuk membuktikan data tracker tidak hilang.
 *
 * Riwayat skema:
 * - v1 (v0.2): prayer_log, qadha_debt.
 * - v2 (v0.3): + notes, dua_favorite, dua_recent, dzikir_history.
 * - v3 (v0.4): + quran_bookmark, quran_progress.
 * - v4 (v0.5): + saved_location (banyak lokasi tersimpan).
 * - v5 (v1.0): + ramadan_log, ramadan_qadha (tracker puasa/tarawih).
 */
object StoreSchema {

    const val DB_VERSION = 5

    /** SQL pembuatan skema v1 (persis seperti rilis v0.2). */
    val CREATE_V1: List<String> = listOf(
        "CREATE TABLE prayer_log (" +
            "date TEXT NOT NULL, " +
            "position INTEGER NOT NULL, " +
            "status INTEGER NOT NULL, " +
            "updated_at INTEGER NOT NULL, " +
            "PRIMARY KEY (date, position))",
        "CREATE TABLE qadha_debt (" +
            "position INTEGER PRIMARY KEY, " +
            "count INTEGER NOT NULL DEFAULT 0)"
    )

    /** Tabel tambahan v0.3; aman dijalankan pada instalasi baru maupun lama. */
    val CREATE_V2_TABLES: List<String> = listOf(
        "CREATE TABLE IF NOT EXISTS notes (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "title TEXT NOT NULL DEFAULT '', " +
            "body TEXT NOT NULL DEFAULT '', " +
            "pinned INTEGER NOT NULL DEFAULT 0, " +
            "created_at INTEGER NOT NULL, " +
            "updated_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS dua_favorite (" +
            "dua_id TEXT PRIMARY KEY, " +
            "added_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS dua_recent (" +
            "dua_id TEXT PRIMARY KEY, " +
            "read_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS dzikir_history (" +
            "date TEXT NOT NULL, " +
            "preset_id TEXT NOT NULL, " +
            "total INTEGER NOT NULL DEFAULT 0, " +
            "PRIMARY KEY (date, preset_id))"
    )

    /** Tabel tambahan v0.4 (penanda ayat + terakhir dibaca Al-Qur'an). */
    val CREATE_V3_TABLES: List<String> = listOf(
        "CREATE TABLE IF NOT EXISTS quran_bookmark (" +
            "surah INTEGER NOT NULL, " +
            "ayah INTEGER NOT NULL, " +
            "created_at INTEGER NOT NULL, " +
            "PRIMARY KEY (surah, ayah))",
        "CREATE TABLE IF NOT EXISTS quran_progress (" +
            "id INTEGER PRIMARY KEY CHECK (id = 1), " +
            "surah INTEGER NOT NULL, " +
            "ayah INTEGER NOT NULL, " +
            "updated_at INTEGER NOT NULL)"
    )

    /** Tabel tambahan v0.5 (banyak lokasi tersimpan, satu aktif). */
    val CREATE_V4_TABLES: List<String> = listOf(
        "CREATE TABLE IF NOT EXISTS saved_location (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "display_name TEXT NOT NULL DEFAULT '', " +
            "place_name TEXT NOT NULL DEFAULT '', " +
            "lat REAL NOT NULL, " +
            "lng REAL NOT NULL, " +
            "source TEXT NOT NULL DEFAULT 'Manual', " +
            "accuracy REAL, " +
            "place_resolved INTEGER NOT NULL DEFAULT 0, " +
            "place_override INTEGER NOT NULL DEFAULT 0, " +
            "note TEXT, " +
            "created_at INTEGER NOT NULL)"
    )

    /** Tabel tambahan v1.0 (tracker puasa/tarawih + qadha puasa). */
    val CREATE_V5_TABLES: List<String> = listOf(
        "CREATE TABLE IF NOT EXISTS ramadan_log (" +
            "date TEXT PRIMARY KEY, " +
            "fast_status INTEGER NOT NULL DEFAULT 0, " +
            "tarawih_status INTEGER NOT NULL DEFAULT 0, " +
            "tarawih_rakaat INTEGER NOT NULL DEFAULT 0, " +
            "updated_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS ramadan_qadha (" +
            "id INTEGER PRIMARY KEY CHECK (id = 1), " +
            "count INTEGER NOT NULL DEFAULT 0)"
    )

    /**
     * Langkah migrasi dari [oldVersion] ke [newVersion]. Hanya menambah
     * tabel; tidak pernah menghapus atau menimpa data pengguna.
     */
    fun migrationSql(oldVersion: Int, newVersion: Int): List<String> {
        val steps = mutableListOf<String>()
        if (oldVersion < 1) steps += CREATE_V1
        if (oldVersion < 2 && newVersion >= 2) steps += CREATE_V2_TABLES
        if (oldVersion < 3 && newVersion >= 3) steps += CREATE_V3_TABLES
        if (oldVersion < 4 && newVersion >= 4) steps += CREATE_V4_TABLES
        if (oldVersion < 5 && newVersion >= 5) steps += CREATE_V5_TABLES
        return steps
    }

    /** SQL untuk instalasi baru langsung pada versi terkini. */
    fun createAllSql(): List<String> =
        CREATE_V1 + CREATE_V2_TABLES + CREATE_V3_TABLES + CREATE_V4_TABLES +
            CREATE_V5_TABLES
}
