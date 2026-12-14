# ManSuiCat

[English](README.md) · 简体中文 · [更新记录](CHANGELOG.zh-CN.md) · [后续计划](docs/roadmap.md)

<img src="assets/ManSuiCat.jpg" width="116" alt="满穗桌宠头像">

ManSuiCat 是一款运行在 macOS 和 Windows 上的满穗桌宠。满穗会沿窗框散步、趴着钻过狭窄的窗沿、倒挂在屏幕上方，也能和同伴拥抱、玩抛接。每只满穗都可以独立跟随鼠标。

## 下载安装

**[v0.8.0](https://github.com/fb00bf/ManSuiCat/releases/tag/v0.8.0) 的三个版本都自带 Java 17 和角色素材。** 没装过 Java 也能直接使用。

| 系统 | 下载 | 启动方式 |
| --- | --- | --- |
| Windows x64 | [EXE 安装版 · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-windows-x64-setup.exe) | 选择安装目录，安装后从开始菜单打开 |
| Windows x64 | [ZIP 免安装版 · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-windows-x64-portable.zip) | 完整解压后，双击文件夹里的 `ManSuiCat.exe` |
| macOS 11 及以上 · Apple 芯片 | [Mac ZIP · 32 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/ManSuiCat-0.8.0-macos-arm64.zip) | 解压后将 `ManSuiCat.app` 拖入「应用程序」 |

Windows 版未签名，Mac 版使用本地签名，未经 Apple 公证。首次打开时系统可能会提示确认。请从本仓库下载并核对 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v0.8.0/SHA256SUMS.txt)。[最新版本](https://github.com/fb00bf/ManSuiCat/releases/latest)

### 通过 Homebrew 安装

在 Apple 芯片的 Mac 上，已安装 [Homebrew](https://brew.sh/zh-cn/) 的用户可以直接运行下方命令。它使用本仓库提供的 [Cask](Casks/mansuicat.rb)。若已手动安装，请先退出并把旧的 `ManSuiCat.app` 移到其他目录备份，避免同名冲突。

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git && brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

### 更新和卸载

先右键穗穗并选择「退出」。普通卸载会保留偏好设置。

- **Homebrew** 运行 `brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat` 更新，或运行 `brew uninstall --cask fb00bf/mansuicat/mansuicat` 卸载。
- **Mac 手动安装** 用新版替换原应用，卸载时将应用移到废纸篓。
- **Windows 安装版** 运行新版安装程序即可更新。在系统设置的「已安装的应用」中选择 ManSuiCat 卸载。
- **Windows 免安装版** 将新版完整解压至新文件夹。卸载时删除旧版文件夹。两个版本共用 `%LOCALAPPDATA%\ManSuiCat` 中的设置。

## 快速上手

打开 ManSuiCat，桌面上会直接出现一只穗穗，不弹出主窗口。已有穗穗时，再次打开应用或左键点击托盘图标，桌宠数量和当前动作都保持不变。

按住鼠标左键可以提起穗穗。右键打开菜单，Mac 也可以按住 Control 点按。菜单只暂停选中的一只，移开鼠标后恢复活动。

<p>
  <img src="docs/images/menu.png" width="214" align="top" alt="桌宠右键菜单，语言位于退出上方">
  <img src="docs/images/actions.png" width="156" align="top" alt="动作菜单，前两项为万穗和逗猫">
  <img src="docs/images/tray.png" width="214" align="top" alt="托盘右键菜单">
</p>

点「**删除**」只移除选中的穗穗。想关闭所有穗穗并退出 ManSuiCat，点菜单底部分隔线下的「**退出**」即可。

## 玩法

- **动作**依次为万穗、逗猫、坐下、坐下荡腿、坐下面向鼠标、奔跑、爬行、跳跃、拥抱同伴和抛起同伴。当前无法执行的动作会变灰。点「万穗」会做出比心手势，点「逗猫」只播放摸猫动画，不会增加桌宠。
- **分化**会先预留一个名额，播放约 1.6 秒的五帧分身动画，再弹出一只自由活动的满穗。拖走或删除原角色会取消这次分化。已暂停的角色会立即分化。
- **跟随鼠标**只影响当前角色。手动指定动作会关闭发起者的跟随。双人动作需要同一段平面上有空闲同伴，抛起还需要足够的上方空间。
- **全局缩放**有 20% 到 120% 共六档。**全局上限**可选 1 至 20 只。调低上限会移除超出的桌宠，保留选中的一只。
- 右键点菜单栏或系统托盘图标，可以调整全局缩放和上限、切换语言或退出。从托盘或任意一只满穗的菜单选择「**语言**」，所有菜单和动作名称都会随之切换。支持 21 种语言，重启后保留选择。
- Windows 上，满穗会在鼠标所在的屏幕出现。按住拖动可以换屏，自主活动和跟随鼠标留在当前屏。

## 从源码运行

开发时使用 JDK 17。仓库内含 [54 张人物帧及配置](src/embedded)。首次构建会下载 Nashorn、ASM 和 Windows 所需的 JNA，并根据[公共清单](src/dependencies.sha256)与 [Windows 清单](win/jna.sha256)核对 SHA-256。缓存目录为 `.local/deps`。

### macOS

安装 Xcode 命令行工具。在仓库根目录构建并测试，安装前先退出旧版。

```sh
./mac/build.sh
./mac/test-motion.sh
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

## 开发与致谢

[公共引擎](src/README.md)负责动画、菜单和移动。[mac](mac) 和 [win](win) 分别实现两端的窗口和边界检测。[Pack.java](src/build/Pack.java) 选取满穗的 54 张动作帧和对应 XML。[Icons.java](src/build/Icons.java) 使用同一张头像生成托盘图片和 Windows 图标。

本项目使用 CFR 0.152 从原版 Neurolings.jar 还原引擎并进行修改。感谢 Group Finity 的 Yuki Yamada、[Kilkakon](https://kilkakon.com/shimeji/) 和 Shimeji-ee 贡献者。原引擎许可与署名见 [SHIMEJI-LICENSE.txt](src/SHIMEJI-LICENSE.txt)。新增的独立代码使用 [MIT 许可](LICENSE)。角色素材、应用图标与第三方依赖分别保留各自权利，详见[第三方许可与署名](src/notices/THIRD-PARTY.txt)。
