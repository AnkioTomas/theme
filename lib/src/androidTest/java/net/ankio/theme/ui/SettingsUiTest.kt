/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.theme.R
import net.ankio.theme.compat.ThemeIcon
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.settings.SettingCard
import net.ankio.theme.settings.ThemeSectionHeader
import net.ankio.theme.settings.ThemeSettingClick
import net.ankio.theme.settings.ThemeSettingDropdown
import net.ankio.theme.settings.ThemeSettingSlider
import net.ankio.theme.settings.ThemeSettingSwitch
import net.ankio.theme.settings.ThemeSettingTextField
import net.ankio.theme.settings.UiSettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.graphics.Color

@RunWith(AndroidJUnit4::class)
class SettingsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun string(resId: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(resId)

    @Test
    fun settingCard_clicksTitle() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                SettingCard(
                    icon = { ThemeIcon(Icons.Filled.Info, contentDescription = null, tint = Color.Unspecified) },
                    title = "关于",
                    subtitle = "版本信息",
                    onClick = { clicks++ },
                )
            }
        }
        composeTestRule.onNodeWithText("关于").assertIsDisplayed()
        composeTestRule.onNodeWithText("关于").performTouchInput { down(0, center); up() }
        assertEquals(1, clicks)
    }

    @Test
    fun settingClick_widget_rendersAndClicks() {
        var clicks = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSettingClick(
                    title = "缓存清理",
                    onClick = { clicks++ },
                    startAction = { ThemeIcon(Icons.Filled.Info, contentDescription = null, tint = Color.Unspecified) },
                    summary = "清理临时文件",
                )
            }
        }
        composeTestRule.onNodeWithText("缓存清理").assertIsDisplayed().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun settingSwitch_widget_togglesViaRowClick() {
        var checked = false
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSettingSwitch(
                    title = "跟随系统",
                    checked = checked,
                    onCheckedChange = { checked = it },
                    startAction = { ThemeIcon(Icons.Filled.Info, contentDescription = null, tint = Color.Unspecified) },
                )
            }
        }
        composeTestRule.onNodeWithText("跟随系统").assertIsDisplayed()
        composeTestRule.onNodeWithText("跟随系统").performTouchInput { down(0, center); up() }
        assertEquals(true, checked)
    }

    @Test
    fun settingSlider_widget_rendersValueLabel() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSettingSlider(
                    title = "显示比例",
                    value = 100f,
                    onValueChange = {},
                    startAction = { ThemeIcon(Icons.Filled.ColorLens, contentDescription = null, tint = Color.Unspecified) },
                    valueLabel = "100%",
                    valueRange = 85f..130f,
                )
            }
        }
        composeTestRule.onNodeWithText("显示比例").assertIsDisplayed()
        composeTestRule.onNodeWithText("100%").assertIsDisplayed()
    }

    @Test
    fun settingTextField_widget_editsValue() {
        composeTestRule.setContent {
            ThemeTestHost {
                var value by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                ThemeSettingTextField(
                    value = value,
                    onValueChange = { value = it },
                    title = "记账账户",
                    startAction = { ThemeIcon(Icons.Filled.TextFields, contentDescription = null, tint = Color.Unspecified) },
                    placeholder = "输入账户名",
                )
                ThemeText(
                    text = "value=$value",
                    style = net.ankio.theme.AnkioTheme.textStyles.body2,
                    color = net.ankio.theme.AnkioTheme.colorScheme.onSurface,
                )
            }
        }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("招商银行")
        composeTestRule.onNodeWithText("value=招商银行").assertIsDisplayed()
    }

    @Test
    fun settingDropdown_widget_opensAndSelects() {
        var index = 0
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSettingDropdown(
                    items = listOf("跟随系统", "浅色", "深色"),
                    selectedIndex = index,
                    onSelectedIndexChange = { index = it },
                    title = "外观模式",
                    startAction = { ThemeIcon(Icons.Filled.ColorLens, contentDescription = null, tint = Color.Unspecified) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        composeTestRule.onNodeWithText("外观模式").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("深色").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, index)
    }

    @Test
    fun sectionHeader_renders() {
        composeTestRule.setContent {
            ThemeTestHost { ThemeSectionHeader(text = "分区标题") }
        }
        composeTestRule.onNodeWithText("分区标题").assertIsDisplayed()
    }

    @Test
    fun uiSettingsScreen_rendersSections() {
        composeTestRule.setContent {
            ThemeTestHost { UiSettingsScreen() }
        }
        composeTestRule.onNodeWithText(string(R.string.theme_section_appearance)).assertExists()
        composeTestRule.onNodeWithText(string(R.string.theme_section_display)).assertExists()
        composeTestRule.onNodeWithText(string(R.string.theme_display_percentage)).assertExists()
    }
}
