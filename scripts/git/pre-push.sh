#!/usr/bin/env bash
# JmixPilot pre-push: Semgrep gate when the push touches product sources or rules.
# Install once per clone:  ln -sf ../../scripts/git/pre-push.sh .git/hooks/pre-push
# Docs: docs/SEMGREP.md
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"

ZERO_SHA="0000000000000000000000000000000000000000"
PRODUCT_PATHS='^(src/|build\.gradle|settings\.gradle|gradle\.properties|scripts/|\.semgrep/)'

product_scan=0

while read -r _local_ref local_sha _remote_ref remote_sha; do
	if [[ "$local_sha" == "$ZERO_SHA" ]]; then
		continue
	fi

	if [[ "$remote_sha" == "$ZERO_SHA" ]]; then
		changed="$(git diff-tree --no-commit-id --name-only -r --root "$local_sha")"
	else
		changed="$(git diff --name-only "$remote_sha..$local_sha")"
	fi

	if grep -qE "$PRODUCT_PATHS" <<<"$changed"; then
		product_scan=1
	fi
done

if [[ "$product_scan" -eq 1 ]]; then
	echo "pre-push: Semgrep gate (scan → SUMMARY; delete json/txt when clean)…"
	"$ROOT/scripts/git/semgrep-gate.sh"
fi

exit 0
