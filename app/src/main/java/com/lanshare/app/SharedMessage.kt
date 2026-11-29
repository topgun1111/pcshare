package com.lanshare.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.Html
import android.text.style.URLSpan

internal object SharedMessage {
    fun textFrom(intent: Intent?): String? {
        if (intent == null) return null
        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return null
        return try {
            if (action == Intent.ACTION_SEND_MULTIPLE) {
                intent.getCharSequenceArrayListExtra(Intent.EXTRA_TEXT)
                    ?.filterNot { it.isBlank() }?.takeIf { it.isNotEmpty() }
                    ?.joinToString("\n\n")?.let { return it }
            }
            intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.takeUnless { it.isBlank() }
                ?: plainHtml(intent.getStringExtra(Intent.EXTRA_HTML_TEXT))
                ?: intent.clipData?.let { clip ->
                    (0 until clip.itemCount).mapNotNull { index ->
                        val item = clip.getItemAt(index)
                        item.text?.toString()?.takeUnless { it.isBlank() } ?: plainHtml(item.htmlText) ?: webLink(item.uri)
                    }.takeIf { it.isNotEmpty() }?.joinToString("\n\n")
                }
                ?: webLink(intent.data)
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun plainHtml(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val parsed = Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT)
        val body = parsed.toString().trimEnd()
        val links = parsed.getSpans(0, parsed.length, URLSpan::class.java)
            .mapNotNull { webLink(Uri.parse(it.url)) }.distinct().filterNot { it in body }
        return (listOf(body) + links).filterNot { it.isBlank() }.joinToString("\n").takeUnless { it.isBlank() }
    }

    private fun webLink(uri: Uri?): String? =
        uri?.takeIf { it.scheme.equals("https", true) || it.scheme.equals("http", true) }?.toString()

    fun openDraft(context: Context, text: String) {
        context.startActivity(Intent(context, InboxActivity::class.java)
            .putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
    }
}
