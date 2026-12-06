package com.thek.cliente

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class Ico3(ctx: Context, var kind: Int, var col: Int) : View(ctx) {
    companion object {
        const val HEART = 0
        const val HEART_ON = 1
        const val SHUFFLE = 2
        const val REPEAT = 3
        const val REPEAT_ONE = 4
    }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    fun set(k: Int, c: Int) {
        if (k != kind || c != col) {
            kind = k
            col = c
            invalidate()
        }
    }

    override fun onMeasure(w: Int, h: Int) {
        val s = (24 * resources.displayMetrics.density).toInt()
        setMeasuredDimension(
            resolveSize(s + paddingLeft + paddingRight, w),
            resolveSize(s + paddingTop + paddingBottom, h)
        )
    }

    override fun onDraw(c: Canvas) {
        val w = width - paddingLeft - paddingRight
        val h = height - paddingTop - paddingBottom
        val k = minOf(w, h) / 24f
        c.save()
        c.translate(paddingLeft + (w - 24 * k) / 2, paddingTop + (h - 24 * k) / 2)
        c.scale(k, k)
        p.color = col
        p.strokeWidth = 2f
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.style = Paint.Style.STROKE
        when (kind) {
            HEART, HEART_ON -> {
                val hp = Path()
                hp.moveTo(12f, 21f)
                hp.cubicTo(4f, 14f, 2f, 9f, 6f, 6f)
                hp.cubicTo(8.5f, 4f, 11f, 5.5f, 12f, 8f)
                hp.cubicTo(13f, 5.5f, 15.5f, 4f, 18f, 6f)
                hp.cubicTo(22f, 9f, 20f, 14f, 12f, 21f)
                hp.close()
                p.style = if (kind == HEART_ON) Paint.Style.FILL else Paint.Style.STROKE
                c.drawPath(hp, p)
            }
            SHUFFLE -> {
                c.drawLine(4f, 7f, 8f, 7f, p)
                c.drawLine(8f, 7f, 16f, 17f, p)
                c.drawLine(16f, 17f, 20f, 17f, p)
                c.drawLine(4f, 17f, 8f, 17f, p)
                c.drawLine(8f, 17f, 16f, 7f, p)
                c.drawLine(16f, 7f, 20f, 7f, p)
                c.drawLine(18f, 5f, 20f, 7f, p)
                c.drawLine(18f, 9f, 20f, 7f, p)
                c.drawLine(18f, 15f, 20f, 17f, p)
                c.drawLine(18f, 19f, 20f, 17f, p)
            }
            else -> {
                c.drawRoundRect(4f, 6f, 20f, 18f, 5f, 5f, p)
                c.drawLine(15f, 3f, 18f, 6f, p)
                c.drawLine(15f, 9f, 18f, 6f, p)
                if (kind == REPEAT_ONE) {
                    c.drawLine(12f, 10f, 12f, 15f, p)
                    c.drawLine(10.5f, 11f, 12f, 10f, p)
                }
            }
        }
        c.restore()
    }
}
