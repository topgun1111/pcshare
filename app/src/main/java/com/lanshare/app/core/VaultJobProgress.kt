package com.lanshare.app.core

import com.lanshare.app.core.vault.VaultPhase
import com.lanshare.app.core.vault.VaultStore
import com.lanshare.app.core.vault.VaultSession
import java.util.concurrent.CancellationException

/** Shared vault job data is also visible to the system notification. Publish stages and safe errors only. */
internal class VaultJobProgress(private val job: Job, private val store: VaultStore) {
    private var completedWork = 0L
    private var size = 0L
    private var fileNumber = 0
    private var inFile = false
    val locked get() = VaultSession.store !== store || !store.isOpen
    private var phase: VaultPhase? = null

    fun check() {
        if (job.cancel) throw CancellationException()
        check(!locked) { "vault locked" }
    }

    fun plan(sizes: Sequence<Long>) {
        var total = 0L
        var files = 0
        for (size in sizes) {
            check()
            files++
            total += size * 2
        }
        job.filesTotal = files
        job.total = total
    }

    fun begin(size: Long) {
        check()
        this.size = size
        fileNumber++
        inFile = true
        phase = null
        job.begin("Opening file", 0)
    }

    fun update(phase: VaultPhase, bytes: Long) {
        check()
        val streaming = phase != VaultPhase.SAVE && phase != VaultPhase.REMOVE_ORIGINAL
        if (this.phase != phase) {
            this.phase = phase
            val label = phase.label + " · File " + fileNumber
            job.begin(label, if (streaming) size else 0)
        }
        if (streaming) job.curDone = bytes
        val work = when (phase) {
            VaultPhase.ENCRYPT, VaultPhase.DECRYPT -> minOf(bytes, size)
            VaultPhase.VERIFY_VAULT, VaultPhase.VERIFY_RESTORE -> size + minOf(bytes, size)
            VaultPhase.SAVE, VaultPhase.REMOVE_ORIGINAL -> size * 2
            else -> 0L
        }
        job.done = completedWork + work
    }

    fun complete() {
        completedWork += size * 2
        job.done = completedWork
        job.files++
        inFile = false
        size = 0
    }

    fun fail(error: Exception) {
        job.failed++
        val message = vaultProblem(error)
        job.addProblem(if (inFile) "File $fileNumber: $message" else message)
        inFile = false
        job.done = completedWork
        size = 0
    }

    fun finish(completeMessage: String, failedMessage: String) {
        job.cur = ""
        when {
            job.cancel -> job.state = "cancel"
            job.failed > 0 -> { job.error = failedMessage; job.state = "error" }
            else -> { job.note = completeMessage; job.state = "done" }
        }
    }
}

internal fun vaultProblem(error: Exception): String {
    val reason = error.message.orEmpty()
    return when {
        reason.contains("no space", ignoreCase = true) || reason.contains("not enough free space", ignoreCase = true) ->
            "Storage is full. Free up space and try again."
        error is SecurityException || reason.contains("permission denied", ignoreCase = true) ||
            reason.contains("EACCES") || reason.contains("EPERM") ->
            "Storage permission was denied. Check the app’s file access and destination."
        error is com.lanshare.app.core.vault.VaultCorruptException ||
            reason == "verification failed" || reason == "written copy does not match" ->
            "The file could not be verified. Its source copy was kept."
        reason.startsWith("could not remove original") ->
            "The verified vault copy was saved, but the original could not be removed."
        reason.contains("checkpoint") || reason.contains("cleanup failed") -> 
            "Vault recovery could not be saved or cleaned up. Check storage and resume after unlocking."
        reason == "source is missing; check its location" -> 
            "A source is missing. Check whether it was already moved or removed before resuming."
        reason == "no such item" || reason.contains("ENOENT") ->
            "An item disappeared before it could be processed."
        reason == "cannot create the destination folder" || reason == "could not move the file into place" ->
            "The destination could not be written. Check that the folder or storage device is available."
        reason == "vault folder changed during restore" ->
            "A vault folder changed during restore. Restore the remaining items again."
        reason == "cannot list source folder" ->
            "A source folder could not be read. Check access to the folder."
        else -> "The file could not be read or written. Check that the storage device is accessible."
    }
}
