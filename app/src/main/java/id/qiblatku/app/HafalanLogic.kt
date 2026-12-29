package id.qiblatku.app

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Hafalan dan murajaah terjadwal (v2.5.0, PRD-V2.1 bagian 4.3)
 * sebagai logika murni tanpa Android agar dapat diuji di JVM.
 *
 * Pengguna menilai sendiri kelancarannya; aplikasi hanya
 * menjadwalkan pengulangan berikutnya (SRS sederhana). Tidak ada
 * klaim koreksi bacaan otomatis: talaqqi dengan guru tetap terbaik.
 *
 * Jadwal berdasarkan penilaian diri:
 * - Lancar: jeda naik bertahap 3, 7, 14, lalu 30 hari (tetap 30).
 * - Masih ragu: murajaah lagi besok, tahap jeda turun satu.
 * - Perlu diulang: tetap masuk daftar hari ini agar diulang lagi,
 *   tahap jeda kembali ke awal.
 *
 * Data disimpan lokal sebagai satu teks ringkas di SharedPreferences
 * (pola yang sama dengan kemajuan tajwid), sehingga otomatis ikut
 * cadangan JSON/terenkripsi yang sudah ada. Format baris:
 * ```
 * v1
 * T|<id>|<surah>|<dari>|<sampai>|<hariDibuatEpochDay>
 * A|<surah>|<ayat>|<tahap>|<jatuhTempoEpochDay>|<terakhirEpochDay|-1>|<penilaian|->
 * H|<hariLatihanEpochDay>
 * R|<pengingat 0/1>|<menitPengingatDariTengahMalam>
 * ```
 * Baris rusak atau di luar rentang surah/ayat diabaikan saat dibaca,
 * agar data lama/rusak tidak membuat aplikasi gagal membuka layar.
 */
object HafalanLogic {

    /** Kunci SharedPreferences data hafalan (ikut cadangan). */
    const val PREFS_KEY = "hafalan_data_v1"

    /** Jeda hari sesudah penilaian Lancar, naik bertahap. */
    val INTERVAL_LANCAR: List<Int> = listOf(3, 7, 14, 30)

    /** Jam pengingat bawaan: 19.30 waktu setempat. */
    const val MENIT_PENGINGAT_BAWAAN = 19 * 60 + 30

    /** Pilihan jam pengingat murajaah (menit dari tengah malam). */
    val PILIHAN_JAM_PENGINGAT: List<Int> =
        listOf(5 * 60, 19 * 60 + 30, 20 * 60)

    enum class Penilaian(val id: String, val label: String) {
        LANCAR("lancar", "Lancar"),
        RAGU("ragu", "Masih ragu"),
        ULANG("ulang", "Perlu diulang");

        companion object {
            fun parse(id: String?): Penilaian? =
                entries.firstOrNull { it.id == id }
        }
    }

    /** Mode tampilan ayat saat menghafal (sembunyi tampilan saja). */
    enum class Sembunyi(val label: String) {
        TAMPIL("Tampil"),
        PETUNJUK("Petunjuk"),
        SEMBUNYI("Sembunyi")
    }

    data class Target(
        val id: String,
        val surah: Int,
        val dari: Int,
        val sampai: Int,
        val dibuatEpochDay: Long
    ) {
        val jumlahAyat: Int get() = sampai - dari + 1
        fun ayatList(): List<Pair<Int, Int>> =
            (dari..sampai).map { surah to it }
    }

    data class Ayat(
        val surah: Int,
        val ayah: Int,
        /** Tahap jeda Lancar berikutnya: 0..4 (4 = tetap 30 hari). */
        val tahap: Int,
        val jatuhTempoEpochDay: Long,
        val terakhirEpochDay: Long?,
        val penilaianTerakhir: Penilaian?
    )

    data class State(
        val targets: List<Target> = emptyList(),
        val ayat: Map<Pair<Int, Int>, Ayat> = emptyMap(),
        val hariLatihan: Set<Long> = emptySet(),
        val pengingatAktif: Boolean = false,
        val menitPengingat: Int = MENIT_PENGINGAT_BAWAAN
    )

    fun kosong(): State = State()

