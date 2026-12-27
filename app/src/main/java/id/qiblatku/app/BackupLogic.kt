package id.qiblatku.app

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data cadangan Qiblatku hasil ekspor / siap impor.
 *
 * [prefs] nilai hanya boleh String, Boolean, Int, Long, atau Float
 * (tipe SharedPreferences). [tables] nama tabel -> daftar baris;
 * nilai kolom hanya String, Long, Double, Boolean, atau null
 * (Int diterima saat encode dan dinormalisasi menjadi Long).
 */
data class BackupData(
    val version: Int,
    val exportedAtMillis: Long,
    val prefs: Map<String, Any>,
    val tables: Map<String, List<Map<String, Any?>>>
)

/**
 * Logika cadangan/pulihkan data (PRD 5.11) sebagai logika murni:
 * tanpa dependensi Android maupun org.json, agar dapat diuji di JVM.
 *
 * Format berkas JSON berversi:
 * ```
 * {
 *   "format": "qiblatku-backup",
 *   "version": 1,
 *   "exported_at": 1766880000000,
 *   "prefs": {
 *     "kunci": {"t": "string|boolean|int|long|float", "v": nilai}
 *   },
 *   "tables": {
 *     "prayer_log": [{"date": "2026-12-27", "position": 0, ...}]
 *   }
 * }
 * ```
 *
 * Decode memvalidasi secara ketat terhadap daftar putih tabel/kolom
 * [TABLE_COLUMNS]; berkas rusak atau bukan cadangan ditolak dengan
 * [IllegalArgumentException] berpesan Bahasa Indonesia, sebelum data
 * yang ada disentuh sama sekali.
 */
object BackupLogic {

    const val FORMAT = "qiblatku-backup"
    const val VERSION = 1

    /**
     * Daftar putih tabel dan kolom yang boleh ada di cadangan,
     * persis skema database saat ini (StoreSchema v5). Cadangan lama
     * tanpa tabel Ramadhan tetap dapat diimpor (tabel itu dikosongkan). Urutan map ini
     * juga urutan penulisan saat encode dan urutan ringkasan.
     */
    val TABLE_COLUMNS: Map<String, List<String>> = linkedMapOf(
        "prayer_log" to listOf("date", "position", "status", "updated_at"),
        "qadha_debt" to listOf("position", "count"),
        "notes" to listOf("id", "title", "body", "pinned", "created_at", "updated_at"),
        "dua_favorite" to listOf("dua_id", "added_at"),
        "dua_recent" to listOf("dua_id", "read_at"),
        "dzikir_history" to listOf("date", "preset_id", "total"),
        "quran_bookmark" to listOf("surah", "ayah", "created_at"),
        "quran_progress" to listOf("id", "surah", "ayah", "updated_at"),
        "saved_location" to listOf(
            "id", "display_name", "place_name", "lat", "lng", "source",
            "accuracy", "place_resolved", "place_override", "note", "created_at"
        ),
        "ramadan_log" to listOf(
            "date", "fast_status", "tarawih_status", "tarawih_rakaat", "updated_at"
        ),
        "ramadan_qadha" to listOf("id", "count")
    )

    /** Nama ramah Bahasa Indonesia untuk ringkasan pratinjau impor. */
    private val TABLE_LABELS: Map<String, String> = linkedMapOf(
        "prayer_log" to "Tracker sholat",
        "qadha_debt" to "Catatan qadha",
        "notes" to "Catatan ibadah",
        "dua_favorite" to "Favorit do'a",
        "dua_recent" to "Terakhir dibaca do'a",
        "dzikir_history" to "Riwayat dzikir",
        "quran_bookmark" to "Penanda ayat",
        "quran_progress" to "Terakhir dibaca Al-Qur'an",
        "saved_location" to "Lokasi tersimpan",
        "ramadan_log" to "Tracker puasa Ramadhan",
        "ramadan_qadha" to "Catatan qadha puasa"
    )

    // ------------------------------------------------------------------
    // Encode
    // ------------------------------------------------------------------

