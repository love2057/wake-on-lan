package com.longge.wol.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.longge.wol.core.DeviceProfile

/**
 * 常用设备区：标题 + 计数 + 空状态 / 卡片列表。
 * 卡片单击直接发送；卡片右上角「载入 / 删除」不触发发送。
 */
@Composable
fun SavedSection(
    profiles: List<DeviceProfile>,
    sending: Boolean,
    activeProfileId: String?,
    onWake: (DeviceProfile) -> Unit,
    onLoad: (DeviceProfile) -> Unit,
    onDelete: (DeviceProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = WolTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "常用设备", style = WolText.SectionTitle, color = palette.ink)
            Spacer(Modifier.width(8.dp))
            Text(
                text = profiles.size.toString().padStart(2, '0'),
                style = WolText.Micro,
                color = palette.faint,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (profiles.isEmpty()) "发送一次即自动保存" else "点击卡片直接唤醒",
                style = WolText.Hint,
                color = palette.faint,
            )
        }
        Spacer(Modifier.height(12.dp))
        if (profiles.isEmpty()) {
            EmptySavedCard()
        } else {
            profiles.forEach { profile ->
                key(profile.id) {
                    val visibleState = remember(profile.id) {
                        MutableTransitionState(false).apply { targetState = true }
                    }
                    AnimatedVisibility(
                        visibleState = visibleState,
                        enter = fadeIn(tween(durationMillis = 240)) +
                            slideInVertically(tween(durationMillis = 260)) { height -> height / 6 },
                        exit = fadeOut(tween(durationMillis = 120)),
                    ) {
                        ProfileCard(
                            profile = profile,
                            isSending = activeProfileId == profile.id,
                            actionsEnabled = !sending,
                            onWake = { onWake(profile) },
                            onLoad = { onLoad(profile) },
                            onDelete = { onDelete(profile) },
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySavedCard() {
    val palette = WolTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.card.copy(alpha = if (palette.dark) 0.55f else 0.7f))
            .border(1.dp, palette.hairline, shape)
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PulseGlyph(color = palette.faint, size = 26.dp, strokeWidth = 1.5.dp)
        Spacer(Modifier.height(12.dp))
        Text(text = "暂无常用设备", style = WolText.EmptyTitle, color = palette.muted)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "填写上方表单发送一次，配置会自动保存在这里；下次打开应用，点击卡片即可唤醒。",
            style = WolText.Hint,
            color = palette.faint,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProfileCard(
    profile: DeviceProfile,
    isSending: Boolean,
    actionsEnabled: Boolean,
    onWake: () -> Unit,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = WolTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && actionsEnabled) 0.992f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "card-scale",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(palette.card)
            .border(1.dp, palette.cardBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = actionsEnabled,
                role = Role.Button,
                onClick = onWake,
            )
            .padding(start = 16.dp, end = 6.dp, top = 9.dp, bottom = 11.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModeChip(mode = profile.mode)
            Spacer(Modifier.width(10.dp))
            // 主机名可省略号收尾，端口永远固定可见：host 占可压缩权重（fill=false 保证短名不被拉散），
            // 端口作为固定宽度文本紧随其后，不会被长域名挤掉。
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = profile.host,
                    style = WolText.CardTarget,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = ":${profile.port}",
                    style = WolText.CardTarget,
                    color = palette.ink,
                    maxLines = 1,
                )
            }
            CardIconButton(
                icon = Icons.Outlined.Edit,
                contentDescription = "载入到表单",
                enabled = actionsEnabled,
                onClick = onLoad,
            )
            CardIconButton(
                icon = Icons.Outlined.DeleteOutline,
                contentDescription = "删除设备",
                enabled = actionsEnabled,
                onClick = onDelete,
            )
        }
        Row(
            modifier = Modifier.padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "MAC  ${profile.macLabel}",
                    style = WolText.MonoSmall,
                    color = palette.muted,
                    maxLines = 1,
                )
                val fallback = profile.fallbackLabel
                if (fallback != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "备用  $fallback",
                        style = WolText.MonoSmall,
                        color = palette.faint,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            WakePill(
                isSending = isSending,
                enabled = actionsEnabled,
                onClick = onWake,
            )
        }
    }
}

@Composable
private fun CardIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.muted,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** 卡片右下角的小号「唤醒」胶囊按钮：明确发送意图。 */
@Composable
private fun WakePill(
    isSending: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val clickable = enabled && !isSending
    val shape = RoundedCornerShape(50)
    val background = when {
        !enabled -> palette.buttonBg.copy(alpha = 0.4f)
        pressed && !isSending -> palette.buttonBg.copy(alpha = 0.85f)
        else -> palette.buttonBg
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = clickable,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSending) {
            TinySpinner(color = palette.buttonFg, size = 12.dp, strokeWidth = 1.5.dp)
        } else {
            PulseGlyph(color = palette.buttonFg, size = 13.dp, strokeWidth = 1.5.dp)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (isSending) "发送中" else "唤醒",
            style = TextStyle(
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            ),
            color = palette.buttonFg,
        )
    }
}

/** 删除确认对话框（黑白灰风格，取代系统默认样式）。 */
@Composable
fun DeleteConfirmDialog(
    profile: DeviceProfile,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = WolTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            contentAlignment = Alignment.Center,
        ) {
            val shape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(palette.card)
                    .border(1.dp, palette.cardBorder, shape)
                    .padding(22.dp),
            ) {
                Text(text = "删除常用设备", style = WolText.DialogTitle, color = palette.ink)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${profile.targetLabel} · ${profile.macLabel}",
                    style = WolText.MonoSmall,
                    color = palette.muted,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "删除后需重新填写并发送一次才会再次保存。",
                    style = WolText.DialogBody,
                    color = palette.muted,
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DialogTextAction(text = "取消", onClick = onDismiss)
                    Spacer(Modifier.width(10.dp))
                    DialogFilledAction(text = "删除", onClick = onConfirm)
                }
            }
        }
    }
}

@Composable
private fun DialogTextAction(text: String, onClick: () -> Unit) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WolText.DialogAction.copy(fontWeight = FontWeight.Medium),
            color = palette.muted,
        )
    }
}

@Composable
private fun DialogFilledAction(text: String, onClick: () -> Unit) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(palette.buttonBg)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = WolText.DialogAction, color = palette.buttonFg)
    }
}
