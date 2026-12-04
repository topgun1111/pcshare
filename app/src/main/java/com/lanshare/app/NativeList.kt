package com.lanshare.app

import android.app.Activity
import android.content.Context
import android.graphics.*
import android.os.Parcelable
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.view.*
import android.webkit.WebView
import android.widget.FrameLayout
import android.content.Intent
import android.os.Build
import androidx.core.graphics.PathParser
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.lanshare.app.core.Core
import com.lanshare.app.core.RemoteThumbs
import com.lanshare.app.core.Thumbs
import com.lanshare.app.core.VideoThumbs
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.Future

/*
 * NativeList - the folder rows of the file browser drawn by a RecyclerView that sits ON TOP of the WebView.
 * The page (header, path bar, drawer, dialogs, FAB, toast ...) stays HTML. ui.html sends only plain data:
 *   palette (CSS variables, so light/dark/themes match exactly), preformatted texts (size / date), selection.
 * Metrics below are the phone values of ui.html's CSS (the "one size scale" block; compact view = row 44, lead 36, tile 30, name 15 / small 12 on one line; large thumbnails = row 84, lead 76x68, tile 64 (icon 36), folder 68x58): row 60, lead 48x44,
 * tile 40 (icon 24), folder 40x34, name 16 / small 13, gap 12, padding 6 14 6 10.  1 CSS px == 1 dp here
 * (WebView textZoom is 100).  NOT compiled / NOT device-tested.
 */

/** Exact SVG icon paths copied from ui.html's IC map. */
object NlIcons {
    private val raw = mapOf(
        "folder" to "M10 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z",
        "star" to "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z",
        "heart" to "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z",
        "home" to "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z",
        "work" to "M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-6 0h-4V4h4v2z",
        "school" to "M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82zM12 3L1 9l11 6 9-4.91V17h2V9L12 3z",
        "games" to "M15 7.5V2H9v5.5l3 3 3-3zM7.5 9H2v6h5.5l3-3-3-3zM9 16.5V22h6v-5.5l-3-3-3 3zM16.5 9l-3 3 3 3H22V9h-5.5z",
        "lock" to "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z",
        "cloud" to "M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z",
        "build" to "M22.7 19l-9.1-9.1c.9-2.3.4-5-1.5-6.9-2-2-5-2.4-7.4-1.3L9 6 6 9 1.6 4.7C.4 7.1.9 10.1 2.9 12.1c1.9 1.9 4.6 2.4 6.9 1.5l9.1 9.1c.4.4 1 .4 1.4 0l2.3-2.3c.5-.4.5-1.1.1-1.4z",
        "code" to "M9.4 16.6L4.8 12l4.6-4.6L8 6l-6 6 6 6 1.4-1.4zm5.2 0l4.6-4.6-4.6-4.6L16 6l6 6-6 6-1.4-1.4z",
        "bookmark" to "M17 3H7c-1.1 0-1.99.9-1.99 2L5 21l7-3 7 3V5c0-1.1-.9-2-2-2z",
        "place" to "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z",
        "flight" to "M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z",
        "file" to "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm-1 7V3.5L18.5 9H13z",
        "doc" to "M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z",
        "img" to "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
        "vid" to "M18 4l2 4h-3l-2-4h-2l2 4h-3l-2-4H8l2 4H7L5 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4h-4z",
        "aud" to "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z",
        "pdf" to "M20 2H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-8.5 7.5c0 .83-.67 1.5-1.5 1.5H9v2H7.5V7H10c.83 0 1.5.67 1.5 1.5v1zm5 2c0 .83-.67 1.5-1.5 1.5h-2.5V7H15c.83 0 1.5.67 1.5 1.5v3zm4-3H19v1h1.5V11H19v2h-1.5V7h3v1.5zM9 9.5h1v-1H9v1zM4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm10 5.5h1v-3h-1v3z",
        "zip" to "M20.54 5.23l-1.39-1.68C18.88 3.21 18.47 3 18 3H6c-.47 0-.88.21-1.16.55L3.46 5.23C3.17 5.57 3 6.02 3 6.5V19c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6.5c0-.48-.17-.93-.46-1.27zM12 17.5L6.5 12H10v-2h4v2h3.5L12 17.5zM5.12 5l.81-1h12l.94 1H5.12z",
        "apk" to "M17.6 9.48l1.84-3.18c.16-.31.04-.69-.26-.85-.29-.15-.65-.06-.83.22l-1.88 3.24c-2.86-1.21-6.08-1.21-8.94 0L5.65 5.67c-.19-.29-.58-.38-.87-.2-.28.18-.37.54-.22.83L6.4 9.48C3.3 11.25 1.28 14.44 1 18h22c-.28-3.56-2.3-6.75-5.4-8.52zM7 15.25c-.69 0-1.25-.56-1.25-1.25s.56-1.25 1.25-1.25 1.25.56 1.25 1.25-.56 1.25-1.25 1.25zm10 0c-.69 0-1.25-.56-1.25-1.25s.56-1.25 1.25-1.25 1.25.56 1.25 1.25-.56 1.25-1.25 1.25z",
        "check" to "M9 16.2L4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4L9 16.2z",
        "camera" to "M12 15.2a3.2 3.2 0 1 0 0-6.4 3.2 3.2 0 0 0 0 6.4zM9 2L7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2h-3.17L15 2H9z",
        "download" to "M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z",
        "back" to "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
        "close" to "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
    )
    private val cache = HashMap<String, Path>()
    /** Every key that has a Lumen drawing (LumenIcons, outline + stroke) is drawn as such; `raw` = old filled Material paths, only a fallback now. */
    private fun key(k: String) = if (k == "office") "doc" else k   // office files use the document icon
    fun stroke(k: String): Boolean = LumenIcons.D.containsKey(key(k))
    fun path(k: String): Path? {
        cache[k]?.let { return it }
        val s = LumenIcons.D[key(k)] ?: raw[k] ?: return null   // office files use the document icon
        val p = PathParser.createPathFromPathData(s) ?: return null
        cache[k] = p
        return p
    }

    /** Draws icon [k] in a [size] box at (x, y): Lumen outline (round stroke) or the old filled path. Leaves [p] as a plain FILL paint. */
    fun draw(cv: Canvas, p: Paint, k: String, x: Float, y: Float, size: Float, color: Int) {
        val path = path(k) ?: return
        val st = stroke(k)
        if (st) { p.style = Paint.Style.STROKE; p.strokeWidth = LumenIcons.SW; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND } else p.style = Paint.Style.FILL
        p.color = color
        cv.save(); cv.translate(x, y); val s = size / 24f; cv.scale(s, s); cv.drawPath(path, p); cv.restore()
        if (st) { p.style = Paint.Style.FILL; p.strokeCap = Paint.Cap.BUTT; p.strokeJoin = Paint.Join.MITER }
    }
}

/** "New" = modified within the last 60 s (twin of ui.html NEWSEC / isNew). Drawn as a red dot on the row's lead. */
const val NL_NEW_SEC = 60L
fun nlIsNew(mtimeSec: Long): Boolean = mtimeSec > 0 && (System.currentTimeMillis() / 1000 - mtimeSec) < NL_NEW_SEC

private var nlLmJ: String? = null
private var nlLmC: Lumen? = null
/** Cached `Lumen.of` (it parses JSON; onDraw calls this): one parse per palette string. */
private fun nlLm(c: android.content.Context): Lumen {
    val j = AppPal.json(c); val n = nlLmC
    if (n != null && j != null && j === nlLmJ) return n
    return Lumen.of(c).also { nlLmC = it; nlLmJ = j }
}
private fun nlErr(c: android.content.Context): Int = nlLm(c).error

private fun nlDot(cv: Canvas, p: Paint, cx: Float, cy: Float, r: Float, ring: Int, d: Float, col: Int) {
    p.style = Paint.Style.FILL; p.shader = null
    p.color = ring; cv.drawCircle(cx, cy, r + 1.5f * d, p)
    p.color = col; cv.drawCircle(cx, cy, r, p)
}

internal fun ellipsizeFileName(name: String, directory: Boolean, paint: TextPaint, width: Float): String {
    val available = maxOf(0f, width)
    val dot = name.lastIndexOf('.')
    if (directory || dot <= 0 || dot == name.lastIndex) {
        return TextUtils.ellipsize(name, paint, available, TextUtils.TruncateAt.END).toString()
    }
    if (paint.measureText(name) <= available) return name

    val extension = name.substring(dot)
    val stemWidth = available - paint.measureText(extension)
    if (stemWidth < paint.measureText("…")) {
        return TextUtils.ellipsize(name, paint, available, TextUtils.TruncateAt.START).toString()
    }
    val stem = TextUtils.ellipsize(name.substring(0, dot), paint, stemWidth, TextUtils.TruncateAt.END)
    return stem.toString() + extension
}

class NlRow(
    val nm: String, val dir: Boolean, val k: String, var a: String, val b: String,
    val badge: String?, val badgeCol: Int, val dup: Boolean,
    val path: String?, val size: Long, val mtime: Long,
    val gal: Boolean = false,           // video-gallery cell (drawn by NlGalView, several per adapter row)
    val dev: String = "local",          // endpoint the row belongs to ("local", a peer id, "smb:...")
    val hit: Boolean = false,           // subfolder-search hit (tap = go to that path, not "enter the folder shown here")
    val fresh: Boolean = false,         // modified within the last 60 s: red dot on the lead (ui.html isNew / `w`)
    val hid: Boolean = false,           // hidden item shown because "Show hidden files" is on: drawn faded (ui.html `x`)
    val fcol: Int = 0                   // custom folder colour (ARGB, ui.html `fc`; 0 = the classic tan folder)
) {
    val thumbKey: String? = if (path == null) null else "$dev|$path|$size|$mtime"
}

class NlPal(private val j: JSONObject) {
    private fun c(n: String) = j.optLong(n).toInt()
    val card = c("card"); val bg = c("bg"); val fg = c("fg"); val mut = c("mut"); val dim = c("dim"); val bd = c("bd"); val sel = c("sel")
    val onsel = c("onsel"); val hov = c("hov"); val ac = c("ac"); val onac = c("onac"); val warn = c("warn"); val cont = c("cont"); val tl = c("tl")
    // gradient themes only (0 = flat theme): list bg, surfaces (sheets / drawer / dialogs), selection, header; highlight + dark divider line
    val gt = c("gt"); val gb = c("gb"); val ct = c("ct"); val cb = c("cb"); val st = c("st"); val sb = c("sb"); val ht = c("ht"); val hb = c("hb"); val hl = c("hl"); val dv = c("dv")
    val kc = HashMap<String, Int>(); val kb = HashMap<String, Int>()
    init {
        val k = j.optJSONObject("k")
        if (k != null) for (n in k.keys()) { val a = k.getJSONArray(n); kc[n] = a.getLong(0).toInt(); kb[n] = a.getLong(1).toInt() }
    }
}

/** Overlay over the WebView: touches outside the list (or inside "holes" such as the FAB / toast) go to the WebView. */
class NlOverlay(c: Context, private val web: WebView) : FrameLayout(c) {
    companion object { @Volatile var downX = -1f; @Volatile var downY = -1f }   // Lumen Part 16: last touch-down (screen px), origin of the viewer's grow-from-thumbnail animation
    val listRect = RectF()
    val headRect = RectF()  // path bar + tool row (NlHeadView); empty = not shown natively
    var holes: List<RectF> = emptyList()
    var dim = 0f            // 0..1 black veil over the list (drawer scrim / dialog scrim in the page)
    var passAll = false     // true while a drawer/dialog is open: every touch belongs to the page
    private var toWeb = false
    private val veil = Paint()

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            downX = ev.rawX; downY = ev.rawY
            val x = ev.x; val y = ev.y
            toWeb = passAll || (!listRect.contains(x, y) && !headRect.contains(x, y)) || holes.any { it.contains(x, y) }
        }
        return if (toWeb) web.dispatchTouchEvent(ev) else super.dispatchTouchEvent(ev)
    }

    override fun dispatchDraw(c: Canvas) {
        c.save()
        for (h in holes) c.clipRect(h, Region.Op.DIFFERENCE)
        super.dispatchDraw(c)
        if (dim > 0f) { veil.color = Color.argb((dim * 255f).toInt().coerceIn(0, 255), 0, 0, 0); c.drawRect(listRect, veil); if (!headRect.isEmpty) c.drawRect(headRect, veil) }
        c.restore()
    }
}

/**
 * "Paper peek" folder in a 100 x 81 unit box; shared by the grid cards and every list view.
 * Back plate (with a tab, darker shade) -> two paper sheets peeking out (grey-cream, then cream) -> front plate = the colour.
 * `tint` = folder colour (ARGB): the user's Style colour, else DEFAULT (theme primary). Page twin: ui.html `foldMk()`.
 */
object NlClassicFolder {
    private val BACK = Path().apply {
        moveTo(0f, 9f); quadTo(0f, 0f, 9f, 0f); lineTo(34.5f, 0f); lineTo(42f, 8f)
        lineTo(89f, 8f); quadTo(100f, 8f, 100f, 19f); lineTo(100f, 73f); quadTo(100f, 81f, 92f, 81f)
        lineTo(8f, 81f); quadTo(0f, 81f, 0f, 73f); close()
    }
    private val PAPER1 = Path().apply { addRoundRect(RectF(12.7f, 6.3f, 87.3f, 32f), 2.5f, 2.5f, Path.Direction.CW) }
    private val PAPER2 = Path().apply { addRoundRect(RectF(7.9f, 14f, 92.1f, 32f), 2f, 2f, Path.Direction.CW) }
    private val FRONT = Path().apply {
        moveTo(0f, 32f); quadTo(0f, 26.7f, 5f, 26.7f); lineTo(95f, 26.7f); quadTo(100f, 26.7f, 100f, 32f); lineTo(100f, 73f)
        quadTo(100f, 81f, 92f, 81f); lineTo(8f, 81f); quadTo(0f, 81f, 0f, 73f); close()
    }
    const val W = 100f
    const val H = 81f
    private val PAPER_BACK = 0xFFE7D5C7.toInt()
    private val PAPER_FRONT = 0xFFFEF7ED.toInt()
    /** Default folder colour = the theme primary (spec 4.5), in both editions; Ember light primary until the page has sent its palette. ui.html uses `var(--primary)` too. */
    @Volatile var themeDefault: Int = 0   // Lumen primary of the current theme (set from MainActivity.nlPalette); 0 = not known yet
    val DEFAULT: Int get() = if (themeDefault != 0) themeDefault else 0xFFC25100.toInt()

    private fun shade(c: Int, f: Float): Int = Color.argb(255, (Color.red(c) * f).toInt().coerceIn(0, 255), (Color.green(c) * f).toInt().coerceIn(0, 255), (Color.blue(c) * f).toInt().coerceIn(0, 255))

    /** Draws the folder with its top-left corner at (ox, oy); `k` = canvas px per unit. `tint` 0 = DEFAULT. */
    fun draw(cv: Canvas, p: Paint, rf: RectF, ox: Float, oy: Float, k: Float, tint: Int = 0) {
        val base = if (tint != 0) tint or (0xFF shl 24) else DEFAULT
        cv.save(); cv.translate(ox, oy); cv.scale(k, k)
        p.style = Paint.Style.FILL; p.shader = null; p.strokeCap = Paint.Cap.BUTT
        p.color = shade(base, .78f); cv.drawPath(BACK, p)
        p.color = PAPER_BACK; cv.drawPath(PAPER1, p)
        p.color = PAPER_FRONT; cv.drawPath(PAPER2, p)
        p.color = base; cv.drawPath(FRONT, p)
        cv.restore()
    }
}

