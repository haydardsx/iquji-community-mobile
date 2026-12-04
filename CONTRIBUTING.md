# Contributing

[简体中文](CONTRIBUTING.zh-CN.md)

Contributions to components, documentation, accessibility, and platform support are welcome. For substantial API changes, open an issue describing the use case before implementing the change. Please follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Branches and pull requests

Start a typed branch, such as `feat/date-picker` or `fix/slider-focus`, from the target `release/X.Y.Z` branch. Open the pull request against that release branch. Documentation, build, and workflow changes follow the same route. Only a `release/X.Y.Z` pull request may target `main`.

Maintainers create version branches and merge reviewed pull requests through the GitHub Actions **Manage release branches** workflow (`branch-lifecycle.yml`). Use `operation=create` with `release_branch`, or `operation=merge` with `pull_request`. Passing checks do not automatically merge a pull request. The workflow verifies the current source and target revisions and uses a rebase merge.

After a pull request merges into its release branch, the project removes the source branch if it has not received additional commits. Released version branches are retained and closed to further changes. Each new version begins on a new branch created from `main`.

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

Check affected components in light and dark themes, at different text sizes, and with reduced motion. Verify touch targets, labels, focus behavior, and screen-reader descriptions where applicable. Do not mark checks as passed when they have not run.

## Required checks

GitHub checks the exact candidate commit and its merge result against the target branch. Both stages validate the contribution rules, public content, platform builds, tests, and documentation. Updates to either the candidate or target branch require fresh validation. Changes to the checks themselves require maintainer review.

The libraries and documentation must build using this repository and publicly available dependencies. Keep credentials in the appropriate protected GitHub environment, never in source or build output.

## Releases

A reviewed version branch merges into `main` to start a release. The version branch name, Gradle version, Maven metadata, and demo version must agree. GitHub builds the merged revision, publishes signed libraries to Maven Central, attaches the Android APK and iOS Simulator framework to the GitHub release, and deploys the documentation to GitHub Pages.

Published tags and package versions are immutable. Retrying a release verifies existing outputs and resumes incomplete steps without replacing a published version. Release credentials are available only to protected release jobs.

## Security and licensing

Report vulnerabilities privately using [SECURITY.md](SECURITY.md). Contributions are distributed under the project's [LGPL-3.0-or-later license](LICENSE). Include the provenance and license of any new dependency or bundled resource in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), with a matching Chinese explanation.
