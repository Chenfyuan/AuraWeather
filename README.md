# 晴澜天气 (AuraWeather)

一款遵循 **Material Design 3 (Material You)** 设计语言构建的现代 Android 天气预报应用，采用 **Kotlin + Jetpack Compose** 开发，结合随天气与昼夜动态演变的色彩系统、Canvas 大气粒子动效以及高精度多维气象仪表盘。

---

## 核心特性

- **动态 Material Design 3 主题与大气画布**
  - 根据实时天气代码（晴、多云、阴、雾、雨、雪、雷暴）及昼夜状态自动平滑过渡专属 Material 3 `ColorScheme`。
  - 顶部沉浸式 Hero 区域通过 Jetpack Compose `Canvas` 绘制动态日晕、星月微光、漂浮云层、雨滴与雪花动画。
  - 支持在设置中切换 **跟随系统 / 浅色 / 深色** 模式，以及开启或关闭动态天气取色（关闭时在 Android 12+ 设备上优先使用系统莫奈取色）。
- **多维度气象数据可视化**
  - **24 小时逐时预报**：横向滑动卡片搭配平滑贝塞尔曲线，点击任意时段可高亮查看当小时天气详情与降水概率。
  - **10 日趋势预报**：结合全局温差对比的渐变胶囊条，直观展现未来 10 天的冷暖走势与降水风险。
  - **空气质量监测 (AQI)**：半圆弧动态仪表盘与颜色语义分级，展示 US AQI 及 PM2.5、PM10、O₃、NO₂ 浓度明细。
  - **环境指标与生活建议**：涵盖紫外线指数（UV）、相对湿度与云量、风速与动态风向罗盘、海平面气压、日出日落太阳轨迹弧线，以及自动生成的穿衣、雨具、运动、防晒建议。
- **多城市管理与实时定位**
  - 支持主屏左右滑动切换已关注城市，内置下拉刷新与本地离线缓存，断网时自动回退显示上次缓存并提示重试。
  - 城市管理页支持全球城市实时搜索（防抖防重复请求，支持中英文地名）及热门城市一键添加。
  - 支持通过 Android `FusedLocationProviderClient` 与 `Geocoder` 一键获取当前位置实时天气（按需请求前台定位权限，无后台定位采集）。
- **个性化单位设置**
  - 支持摄氏度（°C）/ 华氏度（°F）、风速单位（km/h、m/s、mph）实时无损换算。

---

## 技术栈与架构

本项目采用 **MVVM + Repository** 分层架构与单向数据流设计：

| 类别 | 技术选型 |
| :--- | :--- |
| **UI 框架** | Jetpack Compose + Material Design 3 (`androidx.compose.material3`) |
| **状态与并发** | `ViewModel` + `StateFlow` + Kotlin Coroutines & Flow |
| **页面导航** | Jetpack Navigation Compose |
| **网络请求** | Retrofit + OkHttp + Moshi (`ksp` 代码生成) |
| **本地缓存** | Room Database (`SavedCityEntity` / `WeatherCacheEntity`) |
| **偏好存储** | Jetpack DataStore (Preferences) |
| **位置服务** | Google Play Services Location + Android `Geocoder` |
| **字体排印** | 本地打包 Google Fonts（`Outfit` + `Plus Jakarta Sans`） |

### 数据来源说明

应用使用免费且无需 API Key 的 **[Open-Meteo](https://open-meteo.com/)** 开放气象平台：
- **Weather Forecast API** (`api.open-meteo.com/v1/forecast`)：实时天气、24 小时逐时预报、10 日趋势及日出日落数据
- **Air Quality API** (`air-quality-api.open-meteo.com/v1/air-quality`)：US/EU AQI 及主要大气污染物浓度
- **Geocoding API** (`geocoding-api.open-meteo.com/v1/search`)：全球城市中英文检索与坐标解析

---

## 目录结构概览

```text
app/src/main/java/com/example/
├── AuraWeatherApp.kt                 # Application 入口与依赖容器
├── MainActivity.kt                   # Edge-to-Edge、权限请求与导航宿主
├── data/
│   ├── local/WeatherDatabase.kt      # Room 实体、DAO 与数据库定义
│   ├── location/LocationTracker.kt   # 前台位置获取与逆地理编码封装
│   ├── model/WeatherModels.kt        # 领域模型、WMO 天气码映射与格式化工具
│   ├── preferences/                  # DataStore 单位与主题偏好持久化
│   ├── remote/OpenMeteoService.kt    # Retrofit 接口与 Moshi DTO
│   └── repository/WeatherRepository.kt # 缓存优先与并发气象数据聚合仓库
└── ui/
    ├── WeatherViewModel.kt           # 全局 UI 状态管理与业务逻辑
    ├── components/
    │   ├── WeatherAtmosphereCanvas.kt # 动态气象背景画布与天气徽章图标
    │   ├── WeatherCharts.kt          # 24 小时温度曲线、10 日预报、AQI 仪表盘
    │   └── WeatherMetricsGrid.kt     # 指标网格、太阳轨迹弧线与生活建议
    ├── screens/
    │   ├── WeatherHomeScreen.kt      # 主天气页（自适应单双栏与多城滑动）
    │   ├── CityManageScreen.kt       # 城市搜索与多城市管理页
    │   └── SettingsSheet.kt          # 单位与主题设置底部弹窗
    └── theme/
        ├── Color.kt                  # 随天气与昼夜动态变化的 M3 色板
        ├── Type.kt                   # 自定义字体排印规范
        └── Theme.kt                  # 动态颜色过渡主题封装
```

---

## 构建与运行

### 环境要求
- Android Studio Hedgehog / Ladybug 或更高版本
- JDK 11+
- Android SDK (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`)

### 本地编译与测试
```bash
# 编译 Debug APK
./gradlew assembleDebug

# 运行本地单元测试与 Robolectric 测试
./gradlew testDebugUnitTest
```

### 权限声明
应用仅声明必要的最小权限（符合 Google Play 隐私与权限最小化规范）：
- `INTERNET` / `ACCESS_NETWORK_STATE`：获取在线天气与城市搜索数据
- `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION`：仅在用户主动触发定位时获取当前所在城市

---

## 致谢

- 气象与空气质量数据由 [Open-Meteo](https://open-meteo.com/) 提供支持。
