package id.qiblatku.app

/**
 * Logika murni v1.1 (stabilisasi): panduan hemat baterai per merek HP
 * dan penyusun laporan diagnostik yang aman dibagikan.
 *
 * Laporan diagnostik TIDAK memuat lokasi pribadi, koordinat, nama
 * tempat, data ibadah, catatan, atau isi cadangan. Isinya hanya
 * versi aplikasi/perangkat, status izin, dan ringkasan catatan crash
 * lokal yang tersimpan di perangkat pengguna sendiri.
 */
object V11Logic {

    data class BatteryGuide(
        val brandLabel: String,
        val steps: List<String>,
        val note: String
    )

    /**
     * Panduan membebaskan Qiblatku dari hemat baterai agresif, dipilih
     * dari merek perangkat (Build.MANUFACTURER / Build.BRAND).
     * Nama menu dapat berbeda antar versi sistem; langkah ditulis
     * bahasa awam dan selalu diakhiri jalan umum Android.
     */
    fun batteryGuide(manufacturer: String?, brand: String?): BatteryGuide {
        val key = ((manufacturer ?: "") + " " + (brand ?: "")).lowercase()
        return when {
            "samsung" in key -> BatteryGuide(
                "Samsung",
                listOf(
                    "Buka Pengaturan HP, pilih Perawatan baterai dan perangkat, lalu Baterai.",
                    "Pilih Batas penggunaan latar belakang, lalu Aplikasi yang tidak pernah tidur.",
                    "Ketuk tanda tambah, pilih Qiblatku, lalu Tambah.",
                    "Kembali ke Baterai, buka Pengaturan lainnya, dan matikan Baterai adaptif bila adzan masih terlambat."
                ),
                "Di Samsung, Qiblatku juga jangan dimasukkan ke Aplikasi tidur atau Aplikasi tidur nyenyak."
            )
            "xiaomi" in key || "redmi" in key || "poco" in key -> BatteryGuide(
                "Xiaomi / Redmi / POCO",
                listOf(
                    "Buka Pengaturan HP, pilih Aplikasi, lalu Kelola aplikasi, dan pilih Qiblatku.",
                    "Pilih Penghemat baterai, lalu ubah menjadi Tidak ada batasan.",
                    "Kembali, pilih Mulai otomatis, lalu nyalakan untuk Qiblatku.",
                    "Buka aplikasi Keamanan, pilih Izin, lalu Mulai otomatis, dan pastikan Qiblatku menyala.",
                    "Buka aplikasi terakhir, tekan lama Qiblatku, lalu ketuk ikon gembok agar Qiblatku tidak dibersihkan."
                ),
                "Di Xiaomi/POCO, pengaturan yang paling sering menahan adzan adalah Penghemat baterai, Mulai otomatis, dan pembersihan aplikasi terakhir."
            )
            "oppo" in key || "realme" in key || "oneplus" in key -> BatteryGuide(
                "Oppo / Realme / OnePlus",
                listOf(
                    "Buka Pengaturan HP, pilih Aplikasi, lalu Kelola aplikasi, dan pilih Qiblatku.",
                    "Pilih Penggunaan baterai, lalu nyalakan Izinkan aktivitas latar belakang.",
                    "Matikan Bekukan aplikasi secara otomatis dan Optimalisasi baterai untuk Qiblatku bila pilihan itu ada.",
                    "Buka Pengaturan, Baterai, lalu Pengaturan lainnya, dan izinkan Qiblatku berjalan di latar belakang."
                ),
                "Di Oppo dan Realme, aplikasi yang dibekukan tidak bisa membunyikan adzan sampai dibuka lagi."
            )
            "vivo" in key || "iqoo" in key -> BatteryGuide(
                "Vivo / iQOO",
                listOf(
                    "Buka Pengaturan HP, pilih Baterai, lalu Pengelolaan daya latar belakang.",
                    "Pilih Qiblatku, lalu ubah menjadi Izinkan aktivitas latar belakang berdaya tinggi.",
                    "Buka Pengaturan, Aplikasi, Qiblatku, lalu Izin, dan nyalakan Mulai otomatis bila ada.",
                    "Di iManager, pilih Pengelolaan aplikasi, lalu pastikan Qiblatku tidak dibatasi."
                ),
                "Di Vivo, pengaturan daya latar belakang adalah penyebab adzan terlambat yang paling sering."
            )
            "infinix" in key || "tecno" in key || "itel" in key -> BatteryGuide(
                "Infinix / Tecno / itel",
                listOf(
                    "Buka Pengaturan HP, pilih Aplikasi, lalu Qiblatku.",
                    "Pilih Baterai, lalu ubah menjadi Tidak dibatasi.",
                    "Buka Pengelola Ponsel atau Power Marathon, lalu izinkan Qiblatku mulai otomatis.",
                    "Pastikan Qiblatku tidak masuk daftar aplikasi yang dibekukan atau dibersihkan otomatis."
                ),
                "Di Infinix dan Tecno, pembersih otomatis dapat menghentikan aplikasi; kecualikan Qiblatku dari pembersihan itu."
            )
            else -> BatteryGuide(
                "Android lainnya",
                listOf(
                    "Buka Pengaturan HP, pilih Aplikasi, lalu Qiblatku.",
                    "Pilih Baterai atau Penggunaan baterai, lalu ubah menjadi Tidak dibatasi.",
                    "Izinkan Qiblatku mulai otomatis dan berjalan di latar belakang bila pilihan itu ada.",
                    "Jangan menghentikan paksa Qiblatku dari Pengaturan, karena adzan tidak bisa berbunyi sampai aplikasi dibuka lagi."
                ),
                "Nama menu dapat berbeda menurut merek dan versi Android. Cari kata Baterai pada halaman aplikasi Qiblatku."
            )
        }
    }

