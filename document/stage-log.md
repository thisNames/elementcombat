# 项目阶段记录

> 记录本项目从启动到当前的关键阶段演进与当前状态。架构细节见 `architecture.md`，计算体系见 `mechanics.md`，配置清单见 `config_server.md` / `config_client.md`。

## 阶段演进

| # | 阶段 | 说明 | 提交 |
|---|---|---|---|
| 1 | 项目迁移 | 迁至 Minecraft Forge 1.20.1 | `c516316` |
| 2 | 架构重构 | 技术分层（NA）→ 业务领域（AN），各元素高内聚 | `ef13902` |
| 3 | 注册与解耦 | 模块自注册；element 不感知 trigger 触发方式 | `7d7fd1e` |
| 4 | 架构文档 | 记录 AN 架构与扩展方法 | `5a9e920` |
| 5 | 配置重构 | COMMON + CLIENT 分层，按业务领域分组；新增配置/计算文档 | `37e357b` |
| 6 | level 语义重构 | 元素攻击等级 amplifier（0 起）→ level（1 起） | `6516e92` |
| 7 | fire 模块优化 | 入口编排 + 伤害/影响解耦；新增基础伤害与击退配置 | `4b69153` |
| 8 | ice 模块优化 | element 内 NA 技术层拆分：combat 子包 + 事件按职责归位 + 数据/事件分离 | `0aa9165` |
| 9 | fire combat 子包归位 | 与 ice 对齐：FireCombatHelper / FireDamage 收敛到 combat/ 子包 | `0aa9165` |

---

## level 语义重构

**目标**：消除效果实例 `amplifier`（0 起）带来的歧义，统一为 1 起的 `level`。

**责任划分**：

- 触发器 `EffectTrigger`：唯一负责 `+1` 转换与 `clamp(1, maxLevel)` 封顶。
- 契约 / 元素 / 反应层：只认 `level`，纯计算，不读 `maxLevel`、不做封顶。
- 效果边界：写回元素标记时 `level - 1`（blaze / frozen / shocked）；读取已有标记时 `getAmplifier() + 1`（ReactionEngine）。

**涉及文件**：9 个 Java + 4 个文档。

---

## fire 模块优化

**目标**：火元素内部职责解耦——入口编排，伤害与影响分离。

**结构**：

- `FireElement`：入口 + 编排（算倍率 → 应用影响 → 计算伤害）。
- `combat/FireCombatHelper`：攻击影响（点燃 / 烈焰标记 / 击退）。
- `combat/FireDamage`：伤害计算（基础伤害 + 反应伤害）。

**新增配置**：

- `FIRE_CENTER_DAMAGE`：火元素基础伤害（不依赖反应）。
- `FIRE_KNOCKBACK_BASE`：击退基础强度（0 = 不击退）。
- `COMBAT_KNOCKBACK_BASE`：全局击退系数（`KnockbackHelper` 内部应用）。

**设计要点**：

- 攻击本质 = 伤害（查询）+ 影响（命令），两者解耦、互不依赖。
- 无效击退短路下沉到 `KnockbackHelper`，元素层不校验。
- 伤害分两层：基础伤害 + 反应伤害（反应引擎自动去重）。

---

## ice 模块优化

**目标**：冰元素内部 NA（技术层）拆分——combat 子包 + 事件按职责归位 + 数据类与事件类分离。

**结构**：

- `IceElement`：对外唯一入口 + 编排（倍率 → 影响 → 伤害）。
- `combat/`：`IceCombatHelper`（攻击影响）+ `IceDamage`（伤害计算），从根目录收敛。
- `effect/`：`FrozenEffect`（定义）+ `FrozenEffectEvents`（效果生命周期同步）。
- `capability/`：`FrozenCapability`（纯数据 + Provider）+ `FrozenCapabilityEvents`（attach 事件）。
- `client/`、`network/`：保持不变。

**设计要点**：

- AN 拆到 element，element 内 NA（技术层）；事件按职责归位到对应技术子包，不集中到 `event/` 包。
- 数据类不依赖事件类型：`attach` 逻辑从 `FrozenCapability` 迁至 `FrozenCapabilityEvents`。
- 删除集中式 `event/FrozenEvents.java`，职责拆分到 capability / effect 子包。

---

## fire combat 子包归位（最新阶段）

**目标**：与 ice 对齐，把已解耦的 fire 伤害/影响类物理归位到 `combat/` 子包。

**要点**：纯目录归位，无业务逻辑变更；依赖方向 `FireElement` → `combat/`。

## 当前状态

- 架构：业务领域（AN）。
- 配置：COMMON（服务端）+ CLIENT（客户端）。
- 等级契约：`level` 1 起，封顶集中在触发层。
- 编译：`compileJava` 通过，无错误（仅既有 `ResourceLocation` 弃用警告）。
