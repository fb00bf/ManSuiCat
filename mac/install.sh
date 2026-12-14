#!/bin/bash
set -euo pipefail

if [[ "${1:-}" == -h || "${1:-}" == --help || $# -gt 1 ]]; then
    printf '用法：%s [应用程序目录]\n默认安装到 /Applications。\n' "$0"
    if [[ $# -gt 1 ]]; then exit 2; fi
    exit 0
fi

here="$(cd -- "$(dirname -- "$0")" && pwd -P)"
project="$(cd -- "$here/.." && pwd -P)"
app_name='ManSuiCat.app'
bundle_id='org.mansui.cat'
source_app="$project/dist/$app_name"
directory="${1:-/Applications}"

fail() {
    printf '%s\n' "$1" >&2
    exit 1
}

verify_app() {
    local app="$1" id
    [[ -d "$app" && ! -L "$app" && -x "$app/Contents/MacOS/ManSuiCat" ]] || return 1
    id="$(/usr/libexec/PlistBuddy -c 'Print CFBundleIdentifier' "$app/Contents/Info.plist" 2>/dev/null)" || return 1
    [[ "$id" == "$bundle_id" ]] || return 1
    /usr/bin/codesign --verify --strict "$app"
}

verify_app "$source_app" || fail '找不到有效的桌宠应用。请先运行 mac/build.sh。'
applications="$(cd -- "$directory" 2>/dev/null && pwd -P)" || fail "应用程序目录不存在或无法访问：$directory"
[[ -w "$applications" ]] || fail "当前用户无法写入：$applications"
destination="$applications/$app_name"

if [[ -e "$destination" || -L "$destination" ]]; then
    verify_app "$destination" || fail "已有无法识别的同名项目，已保留：$destination"
fi

stage="$(/usr/bin/mktemp -d "$applications/.mansui-install.XXXXXXXX")"
ready="$stage/$app_name"
backup="$stage/backup/$app_name"
installed=false

cleanup() {
    if ! "$installed" && [[ -e "$backup" ]]; then
        if ! /bin/mv -n -- "$backup" "$applications" || [[ -e "$backup" ]]; then
            printf '无法自动恢复原应用，已将它保留在 %s\n' "$backup" >&2
            return
        fi
    fi
    /bin/rm -rf -- "$stage"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

/usr/bin/ditto "$source_app" "$ready"
verify_app "$ready" || fail '安装前验证失败，现有应用未被更改。'

if [[ -e "$destination" || -L "$destination" ]]; then
    verify_app "$destination" || fail "已有无法识别的同名项目，已保留：$destination"
    /bin/mkdir -- "$stage/backup"
    /bin/mv -- "$destination" "$stage/backup"
fi

# Move into the parent directory so a newly appeared target is never used as a container.
/bin/mv -n -- "$ready" "$applications"
[[ ! -e "$ready" ]] || fail "安装位置出现了同名项目，已保留：$destination"
installed=true
printf '已安装 %s\n' "$destination"
