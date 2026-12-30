# Component guidelines

Add `com.iquji.mobile.community.component:iquji-community-mobile-component` in `commonMain`. Keep all modules on one version. Target Android 10 (API 29) or iOS 16 and later. Check the installed API before using a new preset. The site’s `design.json` lists symbols, routes and preset IDs for this source revision.

## Pick a component

| Task | Component | Behavior |
| --- | --- | --- |
| Structure | `IqujiScaffold`, `IqujiListItem` | Handle safe areas once. Keep the active destination and scroll position. |
| Act | `IqujiButton`, `IqujiIconButton` | Name the action. Disable repeated submissions. Label each icon action for screen readers. |
| Edit | `IqujiTextField`, `IqujiSwitchRow` | Pair each value with a callback. Keep labels visible, show errors next to the input and retain drafts. |
| Show status | `IqujiProgressIndicator`, `IqujiEmptyState`, `IqujiErrorState` | Distinguish loading, empty results and failure. Provide a working retry. |
| Interrupt | `IqujiConfirmDialog`, `IqujiModalSheet` | Explain the consequence, allow dismissal and restore focus. Keep overlays in the same theme. |

## Theme contract

Wrap the screen root in `IqujiTheme`. Store the stable preset ID separately from system, light or dark mode. Resolve system mode before passing `dark`. Unknown IDs fall back to `iquji`. Use `IqujiThemePreset.entries` to build a picker.

```kotlin
import androidx.compose.runtime.Composable
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTheme

@Composable
fun Save(dark: Boolean, id: String?, label: String, save: () -> Unit) {
    val config = ThemeConfig(darkTheme = dark, preset = IqujiThemePreset.fromId(id))
    IqujiTheme(darkTheme = dark, config = config) {
        IqujiButton(onClick = save) { IqujiText(label) }
    }
}
```

- Read `IqujiThemeTokens` in composition. Use `colors` for content and surfaces, `typography` for scalable text, `spacing` and `shapes` for layout, and `style` for outlines, elevation and motion. Respect `reducedMotion` and supply an opaque fallback for glass.
- Pair `actionPrimary` and `actionContent`. Use `accent` for emphasis. The default enabled primary button uses white on `#8C1C21`. Use a muted gray fill and gray content when disabled. Announce disabled and destructive states explicitly.
- Test every preset in light and dark. Check focus, press, selection, disabled, loading, validation and recovery. Verify long translations, enlarged text, screen readers, the keyboard and back navigation. Check body text contrast of at least 4.5∶1 and essential boundaries of 3∶1. Allow 48 dp Android and 44 pt iOS touch targets.

The suite exposes all five foundation modules. All 16 presets ship in `theme` starting with 0.3.1. Configure `surfaceStyle`, `spacingPreset`, `cornerRadius` (0–24 dp), `shadowIntensity` (0–10, 0 disables shadows) and `accentColor` at the root. Keep `SurfaceStyle.Minimal` and null overrides to follow the preset. Use `GlassConfig(enabled = false)` for reduced transparency.

## State and layout decisions

| Role | Choice |
| --- | --- |
| Content | Use display for a page introduction, heading or title for a section, body for reading, label for controls and caption for metadata. Use a visible supporting line for help and errors. Allow system font fallback and wrapping for mixed scripts. |
| Spacing and shape | Use 4, 8, 12, 16 and 24 dp for inline details, icons with labels, control padding, groups and sections. Density changes whitespace. Keep strokes and minimum hit areas independent. Use the preset’s control, panel and overlay shapes. |
| State | Expose checked, selected, disabled and error semantics. Keep loading actions in place and suppress repeated taps. Pair a persistent mark with selection. Use press feedback only for the duration of contact. |
| Navigation | Keep drafts and scroll state outside the theme. Respect safe drawing insets once per edge. Dismiss the topmost transient surface first. Keep a visible alternative to gestures and an explicit cancel path before a destructive action. |
| Material | Use raised surfaces for popups and a scrim for modal interruption. Avoid double shadows on glass. The iOS system can reduce motion and transparency at runtime. On Android, respect disabled animations and turn off glass when the host requests an opaque UI. |

## Presets

- iquji `iquji`
- Linear `linear`
- Glassmorphism `glassmorphism`
- Liquid glass `liquid-glass`
- Aurora `aurora`
- Claymorphism `claymorphism`
- Neumorphism `neumorphism`
- Cyberpunk `cyberpunk`
- Pixel `pixel`
- Y2K `y2k`
- Hand-drawn `hand-drawn`
- Dark luxury `dark-luxury`
- Bento grid `bento`
- Neo-brutalism `neo-brutalism`
- Swiss `swiss`
- Editorial `editorial`

<!-- zh-CN -->

# 组件使用规范

