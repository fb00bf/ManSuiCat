# ManSuiCat

English · [简体中文](README.zh-CN.md) · [Changelog](CHANGELOG.md) · [Roadmap](docs/roadmap.md)

<img src="assets/ManSuiCat.jpg" width="116" alt="Man Sui, the desktop companion">

ManSuiCat is a desktop pet for macOS and Windows. Man Sui walks along window ledges, crawls through tight spaces, hangs from screen edges and plays with other pets. Each pet can follow your pointer independently.

## Install

**All three [v0.8.0 downloads](https://github.com/fb00bf/ManSuiCat/releases/tag/v0.8.0) include Java 17 and the character assets.** No system Java installation is needed.

| Platform | Download | Launch |
| --- | --- | --- |
| Windows x64 | [EXE installer · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-windows-x64-setup.exe) | Choose an install folder, then open ManSuiCat from Start |
| Windows x64 | [Portable ZIP · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-windows-x64-portable.zip) | Extract the entire folder, then double-click `ManSuiCat.exe` |
| Apple silicon · macOS 11+ | [Mac ZIP · 32 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-macos-arm64.zip) | Unzip and drag `ManSuiCat.app` to Applications |

Windows binaries are unsigned. The Mac app is ad hoc signed and lacks Apple notarization. Your system may prompt you on first launch. Download from this repository and check the [SHA-256 checksums](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/SHA256SUMS.txt). [Latest release](https://github.com/fb00bf/ManSuiCat/releases/latest)

### Install with Homebrew

On Apple silicon Macs with [Homebrew](https://brew.sh/), run the following commands to install this repository’s [Cask](Casks/mansuicat.rb) and launch the app. If you previously installed manually, quit and move the old app out of Applications first to prevent a name conflict.

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git && brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

### Update or remove

Choose **退出** from the pet menu first. Normal removal keeps preferences.

- **Homebrew** users can run `brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat` to update or `brew uninstall --cask fb00bf/mansuicat/mansuicat` to remove.
- **Manual Mac installs** can be updated by replacing the app or removed by moving it to the Trash.
- **Windows installer** users can run a newer installer to upgrade. Remove ManSuiCat from Installed apps in Windows Settings.
- **Portable Windows** users can extract the next release into a fresh folder and delete the old folder. Both editions share preferences under `%LOCALAPPDATA%\ManSuiCat`.

## Getting started

Launch ManSuiCat and one Man Sui appears directly on the desktop. No main window opens. Once a pet is on screen, reopening the app or left-clicking its tray icon leaves the existing pets alone.

Drag a pet to pick her up. Right-click her to open the menu. On macOS you can also Control-click. Only the selected pet pauses, and moving the pointer away closes the menu.

<p>
  <img src="docs/images/menu.png" width="214" align="top" alt="Pet menu with Language above Quit">
  <img src="docs/images/actions.png" width="156" align="top" alt="Actions menu starting with the heart gesture and playing with a cat">
  <img src="docs/images/tray.png" width="214" align="top" alt="Tray menu">
</p>

Choose **删除** to remove the selected pet. To close all pets and quit ManSuiCat, choose **退出** below **语言**.

## Controls

- **动作** lists **万穗** (the heart gesture), **逗猫** (play with a cat), sit, swing legs, sit facing the pointer, run, crawl, jump, hug and toss. Unavailable actions turn gray. Playing with the cat adds no pets.
- **分化** reserves one slot and plays five frames before the new pet jumps out. The new pet starts with pointer following off. Dragging or removing the parent cancels the split. A paused pet splits immediately.
- **跟随鼠标** toggles pointer following. A manual action turns it off for the initiating pet. Hug and toss need an available partner on the same continuous surface.
- **全局缩放** sets all pets to 20–120% in 20% steps. **全局上限** sets a shared limit of 1–20. Reducing the limit removes excess pets, keeping the selected one.
- Right-click the menu bar or tray icon for size, pet limit, language and quit. Select **语言** on any pet or the tray to switch all menus and action names to one of 21 languages. The choice persists across launches.
- On Windows, pets start on the display with your pointer. Drag a pet to switch screens. Walking and following stay on the current display.

## Build from source

Use JDK 17. The [character frames and configuration](src/embedded) are included. The first build downloads Nashorn, ASM and, on Windows, JNA. It checks the [shared](src/dependencies.sha256) and [Windows](win/jna.sha256) SHA-256 manifests and caches dependencies under `.local/deps`.

### macOS

Install the Xcode Command Line Tools. From the repository root, build and run the tests, then quit any previous version before installing.

```sh
./mac/build.sh
./mac/test-motion.sh
./mac/install.sh
open /Applications/ManSuiCat.app
```

The development build uses the Mac’s Java 17 installation. Run `dist/ManSuiCat.app` directly or install it as shown above. On Apple silicon, `./mac/package.sh` downloads a verified Corretto 17 JDK and builds a ZIP with a trimmed runtime. See [packaging](docs/packaging.md) for both platforms.

On first launch, ManSuiCat copies previous preferences from `~/Library/Application Support/ManSuiCompanion` if available. Current settings and logs live in `~/Library/Application Support/ManSuiCat`. The app estimates the bottom Dock's width when Accessibility access is unavailable.

### Windows

With Windows PowerShell 5.1 or PowerShell 7 and JDK 17, run from the repository root.

```powershell
.\win\run.ps1
```

Use `-BuildOnly` to compile without launching. See the [Windows build notes](win/README.md) for path overrides. Preferences live under `%LOCALAPPDATA%\ManSuiCat`.

## Development and credits

The [shared engine](src/README.md) handles animation, menus and movement. [mac](mac) and [win](win) implement platform windows and geometry. [Pack.java](src/build/Pack.java) selects the 54 Man Sui frames and matching XML. [Icons.java](src/build/Icons.java) prepares the tray image and Windows icon from a shared source.

The engine was adapted from the original Neurolings.jar using CFR 0.152. Thanks to Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors. See the [engine license](src/SHIMEJI-LICENSE.txt) and the [MIT license for independent additions](LICENSE). The character artwork, app icon and third-party dependencies have separate rights. See the [third-party notices and credits](src/notices/THIRD-PARTY.txt).
