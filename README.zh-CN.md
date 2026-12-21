# IQuji Community Mobile

[English](README.md) · [更新日志](CHANGELOG.zh-CN.md) · [文档与在线预览](https://community-mobile.iquji.com/zh/) · [发行版本](https://github.com/haydardsx/iquji-community-mobile/releases)

面向 Android 和 iOS 的 Compose Multiplatform UI 组件库，提供毛玻璃表面、平滑圆角、可配置主题，以及可独立使用的基础模块。

[组件使用规范](UI.md#组件使用规范)涵盖组件选择、设计令牌、16 种风格和无障碍验收。

## 功能

- 基于 Compose 的表单、导航、弹窗、状态反馈和数据展示组件。
- 浅色与深色配色、可配置字体与间距，以及减少动态效果的偏好设置。
- 五个可以独立使用、不依赖 Material 的基础库。
- 英文与中文文档，配有可交互的组件预览。

## 支持的平台

| 平台 | 最低版本 | 发布目标 |
| --- | --- | --- |
| Android | Android 10 / API 29 | Android 库 |
| iOS 真机 | iOS 16 | `iosArm64` |
| iOS 模拟器 | iOS 16 | `iosSimulatorArm64` |

文档站使用 WebAssembly 提供浏览器预览。正式库的发布目标是 Android 和 iOS。

## 安装

在 Gradle settings 中配置公开仓库：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

在共享模块中引入完整组件套件：

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.iquji.mobile.community.component:iquji-community-mobile-component:0.3.1")
}
```

所有制品使用 group `com.iquji.mobile.community.component`。基础模块也可以单独引入：

| 制品 | 用途 | 源码目录 |
| --- | --- | --- |
| `iquji-community-mobile-component` | 完整 UI 组件套件 | `modules/ui/widgets` |
| `shape` | 平滑圆角形状 | `modules/ui/shape` |
| `blur` | 背景和模态模糊协调 | `modules/ui/blur` |
| `glass` | 毛玻璃表面与阴影样式 | `modules/ui/glass` |
| `theme` | 配色、字体、间距和动态效果偏好 | `modules/ui/theme` |
| `core` | 无样式的交互与布局原语 | `modules/ui/core` |

例如，使用 `implementation("com.iquji.mobile.community.component:shape:0.3.1")` 单独依赖圆角模块。API 示例和主题配置见[组件指南](https://community-mobile.iquji.com/zh/ui/)。

## 体验 demo

[GitHub Releases](https://github.com/haydardsx/iquji-community-mobile/releases) 提供 Android demo APK 与 iOS Simulator arm64 framework 压缩包。framework 提供 Compose 视图控制器，需要接入 iOS 宿主应用，不是独立的 iOS App。

demo 或运行时依赖发生变化时才发布新的 demo 下载。其他库版本可使用[发行说明](https://github.com/haydardsx/iquji-community-mobile/releases)链接的最近一次 demo。

在仓库根目录构建 Android demo 或 iOS 模拟器 framework：

```sh
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

### 运行 iOS Simulator demo

使用 Apple silicon Mac 上的 arm64 iOS 模拟器，宿主 target 最低设为 iOS 16。下载项是模拟器静态 framework，不能在实体 iPhone 上运行。

1. 从同一个发行下载 framework 压缩包和 `SHA256SUMS`，核对压缩包校验和后解压。
2. 将 `IqujiUiDemo.framework` 加入宿主 target 的 **Frameworks, Libraries, and Embedded Content**，选择 **Do Not Embed**，并将它的父目录加入 **Framework Search Paths**。
3. 在宿主 target 的 `Info.plist` 中配置以下条目。若使用自动生成的 plist，则在 **Target → Info → Custom iOS Target Properties** 中添加同名配置。`CADisableMinimumFrameDurationOnPhone` 必须是值为 `YES` 的 Boolean；Compose 会在视图控制器启动时检查它。场景配置须与下方 Swift 类名保持一致。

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

以下是完整的最小 UIKit 应用与场景委托。应用只能保留一个 `@main` 入口；使用完整示例时，替换宿主模板原有的应用与场景委托。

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

## 开发

使用 JDK 25、Node.js 26 和 Android SDK。iOS 构建需要 macOS 与 Xcode。Gradle 通过仓库中的 wrapper 提供；依赖版本记录在 `gradle/libs.versions.toml` 与 `site/package-lock.json`。

```sh
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```

PR、必需检查和发行流程见[贡献指南](CONTRIBUTING.zh-CN.md)。功能缺陷通过 [Issues](https://github.com/haydardsx/iquji-community-mobile/issues) 反馈；安全漏洞按[安全政策](SECURITY.zh-CN.md)私下报告。

## 许可证

IQuji Community Mobile 源文件使用 [MPL-2.0](LICENSE)，具有独立声明的第三方材料除外。随附工具与字体的许可见[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)。参与项目时请遵守[行为准则](CODE_OF_CONDUCT.zh-CN.md)。
