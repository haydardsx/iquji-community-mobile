# Contributing

[简体中文](CONTRIBUTING.zh-CN.md)

Contributions to components, documentation, accessibility, and platform support are welcome. For substantial API changes, open an issue describing the use case before implementing the change. Please follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Branches and pull requests

Each product version starts with a `release/X.Y.Z` branch created from protected `main`. Start a typed branch, such as `feat/date-picker` or `fix/slider-focus`, from that version branch and open your pull request against it. After contributions pass their checks and merge, the version branch opens a separate pull request into `main` and runs fresh checks against the current main baseline. Component, demo runtime, shared build, runtime dependency and license changes use this route.

Documentation and GitHub Pages changes may instead start a typed branch from `main` and target `main` directly. This exception is based on every changed file, not the branch name. It covers [UI.md](UI.md), the bilingual root README, contributing guide, code of conduct, security guide and changelog; Markdown under `docs/`; all files under `site/`; and `.github/workflows/documentation.yml`. Tests, CI and repository configuration also have a standalone maintenance route to `main`. Allowed paths are `.github/**`, `.githooks/**`, verification and release orchestration `.py`/`.sh` files directly under `scripts/`, the named repository settings `.editorconfig`, `.gitattributes`, `.gitignore`, `AGENTS.md` and `AGENTS.zh-CN.md`, and existing Android/iOS/KMP test source sets under `modules/ui/` or `demo/`. Maintenance runs the complete platform and publication checks; changes to automation or repository policy require maintainer approval. Mixed documentation and maintenance changes use that complete check lane. Changes outside these paths, including runtime sources, shared Gradle configuration, version catalogs and license files, must target a version branch. Site build and deployment changes still require policy review. This route updates the site without publishing Maven packages or demo artifacts.

Maintainers create version branches and merge reviewed pull requests through the GitHub Actions **Manage release branches** workflow (`branch-lifecycle.yml`). Use `operation=create` with `release_branch`, or `operation=merge` with `pull_request`. Passing checks do not automatically merge a pull request. The workflow verifies the current source and target revisions and uses a rebase merge.

After a purpose branch merges into its release branch, or a standalone maintenance branch merges into `main`, the project removes the source branch if it has not received additional commits. Version branches merged into `main` are retained and closed to further changes. Each new version begins on a new branch created from `main`.

Keep each pull request focused. Describe the resulting behavior, explain any compatibility impact, and list the validation actually performed. Include screenshots for visual changes and update both documentation languages when behavior changes.

## Commits

Write commit subjects, commit bodies, and pull request titles in English. Use scoped [Conventional Commits](https://www.conventionalcommits.org/), for example:

```text
fix(mobile): preserve slider focus during value updates
```

Use the project's public contribution identity for new commits:

```sh
git config --local user.name "IQuji Community"
git config --local user.email "community@iqu.lol"
git config --local core.hooksPath .githooks
```

Do not include personal contact information, local paths, credentials, device identifiers, or confidential information in commits, screenshots, logs, or release materials. Use fictional examples, reserved example domains, and relative paths. Preserve required copyright and license notices.

## Building and checking

The development toolchain uses JDK 25 and Node.js 26. Install the Android SDK specified by `gradle/libs.versions.toml`. iOS compilation and simulator tests require macOS and Xcode with the matching iOS SDK.

Run `bash scripts/preflight.sh` before committing to scan staged files for whitespace and public distribution issues. The required checks still inspect the full history.

Keep assets in the source set that uses them, such as `site/showcase/src/wasmJsMain/resources/` or `demo/src/main/res/`. Put guides in `docs/` and verification tools in `scripts/`. The staged and CI snapshot checks reject a top-level `resources` entry, regardless of case.

From the repository root:

```sh
python3 -m unittest discover -s scripts -p 'test_*.py'
python3 -m unittest discover -s .github/scripts -p 'test_*.py'
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

Build the documentation and its interactive previews together:

```sh
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```

Run `(cd site && npx playwright install chromium && npm run check:browser)` to verify all preset and mode combinations against the built Wasm previews. The site generates the guide, token tables and `design.json` from [UI.md](UI.md), native tokens and the component catalog. Follow the platform checks in the guide and report any checks you could not run.

## Required checks

GitHub checks the exact candidate commit and its merge result against the target branch independently. Product changes run platform builds, tests, publication checks and documentation checks at both stages. Test, CI and repository maintenance changes also run complete checks. A verified documentation and Pages contribution runs the Wasm showcase and site checks at both stages, without release credentials. File classification checks renames, file types and the complete contribution history; a temporary component change followed by a revert does not qualify for the standalone site route. Rebase standalone maintenance branches onto the current `main` before requesting checks.

Updates to either the candidate or target branch require fresh validation. A successful purpose-branch check cannot replace the later version-branch checks against `main`. Changes to build, deployment or gate policy require maintainer review.

The libraries and documentation must build using this repository and publicly available dependencies. Keep credentials in the appropriate protected GitHub environment, never in source or build output.

## Releases

A reviewed version branch merges into `main` to start a release. The version branch name, Gradle version and Maven metadata must agree. GitHub builds the merged revision, publishes signed libraries to Maven Central and deploys the documentation to GitHub Pages.

Demo publication is decided independently. The first release includes a signed Android APK and iOS Simulator framework. Later releases publish new demo artifacts only when the demo, libraries or runtime build inputs have changed since the latest successful demo release. A library-version-only change does not trigger a new demo download. When a demo is published, its version matches that library release. Standalone documentation and Pages merges do not start a package or demo release.

Published tags and package versions are immutable. Retrying a release verifies existing outputs and resumes incomplete steps without replacing a published version. Release credentials are available only to protected release jobs.

## Security and licensing

Report vulnerabilities privately using [SECURITY.md](SECURITY.md). Contributions are distributed under the project's [MPL-2.0 license](LICENSE). Include the provenance and license of any new dependency or bundled resource in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), with a matching Chinese explanation.
