# 贡献指南

[English](CONTRIBUTING.md)

欢迎改进组件、文档、无障碍能力和平台支持。涉及较大的 API 变更时，请先通过 issue 说明使用场景，再开展实现。参与时请遵守[行为准则](CODE_OF_CONDUCT.zh-CN.md)。

## 分支与 PR

每个产品版本先从受保护的 `main` 创建 `release/X.Y.Z`。再从该版本分支创建带类型的用途分支，例如 `feat/date-picker` 或 `fix/slider-focus`，向版本分支提交 PR。用途分支通过检查并合入后，版本分支再向 `main` 提交独立 PR，针对最新 main 基线重新验证。组件、demo 运行时、共享构建、运行时依赖与许可改动采用此路径。

文档与 GitHub Pages 改动可以从 `main` 创建用途分支并直接向 `main` 提交 PR。此例外依据每个实际改动文件判断，不依赖分支名称。允许范围为根目录的 [UI.md](UI.md)、双语 README、贡献指南、行为准则、安全指南和变更日志，`docs/` 下的 Markdown、`site/` 下的全部文件，以及 `.github/workflows/documentation.yml`。测试、CI 与仓库配置按下述非发版维护通道执行完整检查；如果混入核心源码、demo 运行时、共享 Gradle 配置、运行时依赖或许可，仍须向版本分支提交。站点构建与部署改动仍需策略审阅。此路径只更新站点，不发布 Maven 包或 demo 制品。

维护者通过 GitHub Actions 的 **Manage release branches** 工作流（`branch-lifecycle.yml`）创建版本分支和合并通过审查的 PR。创建时使用 `operation=create` 与 `release_branch`，合并时使用 `operation=merge` 与 `pull_request`。检查通过后不会自动合并；工作流会再次核对当前源提交与目标提交，再执行 rebase 合并。

用途分支合入版本分支，或独立维护分支合入 `main` 后，如果没有新的提交，项目将删除该用途分支。已合入 `main` 的版本分支保留并停止接收改动。每个新版本都从 `main` 创建新的版本分支。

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

提交前运行 `bash scripts/preflight.sh`，检查暂存文件中的空白符问题和不适合公开的内容。合并门禁仍会检查完整历史。

资源放在使用它的源集内，例如 `site/showcase/src/wasmJsMain/resources/` 或 `demo/src/main/res/`。指南放入 `docs/`，验证工具放入 `scripts/`。暂存和 CI 快照检查都会拒绝仓库根目录下名为 `resources` 的文件或目录，大小写变体同样禁止。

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

执行 `(cd site && npx playwright install chromium && npm run check:browser)`，在构建后的 Wasm 预览中验证各风格与明暗模式组合。站点从 [UI.md](UI.md#组件使用规范)、原生令牌和组件目录生成使用规范、令牌表和 `design.json`。按规范完成平台验收，并列明未执行的项目。

## 必需检查

GitHub 独立检查候选提交，以及该提交与目标分支的合并结果。产品改动在两个阶段执行平台构建、测试、制品检查与文档检查。确认只涉及文档与 Pages 的贡献，在两个阶段执行 Wasm showcase 和站点检查，均不提供发行凭据。文件分类同时核对重命名、文件类型和完整贡献历史；先修改组件再回退的提交不能使用独立站点路径。文档与 Pages 分支请求检查前，先 rebase 到最新 `main`。

候选提交或目标分支更新后，需要重新验证。用途分支检查成功不能替代版本分支合入 `main` 前的再次检查。构建、部署或门禁策略改动需要维护者审阅。

库与文档必须使用本仓和公开依赖完成构建。凭据仅存放在相应的受保护 GitHub 环境中，不得进入源码或构建产物。

## 发行

通过审查的版本分支合入 `main` 后启动发行。版本分支名称、Gradle 版本和 Maven 元数据必须一致。GitHub 构建合并后的修订，将签名库发布到 Maven Central，并将文档部署到 GitHub Pages。

Demo 是否发布独立判断。首次发行包含签名 Android APK 与 iOS Simulator framework；后续只有 demo、库或运行构建输入相对最近一次成功 demo 发行发生变化时，才发布新的 demo 制品。仅修改库版本号不会产生新的 demo 下载。发布 demo 时，其版本与本次库发行一致。独立的文档与 Pages 合并不会启动库或 demo 发行。

已发布的标签与包版本不可变。重试发行时验证既有产物并恢复未完成步骤，不替换已发布版本。发行凭据仅供受保护的发布作业使用。

## 安全与许可

漏洞按[安全政策](SECURITY.zh-CN.md)私下报告。贡献按项目的 [MPL-2.0 许可证](LICENSE)分发。新增依赖或随附资源时，在[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)中记录来源与许可，并提供对应的英文说明。

## 非发版维护通道

测试、CI 和仓库配置可从 `main` 创建用途分支，直接向 `main` 提 PR。允许范围为 `.github/**`、`.githooks/**`、`scripts/` 直属的验证与发行编排 `.py`/`.sh` 文件、`.editorconfig`、`.gitattributes`、`.gitignore`、双语 `AGENTS`，以及 `modules/ui/` 与 `demo/` 下已有命名的 Android、iOS、KMP 测试源集。实际 diff、重命名两端和每次提交都必须符合范围，不能靠分支名称放行。

维护通道执行完整平台与制品验证；自动化和仓库策略修改还需维护者审阅。混合文档与维护修改执行完整检查。运行时代码、共享 Gradle 构建配置、运行时依赖版本目录与许可证仍须进入版本分支。维护合入不会发 Maven 或 demo 制品；包含文档或 Pages 改动时独立部署站点。
