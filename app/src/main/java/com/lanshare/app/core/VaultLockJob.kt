package com.lanshare.app.core

import com.lanshare.app.core.vault.VaultSession
import com.lanshare.app.core.vault.VaultStore
import java.io.File
import java.util.concurrent.CancellationException
import java.util.UUID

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
        val jid = UUID.randomUUID().toString().replace("-", "").take(8)
        Jobs.prune()
        val job = Job(if (removeOriginal) "Move to vault" else "Copy to vault").apply {
            vaultTransfer = true
            total = 0
            cur = "Counting files…"
        }
        Jobs.all[jid] = job
        Thread({ work(job, st, files, removeOriginal, paths.size - files.size) }, "vlock-$jid").also { it.isDaemon = true }.start()
        return "ok:$jid"
    }

    private fun sizes(file: File, progress: VaultJobProgress): Sequence<Long> = sequence {
        progress.check()
        if (!Core.local.isLink(file)) {
            if (file.isDirectory) {
                file.listFiles()?.forEach { yieldAll(sizes(it, progress)) }
            } else if (file.isFile) yield(file.length())
        }
    }

    private fun work(job: Job, st: VaultStore, files: List<File>, removeOriginal: Boolean, unavailable: Int) {
        val progress = VaultJobProgress(job, st)
        try {
            if (unavailable > 0) {
                job.failed = unavailable
                job.addProblem("$unavailable selected item(s) could not be opened or were symbolic links.")
            }
            progress.plan(files.asSequence().flatMap { sizes(it, progress) })
            job.cur = "Preparing to encrypt…"
            for (file in files) {
                progress.check()
                try {
                    if (file.isDirectory) {
                        st.lockFolder(file, null, removeOriginal, { job.cancel }, { progress.begin(it.length()) },
                            progress::update, progress::complete, progress::fail)
                    } else {
                        progress.begin(file.length())
                        st.lockFile(file, null, removeOriginal, progress::update)
                        progress.complete()
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: IllegalStateException) { throw e }
                catch (e: Exception) { progress.fail(e) }
            }
            val action = if (removeOriginal) "moved" else "copied"
            progress.finish("${job.files} file(s) $action to the vault",
                "${job.failed} problem(s) while adding files to the vault. See details below.")
        } catch (_: CancellationException) {
            job.state = "cancel"
        } catch (e: Exception) {
            job.error = if (progress.locked) "Vault locked. Unlock it to continue." else vaultProblem(e)
            job.state = "error"
        } finally {
            job.end = System.currentTimeMillis()
        }
    }
}
