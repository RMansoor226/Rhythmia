---
inclusion: always
---

# Rhythmia Repository Rules

Every agent working in this repository follows these rules.

## Target repository

- The only repository for this work is `RMansoor226/Rhythmia`. It is the `origin` remote.
- Never push to, open PRs against, or create branches on `upstream` (`ShadowverseJC/rythmia`). It belongs to a collaborator.
- Before the first push of a session, run `git remote -v` and confirm `origin` is `https://github.com/RMansoor226/Rhythmia.git`. If it is not, stop and ask the user.

## Work tracking

- GitHub issues live in `RMansoor226/Rhythmia`. Jira tickets live in project `RHYTHM` on `rohaanmansoor226.atlassian.net`.
- Each story exists in both places. The GitHub issue body starts with its Jira key.
- Work on one story per agent session. Do not start a second story in the same session.

## Branches

- Branch name: `feature/RHYTHM-<n>-<short-slug>`, for example `feature/RHYTHM-9-pitch-estimation`.
- Branch from an up-to-date `main`. Never commit directly to `main`.
- Confirm the current branch with `git branch --show-current` before every commit. Commit only on the branch for your story.
- Several agents may run at once. Each agent works in its own git worktree, for example `git worktree add ..\rythmia-r<n> feature/RHYTHM-<n>-<slug>`. Do not switch branches in a folder another agent is using.

## Commits

- Message format: `RHYTHM-<n>: <imperative summary>`, for example `RHYTHM-9: add YIN pitch detector`.
- Stage files by name. Do not use `git add .` or `git add -A`.
- Commit only files that belong to your story. Do not commit `.gitignore` changes, IDE files, build output, or secrets.
- Never force push. Never rewrite history on a branch that has been pushed.

## Pull requests

- Push with `git push -u origin <branch>`.
- Open the PR with:
  `gh pr create --repo RMansoor226/Rhythmia --base main --head <branch> --title "RHYTHM-<n>: <summary>" --body "<body>"`
- Always pass `--repo RMansoor226/Rhythmia`. Without it, `gh` can target `upstream`.
- The PR body must include `Closes #<github issue number>`, the Jira key, a list of files changed, and the test results.
- Do not merge your own PR. The user reviews and merges.

## Scope

- Change only the files your story needs. Do not refactor unrelated code.
- Do not add external libraries unless the issue explicitly allows it. The audio code uses custom DSP by design.
- Match the existing style of the surrounding code: comment format, naming, and package layout under `com.example.rythemia`.
- If the issue's requirements conflict with the code, stop and report the conflict instead of guessing.

## Verification before opening a PR

Run these from the repository root and include the results in the PR body:

1. `.\gradlew assembleDebug`
2. `.\gradlew test`

If either fails, fix it or report the failure. Do not open a PR with a failing build and no explanation.

## Secrets

- Never print, log, commit, or paste tokens or the contents of `mcp.json`. Report presence, length, or prefix only.
- Do not edit files under `C:\Users\apaxm\.kiro\settings\`.
