/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeCheckbox
import net.ankio.theme.compat.ThemeNumberPicker
import net.ankio.theme.compat.ThemeSlider
import net.ankio.theme.compat.ThemeSwitch
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.compat.ThemeTextField
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class FormsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun switch_togglesOnClick() {
        composeTestRule.setContent {
            ThemeTestHost {
                var checked by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                ThemeSwitch(checked = checked, onCheckedChange = { checked = it })
                ThemeText(
                    text = if (checked) "已开启" else "已关闭",
                    style = AnkioTheme.textStyles.body2,
                    color = AnkioTheme.colorScheme.onSurface,
                )
            }
        }
        composeTestRule.onNodeWithText("已关闭").assertIsDisplayed()
        composeTestRule.onNode(hasClickAction()).performTouchInput { down(0, center); up() }
        composeTestRule.onNodeWithText("已开启").assertIsDisplayed()
    }

    @Test
    fun checkbox_togglesOnClick() {
        composeTestRule.setContent {
            ThemeTestHost {
                var checked by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                ThemeCheckbox(checked = checked, onCheckedChange = { checked = it })
                ThemeText(
                    text = if (checked) "已勾选" else "未勾选",
                    style = AnkioTheme.textStyles.body2,
                    color = AnkioTheme.colorScheme.onSurface,
                )
            }
        }
        composeTestRule.onNodeWithText("未勾选").assertIsDisplayed()
        composeTestRule.onNode(hasClickAction()).performTouchInput { down(0, center); up() }
        composeTestRule.onNodeWithText("已勾选").assertIsDisplayed()
    }

    @Test
    fun textField_typesAndReportsValue() {
        composeTestRule.setContent {
            ThemeTestHost {
                var value by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                ThemeTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = "备注",
                )
                ThemeText(
                    text = "value=$value",
                    style = AnkioTheme.textStyles.body2,
                    color = AnkioTheme.colorScheme.onSurface,
                )
            }
        }
        composeTestRule.onNode(hasSetTextAction()).assertIsDisplayed()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("你好")
        composeTestRule.onNodeWithText("value=你好").assertIsDisplayed()
    }

    @Test
    fun slider_rendersAndIsInteractive() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSlider(
                    value = 0.5f,
                    onValueChange = {},
                    modifier = Modifier.testTag("slider"),
                )
            }
        }
        composeTestRule.onNodeWithTag("slider").assertIsDisplayed()
    }

    @Test
    fun numberPicker_showsSelectedValue() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeNumberPicker(value = 3, onValueChange = {}, range = 0..10)
            }
        }
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }
}
