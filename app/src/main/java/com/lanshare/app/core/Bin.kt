package com.lanshare.app.core

import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

/**
 * Recycle bin for this phone's storage: "<root>/.LANShare Bin/<id>/{<original name>, .meta}".
 * Same volume as the files -> moving in/out is a rename (instant, no copy). Entries older than [KEEP_DAYS] are purged at start.
 * Only deletes the user asks for go through here; internal clean-up (half-copied files, move sources) stays permanent via Endpoint.remove.
 */
object Bin {
    const val NAME = ".LANShare Bin"
    const val KEEP_DAYS = 30L
    private const val META = ".meta"

    class Entry(val id: String, val name: String, val dir: Boolean, val size: Long, val from: String, val at: Long) {
        /** Name in the bin folder view: [name], or "name (xxxx).ext" (xxxx = end of the id) when several deleted items share the name. */
        @Volatile var shown: String = name
        fun toJson(): JSONObject = JSONObject().put("id", id).put("name", name).put("shown", shown).put("dir", dir).put("size", size).put("from", from).put("at", at)
    }

    /** Whole days left before the automatic purge of an item deleted at [atSec] (epoch seconds); never below 0. */
    fun leftDays(atSec: Long): Long = maxOf(0L, KEEP_DAYS - (System.currentTimeMillis() / 1000 - atSec) / 86400)

    private fun root(): File = File(Core.local.root, NAME)

    /** Paths inside the bin (or the bin itself) are never re-trashed: deleting there is permanent. */
    fun inBin(v: String): Boolean = vnorm(v).trimStart('/').let { it == NAME || it.startsWith("$NAME/") }

    fun canTrash(v: String): Boolean = arcSplit(vnorm(v)) == null && vnorm(v) != "/" && !inBin(v) &&
        !com.lanshare.app.core.vault.VaultGuard.isVaultName(v) && !com.lanshare.app.core.vault.VaultGuard.isVaultPath(v)

    /** Moves [v] into the bin; [progress] gets the name once. Returns the bin id (for Restore / undo). Throws when it cannot (nothing is deleted then). */
    @Synchronized fun trash(v: String, progress: ((String) -> Unit)? = null): String {
        if (com.lanshare.app.core.vault.VaultGuard.isVaultName(v) || com.lanshare.app.core.vault.VaultGuard.isVaultPath(v)) throw Denied("not found")
        val src = Core.local.real(v)
        if (src == Core.local.root) throw Denied("cannot delete the shared root")
        val link = Core.local.isLink(src)
        if (!src.exists() && !link) throw NotFound("No such file or directory")
        val id = System.currentTimeMillis().toString(36) + UUID.randomUUID().toString().replace("-", "").take(4)
        val box = File(root(), id)
        val dst = File(box, src.name)
        val isDir = !link && src.isDirectory
        val size = if (!isDir) src.length() else 0L
        val rel = vnorm(v)
        val meta = JSONObject().put("name", src.name).put("dir", isDir).put("size", size).put("from", rel).put("at", System.currentTimeMillis()).toString()
        try {
            if (!box.mkdirs()) throw IOException("could not create the recycle bin")
            File(box, META).writeText(meta)
            try { File(root(), ".nomedia").createNewFile() } catch (_: Exception) {}   // keep the gallery from indexing deleted pictures
            if (!src.renameTo(dst)) throw IOException("could not move ${src.name} to the recycle bin")
            PdfPageCache.onPdfRemoved(src)
        } catch (e: Exception) {
            try { box.deleteRecursively() } catch (_: Exception) {}
            // Android did not let the app move it (files of other apps, no "All files access"): with Settings > Root access on, do the same move through su
            if (!(Cfg.rootEnabled() && RootShell.granted())) throw e
            val q = RootShell::q
            val r = RootShell.exec("mkdir -p " + q(box.path) + " && printf '%s' " + q(meta) + " > " + q(File(box, META).path) +
                " && touch " + q(File(root(), ".nomedia").path) + " && mv " + q(src.path) + " " + q(dst.path), 60)
            if (r.code != 0) {
                try { RootShell.exec("rm -rf " + q(box.path), 30) } catch (_: Exception) {}
                throw IOException(e.message + " (root move failed too: " + (r.err.trim().lines().lastOrNull { it.isNotBlank() } ?: "exit " + r.code).take(120) + ")")
            }
        }
        touch()
        IndexManager.changed(src)   // name index: the item left its folder (the bin folder itself is never indexed)
        progress?.invoke(src.name)
        return id
    }

