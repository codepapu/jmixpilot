#!/usr/bin/env python3
"""Rename user-facing JmixCopilot → JmixPilot in the jmixpilot app tree.

Skips binary assets and build outputs. Does not rename packages or CSS tokens.
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SKIP_DIRS = {".git", ".gradle", "build", "node_modules", ".jmix", "frontend/generated"}
TEXT_SUFFIXES = {
    ".java", ".xml", ".properties", ".md", ".css", ".html", ".js", ".ts",
    ".json", ".yml", ".yaml", ".txt", ".gradle", ".kts",
}

# Order matters: longer / more specific first
REPLACEMENTS = [
    ("JmixCopilot", "JmixPilot"),
]


def should_skip(path: Path) -> bool:
    parts = set(path.parts)
    if parts & SKIP_DIRS:
        return True
    if path.suffix.lower() not in TEXT_SUFFIXES:
        return True
    return False


def transform(text: str) -> str:
    out = text
    for old, new in REPLACEMENTS:
        out = out.replace(old, new)
    return out


def main() -> int:
    changed: list[Path] = []
    for path in ROOT.rglob("*"):
        if not path.is_file() or should_skip(path):
            continue
        # Never rewrite this script's own identity blindly mid-run after copy
        if path.resolve() == Path(__file__).resolve():
            continue
        try:
            original = path.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            continue
        updated = transform(original)
        if updated != original:
            path.write_text(updated, encoding="utf-8")
            changed.append(path.relative_to(ROOT))

    print(f"Updated {len(changed)} file(s) under {ROOT}")
    for rel in changed:
        print(f"  {rel}")

    # Validation: leftover user-facing product name (allow class Copilot*)
    leftovers = []
    for path in ROOT.rglob("*"):
        if not path.is_file() or should_skip(path):
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            continue
        if re.search(r"JmixCopilot", text):
            leftovers.append(path.relative_to(ROOT))

    if leftovers:
        print("VALIDATION FAIL: JmixCopilot still present in:")
        for rel in leftovers:
            print(f"  {rel}")
        return 1

    print("VALIDATION OK: no JmixCopilot left in scanned text files")
    return 0


if __name__ == "__main__":
    sys.exit(main())
