#!/usr/bin/env python3
"""Build reports/semgrep/SUMMARY.md from semgrep-report.json."""
from __future__ import annotations

import collections
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
REPORT_DIR = ROOT / "reports" / "semgrep"
JSON_PATH = REPORT_DIR / "semgrep-report.json"
OUT_PATH = REPORT_DIR / "SUMMARY.md"
TARGETS = "`src/`, `build.gradle`, `settings.gradle`, `gradle.properties`"


def _rule_id(result: dict) -> str:
	check_id = result.get("check_id", "?")
	marker = "jmixpilot."
	return check_id[check_id.index(marker) :] if marker in check_id else check_id


def main() -> None:
	if not JSON_PATH.exists():
		print(f"Missing {JSON_PATH}", file=sys.stderr)
		sys.exit(1)

	data = json.loads(JSON_PATH.read_text())
	results = data.get("results") or []
	errors = data.get("errors") or []
	by_rule = collections.Counter(_rule_id(r) for r in results)
	by_file = collections.Counter(r.get("path", "?") for r in results)
	by_sev = collections.Counter(
		(r.get("extra") or {}).get("severity") or "?" for r in results
	)

	lines = [
		"# Semgrep scan report — JmixPilot",
		"",
		f"- **When (UTC):** {datetime.now(timezone.utc).strftime('%Y-%m-%d %H:%M:%S')}",
		"- **Config:** `.semgrep/`",
		f"- **Targets:** {TARGETS}",
		f"- **Total findings:** {len(results)}",
		f"- **Scan errors:** {len(errors)}",
		"",
	]

	if not results and not errors:
		lines.extend(
			[
				"## Status",
				"",
				"**Clean** — 0 findings. Bulky `semgrep-report.json` / `.txt` must not be committed; only this `SUMMARY.md` is kept.",
				"",
				"Gate: `./scripts/git/semgrep-gate.sh` before push.",
				"",
			]
		)
	else:
		lines.extend(["## By severity", ""])
		for key, value in by_sev.most_common():
			lines.append(f"- `{key}`: {value}")
		lines.extend(["", "## By rule", ""])
		for key, value in by_rule.most_common():
			lines.append(f"- `{key}`: {value}")
		lines.extend(["", "## Top 25 files", ""])
		for key, value in by_file.most_common(25):
			lines.append(f"- `{key}`: {value}")
		if errors:
			lines.extend(["", "## Scan errors", ""])
			for error in errors[:25]:
				message = (error.get("message") or "?").splitlines()[0]
				lines.append(f"- {message}")
		lines.extend(
			[
				"",
				"## Next",
				"",
				"Fix **without changing wire values, AuthZ, or catch semantics** "
				"(see workspace `.cursor/rules/jmixpilot-semgrep.mdc` / `docs/SEMGREP.md`), "
				"then re-run `./scripts/git/semgrep-gate.sh`.",
				"",
				"Local dumps (not for commit): `semgrep-report.txt`, `semgrep-report.json`.",
				"",
			]
		)

	OUT_PATH.write_text("\n".join(lines))
	print(f"Wrote {OUT_PATH} ({len(results)} findings, {len(errors)} errors)")


if __name__ == "__main__":
	main()