    /** Entries (newest first). Folders starting with "." (being deleted) are skipped. Not locked: a long delete never blocks the list. */
    fun list(): List<Entry> {
        val out = ArrayList<Entry>()
        root().listFiles()?.forEach { box ->
            if (!box.isDirectory || box.name.startsWith(".")) return@forEach
            try {
                val m = JSONObject(File(box, META).readText())
                val name = m.getString("name")
                if (!File(box, name).exists() && !Core.local.isLink(File(box, name))) return@forEach
                out.add(Entry(box.name, name, m.optBoolean("dir"), m.optLong("size"), m.optString("from", "/$name"), m.optLong("at")))
            } catch (_: Exception) {}
        }
        val sorted = out.sortedByDescending { it.at }
        sorted.groupBy { it.name.lowercase() }.values.filter { it.size > 1 }.forEach { g ->
            g.forEach { e -> val (b, x) = splitExt(e.name); e.shown = if (e.dir) e.name + " (" + e.id.takeLast(4) + ")" else b + " (" + e.id.takeLast(4) + ")" + x }
        }
        return sorted
    }

    // ---- folder view: "/.LANShare Bin/<shown name>/<sub path>" is a virtual path that LocalFs maps to "/.LANShare Bin/<id>/<name>/<sub path>"
    // (LocalFs.real / lreal call [physical]), so listing, thumbnails, viewers, copy-out and info work on the deleted items like anywhere else.
    @Volatile private var viewAt = 0L
    @Volatile private var viewList: List<Entry> = emptyList()

    /** [list] cached for 3 s (path resolution runs on every request); every change of the bin drops it. */
    private fun view(): List<Entry> {
        val now = System.currentTimeMillis()
        if (now - viewAt > 3000) { viewList = list(); viewAt = now }
        return viewList
    }
    private fun touch() { viewAt = 0L }

    /** True for the bin folder itself ("/.LANShare Bin"). */
    fun isRoot(v: String): Boolean = vnorm(v).trimStart('/') == NAME

    /**
     * Rewrites a virtual bin path to the real one; every other path (and the physical "/.LANShare Bin/<id>/..." form, and ".del-..." leftovers) comes back unchanged.
     * A shown name that no entry has stays unchanged too (the caller then gets the normal "No such file").
     */
    fun physical(v: String): String {
        val n = vnorm(v).trimStart('/')
        if (!n.startsWith("$NAME/")) return v
        val seg = n.substring(NAME.length + 1).substringBefore('/')
        return resolve(v, view(), seg.startsWith(".") || File(root(), seg).isDirectory)
    }

    /** Pure part of [physical] (JVM-testable): [physicalSeg] = the second segment is a dot name or an existing id folder, so the path is already physical. */
    internal fun resolve(v: String, entries: List<Entry>, physicalSeg: Boolean): String {
        val n = vnorm(v).trimStart('/')
        if (!n.startsWith("$NAME/") || physicalSeg) return v
        val rest = n.substring(NAME.length + 1)
        val seg = rest.substringBefore('/')
        val e = entries.firstOrNull { it.shown == seg } ?: return v
        val sub = rest.substring(seg.length)   // "" or "/deeper/path"
        if (sub.split('/').any { it == ".." }) return v   // never climb out of the deleted item
        return "/$NAME/${e.id}/${e.name}$sub"
    }

