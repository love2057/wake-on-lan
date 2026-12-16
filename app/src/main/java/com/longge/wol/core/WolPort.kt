package com.longge.wol.core

/**
 * UDP 端口解析（纯逻辑）。WOL 默认端口 9。
 */
object WolPort {

    const val DEFAULT = 9
    const val MIN = 1
    const val MAX = 65535

    private val DIGITS = Regex("^(0|[1-9][0-9]{0,4})$")

    /**
     * 解析端口号：纯十进制、无前导零、范围 1–65535。
     *
     * @return 合法端口值；非法返回 null。
     */
    fun parse(input: String): Int? {
        val trimmed = input.trim()
        if (!DIGITS.matches(trimmed)) return null
        val value = trimmed.toIntOrNull() ?: return null
        return if (value in MIN..MAX) value else null
    }
}
