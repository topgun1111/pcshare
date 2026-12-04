package com.lanshare.app.core

import org.junit.Assert.*
import org.junit.Test
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PcPrintDiscoveryTest {
    @Test fun allowedAddresses() {
        for (ip in listOf("100.64.0.1", "100.127.255.254", "192.168.1.2", "10.1.2.3", "172.31.1.2"))
            assertEquals(ip, PcPrintDiscovery.address(ip))
        for (ip in listOf("100.128.0.1", "8.8.8.8", "127.0.0.1", "100.1.2.3", "192.168.1.999", "example.com", "100.64.1.2:8799", "172.32.0.1"))
            assertNull(ip, PcPrintDiscovery.address(ip))
    }
    @Test fun onlyPrintServiceReplies() {
        assertTrue(PcPrintDiscovery.isPrintReply(JSONObject("""{"ok":true,"version":43,"printers":[]}""")))
        assertFalse(PcPrintDiscovery.isPrintReply(JSONObject("""{"ok":true,"version":43,"clip":true}""")))
        assertFalse(PcPrintDiscovery.isPrintReply(JSONObject("""{"ok":false,"version":43,"printer":"A"}""")))
    }
}
