# GALAXY MAP · 银河导航

一款以未来星际文明为背景、参考高德地图交互的 **Android 原生模拟星际导航应用**。所有星图、航线、事件与天气均为本地数据；不需要地图 SDK、服务器或数据库。

> 打开应用，你会进入一张可拖拽、可缩放的宇宙地图。搜索一个坐标，查看目的地详情，比较五条星际路线，然后驾驶飞船进入持续更新的实时导航；途中可能遇到等离子风暴、外星马拉松或正在装修的空间站。

## 官方网站

完整的产品官网位于 [`web/`](web/)，无需构建，直接作为静态站点部署。包含交互星图、真实应用界面、风险场景、响应式导航和可下载的 APK。

```bash
python -m http.server 4173 --directory web
```

打开 `http://localhost:4173`。网站内提供的 Android 包为最新 debug 构建（`1.0.0-debug`，SHA-256 `5016478ecea3ae715988deffb97f4903c8a6e8adcb22177da4197a2e8904bf36`）；版本、更新时间和下载路径集中在 [`web/assets/js/config.js`](web/assets/js/config.js)。网站结构、部署与资源更新说明见 [`web/README.md`](web/README.md)，品牌规范见 [`web/BRAND.md`](web/BRAND.md)。

| 桌面端 | 移动端 |
| --- | --- |
| ![官网桌面端](docs/web-preview/desktop.png) | ![官网移动端](docs/web-preview/mobile.png) |

## 界面预览

| 宇宙地图 | 搜索 | 详情 |
| --- | --- | --- |
| ![宇宙地图](docs/screenshots/map.png) | ![搜索](docs/screenshots/search.png) | ![详情](docs/screenshots/detail.png) |

| 路线 | 实时导航 | 事件 |
| --- | --- | --- |
| ![路线](docs/screenshots/route.png) | ![导航](docs/screenshots/navigation.png) | ![事件](docs/screenshots/navigation_event.png) |

| 抵达 | 服务 | 我的 |
| --- | --- | --- |
| ![抵达](docs/screenshots/arrival.png) | ![服务](docs/screenshots/services.png) | ![我的](docs/screenshots/profile.png) |

全部截图来自真机（vivo V2323A，1260 × 2800）运行验证。

## 当前版本能做什么

- **宇宙地图**：深空 Canvas 渲染、分层视差星空、星云/星系矢量绘制、星域图层、动态航道飞船、拖动平移、双指缩放、点击目的地、定位回地球。
- **35+ 星际坐标**：超星系团、星系、星云、恒星、行星、卫星、空间站、遗迹、贸易中心、旅游景点和危险区域。
- **搜索与详情**：实时模糊搜索、11 类分类筛选、搜索历史、收藏、热门推荐；详情页包含环境档案、危险等级、设施、虚构评价和分享。
- **五条路线**：推荐（曲速）、最快（超空间）、最安全（亚空间）、最经济（星际客运）、观光（虫洞观景）；每条包含航程、时间、能源、风险、沿途节点和异常提示。路线自动生成，航线在 Canvas 上预览。
- **连续实时导航**：飞船沿航线前进，地图跟随，当前指令、下一节点距离、ETA、剩余航程、航速与风险持续更新；支持暂停、继续、语音、时间压缩和结束导航。
- **随机宇宙事件**：22 个事件定义，自然/交通/搞怪三类。每个事件都会改变航速、风险、距离或 ETA；可选择绕行、等待或继续。高危事件可触发自动绕行，并显示独立动态视觉特效。
- **中文语音播报**：原生 Android `TextToSpeech`，播报出发、下一节点、事件预警、航线变更和抵达；语音设置可调节语速。
- **其它功能**：收藏地点、导航历史、最近搜索、我的飞船、飞船自检、星际交通广播（TTS 播报）、星际天气、服务区、航行统计、成就、危险图层与地图标注开关、路线分享。
- **本地持久化**：收藏、历史、最近搜索和所有导航设置保存在 `SharedPreferences`；无需网络。

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + Repository + StateFlow |
| 页面导航 | Navigation Compose |
| 图形 | Compose Canvas 自定义绘制 |
| 语音 | Android `TextToSpeech` |
| 数据 | Assets JSON + kotlinx.serialization |
| 持久化 | SharedPreferences（本地 JSON） |
| 构建 | Gradle 8.11.1 / AGP 8.7.3 / JDK 17 |
| SDK | minSdk 26 · targetSdk 35 · compileSdk 35 |

