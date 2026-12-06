package com.thek.cliente

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.GradientDrawable
import android.view.View
import kotlin.math.max
import kotlin.math.roundToInt

fun glassBg(ctx: Context, r: Int = 16): GradientDrawable {
    return Th.card(ctx, r)
}

class Graph(ctx: Context) : View(ctx) {
    private val d = resources.displayMetrics.density
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Th.ACC
        style = Paint.Style.STROKE
        strokeWidth = 2 * d
        strokeJoin = Paint.Join.ROUND
    }
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x33FFFFFF
        style = Paint.Style.STROKE
        strokeWidth = d
        pathEffect = DashPathEffect(floatArrayOf(8 * d, 6 * d), 0f)
    }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF9AA4BF.toInt()
        textSize = 10 * d
        textAlign = Paint.Align.RIGHT
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val top = max(60f, Perf.stats.maxHz)
        val gw = w - 30 * d
        for (g in listOf(0f, 0.5f, 1f)) {
            val y = h - 2 * d - g * (h - 4 * d)
            c.drawLine(0f, y, gw, y, grid)
            c.drawText("${(g * top).roundToInt()}", w, y + 4 * d, txt)
        }
        val path = Path()
        val n = Perf.hist.size
        for (i in 0 until n) {
            val x = i.toFloat() / (n - 1) * gw
            val y = h - 2 * d - (Perf.hist[i] / top).coerceIn(0f, 1f) * (h - 4 * d)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        c.drawPath(path, line)
        postInvalidateDelayed(500)
    }
}
