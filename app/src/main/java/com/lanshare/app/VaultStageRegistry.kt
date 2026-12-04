package com.lanshare.app

import android.content.Context
import android.os.Build
import android.os.Environment
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.lanshare.app.core.vault.VaultGuard
import java.io.File
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** App-private, Keystore-encrypted pointer to the one plaintext restore staging file.
 * Allows cleanup after process death without unlocking the vault or saving its key.
 * Never stores a final output path, file contents, or original file name. */
internal object VaultStageRegistry {
    private const val ALIAS = "pcshare-vault-staging-v1"
    private fun record(ctx: Context) = AtomicFile(File(ctx.filesDir, "vault-stage-cleanup.enc"))
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true).build())
            generateKey()
        }
    }
    private fun safe(f: File): Boolean = f.isAbsolute && VaultGuard.isRestoreStageName(f.name) &&
        f.parentFile?.canonicalPath == f.parentFile?.absolutePath &&
        f.canonicalPath == f.absolutePath && !f.isDirectory &&
        !VaultGuard.isVaultPath(f.parentFile!!.path)

    private fun read(ctx: Context): File? {
        val af = record(ctx)
        if (!af.baseFile.exists() && !File(af.baseFile.path + ".bak").exists()) return null
        val raw = af.readFully()
        require(raw.size in 28..65536)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, raw.copyOf(12)))
        val pt = cipher.doFinal(raw, 12, raw.size - 12)
        try { return File(pt.toString(Charsets.UTF_8)) } finally { pt.fill(0) }
    }
    @Synchronized fun cleanup(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) return false
        return try {
            val f = read(ctx) ?: return true
            if (!safe(f)) return false
            if (f.exists() && !f.delete()) return false
            record(ctx).delete()
            true
        } catch (_: Exception) { false }
    }
    @Synchronized fun register(ctx: Context, f: File) {
        if (!safe(f)) throw IOException("invalid restore staging location")
        val previous = read(ctx)
        if (previous != null && previous != f && !cleanup(ctx)) throw IOException("restore temporary file cleanup failed")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val pt = f.absolutePath.toByteArray(Charsets.UTF_8)
        val encrypted = try { cipher.iv + cipher.doFinal(pt) } finally { pt.fill(0) }
        val af = record(ctx)
        val output = af.startWrite()
        try { output.write(encrypted); af.finishWrite(output) }
        catch (e: Throwable) { af.failWrite(output); throw e }
    }
    @Synchronized fun removed(ctx: Context, f: File) {
        try { if (read(ctx) == f && !f.exists()) record(ctx).delete() } catch (_: Exception) { }
    }
}