## 工程结构

```text
app/src/main/
├─ assets/data/                  # 8 份本地宇宙数据
├─ java/com/galaxymap/app/
│  ├─ data/model                 # 数据模型与搜索
│  ├─ data/repository            # 星图加载、用户偏好
│  ├─ domain/route               # 路线生成（纯 Kotlin）
│  ├─ domain/navigation          # 导航引擎、旅程状态、TTS
│  ├─ ui/map                     # 宇宙地图 Canvas + 页面
│  ├─ ui/search                  # 搜索
│  ├─ ui/detail                  # 目的地详情
│  ├─ ui/route                   # 路线选择
│  ├─ ui/navigation              # 实时导航与事件视觉
│  ├─ ui/services                # 星际服务区与广播
│  ├─ ui/profile                 # 我的、收藏、历史、飞船等
│  ├─ ui/components              # 通用 UI 与矢量插画
│  ├─ navigation                 # 根导航与底栏
│  └─ AppContainer.kt            # 手工依赖容器
└─ res/
```

## 直接安装

已构建好的可安装包：

- [dist/GALAXY-MAP-debug.apk](dist/GALAXY-MAP-debug.apk)
- SHA-256：`4d1cdc3a4622440fd342077929287a75a74df7b96abade25bfe403de7d302f70`

```bash
adb install -r dist/GALAXY-MAP-debug.apk
```

也可以在手机上直接打开 APK 安装。Debug 包名为 `com.galaxymap.app.debug`，不会覆盖其他正式版应用。

## 构建

前置条件：

- JDK 17
- Android SDK，包含 Platform 35 与 Build-Tools 34+
- 可选：Android Studio Ladybug 或更新版本

Windows：

```powershell
$env:JAVA_HOME = "D:\Program Files\Java\jdk-17"
.\gradlew.bat assembleDebug
```

macOS / Linux：

```bash
JAVA_HOME=/path/to/jdk17 ./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

安装到已连接设备：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`local.properties` 中 `sdk.dir` 是本机路径，复制项目到其他电脑后请用 Android Studio 重新指定 SDK，或修改该文件。

## 单元测试

```bash
./gradlew testDebugUnitTest
```

共 10 个单元测试，全部通过。测试覆盖：

- 五种路线均能生成、指标为正、航线节点单调；
- 最快路线时间更短、风险更高；
- 最经济路线能耗更低；
- 导航进度连续、能够抵达；
- 事件确实降低航行速度，绕行改变额外航程；
- 等待/继续产生不同风险结果；
- 暂停/恢复状态。

## 数据与模拟逻辑说明

- 星图坐标是 **风格化虚拟坐标**，不用于真实天文计算。
- 目的地到地球的距离参考真实量级；行星际航程使用光年、光分/光秒自动格式化。
- 航线采用「基础航程 × 航行方式系数」计算；显示时间来自模拟压缩系统，因此一次跨越数万光年的航行也能在几分钟内体验完整流程。
- 事件默认每 12–40 秒出现一次（取决于设置与目的地风险），并真正参与速度、距离、风险与 ETA 的计算。
- 应用完全离线；分享按钮调用系统分享面板。

## 已知边界

- 没有接入真实地图/天文学 API，也没有真实物理引擎。
- 导航进度保存在 ViewModel；彻底杀死进程后不会恢复正在进行的航行，但已完成的航行历史会保留。
- 语音播报依赖设备已安装中文 TTS 引擎；没有引擎时静默降级，不会阻塞导航。
- 调试版本包名为 `com.galaxymap.app.debug`，可与正式包共存。

更多设计细节见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。
