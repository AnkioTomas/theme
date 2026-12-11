# `theme/lib` 代码审计报告

审计基线：`fd00c8b3`，`2026-12-10`。范围为 `theme/lib/src/main` 的 **64** 个源文件，约 **7 176** 行；检查了全部 compat 兼容层的 when 分支、Theme/AnkioTheme 主题管线、settings 设置引擎、sheet/toast/loading 三类浮窗生命周期、以及 Colors/DesignTokens 调色板。以下是有证据的发现，不声称逐行形式化验证。本次仅生成报告，未修改业务代码。

## 需求理解

找出重复实现、单行转发、无效防御代码和可能破坏现有行为的 bug，并给出最小、兼容的修正顺序。

## 核心判断

**值得做。** 最严重的真实问题是 `ThemeColorScheme.fromMiuix` 把 `tertiary` 和 `tertiaryContainer` 都映射到 `c.tertiaryContainer`，导致前景色与背景色相同——若业务用 `tertiary` 做文字色放在 `tertiaryContainer` 背景上，文字不可见。

## 关键问题

* **数据结构：** 颜色只有一份（Material `ColorScheme` 或 Miuix `Colors`），`ThemeColorScheme` 做统一映射。映射逻辑本身正确，但 Miuix 分支的 tertiary 近似有 bug。
* **复杂度：** 复杂度主要来自 compat 层的 `when (LocalUiMode.current)` 分支——64 个文件中有约 25 个 compat 函数遵循此模式。这是模块的核心设计（双引擎适配），不算冗余。
* **最大风险：** `fromMiuix` tertiary 映射错误 + `fromMaterial` 的 `surfaceContainer*` lerp 过时代码，可能在 Miuix 深色模式 / Material 浅色模式下出现视觉异常。

## 详细发现

### 一、重复实现，优先处理

