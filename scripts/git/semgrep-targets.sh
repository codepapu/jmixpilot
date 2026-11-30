#!/usr/bin/env bash
# Shared Semgrep config + targets. Sourced, not executed.
# Project root = jmixpilot/ (this repo).

SEMGREP_ARGS=(
	--config .semgrep
	--metrics=off
	--disable-version-check
)

SEMGREP_TARGETS=(
	src/
	build.gradle
	settings.gradle
	gradle.properties
)
