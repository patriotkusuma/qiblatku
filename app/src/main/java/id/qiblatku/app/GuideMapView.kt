package id.qiblatku.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Peta ilustrasi Qiblatku (v2.3.0): jalan digambar sendiri di
 * canvas dari geometri OpenStreetMap, tanpa ubin peta. Senada
 * identitas Qiblatku (krem, teal, emas), bisa digeser dan dicubit
 * untuk zoom, ada kompas utara, skala jarak, dan atribusi
 * OpenStreetMap yang selalu terlihat.
 */
class GuideMapView(context: Context) : View(context) {

    /** Warna peta mengikuti tema terang/gelap aplikasi. */
    data class Palette(
        val background: Int,
        val park: Int,
        val water: Int,
        val roadCasing: Int,
        val road: Int,
        val roadMajor: Int,
        val route: Int,
        val routeCasing: Int,
        val routePassed: Int,
        val userDot: Int,
        val destPin: Int,
        val gold: Int,
        val ink: Int,
        val muted: Int,
        val labelHalo: Int
    )

    var palette: Palette? = null
    var roads: List<RouteLogic.RoadWay> = emptyList()
    var route: RouteLogic.Route? = null
    var userPoint: RouteLogic.GeoPoint? = null
    var destPoint: RouteLogic.GeoPoint? = null
    var destLabel: String = ""
    var headingDeg: Float? = null
    /** Titik rute terdekat; bagian sebelum titik ini dianggap lewat. */
    var snappedPoint: RouteLogic.GeoPoint? = null
    var alongM: Double = 0.0
    /** Benar bila hanya arah lurus (rute jalan gagal diambil). */
    var fallbackStraight: Boolean = false
    var followUser: Boolean = false
    var northLabel: String = "U"
    var onUserPanned: (() -> Unit)? = null

