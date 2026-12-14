# 在 Windows 上运行 ManSuiCat

准备 Windows PowerShell 5.1 或 PowerShell 7、JDK 17 和原版素材目录。脚本默认从同级的 `Man Sui Virtual Companion` 读取素材和 `lib\jna.jar`，优先使用 `JAVA_HOME`，未设置时在 `PATH` 查找 `javac.exe`。

在仓库根目录运行以下命令。任选一行即可。

```powershell
.\win\run.ps1
.\win\run.ps1 -BuildOnly
.\win\run.ps1 -LegacyDir 'D:\桌宠\Man Sui Virtual Companion' -JdkHome 'D:\Java\jdk-17'
```

构建会生成 `.local\win\ManSuiCat.jar`、`ManSuiCat.ico`、运行所需的 JNA、角色素材和署名文件。首次运行会从旧的 `.local\win\state\conf` 复制已有设置，在 `%LOCALAPPDATA%\ManSuiCat\conf` 保存后续修改。运行时请保留 PowerShell 窗口，退出可使用系统托盘菜单。

目前已在 macOS 上完成 Windows 后端交叉编译、图标和素材校验。正式 EXE 安装程序仍待制作。
