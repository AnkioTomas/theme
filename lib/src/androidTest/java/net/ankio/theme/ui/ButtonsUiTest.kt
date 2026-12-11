/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import net.ankio.theme.compat.ButtonGroupPosition
import net.ankio.theme.compat.ThemeButtonGroup
import net.ankio.theme.compat.ThemeButtonLabel
import net.ankio.theme.compat.ThemeButtonStyle
import net.ankio.theme.compat.ThemeCustomButton
import net.ankio.theme.compat.ThemeFloatingActionButton
import net.ankio.theme.compat.ThemeGroupButton
import net.ankio.theme.compat.ThemeGroupCustomButton
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeIconButton
import net.ankio.theme.compat.ThemePrimaryButton
import net.ankio.theme.compat.ThemeSecondaryButton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.AnkioTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class ButtonsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun primaryButtonClick_invokesCallback() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost { ThemePrimaryButton(onClick = { clicks++ }, text = "确定") }
        }
        composeTestRule.onNodeWithText("确定").assertIsDisplayed().assertIsEnabled()
        composeTestRule.onNodeWithText("确定").performClick()
        composeTestRule.onNodeWithText("确定").performClick()
        assertEquals(2, clicks)
    }

    @Test
    fun primaryButton_disabled_notClickable() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost { ThemePrimaryButton(onClick = { clicks++ }, text = "禁用", enabled = false) }
        }
        composeTestRule.onNodeWithText("禁用").assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithText("禁用").performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun secondaryButtonClick_invokesCallback() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost { ThemeSecondaryButton(onClick = { clicks++ }, text = "取消") }
        }
        composeTestRule.onNodeWithText("取消").assertIsDisplayed().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun customButton_rendersCustomColorsAndClicks() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeCustomButton(
                    onClick = { clicks++ },
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White,
                ) {
                    ThemeButtonLabel("自定义")
                }
            }
        }
        composeTestRule.onNodeWithText("自定义").assertIsDisplayed().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun iconButton_andFab_click() {
        composeTestRule.setContent {
            ThemeTestHost {
                var iconClicks by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                var fabClicks by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                androidx.compose.foundation.layout.Column {
                ThemeIconButton(onClick = { iconClicks++ }) {
                    ThemeIcon(Icons.Filled.Favorite, contentDescription = "收藏", tint = Color.Unspecified)
                }
                ThemeFloatingActionButton(onClick = { fabClicks++ }) {
                    ThemeIcon(Icons.Filled.Add, contentDescription = "添加", tint = Color.Unspecified)
                }
                }
                ThemeText(
                    text = "icon=$iconClicks fab=$fabClicks",
                    style = AnkioTheme.textStyles.body2,
                    color = AnkioTheme.colorScheme.onSurface,
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("收藏").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("收藏").performTouchInput { down(0, center); up() }
        composeTestRule.onNodeWithText("icon=1 fab=0").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("添加").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("添加").performTouchInput { down(0, center); up() }
        composeTestRule.onNodeWithText("icon=1 fab=1").assertIsDisplayed()
    }

    @Test
    fun buttonGroup_rendersGroupAndCustomButtonsAndClicks() {
        var leftClicks = 0
        var customClicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeButtonGroup {
                    ThemeGroupButton(
                        onClick = { leftClicks++ },
                        text = "左",
                        position = ButtonGroupPosition.Start,
                        style = ThemeButtonStyle.Secondary,
                    )
                    ThemeGroupCustomButton(
                        onClick = { customClicks++ },
                        containerColor = Color(0xFF2E7D32),
                        contentColor = Color.White,
                        position = ButtonGroupPosition.End,
                    ) {
                        ThemeButtonLabel("自定义")
                    }
                }
            }
        }
        composeTestRule.onNodeWithText("左").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("自定义").assertIsDisplayed().performClick()
        assertEquals(1, leftClicks)
        assertEquals(1, customClicks)
    }

    @Test
    fun materialUiMode_rendersButtons() {
        composeTestRule.setContent {
            ThemeTestHost(TEST_MATERIAL_CONFIG) {
                ThemePrimaryButton(onClick = {}, text = "Material 主按钮")
                ThemeSecondaryButton(onClick = {}, text = "Material 次按钮")
                ThemeIconButton(onClick = {}) { ThemeIcon(Icons.Filled.Send, contentDescription = "发送", tint = Color.Unspecified) }
            }
        }
        composeTestRule.onNodeWithText("Material 主按钮").assertIsDisplayed()
        composeTestRule.onNodeWithText("Material 次按钮").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("发送").assertIsDisplayed()
    }
}