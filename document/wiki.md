# Element Combat 快速上手（Wiki）

> 给开发者的「传承」文档：用最短时间了解项目全貌、架构、规范，知道该读哪些文档、怎么快速上（接）手（适用于新、老开发者）。

---

## 一、项目是什么

一个 Minecraft Forge 1.20.1 模组，提供「元素」攻击玩法：

- 元素攻击可扩展，目前已实现三种：**火**（点燃 + 击退）、**冰**（冰封 + 减速 + 灭火）、**雷**（闪电链 AOE + 感电定身）。
- 元素两两组合触发**元素反应**：融化（冰+火）、超导（冰+电）、超载（火+电）。
- 触发方式独立于元素，可随时扩展：持有效果、手持物品、附魔、匠魂3（联动）、冰火传说（联动）、暮色森林（联动）、被遗忘的双截棍（联动）、斯达巴的武器：冰火传说（联动）、斯达巴的武器：暮色森林（联动）。

## 二、技术栈

| 项 | 值 |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.10 |
| Java | 17（工具链强制） |
| Mappings | Parchment `2023.09.03-1.20.1` |
| 构建 | Gradle（ForgeGradle） |
| `mod_id` | `elementcombat` |
| 根包名 | `com.animator70.elementcombat` |

## 三、架构与理念

**一句话：AN 拆到 element，element 内 NA（技术层）。**

顶层按业务领域（AN）拆：

- `element/`：各元素高内聚（fire / ice / lightning）
- `reaction/`：元素反应（跨元素共享）
- `trigger/`：触发方式（决定「什么条件触发元素」）
- `api/`：契约 + 公共工具（无反向依赖）
- `config/`、`network/`、`ElementCombat`（组装层，唯一知道所有模块）

element 内部按技术层（NA）拆（按需）：`combat/`、`effect/`、`capability/`、`client/`、`network/`。

核心原则：

1. **接口 + 注册表（依赖倒置）**：外部通过 `IElement` + `ElementRegistry` 访问元素，不直接 import 具体元素类。
2. **事件按职责归位**：事件不是业务域，按技术职责归到对应子包，不集中到 `event/` 包。
3. **数据 / 事件分离**：数据类（Capability）只承载数据 + Provider，不依赖事件类型。
4. **模块自注册 + 常量解耦**：`XxxInit.register(bus)` 自行挂载，`MODID` 集中到 `ElementCombatConstants`。
5. **单向无环依赖**：`trigger → api → element`；`element → reaction`；不反向。

> 完整架构图、目录结构、依赖方向、设计决策、扩展方法见 `architecture.md`。

## 四、项目阶段

- 按 `stage-log.md` 的演进阶段。

## 五、文档地图

