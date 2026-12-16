# GitHub Publication and Protection Setup

Last updated: 2026-12-16 (after PR #3 CI fix and PR #1 Art integration were merged into `develop`).

## Current status

| Item | State | Evidence |
|---|---|---|
| Repository | `Mykyta-riabchenko/HEXBOUND`, **public** (owner changed visibility from private to public on 2026-12-16) | GitHub API `visibility=public` |
| Default branch | `develop` | GitHub API `default_branch=develop` |
| Remote branches | `main`, `develop`, all eight `agent/*` branches, plus task branches pushed by their owners (e.g. `task/ART-01-vector-pipeline`; task branches are deleted or left as history after merge per convention) | `git ls-remote --heads origin` |
| Branch protection `develop` | **Applied** (classic protection) | `GET /repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection` |
| Branch protection `main` | **Applied** (classic protection) | `GET /repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection` |
| Required review | 0 approvals while `Mykyta-riabchenko` is the only account with write access (see note below) | protection payload |
| Force pushes / deletions | Blocked on `develop` and `main` | protection payload |
| Required status check | **Temporarily not enforced** (`contexts: []`) until a green `unit-tests` run exists on the baseline; PR-only merge, conversation resolution and enforcement are active | protection payload |
| GitHub Actions | Enabled; `Android CI` workflow active; job/check name `unit-tests` | `GET /repos/.../actions/workflows` |
| CI green on baseline | **No** — the workflow environment is fixed (all setup steps pass on GitHub), but the preserved WIP `ClassKitsTest` still fails 8 of 41 unit tests (see CI history below) | workflow run logs |

### What was applied programmatically

Using the stored GitHub credential of `Mykyta-riabchenko` (no token is stored in the repository):

1. `PATCH /repos/Mykyta-riabchenko/HEXBOUND` with `{"default_branch":"develop"}` — the remote was created with `task/ART-01-vector-pipeline` as HEAD after the first push; default is now the integration branch.
2. `PUT /repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection` and `.../branches/main/protection` with `.github/branch-protection/develop.json` and `main.json`.
3. `PATCH .../required_status_checks` with `{"strict":true,"contexts":[]}` on both branches while the baseline tests are being repaired; `unit-tests` will be re-added with the same endpoint once a green run exists.

When the repository was private on GitHub Free, every protection/ruleset API call returned HTTP 403: `"Upgrade to GitHub Pro or make this repository public to enable this feature."` The owner then made the repository public, and the same calls returned HTTP 200.

### CI history

| When | Run | Result |
|---|---|---|
| Bootstrap, private repo | pushes of `main`/`develop`/`agent/*` at `55098c3` | no workflow was registered and no run was created |
| 2026-12-15T23:45Z | temporary probe workflow on `task/INF-02-ci-probe` (branch deleted afterwards) | Probe passed: confirms Actions runners/minutes work |
| 2026-12-15T23:46Z | `Android CI` run 1 (PR #1, Art) and run 2 (PR #2, closed probe) | Failed at step `Set up Android SDK`: `android-actions/setup-android@v3` ran `sdkmanager tools`, which failed with `Warning: Failed to find package 'tools'` |
| 2026-12-16 | PR #3, run `49678144347` (`task/INF-02-ci-workflow`, `aef5ea6`) | **Environment steps all passed** (SDK locate, licenses, build-tools 36.0.0 + platform 37 install, Gradle setup); tests ran: **41 tests completed, 8 failed**, all `ClassKitsTest` baseline WIP. PR #3 merged into `develop` as `5988e34`. |
| 2026-12-16 | PR #1 (Art, `f631b3c`) | Merged into `develop` as `a00c0c8` after review (prototype SVG pipeline/assets only). Its old branch-head check had failed at SDK setup before the fix; merged without a green `unit-tests` only because the check is not required yet and the PR changes no code/tests. |
| 2026-12-16 | push runs on `develop` (`5988e34`, `a00c0c8`) | Run `49678535509` for `5988e34` was cancelled when the next push started (expected `cancel-in-progress` concurrency). Run `49678760040` for `a00c0c8` (develop head after PR #1 merge) passed setup and ran unit tests: **41 tests completed, 8 failed** (`ClassKitsTest` baseline), BUILD FAILED; debug APK upload skipped. |

Workflow registration note: the workflow file was present in the tree from the first push and passed `actionlint`, but GitHub did not register it while the repository was private and the first push created the repository. It registered once the repository was public and PR activity occurred. If a future workflow edit does not appear under Actions, push a commit to a branch/PR and re-check `GET /repos/.../actions/workflows`.

## Remaining actions

### Automatic follow-up (Integration Lead, after green baseline)

Once `Android CI` / `unit-tests` passes on `develop`:

```bash
gh api --method PATCH repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection/required_status_checks \
  --input .github/branch-protection/required-status-checks.json
gh api --method PATCH repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection/required_status_checks \
  --input .github/branch-protection/required-status-checks.json
```

(Equivalent raw API call: `PATCH .../required_status_checks` with the payload file, which contains `{"strict": true, "contexts": ["unit-tests"]}`.) Until then, `unit-tests` is informational on PRs: the Integration Lead must not merge a PR with a failing `unit-tests` check except an explicitly documented baseline-repair PR.

**Branch-protection operational note:** because `develop` and `main` require pull requests and enforce admins, the Integration Lead can no longer push coordination/status edits directly to `develop`. Use an Integration Lead task branch (e.g. `task/INF-02-status-update`) and merge it via PR, then fast-forward the local integration worktree (`git fetch origin; git checkout develop; git merge --ff-only origin/develop`). `main` receives release PRs from `develop` only. This was verified when PR #3 (`5988e34`) and PR #1 (`a00c0c8`) were merged through the API and the integration worktree fast-forwarded to `origin/develop`.

### Owner decisions / manual steps

1. **Visibility:** the repository is public because branch protection on a private repository requires GitHub Pro. If it must become private again without upgrading, GitHub-side protections and rulesets will stop working (the API returns 403); decide whether to upgrade the plan or accept local/process-only enforcement. Do not change visibility without that decision.
2. **Second reviewer:** GitHub does not let an author approve their own pull request. While `Mykyta-riabchenko` is the only account with write access, required approvals stay `0`. When a second reviewer account exists, update `required_approving_review_count` to `1` in `.github/branch-protection/*.json`, re-apply the payloads, and require review.
3. **Collaborator permissions:** only accounts that should push to `agent/*` branches or the repo need write access. Keep the owner as admin. No collaborator or deploy key has been added by this setup.
4. **Optional:** set Actions -> General -> "Require approval for first-time contributors" if external contributors are allowed to open PRs that run workflows.

## Reference: `gh` commands

```bash
gh auth login
gh api repos/Mykyta-riabchenko/HEXBOUND --jq '{default_branch, visibility, private}'
gh api repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection
gh api repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection
gh run list --workflow android-ci.yml --limit 5
gh pr list --state open
```

To apply the full protection payloads again (for example after changing the review count):

```bash
gh api --method PUT repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection --input .github/branch-protection/develop.json
gh api --method PUT repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection --input .github/branch-protection/main.json
```

## CI workflow notes

- Workflow: `.github/workflows/android-ci.yml`, job/check name `unit-tests`, runs on `pull_request` and `push` to `develop`/`main`, on `ubuntu-latest` with JDK 25.
- It uses the Android SDK preinstalled on the GitHub-hosted runner (`ANDROID_HOME`), installs `build-tools;36.0.0` and platform 37 through `sdkmanager`, and relies on Gradle SDK auto-download as fallback.
- It runs `./gradlew :app:testDebugUnitTest :app:assembleDebug` and uploads the unit test report and debug APK artifacts. Failures are never hidden with `continue-on-error`.
- `gradlew` is stored executable (`100755`) in the Git index, and the workflow also runs `chmod +x ./gradlew`.
- The first PR run should be inspected for SDK package names (`platforms;android-37.0` vs `platforms;android-37`) and for real test failures vs workflow/environment failures; record findings in `INTEGRATION_LOG.md`.
