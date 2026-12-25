<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="Man Sui makes a heart in her golden outfit and Lin Pianpian dances. On nearby ledges they play with a kitten, swing their legs, hug and toss each other.">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">Let Man Sui and Lin Pianpian keep you company every day.</p>

<p align="center">
  <a href="README.md">简体中文</a> · <strong>English</strong> · <a href="#actions-in-motion">Actions in motion</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/tag/v1.3.0">v1.3.0</a> · <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-setup.exe"><strong>Windows installer (EXE)</strong></a> ·
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-portable.zip"><strong>Windows portable (ZIP)</strong></a> ·
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-macos-arm64.dmg"><strong>macOS (DMG)</strong></a>
</p>

## A day on your desktop

Man Sui drops in from the top of your screen when you open ManSuiCat. Right-click her and choose **Add → Lin Pianpian** to bring them together. If the menu opens in Chinese, select **语言 → English** first.

They’ll wander around and climb your windows while you work. To sit them side by side, drag them to the top edge of the same window, then right-click each one and choose **Actions → Swing legs**.

The first item in **Actions** is unique to each character. Pick **Make a heart** for Man Sui to see her change into her golden outfit, or **Dance** for Lin Pianpian to watch her twirl.

<img src="docs/images/macos/menus-en-GB.jpg" width="100%" alt="Man Sui’s Make a heart action on the left and Lin Pianpian’s Dance on the right">

## Actions in motion

<img src="docs/images/macos/dock-actions.gif" width="100%" alt="Man Sui and Lin Pianpian play with a kitten, make a heart, dance, swing their legs, crawl, split, run, jump, hug and toss each other on the Mac Dock.">

<p align="center">
  <a href="docs/images/showcase.gif">Intro GIF</a> · <a href="docs/images/macos/dock-actions.gif">Dock GIF</a> · <a href="docs/images/macos/menus-en-GB.jpg">Full-size menus</a>
</p>

- **Hugs and tosses** · Once both characters are idle on the same ledge or at the bottom of the desktop, right-click either one and choose **Actions → Hug a friend**. With enough room overhead, try **Toss a friend**. If an option is greyed out, wait for both to stop moving or try a wider ledge.
- **Follow cursor** · Turn this on to have a character follow your pointer. Choosing an action ends the chase. You can also drag a character between displays.
- **Add and split** · Choose **Add** to pick a character or **Split** to create a twin. **Pet size** offers six sizes from 20% to 120%. Set **Pet limit** to a number from 1 to 20.
- **Remove and quit** · **Remove** takes just the selected character off your desktop. **Quit** closes ManSuiCat.

Right-click the portrait in the Windows system tray or the Mac menu bar to open the menu. Choose from 21 languages under **Language** or enable **Launch at login** in **Settings**.

## Appearance and opacity

Each character has her own opacity setting. Right-click her, open **Appearance** and scroll over the mode name with your mouse or trackpad. Each step changes opacity by five percentage points. Click a mode name to switch.

Opacity increases from left to right. The top row shows **Normal** (100% by default). The bottom row shows **Liquid Glass** (80% by default, macOS 26 or later).

<img src="docs/images/macos/opacity-mansui.jpg" width="100%" alt="Man Sui at sunset in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

<img src="docs/images/macos/opacity-lin.jpg" width="100%" alt="Lin Pianpian in the moonlight in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

## Install

All downloads include Java 17 and the full cast.

### Windows (x64)

- **[Download the EXE installer](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-setup.exe)**. Run the installer, choose a folder and open ManSuiCat from the Start menu.
- **[Download the portable ZIP](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-portable.zip)**. Right-click the ZIP, choose **Extract All** and double-click `ManSuiCat.exe` in the extracted folder.

If Windows reports an unknown publisher, check the download source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/SHA256SUMS.txt) first.

### macOS (Apple silicon, macOS 11 or later)

#### Terminal

If you have [Homebrew](https://brew.sh/), run these commands in Terminal.

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git
brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

#### DMG

[Download the Mac DMG](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-macos-arm64.dmg). Open the disk image and drag **ManSuiCat** on the left into **Applications** on the right. Once the copy finishes, eject the disk image and open ManSuiCat from Applications.

**Upgrading from v1.2.0 or earlier on Mac?** Older versions can’t install DMG updates. Quit the old app and use the DMG once, choosing **Replace** when prompted. If you installed with Homebrew, use the upgrade command below.

If macOS can’t verify the developer, check the source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/SHA256SUMS.txt). If you trust this copy, follow [Apple’s guide](https://support.apple.com/en-us/102445) to choose **Open Anyway** under **System Settings → Privacy & Security**. Stop if macOS reports malware or a damaged file.

## Updates and removal

Right-click a character and choose **Settings → Check for updates**. Follow the prompts when a new version is available. Choose **Quit** before a manual update. If you’re uninstalling, turn off **Launch at login** before quitting.

### Windows

- **Installer** · Run the new installer to update. To uninstall, find ManSuiCat in **Installed apps** in Windows Settings and choose **Uninstall**.
- **Portable** · Extract the new version into a fresh folder. Delete the old folder when you’re done. To uninstall, just delete the folder.

Both editions leave your preferences in `%LOCALAPPDATA%\ManSuiCat`.

### macOS

**Installed from the DMG?** Starting with v1.3.0, you can update from the app. To update manually, drag the new app into Applications and choose **Replace**. To uninstall, move ManSuiCat to the Trash.

**Update with Homebrew**

```sh
brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat
```

**Uninstall with Homebrew**

```sh
brew uninstall --cask fb00bf/mansuicat/mansuicat
```

Uninstalling leaves your preferences in `~/Library/Application Support/ManSuiCat`.

## Credits and notes

I’m [fb00bf](https://github.com/fb00bf), the creator of ManSuiCat. I drew Lin Pianpian’s animations by hand. I hope you enjoy them!

Thank you to **杂食咸鱼** for drawing Man Sui and her animations.

Thanks to Bilibili creator **乐观者之说** for permission to adapt [the original project](https://search.bilibili.com/all?keyword=点击领取满穗桌宠).

Thanks to the **Neuro desktop pet team** for the engine code, and to Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors.

The engine was adapted from Neurolings.jar using CFR 0.152. See the [engine licence](src/SHIMEJI-LICENSE.txt) and [third-party notices](src/notices/THIRD-PARTY.txt). The [MIT licence](LICENSE) covers independent code additions. The character art and app icon belong to their respective rights holders.
