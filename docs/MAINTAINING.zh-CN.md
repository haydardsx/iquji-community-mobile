# Community Mobile 维护指南

[English](MAINTAINING.md)

## 分支与检查

在受保护的 `main` 上运行 **Manage release branches** 创建 `release/X.Y.Z`。产品贡献从该版本分支创建带类型的用途分支，并向版本分支提交 PR。贡献合入后，版本分支再向 `main` 提交独立 PR。用途 PR 和版本 PR 都必须针对各自目标基线重新执行候选检查与集成检查。两项 App 检查成功后，选择 `merge` 操作并填写 PR 编号。

文档与 GitHub Pages 使用独立路径：从 `main` 创建用途分支并向 `main` 提交 PR。全部改动必须限定在根目录的双语 `README`、`CONTRIBUTING`、`CODE_OF_CONDUCT`、`SECURITY`、`CHANGELOG` Markdown 文件，`docs/` 下的 Markdown、`site/**`，或 `.github/workflows/documentation.yml`。可信策略核对重命名前后的路径、普通文件类型以及每个提交。测试、CI 与仓库配置还可使用下述独立维护通道；组件和 demo 运行时代码、共享 Gradle 配置、运行时依赖目录、项目版本与许可仍须经过版本分支。分支名称本身不能授权此例外。

已合入 `main` 的版本分支永久保留并封版。已合入的用途分支，包括独立站点分支，只有当前提交仍等于已审源提交时才删除。清理使用 Git SHA 租约，绝不删除版本分支。

**Trusted mobile gates** 在 Linux 上分别检查候选提交及其与当前目标基线的合并结果。两项检查都使用受保护的 `main` 策略，核对提交历史、内容公开性、站点锁文件、Python 语法和策略用例，结果由专用 App 签发。站点构建代码、依赖、部署工作流及门禁策略改动仍须维护者审批。PR 或基线变化后重新检查。

在受保护的 `main` 上，**Release** 对精确发行修订执行完整构建和验收，通过后方可签名、打标。手动恢复时执行同样的检查。其他主线推送通过 **Validate mobile baseline** 运行完整平台与制品检查。只有核验为纯文档且未涉及构建或策略的改动才跳过平台构建。**Documentation** 在独立部署前检查 Wasm showcase 和站点。也可以在 `main` 手动运行 **Validate mobile baseline** 复验全部平台。

## GitHub 配置

创建仅安装到本仓的 GitHub App，授予 Contents、Pull requests、Commit statuses 写权限，以及 Actions 和 Metadata 读权限。设置仓库变量 `GATE_APP_ID`、`GATE_APP_BOT_LOGIN`。`GATE_APP_PRIVATE_KEY` 仅保存在 `gate-signing`、`branch-management` 环境中。

生成配置预览：

```sh
python3 .github/scripts/configure_github.py --app-id APP_ID --reviewer-id REVIEWER_USER_ID
```

默认仅预览。获授权的管理员可添加 `--apply` 配置规则、Actions 策略与环境。管理令牌仅用于初始化配置，日常分支操作使用仓库 App。关闭仓库的全局自动删除分支设置。

