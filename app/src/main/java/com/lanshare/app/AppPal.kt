package com.lanshare.app

import android.content.Context
import android.content.ComponentCallbacks
import android.content.ContextWrapper
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.AbsListView
import android.widget.ArrayAdapter
import android.widget.CheckedTextView
import android.content.res.Configuration
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import org.json.JSONObject

/**
 * The page theme's colours (ui.html nlPal(): bg, card, cont, fg, mut, bd, ac, onac ...) as MainActivity receives them through nlPalette().
 * Kept in memory and in SharedPreferences so native screens (Storage Analyzer) can use the app's theme, not only the system day / night mode.
 */
object AppPal {
    class P(val bg: Int, val cont: Int, val fg: Int, val mut: Int, val bd: Int, val ac: Int, val onac: Int)

    private const val PREFS = "ls_theme"
    @Volatile private var cur: String? = null

    /** Called by MainActivity.nlPalette(). */
    fun save(c: Context, json: String) {
        if (json == cur) return
        cur = json
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("pal", json).apply()
    }

    /** Raw palette JSON (null = the page never sent one: use the system mode). Also used as a change signature. */
    fun json(c: Context): String? {
        cur?.let { return it }
        val s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("pal", null)
        cur = s
        return s
    }

    fun load(c: Context): P? {
        val j = json(c) ?: return null
        return try {
            val o = JSONObject(j)
            fun g(n: String) = o.getLong(n).toInt() or Color.BLACK       // opaque
            P(g("bg"), g("cont"), g("fg"), g("mut"), g("bd"), g("ac"), g("onac"))
        } catch (_: Throwable) { null }
    }

    /** THE light / dark rule of the whole app, identical to ui.html lmDarkCanvas() and tools/lumen derive.is_dark(): gamma-space luma (0.2126 R + 0.7152 G + 0.0722 B, 0..1) of the canvas under 0.4 = dark.
     * Never use calculateLuminance(x) vs 0.5 for this: that is linear light and calls mid-tone canvases dark while the page calls them light. */
    fun isDark(color: Int): Boolean = (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f < 0.4f
    fun isLight(color: Int): Boolean = !isDark(color)

    /** App theme first (page palette canvas, see [isDark]), system day / night mode only when the page never sent a palette. */
    fun night(c: Context): Boolean {
        load(c)?.let { return isDark(it.bg) }
        return (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    /** Gradient surface colours (top, bottom) of gradient themes such as Ubuntu, null for flat themes. */
    fun surf(c: Context): IntArray? = try {
        val o = JSONObject(json(c) ?: "")
        val t = o.optLong("ct").toInt(); val b = o.optLong("cb").toInt()
        if (t != 0) intArrayOf(t, b) else null
    } catch (_: Throwable) { null }

    /** Palette as ARGB ints, with the built-in light / dark defaults when the page sent none. */
    fun pal(c: Context): P = load(c) ?: Lumen.of(c).let { P(it.canvas, it.surfaceHi, it.ink, it.inkMut, it.edge, it.primary, it.onPrimary) }

    /** AlertDialog.Builder that follows the app theme: palette window colour, 32 dp corners, palette text / button colours and 360 / 560 dp responsive width caps. */
    fun dlg(c: Context): Dlg = Dlg(c)

    internal fun secureHost(c: Context): Boolean {
        val flags = hostActivity(c)?.window?.attributes?.flags ?: 0
        return flags and WindowManager.LayoutParams.FLAG_SECURE != 0
    }

    /** Prepare a separate dialog window before showing it. Secure hosts always keep their capture restrictions. */
    fun prepareDialogWindow(window: Window?, c: Context): Boolean {
        val secure = secureHost(c)
        if (secure) window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window?.let {
            val mode = it.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST.inv()
            it.setSoftInputMode(mode or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        return secure
    }

    /** Dialog with the page `dlg()` kinds (Lumen A8): kind = info / warn / perm / ok / danger, optional read-only details rows. */
    class Dlg(val c: Context) : AlertDialog.Builder(c, if (night(c)) R.style.Theme_LANShare_Dialog_Dark else R.style.Theme_LANShare_Dialog) {
        var kind: String? = null
        var detailRows: List<Pair<String, String>>? = null
        private var diagnostic: String? = null
        fun errorDetails(value: String?): Dlg { diagnostic = value; return this }
        fun kind(k: String?): Dlg { kind = k; return this }
        fun details(rows: List<Pair<String, String>>): Dlg { detailRows = rows; return this }
        /** The platform list provides bounded scrolling, checked state and focus for large or long choice labels. */
        fun choices(labels: List<String>, selected: Int, click: (DialogInterface, Int) -> Unit): Dlg {
            val lm = Lumen.of(c)
            val tint = ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(lm.primary, lm.inkMut)
            )
            val adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_single_choice, labels) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val row = super.getView(position, convertView, parent) as CheckedTextView
                    if (row.layoutParams?.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                        row.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    }
                    row.setSingleLine(false)
                    row.maxLines = Int.MAX_VALUE
                    row.ellipsize = null
                    val density = row.resources.displayMetrics.density
                    row.minimumHeight = Math.round(48f * density)
                    val vertical = Math.round(8f * density)
                    row.setPaddingRelative(row.paddingStart, vertical, row.paddingEnd, vertical)
                    row.setTextColor(lm.ink)
                    row.checkMarkTintList = tint
                    LumenTypography.apply(row, LumenTypography.BODY_L)
                    return row
                }
            }
            setSingleChoiceItems(adapter, selected) { dialog, which -> click(dialog, which) }
            return this
        }

        override fun create(): AlertDialog {
            val d = super.create()
            val p = pal(c)
            val act = hostActivity(c)
            val secure = prepareDialogWindow(d.window, c)
            val fill = LumenGlass.dialogFill(d.window, c, secure)
            d.window?.setBackgroundDrawable(LumenGlass.panel(c, fill, 32f, false))
            val rich = kind != null || !detailRows.isNullOrEmpty() || !diagnostic.isNullOrEmpty()
            if (act != null) fit(d, act, rich)
            d.setOnShowListener {
                Lm.track(d)
                try {
                    for (b in intArrayOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)) d.getButton(b)?.setTextColor(p.ac)
                    d.findViewById<android.widget.TextView>(android.R.id.message)?.setTextColor(Lumen.of(c).inkMut)
                    val t = c.resources.getIdentifier("alertTitle", "id", "android")
                    if (t != 0) d.findViewById<android.widget.TextView>(t)?.let { it.setTextColor(p.fg); NlA11y.heading(it) }
                } catch (_: Throwable) { }
                val fitActions = Lm.restyle(d, c, Lm.Opts(kind, detailRows, if (secure) null else diagnostic, fill))
                if (act != null) trackFold(d, act, rich, fitActions)
                else fitActions(c.resources.configuration.screenWidthDp < 600)
            }
            return d
        }
    }