    private var center: RouteLogic.GeoPoint? = null
    private var metersPerPixel: Double = 4.0
    private var fitted = false

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density: Float = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                metersPerPixel = (metersPerPixel / detector.scaleFactor)
                    .coerceIn(0.6, 60.0)
                invalidate()
                return true
            }
        }
    )
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var dragging = false

    /** Pusatkan peta agar pengguna, rute, dan tujuan terlihat. */
    fun fitToContent() {
        fitted = false
        followUser = false
        invalidate()
    }

    /** Ikuti posisi pengguna dengan zoom jalan yang nyaman. */
    fun follow(zoomMetersPerPixel: Double) {
        followUser = true
        metersPerPixel = zoomMetersPerPixel
        userPoint?.let { center = it }
        fitted = true
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
                dragging = true
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragging && event.pointerCount == 1 &&
                    !scaleDetector.isInProgress
                ) {
                    val dx = event.x - lastTouchX
                    val dy = event.y - lastTouchY
                    if (abs(dx) + abs(dy) > dp(2f)) {
                        val c = center ?: return true
                        center = RouteLogic.fromLocalMeters(
                            -dx * metersPerPixel, dy * metersPerPixel, c
                        )
                        if (followUser) {
                            followUser = false
                            onUserPanned?.invoke()
                        }
                        invalidate()
                    }
                    lastTouchX = event.x
                    lastTouchY = event.y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun ensureFitted() {
        if (fitted || width == 0 || height == 0) return
        val points = mutableListOf<RouteLogic.GeoPoint>()
        userPoint?.let { points.add(it) }
        destPoint?.let { points.add(it) }
        route?.points?.let { points.addAll(it) }
        if (points.isEmpty()) return
        val midLat = points.map { it.lat }.average()
        val midLng = points.map { it.lng }.average()
        val origin = RouteLogic.GeoPoint(midLat, midLng)
        var maxEast = 60.0
        var maxNorth = 60.0
        for (point in points) {
            val (east, north) = RouteLogic.toLocalMeters(point, origin)
            maxEast = max(maxEast, abs(east))
            maxNorth = max(maxNorth, abs(north))
        }
        val usableW = max(80.0, width - dp(56f).toDouble())
        val usableH = max(80.0, height - dp(56f).toDouble())
        metersPerPixel = max(
            (maxEast * 2.0) / usableW, (maxNorth * 2.0) / usableH
        ).coerceIn(0.8, 60.0)
        center = origin
        fitted = true
    }

    private fun toScreen(point: RouteLogic.GeoPoint): Pair<Float, Float> {
        val c = center ?: point
        val (east, north) = RouteLogic.toLocalMeters(point, c)
        return (width / 2f + (east / metersPerPixel).toFloat()) to
            (height / 2f - (north / metersPerPixel).toFloat())
    }

    private fun pathOf(points: List<RouteLogic.GeoPoint>): Path {
        val path = Path()
        points.forEachIndexed { index, point ->
            val (x, y) = toScreen(point)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        return path
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val colors = palette ?: return
        ensureFitted()
        if (followUser) {
            userPoint?.let { center = it }
        }
        val clip = Path().apply {
            addRoundRect(
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                dp(22f), dp(22f), Path.Direction.CW
            )
        }
        canvas.save()
        canvas.clipPath(clip)
        paint.style = Paint.Style.FILL
        paint.color = colors.background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        drawAreasAndRoads(canvas, colors)
        drawRoute(canvas, colors)
        drawRoadLabels(canvas, colors)
        destPoint?.let { drawDestination(canvas, colors, it) }
        userPoint?.let { drawUser(canvas, colors, it) }
        drawCompass(canvas, colors)
        drawScaleBar(canvas, colors)
        drawAttribution(canvas, colors)
        canvas.restore()
    }

    private fun drawAreasAndRoads(canvas: Canvas, colors: Palette) {
        // Taman dan sungai sebagai bidang lembut.
        for (way in roads) {
            if (way.kind == RouteLogic.AreaKind.ROAD) continue
            paint.style = Paint.Style.FILL
            paint.color = if (way.kind == RouteLogic.AreaKind.WATER) {
                colors.water
            } else {
                colors.park
            }
            val path = pathOf(way.points)
            path.close()
            canvas.drawPath(path, paint)
        }
        // Jalan: lapisan tepi dulu, lalu isi, jalan besar lebih lebar.
        val roadWays = roads.filter { it.kind == RouteLogic.AreaKind.ROAD }
        for (pass in 0..1) {
            for (way in roadWays) {
                val baseWidth = dp(3.2f) * way.widthFactor
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeJoin = Paint.Join.ROUND
                if (pass == 0) {
                    paint.color = colors.roadCasing
                    paint.strokeWidth = baseWidth + dp(1.6f)
                } else {
                    paint.color = if (way.isMajor) {
                        colors.roadMajor
                    } else {
                        colors.road
                    }
                    paint.strokeWidth = baseWidth
                }
                canvas.drawPath(pathOf(way.points), paint)
            }
        }
    }

    private fun drawRoute(canvas: Canvas, colors: Palette) {
        val user = userPoint
        val dest = destPoint
        if (fallbackStraight || route == null) {
            if (user != null && dest != null) {
                val (ux, uy) = toScreen(user)
                val (dx, dy) = toScreen(dest)
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.color = colors.route
                paint.strokeWidth = dp(4f)
                paint.pathEffect = DashPathEffect(
                    floatArrayOf(dp(10f), dp(8f)), 0f
                )
                canvas.drawLine(ux, uy, dx, dy, paint)
                paint.pathEffect = null
                drawArrowHead(canvas, colors, ux, uy, dx, dy)
            }
            return
        }
        val currentRoute = route ?: return
        // Seluruh rute: tepi emas lalu garis teal tebal.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = colors.routeCasing
        paint.strokeWidth = dp(9f)
        canvas.drawPath(pathOf(currentRoute.points), paint)
        paint.color = colors.route
        paint.strokeWidth = dp(5.5f)
        canvas.drawPath(pathOf(currentRoute.points), paint)
        // Bagian yang sudah dilewati dibuat redup.
        val snapped = snappedPoint
        if (snapped != null && alongM > 15.0) {
            val passed = mutableListOf<RouteLogic.GeoPoint>()
            var along = 0.0
            passed.add(currentRoute.points.first())
            for (i in 0 until currentRoute.points.size - 1) {
                val segLen = RouteLogic.distanceM(
                    currentRoute.points[i], currentRoute.points[i + 1]
                )
                if (along + segLen >= alongM) break
                passed.add(currentRoute.points[i + 1])
                along += segLen
            }
            passed.add(snapped)
            if (passed.size >= 2) {
                paint.color = colors.routePassed
                paint.strokeWidth = dp(5.5f)
                canvas.drawPath(pathOf(passed), paint)
            }
        }
    }

    private fun drawArrowHead(
        canvas: Canvas, colors: Palette,
        fromX: Float, fromY: Float, toX: Float, toY: Float
    ) {
        val angle = atan2(toY - fromY, toX - fromX)
        val midX = fromX + (toX - fromX) * 0.55f
        val midY = fromY + (toY - fromY) * 0.55f
        val size = dp(16f)
        val path = Path()
        path.moveTo(
            midX + cos(angle) * size, midY + sin(angle) * size
        )
        path.lineTo(
            midX + cos(angle + 2.5f) * size,
            midY + sin(angle + 2.5f) * size
        )
        path.lineTo(
            midX + cos(angle - 2.5f) * size,
            midY + sin(angle - 2.5f) * size
        )
        path.close()
        paint.style = Paint.Style.FILL
        paint.color = colors.route
        canvas.drawPath(path, paint)
    }

    private fun drawRoadLabels(canvas: Canvas, colors: Palette) {
        val drawnNames = mutableSetOf<String>()
        var drawn = 0
        paint.textSize = dp(10.5f)
        paint.textAlign = Paint.Align.CENTER
        for (way in roads) {
            if (drawn >= 8) break
            if (way.kind != RouteLogic.AreaKind.ROAD ||
                way.name.isBlank() || !way.isMajor ||
                way.name in drawnNames
            ) {
                continue
            }
            // Segmen terpanjang yang terlihat menjadi tempat label.
            var bestLen = 0f
            var bestMid: Pair<Float, Float>? = null
            var bestAngle = 0f
            for (i in 0 until way.points.size - 1) {
                val (x1, y1) = toScreen(way.points[i])
                val (x2, y2) = toScreen(way.points[i + 1])
                val len = hypot(x2 - x1, y2 - y1)
                val midX = (x1 + x2) / 2f
                val midY = (y1 + y2) / 2f
                if (len > bestLen &&
                    midX in dp(30f)..(width - dp(30f)) &&
                    midY in dp(24f)..(height - dp(24f))
                ) {
                    bestLen = len
                    bestMid = midX to midY
                    bestAngle = Math.toDegrees(
                        atan2((y2 - y1).toDouble(), (x2 - x1).toDouble())
                    ).toFloat()
                }
            }
            val mid = bestMid ?: continue
            if (bestLen < dp(80f)) continue
            var angle = bestAngle
            if (angle > 90f) angle -= 180f
            if (angle < -90f) angle += 180f
            canvas.save()
            canvas.translate(mid.first, mid.second)
            canvas.rotate(angle)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(3f)
            paint.color = colors.labelHalo
            canvas.drawText(way.name, 0f, dp(3.5f), paint)
            paint.style = Paint.Style.FILL
            paint.color = colors.muted
            canvas.drawText(way.name, 0f, dp(3.5f), paint)
            canvas.restore()
            drawnNames.add(way.name)
            drawn++
        }
    }

    /** Penanda tujuan: pin teal berikon kubah putih dan cincin emas. */
    private fun drawDestination(
        canvas: Canvas, colors: Palette, dest: RouteLogic.GeoPoint
    ) {
        val (x, y) = toScreen(dest)
        paint.style = Paint.Style.FILL
        paint.color = colors.gold
        canvas.drawCircle(x, y, dp(17f), paint)
        paint.color = colors.destPin
        canvas.drawCircle(x, y, dp(14.5f), paint)
        // Kubah sederhana: lengkung, menara kecil, dan alas.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = Color.WHITE
        paint.strokeWidth = dp(2.2f)
        val dome = Path()
        dome.moveTo(x - dp(7f), y + dp(5f))
        dome.cubicTo(
            x - dp(7f), y - dp(3f), x - dp(3f), y - dp(5f),
            x, y - dp(9f)
        )
        dome.cubicTo(
            x + dp(3f), y - dp(5f), x + dp(7f), y - dp(3f),
            x + dp(7f), y + dp(5f)
        )
        canvas.drawPath(dome, paint)
        canvas.drawLine(
            x - dp(8f), y + dp(7.5f), x + dp(8f), y + dp(7.5f), paint
        )
        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y - dp(11f), dp(1.8f), paint)
        if (destLabel.isNotBlank()) {
            paint.textSize = dp(11.5f)
            paint.textAlign = Paint.Align.CENTER
            paint.isFakeBoldText = true
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(3.5f)
            paint.color = colors.labelHalo
            val labelX = x.coerceIn(dp(64f), width - dp(64f))
            canvas.drawText(destLabel, labelX, y - dp(24f), paint)
            paint.style = Paint.Style.FILL
            paint.color = colors.ink
            canvas.drawText(destLabel, labelX, y - dp(24f), paint)
            paint.isFakeBoldText = false
        }
    }

    /** Titik pengguna dengan kerucut arah hadap kompas. */
    private fun drawUser(
        canvas: Canvas, colors: Palette, user: RouteLogic.GeoPoint
    ) {
        val (x, y) = toScreen(user)
        headingDeg?.let { heading ->
            val angle = Math.toRadians(heading.toDouble() - 90.0)
            val radius = dp(34f)
            val spread = Math.toRadians(32.0)
            val cone = Path()
            cone.moveTo(x, y)
            cone.lineTo(
                x + (cos(angle - spread) * radius).toFloat(),
                y + (sin(angle - spread) * radius).toFloat()
            )
            cone.arcTo(
                RectF(x - radius, y - radius, x + radius, y + radius),
                Math.toDegrees(angle - spread).toFloat(),
                64f
            )
            cone.close()
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(
                70,
                Color.red(colors.userDot),
                Color.green(colors.userDot),
                Color.blue(colors.userDot)
            )
            canvas.drawPath(cone, paint)
        }
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(11f), paint)
        paint.color = colors.userDot
        canvas.drawCircle(x, y, dp(8f), paint)
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(3f), paint)
    }

    private fun drawCompass(canvas: Canvas, colors: Palette) {
        val cx = width - dp(30f)
        val cy = dp(30f)
        paint.style = Paint.Style.FILL
        paint.color = colors.labelHalo
        canvas.drawCircle(cx, cy, dp(19f), paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.2f)
        paint.color = colors.muted
        canvas.drawCircle(cx, cy, dp(19f), paint)
        // Jarum utara emas, selatan redup.
        val needle = Path()
        needle.moveTo(cx, cy - dp(13f))
        needle.lineTo(cx + dp(4.5f), cy + dp(2f))
        needle.lineTo(cx - dp(4.5f), cy + dp(2f))
        needle.close()
        paint.style = Paint.Style.FILL
        paint.color = colors.gold
        canvas.drawPath(needle, paint)
        paint.color = colors.muted
        paint.textSize = dp(10f)
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = true
        canvas.drawText(northLabel, cx, cy + dp(14f), paint)
        paint.isFakeBoldText = false
    }

    private fun drawScaleBar(canvas: Canvas, colors: Palette) {
        val candidates = listOf(20.0, 50.0, 100.0, 200.0, 500.0, 1000.0)
        val chosen = candidates.minByOrNull {
            abs(it / metersPerPixel - dp(64f))
        } ?: 100.0
        val barWidth = (chosen / metersPerPixel).toFloat()
        val x = dp(14f)
        val y = height - dp(16f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.4f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = colors.ink
        canvas.drawLine(x, y, x + barWidth, y, paint)
        canvas.drawLine(x, y - dp(4f), x, y, paint)
        canvas.drawLine(x + barWidth, y - dp(4f), x + barWidth, y, paint)
        paint.style = Paint.Style.FILL
        paint.textSize = dp(10f)
        paint.textAlign = Paint.Align.LEFT
        val label = if (chosen >= 1000.0) {
            "${(chosen / 1000.0).toInt()} km"
        } else {
            "${chosen.toInt()} m"
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(3f)
        paint.color = colors.labelHalo
        canvas.drawText(label, x, y - dp(7f), paint)
        paint.style = Paint.Style.FILL
        paint.color = colors.ink
        canvas.drawText(label, x, y - dp(7f), paint)
    }

    private fun drawAttribution(canvas: Canvas, colors: Palette) {
        paint.style = Paint.Style.FILL
        paint.textSize = dp(9.5f)
        paint.textAlign = Paint.Align.RIGHT
        paint.color = colors.muted
        canvas.drawText(
            "© OpenStreetMap contributors",
            width - dp(10f), height - dp(8f), paint
        )
    }
}
