# Semgrep — JmixPilot

Semgrep OSS enforces constraints from the workspace `.cursor/rules/*.mdc`
files that can be checked statically. No Semgrep App account or token.
Agent rule (workspace): `.cursor/rules/jmixpilot-semgrep.mdc`.

All Semgrep files live **inside this repo** (`jmixpilot/`).

## Layout

| Path | Role |
|------|------|
| `.semgrep/jmixpilot.yml` | All JmixPilot rules |
| `scripts/git/semgrep-targets.sh` | Shared CLI flags + scan targets |
| `scripts/git/semgrep-gate.sh` | Scan → `SUMMARY.md` → exit 1 on findings |
| `scripts/git/semgrep-scan.sh` | Raw scan, no report files |
| `scripts/git/semgrep-summary.py` | Writes `reports/semgrep/SUMMARY.md` |
| `scripts/git/pre-push.sh` | Optional hook: runs gate when product paths change |
| `.github/workflows/semgrep.yml` | Same gate in CI |
| `reports/semgrep/` | `SUMMARY.md` + `README.md`; json/txt gitignored |

Scan targets: `src/`, `build.gradle`, `settings.gradle`, `gradle.properties`.

## Run

```bash
cd jmixpilot   # this repo root
brew install semgrep          # once
./scripts/git/semgrep-gate.sh # before every push
./scripts/git/semgrep-scan.sh # quick look
```

Optional pre-push hook (once per clone):

```bash
ln -sf ../../scripts/git/pre-push.sh .git/hooks/pre-push
```

CI: `.github/workflows/semgrep.yml` — same gate on `main` / PRs / manual dispatch.

## Rules

ERROR = security / architecture. WARNING = style. Gate fails on **both**.

| Rule | Severity | Owning `.mdc` | Catches |
|------|----------|---------------|---------|
| `jmixpilot.secret-openai-api-key` | ERROR | secrets / security | `sk-…` in scanned files |
| `jmixpilot.secret-groq-api-key` | ERROR | secrets / security | `gsk_…` |
| `jmixpilot.secret-nvidia-api-key` | ERROR | secrets / security | `nvapi-…` |
| `jmixpilot.secret-premium-repo-pass` | ERROR | secrets-and-license | `premiumRepoPass=…` in project |
| `jmixpilot.secret-jmix-license-inline` | ERROR | secrets-and-license | `12digit-key` shape |
| `jmixpilot.java-log-credentials` | ERROR | security | Logging auth headers / passwords |
| `jmixpilot.java-role-literal-outside-security` | ERROR | no-hardcoded-authz | Role codes outside `security/` |
| `jmixpilot.java-liferay-import` | ERROR | lyfre-to-jmix-port | `com.liferay.*` |
| `jmixpilot.properties-hardcoded-openai-key` | ERROR | secrets | Literal api-key in `.properties` |
| `jmixpilot.java-system-out` | WARNING | java21 | `System.out` / `printStackTrace` |
| `jmixpilot.java-empty-catch` | WARNING | code-style | Empty `Exception`/`Throwable` catch |
| `jmixpilot.java-collectors-to-list` | WARNING | java21 | `Collectors.toList()` |

## Fixing

Behaviour-identical only — see workspace `.cursor/rules/jmixpilot-semgrep.mdc`.
False positive → narrow `paths.exclude` with a reason. No `nosemgrep`.