    /**
     * Menulis [data] menjadi JSON rapi (indentasi 2 spasi).
     *
     * Tabel ditulis mengikuti urutan [TABLE_COLUMNS] (hanya tabel yang
     * ada di [BackupData.tables]); kolom mengikuti urutan daftar putih
     * (hanya kolom yang ada di baris). Melempar [IllegalArgumentException]
     * bila ada tabel/kolom di luar daftar putih atau nilai bertipe tidak
     * didukung, agar berkas yang tidak bisa diimpor kembali tidak pernah
     * dihasilkan.
     */
    fun encode(data: BackupData): String {
        require(data.version in 1..VERSION) {
            "Versi cadangan ${data.version} tidak didukung aplikasi ini."
        }
        val prefsJson = LinkedHashMap<String, Any?>()
        for ((key, value) in data.prefs) {
            val type = when (value) {
                is String -> "string"
                is Boolean -> "boolean"
                is Int -> "int"
                is Long -> "long"
                is Float -> {
                    require(value.isFinite()) {
                        "Pengaturan \"$key\" bernilai tidak valid untuk dicadangkan."
                    }
                    "float"
                }
                // Favorit masjid tersimpan sebagai kumpulan teks;
                // tanpa dukungan ini ekspor cadangan gagal total.
                is Set<*> -> "stringset"
                else -> throw IllegalArgumentException(
                    "Pengaturan \"$key\" bertipe ${value.javaClass.simpleName} " +
                        "yang tidak didukung cadangan."
                )
            }
            prefsJson[key] = linkedMapOf<String, Any?>(
                "t" to type,
                "v" to if (value is Set<*>) {
                    value.map { it.toString() }.sorted()
                } else {
                    value
                }
            )
        }
        for (table in data.tables.keys) {
            require(table in TABLE_COLUMNS) {
                "Tabel \"$table\" tidak dikenal dan tidak dapat dicadangkan."
            }
        }
        val tablesJson = LinkedHashMap<String, Any?>()
        for ((table, columns) in TABLE_COLUMNS) {
            val rows = data.tables[table] ?: continue
            tablesJson[table] = rows.map { row ->
                for (column in row.keys) {
                    require(column in columns) {
                        "Kolom \"$column\" pada tabel \"$table\" tidak dikenal " +
                            "dan tidak dapat dicadangkan."
                    }
                }
                val rowJson = LinkedHashMap<String, Any?>()
                for (column in columns) {
                    if (column !in row) continue
                    rowJson[column] = when (val value = row[column]) {
                        null, is String, is Boolean, is Long -> value
                        is Int -> value.toLong()
                        is Double -> {
                            require(value.isFinite()) {
                                "Nilai kolom \"$column\" pada tabel \"$table\" " +
                                    "tidak valid untuk dicadangkan."
                            }
                            value
                        }
                        else -> throw IllegalArgumentException(
                            "Nilai kolom \"$column\" pada tabel \"$table\" bertipe " +
                                "${value.javaClass.simpleName} yang tidak didukung cadangan."
                        )
                    }
                }
                rowJson
            }
        }
        val root = linkedMapOf<String, Any?>(
            "format" to FORMAT,
            "version" to data.version,
            "exported_at" to data.exportedAtMillis,
            "prefs" to prefsJson,
            "tables" to tablesJson
        )
        val sb = StringBuilder()
        writeJson(sb, root, 0)
        sb.append('\n')
        return sb.toString()
    }

    /** Penulis JSON untuk Map/List/String/Boolean/Int/Long/Float/Double/null. */
    private fun writeJson(sb: StringBuilder, value: Any?, indent: Int) {
        when (value) {
            null -> sb.append("null")
            is String -> writeJsonString(sb, value)
            is Boolean -> sb.append(if (value) "true" else "false")
            is Int -> sb.append(value)
            is Long -> sb.append(value)
            is Float -> sb.append(value.toString())
            is Double -> sb.append(value.toString())
            is Map<*, *> -> {
                if (value.isEmpty()) {
                    sb.append("{}")
                    return
                }
                sb.append("{\n")
                var first = true
                for ((k, v) in value) {
                    if (!first) sb.append(",\n")
                    first = false
                    appendIndent(sb, indent + 1)
                    writeJsonString(sb, k as String)
                    sb.append(": ")
                    writeJson(sb, v, indent + 1)
                }
                sb.append('\n')
                appendIndent(sb, indent)
                sb.append('}')
            }
            is List<*> -> {
                if (value.isEmpty()) {
                    sb.append("[]")
                    return
                }
                sb.append("[\n")
                var first = true
                for (item in value) {
                    if (!first) sb.append(",\n")
                    first = false
                    appendIndent(sb, indent + 1)
                    writeJson(sb, item, indent + 1)
                }
                sb.append('\n')
                appendIndent(sb, indent)
                sb.append(']')
            }
            else -> throw IllegalArgumentException(
                "Nilai bertipe ${value.javaClass.simpleName} tidak dapat ditulis ke cadangan."
            )
        }
    }

