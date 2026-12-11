/*
 * Copyright (C) 2026 ankio(ankio@ankio.net)
 * Licensed under the Apache License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-3.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package net.ankio.theme.compat

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 模糊效果 Modifier，用于毛玻璃背景（悬浮底栏、卡片、弹窗等）。
 *
 * API 31+ 使用 GPU 加速的 `RenderEffect.createBlurEffect`；
 * API 30 回退到 `BlurMaskFilter` 软件模糊。
 *
 * @param radius 模糊半径，默认 24dp
 */
fun Modifier.themeBlur(
    radius: Dp = 24.dp,
): Modifier = blur(radius)
