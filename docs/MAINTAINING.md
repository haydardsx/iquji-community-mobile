# Maintaining Community Mobile

[简体中文](MAINTAINING.zh-CN.md)

## Branches and checks

Use **Manage release branches** on protected `main` to create `release/X.Y.Z`. Product contributions start typed branches from that version branch and target it in their pull requests. After those contributions merge, open a separate release PR into `main`. Both the contribution PR and the release PR require fresh candidate and integration checks against their respective target baselines. Select the `merge` operation with a PR number after both App checks succeed.

Documentation and GitHub Pages have a separate route: start a typed branch from `main` and target `main`. The complete change must stay within the bilingual root `README`, `CONTRIBUTING`, `CODE_OF_CONDUCT`, `SECURITY` and `CHANGELOG` Markdown files, Markdown under `docs/`, `site/**`, or `.github/workflows/documentation.yml`. The trusted policy checks both sides of renames, regular file types and every commit. Tests, CI and repository configuration may also target `main` after actual-diff classification. This maintenance lane requires both quick checks. It permits `.github/**`, `.githooks/**`, direct `scripts/*.py` and `scripts/*.sh` verification and release tooling, the explicitly listed root repository settings in `gate_policy.py`, and Android/iOS/KMP test source sets under `modules/ui/` and `demo/`. Automation and repository configuration changes require policy review. Component and demo runtime code, shared Gradle build files, runtime dependency catalogs, project versions and licenses still go through a version branch. Branch naming alone never authorizes the exception.

Version branches merged into `main` remain sealed. Merged purpose branches, including standalone site branches, are removed only when their current commit still matches the reviewed source. The cleanup uses a Git SHA lease and never deletes version branches.

**Trusted mobile gates** checks the exact candidate and its merge against the current target independently on Linux. Both jobs use protected `main` policy to check history, public content, the site lockfile, Python syntax and policy tests. The App signs both results. Changes to site build code, dependencies, deployment workflows or gate policy still require review. Changes to the PR or its baseline trigger fresh checks.

On protected `main`, **Release** builds and checks the exact release revision before signing and tagging, including manual recovery runs. Other main pushes use **Validate mobile baseline** for full platform and publication checks. Only verified documentation changes without build or policy updates can skip this build. **Documentation** checks the Wasm showcase and site before a standalone deployment. Run **Validate mobile baseline** manually on `main` to repeat the full build.

## GitHub configuration

Install a dedicated GitHub App on this repository only, with Contents, Pull requests and Commit statuses write permissions, Actions read, and Metadata read. Set repository variables `GATE_APP_ID` and `GATE_APP_BOT_LOGIN`. Store `GATE_APP_PRIVATE_KEY` only in `gate-signing` and `branch-management` environments.

Generate the configuration preview with:

```sh
python3 .github/scripts/configure_github.py --app-id APP_ID --reviewer-id REVIEWER_USER_ID
```

The command is a dry run. Authorized administrators can add `--apply` to configure rules, Actions policies and environments. Use a GitHub administrative token only for setup. Routine branch operations use the repository App. Keep the repository's automatic branch deletion disabled.

GitHub blocks `pull_request_target` in public repositories unless an applicable Actions event policy explicitly permits it. The configuration adds **Trusted pull request gate dispatcher**, scoped only to `.github/workflows/gate-request.yml`, allowing `pull_request_target` and `push`. This entry point only reads pull request metadata and dispatches the trusted workflow on `main`; it never checks out or executes candidate code. Other workflows retain GitHub's default event policy. Reapplying the configuration updates the named repository policy without changing inherited or unrelated policies. See [GitHub's event policy guidance](https://docs.github.com/en/actions/reference/security/securely-using-pull_request_target#default-policy-for-pull_request_target).

Configure the following protected environments; only the `main` branch may enter them:

| Environment | Secrets |
| --- | --- |
| `gate-signing`, `branch-management` | `GATE_APP_PRIVATE_KEY` |
| `gate-policy-review` | No secrets; maintainer approval |
| `gate-unprivileged` | No secrets |
| `release-signing` | `SIGNING_KEY`, `SIGNING_PASSWORD`, `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` |
| `maven-central` | `CENTRAL_USERNAME`, `CENTRAL_PASSWORD` |
| `github-pages` | No additional secrets |

The Central account must control the `com.iquji` namespace. PGP signing identity is `IQuji Community <community@iqu.lol>`; publish the public key through a Central-supported key server. Keep encrypted signing-key backups separately from source and release attachments. Configure Pages to use GitHub Actions, the domain `community-mobile.iquji.com`, and HTTPS.

## Releases and recovery

The **Release** workflow runs after an approved `release/X.Y.Z` PR merges into `main`. It validates that exact merge, builds every platform, signs in a separate job, creates an immutable version tag, publishes to Central and verifies an independent consumer. Demo publication is independent: publish on the first release, or when demo, module or runtime build inputs differ from the latest successful demo release. Compare the version catalog without its library-version-only change. Publish the Android APK and iOS Simulator framework only when that comparison requires new demo artifacts, then deploy the documentation.

Standalone maintenance merges never create a package version or demo release. Maintenance without documentation or Pages changes also skips deployment; mixed maintenance and site updates deploy only the site. The standalone documentation workflow validates the exact merged documentation or Pages PR and deploys its site output. It does not publish Maven packages, create a version tag or publish demo artifacts. Release and standalone site deployments share a deployment lock and check the current main SHA immediately before deploying, so an older job cannot replace a newer site. A main push without a matching release merge cannot publish packages.

Android `versionCode` is `major × 1,000,000 + minor × 1,000 + patch`; minor and patch must be below 1,000, and major at most 2,099. Version numbers increase on each release. The iOS download is an arm64 Simulator framework requiring an application host, not an installable app.

Rerun failed jobs to resume. A manual **Release** run accepts a previously merged main SHA. Recovery reuses the original signed artifact and records its manifest in the draft release. Existing tags, Maven coordinates, and release assets are never overwritten. Original signed build artifacts are retained for 90 days; retain an archival copy until publication is complete. Completed releases can recover demo assets from GitHub Releases.

If the signing job must run again, select **Re-run all jobs** to refresh the recovery snapshot. The trusted context job reads draft release state and binds the snapshot to the workflow run and attempt. The signing job keeps read-only repository access and rejects a snapshot from an earlier attempt. Failed Central or demo jobs can resume without rerunning successful signing.

An interrupted Central upload can have an unknown outcome. Inspect the deployment named for the version and commit in Central Portal before retrying; reconcile its deployment UUID in the draft state rather than uploading again. A failed Central validation requires diagnosing the report. A version already published to Central cannot be replaced. An older release retry does not replace the latest documentation site.
