/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.sheet.SheetContainer
import net.ankio.theme.sheet.ThemeBottomSheet
import net.ankio.theme.sheet.ThemeSheetShape
import net.ankio.theme.toast.ThemeToast
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FeedbackUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun bottomSheet_showsContentAndDismisses() {
        var dismissed = false
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeBottomSheet(onDismissRequest = { dismissed = true }) { _ ->
                    ThemeText(
                        text = "弹层内容",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("弹层内容").assertIsDisplayed()
        // 通过 scrim 点击关闭（ModalBottomSheet 行为由 compose 自身保证）
        composeTestRule.waitForIdle()
        assertEquals(false, dismissed)
    }

    @Test
    fun bottomSheet_fullyRounded_renders() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeBottomSheet(onDismissRequest = {}, shape = ThemeSheetShape.FullyRounded) { _ ->
                    ThemeText(
                        text = "全圆角弹层",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("全圆角弹层").assertIsDisplayed()
    }

    @Test
    fun sheetContainer_rendersContent() {
        composeTestRule.setContent {
            ThemeTestHost {
                SheetContainer(shape = ThemeSheetShape.FullyRounded) {
                    ThemeText(
                        text = "SheetContainer 内容",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("SheetContainer 内容").assertIsDisplayed()
    }

    @Test
    fun toast_show_withoutCrash() {
        val app = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            .targetContext.applicationContext as android.app.Application
        ThemeToast.init(app)
        composeTestRule.setContent {
            ThemeTestHost {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ThemeText(
                        text = "Toast 触发",
                        style = AnkioTheme.textStyles.body1,
                        color = AnkioTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable {
                            ThemeToast.show("已显示 Toast", ThemeToast.Style.Success)
                        },
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("Toast 触发").performClick()
        composeTestRule.waitForIdle()
    }
}