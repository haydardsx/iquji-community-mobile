# IQuji Community Mobile

An open-source **Compose Multiplatform UI library for Android and iOS**. Build screens in shared Kotlin with ready-made controls, or add smooth corners, backdrop blur and glass surfaces to your own components.

[Live examples](https://community-mobile.iquji.com/examples/) · [Component docs](https://community-mobile.iquji.com/ui/) · [Quick start](#quick-start) · [Releases](https://github.com/haydardsx/iquji-community-mobile/releases) · [MPL-2.0](LICENSE) · [简体中文](README.zh-CN.md)

![Compose browser previews of a workshop booking form, a dark reading report, a frosted panel and a publish confirmation dialog](docs/compose-examples.png)

Try the browser previews above with Compose for WebAssembly. [Change the seat count](https://community-mobile.iquji.com/examples/booking), [compare reading weeks](https://community-mobile.iquji.com/examples/report), [adjust the glass surface](https://community-mobile.iquji.com/ui/glass) or [open the dialog](https://community-mobile.iquji.com/ui/confirm-dialog).

## What you can build

- **Forms and multi-step flows.** Combine [text fields](https://community-mobile.iquji.com/ui/text-field), [option pickers](https://community-mobile.iquji.com/ui/option-picker-sheet) and [form steps](https://community-mobile.iquji.com/ui/form-steps). Keep validation and submission in your own screen state.
- **Everyday app screens.** Start with a [scaffold](https://community-mobile.iquji.com/ui/scaffold) that accounts for safe areas. See how [an inbox](https://community-mobile.iquji.com/examples/inbox) handles filtering and how [reading preferences](https://community-mobile.iquji.com/examples/preferences) update a preview.
- **Your own design system.** The library uses Compose UI and Foundation without a Material 3 dependency. Use your existing app theme alongside a scoped `IqujiTheme`, or adopt a [foundation module](#foundation-modules) on its own.

## Quick start

In a Kotlin Multiplatform project with Compose enabled, make sure `settings.gradle.kts` includes Google’s Maven repository and Maven Central.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the suite to your shared module’s `build.gradle.kts`.

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation("com.iquji.mobile.community.component:iquji-community-mobile-component:1.2.0")
    }
}
```

Place this composable in `commonMain` and call `BookingAction` from a screen. Pass the action that opens your review step. The button uses the Linear preset and follows the system light or dark setting.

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
            IqujiText("Review booking")
        }
    }
}
```

## Themes and accessibility

Start with one of [16 presets](https://community-mobile.iquji.com/styles). Use `ThemeConfig` to change the accent color, typography, spacing density, corners, shadows and surface material. Read `IqujiThemeTokens` inside a composable so custom controls follow the same theme.

Set `reducedMotion = true` to limit animation or `glass = GlassConfig(enabled = false)` for opaque surfaces. The theme also respects disabled animations on Android and Reduce Motion and Reduce Transparency on iOS. Live blur depends on an available backdrop. Verify touch targets, font scaling and screen reader behavior on your target devices with the [component guidelines](UI.md).

## Foundation modules

The suite includes all five foundations. To use only smooth corners, replace the suite dependency with `implementation("com.iquji.mobile.community.component:shape:1.2.0")`. All artifacts use the same Maven group and version. Gradle resolves each module’s dependencies.

| Artifact and source | When to use it |
| --- | --- |
| [`iquji-community-mobile-component`](modules/ui/widgets) | Build screens with the [complete component suite](https://community-mobile.iquji.com/ui/). |
| [`shape`](modules/ui/shape) | Adjust [corner radius and smoothing](https://community-mobile.iquji.com/ui/shape) independently. |
| [`theme`](modules/ui/theme) | Share [design tokens](https://community-mobile.iquji.com/ui/theme) through Compose locals. |
| [`core`](modules/ui/core) | Style [unstyled controls and layouts](https://community-mobile.iquji.com/ui/core) yourself. |
| [`blur`](modules/ui/blur) | Coordinate [backdrop capture and modal blur](https://community-mobile.iquji.com/ui/blur). |
| [`glass`](modules/ui/glass) | Apply [glass surfaces and soft shadows](https://community-mobile.iquji.com/ui/glass) to your content. |

## Platforms and native demos

| Platform | Minimum version | Published target |
| --- | --- | --- |
| Android | Android 10 / API 29 | Android library |
| iOS devices | iOS 16 | `iosArm64` |
| iOS Simulator | iOS 16 | `iosSimulatorArm64` |

WebAssembly powers the documentation previews only. For changes to safe area handling in `IqujiScaffold`, see the [1.2.0 design system audit](docs/design-system-audit.md).

[GitHub Releases](https://github.com/haydardsx/iquji-community-mobile/releases) provides an Android demo APK and a static iOS Simulator framework that needs a host app. When the demo and its runtime dependencies are unchanged, the release notes link to the previous demo download.

<details>
<summary>Build the demos and run the iOS Simulator host</summary>

Build the Android demo or iOS Simulator framework from the repository root:

```sh
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

### Run the iOS Simulator demo

Use an arm64 iOS Simulator on an Apple silicon Mac, with an iOS 16 or later host target. The download is a static framework for the simulator. It cannot run on a physical iPhone.

1. Download the framework archive and `SHA256SUMS` from the same release, verify the archive checksum, and extract it.
2. Add `IqujiUiDemo.framework` to the host target's **Frameworks, Libraries, and Embedded Content** and select **Do Not Embed**. Add its parent directory to **Framework Search Paths**.
3. Set the following entries in the host target's `Info.plist`. With a generated plist, add the same values in **Target → Info → Custom iOS Target Properties**. `CADisableMinimumFrameDurationOnPhone` must be a Boolean set to `YES`. Compose checks this setting when its view controller starts. Keep the scene configuration synchronized with the Swift classes below.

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

If the host template uses a storyboard, clear **Main Interface** and remove its **Storyboard Name** (`UISceneStoryboardFile`) from the scene configuration. Replace the application scene manifest with the one above so UIKit does not create a competing storyboard window.

Use this minimal UIKit application and scene delegate. Keep only one `@main` application entry point. Replace the host template's existing app and scene delegates when using this complete example.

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

Select an arm64 iOS Simulator and run the host to open the component catalogue. An existing UIKit or SwiftUI application can present `MainViewControllerKt.MainViewController()` using its own lifecycle, with the same required plist setting. See the [Compose Multiplatform iOS integration guide](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-swiftui-integration.html) for other host patterns.
</details>

## Community and license

[Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md) · [Issues](https://github.com/haydardsx/iquji-community-mobile/issues) · [Report a vulnerability](SECURITY.md) · [Code of Conduct](CODE_OF_CONDUCT.md)

<details>
<summary>Build and check the library and documentation</summary>

Use JDK 25, Node.js 26, the Android SDK, and Xcode on macOS for iOS builds. Gradle is supplied through the wrapper. Dependency versions are recorded in `gradle/libs.versions.toml` and `site/package-lock.json`.

```sh
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```
</details>

IQuji Community Mobile is licensed under [MPL-2.0](LICENSE). See [third-party notices](THIRD_PARTY_NOTICES.md) for bundled tools and fonts. For React and TypeScript applications, see [IQuji Community Web](https://github.com/haydardsx/iquji-community-web).
