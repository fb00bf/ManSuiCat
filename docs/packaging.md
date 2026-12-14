# Packaging ManSuiCat

Use a clean checkout with network access for the first build. Release downloads belong in `dist/release` and on GitHub Releases. Only source assets, packaging scripts and checksums go into Git.

## Apple silicon

Use the macOS 26 SDK or newer to build release packages. Run from an arm64 terminal.

```sh
./mac/package.sh
```

Development builds with older SDKs support Normal only. The release script requires the Liquid Glass library in the extracted app and checks that it loads on macOS 26 and later. It also checks the pinned Corretto 17 archive, builds an app with a trimmed Java runtime, signs it locally, and tests an extracted copy of the ZIP. On a logged-in desktop, `MANSUI_TEST_LIVE=true ./mac/package.sh` also checks real windows, menus and repeated launches. This build has no Developer ID signature or Apple notarization.

## Windows x64

Use JDK 17, Python 3.9+, curl and NSIS 3 with `makensis` on PATH. This step also runs on macOS with `brew install nsis`.

```sh
python3 win/package.py
```

On Windows, use `python win/package.py`. The build verifies Azul Zulu 17 and dependencies. Both editions use the same payload. The installer registers a per-user uninstall entry and Start menu shortcut.

Run `win/run.ps1 -BuildOnly` followed by `win/test-motion.ps1` to check the shared motion tests, monitor changes, DPI conversion and all 54 poses. Add `-Live` to the test command on an interactive desktop to verify the menu and compare the visible sprite with its expected silhouette on each monitor.

In a clean Windows test account, place one pair of installer and portable downloads in `dist/release` and run `pwsh -File win/test-package.ps1`. This test installs and removes the app, checks for a visible desktop pet without system Java, and exercises repeat launches and a folder name containing Chinese characters. It samples both clickable and transparent pixels within a monitor's work area. It stops if an existing installation or data directory is present. Use `-PortableOnly` to check just the ZIP with temporary preferences on a developer machine.

## Release checklist

1. Update the version in [Main.java](../src/main/java/com/group_finity/mascot/Main.java) and [Info.plist](../mac/Info.plist). Increase the bundle build number. Check [third-party notices](../src/notices/THIRD-PARTY.txt) and artwork distribution terms.
2. Update both READMEs and changelogs. Each changelog needs a section headed `## X.Y.Z` for the release notes.
3. Push the tested commit to main. After Windows and Apple silicon checks pass, push its matching `vX.Y.Z` tag. [Package checks](../.github/workflows/packages.yml) rebuilds and verifies both platforms, then publishes those exact three downloads with `SHA256SUMS.txt`.
4. Download and verify the published assets. Set the version and the published Mac ZIP digest in [the Homebrew Cask](../Casks/mansuicat.rb). Pushing this change to main runs the [Homebrew install check](../.github/workflows/homebrew.yml) on Apple silicon.
