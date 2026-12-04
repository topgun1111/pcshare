package com.lanshare.app.core

import com.lanshare.app.core.vault.*
import org.json.JSONObject
import java.util.UUID

/** One recoverable vault transfer at a time; no private paths in UI or notifications. */
internal object VaultTransferJobs {
    @Volatile private var active = false
    @Synchronized fun start(st: VaultStore, kind: String, items: List<String>, unavailable: Int = 0): String {
        if (active) return "busy"
        if (!st.isOpen) return "locked"
        return try {
            if (VaultTransferJournal.read(st) != null || VaultRestoreCheckpoint.read(st) != null) return "pending"
            val j = VaultTransferJournal.new(kind, items)
            if (j.pending.isEmpty()) return "bad"
            j.save(st)
            launch(st, j, false, unavailable)
        } catch (_: Exception) { "recovery-error" }
    }
    @Synchronized fun info(): String {
        if (active) return ""
        val st = VaultSession.store ?: return ""
        return try {
            val j = VaultTransferJournal.read(st)
            val cp = VaultRestoreCheckpoint.read(st)
            if (j == null && cp == null) "" else JSONObject().put("id", j?.id ?: "restore-stage")
                .put("completed", j?.completed ?: 0).put("total", j?.total ?: 1)
                .put("remaining", j?.pending?.size ?: 1).toString()
        } catch (_: Exception) { JSONObject().put("error", true).put("id", "recovery-error").toString() }
    }
    @Synchronized fun resume(): String {
        if (active) return "busy"
        val st = VaultSession.store ?: return "locked"
        return try {
            VaultRestoreCheckpoint.cleanup(st)
            val j = VaultTransferJournal.read(st) ?: VaultRestoreCheckpoint.read(st)?.let {
                VaultTransferJournal.new("restore", listOf(it.node)).also { j -> j.save(st) }
            } ?: return "bad"
            launch(st, j, true)
        } catch (_: Exception) { "recovery-error" }
    }
    @Synchronized fun discard(): String {
        if (active) return "busy"
        val st = VaultSession.store ?: return "locked"
        return try {
            val cp = VaultRestoreCheckpoint.read(st)
            if (cp != null && !cp.cleanTemp()) return "recovery-error"
            st.clearTransferRecord("restore-stage")
            st.clearTransferRecord("transfer")
            "ok"
        } catch (_: Exception) { "recovery-error" }
    }
    private fun launch(st: VaultStore, j: VaultTransferJournal, retry: Boolean, unavailable: Int = 0): String {
        val jid = UUID.randomUUID().toString().replace("-", "").take(8)
        val label = when (j.kind) { "restore" -> "Restore from vault"; "copy" -> "Copy to vault"; else -> "Move to vault" }
        Jobs.prune()
        val job = Job(label).apply { vaultTransfer = true; total = 0; cur = "Counting files…" }
        if (unavailable > 0) {
            job.failed = unavailable
            job.addProblem("$unavailable selected item(s) were not accessible or were symbolic links.")
        }
        active = true
        Jobs.all[jid] = job
        com.lanshare.app.LanShareService.refresh()
        Thread({
            var wake: android.os.PowerManager.WakeLock? = null
            try {
                val ctx = Core.appCtx
                if (ctx != null) {
                    try {
                        androidx.core.content.ContextCompat.startForegroundService(ctx,
                            android.content.Intent(ctx, com.lanshare.app.LanShareService::class.java))
                    } catch (_: Exception) { }
                    try {
                        wake = ctx.getSystemService(android.os.PowerManager::class.java)
                            .newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "PCShare:vault-transfer")
                        wake?.acquire(6L * 60 * 60 * 1000)
                    } catch (_: Exception) { }
                }
                if (j.kind == "restore") VaultRestoreJob.work(job, st, j)
                else VaultLockJob.work(job, st, j, retry)
            } catch (_: Throwable) {
                job.error = "Vault operation stopped. Unlock and resume remaining items."
                job.state = "error"
            } finally {
                try { if (wake?.isHeld == true) wake?.release() } catch (_: Exception) { }
                if (job.state == "run") job.state = "error"
                job.end = System.currentTimeMillis()
                active = false
                com.lanshare.app.VaultMode.dirty = true
                com.lanshare.app.LanShareService.refresh()
            }
        }, "vault-transfer-$jid").also { it.isDaemon = true }.start()
        return "ok:$jid"
    }
}
