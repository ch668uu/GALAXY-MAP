# GALAXY MAP 技术架构

## 1. 目标与边界

GALAXY MAP 是一个 **离线、单机、原生 Android** 的模拟星际导航应用。它借用高德地图/Apple Maps 的信息结构与交互，但把导航尺度放到宇宙，并以“未来数百年后的民用星际交通系统”为视觉与叙事基调。

明确不做的部分：

- 不接入真实地图或天文 API；
- 不需要账号、后端、数据库；
- 不实现真实星际物理；
- 不引入 OpenGL/Unity，地图与插画均由 Compose Canvas 绘制。

明确要保证的部分：

- 每个按钮有实际交互；
- 页面之间可正常跳转；
- 导航状态持续更新并驱动语音、指令、事件与 ETA；
- 随机事件真正改变模拟结果；
- 地图可拖动、缩放、点击；
- 所有业务代码按数据、领域、UI、导航分层，避免单文件巨型 Activity/ViewModel。

## 2. 总体分层

```text
Compose UI
  ├─ Screen（布局、Canvas、交互）
  └─ ViewModel（页面状态、事件分发）
        ├─ GalaxyRepository（只读星图目录）
        ├─ UserPreferencesRepository（本地用户数据）
        ├─ JourneyStore（跨页起终点/选中路线）
        └─ Domain 纯 Kotlin
              ├─ RoutePlanner
              ├─ NavigationEngine
              └─ SpeechAnnouncer（Android TTS 适配器）
```

- **单 Activity**：`MainActivity` 只负责 edge-to-edge 与 Compose 入口。
- **依赖容器**：`AppContainer` 手工装配仓库、旅程状态、TTS；`GalaxyApplication` 持有单例。
- **ViewModel 工厂**：`GalaxyViewModelFactory` 负责按页面创建 ViewModel，没有引入 Hilt 等额外框架。
- **状态**：全部 UI 状态使用不可变 `data class` + `StateFlow`；Compose 侧 `collectAsStateWithLifecycle`。
- **导航**：Navigation Compose 路由表集中在 `Routes.kt`。底部五栏仅在主页面显示，详情/导航/子页面为全屏。

## 3. 数据层

### 3.1 资产文件

位于 `app/src/main/assets/data/`：

| 文件 | 内容 |
|---|---|
| `destinations.json` | 38 个目的地：坐标、类型、环境、危险等级、设施、颜色、视觉风格 |
| `regions.json` | 8 个星域/危险/未知区域，用于地图图层 |
| `star_lanes.json` | 9 条动态星际航道 |
| `route_profiles.json` | 5 种路线模板（距离/速度/能耗/风险系数） |
| `events.json` | 22 个宇宙事件定义，含视觉特效、速度因子、延误、绕行距离 |
| `services.json` | 10 个服务区 |
| `radio.json` | 6 段星际交通广播 |
| `weather.json` | 6 份星际天气 |

`GalaxyRepository` 在 IO 线程一次加载并解析全部 JSON，校验 ID 唯一性、航道引用完整性、服务区引用完整性。加载状态为 `Loading / Ready / Error`，根 Composable 根据状态展示启动/错误页。

### 3.2 本地用户数据

`UserPreferencesRepository` 把完整 `UserData` 序列化为 JSON 存入 `SharedPreferences`：

- 收藏目的地 ID；
- 最多 50 条导航历史；
- 最多 10 条最近搜索；
- 累计航程、导航次数；
- 设置（语音、自动绕行、危险图层、标注、事件频率、语速、时间倍率）。

写入通过 `MutableStateFlow.update` + 同步内存状态 + 异步 `apply()` 持久化。读取失败时降级为默认值，不会阻止启动。

## 4. 地图设计

### 4.1 虚拟坐标与摄像机

- 世界范围约 `4000 × 4000` 虚拟单位。
- `MapCamera(center: Offset, zoom: Float)`。
- 屏幕坐标公式：`(world - center) * zoom + viewportCenter`。
- 缩放范围 `0.18f – 3.4f`；当前缩放决定显示层级。

### 4.2 地图层级

`Destination.tier` 与缩放阈值：

| zoom | 可见层级 |
|---|---|
| < 0.24 | 超星系团 |
| < 0.44 | + 星系 |
| < 0.78 | + 星云/危险区/太阳系 |
| < 1.22 | + 恒星 |
| < 1.75 | + 行星/卫星 |
| ≥ 1.75 | + 空间站/遗迹/贸易点 |

标签阈值独立设置，低缩放时仍然优先显示重要目的地。

### 4.3 Canvas 绘制顺序

1. 深空径向背景；
2. 两层屏幕视差星场（不同速度、亮度、大小）；
3. 银河带与尘埃；
4. 世界坐标网格；
5. 星域区域（安全/航道/未知/危险/虚空）；
6. 星际航道（贝塞尔曲线 + 移动飞船粒子）；
7. 星云光晕；
8. 目的地对象（星系旋臂、恒星耀斑、行星、轨道环、戴森球、遗迹、黑洞等）；
9. 地名标注；
10. 当前位置脉冲标记；
11. 选中角标与暗角。

