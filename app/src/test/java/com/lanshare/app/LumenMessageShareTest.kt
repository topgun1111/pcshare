package com.lanshare.app

import android.app.Application
import android.content.ClipData
import android.content.ClipDescription
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class LumenMessageShareTest {
    @Test fun androidTextShareOpensInboxWithTheActualSharedText() {
        val url = "https://example.com/photo?q=1"
        val share = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url)
        val activity = Robolectric.buildActivity(ClipSendActivity::class.java, share).create().get()

        val next = shadowOf(activity).nextStartedActivity
        assertTrue(activity.isFinishing)
        assertEquals(InboxActivity::class.java.name, next.component?.className)
        assertEquals(url, next.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test fun acceptsClipDataHtmlAndMultipleTextWithoutReadingFileUris() {
        val link = "https://example.com"
        val clip = ClipData(ClipDescription("Shared URL", arrayOf("text/plain")), ClipData.Item(Uri.parse(link)))
        assertEquals(link, SharedMessage.textFrom(Intent(Intent.ACTION_SEND).apply { clipData = clip }))
        val html = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_HTML_TEXT, "<a href='$link'>Read more</a>")
        assertEquals("Read more\n$link", SharedMessage.textFrom(html))
        val multiple = Intent(Intent.ACTION_SEND_MULTIPLE).putCharSequenceArrayListExtra(
            Intent.EXTRA_TEXT, arrayListOf<CharSequence>("one", "", "two")
        )
        assertEquals("one\n\ntwo", SharedMessage.textFrom(multiple))
        assertNull(SharedMessage.textFrom(Intent(Intent.ACTION_SEND).setData(Uri.parse("content://example/doc"))))
        assertNull(SharedMessage.textFrom(Intent(Intent.ACTION_VIEW).setData(Uri.parse(link))))
    }

    @Test fun aSecondShareAppendsToTheDraftAndRecreationDoesNotPasteItAgain() {
        val initial = Intent().putExtra(Intent.EXTRA_TEXT, "First line")
        val controller = Robolectric.buildActivity(InboxActivity::class.java, initial).create()
        val input = controller.get().findViewById<View>(android.R.id.content).composer()!!
        assertEquals("First line", input.text.toString())
        input.append(" edited")
        val link = "https://example.com"
        val another = Intent().putExtra(Intent.EXTRA_TEXT, link)
        controller.newIntent(another)
        val expected = "First line edited\n\n$link"
        assertEquals(expected, input.text.toString())
        assertEquals(expected.length, input.selectionStart)
        assertNull(another.getStringExtra(Intent.EXTRA_TEXT))

        val state = Bundle()
        controller.saveInstanceState(state).destroy()
        val originalDelivery = Intent().putExtra(Intent.EXTRA_TEXT, link)
        val restored = Robolectric.buildActivity(InboxActivity::class.java, originalDelivery).create(state)
        val restoredInput = restored.get().findViewById<View>(android.R.id.content).composer()!!
        assertEquals(expected, restoredInput.text.toString())
        restored.destroy()
    }

    private fun View.composer(): EditText? {
        if (this is EditText) return this
        if (this is ViewGroup) for (i in 0 until childCount) getChildAt(i).composer()?.let { return it }
        return null
    }
}
