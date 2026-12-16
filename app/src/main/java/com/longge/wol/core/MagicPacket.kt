package com.longge.wol.core

/**
 * WOL 魔术包构造（纯逻辑）。
 *
 * 结构固定 102 字节：6 字节 0xFF 同步头 + 16 次重复的 6 字节 MAC 地址。
 * 不支持 SecureOn 密码（规格明确不启用）。
 */
object MagicPacket {

    const val HEADER_BYTES = 6
    const val MAC_REPEAT = 16
    const val SIZE = HEADER_BYTES + MAC_REPEAT * 6 // 102

    /**
     * 构造魔术包。
     *
     * @param canonicalMac 12 位大写十六进制 MAC（[MacAddress.parse] 的输出）
     * @throws IllegalArgumentException MAC 非法时抛出
     */
    fun build(canonicalMac: String): ByteArray {
        val mac = MacAddress.toBytes(canonicalMac)
            ?: throw IllegalArgumentException("Invalid MAC address: $canonicalMac")
        val packet = ByteArray(SIZE)
        for (i in 0 until HEADER_BYTES) {
            packet[i] = 0xFF.toByte()
        }
        for (repeat in 0 until MAC_REPEAT) {
            val offset = HEADER_BYTES + repeat * 6
            for (byteIndex in 0 until 6) {
                packet[offset + byteIndex] = mac[byteIndex]
            }
        }
        return packet
    }

    /** 十六进制大写串，便于日志与抓包比对。 */
    fun hex(packet: ByteArray): String {
        val builder = StringBuilder(packet.size * 2)
        for (byte in packet) {
            builder.append(HEX_CHARS[(byte.toInt() shr 4) and 0x0F])
            builder.append(HEX_CHARS[byte.toInt() and 0x0F])
        }
        return builder.toString()
    }

    private const val HEX_CHARS = "0123456789ABCDEF"
}
