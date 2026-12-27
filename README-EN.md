<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="Man Sui makes a heart in her golden outfit and Lin Pianpian dances. On nearby ledges they play with a kitten, swing their legs, hug and toss each other.">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">Let Man Sui and Lin Pianpian keep you company every day.</p>

<p align="center">
  <a href="README.md">简体中文</a> · <strong>English</strong> · <a href="#actions-in-motion">Actions</a> · <a href="#ai-link">AI link</a> · <a href="#install">Install</a> · <a href="CHANGELOG.md">Changes</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-setup.exe"><img src="docs/images/download/setup.svg" alt="Windows EXE"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-portable.zip"><img src="docs/images/download/portable.svg" alt="Windows ZIP"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-macos-arm64.dmg"><img src="docs/images/download/macos.svg" alt="macOS DMG"></a>
  <br>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/tag/v1.4.0"><strong>v1.4.0</strong></a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-setup.exe">Win EXE</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-portable.zip">Win ZIP</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-macos-arm64.dmg">Mac DMG</a>
</p>

## Meet Man Sui and Lin Pianpian

Man Sui and Lin Pianpian wander across your desktop, climb the sides of windows and stop to rest on the ledge. Let them explore on their own, or right-click either one to pick an action.

Man Sui drops in first. Right-click her and switch to **语言 → English** if the menu opens in Chinese. Choose **Add → Lin Pianpian** to bring them together. To see them sit side by side, drag them to the top edge of the same window and choose **Actions → Swing legs** for each one.

Each character has a signature move at the top of **Actions**. Choose **Make a heart** to see Man Sui change into her golden outfit, or **Dance** to watch Lin Pianpian spin, leap and take a bow.

<img src="docs/images/macos/menus-en-GB.jpg" width="100%" alt="Man Sui’s Make a heart action on the left and Lin Pianpian’s Dance on the right">

## Actions in motion

<img src="docs/images/macos/dock-actions.gif" width="100%" alt="Man Sui and Lin Pianpian play with a kitten, make a heart, dance, swing their legs, crawl, split, run, jump, hug and toss each other on the Mac Dock.">

<p align="center">
  <a href="docs/images/showcase.gif">Intro GIF</a> · <a href="docs/images/macos/dock-actions.gif">Dock GIF</a> · <a href="docs/images/macos/menus-en-GB.jpg">Full-size menus</a>
</p>

Both characters can **Run**, **Jump** and **Pet the cat**. For a hug, drag them onto the same window ledge or to the bottom of the desktop. Right-click either one and choose **Actions → Hug a friend**. If there’s room overhead, try **Toss a friend**. If an option is greyed out, wait for both characters to land or try a wider ledge.

- **Follow cursor** makes a character chase your pointer. Uncheck it or choose an action to stop. You can drag characters between displays, too.
- **Add** lets you pick a character. Choose **Split** to make a second copy of the one you clicked.
- **Pet size** changes the size of all characters together, with six steps from 20% to 120%. **Pet limit** sets how many can appear at once, from 1 to 20.
- **Remove** takes one character off the desktop. Removing the last one closes ManSuiCat, as does choosing **Quit**.

Right-click the portrait in the Windows system tray or Mac menu bar to add a character or change global settings. The menu is available in 21 languages. To start ManSuiCat automatically, turn on **Settings → Launch at login**.

## Appearance and opacity

You can adjust each character separately. Right-click a character, open **Appearance** and scroll over the mode name with your mouse or trackpad. Each step changes the opacity by five percentage points. Click a mode name to switch modes.

Opacity increases from left to right. The top row shows **Normal** (100% by default). The bottom row shows **Liquid Glass** (80% by default, macOS 26 or later).

<img src="docs/images/macos/opacity-mansui.jpg" width="100%" alt="Man Sui at sunset in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

<img src="docs/images/macos/opacity-lin.jpg" width="100%" alt="Lin Pianpian in the moonlight in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

## AI link

Let Man Sui follow **Codex** and Lin Pianpian follow **DeepSeek Harness**. While you work in another window, each pet’s bubble tells you whether a task is running, needs your input or has finished.

