<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="穗穗换上金装比心，翩翩在一旁跳舞。窗沿上还有逗猫、荡腿、拥抱和抛起同伴的小动作。">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">让穗穗和翩翩与你度过每一天</p>

<p align="center"><strong>简体中文</strong> ｜ <a href="README-EN.md">English</a></p>

<p align="center">
  <a href="#windows"><img src="docs/images/download/windows.svg" alt="Windows"></a>
  <a href="#macos"><img src="docs/images/download/macos.svg" alt="macOS"></a>
  <br>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/fb00bf/ManSuiCat?labelColor=544841&amp;color=447968" alt="License"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/latest"><img src="https://img.shields.io/github/v/release/fb00bf/ManSuiCat?labelColor=544841&amp;color=A06023" alt="Release"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases"><img src="https://img.shields.io/github/downloads/fb00bf/ManSuiCat/total?labelColor=544841&amp;color=447968" alt="Downloads"></a>
</p>

## 桌面互动

第一次打开 ManSuiCat，满穗会从屏幕上方落下来。右键点击她，选择 **添加 → 林翩翩**。把两人拖到同一扇窗口的上沿，分别选择 **动作 → 坐下荡腿**，就能看她们并排晃脚。

想看看她们的专属动作？在满穗的金穗色菜单里选 **动作 → 万穗万穗**，她会换上金装比心。在林翩翩的豆青色菜单里选 **动作 → 翩翩起舞**，她会转身、轻跃，最后鞠躬谢幕。

<img src="docs/images/macos/menus-zh-CN.jpg" width="100%" alt="左边是满穗的「万穗万穗」，右边是林翩翩的「翩翩起舞」">

## 动作展示

<img src="docs/images/macos/dock-actions.gif" width="100%" alt="穗穗和翩翩在 Mac 程序坞上逗猫、比心、跳舞、荡腿、爬行、分化、奔跑、跳跃、拥抱和抛起同伴">

让两人站在同一段窗沿或桌面底边，右键点击其中一人，选择 **动作 → 拥抱同伴**，她们就会跑向对方。头顶留够空间，还能试试 **抛起同伴**。选项变灰时，等她们站稳，或换一段更宽的窗沿。

## 管理桌宠

从 v1.4.1 起，ManSuiCat 会记住桌面上有几只满穗、几只林翩翩，以及每一只的外观、两种模式的不透明度、跟随鼠标和 AI 联动设置。比如，你可以让一只满穗关注 Codex，另一只跟着鼠标跑。

数量或设置改变后会自动保存，正常退出时再记下最后的位置。重新打开时，她们会从屏幕上方、靠近原来横向位置的地方依次落下。上次攀爬的窗口关了，她们就落到新的窗沿或桌面上。原来的显示器拔掉了，她们就回到主屏幕。程序运行时再点一次图标，不会重复添加桌宠。

- **添加与分化**　用 **添加** 选择角色，点 **分化** 让当前角色多一个分身。新添加的桌宠和手动、自动分化出的分身都使用默认设置。
- **跟随鼠标**　勾选后，角色会追着光标跑。取消勾选或指定一个动作就能停止跟随。也可以把角色拖到另一块屏幕上。
- **大小与数量**　**全局缩放** 从 20% 到 120% 共六档。**全局上限** 默认为 20 只，可设为 1 到 50 只。调低上限会立即移除超出的桌宠。
- **删除与退出**　**删除** 只移除当前桌宠。只剩一只时，删除按钮会变灰。要关闭程序，请选 **退出**。

右键点击 Windows 系统托盘或 Mac 菜单栏里的头像，也能添加角色、调整全局设置。菜单支持 21 种语言。开启 **设置 → 开机自启动** 后，登录电脑时她们就会回来。

## 外观与透明度

右键点击桌宠，打开 **外观**，点击模式名称即可切换。把光标停在模式名称上，用滚轮或双指滚动，每次调整 5 个百分点。

下图从左到右逐渐清晰。上排是 **普通** 模式（默认 100%），下排是 **液态玻璃** 模式（默认 80%，需要 macOS 26 或更高版本）。

<img src="docs/images/macos/opacity-mansui.jpg" width="100%" alt="晚霞下的满穗。上排普通，下排液态玻璃，从左至右为 10%、25%、40%、60%、80%、100% 不透明度。">

<img src="docs/images/macos/opacity-lin.jpg" width="100%" alt="月色下的林翩翩。上排普通，下排液态玻璃，从左至右为 10%、25%、40%、60%、80%、100% 不透明度。">

## AI 联动

可以让穗穗关注 **Codex**，翩翩关注 **DeepSeek Harness**。每只桌宠只能绑定一个客户端。多只桌宠绑定同一个客户端时，会共享任务状态，各自显示你选中的提示。

1. 右键点击穗穗，打开 **AI 联动** 旁的开关。联动默认关闭，开启后默认选择 **Codex**。
2. 右键点击翩翩，打开同一个开关。点击 **AI 联动** 文字或箭头，选择 **DeepSeek Harness**。
3. 三种提示默认全开。只想看到问号和信封时，取消勾选 **显示工作中状态**。

