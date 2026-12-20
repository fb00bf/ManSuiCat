# 公共引擎

Java 包以 [com.group_finity.mascot](main/java/com/group_finity/mascot) 为根。两端应用从这里编译同一份代码，源码里保留了原引擎的包名和 XML 动作类名。

| 要改的内容 | 入口 |
| --- | --- |
| 动画主循环、桌宠状态 | [Manager.java](main/java/com/group_finity/mascot/Manager.java)、[Mascot.java](main/java/com/group_finity/mascot/Mascot.java) |
| 手动动作顺序、可用条件及同伴互动 | [PetAction.java](main/java/com/group_finity/mascot/PetAction.java)、[FloorSpan.java](main/java/com/group_finity/mascot/FloorSpan.java)、[CompanionActions.java](main/java/com/group_finity/mascot/CompanionActions.java) |
| 走路、攀爬、下落和拖动 | [action](main/java/com/group_finity/mascot/action)、[animation](main/java/com/group_finity/mascot/animation) |
| 平台的碰撞、爬升和离开边缘 | [PlatformMotion.java](main/java/com/group_finity/mascot/behavior/PlatformMotion.java)、[MascotEnvironment.java](main/java/com/group_finity/mascot/environment/MascotEnvironment.java) |
| 从 XML 选择下一个动作 | [UserBehavior.java](main/java/com/group_finity/mascot/behavior/UserBehavior.java)、[Configuration.java](main/java/com/group_finity/mascot/config/Configuration.java) |
| 屏幕和平台几何数据 | [DesktopLayout.java](main/java/com/group_finity/mascot/environment/DesktopLayout.java)、[Environment.java](main/java/com/group_finity/mascot/environment/Environment.java) |

## 平台接口

[Build.java](build/Build.java) 编译 `src/main/java` 和选定平台的 `src`，把对应的 `resources/META-INF/services` 写入 `ManSuiCat.jar`。[NativeFactory](main/java/com/group_finity/mascot/NativeFactory.java) 通过 Java ServiceLoader 获取平台实现。使用 Java 17 自带的图片缩放和语言资源加载功能。macOS 通过 JNI 调用本地库，Windows 使用 JNA。

平台通过 `Environment.captureLayout()` 返回屏幕矩形和可站立的平台矩形。使用左上角为原点的逻辑坐标，向下为正。平台顶边参与落地检测，侧面参与攀爬。普通应用窗口仍由原来的窗口接口管理。适配程序坞位置请修改 [mac/native](../mac/native) 和 [DisplayWorkArea.java](../mac/src/org/mansui/macos/DisplayWorkArea.java)。Windows 的任务栏及窗口边界在 [WindowsEnvironment.java](../win/src/com/group_finity/mascot/win/WindowsEnvironment.java)。

## 测试

从项目根目录执行 `./mac/build.sh` 运行脚本和几何测试。随后执行 `./mac/test-motion.sh`，用临时配置和两位角色的动作逐帧检查左右两侧攀爬、离开顶面、三段落地、平台伸缩和爬升中途失去支撑。测试不修改系统程序坞或用户桌宠设置。


`MANSUI_TEST_LIVE=true ./mac/test-motion.sh` 还会验证两位角色在六档缩放下的窗沿接触、真实菜单和设置隔离，并在支持的机型上测试液态玻璃与普通模式切换。`MANSUI_TEST_IDLE=true ./mac/test-motion.sh` 会让四只 80% 大小的桌宠保持坐姿，预热后取样 8 秒，并核对位置和动作没有变化。输出的 CPU 百分比以单个核心为基准，堆用量是垃圾回收后的 Java 堆，未计入原生窗口和 JVM 的其他内存。设置 `MANSUI_TEST_CAPTURE` 为空目录的绝对路径可按角色导出渲染后的帧图。

## 启动与退出

[Main.java](main/java/com/group_finity/mascot/Main.java) 在创建窗口之前锁定用户数据目录中的 `ManSuiCat.lock`。同一目录的第二次启动会直接返回。退出或进程异常结束后由系统释放锁，磁盘上保留的空文件不影响下次启动。

右键菜单和托盘共用同一个退出流程。可从桌宠或托盘菜单「添加」指定角色，也可以在桌宠菜单中「分化」出同一角色，应用启动和托盘左键都应保留已有角色。修改这些路径时运行 `MANSUI_TEST_LIVE=true ./mac/test-motion.sh`，其中 [StartupTest](../mac/tests/StartupTest.java) 会用临时偏好目录启动第二个进程，并在有两只桌宠时点「退出」。
