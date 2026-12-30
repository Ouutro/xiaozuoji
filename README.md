# 小酌记

一个本地优先的 Android 喝酒记录 App：记下今天喝了什么、喝了多少、多少度，自动换算成**纯酒精克数**，帮你看看自己一周喝了多少。

在开源项目 [Drink Diary](https://github.com/Mizuiro-dev/Drink-dairy)（MIT）基础上改成中国式喝酒记录。

## 功能

- **记一杯**：选酒类（白酒 / 啤酒 / 红酒 / 黄酒 / 洋酒 / 清酒 / 其他 / 无酒精）→ 选容量 → 调酒精度，实时显示纯酒精克数
- **中国式容量**：白酒「两 / 斤」、啤酒「瓶(500ml) / 罐(330ml) / 杯」、红酒「杯(150ml) / 半瓶 / 瓶」、黄酒「两 / 斤」、洋酒「单份 / 双份」、清酒「合(180ml)」
- **今日页**：今日纯酒精克数、杯数、种类，以及当天记录列表
- **日历页**：按月回看，橙点=当天喝了酒，蓝点=无酒精
- **统计页**：最近 7 天每日纯酒精柱状图、酒类分布、常喝的牌子排行
- **本地存储**：Room / SQLite，数据只存在手机上，不需要账号和网络

纯酒精换算：`克 = 毫升 × 酒精度(%) × 0.8`（酒精密度 0.8 g/ml）。
参考线：成年男性每日 ≤25 g、女性 ≤15 g（中国居民膳食指南）。

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- Room / SQLite
- minSdk 26 / targetSdk 35
- JDK 17

## 构建

在 GitHub 上自动构建（见 `.github/workflows/android.yml`）：

- 每次 push 到 `main`：自动 `./gradlew :app:assembleDebug`
- 产物：Actions 里的 artifact `xiaozuoji-debug-apk`，并自动发布到 Releases

本地构建：

```bash
./gradlew :app:assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## 目录

```
app/src/main/java/com/example/drinkdiary/
├── data/        # DrinkRecord(含酒精度/纯酒精克数)、Room DAO、数据库、Repository
└── ui/
    ├── components/QuickRecordSheet.kt   # 记一杯面板
    ├── screens/TodayScreen.kt           # 今日
    ├── screens/CalendarScreen.kt        # 日历
    ├── screens/StatsScreen.kt           # 统计
    └── theme/                           # 配色
```

## 许可

MIT（继承自原项目）