GitHub 默认阻止公开仓的 `pull_request_target`，只有适用的 Actions 事件策略明确允许后才能运行。配置会添加 **Trusted pull request gate dispatcher**，仅匹配 `.github/workflows/gate-request.yml`，允许 `pull_request_target` 和 `push`。此入口只读取 PR 元数据并调度 `main` 上的可信工作流，不检出或执行候选代码；其他工作流继续遵守 GitHub 的默认事件策略。重复配置按名称更新本仓策略，不修改继承或无关策略。参见 [GitHub 事件策略说明](https://docs.github.com/en/actions/reference/security/securely-using-pull_request_target#default-policy-for-pull_request_target)。

以下环境仅允许 `main` 分支进入：

| 环境 | Secrets |
| --- | --- |
| `gate-signing`、`branch-management` | `GATE_APP_PRIVATE_KEY` |
| `gate-policy-review` | 无秘密，需维护者审批 |
| `gate-unprivileged` | 无秘密 |
| `release-signing` | `SIGNING_KEY`、`SIGNING_PASSWORD`、`ANDROID_KEYSTORE_BASE64`、`ANDROID_KEYSTORE_PASSWORD`、`ANDROID_KEY_ALIAS`、`ANDROID_KEY_PASSWORD` |
| `maven-central` | `CENTRAL_USERNAME`、`CENTRAL_PASSWORD` |
| `github-pages` | 无额外秘密 |

Central 账号必须拥有 `com.iquji` 命名空间权限。PGP 签名身份使用 `IQuji Community <community@iqu.lol>`，公钥上传到 Central 支持的公钥服务器。签名密钥的加密备份与源码、发行附件分开保存。Pages 使用 GitHub Actions、域名 `community-mobile.iquji.com`，并开启 HTTPS。

## 发行与恢复

获准的 `release/X.Y.Z` PR 合入 `main` 后，**Release** 工作流核对精确合并修订，构建全部平台，在独立作业签名，创建不可改指标签，发布 Central 并验证独立消费工程。Demo 是否发布独立判断：首次发行，或 demo、模块和运行构建输入相对最近一次成功 demo 发行发生变化时才发布。比较版本目录时忽略仅库版本号的变化。只有比较结果要求新 demo 时才发布 Android APK 与 iOS Simulator framework，之后部署文档站。

独立文档工作流核对已合入的文档或 Pages PR 的精确修订，再部署站点输出；不发布 Maven 包、不创建版本标签，也不发布 demo 制品。版本发行和独立站点部署共用部署锁，并在部署前立即核对当前 main SHA，避免旧任务覆盖新站点。没有匹配版本合并记录的 main 推送不能发包。

Android `versionCode` 为 `major × 1,000,000 + minor × 1,000 + patch`；minor、patch 必须小于 1,000，major 最大为 2,099。每次发行递增版本。iOS 下载项是需要宿主应用的 arm64 Simulator framework，并非可安装 App。

失败后优先重跑失败作业。手动运行 **Release** 时可填写已合入 main 的 SHA。恢复流程复用首次签名的制品，并将清单保存在草稿发行中；不覆盖标签、Maven 坐标或发行附件。原始签名构建制品保留 90 天，发行完成前应另存归档副本。已完成发行可从 GitHub Releases 恢复 demo 附件。

若签名作业需要重新执行，选择 **Re-run all jobs** 以刷新恢复快照。可信前置作业读取草稿发行状态，并将快照绑定到当前工作流运行及重试次数；签名作业保持仓库只读权限，拒绝旧次数的快照。Central 或 demo 作业失败时，可单独恢复失败作业，无需重跑已成功的签名。

Central 上传中断时可能无法判断是否成功。先在 Portal 核对以版本和提交命名的部署，再将部署 UUID 补入草稿状态，不能盲目重传。Central 校验失败时先检查报告；已发布版本不能替换。重跑旧版本不会覆盖最新文档站。

## 独立维护判定

测试、CI 与仓库配置也可直接 PR 到 `main`：仅允许 `.github/**`、`.githooks/**`、`scripts/` 直属的验证与发行编排 `.py`/`.sh` 文件、`gate_policy.py` 明确列出的根级仓库设置，以及 `modules/ui/`、`demo/` 下已有命名的测试源集。维护通道执行两次快速检查，自动化与仓库策略还需审阅。核心源码、demo 运行时、共享 Gradle 配置、运行时版本目录及许可证不在例外范围内。

所有独立维护合入均不创建制品版本，也不发布 demo；纯测试或 CI 修改不部署 Pages。包含文档或站点改动时，只执行独立站点部署。每次变更仍须基于最新 `main`，同时检查重命名、文件类型及完整提交历史。
