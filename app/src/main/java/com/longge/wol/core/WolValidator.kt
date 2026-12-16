package com.longge.wol.core

/**
 * 字段级校验（纯逻辑）：每个方法返回 null 表示通过，否则返回面向用户的中文错误文案。
 */
object WolValidator {

    const val MSG_MAC_EMPTY = "请输入 MAC 地址"
    const val MSG_MAC_INVALID = "MAC 格式不正确，例：AA:BB:CC:DD:EE:FF"
    const val MSG_IP_EMPTY = "请输入 IPv4 地址"
    const val MSG_IP_INVALID = "IPv4 格式不正确，例：192.168.1.50"
    const val MSG_HOST_EMPTY = "请输入域名"
    const val MSG_HOST_INVALID = "域名格式不正确，例：nas.example.com"
    const val MSG_PORT_EMPTY = "请输入端口号（默认 9）"
    const val MSG_PORT_INVALID = "端口范围 1–65535"

    fun checkMac(raw: String): String? = when {
        raw.isBlank() -> MSG_MAC_EMPTY
        MacAddress.parse(raw) == null -> MSG_MAC_INVALID
        else -> null
    }

    fun checkIpv4(raw: String): String? = when {
        raw.isBlank() -> MSG_IP_EMPTY
        Ipv4.normalize(raw) == null -> MSG_IP_INVALID
        else -> null
    }

    /** 外网「域名」字段：允许域名或 IPv4 字面量，允许带协议头/路径，清洗后判断。 */
    fun checkHost(raw: String): String? = when {
        raw.isBlank() -> MSG_HOST_EMPTY
        HostName.sanitize(raw) == null -> MSG_HOST_INVALID
        else -> null
    }

    fun checkPort(raw: String): String? = when {
        raw.isBlank() -> MSG_PORT_EMPTY
        WolPort.parse(raw) == null -> MSG_PORT_INVALID
        else -> null
    }
}
