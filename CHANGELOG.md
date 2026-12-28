# ManSuiCat changelog

English · [简体中文](CHANGELOG.zh-CN.md) · [README](README-EN.md)

## 1.4.1

- **Your pets return when you reopen ManSuiCat.** Each pet keeps its own appearance, opacity for both modes, cursor following and AI link preferences, even if you have two copies of the same character. Upgrading preserves global preferences. Per-pet settings are saved starting with this version.
- Pets drop in near their previous positions on the same displays. If a window has closed, they land on a new ledge or the desktop. Pets from a disconnected display return to the main screen. Opening the app again while it’s running leaves the group as it is.
- **Pet limit** now accepts 1 to 50 pets. The default is still 20. **Remove** is disabled for the last pet. Choose **Quit** to close the app.
- Fixed an unread envelope that could linger after switching back to Codex on Windows. The question mark keeps swaying while a reply is pending, and the envelope pulses like a heartbeat. Failed and cancelled tasks no longer trigger new unread alerts.

## 1.4.0

- Added **AI link**, off by default. Right-click a pet to link it to Codex or DeepSeek Harness. Multiple pets can follow the same client.
- Three dots bounce while a task runs. A question mark tilts every 2 seconds when the client needs input. An envelope opens every 2.4 seconds after a task finishes in the background and clears when you bring the client’s desktop window forward. Each indicator has its own switch.
- Click-through bubbles use each pet’s menu colors and glide around the pet as it climbs or turns. AI link uses local session events and needs no API key.
- Fixed pets slipping behind the Mac Dock and windows on Windows. Both characters now follow the visible Dock edges, hop onto rounded corners and start walking as soon as they land.

## 1.3.1

- Lin Pianpian now looks closer in size to Man Sui when they stand, walk or sit side by side.
- Adjusted individual frames to reduce sudden changes in Lin Pianpian’s size as she runs, falls, plays with the kitten or dances. Man Sui and your existing size setting are unchanged.
- Updated the [action previews](README-EN.md#actions-in-motion) and both guides. Text links below the download buttons still work when images fail to load.

## 1.3.0

- ManSuiCat for Mac now comes in a DMG. Open it and drag ManSuiCat into Applications, or install with Homebrew.
- **Upgrading from v1.2.0 or earlier on Mac?** Quit the app and replace it once using the DMG, or upgrade with Homebrew. Starting with v1.3.0, the in-app updater downloads and verifies the same DMG.
- The new guide shows the menus side by side. Compare opacity and Liquid Glass with Man Sui at sunset and Lin Pianpian in the moonlight.

## 1.2.0

- Meet Lin Pianpian! I’m fb00bf, the creator of ManSuiCat. I drew her animations by hand, including all 18 frames of her dance. I hope you enjoy having her on your desktop!
- Right-click Man Sui or the tray or menu bar icon and choose **Add → Lin Pianpian**. Once she lands, choose **Actions → Dance** in her celadon green menu. Man Sui keeps **Make a heart** in her golden menu.
- The two can hug or toss each other on a shared ledge. Both have dedicated toss poses. Lin Pianpian keeps her proportions and hair colour when picked up and swung.
- **Split** creates another pet of the same character. Size and population limit apply to all pets. Each pet has independent appearance and cursor-following controls.
- Verified Retina rendering, six sizes, ledge contact and Liquid Glass for both characters on an Apple silicon Mac.

## 1.1.0

- Settings opens on the display where you used the pet or tray menu, even if the window was already open on another display.
- Man Sui now sits on the edge of a window, the Dock or the Windows taskbar with her legs dangling over it. Her feet stay visible at the bottom of the screen.
- On Windows, gently drop Man Sui onto a window with just enough room to crawl and she’ll stay on the ledge. A quick throw still carries her past it.
- Fixed a brief flicker on macOS when picking up Man Sui, swinging her legs or switching animation frames.

## 1.0.1

- On macOS 13 and later, **Launch at login** now lists **ManSuiCat** under **Open at Login**. macOS notifications also show the app name.
- In-place upgrades migrate an enabled v1.0.0 login item once macOS confirms the new one. New installations still start with the switch off.
- Settings refreshes the switch when you return from System Settings and tells you when approval is needed. macOS 11 and 12 keep the existing launch method. Windows startup behavior is unchanged.

## 1.0.0

- Open Settings below Language from a pet or the tray. The window supports all 21 menu languages.
- Launch at login is optional and off by default.
- Check for updates on demand. ManSuiCat verifies downloads with SHA-256. Mac restarts with the new app, Windows setup opens an installer, and portable Windows users get a ZIP to extract.
- For the first upgrade from v0.9.0 or earlier, download this release or use Homebrew.
- Thanks to the Neuro desktop pet team for the code, 乐观者之说 for permission to adapt the work, and 杂食咸鱼 for the illustrations.

## 0.9.0

- Right-click a pet and choose **Appearance**. Scroll over **Normal** on Windows or macOS, or **Liquid Glass** on macOS 26 and later, to change opacity from 10% to 100% in 5-point steps.
- Each pet remembers separate opacity levels for both looks during the session. **Split** always gives you a new pet in Normal at 100% and leaves the original unchanged.
- Fixed flickering highlights and brief transparent gaps when moving between menu items on macOS.

## 0.8.0

- The Windows installer lets you choose a folder and remembers it for updates. The desktop pet now renders at high DPI and stays above the taskbar.
- On Windows, pets appear on the screen with the pointer. Drag a pet to another display to move her there. Automatic motion stays on that screen.
- The gold tray menu has four controls for size, population limit, language and quit. Its position follows the current display.
- Choose from 21 languages on any pet or the tray. Menu labels and all ten actions change together, and the setting persists after restart.

## 0.7.0

- Added self-contained Windows x64 installer and portable downloads, plus a macOS Apple silicon ZIP and Homebrew Cask. All include Java 17.
- Included the character assets and source build dependencies by checksum. A fresh checkout can build both desktop editions.
- Added automated tests for startup, repeat launches, Windows installation and removal, and the bundled Mac runtime.

## 0.6.1

- Launching ManSuiCat opens one pet directly on the desktop. Repeated launches share a single instance per user data directory. Left-clicking the tray icon leaves existing pets unchanged.
- **退出** now sits immediately below the divider in each pet's menu and quits the entire app. **删除** still removes the selected pet.
- The first action is now called **万穗**. Its heart animation is unchanged.

## 0.6.0

- Renamed the app to ManSuiCat and updated the app and tray icons.
- Added **逗猫** as the second action and restored the five-frame animation for **分化**.
- Kept the 54 Man Sui frames, rendered poses on demand and reduced repeated redraws while pets are idle.
