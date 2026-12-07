package com.lanshare.app

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.view.MotionEvent
import kotlin.math.min

/** Pen coordinates are fractions of the oriented image, independent of the preview size. */
internal class DoodleStroke(val color: Int, val width: Float, val x: Float, val y: Float) {
    val path = Path().apply { moveTo(x, y) }
    private val samples = ArrayList<PointF>().apply { add(PointF(x, y)) }
    val points: List<PointF> get() = samples
    val isDot get() = samples.size == 1

    fun add(x: Float, y: Float) {
        val last = samples.last()
        if (x == last.x && y == last.y) return
        path.lineTo(x, y)
        samples.add(PointF(x, y))
    }

    fun hit(x: Float, y: Float, bounds: RectF, tolerance: Float): Boolean {
        val w = bounds.width()
        val h = bounds.height()
        val radius = width * min(w, h) / 2f + tolerance
        val px = x - bounds.left
        val py = y - bounds.top
        var ax = this.x * w
        var ay = this.y * h
        for (point in samples) {
            val bx = point.x * w
            val by = point.y * h
            val dx = bx - ax
            val dy = by - ay
            val length = dx * dx + dy * dy
            val t = if (length == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / length).coerceIn(0f, 1f)
            val rx = px - (ax + t * dx)
            val ry = py - (ay + t * dy)
            if (rx * rx + ry * ry <= radius * radius) return true
            ax = bx
            ay = by
        }
        return false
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
    private data class Change(val stroke: DoodleStroke, val index: Int, val added: Boolean)
    private val painter = DoodlePainter()
    private val strokes = ArrayList<DoodleStroke>()
    private val undone = ArrayList<Change>()
    private val history = ArrayList<Change>()
    private var active: DoodleStroke? = null
    val hasStrokes get() = strokes.isNotEmpty()
    val canUndo get() = history.isNotEmpty()
    val canRedo get() = undone.isNotEmpty()

    fun snapshot(): List<DoodleStroke> = strokes.toList()

    fun undo() {
        if (!canUndo) return
        val change = history.removeAt(history.lastIndex)
        if (change.added) strokes.removeAt(change.index) else strokes.add(change.index, change.stroke)
        undone.add(change)
    }

    fun redo() {
        if (!canRedo) return
        val change = undone.removeAt(undone.lastIndex)
        if (change.added) strokes.add(change.index, change.stroke) else strokes.removeAt(change.index)
        history.add(change)
    }

    fun erase(x: Float, y: Float, bounds: RectF, tolerance: Float): Boolean {
        if (!bounds.contains(x, y)) return false
        val i = strokes.indexOfLast { it.hit(x, y, bounds, tolerance) }
        if (i < 0) return false
        record(Change(strokes.removeAt(i), i, false))
        return true
    }

    fun restore(saved: List<DoodleStroke>) {
        for (stroke in saved) add(stroke)
    }

    private fun record(change: Change) {
        history.add(change)
        undone.clear()
    }

    private fun add(stroke: DoodleStroke) {
        record(Change(stroke, strokes.size, true))
        strokes.add(stroke)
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
                    add(stroke)
                    active = null
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> active = null
        }
        return true
    }

    fun cancelStroke() { active = null }
}
