package com.thek.cliente

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

// Botao flutuante da IA: aparece em todas as telas
fun aiFab(ctx: Context, onClick: () -> Unit): View {
    val d = ctx.resources.displayMetrics.density
    val box = LinearLayout(ctx)
    box.gravity = Gravity.CENTER
    val g = GradientDrawable()
    g.shape = GradientDrawable.OVAL
    g.setColor(Th.ACC)
    box.background = g
    box.addView(
        Ico2(ctx, Ico2.SPARK, 0xFFFFFFFF.toInt()),
        LinearLayout.LayoutParams((22 * d).toInt(), (22 * d).toInt())
    )
    box.setOnClickListener { onClick() }
    box.elevation = 6 * d
    return box
}

private fun head(ctx: Context, root: LinearLayout, t: String) {
    val v = TextView(ctx)
    v.text = t
    v.textSize = 15f
    v.setTextColor(Th.ACC)
    v.setPadding(0, 40, 0, 8)
    root.addView(v)
}

private fun label(ctx: Context, root: LinearLayout, t: String) {
    val v = TextView(ctx)
    v.text = t
    v.textSize = 12f
    v.setTextColor(Th.DIM)
    v.setPadding(0, 16, 0, 0)
    root.addView(v)
}

private fun dots(ctx: Context, root: LinearLayout, cols: List<Int>, key: String) {
    val dp = ctx.resources.displayMetrics.density
    val row = LinearLayout(ctx)
    for (col in cols) {
        val dot = View(ctx)
        val g = GradientDrawable()
        g.shape = GradientDrawable.OVAL
        g.setColor(if (col == 0) 0xFF0F1115.toInt() else col)
        g.setStroke(maxOf(1, dp.toInt()), 0x99FFFFFF.toInt())
        dot.background = g
        dot.setOnClickListener {
            Prefs.get(ctx).edit().putInt(key, col).apply()
            Th.load(ctx)
            Th.refresh(ctx)
        }
        val lp = LinearLayout.LayoutParams((30 * dp).toInt(), (30 * dp).toInt())
        lp.setMargins(0, (8 * dp).toInt(), (14 * dp).toInt(), (8 * dp).toInt())
        row.addView(dot, lp)
    }
    root.addView(row)
}

private fun slider(
    ctx: Context, root: LinearLayout, title: String, key: String,
    lo: Int, hi: Int, def: Int, refresh: Boolean
) {
    val p = Prefs.get(ctx)
    val cur = p.getInt(key, def)
    val lbl = TextView(ctx)
    lbl.setTextColor(Th.TEXT)
    lbl.text = "$title: $cur%"
    lbl.setPadding(0, 24, 0, 0)
    root.addView(lbl)
    val sb = SeekBar(ctx)
    sb.max = hi - lo
    sb.progress = cur - lo
    sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) {
            lbl.text = "$title: ${v + lo}%"
            p.edit().putInt(key, v + lo).apply()
        }

        override fun onStartTrackingTouch(s: SeekBar?) {}

        override fun onStopTrackingTouch(s: SeekBar?) {
            if (refresh) {
                Th.load(ctx)
                Th.refresh(ctx)
            }
        }
    })
    root.addView(sb)
}

private fun btn(ctx: Context, root: LinearLayout, t: String, a: () -> Unit) {
    val b = Button(ctx)
    b.text = t
    b.isAllCaps = false
    b.setOnClickListener { a() }
    root.addView(b)
}

// Tela de ajustes: usada no app e no menu do HUD
fun hudControls(ctx: Context, root: LinearLayout) {
    val p = Prefs.get(ctx)

    head(ctx, root, "Aparência")
    btn(ctx, root, "Estilo: " + (if (Th.glass) "Liquid Glass" else "Profissional")) {
        p.edit().putBoolean("glass", !Th.glass).apply()
        Th.load(ctx)
        Th.refresh(ctx)
    }
    label(ctx, root, "Cor de destaque")
    dots(ctx, root, Th.PALETTE, "accent")
    label(ctx, root, "Cor do fundo")
    dots(ctx, root, Th.BGS, "bgcol")
    slider(ctx, root, "Opacidade do fundo", "opacity", 20, 100, 60, false)
    slider(ctx, root, "Arredondamento", "round", 50, 150, 100, true)
    slider(ctx, root, "Escala da interface", "uiscale", 80, 130, 100, true)
    slider(ctx, root, "Desfoque do vidro (pode travar)", "blur", 0, 100, 0, false)

    head(ctx, root, "HUD")
    slider(ctx, root, "Tamanho do HUD", "scale", 60, 200, 100, false)
    val items = listOf(
        "FPS" to "show_fps", "RAM" to "show_ram", "CPU" to "show_cpu",
        "GPU" to "show_gpu", "Nome do jogo" to "show_game",
        "Player de música" to "show_music"
    )
    for ((t, k) in items) {
        val s = Switch(ctx)
        s.text = t
        s.setTextColor(Th.TEXT)
        s.isChecked = p.getBoolean(k, true)
        s.setOnCheckedChangeListener { _, on -> p.edit().putBoolean(k, on).apply() }
        root.addView(s)
    }

    head(ctx, root, "Plano de fundo")
    btn(ctx, root, "Escolher imagem") {
        ctx.startActivity(
            Intent(ctx, PickActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
    btn(ctx, root, "Remover imagem") { Bg.clear(ctx) }

    head(ctx, root, "Mouse e teclado")
    val dv = Cursors.devices()
    val ct = TextView(ctx)
    ct.setTextColor(Th.TEXT)
    ct.text = "Mouse: " + (if (dv.first) "conectado" else "não detectado") +
        "   ·   Teclado: " + (if (dv.second) "conectado" else "não detectado")
    root.addView(ct)
    val cb = Button(ctx)
    cb.isAllCaps = false
    cb.text = "Estilo do cursor: " + Cursors.names[Cursors.index(ctx)]
    cb.setOnClickListener {
        val n = (Cursors.index(ctx) + 1) % Cursors.names.size
        p.edit().putInt("cursor", n).apply()
        cb.text = "Estilo do cursor: " + Cursors.names[n]
        Cursors.apply(cb.rootView)
    }
    root.addView(cb)
    val cn = TextView(ctx)
    cn.setTextColor(Th.DIM)
    cn.textSize = 11f
    cn.text = "O estilo vale dentro das telas do Thek Cliente. O Android não permite trocar o cursor do sistema inteiro."
    root.addView(cn)

    head(ctx, root, "Restaurar")
    btn(ctx, root, "Restaurar aparência padrão") {
        val e = p.edit()
        for (k in listOf("glass", "accent", "round", "bgcol", "opacity", "blur", "uiscale", "scale")) {
            e.remove(k)
        }
        e.apply()
        Th.load(ctx)
        Th.refresh(ctx)
    }
}
