package com.lanshare.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.lanshare.app.core.ErrorLog
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/** Local-only settings screen. The WebView can open it but cannot read the log or export it itself. */
class ErrorLogsActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor { r -> Thread(r, "error-logs-screen").also { it.isDaemon = true } }
    private lateinit var body: TextView
    private lateinit var info: TextView
    private lateinit var scroll: ScrollView
    private lateinit var pal: AppPal.P
    private var busy = false
    private var loading = false
    private var choosing = false

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    override fun attachBaseContext(b: Context) { super.attachBaseContext(b); UiScale.attach(this, b) }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Fnt.init(applicationContext)
        pal = AppPal.pal(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pal.bg) }
        LumenNativeTheme.edgeToEdge(this, root)
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), dp(8), dp(12), dp(8)) }
        header.addView(button("Back", LumenButtons.Role.TEXT) { finish() })
        header.addView(TextView(this).apply {
            text = "Error Logs"; NlA11y.heading(this); LumenTypography.apply(this, LumenTypography.TITLE_L)
            setTextColor(pal.fg); setPadding(dp(10), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header)
        info = TextView(this).apply {
            text = "Automatic diagnostics are stored privately on this device. Newest entries first. Export includes all retained logs."
            setTextColor(pal.mut); LumenTypography.apply(this, LumenTypography.BODY_M)
            setPadding(dp(16), 0, dp(16), dp(10))
        }
        root.addView(info)
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), 0, dp(8), dp(8)) }
        bar.addView(button("Refresh", LumenButtons.Role.OUTLINE) { refresh() })
        bar.addView(button("Export to storage", LumenButtons.Role.PRIMARY) { chooseExport() })
        root.addView(bar)
        root.addView(button("Rendering performance", LumenButtons.Role.OUTLINE) { showPerformance() }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(8)) })
        scroll = ScrollView(this).apply { isFillViewport = true }
        body = TextView(this).apply {
            LumenTypography.apply(this, LumenTypography.MONO)
            setTextColor(pal.fg); setTextIsSelectable(true)
            setPadding(dp(16), dp(8), dp(16), dp(16))
        }
        scroll.addView(body, ViewGroup.LayoutParams(-1, -2))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        refresh()
    }

    private fun button(title: String, role: LumenButtons.Role, click: () -> Unit) = android.widget.Button(this).apply {
        text = title; LumenButtons.apply(this, role, compact = true)
        setOnClickListener { click() }
    }

    private fun showPerformance() {
        val report = LumenFrameProbe.report(this)
        val dialog = AppPal.dlg(this).kind("info").setTitle("Rendering performance")
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(16))
        }
        val panel = ScrollView(this).apply { addView(content, ViewGroup.LayoutParams(-1, -2)) }
        content.addView(TextView(this).apply {
            text = "Open the folder or gallery you want to test first. Tap Start test, wait for the cue, then scroll for 10 seconds."
            setTextColor(pal.fg)
            LumenTypography.apply(this, LumenTypography.BODY_M)
        })
        val prompt = dialog.setView(panel).create()
        content.addView(button("Start test", LumenButtons.Role.PRIMARY) {
            LumenFrameProbe.arm()
            prompt.dismiss()
            finish()
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        if (report != null) {
            content.addView(button("Copy report", LumenButtons.Role.OUTLINE) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Rendering performance", report))
                prompt.dismiss()
                toast("Performance report copied")
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
        content.addView(button("Close", LumenButtons.Role.TEXT) { prompt.dismiss() },
            LinearLayout.LayoutParams(-1, -2))
        content.addView(TextView(this).apply {
            text = listOfNotNull(LumenFrameProbe.status(), report).joinToString("\n\n").ifBlank { "No frame test recorded." }
            setTextColor(pal.mut)
            LumenTypography.apply(this, LumenTypography.BODY_M)
            setPadding(0, dp(12), 0, 0)
            setTextIsSelectable(report != null)
        })
        prompt.show()
    }

    private fun refresh() {
        if (busy || loading || isDestroyed) return
        loading = true
        body.text = "Reading logs…"
        worker.execute {
            val text = try { ErrorLog.recent().ifBlank { "No errors recorded yet." } }
            catch (e: Throwable) { ErrorLog.exception("Error Logs viewer", e); "Unable to read diagnostic logs." }
            runOnUiThread {
                loading = false
                if (!isDestroyed && !isFinishing) { body.text = text; scroll.scrollTo(0, 0) }
            }
        }
    }

    private fun chooseExport() {
        if (busy || choosing || isDestroyed) return
        AppPal.dlg(this).kind("warn").setTitle("Export error logs?")
            .setMessage("The file may include filenames and technical error details. Review it before sharing. Nothing is uploaded automatically.")
            .setPositiveButton("Choose location") { _, _ ->
                try {
                    val date = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
                    val i = Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("text/plain").putExtra(Intent.EXTRA_TITLE, "PCShare-error-logs-$date.txt")
                    choosing = true
                    startActivityForResult(i, EXPORT)
                } catch (e: Exception) { choosing = false; ErrorLog.exception("Error Logs export picker", e); toast("Cannot open the file picker") }
            }.setNegativeButton("Cancel", null).show()
    }

    override fun onActivityResult(req: Int, result: Int, data: Intent?) {
        super.onActivityResult(req, result, data)
        if (req != EXPORT) return
        choosing = false
        if (result != RESULT_OK) return
        val uri = data?.data ?: return
        if (busy) return
        busy = true
        worker.execute {
            val message = try {
                (contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open destination")).use { ErrorLog.export(it) }
                "Error logs exported"
            } catch (e: Throwable) {
                ErrorLog.exception("Error Logs export", e, privateDetails = true)
                "Export failed. Try another location."
            }
            runOnUiThread {
                busy = false
                if (!isDestroyed && !isFinishing) toast(message)
            }
        }
    }

    private fun toast(s: String) { Lm.snack(this, s, Toast.LENGTH_LONG, kind = if (s.startsWith("Export failed") || s == "Cannot open the file picker") "warn" else null, actionLabel = null, action = null) }

    override fun onDestroy() { worker.shutdown(); super.onDestroy() }

    companion object { private const val EXPORT = 450 }
}
