# Repository guidance

[简体中文](AGENTS.zh-CN.md)

This repository contains the public Community Mobile UI libraries, demo and documentation site. Dependencies must be available from public sources. Keep source, examples, commits, metadata and release artifacts suitable for public distribution.

Read [UI.md](UI.md) before changing components, examples or themes.

Use English Conventional Commit messages with the `mobile` scope and the project identity `IQuji Community <community@iqu.lol>`. Public documentation defaults to English with a corresponding Simplified Chinese version. New implementation comments use precise Chinese; retain formal technical identifiers.

Rebase merges performed by the dedicated repository App may use that App as the committer. The author must remain the project identity; other bot identities are not accepted.

Preserve public Kotlin packages and Maven coordinates unless an API change is explicitly requested. Libraries live under `modules/ui/`. Follow [CONTRIBUTING.md](CONTRIBUTING.md) and [the maintenance guide](docs/MAINTAINING.md) for branch routing and release checks. Never commit credentials, local machine information, logs, generated outputs or dependency caches. Use fictional examples and preserve legal attribution.

## Source organization

Keep each file focused on a coherent responsibility within its domain. There is no line limit. For a changed source file over 600 lines, agents should assess responsibilities, internal structure and maintainability. Over 800 lines, look closely for mixed concerns, excessive coupling and unclear organization. Over 1000 lines, review the structure before merging. A cohesive file with clear responsibilities may stay intact.

Split files only when the result clarifies responsibilities, improves maintenance or enables reuse. Avoid mechanical splits, names based only on sequence or size such as `part2` and `part3`, unnecessary abstractions, indirection and fragmentation. File counts, average lengths and maximum lengths are never quality metrics. CI review reminders never block a build on length alone.
