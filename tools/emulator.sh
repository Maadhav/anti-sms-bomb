#!/bin/sh
# Starts the test emulator (AVD "asb36", Android 16) with a clean slate and prepares it for tools/e2e.py.
#   tools/emulator.sh fresh   wipe, boot, install the debug build, grant what the tests need
#   tools/emulator.sh stop
# A wipe is needed before each full e2e run: the real-SMS scenarios leave unread conversations in
# the emulator's SMS app, and Android then starts dropping that app's alerts.
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)
SDK="$HOME/.cache/quietguard-build/android-sdk"; ADB="$SDK/platform-tools/adb"
export ANDROID_SDK_ROOT="$SDK" ANDROID_HOME="$SDK" ANDROID_AVD_HOME="$HOME/.android/avd"
E="-s emulator-5554"
APP=io.codedecoders.antismsbomb
case "$1" in
  stop) "$ADB" $E emu kill >/dev/null 2>&1 || true ;;
  fresh)
    "$ADB" $E emu kill >/dev/null 2>&1 || true; sleep 4
    nohup "$SDK/emulator/emulator" -avd asb36 -wipe-data -no-window -no-audio -no-boot-anim -no-snapshot \
        -gpu swiftshader_indirect -port 5554 >/dev/null 2>&1 &
    sleep 15
    for i in $(seq 1 60); do
      [ "$("$ADB" $E shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break; sleep 4
    done
    sleep 8
    "$ADB" $E install -r "$(ls -t "$ROOT"/artifacts/Anti-SMS-Bomb-v*-debug.apk | head -1)" | tail -1
    "$ADB" $E shell "cmd notification allow_listener $APP/dev.quietguard.GuardService; \
        pm grant $APP android.permission.POST_NOTIFICATIONS; pm grant $APP android.permission.RECEIVE_SMS; \
        settings put system screen_off_timeout 1800000; input keyevent WAKEUP; wm dismiss-keyguard"
    "$ADB" $E shell am start -n $APP/dev.quietguard.MainActivity >/dev/null
    echo "ready: ANDROID_SERIAL=emulator-5554 python3 tools/e2e.py --audible" ;;
  *) echo "usage: emulator.sh fresh|stop"; exit 2 ;;
esac
