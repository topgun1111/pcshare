package com.lanshare.app.core.vault

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.CancellationException

/**
 * "Restore to original location": decrypts vault items back to the path they were locked from ([VaultNode.orig]).
 * Pure JVM. Nothing is ever overwritten (a taken name gets " (2)"), the vault copy is removed only after the written file was
 * re-read and matched byte for byte (length + SHA-256), and a failed item simply stays in the vault.
 * Items without a recorded origin (share sheet / picker imports) go to [fallback] below their vault folder structure.
 */
object VaultRestore {
    class Result {
        var restored = 0
        var failed = 0
        val problems = ArrayList<String>()
        val files = ArrayList<File>()
    }

    /** Where [n] should land: its own origin, else (parent's destination) / name, else [fallback] / path inside the vault. Never inside a vault folder, never with "..". */
    fun destOf(st: VaultStore, n: VaultNode, fallback: File): File {
        val names = ArrayList<String>(); var base: File? = null; var cur: VaultNode? = n
        while (cur != null && base == null) {
            if (cur.orig.isNotEmpty()) base = File(cur.orig) else { names.add(cur.name); cur = cur.parent?.let { st.get(it) } }
        }
        val rel = names.asReversed()
        var f = base ?: fallback
        for (x in rel) f = File(f, x)
        if (safe(f)) return f
        if (rel.isEmpty()) return File(fallback, n.name)
        var g = fallback; for (x in rel) g = File(g, x)
        return g
    }

    private fun safe(f: File): Boolean {
        val p = f.path.replace('\\', '/')
        return f.isAbsolute && p.split('/').none { it == ".." } && !VaultGuard.isVaultName(p)
    }

    private fun unique(dir: File, name: String): File {
        var f = File(dir, name); if (!f.exists()) return f
        val dot = name.lastIndexOf('.').takeIf { it > 0 } ?: name.length
        var i = 2; while (true) { f = File(dir, name.substring(0, dot) + " ($i)" + name.substring(dot)); if (!f.exists()) return f; i++ }
    }

