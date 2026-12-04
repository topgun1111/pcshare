package com.lanshare.app.core.vault

import java.io.*
import java.util.UUID

/** Encrypted selection-root checkpoint. Unfinished files restart from zero. */
internal data class VaultTransferJournal(val id: String, val kind: String, val total: Int, val pending: List<String>) {
    val completed get() = total - pending.size
    fun finish(item: String) = copy(pending = pending - item)
    fun save(st: VaultStore) {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { d ->
            d.writeInt(1); d.writeUTF(id); d.writeUTF(kind); d.writeInt(total)
            d.writeInt(pending.size); pending.forEach { d.writeUTF(it) }
        }
        st.writeTransferRecord("transfer", out.toByteArray())
    }
    companion object {
        fun new(kind: String, items: List<String>): VaultTransferJournal {
            val roots = items.distinct()
            return VaultTransferJournal(UUID.randomUUID().toString(), kind, roots.size, roots)
        }
        fun read(st: VaultStore): VaultTransferJournal? {
            val raw = st.readTransferRecord("transfer") ?: return null
            try {
                return DataInputStream(ByteArrayInputStream(raw)).use { d ->
                    require(d.readInt() == 1)
                    val id = d.readUTF(); val kind = d.readUTF()
                    require(kind in setOf("move", "copy", "restore"))
                    val total = d.readInt(); val count = d.readInt()
                    require(count in 0..total && total <= 1_000_000)
                    VaultTransferJournal(id, kind, total, List(count) { d.readUTF() })
                }
            } finally { VaultCrypto.wipe(raw) }
        }
    }
}

/** A single authenticated staging record; never scan or remove arbitrary user files. */
internal data class VaultRestoreCheckpoint(val node: String, val temp: String, val target: String) {
    fun save(st: VaultStore) {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { d -> d.writeUTF(node); d.writeUTF(temp); d.writeUTF(target) }
        st.writeTransferRecord("restore-stage", out.toByteArray())
    }
    fun tempFile(): File {
        val f = File(temp)
        require(f.isAbsolute && f.name.matches(Regex("\\.vault-[0-9a-f-]{36}\\.lsvpart")))
        require(f.parentFile?.canonicalPath == f.parentFile?.absolutePath)
        require(!VaultGuard.isVaultPath(f.parentFile!!.path))
        return f
    }
    fun cleanTemp(): Boolean {
        val f = tempFile()
        if (f.canonicalPath != f.absolutePath || f.isDirectory) return false
        val removed = !f.exists() || f.delete()
        if (removed) onRemoved?.invoke(f)
        return removed
    }
    companion object {
        // Android installs these hooks to maintain a second, device-protected cleanup
        // pointer. JVM tests still use only the vault-key-encrypted record.
        @Volatile var onStaged: ((File) -> Unit)? = null
        @Volatile var onRemoved: ((File) -> Unit)? = null
        fun read(st: VaultStore): VaultRestoreCheckpoint? {
            val raw = st.readTransferRecord("restore-stage") ?: return null
            try {
                return DataInputStream(ByteArrayInputStream(raw)).use { d -> VaultRestoreCheckpoint(d.readUTF(), d.readUTF(), d.readUTF()) }
            } finally { VaultCrypto.wipe(raw) }
        }
        fun cleanup(st: VaultStore) {
            val cp = read(st) ?: return
            val tmp = cp.tempFile()
            if (tmp.exists()) {
                if (!cp.cleanTemp()) throw IOException("restore temporary file cleanup failed")
                st.clearTransferRecord("restore-stage")
            } else {
                onRemoved?.invoke(tmp)
                if (!File(cp.target).exists() || st.get(cp.node) == null) st.clearTransferRecord("restore-stage")
            }
        }
    }
}
