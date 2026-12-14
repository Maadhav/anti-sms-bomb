#!/usr/bin/env python3
"""Builds the APK with the Android SDK tools directly: no Gradle, no network.

    python3 build-local.py                 # tests, then the installable build
    python3 build-local.py --debug         # adds the adb test hooks and makes the app debuggable
    python3 build-local.py --play          # leaves SMS reading out, for a store that forbids it

The version comes from app/build.gradle so there is one place to change it. Every build is signed
with the local debug key; a store release needs its own key.
"""
import argparse, os, re, shutil, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parent
CACHE = Path.home() / '.cache/quietguard-build'
SDK = CACHE / 'android-sdk'
TOOLS = sorted((SDK / 'build-tools').iterdir())[-1]
JDK = next((CACHE / 'java').glob('*/Contents/Home'))
ENV = dict(os.environ, JAVA_HOME=str(JDK), PATH=f"{JDK / 'bin'}:{os.environ['PATH']}")
PACKAGE = 'dev.quietguard'   # the Java package; the app's public ID comes from applicationId in app/build.gradle


def run(*args):
    subprocess.run([str(a) for a in args], env=ENV, check=True)


def gradle_value(name):
    text = (ROOT / 'app/build.gradle').read_text()
    found = re.search(rf"{name}\s+'?([^'\s]+)'?", text)
    if not found:
        sys.exit(f'{name} not found in app/build.gradle')
    return found.group(1)


def platform():
    """The android.jar for the compileSdk named in app/build.gradle."""
    return SDK / f"platforms/android-{gradle_value('compileSdk')}/android.jar"


def manifest(debug, play):
    text = (ROOT / 'app/src/main/AndroidManifest.xml').read_text()
    text = text.replace('<manifest xmlns:', f'<manifest package="{PACKAGE}" xmlns:', 1)
    if debug:
        hooks = re.search(r'<application>(.*)</application>', (ROOT / 'app/src/debug/AndroidManifest.xml').read_text(), re.S)
        text = text.replace('<!--debug-components-->', hooks.group(1).strip())
    if play:
        text, a = re.subn(r'\s*<uses-permission android:name="android.permission.RECEIVE_SMS" />', '', text)
        text, b = re.subn(r'\s*<receiver android:name="\.SmsReceiver".*?</receiver>', '', text, flags=re.S)
        if a != 1 or b != 1:
            sys.exit('could not strip SMS reading from the manifest')
    return text


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--debug', action='store_true')
    parser.add_argument('--play', action='store_true')
    parser.add_argument('--skip-tests', action='store_true')
    args = parser.parse_args()

    if not args.skip_tests:
        run(ROOT / 'tools/test.sh')

    version, code = gradle_value('versionName'), gradle_value('versionCode')
    suffix = ('-play' if args.play else '') + ('-debug' if args.debug else '')
    apk = ROOT / f'artifacts/Anti-SMS-Bomb-v{version}{suffix}.apk'
    main_src = ROOT / 'app/src/main'

    with tempfile.TemporaryDirectory() as tmp:
        out = Path(tmp)
        for name in ('generated', 'classes', 'dex'):
            (out / name).mkdir()
        (out / 'AndroidManifest.xml').write_text(manifest(args.debug, args.play))

        run(TOOLS / 'aapt2', 'compile', '--dir', main_src / 'res', '-o', out / 'resources.zip')
        overlays = []
        if args.play and (ROOT / 'app/src/play/res').exists():
            # The store build's own wording replaces the main strings of the same name.
            run(TOOLS / 'aapt2', 'compile', '--dir', ROOT / 'app/src/play/res', '-o', out / 'play.zip')
            overlays = ['-R', out / 'play.zip']
        link = [TOOLS / 'aapt2', 'link', '-o', out / 'resources.apk', '--manifest', out / 'AndroidManifest.xml',
                '--rename-manifest-package', gradle_value('applicationId'),
                '-I', platform(), '-A', main_src / 'assets', '--java', out / 'generated',
                '--min-sdk-version', gradle_value('minSdk'), '--target-sdk-version', gradle_value('targetSdk'),
                '--version-code', code, '--version-name', version, *overlays, out / 'resources.zip']
        if args.debug:
            link.insert(2, '--debug-mode')
        run(*link)

        sources = list((main_src / 'java').rglob('*.java')) + list((out / 'generated').rglob('*.java'))
        if args.debug:
            sources += list((ROOT / 'app/src/debug/java').rglob('*.java'))
        run(JDK / 'bin/javac', '-Xlint:-options', '-classpath', platform(), '-d', out / 'classes', *sources)
        run(JDK / 'bin/jar', 'cf', out / 'classes.jar', '-C', out / 'classes', '.')
        d8 = [TOOLS / 'd8', '--lib', platform(), '--min-api', gradle_value('minSdk'), '--output', out / 'dex']
        d8.append('--debug' if args.debug else '--release')
        run(*d8, out / 'classes.jar')

        with ZipFile(out / 'resources.apk', 'a') as bundle:
            for dex in (out / 'dex').glob('*.dex'):
                bundle.write(dex, dex.name)
        run(TOOLS / 'zipalign', '-f', '4', out / 'resources.apk', out / 'aligned.apk')
        apk.parent.mkdir(exist_ok=True)
        run(TOOLS / 'apksigner', 'sign', '--ks', CACHE / 'quietguard-debug.keystore', '--ks-key-alias', 'androiddebugkey',
            '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--out', apk, out / 'aligned.apk')
        run(TOOLS / 'apksigner', 'verify', apk)
    idsig = Path(str(apk) + '.idsig')
    if idsig.exists():
        idsig.unlink()
    print(f'{apk}  ({apk.stat().st_size // 1024} KB)')


if __name__ == '__main__':
    main()
