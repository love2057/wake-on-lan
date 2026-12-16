package com.longge.wol.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MagicPacketTest {

    @Test
    fun packetIsExactly102Bytes() {
        val packet = MagicPacket.build("A1B2C3D4E5F6")
        assertEquals(102, packet.size)
        assertEquals(102, MagicPacket.SIZE)
    }

    @Test
    fun headerIsSix0xFFBytes() {
        val packet = MagicPacket.build("A1B2C3D4E5F6")
        for (i in 0 until 6) {
            assertEquals(0xFF.toByte(), packet[i])
        }
    }

    @Test
    fun macRepeatsSixteenTimes() {
        val macHex = "A1B2C3D4E5F6"
        val macBytes = MacAddress.toBytes(macHex)!!
        val packet = MagicPacket.build(macHex)
        for (repeat in 0 until 16) {
            for (b in 0 until 6) {
                assertEquals(macBytes[b], packet[6 + repeat * 6 + b])
            }
        }
    }

    @Test
    fun exactHexMatchesHeaderPlusSixteenRepeats() {
        val macHex = "A1B2C3D4E5F6"
        val expected = "FFFFFFFFFFFF" + macHex.repeat(16)
        assertEquals(204, expected.length)
        assertEquals(expected, MagicPacket.hex(MagicPacket.build(macHex)))
    }

    @Test
    fun broadcastMacProducesAllFF() {
        val packet = MagicPacket.build("FFFFFFFFFFFF")
        assertEquals(102, packet.size)
        for (byte in packet) {
            assertEquals(0xFF.toByte(), byte)
        }
    }

    @Test
    fun lowercaseCanonicalProducesSamePacket() {
        assertEquals(
            MagicPacket.hex(MagicPacket.build("A1B2C3D4E5F6")),
            MagicPacket.hex(MagicPacket.build("a1b2c3d4e5f6")),
        )
    }

    @Test
    fun invalidMacThrows() {
        assertThrows(IllegalArgumentException::class.java) {
            MagicPacket.build("NOT-A-MAC")
        }
    }
}
