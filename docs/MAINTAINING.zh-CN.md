# Community Mobile 维护指南

[English](MAINTAINING.md)

## 分支与检查

在 `main` 上运行 **Manage release branches** 创建 `release/X.Y.Z`。贡献使用带类型的用途分支，目标为未封版的版本分支。两项 App 检查成功后，选择 `merge` 操作并填写 PR 编号。只有版本 PR 可以进入 `main`，文档与维护修改也遵循此路径。已发行版本分支永久保留并封版。用途分支合入后，只有当前提交仍等于已审源提交时才删除。

**Trusted mobile gates** 分别构建候选提交和它与当前目标基线的合并结果。检查策略取自受保护的 `main`，结果由仓库专用 App 签发。构建或门禁策略变更需要在策略审阅环境中获得维护者批准。PR 或基线变化后重新验证。**Validate mobile baseline** 也支持在 `main` 手动运行。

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

获准的 `release/X.Y.Z` PR 合入 `main` 后，**Release** 工作流核对精确合并修订，构建全部平台，在独立作业签名，创建不可改指标签，发布 Central 并验证独立消费工程，最后发布 demo 下载和文档站。没有匹配版本合并记录的 main 推送不会发包。

Android `versionCode` 为 `major × 1,000,000 + minor × 1,000 + patch`；minor、patch 必须小于 1,000，major 最大为 2,099。每次发行递增版本。iOS 下载项是需要宿主应用的 arm64 Simulator framework，并非可安装 App。

失败后优先重跑失败作业。手动运行 **Release** 时可填写已合入 main 的 SHA。恢复流程复用首次签名的制品，并将清单保存在草稿发行中；不覆盖标签、Maven 坐标或发行附件。原始签名构建制品保留 90 天，发行完成前应另存归档副本。已完成发行可从 GitHub Releases 恢复 demo 附件。

Central 上传中断时可能无法判断是否成功。先在 Portal 核对以版本和提交命名的部署，再将部署 UUID 补入草稿状态，不能盲目重传。Central 校验失败时先检查报告；已发布版本不能替换。重跑旧版本不会覆盖最新文档站。
