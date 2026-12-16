package com.longge.wol.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * 自定义输入字段：小号拉开字距的标签 + 大号等宽输入值 + 细下划线（聚焦变黑加粗）+ 字段级错误。
 * 不用 Material OutlinedTextField 的默认外观，保持编辑式排版。
 */
@Composable
fun WolField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    modifier: Modifier = Modifier,
    tag: String? = null,
    keyboardType: KeyboardType = KeyboardType.Ascii,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val palette = WolTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val submit = onImeAction

    val lineColor by androidx.compose.animation.animateColorAsState(
        targetValue = when {
            error != null -> palette.error
            focused -> palette.ink
            else -> palette.outline
        },
        animationSpec = tween(durationMillis = 180),
        label = "field-line-color",
    )
    val lineHeight by animateDpAsState(
        targetValue = if (focused || error != null) 1.5.dp else 1.dp,
        animationSpec = tween(durationMillis = 180),
        label = "field-line-height",
    )
    val valueAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.5f,
        animationSpec = tween(durationMillis = 160),
        label = "field-enabled-alpha",
    )

    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = WolText.FieldLabel,
                color = when {
                    error != null -> palette.error
                    focused -> palette.ink
                    else -> palette.muted
                },
            )
            if (tag != null) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = tag,
                    style = WolText.FieldTag,
                    color = palette.faint,
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = valueAlpha },
            enabled = enabled,
            singleLine = true,
            textStyle = WolText.FieldValue.copy(color = palette.ink),
            cursorBrush = SolidColor(palette.ink),
            interactionSource = interaction,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
                autoCorrectEnabled = false,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) },
                onDone = {
                    if (submit != null) submit() else focusManager.clearFocus()
                },
                onGo = {
                    if (submit != null) submit() else focusManager.clearFocus()
                },
                onSend = {
                    if (submit != null) submit() else focusManager.clearFocus()
                },
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 7.dp, bottom = 9.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = WolText.FieldValue,
                            color = palette.faint.copy(alpha = 0.7f),
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(lineHeight)
                .background(lineColor),
        )
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn(tween(durationMillis = 160)) + expandVertically(tween(durationMillis = 160)),
            exit = fadeOut(tween(durationMillis = 120)) + shrinkVertically(tween(durationMillis = 120)),
        ) {
            Text(
                text = error.orEmpty(),
                style = WolText.Error,
                color = palette.error,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
