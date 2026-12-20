# 在 Windows 上运行 ManSuiCat

## 直接使用

在 [GitHub Releases](https://github.com/fb00bf/ManSuiCat/releases/latest) 下载 Windows x64 版本。两种包都内置 Java 17，可以离线安装和使用。

- **安装版** 双击 `*-setup.exe`，按向导完成安装，从开始菜单启动。可以自行选择安装位置，默认目录为 `%LOCALAPPDATA%\Programs\ManSuiCat`。更新时会记住上一次选择的目录，仅供当前用户使用。可以从「已安装的应用」卸载。
- **免安装版** 完整解压 `*-portable.zip`，保持 `ManSuiCat.exe`、`app`、`runtime` 在同一文件夹中。双击 `ManSuiCat.exe`。若电脑限制创建临时目录链接，遇到启动失败时可尝试解压到仅含英文字母和数字的本地目录。

右键满穗或托盘图标，选择「添加 → 林翩翩」。等她落地，右键打开豆青绿菜单，点「动作 → 翩翩起舞」。

右键桌宠，打开「外观」，在「普通」上滚动鼠标滚轮即可调节这只桌宠的不透明度。新添加或分化的桌宠始终从普通 100% 开始。

右键桌宠，点「退出」关闭整个应用。更新或卸载前先退出。两种版本共用 `%LOCALAPPDATA%\ManSuiCat\conf` 中的设置，卸载程序会保留该目录。安装程序和启动器未签名，请核对发布页上的 SHA-256 校验值。

## 多显示器与缩放

启动时，满穗会落在鼠标所在的屏幕上。走路、跳跃和跟随鼠标都留在当前屏，分化出来的同伴也会留在这里。按住桌宠，拖到另一块屏幕再松开，就可以单独给她换屏。断开显示器时，原来在上面的桌宠会回到可用的屏幕。

每块屏幕按自己的系统缩放比例和任务栏位置计算活动区域。无需把 Windows 缩放改为 100%。想一起改变两位角色的大小，可以用右键菜单里的「全局缩放」。

## 从源码运行

准备 Windows PowerShell 5.1 或 PowerShell 7 和 JDK 17。脚本默认使用仓库中的 `src\embedded`，优先使用 `JAVA_HOME`，未设置时在 `PATH` 查找 `javac.exe`。首次构建从 Maven Central 下载并校验依赖，包括 JNA 5.13.0。

在仓库根目录任选一行运行。

```powershell
.\win\run.ps1
.\win\run.ps1 -BuildOnly
.\win\run.ps1 -LegacyDir 'D:\桌宠\Man Sui Virtual Companion' -JdkHome 'D:\Java\jdk-17'
```

开发版输出位于 `.local\win`。运行时请保留 PowerShell 窗口。生成安装包和测试的步骤见[发布说明](../docs/packaging.md)。

## 验证

在仓库根目录运行以下命令。实屏测试会在每个显示器上短暂显示青色测试底板和两位角色，检查换帧、透明区域和隐藏后的画面。测试使用临时设置，不移动系统鼠标。

```powershell
.\win\run.ps1 -BuildOnly
.\win\test-motion.ps1 -Live
```

构建发布包后，已有安装或个人设置的电脑可以运行 `.\win\test-package.ps1 -PortableOnly` 验证 ZIP 的两种解压路径。完整安装、卸载测试请在干净的 Windows 账户中运行。
