# Community Mobile 1.2.0 design system audit

[简体中文](design-system-audit.zh-CN.md) · [Component guidelines](../UI.md) · [Getting started](../README.md)

The review covered the [five foundation modules and widget suite](../modules/ui), demo applications, interactive previews and publication checks. The highest-impact issues were text contrast on translucent surfaces, touch targets at compact density and state loss when switching materials. This report records the findings, changes for 1.2.0 and remaining verification work. Use the component guidelines for ongoing development.

## Findings

| Area | Existing strengths | Gaps and decisions |
| --- | --- | --- |
| 1. Design tokens | `theme` owns immutable configuration. `CompositionLocal` scopes the theme. | The accent shortcut skipped preset color correction. Spacing had two calculations. Both paths now use the same color and spacing logic. |
| 2. Color | Primary actions, emphasis, text, surfaces and feedback already had separate roles. | Some secondary text and essential boundaries lost contrast on extreme backdrops. Color correction now accounts for compositing. |
| 3. Typography | Fifteen styles cover display, headline, title, body and label with configurable fonts and weights. | Small sizes and invalid multipliers could compress lines. Guard theme scaling while keeping system `sp` scaling. Reuse `labelSmall` for captions and `bodySmall` for supporting text. |
| 4. Spacing | Three densities support different information needs. | Compact layouts could shrink interactive areas. Whitespace and the touch target minimum now scale independently. |
| 5. Shape | Controls, panels, sheets and overlays have distinct shapes with smooth or cut corners. | Retain the existing outlines and guard against invalid stroke values. |
| 6. Elevation | Compose `Dialog`, `Popup` and modal scrims provide layering. | Remove duplicate shadows on floating actions. Retain the overlay and notification queues. |
| 7. Motion | Controls and overlays have separate transitions and a reduced motion option. | Connect system preferences and adapt transitions such as stepper changes. Apply the new value immediately. |
| 8. Component states | Values and callbacks are separate. Press and disabled feedback already existed. | Some choices depended on color or a text glyph. Add persistent marks and correct switch thumb contrast and status text opacity. |
| 9. Accessibility | Primitive controls have roles and semantics. | Add field errors, expanded state, icon names and adjustable actions. Native screen readers and hardware keyboard focus still need verification. |
| 10. Layout | The scaffold accepts window insets. | Zero default insets, a fixed menu offset and fixed wheel rows caused problems in landscape and at large font sizes. Use safe drawing insets and measured sizes. |
| 11. Surfaces and blur | `blur` handles backdrop sampling and `glass` renders materials. | Increase minimum opacity and limit highlights in dark mode. Use solid surfaces when transparency is reduced or blur is unavailable. Increase fill opacity if the sample source is missing. |
| 12. Icons | Icon slots accept app artwork. | Standardize checkmarks and four feedback symbols. Localize action labels and avoid announcing decorative icons twice. |
| 13. Interactions | Apps handle form, sheet and notification outcomes. | Correct menu placement and half-star selection in right-to-left layouts. Allow long menus to scroll and dialog actions to wrap. |
| 14. Themes | Sixteen stable IDs work independently of light and dark mode. Local overrides are supported. | Cards and settings could recreate content when switching between glass and solid surfaces. Preserve their subtrees. Unknown IDs still fall back to `iquji`. |
| 15. Regression tests | Shared tests, demos and a live Wasm preview were available. | Add composite color, density, interaction, narrow screen and demo version checks. Native screenshot baselines and automated device screen reader checks remain open. |

The review found gaps in guidance on state ownership, target sizes across densities, error announcements, system preference precedence and inset consumption. The component guidelines and state table below now address those decisions.

Keep Compose measurement, semantics and platform layers. Simulating hover on touch screens, copying CSS layer numbers, generating shared tokens across platforms or adding a universal state class would duplicate existing responsibilities. Keep header semantics, stable row keys and horizontal scrolling in `IqujiDataTable`. `IqujiLogViewer` displays plain text. Workbench trees, editors and interactive terminals are outside the current mobile suite.

## Changes by phase

### 1. Foundations

The [theme module](../modules/ui/theme) starts with `PresetPalette` and `SpacingTokens`. Widgets read `colors`, `typography`, `spacing`, `shapes` and `style` from `IqujiThemeTokens`. Use existing overrides such as `IqujiButtonDefaults.colors` and `IqujiFieldDefaults.colors` when a control needs independent tuning.

| Role | Tokens and constraints |
| --- | --- |
| Actions and feedback | Pair `actionPrimary` with `actionContent`. The default brand action uses white on `#8C1C21`. Secondary actions use a neutral control surface. Use `accent` for emphasis and `info`, `positive`, `warning` and `critical` for feedback. |
| Surfaces and boundaries | Use `canvas` for the page, `surface` for content, `surfaceSubtle` or `surfaceMuted` for variants, `surfaceElevated` for raised content and `glassOverlay` for glass overlays. Use `hairline` for light dividers and `hairlineStrong` for essential boundaries. |
| Text and state | Use `ink`, `muted` and `subtle` in descending order of emphasis. Pair `disabledInk` with `disabledFill`. `controlPressed` signals contact. `accentSoft` supports persistent selection. |
| Scale | Density and preset adjust the 4, 8, 12, 16 and 24 dp spacing scale. Control radius ranges from 0 to 24 dp. Shadow intensity ranges from 0 to 10, with 0 disabling shadows. Theme text starts at 11 sp. Body and label line height is at least 1.3 times the font size. Tracking scales with type. Allow fallback fonts and wrapping for mixed scripts. |

