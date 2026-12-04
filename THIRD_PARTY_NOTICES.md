# Third-party notices

[简体中文](THIRD_PARTY_NOTICES.zh-CN.md)

The following third-party materials retain their own licenses. These notices supplement the project's [LGPL-3.0-or-later license](LICENSE).

## Gradle

The Gradle wrapper and its launch scripts come from [Gradle](https://github.com/gradle/gradle) under the [Apache License 2.0](licenses/Apache-2.0.txt). Gradle copyright notices are retained in the supplied files.

## Noto Sans CJK SC

The interactive showcase includes `site/showcase/src/wasmJsMain/resources/noto-sans-sc.otf`. The font is Noto Sans CJK SC, copyright `(c) 2014-2021 Adobe`, with the reserved font name `Source`. It is distributed under the [SIL Open Font License 1.1](licenses/OFL-1.1.txt), rather than the project's LGPL license.

The license text comes from the [official Noto CJK repository](https://github.com/notofonts/noto-cjk/blob/main/Sans/LICENSE). The adjacent `noto-sans-sc.LICENSE.txt` contains the font copyright and full license. The showcase build copies this file alongside the font into `showcase/`; retain it when distributing or repackaging those resources.

## Build dependencies

Gradle and npm dependencies are declared in `gradle/libs.versions.toml`, the module build files, and `site/package-lock.json`. Their respective license terms continue to apply. Preserve applicable notices when distributing applications or bundles that include them.
