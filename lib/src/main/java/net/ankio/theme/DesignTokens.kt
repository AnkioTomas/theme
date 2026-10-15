/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-3.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package net.ankio.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDark
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLight

/**
 * 设计令牌（对应 aa-redesign 设计稿）：单一强调色 + 中性底色 + 卡片白。
 *
 * 非 Monet 颜色模式下，Miuix 与 Material 两套引擎都使用这套调色板；
 * Monet 模式仍按用户种子色/系统动态色生成，此时 [DesignColors] 从当前配色派生。
 */
@Immutable
data class DesignColors(
    val accent: Color,
    val onAccent: Color,
    /** 强调色 12% 透明度：图标底块、空状态底块 */
    val accentSoft: Color,
    val bg: Color,
    val card: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
)

/** 尺寸令牌 */
@Immutable
data class DesignDimens(
    val pageMargin: Dp = 16.dp,
    val cardRadius: Dp = 20.dp,
    val cardPadding: Dp = 16.dp,
    val sectionGap: Dp = 20.dp,
    val itemGap: Dp = 12.dp,
    val rowAvatar: Dp = 38.dp,
    val rowAvatarRadius: Dp = 12.dp,
    val quickIcon: Dp = 44.dp,
    val quickIconRadius: Dp = 14.dp,
    val emptyIcon: Dp = 56.dp,
    val emptyIconRadius: Dp = 18.dp,
    val buttonRadius: Dp = 14.dp,
    val fieldRadius: Dp = 14.dp,
    val sheetRadius: Dp = 28.dp,
    val tabBarHeight: Dp = 64.dp,
)

/** 排版令牌 */
@Immutable
data class DesignType(
    val pageTitle: TextStyle = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    val subPageTitle: TextStyle = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    val pageSubtitle: TextStyle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    val sectionLabel: TextStyle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    val bigNumber: TextStyle = TextStyle(
        fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    ),
    val sheetAmount: TextStyle = TextStyle(
        fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum", textAlign = TextAlign.Center,
    ),
    val cardTitle: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    val rowTitle: TextStyle = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium),
    val rowSub: TextStyle = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    val body: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    val caption: TextStyle = TextStyle(fontSize = 11.sp, lineHeight = 15.sp),
    val amount: TextStyle = TextStyle(
        fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
    ),
    val button: TextStyle = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
)

@Immutable
data class DesignTokens(
    val colors: DesignColors,
    val dimens: DesignDimens = DesignDimens(),
    val type: DesignType = DesignType(),
    /** true=使用设计稿固定调色板；false=Monet 模式派生 */
    val fixedPalette: Boolean = true,
)

object DesignPalette {
    val Accent = Color(0xFF3A7BFF)
    val AccentDark = Color(0xFF5B92FF)

    val light = DesignColors(
        accent = Accent,
        onAccent = Color.White,
        accentSoft = Accent.copy(alpha = 0.12f),
        bg = Color(0xFFF5F6F8),
        card = Color(0xFFFFFFFF),
        text = Color(0xFF111111),
        muted = Color(0xFF8A8F99),
        line = Color(0xFFEEF0F3),
        success = Color(0xFF16A34A),
        successSoft = Color(0x2222C55E),
        warning = Color(0xFFEA580C),
        warningSoft = Color(0x22F97316),
        danger = Color(0xFFEF4444),
        dangerSoft = Color(0x1FEF4444),
    )

    val dark = DesignColors(
        accent = AccentDark,
        onAccent = Color.White,
        accentSoft = AccentDark.copy(alpha = 0.16f),
        bg = Color(0xFF0E0F12),
        card = Color(0xFF1C1D21),
        text = Color(0xFFF2F3F5),
        muted = Color(0xFF8C9099),
        line = Color(0xFF2A2B30),
        success = Color(0xFF22C55E),
        successSoft = Color(0x3322C55E),
        warning = Color(0xFFF97316),
        warningSoft = Color(0x33F97316),
        danger = Color(0xFFF87171),
        dangerSoft = Color(0x33EF4444),
    )

    fun of(dark: Boolean): DesignColors = if (dark) this.dark else light

