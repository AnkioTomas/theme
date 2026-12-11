/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.loading

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import net.ankio.theme.AnkioTheme
import net.ankio.theme.AutoTheme
import net.ankio.theme.LocalUiMode
import net.ankio.theme.ThemeSettings
import net.ankio.theme.UiMode
import net.ankio.theme.compat.ThemeCircularProgressIndicator
import net.ankio.theme.compat.ThemeText

object ThemeLoadingTags {
    const val ROOT = "loading_root"
    const val TEXT = "loading_text"
}

/** 加载卡片：进度圈 + 可选说明文字 */
@Composable
fun ThemeLoadingContent(text: String?) {
    val c = AnkioTheme.colorScheme
    Column(
        Modifier.testTag(ThemeLoadingTags.ROOT).widthIn(min = 120.dp)
            .background(c.surface, RoundedCornerShape(16.dp)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ThemeCircularProgressIndicator()
        if (!text.isNullOrEmpty()) {
            ThemeText(text, AnkioTheme.textStyles.body2, c.onSurface, Modifier.testTag(ThemeLoadingTags.TEXT))
        }
    }
}

/**
 * 不可取消的居中加载框（遮罩变暗）。窗口参数全部代码设置，无需 XML 主题。
 * 必须在主线程调用。
 */
class ThemeLoadingDialog(private val context: Context) : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
    private var message by mutableStateOf<String?>(null)
    private var dialog: ComponentDialog? = null

    val isShowing: Boolean get() = dialog?.isShowing == true

    fun show(text: String? = null) {
        if (isShowing) return
        message = text
        dialog = ComponentDialog(context, android.R.style.Theme_Translucent_NoTitleBar).apply {
            setCancelable(false)
            val content = ComposeView(context).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setContent {
                    CompositionLocalProvider(LocalUiMode provides UiMode.fromValue(ThemeSettings.uiMode)) {
                        AutoTheme { ThemeLoadingContent(this@ThemeLoadingDialog.message) }
                    }
                }
            }
            setContentView(content)
            window?.apply {
                setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
                setLayout(WRAP_CONTENT, WRAP_CONTENT)
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(DIM)
                decorView.setViewTreeViewModelStoreOwner(this@ThemeLoadingDialog)
            }
            content.setViewTreeViewModelStoreOwner(this@ThemeLoadingDialog)
            show()
        }
    }

    fun setText(text: String?) {
        if (isShowing) message = text
    }

    fun close() {
        dialog?.takeIf { it.isShowing }?.let { try { it.dismiss() } catch (_: Exception) {} }
        dialog = null
        viewModelStore.clear()
    }

    private companion object {
        const val DIM = 0.6f
    }
}
