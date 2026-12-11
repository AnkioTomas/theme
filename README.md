# Ankio Theme

Compose 主题与组件库：在 **Miuix KMP** 与 **Material 3** 之间提供统一 API。业务只写一套 `Theme*` 组件，用户在设置里切换 UI 引擎与颜色模式，无需改界面代码。

[![JitPack](https://jitpack.io/v/AnkioTomas/theme.svg)](https://jitpack.io/#AnkioTomas/theme)

---

## 文档

**完整说明、每个组件的 API / 参数 / 双栈差异，见 [Wiki](docs/README.md)。**

| 你想… | 从这里开始 |
|--------|------------|
| 接入项目 | [快速开始](docs/getting-started.md) |
| 多页 App 壳（Nav + TopBar + BottomBar） | [应用布局框架 ThemeApp](docs/layout.md) |
| 查某个 `Theme*` 组件 | [组件完整索引](docs/components/README.md) |
| 主题 / ColorMode / 语义色 | [主题体系](docs/theme-system.md) |
| 设置页、`UiSettingsScreen` | [设置页组件](docs/settings-widgets.md) |
| `ThemeSheet` / `ThemeToast` | [底部弹层](docs/sheet.md) · [Toast](docs/toast.md) |
| Studio 预览、`@PreviewAll` | [预览与 Demo](docs/preview-and-demo.md) |
| 架构与 Miuix/Material 差异 | [架构与设计](docs/architecture.md) |

---

## 特性

- **一套 API，两套引擎** — `LocalUiMode` 在 Miuix / Material 间切换，业务不写 `if (Miuix)`。
- **统一令牌** — `AnkioTheme.colorScheme`、`AnkioTheme.textStyles`、语义色 `semantic.*`。
- **42+ 兼容组件** — 按钮、表单、导航、弹窗、进度、模糊、悬浮底栏等，见 [组件索引](docs/components/README.md)。
- **毛玻璃模糊** — `Modifier.themeBlur(radius)`，API 31+ GPU 加速 RenderEffect，API 30 软件回退。
- **悬浮底栏** — `ThemeFloatingNavigationBar`，圆角 + 模糊 + 离边距，Miuix 委托原生 `FloatingNavigationBar`。
- **AMOLED 纯黑** — `ColorMode.DARK_AMOLED` 在 Material / Miuix 双引擎下 `background` / `surface` 压成 `Color.Black`。
- **内置设置页** — `UiSettingsScreen` 可嵌入，分组「外观」+「显示」，改主题后 `recreateForThemeChange()`。
- **Overlay 能力** — `ThemeSheet.show(context)`、`ThemeToast`（`TYPE_APPLICATION_OVERLAY`；Toast 走 `AutoTheme` 跟随用户主题，Sheet 需悬浮窗权限）。
- **悬浮窗三件套** — `OverlayLifecycleOwner` 同时提供 `LifecycleOwner` + `SavedStateRegistryOwner` + `ViewModelStoreOwner`，悬浮窗内容可用 `viewModel()`。
- **界面缩放** — `ThemeSettings.displayPercentage` 控制全局 `LocalDensity`，缩放文字与控件。
- **预测性返回** — `ThemeApp` / `ThemeNav` 配合 manifest `enableOnBackInvokedCallback="true"` 使用系统预测性返回手势。
- **8 主题预览** — `lib` debug 源集 `@PreviewAll`，覆盖 Miuix/Material × 浅/深/Monet。

---

## 环境要求

| 项 | 值 |
|---|---|
| minSdk | 30 |
| compileSdk | 36.1（API 36 minor 1） |
| Java | 17 |
| AGP | 9.5.3 |
| Kotlin | 2.5.0 |
| Compose | BOM 2026.12.00 |
| Material3 | 1.5.0 |
| 依赖 | Miuix KMP 0.8.8 |

---

## 快速接入

### 1. JitPack

`settings.gradle.kts`：

```kotlin
maven { url = uri("https://jitpack.io") }
```

`build.gradle.kts`：

```kotlin
implementation("com.github.AnkioTomas.theme:lib:VERSION")
```

`VERSION` 为 [Release 标签](https://github.com/AnkioTomas/theme/releases) 或 commit hash。

### 2. 初始化

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeSettings.init(this)
        ThemeToast.init(this) // 使用 ThemeToast 时
    }
}
```

### 3. Activity（推荐）

```kotlin
class MainActivity : BaseComposeActivity() {
    @Composable
    override fun Content() {
        MyScreen() // 已包裹 AutoTheme + ThemeSurface
    }
}
```

主题变更后：`recreateForThemeChange()`

手动包裹、`ThemeSettings` 字段说明见 [快速开始](docs/getting-started.md)。

---

## 最小示例

```kotlin
@Composable
fun MyScreen() {
    Column(Modifier.padding(16.dp)) {
        ThemePrimaryButton(onClick = {}, text = "确认")
        ThemeTextField(
            value = text,
            onValueChange = { text = it },
            label = "用户名",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
```

### 悬浮底栏 + 模糊

```kotlin
ThemeFloatingNavigationBar {
    ThemeFloatingNavigationBarItem(selected, onClick, Icons.Filled.Home, "首页")
    ThemeFloatingNavigationBarItem(!selected, onClick, Icons.Filled.Settings, "设置")
}
```

### 毛玻璃背景

```kotlin
Box(
    Modifier
        .themeBlur(24.dp)
        .background(colorScheme.surfaceContainer.copy(alpha = 0.85f))
) {
    // 内容
}
```

约定：`ThemeText` 需显式 `color`；按钮内优先 `ThemeButtonLabel` 或 `text` 重载。详见 [Wiki 通用约定](docs/README.md)。

---

## 组件一览（链到 Wiki）

| 分类 | 文档 | 代表 API |
|------|------|----------|
| 按钮 | [buttons](docs/components/buttons.md) | `ThemePrimaryButton`, `ThemeButtonGroup`, `ThemeFloatingActionButton` |
| 文本/图标 | [text-icons](docs/components/text-icons.md) | `ThemeText`, `ThemeIcon`, `ThemeSmallTitle` |
| 容器 | [containers](docs/components/containers.md) | `ThemeSurface`, `ThemeCard`, `ThemeFloatingToolbar` |
| 表单 | [forms](docs/components/forms.md) | `ThemeTextField`, `ThemeSearchBar`, `ThemeSuperSpinner` |
| 导航 | [navigation](docs/components/navigation.md) | `ThemeTopAppBar`, `ThemeNavigationBar`, `ThemeFloatingNavigationBar`, `ThemeTabRow` |
| 反馈 | [feedback](docs/components/feedback.md) | `ThemePullToRefresh`, `ThemeProgressIndicator` |
| 弹窗 | [popups](docs/components/popups.md) | `ThemeSuperListPopup`, `ThemeSuperDropdown` |
| 模糊 | — | `Modifier.themeBlur(radius)` |
| 设置 | [settings-widgets](docs/settings-widgets.md) | `SettingCard`, `UiSettingsScreen` |
| Sheet | [sheet](docs/sheet.md) | `ThemeSheet.show`, `ThemeBottomSheet` |
| Toast | [toast](docs/toast.md) | `ThemeToast.show` |

完整列表（含每个参数说明）：[docs/components/README.md](docs/components/README.md)

---

## 演示 App

```bash
./gradlew :theme-demo:installDebug
```

`app` 模块提供 **组件目录**（按钮、表单、导航、悬浮底栏、模糊、Toast、Sheet 等），与 Wiki 分类一一对应。结构见 [预览与 Demo](docs/preview-and-demo.md)。

---

## 仓库结构

```text
theme/
├── lib/              # JitPack 发布模块（net.ankio.theme.*）
│   └── src/debug/    # @PreviewAll 预览（不进 release）
└── app/              # 交互演示（不发布）
```

---

## 发布

```bash
git tag 1.0.0 && git push origin 1.0.0
```

在 [JitPack](https://jitpack.io/#AnkioTomas/theme) 等待构建。本地：`./gradlew :lib:publishToMavenLocal`

---

## License

Apache License 3.0 — 见 [LICENSE](LICENSE)。
