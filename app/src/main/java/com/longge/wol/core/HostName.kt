package com.longge.wol.core

/**
 * 域名（WAN 模式主目标）清洗与校验（纯逻辑）。
 *
 * 用户可能误粘贴 `https://nas.example.com:8443/path` 或带上尾部 `/`、空格，
 * 这里统一清洗出纯 host：去协议头、去账号部分、去路径/查询/片段、去端口、去末尾点。
 * 若输入本身是 IPv4 字面量，则返回规范化 IPv4。
 */
object HostName {

    private const val MAX_LENGTH = 253
    private val SCHEME = Regex("^[A-Za-z][A-Za-z0-9+.\\-]*://")
    private val LABEL = Regex("^[A-Za-z0-9]([A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?$")

    /**
     * 清洗并规范化域名输入。
     *
     * @return 小写域名或规范化 IPv4；非法返回 null。
     */
    fun sanitize(input: String): String? {
        var text = input.trim()
        if (text.isEmpty()) return null

        text = SCHEME.replaceFirst(text, "")

        // 去掉 userinfo（user:pass@host）
        val at = text.lastIndexOf('@')
        if (at >= 0) text = text.substring(at + 1)

        // 去掉路径 / 查询 / 片段
        val cut = text.indexOfFirst { it == '/' || it == '?' || it == '#' }
        if (cut >= 0) text = text.substring(0, cut)

        // 去掉端口部分（域名没有冒号语义）
        val colon = text.indexOf(':')
        if (colon >= 0) text = text.substring(0, colon)

        text = text.trim().trimEnd('.')
        if (text.isEmpty() || text.length > MAX_LENGTH) return null

        // IPv4 字面量按 IPv4 规则校验并规范化
        Ipv4.normalize(text)?.let { return it }

        val labels = text.split(".")
        if (labels.any { !LABEL.matches(it) }) return null

        // 形如 "1.2.3" / "999.1.1.1" 的纯数字点分串既不是合法 IPv4，也不是合法域名
        if (labels.all { label -> label.all(Char::isDigit) }) return null

        return text.lowercase()
    }

    /** 是否为 IP 字面量（清洗后的 host 可直接判断）。 */
    fun isIpLiteral(host: String): Boolean = Ipv4.isValid(host)
}
