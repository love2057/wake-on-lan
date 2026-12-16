package com.longge.wol.core

/**
 * MAC 地址解析与规范化（纯逻辑，无 Android 依赖）。
 *
 * 支持写法：
 * - `AA:BB:CC:DD:EE:FF`
 * - `AA-BB-CC-DD-EE-FF`
 * - `aabb.ccdd.eeff`
 * - `AABBCCDDEEFF`
 * - 以上任意写法中夹带空白（空格 / Tab）
 *
 * 规范化结果统一是 12 位大写十六进制串（无分隔符）。
 */
object MacAddress {

    private val PLAIN = Regex("^[0-9A-Fa-f]{12}$")
    private val PAIR_COLON = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
    private val PAIR_HYPHEN = Regex("^([0-9A-Fa-f]{2}-){5}[0-9A-Fa-f]{2}$")
    private val CISCO = Regex("^([0-9A-Fa-f]{4}\\.){2}[0-9A-Fa-f]{4}$")
    private val WHITESPACE = Regex("\\s+")

    /**
     * 解析任意受支持的 MAC 写法。
     *
     * @return 12 位大写十六进制串；输入非法时返回 null。
     */
    fun parse(input: String): String? {
        val compact = input.replace(WHITESPACE, "")
        if (compact.isEmpty()) return null
        val matched = PLAIN.matches(compact) ||
            PAIR_COLON.matches(compact) ||
            PAIR_HYPHEN.matches(compact) ||
            CISCO.matches(compact)
        if (!matched) return null
        val hex = compact.replace(":", "").replace("-", "").replace(".", "").uppercase()
        return if (PLAIN.matches(hex)) hex else null
    }

    /**
     * 把规范串格式化为 `AA:BB:CC:DD:EE:FF`，用于展示。
     * 无法识别时原样返回（仅 trim）。
     */
    fun format(canonical: String): String {
        val hex = canonical.trim().uppercase()
        if (!PLAIN.matches(hex)) return canonical.trim()
        return hex.chunked(2).joinToString(":")
    }

    /**
     * 把规范串转成 6 字节数组；非法返回 null。
     */
    fun toBytes(canonical: String): ByteArray? {
        val hex = canonical.trim().uppercase()
        if (!PLAIN.matches(hex)) return null
        return ByteArray(6) { index ->
            hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    }
}
