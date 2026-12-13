"""Select Android unit-test modules for a pull request."""

import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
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


def select_test_modules(root: Path, paths: list[str]) -> list[str]:
    test_paths = [
        path for path in paths if path and not path.endswith((".md", "/dependencies/releaseRuntimeClasspath.txt"))
    ]
    settings = (root / "settings.gradle.kts").read_text()
    modules = re.findall(r'"(:[\w-]+(?::[\w-]+)*)"', settings)
    selected = set()
    unavailable = set()
    for module in modules:
        directory = module.lstrip(":").replace(":", "/")
        if not any(path.startswith(f"{directory}/") for path in test_paths):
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

    paths = subprocess.check_output(
        ["git", "diff", "--name-only", "--no-renames", "-z", f"{args.base}...{args.head}", "--"],
        cwd=ROOT,
    )
    changed = os.fsdecode(paths).split("\0")
    test_modules = select_test_modules(ROOT, changed)
    print(f"test_matrix={json.dumps({'module': test_modules}, separators=(',', ':'))}")
    print(f"has_test_modules={str(bool(test_modules)).lower()}")


if __name__ == "__main__":
    main()
