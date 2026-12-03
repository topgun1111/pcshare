#!/usr/bin/env bash
set -euo pipefail

apk_stem=${1:?Expected the APK path without its edition suffix or extension}

check_startup() (
    set -e
    local apk=$1 package=$2 launch pid crash_log
    trap 'echo "::error::Android startup check failed for $package ($apk)"; timeout 10s adb logcat -b crash -d || true' ERR

    timeout 90s adb install -g "$apk"
    # Keep the app in front by granting its first-run special permissions on this emulator.
    adb shell cmd appops set "$package" MANAGE_EXTERNAL_STORAGE allow
    adb shell cmd deviceidle whitelist "+$package"
    adb logcat -b crash -c
    launch=$(timeout 45s adb shell am start -W -a android.intent.action.MAIN \
        -c android.intent.category.LAUNCHER -n "$package/com.lanshare.app.MainActivity")
    printf '%s\n' "$launch"
    [[ $launch == *"Status: ok"* && $launch == *"Activity: $package/"* ]]
    pid=$(adb shell pidof "$package")
    [[ -n $pid ]]

    sleep 10
    [[ $(adb shell pidof "$package") == "$pid" ]]
    crash_log=$(adb logcat -b crash -d)
    if grep -Fq -e "Process: $package," -e ">>> $package <<<" <<< "$crash_log"; then
        printf '%s\n' "$crash_log" >&2
        return 1
    fi

    echo "- Android 17 emulator: $package installed and launched successfully." >> "$GITHUB_STEP_SUMMARY"
    adb shell am force-stop "$package"
)

[[ $(adb shell getprop ro.build.version.sdk) == 37 ]]
abis=$(adb shell getprop ro.product.cpu.abilist)
if [[ ,$abis, != *,arm64-v8a,* ]]; then
    echo "::error::The emulator cannot run PCShare’s ARM64 APK. Reported ABIs: $abis"
    exit 1
fi

check_startup "$apk_stem.apk" com.lanshare.app
check_startup "$apk_stem-lite.apk" com.lanshare.app.lite
