package com.lanshare.app.core

import com.lanshare.app.core.vault.VaultRestore
import com.lanshare.app.core.vault.VaultSession
import com.lanshare.app.core.vault.VaultStore
import java.util.concurrent.CancellationException
import java.io.File
import java.util.UUID

/** "Restore" in vault mode: decrypts the selected vault items back to the place they were locked from ([VaultRestore]); the vault copy goes only after the written file was verified.
 *  Like [VaultLockJob] the job text is neutral (no names / paths) so progress cards and notifications leak nothing. */
object VaultRestoreJob {
    /** Where items without a recorded origin (share sheet / picker imports) are put: Download/<name>/... */
    const val FALLBACK = "Vault restored"

    /** [vpaths] = virtual vault paths ("/Folder/file"). "ok:<jobId>" | "locked" | "bad". */
    fun start(vpaths: List<String>): String {
        val st = VaultSession.store
        if (st == null || !st.isOpen) return "locked"
        val fs = VaultFs()
        val ids = ArrayList<String>()
        for (p in vpaths) { val n = try { fs.nodeAtOrNull(p) } catch (_: Exception) { null }; if (n != null) ids.add(n.id) }
        if (vpaths.any { vnorm(it) == "/" }) { ids.clear(); st.list(null).forEach { ids.add(it.id) } }   // "/" = restore everything
        if (ids.isEmpty()) return "bad"
        val jid = UUID.randomUUID().toString().replace("-", "").take(8)
        Jobs.prune()
        val job = Job("Restore from vault").apply {
            vaultTransfer = true
            total = 0
            cur = "Counting files…"
        }
        Jobs.all[jid] = job
        Thread({ work(job, st, ids.toSet()) }, "vrestore-$jid").also { it.isDaemon = true }.start()
        return "ok:$jid"
    }

    private fun work(job: Job, st: VaultStore, ids: Set<String>) {
        val ctx = Core.appCtx
        val fallback = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), FALLBACK)
        val scan = ArrayList<String>()
        val progress = VaultJobProgress(job, st)
        try {
            val nodes = st.allNodes()
            val byId = nodes.associateBy { it.id }
            val byParent = nodes.groupBy { it.parent }
            val roots = ids.filter { id ->
                generateSequence(byId[id]?.parent) { byId[it]?.parent }.none { it in ids }
            }
            val sizes = sequence {
                val pending = ArrayDeque(roots)
                while (pending.isNotEmpty()) {
                    progress.check()
                    val node = byId[pending.removeLast()] ?: continue
                    if (node.dir) byParent[node.id]?.forEach { pending.addLast(it.id) }
                    else yield(node.size)
                }
            }
            progress.plan(sizes)
            job.cur = "Preparing to restore…"
            VaultRestore.run(st, roots, fallback, { job.cancel }, { file ->
                scan.add(file.path)
                progress.complete()
            }, { progress.begin(it.size) }, progress::update, progress::fail)
            progress.finish("${job.files} file(s) restored",
                "${job.failed} problem(s) while restoring from the vault. See details below.")
        } catch (_: CancellationException) {
            job.state = "cancel"
        } catch (e: Exception) {
            job.error = if (progress.locked) "Vault locked. Unlock it to continue." else vaultProblem(e)
            job.state = "error"
        } finally {
            if (ctx != null && scan.isNotEmpty()) try {
                android.media.MediaScannerConnection.scanFile(ctx, scan.toTypedArray(), null, null)
            } catch (_: Exception) { }
            com.lanshare.app.VaultMode.dirty = true
            job.end = System.currentTimeMillis()
        }
    }
}
