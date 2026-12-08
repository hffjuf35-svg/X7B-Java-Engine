#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
assets=app_pojavlauncher/src/main/assets/x7b
runtime=jre17-android-arm64.tar.xz
hash=e162c860fe05ee4a4e4af7606437419879f6c748386a7b09fa77d10db6a64091
if ! printf '%s  %s\n' "$hash" "$assets/$runtime" | sha256sum -c --status; then
    pending=$(mktemp "$assets/.runtime.XXXXXX")
    trap 'rm -f "$pending"' EXIT
    curl --fail --location --retry 3 --connect-timeout 20 \
        "https://github.com/AngelAuraMC/angelauramc-openjdk-build/releases/download/download_jre17/$runtime" -o "$pending"
    printf '%s  %s\n' "$hash" "$pending" | sha256sum -c
    mv "$pending" "$assets/$runtime"
fi
