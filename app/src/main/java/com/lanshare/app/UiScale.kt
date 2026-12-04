package com.lanshare.app

import android.content.Context
import android.content.res.Configuration

/**
 * User display scale (Settings -> Interface size / Text size), percent, interface 80..160 / text 80..200, default 100.
 * Interface size = the activity's densityDpi is scaled: every dp (WebView CSS px, native painted rows, buttons, icons, spacing) grows or shrinks together.
 * Text size = fontScale (sp text in the native screens) + WebView textZoom. Applied in attachBaseContext of every activity; a change recreates the activity.
 */
object UiScale {
    private const val P = "ls_ui"
    const val MIN = 80
    const val MAX = 160
    const val MAX_TEXT = 200
    fun iface(c: Context): Int = c.getSharedPreferences(P, Context.MODE_PRIVATE).getInt("iface", 100).coerceIn(MIN, MAX)
    fun text(c: Context): Int = c.getSharedPreferences(P, Context.MODE_PRIVATE).getInt("text", 100).coerceIn(MIN, MAX_TEXT)
    /** Honor enlarged system text without multiplying the two scales or changing the user's normal smaller setting. */
    fun systemText(): Int = Math.round(android.content.res.Resources.getSystem().configuration.fontScale * 100f).coerceIn(MIN, MAX_TEXT)
    fun effectiveText(c: Context): Int {
        val system = systemText()
        return if (system > 100) maxOf(text(c), system) else text(c)
    }
    /** Text factor for natively painted text (file list, bars, drawer): those paints use px = dp * density and ignore fontScale, so Settings -> Text size is multiplied in here. */
    @Volatile @JvmField var tf: Float = 1f
    fun save(c: Context, iface: Int, text: Int) {
        c.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putInt("iface", iface.coerceIn(MIN, MAX)).putInt("text", text.coerceIn(MIN, MAX_TEXT)).commit()
        tf = effectiveText(c) / 100f
    }
    /** Chosen app font id (see [Fnt.LIST]); "figtree" = the built-in default. */
    fun font(c: Context): String = c.getSharedPreferences(P, Context.MODE_PRIVATE).getString("font", "figtree") ?: "figtree"
    fun saveFont(c: Context, id: String) { c.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString("font", id).commit() }

    /** Density multiplier for natively painted views of MainActivity (its WebView ignores the density override, so it is scaled by a viewport instead). */
    fun dens(act: android.app.Activity): Float = act.resources.displayMetrics.density * iface(act) / 100f

    /**
     * Applies the display scale to an activity WITHOUT replacing its base context. The old wrap() returned base.createConfigurationContext(),
     * and Android's PrintManager then saw a plain ContextImpl instead of the Activity ("Print failed: Can print only from an activity").
     * Call right after super.attachBaseContext(b).
     */
    fun attach(act: android.app.Activity, base: Context, density: Boolean = true) {
        val i = if (density) iface(base) else 100; val t = effectiveText(base)
        tf = t / 100f
        if (i == 100 && t == 100 && base.resources.configuration.fontScale == 1f) return
        val cfg = Configuration(base.resources.configuration)
        if (i != 100) cfg.densityDpi = Math.max(60, Math.round(cfg.densityDpi * i / 100f))
        cfg.fontScale = t / 100f
        try { act.applyOverrideConfiguration(cfg) } catch (_: IllegalStateException) {}
    }

    fun wrap(base: Context, density: Boolean = true): Context {
        val i = if (density) iface(base) else 100; val t = effectiveText(base)
        tf = t / 100f
        if (i == 100 && t == 100 && base.resources.configuration.fontScale == 1f) return base
        val cfg = Configuration(base.resources.configuration)
        if (i != 100) cfg.densityDpi = Math.max(60, Math.round(cfg.densityDpi * i / 100f))
        cfg.fontScale = t / 100f
        return base.createConfigurationContext(cfg)
    }
}
