# ShieldSoundFix

![Java](https://img.shields.io/badge/Java-21-orange)
![Paper](https://img.shields.io/badge/Paper-1.21%2B-blue)
![Folia](https://img.shields.io/badge/Folia-supported-green)
![License](https://img.shields.io/badge/License-MIT-green)
[![bStats](https://img.shields.io/bstats/servers/36071)](https://bstats.org/plugin/bukkit/ShieldSoundFix/36071)
[![bStats Players](https://img.shields.io/bstats/players/36071)](https://bstats.org/plugin/bukkit/ShieldSoundFix/36071)

一个轻量的 Minecraft 服务端插件：**只在盾牌真正格挡成功时播放格挡音效**。

原版服务端在盾牌格挡时本就有音效，但部分服务端/插件环境下会出现"没打到盾牌也响""非 PVP 区域也响"的误报。本插件通过服务端权威判定修复了这些问题。

## 功能特性

- **真实格挡判定**：读取服务端 `DamageModifier.BLOCKING` 修正值，只有伤害确实被盾牌挡下时才播放音效
- **非 PVP 区域不误响**：使用 `EventPriority.MONITOR` + `ignoreCancelled = true`，被 WorldGuard 等保护插件取消的伤害不会触发音效
- **非 PVP 世界不误响**：玩家造成的伤害会额外校验 `World#getPVP()`，怪物与环境伤害不受限制
- **状态校验**：必须处于格挡状态，且主手或副手确实持有盾牌
- **无误判场景**：背面命中、穿透箭、荆棘反伤、无来源爆炸、伤害被插件清零等情况均不会播放音效
- **零依赖、零配置**：放入 `plugins/` 即可使用，不产生额外配置文件
- **Folia 支持**：已声明 `folia-supported: true`，不使用 Bukkit 全局调度器，可在 Folia 及其分支上运行

## 工作原理

监听 `EntityDamageEvent` 后依次校验：

1. 受伤实体必须是玩家，且 `isBlocking()` 为真、主手/副手持有 `SHIELD`
2. `event.getDamage(DamageModifier.BLOCKING) < 0` —— 这是 CraftBukkit 按真实格挡逻辑（朝向夹角、`bypassed_by`、穿透等级等）计算出的权威结果
3. 若伤害来源是玩家（含玩家射出的箭），要求 `World#getPVP()` 为 `true`
4. 监听器使用 `MONITOR` 优先级且忽略已取消事件，确保在所有保护插件处理完之后再判断

满足以上条件才调用 `World#playSound` 播放 `ITEM_SHIELD_BLOCK`。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper / Spigot 1.21+（`api-version: 1.21`）；Folia、Leaves、Leaf 等 Paper 分支同样适用 |
| Java | 21 |
| 构建工具 | Maven 3.9+ |

> 事件中的 `DamageSource`、`DamageModifier` API 需要 1.20.4+，推荐使用 Paper 1.21 及以上版本。

## 构建

```bash
mvn clean package
```

构建产物：`target/ShieldSoundFix-1.0.1.jar`。

版本号统一维护在 `pom.xml` 的 `<version>` 中，`plugin.yml` 里的 `${project.version}` 会在构建时自动替换。

## 安装

1. 将 `target/ShieldSoundFix-1.0.1.jar` 复制到服务端的 `plugins/` 目录
2. 确保没有残留的同名旧版本 jar
3. 重启服务端（或使用插件管理器热加载）

## 目录结构

```text
ShieldSoundFix/
├── .github/
│   ├── FUNDING.yml            # 赞助链接
│   └── workflows/
│       └── build.yml          # GitHub Actions 自动构建
├── src/
│   └── main/
│       ├── java/com/example/shieldsound/
│       │   ├── ShieldSoundListener.java   # 事件监听与格挡判定
│       │   └── ShieldSoundPlugin.java     # 插件入口
│       └── resources/
│           └── plugin.yml
├── .gitignore
├── CHANGELOG.md
├── LICENSE
├── pom.xml
└── README.md
```

## 匿名统计

插件通过 [bStats](https://bstats.org/plugin/bukkit/ShieldSoundFix/36071)（插件编号 36071）收集匿名运行数据，例如服务端版本、Java 版本、在线人数区间等，用于了解插件使用情况并改进功能。

- 不收集玩家名称、IP、聊天内容等任何个人数据
- 可在服务端 `plugins/bStats/config.yml` 中将 `enabled` 设为 `false` 关闭统计
- bStats 已重定位包名，不会与其他使用 bStats 的插件冲突

## 更新日志

见 [CHANGELOG.md](CHANGELOG.md)。

## 赞助

如果这个插件对你有帮助，欢迎通过 [爱发电](https://ifdian.net/a/Magic_Chris) 支持作者。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
