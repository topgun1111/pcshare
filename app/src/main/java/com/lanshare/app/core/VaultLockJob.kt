package com.lanshare.app.core

import com.lanshare.app.core.vault.VaultSession
import com.lanshare.app.core.vault.VaultStore
import com.lanshare.app.core.vault.VaultTransferJournal
import com.lanshare.app.core.vault.VaultGuard
import java.io.IOException
import java.io.File
import java.util.concurrent.CancellationException

/** "Lock" from the file manager: encrypts this phone's selected files/folders into the unlocked vault (root level), then removes the originals.
 *  The job text is neutral (no names / paths anywhere: label, cur, problems, error) so progress cards and notifications leak nothing. */
object VaultLockJob {
    /** "ok:<jobId>" | "locked" (vault locked or missing: the UI opens the vault screen) | "bad" (nothing lockable). */
    fun start(paths: List<String>, removeOriginal: Boolean = true): String {
        val st = VaultSession.store
        if (st == null || !st.isOpen) return "locked"
        val files = ArrayList<File>()
        for (p in paths) {
            val f = try { Core.local.lreal(p) } catch (_: Exception) { continue } // preserve the final component; don't resolve a user-selected symlink
            if (f.exists() && !Core.local.isLink(f)) files.add(f) // links are deliberately left untouched
        }
        if (files.isEmpty()) return "bad"
        val roots = files.distinctBy { it.absolutePath }.filter { f -> files.none { other ->
            other != f && other.isDirectory && f.absolutePath.startsWith(other.absolutePath.trimEnd('/') + "/") } }
        return VaultTransferJobs.start(st, if (removeOriginal) "move" else "copy", roots.map { it.absolutePath }, paths.size - files.size)
    }

    private fun sizes(file: File, progress: VaultJobProgress): Sequence<Long> = sequence {
        progress.check()
        if (!Core.local.isLink(file) && !VaultGuard.isVaultPath(file.path)) {
            if (file.isDirectory) {
                file.listFiles()?.forEach { yieldAll(sizes(it, progress)) }
            } else if (file.isFile) yield(file.length())
        }
    }

    internal fun work(job: Job, st: VaultStore, initial: VaultTransferJournal, retry: Boolean) {
        val files = initial.pending.map { File(it) }
        val removeOriginal = initial.kind == "move"
        var journal = initial
        val progress = VaultJobProgress(job, st)
        try {
            progress.plan(files.asSequence().flatMap { sizes(it, progress) })
            job.cur = "Preparing to encrypt…"
            for (file in files) {
                progress.check()
                val failures = job.failed
                try {
                    if (!file.exists()) {
                        // A move can have committed before the root checkpoint was saved.
                        // Do not infer success merely from a missing source.
                        throw IOException("source is missing; check its location")
                    }
                    if (Core.local.isLink(file) || VaultGuard.isVaultPath(file.path)) throw IOException("source is not accessible")
                    if (file.isDirectory) {
                        st.lockFolder(file, null, removeOriginal, { job.cancel }, { progress.begin(it.length()) },
                            progress::update, progress::complete, progress::fail)
                    } else {
                        progress.begin(file.length())
                        if (retry) st.retryLockFile(file, null, removeOriginal, progress::update)
                        else st.lockFile(file, null, removeOriginal, progress::update)
                        progress.complete()
                    }
                    progress.check()
                    if (job.failed == failures) {
                        journal = journal.finish(file.absolutePath)
                        journal.save(st)
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: IllegalStateException) { throw e }
                catch (e: Exception) { progress.fail(e) }
            }
            if (journal.pending.isEmpty()) st.clearTransferRecord("transfer")
            val action = if (removeOriginal) "moved" else "copied"
            progress.finish("${job.files} file(s) $action to the vault",
                "${job.failed} problem(s) while adding files to the vault. See details below.")
        } catch (_: CancellationException) {
            job.note = "${job.files} file(s) completed. Resume remaining items from vault recovery."
            job.state = "cancel"
        } catch (e: Exception) {
            job.error = if (progress.locked) "Vault locked. Unlock it to continue." else vaultProblem(e)
            job.state = "error"
        } finally {
            job.end = System.currentTimeMillis()
        }
    }
}
