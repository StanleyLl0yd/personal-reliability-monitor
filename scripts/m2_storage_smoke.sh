#!/usr/bin/env bash
set -euo pipefail

app=com.sl.uptivue
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"

diagnostics() {
    local status=$?
    if (( status != 0 )); then
        adb logcat -d -b crash -t 200 || true
        adb shell dumpsys activity instrumentation || true
    fi
}
trap diagnostics EXIT
test "${GITHUB_ACTIONS:-}" = true
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
adb logcat -c -b crash
adb install -r app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/androidTest/release/app-release-androidTest.apk
adb shell pm clear "$app"
adb shell am start -W -n "$app/.MainActivity" | tee /tmp/uptivue-m2-launch.txt
grep -Fx "Status: ok" /tmp/uptivue-m2-launch.txt
sleep 3
adb shell pidof "$app"
adb shell am force-stop "$app"
adb shell pm list instrumentation | grep -F "$runner"
output="$(adb shell am instrument -w -e class "$app.AvailabilityStorageTest" "$runner")"
printf '%s\n' "$output"
grep -Eq '^OK \(2 tests\)' <<<"$output"
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed' <<<"$output"; then
    exit 1
fi
