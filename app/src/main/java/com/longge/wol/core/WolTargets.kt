package com.longge.wol.core

/** 一个 UDP 发送目标。 */
data class WolTarget(val host: String, val port: Int) {
    /** 形如 `192.168.1.50:9` 的展示串。 */
    val label: String get() = "$host:$port"
}

/**
 * 目标列表构造（纯逻辑）。
 *
 * - 内网：先发目标 IP:9，同时向 255.255.255.255:9 广播兜底；IP 本身是广播地址时去重。
 * - 外网：先发域名:端口（主），同时发 IP:端口（备用）；域名与 IP 相同则去重。
 */
object WolTargets {

    const val DEFAULT_PORT = 9
    const val BROADCAST_IPV4 = Ipv4.BROADCAST_LIMITED

    /** 内网目标列表（按发送顺序）。 */
    fun lan(ip: String, port: Int = DEFAULT_PORT): List<WolTarget> {
        val primary = WolTarget(ip, port)
        return if (ip == BROADCAST_IPV4) {
            listOf(primary)
        } else {
            listOf(primary, WolTarget(BROADCAST_IPV4, port))
        }
    }

    /** 外网目标列表（按发送顺序：域名优先，IP 备用）。 */
    fun wan(host: String, ip: String, port: Int): List<WolTarget> {
        val primary = WolTarget(host, port)
        return if (host.equals(ip, ignoreCase = true)) {
            listOf(primary)
        } else {
            listOf(primary, WolTarget(ip, port))
        }
    }
}
