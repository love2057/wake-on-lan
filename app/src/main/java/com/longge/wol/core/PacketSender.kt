package com.longge.wol.core

/** 单个目标的发送结果。 */
data class TargetSend(
    val target: WolTarget,
    val ok: Boolean,
    val error: String? = null,
)

/** 一次发送的整体结果：任一目标成功即视为成功。 */
data class SendOutcome(val results: List<TargetSend>) {

    val ok: Boolean get() = results.any { it.ok }

    val succeeded: List<WolTarget> get() = results.filter { it.ok }.map { it.target }

    val failed: List<TargetSend> get() = results.filter { !it.ok }

    /** 失败摘要，形如 `nas.example.com:9 无法解析域名 · 203.0.113.7:9 网络不可达`。 */
    val failureSummary: String
        get() = failed.joinToString(" · ") { item ->
            "${item.target.label} ${item.error ?: "发送失败"}"
        }.ifEmpty { "所有目标均未能发送" }
}

/** 魔术包发送器抽象，便于在 ViewModel 层注入与测试。 */
interface PacketSender {
    suspend fun send(packet: ByteArray, targets: List<WolTarget>): SendOutcome
}