    /** Rows of the bin folder in the normal listing format: shown name, folder flag, size, DELETION time as the date, item count for folders, [Item.bid] for Restore. */
    fun rootItems(counts: Boolean): List<Item> {
        touch()
        return view().map { e ->
            val f = File(File(root(), e.id), e.name)
            val n = if (e.dir && counts) try { f.list()?.size } catch (_: Exception) { null } else null
            Item(e.shown, e.dir, e.size, e.at / 1000, n, null, false, e.id)
        }
    }

    private val restoreLock = Any()

    /** Puts the item back where it came from (missing folders are recreated; a taken name becomes "name (1)"). Returns the path it ended up at. */
    fun restore(id: String): String = synchronized(restoreLock) {
        val box = entryDir(id)
        val m = JSONObject(File(box, META).readText())
        val name = m.getString("name")
        val item = File(box, name)
        if (!item.exists() && !Core.local.isLink(item)) throw NotFound("Item is gone from the recycle bin")
        val from = vnorm(m.optString("from", "/$name"))
        val parentV = vdir(from)
        val parent = Core.local.real(parentV)
        if (!parent.isDirectory && !parent.mkdirs()) throw IOException("could not recreate the folder $parentV")
        var target = File(parent, name)
        var n = 1
        val dot = name.lastIndexOf('.').let { if (it <= 0 || m.optBoolean("dir")) name.length else it }
        while (target.exists() || Core.local.isLink(target)) { target = File(parent, name.substring(0, dot) + " ($n)" + name.substring(dot)); n++ }
        if (!item.renameTo(target)) throw IOException("could not restore $name")
        box.deleteRecursively()
        touch()
        IndexManager.changed(target)   // name index: the item is back in its folder
        vjoin(parentV, target.name)
    }

    /**
     * Takes the entry out of the bin at once (an atomic rename to ".del-<id>", so it vanishes from [list] immediately)
     * and returns the folder that still has to be deleted - see [wipe]. Falls back to the entry itself when the rename fails.
     */
    private fun detach(id: String): File {
        val box = entryDir(id)
        val gone = File(root(), ".del-$id")
        touch()
        return if (box.renameTo(gone)) gone else box
    }

    private fun wipe(f: File) { if (!deleteTree(f)) throw IOException("could not delete everything in ${f.name}") }

    fun purge(id: String) = wipe(detach(id))

    /** Removes the leftovers of an interrupted delete. */
    fun sweepDeleted() { try { root().listFiles()?.forEach { if (it.name.startsWith(".del-")) deleteTree(it) } } catch (_: Exception) {} }

    // ---- background task: restore / delete / empty run on their own thread, the UI polls [status] and shows the progress
    class Task(val op: String, @Volatile var total: Int, @Volatile var totalBytes: Long = 0L) {
        @Volatile var done = 0
        @Volatile var failed = 0
        @Volatile var bytes = 0L          // size of the entries finished so far (of [totalBytes])
        @Volatile var cur = ""            // name of the entry being handled right now
        val started = System.currentTimeMillis()
        @Volatile var running = true
        @Volatile var cancel = false
        val errors = java.util.Collections.synchronizedList(ArrayList<String>())
        val paths = java.util.Collections.synchronizedList(ArrayList<String>())
        val gone = java.util.Collections.synchronizedList(ArrayList<String>())   // ids already out of the bin (the page removes those rows live)
        @Synchronized fun toJson(): JSONObject = JSONObject().put("op", op).put("total", total).put("done", done).put("failed", failed).put("running", running).put("cancel", cancel)
            .put("bytes", bytes).put("totalBytes", totalBytes).put("cur", cur).put("started", started).put("now", System.currentTimeMillis())
            .put("errors", org.json.JSONArray(errors.toList())).put("paths", org.json.JSONArray(synchronized(paths) { paths.toList() })).put("gone", org.json.JSONArray(synchronized(gone) { gone.toList() }))
    }
    @Volatile private var task: Task? = null

