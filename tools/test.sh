#!/bin/sh
# Compiles the Android-free core and runs its JUnit tests with plain javac/java. No Gradle needed.
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)
CACHE="$HOME/.cache/quietguard-build"
JAVA_HOME=$(ls -d "$CACHE"/java/*/Contents/Home | head -1)
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
CP="$CACHE/junit.jar:$CACHE/hamcrest.jar"
"$JAVA_HOME/bin/javac" -Xlint:all -Werror -d "$OUT" -cp "$CP" \
    $(find "$ROOT/app/src/main/java/dev/quietguard/core" "$ROOT/app/src/test/java" -name '*.java')
cp -R "$ROOT/app/src/test/resources/." "$OUT/" 2>/dev/null || true
TESTS=$(cd "$ROOT/app/src/test/java" && find . -name '*Test.java' | sed 's|^\./||; s|\.java$||; s|/|.|g')
"$JAVA_HOME/bin/java" -cp "$OUT:$CP" org.junit.runner.JUnitCore $TESTS