    private fun appendIndent(sb: StringBuilder, indent: Int) {
        repeat(indent * 2) { sb.append(' ') }
    }

    private fun writeJsonString(sb: StringBuilder, text: String) {
        sb.append('"')
        for (ch in text) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> if (ch < ' ') {
                    sb.append("\\u")
                    sb.append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    // Teks lain (termasuk Arab dan emoji isi catatan
                    // pengguna) ditulis apa adanya sebagai UTF-8.
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
    }

    // ------------------------------------------------------------------
    // Decode
    // ------------------------------------------------------------------

    /**
     * Membaca dan memvalidasi berkas cadangan [json].
     *
     * Tabel yang tidak ada di berkas dianggap kosong: hasil selalu
     * memuat kesembilan tabel [TABLE_COLUMNS] (daftar kosong bila tidak
     * ada), sehingga pemulihan cukup menimpa setiap tabel dengan isinya.
     * Angka bulat menjadi Long, angka desimal menjadi Double.
     *
     * @throws IllegalArgumentException dengan pesan Bahasa Indonesia
     * bila JSON rusak, format/version tidak cocok, atau ada
     * tabel/kolom/tipe di luar daftar putih.
     */
    fun decode(json: String): BackupData {
        val parsed = JsonParser(json).parse()
        val root = parsed as? Map<*, *>
            ?: throw IllegalArgumentException(
                "Berkas ini bukan cadangan Qiblatku."
            )
        val format = root["format"]
        if (format != FORMAT) {
            throw IllegalArgumentException(
                "Berkas ini bukan cadangan Qiblatku (format tidak dikenali)."
            )
        }
        val version = integerValue(root["version"])
            ?: throw IllegalArgumentException(
                "Berkas cadangan rusak: versi format tidak ada atau bukan angka bulat."
            )
        if (version < 1 || version > VERSION) {
            throw IllegalArgumentException(
                "Versi cadangan $version tidak didukung aplikasi ini. " +
                    "Perbarui aplikasi lalu coba lagi."
            )
        }
        val exportedAt = integerValue(root["exported_at"])
            ?: throw IllegalArgumentException(
                "Berkas cadangan rusak: waktu ekspor tidak ada atau bukan angka."
            )
        return BackupData(
            version = version.toInt(),
            exportedAtMillis = exportedAt,
            prefs = decodePrefs(root["prefs"]),
            tables = decodeTables(root["tables"])
        )
    }

    /** Long dari angka bulat JSON; null bila bukan angka bulat. */
    private fun integerValue(value: Any?): Long? = when (value) {
        is Long -> value
        is Double ->
            if (value.isFinite() && value == Math.floor(value) &&
                value >= Long.MIN_VALUE.toDouble() && value <= Long.MAX_VALUE.toDouble()
            ) value.toLong() else null
        else -> null
    }

    private fun decodePrefs(raw: Any?): Map<String, Any> {
        if (raw == null) return emptyMap()
        val obj = raw as? Map<*, *>
            ?: throw IllegalArgumentException(
                "Berkas cadangan rusak: bagian pengaturan bukan objek."
            )
        val prefs = LinkedHashMap<String, Any>()
        for ((rawKey, rawEntry) in obj) {
            val key = rawKey as String
            val entry = rawEntry as? Map<*, *>
                ?: throw IllegalArgumentException(
                    "Berkas cadangan rusak: pengaturan \"$key\" tidak berbentuk objek tipe-nilai."
                )
            val type = entry["t"] as? String
                ?: throw IllegalArgumentException(
                    "Berkas cadangan rusak: pengaturan \"$key\" tidak memiliki tipe."
                )
            if ("v" !in entry) {
                throw IllegalArgumentException(
                    "Berkas cadangan rusak: pengaturan \"$key\" tidak memiliki nilai."
                )
            }
            val value = entry["v"]
            prefs[key] = when (type) {
                "string" -> value as? String
                    ?: throw IllegalArgumentException(
                        "Berkas cadangan rusak: pengaturan \"$key\" seharusnya teks."
                    )
                "boolean" -> value as? Boolean
                    ?: throw IllegalArgumentException(
                        "Berkas cadangan rusak: pengaturan \"$key\" seharusnya benar/salah."
                    )
                "int" -> {
                    val n = integerValue(value)
                    if (n == null || n < Int.MIN_VALUE || n > Int.MAX_VALUE) {
                        throw IllegalArgumentException(
                            "Berkas cadangan rusak: pengaturan \"$key\" seharusnya angka bulat."
                        )
                    }
                    n.toInt()
                }
                "long" -> integerValue(value)
                    ?: throw IllegalArgumentException(
                        "Berkas cadangan rusak: pengaturan \"$key\" seharusnya angka bulat."
                    )
                "float" -> when (value) {
                    is Long -> value.toFloat()
                    is Double -> value.toFloat()
                    else -> throw IllegalArgumentException(
                        "Berkas cadangan rusak: pengaturan \"$key\" seharusnya angka."
                    )
                }
                "stringset" -> {
                    val list = value as? List<*>
                        ?: throw IllegalArgumentException(
                            "Berkas cadangan rusak: pengaturan \"$key\" seharusnya daftar teks."
                        )
                    list.map {
                        it as? String ?: throw IllegalArgumentException(
                            "Berkas cadangan rusak: pengaturan \"$key\" seharusnya daftar teks."
                        )
                    }.toSet()
                }
                else -> throw IllegalArgumentException(
                    "Berkas cadangan rusak: tipe pengaturan \"$key\" (\"$type\") tidak dikenal."
                )
            }
        }
        return prefs
    }

    private fun decodeTables(raw: Any?): Map<String, List<Map<String, Any?>>> {
        val result = LinkedHashMap<String, List<Map<String, Any?>>>()
        for (table in TABLE_COLUMNS.keys) result[table] = emptyList()
        if (raw == null) return result
        val obj = raw as? Map<*, *>
            ?: throw IllegalArgumentException(
                "Berkas cadangan rusak: bagian tabel bukan objek."
            )
        for ((rawTable, rawRows) in obj) {
            val table = rawTable as String
            val columns = TABLE_COLUMNS[table]
                ?: throw IllegalArgumentException(
                    "Berkas cadangan rusak: tabel \"$table\" tidak dikenal."
                )
            val rows = rawRows as? List<*>
                ?: throw IllegalArgumentException(
                    "Berkas cadangan rusak: tabel \"$table\" bukan daftar baris."
                )
            result[table] = rows.map { rawRow ->
                val rowObj = rawRow as? Map<*, *>
                    ?: throw IllegalArgumentException(
                        "Berkas cadangan rusak: baris pada tabel \"$table\" bukan objek."
                    )
                val row = LinkedHashMap<String, Any?>()
                for ((rawColumn, value) in rowObj) {
                    val column = rawColumn as String
                    if (column !in columns) {
                        throw IllegalArgumentException(
                            "Berkas cadangan rusak: kolom \"$column\" pada tabel " +
                                "\"$table\" tidak dikenal."
                        )
                    }
                    when (value) {
                        null, is String, is Long, is Double, is Boolean -> row[column] = value
                        else -> throw IllegalArgumentException(
                            "Berkas cadangan rusak: nilai kolom \"$column\" pada tabel " +
                                "\"$table\" bertipe tidak didukung."
                        )
                    }
                }
                row
            }
        }
        return result
    }

    // ------------------------------------------------------------------
    // Ringkasan pratinjau impor
    // ------------------------------------------------------------------

    /**
     * Ringkasan isi cadangan dalam Bahasa Indonesia untuk dialog
     * pratinjau impor: tanggal ekspor (zona waktu setempat), jumlah
     * pengaturan, dan jumlah baris tiap tabel yang tidak kosong.
     */
    fun summaryLines(data: BackupData): List<String> {
        val lines = mutableListOf<String>()
        val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("in", "ID"))
        lines += "Diekspor pada: ${dateFormat.format(Date(data.exportedAtMillis))}"
        lines += "Pengaturan: ${data.prefs.size}"
        var anyRows = false
        for ((table, label) in TABLE_LABELS) {
            val count = data.tables[table]?.size ?: 0
            if (count > 0) {
                anyRows = true
                lines += "$label: $count baris"
            }
        }
        if (!anyRows && data.prefs.isEmpty()) {
            lines += "Cadangan ini kosong (tidak ada pengaturan maupun data)."
        }
        return lines
    }

