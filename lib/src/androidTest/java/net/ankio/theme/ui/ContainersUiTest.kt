/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeCard
import net.ankio.theme.compat.ThemeFloatingToolbar
import net.ankio.theme.compat.ThemeHorizontalDivider
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeIconButton
import net.ankio.theme.compat.ThemeSmallTitle
import net.ankio.theme.compat.ThemeSurface
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.compat.ThemeVerticalDivider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.graphics.Color

class ContainersUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun card_rendersContent() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeCard {
                    ThemeText("卡片内容", AnkioTheme.textStyles.body1, AnkioTheme.colorScheme.onSurface)
                }
            }
        }
        composeTestRule.onNodeWithText("卡片内容").assertIsDisplayed()
    }

    @Test
    fun surface_rendersContent() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSurface {
                    ThemeText("Surface 内容", AnkioTheme.textStyles.body1, AnkioTheme.colorScheme.onSurface)
                }
            }
        }
        composeTestRule.onNodeWithText("Surface 内容").assertIsDisplayed()
    }

    @Test
    fun dividers_render() {
        composeTestRule.setContent {
            ThemeTestHost {
                Column {
                    ThemeHorizontalDivider()
                    ThemeText("分隔线上方", AnkioTheme.textStyles.body2, AnkioTheme.colorScheme.onSurface)
                    ThemeHorizontalDivider()
                }
            }
        }
        composeTestRule.onNodeWithText("分隔线上方").assertIsDisplayed()
    }

    @Test
    fun verticalDivider_renders() {
        composeTestRule.setContent {
            ThemeTestHost {
                androidx.compose.foundation.layout.Row {
                    ThemeText("左", AnkioTheme.textStyles.body2, AnkioTheme.colorScheme.onSurface)
                    ThemeVerticalDivider()
                    ThemeText("右", AnkioTheme.textStyles.body2, AnkioTheme.colorScheme.onSurface)
                }
            }
        }
        composeTestRule.onNodeWithText("左").assertIsDisplayed()
        composeTestRule.onNodeWithText("右").assertIsDisplayed()
    }

    @Test
    fun floatingToolbar_rendersContentAndClicks() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeFloatingToolbar {
                    ThemeIconButton(onClick = { clicks++ }) {
                        ThemeIcon(Icons.Filled.Settings, contentDescription = "设置", tint = Color.Unspecified)
                    }
                }
            }
        }
        composeTestRule.onNodeWithContentDescription("设置").assertIsDisplayed().performClick()
        assertEquals(1, clicks)
    }
}