在 `commonMain` 引入 `com.iquji.mobile.community.component:iquji-community-mobile-component`。各模块版本一致，最低支持 Android 10（API 29）和 iOS 16。使用新风格前先核对已安装版本的 API。站点 `design.json` 列出当前源码的符号、页面路径与风格 ID。

## 组件选择

| 任务 | 组件 | 要求 |
| --- | --- | --- |
| 页面与列表 | `IqujiScaffold`、`IqujiListItem` | 安全区只处理一次。保留选中项和滚动位置。 |
| 操作 | `IqujiButton`、`IqujiIconButton` | 写明动作，提交中防止重复触发。图标按钮提供读屏名称。 |
| 输入 | `IqujiTextField`、`IqujiSwitchRow` | 值与回调成对传入。保留标签和草稿，在字段旁显示错误。 |
| 反馈 | `IqujiProgressIndicator`、`IqujiEmptyState`、`IqujiErrorState` | 区分加载、空结果和失败。失败时提供可执行的重试。 |
| 中断 | `IqujiConfirmDialog`、`IqujiModalSheet` | 写明后果，允许取消，关闭后恢复焦点。浮层继承当前主题。 |

## 主题约定

在界面根部使用 `IqujiTheme`。风格 ID 与跟随系统、浅色、深色偏好分开保存。先解析系统明暗再传入 `dark`。未知 ID 回退到 `iquji`。用 `IqujiThemePreset.entries` 生成选择器。

```kotlin
import androidx.compose.runtime.Composable
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTheme

@Composable
fun Save(dark: Boolean, id: String?, label: String, save: () -> Unit) {
    val config = ThemeConfig(darkTheme = dark, preset = IqujiThemePreset.fromId(id))
    IqujiTheme(darkTheme = dark, config = config) {
        IqujiButton(onClick = save) { IqujiText(label) }
    }
}
```

- 在组合内读取 `IqujiThemeTokens`。文字和表面取 `colors`，可缩放字体取 `typography`，布局取 `spacing` 与 `shapes`，描边、层次、动效取 `style`。遵循 `reducedMotion`，玻璃材质提供不透明回退。
- 将 `actionPrimary` 与 `actionContent` 配对，强调文字取 `accent`。默认主按钮可用时采用 `#8C1C21` 红底白字，禁用时用灰底灰字。显式标明禁用和破坏性操作。
- 每种风格均检查浅色和深色。覆盖焦点、按下、选中、禁用、加载、校验与恢复。检查长译文、放大字体、读屏、软键盘和返回。正文对比度至少 4.5∶1，关键边界至少 3∶1。触控区域 Android 留足 48 dp，iOS 留足 44 pt。

完整包已包含五个基础模块。0.3.1 起，16 种风格都在 `theme` 中。根节点统一设置 `surfaceStyle`、`spacingPreset`、`cornerRadius`（0–24 dp）、`shadowIntensity`（0–10，0 关闭阴影）与 `accentColor`。材质为 `SurfaceStyle.Minimal`、圆角、阴影与主色为 `null` 时跟随风格。减少透明度时传入 `GlassConfig(enabled = false)`。

## 状态与布局决策

| 用途 | 采用方式 |
| --- | --- |
| 阅读 | 展示字用于页面引言，标题区分章节，正文承担阅读，标签标识控件，说明字用于元数据。帮助和错误保留可见说明行。中英文混排允许系统字体回退和换行。 |
| 间距与形状 | 行内细节、图文间隔、控件内边距、组内留白和分区依次从 4、8、12、16、24 dp 起选。密度只调节留白，描边和最小触控区域独立。控件、面板和浮层采用预设形状。 |
| 状态 | 为勾选、选中、禁用和错误提供辅助语义。加载时原位反馈并拦截重复提交。选中保留可见标记，按压反馈随手指离开而结束。 |
| 导航 | 草稿与滚动位置在主题外持有。每条边只应用一次安全区。优先关闭最上层临时界面。手势提供可见替代入口，危险操作可明确取消。 |
| 材质 | 弹出菜单用抬升表面，模态中断配遮罩，玻璃避免重复投影。iOS 可在运行时减少动效和透明度。Android 遵循系统关闭动画的设置，宿主要求实色时关闭玻璃。 |

## 风格

- iquji `iquji`
- 线性风格 `linear`
- 玻璃拟态 `glassmorphism`
- 液态玻璃 `liquid-glass`
- 极光风 `aurora`
- 黏土拟态 `claymorphism`
- 新拟态 `neumorphism`
- 赛博朋克 `cyberpunk`
- 像素风 `pixel`
- Y2K `y2k`
- 手绘风 `hand-drawn`
- 暗色奢华 `dark-luxury`
- Bento 网格 `bento`
- 新粗野主义 `neo-brutalism`
- 瑞士风格 `swiss`
- 杂志风 `editorial`
