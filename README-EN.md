<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="Lin Pianpian dances and Man Sui makes a heart. On nearby windows they hug, toss a friend, pet a kitten and swing their legs.">
</p>

<h1 align="center">ManSuiCat · Man Sui &amp; Lin Pianpian</h1>

<p align="center">Two desktop companions for Windows and macOS, with a fondness for window ledges.</p>

<p align="center">
  <a href="README.md">简体中文</a> · <strong>English</strong> · <a href="https://github.com/fb00bf/ManSuiCat/releases/latest">v1.2.0</a> · <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-macos-arm64.zip"><img src="docs/images/download/macos.svg" height="36" alt="Download macOS ARM64"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-setup.exe"><img src="docs/images/download/setup.svg" height="36" alt="Download Windows EXE"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-portable.zip"><img src="docs/images/download/portable.svg" height="36" alt="Download Windows ZIP"></a>
</p>

> Hi, I’m [fb00bf](https://github.com/fb00bf), the creator of ManSuiCat. I drew Lin Pianpian’s animations by hand, including all 18 frames of her dance. I hope you enjoy having her on your desktop!

## Meet Lin Pianpian

1. Start ManSuiCat. Man Sui arrives first. Right-click her or the tray icon and choose **Add → Lin Pianpian**. On Mac, you can also Control-click a pet or use the menu bar icon. If the menu opens in Chinese, choose **语言 → English**.
2. Once Lin Pianpian lands, right-click her and choose **Actions → Dance** in the celadon green menu. In Man Sui’s golden menu, choose **Actions → Make a heart** to see her change into her golden outfit.
3. Drag both pets onto the same window ledge or stretch of desktop floor. When both are free, try **Actions → Hug a friend**. Leave some room overhead for **Toss a friend**. If an action is greyed out, try a wider ledge.

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/macos/lin-en-GB.png" alt="Lin Pianpian’s celadon green menu with Dance highlighted"><br><strong>Lin Pianpian · Dance</strong></td>
    <td align="center" width="50%"><img src="docs/images/macos/mansui-en-GB.png" alt="Man Sui’s golden menu with Make a heart highlighted"><br><strong>Man Sui · Make a heart</strong></td>
  </tr>
</table>

## Playing together

- **Add and Split** · Add lets you pick either character. Split makes a second copy of the selected pet hop out from behind her. Both can run, jump, climb, play with a kitten and swing their legs over a ledge.
- **Follow cursor** · Let Lin Pianpian chase your pointer while Man Sui sits still. Choosing an action stops that pet from following. Opening a menu pauses only the selected pet.
- **Pet size and Pet limit** · All pets share six sizes from 20% to 120% and a limit of 1 to 20 pets. Lowering the limit removes excess pets and keeps the one you right-clicked.
- **Remove and Quit** · Remove dismisses the selected pet. Quit closes the app. Launching the app again leaves existing pets alone.
- **Multiple displays** · On Windows, Man Sui starts on the display under the pointer. Drag a pet to another screen to move her there. Roaming and cursor following stay on her current display.

<details>
<summary><strong>Appearance and opacity · Compare both looks on Lin Pianpian</strong></summary>

Right-click a pet and open **Appearance**. Click a mode to switch to it or scroll over its row to change opacity in five-point steps from 10% to 100%. Each pet remembers both levels until you quit. New pets start in Normal mode at 100%.

These Mac screenshots use the same dance pose and background. From left to right, opacity is set to 10%, 25%, 40%, 60%, 80% and 100%.

**Normal** · Windows and macOS · 100% by default

<img src="docs/images/macos/normal.png" width="100%" alt="Lin Pianpian in Normal mode from nearly transparent to fully opaque">

**Liquid Glass** · macOS 26 or later · 80% by default

<img src="docs/images/macos/liquid-glass.png" width="100%" alt="Sunset colours show through Lin Pianpian’s hair and sleeves in Liquid Glass mode">

</details>

<details>
<summary><strong>Language, launch at login and updates</strong></summary>

Right-click a pet or the tray icon and choose **Language** to switch between 21 languages. The app remembers your choice across launches. **Settings** opens on the same display as the menu.

<p align="center">
  <img src="docs/images/macos/settings-en-GB.png" width="476" alt="ManSuiCat v1.2.0 settings with Launch at login and Check for updates">
</p>

- **System** · Launch at login is off by default. Turn it on to start ManSuiCat the next time you sign in to this account. On macOS 13 or later, look for **ManSuiCat** in **System Settings → General → Login Items → Open at Login**. Return to ManSuiCat settings to refresh the switch after a change. Turn it off before moving or removing the app.
- **Version &amp; updates** · Select **Check for updates** to contact GitHub. If you choose to update, ManSuiCat verifies the download against the release SHA-256 checksum. The Mac app replaces itself and restarts. Windows opens the setup wizard or, for portable copies, the folder containing the ZIP to extract.
- **Upgrading from v0.9.0 or earlier** · Use the downloads below or Homebrew for this first upgrade. For Homebrew installations, keep using Homebrew to keep the recorded version in sync.

</details>

## Install

**All three [v1.2.0 downloads](https://github.com/fb00bf/ManSuiCat/releases/tag/v1.2.0) include Java 17 and both characters.** No system Java installation is needed.

| Platform | Download | Launch |
| --- | --- | --- |
| Windows x64 | [EXE installer · 48.4 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-setup.exe) | Choose an install folder, then open ManSuiCat from Start |
| Windows x64 | [Portable ZIP · 48.6 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-portable.zip) | Extract the entire folder, then double-click `ManSuiCat.exe` |
| Apple silicon · macOS 11+ | [Mac ZIP · 34 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-macos-arm64.zip) | Double-click the ZIP, drag `ManSuiCat.app` to Applications and open it there |

Windows binaries are unsigned. The Mac app is ad hoc signed and lacks Apple notarization. Your system may prompt you on first launch. Download from this repository and check the [SHA-256 checksums](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/SHA256SUMS.txt). [Latest release](https://github.com/fb00bf/ManSuiCat/releases/latest)

### Install the Mac ZIP

The ZIP contains the complete app and its Java runtime. Manual installs, in-app updates and Homebrew all use the same ZIP.

1. If an older version is running, right-click a pet and choose **Quit**.
2. Double-click the ZIP in Finder. Drag `ManSuiCat.app` to **Applications** in the sidebar. Choose **Replace** when updating a manual installation.
3. Open ManSuiCat from **Applications**. Once Man Sui appears, right-click her and choose **Add → Lin Pianpian**.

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

[Adding characters](docs/characters.md) · [Roadmap](docs/roadmap.md) · [Packaging](docs/packaging.md) · [Windows build notes](win/README.md)

<details>
<summary><strong>Build from source</strong></summary>

Use JDK 17. The [character frames and configuration](src/embedded) are included. The first build downloads Nashorn, ASM and, on Windows, JNA. It checks the [shared](src/dependencies.sha256) and [Windows](win/jna.sha256) SHA-256 manifests and caches dependencies under `.local/deps`.

### macOS

Install the Xcode Command Line Tools. Building Liquid Glass requires the macOS 26 SDK or later. From the repository root, build and run the tests, then quit any previous version before installing.

```sh
./mac/build.sh
MANSUI_TEST_LIVE=true ./mac/test-motion.sh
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

The [shared engine](src/README.md) handles animation, menus and movement. [mac](mac) and [win](win) implement platform windows and geometry. [Pack.java](src/build/Pack.java) selects the frames and XML for each character. [Icons.java](src/build/Icons.java) prepares the tray image and Windows icon from a shared source.

## Acknowledgments

| Contributor | Contribution |
| --- | --- |
| **Neuro desktop pet team** | The desktop companion code that ManSuiCat builds on. |
| **乐观者之说** | The Bilibili creator who gave us permission to make this adaptation. [Find the original video on Bilibili](https://search.bilibili.com/all?keyword=点击领取满穗桌宠) |
| **杂食咸鱼** | The artist behind Man Sui’s character illustrations. |

We also thank Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors.

We adapted the engine from Neurolings.jar using CFR 0.152. See the [engine license](src/SHIMEJI-LICENSE.txt) and [third-party notices](src/notices/THIRD-PARTY.txt). The [MIT license](LICENSE) applies to independent code additions. The character art and app icon remain with their respective rights holders.