    private fun sha(f: File, progress: VaultProgress): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(f).use { input ->
            readVaultBytes(input, { progress(VaultPhase.VERIFY_RESTORE, it) }) { buffer, count -> md.update(buffer, 0, count) }
        }
        return md.digest()
    }

    /** [progress] starts a file and [bytes] tracks its write and verification passes. */
    fun run(st: VaultStore, ids: List<String>, fallback: File, cancel: () -> Boolean = { false },
            onFile: (File) -> Unit = {}, progress: (VaultNode) -> Unit = {},
            bytes: VaultProgress = { _, _ -> }, onFailure: (Exception) -> Unit = {}): Result {
        val r = Result()
        for (id in ids) {
            if (cancel()) break
            val n = st.get(id)
            if (n == null) {
                val error = IOException("no such item")
                r.failed++
                r.problems.add("Item is no longer in the vault")
                onFailure(error)
            } else node(st, n, fallback, r, cancel, onFile, progress, bytes, onFailure)
        }
        return r
    }

    private fun node(
        st: VaultStore, n: VaultNode, fb: File, r: Result, cancel: () -> Boolean, onFile: (File) -> Unit,
        progress: (VaultNode) -> Unit, bytes: VaultProgress, onFailure: (Exception) -> Unit
    ): Boolean = try {
        if (n.dir) {
            var all = true
            for (c in st.list(n.id)) {
                if (cancel()) { all = false; break }
                if (!node(st, c, fb, r, cancel, onFile, progress, bytes, onFailure)) all = false
            }
            if (all && !cancel()) {
                val dir = destOf(st, n, fb)
                if (!(dir.isDirectory || dir.mkdirs())) throw IOException("cannot create the destination folder")
                synchronized(st) {
                    if (st.list(n.id).isNotEmpty()) throw IOException("vault folder changed during restore")
                    st.delete(n.id)
                }
                true
            } else false
        } else {
            progress(n)
            file(st, n, fb, onFile) { phase, count ->
                if (cancel()) throw CancellationException()
                bytes(phase, count)
            }
            r.restored++
            true
        }
    } catch (e: CancellationException) { throw e }
    catch (e: IllegalStateException) { throw e }
    catch (e: Exception) {
        r.failed++
        if (r.problems.size < 30) r.problems.add(n.name + " (" + (e.message ?: e.javaClass.simpleName) + ")")
        onFailure(e)
        false
    }

    private fun file(st: VaultStore, n: VaultNode, fb: File, onFile: (File) -> Unit, progress: VaultProgress) {
        progress(VaultPhase.DECRYPT, 0)
        var dest = destOf(st, n, fb)
        var dir = dest.parentFile ?: fb
        if (!(dir.isDirectory || dir.mkdirs())) { dir = fb; dest = File(fb, n.name); if (!(dir.isDirectory || dir.mkdirs())) throw IOException("cannot create the destination folder") }
        VaultRestoreCheckpoint.cleanup(st)
        val previous = VaultRestoreCheckpoint.read(st)
        if (previous != null) {
            if (previous.node != n.id) throw IOException("another restore needs recovery")
            val saved = File(previous.target)
            if (safe(saved) && !VaultGuard.isVaultPath(saved.path) && saved.isFile &&
                saved.canonicalPath == saved.absolutePath && saved.length() == n.size) {
                val expected = MessageDigest.getInstance("SHA-256")
                st.open(n.id).use { rd ->
                    readVaultBytes(rd, { progress(VaultPhase.DECRYPT, it) }) { b, count -> expected.update(b, 0, count) }
                }
                if (MessageDigest.isEqual(expected.digest(), sha(saved, progress))) {
                    progress(VaultPhase.SAVE, 0)
                    st.delete(n.id)
                    st.clearTransferRecord("restore-stage")
                    onFile(saved)
                    return
                }
            }
            st.clearTransferRecord("restore-stage")
        }
        val free = try { dir.usableSpace } catch (_: Exception) { 0L }
        if (n.size > 0 && free > 0 && n.size + (5L shl 20) > free) throw IOException("not enough free space")
        dir = dir.canonicalFile
        if (VaultGuard.isVaultPath(dir.path)) throw IOException("cannot create the destination folder")
        val tmp = File(dir, ".vault-" + java.util.UUID.randomUUID() + ".lsvpart")
        var target = unique(dir, dest.name)
        var checkpoint = VaultRestoreCheckpoint(n.id, tmp.absolutePath, target.absolutePath)
        checkpoint.save(st)
        var renamed = false
        try {
            VaultRestoreCheckpoint.onStaged?.invoke(tmp)
            if (!tmp.createNewFile()) throw IOException("could not create restore temporary file")
            val md = MessageDigest.getInstance("SHA-256")
            FileOutputStream(tmp).use { o ->
                st.open(n.id).use { rd ->
                    readVaultBytes(rd, { progress(VaultPhase.DECRYPT, it) }) { buffer, count ->
                        md.update(buffer, 0, count)
                        o.write(buffer, 0, count)
                    }
                }
                o.fd.sync()
            }
            if (tmp.length() != n.size || !MessageDigest.isEqual(md.digest(), sha(tmp, progress))) throw IOException("written copy does not match")
            synchronized(st) {
                progress(VaultPhase.SAVE, 0)
                if (st.get(n.id) == null) throw IOException("no such item")
                if (target.exists()) {
                    target = unique(dir, dest.name)
                    checkpoint = checkpoint.copy(target = target.absolutePath)
                    checkpoint.save(st)
                }
                if (!tmp.renameTo(target)) throw IOException("could not move the file into place")
                renamed = true
                VaultRestoreCheckpoint.onRemoved?.invoke(tmp)
                if (n.mtime > 0) target.setLastModified(n.mtime)
                st.delete(n.id)
                st.clearTransferRecord("restore-stage")
            }
            onFile(target)
        } catch (e: Throwable) {
            if (!renamed) {
                try { if (checkpoint.cleanTemp()) st.clearTransferRecord("restore-stage") } catch (_: Exception) { }
            }
            throw e
        }
    }
}
