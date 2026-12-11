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

package net.ankio.theme.compat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.ankio.theme.AnkioTheme
import net.ankio.theme.LocalUiMode
import net.ankio.theme.UiMode
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar as MiuixFloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem as MiuixFloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDisplayMode

/** [ThemeFloatingNavigationBar] 默认参数。 */
object ThemeFloatingNavigationBarDefaults {
    val CornerRadius: Dp = 28.dp
    val BottomMargin: Dp = 12.dp
    val HorizontalMargin: Dp = 16.dp
    val ItemSpacing: Dp = 8.dp
}

/**
 * 悬浮底部导航栏兼容层。
 *
 * 与 [ThemeNavigationBar] 不同，悬浮导航栏有：
 * - 圆角容器（不贴底、不贴边）
 * - 可选模糊背景
 * - 离底边距与水平边距
 *
 * Material 分支使用 `Surface` + [themeBlur] 组合实现。
 * Miuix 分支使用原生 [MiuixFloatingNavigationBar]。
 *
 * @param modifier 外层布局 Modifier（控制宽高/对齐）。
 * @param containerColor 容器背景色。
 * @param blurRadius 模糊半径，设 `0.dp` 禁用模糊。
 * @param cornerRadius 圆角半径。
 * @param bottomMargin 离底部间距。
 * @param horizontalMargin 水平边距。
 * @param content 导航项，使用 [ThemeFloatingNavigationBarItem]。
 */
@Composable
fun ThemeFloatingNavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = AnkioTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
    blurRadius: Dp = 24.dp,
    cornerRadius: Dp = ThemeFloatingNavigationBarDefaults.CornerRadius,
    bottomMargin: Dp = ThemeFloatingNavigationBarDefaults.BottomMargin,
    horizontalMargin: Dp = ThemeFloatingNavigationBarDefaults.HorizontalMargin,
    content: @Composable () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(
                        start = horizontalMargin,
                        end = horizontalMargin,
                        bottom = bottomMargin,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = containerColor,
                            shape = RoundedCornerShape(cornerRadius),
                        )
                        .then(
                            if (blurRadius > 0.dp) Modifier.themeBlur(blurRadius) else Modifier,
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ThemeFloatingNavigationBarDefaults.ItemSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                        content = { content() },
                    )
                }
            }
        }

        UiMode.Miuix -> MiuixFloatingNavigationBar(
            modifier = modifier,
            color = containerColor,
            cornerRadius = cornerRadius,
            horizontalAlignment = Alignment.CenterHorizontally,
            horizontalOutSidePadding = horizontalMargin,
            shadowElevation = 1.dp,
            showDivider = false,
            defaultWindowInsetsPadding = true,
            mode = FloatingNavigationBarDisplayMode.IconAndText,
            content = content,
        )
    }
}

/**
 * 悬浮底部导航栏的单项。
 *
 * 必须在 [ThemeFloatingNavigationBar] 的 content lambda 内使用。
 *
 * @param selected 是否选中。
 * @param onClick 点击回调。
 * @param icon 图标。
 * @param label 文字标签。
 * @param modifier Item 的 Modifier。
 */
@Composable
fun ThemeFloatingNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> {
            val colors = AnkioTheme.colorScheme
            val tint = if (selected) colors.primary else colors.onSurfaceVariant

            Column(
                modifier = modifier
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                )
                Text(
                    text = label,
                    style = AnkioTheme.textStyles.footnote1,
                    color = tint,
                )
            }
        }

        UiMode.Miuix -> MiuixFloatingNavigationBarItem(
            selected = selected,
            onClick = onClick,
            icon = icon,
            label = label,
            modifier = modifier,
        )
    }
}
