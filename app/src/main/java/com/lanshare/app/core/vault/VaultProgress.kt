package com.lanshare.app.core.vault

import java.io.InputStream

enum class VaultPhase(val label: String) {
    CHECK_SOURCE("Checking the original"),
    CHECK_EXISTING("Checking the existing vault copy"),
    ENCRYPT("Encrypting"),
    VERIFY_VAULT("Verifying the encrypted copy"),
    DECRYPT("Decrypting and writing"),
    VERIFY_RESTORE("Verifying the restored copy"),
    SAVE("Saving the verified copy"),
    REMOVE_ORIGINAL("Removing the verified original")
}

/** Bytes processed within the current phase. Callers can throw CancellationException to stop. */
typealias VaultProgress = (VaultPhase, Long) -> Unit

internal fun readVaultBytes(input: InputStream, onBytes: (Long) -> Unit, consume: (ByteArray, Int) -> Unit) {
    val buffer = ByteArray(64 * 1024)
    var total = 0L
    onBytes(total)
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        consume(buffer, read)
        total += read
        onBytes(total)
    }
}