    private fun validAyat(surah: Int, ayah: Int): Boolean =
        surah in 1..114 && ayah in 1..QuranData.surah(surah).ayahCount

    /**
     * Tambah target hafalan surah/rentang ayat. Ayat yang sudah ada
     * (target tumpang tindih) tidak diatur ulang jadwalnya. Target
     * yang persis sama tidak digandakan. Rentang dibalik/dipotong ke
     * jumlah ayat surah agar masukan awam tidak gagal.
     */
    fun tambahTarget(
        state: State, surah: Int, dari: Int, sampai: Int, today: LocalDate
    ): State {
        if (surah !in 1..114) return state
        val jumlah = QuranData.surah(surah).ayahCount
        val awal = minOf(dari, sampai).coerceIn(1, jumlah)
        val akhir = maxOf(dari, sampai).coerceIn(1, jumlah)
        if (state.targets.any {
                it.surah == surah && it.dari == awal && it.sampai == akhir
            }
        ) {
            return state
        }
        val target = Target(
            id = "t${today.toEpochDay()}-$surah-$awal-$akhir-" +
                state.targets.size,
            surah = surah, dari = awal, sampai = akhir,
            dibuatEpochDay = today.toEpochDay()
        )
        val ayatBaru = state.ayat.toMutableMap()
        for ((s, a) in target.ayatList()) {
            if ((s to a) !in ayatBaru) {
                ayatBaru[s to a] = Ayat(
                    surah = s, ayah = a, tahap = 0,
                    jatuhTempoEpochDay = today.toEpochDay(),
                    terakhirEpochDay = null, penilaianTerakhir = null
                )
            }
        }
        return state.copy(
            targets = state.targets + target, ayat = ayatBaru
        )
    }

    /**
     * Hapus satu target. Ayat yang masih dipakai target lain tetap
     * ada; ayat yang tidak lagi masuk target mana pun ikut dihapus
     * agar daftar murajaah tidak berisi ayat yatim.
     */
    fun hapusTarget(state: State, targetId: String): State {
        val sisa = state.targets.filter { it.id != targetId }
        if (sisa.size == state.targets.size) return state
        val masihDipakai = sisa.flatMap { it.ayatList() }.toSet()
        return state.copy(
            targets = sisa,
            ayat = state.ayat.filterKeys { it in masihDipakai }
        )
    }

    /** Jeda hari untuk penilaian pada tahap sekarang. */
    fun jedaHari(tahap: Int, penilaian: Penilaian): Int = when (penilaian) {
        Penilaian.LANCAR ->
            INTERVAL_LANCAR[tahap.coerceIn(0, INTERVAL_LANCAR.lastIndex)]
        Penilaian.RAGU -> 1
        Penilaian.ULANG -> 0
    }

    /**
     * Nilai satu ayat dan jadwalkan murajaah berikutnya. Hari ini
     * dicatat sebagai hari latihan (untuk runtunan/streak).
     */
    fun nilai(
        state: State, surah: Int, ayah: Int,
        penilaian: Penilaian, today: LocalDate
    ): State {
        if (!validAyat(surah, ayah)) return state
        val lama = state.ayat[surah to ayah] ?: Ayat(
            surah, ayah, 0, today.toEpochDay(), null, null
        )
        val tahapBaru = when (penilaian) {
            Penilaian.LANCAR ->
                (lama.tahap + 1).coerceAtMost(INTERVAL_LANCAR.size)
            Penilaian.RAGU -> (lama.tahap - 1).coerceAtLeast(0)
            Penilaian.ULANG -> 0
        }
        val baru = lama.copy(
            tahap = tahapBaru,
            jatuhTempoEpochDay =
                today.toEpochDay() + jedaHari(lama.tahap, penilaian),
            terakhirEpochDay = today.toEpochDay(),
            penilaianTerakhir = penilaian
        )
        return state.copy(
            ayat = state.ayat + ((surah to ayah) to baru),
            hariLatihan = state.hariLatihan + today.toEpochDay()
        )
    }

    /** Ayat yang jatuh tempo murajaah hari ini (termasuk yang lewat). */
    fun murajaahHariIni(state: State, today: LocalDate): List<Ayat> =
        state.ayat.values
            .filter { it.jatuhTempoEpochDay <= today.toEpochDay() }
            .sortedWith(compareBy({ it.surah }, { it.ayah }))

