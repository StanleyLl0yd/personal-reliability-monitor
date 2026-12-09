#!/usr/bin/env bash
set -euo pipefail

app=com.sl.uptivue
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"
adb install -r app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/androidTest/release/app-release-androidTest.apk
adb shell pm clear "$app"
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
