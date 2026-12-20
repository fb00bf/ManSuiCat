<p align="center">
  <img src="docs/images/showcase.gif" width="100%" alt="林翩翩在窗沿起舞，满穗换上金装比心。两旁的桌宠在拥抱、抛起同伴、逗猫和荡腿。">
</p>

<h1 align="center">ManSuiCat · 满穗与林翩翩</h1>

<p align="center">两位住在窗沿上的桌宠，陪你在 Windows 和 macOS 上写字、看书、发呆。</p>

<p align="center">
  <strong>简体中文</strong> · <a href="README-EN.md">English</a> · <a href="https://github.com/fb00bf/ManSuiCat/releases/latest">v1.2.0</a> · <a href="CHANGELOG.zh-CN.md">更新记录</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-macos-arm64.zip"><img src="docs/images/download/macos.svg" height="36" alt="下载 macOS ARM64"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-setup.exe"><img src="docs/images/download/setup.svg" height="36" alt="下载 Windows EXE"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-portable.zip"><img src="docs/images/download/portable.svg" height="36" alt="下载 Windows ZIP"></a>
</p>

> 大家好，我是 ManSuiCat 的作者 [fb00bf](https://github.com/fb00bf)。这次我亲手画了林翩翩的角色动画，还给她画了一支 18 帧的舞。希望大家喜欢她！

## 把翩翩请到桌面上

1. 打开 ManSuiCat，满穗会先出现。右键点她，选择 **添加 → 林翩翩**。也可以右键点 Windows 托盘或 Mac 菜单栏里的头像。在 Mac 上，按住 Control 点按也可以打开菜单。
2. 等翩翩落地，右键点她，在豆青绿菜单里选 **动作 → 翩翩起舞**。再点开穗穗的金穗色菜单，选 **动作 → 万穗万穗**，看她换上金装比心。
3. 按住左键，把两人拖到同一段窗沿或桌面底边。等她们都空下来，试试 **动作 → 拥抱同伴**。头顶留出足够空间，还能 **抛起同伴**。如果动作是灰色的，换一段宽些的窗沿再试。

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/macos/lin-zh-CN.png" alt="林翩翩的豆青绿渐变菜单，展开动作并高亮翩翩起舞"><br><strong>林翩翩 · 翩翩起舞</strong></td>
    <td align="center" width="50%"><img src="docs/images/macos/mansui-zh-CN.png" alt="满穗的金穗色渐变菜单，展开动作并高亮万穗万穗"><br><strong>满穗 · 万穗万穗</strong></td>
  </tr>
</table>

## 和她们玩

- **添加和分化**　「添加」可以任选一位角色。「分化」会从当前桌宠身后跳出一位相同的角色。她们都会奔跑、跳跃、爬墙、逗猫，也能坐在窗沿上荡腿。
- **跟随鼠标**　可以让翩翩跟着鼠标跑，穗穗继续坐着。手动指定动作会关闭这只桌宠的跟随。打开右键菜单也只暂停选中的这一只。
- **全局缩放和上限**　两位角色共用 20% 到 120% 六档缩放，桌宠总数上限可设为 1 到 20 只。调低上限会移除多出的桌宠，保留你右键选中的那只。
- **删除和退出**　「删除」移除选中的桌宠，「退出」关闭整个应用。已有桌宠时，重复启动不会增加数量。
- **多屏**　Windows 启动时，满穗会落在鼠标所在的屏幕上。拖动桌宠可以换屏，自主活动和跟随鼠标都留在当前屏幕。

<details>
<summary><strong>外观与透明度 · 查看林翩翩的两种效果</strong></summary>

右键桌宠，打开 **外观**。点击名称切换模式，把指针放在对应行上，用滚轮或触控板调节不透明度。每次调整 5 个百分点，范围为 10% 到 100%。每只桌宠分别记住两种模式的数值，直到退出应用。新添加或分化出的桌宠从普通模式 100% 开始。

下面两张图在 Mac 上使用同一个舞姿和背景拍摄。每排从左到右依次为 10%、25%、40%、60%、80% 和 100%。

**普通** · Windows 和 macOS，默认 100%

<img src="docs/images/macos/normal.png" width="100%" alt="普通模式下林翩翩从近乎透明到完全不透明">

**液态玻璃** · macOS 26 及以上，默认 80%

<img src="docs/images/macos/liquid-glass.png" width="100%" alt="液态玻璃模式下林翩翩的发梢和衣袖透出晚霞">

</details>

<details>
<summary><strong>语言、开机自启动与检查更新</strong></summary>

右键桌宠或托盘图标，选择 **语言**，可以切换 21 种语言。选择会在重启后保留。**设置** 窗口会在打开菜单的屏幕上出现。

<p align="center">
  <img src="docs/images/macos/settings-zh-CN.png" width="476" alt="ManSuiCat v1.2.0 设置窗口，可开启开机自启动或检查更新">
</p>

- **系统控制**　开机自启动默认关闭。开启后，下次登录当前账户时，满穗会自动出现。在 macOS 13 及以上系统中，可在「系统设置 → 通用 → 登录项 → 登录时打开」看到 **ManSuiCat**。从系统设置切回 ManSuiCat时，开关会同步刷新。移动或移除应用前，请先关闭该选项。
- **版本与更新**　点「检查更新」才会连接 GitHub。发现新版本后，点击更新会先下载并核对 SHA-256。Mac 版会替换应用并重启，Windows 安装版会打开安装向导，免安装版会打开下载目录，解压 ZIP 后即可使用。
- **从旧版升级**　v0.9.0 及以前的版本请先通过下方安装包或 Homebrew 升级。通过 Homebrew 安装的用户建议继续用 Homebrew 更新，以便同步版本记录。

</details>

## 下载安装

**[v1.2.0](https://github.com/fb00bf/ManSuiCat/releases/tag/v1.2.0) 的三个版本都自带 Java 17 和两位角色的素材。** 没装过 Java 也能直接使用。

| 系统 | 下载 | 启动方式 |
| --- | --- | --- |
| Windows x64 | [EXE 安装版 · 48.4 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-setup.exe) | 选择安装目录，安装后从开始菜单打开 |
| Windows x64 | [ZIP 免安装版 · 48.6 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-windows-x64-portable.zip) | 完整解压后，双击文件夹里的 `ManSuiCat.exe` |
| macOS 11 及以上 · Apple 芯片 | [Mac ZIP · 34 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/ManSuiCat-1.2.0-macos-arm64.zip) | 双击 ZIP，把 `ManSuiCat.app` 拖入「应用程序」，再从那里打开 |

Windows 版未签名，Mac 版使用本地签名，未经 Apple 公证。首次打开时系统可能会提示确认。请从本仓库下载并核对 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.2.0/SHA256SUMS.txt)。[最新版本](https://github.com/fb00bf/ManSuiCat/releases/latest)

### Mac 如何安装 ZIP

ZIP 里就是完整的应用，已包含运行环境，无需另装 Java。手动安装、应用内更新和 Homebrew 都使用这一份 ZIP。

1. 如果旧版正在运行，先右键桌宠，选择 **退出**。
2. 在访达中双击下载的 ZIP，将解压得到的 `ManSuiCat.app` 拖入左侧的 **应用程序**。手动升级时，选择 **替换**。
3. 从 **应用程序** 打开 ManSuiCat。等满穗出现，右键选择 **添加 → 林翩翩**。

**Mac 首次打开**　如果系统提示无法验证开发者，请先核对来源和校验值。确认可信后，在访达中尝试打开 ManSuiCat，再到「系统设置 → 隐私与安全性」找到 ManSuiCat，按提示选择「仍要打开」。如果按钮已消失，可重新尝试打开应用。若系统报告恶意软件或文件已损坏，请停止安装。参见 [Apple 的说明](https://support.apple.com/zh-cn/102445)。

### 通过 Homebrew 安装

在 Apple 芯片的 Mac 上，已安装 [Homebrew](https://brew.sh/zh-cn/) 的用户可以直接运行下方命令。它使用本仓库提供的 [Cask](Casks/mansuicat.rb)。若已手动安装，请先退出并把旧的 `ManSuiCat.app` 移到其他目录备份，避免同名冲突。

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git && brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

<details>
<summary><strong>更新和卸载</strong></summary>

先右键桌宠并选择「退出」。普通卸载会保留偏好设置。

- **Homebrew** 运行 `brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat` 更新，或运行 `brew uninstall --cask fb00bf/mansuicat/mansuicat` 卸载。
- **Mac 手动安装** 用新版替换原应用，卸载时将应用移到废纸篓。
- **Windows 安装版** 运行新版安装程序即可更新。在系统设置的「已安装的应用」中选择 ManSuiCat 卸载。
- **Windows 免安装版** 将新版完整解压至新文件夹。卸载时删除旧版文件夹。两个版本共用 `%LOCALAPPDATA%\ManSuiCat` 中的设置。

</details>

## 开发

[添加角色](docs/characters.md) · [后续计划](docs/roadmap.md) · [打包流程](docs/packaging.md) · [Windows 构建说明](win/README.md)

<details>
<summary><strong>从源码运行</strong></summary>

开发时使用 JDK 17。仓库内含 [人物帧及配置](src/embedded)。首次构建会下载 Nashorn、ASM 和 Windows 所需的 JNA，并根据[公共清单](src/dependencies.sha256)与 [Windows 清单](win/jna.sha256)核对 SHA-256。缓存目录为 `.local/deps`。

### macOS

安装 Xcode 命令行工具。构建液态玻璃功能需要 macOS 26 或更高版本的 SDK。在仓库根目录构建并测试，安装前先退出旧版。

```sh
./mac/build.sh
MANSUI_TEST_LIVE=true ./mac/test-motion.sh
./mac/install.sh
open /Applications/ManSuiCat.app
```

开发版本使用本机的 Java 17。也可以直接打开 `dist/ManSuiCat.app`。运行 `./mac/package.sh` 会下载校验过的 Corretto 17，在 Apple 芯片上生成自带精简运行环境的 ZIP。两端打包流程见[发布说明](docs/packaging.md)。

首次启动时会从 `~/Library/Application Support/ManSuiCompanion` 复制已有偏好，保留旧文件。新设置和日志存放在 `~/Library/Application Support/ManSuiCat`。没有辅助功能权限时会估算底部程序坞的宽度，边缘位置可能有轻微偏差。

### Windows

准备 Windows PowerShell 5.1 或 PowerShell 7，在仓库根目录运行以下命令。

```powershell
.\win\run.ps1
```

添加 `-BuildOnly` 可仅构建。自定义素材与 JDK 路径的方式见 [Windows 说明](win/README.md)。设置存放在 `%LOCALAPPDATA%\ManSuiCat`。

</details>

[公共引擎](src/README.md)负责动画、菜单和移动。[mac](mac) 和 [win](win) 分别实现两端的窗口和边界检测。[Pack.java](src/build/Pack.java) 选取各角色的动作帧和对应 XML。[Icons.java](src/build/Icons.java) 使用同一张头像生成托盘图片和 Windows 图标。

## 致谢

| 贡献者 | 致谢 |
| --- | --- |
| **Neuro 桌宠团队** | 感谢团队提供的桌宠引擎代码，ManSuiCat 在此基础上继续开发。 |
| **乐观者之说** | 感谢这位 B 站 UP 主授予本项目二次创作许可。[在 B 站搜索《点击领取满穗桌宠》](https://search.bilibili.com/all?keyword=点击领取满穗桌宠) |
| **杂食咸鱼** | 感谢画师为满穗绘制的角色美术。 |

也感谢 Group Finity 的 Yuki Yamada、[Kilkakon](https://kilkakon.com/shimeji/) 和 Shimeji-ee 的贡献者。

项目使用 CFR 0.152 从 Neurolings.jar 还原引擎并进行修改。参见[原引擎许可与署名](src/SHIMEJI-LICENSE.txt)和[第三方许可](src/notices/THIRD-PARTY.txt)。[MIT 许可](LICENSE)适用于独立新增的代码，角色素材与应用图标的权利归各自权利人所有。
