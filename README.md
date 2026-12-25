<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="穗穗换上金装比心，翩翩在一旁跳舞。窗沿上还有逗猫、荡腿、拥抱和抛起同伴的小动作。">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">让穗穗和翩翩与你度过每一天</p>

<p align="center">
  <strong>简体中文</strong> · <a href="README-EN.md">English</a> · <a href="#动作展示">动作展示</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/tag/v1.3.0">v1.3.0</a> · <a href="CHANGELOG.zh-CN.md">更新记录</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-setup.exe"><strong>Windows 安装版 EXE</strong></a> ·
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-portable.zip"><strong>Windows 免安装版 ZIP</strong></a> ·
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-macos-arm64.dmg"><strong>macOS DMG</strong></a>
</p>

## 桌面上的一天

打开 ManSuiCat，满穗会从屏幕上方落下来。右键点她，选择 **添加 → 林翩翩**，桌面上就有了两位小伙伴。

你写完一段话，刚才还在桌面上散步的穗穗和翩翩，可能已经爬到了窗口顶上。把她们拖到同一段窗沿，分别右键选择 **动作 → 坐下荡腿**，就能看她们并排晃着脚。

再试试 **动作** 菜单里的第一项。给穗穗选 **万穗万穗**，她会换上金装，朝你比个心。给翩翩选 **翩翩起舞**，她会转个圈、轻轻跃起，最后鞠躬谢幕。

<img src="docs/images/macos/menus-zh-CN.jpg" width="100%" alt="左边是满穗的「万穗万穗」，右边是林翩翩的「翩翩起舞」">

## 动作展示

<img src="docs/images/macos/dock-actions.gif" width="100%" alt="穗穗和翩翩在 Mac 程序坞上逗猫、比心、跳舞、荡腿、爬行、分化、奔跑、跳跃、拥抱和抛起同伴">

<p align="center">
  <a href="docs/images/showcase.gif">开场动图</a> · <a href="docs/images/macos/dock-actions.gif">程序坞动图</a> · <a href="docs/images/macos/menus-zh-CN.jpg">动作菜单大图</a>
</p>

- **拥抱和抛接**　等她们在同一段窗沿或桌面底边站稳，右键点其中一人，选 **动作 → 拥抱同伴**。上方留够空间，还能试试 **抛起同伴**。如果选项是灰色的，等她们停下来，或换一段更宽的窗沿。
- **跟随鼠标**　勾选后，角色会跟着光标跑。选一个动作就能停下来。用多块屏幕时，也可以直接把她拖到另一块屏幕上。
- **添加和分化**　用 **添加** 挑选新伙伴。试试对穗穗点一下 **分化**，就会有另一个穗穗从她身后跳出来。**全局缩放** 提供 20% 到 120% 六档大小，**全局上限** 可以设为 1 到 20。
- **删除和退出**　**删除** 只移除当前角色，**退出** 会关闭 ManSuiCat。

右键点 Windows 托盘或 Mac 菜单栏里的头像，也能打开菜单。菜单支持 21 种语言。想每天开机就见到穗穗，可以在 **设置** 里打开 **开机自启动**。

## 外观与透明度

穗穗和翩翩的透明度可以分开调。右键点角色，打开 **外观**，把光标停在模式名称上，滚动滚轮或用双指在触控板上滑动。每次调整 5 个百分点，点击名称即可切换模式。

下图从左到右，不透明度逐渐增大。上排是 **普通**（默认 100%），下排是 **液态玻璃**（默认 80%，需要 macOS 26 或更高版本）。

<img src="docs/images/macos/opacity-mansui.jpg" width="100%" alt="晚霞下的满穗。上排普通，下排液态玻璃，从左至右为 10%、25%、40%、60%、80%、100% 不透明度。">

<img src="docs/images/macos/opacity-lin.jpg" width="100%" alt="月色下的林翩翩。上排普通，下排液态玻璃，从左至右为 10%、25%、40%、60%、80%、100% 不透明度。">

