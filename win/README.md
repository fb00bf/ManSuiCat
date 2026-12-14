# 在 Windows 上运行 ManSuiCat

## 直接使用

在 [GitHub Releases](https://github.com/fb00bf/ManSuiCat/releases/latest) 下载 Windows x64 版本。两种包都内置 Java 17，可以离线安装和使用。

- **安装版** 双击 `*-setup.exe`，按向导完成安装，从开始菜单启动。应用位于 `%LOCALAPPDATA%\Programs\ManSuiCat`，仅供当前用户使用。可以从「已安装的应用」卸载。
- **免安装版** 完整解压 `*-portable.zip`，保持 `ManSuiCat.exe`、`app`、`runtime` 在同一文件夹中。双击 `ManSuiCat.exe`。若电脑限制创建临时目录链接，遇到启动失败时可尝试解压到仅含英文字母和数字的本地目录。

右键穗穗，点「退出」关闭整个应用。更新或卸载前先退出。两种版本共用 `%LOCALAPPDATA%\ManSuiCat\conf` 中的设置，卸载程序会保留该目录。安装程序和启动器未签名，请核对发布页上的 SHA-256 校验值。

## 从源码运行

准备 Windows PowerShell 5.1 或 PowerShell 7 和 JDK 17。脚本默认使用仓库中的 `src\embedded`，优先使用 `JAVA_HOME`，未设置时在 `PATH` 查找 `javac.exe`。首次构建从 Maven Central 下载并校验依赖，包括 JNA 5.13.0。

在仓库根目录任选一行运行。

```powershell
.\win\run.ps1
.\win\run.ps1 -BuildOnly
.\win\run.ps1 -LegacyDir 'D:\桌宠\Man Sui Virtual Companion' -JdkHome 'D:\Java\jdk-17'
```

开发版输出位于 `.local\win`。运行时请保留 PowerShell 窗口。生成安装包和测试的步骤见[发布说明](../docs/packaging.md)。
