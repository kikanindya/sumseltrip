package com.example.sumseltrip

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.toColorInt

class CrowdChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Relative height points (0.0 = top, 1.0 = bottom) for 7 days (Sen -> Min)
    private var dataPoints = floatArrayOf(0.70f, 0.40f, 0.45f, 0.25f, 0.15f, 0.45f, 0.50f)

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = "#E5E7EB".toColorInt()
        pathEffect = DashPathEffect(floatArrayOf(12f, 12f), 0f)
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = "#F59E0B".toColorInt()
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val dotBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val dotFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val linePath = Path()
    private val fillPath = Path()

    private val xCoords = FloatArray(7)
    private val yCoords = FloatArray(7)

    private val dotColors = intArrayOf(
        "#16A34A".toColorInt(), // 0: Sen (Green)
        0,                      // 1: Sel
        "#EAB308".toColorInt(), // 2: Rab (Yellow)
        0,                      // 3: Kam
        "#EF4444".toColorInt(), // 4: Jum (Red)
        0,                      // 5: Sab
        "#F97316".toColorInt()  // 6: Min (Orange)
    )

    fun setPoints(points: FloatArray) {
        if (points.size == 7) {
            dataPoints = points
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            fillPaint.shader = LinearGradient(
                0f, 20f,
                0f, h.toFloat(),
                intColorWithAlpha("#FBBF24".toColorInt(), 110),
                intColorWithAlpha("#FDE68A".toColorInt(), 5),
                Shader.TileMode.CLAMP
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return

        val isDark = (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        gridPaint.color = if (isDark) "#334155".toColorInt() else "#E5E7EB".toColorInt()
        dotBorderPaint.color = if (isDark) "#1E1E1E".toColorInt() else Color.WHITE

        val paddingVert = 20f
        val chartHeight = h - (paddingVert * 2)

        // 1. Draw 3 Horizontal Dashed Grid Lines
        val gridY1 = paddingVert + chartHeight * 0.25f
        val gridY2 = paddingVert + chartHeight * 0.55f
        val gridY3 = paddingVert + chartHeight * 0.85f

        canvas.drawLine(0f, gridY1, w, gridY1, gridPaint)
        canvas.drawLine(0f, gridY2, w, gridY2, gridPaint)
        canvas.drawLine(0f, gridY3, w, gridY3, gridPaint)

        // 2. Compute 7 point coordinates matching center of 7 equal day columns
        val colWidth = w / 7f

        for (i in 0 until 7) {
            xCoords[i] = (i + 0.5f) * colWidth
            yCoords[i] = paddingVert + (dataPoints[i] * chartHeight)
        }

        // 3. Build Smooth Bezier Line Path
        linePath.reset()
        linePath.moveTo(xCoords[0], yCoords[0])

        for (i in 0 until 6) {
            val x1 = xCoords[i]
            val y1 = yCoords[i]
            val x2 = xCoords[i + 1]
            val y2 = yCoords[i + 1]

            val cx1 = x1 + (x2 - x1) / 2f
            val cx2 = x1 + (x2 - x1) / 2f

            linePath.cubicTo(cx1, y1, cx2, y2, x2, y2)
        }

        // 4. Build and Draw Gradient Fill Path
        fillPath.reset()
        fillPath.addPath(linePath)
        fillPath.lineTo(xCoords[6], h)
        fillPath.lineTo(xCoords[0], h)
        fillPath.close()

        canvas.drawPath(fillPath, fillPaint)

        // 5. Draw Line
        canvas.drawPath(linePath, linePaint)

        // 6. Draw Dots for key days
        val outerRadius = 11f
        val innerRadius = 7f

        for (i in 0 until 7) {
            val color = dotColors[i]
            if (color != 0) {
                val cx = xCoords[i]
                val cy = yCoords[i]

                // Outer white ring
                canvas.drawCircle(cx, cy, outerRadius, dotBorderPaint)

                // Inner colored dot
                dotFillPaint.color = color
                canvas.drawCircle(cx, cy, innerRadius, dotFillPaint)
            }
        }
    }

    private fun intColorWithAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or (alpha shl 24)
    }
}