    fun status(): JSONObject? = task?.toJson()

    fun cancelTask() { task?.cancel = true }

    /** op = restore | purge | empty (ids ignored for empty). Throws when another bin task is still running. */
    @Synchronized fun start(op: String, ids0: List<String>): Task {
        if (task?.running == true) throw BadReq("the recycle bin is busy - wait for the current action to finish")
        if (op != "restore" && op != "purge" && op != "empty") throw BadReq("unknown bin op")
        // reply at once: the entry list and the sizes are gathered on the task thread (a big bin made the progress card appear late)
        val quick = if (op == "empty") (root().listFiles()?.count { it.isDirectory && !it.name.startsWith(".del-") } ?: 0) else ids0.size
        val t = Task(op, quick, 0L)
        task = t
        Thread({
            try {
                val ids = if (op == "empty") (root().listFiles()?.filter { it.isDirectory && !it.name.startsWith(".del-") }?.map { it.name } ?: emptyList()) else ids0
                t.total = ids.size
                val info = try { list().associateBy { it.id } } catch (_: Exception) { emptyMap() }
                t.totalBytes = ids.sumOf { info[it]?.size ?: 0L }
                fun process(id: String, action: () -> Unit) {
                    t.cur = info[id]?.name ?: ""
                    var failure: Exception? = null
                    try { action() } catch (e: Exception) { failure = e }
                    synchronized(t) {
                        if (failure == null) t.bytes += info[id]?.size ?: 0L
                        else {
                            t.failed++
                            if (t.errors.size < 20) t.errors.add(errText(failure))
                        }
                        t.done++
                    }
                }
                if (op == "restore") {   // one at a time: the first restored path decides where the "tap to open" toast goes
                    for (id in ids) {
                        if (t.cancel) break
                        process(id) { t.paths.add(restore(id)); t.gone.add(id) }
                    }
                } else {   // delete / empty: several entries are wiped at the same time (each is detached first, so its row leaves the list at once)
                    val pool = java.util.concurrent.Executors.newFixedThreadPool(minOf(4, maxOf(1, ids.size)))
                    try {
                        for (id in ids) pool.execute {
                            if (t.cancel) return@execute   // cancelled: entries not started yet stay in the bin
                            process(id) {
                                val detached = detach(id)
                                if (detached.name.startsWith(".del-")) t.gone.add(id)
                                wipe(detached)
                                if (!detached.name.startsWith(".del-")) t.gone.add(id)
                            }
                        }
                    } finally { pool.shutdown(); try { pool.awaitTermination(7, java.util.concurrent.TimeUnit.DAYS) } catch (_: InterruptedException) { } }
                }
            } catch (e: Exception) {
                synchronized(t) { if (t.errors.size < 20) t.errors.add(errText(e)) }
            } finally { t.cur = ""; t.running = false }
        }, "bin-$op").also { it.isDaemon = true; it.start() }
        return t
    }

    /** Start-up sweep: drops entries older than [KEEP_DAYS]. */
    fun autoPurge() {
        try {
            val cut = System.currentTimeMillis() - KEEP_DAYS * 86_400_000L
            sweepDeleted()
            list().filter { it.at in 1 until cut }.forEach { try { purge(it.id) } catch (_: Exception) {} }
        } catch (_: Exception) {}
    }

    private fun entryDir(id: String): File {
        if (id.isEmpty() || '/' in id || '\\' in id || id.startsWith(".")) throw BadReq("invalid id")
        return File(root(), id).also { if (!it.isDirectory) throw NotFound("Not in the recycle bin") }
    }

    private fun deleteTree(f: File): Boolean {
        if (!Core.local.isLink(f) && f.isDirectory) f.listFiles()?.forEach { deleteTree(it) }
        return f.delete() || !f.exists()
    }
}
