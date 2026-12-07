package com.lanshare.app

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import kotlin.math.min

/** Pen coordinates are fractions of the oriented image, independent of the preview size. */
internal class DoodleStroke(val color: Int, val width: Float, val x: Float, val y: Float) {
    val path = Path().apply { moveTo(x, y) }
    var isDot = true
        private set
    private var lastX = x
    private var lastY = y

    fun add(x: Float, y: Float) {
        if (x == lastX && y == lastY) return
        path.lineTo(x, y)
        lastX = x
        lastY = y
        isDot = false
    }
}

internal class DoodlePainter {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val transform = Matrix()
    private val path = Path()

    fun draw(canvas: Canvas, bounds: RectF, strokes: List<DoodleStroke>, active: DoodleStroke? = null) {
        val saved = canvas.save()
        canvas.clipRect(bounds)
        transform.setScale(bounds.width(), bounds.height())
        transform.postTranslate(bounds.left, bounds.top)
        val shortSide = min(bounds.width(), bounds.height())
        for (stroke in strokes) drawStroke(canvas, bounds, shortSide, stroke)
        if (active != null) drawStroke(canvas, bounds, shortSide, active)
        canvas.restoreToCount(saved)
    }

    private fun drawStroke(canvas: Canvas, bounds: RectF, shortSide: Float, stroke: DoodleStroke) {
        paint.color = stroke.color
        paint.strokeWidth = stroke.width * shortSide
        if (stroke.isDot) {
            paint.style = Paint.Style.FILL
            canvas.drawCircle(bounds.left + stroke.x * bounds.width(), bounds.top + stroke.y * bounds.height(), paint.strokeWidth / 2, paint)
        } else {
            paint.style = Paint.Style.STROKE
            stroke.path.transform(transform, path)
            canvas.drawPath(path, paint)
        }
    }
}

internal class ImageDoodles(var color: Int, var width: Float) {
    private val painter = DoodlePainter()
    private val strokes = ArrayList<DoodleStroke>()
    private var active: DoodleStroke? = null
    val hasStrokes get() = strokes.isNotEmpty()

    fun snapshot(): List<DoodleStroke> = strokes.toList()

    fun undo() {
        if (hasStrokes) strokes.removeAt(strokes.lastIndex)
    }

    fun draw(canvas: Canvas, bounds: RectF) = painter.draw(canvas, bounds, strokes, active)

    fun touch(event: MotionEvent, bounds: RectF): Boolean {
        fun x(px: Float) = (px - bounds.left) / bounds.width()
        fun y(px: Float) = (px - bounds.top) / bounds.height()
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!bounds.contains(event.x, event.y)) return false
                active = DoodleStroke(color, width, x(event.x), y(event.y))
            }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> active?.let { stroke ->
                for (i in 0 until event.historySize) stroke.add(x(event.getHistoricalX(i)), y(event.getHistoricalY(i)))
                stroke.add(x(event.x), y(event.y))
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    strokes.add(stroke)
                    active = null
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> active = null
        }
        return true
    }

    fun cancelStroke() { active = null }
}
