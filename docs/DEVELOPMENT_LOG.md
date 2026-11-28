# 开发阶段记录

> 本文记录每个阶段的完成内容、关键文件与验证结果，方便后续维护者快速建立心智地图。

## 阶段 1 · 架构与工程

**完成**

- 建立单 Activity、单 `app` 模块的 Android Studio 工程。
- 确定 MVVM + Repository + StateFlow + Navigation Compose 架构。
- 确定手工依赖容器 `AppContainer`，避免引入 Hilt。
- 配置 Kotlin 2.0.21、AGP 8.7.3、Gradle 8.11.1、JDK 17、compileSdk 35、minSdk 26。
- 创建项目级缓存目录 `.cache/`，下载的 Gradle 发行包只用于本机构建，不进入 APK。
- 输出 `README.md` 与 `docs/ARCHITECTURE.md`。

**关键文件**

- `settings.gradle.kts`、`build.gradle.kts`、`app/build.gradle.kts`
- `app/src/main/java/com/galaxymap/app/GalaxyApplication.kt`
- `AppContainer.kt`、`MainActivity.kt`
- `AndroidManifest.xml`、主题与自适应图标

**验证**

- Gradle wrapper 生成成功。
- 资源编译、Manifest 合并成功。

## 阶段 2 · 数据与本地持久化

**完成**

- 8 份 JSON 星图资产：38 目的地、8 星域、9 航道、5 路线模板、22 事件、10 服务区、6 广播、6 天气。
- Kotlin Serialization 模型、ID/引用完整性校验、IO 线程加载。
- 收藏、历史、最近搜索、设置、统计使用 SharedPreferences 持久化。
- 内置 35+ 条手工撰写的宇宙目的地文本与科幻设定。

**关键文件**

- `assets/data/*.json`
- `data/model/Models.kt`
- `data/repository/GalaxyRepository.kt`
- `data/repository/UserPreferencesRepository.kt`

**验证**

- PowerShell `ConvertFrom-Json` 校验全部资产。
- 应用启动时成功加载 38 个目的地。
- 设备截图确认地图显示“已发现 36/38”。

## 阶段 3 · 深空主题、组件与矢量插画

**完成**

- 深蓝黑 Material 3 主题、等宽数字样式、玻璃卡片、霓虹徽标、风险条、加载动画。
- 星空背景、轨道加载器。
- Canvas 目的地插画：星系、星云、恒星、地球、火星、气态巨行星、卫星、系外行星、黑洞、空间站、戴森球、遗迹、旅游环带、危险裂谷、超星系团。
- 无外部图片依赖，APK 中不包含大图资源。

**关键文件**

- `ui/theme/*`
- `ui/components/CommonComponents.kt`
- `ui/components/StarfieldBackground.kt`
- `ui/components/DestinationArtwork.kt`
- `ui/components/DestinationPickerSheet.kt`

## 阶段 4 · 宇宙地图

**完成**

- 虚拟世界坐标 + 可动画摄像机，支持单指拖动、双指以质心缩放。
- 分层视差星场、银河带、星域光晕、危险区域虚线、动态航道与移动飞船粒子。
- 目的地按缩放级别逐层显示。
- 点击目的地命中测试、选中角标、当前位置脉冲、热门坐标面板。
- 图层管理：危险区域、地名标注、重置位置、缩放按钮。
- 标签碰撞检测，避免星域名、目的地名和当前位置重叠。
- 增加缩放尺度徽标：宇宙总览/星系尺度/星云区域/恒星系统/行星轨道/空间站周边。

**关键文件**

- `ui/map/GalaxyMapCanvas.kt`
- `ui/map/MapViewModel.kt`
- `ui/map/MapScreen.kt`

**验证**

- 真机测试拖动、缩放、点击与图层开关。
- 地图标签不再大面积重叠，距离显示从“52000.00 万光年”修正为“5.2 亿光年”。

## 阶段 5 · 搜索、详情、收藏

**完成**

- 实时搜索目的地名称、英文名、区域、类型、标签。
- 11 个类型筛选、热门推荐、最近搜索、收藏、查询结果。
- 目的地详情：英雄矢量插画、评分、坐标、距离、区域、环境档案、温度、重力、文明等级、设施、评价、相似目的地、分享。
- 收藏状态跨页面同步。
- 底部固定“到这里去”CTA。

