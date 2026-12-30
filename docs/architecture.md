# 架构说明

Drink Diary 使用单 Activity + Jetpack Compose 的轻量架构。

## 数据层

- `DrinkRecord`：饮品记录实体
- `DrinkDao`：Room 查询和增删改
- `DrinkDiaryDatabase`：本地 SQLite 数据库
- `DrinkRepository`：隔离数据访问
- `DrinkViewModel`：提供 Compose 可观察状态

## 界面层

- `DrinkDiaryApp`：Scaffold、页面切换和快速记录弹层
- `TodayScreen`：当日记录
- `CalendarScreen`：按月历史记录
- `StatsScreen`：趋势与占比统计
- `QuickRecordSheet`：手动记录与标签 OCR 智能填充

## OCR

标签识别使用 ML Kit Text Recognition Chinese，在设备端处理位图。解析器根据文本提取品牌、产品、甜度、冰量和容量；无法确认的字段由用户补充。
