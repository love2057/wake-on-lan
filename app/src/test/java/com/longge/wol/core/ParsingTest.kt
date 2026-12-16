package com.longge.wol.core

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MacAddressTest {

    @Test
    fun parsesColonForm() {
        assertEquals("AABBCCDDEEFF", MacAddress.parse("AA:BB:CC:DD:EE:FF"))
        assertEquals("A1B2C3D4E5F6", MacAddress.parse("a1:b2:c3:d4:e5:f6"))
    }

    @Test
    fun parsesHyphenForm() {
        assertEquals("AABBCCDDEEFF", MacAddress.parse("aa-bb-cc-dd-ee-ff"))
        assertEquals("AABBCCDDEEFF", MacAddress.parse("AA-BB-CC-DD-EE-FF"))
    }

    @Test
    fun parsesCiscoDottedForm() {
        assertEquals("AABBCCDDEEFF", MacAddress.parse("aabb.ccdd.eeff"))
        assertEquals("A1B2C3D4E5F6", MacAddress.parse("A1B2.C3D4.E5F6"))
    }

    @Test
    fun parsesPlainForm() {
        assertEquals("AABBCCDDEEFF", MacAddress.parse("AABBCCDDEEFF"))
        assertEquals("AABBCCDDEEFF", MacAddress.parse("aabbccddeeff"))
    }

    @Test
    fun toleratesSurroundingAndInnerWhitespace() {
        assertEquals("A1B2C3D4E5F6", MacAddress.parse("  A1:B2:C3:D4:E5:F6  "))
        assertEquals("AABBCCDDEEFF", MacAddress.parse("AA BB CC DD EE FF"))
        assertEquals("AABBCCDDEEFF", MacAddress.parse(" AA-BB-CC-DD-EE-FF\t"))
    }

    @Test
    fun rejectsMalformedInputs() {
        assertNull(MacAddress.parse(""))
        assertNull(MacAddress.parse("   "))
        assertNull(MacAddress.parse("AABBCCDDEEF")) // 11 位
        assertNull(MacAddress.parse("AABBCCDDEEFFAA")) // 14 位
        assertNull(MacAddress.parse("GG:BB:CC:DD:EE:FF"))
        assertNull(MacAddress.parse("AA:BB:CC:DD:EE"))
        assertNull(MacAddress.parse("AA:BB:CC:DD:EE:FF:00"))
        assertNull(MacAddress.parse("A1:B2-C3:D4:E5:F6")) // 混用分隔符
        assertNull(MacAddress.parse("AABB.CCDD.EEFF.0011"))
        assertNull(MacAddress.parse("AA:BB:CC:DD:EE:F"))
    }

    @Test
    fun formatsWithColonsUppercase() {
        assertEquals("AA:BB:CC:DD:EE:FF", MacAddress.format("aabbccddeeff"))
        assertEquals("AA:BB:CC:DD:EE:FF", MacAddress.format("AABBCCDDEEFF"))
        assertEquals("raw", MacAddress.format("  raw "))
    }

    @Test
    fun convertsToSixBytes() {
        val bytes = MacAddress.toBytes("A1B2C3D4E5F6")
        assertArrayEquals(
            byteArrayOf(0xA1.toByte(), 0xB2.toByte(), 0xC3.toByte(), 0xD4.toByte(), 0xE5.toByte(), 0xF6.toByte()),
            bytes,
        )
        assertNull(MacAddress.toBytes("bad"))
    }
}

class Ipv4Test {

    @Test
    fun acceptsValidIpv4() {
        assertEquals("192.168.1.50", Ipv4.normalize("192.168.1.50"))
        assertEquals("10.0.0.1", Ipv4.normalize(" 10.0.0.1 "))
        assertEquals("0.0.0.0", Ipv4.normalize("0.0.0.0"))
        assertEquals("255.255.255.255", Ipv4.normalize("255.255.255.255"))
        assertEquals("1.2.3.4", Ipv4.normalize("1.2.3.4"))
        assertTrue(Ipv4.isValid("8.8.8.8"))
    }

