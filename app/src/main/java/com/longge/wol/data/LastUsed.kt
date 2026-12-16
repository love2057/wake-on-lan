package com.longge.wol.data

import com.longge.wol.core.HostName
import com.longge.wol.core.Ipv4
import com.longge.wol.core.MacAddress
import com.longge.wol.core.WolMode
import com.longge.wol.core.WolTargets

/** 「上次使用」的配置：成功发送后记录，下次启动回填表单。字段均已规范化。 */
data class LastUsed(
    val mode: WolMode,
    val host: String,
    val ip: String = "",
    val mac: String,
    val port: Int = WolTargets.DEFAULT_PORT,
)

/**
 * 「上次使用」配置的校验规则（纯逻辑，无 Android / org.json 依赖，可 JVM 单测）。
 *
 * 原始字段一律视为「可能缺失或损坏的输入」：任何一项非法（mode 不认识、端口不在 1..65535、
 * MAC 非法、host/备用 IP 与模式不匹配）都整体作废返回 null，调用方按「无上次配置」回退，
 * 不允许脏值进入表单。
 */
object LastUsedRules {

    /**
     * @param modeName 原始 mode 字符串（`LAN` / `WAN`）
     * @param hostRaw 原始 host（内网应为 IPv4；外网可为域名或 IPv4 字面量）
     * @param ipRaw 原始备用 IP（仅外网使用）
     * @param macRaw 原始 MAC（任意受支持写法）
     * @param port 原始端口；JSON 中缺失时传 null
     * @return 规范化后的 [LastUsed]；任一字段非法返回 null
     */
    fun parse(
        modeName: String?,
        hostRaw: String?,
        ipRaw: String?,
        macRaw: String?,
        port: Int?,
    ): LastUsed? {
        val mode = when (modeName?.trim()) {
            WolMode.LAN.name -> WolMode.LAN
            WolMode.WAN.name -> WolMode.WAN
            else -> return null
        }
        if (port == null || port !in MIN_PORT..MAX_PORT) return null
        val mac = MacAddress.parse(macRaw.orEmpty()) ?: return null
        val hostInput = hostRaw?.trim().orEmpty()
        if (hostInput.isEmpty()) return null
        val host = when (mode) {
            WolMode.LAN -> Ipv4.normalize(hostInput) ?: return null
            WolMode.WAN -> HostName.sanitize(hostInput) ?: return null
        }
        val ip = when (mode) {
            WolMode.LAN -> ""
            WolMode.WAN -> Ipv4.normalize(ipRaw?.trim().orEmpty()) ?: return null
        }
        return LastUsed(mode = mode, host = host, ip = ip, mac = mac, port = port)
    }

    private const val MIN_PORT = 1
    private const val MAX_PORT = 65535
}
