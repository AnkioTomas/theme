/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 */

package net.ankio.theme.demo.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeFloatingNavigationBar
import net.ankio.theme.compat.ThemeFloatingNavigationBarItem
import net.ankio.theme.compat.themeBlur
import net.ankio.theme.demo.ui.ComponentSample
import net.ankio.theme.demo.ui.SectionCard

@Composable
fun FloatingNavAndBlurSection() {
    SectionCard(title = "ThemeFloatingNavigationBar") {
        var selected by remember { mutableIntStateOf(0) }
        val items = listOf(
            "首页" to Icons.Filled.Home,
            "商城" to Icons.Filled.ShoppingCart,
            "收藏" to Icons.Filled.Favorite,
            "设置" to Icons.Filled.Settings,
        )

        ComponentSample(
            name = "悬浮底部导航",
            api = "ThemeFloatingNavigationBar { ThemeFloatingNavigationBarItem(…) }",
            description = "圆角悬浮底栏，支持模糊背景。Material 用 Surface+blur 组合，Miuix 用原生 FloatingNavigationBar。",
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = AnkioTheme.colorScheme.surface,
                    )
                    .height(120.dp),
            ) {
                ThemeFloatingNavigationBar {
                    items.forEachIndexed { index, (label, icon) ->
                        ThemeFloatingNavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = icon,
                            label = label,
                        )
                    }
                }
            }
        }
    }

    SectionCard(title = "Modifier.themeBlur") {
        ComponentSample(
            name = "毛玻璃模糊",
            api = "Modifier.themeBlur(radius = 24.dp)",
            description = "API 31+ GPU 加速 RenderEffect，低版本软件模糊。用于悬浮底栏、弹窗背景。",
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .themeBlur(16.dp)
                    .background(
                        AnkioTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    )
                    .padding(16.dp),
            ) {
                androidx.compose.material3.Text(
                    "模糊背景内容",
                    style = AnkioTheme.textStyles.body2,
                    color = AnkioTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
