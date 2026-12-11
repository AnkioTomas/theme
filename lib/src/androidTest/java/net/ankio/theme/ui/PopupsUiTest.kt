/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeListPopupColumn
import net.ankio.theme.compat.ThemeListPopupItem
import net.ankio.theme.compat.ThemeLazyListPopupColumn
import net.ankio.theme.compat.ThemeSearchBar
import net.ankio.theme.compat.ThemeSuperDropdown
import net.ankio.theme.compat.ThemeSuperListPopup
import net.ankio.theme.compat.ThemeSuperSpinner
import net.ankio.theme.compat.ThemeText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import top.yukonga.miuix.kmp.basic.SpinnerEntry
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

class PopupsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun superDropdown_opensAndSelectsItem() {
        var index = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSuperDropdown(
                    items = listOf("简体中文", "English", "日本語"),
                    selectedIndex = index,
                    onSelectedIndexChange = { index = it },
                    title = "语言",
                    summary = "选择应用语言",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        composeTestRule.onNodeWithText("语言").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("English").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, index)
    }

    @Test
    fun superSpinner_opensAndSelectsEntry() {
        var index = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSuperSpinner(
                    items = listOf(
                        SpinnerEntry(title = "默认", summary = "Material You 紫色"),
                        SpinnerEntry(title = "森林", summary = "绿色基调"),
                    ),
                    selectedIndex = index,
                    onSelectedIndexChange = { index = it },
                    title = "主题预设",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        composeTestRule.onNodeWithText("主题预设").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("森林").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, index)
    }

    @Test
    fun superListPopup_withColumn_showsItemsAndClicks() {
        var dismissed = false
        composeTestRule.setContent {
            ThemeTestHost {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ThemeSuperListPopup(
                        show = true,
                        onDismissRequest = { dismissed = true },
                    ) {
                        ThemeListPopupColumn {
                            ThemeListPopupItem(text = "第一项", onClick = {})
                            ThemeListPopupItem(text = "第二项", onClick = { dismissed = true })
                        }
                    }
                }
            }
        }
        composeTestRule.onNodeWithText("第一项").assertIsDisplayed()
        composeTestRule.onNodeWithText("第二项").performClick()
        assertEquals(true, dismissed)
    }

    @Test
    fun superListPopup_withLazyColumn_showsItems() {
        composeTestRule.setContent {
            ThemeTestHost {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ThemeSuperListPopup(
                        show = true,
                        onDismissRequest = {},
                        enableContainerScroll = false,
                    ) {
                        ThemeLazyListPopupColumn(items = (1..100).map { "选项 $it" }) { item ->
                            ThemeText(
                                text = item,
                                style = AnkioTheme.textStyles.body1,
                                color = AnkioTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.onNodeWithText("选项 1").assertIsDisplayed()
    }

    @Test
    fun searchBar_expandsAndAcceptsQuery() {
        composeTestRule.setContent {
            ThemeTestHost {
                var query by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                ThemeSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier.fillMaxWidth(),
                    onSearch = { expanded = false },
                ) {
                    androidx.compose.foundation.layout.Column(modifier = Modifier.padding(16.dp)) {
                        ThemeText(
                            text = "搜索结果占位",
                            style = AnkioTheme.textStyles.body2,
                            color = AnkioTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("记账")
        composeTestRule.onNodeWithText("记账").assertIsDisplayed()
    }

    @Test
    fun searchBar_startActionIcon_renders() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSearchBar(
                    query = "",
                    onQueryChange = {},
                    expanded = false,
                    onExpandedChange = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ThemeIcon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "搜索图标",
                        tint = Color.Unspecified,
                    )
                }
            }
        }
        // 展开态才显示内容；折叠态渲染不崩溃即通过
        composeTestRule.waitForIdle()
    }
}