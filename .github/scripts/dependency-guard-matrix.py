"""Select Android app modules affected by a pull request."""

import argparse
import json
import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
SHARED_DIRECTORIES = (
    "all-rust-lib/",
    "build-logic/",
    "core/",
    "feature/",
    "gradle/",
    "shared/",
    "widget/",
    ".github/actions/setup-android-validation/",
    ".github/actions/setup-java/",
)
SHARED_FILES = {
    "build.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    "settings.gradle.kts",
    ".github/scripts/dependency-guard-matrix.py",
    ".github/scripts/prepare-offline-build.py",
    ".github/workflows/dependency-guard.yml",
}


def select_apps(apps: set[str], paths: list[str]) -> list[str]:
    affected = set()
    for path in paths:
        if path.endswith(".md"):
            continue
        if path in SHARED_FILES or path.startswith(SHARED_DIRECTORIES):
            return sorted(apps)
        module = path.partition("/")[0]
        if module in apps:
            affected.add(module)
    return sorted(affected)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("base")
    parser.add_argument("head")
    args = parser.parse_args()

    apps = {script.parent.name for script in ROOT.glob("app-*/build.gradle.kts")}
    paths = subprocess.check_output(
        ["git", "diff", "--name-only", "--no-renames", "-z", f"{args.base}...{args.head}", "--"],
        cwd=ROOT,
    )
    selected = select_apps(apps, os.fsdecode(paths).split("\0"))
    print(f"matrix={json.dumps({'app': selected}, separators=(',', ':'))}")
    print(f"has_apps={str(bool(selected)).lower()}")


if __name__ == "__main__":
    main()
