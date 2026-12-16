package com.longge.wol.data

import com.longge.wol.core.WolMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * 「上次使用」配置的脏数据校验（纯逻辑层）。
 * 口径：任一字段非法 → 整体作废返回 null（调用方视为无上次配置，表单保持空）。
 */
class LastUsedRulesTest {

    @Test
    fun validLanConfigIsNormalized() {
        val last = LastUsedRules.parse(
            modeName = "LAN",
            hostRaw = " 192.168.1.50 ",
            ipRaw = "",
            macRaw = "aa-bb-cc-dd-ee-ff",
            port = 9,
        )
        assertEquals(LastUsed(WolMode.LAN, "192.168.1.50", "", "AABBCCDDEEFF", 9), last)
    }

    @Test
    fun validWanConfigIsNormalized() {
        val last = LastUsedRules.parse(
            modeName = "WAN",
            hostRaw = "https://NAS.Example.com:8443/wol/",
            ipRaw = " 203.0.113.7 ",
            macRaw = "aabb.ccdd.eeff",
            port = 19009,
        )
        assertEquals(
            LastUsed(WolMode.WAN, "nas.example.com", "203.0.113.7", "AABBCCDDEEFF", 19009),
            last,
        )
    }

    @Test
    fun missingOrUnknownModeIsRejected() {
        assertNull(LastUsedRules.parse(null, "192.168.1.50", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("", "192.168.1.50", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("BOGUS", "192.168.1.50", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("lan", "192.168.1.50", "203.0.113.7", "AABBCCDDEEFF", 9))
    }

    @Test
    fun invalidPortIsRejected() {
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEFF", null))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEFF", 0))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEFF", -1))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEFF", 65536))
        assertEquals(1, LastUsedRules.parse("WAN", "nas.example.com", "203.0.113.7", "AABBCCDDEEFF", 1)!!.port)
        assertEquals(65535, LastUsedRules.parse("WAN", "nas.example.com", "203.0.113.7", "AABBCCDDEEFF", 65535)!!.port)
    }

    @Test
    fun invalidMacIsRejected() {
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "", 9))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "   ", 9))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "ZZ:BB:CC:DD:EE:FF", 9))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEF", 9))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "A1:B2-C3:D4:E5:F6", 9))
        assertNull(LastUsedRules.parse("WAN", "nas.example.com", "203.0.113.7", "not-a-mac", 9))
    }

    @Test
    fun lanRequiresValidIpv4HostAndIgnoresStaleBackupIp() {
        assertNotNull(LastUsedRules.parse("LAN", "192.168.1.50", "", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("LAN", "nas.example.com", "", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("LAN", "192.168.1.04", "", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("LAN", "", "", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("LAN", null, null, "AABBCCDDEEFF", 9))
        // 内网不使用备用 IP：脏值不应流入表单，直接置空
        val lan = LastUsedRules.parse("LAN", "192.168.1.50", "garbage-ip", "AABBCCDDEEFF", 9)
        assertNotNull(lan)
        assertEquals("", lan!!.ip)
    }

    @Test
    fun wanRequiresValidHostAndIpv4Backup() {
        assertNotNull(LastUsedRules.parse("WAN", "nas.example.com", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNotNull(LastUsedRules.parse("WAN", "203.0.113.7", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("WAN", "bad host", "203.0.113.7", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("WAN", "nas.example.com", "", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("WAN", "nas.example.com", "203.0.113.007", "AABBCCDDEEFF", 9))
        assertNull(LastUsedRules.parse("WAN", "nas.example.com", "999.1.1.1", "AABBCCDDEEFF", 9))
    }

    @Test
    fun allNullFieldsBehaveLikeCorruptedJson() {
        // 对应 decodeLastUsed 拿到 {} / 损坏对象时逐字段 opt 出 null 的情形
        assertNull(LastUsedRules.parse(null, null, null, null, null))
    }
}
