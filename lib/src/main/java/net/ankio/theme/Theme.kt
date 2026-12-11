/*
 * Copyright (C) 2025 ankio(ankio@ankio.net)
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

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowInsetsControllerCompat
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController as MiuixThemeController

/** CompositionLocal：当前 ColorMode，供 [isInDarkTheme] 等使用 */
val LocalColorMode = staticCompositionLocalOf { ColorMode.SYSTEM }

/** Compose 侧业务扩展色的 CompositionLocal */
private val LocalAppExtraColors = staticCompositionLocalOf<AppExtraColors> {
    error("AppExtraColors 未通过 AutoTheme 初始化")
}

/** 判断当前是否处于深色主题 */
@Composable
@ReadOnlyComposable
fun isInDarkTheme(): Boolean {
    val mode = LocalColorMode.current
    return mode.isDark || (mode.isSystem && isSystemInDarkTheme())
}

/**
 * 界面缩放（「显示比例」）的真正入口。
 *
 * 基准密度取自 `LocalContext` 的 `displayMetrics`，**不是** [LocalDensity]：
 * ThemeSheet / ThemeToast / ThemeSheetWindow / ThemeLoadingDialog 各自开新窗口，
 * 窗口的 LocalDensity 是系统原始密度。若以 LocalDensity 为基准，悬浮窗内容就不会被缩放，
 * 与 Activity 内的排版不一致。以设备密度为基准则所有窗口结果一致。
 */
@Composable
internal fun scaledDisplayDensity(scale: Float): Density {
    val metrics = LocalContext.current.resources.displayMetrics
    val fontScale = LocalContext.current.resources.configuration.fontScale
    return remember(metrics.density, fontScale, scale) {
        Density(
            density = metrics.density * scale,
            fontScale = fontScale * scale,
        )
    }
}

/**
 * Compose 主题入口。根据 [uiMode] 切换 Miuix / Material。
 *
 * @param appSettings 主题配置；为 null 时从 [ThemeSettings] 读取（需先调用 [ThemeSettings.init]）
 */
@Composable
fun AutoTheme(
    appSettings: AppSettings? = null,
    uiMode: UiMode = LocalUiMode.current,
    content: @Composable () -> Unit
) {
    val settings = appSettings ?: ThemeSettings.getAppSettings()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = settings.colorMode.isDark || (settings.colorMode.isSystem && systemDark)
    val fixedPalette = !settings.colorMode.isMonet
    val extraColors = remember(darkTheme, fixedPalette) {
        if (fixedPalette) DesignPalette.extraColors(darkTheme) else appExtraColors(darkTheme)
    }

    // 全局缩放：把设备 density 按用户设置的百分比放缩，影响所有子组件的 dp/sp。
    // 修改 LocalDensity 后整棵子树自动按新密度重新测量。
    val scaledDensity = scaledDisplayDensity(settings.displayPercentage / 100f)

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalColorMode provides settings.colorMode,
        LocalAppExtraColors provides extraColors
    ) {
        when (uiMode) {
            UiMode.Miuix -> MiuixWrapped(settings, darkTheme) {
                MaterialBlock(settings, darkTheme, content)
            }
            UiMode.Material -> MaterialBlock(settings, darkTheme, content)
        }
    }
}

/**
 * Material 主题块：解析 ColorScheme + 同步状态栏 + 应用 [MaterialTheme]。
 * Miuix 与 Material 分支共享此实现。
 */
/** 全局共享的 Shapes 实例：避免每次 [MaterialBlock] 重组新建对象，导致下游形状无法跳过重组 */
private val AppShapesInstance: Shapes = appShapes()

@Composable
private fun MaterialBlock(
    appSettings: AppSettings,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val fixedPalette = !appSettings.colorMode.isMonet
    // AMOLED 纯黑：深色 + DARK_AMOLED 模式下 background/surface 一律压成纯黑
    val amoledBlack = darkTheme && appSettings.colorMode.isAmoled
    val colorScheme = remember(appSettings.keyColor, darkTheme, fixedPalette, amoledBlack) {
        val scheme = if (fixedPalette) DesignPalette.materialScheme(darkTheme)
        else resolveColorScheme(context, appSettings.keyColor, darkTheme)
        if (amoledBlack) scheme.copy(background = Color.Black, surface = Color.Black) else scheme
    }
    val tokens = remember(colorScheme, darkTheme, fixedPalette) {
        DesignTokens(
            colors = if (fixedPalette) DesignPalette.of(darkTheme)
            else DesignPalette.fromScheme(colorScheme, darkTheme),
            fixedPalette = fixedPalette,
        )
    }

    LaunchedEffect(darkTheme) { applyStatusBarStyle(context, darkTheme) }

    CompositionLocalProvider(LocalDesignTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppShapesInstance,
            typography = AppTypography,
            content = content
        )
    }
}

