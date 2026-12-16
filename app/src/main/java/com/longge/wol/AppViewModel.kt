package com.longge.wol

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.longge.wol.core.DeviceProfile
import com.longge.wol.core.MacAddress
import com.longge.wol.core.PacketSender
import com.longge.wol.core.ProfileList
import com.longge.wol.core.SendOutcome
import com.longge.wol.core.TargetSend
import com.longge.wol.core.WolMode
import com.longge.wol.core.WolPort
import com.longge.wol.core.WolRequests
import com.longge.wol.core.WolTargets
import com.longge.wol.core.WolValidator
import com.longge.wol.core.WolRequest
import com.longge.wol.data.LastUsed
import com.longge.wol.data.ProfileStore
import com.longge.wol.net.UdpWolSender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 表单输入状态。内网 / 外网各自保留一组输入，切换模式不丢已填内容。 */
data class FormState(
    val mode: WolMode = WolMode.LAN,
    val lanIp: String = "",
    val lanMac: String = "",
    val wanHost: String = "",
    val wanPort: String = WolPort.DEFAULT.toString(),
    val wanIp: String = "",
    val wanMac: String = "",
)

/** 字段级错误（null 表示通过）。 */
data class FieldErrors(
    val lanIp: String? = null,
    val lanMac: String? = null,
    val wanHost: String? = null,
    val wanPort: String? = null,
    val wanIp: String? = null,
    val wanMac: String? = null,
) {
    fun hasAny(mode: WolMode): Boolean = when (mode) {
        WolMode.LAN -> lanIp != null || lanMac != null
        WolMode.WAN -> wanHost != null || wanPort != null || wanIp != null || wanMac != null
    }
}

/** 页面内结果条。nonce 用于触发一次性的触觉反馈。 */
data class StatusMessage(
    val ok: Boolean,
    val title: String,
    val detail: String,
    val nonce: Long,
)

/** 整页 UI 状态。 */
data class UiState(
    val form: FormState = FormState(),
    val errors: FieldErrors = FieldErrors(),
    val profiles: List<DeviceProfile> = emptyList(),
    val sending: Boolean = false,
    val activeProfileId: String? = null,
    val status: StatusMessage? = null,
    val pendingDelete: DeviceProfile? = null,
)

/**
 * 远程唤醒主 ViewModel：表单校验 → 发送魔术包 → 成功后自动保存 / 记住上次配置。
 */
