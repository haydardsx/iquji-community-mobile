# 第三方声明

[English](THIRD_PARTY_NOTICES.md)

以下第三方材料保留各自的许可证。本声明补充项目的 [LGPL-3.0-or-later 许可证](LICENSE)。

## Gradle

Gradle wrapper 与启动脚本来自 [Gradle](https://github.com/gradle/gradle)，按 [Apache License 2.0](licenses/Apache-2.0.txt) 分发。随附文件保留 Gradle 版权声明。

## Noto Sans CJK SC

交互预览随附 `site/showcase/src/wasmJsMain/resources/noto-sans-sc.otf`，字体名称为 Noto Sans CJK SC，版权为 `(c) 2014-2021 Adobe`，保留字体名称为 `Source`。字体按 [SIL Open Font License 1.1](licenses/OFL-1.1.txt) 分发，不适用本项目的 LGPL 许可证。

许可正文取自 [Noto CJK 官方仓库](https://github.com/notofonts/noto-cjk/blob/main/Sans/LICENSE)。相邻的 `noto-sans-sc.LICENSE.txt` 保留字体版权和完整许可。预览站构建时将该文件与字体一起复制到 `showcase/`，分发或重新打包这些资源时必须保留。

## 构建依赖

Gradle 与 npm 依赖声明在 `gradle/libs.versions.toml`、各模块构建文件和 `site/package-lock.json` 中，各依赖仍适用其自身许可证。分发包含这些依赖的应用或归档时，请保留相应声明。
