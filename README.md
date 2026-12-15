<p align="center">
  <img src="docs/images/macos/desktop.png" width="100%" alt="Six Man Sui pets run, play with a kitten, make a heart and climb around a Mac window at sunset">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">
  A desktop companion for macOS and Windows. Give her a window ledge and a friend.
</p>

<p align="center">
  <strong>English</strong> · <a href="README.zh-CN.md">简体中文</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/latest">v1.0.1</a> · <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-macos-arm64.zip"><img src="docs/images/download/macos.svg" height="36" alt="Download macOS ARM64"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-windows-x64-setup.exe"><img src="docs/images/download/setup.svg" height="36" alt="Download Windows EXE"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-windows-x64-portable.zip"><img src="docs/images/download/portable.svg" height="36" alt="Download Windows ZIP"></a>
</p>

## Meet Man Sui

Open the app and one pet appears on your desktop. Drag her onto a window ledge, then right-click her and choose **Actions → Pet the cat**. On a Mac, Control-click works too.

Choose **Split** to give her a friend. Once the new pet lands, put both on the same window ledge or stretch of desktop floor. When both are free, try **Hug a friend**. Leave some room above them for **Toss a friend**.

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/macos/actions-en-GB.png" alt="Pet menu showing all ten actions with Pet the cat highlighted"><br><strong>Pet menu · Actions</strong></td>
    <td align="center" width="50%"><img src="docs/images/macos/appearance-en-GB.png" alt="Appearance menu with Normal at 100% and Liquid Glass selected at 80%"><br><strong>Pet menu · Appearance</strong></td>
  </tr>
</table>

If the menu opens in Chinese, choose **语言 → English** on a pet or the tray icon. All menus and action names switch together. The app remembers your choice across launches and supports 21 languages.

## Settings

Right-click a pet and choose **Settings** below **Language**. You can also open it from the Windows tray or the Mac menu bar. On a multi-monitor setup, Settings opens on the same display as the menu. Closing Settings leaves your pets on the desktop.

<p align="center">
  <img src="docs/images/macos/settings-en-GB.png" width="480" alt="ManSuiCat settings with Launch at login on, version 1.0.1 and a Check for updates button">
</p>

- **System** · Launch at login is off by default. Turn it on to start ManSuiCat the next time you sign in to this account. On macOS 13 or later, look for **ManSuiCat** in **System Settings → General → Login Items → Open at Login**. Return to ManSuiCat settings to refresh the switch after a change. Turn it off before moving or removing the app.
- **Version &amp; updates** · Select **Check for updates** to contact GitHub. If you choose to update, ManSuiCat verifies the download against the release SHA-256 checksum. The Mac app replaces itself and restarts. Windows opens the setup wizard or, for portable copies, the folder containing the ZIP to extract.
- **Upgrading from v0.9.0 or earlier** · Use the downloads below or Homebrew for this first upgrade. For Homebrew installations, keep using Homebrew to keep the recorded version in sync.

## Appearance and opacity

Right-click a pet and open **Appearance**. Click a look to switch to it, or scroll over its row with a mouse or trackpad to change opacity. Each step adjusts opacity by 5 percentage points, from 10% to 100%. Lower values let more of your desktop show through.

Each pet remembers both levels until you quit. **Split** always creates a new pet in **Normal at 100%** and leaves the original unchanged.

These Mac screenshots use the same pose and background. Compare the light along her bangs and the colors that show through her hair.

**Normal** · Windows and macOS · 100% by default

<img src="docs/images/macos/normal.png" width="100%" alt="Normal at 10%, 25%, 40%, 60%, 80% and 100% opacity against the same sunset">

**Liquid Glass** · macOS 26 and later · 80% by default

<img src="docs/images/macos/liquid-glass.png" width="100%" alt="Liquid Glass at 10%, 25%, 40%, 60%, 80% and 100% opacity with the sunset shining through her hair">

## In motion

See all ten menu actions and the split animation in the Mac build. **Crawl** adapts to the surface, so you can see it both on the floor and on a wall. Grayed-out actions become available when the pet has the right footing, space or company.

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/heart.gif" width="256" alt="Man Sui twirls into a golden outfit and makes a finger heart"><br><strong>Make a heart</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/cat.gif" width="256" alt="A kitten pounces while Man Sui pets it"><br><strong>Pet the cat</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/sit.gif" width="256" alt="Man Sui takes a few steps and sits down"><br><strong>Sit down</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/swing.gif" width="256" alt="Man Sui swings her legs over a ledge"><br><strong>Swing legs</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/look.gif" width="256" alt="Man Sui turns toward the moving Mac pointer"><br><strong>Sit facing cursor</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/run.gif" width="256" alt="Man Sui runs back and forth"><br><strong>Run</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/crawl.gif" width="256" alt="Man Sui crawls along a flat surface"><br><strong>Crawl</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/climb.gif" width="256" alt="Man Sui clings to a vertical edge and climbs"><br><strong>Crawl on a wall</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/jump.gif" width="256" alt="Man Sui jumps, lands and tumbles"><br><strong>Jump</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/split.gif" width="256" alt="A second Man Sui springs out and lands nearby"><br><strong>Split</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/hug.gif" width="256" alt="Two pets run together for a hug"><br><strong>Hug a friend</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/toss.gif" width="256" alt="One pet tosses the other into the air"><br><strong>Toss a friend</strong></td>
  </tr>
