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

package net.ankio.theme.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.ankio.theme.AnkioTheme
import net.ankio.theme.ColorMode
import net.ankio.theme.R
import net.ankio.theme.ThemeSettings
import net.ankio.theme.themeKeyOptions

/**
 * UI 设置数据，用于 [UiSettingsScreen] 的选项展示。
 * 各 entries 默认 `emptyList()`，表示由 lib 自动提供本地化文案与全部枚举项；
 * 调用方仅在需要裁剪选项或自定义文案时才传入。
 */
data class UiSettingsOptions(
    val uiModeEntries: List<Pair<String, String>> = emptyList(),
    val colorModeEntries: List<Pair<Int, String>> = emptyList(),
    val themeColorEntries: List<Pair<String, String>> = emptyList(),
    /** 是否展示「显示比例」滑条，false 时整个显示分组仅剩 AMOLED 纯黑开关 */
    val showDisplayScale: Boolean = true,
)

/**
 * 独立的 UI 设置组件（sukiSU Ultra 风格分组）。
 *
 * - **外观**：UI 引擎、颜色模式、动态颜色开关、主题色选择（仅 Monet 模式显示）
 * - **显示**：显示比例滑条 + AMOLED 纯黑开关
 *
 * AMOLED 开关与颜色模式共享同一份配置：开关打开即等价于选择
 * `ColorMode.DARK_AMOLED`（深色 + 纯黑背景），反向同理回落到普通深色。
 *
 * 需在 [ThemeSettings.init] 后使用，配置由 theme 库直接管理。
 * 供外层已提供滚动的页面嵌入使用。
 * @param onThemeChanged 主题变更后回调，如 setDefaultNightMode + activity.recreate()
 */
