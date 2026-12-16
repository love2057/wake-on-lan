package com.longge.wol.data

import com.longge.wol.core.DeviceProfile
import com.longge.wol.core.ProfileKeys
import com.longge.wol.core.ProfileList
import com.longge.wol.core.WolMode
import com.longge.wol.core.WolTargets
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * SharedPreferences 持久化用的 JSON 编解码（org.json，不引第三方序列化库）。
 * 解码对脏数据宽容：单条损坏只跳过该条，不影响其余配置；
 * 「上次使用」的字段校验统一走 [LastUsedRules]（非法即整体作废，视为无上次配置）。
 */
object ProfileCodec {

    private const val KEY_ID = "id"
    private const val KEY_MODE = "mode"
    private const val KEY_HOST = "host"
    private const val KEY_IP = "ip"
    private const val KEY_MAC = "mac"
    private const val KEY_PORT = "port"
    private const val KEY_UPDATED_AT = "updatedAt"

    fun encodeProfiles(profiles: List<DeviceProfile>): String {
        val array = JSONArray()
        for (profile in profiles) {
            val obj = JSONObject()
            obj.put(KEY_ID, profile.id)
            obj.put(KEY_MODE, profile.mode.name)
            obj.put(KEY_HOST, profile.host)
            obj.put(KEY_IP, profile.ip)
            obj.put(KEY_MAC, profile.mac)
            obj.put(KEY_PORT, profile.port)
            obj.put(KEY_UPDATED_AT, profile.updatedAt)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeProfiles(json: String?): List<DeviceProfile> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            val result = ArrayList<DeviceProfile>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val profile = decodeProfile(obj) ?: continue
                result.add(profile)
            }
            result.distinctBy { it.id }.take(ProfileList.MAX_PROFILES)
        } catch (_: JSONException) {
            emptyList()
        }
    }

    private fun decodeProfile(obj: JSONObject): DeviceProfile? {
        val mode = try {
            WolMode.valueOf(obj.optString(KEY_MODE, ""))
        } catch (_: IllegalArgumentException) {
            return null
        }
        val host = obj.optString(KEY_HOST, "").trim()
        val mac = obj.optString(KEY_MAC, "").trim().uppercase()
        if (host.isEmpty() || mac.isEmpty()) return null
        val ip = obj.optString(KEY_IP, "").trim()
        val port = obj.optInt(KEY_PORT, WolTargets.DEFAULT_PORT).let { value ->
            if (value in 1..65535) value else WolTargets.DEFAULT_PORT
        }
        val storedId = obj.optString(KEY_ID, "").trim()
        val id = storedId.ifEmpty { ProfileKeys.key(mode, mac, host) }
        return DeviceProfile(
            id = id,
            mode = mode,
            host = host,
            ip = ip,
            mac = mac,
            port = port,
            updatedAt = obj.optLong(KEY_UPDATED_AT, 0L),
        )
    }

    fun encodeLastUsed(last: LastUsed): String {
        val obj = JSONObject()
        obj.put(KEY_MODE, last.mode.name)
        obj.put(KEY_HOST, last.host)
        obj.put(KEY_IP, last.ip)
        obj.put(KEY_MAC, last.mac)
        obj.put(KEY_PORT, last.port)
        return obj.toString()
    }

    /**
     * 解码「上次使用」。JSON 损坏或任一字段非法（mode、端口 1..65535、MAC、host / 备用 IP）
     * 一律返回 null，调用方按无上次配置回退，避免脏值回填表单。
     */
    fun decodeLastUsed(json: String?): LastUsed? {
        if (json.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(json)
            val port = if (obj.has(KEY_PORT)) obj.optInt(KEY_PORT, INVALID_PORT) else null
            LastUsedRules.parse(
                modeName = obj.optString(KEY_MODE, null),
                hostRaw = obj.optString(KEY_HOST, null),
                ipRaw = obj.optString(KEY_IP, null),
                macRaw = obj.optString(KEY_MAC, null),
                port = port,
            )
        } catch (_: JSONException) {
            null
        }
    }

    /** 端口字段存在但不是合法整数时的占位值，交给 [LastUsedRules.parse] 拒绝。 */
    private const val INVALID_PORT = -1
}
