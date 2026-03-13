# 连连看 - Link Up Game

一款使用 Java Swing 实现的经典连连看配对消除游戏。

## 游戏介绍

连连看是一种经典的配对消除游戏。玩家需要找到两个相同图案的方块，如果它们之间可以通过**不超过两个拐点**的路径连接，就可以消除这对方块。消除所有方块即可获胜。

## 功能特性

- **12种精美图案** - 使用不同颜色和形状（圆形、方形、三角形、菱形、星形、心形等）
- **智能路径算法** - 支持0/1/2拐点的路径连接检测
- **计分系统** - 基础配对得分 + 连击奖励
- **计时器** - 支持限时模式（默认5分钟）
- **提示功能** - 自动查找可消除的配对
- **洗牌功能** - 当无解时重新排列图案
- **关卡系统** - 随关卡增加图案种类

## 快速开始

### 环境要求

- Java 17+
- Gradle 8.x

### 运行游戏

```bash
# Windows
gradlew run

# Linux/Mac
./gradlew run
```

### 构建项目

```bash
# 编译
./gradlew build

# 运行测试
./gradlew test
```

## 游戏规则

1. 点击两个相同图案的方块
2. 如果它们可以通过不超过2个拐点的路径连接，则可以消除
3. 消除所有方块即可获胜

### 连接类型

| 类型 | 拐点数 | 说明 |
|------|--------|------|
| 直线连接 | 0 | 同一行或同一列，中间无障碍 |
| L型连接 | 1 | 通过一个拐点连接 |
| Z/U型连接 | 2 | 通过两个拐点连接（可绕边界） |

### 快捷键

| 快捷键 | 功能 |
|--------|------|
| Ctrl+N | 新游戏 |
| Ctrl+P | 暂停/继续 |
| Ctrl+H | 提示 |
| Ctrl+R | 重新洗牌 |

## 项目结构

```
src/main/java/cn/com/zhangaiyu/dagger/linkup/
├── LinkUpGame.java              # 主入口
├── model/                       # 数据模型
│   ├── GameBoard.java           # 游戏面板模型
│   ├── Cell.java                # 单元格
│   ├── Position.java            # 位置坐标
│   ├── Pattern.java             # 图案枚举
│   ├── Path.java                # 连接路径
│   └── GameState.java           # 游戏状态
├── algorithm/                   # 核心算法
│   ├── PathFinder.java          # 路径查找接口
│   ├── LinkAlgorithm.java       # 连线算法（核心）
│   └── BoardGenerator.java      # 面板生成器
├── controller/                  # 控制器
│   ├── GameController.java      # 主控制器
│   ├── TimerController.java     # 计时器
│   └── ScoreController.java     # 得分
├── view/                        # 视图
│   ├── GameFrame.java           # 主窗口
│   ├── BoardPanel.java          # 游戏面板
│   ├── CellRenderer.java        # 单元格渲染
│   ├── PathPainter.java         # 路径绘制
│   └── InfoPanel.java           # 信息面板
└── util/                        # 工具类
    ├── ImageLoader.java         # 图片加载
    └── GameConfig.java          # 配置

src/main/resources/
├── config.properties            # 配置文件
└── logback.xml                  # 日志配置
```

## 核心算法

### 连线算法 (LinkAlgorithm)

判断两个相同图案是否可以通过最多2个拐点的路径连接：

1. **直接连接（0拐点）**：同一直线，中间无障碍
2. **一个拐点（L型）**：通过一个拐点连接
3. **两个拐点（Z/U型）**：从起点沿某方向延伸到边界，再转向到终点

算法核心思路：
- 从起点向四个方向延伸，记录所有可达的拐点
- 从终点向四个方向延伸，记录所有可达的拐点
- 寻找两组拐点之间能否直接连接

### 面板生成 (BoardGenerator)

- 确保所有图案成对出现
- 随机打乱图案位置
- 支持重新洗牌（保留现有图案）
- 检测是否存在可消除配对

## 配置说明

编辑 `src/main/resources/config.properties` 修改游戏配置：

```properties
# 游戏面板设置
game.rows=8          # 行数
game.cols=10         # 列数
game.cellSize=50     # 单元格大小（像素）
game.maxTime=300     # 最大游戏时间（秒），0表示无限制
game.initialPatterns=8   # 初始图案种类数量
game.soundEnabled=true   # 音效开关
```

## 技术栈

- **GUI框架**：Java Swing
- **构建工具**：Gradle 8.14.3 (Kotlin DSL)
- **测试框架**：JUnit 5
- **日志框架**：SLF4J + Logback
- **Java版本**：17

## 开发说明

### 添加新图案

1. 在 `Pattern.java` 中添加新的枚举值
2. 在 `CellRenderer.java` 的 `drawPattern` 方法中添加绘制逻辑

### 扩展功能

- 图片支持：可通过 `ImageLoader` 加载自定义图片
- 关卡系统：修改 `GameController.setLevel()` 实现多关卡
- 音效：在 `GameConfig` 中启用音效并添加音效播放逻辑

## 许可证

MIT License

## 作者

Zhang AiYu