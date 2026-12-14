#!/bin/sh
# Developer helpers for testing on a connected phone.  tools/dev.sh build | shot NAME | texts | send ACTION [args] | state
ADB="$HOME/.cache/quietguard-build/android-sdk/platform-tools/adb"
ROOT=$(cd "$(dirname "$0")/.." && pwd)
APP=io.codedecoders.antismsbomb   # the app's ID; its classes live in the package dev.quietguard
case "$1" in
  build) python3 "$ROOT/build-local.py" --debug --skip-tests | tail -1 && "$ADB" install -r "$ROOT"/artifacts/Anti-SMS-Bomb-v*-debug.apk | tail -1 ;;
  shot) "$ADB" exec-out screencap -p > "$2" ;;
  texts) "$ADB" shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; "$ADB" shell cat /sdcard/ui.xml | python3 -c "
import sys,re
for m in re.finditer(r'<node[^>]*?text=\"([^\"]*)\"[^>]*?content-desc=\"([^\"]*)\"[^>]*?clickable=\"(\w+)\"[^>]*?bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"', sys.stdin.read()):
    t=m.group(1) or m.group(2)
    if t or m.group(3)=='true': print((int(m.group(4))+int(m.group(6)))//2, (int(m.group(5))+int(m.group(7)))//2, 'CLICK' if m.group(3)=='true' else '     ', t[:110])
" ;;
  send) shift; A="$1"; shift; "$ADB" shell am broadcast -n $APP/dev.quietguard.DebugReceiver -a "dev.quietguard.debug.$A" "$@" >/dev/null ;;
  state) "$ADB" shell am broadcast -n $APP/dev.quietguard.DebugReceiver -a dev.quietguard.debug.STATE >/dev/null; sleep 0.6; "$ADB" logcat -d -s AsbState:I | tail -1 | sed 's/.*AsbState: //' ;;
  *) echo "usage: dev.sh build|shot FILE|texts|send ACTION [extras]|state"; exit 2 ;;
esac