    // ------------------------------------------------------------------
    // Parser JSON tulisan sendiri
    // ------------------------------------------------------------------

    /**
     * Parser JSON minimal: objek, array, string (termasuk escape
     * \uXXXX dan pasangan surrogate), angka, true/false/null.
     * Angka bulat menjadi Long, desimal/eksponen menjadi Double.
     * Semua kegagalan dilempar sebagai [IllegalArgumentException]
     * berpesan Bahasa Indonesia dengan posisi kesalahan.
     */
    private class JsonParser(private val text: String) {
        private var pos = 0

        fun parse(): Any? {
            val value = parseValue(0)
            skipWhitespace()
            if (pos != text.length) fail("isi berkas tidak wajar")
            return value
        }

        private fun fail(reason: String): Nothing =
            throw IllegalArgumentException(
                "Berkas cadangan rusak dan tidak dapat dibaca."
            )

        private fun skipWhitespace() {
            while (pos < text.length &&
                (text[pos] == ' ' || text[pos] == '\t' || text[pos] == '\n' || text[pos] == '\r')
            ) pos++
        }

        private fun peek(): Char {
            if (pos >= text.length) fail("berkas terpotong")
            return text[pos]
        }

        private fun parseValue(depth: Int): Any? {
            if (depth > MAX_DEPTH) fail("isi berkas tidak wajar")
            skipWhitespace()
            return when (peek()) {
                '{' -> parseObject(depth)
                '[' -> parseArray(depth)
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                '-', in '0'..'9' -> parseNumber()
                else -> fail("karakter '${text[pos]}' tidak dikenal")
            }
        }