| 文档 | 作用 | 何时读 |
|---|---|---|
| `wiki.md`（本文） | 项目全貌 + 接手指南 | 第一步 |
| `todo.md` | 项目开发待办事项 | 用于简单记录一些完成、未完成事项 |
| `architecture.md` | 架构、目录结构、依赖方向、设计决策、扩展方法 | 了解架构 / 新增元素 / 新增触发方式 |
| `mechanics.md` | 伤害、倍率、反应公式、闪电链成长 | 改数值 / 查计算规则 |
| `config_server.md` | 服务端配置（COMMON）全清单 | 改数值配置 |
| `config_client.md` | 客户端配置（CLIENT）全清单 | 改视觉配置 |
| `stage-log.md` | 阶段演进历史 + 当前状态 | 了解项目进展 / 某决策的来龙去脉 |
| `refactoring_framework_test.md` | 重构后行为一致性测试清单 | 重构后进游戏验证 |
| `technical_issues.md` | 开发技术层面问题讨论（如架构「洁癖」） | 遇到架构取舍争议时 |
| `potion_api.md` | 药水注册说明 | 本项目使用到的药水相关 API |
| `codeing_format.md` | 代码格式化方案 | 本项目中代码格式、书写基本规范 |
| `changelog.md` | 版本更新日志 | 版本发布版本更新记录 |
| `dependencies.md` | 依赖（可选联动）管理说明 | 新增 / 升级联动模组 |
| `tic3.md` | 【联动】匠魂3（[Tinkers Construct 3](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct)）元素能力 | 匠魂3 联动 API 调研结论 + 实现方案 |
| `iaf.md` | 【联动】冰火传说（[Ice and Fire: Dragons](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-dragons)） 拦截默认特效 | 冰火传说联动 mixin 拦截调研 + 实现方案 + 兼容性说明 |
| `fn.md` | 【联动】被遗忘的双截棍（[Forgotten Nunchakus](https://www.curseforge.com/minecraft/mc-mods/forgotten-nunchakus)） 拦截默认特效 | 双截棍联动 mixin 拦截调研 + 实现方案 + 兼容性说明 |
| `swiaf.md` | 【联动】斯巴达的武器：冰火传说（[SWIAF](https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry-ice-and-fire)）拦截默认特效 | 武器联动 mixin 拦截调研 + 实现方案 |
| `ttf.md` | 【联动】暮色森林（[The Twilight Forest](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest)）| 纯数据包联动实现方案 |
| `swttf.md` | 【联动】斯达巴的武器：暮色森林（[SWTTF](https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry-twilight-forest)）| 纯数据包联动实现方案 |
| `datapacks.md` | 数据包配置 | 本项目数据包配置格式说明 |

## 六、开发规范与代码风格

### 构建命令

| 命令 | 作用 |
|---|---|
| `gradlew.bat compileJava` | 编译（快速验证） |
| `gradlew.bat runClient` | 运行客户端 |
| `gradlew.bat runServer` | 运行服务端 |
| `gradlew.bat build` | 完整构建 + reobfJar 打包 |

### 包结构约定

- 每个元素模块的约定结构：`XxxElement`（门面，实现 `IElement`）+ `XxxInit`（注册）+ `combat/XxxCombatHelper`（攻击影响）+ `combat/XxxDamage`（伤害计算）+ `effect/`（状态效果）+ 其它技术子包（capability / client / network，按需）。
- 新增元素：见 `architecture.md` 第五节；新增触发方式：见第六节。

### 代码风格

- 工具类：`final class` + 私有构造器 + `public static` 方法。
- 注释：中文 JavaDoc，说明「为什么」而不只是「是什么」。
- 事件订阅：`@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)`；客户端专属加 `value = Dist.CLIENT`。
- 注册：`DeferredRegister` + `RegistryObject`，集中在 `XxxInit`。
- 常量：全局常量集中到 `ElementCombatConstants`。
- 私有辅助方法 = 内聚，不强行拆分（判断标准见 `technical_issues.md`）。

### 工作流约定
- **开发决策**：必须先确定实际方案，才能进行着手开发。
- **改代码必同步文档**：架构 / 阶段 / 配置 / 数值任一变动，都要同步对应文档，保证代码与文档一致。
- **阶段留痕**：每完成一个阶段或模块的改动，在 `stage-log.md` 记一条阶段并更新「当前状态」。
    * 阶段、架构文档：项目结构稳定后再更新（例如：调整了架构；新增、删除类；本次更新是否“重要”等）
    * 配置文档：实时更新

- **最后：重构前验证**：纯搬移类重构，用 `refactoring_framework_test.md` 清单核对行为一致性。

## 七、如何快速上手

1. 读本文档（全貌）。
2. 读 `architecture.md`（架构）+ `stage-log.md`（当前阶段）。
3. 定位代码：源码在 `src/main/java/com/animator70/elementcombat/`，资源（mods.toml / lang / sounds / 贴图）在 `src/main/resources/`；从入口 `ElementCombat.java` 出发，沿调用链读一个元素（如 ice）的完整流程：`trigger → ElementRegistry → IElement.onHit → element 内部（combat / effect）`。
4. 编译验证：`gradlew.bat compileJava`。
5. 运行验证：`gradlew.bat runClient`，按 `refactoring_framework_test.md` 的测试清单实测。
6. 改数值前先查 `mechanics.md` + `config_server.md` / `config_client.md`。
