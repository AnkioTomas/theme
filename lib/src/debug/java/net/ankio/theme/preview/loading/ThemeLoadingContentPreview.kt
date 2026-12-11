/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 *
 * Debug-only preview mirror. Not packaged in release.
 */

package net.ankio.theme.preview.loading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import net.ankio.theme.PreviewAll
import net.ankio.theme.ThemePreviewConfig
import net.ankio.theme.ThemePreviewParameterProvider
import net.ankio.theme.loading.ThemeLoadingContent
import net.ankio.theme.preview.PreviewHost

@PreviewAll
@Composable
private fun ThemeLoadingContentPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) config: ThemePreviewConfig,
) {
    PreviewHost(config, contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            ThemeLoadingContent("加载中…")
            ThemeLoadingContent(null)
        }
    }
}