### 2. States and appearance

Both theme entry points in the [widget suite](../modules/ui/widgets) use `ThemeColorDefaults.forPreset` to resolve accents. `SurfaceStyle.Minimal` follows the preset. `Glass`, `Frosted` and `Solid` override it. The minimum panel fill opacity for explicit glass increased from 0.68 to 0.88. iOS observes Reduce Motion and Reduce Transparency. Android responds to a zero animation duration scale. Apps can turn off transparency through `GlassConfig(enabled = false)`.

| Control | State and interaction contract |
| --- | --- |
| Buttons, icon buttons, navigation and tabs | Press feedback lasts for the contact. Selected destinations retain a mark and semantics. Disable actions and expose disabled semantics together. During loading, the app keeps the action in place and blocks repeated submissions. |
| Fields, one-time codes, selectors and menus | Retain drafts and visible labels. Provide visible and semantic errors. Name clear and password visibility actions. Expose expanded state and give the user a next step for empty results. |
| Checkboxes, radios, switches and segments | Indicate selection with a checkmark, dot, thumb position or persistent mark. Expose the value to assistive services. Pair success and error icons with text. |
| Sliders, ranges, ratings and wheels | Dragging and `setProgress` use the same increments. Adjust range endpoints independently. Keep the selected wheel row centered. |
| Dialogs, sheets and tooltips | Explain destructive consequences and allow cancellation. Dismiss the top layer first on back and verify focus restoration. Keep essential help visible. Use tooltips for supplementary details. Progress overlays omit empty actions. |

### 3. Layout and platform behavior

`ThemeStyleTokens.minimumTouchTarget` is a computed 48 dp property. Buttons, tabs, close actions and adjustment controls retain their hit areas at compact density. Menus use their anchors and wheels measure text to size rows. Constrained layouts allow scrolling or wrapping. Apps own navigation, drafts and selected values, provide visible alternatives to gestures and decide when to offer undo, retry and confirmation.

**Review safe areas during upgrade.** The default `contentWindowInsets` of `IqujiScaffold` changed from zero to `WindowInsets.safeDrawing`. Insets consumed by ancestors are excluded. Horizontal insets protect the top bar, content and bottom bar. Apply the supplied content padding. Apps already adding all safe areas manually can pass `WindowInsets(0, 0, 0, 0)` to avoid double padding.

### 4. Verification and compatibility

| Check performed | Result and scope |
| --- | --- |
| `ThemePresetTest` | 16 presets × 2 modes × 4 material settings × 3 surface layers × black and white backdrops produced 768 cases. Each checks eight foreground colors and one essential boundary with `compositeOver`. Before correction, 212 cases failed. The lowest ratios were 2.31∶1 for text and 1.47∶1 for boundaries. All cases now meet 4.5∶1 for text and 3∶1 for boundaries. Textures and highlights still require visual inspection on devices. |
| Shared tests and platform builds | All 56 `testAndroidHostTest` checks passed. Android debug and unsigned release builds, iOS arm64 compilation, simulator test linking and both simulator framework builds succeeded. |
| [Browser checks](../site/browser-check.mjs) | Chromium covered 82 routes (home, nine examples and 72 components) × 16 × 2 for 2,624 cases, plus 82 Chinese previews at 360 × 800. The checks detect blank canvases, incorrect brightness, repeated images and horizontal overflow. Pixel-by-pixel golden images are still pending. |
| Interaction previews | Checked form recovery, inbox undo, selection after appearance and language changes, centered wheels at three densities, sheet confirmation and cancellation at 340 px available height, and the visual change under reduced transparency. |
| [Publication checks](../scripts/check_publication.py) | Verified version 1.2.0 in 24 Maven POMs and checked 84 archives. `--check-demo` checks demo versions, build numbers and the minimum iOS version. The two Python suites passed 88 and 48 tests respectively. |

The [CI script](../scripts/ci.sh) includes publication and demo checks. The documentation build and checks for 176 pages passed. After building the site and Wasm preview, run `npm --prefix site run check:browser` to repeat the browser checks.

**Known limitation.** After a Compose `Dialog` closes in the Wasm preview, the semantics bridge may fail to expose the trigger again. Clicking the same location reopened the sheet with `Stable` still selected. This verifies pointer interaction only. Native focus restoration and reading order remain unverified.

**Device checks pending.** No Android device was connected. CoreSimulator was unavailable, so `iosSimulatorArm64Test` could not execute. Verify the following on Android and iOS hardware before shipping an app.

- Use TalkBack or VoiceOver to check names, values, errors, adjustable actions and focus restoration. Check visible focus with a hardware keyboard.
- Enlarge system text and change contrast, motion and transparency settings. Review long labels, textured backdrops and disabled controls.
- Rotate the device, open the keyboard and use system back. Check cutouts, gesture areas and 48 dp Android and 44 pt iOS touch targets.

Upgrade all six modules to 1.2.0 together and recompile. Kotlin package names, Maven coordinates, existing public function parameters, constructors and preset IDs are preserved. Minimum platforms are Android 10 (API 29) and iOS 16. Apps using `ThemeColorDefaults.derive` or supplying a full custom palette should verify both modes over their actual backdrops.
