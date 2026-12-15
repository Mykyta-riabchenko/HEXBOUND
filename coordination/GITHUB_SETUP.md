# GitHub Publication and Protection Setup

Status as of 2026-12-16: **not configured on GitHub**. This machine has no usable GitHub credentials for `github.com` and no `gh` CLI, so the work below requires the repository owner's authenticated access.

Bootstrap evidence:

- `origin` is configured in the shared repository config as `https://github.com/Mykyta-riabchenko/HEXBOUND.git`.
- `git ls-remote origin` exits 0 with no output: the remote is reachable and advertises no branches or tags (empty repository).
- `git push --dry-run origin main` reports `* [new branch] main -> main`; a dry run does not publish anything.
- `gh` is not on PATH; `git credential fill` for `github.com` returned no username or password; no SSH keys are present in `C:/Users/mykyt/.ssh`; unauthenticated `https://api.github.com/repos/Mykyta-riabchenko/HEXBOUND` and the web page returned HTTP 404 from this environment.
- Therefore no branches have been pushed and no branch protection/ruleset exists. Do not report otherwise until verified with the commands in step 6.

## 1. Publish the branches

From the root checkout or any worktree with the shared repository config:

```powershell
git push -u origin main
git push -u origin develop
git push -u origin agent/gpt-design agent/deepseek-engine agent/art agent/ui-ux agent/ai agent/multiplayer agent/progression agent/qa
git fetch origin
git branch -vv
```

If Git Credential Manager prompts, sign in as a GitHub account with write access to `Mykyta-riabchenko/HEXBOUND`. Do not commit credentials or tokens into the repository.

Optional: set `develop` as the default branch in GitHub (Settings -> General -> Default branch) so new pull requests default to integration. If `main` stays default, authors must still select `develop` as the PR base (`AGENTS.md` requires it).

## 2. Recommended protections

| Setting | `main` | `develop` | `agent/*` |
|---|---|---|---|
| Require pull request before merging | Yes | Yes | No (role branches receive pushes from their owner's worktree) |
| Required approving reviews | 0 (see note) | 0 (see note) | - |
| Dismiss stale approvals | Yes | Yes | - |
| Require status check `unit-tests` | Yes, strict (branch up to date) | Yes, strict (branch up to date) | No |
| Require conversation resolution | Yes | Yes | - |
| Block force pushes | Yes | Yes | Recommended (agents should never rewrite shared history) |
| Block deletions | Yes | Yes | Recommended |
| Include administrators / enforce | Yes for checks | Yes for checks | - |
| Linear history | Optional | Optional | - |

**Single-account note:** GitHub does not let an author approve their own pull request. While `Mykyta-riabchenko` is the only account with write access, setting required approvals to 1 would make `develop` and `main` impossible to merge. The payloads in `.github/branch-protection/` therefore require a pull request, a green `unit-tests` check, conversation resolution, and block force pushes/deletions, with `required_approving_review_count: 0`. Raise it to `1` as soon as a second reviewer account has write access, and update `.github/branch-protection/*.json` in the same change.

**Agents do not merge.** Required checks and PR-only merges protect against accidents. The rule that only the Integration Lead merges into `develop` is enforced by process (`AGENTS.md`) and by restricting who has write access if the owner adds collaborators.

**Plan limits:** On GitHub Free, classic branch protection and rulesets can be unavailable or limited for private repositories. If the API returns 403/422 because of the plan, do not purchase or change repository visibility without the owner's decision. Record the limitation here, keep the CI check active on every PR, and enforce the same rules manually until the plan or visibility allows it. Do not enable settings that make the repository unmergeable.

## 3. Configure through the GitHub web UI

1. Open `https://github.com/Mykyta-riabchenko/HEXBOUND/settings/rules` (Rules -> Rulesets -> New ruleset -> New branch ruleset) or Settings -> Branches (classic protection).
2. Create a ruleset targeting `main` with the settings in the table above. Set the required check to `unit-tests`.
3. Create the equivalent ruleset targeting `develop`.
4. Optionally create a lightweight ruleset targeting `agent/*` that blocks deletions and force pushes only.
5. Settings -> Actions -> General: ensure Actions are enabled. Allow GitHub Actions to run the bundled workflow; no third-party secrets are required.
6. The `unit-tests` check only appears in the check picker after the workflow has run at least once. Push or open a draft PR first, let `Android CI` run, then set the required check.

## 4. Configure with `gh` CLI after `gh auth login`

Run from the repository root (Git Bash/WSL/pwsh with `gh` installed):

```bash
gh api --method PUT repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection \
  --input .github/branch-protection/main.json
gh api --method PUT repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection \
  --input .github/branch-protection/develop.json
```

Before enabling the required check, publish the branches and confirm one `Android CI` run exists:

```bash
gh workflow run android-ci.yml --ref develop
gh run list --workflow android-ci.yml
```

## 5. CI notes and known baseline state

- Workflow: `.github/workflows/android-ci.yml`, job/check name `unit-tests`. It runs `./gradlew :app:testDebugUnitTest :app:assembleDebug` on `ubuntu-latest` with JDK 25 and Android platform 37, and uploads the unit test report and debug APK artifacts.
- The workflow has never executed on GitHub because the repository has not been pushed. Treat it as a draft until the first remote run. The SDK package names (`platforms;android-37.0`, `build-tools;36.0.0`) mirror the local SDK; the install step falls back to `platforms;android-37` and then to Gradle SDK auto-download with accepted licenses.
- The preserved baseline contains in-progress `ClassKitsTest` failures from engineering WIP. The first CI run is expected to fail until DeepSeek fixes them on a task branch. Do not mark `unit-tests` as a required check until it has produced at least one run, and do not hide failures with `continue-on-error`.
- The Gradle wrapper `gradlew` must be executable in Git for Linux runners; this is stored in the index (`100644` -> `100755`) and the workflow also runs `chmod +x ./gradlew` as a safeguard.

## 6. Verify GitHub-side setup

```bash
git ls-remote --heads origin
gh run list --workflow android-ci.yml --limit 5
gh api repos/Mykyta-riabchenko/HEXBOUND/branches/main/protection
gh api repos/Mykyta-riabchenko/HEXBOUND/branches/develop/protection
```

Record the results in `coordination/INTEGRATION_LOG.md`, update `INF-02` on `coordination/BOARD.md`, and update `coordination/DECISIONS.md` C-08/C-09 statuses.
