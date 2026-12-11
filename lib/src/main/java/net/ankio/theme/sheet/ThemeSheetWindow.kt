/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.sheet

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import net.ankio.theme.AutoTheme
import net.ankio.theme.LocalUiMode
import net.ankio.theme.ThemeSettings
import net.ankio.theme.UiMode

/**
 * 可复用的底部弹层窗口（实例化、可叠加，区别于单例 [ThemeSheet]）。
 *
 * - 全屏透明窗口承载 [AnimatedSheetOverlay] + [SheetContainer]：遮罩、进出场动画、圆角外观与主题一致
 * - [overlay] 为 true 时窗口类型为 TYPE_APPLICATION_OVERLAY，可由 Service 弹出（需悬浮窗权限）
 * - 返回键 / 点遮罩：[cancelable] 时走退场动画后关闭
 * - 输入法：edge-to-edge + imePadding 把面板顶起
 * - 自身即 [LifecycleOwner]（每次显示一个新生命周期，关闭即 DESTROYED）与 [ViewModelStoreOwner]（关闭时清空）
 */
class ThemeSheetWindow(
    context: Context,
    private val overlay: Boolean = false,
) : LifecycleOwner, ViewModelStoreOwner {

    var shape: ThemeSheetShape = ThemeSheetShape.TopRounded
    var cancelable: Boolean = true
    var onDismiss: () -> Unit = {}

    override val viewModelStore = ViewModelStore()

    private var visible by mutableStateOf(false)

    /** 退场兜底任务，持有引用以便重开时取消上一轮未触发的 dismissNow */
    private var fallbackDismiss: Runnable? = null
    private var content: @Composable (dismiss: () -> Unit) -> Unit = {}

    private val dialog: ComponentDialog = ComponentDialog(context, android.R.style.Theme_Translucent_NoTitleBar).apply {
        window?.configure()
        setCancelable(false) // 返回键由下方 callback 处理，以便播放退场动画
        onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (cancelable) requestDismiss()
            }
        })
        setOnDismissListener {
            visible = false
            viewModelStore.clear()
            onDismiss()
        }
    }

    /** 当前显示周期的生命周期（与 [ComponentDialog] 一致：关闭后 DESTROYED，下次显示重建）。 */
    override val lifecycle: Lifecycle get() = dialog.lifecycle

    val isShowing: Boolean get() = dialog.isShowing

    /** 宿主窗口（测试 / 特殊需求时使用）。 */
    val window: Window? get() = dialog.window

    private fun Window.configure() {
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setLayout(MATCH_PARENT, MATCH_PARENT)
        clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        setWindowAnimations(0) // 动画由 Compose 负责
        @Suppress("DEPRECATION")
        setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        WindowCompat.setDecorFitsSystemWindows(this, false)
        @Suppress("DEPRECATION")
        statusBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        navigationBarColor = Color.TRANSPARENT
        isNavigationBarContrastEnforced = false
        attributes = attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            if (overlay) type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }
    }

    fun show(content: @Composable (dismiss: () -> Unit) -> Unit) {
        if (dialog.isShowing) return
        cancelFallbackDismiss()
        this.content = content
        val view = ComposeView(dialog.context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                CompositionLocalProvider(LocalUiMode provides UiMode.fromValue(ThemeSettings.uiMode)) {
                    AutoTheme {
                        AnimatedSheetOverlay(
                            visible = visible,
                            shape = shape,
                            cancelable = cancelable,
                            onDismissRequest = ::requestDismiss,
                            onExitComplete = ::dismissNow,
                            content = this@ThemeSheetWindow.content,
                        )
                    }
                }
            }
        }
        dialog.setContentView(view) // 同时为 decorView 挂上 Lifecycle / SavedState / OnBackPressed owner
        dialog.window?.decorView?.setViewTreeViewModelStoreOwner(this)
        view.setViewTreeViewModelStoreOwner(this)
        dialog.show()
        view.post { visible = true }
    }

    /** 播放退场动画后关闭。 */
    fun requestDismiss() {
        if (!dialog.isShowing) return
        if (!visible) return dismissNow()
        visible = false
        // 兜底：帧时钟停摆（窗口不可见、动画被禁用等）时退场回调可能不触发
        val task = Runnable {
            fallbackDismiss = null
            dismissNow()
        }
        fallbackDismiss = task
        dialog.window?.decorView?.postDelayed(task, EXIT_TIMEOUT_MS)
    }

    /** 立即关闭（无动画）。 */
    fun dismissNow() {
        cancelFallbackDismiss()
        if (dialog.isShowing) try { dialog.dismiss() } catch (_: Exception) {}
    }

    private fun cancelFallbackDismiss() {
        fallbackDismiss?.let { task ->
            fallbackDismiss = null
            dialog.window?.decorView?.removeCallbacks(task)
        }
    }

    private companion object {
        const val EXIT_TIMEOUT_MS = 1000L
    }
}
