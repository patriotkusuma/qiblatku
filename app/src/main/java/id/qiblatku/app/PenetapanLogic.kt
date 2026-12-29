package id.qiblatku.app

import android.content.Context
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Kalender penetapan Indonesia dan imsakiyah (v2.4.0).
 *
 * Paket data penetapan dibundel di aplikasi (tanpa server, biaya
 * nol): tanggal awal Ramadhan, Syawal, dan Dzulhijjah menurut dua
 * acuan Indonesia — Pemerintah (sidang isbat Kementerian Agama) dan
 * Muhammadiyah (Kalender Hijriah Global Tunggal/KHGT) — ditambah
 * acuan perkiraan perhitungan aplikasi. Label "Resmi" hanya dipakai
 * setelah penetapan benar-benar terbit; tanggal yang belum
 * ditetapkan selalu berlabel "Perkiraan". Bila paket belum mencakup
 * suatu tanggal, perhitungan Hijriah perangkat menjadi cadangan dan
 * tetap berlabel perkiraan.
 *
 * Isi paket versi 1 (29 Desember 2026), diverifikasi dari sumber:
 * - Pemerintah 1447 H RESMI (sidang isbat Kemenag): 1 Ramadhan
 *   19 Februari 2026, 1 Syawal 21 Maret 2026, 1 Dzulhijjah
 *   18 Mei 2026.
 * - Muhammadiyah KHGT 1447 H RESMI (Maklumat PP Muhammadiyah):
 *   1 Ramadhan 18 Februari 2026, 1 Syawal 20 Maret 2026,
 *   1 Dzulhijjah 18 Mei 2026.
 * - Muhammadiyah KHGT 1448 H RESMI (khgt.muhammadiyah.or.id):
 *   1 Ramadhan 8 Februari 2027, 1 Syawal 9 Maret 2027,
 *   1 Dzulhijjah 7 Mei 2027.
 * - Pemerintah 1448 H PERKIRAAN menunggu sidang isbat (SKB hari
 *   libur/prediksi BRIN): 1 Ramadhan 8 Februari 2027, 1 Syawal
 *   10 Maret 2027, 1 Dzulhijjah 8 Mei 2027.
 */

/** Acuan kalender pilihan pengguna. */
enum class AcuanKalender(val id: String, val label: String, val labelPanjang: String) {
    PEMERINTAH(
        "pemerintah", "Pemerintah",
        "Pemerintah (sidang isbat Kementerian Agama)"
    ),
    KHGT(
        "khgt", "Muhammadiyah",
        "Muhammadiyah (Kalender Hijriah Global Tunggal)"
    ),
    PERKIRAAN(
        "perkiraan", "Perkiraan",
        "Perkiraan perhitungan aplikasi"
    );

    companion object {
        fun fromId(id: String?): AcuanKalender =
            entries.firstOrNull { it.id == id } ?: PEMERINTAH
    }
}

/** Awal bulan Hijriah yang ditampilkan penetapannya. */
enum class JenisPenetapan(val hijriMonth: Int, val label: String) {
    RAMADHAN(9, "Awal Ramadhan"),
    SYAWAL(10, "1 Syawal (Idulfitri)"),
    DZULHIJJAH(12, "1 Dzulhijjah")
}

object PenetapanLogic {

    /** Versi paket data penetapan yang dibundel. */
    const val PAKET_VERSI = 1

    /** Tanggal paket data penetapan disusun. */
    val PAKET_TANGGAL: LocalDate = LocalDate.of(2026, 12, 29)

    fun paketLabel(): String =
        "Paket data penetapan versi $PAKET_VERSI, " +
            BelajarLogic.gregorianFullLabel(PAKET_TANGGAL) + "."

    const val SUMBER_PEMERINTAH_RES = "Sidang isbat Kementerian Agama RI"
    const val SUMBER_PEMERINTAH_PERKIRAAN =
        "Perkiraan menunggu sidang isbat Kementerian Agama " +
            "(SKB hari libur/prediksi BRIN)"
    const val SUMBER_KHGT_1447 =
        "Maklumat Pimpinan Pusat Muhammadiyah (KHGT)"
    const val SUMBER_KHGT =
        "Kalender Hijriah Global Tunggal Muhammadiyah " +
            "(khgt.muhammadiyah.or.id)"
    const val SUMBER_PERHITUNGAN =
        "Perhitungan kalender Hijriah di aplikasi"

