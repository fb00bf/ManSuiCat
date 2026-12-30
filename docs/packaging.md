# Packaging ManSuiCat

Use a clean checkout with network access for the first build. Release downloads belong in `dist/release` and on GitHub Releases. Only source assets, packaging scripts and checksums go into Git.

**发布约定**　Mac 在本地打包、运行和验证 Homebrew。Windows 优先使用 GitHub Actions，从首次触发起最多等 20 分钟，含排队时间。到时仍未完成，立即告知维护者并附上提交号、运行链接和剩余步骤，交由 Windows 实机验证。不要自动重试或重新计时。

## Apple silicon

Build and verify the Mac DMG locally on a logged-in Apple silicon Mac with Python 3.9 or later and the macOS 26 SDK or newer. Run from an arm64 terminal.

```sh
MANSUI_TEST_LIVE=true ./mac/package.sh
```

Development builds with older SDKs support Normal only. The release script requires the Liquid Glass library in the extracted app and checks that it loads on macOS 26 and later. It also checks the pinned Corretto 17 archive, builds an app with a trimmed Java runtime, signs it locally, and builds a DMG using [dmgbuild](../mac/dmg/requirements.txt) in a temporary virtual environment. It verifies the image, mounts it read-only, checks the Applications shortcut, and copies the app out before ejecting the disk. The script compares the copy with the original, checks its signature and runs the tests against that copy. Live tests also check all three characters at six scales in real windows, Liquid Glass on supported systems, all three menu palettes, adding Lin Pianpian from the tray, quitting immediately after editing three pets, restoring their independent settings and ignoring duplicate launches. This build has no Developer ID signature or Apple notarization.

### Verify launch at login on a Mac

Use a test account and the installed app. The automated tests do not sign out of macOS.

1. On macOS 13 or later, start with **Launch at login** off. Turn it on and look for **ManSuiCat** under **Open at Login** in System Settings. If approval is required, check that the app prompts for it and shows the switch as off until approved.
2. Disable or remove the item in System Settings. Reopen ManSuiCat settings and confirm the switch is off. Turn it back on, quit the app, then sign out and back in. Confirm the saved pets return once with their individual preferences. A new profile starts with one Man Sui. Repeat with the switch off and confirm no pet appears.
3. Upgrade v1.0.0 in place with launch at login enabled. Confirm the native item is active before the old `org.mansui.cat.login.plist` is removed. Repeat the sign-in check. Upgrade again from a copy with startup disabled and confirm it stays off.
4. On macOS 11 and 12, repeat the sign-in checks using the existing per-user LaunchAgent.

## Windows x64

[Package checks](../.github/workflows/packages.yml) builds and tests both Windows editions on GitHub Actions after changes to Windows, shared sources, assets or the workflow on `main` and pull requests. For a release commit without a run, trigger it once with `gh workflow run packages.yml --ref main` or select the branch in Actions. A successful run keeps the `windows` artifact for two days.

```sh
gh run list --workflow packages.yml --commit "$(git rev-parse HEAD)" --json databaseId,createdAt,status,conclusion,url
```

Run `python3 win/wait-for-check.py RUN_ID` from the repository root with the first run’s numeric ID. It prints the commit and URL, exits with 0 on success, 1 on failure, or 124 at the waiting limit. It does not cancel the remote job or send messages.

**Stop waiting 20 minutes after the first trigger, including queue time.** Record the deadline from `createdAt` and check it while the run is queued or running. GitHub's job timeout only covers execution. If the deadline passes, immediately send the maintainer the commit, run URL, current status and remaining Windows steps. Hand off to a Windows machine without automatically retrying or restarting the clock. Report an earlier failure as soon as it occurs.

### Manual Windows verification

Use JDK 17, Python 3.9+, curl and NSIS 3 with `makensis` on PATH. This step also runs on macOS with `brew install nsis`.

```sh
python3 win/package.py
```

On Windows, use `python win/package.py`. The build verifies Azul Zulu 17 and dependencies. Both editions use the same payload. The installer registers a per-user uninstall entry and Start menu shortcut.

Run `win/run.ps1 -BuildOnly` followed by `win/test-motion.ps1` to check the shared motion tests, saving and restoring up to 50 pets, monitor changes, DPI conversion and all poses in both character packs. Add `-Live` to the test command on an interactive desktop to verify the menu and compare the visible sprite with its expected silhouette on each monitor.

In a clean Windows test account, place one pair of installer and portable downloads in `dist/release` and run `pwsh -File win/test-package.ps1`. This test installs and removes the app, checks for a visible desktop pet without system Java, and restores all three characters and a second Man Sui from an isolated save in a folder whose name contains Chinese characters. A second launch must preserve both the original process and the saved group. It samples both clickable and transparent pixels within a monitor's work area. It stops if an existing installation or data directory is present. Use `-PortableOnly` to check just the ZIP with temporary preferences on a developer machine.

## Release checklist

1. Update the version in [Main.java](../src/main/java/com/group_finity/mascot/Main.java) and [Info.plist](../mac/Info.plist). Increase the bundle build number. Check [third-party notices](../src/notices/THIRD-PARTY.txt) and artwork distribution terms.
2. Update both READMEs and changelogs. Each changelog needs a section headed `## X.Y.Z` for the release notes.
3. Push the release commit to `main`. Verify the Mac DMG locally and check the Windows result for that same commit. After a successful Windows run, download both tested files with `gh run download RUN_ID --name windows --dir dist/release`. For a manual handoff, copy the two files that passed on Windows instead. Keep only the current release files in the staging directory.
4. From the repository root on the Mac, publish the three verified files together. Tags and release events do not trigger another build or publish step. Use the GitHub CLI with write access to this repository.

```bash
set -eu
version=$(plutil -extract CFBundleShortVersionString raw -o - mac/Info.plist)
tag="v$version"
prefix="ManSuiCat-$version"
for log in CHANGELOG.zh-CN.md CHANGELOG.md; do
  awk -v version="$version" '/^## / {if (p) exit; p=($2==version); next} p' "$log"
done > dist/notes.md
test -s dist/notes.md
(
  cd dist/release
  files=("$prefix-windows-x64-setup.exe" "$prefix-windows-x64-portable.zip" "$prefix-macos-arm64.dmg")
  shasum -a 256 "${files[@]}" > SHA256SUMS.txt
  gh release create "$tag" --target "$(git rev-parse HEAD)" --title "ManSuiCat $tag" \
    --notes-file ../notes.md "${files[@]}" SHA256SUMS.txt
)
```

5. Download the published files into a fresh directory and run `shasum -a 256 -c SHA256SUMS.txt` there. Update both README download links and [the Homebrew Cask](../Casks/mansuicat.rb) with the published version and Mac DMG digest. Push the changes to `main`.
6. Verify Homebrew locally with a clean installation. Confirm the app version matches the release, verify its signature and open the app from Finder to check first launch. For a trusted, verified download, handle any first-launch prompt as described in the [README](../README-EN.md#install). Confirm a new profile starts with one pet and an existing profile restores its saved pets. Try a second launch and confirm the original process and group stay in place. Then check the bundled Java version. Launching the embedded Java executable first can produce a separate prompt. The [Homebrew workflow](../.github/workflows/homebrew.yml) is available for optional manual diagnostics. Publishing never waits for a GitHub Mac runner.