    internal fun hostActivity(c: Context): Activity? {
        var x: Context? = c
        while (x is ContextWrapper) { if (x is Activity) return x; x = x.baseContext }
        return null
    }

    /** The laid-out host and its configuration can reach the new display before WindowMetrics does. */
    private fun availableWidth(a: Activity): Int {
        val metrics = a.resources.displayMetrics
        val configured = (a.resources.configuration.screenWidthDp * metrics.density).toInt()
        val bounds = if (Build.VERSION.SDK_INT >= 30) runCatching {
            val current = a.windowManager.currentWindowMetrics
            val insets = current.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            current.bounds.width() - insets.left - insets.right
        }.getOrDefault(0) else metrics.widthPixels
        val content = a.findViewById<View>(android.R.id.content)?.width ?: 0
        return listOf(content, a.window.decorView.width, configured, bounds)
            .filter { it > 0 }.minOrNull() ?: metrics.widthPixels
    }

    /** Fit rich and simple dialogs to the current usable width, including during a fold. */
    private fun fit(d: AlertDialog, a: Activity, rich: Boolean): Boolean {
        val sw = availableWidth(a)
        val density = a.resources.displayMetrics.density
        val w = d.window
        if (w != null && sw > 0) {
            val cap = ((if (rich) 560f else 360f) * density).toInt()
            val target = minOf(cap, (sw * 0.9f).toInt()).coerceAtLeast(1)
            val lp = w.attributes
            if (lp.width != target) w.setLayout(target, lp.height)
        }
        return sw < 600f * density
    }

    /** Observe the host and recheck during the display handoff, when layout and metrics may temporarily disagree. */
    private fun trackFold(d: AlertDialog, a: Activity, rich: Boolean, fitActions: (Boolean) -> Unit) {
        val dialogView = d.window?.decorView ?: return
        val host = a.window.decorView
        val refit = Runnable { if (d.isShowing && !a.isDestroyed) fitActions(fit(d, a, rich)) }
        fun settle() {
            dialogView.removeCallbacks(refit)
            dialogView.post(refit)
            dialogView.postDelayed(refit, 120L)
            dialogView.postDelayed(refit, 400L)
        }
        val layout = View.OnLayoutChangeListener { _, l, _, r, _, oldL, _, oldR, _ ->
            if (r - l != oldR - oldL) settle()
        }
        val cb = object : ComponentCallbacks {
            override fun onConfigurationChanged(n: Configuration) { settle() }
            override fun onLowMemory() {}
        }
        val registered = runCatching { a.registerComponentCallbacks(cb) }.isSuccess
        host.addOnLayoutChangeListener(layout)
        dialogView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) {
                dialogView.removeCallbacks(refit)
                host.removeOnLayoutChangeListener(layout)
                if (registered) runCatching { a.unregisterComponentCallbacks(cb) }
                dialogView.removeOnAttachStateChangeListener(this)
            }
        })
        refit.run()
        settle()
    }
}
