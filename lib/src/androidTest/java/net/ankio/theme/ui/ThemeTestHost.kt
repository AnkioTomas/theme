/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.runtime.Composable
import net.ankio.theme.AppSettings
import net.ankio.theme.ColorMode
import net.ankio.theme.PreviewAllThemes
import net.ankio.theme.ThemePreviewConfig
import net.ankio.theme.UiMode
import net.ankio.theme.seedColorFromThemeKey

/** UI 测试统一使用的 Miuix 亮色主题配置。 */
internal val TEST_PREVIEW_CONFIG = ThemePreviewConfig(
    name = "UiTest",
    appSettings = AppSettings(ColorMode.LIGHT, seedColorFromThemeKey("MATERIAL_DEFAULT")),
    darkConfig = false,
    uiMode = UiMode.Miuix,
)

/** Material 暗色 Monet 配置，用于覆盖另一条 UiMode 分支。 */
internal val TEST_MATERIAL_CONFIG = ThemePreviewConfig(
    name = "UiTestMaterial",
    appSettings = AppSettings(ColorMode.MONET_DARK, seedColorFromThemeKey("MATERIAL_RED")),
    darkConfig = true,
    uiMode = UiMode.Material,
)

/** 与预览同构的测试容器：ThemeSettings.init + LocalUiMode + AutoTheme。 */
@Composable
internal fun ThemeTestHost(
    config: ThemePreviewConfig = TEST_PREVIEW_CONFIG,
    content: @Composable () -> Unit,
) {
    PreviewAllThemes(config) { content() }
}