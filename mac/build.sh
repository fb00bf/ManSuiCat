#!/bin/bash
set -euo pipefail

here="$(cd -- "$(dirname -- "$0")" && pwd -P)"
project="$(cd -- "$here/.." && pwd -P)"
legacy="${MANSUI_LEGACY_DIR:-$project/src/embedded}"
cache="$project/.local/deps"
dist="$project/dist"
output="$dist/ManSuiCat.app"
base='https://repo.maven.apache.org/maven2'

if [[ ! -f "$legacy/characters/catalog.properties" || ! -f "$legacy/characters/common/conf/actions.xml" ]]; then
    echo '请将 MANSUI_LEGACY_DIR 设为包含 characters 目录的素材根目录。' >&2
    exit 1
fi
java_home="${MANSUI_PACKAGE_JDK:-$(/usr/libexec/java_home -F -v 17 2>/dev/null || true)}"
if [[ ! -x "$java_home/bin/javac" ]]; then
    echo '构建需要 Java 17 JDK。' >&2
    exit 1
fi

mkdir -p "$cache" "$dist"
stage="$(mktemp -d "$dist/.build.XXXXXXXX")"
trap 'rm -rf -- "$stage"' EXIT
app="$stage/ManSuiCat.app"
contents="$app/Contents"
resources="$contents/Resources"
mkdir -p "$contents/MacOS" "$resources/java/deps" "$resources/pack" "$resources/notices" "$contents/Frameworks" "$stage/tests"

while read -r expected filename; do
    case "$filename" in
        nashorn-core-*) group=org/openjdk/nashorn; version=15.6 ;;
        jackson-core-*) group=com/fasterxml/jackson/core; version=2.21.3 ;;
        aircompressor-*) group=io/airlift; version=0.27 ;;
        asm-*) group=org/ow2/asm; version=7.3.1 ;;
        *) echo "未知依赖 $filename" >&2; exit 1 ;;
    esac
    artifact="${filename%-"$version.jar"}"
    cached="$cache/$filename"
    if [[ ! -f "$cached" ]] || ! printf '%s  %s\n' "$expected" "$cached" | /usr/bin/shasum -a 256 -c -s; then
        printf '下载 %s\n' "$filename"
        /usr/bin/curl --fail --silent --show-error --location --retry 2 --connect-timeout 10 --max-time 120 \
            -o "$stage/$filename" "$base/$group/$artifact/$version/$filename"
        printf '%s  %s\n' "$expected" "$stage/$filename" | /usr/bin/shasum -a 256 -c -s
        mv -f -- "$stage/$filename" "$cached"
    fi
    cp -- "$cached" "$resources/java/deps/"
done < "$project/src/dependencies.sha256"

"$java_home/bin/java" "$project/src/build/Build.java" "$project" mac "$legacy" "$resources/java/deps" "$resources/java"
lib="$contents/Frameworks/libDockGeometry.dylib"
minimum="$(/usr/libexec/PlistBuddy -c 'Print LSMinimumSystemVersion' "$here/Info.plist")"
clang=(/usr/bin/xcrun clang "-mmacosx-version-min=$minimum" -O2 -Wall -Wextra -fobjc-arc)
"${clang[@]}" -I"$java_home/include" -I"$java_home/include/darwin" -framework AppKit -framework ApplicationServices \
    "$here/tests/DockGeometryTest.m" -o "$stage/DockGeometryTest"
"$stage/DockGeometryTest"
"${clang[@]}" -I"$java_home/include" -I"$java_home/include/darwin" -dynamiclib -framework AppKit -framework ApplicationServices \
    -install_name @rpath/libDockGeometry.dylib "$here/native/DockGeometry.m" -o "$lib"
/usr/bin/codesign --force --sign - "$lib"
if [[ "$(xcrun --sdk macosx --show-sdk-version | cut -d. -f1)" -ge 26 ]]; then
    "$here/build-glass.sh" "$contents/Frameworks/libManSuiGlass.dylib"
elif [[ -n "${MANSUI_PACKAGE_JDK:-}" ]]; then
    echo '打包需要 macOS 26 或更高版本的 SDK。' >&2
    exit 1
fi
test_classpath="$stage/tests:$resources/java/ManSuiCat.jar:$resources/java/deps/*"
"$java_home/bin/javac" --release 17 -encoding UTF-8 -cp "$test_classpath" -d "$stage/tests" \
    "$project"/src/test/java/*.java "$here"/tests/*.java
"$java_home/bin/java" -cp "$test_classpath" NashornCompatibility
"$java_home/bin/java" -Dmansui.dock.library="$lib" -cp "$test_classpath" org.mansui.macos.DisplayWorkAreaTest

"$java_home/bin/java" -cp "$resources/java/ManSuiCat.jar" "$project/src/build/Pack.java" "$project" "$legacy" "$resources"
icon="$project/assets/ManSuiCat.jpg"
"$java_home/bin/java" -Djava.awt.headless=true "$project/src/build/Icons.java" "$icon" "$resources" mac
cp -- "$here/Info.plist" "$contents/"
cp -- "$here/ManSuiCat" "$resources/launch.sh"
"${clang[@]}" -framework Foundation -framework ServiceManagement "$here/native/Launcher.m" -o "$contents/MacOS/ManSuiCat"

if [[ -n "${MANSUI_PACKAGE_JDK:-}" ]]; then
    "$java_home/bin/jlink" --output "$resources/runtime" --strip-debug --no-header-files --no-man-pages \
        --compress=2 --add-modules java.desktop,java.logging,java.scripting,jdk.dynalink,jdk.unsupported,jdk.crypto.ec
    cp -- "$java_home"/{LICENSE,ADDITIONAL_LICENSE_INFO,ASSEMBLY_EXCEPTION,version.txt} "$resources/runtime/"
    "$resources/runtime/bin/java" -cp "$test_classpath" NashornCompatibility
    "$resources/runtime/bin/java" -Dmansui.dock.library="$lib" -cp "$test_classpath" org.mansui.macos.DisplayWorkAreaTest
fi

mkdir "$stage/AppIcon.iconset"
for size in 16 32 128 256 512; do
    /usr/bin/sips -s format png -z "$size" "$size" "$icon" --out "$stage/AppIcon.iconset/icon_${size}x${size}.png" >/dev/null
    double=$((size * 2))
    /usr/bin/sips -s format png -z "$double" "$double" "$icon" --out "$stage/AppIcon.iconset/icon_${size}x${size}@2x.png" >/dev/null
done
/usr/bin/iconutil -c icns -o "$resources/AppIcon.icns" "$stage/AppIcon.iconset"
/usr/bin/plutil -lint "$contents/Info.plist"
/usr/bin/codesign --force --sign - "$app"
/usr/bin/codesign --verify --strict "$app"

if [[ -e "$output" || -L "$output" ]]; then
    if [[ -L "$output" || "$(/usr/libexec/PlistBuddy -c 'Print CFBundleIdentifier' "$output/Contents/Info.plist" 2>/dev/null)" != org.mansui.cat ]]; then
        echo "输出位置已有其他文件：$output" >&2
        exit 1
    fi
    mv -- "$output" "$stage/previous.app"
fi
if ! mv -- "$app" "$output"; then
    if [[ -d "$stage/previous.app" ]]; then
        mv -- "$stage/previous.app" "$output"
    fi
    exit 1
fi
printf '已生成 %s\n' "$output"