@Composable
fun UiSettingsScreen(
    options: UiSettingsOptions = UiSettingsOptions(),
    modifier: Modifier = Modifier,
    onThemeChanged: () -> Unit = {},
) {
    var uiMode by remember { mutableStateOf(ThemeSettings.uiMode) }
    var colorMode by remember { mutableIntStateOf(ThemeSettings.colorMode) }
    var followSystemAccent by remember { mutableStateOf(ThemeSettings.followSystemAccent) }
    var themeColor by remember { mutableStateOf(ThemeSettings.themeColor) }
    var displayPercentage by remember { mutableStateOf(ThemeSettings.displayPercentage) }

    val uiModeEntries = options.uiModeEntries.takeIf { it.isNotEmpty() } ?: defaultUiModeEntries()
    val colorModeEntries = options.colorModeEntries.takeIf { it.isNotEmpty() } ?: defaultColorModeEntries()

    // 「主题色」分组仅在颜色源真正参与渲染时显示：
    // - Material UI 引擎：始终用 keyColor（动态色或种子色），始终显示
    // - Miuix UI 引擎：仅 colorMode 是 Monet* 时使用 keyColor，其它模式（默认调色板）下隐藏，
    //   避免向用户暴露「选了不生效」的设置项
    // 非 Monet 模式两套引擎都使用设计稿固定调色板，主题色仅在 Monet 下生效
    val showThemeColorSection = ColorMode.fromValue(colorMode).isMonet

    // AMOLED 开关与 ColorMode.DARK_AMOLED 共享单一数据源（ThemeSettings.colorMode）
    val amoledBlack = colorMode == ColorMode.DARK_AMOLED.value

    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        SectionHeader(text = stringResource(R.string.theme_section_appearance))
        UiModeSelector(
            value = uiMode,
            onValueChange = {
                uiMode = it
                ThemeSettings.uiMode = it
                onThemeChanged()
            },
            entries = uiModeEntries,
            position = SettingCardPosition.First,
        )
        ColorModeSelector(
            value = colorMode,
            onValueChange = {
                colorMode = it
                ThemeSettings.colorMode = it
                onThemeChanged()
            },
            entries = colorModeEntries,
            // 「主题色」开关始终紧随其后，故 ColorMode 固定为 Middle
            position = SettingCardPosition.Middle,
        )
        FollowSystemAccentSwitch(
            checked = followSystemAccent,
            onCheckedChange = {
                followSystemAccent = it
                ThemeSettings.followSystemAccent = it
                onThemeChanged()
            },
            position = if (showThemeColorSection) SettingCardPosition.Middle else SettingCardPosition.Last,
        )
        // 仅当颜色源真正参与渲染时才暴露主题色选择（见 showThemeColorSection 注释）
        if (showThemeColorSection) {
            ThemeColorSelector(
                value = themeColor,
                onValueChange = {
                    themeColor = it
                    ThemeSettings.themeColor = it
                    followSystemAccent = false
                    onThemeChanged()
                },
                entries = options.themeColorEntries,
                themeKeyOptions = themeKeyOptions,
                onThemeChanged = onThemeChanged,
                position = SettingCardPosition.Last,
            )
        }

        SectionHeader(text = stringResource(R.string.theme_section_display))
        if (options.showDisplayScale) {
            // 拖动中只改本地 state；松手再写 SP 并 recreate，避免每帧持久化
            ThemeSettingSlider(
                title = stringResource(R.string.theme_display_percentage),
                summary = stringResource(R.string.theme_display_percentage_summary),
                value = displayPercentage.toFloat(),
                onValueChange = { displayPercentage = ThemeSettings.snapDisplayPercentage(it) },
                onValueChangeFinished = {
                    ThemeSettings.displayPercentage = displayPercentage
                    onThemeChanged()
                },
                valueRange = ThemeSettings.displayPercentageValueRange,
                steps = ThemeSettings.displayPercentageSliderSteps,
                valueLabel = "$displayPercentage%",
                startAction = {
                    Icon(
                        imageVector = Icons.Filled.Percent,
                        contentDescription = null,
                        tint = AnkioTheme.colorScheme.primary,
                    )
                },
                position = if (!amoledBlack) SettingCardPosition.First else SettingCardPosition.Single,
            )
        }
        ThemeSettingSwitch(
            title = stringResource(R.string.theme_amoled_black),
            summary = stringResource(R.string.theme_amoled_black_summary),
            checked = amoledBlack,
            onCheckedChange = { enabled ->
                val target = if (enabled) ColorMode.DARK_AMOLED.value else ColorMode.DARK.value
                colorMode = target
                ThemeSettings.colorMode = target
                onThemeChanged()
            },
            startAction = {
                Icon(
                    imageVector = Icons.Filled.BrightnessLow,
                    contentDescription = null,
                    tint = AnkioTheme.colorScheme.primary,
                )
            },
            position = if (options.showDisplayScale) SettingCardPosition.Last else SettingCardPosition.Single,
        )

        Spacer(Modifier.height(4.dp))
    }
}

/** 默认 UI 引擎选项（Miuix / Material），文案走 lib 多语言资源 */
@Composable
private fun defaultUiModeEntries(): List<Pair<String, String>> = listOf(
    "miuix" to stringResource(R.string.theme_ui_mode_miuix),
    "material" to stringResource(R.string.theme_ui_mode_material),
)

/** 默认颜色模式选项（7 项 ColorMode），文案走 lib 多语言资源 */
@Composable
private fun defaultColorModeEntries(): List<Pair<Int, String>> = listOf(
    ColorMode.SYSTEM.value to stringResource(R.string.theme_color_mode_system),
    ColorMode.LIGHT.value to stringResource(R.string.theme_color_mode_light),
    ColorMode.DARK.value to stringResource(R.string.theme_color_mode_dark),
    ColorMode.MONET_SYSTEM.value to stringResource(R.string.theme_color_mode_monet_system),
    ColorMode.MONET_LIGHT.value to stringResource(R.string.theme_color_mode_monet_light),
    ColorMode.MONET_DARK.value to stringResource(R.string.theme_color_mode_monet_dark),
    ColorMode.DARK_AMOLED.value to stringResource(R.string.theme_color_mode_dark_amoled),
)
