package com.lanshare.app.core

import android.os.SystemClock
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** PC Print is an independent HTTP service, not a file-sharing peer. Never sweep the tailnet. */
object PcPrintDiscovery {
    const val PREFIX = "pcprint:"
    private const val MAX_SAVED = 64
    private val started = AtomicBoolean()
    private val busy = AtomicBoolean()
    private val wideRequested = AtomicBoolean()
    private val entries = ConcurrentHashMap<String, JSONObject>()
    @Volatile private var lastScan = -30_000L

    internal fun address(raw: String): String? {
        val s = raw.trim()
        if (!Regex("[0-9]{1,3}(\\.[0-9]{1,3}){3}").matches(s)) return null
        val n = Net.ipToInt(s) ?: return null
        val a = n ushr 24
        val b = (n ushr 16) and 255
        // RFC1918, Tailscale CGNAT and IPv4 link-local only. No public Internet scans.
        if (!(a == 10 || a == 172 && b in 16..31 || a == 192 && b == 168 ||
                    a == 100 && b in 64..127 || a == 169 && b == 254)) return null
        return Net.intToIp(n)
    }

    internal fun isPrintReply(o: JSONObject): Boolean =
        o.optBoolean("ok") && o.has("version") && (o.has("printers") || o.has("printer"))

    private fun row(ip: String, name: String, ok: Boolean, why: String = "") =
        JSONObject().put("id", PREFIX + ip).put("ip", ip).put("name", name)
            .put("kind", "PC Print").put("via", viaOf(ip)).put("ok", ok).put("why", why)

    private fun remembered(): List<String> = Cfg.pcPrintHosts().mapNotNull(::address)
    private fun own(): Set<String> = Core.discOrNull()?.ownIps.orEmpty() + Net.tailscaleIps()

    private fun remember(ip: String) { Cfg.addPcPrintHost(ip, MAX_SAVED) }

    fun target(id: String): Pair<String, String> {
        val ip = address(id.removePrefix(PREFIX)) ?: throw BadReq("Invalid PC Print address")
        if (ip !in remembered() && !entries.containsKey(ip)) throw IOException("Unknown PC Print server")
        return ip to (entries[ip]?.optString("name")?.ifBlank { ip } ?: ip)
    }

    @Synchronized fun add(raw: String) {
        val ip = address(raw) ?: throw BadReq("Enter a private LAN or Tailscale IPv4 address")
        if (ip in own()) throw BadReq("Enter the Windows PC address, not this phone")
        if (ip !in remembered() && remembered().size >= MAX_SAVED) throw BadReq("Too many saved PC Print servers")
        remember(ip)
        entries.putIfAbsent(ip, row(ip, ip, false, "Waiting for PC Print"))
        Thread({ probe(ip) }, "pcprint-manual").also { it.isDaemon = true; it.start() }
    }

    @Synchronized fun remove(raw: String) {
        val ip = address(raw) ?: throw BadReq("Invalid PC Print address")
        val current = entries[ip] ?: return
        if (!current.optBoolean("failed")) throw BadReq("Only offline PC Print addresses can be removed")
        Cfg.removePcPrintHost(ip)
        entries.remove(ip)
    }

    @Synchronized fun list(): JSONArray {
        for (ip in remembered()) entries.putIfAbsent(ip, row(ip, ip, false, "Waiting for PC Print"))
        return JSONArray(entries.values.sortedBy { it.optString("ip") })
    }

    private fun probe(ip: String) {
        val old = entries[ip]
        var next: JSONObject? = null
        var why = ""
        try {
            val r = Http.request(ip, Jobs.PRINT_PORT, "GET", "/ping", emptyMap(), 3000)
            try {
                if (r.status != 200) throw IOException("HTTP ${r.status}")
                val o = JSONObject(String(r.readUpTo(32768), Charsets.UTF_8))
                if (!isPrintReply(o)) throw IOException("Not a PC Print service")
                val name = o.optString("name").ifBlank { ip }.take(80)
                next = row(ip, name, true).put("printers", o.optJSONArray("printers") ?: JSONArray())
                    .put("printer", o.opt("printer") ?: JSONObject.NULL)
                    .put("problem", o.opt("problem") ?: JSONObject.NULL)
            } finally { r.close() }
        } catch (e: Exception) { why = (e.message ?: e.javaClass.simpleName).take(160) }
        synchronized(this) {
            // A probe started before a removal must not restore the deleted row.
            if (entries[ip] !== old) return
            if (next != null) {
                remember(ip)
                entries[ip] = next
                if (old?.optBoolean("ok") != true) PrintLog.ev("pc-discovery-up", null, "ip" to ip, "port" to Jobs.PRINT_PORT)
            } else if (old != null || ip in remembered()) {
                entries[ip] = row(ip, old?.optString("name")?.ifBlank { ip } ?: ip, false, why).put("failed", true)
                if (old?.optBoolean("failed") != true || old.optString("why") != why)
                    PrintLog.warn("pc-discovery-down", null, "ip" to ip, "port" to Jobs.PRINT_PORT, "why" to why)
            }
        }
    }

    private fun candidates(wide: Boolean): List<String> {
        val d = Core.discOrNull()
        val ips = LinkedHashSet<String>()
        ips.addAll(remembered())
        ips.addAll(Cfg.pins())
        d?.list()?.forEach { ips.add(it.ip); ips.addAll(it.ips) }
        PcText.peers().forEach { ips.add(it.ip) }
        val smb = Cfg.smb()
        for (i in 0 until smb.length()) smb.optJSONObject(i)?.optString("host")?.let { ips.add(Smb.split(it).first) }
        ips.addAll(Net.arpNeighbors())
        if (wide) d?.ifaces?.filter { viaOf(it.ip) != "Tailscale" }?.forEach { iface ->
            ips.addAll(iface.net.hosts().take(254))
        }
        val local = own()
        return ips.mapNotNull(::address).distinct().filter { it !in local }.take(if (wide) 256 else 128)
    }

    fun kick(wide: Boolean = false) {
        if (wide) wideRequested.set(true)
        if (!wideRequested.get() && SystemClock.elapsedRealtime() - lastScan < 30_000L) return
        if (!busy.compareAndSet(false, true)) return
        val scanWide = wideRequested.getAndSet(false)
        lastScan = SystemClock.elapsedRealtime()
        Thread({
            val pool = Executors.newFixedThreadPool(if (scanWide) 16 else 8)
            try {
                val ips = candidates(scanWide)
                PrintLog.ev("pc-discovery-scan", null, "candidates" to ips.size, "wide" to scanWide)
                for (ip in ips) pool.execute { probe(ip) }
                pool.shutdown()
                if (!pool.awaitTermination(90, TimeUnit.SECONDS)) pool.shutdownNow()
            } catch (e: Exception) {
                PrintLog.err("pc-discovery-scan-error", null, e)
            } finally {
                pool.shutdownNow()
                busy.set(false)
                if (wideRequested.get()) kick()
            }
        }, "pcprint-discovery").also { it.isDaemon = true; it.start() }
    }

    fun start() {
        if (!started.compareAndSet(false, true)) return
        Thread({
            while (true) {
                try { kick(); Thread.sleep(30_000) } catch (_: Exception) {}
            }
        }, "pcprint-discovery-timer").also { it.isDaemon = true; it.start() }
    }
}