**关键文件**

- `ui/search/SearchViewModel.kt`、`SearchScreen.kt`
- `ui/detail/DestinationDetailViewModel.kt`、`DestinationDetailScreen.kt`

**验证**

- 真机从搜索进入银河系详情、返回、收藏。
- 修复搜索结果行距离/评分/区域文字重叠。
- 详情增加完整星际坐标。

## 阶段 6 · 路线规划

**完成**

- `RoutePlanner` 纯 Kotlin 生成 5 条路线：
  - 推荐（曲速）
  - 最快（超空间）
  - 最安全（亚空间）
  - 最经济（星际客运）
  - 观光（虫洞观景航线）
- 每条含距离、时长、能源、风险、沿途节点、异常提示、96 点贝塞尔路径。
- 起终点选择、交换、清除。
- 路由预览 Canvas、路线卡片、选中展开详情。
- 起终点从详情页、地图、历史页均可一键带入。

**关键文件**

- `domain/route/RouteModels.kt`
- `domain/route/RoutePlanner.kt`
- `ui/route/RouteViewModel.kt`
- `ui/route/RoutePreviewCanvas.kt`
- `ui/route/RouteScreen.kt`

**验证**

- 单元测试覆盖五种路线、最快/安全差异、经济能耗、同起终点、路径单调性。
- 设备测试从详情进入路线页，5 条方案生成成功。
- 修复地球→银河系被误判为本地航线、显示 `0.00 光年` 的问题。

## 阶段 7 · 实时导航与事件

**完成**

- `NavigationEngine` 纯 Kotlin 连续模拟，250ms Ticker。
- 进度、下一节点、剩余距离、ETA、实际倒计时、航速、风险、事件日志。
- 地图跟随飞船、实时航线高亮、尾迹、目标方向指示、绕行虚线。
- 暂停/继续、结束确认、语音开关、时间压缩（1× / 1.5× / 2× / 3×）、调试事件。
- 22 个事件数据驱动；绕行/等待/继续三种决策真实改变进度、风险、距离、延误。
- 5 级高危事件在开启自动绕行时 4 秒后自动执行。
- 抵达后写入历史，展示抵达总结。
- 全屏事件视觉：等离子风暴、伽马射线、黑洞、陨石、交通流、彩带等。

**关键文件**

- `domain/navigation/NavigationEngine.kt`
- `domain/navigation/NavigationModels.kt`
- `domain/navigation/JourneyStore.kt`
- `ui/navigation/NavigationViewModel.kt`
- `ui/navigation/NavigationMap.kt`
- `ui/navigation/CosmicEventOverlay.kt`
- `ui/navigation/NavigationScreen.kt`

**验证**

- 单元测试覆盖连续推进、到达、事件减速、绕行、等待/继续、暂停。
- 真机驾驶地球→银河系完成整段导航并写入历史。
- 事件触发后速度下降、风险变化、导航完成。
- 修复本地航线航速显示为 0.0 ly/min，改为低于 0.05 ly/min 时显示光速倍数。
- 修复导航地图路线视野过近、星空过稀的问题。

## 阶段 8 · 语音与辅助功能

**完成**

- TTS 中文播报：出发、节点变化、事件、用户操作、抵达。
- 首次播报排队机制，兼容 TTS 引擎异步初始化。
- 星际服务区：分类筛选、服务状态、等待时间、费用指数、评分。
- 星际天气：6 个区域，支持模拟刷新。
- 星际广播：6 段节目，可真实调用 TTS 朗读。
- 我的：飞船状态、收藏、历史、最近搜索、路线分享、统计、成就、设置。
- 导航设置：语音、语速、智能绕行、危险图层、地名标注、事件频率、时间压缩。
- 飞船页：状态条、参数、系统列表、模拟自检。
- 分享使用系统 ACTION_SEND，不依赖服务器。

**关键文件**

