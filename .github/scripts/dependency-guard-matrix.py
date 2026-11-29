"""Select Dependency Guard apps and Android unit-test modules for a pull request."""

import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
BUILD_DIRECTORIES = (
    "build-logic/",
    "gradle/",
    ".github/actions/setup-android-validation/",
    ".github/actions/setup-java/",
)
SHARED_DIRECTORIES = (*BUILD_DIRECTORIES, "all-rust-lib/", "core/", "feature/", "shared/", "widget/")
BUILD_FILES = {
    "build.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    "settings.gradle.kts",
    ".github/scripts/dependency-guard-matrix.py",
    ".github/scripts/prepare-offline-build.py",
    ".github/workflows/dependency-guard.yml",
}
UNIT_TEST_PLUGINS = {
    f"alias(libs.plugins.keelim.android.{convention})"
    for convention in ("application", "library", "feature.settings")
} | {
    'id("keelim.android.application")',
    'id("keelim.android.library")',
    'id("keelim.android.feature.settings")',
    'id("com.android.application")',
    'id("com.android.library")',
}


def select_apps(apps: set[str], paths: list[str]) -> list[str]:
    affected = set()
    for path in paths:
        if path.endswith(".md"):
            continue
        if path in BUILD_FILES or path.startswith(SHARED_DIRECTORIES):
            return sorted(apps)
        module = path.partition("/")[0]
        if module in apps:
            affected.add(module)
    return sorted(affected)


def select_test_modules(root: Path, apps: set[str], paths: list[str]) -> list[str]:
    source_paths = [path for path in paths if path and not path.endswith(".md")]
    build_changed = any(
        path in BUILD_FILES or path.startswith(BUILD_DIRECTORIES) for path in source_paths
    )
    settings = (root / "settings.gradle.kts").read_text()
    modules = re.findall(r'"(:[\w-]+(?::[\w-]+)*)"', settings)
    selected = set()
    unavailable = set()
    for module in modules:
        directory = module.lstrip(":").replace(":", "/")
        changed = any(path.startswith(f"{directory}/") for path in source_paths)
        if not changed and not (build_changed and directory in apps):
            continue
        build_file = root / directory / "build.gradle.kts"
        if build_file.is_file() and any(
            line.split("//", 1)[0].strip() in UNIT_TEST_PLUGINS
            for line in build_file.read_text().splitlines()
        ):
            selected.add(module)
        else:
            unavailable.add(module)
    if unavailable:
        print(f"testDebugUnitTest unavailable for {', '.join(sorted(unavailable))}", file=sys.stderr)
    return sorted(selected)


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
    changed = os.fsdecode(paths).split("\0")
    selected = select_apps(apps, changed)
    test_modules = select_test_modules(ROOT, apps, changed)
    print(f"matrix={json.dumps({'app': selected}, separators=(',', ':'))}")
    print(f"has_apps={str(bool(selected)).lower()}")
    print(f"test_matrix={json.dumps({'module': test_modules}, separators=(',', ':'))}")
    print(f"has_test_modules={str(bool(test_modules)).lower()}")


if __name__ == "__main__":
    main()
