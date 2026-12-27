package id.qiblatku.wear

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Calendar
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Layar utama Qiblatku Jam (Wear OS).
 *
 * Framework Android murni: satu Activity biasa, tampilan dibangun
 * dengan kode (tanpa AndroidX / pustaka Wearable, yang tidak tersedia
 * offline di mesin pengembangan ini). Activity biasa seperti ini
 * berjalan di Wear OS; yang tidak bisa dilakukan tanpa pustaka
 * Wearable adalah menerima data dari HP (Wearable Data Layer) dan
 * memakai komponen khas jam seperti Tile atau watch face.
 *
 * Karena itu jadwal dihitung langsung di jam memakai lokasi contoh
 * (lihat PrayerCalc.CONTOH_NAMA) dan belum tersinkron dengan HP.
 * Keterbatasan ini dinyatakan juga di layar dan di wear/README.md.
 *
 * Tema gelap (latar hitam) hemat baterai untuk layar OLED jam, teks
 * besar, dan isi diberi bantalan tepi yang lebar supaya tidak
 * terpotong di layar bundar. Layar diperbarui tiap menit.
 */
class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var tanggalView: TextView
    private lateinit var berikutNamaView: TextView
    private lateinit var berikutJamView: TextView
    private lateinit var sisaView: TextView
    private lateinit var kiblatView: TextView
    private val barisSholat = mutableListOf<LinearLayout>()
    private val namaSholatViews = mutableListOf<TextView>()
    private val jamSholatViews = mutableListOf<TextView>()

    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            // Bangun lagi tepat setelah pergantian menit berikutnya.
            val now = System.currentTimeMillis()
            val delay = 60_000L - (now % 60_000L) + 500L
            handler.postDelayed(this, delay)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildLayout())
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    // -- Tampilan -----------------------------------------------------------

    private fun buildLayout(): View {
        val metrics = resources.displayMetrics
        val sisi = min(metrics.widthPixels, metrics.heightPixels)
        // Bantalan tepi besar: aman untuk layar bundar maupun persegi.
        val padSamping = (sisi * 0.14f).toInt()
        val padAtasBawah = (sisi * 0.10f).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(WARNA_LATAR)
            setPadding(padSamping, padAtasBawah, padSamping, padAtasBawah)
        }

        root.addView(label("QIBLATKU JAM", 13f, WARNA_REDUP, bold = true).apply {
            letterSpacing = 0.12f
        })
        tanggalView = label("", 14f, WARNA_REDUP)
        root.addView(tanggalView)

        root.addView(jarak(14))
        root.addView(label("Sholat berikutnya", 15f, WARNA_TEAL))
        berikutNamaView = label("", 32f, WARNA_EMAS, bold = true)
        root.addView(berikutNamaView)
        berikutJamView = label("", 46f, WARNA_TEKS, bold = true)
        root.addView(berikutJamView)
        sisaView = label("", 18f, WARNA_TEAL)
        root.addView(sisaView)

        root.addView(jarak(14))
        root.addView(pembatas())
        root.addView(jarak(8))

        for (nama in PrayerCalc.NAMA_SHOLAT) {
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(5), dp(10), dp(5))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            val namaView = TextView(this).apply {
                text = nama
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(WARNA_TEKS)
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            val jamView = TextView(this).apply {
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(WARNA_TEKS)
                gravity = Gravity.END
            }
            baris.addView(namaView)
            baris.addView(jamView)
            barisSholat.add(baris)
            namaSholatViews.add(namaView)
            jamSholatViews.add(jamView)
            root.addView(baris)
        }

        root.addView(jarak(8))
        root.addView(pembatas())
        root.addView(jarak(12))

        root.addView(label("Arah kiblat", 15f, WARNA_TEAL))
        kiblatView = label("", 24f, WARNA_TEKS, bold = true)
        root.addView(kiblatView)

        root.addView(jarak(14))
        root.addView(
            label(
                "Lokasi contoh: ${PrayerCalc.CONTOH_NAMA}\n" +
                    "Belum terhubung ke HP",
                12.5f, WARNA_REDUP
            )
        )

        return ScrollView(this).apply {
            setBackgroundColor(WARNA_LATAR)
            isFillViewport = true
            addView(root)
        }
    }

    private fun label(
        text: String, ukuranSp: Float, warna: Int, bold: Boolean = false
    ): TextView = TextView(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, ukuranSp)
        setTextColor(warna)
        gravity = Gravity.CENTER
        if (bold) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun jarak(dpTinggi: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(dpTinggi)
        )
    }

    private fun pembatas(): View = View(this).apply {
        setBackgroundColor(WARNA_PEMBATAS)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).roundToInt()

    // -- Isi ----------------------------------------------------------------

    private fun refresh() {
        val now = Calendar.getInstance()
        val tzHours = now.timeZone.getOffset(now.timeInMillis) / 3_600_000.0

        val hariIni = PrayerCalc.fivePrayerTimes(
            now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH),
            PrayerCalc.CONTOH_LAT, PrayerCalc.CONTOH_LNG, tzHours
        )
        val besok = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val subuhBesok = PrayerCalc.fivePrayerTimes(
            besok.get(Calendar.YEAR), besok.get(Calendar.MONTH) + 1,
            besok.get(Calendar.DAY_OF_MONTH),
            PrayerCalc.CONTOH_LAT, PrayerCalc.CONTOH_LNG, tzHours
        )[0]

        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val (indeksBerikut, sisaMenit) =
            PrayerCalc.nextPrayer(hariIni, subuhBesok, nowMinutes)
        val jamBerikut = if (indeksBerikut == 0 && hariIni[0] < nowMinutes) {
            subuhBesok
        } else {
            hariIni[indeksBerikut]
        }

        tanggalView.text = formatTanggal(now)
        berikutNamaView.text = PrayerCalc.NAMA_SHOLAT[indeksBerikut]
        berikutJamView.text = PrayerCalc.formatJam(jamBerikut)
        sisaView.text = PrayerCalc.formatSisa(sisaMenit)

        for (i in hariIni.indices) {
            jamSholatViews[i].text = PrayerCalc.formatJam(hariIni[i])
            // Sorot hanya bila sholat berikutnya masih hari ini; bila
            // berikutnya Subuh besok, baris Subuh hari ini sudah lewat.
            val aktif = i == indeksBerikut && hariIni[i] >= nowMinutes
            val warna = if (aktif) WARNA_EMAS else WARNA_TEKS
            namaSholatViews[i].setTextColor(warna)
            jamSholatViews[i].setTextColor(warna)
            val tebal = if (aktif) Typeface.BOLD else Typeface.NORMAL
            namaSholatViews[i].typeface = Typeface.create(Typeface.DEFAULT, tebal)
            jamSholatViews[i].typeface = Typeface.create(Typeface.DEFAULT, tebal)
            barisSholat[i].background = if (aktif) {
                GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(WARNA_SOROT)
                }
            } else {
                null
            }
        }

        val bearing = PrayerCalc.qiblaBearing(
            PrayerCalc.CONTOH_LAT, PrayerCalc.CONTOH_LNG
        )
        kiblatView.text = "${bearing.roundToInt()}° dari utara\n" +
            "(${PrayerCalc.arahMataAngin(bearing)})"
    }

    private fun formatTanggal(cal: Calendar): String {
        val hari = arrayOf(
            "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
        )
        val bulan = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        return "${hari[cal.get(Calendar.DAY_OF_WEEK) - 1]}, " +
            "${cal.get(Calendar.DAY_OF_MONTH)} " +
            "${bulan[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
    }

    private companion object {
        // Latar hitam pekat: hemat baterai di layar OLED jam.
        val WARNA_LATAR: Int = Color.parseColor("#000000")
        val WARNA_TEKS: Int = Color.parseColor("#F5EFE0")
        val WARNA_REDUP: Int = Color.parseColor("#B8AE97")
        val WARNA_EMAS: Int = Color.parseColor("#E8C476")
        val WARNA_TEAL: Int = Color.parseColor("#4FC3CF")
        val WARNA_SOROT: Int = Color.parseColor("#14333A")
        val WARNA_PEMBATAS: Int = Color.parseColor("#2A2A2A")
    }
}
