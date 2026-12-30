# 发行记录

[English](CHANGELOG.md)

本文件记录各版本的重要变更。版本号遵循[语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

## [1.2.0] - 2026-12-30

- 六个模块统一版本。两种主题入口均通过预设派生自定义强调色和主操作色，既有风格 ID 和公开导入方式保持有效。
- 调节间距不缩小触控目标。大字保留行高，选择状态增加可见标记，输入错误和可调节控件补充辅助功能语义。
- 遵循系统动效偏好和 iOS 减少透明度设置。处理横向安全区，无法模糊时使用不透明表面。
- 升级完整包及单独声明的模块后重新编译应用，在两端复核自定义主色、大字、减少效果和浮层关闭行为。

## [0.3.1] - 2026-12-21

- 在 `theme` 中新增 16 种风格及明暗令牌。完整组件包已包含全部风格和五个基础模块。
- 支持全局主色、密度、0–24 dp 控件圆角、0–10 级阴影和材质设置，调整平滑曲线与面包屑圆角。减少透明度时可关闭玻璃效果。
- 预览站提供双语导航、九个可交互页面示例和 Kotlin 配置复制。切换外观保留输入与选择。
- 升级时重新编译使用方，并在穷举 `SurfaceStyle` 的 `when` 中加入 `Solid` 与 `Glass` 分支。

## [0.2.1] - 2026-12-05

### 新增

- 面向 Android 与 iOS 的六个 Compose Multiplatform UI 库：core、shape、blur、glass、theme 和 widgets。
- 表单、导航、集合、反馈与浮层组件，提供无障碍行为与共享设计令牌。
- 英文与简体中文文档，以及交互式 Compose Wasm 组件预览。
- 稳定签名的 Android demo APK 和 iOS Simulator arm64 framework，附校验和与接入说明。

### 调整

- 将全部 UI 库统一放入 `modules/ui/`，保持 Kotlin 包名、Android namespace 和 Maven 坐标不变。
- 项目采用 Mozilla Public License 2.0（MPL-2.0）；第三方材料继续遵守各自许可证。

### 发行自动化

- 经实际变更验证的测试、CI 和仓库维护可直接进入 `main`，保持完整检查与策略审阅，不发布制品版本或 demo。
- 通过独立的 GitHub App 检查验证候选提交及其与最新目标基线的集成结果。提交使用英文 Conventional Commits，已发行版本分支保留。
- 仅在匹配的 `release/X.Y.Z` 合入 `main` 后发布 Maven Central 制品；其他 main 更新不发包。
- 相比最近一次成功发布的 demo，只有 demo 或组件库运行代码、资源或相关构建配置发生变化时才发布新的 demo 下载。首个公开版本包含 demo；单独递增库版本号不会重新发布 demo。
- 文档变化独立通过 GitHub Pages 部署到 `community-mobile.iquji.com`。
