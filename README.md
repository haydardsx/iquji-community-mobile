# IQuji Community Mobile

[简体中文](README.zh-CN.md) · [Changelog](CHANGELOG.md) · [Documentation & live previews](https://community-mobile.iquji.com) · [Releases](https://github.com/haydardsx/iquji-community-mobile/releases)

Compose Multiplatform UI components for Android and iOS, with glass surfaces, smooth corners, adaptable themes, and independent foundation modules.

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

For iOS, add `IqujiUiDemo.framework` to a simulator host application's framework search path, link it, then present `MainViewControllerKt.MainViewController()` from Swift. The static framework requires the resources and linker settings of a Compose Multiplatform iOS application. See the [Compose Multiplatform iOS integration guide](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-swiftui-integration.html).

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
