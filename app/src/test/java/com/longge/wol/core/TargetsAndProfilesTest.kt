package com.longge.wol.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WolTargetsTest {

    @Test
    fun lanTargetsIpFirstThenBroadcastFallback() {
        val targets = WolTargets.lan("192.168.1.50")
        assertEquals(2, targets.size)
        assertEquals(WolTarget("192.168.1.50", 9), targets[0])
        assertEquals(WolTarget("255.255.255.255", 9), targets[1])
    }

    @Test
    fun lanBroadcastIpIsNotDuplicated() {
        val targets = WolTargets.lan("255.255.255.255")
        assertEquals(listOf(WolTarget("255.255.255.255", 9)), targets)
    }

    @Test
    fun wanTargetsHostFirstThenIpBackup() {
        val targets = WolTargets.wan("nas.example.com", "203.0.113.7", 19009)
        assertEquals(2, targets.size)
        assertEquals(WolTarget("nas.example.com", 19009), targets[0])
        assertEquals(WolTarget("203.0.113.7", 19009), targets[1])
    }

    @Test
    fun wanHostEqualToIpIsNotDuplicated() {
        val targets = WolTargets.wan("203.0.113.7", "203.0.113.7", 9)
        assertEquals(listOf(WolTarget("203.0.113.7", 9)), targets)
    }
}

class WolRequestsTest {

    @Test
    fun lanRequestIsFullyNormalized() {
        val request = WolRequests.lan(" 192.168.1.50 ", "aa-bb-cc-dd-ee-ff")
        assertNotNull(request)
        request!!
        assertEquals(WolMode.LAN, request.mode)
        assertEquals("192.168.1.50", request.host)
        assertEquals("", request.ip)
        assertEquals("AABBCCDDEEFF", request.mac)
        assertEquals(9, request.port)
        assertEquals(102, request.packet.size)
        assertEquals(2, request.targets.size)
        assertEquals("lan|AABBCCDDEEFF|192.168.1.50", request.dedupeKey)
        assertEquals("AA:BB:CC:DD:EE:FF", request.macLabel)
    }

    @Test
    fun wanRequestSanitizesHostAndKeepsPort() {
        val request = WolRequests.wan(
            hostRaw = "https://NAS.Example.com:8443/wol/",
            portRaw = "19009",
            ipRaw = "203.0.113.7",
            macRaw = "aabb.ccdd.eeff",
        )
        assertNotNull(request)
        request!!
        assertEquals(WolMode.WAN, request.mode)
        assertEquals("nas.example.com", request.host)
        assertEquals("203.0.113.7", request.ip)
        assertEquals("AABBCCDDEEFF", request.mac)
        assertEquals(19009, request.port)
        assertEquals(2, request.targets.size)
        assertEquals(WolTarget("nas.example.com", 19009), request.targets[0])
        assertEquals(WolTarget("203.0.113.7", 19009), request.targets[1])
        assertEquals("wan|AABBCCDDEEFF|nas.example.com", request.dedupeKey)
    }

    @Test
    fun wanRequestWithIpLiteralHostDeduplicatesTargets() {
        val request = WolRequests.wan("203.0.113.7", "9", "203.0.113.7", "AABBCCDDEEFF")
        assertNotNull(request)
        assertEquals(1, request!!.targets.size)
        assertEquals("wan|AABBCCDDEEFF|203.0.113.7", request.dedupeKey)
    }

    @Test
    fun invalidInputsReturnNull() {
        assertNull(WolRequests.lan("192.168.1.300", "AABBCCDDEEFF"))
        assertNull(WolRequests.lan("192.168.1.50", "AABB"))
        assertNull(WolRequests.wan("nas.example.com", "0", "203.0.113.7", "AABBCCDDEEFF"))
        assertNull(WolRequests.wan("nas.example.com", "9", "bad-ip", "AABBCCDDEEFF"))
        assertNull(WolRequests.wan("bad host", "9", "203.0.113.7", "AABBCCDDEEFF"))
        assertNull(WolRequests.wan("nas.example.com", "9", "203.0.113.7", "ZZ"))
    }

    @Test
    fun profileRoundTripRebuildsEquivalentRequests() {
        val lanRequest = WolRequests.lan("192.168.1.50", "AABBCCDDEEFF")!!
        val lanProfile = lanRequest.toProfile(now = 1_000L)
        val lanRebuilt = WolRequests.fromProfile(lanProfile)!!
        assertEquals(lanRequest.host, lanRebuilt.host)
        assertEquals(lanRequest.mac, lanRebuilt.mac)
        assertEquals(lanRequest.targets, lanRebuilt.targets)
        assertEquals(lanRequest.dedupeKey, lanRebuilt.dedupeKey)
        assertEquals(1_000L, lanProfile.updatedAt)

        val wanRequest = WolRequests.wan("nas.example.com", "19009", "203.0.113.7", "AABBCCDDEEFF")!!
        val wanProfile = wanRequest.toProfile(now = 2_000L)
        val wanRebuilt = WolRequests.fromProfile(wanProfile)!!
        assertEquals("nas.example.com", wanRebuilt.host)
        assertEquals("203.0.113.7", wanRebuilt.ip)
        assertEquals(19009, wanRebuilt.port)
        assertEquals(wanRequest.targets, wanRebuilt.targets)
        assertEquals(wanRequest.dedupeKey, wanProfile.id)
    }
}

class DeviceProfileTest {

    @Test
    fun lanProfileLabels() {
        val profile = DeviceProfile(
            id = "x",
            mode = WolMode.LAN,
            host = "192.168.1.50",
            mac = "AABBCCDDEEFF",
        )
        assertEquals("192.168.1.50:9", profile.targetLabel)
        assertNull(profile.fallbackLabel)
        assertEquals("AA:BB:CC:DD:EE:FF", profile.macLabel)
    }