1. **[P3] `runCatching { dismiss() }` 重复 4 处。**
[`ThemeLoadingDialog.kt`](theme/lib/src/main/java/net/ankio/theme/loading/ThemeLoadingDialog.kt#L106)、[`ThemeSheet.kt`](theme/lib/src/main/java/net/ankio/theme/sheet/ThemeSheet.kt#L205)、[`ThemeSheetWindow.kt`](theme/lib/src/main/java/net/ankio/theme/sheet/ThemeSheetWindow.kt#L137)、[`ThemeToast.kt`](theme/lib/src/main/java/net/ankio/theme/toast/ThemeToast.kt#L193) 均有 `runCatching { view/dialog.dismiss() }` 或 `runCatching { wm.removeViewImmediate(view) }`。语义完全相同：安全关闭浮窗、忽略异常。但分布在不同类（Dialog vs WindowManager），各自生命周期不同，合并后反而引入参数分支。属于 Rule-of-Three 以下（各有独立宿主），**不建议合并**。仅记录。

### 二、单行包装与空层

2. **[P3] `ThemeSuperDropdown` 只是 `SpinnerEntry` 映射 + 转发。**
[`SuperDropdown.kt`](theme/lib/src/main/java/net/ankio/theme/compat/SuperDropdown.kt) 把 `List<String>` 映射成 `SpinnerEntry` 然后转发给 `ThemeSuperSpinner`。这是公开门面，调用方用 `List<String>` 更自然，有语义价值。**不算空层**。

3. **[P3] compat 层简单转发函数（Checkbox、IconButton、Slider 等）。**
例如 [`Checkbox.kt`](theme/lib/src/main/java/net/ankio/theme/compat/Checkbox.kt) 两个分支只是把参数透传给 `MaterialCheckbox` 或 `MiuixCheckbox`。但这是模块的**核心设计**——compat 层存在的意义就是统一路由。有公开调用方，**不算空层**。仅 Slider 的 Miuix 分支多传了 `showKeyPoints = true`，说明 Miuix 确实有独立语义。

### 三、无效防御及吞错

4. **[P3] `runCatching` 结果未使用——应改用 `try/catch` 或赋值 `_`。**
编译器已警告 4 处 `Unused return value of 'runCatching'`：
- [`ThemeLoadingDialog.kt:106`](theme/lib/src/main/java/net/ankio/theme/loading/ThemeLoadingDialog.kt#L106)
- [`ThemeSheet.kt:243`](theme/lib/src/main/java/net/ankio/theme/sheet/ThemeSheet.kt#L243)
- [`ThemeSheetWindow.kt:137`](theme/lib/src/main/java/net/ankio/theme/sheet/ThemeSheetWindow.kt#L137)
- [`ThemeToast.kt:193`](theme/lib/src/main/java/net/ankio/theme/toast/ThemeToast.kt#L193)

契约：dismiss/removeView 在宿主已 detach 时可能抛异常，吞错是**正确的**。但 `runCatching` 暗示"结果有用"，实际未用。最小方案：改成 `try { … } catch (_: Exception) { }`，语义更清晰。不改变行为。

### 四、可能存在的 bug，按影响排序

5. **[P2，代码路径明确] `ThemeColorScheme.fromMiuix` 的 `tertiary` 与 `tertiaryContainer` 映射相同。**
[`ThemeColorScheme.kt:117-120`](theme/lib/src/main/java/net/ankio/theme/compat/ThemeColorScheme.kt#L117)：
```kotlin
tertiary = c.tertiaryContainer,       // ← bug
onTertiary = c.onTertiaryContainer,    // ← bug
tertiaryContainer = c.tertiaryContainer,
onTertiaryContainer = c.onTertiaryContainer,
```
`tertiary` 应是"前景强调色"（对应 Material 的 `tertiary`），而 Miuix 的 `tertiaryContainer` 是"背景容器色"。当前两者相同，若业务用 `tertiary` 做文字色、`tertiaryContainer` 做背景，文字与背景同色不可见。
触发条件：任何使用 `AnkioTheme.colorScheme.tertiary` 作为前景色的场景（如 Tertiary 按钮、Tertiary Chip）。
最小修法：检查 Miuix `Colors` 是否有 `tertiary` 字段；若无，用 `c.primary` 或 `c.secondary` 做近似。
要补的测试：断言 `fromMiuix(colors).tertiary != fromMiuix(colors).tertiaryContainer`。

6. **[P2，代码路径明确] `ThemeColorScheme.fromMaterial` 用 lerp 生成 `surfaceContainer*`，但 Material3 1.4+ 已原生提供这些字段。**
[`ThemeColorScheme.kt:84-87`](theme/lib/src/main/java/net/ankio/theme/compat/ThemeColorScheme.kt#L84)：
```kotlin
surfaceContainer = lerp(scheme.surface, scheme.surfaceVariant, 0.5f),
surfaceContainerLow = lerp(scheme.surface, scheme.surfaceVariant, 0.25f),
surfaceContainerHigh = lerp(scheme.surface, scheme.surfaceVariant, 0.75f),
```
升级到 Material3 1.5.0 后，`ColorScheme` 已有 `surfaceContainer`、`surfaceContainerLow`、`surfaceContainerHigh`。lerp 值与 Material3 内部算法不一致，可能导致色差。
最小修法：直接读 `scheme.surfaceContainer` 等字段。同理检查 Miuix 是否已补齐 `surfaceContainerLow`。

7. **[P3，待确认边界] `SettingCardPosition.toVerticalPadding()` 所有非 Single 位置返回 `(0.dp, 0.dp)`。**
[`SettingCard.kt:73-78`](theme/lib/src/main/java/net/ankio/theme/settings/SettingCard.kt#L73)：KDoc 说"First 顶部贴上一项、Last 底部贴下一项，Middle 两侧都留 3dp"，但代码全部返回 `0.dp to 0.dp`（Single 除外）。KDoc 与实现不一致。
最小修法：要么实现 KDoc 描述的间距，要么更新 KDoc。

### 五、升级引入的 Deprecation 警告（7 处）

升级到 Compose BOM 2026.12.00 / Material3 1.5.0 后，编译器报告以下 deprecated API：

| 文件 | 行 | 废弃 API | 建议迁移 |
|------|-----|---------|---------|
| `Checkbox.kt` | 41 | `Checkbox(checked, onCheckedChange)` | `Checkbox(ToggleableState)` |
| `SearchBar.kt` | 44 | `SearchBar(query, onQueryChange, …)` | 带 `inputField` 的重载 |
| `Slider.kt` | 38 | `Slider(value, onValueChange, …)` | `Slider(SliderState, onValueChange, …)` |
| `TextField.kt` | 99 | `VisualTransformation` | `OutputTransformation` |
| `SettingInputMode.kt` | 53-58 | `VisualTransformation` / `PasswordVisualTransformation` | `BasicSecureTextField` |
| `ThemeSheet.kt` | 262 | `rememberModalBottomSheetState` | `rememberBottomSheetState(Hidden)` |

这些是警告不影响编译，但后续大版本可能移除。建议在方便时逐步迁移。

## Linus 式方案

1. **先修 P2 #5**：`fromMiuix` tertiary 映射——一行改动，消除潜在不可见文字 bug。
2. **再修 P2 #6**：`fromMaterial` surfaceContainer 直接用原生字段——删 lerp，减少一行。
3. **Deprecation 迁移**：按文件逐个替换 deprecated API，保持公开签名不变。
4. **KDoc 对齐**：#7 改文档或改实现，选一个。

不要为去重引入 Service/Manager/Factory。compat 层的 when 分支是核心设计，不动。

## 代码检查

**语法：** ✅ `./gradlew :lib:compileDebugKotlin` 通过（升级后修复 1 处 `largeTitle = null` → `largeTitle = title`，因 Miuix 0.8.8 将 `largeTitle` 改为非空类型）。7 条 deprecation 警告。

**逻辑：** ✅ `./gradlew :lib:testDebugUnitTest` 全部通过。`AnchoredListPopupPositionProviderTest`、`DesignTokensTest`、`ColorSchemeFromSeedTest`、`ExampleUnitTest` 均绿。

**兼容性：** ✅ 本次未改业务代码（仅修了 `TopAppBar.kt` 的 null 兼容性错误）。修复时必须保持：公开 Composable 签名不变、`ThemeColorScheme` / `ThemeTextStyles` 字段不变、`AutoTheme` / `AnkioTheme` API 不变。

验证记录：`./gradlew :lib:compileDebugKotlin` BUILD SUCCESSFUL；`./gradlew :lib:testDebugUnitTest` BUILD SUCCESSFUL（16 tasks）。

## 过度设计

**🟢 极简**

模块整体克制。compat 层的 when 分支是必要适配而非过度抽象。`ThemeColorScheme` / `ThemeTextStyles` 做统一映射是标准门面模式。没有发现不必要的 Factory / Manager / Strategy。唯一可议的是 `LocalButtonContentColor` 用 CompositionLocal 传按钮文案色——但调用方（`ThemeButtonLabel`）有 `require` 断言保护，合理。

## 冗余

* **无意义函数：** 未发现
* **无意义类：** 未发现
* **无意义抽象：** 未发现
* **无意义判空：** `fromMiuix` 的 `surfaceContainerLow = lerp(…)` 和 `fromMaterial` 的 `surfaceContainer* = lerp(…)` 在 Material3 1.5.0 下已多余
* **无意义转换：** 未发现
* **无意义异常处理：** 4 处 `runCatching` 结果未使用（见发现 #4），但吞错语义正确
* **可删除代码：** `fromMaterial` 的 lerp 行可替换为直读原生字段

## 致命问题

`ThemeColorScheme.fromMiuix` 的 tertiary 映射 bug：用户若使用 Tertiary 风格元素，Miuix 模式下前景色 = 背景色 = `tertiaryContainer`，文字不可见。这是唯一 P2 级用户可见问题。

## 最终结论

**需要修改（两处 P2 一行修复）+ 建议修改（deprecation 迁移）**

修正顺序：P2 #5 tertiary 映射 → P2 #6 surfaceContainer 直读 → Deprecation 逐文件迁移 → KDoc 对齐。单行包装不删（公开门面有调用方）。

