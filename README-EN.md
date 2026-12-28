<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="Man Sui makes a heart in her golden outfit and Lin Pianpian dances. On nearby ledges they play with a kitten, swing their legs, hug and toss each other.">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">Let Man Sui and Lin Pianpian keep you company every day.</p>

<p align="center"><a href="README.md">简体中文</a> ｜ <strong>English</strong></p>

<p align="center">
  <a href="#windows"><img src="docs/images/download/windows.svg" alt="Windows"></a>
  <a href="#macos"><img src="docs/images/download/macos.svg" alt="macOS"></a>
  <br>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/fb00bf/ManSuiCat?labelColor=544841&amp;color=447968" alt="License"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/latest"><img src="https://img.shields.io/github/v/release/fb00bf/ManSuiCat?labelColor=544841&amp;color=A06023" alt="Release"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases"><img src="https://img.shields.io/github/downloads/fb00bf/ManSuiCat/total?labelColor=544841&amp;color=447968" alt="Downloads"></a>
</p>

## Meet Man Sui and Lin Pianpian

Man Sui drops in the first time you open ManSuiCat. Right-click her and choose **语言 → English** if the menu opens in Chinese. Choose **Add → Lin Pianpian** to bring them together. Drag them to the top edge of the same window and choose **Actions → Swing legs** for each one to watch them sit side by side.

Choose **Actions → Make a heart** to see Man Sui change into her golden outfit and make a heart with her hands. Pick **Actions → Dance** in Lin Pianpian’s green menu to watch her twirl, leap and take a bow.

<img src="docs/images/macos/menus-en-GB.jpg" width="100%" alt="Man Sui’s Make a heart action on the left and Lin Pianpian’s Dance on the right">

## Actions in motion

<img src="docs/images/macos/dock-actions.gif" width="100%" alt="Man Sui and Lin Pianpian play with a kitten, make a heart, dance, swing their legs, crawl, split, run, jump, hug and toss each other on the Mac Dock.">

For a hug, place both pets on the same window ledge or at the bottom of the desktop. Right-click either one and choose **Actions → Hug a friend**. If there’s room overhead, try **Toss a friend**. If an option is greyed out, wait for both pets to land or try a wider ledge.

## Managing your pets

Starting with v1.4.1, ManSuiCat remembers every pet on your desktop. Each pet keeps its appearance, the opacity of each mode, and its **Follow cursor** and **AI link** settings. One Man Sui can watch Codex while another follows your cursor.

ManSuiCat saves changes to your pets and their settings automatically. When you quit, it also records their final positions. Next time, they drop in near the same horizontal positions on the same displays. If a window is gone, they land on another ledge or the desktop. Pets from a disconnected display return to your main screen. Opening the app again while it’s running won’t create another set of pets.

- **Add** lets you pick a character. **Split** creates another copy of the same character. New pets always start with the defaults, including those that appear through automatic splits.
- **Follow cursor** makes a pet chase your pointer. Uncheck it or choose an action to stop. You can also drag pets between displays.
- **Pet size** changes all pets together in six steps from 20% to 120%. **Pet limit** defaults to 20 and accepts 1 to 50. Lowering it below the current count immediately removes the extra pets.
- **Remove** takes a single pet off the desktop. It’s disabled when only one pet remains. Choose **Quit** to close ManSuiCat.

Right-click the portrait in the Windows system tray or Mac menu bar to add a pet or change global settings. The menu supports 21 languages. Turn on **Settings → Launch at login** to bring your pets back when you sign in.

## Appearance and opacity

You can adjust each character separately. Right-click a character, open **Appearance** and scroll over the mode name with your mouse or trackpad. Each step changes the opacity by five percentage points. Click a mode name to switch modes.

Opacity increases from left to right. The top row shows **Normal** (100% by default). The bottom row shows **Liquid Glass** (80% by default, macOS 26 or later).

<img src="docs/images/macos/opacity-mansui.jpg" width="100%" alt="Man Sui at sunset in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

<img src="docs/images/macos/opacity-lin.jpg" width="100%" alt="Lin Pianpian in the moonlight in Normal and Liquid Glass modes at 10%, 25%, 40%, 60%, 80% and 100% opacity.">

## AI link

Let Man Sui follow **Codex** and Lin Pianpian follow **DeepSeek Harness**. Each pet follows one client. Several pets can share a client and show different indicators.

1. Right-click Man Sui and turn on the switch next to **AI link**. It’s off by default, with **Codex** selected.
2. Right-click Lin Pianpian and turn on her switch. Click the **AI link** label or arrow and select **DeepSeek Harness**.
3. All three indicators are on by default. To see only questions and completed tasks, turn off **Show working**.