## 下载安装

安装包已包含 Java 17 和全部角色，无需额外配置。

### Windows（x64）

- **[下载安装版 EXE](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-setup.exe)**。双击安装包，选好安装位置，装好后从开始菜单打开 ManSuiCat。
- **[下载免安装版 ZIP](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-windows-x64-portable.zip)**。右键压缩包，选择「全部解压缩」，打开解压后的文件夹，双击 `ManSuiCat.exe`。

如果系统提示发布者未知，请先核对下载来源和 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/SHA256SUMS.txt)。

### macOS（Apple 芯片，macOS 11 及以上）

#### 命令行安装

如果已经装了 [Homebrew](https://brew.sh/zh-cn/)，打开「终端」，依次运行以下命令。

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git
brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

#### DMG 安装

[下载 Mac 版 DMG](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/ManSuiCat-1.3.0-macos-arm64.dmg)，双击打开，把左侧的 **ManSuiCat** 拖到右侧的 **应用程序**。复制完成后推出磁盘映像，再从「应用程序」里打开 ManSuiCat。

**还在用 v1.2.0 或更早的 Mac 版？** 旧版的应用内更新无法识别 DMG。这次请先退出旧版，再将新版拖到「应用程序」，选择「替换」。通过 Homebrew 安装的朋友直接用下方的升级命令即可。

如果首次打开时提示无法验证开发者，请先核对来源和 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.3.0/SHA256SUMS.txt)。确认可信后，按 [Apple 的说明](https://support.apple.com/zh-cn/102445)在「系统设置 → 隐私与安全性」中选择「仍要打开」。如果系统提示文件损坏或含有恶意软件，请停止安装。

## 更新与卸载

右键点角色，选 **设置 → 检查更新**。如果有新版，跟着提示操作就好。手动更新前先点 **退出**。如果准备卸载，记得在退出前关掉 **开机自启动**。

### Windows

- **安装版**　运行新版安装程序就能更新。卸载时，在系统设置的「已安装的应用」中找到 ManSuiCat，选择「卸载」。
- **免安装版**　将新版完整解压到新文件夹。旧文件夹可以直接删除，卸载时也一样。

两个版本共用的偏好设置会保留在 `%LOCALAPPDATA%\ManSuiCat`。

### macOS

**用 DMG 安装的版本** 从 v1.3.0 起可以直接在应用内更新。手动更新时，将新版拖到「应用程序」并选择「替换」。卸载时将 ManSuiCat 移到废纸篓。

**用 Homebrew 更新**

```sh
brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat
```

**用 Homebrew 卸载**

```sh
brew uninstall --cask fb00bf/mansuicat/mansuicat
```

卸载后，偏好设置会保留在 `~/Library/Application Support/ManSuiCat`。

## 致谢与说明

林翩翩的动作集由项目作者 [fb00bf](https://github.com/fb00bf) 亲手绘制，还望大家喜欢！

感谢画师 **杂食咸鱼** 绘制满穗的角色形象和动作。

感谢 B 站 UP 主 **乐观者之说** 授权我在[《点击领取满穗桌宠》](https://search.bilibili.com/all?keyword=点击领取满穗桌宠)的基础上进行二次创作。

感谢 **Neuro 桌宠团队** 提供的引擎代码，也感谢 Group Finity 的 Yuki Yamada、[Kilkakon](https://kilkakon.com/shimeji/) 和 Shimeji-ee 的贡献者。

本项目使用 CFR 0.152 从 Neurolings.jar 还原引擎并进行修改。详见[原引擎许可与署名](src/SHIMEJI-LICENSE.txt)及[第三方许可](src/notices/THIRD-PARTY.txt)。[MIT 许可](LICENSE)适用于独立新增的代码，角色素材与应用图标的权利归各自权利人所有。
