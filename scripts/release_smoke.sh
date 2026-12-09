#!/usr/bin/env bash
set -euo pipefail

app=com.sl.uptivue
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"

diagnostics() {
    local status=$?
    if (( status != 0 )); then
        echo "Release smoke failed (exit $status). Emulator crash buffer:"
        adb logcat -d -b crash -t 200 || true
        adb shell dumpsys activity instrumentation || true
        adb shell pm list instrumentation || true
    fi
}
trap diagnostics EXIT
adb logcat -c -b crash
adb install -r app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/androidTest/release/app-release-androidTest.apk
adb shell pm clear "$app"
echo "Verify standalone release launch before instrumentation"
adb shell am start -W -n "$app/.MainActivity" | tee /tmp/uptivue-launch.txt
grep -Fx "Status: ok" /tmp/uptivue-launch.txt
sleep 3
adb shell pidof "$app"
adb shell am force-stop "$app"
adb shell pm list instrumentation | grep -F "$runner"
run_test() {
    local method="$1" output
    output="$(adb shell am instrument -w -e class "$app.ReleaseSmokeTest#$method" "$runner")"
    printf '%s\n' "$output"
    grep -Eq '^OK \(1 test\)' <<<"$output"
    if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed' <<<"$output"; then
        return 1
    fi
}
run_test recordAndInspect
adb shell am force-stop "$app"
run_test verifyRetainedAndDelete
