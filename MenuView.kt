package com.thek.cliente

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*

class MenuView(base: Context, private val onClose: () -> Unit) :
    FrameLayout(ContextThemeWrapper(Th.wrap(base), android.R.style.Theme_Material_NoActionBar)) {

    private lateinit var content: FrameLayout
    private lateinit var tabs: LinearLayout
    private lateinit var turbo: TurboPage
    private lateinit var music: MusicPage
    private lateinit var ins: InsightsPage
    private lateinit var ai: AiPage
    private lateinit var fab: View
    private val bgIv = ImageView(context)
    private val panel = GradientDrawable()
    private var web: WebView? = null
    private val d = resources.displayMetrics.density
    private val wm = base.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var sx = 0f
    private var sy = 0f
    private var ox = 0
    private var oy = 0
    private var ow = 0
    private var oh = 0

    private fun px(v: Int) = (v * d).toInt()

    init {
        Th.load(base)
        panel.setColor(
            if (Th.glass) 0x44FFFFFF else (Th.BG and 0x00FFFFFF) or 0xF2000000.toInt()
        )
        panel.cornerRadius = 16 * d * Th.round
        panel.setStroke(px(1), Th.LINE)
        background = panel

        bgIv.scaleType = ImageView.ScaleType.CENTER_CROP
        bgIv.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, o: Outline) {
                o.setRoundRect(0, 0, v.width, v.height, 16 * d * Th.round)
            }
        }
        bgIv.clipToOutline = true
        addView(bgIv, FrameLayout.LayoutParams(-1, -1))

        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(12), px(6), px(12), px(12))
        }
        addView(col, FrameLayout.LayoutParams(-1, -1))

        val handle = TextView(context)
        handle.text = "Arraste para mover"
        handle.textSize = 11f
        handle.setTextColor(Th.DIM)
        handle.gravity = Gravity.CENTER
        handle.setPadding(0, px(8), 0, px(8))
        handle.setOnTouchListener { _, e ->
            val lp = layoutParams as? WindowManager.LayoutParams
            if (lp != null) {
                if (e.action == MotionEvent.ACTION_DOWN) {
                    sx = e.rawX
                    sy = e.rawY
                    ox = lp.x
                    oy = lp.y
                } else if (e.action == MotionEvent.ACTION_MOVE) {
                    lp.x = ox + (e.rawX - sx).toInt()
                    lp.y = oy + (e.rawY - sy).toInt()
                    wm.updateViewLayout(this@MenuView, lp)
                }
            }
            true
        }
        col.addView(handle, LinearLayout.LayoutParams(-1, -2))

        tabs = LinearLayout(context)
        col.addView(tabs, LinearLayout.LayoutParams(-1, -2))
        content = FrameLayout(context)
        col.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        turbo = TurboPage(context)
        music = MusicPage(context)
        ins = InsightsPage(context)
        ai = AiPage(context)
        content.addView(turbo, FrameLayout.LayoutParams(-1, -1))
        content.addView(webPage(), FrameLayout.LayoutParams(-1, -1))
        content.addView(music, FrameLayout.LayoutParams(-1, -1))
        content.addView(ins, FrameLayout.LayoutParams(-1, -1))
        content.addView(hudPage(), FrameLayout.LayoutParams(-1, -1))
        content.addView(ai, FrameLayout.LayoutParams(-1, -1))

        val icons = listOf<View>(
            Ico(context, IC.ROCKET, Th.DIM),
            Ico(context, IC.SEARCH, Th.DIM),
            Ico(context, IC.NOTE, Th.DIM),
            Ico2(context, Ico2.CHART, Th.DIM),
            Ico(context, IC.GEAR, Th.DIM),
            Ico2(context, Ico2.SPARK, Th.DIM)
        )
        icons.forEachIndexed { i, v ->
            v.setPadding(0, px(8), 0, px(8))
            v.setOnClickListener { show(i) }
            tabs.addView(v, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val x = Ico(context, IC.CLOSE, Th.TEXT)
        x.setPadding(px(12), px(8), px(12), px(8))
        x.setOnClickListener { onClose() }
        tabs.addView(x)

        // puxador para redimensionar o menu
        val grip = object : View(context) {
            private val gp = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(c: Canvas) {
                gp.color = Th.DIM
                gp.strokeWidth = 2 * d
                gp.strokeCap = Paint.Cap.ROUND
                val w = width.toFloat()
                val h = height.toFloat()
                c.drawLine(w - 8 * d, h - 20 * d, w - 20 * d, h - 8 * d, gp)
                c.drawLine(w - 8 * d, h - 12 * d, w - 12 * d, h - 8 * d, gp)
            }
        }
        grip.setOnTouchListener { _, e ->
            val lp = layoutParams as? WindowManager.LayoutParams
            if (lp != null) {
                val dm = resources.displayMetrics
                if (e.action == MotionEvent.ACTION_DOWN) {
                    sx = e.rawX
                    sy = e.rawY
                    ow = lp.width
                    oh = lp.height
                } else if (e.action == MotionEvent.ACTION_MOVE) {
                    lp.width = (ow + (e.rawX - sx) * 2).toInt().coerceIn(px(260), dm.widthPixels)
                    lp.height = (oh + (e.rawY - sy) * 2).toInt().coerceIn(px(320), dm.heightPixels)
                    wm.updateViewLayout(this@MenuView, lp)
                }
            }
            true
        }
        addView(grip, FrameLayout.LayoutParams(px(44), px(44), Gravity.BOTTOM or Gravity.END))

        // botao da IA, disponivel em todas as abas
        fab = aiFab(context) { show(5) }
        val fl = FrameLayout.LayoutParams(px(44), px(44), Gravity.BOTTOM or Gravity.START)
        fl.setMargins(px(14), 0, 0, px(14))
        addView(fab, fl)
        show(0)
    }

    private fun show(i: Int) {
        for (n in 0 until content.childCount) {
            val pg = content.getChildAt(n)
            if (n == i) Anim.show(pg) else Anim.hide(pg)
            val col = if (n == i) Th.ACC else Th.DIM
            val v = tabs.getChildAt(n)
            if (v is Ico) {
                v.set(v.kind, col)
            } else if (v is Ico2) {
                v.col = col
                v.invalidate()
            }
        }
        fab.visibility = if (i == 5) View.GONE else View.VISIBLE
    }

    // fecha com animacao suave
    fun dismiss(done: () -> Unit) {
        animate().cancel()
        animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).setDuration(180)
            .withEndAction { done() }.start()
    }

    private fun toUrl(t: String): String {
        val s = t.trim()
        return when {
            s.startsWith("http://") || s.startsWith("https://") -> s
            !s.contains(" ") && s.contains(".") -> "https://$s"
            else -> "https://duckduckgo.com/?q=" + Uri.encode(s)
        }
    }

    private fun webPage(): View {
        val p = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val et = EditText(context)
        et.hint = "Endereço ou pesquisa"
        et.setSingleLine()
        et.textSize = 14f
        et.setTextColor(Th.TEXT)
        et.setHintTextColor(Th.DIM)
        et.imeOptions = EditorInfo.IME_ACTION_GO
        val go = Button(context)
        go.text = "Ir"
        val row = LinearLayout(context)
        row.addView(et, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(go)
        val w = WebView(context)
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.webViewClient = WebViewClient()
        w.loadUrl("https://duckduckgo.com")
        web = w
        val open = { w.loadUrl(toUrl(et.text.toString())) }
        go.setOnClickListener { open() }
        et.setOnEditorActionListener { _, _, _ -> open(); true }
        val chips = LinearLayout(context)
        for (s in listOf("duckduckgo.com", "claude.ai", "wikipedia.org")) {
            val b = Button(context)
            b.text = s
            b.textSize = 11f
            b.isAllCaps = false
            b.setOnClickListener { et.setText(s); open() }
            chips.addView(b)
        }
        p.addView(row)
        p.addView(chips)
        p.addView(w, LinearLayout.LayoutParams(-1, 0, 1f))
        return p
    }

    private fun hudPage(): View {
        val ll = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(8), px(12), px(8), px(12))
        }
        hudControls(context, ll)
        return ScrollView(context).apply { addView(ll) }
    }

    private val upd = object : Runnable {
        override fun run() {
            Music.refresh(context)
            turbo.update()
            music.update()
            ins.update()
            val op = Bg.opacity(context)
            bgIv.setImageBitmap(Bg.bitmap(context))
            bgIv.alpha = op
            panel.alpha = (120 + 135 * op).toInt()
            Cursors.apply(this@MenuView)
            this@MenuView.postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(upd)
        alpha = 0f
        scaleX = 0.94f
        scaleY = 0.94f
        animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(240).start()
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(upd)
        web?.let {
            (it.parent as? ViewGroup)?.removeView(it)
            it.destroy()
        }
        web = null
        super.onDetachedFromWindow()
    }
    }
