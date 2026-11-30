# Semgrep reports (JmixPilot)

| File | Commit? | Role |
|------|---------|------|
| `SUMMARY.md` | **Yes** — the one kept report | Counts / clean status |
| `README.md` | Yes | How to regenerate |
| `semgrep-report.json` | **No** (gitignored) | Full dump while fixing |
| `semgrep-report.txt` | **No** (gitignored) | Full dump while fixing |

```bash
cd jmixpilot
./scripts/git/semgrep-gate.sh
```

See [`docs/SEMGREP.md`](../../docs/SEMGREP.md).
