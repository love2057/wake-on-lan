package com.longge.wol.core

/**
 * 一次校验通过的唤醒请求：规范化后的字段 + 魔术包 + 目标列表。
 */
class WolRequest(
    val mode: WolMode,
    val host: String,
    val ip: String,
    val mac: String,
    val port: Int,
    val targets: List<WolTarget>,
    val packet: ByteArray,
) {
    /** 去重键：mode + 规范化 MAC + 规范化主目标。 */
    val dedupeKey: String get() = ProfileKeys.key(mode, mac, host)

    /** 生成待保存的常用设备（updatedAt 由调用方给定）。 */
    fun toProfile(now: Long): DeviceProfile = DeviceProfile(
        id = dedupeKey,
        mode = mode,
        host = host,
        ip = ip,
        mac = mac,
        port = port,
        updatedAt = now,
    )

    /** 规范化 MAC（`AA:BB:CC:DD:EE:FF`）。 */
    val macLabel: String get() = MacAddress.format(mac)
}

/**
 * 表单校验与请求构造（纯逻辑）。
 */
object WolRequests {

    /** 内网请求：IP + MAC，目标 IP:9 与 255.255.255.255:9。非法返回 null。 */
    fun lan(ipRaw: String, macRaw: String): WolRequest? {
        val ip = Ipv4.normalize(ipRaw) ?: return null
        val mac = MacAddress.parse(macRaw) ?: return null
        return WolRequest(
            mode = WolMode.LAN,
            host = ip,
            ip = "",
            mac = mac,
            port = WolTargets.DEFAULT_PORT,
            targets = WolTargets.lan(ip, WolTargets.DEFAULT_PORT),
            packet = MagicPacket.build(mac),
        )
    }

    /** 外网请求：域名 + 端口 + IP + MAC。非法返回 null。 */
    fun wan(hostRaw: String, portRaw: String, ipRaw: String, macRaw: String): WolRequest? {
        val host = HostName.sanitize(hostRaw) ?: return null
        val port = WolPort.parse(portRaw) ?: return null
        val ip = Ipv4.normalize(ipRaw) ?: return null
        val mac = MacAddress.parse(macRaw) ?: return null
        return WolRequest(
            mode = WolMode.WAN,
            host = host,
            ip = ip,
            mac = mac,
            port = port,
            targets = WolTargets.wan(host, ip, port),
            packet = MagicPacket.build(mac),
        )
    }

    /** 从已保存的配置重建请求（用于卡片一键唤醒）。 */
    fun fromProfile(profile: DeviceProfile): WolRequest? = when (profile.mode) {
        WolMode.LAN -> lan(profile.host, profile.mac)
        WolMode.WAN -> wan(profile.host, profile.port.toString(), profile.ip, profile.mac)
    }
}
