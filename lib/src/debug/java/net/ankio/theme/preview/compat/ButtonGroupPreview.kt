/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 *
 * Debug-only preview mirror. Not packaged in release.
 */

package net.ankio.theme.preview.compat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameter
import net.ankio.theme.AnkioTheme
import net.ankio.theme.PreviewAll
import net.ankio.theme.ThemePreviewConfig
import net.ankio.theme.ThemePreviewParameterProvider
import net.ankio.theme.compat.ButtonGroupPosition
import net.ankio.theme.compat.ThemeButtonGroup
import net.ankio.theme.compat.ThemeButtonLabel
import net.ankio.theme.compat.ThemeButtonStyle
import net.ankio.theme.compat.ThemeGroupButton
import net.ankio.theme.compat.ThemeGroupCustomButton
import net.ankio.theme.preview.PreviewHost

@PreviewAll
@Composable
private fun ThemeButtonGroupPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) config: ThemePreviewConfig,
) {
    PreviewHost(config) {
        ThemeButtonGroup(modifier = Modifier.fillMaxWidth()) {
            ThemeGroupButton(
                onClick = {},
                text = "左",
                modifier = Modifier.weight(1f),
                position = ButtonGroupPosition.Start,
                style = ThemeButtonStyle.Secondary,
            )
            ThemeGroupButton(
                onClick = {},
                text = "右",
                modifier = Modifier.weight(1f),
                position = ButtonGroupPosition.End,
                style = ThemeButtonStyle.Primary,
            )
        }
    }
}

@PreviewAll
@Composable
private fun ThemeGroupCustomButtonPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) config: ThemePreviewConfig,
) {
    PreviewHost(config) {
        ThemeButtonGroup(modifier = Modifier.fillMaxWidth()) {
            ThemeGroupCustomButton(
                onClick = {},
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White,
                modifier = Modifier.weight(1f),
                position = ButtonGroupPosition.Start,
            ) {
                ThemeButtonLabel("自定义")
            }
            ThemeGroupCustomButton(
                onClick = {},
                containerColor = AnkioTheme.colorScheme.tertiaryContainer,
                contentColor = AnkioTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
                position = ButtonGroupPosition.End,
            ) {
                ThemeButtonLabel("取消")
            }
        }
    }
}
