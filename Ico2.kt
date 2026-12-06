package com.thek.cliente

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.min

// Icones extras desenhados em codigo (grade 24x24)
class Ico2(ctx: Context, var kind: Int, var col: Int = Color.WHITE) : View(ctx) {
    companion object {
        const val DISK = 0
        const val CHART = 1
        const val DOWN = 2
        const val BOLT = 3
        const val SPARK = 4
    }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onMeasure(w: Int, h: Int) {
        val s = (24 * resources.displayMetrics.density).toInt()
        setMeasuredDimension(resolveSize(s, w), resolveSize(s, h))
    }

    override fun onDraw(c: Canvas) {
        val k = min(width, height) / 24f
        c.save()
        c.scale(k, k)
        p.color = col
        p.strokeWidth = 2f
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.style = Paint.Style.STROKE
        when (kind) {
            DISK -> {
                c.drawRoundRect(3f, 5f, 21f, 19f, 3f, 3f, p)
                c.drawLine(3f, 14f, 21f, 14f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(17f, 17f, 1.2f, p)
            }
            CHART -> {
                val l = Path()
                l.moveTo(3f, 17f)
                l.lineTo(9f, 11f)
                l.lineTo(13f, 15f)
                l.lineTo(21f, 6f)
                c.drawPath(l, p)
                c.drawLine(3f, 21f, 21f, 21f, p)
            }
            DOWN -> {
                c.drawLine(12f, 4f, 12f, 16f, p)
                c.drawLine(6f, 11f, 12f, 17f, p)
                c.drawLine(18f, 11f, 12f, 17f, p)
                c.drawLine(5f, 21f, 19f, 21f, p)
            }
            SPARK -> {
                val s = Path()
                s.moveTo(12f, 2f)
                s.quadTo(13f, 11f, 22f, 12f)
                s.quadTo(13f, 13f, 12f, 22f)
                s.quadTo(11f, 13f, 2f, 12f)
                s.quadTo(11f, 11f, 12f, 2f)
                s.close()
                p.style = Paint.Style.FILL
                c.drawPath(s, p)
            }
            else -> {
                p.style = Paint.Style.FILL
                val b = Path()
                b.moveTo(13f, 2f)
                b.lineTo(5f, 13f)
                b.lineTo(11f, 13f)
                b.lineTo(10f, 22f)
                b.lineTo(19f, 10f)
                b.lineTo(13f, 10f)
                b.close()
                c.drawPath(b, p)
            }
        }
        c.restore()
    }
}
