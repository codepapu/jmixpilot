#!/usr/bin/env bash
# Local Semgrep OSS scan (no account / token). Prints findings; never gates.
# Gate before push: ./scripts/git/semgrep-gate.sh
# Docs: docs/SEMGREP.md
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
cd "$ROOT"

# shellcheck source=scripts/git/semgrep-targets.sh
source "$ROOT/scripts/git/semgrep-targets.sh"

export PATH="/opt/homebrew/bin:${PATH:-}"
mkdir -p "$ROOT/.semgrep-user"
export SEMGREP_USER_DATA_FOLDER="$ROOT/.semgrep-user"

if command -v semgrep >/dev/null 2>&1; then
	semgrep scan "${SEMGREP_ARGS[@]}" "$@" "${SEMGREP_TARGETS[@]}"
	exit 0
fi

if command -v docker >/dev/null 2>&1; then
	docker run --rm -v "$ROOT:/src" -w /src semgrep/semgrep:latest \
		semgrep scan "${SEMGREP_ARGS[@]}" "$@" "${SEMGREP_TARGETS[@]}"
	exit 0
fi

echo "Install Semgrep:  brew install semgrep   OR   pipx install semgrep" >&2
echo "Or use Docker:    docker pull semgrep/semgrep" >&2
exit 1
