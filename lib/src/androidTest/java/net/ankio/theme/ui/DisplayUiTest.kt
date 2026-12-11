/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import net.ankio.theme.AnkioTheme
import net.ankio.theme.compat.ThemeCircularProgressIndicator
import net.ankio.theme.compat.ThemeLinearProgressIndicator
import net.ankio.theme.compat.ThemeSmallTitle
import net.ankio.theme.compat.ThemeText
import net.ankio.theme.loading.ThemeLoadingContent
import net.ankio.theme.loading.ThemeLoadingTags
import org.junit.Rule
import org.junit.Test

class DisplayUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun themeText_rendersWithTextStyle() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeText("正文文本", AnkioTheme.textStyles.body1, AnkioTheme.colorScheme.onSurface)
            }
        }
        composeTestRule.onNodeWithText("正文文本").assertIsDisplayed()
    }

    @Test
    fun smallTitle_renders() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeSmallTitle(text = "分组小标题")
            }
        }
        composeTestRule.onNodeWithText("分组小标题").assertIsDisplayed()
    }

    @Test
    fun progressIndicators_renderDeterminateAndIndeterminate() {
        composeTestRule.setContent {
            ThemeTestHost {
                ThemeLinearProgressIndicator(
                    modifier = Modifier.testTag("linear"),
                    progress = 0.5f,
                )
                ThemeLinearProgressIndicator(
                    modifier = Modifier.testTag("linearIndeterminate"),
                    progress = null,
                )
                ThemeCircularProgressIndicator(
                    modifier = Modifier.testTag("circular"),
                    progress = 0.5f,
                )
                ThemeCircularProgressIndicator(
                    modifier = Modifier.testTag("circularIndeterminate"),
                    progress = null,
                )
            }
        }
        composeTestRule.onNodeWithTag("linear").assertIsDisplayed()
        composeTestRule.onNodeWithTag("linearIndeterminate").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circular").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circularIndeterminate").assertIsDisplayed()
    }

    @Test
    fun loadingContent_withText_showsRootAndText() {
        composeTestRule.setContent {
            ThemeTestHost { ThemeLoadingContent("加载中…") }
        }
        composeTestRule.onNodeWithTag(ThemeLoadingTags.ROOT).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ThemeLoadingTags.TEXT).assertIsDisplayed()
    }

    @Test
    fun loadingContent_nullText_hidesTextButShowsSpinner() {
        composeTestRule.setContent {
            ThemeTestHost { ThemeLoadingContent(null) }
        }
        composeTestRule.onNodeWithTag(ThemeLoadingTags.ROOT).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ThemeLoadingTags.TEXT).assertDoesNotExist()
    }
}