    /** Monet 模式：从 Material 配色派生，保证令牌始终可用 */
    fun fromScheme(s: ColorScheme, dark: Boolean): DesignColors {
        val base = of(dark)
        return base.copy(
            accent = s.primary,
            onAccent = s.onPrimary,
            accentSoft = s.primary.copy(alpha = if (dark) 0.16f else 0.12f),
            bg = s.background,
            card = s.surfaceContainerLow,
            text = s.onSurface,
            muted = s.onSurfaceVariant,
            line = s.outlineVariant,
        )
    }

    /** 固定调色板覆盖 Material 配色（Material 引擎非 Monet 模式） */
    fun materialScheme(dark: Boolean): ColorScheme {
        val c = of(dark)
        val seeded = colorSchemeFromSeed(c.accent.toArgbCompat(), dark)
        return seeded.copy(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryContainer = c.accentSoft.compositeOn(c.card),
            onPrimaryContainer = c.accent,
            secondaryContainer = c.bg,
            onSecondaryContainer = c.text,
            background = c.bg,
            onBackground = c.text,
            surface = c.bg,
            onSurface = c.text,
            surfaceVariant = c.bg,
            onSurfaceVariant = c.muted,
            surfaceContainerLowest = c.card,
            surfaceContainerLow = c.card,
            surfaceContainer = c.card,
            surfaceContainerHigh = c.card,
            surfaceContainerHighest = c.card,
            outline = c.muted,
            outlineVariant = c.line,
            error = c.danger,
        )
    }

    /** 固定调色板覆盖 Miuix 配色（Miuix 引擎非 Monet 模式） */
    fun miuixColors(dark: Boolean): MiuixColors {
        val c = of(dark)
        return if (dark) miuixDark(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryContainer = c.accentSoft.compositeOn(c.card),
            onPrimaryContainer = c.accent,
            secondaryContainer = c.line,
            background = c.bg,
            onBackground = c.text,
            surface = c.bg,
            onSurface = c.text,
            surfaceContainer = c.card,
            onSurfaceContainer = c.text,
            onSurfaceContainerVariant = c.muted,
            onSurfaceVariantSummary = c.muted,
            onBackgroundVariant = c.muted,
            dividerLine = c.line,
            error = c.danger,
        ) else miuixLight(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryContainer = c.accentSoft.compositeOn(c.card),
            onPrimaryContainer = c.accent,
            secondaryContainer = c.line,
            background = c.bg,
            onBackground = c.text,
            surface = c.bg,
            onSurface = c.text,
            surfaceContainer = c.card,
            onSurfaceContainer = c.text,
            onSurfaceContainerVariant = c.muted,
            onSurfaceVariantSummary = c.muted,
            onBackgroundVariant = c.muted,
            dividerLine = c.line,
            error = c.danger,
        )
    }

    /** 语义色（info/warning/error/success）与设计稿状态胶囊对齐 */
    fun extraColors(dark: Boolean): AppExtraColors {
        val c = of(dark)
        val base = appExtraColors(dark)
        return base.copy(
            info = SemanticColorPair(text = c.accent, bg = c.accentSoft),
            warning = SemanticColorPair(text = c.warning, bg = c.warningSoft),
            error = SemanticColorPair(text = c.danger, bg = c.dangerSoft),
            success = SemanticColorPair(text = c.success, bg = c.successSoft),
        )
    }
}

private fun Color.toArgbCompat(): Int =
    ((alpha * 255f + 0.5f).toInt() shl 24) or
        ((red * 255f + 0.5f).toInt() shl 16) or
        ((green * 255f + 0.5f).toInt() shl 8) or
        (blue * 255f + 0.5f).toInt()

/** 半透明色叠在底色上得到不透明色（容器色需不透明） */
internal fun Color.compositeOn(under: Color): Color {
    val a = alpha
    return Color(
        red = red * a + under.red * (1 - a),
        green = green * a + under.green * (1 - a),
        blue = blue * a + under.blue * (1 - a),
        alpha = 1f,
    )
}

val LocalDesignTokens = staticCompositionLocalOf { DesignTokens(DesignPalette.light) }