/** One row, custom drawn (no child views: cheap to create, cheap to scroll). */
class NlRowView(c: Context, private var d: Float) : View(c) {
    var row: NlRow? = null
    var pal: NlPal? = null
    var isSel = false
    var thumb: Bitmap? = null
    val thumbR = RectF(); var thumbRad = 0f   // 4f M7 b: where the thumbnail was drawn last (view coords) + its corner radius, read by the viewer launch
    var dur: String? = null
    var compact = false
    var large = false      // big-thumbnail list (ui.html #list.t-lg): row 84, lead 76x68
    var medium = false     // medium thumbnails (ui.html #list.t-md): row 72, lead 62x56

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val nameP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.med() }, LumenTypography.TITLE_M, d)
    private val smallP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.reg() }, LumenTypography.BODY_M, d, digits = true)   // sizes / dates / counts: tabular figures (spec 7)
    private val dupP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.semi() }, LumenTypography.LABEL_S, d)
    private val dubP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.semi() }, LumenTypography.LABEL_S, d, digits = true)
    private val rf = RectF()
    private val src = Rect()
    private val clip = Path()
    private val rpl = NlRpl(this)      // Lumen 4d N9: press ripple
    private val flip = NlFlip(this)    // Lumen 4d N10: selection check-circle flip
    private var ell: String? = null
    private var ellFor: NlRow? = null
    private var ellW = -1f

    /** Hidden items (dot-names, hidden flag, Hide button) are drawn faded so they stand out when "Show hidden files" is on. */
    override fun draw(cv: Canvas) {
        if (row?.hid == true) { val n = cv.saveLayerAlpha(0f, 0f, width.toFloat(), height.toFloat(), 110); super.draw(cv); cv.restoreToCount(n) } else super.draw(cv)
    }

    private var paintTextScale = UiScale.tf
    fun densityChanged(value: Float) {
        if (kotlin.math.abs(value - d) < 0.001f && paintTextScale == UiScale.tf) return
        d = value; paintTextScale = UiScale.tf
        LumenTypography.paint(nameP, LumenTypography.TITLE_M, d)
        LumenTypography.paint(smallP, LumenTypography.BODY_M, d)
        LumenTypography.paint(dupP, LumenTypography.LABEL_S, d)
        LumenTypography.paint(dubP, LumenTypography.LABEL_S, d)
        ell = null
        requestLayout(); invalidate()
    }

    fun bind(r: NlRow, pl: NlPal, sel: Boolean, cp: Boolean, lg: Boolean, md: Boolean = false) {
        if (cp != compact || lg != large || md != medium) { compact = cp; large = lg; medium = md; requestLayout() }
        if ((r.k == "hdr") != (row?.k == "hdr")) requestLayout()
        if (row === r) { if (sel != isSel) flip.start() } else { flip.cancel(); rpl.reset() }
        row = r; pal = pl; isSel = sel; thumb = null; dur = null; ell = null; NlA11y.apply(this, r, sel); invalidate()
    }

    override fun setPressed(pressed: Boolean) { super.setPressed(pressed); invalidate() }

    override fun onTouchEvent(e: MotionEvent): Boolean { rpl.touch(e); return super.onTouchEvent(e) }

    override fun onMeasure(w: Int, h: Int) {
        val base = if (row?.k == "hdr") 38f else if (compact) 48f else if (large) 84f else if (medium) 72f else 60f
        val nameLine = LumenTypography.linePx(nameP, LumenTypography.TITLE_M, d)
        val details = LumenTypography.linePx(smallP, LumenTypography.BODY_M, d)
        val textBlock = when {
            row?.k == "hdr" -> details
            compact && UiScale.tf < 1.3f -> maxOf(nameLine, details)
            else -> nameLine + details
        }
        setMeasuredDimension(MeasureSpec.getSize(w), Math.round(nlRowHeight(base, textBlock, d)))
    }

    private fun icon(k: String, x: Float, y: Float, size: Float, color: Int, cv: Canvas) {
        NlIcons.draw(cv, p, if (NlIcons.path(k) != null) k else "file", x, y, size, color)
    }

    override fun onDraw(cv: Canvas) {
        val r = row ?: return
        val pl = pal ?: return
        val w = width.toFloat(); val h = height.toFloat()
        p.style = Paint.Style.FILL
        if (r.k == "hdr") {   // "In subfolders (N)" search header: text only, padding 14/16/6, 13px muted
            smallP.color = pl.mut
            val f = smallP.fontMetrics
            val t = TextUtils.ellipsize(r.nm, smallP, maxOf(0f, w - 32f * d), TextUtils.TruncateAt.END).toString()
            cv.drawText(t, 16f * d, (h - f.descent - f.ascent) / 2f, smallP)
            return
        }
        if (isSel) {
            val gsel = isSel && pl.st != 0
            if (gsel) { p.color = Color.WHITE; p.shader = LinearGradient(0f, 1f * d, 0f, h - 3f * d, pl.st, pl.sb, Shader.TileMode.CLAMP) } else p.color = if (isSel) pl.sel else pl.hov
            rf.set(4f * d, 1f * d, w - 4f * d, h - 3f * d); cv.drawRoundRect(rf, 12f * d, 12f * d, p); p.shader = null   // rounded highlight like the grid cells (the 2px divider below stays square)
            if (gsel) {   // Yaru: lit top edge + orange marker on the left
                p.style = Paint.Style.STROKE; p.strokeWidth = d; p.color = pl.hl; rf.set(4.5f * d, 1.5f * d, w - 4.5f * d, h - 3.5f * d); cv.drawRoundRect(rf, 11.5f * d, 11.5f * d, p)
                p.style = Paint.Style.FILL; p.color = pl.ac; rf.set(10f * d, h * 0.28f, 13f * d, h * 0.72f - 2f * d); cv.drawRoundRect(rf, 1.5f * d, 1.5f * d, p)
            }
        }
        rf.set(4f * d, 1f * d, w - 4f * d, h - 3f * d); rpl.draw(cv, rf, 12f * d, if (isSel) pl.onsel else pl.fg)   // Lumen 4d N9: press ripple replaces the flat hover fill
        if (pl.dv != 0) { p.color = pl.dv; cv.drawRect(0f, h - 2f * d, w, h - 1f * d, p); p.color = pl.hl; cv.drawRect(0f, h - 1f * d, w, h, p) }   // engraved two-tone divider (gradient themes)
        else { p.color = pl.bd; val ins = if (compact) 52f else if (large) 100f else if (medium) 84f else 72f; cv.drawRect(ins * d, h - 1f * d, w, h, p) }   // Lumen 12.5: 1 dp divider inset to the text (flat lists)

        val c = compact
        val lg = large && !c
        val md = medium && !c && !lg
        // list: row 60, lead 48x44 from x=10, tile/circle 40, icon 24 | compact: row 44, lead 36x36 from x=8, tile/circle 30, icon 20
        val cy = (h - d) / 2f
        val lcx = (if (c) 26f else if (lg) 48f else if (md) 41f else 34f) * d
        val tile = (if (c) 15f else if (lg) 32f else if (md) 26f else 20f) * d                        // half of the 40 / 30 tile
        val ico = (if (c) 20f else if (lg) 36f else if (md) 30f else 24f) * d
        val leadR = (if (c) 18f else if (lg) 38f else if (md) 31f else 24f) * d                       // half lead width
        val leadB = (if (c) 18f else if (lg) 34f else if (md) 28f else 22f) * d                       // half lead height
        // ---- lead ----
        val flipS = flip.scale()                                  // Lumen 4d N10: 160 ms squeeze, face changes at the half way point
        val leadSel = if (flip.showNew()) isSel else !isSel
        cv.save(); if (flipS != 1f) cv.scale(flipS, 1f, lcx, cy)
        if (leadSel) {
            p.color = pl.ac; cv.drawCircle(lcx, cy, tile, p)
            icon("check", lcx - ico / 2f, cy - ico / 2f, ico, pl.onac, cv)
        } else if (r.dir) {
            val fw = (if (c) 34f else if (lg) 68f else if (md) 54f else 40f) * d; val fh = (if (c) 29f else if (lg) 58f else if (md) 46f else 34f) * d
            val fk = Math.min(fw / NlClassicFolder.W, fh / NlClassicFolder.H)       // classic folder, centred in the old folder box
            NlClassicFolder.draw(cv, p, rf, lcx - NlClassicFolder.W * fk / 2f, cy - NlClassicFolder.H * fk / 2f, fk, if (r.fcol != 0) r.fcol else NlClassicFolder.DEFAULT)
            r.badge?.let { g ->
                val bs = (if (c) 15f else 24f) * d; val bi = (if (c) 11f else 16f) * d
                val bottom = cy + leadB + (if (c) 2f else 1f) * d; val top = bottom - bs
                p.color = LumenScrim.SHADOW; rf.set(lcx - bs / 2f - d, top - d, lcx + bs / 2f + d, bottom + d); cv.drawRoundRect(rf, (if (c) 5f else 6f) * d, (if (c) 5f else 6f) * d, p)
                p.color = Color.WHITE; rf.set(lcx - bs / 2f, top, lcx + bs / 2f, bottom); cv.drawRoundRect(rf, (if (c) 4f else 5f) * d, (if (c) 4f else 5f) * d, p)
                icon(g, lcx - bi / 2f, top + (bs - bi) / 2f, bi, r.badgeCol, cv)
            }
        } else {
            val bm = thumb
            if (bm != null) {
                val hw = (if (c) 14f else if (lg) 34f else if (md) 27f else 20f) * d; val hh = (if (c) 15f else if (lg) 31f else if (md) 25f else 19f) * d   // lead minus 8 / minus 6 px
                val L = lcx - hw; val T = cy - hh; val R = lcx + hw; val B = cy + hh
                val dw = R - L; val dh = B - T
                val sc = Math.max(dw / bm.width, dh / bm.height)
                val sw = (dw / sc).toInt(); val sh = (dh / sc).toInt()
                src.set((bm.width - sw) / 2, (bm.height - sh) / 2, (bm.width - sw) / 2 + sw, (bm.height - sh) / 2 + sh)
                rf.set(L, T, R, B); thumbR.set(rf); thumbRad = 12f * d
                clip.reset(); clip.addRoundRect(rf, 12f * d, 12f * d, Path.Direction.CW)
                cv.save(); cv.clipPath(clip); p.color = Color.WHITE; cv.drawBitmap(bm, src, rf, p); cv.restore()
                dur?.let { t ->
                    val tw = dubP.measureText(t) + 8f * d
                    val right = lcx + leadR - 3f * d; val bottom = cy + leadB - 3f * d
                    val badgeHeight = LumenTypography.linePx(dubP, LumenTypography.LABEL_S, d)
                    p.color = LumenScrim.CAPTION; rf.set(right - tw, bottom - badgeHeight, right, bottom); cv.drawRoundRect(rf, 7f * d, 7f * d, p)
                    dubP.color = Color.WHITE
                    val fm = dubP.fontMetrics
                    cv.drawText(t, right - tw + 4f * d, bottom - badgeHeight / 2f - (fm.ascent + fm.descent) / 2f, dubP)
                }
            } else {
                NlFileIcons.draw(cv, r.nm, r.k, lcx - tile, cy - tile, tile * 2f, LumenCategory.of(context), d)   // Lumen 11.6: category gradient tile + glyph (+ extension from 64 dp)
            }
        }
        cv.restore()
        if (r.fresh && !isSel) { val o = (if (c) 2f else 3f) * d; nlDot(cv, p, lcx - tile + o, cy - tile + o, (if (c) 4f else 5f) * d, pl.bg, d, nlErr(context)) }
        // ---- texts ----
        val xr = w - 14f * d
        nameP.color = if (isSel) pl.onsel else pl.fg
        smallP.color = if (isSel) pl.onsel else pl.mut
        var dupW = 0f
        if (r.dup) { dupP.color = nlLm(context).onWarning; dupW = dupP.measureText("duplicate?") + 12f * d }   // text on the warning pill (contrast-tested slot; was a fixed brown)
        val fn = nameP.fontMetrics; val fs = smallP.fontMetrics
        val duplicateHalf = maxOf(7.7f * d, (dupP.descent() - dupP.ascent()) / 2f + 2f * d)
        if (c && UiScale.tf < 1.3f) {
            // compact: one line  [name .......... small]   (name flex 1, small flex none, gap 10)
            val x0 = 54f * d
            val aTxt = TextUtils.ellipsize(r.a, smallP, Math.max(0f, (xr - x0) * 0.45f), TextUtils.TruncateAt.END).toString()
            val sw = smallP.measureText(aTxt)
            val avail = xr - x0 - sw - 10f * d - (if (r.dup) dupW + 6f * d else 0f)
            if (ell == null || ellFor !== r || ellW != avail) { ell = ellipsizeFileName(r.nm, r.dir, nameP, avail); ellFor = r; ellW = avail }
            cv.drawText(ell!!, x0, cy - (fn.ascent + fn.descent) / 2f, nameP)
            if (r.dup) {
                val bx = x0 + nameP.measureText(ell!!) + 6f * d
                p.color = pl.warn; rf.set(bx, cy - duplicateHalf, bx + dupW, cy + duplicateHalf); cv.drawRoundRect(rf, 8f * d, 8f * d, p)
                val fd = dupP.fontMetrics
                cv.drawText("duplicate?", bx + 6f * d, cy - (fd.ascent + fd.descent) / 2f, dupP)
            }
            cv.drawText(aTxt, xr - sw, cy - (fs.ascent + fs.descent) / 2f, smallP)
            return
        }
        val x0 = (if (c) 54f else if (lg) 98f else if (md) 84f else 70f) * d
        val nameLine = LumenTypography.linePx(nameP, LumenTypography.TITLE_M, d)
        val detailsLine = LumenTypography.linePx(smallP, LumenTypography.BODY_M, d)
        val top = cy - (nameLine + detailsLine) / 2f
        val avail = xr - x0 - (if (r.dup) dupW + 6f * d else 0f)
        if (ell == null || ellFor !== r || ellW != avail) { ell = ellipsizeFileName(r.nm, r.dir, nameP, avail); ellFor = r; ellW = avail }
        val base1 = top + (nameLine - (fn.descent - fn.ascent)) / 2f - fn.ascent
        cv.drawText(ell!!, x0, base1, nameP)
        if (r.dup) {
            val bx = x0 + nameP.measureText(ell!!) + 6f * d; val mid = top + nameLine / 2f
            p.color = pl.warn; rf.set(bx, mid - duplicateHalf, bx + dupW, mid + duplicateHalf); cv.drawRoundRect(rf, 8f * d, 8f * d, p)
            val fd = dupP.fontMetrics
            cv.drawText("duplicate?", bx + 6f * d, mid - (fd.ascent + fd.descent) / 2f, dupP)
        }
        val base2 = top + nameLine + (detailsLine - (fs.descent - fs.ascent)) / 2f - fs.ascent
        val line = xr - x0
        val aTxt = TextUtils.ellipsize(r.a, smallP, maxOf(0f, line), TextUtils.TruncateAt.END).toString()
        cv.drawText(aTxt, x0, base2, smallP)
        if (r.b.isNotEmpty()) {
            // narrow window: drop the time ("May 12, 2026, 06:54 PM" -> "May 12, 2026"), then ellipsize, then hide
            val room = line - smallP.measureText(aTxt) - 12f * d
            var b = r.b
            if (smallP.measureText(b) > room) b = b.substringBeforeLast(", ", b)
            if (smallP.measureText(b) > room) b = if (room < 28f * d) "" else TextUtils.ellipsize(b, smallP, room, TextUtils.TruncateAt.END).toString()
            if (b.isNotEmpty()) cv.drawText(b, xr - smallP.measureText(b), base2, smallP)
        }
    }
}