    /**
     * Satu tanggal penetapan: awal bulan Hijriah [jenis] tahun
     * [hijriYear] menurut [acuan], jatuh pada [date] Masehi.
     * [resmi] true hanya bila penetapannya sudah terbit.
     * [dariPaket] false untuk cadangan perhitungan di luar paket.
     */
    data class Penetapan(
        val acuan: AcuanKalender,
        val jenis: JenisPenetapan,
        val hijriYear: Int,
        val date: LocalDate,
        val resmi: Boolean,
        val sumber: String,
        val dariPaket: Boolean = true
    ) {
        /** Label jujur: "Resmi" hanya setelah penetapan terbit. */
        fun labelResmi(): String = if (resmi) "Resmi" else "Perkiraan"

        /** Judul kartu, mis. "Awal Ramadhan 1448 H". */
        fun judul(): String = "${jenis.label} $hijriYear H"
    }

    private fun entri(
        acuan: AcuanKalender, jenis: JenisPenetapan, hijriYear: Int,
        year: Int, month: Int, day: Int, resmi: Boolean, sumber: String
    ) = Penetapan(
        acuan, jenis, hijriYear, LocalDate.of(year, month, day), resmi, sumber
    )

    /** Seluruh isi paket data penetapan (Pemerintah + KHGT). */
    val PAKET: List<Penetapan> = listOf(
        // Pemerintah 1447 H — resmi sidang isbat Kemenag.
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.RAMADHAN, 1447,
            2026, 2, 19, true, SUMBER_PEMERINTAH_RES),
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.SYAWAL, 1447,
            2026, 3, 21, true, SUMBER_PEMERINTAH_RES),
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.DZULHIJJAH, 1447,
            2026, 5, 18, true, SUMBER_PEMERINTAH_RES),
        // Pemerintah 1448 H — perkiraan, menunggu sidang isbat.
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.RAMADHAN, 1448,
            2027, 2, 8, false, SUMBER_PEMERINTAH_PERKIRAAN),
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.SYAWAL, 1448,
            2027, 3, 10, false, SUMBER_PEMERINTAH_PERKIRAAN),
        entri(AcuanKalender.PEMERINTAH, JenisPenetapan.DZULHIJJAH, 1448,
            2027, 5, 8, false, SUMBER_PEMERINTAH_PERKIRAAN),
        // Muhammadiyah KHGT 1447 H — resmi Maklumat PP Muhammadiyah.
        entri(AcuanKalender.KHGT, JenisPenetapan.RAMADHAN, 1447,
            2026, 2, 18, true, SUMBER_KHGT_1447),
        entri(AcuanKalender.KHGT, JenisPenetapan.SYAWAL, 1447,
            2026, 3, 20, true, SUMBER_KHGT_1447),
        entri(AcuanKalender.KHGT, JenisPenetapan.DZULHIJJAH, 1447,
            2026, 5, 18, true, SUMBER_KHGT_1447),
        // Muhammadiyah KHGT 1448 H — resmi kalender KHGT.
        entri(AcuanKalender.KHGT, JenisPenetapan.RAMADHAN, 1448,
            2027, 2, 8, true, SUMBER_KHGT),
        entri(AcuanKalender.KHGT, JenisPenetapan.SYAWAL, 1448,
            2027, 3, 9, true, SUMBER_KHGT),
        entri(AcuanKalender.KHGT, JenisPenetapan.DZULHIJJAH, 1448,
            2027, 5, 7, true, SUMBER_KHGT)
    )

    /** Entri perhitungan cadangan (selalu perkiraan, di luar paket). */
    fun perhitungan(
        acuan: AcuanKalender, jenis: JenisPenetapan, hijriYear: Int
    ): Penetapan = Penetapan(
        acuan = acuan,
        jenis = jenis,
        hijriYear = hijriYear,
        date = BelajarLogic.gregorianOf(hijriYear, jenis.hijriMonth, 1),
        resmi = false,
        sumber = SUMBER_PERHITUNGAN,
        dariPaket = false
    )

    /**
     * Semua entri satu acuan di sekitar [today], urut tanggal.
     * Acuan perkiraan seluruhnya hasil perhitungan aplikasi.
     */
    fun entriesFor(acuan: AcuanKalender, today: LocalDate): List<Penetapan> {
        if (acuan != AcuanKalender.PERKIRAAN) {
            return PAKET.filter { it.acuan == acuan }.sortedBy { it.date }
        }
        val hijriYear = BelajarLogic.hijriOf(today).year
        return (hijriYear - 1..hijriYear + 2).flatMap { year ->
            JenisPenetapan.entries.map { perhitungan(acuan, it, year) }
        }.sortedBy { it.date }
    }

    /**
     * Penetapan terdekat berikutnya untuk satu [jenis] menurut
     * [acuan] (tanggal hari ini atau sesudahnya). Bila paket sudah
     * habis untuk jenis itu, cadangan perhitungan berlabel
     * Perkiraan yang dikembalikan.
     */
    fun nearest(
        acuan: AcuanKalender, jenis: JenisPenetapan, today: LocalDate
    ): Penetapan {
        entriesFor(acuan, today)
            .filter { it.jenis == jenis && !it.date.isBefore(today) }
            .minByOrNull { it.date }
            ?.let { return it }
        // Paket habis: cari tahun Hijriah berikutnya dari perhitungan.
        var year = BelajarLogic.hijriOf(today).year
        while (true) {
            val candidate = perhitungan(acuan, jenis, year)
            if (!candidate.date.isBefore(today)) return candidate
            year++
        }
    }

    /** Tiga kartu penetapan terdekat: Ramadhan, Syawal, Dzulhijjah. */
    fun nearestAll(
        acuan: AcuanKalender, today: LocalDate
    ): List<Penetapan> = JenisPenetapan.entries.map { nearest(acuan, it, today) }

    // -----------------------------------------------------------------
    // Periode Ramadhan (awal sampai 1 Syawal) dan mode Ramadhan
    // -----------------------------------------------------------------

    /**
     * Satu bulan Ramadhan menurut satu acuan: mulai [entry] (1
     * Ramadhan), berakhir sebelum [endExclusive] (1 Syawal bila
     * diketahui, selain itu menurut panjang bulan perhitungan).
     */
    data class RamadanPeriod(
        val entry: Penetapan,
        val endExclusive: LocalDate
    ) {
        val start: LocalDate get() = entry.date
        val dayCount: Int
            get() = ChronoUnit.DAYS.between(start, endExclusive).toInt()
                .coerceIn(29, 30)

        fun contains(date: LocalDate): Boolean =
            !date.isBefore(start) && date.isBefore(endExclusive)
    }

    private fun periodOf(entry: Penetapan): RamadanPeriod {
        val syawal = PAKET.firstOrNull {
            it.acuan == entry.acuan && it.jenis == JenisPenetapan.SYAWAL &&
                it.hijriYear == entry.hijriYear
        }
        val end = syawal?.date ?: entry.date.plusDays(
            BelajarLogic.hijriMonthLength(entry.hijriYear, 9).toLong()
        )
        return RamadanPeriod(entry, end)
    }

    /** Periode Ramadhan dalam paket untuk satu acuan, urut tanggal. */
    fun ramadanPeriods(acuan: AcuanKalender): List<RamadanPeriod> =
        PAKET.filter {
            it.acuan == acuan && it.jenis == JenisPenetapan.RAMADHAN
        }.sortedBy { it.date }.map { periodOf(it) }

    /**
     * Periode Ramadhan untuk imsakiyah: yang sedang berjalan bila
     * [today] di dalamnya, selain itu yang terdekat berikutnya.
     * Bila paket habis, cadangan perhitungan berlabel Perkiraan.
     */
    fun ramadanForImsakiyah(
        acuan: AcuanKalender, today: LocalDate
    ): RamadanPeriod {
        if (acuan != AcuanKalender.PERKIRAAN) {
            val periods = ramadanPeriods(acuan)
            periods.firstOrNull { it.contains(today) }?.let { return it }
            periods.firstOrNull { it.start.isAfter(today) }?.let { return it }
        }
        // Cadangan perhitungan: Ramadhan tahun Hijriah ini atau berikutnya.
        val hijri = BelajarLogic.hijriOf(today)
        var year = if (hijri.month <= 9) hijri.year else hijri.year + 1
        while (true) {
            val entry = perhitungan(acuan, JenisPenetapan.RAMADHAN, year)
            val period = RamadanPeriod(
                entry,
                entry.date.plusDays(
                    BelajarLogic.hijriMonthLength(year, 9).toLong()
                )
            )
            if (period.contains(today) || period.start.isAfter(today)) {
                return period
            }
            year++
        }
    }

    /**
     * Apakah [date] termasuk Ramadhan menurut paket [acuan]:
     * true/false bila paket mencakup tanggal di sekitar awal/akhir
     * Ramadhan, null bila paket belum mencakupnya (pemanggil memakai
     * perhitungan cadangan berlabel). Jendela tiga hari di kedua sisi
     * awal/akhir memastikan hari sebelum penetapan resmi tidak
     * keliru dianggap Ramadhan oleh perhitungan.
     */
    fun ramadanStatus(acuan: AcuanKalender, date: LocalDate): Boolean? {
        if (acuan == AcuanKalender.PERKIRAAN) {
            return BelajarLogic.hijriOf(date).month == 9
        }
        for (period in ramadanPeriods(acuan)) {
            if (period.contains(date)) return true
            val windowStart = period.start.minusDays(3)
            val windowEnd = period.endExclusive.plusDays(2)
            if (!date.isBefore(windowStart) && !date.isAfter(windowEnd)) {
                return false
            }
        }
        return null
    }

    /**
     * Keterangan bahasa awam dasar mode Ramadhan otomatis pada
     * [date] menurut [acuan], untuk ditampilkan di layar Ramadhan.
     */
    fun modeSourceLabel(acuan: AcuanKalender, date: LocalDate): String {
        if (acuan == AcuanKalender.PERKIRAAN) {
            return "Otomatis mengikuti perkiraan perhitungan aplikasi; " +
                "penetapan resmi dapat berbeda 1 hari."
        }
        val period = ramadanPeriods(acuan).firstOrNull {
            !date.isBefore(it.start.minusDays(3)) &&
                !date.isAfter(it.endExclusive.plusDays(2))
        }
        if (period == null) {
            return "Otomatis mengikuti perhitungan cadangan karena " +
                "paket data penetapan belum mencakup tanggal ini; " +
                "tanggalnya perkiraan."
        }
        return if (period.entry.resmi) {
            "Otomatis mengikuti penetapan resmi ${acuan.label} " +
                "untuk Ramadhan ${period.entry.hijriYear} H."
        } else {
            "Otomatis mengikuti perkiraan ${acuan.label} untuk " +
                "Ramadhan ${period.entry.hijriYear} H, menunggu " +
                "sidang isbat; dapat berubah 1 hari."
        }
    }

    // -----------------------------------------------------------------
    // Pengingat sidang isbat pemerintah
    // -----------------------------------------------------------------

    /** Jam pengingat sidang isbat: pukul 19.30 setempat. */
    const val ISBAT_REMINDER_HOUR = 19
    const val ISBAT_REMINDER_MINUTE = 30

    /**
     * Pengingat sidang isbat berikutnya. Sidang diperkirakan digelar
     * malam sebelum tanggal perkiraan awal bulan; pengingat berbunyi
     * pukul 19.30 sehari sebelum perkiraan sidang itu (dua hari
     * sebelum tanggal perkiraan), hanya untuk penetapan pemerintah
     * yang belum resmi.
     */
    data class IsbatReminder(
        val entry: Penetapan,
        val sidangPerkiraan: LocalDate,
        val triggerMillis: Long
    )

    fun nextIsbatReminder(
        nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()
    ): IsbatReminder? =
        PAKET.filter { it.acuan == AcuanKalender.PEMERINTAH && !it.resmi }
            .sortedBy { it.date }
            .map { entry ->
                val sidang = entry.date.minusDays(1)
                val trigger = sidang.minusDays(1)
                    .atTime(ISBAT_REMINDER_HOUR, ISBAT_REMINDER_MINUTE)
                    .atZone(zone).toInstant().toEpochMilli()
                IsbatReminder(entry, sidang, trigger)
            }
            .firstOrNull { it.triggerMillis > nowMillis }

    /** Judul notifikasi pengingat sidang isbat. */
    fun isbatReminderTitle(entry: Penetapan): String =
        "Besok perkiraan sidang isbat ${entry.judul()}"

    /** Isi notifikasi pengingat sidang isbat, bahasa awam. */
    fun isbatReminderBody(entry: Penetapan): String =
        "Besok malam pemerintah diperkirakan menggelar sidang isbat " +
            "untuk menentukan ${entry.judul()}. Tanggal " +
            "${BelajarLogic.gregorianFullLabel(entry.date)} di " +
            "aplikasi masih perkiraan sampai hasil resminya diumumkan."

    // -----------------------------------------------------------------
    // Imsakiyah sebulan
    // -----------------------------------------------------------------

    /** Satu baris imsakiyah: tanggal, imsak, Subuh, berbuka (menit). */
    data class ImsakRow(
        val dayIndex: Int,
        val date: LocalDate,
        val imsakMinutes: Int,
        val subuhMinutes: Int,
        val berbukaMinutes: Int
    )

    /**
     * Baris imsakiyah satu bulan Ramadhan [period] untuk lokasi
     * aktif: [timesForDate] memberi jadwal sholat satu tanggal
     * (indeks 0 Subuh, 4 Maghrib/berbuka), imsak adalah Subuh
     * dikurangi jeda pilihan pengguna.
     */
    fun imsakiyahRows(
        period: RamadanPeriod,
        imsakOffset: Int,
        timesForDate: (LocalDate) -> IntArray
    ): List<ImsakRow> = (0 until period.dayCount).map { offset ->
        val date = period.start.plusDays(offset.toLong())
        val times = timesForDate(date)
        ImsakRow(
            dayIndex = offset + 1,
            date = date,
            imsakMinutes = RamadanLogic.imsakMinutes(times[0], imsakOffset),
            subuhMinutes = times[0],
            berbukaMinutes = times[4]
        )
    }

    private fun jam(minutes: Int): String =
        "%02d:%02d".format(minutes / 60, minutes % 60)

    private fun tanggalSingkat(date: LocalDate): String =
        "${BelajarLogic.DAY_NAMES[date.dayOfWeek.value - 1]}, " +
            "${date.dayOfMonth} " +
            "${BelajarLogic.GREGORIAN_MONTHS[date.monthValue - 1]} " +
            "${date.year}"

    /**
     * Teks imsakiyah sebulan untuk dibagikan: judul, tempat, acuan
     * beserta label resmi/perkiraan dan sumbernya, lalu tabel
     * tanggal-imsak-Subuh-berbuka yang terbaca apa adanya.
     */
    fun imsakiyahText(
        period: RamadanPeriod,
        locationTitle: String,
        rows: List<ImsakRow>
    ): String {
        val entry = period.entry
        val lines = mutableListOf<String>()
        lines += "Imsakiyah Ramadhan ${entry.hijriYear} H"
        lines += locationTitle
        lines += "Awal Ramadhan: ${tanggalSingkat(entry.date)} " +
            "(${entry.labelResmi()}, acuan ${entry.acuan.label})"
        lines += "Sumber: ${entry.sumber}. ${paketLabel()}"
        lines += ""
        lines += "Hari | Tanggal | Imsak | Subuh | Berbuka"
        for (row in rows) {
            lines += "${row.dayIndex} | ${tanggalSingkat(row.date)} | " +
                "${jam(row.imsakMinutes)} | ${jam(row.subuhMinutes)} | " +
                jam(row.berbukaMinutes)
        }
        lines += ""
        if (!entry.resmi) {
            lines += "Catatan: awal Ramadhan masih perkiraan dan " +
                "dapat berubah 1 hari mengikuti penetapan resmi."
        }
        lines += "Dibuat dengan Qiblatku — Jadwal Sholat & Arah Kiblat."
        return lines.joinToString("\n")
    }
}

/**
 * Pilihan acuan kalender dan pengingat sidang isbat
 * (SharedPreferences "qiblatku", ikut cadangan JSON).
 */
class PenetapanSettings(context: Context) {
    private val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)

    /** Acuan kalender pilihan pengguna (awal: Pemerintah). */
    var acuan: AcuanKalender
        get() = AcuanKalender.fromId(
            prefs.getString(KEY_ACUAN, AcuanKalender.PEMERINTAH.id)
        )
        set(value) = prefs.edit().putString(KEY_ACUAN, value.id).apply()

    /** Pengingat sidang isbat pemerintah (awal: mati). */
    var isbatReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_ISBAT_REMINDER, false)
        set(value) = prefs.edit().putBoolean(KEY_ISBAT_REMINDER, value).apply()

    companion object {
        private const val KEY_ACUAN = "kalender_acuan"
        private const val KEY_ISBAT_REMINDER = "kalender_pengingat_isbat"
    }
}
