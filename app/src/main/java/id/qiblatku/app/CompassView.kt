package id.qiblatku.app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Dial kompas Qiblatku.
 * - Lingkaran dial berputar mengikuti arah hadap perangkat (heading).
 * - Panah emas menunjukkan arah kiblat relatif terhadap perangkat.
 * - Penanda segitiga di atas = arah hadap perangkat saat ini.
 */
class CompassView(context: Context) : View(context) {

    /** Arah hadap perangkat, derajat dari utara (0..360). */
    var heading: Float = 0f
        set(value) {
            val target = ((value % 360f) + 360f) % 360f
            if (field == target) return
            field = target
            if (!smoothMotion) {
                displayedHeading = target
                headingAnimator?.cancel()
                invalidate()
                return
            }
            // Jarum bergerak mulus ke arah baru lewat jalur sudut
            // terpendek (menangani loncatan 359 ke 0).
            val from = displayedHeading
            val delta = angleDiff(target, from)
            headingAnimator?.cancel()
            headingAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 180L
                addUpdateListener { anim ->
                    val t = anim.animatedValue as Float
                    displayedHeading =
                        ((from + delta * t) % 360f + 360f) % 360f
                    invalidate()
                }
                start()
            }
        }

    /** Animasi halus menyala (v2.7.3); mati berarti jarum langsung. */
    var smoothMotion: Boolean = true
        set(value) {
            field = value
            if (!value) {
                headingAnimator?.cancel()
                glowAnimator?.cancel()
                glow = 0f
                displayedHeading = heading
                invalidate()
            }
        }

    private var displayedHeading: Float = 0f
    private var headingAnimator: ValueAnimator? = null
    private var glowAnimator: ValueAnimator? = null
    private var glow: Float = 0f

    /** Bearing kiblat, derajat dari utara (0..360). */
    var qiblaBearing: Float = 295f
        set(value) {
            field = value
            invalidate()
        }

    /** Tema gelap aplikasi (v0.5); diatur MainActivity. */
    var darkTheme: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = min(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec).takeIf { it > 0 } ?: MeasureSpec.getSize(widthMeasureSpec)
        )
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(cx, cy) - 8f
        val density = resources.displayMetrics.density

        val diff = angleDiff(qiblaBearing, displayedHeading)
        val aligned = kotlin.math.abs(diff) <= 5f

        // Latar dial
        paint.style = Paint.Style.FILL
        paint.color = if (darkTheme) Color.parseColor("#242019") else Color.WHITE
        canvas.drawCircle(cx, cy, radius, paint)

        // Cincin luar (hijau saat sudah menghadap kiblat)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f * density
        paint.color = if (aligned) Color.parseColor(if (darkTheme) "#3FB96F" else "#1F7A44")
            else Color.parseColor(if (darkTheme) "#2FA8B5" else "#0B6B74")
        canvas.drawCircle(cx, cy, radius - 3f * density, paint)

        // Cahaya lembut berdenyut saat tepat menghadap kiblat.
        updateGlow(aligned)
        if (aligned && glow > 0f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = (10f + 6f * glow) * density
            paint.color = Color.argb(
                (70 + 90 * glow).toInt(), 63, 185, 111
            )
            canvas.drawCircle(cx, cy, radius - 8f * density, paint)
        }

        // Garis penanda tiap 15 derajat, berputar mengikuti heading
        paint.strokeWidth = 2f * density
        for (deg in 0 until 360 step 15) {
            val a = Math.toRadians((deg - displayedHeading - 90).toDouble())
            val major = deg % 90 == 0
            val r1 = radius - (if (major) 26f else 18f) * density
            val r2 = radius - 10f * density
            paint.color = if (major) Color.parseColor(if (darkTheme) "#2FA8B5" else "#0B6B74")
                else Color.parseColor(if (darkTheme) "#A79B86" else "#9A8F7A")
            canvas.drawLine(
                cx + (r1 * cos(a)).toFloat(), cy + (r1 * sin(a)).toFloat(),
                cx + (r2 * cos(a)).toFloat(), cy + (r2 * sin(a)).toFloat(), paint
            )
        }

        // Huruf mata angin
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = true
        val cardinals = listOf("U" to 0f, "T" to 90f, "S" to 180f, "B" to 270f)
        for ((label, deg) in cardinals) {
            val a = Math.toRadians((deg - displayedHeading - 90).toDouble())
            val r = radius - 44f * density
            paint.textSize = 20f * density
            paint.color = if (label == "U") Color.parseColor(if (darkTheme) "#F19A9A" else "#B3261E") else Color.parseColor(if (darkTheme) "#D8CFBC" else "#5A5346")
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat() + 7f * density
            canvas.drawText(label, x, y, paint)
        }

        // Panah kiblat
        val qa = Math.toRadians((qiblaBearing - displayedHeading - 90).toDouble())
        val tipR = radius - 64f * density
        val tipX = cx + (tipR * cos(qa)).toFloat()
        val tipY = cy + (tipR * sin(qa)).toFloat()
        val tailR = radius * 0.28f
        val tailX = cx - (tailR * cos(qa)).toFloat()
        val tailY = cy - (tailR * sin(qa)).toFloat()
        paint.strokeWidth = 7f * density
        paint.strokeCap = Paint.Cap.ROUND
        paint.style = Paint.Style.STROKE
        if (aligned && glow > 0f) {
            paint.strokeWidth = (13f + 5f * glow) * density
            paint.color = Color.argb(
                (60 + 80 * glow).toInt(), 242, 179, 61
            )
            canvas.drawLine(tailX, tailY, tipX, tipY, paint)
            paint.strokeWidth = 7f * density
        }
        paint.color = Color.parseColor("#F2B33D")
        canvas.drawLine(tailX, tailY, tipX, tipY, paint)

        // Kepala panah
        val headLen = 22f * density
        val spread = Math.toRadians(150.0)
        val path = Path()
        path.moveTo(tipX, tipY)
        path.lineTo(
            tipX + (headLen * cos(qa + spread)).toFloat(),
            tipY + (headLen * sin(qa + spread)).toFloat()
        )
        path.lineTo(
            tipX + (headLen * cos(qa - spread)).toFloat(),
            tipY + (headLen * sin(qa - spread)).toFloat()
        )
        path.close()
        paint.style = Paint.Style.FILL
        canvas.drawPath(path, paint)

        // Penanda Ka'bah di ujung panah: kubus hitam berpita emas
        // (digambar vektor, bukan emoji).
        val kaabaR = radius - 92f * density
        val kx = cx + (kaabaR * cos(qa)).toFloat()
        val ky = cy + (kaabaR * sin(qa)).toFloat()
        val half = 13f * density
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#26221C")
        canvas.drawRoundRect(
            RectF(kx - half, ky - half, kx + half, ky + half),
            4f * density, 4f * density, paint
        )
        paint.color = Color.parseColor("#F2B33D")
        canvas.drawRect(
            kx - half, ky - half * 0.55f, kx + half, ky - half * 0.1f, paint
        )
        paint.color = Color.parseColor("#8A6D2F")
        canvas.drawRect(
            kx + half * 0.25f, ky + half * 0.15f, kx + half * 0.7f, ky + half, paint
        )
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * density
        paint.color = Color.parseColor("#F2B33D")
        canvas.drawRoundRect(
            RectF(kx - half, ky - half, kx + half, ky + half),
            4f * density, 4f * density, paint
        )
        paint.style = Paint.Style.FILL

        // Titik tengah
        paint.color = Color.parseColor(if (darkTheme) "#2FA8B5" else "#0B6B74")
        canvas.drawCircle(cx, cy, 9f * density, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, 4f * density, paint)

        // Penanda arah hadap perangkat (segitiga tetap di atas)
        val marker = Path()
        marker.moveTo(cx, 2f * density)
        marker.lineTo(cx - 11f * density, 22f * density)
        marker.lineTo(cx + 11f * density, 22f * density)
        marker.close()
        paint.color = if (aligned) Color.parseColor(if (darkTheme) "#3FB96F" else "#1F7A44")
            else Color.parseColor(if (darkTheme) "#E56060" else "#B3261E")
        canvas.drawPath(marker, paint)
    }

    private fun updateGlow(aligned: Boolean) {
        if (!smoothMotion) return
        if (aligned && glowAnimator?.isRunning != true) {
            glowAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 900L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                addUpdateListener { anim ->
                    glow = anim.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else if (!aligned && glowAnimator?.isRunning == true) {
            glowAnimator?.cancel()
            glowAnimator = null
            glow = 0f
        }
    }

    override fun onDetachedFromWindow() {
        headingAnimator?.cancel()
        glowAnimator?.cancel()
        glowAnimator = null
        super.onDetachedFromWindow()
    }

    companion object {
        /** Selisih sudut terkecil a-b dalam rentang -180..180. */
        fun angleDiff(a: Float, b: Float): Float {
            var d = (a - b) % 360f
            if (d > 180f) d -= 360f
            if (d < -180f) d += 360f
            return d
        }
    }
}
