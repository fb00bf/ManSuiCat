#!/bin/bash
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
dest="$1"
jdk="${MANSUI_PACKAGE_JDK:-$(/usr/libexec/java_home -v 17)}"
out="$(mktemp -d)"
trap 'rm -f "$out/Bridge.o"; rmdir "$out"' EXIT
xcrun clang -mmacosx-version-min=26.0 -O2 -I"$jdk/include" -I"$jdk/include/darwin" -fobjc-arc -c "$here/native/GlassBridge.m" -o "$out/Bridge.o"
xcrun swiftc -O -target "$(uname -m)-apple-macosx26.0" -parse-as-library -emit-library "$here/native/Glass.swift" "$out/Bridge.o" -o "$dest" -Xlinker -install_name -Xlinker @rpath/libManSuiGlass.dylib
codesign --force --sign - "$dest"
