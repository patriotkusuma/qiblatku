package id.qiblatku.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.view.View
import java.util.Calendar

/**
 * Lapisan langit bergerak pelan di atas ilustrasi kartu Beranda
 * (v2.7.3): awan berjalan sangat pelan dan matahari/bulan berada
 * pada posisi mengikuti jam setempat.
 *
 * Ringan untuk HP kelas POCO M3: hanya beberapa elips dan satu
 * lingkaran, digambar ulang paling cepat tiap 90 ms, dan berhenti
 * sendiri saat lepas dari layar atau animasi dimatikan. Lapisan ini
 * tidak menerima sentuhan dan tidak menutupi teks (dipasang di
 * bawah scrim dan konten kartu).
 */
class SkyMotionView(context: Context) : View(context) {

    /** Periode ilustrasi: pagi, siang, sore, malam, atau ramadan. */
    var period: String = "siang"
        set(value) {
            field = value
            invalidate()
        }

    /** Animasi halus menyala (pengaturan + hemat baterai). */
    var motionEnabled: Boolean = true
        set(value) {
            field = value
            if (value) startTicker() else removeCallbacks(ticker)
            invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val startedAt = SystemClock.uptimeMillis()
    private var tickerRunning = false

    private val ticker = object : Runnable {
        override fun run() {
            if (!motionEnabled || !isAttachedToWindow) {
                tickerRunning = false
                return
            }
            invalidate()
            postDelayed(this, FRAME_MS)
        }
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (motionEnabled) startTicker()
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(ticker)
        tickerRunning = false
        super.onDetachedFromWindow()
    }

    private fun startTicker() {
        if (tickerRunning || !isAttachedToWindow) return
        tickerRunning = true
        postDelayed(ticker, FRAME_MS)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val density = resources.displayMetrics.density
        val night = period == "malam" || period == "ramadan"
        val now = Calendar.getInstance()
        val minutes = now.get(Calendar.HOUR_OF_DAY) * 60 +
            now.get(Calendar.MINUTE)
        val fraction = AnimationLogic.skyBodyFraction(minutes)
        val heightFrac = AnimationLogic.skyBodyHeight(fraction)

        // Matahari atau bulan kecil di langit kiri-atas kartu,
        // jauh dari masjid di kanan-bawah ilustrasi.
        val bodyX = width * (0.10f + 0.52f * fraction)
        val bodyY = height * (0.34f - 0.20f * heightFrac)
        val bodyR = 13f * density
        if (night) {
            // Bulan sabit: lingkaran pucat ditimpa lingkaran
            // sewarna langit malam yang tembus pandang.
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(225, 250, 240, 205)
            canvas.drawCircle(bodyX, bodyY, bodyR, paint)
            paint.color = Color.argb(150, 24, 42, 84)
            canvas.drawCircle(
                bodyX + bodyR * 0.45f, bodyY - bodyR * 0.30f,
                bodyR * 0.85f, paint
            )
        } else {
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(70, 255, 214, 110)
            canvas.drawCircle(bodyX, bodyY, bodyR * 1.9f, paint)
            paint.color = Color.argb(235, 255, 205, 84)
            canvas.drawCircle(bodyX, bodyY, bodyR, paint)
        }

        // Awan: tiga gumpalan elips tembus pandang berjalan pelan
        // dari kiri ke kanan lalu berputar lagi.
        val elapsed = SystemClock.uptimeMillis() - startedAt
        val offset = if (motionEnabled) {
            AnimationLogic.cloudOffsetFraction(elapsed)
        } else {
            0.25f
        }
        val cloudColor = if (night) {
            Color.argb(52, 220, 232, 255)
        } else {
            Color.argb(88, 255, 255, 255)
        }
        paint.color = cloudColor
        val clouds = listOf(
            Triple(0.05f, 0.16f, 1.0f),
            Triple(0.42f, 0.30f, 0.72f),
            Triple(0.74f, 0.12f, 0.86f)
        )
        for ((baseX, baseY, scale) in clouds) {
            val travel = (baseX + offset) % 1.25f - 0.12f
            val cx = width * travel
            val cy = height * baseY
            val w = 58f * density * scale
            val h = 15f * density * scale
            canvas.drawOval(cx - w, cy - h, cx + w, cy + h, paint)
            canvas.drawOval(
                cx - w * 0.55f, cy - h * 1.7f,
                cx + w * 0.35f, cy + h * 0.6f, paint
            )
            canvas.drawOval(
                cx + w * 0.05f, cy - h * 1.35f,
                cx + w * 0.85f, cy + h * 0.7f, paint
            )
        }
    }

    companion object {
        private const val FRAME_MS = 90L
    }
}
