package com.longge.wol.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.longge.wol.FieldErrors
import com.longge.wol.FormState
import com.longge.wol.UiState
import com.longge.wol.core.DeviceProfile
import com.longge.wol.core.WolMode
import kotlinx.coroutines.launch

/**
 * 单页主界面：品牌区 → 模式切换 → 表单 → 主按钮 → 结果条 → 常用设备。
 * 整页在一个 verticalScroll 里，配合 safeDrawing insets，键盘弹出不遮挡且可滚动。
 */
@Composable
fun WolScreen(
    state: UiState,
    onModeChange: (WolMode) -> Unit,
    onLanIpChange: (String) -> Unit,
    onLanMacChange: (String) -> Unit,
    onWanHostChange: (String) -> Unit,
    onWanPortChange: (String) -> Unit,
    onWanIpChange: (String) -> Unit,
    onWanMacChange: (String) -> Unit,
    onSend: () -> Unit,
    onWakeProfile: (DeviceProfile) -> Unit,
    onLoadProfile: (DeviceProfile) -> Unit,
    onRequestDelete: (DeviceProfile) -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissStatus: () -> Unit,
) {
    val palette = WolTheme.colors
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val status = state.status

    // 每次新的成功结果给一次轻触觉反馈
    LaunchedEffect(status?.nonce, status?.ok) {
        if (status != null && status.ok) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val submit: () -> Unit = {
        focusManager.clearFocus()
        onSend()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp),
        ) {
            Spacer(Modifier.height(14.dp))
            BrandHeader()
            Spacer(Modifier.height(26.dp))
            ModeSwitch(
                mode = state.form.mode,
                onModeChange = onModeChange,
            )
            Spacer(Modifier.height(10.dp))
            ModeCaption(mode = state.form.mode)
            Spacer(Modifier.height(24.dp))

            AnimatedContent(
                targetState = state.form.mode,
                transitionSpec = { fadeIn(tween(durationMillis = 200)) togetherWith fadeOut(tween(durationMillis = 120)) },
                label = "mode-form",
            ) { mode ->
                when (mode) {
                    WolMode.LAN -> LanForm(
                        form = state.form,
                        errors = state.errors,
                        enabled = !state.sending,
                        onIpChange = onLanIpChange,
                        onMacChange = onLanMacChange,
                        onSubmit = submit,
                    )
                    WolMode.WAN -> WanForm(
                        form = state.form,
                        errors = state.errors,
                        enabled = !state.sending,
                        onHostChange = onWanHostChange,
                        onPortChange = onWanPortChange,
                        onIpChange = onWanIpChange,
                        onMacChange = onWanMacChange,
                        onSubmit = submit,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            PrimarySendButton(
                sending = state.sending && state.activeProfileId == null,
                enabled = !(state.sending && state.activeProfileId != null),
                onClick = submit,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "UDP 无回执 · 发送成功仅代表魔术包已从本机发出",
                style = WolText.Hint.copy(fontSize = 10.5.sp, letterSpacing = 0.6.sp),
                color = palette.faint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            AnimatedContent(
                targetState = status,
                transitionSpec = {
                    (fadeIn(tween(durationMillis = 220)) +
                        slideInVertically(tween(durationMillis = 220)) { height -> height / 8 }) togetherWith
                        fadeOut(tween(durationMillis = 140)) using
                        SizeTransform(clip = false)
                },
                label = "status-bar",
            ) { message ->
                if (message != null) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        StatusBar(message = message, onDismiss = onDismissStatus)
                    }
                } else {
                    Spacer(Modifier.height(0.dp))
                }
            }

            Spacer(Modifier.height(30.dp))
            SavedSection(
                profiles = state.profiles,
                sending = state.sending,
                activeProfileId = state.activeProfileId,
                onWake = onWakeProfile,
                onLoad = { profile ->
                    focusManager.clearFocus()
                    onLoadProfile(profile)
                    scope.launch { scrollState.animateScrollTo(0) }
                },
                onDelete = onRequestDelete,
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    val pendingDelete = state.pendingDelete
    if (pendingDelete != null) {
        DeleteConfirmDialog(
            profile = pendingDelete,
            onConfirm = onConfirmDelete,
            onDismiss = onCancelDelete,
        )
    }
}

@Composable
private fun BrandHeader() {
    val palette = WolTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(size = 34.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = "远程唤醒", style = WolText.BrandTitle, color = palette.ink)
            Spacer(Modifier.height(1.dp))
            Text(text = "WAKE-ON-LAN · UDP 09", style = WolText.Micro, color = palette.muted)
        }
        Spacer(Modifier.weight(1f))
        Text(text = "v1.0", style = WolText.Micro, color = palette.faint)
    }
}

@Composable
private fun ModeCaption(mode: WolMode) {
    val palette = WolTheme.colors
    AnimatedContent(
        targetState = mode,
        transitionSpec = { fadeIn(tween(durationMillis = 180)) togetherWith fadeOut(tween(durationMillis = 120)) },
        label = "mode-caption",
    ) { current ->
        Text(
            text = if (current == WolMode.LAN) {
                "IP + MAC ｜ 发往 IP:9，并广播 255.255.255.255:9 兜底"
            } else {
                "域名 + 端口 + IP + MAC\n域名优先、IP 备用，同时发送，任一可达即可"
            },
            style = WolText.Hint,
            color = palette.muted,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LanForm(
    form: FormState,
    errors: FieldErrors,
    enabled: Boolean,
    onIpChange: (String) -> Unit,
    onMacChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        WolField(
            label = "IP 地址",
            tag = "IPv4",
            value = form.lanIp,
            onValueChange = onIpChange,
            placeholder = "192.168.1.50",
            error = errors.lanIp,
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next,
            enabled = enabled,
        )
        WolField(
            label = "MAC 地址",
            tag = "PHYSICAL",
            value = form.lanMac,
            onValueChange = onMacChange,
            placeholder = "AA:BB:CC:DD:EE:FF",
            error = errors.lanMac,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
            enabled = enabled,
        )
    }
}

@Composable
private fun WanForm(
    form: FormState,
    errors: FieldErrors,
    enabled: Boolean,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onIpChange: (String) -> Unit,
    onMacChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        WolField(
            label = "域名",
            tag = "HOST",
            value = form.wanHost,
            onValueChange = onHostChange,
            placeholder = "nas.example.com",
            error = errors.wanHost,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Next,
            enabled = enabled,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            WolField(
                label = "端口",
                tag = "UDP",
                value = form.wanPort,
                onValueChange = onPortChange,
                placeholder = "9",
                error = errors.wanPort,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
                enabled = enabled,
                modifier = Modifier.width(96.dp),
            )
            WolField(
                label = "IP 地址",
                tag = "备用",
                value = form.wanIp,
                onValueChange = onIpChange,
                placeholder = "203.0.113.7",
                error = errors.wanIp,
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
        }
        WolField(
            label = "MAC 地址",
            tag = "PHYSICAL",
            value = form.wanMac,
            onValueChange = onMacChange,
            placeholder = "AA:BB:CC:DD:EE:FF",
            error = errors.wanMac,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
            enabled = enabled,
        )
    }
}