class AppViewModel(
    private val store: ProfileStore,
    private val sender: PacketSender,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private fun initialState(): UiState {
        val profiles = store.loadProfiles()
        val last = store.loadLastUsed()
        val form = when (last?.mode) {
            WolMode.LAN -> FormState(
                mode = WolMode.LAN,
                lanIp = last.host,
                lanMac = MacAddress.format(last.mac),
            )
            WolMode.WAN -> FormState(
                mode = WolMode.WAN,
                wanHost = last.host,
                wanPort = last.port.toString(),
                wanIp = last.ip,
                wanMac = MacAddress.format(last.mac),
            )
            null -> FormState()
        }
        return UiState(form = form, profiles = profiles)
    }

    // ---------- 表单输入 ----------

    fun onModeChange(mode: WolMode) {
        _state.update { s -> s.copy(form = s.form.copy(mode = mode), status = null) }
    }

    fun onLanIpChange(value: String) {
        val next = value.take(MAX_IP_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(lanIp = next),
                status = null,
                errors = s.errors.copy(
                    lanIp = if (s.errors.lanIp != null) WolValidator.checkIpv4(next) else null,
                ),
            )
        }
    }

    fun onLanMacChange(value: String) {
        val next = value.take(MAX_MAC_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(lanMac = next),
                status = null,
                errors = s.errors.copy(
                    lanMac = if (s.errors.lanMac != null) WolValidator.checkMac(next) else null,
                ),
            )
        }
    }

    fun onWanHostChange(value: String) {
        val next = value.take(MAX_HOST_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(wanHost = next),
                status = null,
                errors = s.errors.copy(
                    wanHost = if (s.errors.wanHost != null) WolValidator.checkHost(next) else null,
                ),
            )
        }
    }

    fun onWanPortChange(value: String) {
        val next = value.take(MAX_PORT_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(wanPort = next),
                status = null,
                errors = s.errors.copy(
                    wanPort = if (s.errors.wanPort != null) WolValidator.checkPort(next) else null,
                ),
            )
        }
    }

    fun onWanIpChange(value: String) {
        val next = value.take(MAX_IP_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(wanIp = next),
                status = null,
                errors = s.errors.copy(
                    wanIp = if (s.errors.wanIp != null) WolValidator.checkIpv4(next) else null,
                ),
            )
        }
    }

    fun onWanMacChange(value: String) {
        val next = value.take(MAX_MAC_INPUT)
        _state.update { s ->
            s.copy(
                form = s.form.copy(wanMac = next),
                status = null,
                errors = s.errors.copy(
                    wanMac = if (s.errors.wanMac != null) WolValidator.checkMac(next) else null,
                ),
            )
        }
    }

    // ---------- 发送 ----------

    /** 校验当前表单并发送；校验失败时只显示字段错误，不发送、不保存。 */
    fun sendForm() {
        val snapshot = _state.value
        if (snapshot.sending) return
        val form = snapshot.form
        val request: WolRequest? = when (form.mode) {
            WolMode.LAN -> {
                val errors = FieldErrors(
                    lanIp = WolValidator.checkIpv4(form.lanIp),
                    lanMac = WolValidator.checkMac(form.lanMac),
                )
                if (errors.lanIp != null || errors.lanMac != null) {
                    _state.update { it.copy(errors = errors) }
                    return
                }
                WolRequests.lan(form.lanIp, form.lanMac)
            }
            WolMode.WAN -> {
                val errors = FieldErrors(
                    wanHost = WolValidator.checkHost(form.wanHost),
                    wanPort = WolValidator.checkPort(form.wanPort),
                    wanIp = WolValidator.checkIpv4(form.wanIp),
                    wanMac = WolValidator.checkMac(form.wanMac),
                )
                if (errors.wanHost != null || errors.wanPort != null || errors.wanIp != null || errors.wanMac != null) {
                    _state.update { it.copy(errors = errors) }
                    return
                }
                WolRequests.wan(form.wanHost, form.wanPort, form.wanIp, form.wanMac)
            }
        }
        if (request == null) {
            // 理论上不会走到这里（上面已逐字段校验），兜底提示
            _state.update {
                it.copy(
                    status = StatusMessage(
                        ok = false,
                        title = "无法发送",
                        detail = "请检查表单输入",
                        nonce = clock(),
                    ),
                )
            }
            return
        }
        dispatch(request = request, sourceProfileId = null)
    }

    /** 点击常用设备卡片：按已保存配置直接发送。 */
    fun wakeProfile(profile: DeviceProfile) {
        if (_state.value.sending) return
        val request = WolRequests.fromProfile(profile)
        if (request == null) {
            _state.update {
                it.copy(
                    status = StatusMessage(
                        ok = false,
                        title = "配置无法使用",
                        detail = "${profile.targetLabel} 的数据不完整，请重新填写后保存",
                        nonce = clock(),
                    ),
                )
            }
            return
        }
        dispatch(request = request, sourceProfileId = profile.id)
    }

    private fun dispatch(request: WolRequest, sourceProfileId: String?) {
        if (_state.value.sending) return
        _state.update { it.copy(sending = true, activeProfileId = sourceProfileId) }
        viewModelScope.launch {
            val outcome = try {
                sender.send(request.packet, request.targets)
            } catch (e: Exception) {
                SendOutcome(
                    request.targets.map { target ->
                        TargetSend(target = target, ok = false, error = e.message ?: "发送异常")
                    },
                )
            }
            val now = clock()
            val prefix = if (request.mode == WolMode.LAN) "内网" else "外网"
            if (outcome.ok) {
                val profile = request.toProfile(now)
                val newProfiles = ProfileList.upsert(_state.value.profiles, profile)
                store.saveProfiles(newProfiles)
                store.saveLastUsed(
                    LastUsed(
                        mode = request.mode,
                        host = request.host,
                        ip = request.ip,
                        mac = request.mac,
                        port = request.port,
                    ),
                )
                val status = StatusMessage(
                    ok = true,
                    title = "魔术包已发出",
                    detail = buildSuccessDetail(request),
                    nonce = now,
                )
                _state.update {
                    it.copy(
                        sending = false,
                        activeProfileId = null,
                        profiles = newProfiles,
                        status = status,
                    )
                }
            } else {
                val status = StatusMessage(
                    ok = false,
                    title = "发送失败 · $prefix",
                    detail = outcome.failureSummary,
                    nonce = now,
                )
                _state.update {
                    it.copy(
                        sending = false,
                        activeProfileId = null,
                        status = status,
                    )
                }
            }
        }
    }

    /** 成功提示明细：首行主目标，次行兜底目标（没有兜底则只有一行），避免尴尬的自动换行。 */
    private fun buildSuccessDetail(request: WolRequest): String {
        val prefix = if (request.mode == WolMode.LAN) "内网" else "外网"
        val lines = ArrayList<String>(2)
        lines.add("$prefix ${request.host}:${request.port}")
        if (request.targets.size > 1) {
            when (request.mode) {
                WolMode.LAN -> lines.add("并广播 ${WolTargets.BROADCAST_IPV4}:${request.port}")
                WolMode.WAN -> lines.add("备用 ${request.ip}:${request.port}")
            }
        }
        return lines.joinToString("\n")
    }

    // ---------- 常用设备操作 ----------

    /** 把已保存配置回填到表单（不发送）。 */
    fun loadProfile(profile: DeviceProfile) {
        if (_state.value.sending) return
        _state.update { s ->
            val form = when (profile.mode) {
                WolMode.LAN -> s.form.copy(
                    mode = WolMode.LAN,
                    lanIp = profile.host,
                    lanMac = profile.macLabel,
                )
                WolMode.WAN -> s.form.copy(
                    mode = WolMode.WAN,
                    wanHost = profile.host,
                    wanPort = profile.port.toString(),
                    wanIp = profile.ip,
                    wanMac = profile.macLabel,
                )
            }
            // 载入只是编辑表单，清掉上一次发送的结果条，避免误以为当前表单刚发过
            s.copy(form = form, errors = FieldErrors(), status = null)
        }
    }

    fun requestDelete(profile: DeviceProfile) {
        if (_state.value.sending) return
        _state.update { it.copy(pendingDelete = profile) }
    }

    fun cancelDelete() {
        _state.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val target = _state.value.pendingDelete ?: return
        val newProfiles = ProfileList.remove(_state.value.profiles, target.id)
        store.saveProfiles(newProfiles)
        _state.update { it.copy(profiles = newProfiles, pendingDelete = null) }
    }

    fun dismissStatus() {
        _state.update { it.copy(status = null) }
    }

    companion object {
        private const val MAX_IP_INPUT = 24
        private const val MAX_MAC_INPUT = 40
        private const val MAX_HOST_INPUT = 160
        private const val MAX_PORT_INPUT = 6

        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return viewModelFactory {
                initializer {
                    AppViewModel(
                        store = ProfileStore(appContext),
                        sender = UdpWolSender(appContext),
                    )
                }
            }
        }
    }
}
