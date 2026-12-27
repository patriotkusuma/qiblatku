package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Unit test v0.5: logika cadangan/pulihkan data JSON (PRD 5.11). */
class V05BackupTest {

    private fun contohLengkap(): BackupData = BackupData(
        version = BackupLogic.VERSION,
        exportedAtMillis = 1_766_880_000_000L,
        prefs = linkedMapOf<String, Any>(
            "muadzin" to "prophet_mosque",
            "adhan_enabled" to true,
            "reminder_minutes" to 10,
            "last_lat_millis" to 1_766_879_000_000L,
            "arabic_font_scale" to 1.25f,
            "place_name" to "Jakarta \"Pusat\" \\ Indonesia"
        ),
        tables = linkedMapOf(
            "prayer_log" to listOf(
                mapOf<String, Any?>(
                    "date" to "2026-12-27", "position" to 0,
                    "status" to 1, "updated_at" to 1_766_880_000_000L
                ),
                mapOf<String, Any?>(
                    "date" to "2026-12-27", "position" to 2,
                    "status" to 2, "updated_at" to 1_766_890_000_000L
                )
            ),
            "notes" to listOf(
                mapOf<String, Any?>(
                    "id" to 7L,
                    "title" to "Catatan \"penting\"",
                    // Teks Arab, emoji, kutip, backslash, newline, tab,
                    // dan karakter kontrol di isi catatan pengguna harus
                    // terbaca kembali persis.
                    "body" to "بِسْمِ ٱللَّهِ\nBaris kedua\t\"kutip\" \\ miring 😀\u0001selesai",
                    "pinned" to 1,
                    "created_at" to 1_766_800_000_000L,
                    "updated_at" to 1_766_870_000_000L
                )
            ),
            "quran_bookmark" to listOf(
                mapOf<String, Any?>(
                    "surah" to 2, "ayah" to 255,
                    "created_at" to 1_766_850_000_000L
                )
            ),
            "saved_location" to listOf(
                mapOf<String, Any?>(
                    "id" to 1L,
                    "display_name" to "Rumah",
                    "place_name" to "Jakarta, Indonesia",
                    "lat" to -6.2088,
                    "lng" to 106.8456,
                    "source" to "GPS",
                    "accuracy" to 12.5,
                    "place_resolved" to 1,
                    "place_override" to 0,
                    "note" to null,
                    "created_at" to 1_766_860_000_000L
                )
            )
        )
    )

    @Test
    fun roundtripDataLengkap() {
        val asli = contohLengkap()
        val json = BackupLogic.encode(asli)
        assertTrue(json.contains("\"format\": \"qiblatku-backup\""))
        assertTrue(json.contains("\"version\": 1"))

        val hasil = BackupLogic.decode(json)
        assertEquals(asli.version, hasil.version)
        assertEquals(asli.exportedAtMillis, hasil.exportedAtMillis)
        // Prefs semua tipe kembali dengan tipe yang sama persis.
        assertEquals(asli.prefs, hasil.prefs)
        assertTrue(hasil.prefs["reminder_minutes"] is Int)
        assertTrue(hasil.prefs["last_lat_millis"] is Long)
        assertTrue(hasil.prefs["arabic_font_scale"] is Float)
        assertTrue(hasil.prefs["adhan_enabled"] is Boolean)

        // Semua tabel daftar putih ada; yang tidak diekspor kosong.
        assertEquals(BackupLogic.TABLE_COLUMNS.keys, hasil.tables.keys)
        assertEquals(emptyList<Map<String, Any?>>(), hasil.tables["qadha_debt"])
        assertEquals(emptyList<Map<String, Any?>>(), hasil.tables["dua_favorite"])

        // Angka bulat tabel menjadi Long (Int dinormalisasi saat encode).
        assertEquals(
            listOf(
                mapOf<String, Any?>(
                    "date" to "2026-12-27", "position" to 0L,
                    "status" to 1L, "updated_at" to 1_766_880_000_000L
                ),
                mapOf<String, Any?>(
                    "date" to "2026-12-27", "position" to 2L,
                    "status" to 2L, "updated_at" to 1_766_890_000_000L
                )
            ),
            hasil.tables["prayer_log"]
        )
        // Isi catatan (Arab/emoji/escape) terbaca kembali persis.
        assertEquals(asli.tables["notes"]?.first()?.get("body"),
            hasil.tables["notes"]?.first()?.get("body"))
        assertEquals(1L, hasil.tables["notes"]?.first()?.get("pinned"))
        // Desimal menjadi Double, null tetap null.
        val lokasi = hasil.tables["saved_location"]!!.first()
        assertEquals(-6.2088, lokasi["lat"])
        assertTrue(lokasi["lat"] is Double)
        assertEquals(12.5, lokasi["accuracy"])
        assertEquals(null, lokasi["note"])

        // Encode ulang hasil decode stabil (tabel kosong ikut ditulis
        // sebagai [] karena decode mengisi semua tabel daftar putih).
        val jsonKedua = BackupLogic.encode(hasil)
        assertEquals(hasil, BackupLogic.decode(jsonKedua))
        assertEquals(jsonKedua, BackupLogic.encode(BackupLogic.decode(jsonKedua)))
    }

