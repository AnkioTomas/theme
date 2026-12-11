/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 */

package net.ankio.theme.toast

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import net.ankio.theme.ThemeSettings
import net.ankio.theme.AutoTheme
import net.ankio.theme.AnkioTheme
import net.ankio.theme.LocalUiMode
import net.ankio.theme.UiMode
import net.ankio.theme.compose.OverlayLifecycleOwner
import androidx.compose.runtime.CompositionLocalProvider
import java.lang.ref.WeakReference

object ThemeToast {

    enum class Position { Top, Center, Bottom }

    enum class Style { Debug, Error, Success, Warning, Info }

    data class Config(
        val position: Position = Position.Bottom,
        val offsetX: Int = 0,
        val offsetY: Int = 0,
    ) {
        companion object {
            fun fromPosition(position: String) = Config(
                position = when (position.lowercase()) {
                    "top" -> Position.Top
                    "center" -> Position.Center
                    else -> Position.Bottom
                },
            )
        }
    }

    private const val DURATION_MS = 3_000L
    private const val EDGE_MARGIN_DP = 80

    private var appContext: Application? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var session: OverlaySession? = null
    private val dismissRunnable = Runnable { dismissOverlay() }

    fun init(application: Application) {
        appContext = application
    }

    fun hasOverlayPermission(context: Context? = appContext): Boolean {
        val ctx = context ?: return false
        return Settings.canDrawOverlays(ctx)
    }

    fun requestOverlayPermission(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            "package:${context.packageName}".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun show(
        message: String,
        style: Style = Style.Info,
        config: Config = Config(),
        trailingContent: (@Composable () -> Unit)? = null,
    ) {
        val ctx = appContext ?: return
        mainHandler.post {
            dismissOverlay()
            if (Settings.canDrawOverlays(ctx)) {
                tryShowOverlay(ctx, message, style, config, trailingContent)
            } else {
                Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tryShowOverlay(
        ctx: Context,
        message: String,
        style: Style,
        config: Config,
        trailingContent: (@Composable () -> Unit)?,
    ) {
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val darkTheme = resolveDarkTheme(ctx)
        val owner = OverlayLifecycleOwner()
        val composeView = ComposeView(ctx).apply {
            owner.attach(this)
            setContent {
                CompositionLocalProvider(LocalUiMode provides UiMode.fromValue(ThemeSettings.uiMode)) {
                    AutoTheme {
                        OverlayToastContent(message, style, darkTheme, trailingContent)
                    }
                }
            }
        }
        val params = buildLayoutParams(ctx, config)
        try {
            wm.addView(composeView, params)
            session = OverlaySession(composeView, wm, owner)
            mainHandler.postDelayed(dismissRunnable, DURATION_MS)
        } catch (_: Exception) {
            owner.destroy()
            Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveDarkTheme(ctx: Context): Boolean = runCatching {
        ThemeSettings.shouldUseDarkTheme(ctx)
    }.getOrElse {
        (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }

    private fun buildLayoutParams(ctx: Context, config: Config): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = when (config.position) {
                Position.Top -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
                Position.Center -> Gravity.CENTER
                Position.Bottom -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            }
            x = config.offsetX
            // 悬浮窗边距是 WindowManager 层的 px，不走 Compose 的 LocalDensity，
            // 因此手动乘上「显示比例」，否则缩放后 Toast 会贴边。
            val percentage = runCatching { ThemeSettings.displayPercentage }.getOrElse { 100 }
            val density = ctx.resources.displayMetrics.density * (percentage / 100f)
            val edgeMarginPx = (EDGE_MARGIN_DP * density).toInt()
            y = when (config.position) {
                Position.Top -> edgeMarginPx + config.offsetY
                Position.Center -> config.offsetY
                Position.Bottom -> edgeMarginPx - config.offsetY
            }
        }

    private fun dismissOverlay() {
        mainHandler.removeCallbacks(dismissRunnable)
        val current = session
        session = null
        current?.detach()
    }

    private class OverlaySession(
        view: View,
        private val wm: WindowManager,
        val owner: OverlayLifecycleOwner,
    ) {
        private val viewRef = WeakReference(view)

        fun detach() {
            try {
                val v = viewRef.get() ?: return
                if (v.isAttachedToWindow) wm.removeViewImmediate(v)
            } catch (_: Exception) {}
            owner.destroy()
        }
    }
}

@Immutable
private data class ToastVisuals(
    val icon: ImageVector,
    val container: Color,
    val signal: Color,
)

@Composable
internal fun OverlayToastContent(
    message: String,
    style: ThemeToast.Style,
    darkTheme: Boolean,
    trailingContent: (@Composable () -> Unit)?,
) {
    val semantic = AnkioTheme.colorScheme.semantic
    val visuals = when (style) {
        ThemeToast.Style.Debug -> ToastVisuals(Icons.Rounded.Notifications, semantic.debug.text, Color.White)
        ThemeToast.Style.Error -> ToastVisuals(Icons.Rounded.Warning, semantic.error.text, Color.White)
        ThemeToast.Style.Success -> ToastVisuals(Icons.Rounded.Check, semantic.success.text, Color.White)
        ThemeToast.Style.Warning -> ToastVisuals(Icons.Rounded.Warning, semantic.warning.text, Color.White)
        ThemeToast.Style.Info -> ToastVisuals(Icons.Rounded.Info, semantic.info.text, Color.White)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(26.dp))
            .background(visuals.container)
            .widthIn(max = 520.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(visuals.icon, null, Modifier.size(22.dp), tint = visuals.signal)
            Text(
                text = message,
                color = visuals.signal,
                style = AnkioTheme.textStyles.body2,
                modifier = Modifier.weight(1f, fill = false),
            )
            trailingContent?.invoke()
        }
    }
}
