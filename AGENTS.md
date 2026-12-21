# Repository guidance

[简体中文](AGENTS.zh-CN.md)

This repository contains the public Community Mobile UI libraries, demo and documentation site. Dependencies must be available from public sources. Keep source, examples, commits, metadata and release artifacts suitable for public distribution.

Read [UI.md](UI.md) before changing components, examples or themes.

Use English Conventional Commit messages with the `mobile` scope and the project identity `IQuji Community <community@iqu.lol>`. Public documentation defaults to English with a corresponding Simplified Chinese version. New implementation comments use precise Chinese; retain formal technical identifiers.

Rebase merges performed by the dedicated repository App may use that App as the committer. The author must remain the project identity; other bot identities are not accepted.

Preserve public Kotlin packages and Maven coordinates unless an API change is explicitly requested. Libraries live under `modules/ui/`. Follow [CONTRIBUTING.md](CONTRIBUTING.md) and [the maintenance guide](docs/MAINTAINING.md) for branch routing and release checks. Never commit credentials, local machine information, logs, generated outputs or dependency caches. Use fictional examples and preserve legal attribution.
