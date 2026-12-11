/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 */

package net.ankio.theme.demo.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemePrimaryButton
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.demo.ui.Caption
import net.ankio.theme.demo.ui.ComponentSample
import net.ankio.theme.demo.ui.SectionCard
import net.ankio.theme.loading.ThemeLoadingContent
import net.ankio.theme.loading.ThemeLoadingDialog

/** 加载卡片与居中加载框 */
@Composable
fun LoadingSection() {
    val context = LocalContext.current

    SectionCard(title = "加载 / ThemeLoadingContent") {
        Caption("ThemeLoadingContent(text) · 进度圈 + 说明文字")
        ThemeLoadingContent("加载中…")

        Caption("ThemeLoadingContent(null) · 仅进度圈")
        ThemeLoadingContent(null)

        ComponentSample(
            name = "ThemeLoadingDialog · 不可取消居中加载框",
            api = "ThemeLoadingDialog(context).show(text) / setText / close",
            description = "遮罩变暗，须主线程调用；用「关闭加载框」按钮关闭。",
        ) {
            var dialog by remember { mutableStateOf<ThemeLoadingDialog?>(null) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ThemePrimaryButton(
                    onClick = {
                        val d = ThemeLoadingDialog(context)
                        dialog = d
                        d.show("加载中…")
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    ThemeText(
                        text = "显示加载框",
                        style = AnkioTheme.textStyles.button,
                        color = AnkioTheme.colorScheme.onPrimary,
                    )
                }
                ThemePrimaryButton(
                    onClick = { dialog?.close() },
                    modifier = Modifier.weight(1f),
                ) {
                    ThemeText(
                        text = "关闭加载框",
                        style = AnkioTheme.textStyles.button,
                        color = AnkioTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}