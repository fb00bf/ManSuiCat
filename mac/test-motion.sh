#!/bin/bash
set -euo pipefail
project="$(cd -- "$(dirname -- "$0")/.." && pwd -P)"
app="${1:-$project/dist/ManSuiCat.app}"
contents="$(cd -- "$app/Contents" && pwd -P)"
java="$contents/Resources/java"
jdk="${MANSUI_PACKAGE_JDK:-$(/usr/libexec/java_home -F -v 17)}"
runtime="$jdk"
if [[ -x "$contents/Resources/runtime/bin/java" && "${MANSUI_TEST_IDLE:-false}" != true ]]; then
    runtime="$contents/Resources/runtime"
fi
work="$(mktemp -d "${TMPDIR:-/tmp}/mansui-motion.XXXXXXXX")"
trap 'rm -rf -- "$work"' EXIT
classpath="$work:$java/ManSuiCat.jar:$java/deps/*"
"$jdk/bin/javac" --release 17 -encoding UTF-8 -cp "$classpath" -d "$work" "$project"/src/test/java/*.java \
    "$project/mac/tests/MacRenderingTest.java" "$project/mac/tests/IdleProfile.java" "$project/mac/tests/StartupTest.java" \
    "$project/mac/tests/MacLoginItemTest.java"
cd "$work"
ln -s "$contents/Resources/pack/img" img
ln -s "$contents/Resources/pack/characters" characters
cp -R "$contents/Resources/pack/conf" conf
printf 'handlers=java.util.logging.ConsoleHandler\n.level=WARNING\n' > conf/logging.properties
test_java=("$runtime/bin/java" -Dapple.awt.UIElement=true -Djava.util.logging.config.file=conf/logging.properties
    -Dmansui.dock.library="$contents/Frameworks/libDockGeometry.dylib" -cp "$classpath")
"${test_java[@]}" com.group_finity.mascot.PlatformTraversalTest
"${test_java[@]}" com.group_finity.mascot.PopulationTest
"${test_java[@]}" com.group_finity.mascot.PetStoreTest
"${test_java[@]}" com.group_finity.mascot.PetSessionTest
"${test_java[@]}" com.group_finity.mascot.ai.CodexSourceTest
"${test_java[@]}" com.group_finity.mascot.ai.DeepSeekSourceTest
"${test_java[@]}" -Dmansui.test.live="${MANSUI_TEST_LIVE:-false}" com.group_finity.mascot.ai.AiLinkTest
"${test_java[@]}" com.group_finity.mascot.settings.LoginItemTest
"${test_java[@]}" com.group_finity.mascot.settings.MacLoginItemTest
"${test_java[@]}" com.group_finity.mascot.settings.ReleaseClientTest
"${test_java[@]}" com.group_finity.mascot.FollowMouseTest
"${test_java[@]}" com.group_finity.mascot.CompanionActionsTest
"${test_java[@]}" com.group_finity.mascot.PetActionTest
"${test_java[@]}" -Dmansui.test.live="${MANSUI_TEST_LIVE:-false}" com.group_finity.mascot.PetMenuTest
if [[ "${MANSUI_TEST_LIVE:-false}" == true ]]; then
    xcrun clang -fobjc-arc -framework AppKit "$project/mac/tests/WindowLevels.m" -o "$work/WindowLevels"
fi
"${test_java[@]}" -Dmansui.test.live="${MANSUI_TEST_LIVE:-false}" \
    -Dmansui.requireGlass="${MANSUI_REQUIRE_GLASS:-false}" com.group_finity.mascot.mac.MacRenderingTest
if [[ "${MANSUI_TEST_IDLE:-false}" == true ]]; then
    "${test_java[@]}" com.group_finity.mascot.IdleProfile
fi
if [[ "${MANSUI_TEST_LIVE:-false}" == true ]]; then
    "${test_java[@]}" com.group_finity.mascot.StartupTest
fi