</table>

### More controls

- **Follow cursor** applies to one pet. Choosing an action turns off following for that pet. Opening the menu pauses only the selected pet until the pointer leaves.
- **Pet size** changes all pets in six steps from 20% to 120%. **Pet limit** accepts 1 to 20. Lowering the limit removes excess pets and keeps the selected one.
- **Remove** dismisses one pet. **Quit** closes the app. Reopening the app or left-clicking the tray icon leaves existing pets alone.
- **Multiple displays on Windows** are supported. Man Sui starts on the screen with your pointer. Drag her to another display to move her there. Roaming and following stay on the current display.

<details>
<summary>See the pet size controls in the Mac menu bar</summary>

<img src="docs/images/macos/tray-en-GB.png" width="548" alt="See the pet size controls in the Mac menu bar">

</details>

## Install

**All three [v1.0.1 downloads](https://github.com/fb00bf/ManSuiCat/releases/tag/v1.0.1) include Java 17 and the character assets.** No system Java installation is needed.

| Platform | Download | Launch |
| --- | --- | --- |
| Windows x64 | [EXE installer · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-windows-x64-setup.exe) | Choose an install folder, then open ManSuiCat from Start |
| Windows x64 | [Portable ZIP · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-windows-x64-portable.zip) | Extract the entire folder, then double-click `ManSuiCat.exe` |
| Apple silicon · macOS 11+ | [Mac ZIP · 32 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/ManSuiCat-1.0.1-macos-arm64.zip) | Unzip and drag `ManSuiCat.app` to Applications |

Windows binaries are unsigned. The Mac app is ad hoc signed and lacks Apple notarization. Your system may prompt you on first launch. Download from this repository and check the [SHA-256 checksums](https://github.com/fb00bf/ManSuiCat/releases/download/v1.0.1/SHA256SUMS.txt). [Latest release](https://github.com/fb00bf/ManSuiCat/releases/latest)

**First launch on Mac** · If macOS cannot verify the developer, check the source and checksum first. If you trust this copy, try opening ManSuiCat in Finder, then go to **System Settings → Privacy & Security** and choose **Open Anyway** for ManSuiCat. If the button has disappeared, try opening the app again. Stop if macOS reports malware or a damaged file. See [Apple’s guide](https://support.apple.com/en-us/102445).

### Install with Homebrew

On Apple silicon Macs with [Homebrew](https://brew.sh/), run the following commands to install this repository’s [Cask](Casks/mansuicat.rb) and launch the app. If you previously installed manually, quit and move the old app out of Applications first to prevent a name conflict.

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git && brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

<details>
<summary><strong>Update or remove</strong></summary>

Choose **Quit** from the pet menu first. Normal removal keeps preferences.

- **Homebrew** users can run `brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat` to update or `brew uninstall --cask fb00bf/mansuicat/mansuicat` to remove.
- **Manual Mac installs** can be updated by replacing the app or removed by moving it to the Trash.
- **Windows installer** users can run a newer installer to upgrade. Remove ManSuiCat from Installed apps in Windows Settings.
- **Portable Windows** users can extract the next release into a fresh folder and delete the old folder. Both editions share preferences under `%LOCALAPPDATA%\ManSuiCat`.

</details>

## Development

[Roadmap](docs/roadmap.md) · [Packaging](docs/packaging.md) · [Windows build notes](win/README.md)

<details>
<summary><strong>Build from source</strong></summary>

Use JDK 17. The [character frames and configuration](src/embedded) are included. The first build downloads Nashorn, ASM and, on Windows, JNA. It checks the [shared](src/dependencies.sha256) and [Windows](win/jna.sha256) SHA-256 manifests and caches dependencies under `.local/deps`.

### macOS

Install the Xcode Command Line Tools. Building Liquid Glass requires the macOS 26 SDK or later. From the repository root, build and run the tests, then quit any previous version before installing.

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

</details>

The [shared engine](src/README.md) handles animation, menus and movement. [mac](mac) and [win](win) implement platform windows and geometry. [Pack.java](src/build/Pack.java) selects the 54 Man Sui frames and matching XML. [Icons.java](src/build/Icons.java) prepares the tray image and Windows icon from a shared source.

## Acknowledgments

| Contributor | Contribution |
| --- | --- |
| **Neuro desktop pet team** | The desktop companion code that ManSuiCat builds on. |
| **乐观者之说** | The Bilibili creator who gave us permission to make this adaptation. [Find the original video on Bilibili](https://search.bilibili.com/all?keyword=点击领取满穗桌宠) |
| **杂食咸鱼** | The artist behind Man Sui’s character illustrations. |

We also thank Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors.

We adapted the engine from Neurolings.jar using CFR 0.152. See the [engine license](src/SHIMEJI-LICENSE.txt) and [third-party notices](src/notices/THIRD-PARTY.txt). The [MIT license](LICENSE) applies to independent code additions. The character art and app icon remain with their respective rights holders.