1. Right-click Man Sui and turn on the switch next to **AI link**. **Codex** is selected by default.
2. Right-click Lin Pianpian and turn on her switch. Click the **AI link** label or arrow and select **DeepSeek Harness**.
3. Choose which indicators to show. All three are on by default. To see only questions and completed tasks, turn off **Show working**.

| Working | Question | Unread |
| :---: | :---: | :---: |
| <img src="docs/images/ai/working.gif" width="216" alt="Three dots bounce in turn above Man Sui and Lin Pianpian as they sit together"> | <img src="docs/images/ai/asking.gif" width="216" alt="Question marks sway continuously above both pets, with two twinkling stars"> | <img src="docs/images/ai/unread.gif" width="216" alt="Both pets open their arms as heart-sealed envelopes pulse above them"> |

These previews show the animations in development. The v1.4.0 downloads still use the previous animations.

- **Working** · Three dots bounce in turn while a task runs. The bubble disappears when the client is idle.
- **Question** · The client is waiting for input or approval. The question mark keeps swaying even after you switch back, until you respond or the request ends.
- **Unread** · When a task finishes in the background, a sealed envelope pulses like a heartbeat. Bringing the client’s desktop window forward clears it. If the window is already in front when the task finishes, no envelope appears.

When several tasks share a client, questions take priority over running tasks. Once all tasks stop, the envelope appears if a successful completion is still unread. Failed or cancelled tasks never create a new envelope.

Each pet follows one client. Several pets can follow the same client and share its status while keeping their own display preferences. AI link is off by default. Restarting ManSuiCat resets these preferences. Newly added pets and copies created by **Split** start with the defaults too.

**Local detection** · While any pet has AI link on, ManSuiCat reads both clients’ local session records for event types and timestamps. Monitoring stops when all links are off. AI link never saves or uploads conversation text. You can keep your official or third-party API configuration without sharing a key with ManSuiCat.

The question mark depends on the client recording an explicit waiting event. Automatic read detection uses the desktop client’s foreground window. Switching to a terminal won’t clear the envelope.

## Install

ManSuiCat runs on Windows and macOS. All downloads include both characters and Java 17.

### Windows (x64)

- **[Download the EXE installer](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-setup.exe)**. Run the installer, choose a folder and open ManSuiCat from the Start menu.
- **[Download the portable ZIP](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-windows-x64-portable.zip)**. Right-click the ZIP, choose **Extract All** and double-click `ManSuiCat.exe` in the extracted folder.

If Windows reports an unknown publisher, check the download source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/SHA256SUMS.txt) first.

### macOS (Apple silicon, macOS 11 or later)

#### Terminal

If you have [Homebrew](https://brew.sh/), run these commands in Terminal.

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git
brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

#### DMG

[Download the Mac DMG](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/ManSuiCat-1.4.0-macos-arm64.dmg). Open the disk image and drag **ManSuiCat** on the left into **Applications** on the right. Once the copy finishes, eject the disk image and open ManSuiCat from Applications.

**Upgrading from v1.2.0 or earlier on Mac?** Older versions can’t install DMG updates. Quit the old app and use the DMG once, choosing **Replace** when prompted. If you installed with Homebrew, use the upgrade command below.

If macOS can’t verify the developer, check the source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.0/SHA256SUMS.txt). If you trust this copy, follow [Apple’s guide](https://support.apple.com/en-us/102445) to choose **Open Anyway** under **System Settings → Privacy & Security**. Stop if macOS reports malware or a damaged file.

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

I’m [fb00bf](https://github.com/fb00bf), the creator of ManSuiCat. I created Lin Pianpian’s animations myself. I hope you enjoy them!

Thank you to **杂食咸鱼** for drawing Man Sui and her animations.

Thanks to Bilibili creator **乐观者之说** for permission to adapt [the original project](https://search.bilibili.com/all?keyword=点击领取满穗桌宠).

Thanks to the **Neuro desktop pet team** for the engine code, and to Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors.

The engine was adapted from Neurolings.jar using CFR 0.152. See the [engine licence](src/SHIMEJI-LICENSE.txt) and [third-party notices](src/notices/THIRD-PARTY.txt). The [MIT licence](LICENSE) covers independent code additions. The character art and app icon belong to their respective rights holders.