        private fun parseLiteral(word: String, value: Any?): Any? {
            if (!text.startsWith(word, pos)) fail("nilai tidak dikenal")
            pos += word.length
            return value
        }

        private fun parseObject(depth: Int): Map<String, Any?> {
            pos++ // '{'
            val obj = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return obj
            }
            while (true) {
                skipWhitespace()
                if (peek() != '"') fail("kunci objek harus berupa teks")
                val key = parseString()
                if (key in obj) fail("kunci \"$key\" muncul dua kali")
                skipWhitespace()
                if (peek() != ':') fail("diharapkan ':' setelah kunci \"$key\"")
                pos++
                obj[key] = parseValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return obj
                    }
                    else -> fail("diharapkan ',' atau '}' di dalam objek")
                }
            }
        }

        private fun parseArray(depth: Int): List<Any?> {
            pos++ // '['
            val list = mutableListOf<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list += parseValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> fail("diharapkan ',' atau ']' di dalam daftar")
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (true) {
                if (pos >= text.length) fail("teks tidak ditutup (berkas terpotong)")
                val ch = text[pos++]
                when {
                    ch == '"' -> return sb.toString()
                    ch == '\\' -> {
                        if (pos >= text.length) fail("escape teks terpotong")
                        when (val esc = text[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > text.length) fail("escape \\u terpotong")
                                val hex = text.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16)
                                    ?: fail("escape \\u$hex tidak valid")
                                // Pasangan surrogate terbaca sebagai dua
                                // escape berurutan dan menyatu kembali di sini.
                                sb.append(code.toChar())
                                pos += 4
                            }
                            else -> fail("escape '\\$esc' tidak dikenal")
                        }
                    }
                    ch < ' ' -> fail("karakter kontrol di dalam teks harus di-escape")
                    else -> sb.append(ch)
                }
            }
        }

        private fun parseNumber(): Any {
            val start = pos
            if (peek() == '-') pos++
            if (pos >= text.length) fail("angka terpotong")
            when {
                text[pos] == '0' -> pos++
                text[pos] in '1'..'9' -> while (pos < text.length && text[pos].isDigit()) pos++
                else -> fail("angka tidak valid")
            }
            var decimal = false
            if (pos < text.length && text[pos] == '.') {
                decimal = true
                pos++
                if (pos >= text.length || !text[pos].isDigit()) {
                    fail("angka desimal tidak valid")
                }
                while (pos < text.length && text[pos].isDigit()) pos++
            }
            if (pos < text.length && (text[pos] == 'e' || text[pos] == 'E')) {
                decimal = true
                pos++
                if (pos < text.length && (text[pos] == '+' || text[pos] == '-')) pos++
                if (pos >= text.length || !text[pos].isDigit()) {
                    fail("eksponen angka tidak valid")
                }
                while (pos < text.length && text[pos].isDigit()) pos++
            }
            val raw = text.substring(start, pos)
            return if (decimal) {
                raw.toDoubleOrNull() ?: fail("angka \"$raw\" tidak valid")
            } else {
                raw.toLongOrNull() ?: fail("angka bulat \"$raw\" terlalu besar")
            }
        }

        companion object {
            private const val MAX_DEPTH = 100
        }
    }
}
