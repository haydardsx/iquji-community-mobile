# IQuji Community Mobile

面向 **Android 和 iOS 的开源 Compose Multiplatform UI 组件库**。你可以在共享 Kotlin 代码中用现成控件搭建页面，也可以单独为已有组件引入平滑圆角、背景模糊和玻璃材质。

[在线示例](https://community-mobile.iquji.com/zh/examples/) · [组件文档](https://community-mobile.iquji.com/zh/ui/) · [快速开始](#快速开始) · [发行版本](https://github.com/haydardsx/iquji-community-mobile/releases) · [MPL-2.0](LICENSE) · [English](README.md)

![Compose 浏览器预览中的工作坊预约表单、深色阅读报告、磨砂面板和发布确认弹窗](docs/compose-examples.png)

上图来自 Compose WebAssembly 浏览器预览。试试[调整预约人数](https://community-mobile.iquji.com/zh/examples/booking)、[比较两周的阅读时长](https://community-mobile.iquji.com/zh/examples/report)、[切换玻璃表面层级](https://community-mobile.iquji.com/zh/ui/glass)或[打开确认弹窗](https://community-mobile.iquji.com/zh/ui/confirm-dialog)。

## 适用场景

- **表单和多步流程**。组合[输入框](https://community-mobile.iquji.com/zh/ui/text-field)、[选项面板](https://community-mobile.iquji.com/zh/ui/option-picker-sheet)和[步骤指示器](https://community-mobile.iquji.com/zh/ui/form-steps)，由页面管理校验和提交状态。
- **常用应用页面**。用[页面框架](https://community-mobile.iquji.com/zh/ui/scaffold)处理系统安全区。参考[收件箱](https://community-mobile.iquji.com/zh/examples/inbox)筛选消息，或通过[阅读偏好](https://community-mobile.iquji.com/zh/examples/preferences)了解如何在修改设置时同步更新预览。
- **自建设计系统**。组件基于 Compose UI 和 Foundation 构建，无需引入 Material 3。可以在现有应用中局部使用 `IqujiTheme`，也可以只选用一个[基础模块](#基础模块)。

## 快速开始

在已启用 Compose 的 Kotlin Multiplatform 项目中，确认 `settings.gradle.kts` 包含 Google Maven 仓库和 Maven Central。

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

在共享模块的 `build.gradle.kts` 中引入组件套件。

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation("com.iquji.mobile.community.component:iquji-community-mobile-component:1.2.0")
    }
}
```

将下面的代码放入 `commonMain`。在页面中调用 `BookingAction`，传入打开预约核对页的操作。按钮使用 Linear 预设，跟随系统切换浅色与深色。

```kotlin
import androidx.compose.runtime.Composable
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTheme

@Composable
fun BookingAction(onReview: () -> Unit) {
    IqujiTheme(config = ThemeConfig(preset = IqujiThemePreset.Linear)) {
        IqujiButton(onClick = onReview) {
            IqujiText("核对预约")
        }
    }
}
```

## 主题与无障碍

从 [16 种预设](https://community-mobile.iquji.com/zh/styles)中选择起点，通过 `ThemeConfig` 调整强调色、排版、间距密度、圆角、阴影和表面材质。自定义组件可以在组合函数中读取 `IqujiThemeTokens`，跟随当前主题变化。

设置 `reducedMotion = true` 可以减少动画，设置 `glass = GlassConfig(enabled = false)` 可以使用不透明表面。主题会响应 Android 关闭动画的设置，以及 iOS 的“减弱动态效果”和“降低透明度”设置。实时模糊需要可用的背景源。请按[组件使用规范](UI.md#组件使用规范)在目标设备上检查触控区域、字体缩放和屏幕阅读器行为。

## 基础模块

组件套件包含以下五个基础模块。如果只需要平滑圆角，将套件依赖换成 `implementation("com.iquji.mobile.community.component:shape:1.2.0")` 即可。所有制品使用相同的 Maven 分组和版本号，Gradle 会解析各模块所需的依赖。

| 制品与源码 | 适用场景 |
| --- | --- |
| [`iquji-community-mobile-component`](modules/ui/widgets) | 使用[完整组件套件](https://community-mobile.iquji.com/zh/ui/)搭建页面。 |
| [`shape`](modules/ui/shape) | 分别调整[圆角半径和平滑度](https://community-mobile.iquji.com/zh/ui/shape)。 |
| [`theme`](modules/ui/theme) | 通过 CompositionLocal 共享[设计令牌](https://community-mobile.iquji.com/zh/ui/theme)。 |
| [`core`](modules/ui/core) | 为[无样式控件和布局](https://community-mobile.iquji.com/zh/ui/core)设计自己的外观。 |
| [`blur`](modules/ui/blur) | 协调[背景采集和模态模糊](https://community-mobile.iquji.com/zh/ui/blur)。 |
| [`glass`](modules/ui/glass) | 为自有内容添加[玻璃表面和柔和阴影](https://community-mobile.iquji.com/zh/ui/glass)。 |

## 支持平台与原生示例

| 平台 | 最低版本 | 发布目标 |
| --- | --- | --- |
| Android | Android 10 / API 29 | Android 库 |
| iOS 真机 | iOS 16 | `iosArm64` |
| iOS 模拟器 | iOS 16 | `iosSimulatorArm64` |

WebAssembly 仅用于文档站预览。`IqujiScaffold` 的安全区处理变更见 [1.2.0 设计体系审计](docs/design-system-audit.zh-CN.md)。

[GitHub Releases](https://github.com/haydardsx/iquji-community-mobile/releases) 提供 Android 示例 APK 和需要宿主应用的 iOS 模拟器静态 framework。若示例及其运行时依赖未发生变化，发行说明会链接上一次发布的示例下载。

<details>
<summary>构建示例并在 iOS 模拟器上运行宿主应用</summary>

在仓库根目录构建 Android demo 或 iOS 模拟器 framework：

```sh
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

### 运行 iOS Simulator demo

使用 Apple silicon Mac 上的 arm64 iOS 模拟器，宿主 target 最低设为 iOS 16。下载项是模拟器静态 framework，不能在实体 iPhone 上运行。

1. 从同一个发行下载 framework 压缩包和 `SHA256SUMS`，核对压缩包校验和后解压。
2. 将 `IqujiUiDemo.framework` 加入宿主 target 的 **Frameworks, Libraries, and Embedded Content**，选择 **Do Not Embed**，并将它的父目录加入 **Framework Search Paths**。
3. 在宿主 target 的 `Info.plist` 中配置以下条目。若使用自动生成的 plist，则在 **Target → Info → Custom iOS Target Properties** 中添加同名配置。`CADisableMinimumFrameDurationOnPhone` 必须是值为 `YES` 的 Boolean。Compose 会在视图控制器启动时检查它。场景配置须与下方 Swift 类名保持一致。

```xml
<key>CADisableMinimumFrameDurationOnPhone</key>
<true/>
<key>UIApplicationSceneManifest</key>
<dict>
    <key>UIApplicationSupportsMultipleScenes</key>
    <false/>
    <key>UISceneConfigurations</key>
    <dict>
        <key>UIWindowSceneSessionRoleApplication</key>
        <array>
            <dict>
                <key>UISceneConfigurationName</key>
                <string>Demo</string>
                <key>UISceneDelegateClassName</key>
                <string>$(PRODUCT_MODULE_NAME).DemoScene</string>
            </dict>
        </array>
    </dict>
</dict>
```

如果宿主模板使用 storyboard，请清空 **Main Interface**，并从场景配置中移除 **Storyboard Name**（`UISceneStoryboardFile`）。将应用场景清单替换为上面的配置，避免 UIKit 另行创建 storyboard 窗口。

以下是完整的最小 UIKit 应用与场景委托。应用只能保留一个 `@main` 入口。使用完整示例时，替换宿主模板原有的应用与场景委托。

```swift
import UIKit
import IqujiUiDemo

@main
final class DemoHost: UIResponder, UIApplicationDelegate {
    func application(_ application: UIApplication,
                     configurationForConnecting connectingSceneSession: UISceneSession,
                     options: UIScene.ConnectionOptions) -> UISceneConfiguration {
        let configuration = UISceneConfiguration(name: "Demo", sessionRole: connectingSceneSession.role)
        configuration.delegateClass = DemoScene.self
        return configuration
    }
}

final class DemoScene: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession,
               options connectionOptions: UIScene.ConnectionOptions) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let hostWindow = UIWindow(windowScene: windowScene)
        hostWindow.rootViewController = MainViewControllerKt.MainViewController()
        hostWindow.makeKeyAndVisible()
        window = hostWindow
    }
}
```

选择 arm64 iOS 模拟器并运行宿主，即可打开组件目录。已有 UIKit 或 SwiftUI 应用可以在自己的生命周期中展示 `MainViewControllerKt.MainViewController()`，同样需要上述必需的 plist 配置。其他宿主接入方式见 [Compose Multiplatform iOS 接入指南](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-swiftui-integration.html)。
</details>

## 社区与许可

[更新日志](CHANGELOG.zh-CN.md) · [贡献指南](CONTRIBUTING.zh-CN.md) · [反馈问题](https://github.com/haydardsx/iquji-community-mobile/issues) · [私下报告漏洞](SECURITY.zh-CN.md) · [行为准则](CODE_OF_CONDUCT.zh-CN.md)

<details>
<summary>构建与检查组件库和文档站</summary>

使用 JDK 25、Node.js 26 和 Android SDK。iOS 构建需要 macOS 与 Xcode。Gradle 通过仓库中的 wrapper 提供。依赖版本记录在 `gradle/libs.versions.toml` 与 `site/package-lock.json`。

```sh
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```
</details>

IQuji Community Mobile 采用 [MPL-2.0](LICENSE) 许可。随附工具和字体的许可见[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)。开发 React 和 TypeScript 应用可以参考 [IQuji Community Web](https://github.com/haydardsx/iquji-community-web)。
