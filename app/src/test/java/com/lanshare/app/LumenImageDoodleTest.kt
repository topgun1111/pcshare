package com.lanshare.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LumenImageDoodleTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun marksStayAlignedWhenThePreviewReflowsAndWhenExported() {
        val ink = ImageDoodles(Color.RED, 0.06f)
        val preview = RectF(20f, 30f, 100f, 190f)
        assertFalse(touch(ink, preview, MotionEvent.ACTION_DOWN, 15f, 70f))
        assertTrue(touch(ink, preview, MotionEvent.ACTION_DOWN, 40f, 70f))
        touch(ink, preview, MotionEvent.ACTION_UP, 80f, 150f)

        val resized = Bitmap.createBitmap(160, 240, Bitmap.Config.ARGB_8888)
        ink.draw(Canvas(resized), RectF(30f, 20f, 130f, 220f))
        assertEquals(Color.RED, resized.getPixel(80, 120))
        assertEquals(Color.TRANSPARENT, resized.getPixel(15, 120))

        // The viewer can hand off a landscape photo with a quarter turn applied in the viewer.
        val source = temp.newFile("source.png")
        val original = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
        source.outputStream().use { assertTrue(original.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        val exported = ImgEdit.render(source, ImgEdit.probe(source), 1, RectF(0f, 0f, 1f, 1f), 200, 400, false, ink.snapshot())
        assertEquals(Color.RED, exported.getPixel(50, 100))
        assertEquals(Color.RED, exported.getPixel(100, 200))
        assertEquals(Color.WHITE, exported.getPixel(10, 10))
    }

    @Test fun undoRemovesTheMostRecentMarkAndCancelledTouchesLeaveNoMark() {
        val ink = ImageDoodles(Color.RED, 0.10f)
        val rect = RectF(0f, 0f, 100f, 100f)
        touch(ink, rect, MotionEvent.ACTION_DOWN, 25f, 25f)
        touch(ink, rect, MotionEvent.ACTION_UP, 25f, 25f)
        ink.color = Color.BLUE
        touch(ink, rect, MotionEvent.ACTION_DOWN, 75f, 75f)
        touch(ink, rect, MotionEvent.ACTION_UP, 75f, 75f)
        touch(ink, rect, MotionEvent.ACTION_DOWN, 50f, 50f)
        touch(ink, rect, MotionEvent.ACTION_CANCEL, 50f, 50f)
        assertEquals(2, ink.snapshot().size)
        ink.undo()

        val preview = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        ink.draw(Canvas(preview), rect)
        assertEquals(Color.RED, preview.getPixel(25, 25))
        assertEquals(Color.TRANSPARENT, preview.getPixel(75, 75))
        assertEquals(Color.TRANSPARENT, preview.getPixel(50, 50))
        ink.undo()
        assertFalse(ink.hasStrokes)
    }

    private fun touch(ink: ImageDoodles, rect: RectF, action: Int, x: Float, y: Float): Boolean {
        val event = MotionEvent.obtain(0, 0, action, x, y, 0)
        return try { ink.touch(event, rect) } finally { event.recycle() }
    }
}
