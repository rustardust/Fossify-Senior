# Fossify Senior（适老化 · 简体中文化）

基于 [Fossify](https://github.com/FossifyOrg) 各应用及 Commons 源码改造的适老化、简体中文化版本。项目名称保留上游英文名，应用内显示名为简体中文。

## 主要改动

- **默认大字体**：在 Commons 中为 `BaseSimpleActivity`、`BaseComposeActivity`、`BaseSplashActivity`、`EdgeToEdgeActivity` 统一设置最小应用字体缩放（`FontScale.MIN_APP_FONT_SCALE = 1.25f`），系统字体放大时仍保持舒适可读。
- **大字体界面适配**：调整标题栏、按钮、列表项与对话框布局，避免在最大字体/320dp 宽度下文字截断、按钮挤出或重叠；图库权限弹窗等使用自定义可滚动布局。
- **简体中文化**：补全简体中文翻译，应用名为简体中文（如“电话”“计算器Beta”“录音机Beta”），同时保留上游其他语言。
- **独立包名**：所有应用 `applicationId` 增加 `.senior` 后缀，可与官方 Fossify / F-Droid 版本共存，且不会被 F-Droid 更新覆盖；代码 `namespace` 保持上游不变。
- **计算器中文语音播报**：顶栏语音开关，支持数字、小数点、正负号、四则运算与括号等符号以及结果的中文读法；清除键一次清空全部输入。全部使用本地离线音频，无需网络。

## 测试机型

| 项目 | 配置 |
| --- | --- |
| 机型 | motorola moto XT2533-4（`ZY32N7NFBM`） |
| 系统 | Android 16 (API 36) |
| 屏幕 | 1080×2400，540 dpi，最小宽度 **320dp** |
| 字体/显示 | 系统字体与显示大小均为最大（字体缩放 200%） |

## 适老化效果对比（测试机实拍）

以下截图均来自上述测试机，系统字体与显示大小均为最大。

| 系统内置电话（按键与文字重叠） | Fossify Senior 电话（拨号键盘清晰） |
| --- | --- |
| ![系统内置电话](docs/screenshots/phone-stock.png) | ![Fossify Senior 电话](docs/screenshots/phone-senior.png) |

## 应用列表

| 项目目录 | 中文应用名 | applicationId | 版本 (versionCode) | GitHub Release |
| --- | --- | --- | --- | --- |
| `Fossify Calculator` | 计算器Beta | `org.fossify.math.senior` | 1.4.0 (10) | ✅ |
| `Fossify Calendar` | 日历 | `org.fossify.calendar.senior` | 1.12.2 (25) | — |
| `Fossify Camera` | 相机 | `org.fossify.camera.senior` | 1.5.0 (11) | ✅ |
| `Fossify Clock` | 时钟Beta | `org.fossify.clock.senior` | 1.6.0 (10) | ✅ |
| `Fossify Contacts` | 联系人 | `org.fossify.contacts.senior` | 1.6.0 (13) | ✅ |
| `Fossify Documents` | 文档Beta | `org.fossify.documents.senior` | 1.2.2 (30) | — |
| `Fossify File Manager` | 文件管理器 | `org.fossify.filemanager.senior` | 1.6.5 (17) | ✅ |
| `Fossify Flashlight` | 手电筒 | `com.simplemobiletools.flashlight.senior` | 5.10.1 (66) | — |
| `Fossify Gallery` | 图库 | `org.fossify.gallery.senior` | 1.14.3 (50) | ✅ |
| `Fossify Keyboard` | 键盘Beta | `org.fossify.keyboard.senior` | 1.9.1 (14) | — |
| `Fossify Launcher` | 启动器Beta | `org.fossify.home.senior` | 1.10.0 (16) | — |
| `Fossify Messages` | 信息 | `org.fossify.messages.senior` | 1.10.3 (27) | ✅ |
| `Fossify Music Player` | 音乐播放器 | `org.fossify.musicplayer.senior` | 1.8.6 (19) | ✅ |
| `Fossify Notes` | 笔记 | `org.fossify.notes.senior` | 1.7.0 (13) | ✅ |
| `Fossify Paint` | 绘画Beta | `org.fossify.paint.senior` | 1.4.0 (7) | — |
| `Fossify Phone` | 电话 | `org.fossify.phone.senior` | 1.11.1 (22) | ✅ |
| `Fossify Voice Recorder` | 录音机Beta | `org.fossify.voicerecorder.senior` | 1.7.5 (22) | ✅ |

同时包含共享库与依赖源码：`Fossify Commons`（已修改）、`Fossify GestureViews`、`Fossify IndicatorFastScroll`、`Fossify RecyclerView-FastScroller`、`Fossify java-mammoth`、`Fossify mmslib`、`Fossify reprint`、`Fossify subsampling-scale-image-view`。

## GitHub Releases

Release 仅发布以下 11 个应用（标签为 `<应用>-v<上游版本名>`）：

音乐播放器、笔记、电话、录音机Beta、计算器Beta、相机、时钟Beta、联系人、信息、文件管理器、图库。

Release 中的 APK 使用统一的项目签名密钥签名；该密钥不包含在本仓库中。其余 6 个应用（日历、文档Beta、键盘Beta、启动器Beta、绘画Beta、手电筒）仅提供源码，不发布 Release。

## 构建

环境：JDK 25、Android SDK Platform 36/37、Build-Tools 36.0.0。

1. 先发布本地修改过的 Commons 到 Maven Local：

   ```bash
   cd "Fossify Commons"
   ./gradlew publishToMavenLocal
   ```

2. 构建单个应用：

   ```bash
   cd "Fossify Calculator"
   # 可复制 keystore.properties_sample 为 keystore.properties 配置签名，
   # 或设置环境变量 SIGNING_KEY_ALIAS / SIGNING_KEY_PASSWORD /
   # SIGNING_STORE_FILE / SIGNING_STORE_PASSWORD
   ./gradlew assembleFossRelease
   ```

   产物位于 `app/build/outputs/apk/foss/release/`。`local.properties` 中的 SDK 路径因机器而异，未包含在仓库中，请通过 `ANDROID_HOME` 或自行创建 `local.properties` 指定。

## 许可

各目录保留上游原有的 GPL-3.0 许可证及版权声明。
