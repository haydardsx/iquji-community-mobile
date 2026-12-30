# Changelog

[简体中文](CHANGELOG.zh-CN.md)

All notable changes are recorded here. Versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.2.0] - 2026-12-30

- Align all six modules. Both theme entry points now resolve custom accent and action colors through the selected preset. Keep the same preset IDs and public imports.
- Scale spacing separately from touch targets. Preserve readable line height and visible selection, announce field errors and expose adjustable controls to accessibility services.
- Respect system motion preferences and iOS Reduce Transparency. Handle horizontal insets and use an opaque surface when blur is unavailable.
- Upgrade the suite and any individually declared modules together. Recompile the app and review custom accents, large text, reduced effects and dismissal behavior on each platform.

## [0.3.1] - 2026-12-21

- Add 16 light and dark presets to `theme`. The suite exposes all presets and five foundation modules.
- Configure accent, density, control radius (0–24 dp), shadow intensity (0–10) and material globally. Refine continuous corners and breadcrumbs. Disable transparency for an opaque fallback.
- Add bilingual navigation, nine interactive page examples and Kotlin configuration export. Appearance changes retain inputs and selections.
- Recompile consumers and handle the new `Solid` and `Glass` cases in exhaustive `when` expressions over `SurfaceStyle`.

## [0.2.1] - 2026-12-05

### Added

- Six Compose Multiplatform UI libraries for Android and iOS: core, shape, blur, glass, theme and widgets.
- Components for forms, navigation, collections, feedback and overlays, with accessible behavior and shared design tokens.
- English and Simplified Chinese documentation with interactive Compose Wasm previews.
- A signed Android demo APK and an iOS Simulator arm64 framework, with checksums and integration instructions.

### Changed

- Organize all UI libraries under `modules/ui/`, preserving Kotlin packages, Android namespaces and Maven coordinates.
- Distribute the project under the Mozilla Public License 2.0 (MPL-2.0); third-party materials retain their own licenses.

### Release automation

- Verify candidate commits and their integration with the latest target branch through independent GitHub App checks. Require English Conventional Commits and retain published release branches.
- Publish Maven Central artifacts only after a matching `release/X.Y.Z` merge into `main`; other main updates do not publish packages.
- Publish demo downloads when demo or library runtime code, resources or relevant build configuration has changed since the latest successful demo release. The first public release includes demos. A library version bump alone does not publish new demos.
- Allow verified tests, CI and repository maintenance to target `main` without publishing a package version or demo; retain full checks and policy review.
- Deploy documentation changes independently through GitHub Pages at `community-mobile.iquji.com`.
