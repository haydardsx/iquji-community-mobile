# 仓库协作规则

[English](AGENTS.md)

本仓维护公开的 Community Mobile UI 组件库、demo 与文档站。依赖必须来自公开来源，源码、示例、提交、元数据和发行制品均须适合公开分发。

修改组件、示例或主题前阅读[组件使用规范](UI.md#组件使用规范)。

提交说明使用英文、带 `mobile` scope 的 Conventional Commits，项目身份使用 `IQuji Community <community@iqu.lol>`。公开文档默认英文，并提供对应简体中文版。新增实现注释使用准确中文，正式技术标识保留原写法。

专用于本仓的 App 执行 rebase 合并时，可由该 App 作为提交者；作者必须保留项目身份，不接受其他机器人身份。

除非明确要求 API 调整，否则保留 Kotlin 包名和 Maven 坐标。库模块位于 `modules/ui/`。分支路由与发行验证遵循[贡献指南](CONTRIBUTING.zh-CN.md)和[维护指南](docs/MAINTAINING.zh-CN.md)。不得提交凭据、本机信息、日志、生成物或依赖缓存。示例使用虚构数据，保留合法署名。