### 4.4 手势

`pointerInput + awaitEachGesture` 手动处理：

- 单指移动超过 touch slop：平移；
- 双指：以质心为锚点缩放，同时保留平移；
- 未超过 slop 且单指：执行目的地命中测试（半径 27dp）；
- 点击空白：取消选择。

摄像机动画由 `MapViewModel` 自行以约 16ms 帧步进完成 620ms 三次缓出，避免依赖 Compose Animatable 与 ViewModel 生命周期冲突。

## 5. 路线领域模型

### 5.1 数据

- `RouteOption`：路线模板、起点/终点、航程、时间、能耗、风险、沿途节点、异常、颜色、96 个采样点。
- `RouteWaypoint`：出发/巡航/转向/跃迁/警告/抵达节点，含进度、说明与操作。
- `RoutePlanner`：根据目的地距离、坐标几何与 5 个 `RouteProfileSeed` 生成路线。

### 5.2 路线差异

- 距离 = 基础航程 × 模板距离系数；
- 时间 = 航程 ÷ 模板速度（并设最短 8 分钟）；
- 能量 = 航程 × 每光年能耗，最低 24 UE；
- 风险 = 目的地危险等级 + 模板风险增量，截断到 0–5；
- 路径为三次贝塞尔曲线（每条约 96 个采样点），不同模板拥有不同弯曲方向；
- 沿线候选节点根据投影位置与垂直距离选择，优先安全/观光/实用节点；
- 每份路线固定包含出发、至少一个中途点、异常警告与抵达节点。

## 6. 实时导航引擎

`NavigationEngine` 是纯 Kotlin 类，完全可单测。它负责：

- 推进 `progress`（`0..1`）；
- 计算实时航速、剩余航程、剩余时间、ETA；
- 生成当前“下一导航节点”；
- 按设置的事件频率随机触发事件；
- 事件持续减速、倒计时、自动处理；
- 用户选择绕行/等待/继续后，修改额外航程、延误、风险、进度或暂停状态；
- 到达判定与导航日志。

导航一次真实体验时长约 100–190 秒（由 `RouteOption.durationMinutes` 压缩映射），即使航程跨越数百万光年也能完整走完导航流程。UI 明确标注“时间压缩”。

### 事件状态机

```text
航行中
  └─ 触发事件 → 速度 × event.speedFactor
        ├─ 绕行：progress 回退、extraLy↑、delay↑、risk↓
        ├─ 等待：状态 WAITING、倒计时 5–7s、delay↑、risk↓
        ├─ 继续：delay↑、risk↑
        ├─ 超时：自动按“继续”处理
        └─ 自动绕行：severity=5 且开启自动绕行时，4 秒后自动执行
```

事件都是数据驱动的，UI 根据 `visualEffect` 绘制风暴、伽马射线、黑洞、陨石、交通、搞笑彩带等全屏特效。

## 7. 语音

`SpeechAnnouncer` 包装 Android `TextToSpeech`：

- 使用 `Locale.SIMPLIFIED_CHINESE`；
- 若引擎尚未初始化，暂存最后一条待播报文本，初始化后播放；
- 语音关闭时不初始化/不播报；
- 导航入口播报全程、每次导航节点变化播报、事件播报、用户操作反馈、抵达播报；
- 失败静默降级。

## 8. 页面与导航

| 路由 | 页面 | 底栏 |
|---|---|---|
| `map` | 宇宙地图 | 显示 |
| `search` | 搜索/分类/热门 | 显示 |
| `route` | 起终点 + 五条路线 | 显示 |
| `services` | 服务区/天气/广播 | 显示 |
| `profile` | 我的 | 显示 |
| `destination/{id}` | 目的地详情 | 隐藏 |
| `navigation` | 全屏实时导航 | 隐藏 |
| `favorites/history/recent-searches` | 足迹 | 隐藏 |
| `radio/weather/stats/settings/ship` | 辅助功能 | 隐藏 |

根 `Scaffold` 仅为主路由提供底栏与内容底部内边距；详情与导航页自行处理系统栏。

## 9. 性能策略

- 地图每帧最多绘制约 500 个屏幕星点和 38 个目的地；绘制不做网络/IO。
- 目的地标签仅在缩放达到阈值时绘制，减少 nativeCanvas 文本调用。
- 所有列表使用 `LazyColumn`；详情素材是 Canvas 矢量插画，无大图解码。
- TTS 只在指令/事件变化时调用，Ticker 每 250ms 更新轻量状态。
- 没有 OpenGL、第三方图像处理或网络库。

## 10. 可扩展点

- 在 `assets/data` 增加目的地/事件/服务区即可扩充内容，无需改代码。
- 新增路线类型：加一条 `route_profiles.json` 记录（UI 会自动显示）。
- 新增目的地视觉风格：在 `DestinationArtwork` 与 `GalaxyMapCanvas` 中增加分支。
- 路线生成算法和导航引擎均不依赖 Android，可直接单测或被其它客户端复用。
- 若未来接入真实天文数据，只需替换 `GalaxyRepository` 的数据源，UI 与导航引擎无需重写。