    @Test
    fun rejectsMalformedIpv4() {
        assertNull(Ipv4.normalize(""))
        assertNull(Ipv4.normalize("   "))
        assertNull(Ipv4.normalize("1.2.3.04")) // 前导零
        assertNull(Ipv4.normalize("01.2.3.4"))
        assertNull(Ipv4.normalize("256.1.1.1"))
        assertNull(Ipv4.normalize("1.2.3"))
        assertNull(Ipv4.normalize("1.2.3.4.5"))
        assertNull(Ipv4.normalize("1..3.4"))
        assertNull(Ipv4.normalize("a.b.c.d"))
        assertNull(Ipv4.normalize("1.2.3.-4"))
        assertNull(Ipv4.normalize("1.2.3.4/24"))
        assertNull(Ipv4.normalize("1.2.3.1234"))
        assertFalse(Ipv4.isValid("999.0.0.1"))
    }
}

class WolPortTest {

    @Test
    fun parsesValidPorts() {
        assertEquals(9, WolPort.parse("9"))
        assertEquals(19009, WolPort.parse(" 19009 "))
        assertEquals(1, WolPort.parse("1"))
        assertEquals(65535, WolPort.parse("65535"))
    }

    @Test
    fun rejectsInvalidPorts() {
        assertNull(WolPort.parse(""))
        assertNull(WolPort.parse("0"))
        assertNull(WolPort.parse("65536"))
        assertNull(WolPort.parse("09"))
        assertNull(WolPort.parse("abc"))
        assertNull(WolPort.parse("-1"))
        assertNull(WolPort.parse("9.0"))
    }
}

class HostNameTest {

    @Test
    fun keepsPlainDomainsLowercased() {
        assertEquals("nas.example.com", HostName.sanitize("nas.example.com"))
        assertEquals("nas.example.com", HostName.sanitize("  NAS.Example.COM  "))
        assertEquals("my-nas.example.co.uk", HostName.sanitize("my-nas.example.co.uk"))
        assertEquals("nas.example.com", HostName.sanitize("nas.example.com."))
    }

    @Test
    fun stripsSchemePathQueryFragmentAndPort() {
        assertEquals("nas.example.com", HostName.sanitize("https://nas.example.com"))
        assertEquals("nas.example.com", HostName.sanitize("http://nas.example.com/"))
        assertEquals("nas.example.com", HostName.sanitize("https://nas.example.com:8443/api?x=1#frag"))
        assertEquals("nas.example.com", HostName.sanitize("https://user:pass@nas.example.com:8443/"))
        assertEquals("nas.example.com", HostName.sanitize("  http://NAS.example.com/wol/  "))
        assertEquals("nas.example.com", HostName.sanitize("nas.example.com:abc"))
    }

    @Test
    fun acceptsIpLiteralAndNormalizesIt() {
        assertEquals("192.168.1.50", HostName.sanitize("192.168.1.50"))
        assertEquals("192.168.1.50", HostName.sanitize("https://192.168.1.50:5000/ddns"))
        assertTrue(HostName.isIpLiteral("203.0.113.7"))
    }

    @Test
    fun rejectsInvalidHosts() {
        assertNull(HostName.sanitize(""))
        assertNull(HostName.sanitize("   "))
        assertNull(HostName.sanitize("http://"))
        assertNull(HostName.sanitize("1.2.3.04"))
        assertNull(HostName.sanitize("999.1.1.1"))
        assertNull(HostName.sanitize("local host"))
        assertNull(HostName.sanitize("-bad.example.com"))
        assertNull(HostName.sanitize("bad-.example.com"))
        assertNull(HostName.sanitize("a..b"))
        assertNull(HostName.sanitize("bad_host.example.com"))
        assertNull(HostName.sanitize("a".repeat(64) + ".com"))
    }
}
