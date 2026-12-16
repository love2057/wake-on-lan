package com.longge.wol.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 设计语言：暖调纸白 + 墨黑 + 暖灰，克制的朱红只做「状态点」。
 * 不用绿色、不用渐变、不用动态取色；浅色为主并完整支持系统深色模式。
 */
@Immutable
data class WolPalette(
    val dark: Boolean,
    /** 页面底色：暖纸白 / 近黑 */
    val bg: Color,
    /** 卡片：近白 / 深灰 */
    val card: Color,
    /** 卡片 1dp 描边 */
    val cardBorder: Color,
    /** 主文字 */
    val ink: Color,
    /** 次级文字 */
    val muted: Color,
    /** 占位符 / 最弱信息 */
    val faint: Color,
    /** 细分隔线 */
    val hairline: Color,
    /** 输入下划线（未聚焦） */
    val outline: Color,
    /** 主按钮底色 / 文字色（深色模式下反相为暖白底黑字） */
    val buttonBg: Color,
    val buttonFg: Color,
    /** 朱红：仅用于状态点 / 极少量点缀 */
    val accent: Color,
    /** 错误 / 错误描边 */
    val error: Color,
    /** 对话框遮罩 */
    val scrim: Color,
)

private val LightPalette = WolPalette(
    dark = false,
    bg = Color(0xFFF2F1ED),
    card = Color(0xFFFCFBF8),
    cardBorder = Color(0xFFDFDAD0),
    ink = Color(0xFF171716),
    muted = Color(0xFF74706A),
    faint = Color(0xFFA29D94),
    hairline = Color(0xFFD8D3C9),
    outline = Color(0xFFC7C2B8),
    buttonBg = Color(0xFF161615),
    buttonFg = Color(0xFFF8F6F0),
    accent = Color(0xFFC00000),
    error = Color(0xFFB00000),
    scrim = Color(0x70101010),
)

private val DarkPalette = WolPalette(
    dark = true,
    bg = Color(0xFF101010),
    card = Color(0xFF1A1A18),
    cardBorder = Color(0xFF2B2A27),
    ink = Color(0xFFF3F0E8),
    muted = Color(0xFF96928A),
    faint = Color(0xFF6C6862),
    hairline = Color(0xFF262521),
    outline = Color(0xFF3C3A35),
    buttonBg = Color(0xFFF3F0E8),
    buttonFg = Color(0xFF141413),
    accent = Color(0xFFD8443C),
    error = Color(0xFFE0544A),
    scrim = Color(0x99000000),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF171716),
    onPrimary = Color(0xFFF8F6F0),
    background = Color(0xFFF2F1ED),
    onBackground = Color(0xFF171716),
    surface = Color(0xFFFCFBF8),
    onSurface = Color(0xFF171716),
    surfaceVariant = Color(0xFFE9E5DD),
    onSurfaceVariant = Color(0xFF74706A),
    outline = Color(0xFFC7C2B8),
    outlineVariant = Color(0xFFDFDAD0),
    error = Color(0xFFB00000),
    onError = Color(0xFFFFFFFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFF3F0E8),
    onPrimary = Color(0xFF141413),
    background = Color(0xFF101010),
    onBackground = Color(0xFFF3F0E8),
    surface = Color(0xFF1A1A18),
    onSurface = Color(0xFFF3F0E8),
    surfaceVariant = Color(0xFF24231F),
    onSurfaceVariant = Color(0xFF96928A),
    outline = Color(0xFF3C3A35),
    outlineVariant = Color(0xFF2B2A27),
    error = Color(0xFFE0544A),
    onError = Color(0xFF1A0908),
)

/** 字体：系统 SansSerif 建立层级，数值 / 地址统一等宽。 */
object WolText {
    val BrandTitle = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
    val Micro = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, lineHeight = 13.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Medium)
    val FieldLabel = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Medium)
    val FieldTag = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, lineHeight = 13.sp, letterSpacing = 1.2.sp)
    val FieldValue = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
    val Error = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp)
    val Button = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.8.sp)
    val SectionTitle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
    val Hint = TextStyle(fontSize = 11.5.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp)
    val StatusTitle = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
    val MonoSmall = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp)
    val CardTarget = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp)
    val TabActive = TextStyle(fontSize = 14.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
    val TabIdle = TextStyle(fontSize = 14.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal, letterSpacing = 1.6.sp)
    val Chip = TextStyle(fontSize = 9.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
    val DialogTitle = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
    val DialogBody = TextStyle(fontSize = 12.5.sp, lineHeight = 19.sp, letterSpacing = 0.2.sp)
    val DialogAction = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
    val EmptyTitle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp)
}

private val LocalWolPalette = staticCompositionLocalOf { LightPalette }

/** 主题入口：由系统深浅色驱动（MainActivity 传入 isSystemInDarkTheme）。 */
@Composable
fun WolTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(
        LocalWolPalette provides palette,
        LocalTextSelectionColors provides TextSelectionColors(
            handleColor = palette.ink,
            backgroundColor = palette.ink.copy(alpha = 0.18f),
        ),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = Typography(),
            content = content,
        )
    }
}

/** 取当前主题的调色板。 */
object WolTheme {
    val colors: WolPalette
        @Composable get() = LocalWolPalette.current
}
