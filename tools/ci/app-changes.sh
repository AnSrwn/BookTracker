#!/usr/bin/env bash
# Decides which app checks a change needs. Used by .github/workflows/app.yml.
# Reads the changed paths (relative to the repo root, one per line) on stdin and prints:
#
#   lint=true|false           ktlint
#   android=none|arch|full    arch: only the architecture tests; full: all tests and the build
#   ios=true|false            tests on a simulator and the Xcode build
#
#   git diff --no-renames --name-only <base> <head> | tools/ci/app-changes.sh
set -euo pipefail

lint=false
android=none
ios=false

need_android() {
    if [[ $1 == full || $android == none ]]; then
        android=$1
    fi
}

everything() {
    lint=true
    need_android full
    ios=true
}

# The first matching pattern wins; `*` also matches "/"
while IFS= read -r path || [[ -n $path ]]; do
    case "$path" in
        .github/workflows/app.yml | tools/ci/*) everything ;;
        tools/ktlint/* | .editorconfig) lint=true ;;
        app/*.md) ;;
        app/ios/*) ios=true ;;
        app/android/*)
            lint=true
            need_android full
            ;;
        # Only iOS compiles these, but the architecture tests are Android tests and read them too
        app/shared/*/src/iosMain/* | app/shared/*/src/iosTest/*)
            lint=true
            need_android arch
            ios=true
            ;;
        app/shared/*/src/androidMain/* | app/shared/*/src/androidHostTest/*)
            lint=true
            need_android full
            ;;
        app/*) everything ;;
    esac
done

printf 'lint=%s\nandroid=%s\nios=%s\n' "$lint" "$android" "$ios"
