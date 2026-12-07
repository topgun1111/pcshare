package com.lanshare.app

import android.util.AtomicFile
import com.lanshare.app.core.ErrorLog
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.security.MessageDigest
import java.util.concurrent.Executors

/** Recoverable, device-only drafts. Vault pictures never instantiate this class. */
internal class ImageDoodleDraft(private val folder: File, key: String) {
    private companion object {
        const val VERSION = 1
        const val MAX_DRAFTS = 12
        const val MAX_STROKES = 2000
        const val MAX_POINTS = 150_000
        val worker = Executors.newSingleThreadExecutor { task -> Thread(task, "doodle-drafts").apply { isDaemon = true } }
    }

    private val name = MessageDigest.getInstance("SHA-256").digest(key.toByteArray()).joinToString("") { "%02x".format(it) }
    private val file = AtomicFile(File(folder, "$name.doodle"))

    /** Called off the main thread. Earlier writes finish before the file is read. */
    fun read(): List<DoodleStroke> = worker.submit<List<DoodleStroke>> {
        try {
            DataInputStream(file.openRead().buffered()).use { input ->
                check(input.readInt() == VERSION)
                val count = input.readInt()
                check(count in 1..MAX_STROKES)
                var total = 0
                List(count) {
                    val color = input.readInt()
                    val width = input.readFloat()
                    val points = input.readInt()
                    check(width > 0f && width <= 1f && points in 1..(MAX_POINTS - total))
                    total += points
                    fun coordinate() = input.readFloat().also { check(it.isFinite()) }
                    val stroke = DoodleStroke(color, width, coordinate(), coordinate())
                    repeat(points - 1) { stroke.add(coordinate(), coordinate()) }
                    stroke
                }
            }
        } catch (_: FileNotFoundException) {
            emptyList()
        } catch (error: Exception) {
            ErrorLog.exception("Doodle draft", error)
            emptyList()
        }
    }.get()

    fun save(strokes: List<DoodleStroke>) {
        worker.execute {
            if (strokes.isEmpty()) { file.delete(); return@execute }
            if (strokes.size > MAX_STROKES || strokes.sumOf { it.points.size } > MAX_POINTS) return@execute
            try {
                folder.mkdirs()
                val stream = file.startWrite()
                try {
                    val output = DataOutputStream(stream.buffered())
                    output.writeInt(VERSION)
                    output.writeInt(strokes.size)
                    for (stroke in strokes) {
                        output.writeInt(stroke.color)
                        output.writeFloat(stroke.width)
                        output.writeInt(stroke.points.size)
                        for (point in stroke.points) { output.writeFloat(point.x); output.writeFloat(point.y) }
                    }
                    output.flush()
                    file.finishWrite(stream)
                } catch (error: Exception) {
                    file.failWrite(stream)
                    throw error
                }
                folder.listFiles { f -> f.extension == "doodle" }?.filter { it != file.baseFile }
                    ?.sortedByDescending { it.lastModified() }?.drop(MAX_DRAFTS - 1)?.forEach { AtomicFile(it).delete() }
            } catch (error: Exception) {
                ErrorLog.exception("Doodle draft", error)
            }
        }
    }
}