- `domain/navigation/SpeechAnnouncer.kt`
- `ui/services/ServicesViewModel.kt`、`ServicesScreen.kt`
- `ui/profile/ProfileViewModel.kt`
- `ui/profile/ProfileScreen.kt`
- `ui/profile/FavoritesHistoryScreens.kt`
- `ui/profile/RadioWeatherStatsScreens.kt`
- `ui/profile/SettingsShipScreens.kt`
- `ui/profile/ProfileComponents.kt`

## 阶段 9 · 集成、构建与真机验证

**完成**

- 一级底栏 + 根导航图 + 全屏导航路由。
- 统一 ViewModel 工厂。
- 加载中/错误重试页面。
- 所有页面之间跳转闭环。
- Debug APK 构建成功，单元测试全部通过。
- 真机（vivo V2323A）安装、启动、搜索、详情、路线、导航、抵达、历史持久化验证。
- 截图归档至 `docs/screenshots/`。

**构建产物**

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 热修复 · 地图拖动闪退（2026-11-28）

**现象**

宇宙地图单指拖动立即闪退；缩放手势本身正常，但缩放时手指轻微移动会触发同样的问题。

**根因**

- 拖动结束时最后一个 pointer-up 事件仍进入变换计算，Compose 在该帧返回 `Offset.Unspecified`（NaN）。
- NaN 质心使摄像机中心变为 NaN；`MapViewModel.clamp()` 对 NaN 的 `coerceIn` 不会恢复为有效值。
- Canvas 继续绘制时，行星的线性渐变起终点均为 NaN，底层 `android.graphics.LinearGradient` 抛出 `IllegalArgumentException`，进程退出。

**修复**

- 忽略所有无按压指针的事件；只处理仍按下的触点。
- 对 `pan / zoom / centroid / camera` 全面校验有限性；非有限值直接跳过该帧更新。
- `MapViewModel` 增加 NaN 回退摄像机，中心与缩放永远保持在有效范围。
- Canvas 在摄像机无效时安全退出；目的地中心与绘制半径增加有限性/正值保护。
- 保留单指点击与双指缩放，不改变原有交互。

**验证**

- 连续 4 次拖拽 + 3 次放大按钮 + 3 次放大后拖拽，进程 PID 保持不变，前台 Activity 正常。
- `AndroidRuntime` 崩溃日志为空。
- 10 个单元测试继续全部通过。

## 热修复 · 导航语音截断与起步卡顿（2026-11-28）

**现象**

- 进入导航后，语音只念出“开始导航”的“开”就被下一句打断。
- 导航画面刚开始的瞬间明显卡顿。

**根因**

- `NavigationViewModel` 在构造时立即播报欢迎词，而第一个导航节点在 250ms 后发生变化，又用 `QUEUE_FLUSH` 播报，导致刚开口的欢迎词被强制截断。
- TTS 引擎在导航页面第一帧尚未完成时同步初始化，占用了主线程。
- 导航进度每 250ms 离散更新一次，飞船位置呈现为跳跃式移动。

**修复**

- 欢迎词延迟 700ms，让导航页面先完成首帧渲染，再初始化 TTS。
- 开场后 7 秒内不播报普通转向提示；期间只更新指令 ID，不会打断欢迎词。
- 普通转向提示改用 `QUEUE_ADD` 排队；事件、用户主动操作和抵达仍使用 `QUEUE_FLUSH` 高优先级打断。
- 导航地图上的飞船与航线进度使用 300ms 浮动插值，消除 250ms 状态更新带来的跳跃感。
- 开场 TTS 初始化不再发生在页面转场的关键帧。

**验证**

- 导航入口连续运行 6 秒，`gfxinfo`：451 帧，Janky frames 14（3.10%），90th percentile 34ms。
- 多次重新进入导航，启动时的空白/无响应现象消失。
- 语音不会再在首句刚开始时被节点播报截断。
- 10 个单元测试继续全部通过。

## 后续可继续做的事

1. 为导航过程增加可视化的“动态重规划动画”与更严格的路径绕行。
2. 增加横屏平板布局和折叠屏适配。
3. 将 SharedPreferences 切换为 DataStore，支持数据导入/导出。
4. 增加 Compose UI 自动化测试与截图测试。
5. 用真实天文数据源替换 JSON，保留现有 UI 与引擎。
