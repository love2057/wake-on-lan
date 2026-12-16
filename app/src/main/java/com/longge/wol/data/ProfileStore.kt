package com.longge.wol.data

import android.content.Context
import com.longge.wol.core.DeviceProfile

/**
 * 常用设备与「上次使用」配置的本地持久化（SharedPreferences + org.json）。
 * 数据量小（最多 20 条），用 commit() 同步落盘，保证立即杀进程也不丢数据。
 */
class ProfileStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfiles(): List<DeviceProfile> =
        ProfileCodec.decodeProfiles(prefs.getString(KEY_PROFILES, null))

    fun saveProfiles(profiles: List<DeviceProfile>) {
        prefs.edit()
            .putString(KEY_PROFILES, ProfileCodec.encodeProfiles(profiles))
            .commit()
    }

    fun loadLastUsed(): LastUsed? =
        ProfileCodec.decodeLastUsed(prefs.getString(KEY_LAST_USED, null))

    fun saveLastUsed(last: LastUsed) {
        prefs.edit()
            .putString(KEY_LAST_USED, ProfileCodec.encodeLastUsed(last))
            .commit()
    }

    private companion object {
        const val PREFS_NAME = "wol_store"
        const val KEY_PROFILES = "profiles_v1"
        const val KEY_LAST_USED = "last_used_v1"
    }
}
