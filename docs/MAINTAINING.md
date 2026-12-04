# Maintaining Community Mobile

[简体中文](MAINTAINING.zh-CN.md)

## Branches and checks

Use **Manage release branches** on `main` to create `release/X.Y.Z`. Contributions use typed branches and target an open release branch. Select the `merge` operation with a PR number after both App checks succeed. A release PR is the only route into `main`; documentation and maintenance changes follow the same route. Published release branches remain sealed. Merged contribution branches are removed only when their current commit still matches the reviewed source.

**Trusted mobile gates** builds the candidate and the merge with the current target independently. It uses the policy from protected `main`, and its App signs both results. Changes to build or gate policy require approval in the policy review environment. Changing a PR or its baseline requires a new run. **Validate mobile baseline** also supports a manual run on `main`.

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

The **Release** workflow runs after an approved `release/X.Y.Z` PR merges into `main`. It validates that exact merge, builds every platform, signs in a separate job, creates an immutable version tag, publishes to Central, verifies an independent consumer, publishes demo downloads, and deploys the documentation. A main push without a matching release merge does not publish.

Android `versionCode` is `major × 1,000,000 + minor × 1,000 + patch`; minor and patch must be below 1,000, and major at most 2,099. Version numbers increase on each release. The iOS download is an arm64 Simulator framework requiring an application host, not an installable app.

Rerun failed jobs to resume. A manual **Release** run accepts a previously merged main SHA. Recovery reuses the original signed artifact and records its manifest in the draft release. Existing tags, Maven coordinates, and release assets are never overwritten. Original signed build artifacts are retained for 90 days; retain an archival copy until publication is complete. Completed releases can recover demo assets from GitHub Releases.

An interrupted Central upload can have an unknown outcome. Inspect the deployment named for the version and commit in Central Portal before retrying; reconcile its deployment UUID in the draft state rather than uploading again. A failed Central validation requires diagnosing the report. A version already published to Central cannot be replaced. An older release retry does not replace the latest documentation site.
