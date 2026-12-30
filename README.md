# AntiCheatTest

一个面向反作弊测试服的轻量 Bukkit/Paper 基础工具插件（兼容 `1.8.8` ~ `26.3`）。

## Get Started

### 1. 前置依赖
- **必需**：[PacketEvents](https://github.com/retrooper/packetevents)
- **可选**：[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)（用于记分板占位符）

### 2. 安装
1. 前往 [Releases](https://github.com/jiuxian1337/AntiCheatTest/releases) 下载最新 `AntiCheatTest-*.jar`（或本地执行 `./gradlew build` 构建）。
2. 将 jar 放入服务端 `plugins/` 目录并重启服务端。
3. 首次启动会自动生成 `plugins/AntiCheatTest/config.yml`（支持 `zh_CN` / `en_US` 与热重载）。

### 3. 常用命令
- `/menu`（`/m`）：打开设置菜单（玩家个人开关 / 管理员服务器开关）
- `/enchant`（`/e`）：打开附魔箱子菜单
- `/fly`、`/damage`、`/hunger`、`/chestclear`：切换飞行、免伤、饱食度消耗、关箱清物
- `/spawn`、`/back`、`/clear`、`/give`、`/effect`、`/kill`、`/gms`、`/gmc`、`/gma`、`/gmsp`
- `/actreload`：重载配置