    /** Ringkasan status izin untuk layar Bantuan dan laporan diagnostik. */
    data class PermissionSummary(
        val notifications: Boolean?,
        val exactAlarm: Boolean,
        val batteryUnrestricted: Boolean?,
        val location: Boolean?
    ) {
        fun missingLabels(): List<String> = buildList {
            if (notifications == false) add("Notifikasi")
            if (!exactAlarm) add("Alarm tepat waktu")
            if (batteryUnrestricted == false) add("Bebas hemat baterai")
            if (location == false) add("Lokasi GPS (boleh manual)")
        }

        fun allImportantOk(): Boolean =
            notifications != false && exactAlarm && batteryUnrestricted != false
    }

    private fun yesNo(value: Boolean?): String = when (value) {
        true -> "ya"
        false -> "tidak"
        null -> "tidak diketahui"
    }

    /**
     * Laporan diagnostik teks yang dapat dibagikan sukarela oleh
     * pengguna. Sengaja tidak menerima parameter lokasi/data ibadah
     * agar tidak mungkin bocor lewat laporan ini.
     */
    fun diagnosticReport(
        appVersion: String,
        versionCode: Int,
        androidVersion: String,
        sdkInt: Int,
        manufacturer: String,
        model: String,
        permissions: PermissionSummary,
        crashSummary: String,
        generatedAtLabel: String
    ): String = buildString {
        appendLine("Laporan masalah Qiblatku")
        appendLine("Dibuat: $generatedAtLabel")
        appendLine("Versi aplikasi: $appVersion")
        appendLine("Perangkat: $manufacturer $model")
        appendLine("Android: $androidVersion")
        appendLine("Izin notifikasi: ${yesNo(permissions.notifications)}")
        appendLine("Izin alarm tepat waktu: ${yesNo(permissions.exactAlarm)}")
        appendLine("Bebas hemat baterai: ${yesNo(permissions.batteryUnrestricted)}")
        appendLine("Izin lokasi: ${yesNo(permissions.location)}")
        appendLine()
        appendLine("Catatan gangguan terakhir di perangkat ini:")
        appendLine(crashSummary.ifBlank { "Tidak ada catatan gangguan." })
        appendLine()
        appendLine(
            "Laporan ini tidak memuat lokasi, data ibadah, catatan, " +
                "atau isi cadangan. Laporan dibuat di perangkat dan " +
                "hanya terkirim bila pengguna membagikannya sendiri."
        )
    }.trim()

    /** Panduan memperbarui lewat APK gratis, bahasa awam. */
    val updateSteps: List<String> = listOf(
        "Unduh berkas APK Qiblatku terbaru dari tautan resmi yang diberikan pengelola aplikasi.",
        "Ketuk berkas APK itu, lalu pilih Pasang atau Perbarui. Data ibadah dan pengaturan tetap tersimpan.",
        "Bila HP bertanya izin memasang dari sumber ini, izinkan hanya untuk aplikasi yang kamu pakai mengunduh, misalnya peramban atau WhatsApp.",
        "Bila muncul peringatan bahwa berkas tidak cocok, jangan lanjutkan. Unduh ulang dari tautan resmi.",
        "Setelah terpasang, buka Qiblatku dan periksa nomor versi di menu Bantuan & tentang."
    )

    /** Templat laporan bug bahasa awam untuk dibagikan pengguna. */
    fun bugReportTemplate(appVersion: String): String =
        "Halo, saya mau melaporkan masalah di Qiblatku $appVersion.\n" +
            "Merek dan tipe HP: \n" +
            "Versi Android: \n" +
            "Yang terjadi: \n" +
            "Yang saya harapkan: \n" +
            "Langkah sebelum masalah muncul: \n" +
            "(Lampirkan tangkapan layar bila ada. Jangan kirim lokasi " +
            "pribadi atau isi catatan ibadah.)"
}