/**
 * One grid card (ui.html #list.v-grid .row), dense and frameless like a classic file-manager grid:
 * a square icon area as wide as the card, the name below (max 2 lines, centred, 17 sp) and nothing else (no count / size line).
 * Folders and files without a thumbnail are vector icons drawn in a 100-unit box (folder with paper sheets, grey page with a folded
 * corner and a white type badge); pictures / videos are rounded-square thumbnails. A card only gets a tint while selected.
 * Picture-only cards of an image folder (bare) keep their own frame.
 */
class NlGridView(c: Context, private var d: Float) : View(c) {
    /** Grid column count, set by NativeList at bind: thumbnail corner radius follows spec 8.2 (r.m up to 3 columns, r.s at 4-5, r.xs at 6-8; bare image cards +3). */
    var cols = 2
    private fun thumbCorner(): Float = (when { cols <= 3 -> 12f; cols <= 5 -> 8f; else -> 4f }) + (if (bare) 3f else 0f)
    var row: NlRow? = null
    var pal: NlPal? = null
    var isSel = false
    var selMode = false
    var thumb: Bitmap? = null
    val thumbR = RectF(); var thumbRad = 0f   // 4f M7 b
    var dur: String? = null
    private val rpl = NlRpl(this)      // Lumen 4d N9: press ripple
    override fun onTouchEvent(e: MotionEvent): Boolean { rpl.touch(e); return super.onTouchEvent(e) }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val nameP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.med() }, LumenTypography.TITLE_M, d)
    private val dupP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.semi() }, LumenTypography.LABEL_S, d)
    private val dubP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.semi() }, LumenTypography.LABEL_S, d, digits = true)
    private val rf = RectF()
    private val src = Rect()
    private val clip = Path()
    private var lines: List<String> = listOf("")
    private var dupInline = false
    private var dupOwn = false
    private var layRow: NlRow? = null
    private var layW = -1

    var tall = 1f          // height of the thumb area relative to its width (2-column / folded layout: taller cards)
        set(v) { if (field != v) { field = v; requestLayout() } }
    var bare = false       // picture-only card of an image folder: no padding, no caption (ui.html #list.imgf .row.im)

    private companion object {
        // file page (100 x 127.7 unit box) with the folded top-right corner
        val PAGE = Path().apply {
            moveTo(7.4f, 0f); lineTo(70.3f, 0f); lineTo(100f, 29.7f); lineTo(100f, 120.3f); quadTo(100f, 127.7f, 92.6f, 127.7f)
            lineTo(7.4f, 127.7f); quadTo(0f, 127.7f, 0f, 120.3f); lineTo(0f, 7.4f); quadTo(0f, 0f, 7.4f, 0f); close()
        }
        val FOLD = Path().apply { moveTo(70.3f, 0f); lineTo(100f, 29.7f); lineTo(77.7f, 29.7f); quadTo(70.3f, 29.7f, 70.3f, 22.3f); close() }
    }

    /** Hidden items (dot-names, hidden flag, Hide button) are drawn faded so they stand out when "Show hidden files" is on. */
    override fun draw(cv: Canvas) {
        if (row?.hid == true) { val n = cv.saveLayerAlpha(0f, 0f, width.toFloat(), height.toFloat(), 110); super.draw(cv); cv.restoreToCount(n) } else super.draw(cv)
    }

    private var paintTextScale = UiScale.tf
    fun densityChanged(value: Float) {
        if (kotlin.math.abs(value - d) < 0.001f && paintTextScale == UiScale.tf) return
        d = value; paintTextScale = UiScale.tf
        LumenTypography.paint(nameP, LumenTypography.TITLE_M, d)
        LumenTypography.paint(dupP, LumenTypography.LABEL_S, d)
        LumenTypography.paint(dubP, LumenTypography.LABEL_S, d)
        layRow = null
        requestLayout(); invalidate()
    }

    fun bind(r: NlRow, pl: NlPal, sel: Boolean, selm: Boolean, bare: Boolean = false) {
        if (row !== r) rpl.reset()
        row = r; pal = pl; isSel = sel; selMode = selm; this.bare = bare; thumb = null; dur = null; layRow = null; NlA11y.apply(this, r, sel); invalidate()
    }

    private fun prep(w: Int) {
        val r = row ?: return
        if (layRow === r && layW == w) return
        layRow = r; layW = w
        val tw = w - 2f * d
        val sl = StaticLayout(r.nm, nameP, Math.max(1, tw.toInt()), Layout.Alignment.ALIGN_NORMAL, 1f, 0f, false)
        val n = Math.min(2, sl.lineCount)
        val out = ArrayList<String>()
        for (i in 0 until n) {
            val st = sl.getLineStart(i); val en = sl.getLineEnd(i)
            out.add(if (i == n - 1 && sl.lineCount > n) ellipsizeFileName(r.nm.substring(st), r.dir, nameP, tw)
                    else r.nm.substring(st, en).trimEnd('\n', ' '))
        }
        if (out.isEmpty()) out.add("")
        lines = out
        dupInline = false; dupOwn = false
        if (r.dup) {
            val dw = dupP.measureText("duplicate?") + 12f * d
            if (nameP.measureText(out.last()) + 6f * d + dw <= tw) dupInline = true else if (out.size < 2) dupOwn = true
        }
    }

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val w = MeasureSpec.getSize(wSpec)
        if (bare) { setMeasuredDimension(w, Math.round(w * tall)); return }
        prep(w)
        // every card has the same height: 3 dp + square icon area + 2 dp + two name lines + 2 dp
        setMeasuredDimension(w, Math.round(3f * d + (w - 6f * d) * tall + 2f * d + 2f * LumenTypography.linePx(nameP, LumenTypography.TITLE_M, d) + 2f * d))
    }

    private fun icon(k: String, x: Float, y: Float, size: Float, color: Int, cv: Canvas) {
        NlIcons.draw(cv, p, if (NlIcons.path(k) != null) k else "file", x, y, size, color)
    }

    /** Paper-peek folder: paper sheets peeking over the front panel; `k` = canvas px per unit (folder is 100 units wide). The optional category badge hangs over the lower front. */
    private fun folder(cv: Canvas, ox: Float, oy: Float, k: Float, badge: String?, badgeCol: Int, tint: Int = 0) {
        NlClassicFolder.draw(cv, p, rf, ox, oy, k, tint)
        cv.save(); cv.translate(ox, oy); cv.scale(k, k)
        if (badge != null) {
            rf.set(23f, 41f, 73.7f, 91.7f)
            val lm = nlLm(context)   // badge plate = theme surfaceHi + edge (was fixed white / grey, pastel glyphs of dark themes vanished on white)
            p.style = Paint.Style.FILL; p.color = lm.surfaceHi; cv.drawRoundRect(rf, 5.5f, 5.5f, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 0.5f; p.color = lm.edge; cv.drawRoundRect(rf, 5.5f, 5.5f, p)
            icon(badge, 48.35f - 16.9f, 66.35f - 16.9f, 33.8f, badgeCol, cv)
        }
        cv.restore()
    }

    /** File without a thumbnail (Lumen N3): the category gradient tile with glyph + extension (spec 11.6 "Grid file"), 100 units wide, centred in the page-shaped 100 x 127 slot. `d / k` makes the 64 dp "show the extension" test work in unit space. */
    private fun page(cv: Canvas, ox: Float, oy: Float, k: Float, kind: String, name: String) {
        cv.save(); cv.translate(ox, oy); cv.scale(k, k)
        NlFileIcons.draw(cv, name, kind, 0f, 13.5f, 100f, LumenCategory.of(context), d / k)
        cv.restore()
    }

    override fun onDraw(cv: Canvas) {
        val r = row ?: return
        val pl = pal ?: return
        val w = width.toFloat(); val h = height.toFloat()
        val bareRadius = if (bare) LumenRadius.l(context) * d else 0f
        if (bare) {
            p.style = Paint.Style.FILL; p.color = pl.bg; rf.set(0f, 0f, w, h); cv.drawRoundRect(rf, bareRadius, bareRadius, p)
            val borderRadius = maxOf(0f, bareRadius - d / 2f)
            p.style = Paint.Style.STROKE; p.strokeWidth = d; p.color = pl.bd; rf.set(d / 2f, d / 2f, w - d / 2f, h - d / 2f); cv.drawRoundRect(rf, borderRadius, borderRadius, p)
        } else if (isSel) {
            p.style = Paint.Style.FILL; p.color = pl.sel; rf.set(0f, 0f, w, h); cv.drawRoundRect(rf, 12f * d, 12f * d, p)
        }
        rf.set(0f, 0f, w, h); rpl.draw(cv, rf, if (bare) bareRadius else 12f * d, if (isSel) pl.onsel else pl.fg)
        p.style = Paint.Style.FILL
        val s = if (bare) w - 2f * d else w - 6f * d; val lx = if (bare) d else 3f * d; val ly = if (bare) d else 3f * d
        val sh = if (bare) h - 2f * d else s * tall
        val cx = lx + s / 2f; val cy = ly + sh / 2f
        // ---- lead ----
        if (r.dir) {
            val k = s / 100f
            folder(cv, lx, cy - (NlClassicFolder.H / 2f) * k, k, r.badge, r.badgeCol, if (r.fcol != 0) r.fcol else NlClassicFolder.DEFAULT)
        } else {
            val bm = thumb
            if (bm != null) {
                val sc = Math.max(s / bm.width, sh / bm.height)
                val sw = (s / sc).toInt(); val shh = (sh / sc).toInt()
                src.set((bm.width - sw) / 2, (bm.height - shh) / 2, (bm.width - sw) / 2 + sw, (bm.height - shh) / 2 + shh)
                rf.set(lx, ly, lx + s, ly + sh)
                if (isSel && !bare) rf.inset(s * 0.06f, sh * 0.06f)   // Lumen 8.2: a selected thumbnail shrinks to 88 % (the selection tint shows around it)
                thumbR.set(rf); thumbRad = thumbCorner() * d
                clip.reset(); clip.addRoundRect(rf, thumbCorner() * d, thumbCorner() * d, Path.Direction.CW)
                cv.save(); cv.clipPath(clip); p.color = Color.WHITE; cv.drawBitmap(bm, src, rf, p); cv.restore()
                dur?.let { t ->
                    val tw = dubP.measureText(t) + 8f * d
                    val right = lx + s - 3f * d; val bottom = ly + sh - 3f * d
                    val badgeHeight = LumenTypography.linePx(dubP, LumenTypography.LABEL_S, d)
                    p.color = LumenScrim.CAPTION; rf.set(right - tw, bottom - badgeHeight, right, bottom); cv.drawRoundRect(rf, 7f * d, 7f * d, p)
                    dubP.color = Color.WHITE
                    val fm = dubP.fontMetrics
                    cv.drawText(t, right - tw + 4f * d, bottom - badgeHeight / 2f - (fm.ascent + fm.descent) / 2f, dubP)
                }
            } else {
                val k = 0.93f * s / 120.3f
                page(cv, lx + (s - 120.3f * k) / 2f + 20.3f * k, cy - 127.7f * k / 2f, k, r.k, r.nm)
            }
        }
        p.style = Paint.Style.FILL
        if (r.fresh) nlDot(cv, p, lx + 9f * d, ly + 9f * d, 5.5f * d, Color.WHITE, d, nlErr(context))
        // ---- check circle (top 5, right 5, 24px) ----
        val kx = lx + s - 5f * d - 12f * d; val ky = ly + 5f * d + 12f * d
        if (isSel) {
            p.style = Paint.Style.FILL
            p.color = 0x26000000; cv.drawCircle(kx, ky + d, 14.5f * d, p)
            p.color = Color.WHITE; cv.drawCircle(kx, ky, 14f * d, p)
            p.color = pl.ac; cv.drawCircle(kx, ky, 12f * d, p)
            icon("check", kx - 8f * d, ky - 8f * d, 16f * d, pl.onac, cv)
        } else if (selMode) {
            p.style = Paint.Style.FILL; p.color = LumenScrim.SHADOW; cv.drawCircle(kx, ky, 12f * d, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f * d; p.color = Color.WHITE; cv.drawCircle(kx, ky, 11f * d, p)
            p.style = Paint.Style.FILL
        }
        if (bare) return
        // ---- name (up to two lines, centred) ----
        val fn = nameP.fontMetrics
        nameP.color = if (isSel) pl.onsel else pl.fg
        var y = ly + sh + 2f * d
        val lh = LumenTypography.linePx(nameP, LumenTypography.TITLE_M, d)
        val badge = TextUtils.ellipsize("duplicate?", dupP, maxOf(0f, w - 12f * d), TextUtils.TruncateAt.END).toString()
        val dw = dupP.measureText(badge) + 12f * d
        fun pill(x: Float, mid: Float) {
            val half = LumenTypography.linePx(dupP, LumenTypography.LABEL_S, d) / 2f
            p.style = Paint.Style.FILL; p.color = pl.warn; rf.set(x, mid - half, x + dw, mid + half); cv.drawRoundRect(rf, 8f * d, 8f * d, p)
            dupP.color = nlLm(context).onWarning
            val fd = dupP.fontMetrics
            cv.drawText(badge, x + 6f * d, mid - (fd.ascent + fd.descent) / 2f, dupP)
        }
        for ((i, ln) in lines.withIndex()) {
            val base = y + (lh - (fn.descent - fn.ascent)) / 2f - fn.ascent
            val lw = nameP.measureText(ln)
            if (dupInline && i == lines.size - 1) {
                val x = (w - (lw + 6f * d + dw)) / 2f
                cv.drawText(ln, x, base, nameP); pill(x + lw + 6f * d, y + lh / 2f)
            } else cv.drawText(ln, (w - lw) / 2f, base, nameP)
            y += lh
        }
        if (dupOwn) pill((w - dw) / 2f, y + lh / 2f)
    }
}

/**
 * One row of the video gallery (ui.html .gal / .vc): `cols` square cells (3, 5 from 600 dp), 4 dp gap, 4 dp padding, radius 8.
 * Each cell: --k-vid-b background, centred video icon (36, 70 %) until the thumbnail arrives, name on a top gradient (11),
 * play dot bottom-left (22), duration pill bottom-right, select circle top-right (24, white ring) like the grid card.
 * Touches are handled here (several cells per view): onTap / onLong get the index in the combined row list.
 */
class NlGalView(c: Context, private var d: Float) : View(c) {
    var cells: List<NlRow> = emptyList()
    var first = 0
    var cols = 3
    var pal: NlPal? = null
    var sel: Set<Int> = emptySet()
    var selMode = false
    var last = false
    var onTap: ((Int) -> Unit)? = null
    var onLong: ((Int) -> Unit)? = null

    private val th = arrayOfNulls<Bitmap>(5)
    private val du = arrayOfNulls<String>(5)
    private var pressed = -1
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val nameP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.reg() }, LumenTypography.BODY_S, d)
    private val dubP = LumenTypography.paint(TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fnt.semi() }, LumenTypography.LABEL_S, d, digits = true)
    private val rf = RectF()
    private val src = Rect()
    private val clip = Path()
    private val rpl = NlRpl(this)      // Lumen 4e N9: press ripple per cell (replaces the flat 15 % black press fill)
    private var rplCell = -1

    private val gd = GestureDetector(c, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean { pressed = hit(e.x, e.y); invalidate(); return true }
        override fun onSingleTapUp(e: MotionEvent): Boolean { val i = hit(e.x, e.y); if (i >= 0) onTap?.invoke(first + i); return true }
        override fun onLongPress(e: MotionEvent) {
            val i = hit(e.x, e.y)
            if (i >= 0) { Haptics.view(this@NlGalView, "long"); onLong?.invoke(first + i) }
        }
    })

    // A1 (Part 4a): several cells share one view, so every cell is a virtual TalkBack button (name, folder / file, selected state; tap and long press)
    private val ebt = object : androidx.customview.widget.ExploreByTouchHelper(this) {
        override fun getVirtualViewAt(x: Float, y: Float): Int { val i = hit(x, y); return if (i >= 0) i else INVALID_ID }
        override fun getVisibleVirtualViews(ids: MutableList<Int>) { for (i in cells.indices) ids.add(i) }
        override fun onPopulateNodeForVirtualView(i: Int, n: androidx.core.view.accessibility.AccessibilityNodeInfoCompat) {
            val r = cells.getOrNull(i) ?: return
            val cs = cell(width.toFloat()); val x = 4f * d + i * (cs + 4f * d); val y = 4f * d
            n.contentDescription = NlA11y.describe(context, r)
            n.className = "android.widget.Button"
            n.isSelected = (first + i) in sel
            n.isClickable = true
            n.isLongClickable = true
            n.stateDescription = if (n.isSelected) context.getString(R.string.lumen_a11y_selected) else null
            n.addAction(androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_CLICK)
            n.addAction(androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat(
                androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_LONG_CLICK,
                context.getString(R.string.lumen_a11y_selection_actions)
            ))
            n.setBoundsInParent(Rect(x.toInt(), y.toInt(), Math.max(x.toInt() + 1, (x + cs).toInt()), Math.max(y.toInt() + 1, (y + cs).toInt())))   // never empty (TalkBack throws)
        }
        override fun onPerformActionForVirtualView(i: Int, action: Int, args: android.os.Bundle?): Boolean {
            if (i !in cells.indices) return false
            return when (action) {
                androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_CLICK -> { onTap?.invoke(first + i); true }
                androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_LONG_CLICK -> { onLong?.invoke(first + i); true }
                else -> false
            }
        }
    }
    init { androidx.core.view.ViewCompat.setAccessibilityDelegate(this, ebt) }
    override fun dispatchHoverEvent(e: MotionEvent): Boolean = ebt.dispatchHoverEvent(e) || super.dispatchHoverEvent(e)
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val index = ebt.keyboardFocusedVirtualViewId
        if (NlA11y.optionsKey(event) && index in cells.indices && onLong != null) {
            onLong?.invoke(first + index)
            return true
        }
        return ebt.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)
    }
    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: android.graphics.Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        ebt.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
    }

    private var paintTextScale = UiScale.tf
    fun densityChanged(value: Float) {
        if (kotlin.math.abs(value - d) < 0.001f && paintTextScale == UiScale.tf) return
        d = value; paintTextScale = UiScale.tf
        LumenTypography.paint(nameP, LumenTypography.BODY_S, d)
        LumenTypography.paint(dubP, LumenTypography.LABEL_S, d)
        requestLayout(); invalidate()
    }

    fun bind(cs: List<NlRow>, firstIdx: Int, columns: Int, pl: NlPal, selected: Set<Int>, selm: Boolean, isLast: Boolean) {
        cells = cs; first = firstIdx; cols = columns; pal = pl; sel = selected; selMode = selm; last = isLast
        ebt.invalidateRoot()
        for (i in th.indices) { th[i] = null; du[i] = null }
        pressed = -1; rpl.reset(); rplCell = -1
        requestLayout(); invalidate()
    }

    fun setThumb(k: Int, bm: Bitmap, dur: String?) { if (k in th.indices) { th[k] = bm; du[k] = dur; invalidate() } }

    /** Lumen M7: exact on-screen cell geometry + bitmap for a video opened from the multi-cell gallery row. */
    fun heroSource(index: Int): Pair<Bitmap, RectF>? {
        val k = index - first
        val bm = th.getOrNull(k) ?: return null
        if (bm.isRecycled || k !in cells.indices || width <= 0) return null
        val cs = cell(width.toFloat())
        val x = 4f * d + k * (cs + 4f * d); val y = 4f * d
        return bm to RectF(x, y, x + cs, y + cs)
    }

    private fun cell(w: Float) = (w - 8f * d - 4f * d * (cols - 1)) / cols

    private fun hit(x: Float, y: Float): Int {
        val cs = cell(width.toFloat())
        if (y < 4f * d || y > 4f * d + cs) return -1
        val k = ((x - 4f * d) / (cs + 4f * d)).toInt()
        if (x < 4f * d || k < 0 || k >= cells.size) return -1
        return if (x <= 4f * d + k * (cs + 4f * d) + cs) k else -1
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) { val i = hit(e.x, e.y); rplCell = i; rpl.reset(); if (i >= 0) rpl.touch(e) }
        else if (rplCell >= 0) rpl.touch(e)
        gd.onTouchEvent(e)
        if (e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_CANCEL) { pressed = -1; invalidate() }
        return true
    }

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val w = MeasureSpec.getSize(wSpec)
        val h = 4f * d + cell(w.toFloat()) + (if (last) 4f * d + d else 0f)
        setMeasuredDimension(w, Math.round(h))
    }

    private fun icon(k: String, x: Float, y: Float, size: Float, color: Int, cv: Canvas) {
        NlIcons.draw(cv, p, k, x, y, size, color)
    }

    override fun onDraw(cv: Canvas) {
        val pl = pal ?: return
        val w = width.toFloat(); val h = height.toFloat()
        val cs = cell(w)
        val cardRadius = LumenRadius.l(context) * d
        for (k in cells.indices) {
            val r = cells[k]
            val x = 4f * d + k * (cs + 4f * d); val y = 4f * d
            val on = (first + k) in sel
            rf.set(x, y, x + cs, y + cs)
            if (r.hid) cv.saveLayerAlpha(rf, 110) else cv.save()
            clip.reset(); clip.addRoundRect(rf, cardRadius, cardRadius, Path.Direction.CW); cv.clipPath(clip)
            p.style = Paint.Style.FILL
            p.color = pl.kb["vid"] ?: pl.kb["file"] ?: 0; p.shader = null; cv.drawRect(rf, p)
            val bm = th[k]
            if (bm != null) {
                val sc = Math.max(cs / bm.width, cs / bm.height)
                val sw = (cs / sc).toInt(); val sh = (cs / sc).toInt()
                src.set((bm.width - sw) / 2, (bm.height - sh) / 2, (bm.width - sw) / 2 + sw, (bm.height - sh) / 2 + sh)
                p.color = Color.WHITE; cv.drawBitmap(bm, src, rf, p)
            } else {
                val kc = pl.kc["vid"] ?: pl.kc["file"] ?: 0
                val a = (0.7f * 255f).toInt()
                val col = Color.argb(a, Color.red(kc), Color.green(kc), Color.blue(kc))
                icon("vid", x + cs / 2f - 18f * d, y + cs / 2f - 18f * d, 36f * d, col, cv)
            }
            val titleHeight = LumenTypography.linePx(nameP, LumenTypography.BODY_S, d)
            val shadeHeight = maxOf(32f * d, titleHeight + 18f * d)
            p.shader = LinearGradient(0f, y, 0f, y + shadeHeight, LumenScrim.CAPTION, 0x00000000, Shader.TileMode.CLAMP)
            rf.set(x, y, x + cs, y + shadeHeight); cv.drawRect(rf, p); p.shader = null
            nameP.color = Color.WHITE
            val tw = cs - (if (r.fresh) 18f else 6f) * d - (if (selMode) 34f else 6f) * d
            val fm = nameP.fontMetrics
            val txt = ellipsizeFileName(r.nm, r.dir, nameP, tw)
            cv.drawText(txt, x + (if (r.fresh) 18f else 6f) * d, y + 14f * d + titleHeight / 2f - (fm.ascent + fm.descent) / 2f, nameP)
            if (r.fresh) nlDot(cv, p, x + 11f * d, y + 21f * d, 4.5f * d, Color.WHITE, d, nlErr(context))
            // play dot
            p.style = Paint.Style.FILL; p.color = LumenScrim.CAPTION
            cv.drawCircle(x + 6f * d + 11f * d, y + cs - 6f * d - 11f * d, 11f * d, p)
            icon("play", x + 6f * d + 11f * d - 8f * d, y + cs - 6f * d - 11f * d - 8f * d, 16f * d, Color.WHITE, cv)
            // duration pill
            du[k]?.let { t ->
                val tw2 = dubP.measureText(t) + 12f * d
                val right = x + cs - 6f * d; val bottom = y + cs - 6f * d
                val badgeHeight = LumenTypography.linePx(dubP, LumenTypography.LABEL_S, d)
                p.color = LumenScrim.CAPTION; rf.set(right - tw2, bottom - badgeHeight, right, bottom); cv.drawRoundRect(rf, 10f * d, 10f * d, p)
                dubP.color = Color.WHITE
                val f2 = dubP.fontMetrics
                cv.drawText(t, right - tw2 + 6f * d, bottom - badgeHeight / 2f - (f2.ascent + f2.descent) / 2f, dubP)
            }
            if (rplCell == k) { rf.set(x, y, x + cs, y + cs); rpl.draw(cv, rf, cardRadius, Color.WHITE) }   // Lumen 4e N9
            cv.restore()
            // select circle (same as the grid card): top 5, right 5, 24
            val kx = x + cs - 5f * d - 12f * d; val ky = y + 5f * d + 12f * d
            if (on) {
                p.style = Paint.Style.FILL
                p.color = 0x26000000; cv.drawCircle(kx, ky + d, 14.5f * d, p)
                p.color = Color.WHITE; cv.drawCircle(kx, ky, 14f * d, p)
                p.color = pl.ac; cv.drawCircle(kx, ky, 12f * d, p)
                icon("check", kx - 8f * d, ky - 8f * d, 16f * d, pl.onac, cv)
            } else if (selMode) {
                p.style = Paint.Style.FILL; p.color = LumenScrim.SHADOW; cv.drawCircle(kx, ky, 12f * d, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 2f * d; p.color = Color.WHITE; cv.drawCircle(kx, ky, 11f * d, p)
                p.style = Paint.Style.FILL
            }
        }
        if (last) { p.style = Paint.Style.FILL; p.color = pl.bd; cv.drawRect(0f, h - 2f * d, w, h, p) }
    }
}

