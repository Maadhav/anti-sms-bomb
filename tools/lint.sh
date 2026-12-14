#!/bin/sh
# Runs Android's standalone lint on the sources without Gradle. Prints errors and warnings.
# Lint's Javadoc parser crashes under this JDK, so it analyses a copy with doc comments blanked
# out (line numbers are preserved).
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)
CACHE="$HOME/.cache/quietguard-build"; SDK="$CACHE/android-sdk"
export JAVA_HOME=$(ls -d "$CACHE"/java/*/Contents/Home | head -1); export PATH="$JAVA_HOME/bin:$PATH" ANDROID_SDK_ROOT="$SDK" ANDROID_HOME="$SDK"
COMPILE=$(sed -n 's/.*compileSdk *\([0-9]*\).*/\1/p' "$ROOT/app/build.gradle" | head -1)
PLATFORM="$SDK/platforms/android-$COMPILE/android.jar"; TOOLS=$(ls -d "$SDK"/build-tools/* | sort | tail -1)
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
mkdir -p "$W/proj/classes"
python3 - "$ROOT" "$W" <<'PY'
import pathlib, re, shutil, sys
root, work = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
gradle = (root / 'app/build.gradle').read_text()
sdk = lambda name: re.search(name + r"\s+(\d+)", gradle).group(1)
manifest = (root / 'app/src/main/AndroidManifest.xml').read_text()
manifest = manifest.replace('<manifest xmlns:', '<manifest package="dev.quietguard" android:versionCode="1" android:versionName="lint" xmlns:', 1)
manifest = manifest.replace('<uses-feature', f'<uses-sdk android:minSdkVersion="{sdk("minSdk")}" android:targetSdkVersion="{sdk("targetSdk")}" />\n    <uses-feature', 1)
(work / 'proj/AndroidManifest.xml').write_text(manifest)
shutil.copytree(root / 'app/src/main/res', work / 'proj/res')
shutil.copytree(root / 'app/src/main/java', work / 'proj/src')
for f in (work / 'proj/src').rglob('*.java'):
    f.write_text(re.sub(r'/\*\*.*?\*/', lambda m: '\n' * m.group(0).count('\n'), f.read_text(), flags=re.S))
PY
"$TOOLS/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$W/res.zip"
"$TOOLS/aapt2" link -o "$W/res.apk" --manifest "$W/proj/AndroidManifest.xml" -I "$PLATFORM" --java "$W/gen" "$W/res.zip"
javac -nowarn -classpath "$PLATFORM" -d "$W/proj/classes" $(find "$ROOT/app/src/main/java" "$W/gen" -name '*.java') 2>/dev/null
cp "$(find "$W/gen" -name R.java)" "$W/proj/src/dev/quietguard/"
"$SDK/cmdline-tools/latest/bin/lint" --sdk-home "$SDK" --compile-sdk-version "$COMPILE" --sources "$W/proj/src" --resources "$W/proj/res" \
    --classpath "$W/proj/classes" --libraries "$PLATFORM" --disable GestureBackNavigation \
    --text "$W/report.txt" "$W/proj" >/dev/null 2>&1 || true
# GestureBackNavigation is off on purpose: onBackPressed stays for Android 12 and earlier, and
# MainActivity registers an OnBackInvokedCallback for 13 and later.
grep -E ": (Error|Warning):" "$W/report.txt" | cut -c1-260 || true
tail -1 "$W/report.txt"
