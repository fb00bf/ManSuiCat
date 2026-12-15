<p align="center">
  <img src="docs/images/macos/desktop.png" width="100%" alt="黄昏的 Mac 桌面上，六只满穗沿着 README 窗口奔跑、逗猫、比心、荡腿和攀爬">
</p>

<h1 align="center">ManSuiCat</h1>

<p align="center">
  一只住在窗沿上的满穗桌宠。会荡腿，会逗猫，偶尔还会把同伴抛起来。
</p>

<p align="center">
  <a href="README.md">English</a> · <strong>简体中文</strong> · <a href="https://github.com/fb00bf/ManSuiCat/releases/latest">v1.1.0</a> · <a href="CHANGELOG.zh-CN.md">更新记录</a>
</p>

<p align="center">
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-macos-arm64.zip"><img src="docs/images/download/macos.svg" height="36" alt="下载 macOS ARM64"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-windows-x64-setup.exe"><img src="docs/images/download/setup.svg" height="36" alt="下载 Windows EXE"></a>
  <a href="https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-windows-x64-portable.zip"><img src="docs/images/download/portable.svg" height="36" alt="下载 Windows ZIP"></a>
</p>

## 和穗穗玩

打开应用，穗穗就会出现在桌面上。按住左键把她提到窗沿上，右键点她，试试 **动作 → 逗猫**。在 Mac 上也可以按住 Control 点按。

想看两只穗穗互动？点 **分化**，等新穗穗落地后，把她们放在同一段窗沿或桌面底边。两只都空闲时就能点 **拥抱同伴**。头顶留出足够空间，还可以试试 **抛起同伴**。

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/macos/actions-zh-CN.png" alt="满穗右键菜单展开十个动作，选中逗猫"><br><strong>右键穗穗 · 动作</strong></td>
    <td align="center" width="50%"><img src="docs/images/macos/appearance-zh-CN.png" alt="外观子菜单中普通为 100%，当前选中液态玻璃 80%"><br><strong>右键穗穗 · 外观</strong></td>
  </tr>
</table>

右键穗穗、Mac 菜单栏图标或 Windows 托盘图标，选择 **语言**，就能在 21 种语言之间切换。菜单和动作名称会一起更新，重启后也会保留选择。

## 设置

右键穗穗，选择「语言」下方的 **设置**。也可以从 Windows 托盘或 Mac 菜单栏图标打开。连接多台显示器时，设置窗口会跟着菜单出现在同一块屏幕上。关闭设置后，穗穗会继续活动。

<p align="center">
  <img src="docs/images/macos/settings-zh-CN.png" width="480" alt="满穗设置窗口，开机自启动处于开启状态，当前版本 v1.1.0，右侧为检查更新按钮">
</p>

- **系统控制**　开机自启动默认关闭。开启后，下次登录当前账户时，穗穗会自动出现。在 macOS 13 及以上系统中，可在「系统设置 → 通用 → 登录项 → 登录时打开」看到 **ManSuiCat**。从系统设置切回满穗时，开关会同步刷新。移动或移除应用前，请先关闭该选项。
- **版本与更新**　点「检查更新」才会连接 GitHub。发现新版本后，点击更新会先下载并核对 SHA-256。Mac 版会替换应用并重启，Windows 安装版会打开安装向导，免安装版会打开下载目录，解压 ZIP 后即可使用。
- **从旧版升级**　v0.9.0 及以前的版本请先通过下方安装包或 Homebrew 升级。通过 Homebrew 安装的用户建议继续用 Homebrew 更新，以便同步版本记录。

## 外观与透明度

右键穗穗，打开 **外观**。点击名称切换模式，把指针移到对应行上，用滚轮或触控板调节。数字越小，背景透得越多。每次调整 5 个百分点，最低 10%，最高 100%。

每只穗穗都单独记住两种模式的数值，直到退出应用。**分化** 后，新穗穗从 **普通 100%** 开始，原来那只保持不变。

下图在 Mac 上实拍。上下两排使用相同的姿势和背景，沿着发梢和脸颊看，最容易发现玻璃的高光和透色。

