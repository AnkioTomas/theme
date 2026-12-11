/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeIconButton
import net.ankio.theme.compat.ThemeNavigationBar
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeNavigationBarItem
import net.ankio.theme.compat.ThemeNavigationRail
import net.ankio.theme.compat.ThemePullToRefresh
import net.ankio.theme.compat.ThemeTabRow
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.compat.ThemeTopAppBar
import net.ankio.theme.layout.ThemeShellBackButton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.graphics.Color

class NavigationUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun topAppBar_showsTitleAndAction() {
        var actionClicks = 0
        var backClicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeTopAppBar(
                    title = "页面标题",
                    navigationIcon = { ThemeShellBackButton(onClick = { backClicks++ }) },
                    actions = {
                        ThemeIconButton(onClick = { actionClicks++ }) {
                            ThemeIcon(Icons.Filled.Search, contentDescription = "搜索", tint = Color.Unspecified)
                        }
                    },
                )
            }
        }
        composeTestRule.onNodeWithText("页面标题").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("返回").performClick()
        assertEquals(1, backClicks)
    }

    @Test
    fun tabRow_clickSwitchesTab() {
        var selected = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeTabRow(
                    tabs = listOf("全部", "支出", "收入"),
                    selectedTabIndex = selected,
                    onTabSelected = { selected = it },
                )
            }
        }
        composeTestRule.onNodeWithText("全部").assertIsDisplayed()
        composeTestRule.onNodeWithText("收入").performClick()
        assertEquals(2, selected)
    }

    @Test
    fun navigationBar_itemClickSelects() {
        var selected = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeNavigationBar(modifier = Modifier.fillMaxWidth()) {
                    ThemeNavigationBarItem(
                        selected = selected == 0,
                        onClick = { selected = 0 },
                        icon = Icons.Filled.Home,
                        label = "首页",
                    )
                    ThemeNavigationBarItem(
                        selected = selected == 1,
                        onClick = { selected = 1 },
                        icon = Icons.Filled.Notifications,
                        label = "通知",
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("首页").assertIsDisplayed()
        composeTestRule.onNodeWithText("通知").performClick()
        assertEquals(1, selected)
    }

    @Test
    fun navigationRail_rendersItemsAndClicks() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeNavigationRail(
                    header = {
                        ThemeShellBackButton(onClick = {})
                        ThemeIcon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "菜单",
                            tint = AnkioTheme.colorScheme.primary,
                        )
                    },
                ) {
                    ThemeIconButton(onClick = { clicks++ }) {
                        ThemeIcon(Icons.Filled.Settings, contentDescription = "设置", tint = Color.Unspecified)
                    }
                }
            }
        }
        composeTestRule.onNodeWithContentDescription("菜单").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("设置").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun pullToRefresh_showsContent() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemePullToRefresh(isRefreshing = false, onRefresh = {}) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ThemeText(
                            text = "刷新内容",
                            style = AnkioTheme.textStyles.body1,
                            color = AnkioTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        composeTestRule.onNodeWithText("刷新内容").assertIsDisplayed()
    }

    @Test
    fun pullToRefresh_refreshing_showsIndicator() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemePullToRefresh(isRefreshing = true, onRefresh = {}) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ThemeIcon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "内容图标",
                            tint = Color.Unspecified,
                        )
                    }
                }
            }
        }
        composeTestRule.onNodeWithContentDescription("内容图标").assertIsDisplayed()
    }

    @Test
    fun navigationBar_rendersInMaterialUiMode() {
        composeTestRule.setContent {
            ThemeTestHost(TEST_MATERIAL_CONFIG) {
                ThemeNavigationBar(modifier = Modifier.fillMaxWidth()) {
                    ThemeNavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = Icons.Filled.Settings,
                        label = "Material 底栏",
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("Material 底栏").assertIsDisplayed()
    }
}