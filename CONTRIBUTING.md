# Contributing

## Issues

Work is tracked in [GitHub issues](https://github.com/gustavkarlsson/skylight-android/issues) on this repository. Anything that needs doing — a bug, a feature, a refactor, a doc improvement — gets an issue. File one instead of leaving a TODO comment or adding to `TODO.md` (that file is a loose scratchpad, not the tracker).

## Labels

Each issue carries exactly one label.

| Label | Use it when… |
| --- | --- |
| `feature` | The change is new or altered user-facing behavior. |
| `bug` | Something doesn't work as intended. |
| `performance` | The work is about speed, memory, jank, battery, or app size. |
| `architecture` | The work moves or restructures modules, layers, seams, or their dependencies. |
| `build` | The work touches CI, Gradle, toolchains, dependencies, or local dev tooling. |
| `documentation` | The work is docs, skills, rules, `README`, `CLAUDE.md`, `GLOSSARY`, or ADRs — for humans and agents. |

When a ticket could fit more than one, pick the one that captures its primary outcome: a refactor is `architecture` even if it ends in a doc update, and a dependency bump is `build` even if it lands as a code change.

## Pull requests

Work lands on `master` through squash-merged pull requests. A pull request that resolves an issue closes it automatically on merge by putting a closing keyword next to the issue number in its description:

Closes #165

`close`, `closes`, `closed`, `fix`, `fixes`, `fixed`, `resolve`, `resolves`, and `resolved` all work; the keyword must sit directly before the `#nnn` (no words in between). A bare `(#165)` reference links the issue but does not close it.
