package com.lanshare.app

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w720dp-h900dp-mdpi")
class LumenDialogFoldTest {
    @Test fun updateUsesTheLaidOutCoverWidthEvenWhileConfigurationIsWide() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val content = FrameLayout(activity)
        activity.setContentView(content)
        val decor = activity.window.decorView
        fun layout(width: Int) {
            decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY))
            decor.layout(0, 0, width, 900)
        }

        layout(720)
        var downloads = 0
        val dialog = AppPal.dlg(activity).kind("update")
            .setTitle("Ön sürüm: preview-v2.539-924-1")
            .setView(ScrollView(activity).apply {
                addView(TextView(activity).apply { text = "Release notes\n".repeat(60) })
            })
            .setPositiveButton("İndir") { _, _ -> downloads++ }
            .setNegativeButton("Sonra", null)
            .setNeutralButton("Bu sürümü atla", null)
            .show()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idle()
        val wideWidth = dialog.window!!.attributes.width
        val positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val row = positive.parent as LinearLayout

        layout(320)
        looper.idleFor(500, TimeUnit.MILLISECONDS)
        assertTrue(dialog.isShowing)
        assertTrue(wideWidth > 288)
        assertTrue(dialog.window!!.attributes.width in 1..288)
        assertEquals(LinearLayout.VERTICAL, row.orientation)
        assertEquals(positive, row.getChildAt(0))

        layout(720)
        looper.idleFor(500, TimeUnit.MILLISECONDS)
        assertEquals(wideWidth, dialog.window!!.attributes.width)
        assertEquals(LinearLayout.HORIZONTAL, row.orientation)
        positive.performClick()
        looper.idle()
        assertEquals(1, downloads)
        activity.finish()
    }
}
