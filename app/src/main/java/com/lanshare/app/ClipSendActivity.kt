package com.lanshare.app

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.lanshare.app.core.Peer

/**
 * Forwards Android text shares to Messages. The explicit Quick Settings clipboard action
 * waits for window focus before reading the clipboard and sending it.
 */
class ClipSendActivity : Activity() {
    private val ui = Handler(Looper.getMainLooper())
    private var to: String? = null
    private var started = false

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val i = intent
        if (i?.action != TextSend.ACT_SEND) {
            SharedMessage.textFrom(i)?.let { SharedMessage.openDraft(this, it) }
            finish()
            return
        }
        to = (i?.getStringExtra(Intent.EXTRA_SHORTCUT_ID)?.takeIf { it.startsWith("peer:") }?.removePrefix("peer:")
            ?: i?.getStringExtra("to"))?.takeIf { it.isNotEmpty() }
        TextSend.ensureRunning(this)   // process was killed: bring discovery back
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || started || isFinishing) return
        started = true
        val t = readClip()
        if (t == null) { say("Clipboard is empty"); finish(); return }
        go(t, 0)
    }

    private fun readClip(): String? = try {
        (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
            ?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()?.takeIf { it.isNotBlank() }
    } catch (_: Throwable) { null }

    private fun say(m: String) { Lm.snack(applicationContext, m, Toast.LENGTH_SHORT) }

    /** Waits up to ~8 s for discovery (cold start), then sends / asks. */
    private fun go(t: String, tries: Int) {
        if (isFinishing) return
        val explicit: Peer? = to?.let { TextSend.find(it) }
        val on = TextSend.online()
        val peer = explicit ?: if (to == null) TextSend.target() else null
        when {
            peer != null -> send(t, peer)
            to == null && on.size > 1 -> choose(t, on)
            tries < 20 -> ui.postDelayed({ go(t, tries + 1) }, 400)
            else -> { say(if (to != null) "That device is offline" else "No device found"); finish() }
        }
    }

    private fun send(t: String, p: Peer) {
        TextSend.send(t, p.id) { err, name ->
            say(err ?: "Sent to $name")
            finish()
        }
    }

    private fun choose(t: String, on: List<Peer>) {
        AppPal.dlg(this)
            .setTitle("Send to…")
            .setItems(on.map { it.name }.toTypedArray()) { _, w -> send(t, on[w]) }
            .setOnCancelListener { finish() }
            .show()
    }

    override fun onDestroy() { ui.removeCallbacksAndMessages(null); super.onDestroy() }
}
