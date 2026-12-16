package com.longge.wol.net

import android.content.Context
import android.net.wifi.WifiManager
import com.longge.wol.core.PacketSender
import com.longge.wol.core.SendOutcome
import com.longge.wol.core.TargetSend
import com.longge.wol.core.WolTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * 基于 UDP 的魔术包发送器。
 *
 * - 全部 IO 在 [Dispatchers.IO] 执行。
 * - 单个 socket 依次向各目标发送：内网为 `IP:9` + `255.255.255.255:9`，
 *   外网为 `域名:端口` + `IP:端口`；任一目标发送成功即整体成功。
 * - 发送期间短暂持有 WifiManager.MulticastLock（部分机型 Wi-Fi 下广播需要），
 *   无论成功失败都在 finally 释放，异常不外抛。
 * - UDP 无回执：「发送成功」仅代表魔术包已交给系统发出。
 */
class UdpWolSender(context: Context? = null) : PacketSender {

    private val appContext: Context? = context?.applicationContext

    override suspend fun send(packet: ByteArray, targets: List<WolTarget>): SendOutcome =
        withContext(Dispatchers.IO) {
            if (targets.isEmpty()) {
                return@withContext SendOutcome(emptyList())
            }
            var multicastLock: WifiManager.MulticastLock? = null
            try {
                multicastLock = acquireMulticastLock()
                DatagramSocket().use { socket ->
                    socket.broadcast = true
                    try {
                        socket.soTimeout = SOCKET_TIMEOUT_MS
                    } catch (_: Exception) {
                        // 个别 ROM 不允许设置超时，不影响发送
                    }
                    val results = targets.map { target -> sendOne(socket, packet, target) }
                    SendOutcome(results)
                }
            } catch (e: Exception) {
                // 套接字创建失败等整体性错误：所有目标记为失败，但不崩溃
                val reason = e.message?.take(80)?.ifBlank { null } ?: "无法创建 UDP 套接字"
                SendOutcome(targets.map { target -> TargetSend(target, ok = false, error = reason) })
            } finally {
                releaseMulticastLock(multicastLock)
            }
        }

    private fun sendOne(socket: DatagramSocket, packet: ByteArray, target: WolTarget): TargetSend =
        try {
            val address = resolve(target.host)
            val datagram = DatagramPacket(packet, packet.size, address, target.port)
            socket.send(datagram)
            TargetSend(target = target, ok = true)
        } catch (_: UnknownHostException) {
            TargetSend(target = target, ok = false, error = "无法解析域名")
        } catch (_: SecurityException) {
            TargetSend(target = target, ok = false, error = "缺少网络权限")
        } catch (e: IOException) {
            val reason = e.message?.take(80)?.ifBlank { null } ?: "网络不可达"
            TargetSend(target = target, ok = false, error = reason)
        } catch (e: Exception) {
            val reason = e.message?.take(80)?.ifBlank { null } ?: "发送异常"
            TargetSend(target = target, ok = false, error = reason)
        }

    /** 优先取 IPv4 地址（WOL 转发普遍走 IPv4），没有 IPv4 时退而求其次。 */
    private fun resolve(host: String): InetAddress {
        val all = InetAddress.getAllByName(host)
        return all.firstOrNull { it is Inet4Address } ?: all.first()
    }

    private fun acquireMulticastLock(): WifiManager.MulticastLock? = try {
        val wifiManager = appContext?.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        if (wifiManager == null) {
            null
        } else {
            wifiManager.createMulticastLock(LOCK_TAG).apply {
                setReferenceCounted(false)
                acquire()
            }
        }
    } catch (_: Exception) {
        null
    }

    private fun releaseMulticastLock(lock: WifiManager.MulticastLock?) {
        if (lock == null) return
        try {
            if (lock.isHeld) lock.release()
        } catch (_: Exception) {
            // 释放失败不影响结果
        }
    }

    private companion object {
        const val LOCK_TAG = "com.longge.wol:multicast"
        const val SOCKET_TIMEOUT_MS = 2_000
    }
}
