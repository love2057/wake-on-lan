package com.longge.wol.core

/**
 * 常用设备列表的纯逻辑操作：去重置顶、裁剪到上限、删除。
 * 列表顺序即展示顺序（约定：索引 0 为最近使用）。
 */
object ProfileList {

    const val MAX_PROFILES = 20

    /** 去重键（从 profile 字段重新计算，避免依赖可能过期或手写的 id）。 */
    fun identityOf(profile: DeviceProfile): String =
        ProfileKeys.key(profile.mode, profile.mac, profile.host)

    /**
     * 保存/更新一条配置：按去重键合并（同键旧条目被替换），新条目置顶，
     * 超出 [MAX_PROFILES] 时淘汰最久未用的尾部条目。
     */
    fun upsert(profiles: List<DeviceProfile>, profile: DeviceProfile): List<DeviceProfile> {
        val key = identityOf(profile)
        val rest = profiles.filterNot { identityOf(it) == key }
        // 落库前统一规范化：id 由去重键派生，MAC 大写、主目标小写
        val normalized = profile.copy(
            id = key,
            host = profile.host.trim().lowercase(),
            mac = profile.mac.trim().uppercase(),
        )
        return (listOf(normalized) + rest).take(MAX_PROFILES)
    }

    /** 删除指定 id 的配置。 */
    fun remove(profiles: List<DeviceProfile>, id: String): List<DeviceProfile> =
        profiles.filterNot { it.id == id }
}
