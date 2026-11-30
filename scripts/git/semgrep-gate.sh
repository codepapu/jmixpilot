#!/usr/bin/env bash
# Semgrep gate: scan → refresh SUMMARY → delete bulky reports when clean.
# Exit 1 if findings remain (do not push until fixed safely).
# Docs: docs/SEMGREP.md
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
cd "$ROOT"

# shellcheck source=scripts/git/semgrep-targets.sh
source "$ROOT/scripts/git/semgrep-targets.sh"

REPORT_DIR="$ROOT/reports/semgrep"
JSON="$REPORT_DIR/semgrep-report.json"
TXT="$REPORT_DIR/semgrep-report.txt"
mkdir -p "$REPORT_DIR"
rm -f "$JSON"

export PATH="/opt/homebrew/bin:${PATH:-}"
# Keep Semgrep user logs inside the repo so CI/sandbox agents can write them
mkdir -p "$ROOT/.semgrep-user"
export SEMGREP_USER_DATA_FOLDER="$ROOT/.semgrep-user"

run_scan() {
	if command -v semgrep >/dev/null 2>&1; then
		semgrep scan "${SEMGREP_ARGS[@]}" --json-output="$JSON" \
			"${SEMGREP_TARGETS[@]}" | tee "$TXT"
		return "${PIPESTATUS[0]}"
	fi
	if command -v docker >/dev/null 2>&1; then
		docker run --rm -v "$ROOT:/src" -w /src semgrep/semgrep:latest \
			semgrep scan "${SEMGREP_ARGS[@]}" \
			--json-output=/src/reports/semgrep/semgrep-report.json \
			"${SEMGREP_TARGETS[@]}" | tee "$TXT"
		return "${PIPESTATUS[0]}"
	fi
	echo "semgrep-gate: install Semgrep (brew install semgrep) or Docker." >&2
	exit 1
}

echo "semgrep-gate: scanning…"
scan_rc=0
run_scan || scan_rc=$?

if [[ ! -f "$JSON" ]]; then
	echo "semgrep-gate: scan produced no JSON (exit $scan_rc). Install Semgrep or fix the scan." >&2
	exit 1
fi

python3 "$ROOT/scripts/git/semgrep-summary.py"

read -r count errors < <(python3 -c "
import json
data = json.load(open('$JSON'))
print(len(data.get('results') or []), len(data.get('errors') or []))
")

if [[ "$errors" -gt 0 ]]; then
	echo "semgrep-gate: $errors rule/parse error(s) — fix .semgrep or the source, then re-run." >&2
	exit 1
fi

if [[ "$count" -eq 0 ]]; then
	rm -f "$JSON" "$TXT"
	echo "semgrep-gate: clean (0 findings). Kept reports/semgrep/SUMMARY.md only; deleted json/txt."
	exit 0
fi

echo "semgrep-gate: $count finding(s) — fix safely (no behaviour break), re-run, then push." >&2
echo "  See reports/semgrep/SUMMARY.md and docs/SEMGREP.md" >&2
exit 1
