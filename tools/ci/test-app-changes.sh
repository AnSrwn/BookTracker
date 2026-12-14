#!/usr/bin/env bash
# Self-test for app-changes.sh. Run it after changing the rules: tools/ci/test-app-changes.sh
set -uo pipefail

script="$(cd "$(dirname "$0")" && pwd)/app-changes.sh"
failures=0

# check <lint> <android> <ios> <path>...
check() {
    local expected="lint=$1 android=$2 ios=$3"
    shift 3
    local actual
    actual="$(printf '%s\n' "$@" | "$script" | tr '\n' ' ')"
    if [[ ${actual% } != "$expected" ]]; then
        echo "FAIL: $*"
        echo "  expected $expected"
        echo "  got      ${actual% }"
        failures=$((failures + 1))
    fi
}

shared=app/shared/data/src

check false none false ""
check false none false backend/core/src/main/kotlin/Book.kt .github/workflows/backend.yml
check false none false README.md AGENTS.md tools/run-app/ios.sh
check false none false app/README.md app/docs/adr/001-x.md

check true full false app/android/src/main/AndroidManifest.xml
check true full false app/android/build.gradle.kts
check true full false "$shared/androidMain/kotlin/A.kt"
check true full false app/shared/app/src/androidHostTest/kotlin/ArchitectureTest.kt

check false none true app/ios/BookTracker/AppDelegate.swift
check true arch true "$shared/iosMain/kotlin/A.kt"
check true arch true app/shared/ui/common/src/iosTest/kotlin/ATest.kt

check true full true "$shared/commonMain/kotlin/A.kt"
check true full true app/shared/ui/feature/bookshelf/src/commonTest/kotlin/ATest.kt
check true full true app/gradle/libs.versions.toml
check true full true app/build-logic/src/main/kotlin/booktracker.koin.gradle.kts
check true full true app/.editorconfig

check true full true .github/workflows/app.yml
check true full true tools/ci/app-changes.sh
check true none false tools/ktlint/version
check true none false .editorconfig

# Results of several paths add up, whatever their order
check true full true "$shared/iosMain/kotlin/A.kt" app/android/src/main/A.kt
check true full true app/android/src/main/A.kt "$shared/iosMain/kotlin/A.kt"
check true full true app/ios/project.yml app/android/src/main/A.kt backend/Readme.md
check true arch true backend/Readme.md "$shared/iosMain/kotlin/A.kt"

if ((failures > 0)); then
    echo "$failures check(s) failed"
    exit 1
fi
echo "All checks passed"