| 工作中 | 询问中 | 已完成未读 |
| :---: | :---: | :---: |
| <img src="docs/images/ai/working.gif" width="216" alt="穗穗和翩翩坐在一起，头顶三个圆点依次跳动"> | <img src="docs/images/ai/asking.gif" width="216" alt="穗穗和翩翩头顶的问号不停摇摆，两边的星星交替闪动"> | <img src="docs/images/ai/unread.gif" width="216" alt="穗穗和翩翩张开双臂，头顶的爱心信封像心跳一样缩放"> |

- **工作中**　三个圆点依次跳动，空闲时气泡消失。
- **询问中**　客户端明确发出等待回答或确认的请求时，问号会持续摇摆。切回窗口后，问号会保留到你回应或请求结束。
- **已完成未读**　任务在后台完成，爱心信封像心跳一样轻轻跳动。切回对应的桌面客户端，信封就会消失。完成时窗口已在前台，则直接视为已读。切到终端不会清除信封。

同一客户端有多个任务时，优先显示问号，其次是圆点。所有任务都停下来后，才会显示未读信封。失败或取消的任务不会产生新信封。重启后，桌宠会重新判断任务状态，不会重放上次的未读提醒。

**本地识别**　有桌宠开启联动时，ManSuiCat 会根据两个客户端本地会话记录中的事件类型和时间判断状态。全部关闭后停止监听。无需提供 API 密钥，也无需改动官方或第三方 API 配置。联动不保存或上传对话正文。

## 下载安装

所有安装包都包含两位角色和 Java 17，无需另装 Java。

### Windows

适用于 **Windows x64**。安装版和免安装版共用桌宠存档和偏好设置。

- **[下载安装版 EXE](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-windows-x64-setup.exe)**。双击安装包，选择安装位置。安装完成后，从开始菜单打开 ManSuiCat。
- **[下载免安装版 ZIP](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-windows-x64-portable.zip)**。右键压缩包，选择「全部解压缩」，打开解压后的文件夹，双击 `ManSuiCat.exe`。

如果系统提示发布者未知，请先核对下载来源和 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/SHA256SUMS.txt)。

### macOS

支持搭载 **Apple 芯片** 且运行 macOS 11 或更高版本的 Mac。

[下载 Mac 版 DMG](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/ManSuiCat-1.4.1-macos-arm64.dmg)，双击打开，把左侧的 **ManSuiCat** 拖到右侧的 **应用程序**。复制完成后推出磁盘映像，再从「应用程序」里打开 ManSuiCat。

#### 命令行安装

也可以用 [Homebrew](https://brew.sh/zh-cn/) 安装。在「终端」中依次运行以下命令。

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git
brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

**还在用 v1.2.0 或更早的 Mac 版？** 旧版的应用内更新无法识别 DMG。这次请先退出旧版，再将新版拖到「应用程序」，选择「替换」。通过 Homebrew 安装的用户可以直接使用下方的升级命令。

如果首次打开时提示无法验证开发者，请先核对来源和 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.4.1/SHA256SUMS.txt)。确认可信后，按 [Apple 的说明](https://support.apple.com/zh-cn/102445)在「系统设置 → 隐私与安全性」中选择「仍要打开」。如果系统提示文件损坏或含有恶意软件，请停止安装。

## 更新与卸载

右键点击角色，选择 **设置 → 检查更新**，按提示安装新版本。手动更新前，请先退出 ManSuiCat。卸载时，请先在 **设置** 中关闭 **开机自启动**，再退出程序。

### Windows 版

- **安装版**　运行新版安装程序就能更新。卸载时，在系统设置的「已安装的应用」中找到 ManSuiCat，选择「卸载」。
- **免安装版**　将新版完整解压到新文件夹。旧文件夹可以直接删除，卸载时也一样。

卸载后，桌宠存档和偏好设置会保留在 `%LOCALAPPDATA%\ManSuiCat`。

### Mac 版

**用 DMG 安装的版本** 从 v1.3.0 起可以直接在应用内更新。手动更新时，将新版拖到「应用程序」并选择「替换」。卸载时将 ManSuiCat 移到废纸篓。

**用 Homebrew 更新**

```sh
brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat
```

**用 Homebrew 卸载**

```sh
brew uninstall --cask fb00bf/mansuicat/mansuicat
```

卸载后，桌宠存档和偏好设置会保留在 `~/Library/Application Support/ManSuiCat`。

## 致谢与说明

林翩翩的动作集由项目作者 [fb00bf](https://github.com/fb00bf) 亲自制作，还望大家喜欢！

感谢画师 **杂食咸鱼** 绘制满穗的角色形象和动作。

感谢 B 站 UP 主 **乐观者之说** 授权我在[《点击领取满穗桌宠》](https://search.bilibili.com/all?keyword=点击领取满穗桌宠)的基础上进行二次创作。

感谢 **Neuro 桌宠团队** 提供的引擎代码，也感谢 Group Finity 的 Yuki Yamada、[Kilkakon](https://kilkakon.com/shimeji/) 和 Shimeji-ee 的贡献者。

本项目使用 CFR 0.152 从 Neurolings.jar 还原引擎并进行修改。详见[原引擎许可与署名](src/SHIMEJI-LICENSE.txt)及[第三方许可](src/notices/THIRD-PARTY.txt)。[MIT 许可](LICENSE)适用于独立新增的代码，角色素材与应用图标的权利归各自权利人所有。
