#!/bin/sh
# Rebuilds the website in docs/: draws the squirrel's scenes from Mascot.java, then writes the pages.
# Arguments are passed to build.py (--skip-invalid leaves out a content page that breaks a rule).
set -e
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
CACHE="$HOME/.cache/quietguard-build"
JAVA_HOME=$(ls -d "$CACHE"/java/*/Contents/Home | head -1)
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
"$JAVA_HOME/bin/javac" -Xlint:all -d "$OUT" "$ROOT/app/src/main/java/dev/quietguard/Mascot.java" "$ROOT/tools/site/SiteArt.java"
"$JAVA_HOME/bin/java" -cp "$OUT" dev.quietguard.SiteArt "$ROOT/tools/site/art"
python3 "$ROOT/tools/site/build.py" "$@"
