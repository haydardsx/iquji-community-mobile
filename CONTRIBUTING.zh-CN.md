# 贡献指南

[English](CONTRIBUTING.md)

欢迎改进组件、文档、无障碍能力和平台支持。涉及较大的 API 变更时，请先通过 issue 说明使用场景，再开展实现。参与时请遵守[行为准则](CODE_OF_CONDUCT.zh-CN.md)。

## 分支与 PR

从目标 `release/X.Y.Z` 分支创建带类型的用途分支，例如 `feat/date-picker` 或 `fix/slider-focus`，然后向该版本分支提交 PR。文档、构建和工作流改动采用相同路径。只有 `release/X.Y.Z` 分支的 PR 可以合入 `main`。

维护者通过 GitHub Actions 的 **Manage release branches** 工作流（`branch-lifecycle.yml`）创建版本分支和合并通过审查的 PR。创建时使用 `operation=create` 与 `release_branch`，合并时使用 `operation=merge` 与 `pull_request`。检查通过后不会自动合并；工作流会再次核对当前源提交与目标提交，再执行 rebase 合并。

用途分支合入版本分支后，如果没有新的提交，项目将删除该用途分支。已发行的版本分支保留并停止接收改动。每个新版本都从 `main` 创建新的版本分支。

每个 PR 聚焦一个明确问题，描述最终行为、兼容性影响及实际完成的验证。视觉改动附上截图，行为变化同步更新英文与中文文档。

## 提交规范

提交标题、提交正文与 PR 标题必须使用英文。采用带 scope 的 [Conventional Commits](https://www.conventionalcommits.org/)，例如：

```text
fix(mobile): preserve slider focus during value updates
```

新增提交使用项目公开贡献身份：

```sh
git config --local user.name "IQuji Community"
git config --local user.email "community@iqu.lol"
git config --local core.hooksPath .githooks
```

不得在提交、截图、日志或发行材料中包含个人联系方式、本机路径、凭据、设备标识或机密信息。示例使用虚构数据、保留的示例域名和相对路径。保留必要的版权与许可声明。

## 构建与检查

开发工具链使用 JDK 25 和 Node.js 26。按照 `gradle/libs.versions.toml` 安装 Android SDK。iOS 编译与模拟器测试需要 macOS、Xcode 和匹配的 iOS SDK。

在仓库根目录执行：

```sh
python3 -m unittest discover -s scripts -p 'test_*.py'
python3 -m unittest discover -s .github/scripts -p 'test_*.py'
./gradlew testAndroidHostTest publishAllPublicationsToLocalVerificationRepository
python3 scripts/check_publication.py build/maven-repository
./gradlew :demo:assembleDebug
./gradlew :demo:shared:linkDebugFrameworkIosSimulatorArm64
```

文档与交互预览需要一起构建：

```sh
bash site/build-showcase.sh
npm --prefix site ci
npm --prefix site run build
npm --prefix site run check
```

在浅色、深色主题、不同文字大小及减少动态效果的设置下检查受影响组件。根据组件能力验证触控区域、标签、焦点行为和屏幕阅读器描述。未执行的检查不得标为通过。

## 必需检查

GitHub 分别检查候选提交，以及该提交与目标分支的合并结果。两个阶段验证贡献规范、公开内容、平台构建、测试和文档。候选提交或目标分支更新后，需要重新验证。检查逻辑本身的改动需要维护者审阅。

库与文档必须使用本仓和公开依赖完成构建。凭据仅存放在相应的受保护 GitHub 环境中，不得进入源码或构建产物。

## 发行

通过审查的版本分支合入 `main` 后启动发行。版本分支名称、Gradle 版本、Maven 元数据和 demo 版本必须一致。GitHub 构建合并后的修订，将签名库发布到 Maven Central，将 Android APK 与 iOS Simulator framework 附加到 GitHub Release，并将文档部署到 GitHub Pages。

已发布的标签与包版本不可变。重试发行时验证既有产物并恢复未完成步骤，不替换已发布版本。发行凭据仅供受保护的发布作业使用。

## 安全与许可

漏洞按[安全政策](SECURITY.zh-CN.md)私下报告。贡献按项目的 [LGPL-3.0-or-later 许可证](LICENSE)分发。新增依赖或随附资源时，在[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)中记录来源与许可，并提供对应的英文说明。