class NativeList(private val act: Activity, private val web: WebView) {
    companion object {
        /** Kill switch: false = the WebView draws the list exactly as before. */
        const val ENABLED = true
        /** Kill switch for the native path bar + tool row (NlHead.kt): false = the HTML rows only. */
        const val HEAD = true
        /** Kill switch for the native search box (NlSearch.kt) and its instant filter: false = the HTML input. */
        const val SEARCH = true
        /** Kill switch for the native Sort / View sheets (NlSheets.kt): false = the page's HTML sheets. */
        const val SHEETS = true

        fun parseRows(json: String, dev: String = "local"): List<NlRow> {
            val a = JSONArray(json); val out = ArrayList<NlRow>(a.length())
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(NlRow(o.getString("n"), o.optInt("d") == 1, o.optString("k", "file"), o.optString("a"), o.optString("b"),
                    if (o.has("g")) o.getString("g") else null, o.optLong("gc").toInt(), o.optInt("u") == 1,
                    if (o.has("p")) o.getString("p") else null, o.optLong("s"), o.optLong("t"), o.optInt("v") == 1, dev, o.optInt("h") == 1, o.optInt("w") == 1, o.optInt("x") == 1, o.optLong("fc").toInt()))
            }
            return out
        }
        fun parseSel(json: String): Set<Int> { val a = JSONArray(json); val s = HashSet<Int>(); for (i in 0 until a.length()) s.add(a.getInt(i)); return s }
    }

    private var d = UiScale.dens(act)
    val overlay = NlOverlay(act, web)
    private val srl = NlPullLayout(act, UiScale.dens(act))   // Lumen 12.18 / 13.5: 70 dp trigger + tick when the pull passes it
    private val rv = RecyclerView(act)
    private val skel = NlSkelView(act, UiScale.dens(act))   // Lumen 4d M7 a: placeholder rows while a tapped folder is still being built
    private val skelRun = Runnable { if (navKey != null) { pal?.let { skel.setBackgroundColor(it.card) }; skel.compact = compact; skel.medium = medium; skel.large = large; skel.visibility = View.VISIBLE; skel.invalidate(); skel.removeCallbacks(skelOffRun); skel.postDelayed(skelOffRun, 4000) } }
    private val skelOffRun = Runnable { skelOff() }   // one removable 4 s timeout: an old one must not hide the skeleton of a later folder
    private fun skelArm() { rv.removeCallbacks(skelRun); rv.postDelayed(skelRun, 180) }      // instant entries never flash it
    private fun skelOff() { rv.removeCallbacks(skelRun); skel.removeCallbacks(skelOffRun); if (skel.visibility != View.GONE) skel.visibility = View.GONE }
    private val sticky = NlStickyView(act, UiScale.dens(act))   // Lumen 4e N11: sticky heading strip (group of the first visible row while scrolling)
    private val sb = PdfScrollBar(act, d)      // fast scroller (drag the thumb that shows while scrolling; the bubble names where you are)
    private var lm: LinearLayoutManager = LinearLayoutManager(act)
    private var gridOn = false
    private var spanN = 1
    private val gap = object : RecyclerView.ItemDecoration() {
        override fun getItemOffsets(out: Rect, v: View, parent: RecyclerView, st: RecyclerView.State) {
            if (parent.getChildAdapterPosition(v) >= galStart) { out.set(0, 0, 0, 0); return }     // gallery rows span the full width
            val o = Math.round(1f * d); out.set(o, o, o, o)
        }
    }
    private var rows: List<NlRow> = emptyList()
    private var galStart = 0            // index of the first gallery cell in `rows` (== rows.size when there is no gallery)
    private var gs = 3                  // gallery columns
    private var sel: Set<Int> = emptySet()
    private var pal: NlPal? = null
    private var palJson = ""
    private var curKey = ""
    private var curSig = 0
    private val states = LinkedHashMap<String, Parcelable>()
    private var lastLay = ""
    private var lastTextScale = UiScale.tf
    private var fabClearance = 0f

    private fun updateListPadding() {
        val edge = if (gridOn) Math.round(2f * d) else 0
        val bottom = edge + Math.round(fabClearance * d)
        if (rv.paddingLeft != edge || rv.paddingTop != edge || rv.paddingRight != edge || rv.paddingBottom != bottom)
            rv.setPadding(edge, edge, edge, bottom)
    }

    private fun updateDensity(value: Float): Boolean {
        if (kotlin.math.abs(value - d) < 0.001f && lastTextScale == UiScale.tf) return false
        d = value; lastTextScale = UiScale.tf
        head.densityChanged(d)
        search.densityChanged(d)
        skel.densityChanged(d)
        sticky.densityChanged(d)
        srl.densityChanged(d)
        sb.densityChanged(d)
        rv.recycledViewPool.clear()
        rv.invalidateItemDecorations()
        ad.notifyDataSetChanged()
        return true
    }
    private data class ReflowAnchor(val row: NlRow, val offset: Int)
    private var viewportAnchor: ReflowAnchor? = null
    private var viewportKey = ""
    private var viewportUntil = 0L

    private fun captureReflowAnchor(): ReflowAnchor? {
        val pos = lm.findFirstVisibleItemPosition()
        val index = com.lanshare.app.core.LumenReflow.rowIndex(pos, galStart, gs, rows.size)
        val row = rows.getOrNull(index) ?: return null
        val view = lm.findViewByPosition(pos) ?: return null
        return ReflowAnchor(row, lm.getDecoratedTop(view) - rv.paddingTop)
    }

    private fun restoreReflowAnchor(anchor: ReflowAnchor?) {
        if (anchor == null) return
        val old = anchor.row
        val index = rows.indexOfFirst {
            it.dev == old.dev && it.path == old.path && it.nm == old.nm &&
                it.dir == old.dir && it.k == old.k && it.gal == old.gal && it.hit == old.hit
        }
        if (index >= 0) lm.scrollToPositionWithOffset(posOf(index), anchor.offset)
    }

    fun beginViewportChange() {
        if (curKey.isEmpty()) return
        // Keep the earliest still-valid anchor across a burst of layout notifications.
        if (viewportKey != curKey || android.os.SystemClock.uptimeMillis() > viewportUntil || viewportAnchor == null) {
            viewportAnchor = captureReflowAnchor()
            viewportKey = curKey
        }
        viewportUntil = android.os.SystemClock.uptimeMillis() + 1200L
        rv.stopScroll()
        rv.animate().cancel()
        rv.translationX = 0f; rv.alpha = 1f
        rv.itemAnimator?.endAnimations()
    }

    private fun takeViewportAnchor(key: String): ReflowAnchor? {
        val anchor = if (android.os.SystemClock.uptimeMillis() <= viewportUntil &&
            com.lanshare.app.core.LumenReflow.sameLocation(viewportKey, key)) viewportAnchor else null
        viewportAnchor = null; viewportKey = ""; viewportUntil = 0L
        return anchor
    }

    private var elev = false
    private var lastSy = -1   // Lumen large top bar: scroll offset (px) sent to the page while inside the collapse range, 999 beyond it
    // ---- native path bar + tool row (NlHead.kt) ----
    private val head = NlHeadView(act, d)
    private var headData: NlHeadData? = null
    private var headGeom = false                 // the page sent a geometry ("hd") for the two rows
    private val headRect = RectF()
    // ---- native search box (NlSearch.kt) + native Sort / View sheets (NlSheets.kt) ----
    val search = NlSearchRow(act, d)
    val sheets = NlSheets(act) { o -> pref(o) }
    private var searchOn = false                 // the native box is shown (page: body.srch)
    private var curQ = ""                        // what the box holds (trimmed, lower case) = the query the page is asked to apply
    private var pageQ = ""                       // query the last rows from the page were filtered by (ui.html nlQ, sent right before nlItems)
    private var baseRows: List<NlRow>? = null    // unfiltered rows of baseKey: source of the instant filter
    private var baseKey = ""
    private var prefGen = 0
    // ---- instant folder entry: Kotlin builds the rows of the next folder itself (NlModel); the page only revalidates ----
    private class Built(val rows: List<NlRow>, val sig: Int, val cfg: String, val at: Long, val sumB: String?, val sumS: String?)
    private val built = LinkedHashMap<String, Built>()      // key = dev|view|path (UI thread only)
    private val pending = HashSet<String>()                 // keys being built right now
    private val tooBig = HashSet<String>()                  // idle pre-builds skip folders known to be big
    private var navKey: String? = null                      // folder just tapped whose rows are still being built
    private val buildNow = Executors.newSingleThreadExecutor { Thread(it, "nl-build").also { t -> t.isDaemon = true } }
    private val buildIdle = Executors.newSingleThreadExecutor { Thread(it, "nl-idle").also { t -> t.isDaemon = true; t.priority = Thread.MIN_PRIORITY } }
    private val idleWarm = Runnable { warmNeighbours() }
    private var curCfg = ""
    private var navUntil = 0L           // while the page has not yet answered an instant entry, taps would hit the wrong row list
    private var compact = false
    private var large = false
    private var medium = false
    private var gcols = 0               // grid view: 0 = automatic (2, 4 from 600 dp), else 2 / 3 / 4 / 5 / 6 (the user's choice)
    private class Th(val bm: Bitmap, val dur: String?)
    private val thumbs = object : android.util.LruCache<String, Th>((Runtime.getRuntime().maxMemory() / 8L).toInt()) {
        override fun sizeOf(k: String, v: Th) = v.bm.byteCount
    }
    private val failed = LinkedHashSet<String>()
    private val pool = Executors.newFixedThreadPool(3)
    @Volatile private var released = false
    private val vaultLockListener: () -> Unit = { dropVaultThumbs() }
    init { com.lanshare.app.core.vault.VaultSession.onLock(vaultLockListener) }

    private fun dropVaultThumbs() {
        synchronized(thumbs) {
            thumbs.snapshot().keys.filter { it.startsWith("vault|") }.forEach { thumbs.remove(it) }
        }
        synchronized(failed) { failed.removeAll { it.startsWith("vault|") } }
        act.runOnUiThread { preloading.clear() }
    }

    fun release() {
        released = true
        com.lanshare.app.core.vault.VaultSession.removeOnLock(vaultLockListener)
        rv.removeCallbacks(idleWarm)
        rv.removeCallbacks(noAnim)
        skelOff()
        rv.stopScroll()
        rv.adapter = null
        buildNow.shutdownNow()
        buildIdle.shutdownNow()
        pool.shutdownNow()
        synchronized(thumbs) { thumbs.evictAll() }
        synchronized(failed) { failed.clear() }
    }
    private val ad = Ad()
    // ---- Lumen M3 / M2 (native twins of the page effects, which are invisible while this list is shown) ----
    private val collapseAnim = object : androidx.recyclerview.widget.DefaultItemAnimator() {
        init { supportsChangeAnimations = false; removeDuration = LumenMotion.exit(LumenMotion.BASE); moveDuration = LumenMotion.BASE; addDuration = 0L }
    }
    private val noAnim = Runnable { rv.itemAnimator = null }
    /** M3: same folder, rows only vanished (names in the same order) -> (old indexes that went, new indexes whose content / selection changed); null = anything else (reload as before). */
    private fun removalPlan(old: List<NlRow>, new: List<NlRow>, oldSel: Set<Int>, newSel: Set<Int>): Pair<List<Int>, List<Int>>? {
        if (gridOn || old.size >= 200 || new.size >= old.size || LumenPrefs.reduceMotion(act)) return null
        if (old.any { it.gal || it.hit || it.k == "hdr" } || new.any { it.gal || it.hit || it.k == "hdr" }) return null
        val gone = ArrayList<Int>(); val chg = ArrayList<Int>()
        var j = 0
        for (i in old.indices) {
            val o = old[i]; val n = new.getOrNull(j)
            if (n != null && n.nm == o.nm && n.dir == o.dir) {
                if (n.k != o.k || n.a != o.a || n.b != o.b || n.size != o.size || n.mtime != o.mtime || n.fresh != o.fresh || n.hid != o.hid || n.badge != o.badge || n.fcol != o.fcol || (i in oldSel) != (j in newSel)) chg.add(j)
                j++
            } else gone.add(i)
        }
        return if (j == new.size && gone.isNotEmpty() && gone.size <= 40) Pair(gone, chg) else null
    }
    private fun collapse(plan: Pair<List<Int>, List<Int>>) {
        rv.removeCallbacks(noAnim); rv.itemAnimator = collapseAnim
        for (k in plan.first.indices.reversed()) ad.notifyItemRemoved(plan.first[k])
        for (j in plan.second) ad.notifyItemChanged(j)
        rv.postDelayed(noAnim, 700)
    }
    /** M2: a folder one level deeper slides in from the right, one level up from the left (24 dp + fade, the page `.lm-push`). */
    private fun depthOf(k: String): Int { val p = k.substringAfter('|', "").substringAfter('|', ""); return if (p.isEmpty() || p == "/") 0 else p.count { it == '/' } }
    private fun pushWanted(prev: String, next: String): Boolean =
        prev.isNotEmpty() && !LumenPrefs.reduceMotion(act) && prev.substringBefore('|') == next.substringBefore('|') && depthOf(prev) != depthOf(next)

    /** M2 (spec 13.3): picture of the outgoing list, taken BEFORE the rows are swapped; null when no push will run. */
    private fun outgoingSnap(prev: String, next: String): Bitmap? {
        if (!pushWanted(prev, next) || rv.width <= 0 || rv.height <= 0) return null
        return try { Bitmap.createBitmap(rv.width, rv.height, Bitmap.Config.ARGB_8888).also { rv.draw(Canvas(it)) } } catch (_: Throwable) { null }
    }

    private var pushEnd: Runnable? = null

    fun motionChanged(reduced: Boolean) {
        if (!reduced) return
        rv.removeCallbacks(noAnim)
        rv.itemAnimator?.endAnimations()
        rv.itemAnimator = null
        rv.animate().cancel()
        rv.translationX = 0f
        rv.alpha = 1f
        pushEnd?.run()
        skel.invalidate()
    }

    private fun push(prev: String, next: String, out: Bitmap? = null) {
        if (!pushWanted(prev, next)) { out?.recycle(); return }
        val a = depthOf(prev); val b = depthOf(next)
        pushEnd?.run()
        rv.animate().cancel()
        rv.translationX = (if (b > a) 24f else -24f) * d; rv.alpha = 0f
        rv.animate().translationX(0f).alpha(1f).setDuration(LumenMotion.MED).setInterpolator(LumenMotion.EMPH).start()
        if (out == null) return
        // the old screen stays UNDER the incoming list (which fades in), shifts 8 dp the other way and dims 8 %, then goes away
        try {
            val iv = android.widget.ImageView(act).apply { setImageBitmap(out); scaleType = android.widget.ImageView.ScaleType.FIT_XY; isClickable = false }
            val slp = srl.layoutParams as FrameLayout.LayoutParams
            overlay.addView(iv, overlay.indexOfChild(srl), FrameLayout.LayoutParams(slp.width, slp.height).apply { leftMargin = slp.leftMargin; topMargin = slp.topMargin })
            val dim = android.animation.ValueAnimator.ofFloat(0f, 1f).apply { duration = LumenMotion.MED; interpolator = LumenMotion.EMPH }
            dim.addUpdateListener { x -> iv.setColorFilter(android.graphics.PorterDuffColorFilter(((x.animatedValue as Float) * 0.08f * 255f).toInt() shl 24, android.graphics.PorterDuff.Mode.SRC_ATOP)) }
            val end = Runnable {
                pushEnd = null
                iv.animate().cancel()
                dim.cancel()
                overlay.removeView(iv)
                out.recycle()
            }
            pushEnd = end
            iv.animate().translationX((if (b > a) -8f else 8f) * d).setDuration(LumenMotion.MED).setInterpolator(LumenMotion.EMPH).withEndAction(end).start()
            dim.start()
        } catch (_: Throwable) { out.recycle() }
    }

    private class VH(val v: View) : RecyclerView.ViewHolder(v) {
        var key: String? = null; var job: Future<*>? = null
        val gk = arrayOfNulls<String>(5); val gj = arrayOfNulls<Future<*>>(5)
    }

    private fun contentDp() = (if (overlay.listRect.width() > 0f) overlay.listRect.width() else web.width.toFloat()) / d
    private fun fitColumns(preferred: Int, width: Float): Int {
        if (!width.isFinite() || width <= 0f) return preferred
        val cap = ((width - 8f).coerceAtLeast(0f) / (56f * maxOf(1f, UiScale.tf))).toInt().coerceIn(1, 8)
        return preferred.coerceIn(1, cap)
    }
    private fun galSpan() = fitColumns(if (contentDp() >= 600f) 5 else 3, contentDp())   // Lumen 9.4: the list is narrower than the window beside the permanent drawer
    private fun galRowCount() = if (rows.size > galStart) (rows.size - galStart + gs - 1) / gs else 0
    /** combined row index -> adapter position */
    private fun posOf(i: Int) = if (i < galStart) i else galStart + (i - galStart) / gs
    private var imgMode = false         // image folder (most files are pictures): grid cards of pictures are bare and bigger
    private fun calcGal() {
        galStart = rows.indexOfFirst { it.gal }.let { if (it < 0) rows.size else it }; gs = galSpan()
        var f = 0; var im = 0
        for (r in rows) { if (r.gal || r.dir || r.k == "hdr") continue; f++; if (r.k == "img") im++ }
        imgMode = im > 0 && im * 2 >= f
    }

    init {
        rv.layoutManager = lm; rv.adapter = ad; rv.itemAnimator = null; rv.setHasFixedSize(true)
        rv.clipToPadding = false // The floating New button needs scroll clearance, not a clipped footer.
        srl.addView(rv, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        srl.onThreshold = { Haptics.play("tick") }   // Lumen 13.5: tick when the pull passes the threshold (NlPullLayout), not when the refresh starts
        srl.setOnRefreshListener { srl.armWatchdog(); emit("refresh", 0) }
        // header shadow (#top.el) follows the list scroll: the page itself never scrolls while the native list is shown
        rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(r: RecyclerView, newState: Int) {
                NlBackdrop.setScrolling(r, newState != RecyclerView.SCROLL_STATE_IDLE)
            }
            override fun onScrolled(r: RecyclerView, dx: Int, dy: Int) { run { val sy = r.computeVerticalScrollOffset(); val q = if (sy > 400) 999 else sy; if (q != lastSy) { lastSy = q; emit("sy", q) } }; val e = r.canScrollVertically(-1); if (e != elev) { elev = e; emit("el", if (e) 1 else 0); NlChrome.onElev?.invoke(e) }; if (dy != 0) NlBackdrop.invalidateAll(); if (dy != 0) preload(dy > 0); syncScroller(r, dy); syncSticky(r, dy) }
        })
        sb.onDrag = { f -> scrollerTo(f) }
        overlay.addView(srl, FrameLayout.LayoutParams(1, 1))
        overlay.addView(skel, FrameLayout.LayoutParams(1, 1)); skel.visibility = View.GONE
        overlay.addView(sb, FrameLayout.LayoutParams(1, 1))     // above the list, same rect (see layout()); only the thumb takes touches
        overlay.addView(sticky, FrameLayout.LayoutParams(1, 1))   // 4e N11: same rect, never takes touches
        overlay.addView(head, FrameLayout.LayoutParams(1, 1))
        head.visibility = View.GONE
        search.visibility = View.GONE
        search.onText = { t -> onSearchText(t) }
        search.onClear = { curQ = ""; web.evaluateJavascript("window.nlSr&&nlSr('clear',0)", null); filterNow("") }
        search.onBack = { search.hideKeyboard(); web.evaluateJavascript("window.nlSr&&nlSr('back',0)", null) }
        search.onAll = { t -> search.hideKeyboard(); web.evaluateJavascript("window.nlSr&&nlSr('us'," + org.json.JSONObject.quote(t) + ")", null) }
        head.onAct = { ev, i -> if (ev == "crumb") crumbTo(i) else raw(ev, i) }      // crumb: instant (rows from `built`), page confirms; newb / sort -> ui.html nlOn
        overlay.visibility = View.GONE
    }

    /** Thumb follows the list; shown only when the folder is longer than about two screens. */
    private fun syncScroller(r: RecyclerView, dy: Int) {
        if (sb.dragging) return
        val ext = r.computeVerticalScrollExtent(); val span = r.computeVerticalScrollRange() - ext
        if (ext <= 0 || span < ext * 1.5f) return
        sb.fraction = when {
            !r.canScrollVertically(1) -> 1f
            !r.canScrollVertically(-1) -> 0f
            else -> (r.computeVerticalScrollOffset().toFloat() / span).coerceIn(0f, 1f)
        }
        if (dy != 0) sb.flash()
    }

    /** Lumen 4e N11: heading strip. Same condition as the thumb (folder longer than about 1.5 screens), only while scrolling away from the top, not while the thumb is dragged (its bubble names the spot), never over the gallery cells. */
    private fun syncSticky(r: RecyclerView, dy: Int) {
        if (dy == 0) return
        val ext = r.computeVerticalScrollExtent(); val span = r.computeVerticalScrollRange() - ext
        if (sb.dragging || ext <= 0 || span < ext * 1.5f || !r.canScrollVertically(-1)) { sticky.pulse(""); return }
        val pos = lm.findFirstVisibleItemPosition()
        sticky.pulse(if (pos < 0 || pos >= galStart) "" else scrollerLabel(rows.getOrNull(pos)))
    }

    /** Thumb dragged to [f] (0..1): jump to that row and name the spot in the bubble (initial / size / month by the current sort). */
    private fun scrollerTo(f: Float) {
        val n = rv.adapter?.itemCount ?: 0
        if (n <= 0) return
        val pos = Math.round(f * (n - 1)).coerceIn(0, n - 1)
        lm.scrollToPositionWithOffset(pos, 0)
        sb.label = scrollerLabel(rows.getOrNull(pos).takeIf { pos < galStart })
    }

    private fun scrollerLabel(r: NlRow?): String {
        if (r == null) return ""
        return when (curCfg.substringBefore(',')) {
            "size" -> if (r.dir) "" else NlModel.fmt(r.size)
            "date" -> if (r.mtime <= 0L) "" else java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(if (r.mtime < 100_000_000_000L) r.mtime * 1000 else r.mtime))
            "type" -> if (r.dir) "Folder" else r.nm.substringAfterLast('.', "").uppercase().ifEmpty { "-" }
            else -> r.nm.take(1).uppercase()
        }
    }

    private fun raw(ev: String, i: Int) { web.evaluateJavascript("window.nlOn&&nlOn('$ev',$i)", null) }
    private fun emit(ev: String, i: Int) {
        if (navUntil != 0L && ev != "refresh" && ev != "el" && ev != "sy") { if (android.os.SystemClock.uptimeMillis() < navUntil) return; navUntil = 0L }
        if (ev == "tap" && sel.isEmpty() && openNative(i)) return
        if ((ev == "tap" && sel.isNotEmpty()) || ev == "long") optimisticSel(ev, i)
        raw(ev, i)
    }

    // ---- picture / video / PDF tap: the viewer starts straight from the rows (no page round trip, no JSON of the whole folder built in JS) ----
    private fun encU(x: String): String = java.net.URLEncoder.encode(x, "UTF-8").replace("+", "%20").replace("%21", "!").replace("%27", "'").replace("%28", "(").replace("%29", ")").replace("%7E", "~")   // = encodeURIComponent
    private val NOIMG = Regex("\\.(svg|gif)$", RegexOption.IGNORE_CASE)
    private val HEIC = Regex("\\.(heic|heif)$", RegexOption.IGNORE_CASE)
    private val SUBX = Regex("\\.(srt|vtt|ass|ssa)$", RegexOption.IGNORE_CASE)

    private fun growFrom(): android.os.Bundle? = LumenPrefs.growFrom(act)   // Lumen Part 16: viewer grows out of the tapped thumbnail

    /** Lumen 4f (M7 b): start a viewer / player from row [i] as a container transform (NlHero) when that row is on screen with a drawn thumbnail; else the Part 16 scale-up. */
    private fun launchHero(i: Int, it: Intent, returnKey: String? = null) {
        try {
            val v = rv.findViewHolderForAdapterPosition(posOf(i))?.itemView
            val bm: Bitmap?; val tr: RectF?; val rad: Float
            when (v) {
                is NlRowView -> { bm = v.thumb; tr = v.thumbR; rad = v.thumbRad }
                is NlGridView -> { bm = v.thumb; tr = v.thumbR; rad = v.thumbRad }
                is NlGalView -> { val src = v.heroSource(i); bm = src?.first; tr = src?.second; rad = 14f * d }
                else -> { bm = null; tr = null; rad = 0f }
            }
            if (v != null && bm != null && tr != null && !tr.isEmpty) {
                val resolver: (String) -> NlHero.Target? = { k ->
                    val a = k.split('|', limit = 3)
                    if (a.size == 3) {
                        val nm = a[1].substringAfterLast('/')
                        val sz = a[2].toLongOrNull()
                        val ix = rows.indexOfFirst { !it.dir && it.nm == nm && (sz == null || it.size == sz) }
                        if (ix >= 0) {
                            val tv = rv.findViewHolderForAdapterPosition(posOf(ix))?.itemView
                            var tb: Bitmap? = null; var rr: RectF? = null; var cr = 0f
                            when (tv) {
                                is NlRowView -> { tb = tv.thumb; rr = tv.thumbR; cr = tv.thumbRad }
                                is NlGridView -> { tb = tv.thumb; rr = tv.thumbR; cr = tv.thumbRad }
                                is NlGalView -> { val q = tv.heroSource(ix); tb = q?.first; rr = q?.second; cr = 14f * d }
                            }
                            val targetRect = rr
                            val targetBitmap = tb
                            if (tv != null && targetRect != null && targetBitmap != null && !targetRect.isEmpty && !targetBitmap.isRecycled)
                                NlHero.Target(tv, RectF(targetRect), cr, targetBitmap) else null
                        } else null
                    } else null
                }
                NlHero.launch(act, v, tr, rad, bm, it, returnKey, resolver); return
            }
        } catch (_: Throwable) { }
        act.startActivity(it, growFrom())
    }

    /** Same payloads as ui.html nativePlay / nativeImg / nativePdf. false = not handled here (the page decides: documents, svg/gif, search, archives, newest ...). */
    private fun openNative(i: Int): Boolean {
        try {
            val r = rows.getOrNull(i) ?: return false
            val origin = Core.url ?: return false
            if (r.dir || r.hit || r.k == "hdr" || sqOn) return false
            val kp = curKey.split('|', limit = 3)
            if (kp.size != 3 || kp[2].startsWith("N:") || kp[2].contains('!')) return false
            val dev = kp[0]; val path = kp[2]
            if (dev == "vault") return false   // vault: the page routes the tap (vaultTapOpen -> VaultMode.route, in-memory vault mode); an unsigned /api/dl?dev=vault URL is refused with 403 (ERROR_CODE_IO_BAD_HTTP_STATUS)
            fun url(n: String) = origin + "/api/dl?dev=" + encU(dev) + "&path=" + encU((if (path == "/") "" else path) + "/" + n)
            fun key(n: String, sz: Long) = dev + "|" + path + "/" + n + "|" + sz
            val files = rows.filter { !it.dir && !it.hit && it.k != "hdr" }
            when (r.k) {
                "vid" -> {
                    val v = files.filter { it.k == "vid" }
                    val subs = files.filter { SUBX.containsMatchIn(it.nm) }
                    val base = { n: String -> n.replace(Regex("\\.[^.]+$"), "").lowercase() }
                    val items = JSONArray()
                    for (m in v) {
                        val b = base(m.nm); val sj = JSONArray()
                        for (x in subs) { val c = base(x.nm); if (c == b || c.startsWith("$b.")) sj.put(JSONObject().put("name", x.nm).put("url", url(x.nm))) }
                        items.put(JSONObject().put("name", m.nm).put("url", url(m.nm)).put("key", key(m.nm, m.size)).put("subs", sj).put("mtime", m.mtime).put("size", m.size))
                    }
                    val at = Math.max(0, v.indexOfFirst { it.nm == r.nm })
                    PlayerActivity.pending = JSONObject().put("start", at).put("items", items).toString()
                    launchHero(i, Intent(act, PlayerActivity::class.java), key(r.nm, r.size))
                }
                "img" -> {
                    val heicOk = Build.VERSION.SDK_INT >= 28
                    val ok = { x: NlRow -> x.k == "img" && !NOIMG.containsMatchIn(x.nm) && (heicOk || !HEIC.containsMatchIn(x.nm)) }
                    if (!ok(r)) return false
                    val v = files.filter(ok)
                    val items = JSONArray()
                    for (m in v) items.put(JSONObject().put("name", m.nm).put("url", url(m.nm)).put("size", m.size).put("key", key(m.nm, m.size)))
                    ImageViewerActivity.pending = JSONObject().put("start", Math.max(0, v.indexOfFirst { it.nm == r.nm })).put("items", items).toString()
                    launchHero(i, Intent(act, ImageViewerActivity::class.java), key(r.nm, r.size))
                }
                "pdf" -> {
                    PdfViewerActivity.pending = JSONObject().put("name", r.nm).put("url", url(r.nm)).put("size", r.size).put("key", key(r.nm, r.size)).toString()
                    launchHero(i, Intent(act, PdfViewerActivity::class.java), key(r.nm, r.size))
                }
                else -> return false
            }
            return true
        } catch (_: Throwable) { return false }
    }

    // ---- selection answered here at once; the page repeats the same toggle (S.sel) and its pushes are held back while taps are in flight ----
    private var selHold = 0L
    private var heldSel: Set<Int>? = null
    private val applyHeld = Runnable { val h = heldSel; heldSel = null; if (h != null) applySel(h) }

    /** Long press adds the row, a tap in selection mode toggles it: exactly what ui.html nlOn does for ordinary rows (hits / headers are not selectable). */
    private fun optimisticSel(ev: String, i: Int) {
        val r = rows.getOrNull(i) ?: return
        if (r.hit || r.k == "hdr") return
        val n = HashSet(sel)
        if (ev == "long") n.add(i) else if (!n.remove(i)) n.add(i)
        selHold = android.os.SystemClock.uptimeMillis() + 400; heldSel = null; rv.removeCallbacks(applyHeld)
        applySel(n)
    }

    fun setCfg(c: String) { if (c != curCfg) { built.clear(); baseRows = null }; curCfg = c }
    /** The user's hidden items changed (Hide / Unhide): rows built before are stale. */
    fun setHidden(s: Set<String>) { if (s != NlModel.hidden) { NlModel.hidden = s; built.clear(); baseRows = null } }
    /** The user's folder colours / icons changed (ui.html FSTY): rows built before are stale. */
    fun setFStyle(m: Map<String, NlModel.FS>) { if (m != NlModel.fstyle) { NlModel.fstyle = m; built.clear(); baseRows = null } }
    /** ui.html nlQ(): the query the rows of the next nlItems were filtered by. */
    fun noteQ(q: String) { pageQ = q }

    private fun fresh(e: Built?) = e != null && e.cfg == curCfg && android.os.SystemClock.uptimeMillis() - e.at < 30_000

    /** Row i is a plain folder that can be entered instantly -> (rows key, folder path). Built here only for this phone ([isLocal]); other devices / SMB use rows the page sent earlier. */
    private fun childKey(i: Int): Pair<String, String>? {
        if (sel.isNotEmpty() || i !in 0 until galStart || curCfg.isEmpty()) return null
        val r = rows[i]
        if (!r.dir || r.hit || r.k == "hdr" || r.gal) return null
        val kp = curKey.split('|', limit = 3)
        if (kp.size != 3 || kp[2].startsWith("N:") || kp[2].contains('!')) return null
        val child = (if (kp[2] == "/") "" else kp[2]) + "/" + r.nm
        return Pair(kp[0] + "|" + kp[1] + "|" + child, child)
    }

    /** Build the rows of a folder in the background (NlModel). [urgent] = finger down / tap, otherwise idle pre-build. */
    private fun warm(key: String, path: String, urgent: Boolean) {
        if (released || fresh(built[key]) || key in pending || (!urgent && key in tooBig)) return
        pending.add(key)
        val cfg = curCfg
        (if (urgent) buildNow else buildIdle).execute {
            val res = NlModel.build(path, cfg, if (urgent) Int.MAX_VALUE else 2000)
            val list = res.rows; val sg = if (list != null) NlModel.sig(list) else 0
            act.runOnUiThread {
                if (released) return@runOnUiThread
                pending.remove(key)
                if (list != null) {
                    built.remove(key); built[key] = Built(list, sg, cfg, android.os.SystemClock.uptimeMillis(), res.sum?.first, res.sum?.second)
                    while (built.size > 24) built.remove(built.keys.first())
                } else if (!urgent && res.count > 0) { if (tooBig.size > 64) tooBig.clear(); tooBig.add(key) }
                if (navKey == key) {
                    navKey = null
                    if (list != null && cfg == curCfg && curKey != key) { applyItems(key, list, emptySet(), sg); headTo(path, res.sum?.first, res.sum?.second) }
                    else navUntil = 0L               // nothing to show early: the page's answer will do
                }
            }
        }
    }

    /** Finger down on a folder row: start building its rows already. */
    private fun isLocal(key: String) = key.startsWith("local|")
    private fun warmFor(i: Int) { val ck = childKey(i) ?: return; if (isLocal(ck.first)) warm(ck.first, ck.second, true) }

    /** After a list is on screen (idle): build the rows of its first sub-folders ahead. */
    private fun warmNeighbours() {
        if (curCfg.isEmpty() || overlay.visibility != View.VISIBLE) return
        var n = 0
        for (i in 0 until galStart) {
            if (rows[i].nm.startsWith('.')) continue
            val ck = childKey(i) ?: continue
            if (!isLocal(ck.first)) return                    // never pre-list other devices (network traffic)
            warm(ck.first, ck.second, false)
            if (++n >= 6) break
        }
    }

    /** A tap on a plain folder row: show its rows now (built here), then let the page navigate and revalidate as usual. */
    private fun tapRow(i: Int) {
        if (navUntil != 0L) { if (android.os.SystemClock.uptimeMillis() < navUntil) return; navUntil = 0L }   // page has not answered the last tap yet: indexes would not match
        val ck = childKey(i)
        if (ck == null) { emit("tap", i); return }
        val e = built[ck.first]
        if (!isLocal(ck.first)) {      // other device / SMB: only a folder the page listed before (<= 10 min) is shown early; the page revalidates over the network
            if (e != null && e.cfg == curCfg && android.os.SystemClock.uptimeMillis() - e.at < 600_000) { navKey = null; applyItems(ck.first, e.rows, emptySet(), e.sig); headTo(ck.second, e.sumB, e.sumS) }
            else { emit("tap", i); return }
        }
        else if (fresh(e)) { navKey = null; applyItems(ck.first, e!!.rows, emptySet(), e.sig); headTo(ck.second, e.sumB, e.sumS) }
        else { navKey = ck.first; warm(ck.first, ck.second, true); skelArm() }
        raw("tap", i); navUntil = android.os.SystemClock.uptimeMillis() + 2000
    }

    private fun rawPath(p: String) { web.evaluateJavascript("window.nlOn&&nlOn('goto'," + JSONObject.quote(p) + ")", null) }
    private var sqOn = false                                    // search box open / query typed (from the page's layout JSON)

    /** Show a local folder's rows at once (cached or built here), then let the page navigate to the same path and revalidate. */
    private fun goPath(dev: String, path: String, view: String): Boolean {
        val key = "$dev|$view|$path"
        val e = built[key]
        if (e != null && e.cfg == curCfg && android.os.SystemClock.uptimeMillis() - e.at < 600_000) { navKey = null; applyItems(key, e.rows, emptySet(), e.sig); headTo(path, e.sumB, e.sumS) }
        else if (dev == "local") { navKey = key; warm(key, path, true); skelArm() }
        else return false                                  // not cached and not buildable here: the page does it
        rawPath(path); navUntil = android.os.SystemClock.uptimeMillis() + 2000
        return true
    }

    /** Path-bar tap: root / drive / a parent folder. Same targets as ui.html nlOn('crumb'); instant for this phone's plain folders. */
    private fun crumbTo(i: Int) {
        val hd = headData; val kp = curKey.split('|', limit = 3)
        if (hd == null || kp.size != 3 || kp[2].startsWith("N:") || kp[2].contains('!') || curCfg.isEmpty() || sqOn) { raw("crumb", i); return }
        val path = if (i < 2) "/" else "/" + hd.segs.take(i - 1).joinToString("/")
        if (path == kp[2] || !goPath(kp[0], path, kp[1])) raw("crumb", i)
    }

    /** System back: up one folder instantly when nothing else (dialog, drawer, selection, search, viewer) needs the key. false = the page decides. */
    fun backUp(): Boolean {
        if (overlay.visibility != View.VISIBLE || overlay.passAll || overlay.dim > 0f || sel.isNotEmpty() || sqOn || curCfg.isEmpty()) return false
        if (navUntil != 0L && android.os.SystemClock.uptimeMillis() < navUntil) return false
        if (headData == null) return false
        val kp = curKey.split('|', limit = 3)
        if (kp.size != 3 || kp[2].startsWith("N:") || kp[2].contains('!') || kp[2] == "/" || kp[2].isEmpty()) return false
        return goPath(kp[0], kp[2].substringBeforeLast('/').ifEmpty { "/" }, kp[1])
    }

    /** A list the page sent for a plain local folder is kept too, so going back / up to it later is instant. */
    private fun rememberPage(key: String, list: List<NlRow>, sig: Int) {
        val kp = key.split('|', limit = 3)
        if (kp.size != 3 || kp[2].startsWith("N:") || kp[2].contains('!') || curCfg.isEmpty()) return
        if (list.any { it.hit || it.k == "hdr" }) return
        val hd = headData
        built.remove(key); built[key] = Built(list, sig, curCfg, android.os.SystemClock.uptimeMillis(), hd?.sumB, hd?.sumS)
        while (built.size > 24) built.remove(built.keys.first())
    }

    // ================= native search box =================
    /** json from ui.html nlSrPush(): "0" = closed, else {r:[l,t,w,h] css px, h:1 hidden under a page dialog, p:palette, x?:query set by the page itself}. */
    fun setSearch(json: String) {
        if (!SEARCH) return
        if (json == "0") {
            if (searchOn) { search.hideKeyboard(); search.setText("") }
            searchOn = false; curQ = ""; search.visibility = View.GONE
            return
        }
        val j = JSONObject(json)
        val r = j.getJSONArray("r")
        val factor = com.lanshare.app.core.LumenCoordinates.scale(web.width, j.optDouble("vw", 0.0), UiScale.dens(act))
        search.densityChanged(factor)
        val l = Math.round((r.getDouble(0) * factor).toFloat()); val t = Math.round((r.getDouble(1) * factor).toFloat())
        val w = Math.round((r.getDouble(2) * factor).toFloat()); val h = Math.round((r.getDouble(3) * factor).toFloat())
        j.optJSONObject("p")?.let { search.setPal(NlPal(it)) }
        val lp = search.layoutParams as FrameLayout.LayoutParams
        if (lp.leftMargin != l || lp.topMargin != t || lp.width != w || lp.height != h) {
            lp.leftMargin = l; lp.topMargin = t; lp.width = w; lp.height = h
            search.layoutParams = lp
        }
        searchOn = true
        if (j.has("x")) {                                            // the page set the query itself (e.g. "find this file"): adopt it, then ask for the rows again (answers sent meanwhile were dropped as stale)
            val x = j.getString("x"); search.setText(x); curQ = x.trim().lowercase(java.util.Locale.ROOT)
            web.evaluateJavascript("window.nlRe&&nlRe()", null)
        }
        if (j.optInt("h") == 1) { if (search.visibility == View.VISIBLE) search.hideKeyboard(); search.visibility = View.INVISIBLE }
        else search.visibility = View.VISIBLE
    }

    fun focusSearch() { if (SEARCH && searchOn) search.focusInput() }

    private fun onSearchText(raw: String) {
        val q = raw.trim().lowercase(java.util.Locale.ROOT)
        if (q == curQ) return
        curQ = q
        web.evaluateJavascript("window.nlSr&&nlSr('q'," + JSONObject.quote(raw) + ")", null)   // the page filters / searches sub-folders as before and confirms
        filterNow(q)
    }

    /** Instant filter: same rule as ui.html shown() (name contains the query, order kept) over the unfiltered rows; the page's answer is identical -> no redraw. */
    private fun filterNow(q: String) {
        val base = baseRows ?: return
        if (!searchOn || baseKey != curKey || sel.isNotEmpty() || overlay.visibility != View.VISIBLE) return
        if (base.any { it.gal }) return
        val out = if (q.isEmpty()) base else base.filter { it.nm.lowercase(java.util.Locale.ROOT).contains(q) }
        if (out.isEmpty()) return                                   // "No matches": the page shows that itself
        val sg = NlModel.sig(out)
        if (sg == curSig) return
        val im = imgMode; rows = out; calcGal(); imgMode = im; curSig = sg; ad.notifyDataSetChanged()   // typing must not flip the column count
        navUntil = android.os.SystemClock.uptimeMillis() + 1500     // taps are ignored until the page answers (its row indexes must match ours)
    }

    // ================= native Sort / View =================
    /** A choice made in the native sheet. Sort / view / thumbnails: rows are re-built here at once for this phone's plain folders; in every case the page applies the same preference. */
    fun pref(o: JSONObject) {
        try { if (o.has("cols")) { val n = o.optInt("cols"); gcols = if (n in 2..8) n else 0; if (gridOn) ensureMgr(true) } } catch (_: Throwable) { }
        try { instantPref(o) } catch (_: Throwable) { }
        web.evaluateJavascript("window.nlPref&&nlPref(" + JSONObject.quote(o.toString()) + ")", null)
    }

    private fun instantPref(o: JSONObject) {
        if (released) return
        if (!o.has("sort") && !o.has("view") && !o.has("thumb") && !o.has("ff")) return
        val c = curCfg.split(',')
        val kp = curKey.split('|', limit = 3)
        if (c.size != 7 || kp.size != 3 || kp[0] != "local" || kp[2].startsWith("N:") || kp[2].contains('!')) return
        if (sel.isNotEmpty() || sqOn || searchOn || headData == null || overlay.visibility != View.VISIBLE || overlay.passAll) return
        val sort = o.optString("sort", c[0])
        val asc = if (o.has("asc")) o.optInt("asc") else (c[1].toIntOrNull() ?: 1)
        val view = o.optString("view", c[4])
        val thumb = o.optString("thumb", c[5])
        val ff = if (o.has("ff")) o.optInt("ff") else (c[6].toIntOrNull() ?: 1)
        if (sort !in setOf("none", "name", "size", "date", "type") || view !in setOf("list", "compact", "grid") || (thumb != "s" && thumb != "m" && thumb != "l")) return
        val newCfg = listOf(sort, asc.toString(), c[2], c[3], view, thumb, ff.toString()).joinToString(",")
        if (newCfg == curCfg) return
        val oldKey = curKey
        val key = kp[0] + "|" + view + (if (view == "list" && thumb == "l") "L" else if (view == "list" && thumb == "m") "M" else "") + "|" + kp[2]
        val path = kp[2]
        val gen = ++prefGen
        buildNow.execute {
            val res = NlModel.build(path, newCfg, Int.MAX_VALUE)
            val list = res.rows; val sg = if (list != null) NlModel.sig(list) else 0
            act.runOnUiThread {
                if (released || gen != prefGen || list == null || curKey != oldKey || sel.isNotEmpty()) return@runOnUiThread
                built.clear(); baseRows = null
                curCfg = newCfg
                compact = view == "compact"; large = view == "list" && thumb == "l"; medium = view == "list" && thumb == "m"
                applyItems(key, list, emptySet(), sg)
                headData?.let { h ->
                    val lab = sheets.labels?.optString(sort, "") ?: ""
                    headData = h.copy(sortLabel = if (lab.isNotEmpty()) lab else h.sortLabel, sortDir = if (sort == "none") 0 else if (asc == 1) 1 else 2,
                        sumB = res.sum?.first ?: h.sumB, sumS = res.sum?.second ?: h.sumS)
                    head.set(headData, true)
                }
                navUntil = android.os.SystemClock.uptimeMillis() + 2000    // until the page confirms (setItems resets this)
            }
        }
    }

    fun setPalette(json: String) {
        if (json == palJson) return
        palJson = json; val p = NlPal(JSONObject(json)); pal = p; head.pal = p
        if (p.gt != 0) rv.background = NlTex.layered(rv.context, p.gt, p.gb) else rv.setBackgroundColor(p.card)
        srl.setPalette(LumenGlass.withAlpha(p.cont, 0.84f), p.ac, LumenGlass.withAlpha(p.bd, 0.35f))
        sb.setThumbColor(p.ac); sb.setIdleColor(p.dim); sticky.fill = p.cont; sticky.ink = p.fg; sticky.edge = p.bd
        ad.notifyDataSetChanged()
    }

    /** List = LinearLayoutManager; grid view = GridLayoutManager (5 columns, 2 in picture folders, 4 / 3 from 600 dp), cards 2 dp apart (item offset 1 each side), 3 dp from the screen edge (rv padding 2 + offset 1). */
    private fun ensureMgr(grid: Boolean) {
        val contentDp = (if (overlay.listRect.width() > 0f) overlay.listRect.width() else web.width.toFloat()) / d
        val span = if (grid) fitColumns(if (gcols in 2..8) gcols else if (contentDp >= 600f) (if (imgMode) 3 else 4) else (if (imgMode) 2 else 5), contentDp) else 1
        if (grid == gridOn && span == spanN && rv.layoutManager === lm) return
        gridOn = grid; spanN = span
        rv.removeItemDecoration(gap)
        updateListPadding()
        if (grid) rv.addItemDecoration(gap)
        lm = if (grid) GridLayoutManager(act, span).also { g ->
            g.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() { override fun getSpanSize(position: Int) = if (position >= galStart || rows.getOrNull(position)?.k == "hdr") span else 1 }
        } else LinearLayoutManager(act)
        rv.layoutManager = lm
    }

    fun setItems(key: String, list: List<NlRow>, selected: Set<Int>, sig: Int) {
        if (released || (searchOn && pageQ != curQ)) return
        navUntil = 0L; navKey = null
        if (pageQ.isEmpty()) { baseRows = if (list.none { it.hit || it.k == "hdr" || it.gal }) list else null; baseKey = key }
        applyItems(key, list, selected, sig)
        if (pageQ.isEmpty()) rememberPage(key, list, sig)      // never cache a search-filtered list as the folder's rows
        rv.removeCallbacks(idleWarm); rv.postDelayed(idleWarm, 400)
    }

    private fun applyItems(key: String, list: List<NlRow>, selected: Set<Int>, sig: Int) {
        skelOff()
        if (key == curKey && sig == curSig) { setSel(selected); return }
        val oldSel = sel
        val reflow = takeViewportAnchor(key)
        sel = selected
        if (key != curKey) {
            val prevKey = curKey
            val outSnap = outgoingSnap(prevKey, key)   // M2: before the rows change
            lm.onSaveInstanceState()?.let { states[curKey] = it; if (states.size > 40) states.remove(states.keys.first()) }
            rows = list; calcGal(); curKey = key; curSig = sig
            ensureMgr(key.split('|').getOrNull(1) == "grid")
            ad.notifyDataSetChanged()
            val st = states[key]
            if (st != null) lm.onRestoreInstanceState(st) else lm.scrollToPositionWithOffset(0, 0)
            restoreReflowAnchor(reflow)
            push(prevKey, key, outSnap)
        } else {
            val plan = removalPlan(rows, list, oldSel, selected)
            rows = list; calcGal(); curSig = sig
            if (plan != null && reflow == null) collapse(plan) else { if (gridOn) ensureMgr(true); ad.notifyDataSetChanged(); restoreReflowAnchor(reflow) }
        }
    }

    fun setSel(n: Set<Int>) {
        val left = selHold - android.os.SystemClock.uptimeMillis()
        if (left > 0) { heldSel = n; rv.removeCallbacks(applyHeld); rv.postDelayed(applyHeld, left + 10); return }   // a push from the page while taps are in flight: apply the last one afterwards
        applySel(n)
    }

    private fun applySel(n: Set<Int>) {
        val old = sel; sel = n
        if ((gridOn || galStart < rows.size) && old.isEmpty() != n.isEmpty()) { ad.notifyDataSetChanged(); return }
        if (Math.abs(old.size - n.size) > 40) { ad.notifyDataSetChanged(); return }
        for (i in old) if (i !in n) ad.notifyItemChanged(posOf(i))
        for (i in n) if (i !in old) ad.notifyItemChanged(posOf(i))
    }

    /** json = {l,t,w,h (CSS px), v: visible, o: [[l,t,r,b]...] holes, dm: dim 0..1, ps: all touches to the page} */
    fun layout(json: String) {
        val j = JSONObject(json)
        val nextDensity = com.lanshare.app.core.LumenCoordinates.scale(web.width, j.optDouble("vw", 0.0), UiScale.dens(act))
        val densityChange = kotlin.math.abs(nextDensity - d) >= 0.001f || lastTextScale != UiScale.tf
        if (json == lastLay && !densityChange) return
        lastLay = json
        val densityAnchor = if (densityChange) captureReflowAnchor() else null
        updateDensity(nextDensity)
        fabClearance = j.optDouble("fp", 0.0).coerceIn(0.0, j.getDouble("h")).toFloat()
        updateListPadding()
        val l = (j.getDouble("l") * d).toFloat(); val t = (j.getDouble("t") * d).toFloat()
        val w = (j.getDouble("w") * d).toFloat(); val h = (j.getDouble("h") * d).toFloat()
        val lp = srl.layoutParams as FrameLayout.LayoutParams
        val nl = Math.round(l); val nt = Math.round(t); val nw = Math.round(w); val nh = Math.max(0, Math.round(h))
        val widthChanged = nw > 0 && lp.width > 0 && lp.width != nw
        val anchor = if (widthChanged) captureReflowAnchor() else null
        val oldManager = lm
        val oldGallerySpan = gs
        if (lp.leftMargin != nl || lp.topMargin != nt || lp.width != nw || lp.height != nh) {   // a dim-only change (drawer fade) must not re-measure the list
            lp.leftMargin = nl; lp.topMargin = nt; lp.width = nw; lp.height = nh
            srl.layoutParams = lp
            val sp = sb.layoutParams as FrameLayout.LayoutParams
            sp.leftMargin = nl; sp.topMargin = nt; sp.width = nw; sp.height = nh
            sb.layoutParams = sp
            val kp = skel.layoutParams as FrameLayout.LayoutParams
            kp.leftMargin = nl; kp.topMargin = nt; kp.width = nw; kp.height = nh
            skel.layoutParams = kp
            val tp = sticky.layoutParams as FrameLayout.LayoutParams
            tp.leftMargin = nl; tp.topMargin = nt; tp.width = nw; tp.height = nh
            sticky.layoutParams = tp
        }
        overlay.listRect.set(l, t, l + w, t + h)
        val hs = ArrayList<RectF>(); val o = j.optJSONArray("o")
        if (o != null) for (i in 0 until o.length()) { val a = o.getJSONArray(i); hs.add(RectF((a.getDouble(0) * d).toFloat(), (a.getDouble(1) * d).toFloat(), (a.getDouble(2) * d).toFloat(), (a.getDouble(3) * d).toFloat())) }
        overlay.holes = hs
        overlay.dim = j.optDouble("dm", 0.0).toFloat()
        overlay.passAll = j.optInt("ps") == 1
        sqOn = j.optInt("sq") == 1
        val cp = j.optInt("cp") == 1
        val lg = j.optInt("lg") == 1
        val md = if (j.has("md")) j.optInt("md") == 1 else medium   // the page does not always send these two: a missing key keeps the choice made in the native sheet
        if (cp != compact || lg != large || md != medium) { compact = cp; large = lg; medium = md; ad.notifyDataSetChanged() }
        if (j.has("gc")) { val gc = j.optInt("gc"); gcols = if (gc in 2..8) gc else 0 }   // (without this, every layout push - e.g. the selection bar appearing - reset 4 columns to the automatic 2 and the cards / folder icons jumped bigger)
        if (gridOn) ensureMgr(true)
        if (galSpan() != gs) { gs = galSpan(); ad.notifyDataSetChanged() }
        if (densityChange) restoreReflowAnchor(densityAnchor)
        else if (widthChanged && (lm !== oldManager || gs != oldGallerySpan)) restoreReflowAnchor(anchor)
        val hd = j.optJSONArray("hd")
        if (HEAD && hd != null && hd.length() >= 5) {
            val hl = Math.round((hd.getDouble(0) * d).toFloat()); val ht = Math.round((hd.getDouble(1) * d).toFloat())
            val hw = Math.round((hd.getDouble(2) * d).toFloat())
            val ha = (hd.getDouble(3) * d).toFloat(); val hb = (hd.getDouble(4) * d).toFloat()
            val hh = Math.round(ha + hb)
            val hp = head.layoutParams as FrameLayout.LayoutParams
            if (hp.leftMargin != hl || hp.topMargin != ht || hp.width != hw || hp.height != hh) {
                hp.leftMargin = hl; hp.topMargin = ht; hp.width = hw; hp.height = hh
                head.layoutParams = hp
            }
            head.setGeom(ha, hb)
            headRect.set(hl.toFloat(), ht.toFloat(), (hl + hw).toFloat(), (ht + hh).toFloat())
            headGeom = true
        } else headGeom = false
        updateHeadVis()
        overlay.visibility = if (j.optBoolean("v", true)) View.VISIBLE else View.INVISIBLE
        NlChrome.onElev?.invoke(overlay.visibility != View.VISIBLE || rv.canScrollVertically(-1))   // Lumen N7: small top bar is transparent while the list sits at its top
        overlay.invalidate()
    }

    private fun updateHeadVis() {
        val on = HEAD && headGeom && headData != null
        head.visibility = if (on) View.VISIBLE else View.GONE
        if (on) overlay.headRect.set(headRect) else overlay.headRect.setEmpty()
    }

    /** ui.html nlHeadPush(): what the path bar and tool row show (sent with every render of the native list). "" = nothing. */
    fun setHead(json: String) {
        if (!HEAD) return
        headData = if (json.isEmpty()) null else NlHeadData.parse(json)
        head.set(headData, true)
        updateHeadVis()
    }

    /** Instant folder entry: path bar + summary follow the rows at once (the page's own push confirms or corrects them). */
    private fun headTo(path: String, sumB: String?, sumS: String?) {
        val cur = headData ?: return
        if (sumB == null) return
        headData = cur.copy(segs = NlHeadData.segsOf(path), sumB = sumB, sumS = sumS ?: "")
        head.set(headData, true)
    }

    /** json = [[rowIndex, newSmallText], ...]: folder item counts that arrived late; only those rows are redrawn. */
    fun patch(json: String) {
        val a = JSONArray(json)
        for (i in 0 until a.length()) {
            val o = a.getJSONArray(i); val x = o.getInt(0)
            if (x < 0 || x >= rows.size) continue
            val r = rows[x]; val t = o.getString(1)
            if (r.a != t) { r.a = t; ad.notifyItemChanged(posOf(x)) }
        }
    }

    class NlSnap(val key: String, val pal: String, val lay: String, val top: Int, val bottom: Int)
    /** What NlSplash may store: a plain, idle, local, native list on screen (no selection / dialog / drawer / newest). */
    fun snapshot(): NlSnap? {
        if (overlay.visibility != View.VISIBLE || rows.isEmpty() || sel.isNotEmpty() || overlay.passAll || overlay.dim > 0f || lastLay.isEmpty() || palJson.isEmpty()) return null
        val kp = curKey.split('|', limit = 3)
        if (kp.size < 3 || kp[0] != "local" || kp[2].startsWith("N:") || kp[2].contains('!')) return null
        return NlSnap(curKey, palJson, lastLay, overlay.listRect.top.toInt(), overlay.listRect.bottom.toInt())
    }

    fun hide() { viewportAnchor = null; viewportKey = ""; viewportUntil = 0L; rv.stopScroll(); NlBackdrop.setScrolling(rv, false); srl.isRefreshing = false; skelOff(); sticky.hideNow(); headData = null; headGeom = false; head.set(null, false); updateHeadVis(); navUntil = 0L; navKey = null; elev = false; lastSy = -1; NlChrome.onElev?.invoke(true); lastLay = ""; overlay.visibility = View.GONE; rows = emptyList(); galStart = 0; curKey = ""; curSig = 0; sel = emptySet(); ad.notifyDataSetChanged() }
    fun done() { srl.isRefreshing = false }

    private fun fmtDur(ms: Long): String {
        val s = Math.round(ms / 1000.0); val h = s / 3600; val m = (s % 3600) / 60; val c = s % 60
        return if (h > 0) String.format("%d:%02d:%02d", h, m, c) else String.format("%d:%02d", m, c)
    }

    private fun setThumb(v: View, bm: Bitmap, dur: String?) {
        if (v is NlGridView) { v.thumb = bm; v.dur = dur } else if (v is NlRowView) { v.thumb = bm; v.dur = dur }
        v.invalidate()
    }

    /** Decode one thumbnail on the pool; `ok()` is checked on the UI thread (the view may have been recycled meanwhile). */
    // ---- thumbnails of the rows just beyond the screen (in the scroll direction) are decoded ahead into the memory cache ----
    private val preloading = HashSet<String>()      // UI thread only
    private fun preload(down: Boolean) {
        if (released) return
        if (preloading.size > 24) { preloading.removeAll { k -> thumbs.get(k) != null || synchronized(failed) { failed.contains(k) } }; if (preloading.size > 24) return }   // failed decodes never call back: drop them here
        val first = lm.findFirstVisibleItemPosition(); val last = lm.findLastVisibleItemPosition()
        if (first < 0 || last < 0 || galStart == 0) return
        val ahead = 10 * Math.max(1, spanN)
        val idx: IntProgression = if (down) (last + 1..Math.min(galStart - 1, last + ahead)) else (first - 1 downTo Math.max(0, first - ahead))
        for (p in idx) {
            val r = rows.getOrNull(p) ?: continue
            val key = r.thumbKey ?: continue
            if (thumbs.get(key) != null || key in preloading) continue
            val bad = synchronized(failed) { failed.contains(key) }
            if (bad) continue
            preloading.add(key)
            loadTh(r, key, { preloading.remove(key); false }, { })
            if (preloading.size > 24) return
        }
    }

    private fun loadTh(r: NlRow, key: String, ok: () -> Boolean, done: (Th) -> Unit): Future<*> = pool.submit(Runnable {
        val vault = r.dev == "vault"
        val vaultStore = if (vault) com.lanshare.app.core.vault.VaultSession.store else null
        fun current() = !released && (!vault || (vaultStore != null && com.lanshare.app.core.vault.VaultSession.store === vaultStore))
        if (!current()) return@Runnable
        val th: Th? = try {
            if (vault) {   // decrypted in memory only (VaultThumbs): never use the disk thumbnail caches
                val n = com.lanshare.app.core.VaultFs().nodeAtOrNull(r.path!!)
                if (n == null || n.dir || (r.k != "img" && r.k != "vid")) null
                else VaultThumbs.make(n, 384)?.let { Th(it, null) }
            }
            else if (r.dev != "local" || (r.k == "img" && r.path != null && com.lanshare.app.core.arcSplit(r.path!!) != null)) {   // other LANShare device / SMB share, or a picture INSIDE a zip/rar/7z (a.zip!/x.jpg): through the endpoint (disk cached), see RemoteThumbs
                val (data, ms) = RemoteThumbs.make(r.dev, r.path!!, r.size, r.mtime, r.k == "vid")
                BitmapFactory.decodeByteArray(data, 0, data.size)?.let { Th(it, if (ms > 0) fmtDur(ms) else null) }
            }
            else if (r.k == "vid") { val (data, ms) = VideoThumbs.make(Core.local.open(r.path!!)); BitmapFactory.decodeByteArray(data, 0, data.size)?.let { Th(it, if (ms > 0) fmtDur(ms) else null) } }
            else if (r.k == "pdf") { val data = Thumbs.make(Core.local.real(r.path!!)); BitmapFactory.decodeByteArray(data, 0, data.size)?.let { Th(it, "PDF") } }   // first page, small "PDF" pill like the video duration
            else if (r.k == "office") { val data = com.lanshare.app.core.office.OfficeThumb.embedded(Core.local.real(r.path!!)); if (data == null) null else BitmapFactory.decodeByteArray(data, 0, data.size)?.let { Th(it, null) } }   // embedded preview, none -> icon stays (key goes to `failed`)
            else { val data = Thumbs.make(Core.local.real(r.path!!)); BitmapFactory.decodeByteArray(data, 0, data.size)?.let { Th(it, null) } }
        } catch (_: Throwable) { null }
        if (th != null) {
            synchronized(thumbs) {
                if (!current()) return@Runnable
                thumbs.put(key, th)
            }
            act.runOnUiThread { if (current() && ok()) done(th) }
        } else synchronized(failed) {
            if (current() && failed.add(key) && failed.size > 4096) failed.remove(failed.first())
        }
    })

    private inner class Ad : RecyclerView.Adapter<VH>() {
        override fun getItemCount() = galStart + galRowCount()
        override fun getItemViewType(position: Int) = if (position >= galStart) 2 else if (gridOn && rows[position].k != "hdr") 1 else 0
        override fun onCreateViewHolder(parent: ViewGroup, t: Int): VH {
            if (t == 2) {
                val gv = NlGalView(parent.context, d)
                gv.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                gv.onTap = { i -> emit("tap", i) }
                gv.onLong = { i -> emit("long", i) }
                return VH(gv)
            }
            val v: View = if (t == 1) NlGridView(parent.context, d) else NlRowView(parent.context, d)
            v.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            v.isClickable = true; v.isLongClickable = true
            val h = VH(v)
            NlA11y.attachFileRow(v)
            v.setOnClickListener { val i = h.bindingAdapterPosition; if (i >= 0) tapRow(i) }
            v.setOnLongClickListener {
                val i = h.bindingAdapterPosition
                if (i >= 0) { Haptics.view(it, "long"); emit("long", i); true } else false
            }
            v.setOnTouchListener { _, e -> if (e.actionMasked == MotionEvent.ACTION_DOWN) { val i = h.bindingAdapterPosition; if (i >= 0) { warmFor(i); emit("down", i) } }; false }
            return h
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val p = pal ?: return
            val hv = h.v
            when (hv) {
                is NlGalView -> hv.densityChanged(d)
                is NlGridView -> hv.densityChanged(d)
                is NlRowView -> hv.densityChanged(d)
            }
            if (hv is NlGalView) { bindGal(h, hv, pos, p); return }
            val r = rows[pos]
            h.job?.cancel(false); h.job = null; h.key = null
            if (hv is NlGridView) { hv.tall = if (spanN <= 2) 1.3f else 1f; hv.cols = spanN; hv.bind(r, p, pos in sel, sel.isNotEmpty(), imgMode && !r.dir && r.k == "img") } else (hv as NlRowView).bind(r, p, pos in sel, compact, large, medium)
            val key = r.thumbKey ?: return
            val hit = thumbs.get(key)
            if (hit != null) { setThumb(hv, hit.bm, hit.dur); return }
            synchronized(failed) { if (failed.contains(key)) return }
            h.key = key
            h.job = loadTh(r, key, { h.key == key }) { th -> setThumb(h.v, th.bm, th.dur) }
        }
        private fun bindGal(h: VH, gv: NlGalView, pos: Int, p: NlPal) {
            for (k in 0 until 5) { h.gj[k]?.cancel(false); h.gj[k] = null; h.gk[k] = null }
            val first = galStart + (pos - galStart) * gs
            val cs = ArrayList<NlRow>(gs)
            for (k in 0 until gs) if (first + k < rows.size) cs.add(rows[first + k])
            gv.bind(cs, first, gs, p, sel, sel.isNotEmpty(), pos == itemCount - 1)
            for (k in cs.indices) {
                val r = cs[k]; val key = r.thumbKey ?: continue
                val hit = thumbs.get(key)
                if (hit != null) { gv.setThumb(k, hit.bm, hit.dur); continue }
                if (synchronized(failed) { failed.contains(key) }) continue
                h.gk[k] = key
                h.gj[k] = loadTh(r, key, { h.gk[k] == key }) { th -> gv.setThumb(k, th.bm, th.dur) }
            }
        }
        override fun onViewRecycled(h: VH) {
            h.v.animate().cancel(); h.v.translationX = 0f; h.v.scaleX = 1f; h.v.scaleY = 1f   // a pushed row must not come back shifted
            h.job?.cancel(false); h.job = null; h.key = null
            for (k in 0 until 5) { h.gj[k]?.cancel(false); h.gj[k] = null; h.gk[k] = null }
        }
    }
}