    @Test
    fun wanProfileLabels() {
        val profile = DeviceProfile(
            id = "x",
            mode = WolMode.WAN,
            host = "nas.example.com",
            ip = "203.0.113.7",
            mac = "AABBCCDDEEFF",
            port = 19009,
        )
        assertEquals("nas.example.com:19009", profile.targetLabel)
        assertEquals("203.0.113.7:19009", profile.fallbackLabel)

        val sameIp = profile.copy(host = "203.0.113.7")
        assertNull(sameIp.fallbackLabel)
    }
}

class ProfileListTest {

    private fun profile(
        mode: WolMode = WolMode.LAN,
        host: String = "192.168.1.50",
        ip: String = "",
        mac: String = "AABBCCDDEEFF",
        port: Int = 9,
        updatedAt: Long = 0L,
    ): DeviceProfile {
        val id = ProfileKeys.key(mode, mac, host)
        return DeviceProfile(id = id, mode = mode, host = host, ip = ip, mac = mac, port = port, updatedAt = updatedAt)
    }

    @Test
    fun keyNormalizesMacAndHostCase() {
        val a = ProfileKeys.key(WolMode.LAN, "aabbccddeeff", "192.168.1.50")
        val b = ProfileKeys.key(WolMode.LAN, "AABBCCDDEEFF", "192.168.1.50")
        assertEquals(a, b)
        val c = ProfileKeys.key(WolMode.WAN, "AABBCCDDEEFF", "NAS.Example.com")
        assertEquals("wan|AABBCCDDEEFF|nas.example.com", c)
        assertFalse(a == c)
    }

    @Test
    fun keyIgnoresPortAndIp() {
        val first = profile(host = "nas.example.com", ip = "203.0.113.7", port = 9)
        val second = profile(host = "nas.example.com", ip = "198.51.100.9", port = 19009)
        assertEquals(first.id, second.id)
    }

    @Test
    fun upsertInsertsNewAtTop() {
        val first = profile(host = "192.168.1.50", updatedAt = 100L)
        val second = profile(host = "192.168.1.51", updatedAt = 200L)
        val list = ProfileList.upsert(ProfileList.upsert(emptyList(), first), second)
        assertEquals(listOf(second.id, first.id), list.map { it.id })
    }

    @Test
    fun upsertDeduplicatesAndMovesToTop() {
        val older = profile(host = "192.168.1.50", updatedAt = 100L)
        val other = profile(host = "192.168.1.51", updatedAt = 150L)
        var list = ProfileList.upsert(emptyList(), older)
        list = ProfileList.upsert(list, other)
        val refreshed = profile(host = "192.168.1.50", updatedAt = 300L)
        list = ProfileList.upsert(list, refreshed)
        assertEquals(2, list.size)
        assertEquals(refreshed.id, list[0].id)
        assertEquals(300L, list[0].updatedAt)
        assertEquals(other.id, list[1].id)
    }

    @Test
    fun upsertDeduplicatesMacWrittenInDifferentCase() {
        val first = profile(mac = "AABBCCDDEEFF")
        val second = profile(mac = "aabbccddeeff")
        val list = ProfileList.upsert(ProfileList.upsert(emptyList(), first), second)
        assertEquals(1, list.size)
        assertEquals("AABBCCDDEEFF", list[0].mac)
    }

    @Test
    fun upsertEvictsOldestBeyondLimit() {
        var list: List<DeviceProfile> = emptyList()
        for (i in 0 until 25) {
            list = ProfileList.upsert(list, profile(host = "192.168.1.$i", updatedAt = i.toLong()))
        }
        assertEquals(20, list.size)
        assertEquals("192.168.1.24", list.first().host)
        assertEquals("192.168.1.5", list.last().host)
        assertTrue(list.none { it.host == "192.168.1.4" })
    }

    @Test
    fun removeDropsOnlyTarget() {
        val a = profile(host = "192.168.1.50")
        val b = profile(host = "192.168.1.51")
        val list = listOf(a, b)
        assertEquals(listOf(b), ProfileList.remove(list, a.id))
        assertEquals(list.size, ProfileList.remove(list, "missing").size)
    }
}

class WolValidatorTest {

    @Test
    fun macMessages() {
        assertEquals(WolValidator.MSG_MAC_EMPTY, WolValidator.checkMac("  "))
        assertEquals(WolValidator.MSG_MAC_INVALID, WolValidator.checkMac("AA:BB"))
        assertNull(WolValidator.checkMac("aa-bb-cc-dd-ee-ff"))
    }

    @Test
    fun ipMessages() {
        assertEquals(WolValidator.MSG_IP_EMPTY, WolValidator.checkIpv4(""))
        assertEquals(WolValidator.MSG_IP_INVALID, WolValidator.checkIpv4("192.168.1.04"))
        assertNull(WolValidator.checkIpv4("192.168.1.50"))
    }

    @Test
    fun hostMessages() {
        assertEquals(WolValidator.MSG_HOST_EMPTY, WolValidator.checkHost(" "))
        assertEquals(WolValidator.MSG_HOST_INVALID, WolValidator.checkHost("not a host"))
        assertNull(WolValidator.checkHost("https://nas.example.com/"))
        assertNull(WolValidator.checkHost("203.0.113.7"))
    }

    @Test
    fun portMessages() {
        assertEquals(WolValidator.MSG_PORT_EMPTY, WolValidator.checkPort(""))
        assertEquals(WolValidator.MSG_PORT_INVALID, WolValidator.checkPort("70000"))
        assertNull(WolValidator.checkPort("9"))
        assertNull(WolValidator.checkPort("19009"))
    }
}