    @Test
    fun decodeEscapeUnicodeDanAngka() {
        val json = """
            {"format":"qiblatku-backup","version":1,"exported_at":1000,
             "prefs":{},
             "tables":{"notes":[{"id":1,"title":"caf\u00e9 \ud83d\ude00",
               "body":"a\/b","pinned":0,"created_at":1,"updated_at":2}],
              "saved_location":[{"id":1,"display_name":"","place_name":"",
               "lat":1.5e1,"lng":-0.25,"source":"Manual","accuracy":null,
               "place_resolved":0,"place_override":0,"note":true,
               "created_at":3}]}}
        """.trimIndent()
        val hasil = BackupLogic.decode(json)
        assertEquals(1000L, hasil.exportedAtMillis)
        assertEquals("café 😀", hasil.tables["notes"]!!.first()["title"])
        assertEquals("a/b", hasil.tables["notes"]!!.first()["body"])
        val lokasi = hasil.tables["saved_location"]!!.first()
        assertEquals(15.0, lokasi["lat"])
        assertTrue(lokasi["lat"] is Double)
        assertEquals(-0.25, lokasi["lng"])
        assertEquals(true, lokasi["note"])
        assertEquals(1L, lokasi["id"])
    }

    @Test
    fun berkasRusakDitolak() {
        val valid = BackupLogic.encode(contohLengkap())
        // JSON terpotong.
        assertDitolak(valid.substring(0, valid.length / 2))
        assertDitolak("")
        assertDitolak("bukan json sama sekali")
        assertDitolak("[1,2,3]")
        // Format salah.
        assertDitolak(valid.replace("qiblatku-backup", "cadangan-lain"))
        // Versi tidak didukung.
        assertDitolak(valid.replace("\"version\": 1", "\"version\": 99"))
        assertDitolak(valid.replace("\"version\": 1", "\"version\": 0"))
        // exported_at bukan angka.
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":"kemarin"}"""
        )
        // Tabel tidak dikenal.
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "tables":{"tabel_rahasia":[]}}"""
        )
        // Kolom tidak dikenal.
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "tables":{"notes":[{"id":1,"kolom_aneh":"x"}]}}"""
        )
        // Nilai tabel bersarang (objek/array) tidak didukung.
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "tables":{"notes":[{"id":1,"body":{"dalam":true}}]}}"""
        )
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "tables":{"notes":[{"id":[1,2]}]}}"""
        )
        // Tipe prefs tidak dikenal / prefs bukan objek / nilai tak cocok tipe.
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "prefs":{"kunci":{"t":"double","v":1.5}}}"""
        )
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "prefs":[1,2]}"""
        )
        assertDitolak(
            """{"format":"qiblatku-backup","version":1,"exported_at":1,
                "prefs":{"kunci":{"t":"int","v":"sepuluh"}}}"""
        )
    }

    private fun assertDitolak(json: String) {
        try {
            BackupLogic.decode(json)
            fail("Seharusnya ditolak: ${json.take(80)}")
        } catch (e: IllegalArgumentException) {
            assertTrue(
                "Pesan harus jelas: ${e.message}",
                (e.message ?: "").isNotBlank()
            )
        }
    }

    @Test
    fun ringkasanMemuatHitunganBenar() {
        val lines = BackupLogic.summaryLines(contohLengkap())
        assertTrue(lines[0].startsWith("Diekspor pada: "))
        assertTrue(lines.contains("Pengaturan: 6"))
        assertTrue(lines.contains("Tracker sholat: 2 baris"))
        assertTrue(lines.contains("Catatan ibadah: 1 baris"))
        assertTrue(lines.contains("Penanda ayat: 1 baris"))
        assertTrue(lines.contains("Lokasi tersimpan: 1 baris"))
        // Tabel kosong tidak disebut.
        assertTrue(lines.none { it.startsWith("Favorit do'a") })
        assertTrue(lines.none { it.contains("kosong") })
    }

    @Test
    fun ringkasanCadanganKosong() {
        val kosong = BackupData(
            version = BackupLogic.VERSION,
            exportedAtMillis = 1_766_880_000_000L,
            prefs = emptyMap(),
            tables = emptyMap()
        )
        val lines = BackupLogic.summaryLines(kosong)
        assertTrue(lines[0].startsWith("Diekspor pada: "))
        assertTrue(lines.contains("Pengaturan: 0"))
        assertTrue(lines.any { it.contains("Cadangan ini kosong") })
        // Cadangan kosong pun roundtrip.
        val hasil = BackupLogic.decode(BackupLogic.encode(kosong))
        assertTrue(hasil.prefs.isEmpty())
        assertTrue(hasil.tables.values.all { it.isEmpty() })
    }
}
