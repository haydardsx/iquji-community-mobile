# IQuji Community Mobile

[简体中文](README.zh-CN.md) · [Changelog](CHANGELOG.md) · [Documentation & live previews](https://community-mobile.iquji.com) · [Releases](https://github.com/haydardsx/iquji-community-mobile/releases)

Compose Multiplatform UI components for Android and iOS, with glass surfaces, smooth corners, adaptable themes, and independent foundation modules.

[Component guidelines](UI.md) cover component choice, design tokens, all 16 styles and accessibility checks.

## Features

- Forms, navigation, dialogs, feedback, and data display components built with Compose.
- Light and dark palettes, configurable typography and spacing, and reduced-motion preferences.
- Five foundation libraries that can be used independently, without Material dependencies.
- English and Chinese documentation with interactive component previews.

## Supported platforms

| Platform | Minimum version | Published target |
| --- | --- | --- |
| Android | Android 10 / API 29 | Android library |
| iOS devices | iOS 16 | `iosArm64` |
| iOS Simulator | iOS 16 | `iosSimulatorArm64` |

The documentation showcase uses WebAssembly for browser previews. The published libraries target Android and iOS.

## Installation

Add the public repositories to your Gradle settings:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the component suite to your shared module:

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.iquji.mobile.community.component:iquji-community-mobile-component:0.2.1")
}
```

All artifacts use the group `com.iquji.mobile.community.component`. Foundation modules can also be added individually:

| Artifact | Purpose | Source directory |
| --- | --- | --- |
| `iquji-community-mobile-component` | Complete UI component suite | `modules/ui/widgets` |
| `shape` | Smooth corner shapes | `modules/ui/shape` |
| `blur` | Backdrop and modal blur coordination | `modules/ui/blur` |
| `glass` | Glass surfaces and shadow styles | `modules/ui/glass` |
| `theme` | Colors, typography, spacing, and motion preferences | `modules/ui/theme` |
| `core` | Unstyled interaction and layout primitives | `modules/ui/core` |

For example, use `implementation("com.iquji.mobile.community.component:shape:0.2.1")` to depend only on the shape module. See the [component guide](https://community-mobile.iquji.com/ui/) for API examples and theme configuration.

## Try the demo

[GitHub Releases](https://github.com/haydardsx/iquji-community-mobile/releases) contains the Android demo APK and the iOS Simulator arm64 framework archive. The framework exposes a Compose view controller for integration into an iOS host application; it is not a standalone iOS app.

New demo downloads are published when the demo or its runtime dependencies change. For other library releases, use the demo download linked from the [release notes](https://github.com/haydardsx/iquji-community-mobile/releases).

Build the Android demo or iOS Simulator framework from the repository root:

```sh
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

### Run the iOS Simulator demo

Use an arm64 iOS Simulator on an Apple silicon Mac, with an iOS 16 or later host target. The download is a static framework for the simulator; it cannot run on a physical iPhone.

1. Download the framework archive and `SHA256SUMS` from the same release, verify the archive checksum, and extract it.
2. Add `IqujiUiDemo.framework` to the host target's **Frameworks, Libraries, and Embedded Content** and select **Do Not Embed**. Add its parent directory to **Framework Search Paths**.
3. Set the following entries in the host target's `Info.plist`. With a generated plist, add the same values in **Target → Info → Custom iOS Target Properties**. `CADisableMinimumFrameDurationOnPhone` must be a Boolean set to `YES`: Compose checks this setting when its view controller starts. Keep the scene configuration synchronized with the Swift classes below.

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

Use this minimal UIKit application and scene delegate. Keep only one `@main` application entry point; replace the host template's existing app and scene delegates when using this complete example.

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

## Development

Use JDK 25, Node.js 26, the Android SDK, and Xcode on macOS for iOS builds. Gradle is supplied through the wrapper; dependency versions are recorded in `gradle/libs.versions.toml` and `site/package-lock.json`.

```sh
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```

Read [Contributing](CONTRIBUTING.md) for pull requests, required checks, and the release workflow. Report bugs through [Issues](https://github.com/haydardsx/iquji-community-mobile/issues); report vulnerabilities through the [security policy](SECURITY.md).

## License

IQuji Community Mobile source files are licensed under [MPL-2.0](LICENSE), except for third-party materials with their own notices. Review the [third-party notices](THIRD_PARTY_NOTICES.md) for bundled tools and fonts. Participation is governed by the [Code of Conduct](CODE_OF_CONDUCT.md).
