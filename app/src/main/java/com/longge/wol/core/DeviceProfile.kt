package com.longge.wol.core

/** 唤醒模式：内网（IP + MAC） / 外网（域名 + 端口 + IP + MAC）。 */
enum class WolMode {
    LAN,
    WAN,
}

/**
 * 一条收藏的常用设备配置（所有字段均已规范化）。
 *
 * @property id 去重键，见 [ProfileKeys.key]
 * @property host 主目标：内网为 IPv4；外网为清洗后的域名（或 IPv4 字面量）
 * @property ip 外网备用 IPv4；内网为空串
 * @property mac 12 位大写十六进制（无分隔）
 * @property port UDP 端口，内网固定 9
 * @property updatedAt 最近一次唤醒成功的时间戳，用于排序与展示
 */
data class DeviceProfile(
    val id: String,
    val mode: WolMode,
    val host: String,
    val ip: String = "",
    val mac: String,
    val port: Int = WolTargets.DEFAULT_PORT,
    val updatedAt: Long = 0L,
) {
    /** 主目标展示串，如 `192.168.1.50:9` / `nas.example.com:9`。 */
    val targetLabel: String get() = "$host:$port"

    /** 备用目标展示串；内网或域名去重（host == ip）时返回 null。 */
    val fallbackLabel: String?
        get() = if (mode == WolMode.WAN && ip.isNotBlank() && !host.equals(ip, ignoreCase = true)) {
            "$ip:$port"
        } else {
            null
        }

    /** 格式化后的 MAC（`AA:BB:CC:DD:EE:FF`）。 */
    val macLabel: String get() = MacAddress.format(mac)
}

/** 去重键：mode + 规范化 MAC + 规范化主目标。 */
object ProfileKeys {

    fun key(mode: WolMode, mac: String, primaryTarget: String): String =
        "${mode.name.lowercase()}|${mac.trim().uppercase()}|${primaryTarget.trim().lowercase()}"
}
