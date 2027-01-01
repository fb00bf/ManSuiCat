# 添加桌宠角色

源文件集中在 [src/embedded/characters](../src/embedded/characters)。在这个目录内创建一个角色文件夹，将它的目录名追加到 [catalog.properties](../src/embedded/characters/catalog.properties) 的 `characters` 列表。列表顺序决定“添加”子菜单的顺序，首次启动或没有可恢复的角色时，程序会添加列表中的第一位。

| 文件 | 用途 |
| --- | --- |
| `common/conf/actions.xml` | 所有角色共用的动作、帧名、时长和锚点 |
| `common/conf/behaviors.xml` | 选择动作的条件、权重和衔接 |
| `<id>/character.properties` | 图片集标识、角色名和专属动作译名 |
| `<id>/conf/actions.xml` | 此角色的 `Exclusive` 动作和可选的 `ClimbIntro` 过渡 |
| `<id>/img/` | 共用动作和本角色专属动作引用的全部透明 PNG |

## 准备素材

1. 参考 [林翩翩的配置](../src/embedded/characters/lin-pianpian/character.properties)，用 UTF-8 保存。目录名使用小写英文字母、数字和连字符。每个角色的 `imageSet` 必须唯一，打包时会生成 `img/<imageSet>/`。满穗沿用原有的 `Neuron` 标识。
2. 填写 `displayName.zh-CN`、`displayName.zh-TW`、`displayName.ja-JP` 和英文 `displayName.default`。专属动作在 `exclusiveActionName.<语言代码>` 下单独翻译，默认值用英语。菜单默认使用金穗色渐变（`wheat`），林翩翩使用豆青色（`celadon`），琼华使用淡紫色（`lilac`）。同一角色的 AI 提示也使用该配色。
3. 准备 128 × 128 透明 PNG。按共用 XML 设置脚底、坐姿、悬挂和分化的锚点。引擎自动生成朝向相反的镜像。拥抱和抛起会用到 `CompanionReach` 中的伸手帧，双方各取自己的图片。`CompanionToss` 使用独立的 `toss.png`，抬手时要保留完整的头发和手臂。搬窗帧 `shime34–36` 给窗口边角留了空，不能用于抛起同伴。
4. 在角色动作文件里写一个名为 `Exclusive`、类型为 `Animate` 的地面动画。参考[翩翩起舞](../src/embedded/characters/lin-pianpian/conf/actions.xml)。每个 `Duration` 单位为 40 毫秒。可选的 `ClimbIntro` 用于从地面上墙时的过渡，恢复半途攀爬时直接使用公共爬墙动作。

### 琼华

[琼华](../src/embedded/characters/qionghua/character.properties) 使用 50 张公共动作图和 20 张专属动作图。运行源码构建的桌宠，选择 **添加 → 琼华**。落地后从她的淡紫色菜单选择 **动作 → 琼花漫天**。她会接花、抬眼、低头致意，再把花藏到身后。

[动作时间表](../src/embedded/characters/qionghua/conf/actions.xml) 首尾都使用站姿，中间依次播放 `flower01.png` 至 `flower20.png`，共 116 刻（4.64 秒）。双脚以 `64,128` 为锚点。检查时留意两个朝向的花枝是否完整、鞠躬停顿时花雨是否继续飘动，以及回到站姿时脚底是否移动。

## 调整角色大小

在 `character.properties` 里设置 `characterScale=0.93`，即可将角色的站姿和所有动作等比缩至原来的 93%。默认值为 1。每帧以 XML 中的锚点为缩放中心，单独设置了固定点的帧则使用该固定点。

先把相邻帧的落脚点对齐，再比较头部和躯干的大小。发梢、伸出去的手、身边的小猫和分化时的第二个人影都会改变画面外轮廓，不能单凭外轮廓判断身形。

用 `frameScale.文件名=倍率,固定点X,固定点Y` 微调单帧。例如 `frameScale.shime1.png=0.970,64,128` 在角色整体倍率的基础上将站姿再缩小 3%，保持脚底中心不动。坐在窗沿上时可固定在 `64,109`，拖拽时可固定在 `64,8`。坐标以原画左上角为原点，范围为 0 到 128。

程序会将角色倍率、单帧调整与全局缩放合并绘制，再生成镜像。原图、画布和 XML 锚点保持不变。放大时请检查画布边缘是否裁掉了头发、衣袖或道具。

琼华的站姿和「琼花漫天」全程使用同一倍率和脚底固定点。校准走跑时，保留腾空帧原有的离地距离。检查提起、攀爬和悬挂时，留意画布边缘的鞋尖、耳朵和尾巴。

如果相邻帧的头发明显变亮，可在 `character.properties` 中用 `frameShadow.文件名=红,绿,蓝` 小幅调整暗部。例如 `frameShadow.shime34.png=-11,-9,-9` 用于琼华的搬窗帧。每个通道的偏移范围为 −32 到 32，默认 0。程序在读取原画时对内存中的暗部做一次校色，保留透明度和亮部。请同时检查深色衣饰，并对照站姿和前后帧确认效果。

## 验证

在项目根目录执行对应平台的构建和实窗测试。

### macOS

```sh
./mac/build.sh
MANSUI_TEST_LIVE=true ./mac/test-motion.sh
```

如果需要查看 Retina 渲染结果，将 `MANSUI_TEST_CAPTURE` 设为一个空目录的绝对路径。测试按 `imageSet` 分目录导出帧图。

### Windows

```powershell
.\win\run.ps1 -BuildOnly
.\win\test-motion.ps1 -Live
```

检查构建输出中的帧数，分别测试专属动作、同类分化和跨角色互动。分化开始时即占用一个全局名额。全局上限可设为 1 到 50 只。缩放对所有角色生效。每只桌宠独立保存外观、跟随鼠标和 AI 联动设置，分身出生时使用默认设置。

重启恢复使用角色目录名识别角色。发布后请保持目录名稳定。验证时可以添加两只同一角色，设置不同的透明度和 AI 客户端，退出再打开，确认两只都保留了各自的选择。
