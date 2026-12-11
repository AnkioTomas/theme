/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeIconButton
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.layout.ThemeAppShell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.graphics.Color

class LayoutUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appShell_rendersTitleContentAndActions() {
        var actionClicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeAppShell(
                    title = "壳层标题",
                    actions = {
                        ThemeIconButton(onClick = { actionClicks++ }) {
                            ThemeIcon(Icons.Filled.ArrowBack, contentDescription = null, tint = Color.Unspecified)
                        }
                    },
                ) { _ ->
                    ThemeText(
                        text = "壳层内容",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onAllNodesWithText("壳层标题")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("壳层内容").assertIsDisplayed()
    }

    @Test
    fun appShell_bottomBar_showsWhenEnabled() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeAppShell(
                    title = "带底栏",
                    showBottomBar = true,
                    bottomBar = {
                        ThemeText(
                            text = "底部栏内容",
                            style = AnkioTheme.textStyles.body2,
                            color = AnkioTheme.colorScheme.onSurface,
                        )
                    },
                ) { _ ->
                    ThemeText(
                        text = "正文",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("底部栏内容").assertIsDisplayed()
        composeTestRule.onNodeWithText("正文").assertIsDisplayed()
    }

    @Test
    fun appShell_bottomBar_hiddenByDefault() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeAppShell(title = "无底栏") { _ ->
                    ThemeText(
                        text = "正文",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("正文").assertIsDisplayed()
        composeTestRule.onNodeWithText("底部栏内容").assertDoesNotExist()
    }

    @Test
    fun shellBackButton_clicks() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                net.ankio.theme.layout.ThemeShellBackButton(onClick = { clicks++ })
            }
        }
        composeTestRule.onNodeWithContentDescription("返回").assertIsDisplayed().performClick()
        assertEquals(1, clicks)
    }
}