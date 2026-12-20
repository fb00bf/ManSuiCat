#!/bin/bash
# Make and verify a standalone Apple Silicon release using the pinned OpenJDK.
set -euo pipefail
if [[ "$(uname -m)" != arm64 ]]; then
    echo '请在 Apple 芯片的 Mac 上使用原生终端打包。' >&2
    exit 1
fi
here="$(cd -- "$(dirname -- "$0")" && pwd -P)"
project="$(cd -- "$here/.." && pwd -P)"
cache="$project/.local/mac-package"
release="$project/dist/release"
mkdir -p "$cache" "$release"
stage="$(mktemp -d "$cache/build.XXXXXXXX")"
mounted=false
function cleanup {
    if [[ "$mounted" = true ]]; then
        /usr/bin/hdiutil detach "$stage/mount" || return 1
    fi
    rm -rf -- "$stage"
}
trap cleanup EXIT

corretto=17.0.21.1.2
checksum=111f743800958e4b013f46a53c7f86dd43a0815a0ca8407a52ed699d2d855b60
archive="amazon-corretto-$corretto-macosx-aarch64.tar.gz"
verify_jdk() {
    printf '%s  %s\n' "$checksum" "$1" | /usr/bin/shasum -a 256 -c -s
}
if [[ ! -f "$cache/$archive" ]] || ! verify_jdk "$cache/$archive"; then
    /usr/bin/curl --fail --silent --show-error --location --retry 2 --connect-timeout 15 --max-time 900 \
        -o "$stage/$archive" "https://corretto.aws/downloads/resources/$corretto/$archive"
    verify_jdk "$stage/$archive" || { echo "SHA-256 mismatch for $archive" >&2; exit 1; }
    mv -f -- "$stage/$archive" "$cache/$archive"
fi
/usr/bin/tar -xzf "$cache/$archive" -C "$stage"
export MANSUI_PACKAGE_JDK="$stage/amazon-corretto-17.jdk/Contents/Home"
"$here/build.sh"

app="$project/dist/ManSuiCat.app"
version="$(/usr/libexec/PlistBuddy -c 'Print CFBundleShortVersionString' "$app/Contents/Info.plist")"
file="ManSuiCat-$version-macos-arm64.dmg"
python3 -m venv "$stage/env"
"$stage/env/bin/python" -m pip install --disable-pip-version-check --only-binary=:all: \
    --require-hashes -r "$here/dmg/requirements.txt"
# dmgbuild combines both resolutions into a single HiDPI TIFF for Finder.
/usr/bin/sips --resampleWidth 600 "$here/dmg/background@2x.png" --out "$stage/background.png" >/dev/null
cp "$here/dmg/background@2x.png" "$stage/"
"$stage/env/bin/dmgbuild" -s "$here/dmg/settings.py" -D "app=$app" \
    -D "background=$stage/background.png" ManSuiCat "$stage/$file"

# Simulate dragging the app from the read-only image into a writable folder.
/usr/bin/hdiutil verify "$stage/$file"
mkdir "$stage/mount" "$stage/install"
/usr/bin/hdiutil attach -readonly -nobrowse -mountpoint "$stage/mount" "$stage/$file"
mounted=true
test "$(readlink "$stage/mount/Applications")" = /Applications
installed="$stage/install/ManSuiCat.app"
/usr/bin/ditto "$stage/mount/ManSuiCat.app" "$installed"
/usr/bin/hdiutil detach "$stage/mount"
mounted=false
diff -qr "$app" "$installed"
/usr/bin/codesign --verify --deep --strict "$installed"
"$installed/Contents/Resources/runtime/bin/java" --version
test -s "$installed/Contents/Frameworks/libManSuiGlass.dylib"
MANSUI_REQUIRE_GLASS=true "$here/test-motion.sh" "$installed"
mv -f -- "$stage/$file" "$release/$file"
/usr/bin/shasum -a 256 "$release/$file"