**普通** · Windows 和 macOS，默认 100%

<img src="docs/images/macos/normal.png" width="100%" alt="普通模式，同一背景下不透明度从左至右为 10%、25%、40%、60%、80% 和 100%">

**液态玻璃** · macOS 26 及以上，默认 80%

<img src="docs/images/macos/liquid-glass.png" width="100%" alt="液态玻璃模式，同一背景下不透明度为 10%、25%、40%、60%、80% 和 100%，头发透出晚霞的颜色">

## 动作图鉴

下面是 Mac 版的 10 个菜单动作和分化动画。**爬行** 有两种演示，穗穗既能趴在地面上往前爬，也能抓住窗口侧边往上爬。灰色动作会在条件满足后恢复可选。

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/heart.gif" width="256" alt="满穗转身换上金色衣服比心"><br><strong>万穗</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/cat.gif" width="256" alt="满穗摸摸小猫，被突然扑起的小猫吓了一跳"><br><strong>逗猫</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/sit.gif" width="256" alt="满穗走了几步，抱膝坐下"><br><strong>坐下</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/swing.gif" width="256" alt="满穗坐在窗沿上晃着双腿"><br><strong>坐下荡腿</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/look.gif" width="256" alt="满穗坐着，随着鼠标左右转身"><br><strong>坐下面向鼠标</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/run.gif" width="256" alt="满穗左右来回奔跑"><br><strong>奔跑</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/crawl.gif" width="256" alt="满穗趴在平面上往前爬"><br><strong>爬行</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/climb.gif" width="256" alt="满穗贴着侧边上下攀爬"><br><strong>沿侧边爬行</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/jump.gif" width="256" alt="满穗腾空跳起，落地打了个滚"><br><strong>跳跃</strong></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/actions/split.gif" width="256" alt="另一只满穗从身后跳出来，落在旁边"><br><strong>分化</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/hug.gif" width="256" alt="两只满穗跑向彼此，抱在一起"><br><strong>拥抱同伴</strong></td>
    <td align="center" width="33%"><img src="docs/images/actions/toss.gif" width="256" alt="满穗把同伴抛到半空中"><br><strong>抛起同伴</strong></td>
  </tr>
</table>

### 更多操作

- **跟随鼠标** 只影响选中的穗穗。手动指定动作会关闭这只穗穗的跟随。打开菜单也只暂停这一只，移开指针后继续活动。
- **全局缩放** 提供 20% 到 120% 六档。**全局上限** 可设为 1 至 20 只。调低上限会移除多出的穗穗，保留选中的一只。
- **删除** 只移除选中的穗穗。**退出** 会关闭整个应用。已有穗穗时，重复启动或左键点击托盘图标不会增加数量。
- **Windows 多屏** 用户可以把鼠标移到想让穗穗出现的屏幕，再打开应用。拖动可以换屏，自主活动和跟随鼠标都留在当前屏幕。

<details>
<summary>查看菜单栏的全局缩放选项</summary>

<img src="docs/images/macos/tray-zh-CN.png" width="548" alt="查看菜单栏的全局缩放选项">

</details>

## 下载安装

