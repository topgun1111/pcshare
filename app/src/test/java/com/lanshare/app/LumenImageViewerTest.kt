package com.lanshare.app

import android.graphics.Bitmap
import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LumenImageViewerTest {
    @Test fun photoStaysCenteredAndFittedWhenBitmapAndUiDensitiesDiffer() {
        val view = ZoomImageView(RuntimeEnvironment.getApplication())
        val photo = Bitmap.createBitmap(600, 400, Bitmap.Config.ARGB_8888).apply { density = 480 }
        view.layout(0, 0, 360, 720)
        view.setBmp(photo)
        assertPhotoBounds(view, RectF(0f, 240f, 360f, 480f))

        view.layout(0, 0, 720, 540)
        assertPhotoBounds(view, RectF(0f, 30f, 720f, 510f))

        view.setQuarter(1)
        assertPhotoBounds(view, RectF(180f, 0f, 540f, 540f))
    }

    private fun assertPhotoBounds(view: ZoomImageView, expected: RectF) {
        val actual = RectF(view.drawable.bounds)
        view.imageMatrix.mapRect(actual)
        assertEquals(expected.left, actual.left, 0.01f)
        assertEquals(expected.top, actual.top, 0.01f)
        assertEquals(expected.right, actual.right, 0.01f)
        assertEquals(expected.bottom, actual.bottom, 0.01f)
    }
}
