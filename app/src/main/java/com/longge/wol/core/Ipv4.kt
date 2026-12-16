package com.longge.wol.core

/**
 * 严格 IPv4 校验与规范化（纯逻辑）。
 *
 * 规则：四段十进制整数，每段 0–255；不接受前导零（如 `1.2.3.04`），
 * 整体首尾空白会先 trim，段内不允许空白。
 */
object Ipv4 {

    const val BROADCAST_LIMITED = "255.255.255.255"

    private val OCTET = Regex("^(0|[1-9][0-9]{0,2})$")

    /**
     * 校验并规范化 IPv4。
     *
     * @return 规范化后的 `a.b.c.d`；非法返回 null。
     */
    fun normalize(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split(".")
        if (parts.size != 4) return null
        val octets = IntArray(4)
        for (i in 0 until 4) {
            val part = parts[i]
            if (!OCTET.matches(part)) return null
            val value = part.toIntOrNull() ?: return null
            if (value !in 0..255) return null
            octets[i] = value
        }
        return octets.joinToString(".")
    }

    /** 是否为合法 IPv4。 */
    fun isValid(input: String): Boolean = normalize(input) != null
}