**[v1.1.0](https://github.com/fb00bf/ManSuiCat/releases/tag/v1.1.0) 的三个版本都自带 Java 17 和角色素材。** 没装过 Java 也能直接使用。

| 系统 | 下载 | 启动方式 |
| --- | --- | --- |
| Windows x64 | [EXE 安装版 · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-windows-x64-setup.exe) | 选择安装目录，安装后从开始菜单打开 |
| Windows x64 | [ZIP 免安装版 · 47 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-windows-x64-portable.zip) | 完整解压后，双击文件夹里的 `ManSuiCat.exe` |
| macOS 11 及以上 · Apple 芯片 | [Mac ZIP · 32 MiB](https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/ManSuiCat-1.1.0-macos-arm64.zip) | 解压后将 `ManSuiCat.app` 拖入「应用程序」 |

Windows 版未签名，Mac 版使用本地签名，未经 Apple 公证。首次打开时系统可能会提示确认。请从本仓库下载并核对 [SHA-256 校验值](https://github.com/fb00bf/ManSuiCat/releases/download/v1.1.0/SHA256SUMS.txt)。[最新版本](https://github.com/fb00bf/ManSuiCat/releases/latest)

**Mac 首次打开**　如果系统提示无法验证开发者，请先核对来源和校验值。确认可信后，在访达中尝试打开 ManSuiCat，再到「系统设置 → 隐私与安全性」找到 ManSuiCat，按提示选择「仍要打开」。如果按钮已消失，可重新尝试打开应用。若系统报告恶意软件或文件已损坏，请停止安装。参见 [Apple 的说明](https://support.apple.com/zh-cn/102445)。

### 通过 Homebrew 安装

在 Apple 芯片的 Mac 上，已安装 [Homebrew](https://brew.sh/zh-cn/) 的用户可以直接运行下方命令。它使用本仓库提供的 [Cask](Casks/mansuicat.rb)。若已手动安装，请先退出并把旧的 `ManSuiCat.app` 移到其他目录备份，避免同名冲突。

```sh
brew tap fb00bf/mansuicat https://github.com/fb00bf/ManSuiCat.git && brew install --cask fb00bf/mansuicat/mansuicat
open -a ManSuiCat
```

<details>
<summary><strong>更新和卸载</strong></summary>

先右键穗穗并选择「退出」。普通卸载会保留偏好设置。

- **Homebrew** 运行 `brew update && brew upgrade --cask fb00bf/mansuicat/mansuicat` 更新，或运行 `brew uninstall --cask fb00bf/mansuicat/mansuicat` 卸载。
- **Mac 手动安装** 用新版替换原应用，卸载时将应用移到废纸篓。
- **Windows 安装版** 运行新版安装程序即可更新。在系统设置的「已安装的应用」中选择 ManSuiCat 卸载。
- **Windows 免安装版** 将新版完整解压至新文件夹。卸载时删除旧版文件夹。两个版本共用 `%LOCALAPPDATA%\ManSuiCat` 中的设置。

</details>

## 开发

[后续计划](docs/roadmap.md) · [打包流程](docs/packaging.md) · [Windows 构建说明](win/README.md)

<details>
<summary><strong>从源码运行</strong></summary>

开发时使用 JDK 17。仓库内含 [54 张人物帧及配置](src/embedded)。首次构建会下载 Nashorn、ASM 和 Windows 所需的 JNA，并根据[公共清单](src/dependencies.sha256)与 [Windows 清单](win/jna.sha256)核对 SHA-256。缓存目录为 `.local/deps`。

### macOS

安装 Xcode 命令行工具。构建液态玻璃功能需要 macOS 26 或更高版本的 SDK。在仓库根目录构建并测试，安装前先退出旧版。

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

</details>

[公共引擎](src/README.md)负责动画、菜单和移动。[mac](mac) 和 [win](win) 分别实现两端的窗口和边界检测。[Pack.java](src/build/Pack.java) 选取满穗的 54 张动作帧和对应 XML。[Icons.java](src/build/Icons.java) 使用同一张头像生成托盘图片和 Windows 图标。

## 致谢

| 贡献者 | 致谢 |
| --- | --- |
| **Neuro 桌宠团队** | 感谢团队提供的桌宠引擎代码，ManSuiCat 在此基础上继续开发。 |
| **乐观者之说** | 感谢这位 B 站 UP 主授予本项目二次创作许可。[在 B 站搜索《点击领取满穗桌宠》](https://search.bilibili.com/all?keyword=点击领取满穗桌宠) |
| **杂食咸鱼** | 感谢画师为满穗绘制的角色美术。 |

也感谢 Group Finity 的 Yuki Yamada、[Kilkakon](https://kilkakon.com/shimeji/) 和 Shimeji-ee 的贡献者。

项目使用 CFR 0.152 从 Neurolings.jar 还原引擎并进行修改。参见[原引擎许可与署名](src/SHIMEJI-LICENSE.txt)和[第三方许可](src/notices/THIRD-PARTY.txt)。[MIT 许可](LICENSE)适用于独立新增的代码，角色素材与应用图标的权利归各自权利人所有。
