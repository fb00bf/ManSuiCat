# 后续计划

[中文说明](../README.md) · [English README](../README-EN.md) · [更新记录](../CHANGELOG.zh-CN.md) · [打包流程](packaging.md)

## 已发布

v1.3.0 起，Mac 版使用 DMG。可将应用拖入「应用程序」安装，也可以通过 Homebrew 安装。应用内更新沿用同一份 DMG。

v1.2.0 新增林翩翩、角色专属动作和双色菜单。满穗与林翩翩可以同时出现，互相拥抱和抛起。

v1.0.0 新增设置窗口、开机自启动与手动检查更新。项目提供自带 Java 17 的 Windows x64 安装版和免安装版，以及 Apple 芯片 Mac 的 DMG 和项目自有 Homebrew Cask。Mac 在本机打包和验证。Windows 优先使用 GitHub Actions，含排队在内最多等 20 分钟。超时后立即通知维护者，转到 Windows 实机验证。详见[打包流程](packaging.md)。

## 桌面体验

- 在多显示器、睡眠恢复、不同 DPI 和缩放比例下验证边缘定位与窗口交互。
- 在 Windows 10 和 11 实机上检查多只桌宠的动画、托盘、任务栏和双人动作。
- 在 macOS 上继续检查程序坞自动隐藏、图标放大和侧边放置的处理。
- 比较普通和液态玻璃模式下多只桌宠同时活动时的 CPU、GPU 和内存开销，继续优化低功耗设备上的表现。

## 分发

- 评估 Intel Mac 支持、Apple Developer ID 签名和公证，以及 Windows 代码签名。
- 跟踪运行环境更新，保留组件署名及素材来源记录，补充美术授权说明。