| Working | Question | Unread |
| :---: | :---: | :---: |
| <img src="docs/images/ai/working.gif" width="216" alt="Three dots bounce in turn above Man Sui and Lin Pianpian as they sit together"> | <img src="docs/images/ai/asking.gif" width="216" alt="Question marks sway continuously above both pets, with two twinkling stars"> | <img src="docs/images/ai/unread.gif" width="216" alt="Both pets open their arms as heart-sealed envelopes pulse above them"> |

- **Working** · Three dots bounce in turn while a task runs. The bubble disappears when the client is idle.
- **Question** · When the client records a request for input or approval, the question mark keeps swaying until you respond or the request ends, even after you switch back.
- **Unread** · When a task finishes in the background, a sealed envelope pulses like a heartbeat. Bringing the client’s desktop window forward clears it. If it’s already in front when the task finishes, no envelope appears. Switching to a terminal won’t clear the envelope.

When several tasks share a client, questions take priority over running tasks. Once all tasks stop, the envelope appears if a successful completion is still unread. Failed or cancelled tasks never create a new envelope. After a restart, ManSuiCat checks the current status and skips old notifications.

**Local detection** · While any pet has AI link on, ManSuiCat reads both clients’ local session records for event types and timestamps. Monitoring stops when all links are off. AI link never saves or uploads conversation text. Keep your official or third-party API configuration. ManSuiCat doesn’t need your API key.

## Install

All downloads include both characters and Java 17.

### Windows

Both editions run on **Windows x64** and share your pets and preferences.

- **[Download the EXE installer](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-windows-x64-setup.exe)**. Run the installer, choose a folder and open ManSuiCat from the Start menu.
- **[Download the portable ZIP](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-windows-x64-portable.zip)**. Right-click the ZIP, choose **Extract All** and double-click `ManSuiCat.exe` in the extracted folder.

If Windows reports an unknown publisher, check the download source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/SHA256SUMS.txt) first.

### macOS

Requires **Apple silicon** and macOS 11 or later.

[Download the Mac DMG](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-macos-arm64.dmg). Open the disk image and drag **ManSuiCat** on the left into **Applications** on the right. Once the copy finishes, eject the disk image and open ManSuiCat from Applications.

If you have [Homebrew](https://brew.sh/), run these commands in Terminal.

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git
brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

**Upgrading from v1.2.0 or earlier on Mac?** Older versions can’t install DMG updates. Quit the old app and use the DMG once, choosing **Replace** when prompted. If you installed with Homebrew, use the upgrade command below.

If macOS can’t verify the developer, check the source and [SHA-256 checksum](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/SHA256SUMS.txt). If you trust this copy, follow [Apple’s guide](https://support.apple.com/en-us/102445) to choose **Open Anyway** under **System Settings → Privacy & Security**. Stop if macOS reports malware or a damaged file.

## Updates and removal

Right-click a character and choose **Settings → Check for updates**. Follow the prompts when a new version is available. Choose **Quit** before a manual update. If you’re uninstalling, turn off **Launch at login** before quitting.

### On Windows

- **Installer** · Run the new installer to update. To uninstall, find ManSuiCat in **Installed apps** in Windows Settings and choose **Uninstall**.
- **Portable** · Extract the new version into a fresh folder. Delete the old folder when you’re done. To uninstall, just delete the folder.

Both editions leave your saved pets and preferences in `%LOCALAPPDATA%\ManSuiCat`.

### On macOS

**Installed from the DMG?** Starting with v1.3.0, you can update from the app. To update manually, drag the new app into Applications and choose **Replace**. To uninstall, move ManSuiCat to the Trash.

**Update with Homebrew**

```sh
brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat
```

**Uninstall with Homebrew**

```sh
brew uninstall --cask fb00bf/mansuicat/mansuicat
```

Uninstalling leaves your saved pets and preferences in `~/Library/Application Support/ManSuiCat`.

## Credits and notes

I’m [fb00bf](https://github.com/fb00bf), the creator of ManSuiCat. I created Lin Pianpian’s animations myself. I hope you enjoy them!

Thank you to **杂食咸鱼** for drawing Man Sui and her animations.

Thanks to Bilibili creator **乐观者之说** for permission to adapt [the original project](https://search.bilibili.com/all?keyword=点击领取满穗桌宠).

Thanks to the **Neuro desktop pet team** for the engine code, and to Yuki Yamada of Group Finity, [Kilkakon](https://kilkakon.com/shimeji/) and the Shimeji-ee contributors.

The engine was adapted from Neurolings.jar using CFR 0.152. See the [engine licence](src/SHIMEJI-LICENSE.txt) and [third-party notices](src/notices/THIRD-PARTY.txt). The [MIT licence](LICENSE) covers independent code additions. The character art and app icon belong to their respective rights holders.