    /** Jatuh tempo terdekat sesudah hari ini, atau null. */
    fun jatuhTempoBerikutnya(state: State, today: LocalDate): LocalDate? =
        state.ayat.values
            .map { it.jatuhTempoEpochDay }
            .filter { it > today.toEpochDay() }
            .minOrNull()?.let { LocalDate.ofEpochDay(it) }

    data class KemajuanSurah(
        val surah: Int,
        val totalAyat: Int,
        val lancar: Int,
        val sudahDinilai: Int
    ) {
        val persenLancar: Int
            get() = if (totalAyat == 0) 0 else lancar * 100 / totalAyat
    }

    /** Kemajuan per surah dari seluruh target (ayat unik). */
    fun kemajuanPerSurah(state: State): List<KemajuanSurah> =
        state.ayat.values.groupBy { it.surah }
            .toSortedMap()
            .map { (surah, list) ->
                KemajuanSurah(
                    surah = surah,
                    totalAyat = list.size,
                    lancar = list.count {
                        it.penilaianTerakhir == Penilaian.LANCAR
                    },
                    sudahDinilai = list.count {
                        it.penilaianTerakhir != null
                    }
                )
            }

    fun kemajuanTarget(state: State, target: Target): KemajuanSurah {
        val list = target.ayatList().mapNotNull { state.ayat[it] }
        return KemajuanSurah(
            surah = target.surah,
            totalAyat = target.jumlahAyat,
            lancar = list.count {
                it.penilaianTerakhir == Penilaian.LANCAR
            },
            sudahDinilai = list.count { it.penilaianTerakhir != null }
        )
    }

    /**
     * Runtunan hari latihan berturut-turut. Bila hari ini belum
     * latihan, runtunan yang berakhir kemarin tetap dihitung agar
     * pengguna tidak merasa runtunannya hilang sebelum hari berganti.
     */
    fun runtunanHari(state: State, today: LocalDate): Int {
        var hari = today.toEpochDay()
        if (hari !in state.hariLatihan) hari -= 1
        var runtunan = 0
        while (hari in state.hariLatihan) {
            runtunan++
            hari--
        }
        return runtunan
    }

    /**
     * Petunjuk kata awal ayat: hanya kata pertama yang ditampilkan,
     * sisanya disembunyikan dari tampilan. Ayat utuh tetap sama dan
     * tampil penuh pada mode Tampil; teks mushaf tidak diubah.
     */
    fun petunjukKataAwal(arabic: String): String {
        val kataAwal = arabic.trim().substringBefore(' ')
        return if (kataAwal.isEmpty()) "" else "$kataAwal …"
    }

    /** Label bahasa awam kapan murajaah berikutnya. */
    fun labelJatuhTempo(
        jatuhTempoEpochDay: Long, today: LocalDate
    ): String = when (jatuhTempoEpochDay - today.toEpochDay()) {
        0L -> "diulang lagi hari ini"
        1L -> "murajaah lagi besok"
        else -> "murajaah lagi " +
            "${jatuhTempoEpochDay - today.toEpochDay()} hari lagi"
    }

    fun labelJamPengingat(menit: Int): String {
        val m = menit.coerceIn(0, 23 * 60 + 59)
        return "%02d.%02d".format(m / 60, m % 60)
    }

    /**
     * Waktu pengingat harian berikutnya (epoch millis) pada jam
     * pilihan pengguna; selalu sesudah [nowMillis] dan paling lama
     * 24 jam lagi.
     */
    fun pengingatBerikutnyaMillis(
        nowMillis: Long, menit: Int, zone: ZoneId = ZoneId.systemDefault()
    ): Long {
        val m = menit.coerceIn(0, 23 * 60 + 59)
        val sekarang = Instant.ofEpochMilli(nowMillis).atZone(zone)
        var calon = sekarang.toLocalDate()
            .atTime(m / 60, m % 60).atZone(zone)
        if (!calon.isAfter(sekarang)) calon = calon.plusDays(1)
        return calon.toInstant().toEpochMilli()
    }

