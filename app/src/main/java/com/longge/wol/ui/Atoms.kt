package com.longge.wol.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.longge.wol.StatusMessage
import com.longge.wol.core.WolMode

/**
 * 品牌标记：与默认启动器图标（方案 01 脉冲环）同一视觉语言。
 * 墨色开口圆环 + 右侧缺口处一颗朱红状态点。
 */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 34.dp) {
    val palette = WolTheme.colors
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val stroke = s * 0.088f
        val radius = s * 0.345f
        val cx = this.size.width / 2f - s * 0.016f
        val cy = this.size.height / 2f
        drawArc(
            color = palette.ink,
            startAngle = 16f,
            sweepAngle = 328f,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawCircle(
            color = palette.accent,
            radius = s * 0.075f,
            center = Offset(cx + radius, cy),
        )
    }
}

/** 极简脉冲折线：主按钮、空状态与卡片「唤醒」共用。 */
@Composable
fun PulseGlyph(
    modifier: Modifier = Modifier,
    color: Color,
    size: Dp = 16.dp,
    strokeWidth: Dp = 1.7.dp,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.04f, h * 0.60f)
            lineTo(w * 0.30f, h * 0.60f)
            lineTo(w * 0.42f, h * 0.16f)
            lineTo(w * 0.58f, h * 0.86f)
            lineTo(w * 0.70f, h * 0.48f)
            lineTo(w * 0.96f, h * 0.48f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/** 发送中的极细旋转弧线（替代默认粗圆环进度条）。 */
@Composable
fun TinySpinner(
    modifier: Modifier = Modifier,
    color: Color,
    size: Dp = 16.dp,
    strokeWidth: Dp = 1.8.dp,
) {
    val transition = rememberInfiniteTransition(label = "wol-spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wol-spinner-angle",
    )
    Canvas(modifier.size(size).graphicsLayer { rotationZ = angle }) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        drawArc(
            color = color,
            startAngle = 20f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

/** 「内网 / 外网」分段控件：滑片下划线 + 平滑动画。 */
@Composable
fun ModeSwitch(
    mode: WolMode,
    onModeChange: (WolMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = WolTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val halfWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (mode == WolMode.LAN) 0.dp else halfWidth,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            label = "mode-indicator",
        )
        Box(Modifier.fillMaxWidth().height(46.dp)) {
            Row(Modifier.fillMaxWidth().height(46.dp)) {
                ModeTab(
                    label = "内网",
                    tag = "LAN",
                    selected = mode == WolMode.LAN,
                    onClick = { onModeChange(WolMode.LAN) },
                    modifier = Modifier.weight(1f),
                )
                ModeTab(
                    label = "外网",
                    tag = "WAN",
                    selected = mode == WolMode.WAN,
                    onClick = { onModeChange(WolMode.WAN) },
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.hairline),
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = indicatorOffset)
                    .width(halfWidth)
                    .height(2.dp)
                    .background(palette.ink),
            )
        }
    }
}

@Composable
private fun RowScope.ModeTab(
    label: String,
    tag: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (selected) WolText.TabActive else WolText.TabIdle,
            color = if (selected) palette.ink else palette.muted,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = tag,
            style = WolText.Micro,
            color = if (selected) palette.muted else palette.faint,
        )
    }
}

/** 卡片上的模式小徽标（描边、无填充）。 */
@Composable
fun ModeChip(mode: WolMode, modifier: Modifier = Modifier) {
    val palette = WolTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, palette.cardBorder, shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (mode == WolMode.LAN) "内网" else "外网",
            style = WolText.Chip,
            color = palette.muted,
        )
    }
}

/** 通栏主按钮：纯黑底（深色模式反相为暖白底），按压缩放反馈。 */
@Composable
fun PrimarySendButton(
    sending: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val clickable = enabled && !sending
    val scale by animateFloatAsState(
        targetValue = if (pressed && clickable) 0.982f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "send-scale",
    )
    val shape = RoundedCornerShape(6.dp)
    val background = when {
        !enabled -> palette.buttonBg.copy(alpha = 0.45f)
        pressed && !sending -> palette.buttonBg.copy(alpha = 0.88f)
        else -> palette.buttonBg
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = clickable,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (sending) {
                TinySpinner(color = palette.buttonFg, size = 15.dp, strokeWidth = 1.7.dp)
            } else {
                PulseGlyph(color = palette.buttonFg, size = 18.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (sending) "正在发送…" else "发送魔术包",
                style = WolText.Button,
                color = palette.buttonFg,
            )
        }
    }
}

/** 页面内结果状态条（替代默认 Toast / Snackbar）。成功为朱红点，失败为空心红环。 */
@Composable
fun StatusBar(
    message: StatusMessage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = WolTheme.colors
    val shape = RoundedCornerShape(8.dp)
    val dismissInteraction = remember { MutableInteractionSource() }
    val borderColor = if (message.ok) palette.cardBorder else palette.error.copy(alpha = 0.55f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.card)
            .border(1.dp, borderColor, shape)
            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(10.dp)) {
            if (message.ok) {
                drawCircle(color = palette.accent)
            } else {
                drawCircle(color = palette.error, style = Stroke(width = 1.6.dp.toPx()))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = message.title,
                style = WolText.StatusTitle,
                color = palette.ink,
                textAlign = TextAlign.Start,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = message.detail,
                style = WolText.MonoSmall,
                color = palette.muted,
            )
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "关闭提示",
                tint = palette.faint,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}
