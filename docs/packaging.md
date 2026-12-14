# Packaging ManSuiCat

Use a clean checkout with network access for the first build. Release downloads belong in `dist/release` and on GitHub Releases. Only source assets, packaging scripts and checksums go into Git.

## Apple silicon

With the Xcode Command Line Tools installed, run from an arm64 terminal.

```sh
./mac/package.sh
```

The script checks the pinned Corretto 17 archive, builds an app with a trimmed Java runtime, signs it locally, and tests an extracted copy of the ZIP. On a logged-in desktop, `MANSUI_TEST_LIVE=true ./mac/package.sh` also checks real windows, menus and repeated launches. This build has no Developer ID signature or Apple notarization.

## Windows x64

Use JDK 17, Python 3.9+, curl and NSIS 3 with `makensis` on PATH. This step also runs on macOS with `brew install nsis`.

```sh
python3 win/package.py
```

On Windows, use `python win/package.py`. The build verifies Azul Zulu 17 and dependencies. Both editions use the same payload. The installer registers a per-user uninstall entry and Start menu shortcut.

In a clean Windows test account, place one pair of installer and portable downloads in `dist/release` and run `pwsh -File win/test-package.ps1`. This test installs and removes the app, checks for a visible desktop pet without system Java, and exercises repeat launches and a folder name containing Chinese characters. It stops if an existing installation or data directory is present.

## Release checklist

1. Update the version in [Main.java](../src/main/java/com/group_finity/mascot/Main.java) and [Info.plist](../mac/Info.plist). Increase the bundle build number. Check [third-party notices](../src/notices/THIRD-PARTY.txt) and artwork distribution terms.
2. Build and test both platforms. Generate checksums for the exact release files, for example `(cd dist/release && shasum -a 256 ManSuiCat-0.7.0-* > SHA256SUMS.txt)`. Substitute the release version. The build timestamps affect the checksums.
3. Update the version and Mac ZIP digest in [the Homebrew Cask](../Casks/mansuicat.rb), both READMEs and changelogs. Push the tested commit and create the matching version tag.
4. Publish the three binaries and `SHA256SUMS.txt` together. [Package checks](../.github/workflows/packages.yml) rebuild from source on code changes and test the public downloads on release. Verify Homebrew installation on an Apple silicon Mac using the [README](../README.md).