/**
 * Miuix 主题包装层，仅负责套一层 [MiuixTheme]，由内部 [MaterialBlock] 提供 Material API。
 *
 * Miuix 的 [ColorSchemeMode.System]/[Light]/[Dark] 使用 Miuix 内置默认调色板（米家风格），
 * 完全忽略 keyColor；只有 [ColorSchemeMode.MonetSystem]/[MonetLight]/[MonetDark] 会应用
 * keyColor 生成动态色。两套语义都对用户暴露：
 * - 想要 Miuix 原汁原味 → 选 SYSTEM/LIGHT/DARK
 * - 想要跟随系统/自选种子色 → 选 MONET_*
 *
 * 设置页 (UiSettingsScreen) 仅在 `colorMode.isMonet || uiMode == Material` 时显示
 * "动态颜色 / 主题色" 选项，避免在 Miuix 默认模式下显示无效配置。
 */
@Composable
private fun MiuixWrapped(
    appSettings: AppSettings,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorSchemeMode = when (appSettings.colorMode) {
        ColorMode.SYSTEM -> ColorSchemeMode.System
        ColorMode.LIGHT -> ColorSchemeMode.Light
        ColorMode.DARK -> ColorSchemeMode.Dark
        ColorMode.MONET_SYSTEM -> ColorSchemeMode.MonetSystem
        ColorMode.MONET_LIGHT -> ColorSchemeMode.MonetLight
        ColorMode.MONET_DARK, ColorMode.DARK_AMOLED -> ColorSchemeMode.MonetDark
    }

    val controller = remember(colorSchemeMode, darkTheme, appSettings.keyColor) {
        if (!appSettings.colorMode.isMonet) {
            // 非 Monet：使用设计稿固定调色板（单一强调色）
            MiuixThemeController(
                colorSchemeMode = colorSchemeMode,
                lightColors = DesignPalette.miuixColors(false),
                darkColors = DesignPalette.miuixColors(true),
                isDark = darkTheme
            )
        } else {
            MiuixThemeController(
                colorSchemeMode = colorSchemeMode,
                keyColor = if (appSettings.keyColor == 0) null else Color(appSettings.keyColor),
                isDark = darkTheme
            )
        }
    }

    // MiuixTheme 不设置 LocalContentColor（库默认 Color.Black），未显式传色的 Text/Icon 在深色下会发黑。
    val rawColors = controller.currentColors()
    // AMOLED 纯黑：深色 + DARK_AMOLED 模式下 background/surface 一律压成纯黑。
    // LocalColors 在 Miuix 内部是 internal，只能在外面解析完颜色后用 colors 重载注入。
    val miuixColors = remember(rawColors, darkTheme, appSettings.colorMode) {
        if (darkTheme && appSettings.colorMode.isAmoled) {
            rawColors.copy(background = Color.Black, surface = Color.Black)
        } else rawColors
    }
    MiuixTheme(colors = miuixColors) {
        CompositionLocalProvider(MiuixLocalContentColor provides MiuixTheme.colorScheme.onSurface) {
            content()
        }
    }
}

/**
 * 非 Compose 场景读取当前配色（与 [AutoTheme] 一致：用户主题色 / 系统动态色 + 深浅模式）。
 * 例如向 WebView 注入 CSS 变量。需先调用 [ThemeSettings.init]。
 */
fun currentColorScheme(context: Context): ColorScheme =
    if (!ColorMode.fromValue(ThemeSettings.colorMode).isMonet)
        DesignPalette.materialScheme(ThemeSettings.shouldUseDarkTheme(context))
    else resolveColorScheme(context, ThemeSettings.keyColor, ThemeSettings.shouldUseDarkTheme(context))

/** 解析 ColorScheme：keyColor==0 走系统动态色（API 31+），否则用种子色生成。 */
private fun resolveColorScheme(
    context: Context,
    keyColor: Int,
    darkTheme: Boolean
): ColorScheme {
    val useDynamic = keyColor == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    return when {
        useDynamic && darkTheme -> dynamicDarkColorScheme(context)
        useDynamic -> dynamicLightColorScheme(context)
        else -> colorSchemeFromSeed(keyColor, darkTheme)
    }
}

/** 同步状态栏与导航栏图标深浅，仅当 context 是 Activity 时生效。 */
private fun applyStatusBarStyle(context: Context, darkTheme: Boolean) {
    val window = (context as? Activity)?.window ?: return
    WindowInsetsControllerCompat(window, window.decorView).apply {
        isAppearanceLightStatusBars = !darkTheme
        isAppearanceLightNavigationBars = !darkTheme
    }
}

/** Compose 侧扩展色访问器，用法：`AutoThemeTokens.extraColors.error.text` */
@Stable
object AutoThemeTokens {
    val extraColors: AppExtraColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppExtraColors.current
}