    /** Teks pengingat menyemangati, tidak menghakimi. */
    fun teksPengingat(jumlahHariIni: Int): Pair<String, String> =
        if (jumlahHariIni > 0) {
            "Waktunya murajaah pelan-pelan" to
                "Ada $jumlahHariIni ayat menunggu diulang hari ini. " +
                "Sedikit saja cukup, yang penting istiqamah."
        } else {
            "Murajaah sebentar, yuk" to
                "Buka hafalanmu dan ulangi beberapa ayat. " +
                "Pelan-pelan saja, semampumu."
        }

    // ------------------------------------------------------------------
    // Serialisasi lokal (ikut cadangan lewat SharedPreferences)
    // ------------------------------------------------------------------

    fun encode(state: State): String {
        val sb = StringBuilder("v1")
        for (t in state.targets) {
            sb.append("\nT|${t.id}|${t.surah}|${t.dari}|${t.sampai}|")
                .append(t.dibuatEpochDay)
        }
        for (a in state.ayat.values
            .sortedWith(compareBy({ it.surah }, { it.ayah }))) {
            sb.append("\nA|${a.surah}|${a.ayah}|${a.tahap}|")
                .append("${a.jatuhTempoEpochDay}|")
                .append("${a.terakhirEpochDay ?: -1}|")
                .append(a.penilaianTerakhir?.id ?: "-")
        }
        for (hari in state.hariLatihan.sorted()) {
            sb.append("\nH|$hari")
        }
        sb.append("\nR|${if (state.pengingatAktif) 1 else 0}|")
            .append(state.menitPengingat)
        return sb.toString()
    }

    /** Baca data tersimpan; baris rusak diabaikan, tidak melempar. */
    fun decode(raw: String?): State {
        if (raw.isNullOrBlank()) return kosong()
        var targets = listOf<Target>()
        val ayat = mutableMapOf<Pair<Int, Int>, Ayat>()
        val hari = mutableSetOf<Long>()
        var pengingatAktif = false
        var menitPengingat = MENIT_PENGINGAT_BAWAAN
        for (baris in raw.lineSequence()) {
            val bagian = baris.trim().split("|")
            try {
                when (bagian.firstOrNull()) {
                    "T" -> {
                        val surah = bagian[2].toInt()
                        val dari = bagian[3].toInt()
                        val sampai = bagian[4].toInt()
                        if (validAyat(surah, dari) &&
                            validAyat(surah, sampai) && dari <= sampai &&
                            bagian[1].isNotBlank()
                        ) {
                            targets = targets + Target(
                                bagian[1], surah, dari, sampai,
                                bagian[5].toLong()
                            )
                        }
                    }
                    "A" -> {
                        val surah = bagian[1].toInt()
                        val ayah = bagian[2].toInt()
                        if (validAyat(surah, ayah)) {
                            val terakhir = bagian[5].toLong()
                            ayat[surah to ayah] = Ayat(
                                surah = surah, ayah = ayah,
                                tahap = bagian[3].toInt()
                                    .coerceIn(0, INTERVAL_LANCAR.size),
                                jatuhTempoEpochDay = bagian[4].toLong(),
                                terakhirEpochDay =
                                    if (terakhir < 0) null else terakhir,
                                penilaianTerakhir =
                                    Penilaian.parse(bagian[6])
                            )
                        }
                    }
                    "H" -> hari += bagian[1].toLong()
                    "R" -> {
                        pengingatAktif = bagian[1] == "1"
                        menitPengingat = bagian[2].toInt()
                            .coerceIn(0, 23 * 60 + 59)
                    }
                }
            } catch (_: Exception) {
                // Baris rusak dilewati; data lain tetap terbaca.
            }
        }
        // Ayat tanpa target (mis. target terhapus di cadangan lama)
        // tidak ditampilkan agar daftar murajaah tetap bersih.
        val dipakai = targets.flatMap { it.ayatList() }.toSet()
        return State(
            targets = targets,
            ayat = ayat.filterKeys { it in dipakai },
            hariLatihan = hari,
            pengingatAktif = pengingatAktif,
            menitPengingat = menitPengingat
        )
    }
}
