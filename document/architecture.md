# Element Combat 架构说明

> 本文档记录本模组从「技术分层（NA）」重构为「业务领域（AN）」后的最终架构，以及后续扩展（新增元素、新增触发方式）的方法。

> 文档里写到的基本上都已经完成。

---

## 一、架构理念：NA → AN

原项目采用 **技术分层（NA）** 结构：根目录下按技术类型分目录（`network/`、`client/`、`api/`、`effect/`、`event/`…），每个技术目录里堆积多个业务模块。这种结构适合快速实现，但模块散落在不同技术目录里，扩展与维护不便。

重构目标为 **业务领域（AN）** 结构：每个业务领域独立成目录，领域内包含该领域所需的全部技术子目录（`client/`、`effect/`、`network/`…），实现 **高内聚**。核心原则：

1. **各元素目录模块独立**：每个元素只存放自己依赖的功能，对外只暴露一个入口。
2. **外部统一收敛**：外部通过契约 + 注册表访问各模块，不直接耦合具体实现。
3. **公共工具方法提取**：跨模块复用的工具收敛到 `api` 层。

---

## 二、最终目录结构（架构图）

```
src/main/java/com/animator70/elementcombat/
│
├─ ElementCombat.java                     组装层（唯一知道所有模块的地方）
├─ ElementCombatConstants.java            模组全局常量（MODID 等，供各模块共享，避免反向依赖主类）
├─ ModCreativeTab.java                    创造物品栏（模组级基础设施 + 物品展示贡献注册中心）
│
├─ network/                               网络基础设施（全局单例）
│  └─ ModNetwork.java                     通道注册 + 发送原语
│
├─ api/                                   公共层（无反向依赖）
│  ├─ element/
│  │  ├─ IElement.java                    元素契约（唯一对外接口）
│  │  ├─ ElementType.java                 元素类型枚举（FIRE / ICE / LIGHTNING）
│  │  ├─ ElementRegistry.java             元素注册表（外部统一收敛点）
│  │  └─ ElementStatusHelper.java         元素状态查询（契约查询 statusEffect / hasStatus）
│  └─ combat/
│     ├─ AttackMultipliers.java           等级倍率换算（每级 +25%）
│     ├─ KnockbackHelper.java             击退工具
│     └─ EntityTransformHelper.java       实体转换（苦力怕→闪电苦力怕等）
│
├─ config/                                配置领域
│  ├─ ElementCombatConfig.java            服务端（COMMON）配置
│  └─ ElementCombatClientConfig.java      客户端（CLIENT）配置
│
├─ reaction/                              元素反应领域（跨元素共享）
│  ├─ ReactionInit.java                   注册编排（收敛 effect / sound）
│  ├─ engine/ReactionEngine.java          反应引擎（判定 + 伤害计算 + 打标记，通用一份）
│  ├─ trigger/ReactionTrigger.java        对外唯一入口（硬编码「施加元素 → 反应」映射）
│  ├─ reactions/                          反应模块（自包含配对 + 标记 + 特效）
│  │  ├─ melt/MeltReaction.java           融化（冰 + 火）
│  │  ├─ superconduct/SuperconductReaction.java  超导（冰 + 电）
│  │  └─ overload/OverloadReaction.java   超载（火 + 电）
│  ├─ effect/                             反应标记注册 + 定义
│  │  ├─ ReactionEffects.java             标记注册（melt / superconduct / overload）
│  │  ├─ MeltEffect.java                  融化标记
│  │  ├─ SuperconductEffect.java          超导标记
│  │  └─ OverloadEffect.java              超载标记
│  └─ sound/ReactionSounds.java           反应音效注册（superconduct）
│
├─ element/                               元素领域（各元素高内聚）
│  ├─ fire/
│  │  ├─ FireElement.java                 implements IElement（入口 + 编排）
│  │  ├─ FireInit.java                    注册编排（收敛 effects）
│  │  ├─ combat/
│  │  │  ├─ FireCombatHelper.java         攻击影响（点燃 / 标记 / 击退）
│  │  │  └─ FireDamage.java               伤害计算（基础 + 反应）
│  │  └─ effect/
│  │     ├─ FireEffects.java              效果注册（blaze）
│  │     └─ BlazeEffect.java              烈焰状态（点燃语义标记）
│  │
│  ├─ ice/
│  │  ├─ IceElement.java                  implements IElement（对外唯一入口 + 编排）
│  │  ├─ IceInit.java                     注册编排（收敛 effects）
│  │  ├─ combat/
│  │  │  ├─ IceCombatHelper.java          攻击影响（冰封标记 / 缓慢 / 挖掘疲劳 / 灭火）
│  │  │  └─ IceDamage.java                伤害计算（基础 + 反应）
│  │  ├─ effect/
│  │  │  ├─ IceEffects.java               效果注册（frozen）
│  │  │  ├─ FrozenEffect.java             冰封状态（语义标记）
│  │  │  └─ FrozenEffectEvents.java       冰封效果生命周期同步
│  │  ├─ capability/
│  │  │  ├─ FrozenCapability.java         冰冻状态 Capability（纯数据 + Provider）
│  │  │  └─ FrozenCapabilityEvents.java   Capability 附加事件
│  │  ├─ network/SetFrozenPacket.java     冰冻状态同步包
│  │  └─ client/FrozenRenderHandler.java  冰块渲染（纯视觉）
│  │
│  └─ lightning/
│     ├─ LightningElement.java            implements IElement（对外唯一入口 + 编排）
│     ├─ LightningInit.java               注册编排（收敛 effects / sounds）
│     ├─ combat/
│     │  ├─ LightningDamage.java          伤害计算（中心基础 + 反应）
│     │  ├─ LightningCombatHelper.java    攻击特效（感电 / 转换 / 闪电链 / 雷声 / 网络）
│     │  ├─ LightningCooldown.java        闪电链冷却状态管理
│     │  └─ LightningCooldownEvents.java  冷却清理事件
│     ├─ chain/ChainLightningHelper.java  闪电链目标选择（纯算法）
│     ├─ effect/
│     │  ├─ LightningEffects.java         效果注册（shocked）
│     │  └─ ShockedEffect.java            感电状态（每 tick 定身）
│     ├─ sound/LightningSounds.java       音效注册（lightning_strike）
│     ├─ network/ChainLightningPacket.java 闪电链同步包
│     └─ client/
│        ├─ LightningChainParticle.java   闪电链粒子（瞬时）
│        ├─ SpreadLightningParticle.java  闪电链粒子（蔓延成型）
│        └─ ClientLightningRenderer.java  粒子绘制代理
│
└─ trigger/                               触发领域（决定「什么条件下触发元素」）
   ├─ ITrigger.java                       触发器契约
   ├─ TriggerRegistry.java                触发器注册表
   ├─ TriggerDispatcher.java              攻击事件（LivingHurtEvent）分发
   ├─ TriggerInit.java                    注册编排（收敛各触发方式 init）
   ├─ effecttrigger/                      效果触发（业务，AN）
   │  ├─ EffectTrigger.java               入口（implements ITrigger，持有「效果 → 元素」映射）
   │  ├─ EffectTriggerInit.java           注册编排（效果 + 药水 + 对象注册）
   │  ├─ effect/                          （技术子包：效果定义 + 注册）
   │  │  ├─ TriggerEffects.java           注册触发效果（fire_attack 等资格标记）
   │  │  ├─ FireAttackEffect.java         火元素触发效果
   │  │  ├─ IceAttackEffect.java          冰元素触发效果
   │  │  └─ LightningAttackEffect.java    雷元素触发效果
   │  └─ potion/                          （技术子包：元素药水定义 + 酿造配方）
   │     ├─ TriggerPotions.java           药水注册（9 个 Potion：3 元素 × base/long/strong）
   │     └─ TriggerPotionBrewing.java     酿造配方注册（表驱动）
   └─ itemtrigger/                        物品触发（业务，AN）
      ├─ ItemTrigger.java                 入口（预留空实现）
      └─ ItemTriggerInit.java             注册编排（预留）
```

---

## 三、依赖方向（核心约束）

依赖严格**单向、无环**：

```
┌───────────────────────────────────────────────────────────────┐
│                    ElementCombat（组装层）                     │
│    注册配置 / 触发各领域 Init / 注册元素 / 注册触发器 / 注册网络    │
└───────────────────────────┬───────────────────────────────────┘
                            │ 组装（唯一知道所有模块）
        ┌───────────────────┼────────────────────┐
        ▼                   ▼                    ▼
   ┌─────────┐        ┌──────────┐  调用反应  ┌──────────┐
   │ trigger │        │ element  ├──────────► │ reaction │
   └────┬────┘        └────┬─────┘            └────┬─────┘
        │                  │                       │
        │ 通过 ElementRegistry │  实现 IElement 契约      │
        └──────────►┌───────┴────────────────────┐│
                    │   api（契约 + 公共工具）       │◄┘
                    └───────────┬─────────────────┘
                                │
                         ┌──────┴──────┐
                         │   config    │
                         └─────────────┘
```

| 层 | 职责 | 依赖方向 |
|---|---|---|
| `config` | 全局配置 | 被所有层引用，不依赖任何业务层 |
| `api` | 契约 + 公共工具 | 被 `element` / `trigger` / `reaction` 引用，**不反向依赖它们** |
| `element` | 各元素实现 | 依赖 `api`、`config`、`reaction` |
| `reaction` | 反应引擎 + 反应标记 | 依赖 `api`、`config`（通过契约查询元素状态） |
| `trigger` | 触发方式（持有「触发内容 → 元素」映射） | 依赖 `api`（通过 `ElementRegistry` 触发元素）；`element` 不反向依赖 `trigger` |
| `ElementCombat` | 组装层 | 唯一知道所有模块的地方 |

---

## 四、关键设计决策

### 1. 接口 + 注册表（依赖倒置原则）

- `api` 只定义契约 `IElement` + `ElementRegistry`；
- 各元素实现 `IElement` 并注册进 `ElementRegistry`；
- `trigger` 通过 `ElementRegistry` 访问元素，**不直接 import 任何具体元素类**。
- 这实现了「外部统一收敛」且「API 无反向依赖」。

> 此「接口 + 注册表」范式的设计模式解读（策略模式）见 `document/technical_issues.md` 第十九章。

### 2. 元素状态归各元素 + 契约查询（避免循环依赖）

- `frozen` / `blaze` / `shocked` 三个「元素状态效果」是各元素攻击施加的效果（如 `ShockedEffect` 每 tick 定身），语义上归各元素领域。
- 反应引擎需要读取这些状态时，通过 `IElement.statusEffect()` 契约 + `ElementRegistry` 查询，而非直接 import 具体元素类；
- 从而避免「元素 → 反应 → 元素」的循环依赖。反应领域只保留纯反应标记（`melt` / `superconduct` / `overload`）。
- 该查询统一收敛到 `api/element/ElementStatusHelper`（`statusEffect` / `hasStatus`），供元素克制判定与反应判定复用。

### 3. 触发内容归 trigger（element 不感知触发方式）

- 触发效果（`fire_attack` / `ice_attack` / `lightning_attack`）只是「持有效果触发」方式的资格标记，属于 trigger 领域。
- 元素（element）只暴露 `type()` + `statusEffect()` + `onHit()`，完全不感知「怎么被触发」。
- trigger 领域统一持有「触发内容 → 元素」映射（`EffectTrigger` 里 effect → ElementType；未来 `ItemTrigger` 里 item → ElementType）。
- 新增触发方式时 element 零改动。

### 4. 注册模式（模块自注册 + 注册编排收敛）

- 每个领域暴露 `register(IEventBus)` 方法自行挂载；主类构造时按模块分组调用。
- 元素领域的 `XxxInit` 只做注册编排（不直接持有注册项）；
- 具体 `DeferredRegister` 与 `RegistryObject` 归 `effect` / `sound` 等技术子领域（`FireEffects` / `IceEffects` / `LightningEffects` / `LightningSounds`）持有。
- trigger 领域同理：每个触发方式一个 `Init`（`EffectTriggerInit` / `ItemTriggerInit`）收敛自身注册，`TriggerInit` 只编排各触发方式 init，不触碰触发方式内部的技术子包。
- `MODID` 提取到 `ElementCombatConstants`，各模块不再反向 import 主类。
- 注册时机仍由主类统一触发（Forge 强制要求）。

### 5. 客户端隔离

- 各元素 `client/` 下的类通过 `@OnlyIn(Dist.CLIENT)` / `@EventBusSubscriber(Dist.CLIENT)` 隔离，服务端不会类加载到客户端类。

### 6. 契约参数用 int 等级

- `IElement.onHit(attacker, target, int level)` 传等级（1 起，I 级 = 1）而非 `MobEffectInstance`，使契约与 `trigger` 不依赖具体 effect 实例。
- 触发层负责 `amplifier + 1` 转换并封顶，元素层只认 1 起的 level。

### 7. 反应领域：模块化 + 硬编码（已知表）

元素反应是编译期已知的固定规则（火+电=超载等），当前用「已知表」硬编码，运行时 O(1)，不用接口/表驱动。结构拆三层，职责单向无环：

- `engine/ReactionEngine.react`：通用引擎，只做「判定 → 伤害计算 → 打标记」，通过 `existingEffect` + `reactionMarker` 参数注入，不感知具体反应；
- `trigger/ReactionTrigger`：对外唯一入口，硬编码「施加元素 → 反应」映射（`applyFrozenReactions` / `applyBlazeReactions` / `applyShockedReactions`），把调用分发到各反应模块；
- `reactions/{melt,superconduct,overload}`：各反应模块自包含（配对元素 + 反应标记 + 表现特效）。

> 未来扩展：若需「用户通过配置决定元素反应」，规则变为运行时才确定的「未知表」，则必须改为表驱动（规则对象 + 引擎遍历），并处理效果资源映射与客户端同步，成本高一个量级。仅在确有可配置需求时再做。表驱动与策略模式的关系见 `document/technical_issues.md` 第二十章。

### 8. 配置分层（COMMON + CLIENT，不跨端同步）

- 配置按「读取端」拆两个文件：`ElementCombatConfig`（COMMON，服务端数值/机制）+ `ElementCombatClientConfig`（CLIENT，客户端视觉）。
- 不跨端同步——服务端逻辑只读 common，客户端渲染只读 client，各自独立，避免服务端配置污染玩家本地客户端配置。
- 完整清单见 `document/config_server.md`（服务端）与 `document/config_client.md`（客户端）。

### 9. 元素攻击 = 伤害 + 影响（入口编排，两者解耦）

- 一次元素攻击本质由「伤害」（查询，返回 float）与「影响」（命令，void 改变目标状态：点燃 / 标记 / 击退）两部分组成。
- 入口（如 `FireElement.onHit`）负责编排两者——先应用影响、再计算伤害；伤害的真实结算在 trigger 事件层（`TriggerDispatcher`），天然晚于影响。
- 两者分别收敛到独立类（fire 的 `FireDamage` / `FireCombatHelper`、ice 的 `combat/IceDamage` / `combat/IceCombatHelper`），互不依赖；
- 影响内部的无效操作短路（如击退强度 ≤ 0）由工具层（`KnockbackHelper`）统一处理，元素层不做校验。

### 10. element 内部按 NA 技术层拆分，事件按职责归位

- AN 拆到 element 粒度为止：element 内部不再按业务切，改用 NA（技术层）拆分（`combat` / `effect` / `capability` / `client` / `network`），各技术子包高内聚。
- **事件不是独立业务域，而是技术机制**，因此不单独集中到 element 级 `event` 包，而是按职责本质归位到对应技术子包：capability 附加事件归 `capability/`，效果生命周期事件归 `effect/`，渲染事件归 `client/`。
- 同时**数据类与事件类分离**：数据类（如 `FrozenCapability`）只承载数据 + Provider，不依赖事件类型；attach 等注册逻辑归事件类（`FrozenCapabilityEvents`）。

### 11. 反应 = 反应伤害 + 反应影响（与元素攻击同构）

一次元素反应同样拆两部分：

- 反应伤害（`engine/ReactionEngine.react`）：判定 + 伤害计算 + 打标记，返回 double；去重判定保证「打标记」只执行一次，伤害由调用方累加后一次性结算；
- 反应影响（各反应模块 `applyImpacts`）：特效粒子 + 音效，void，遵循「可 N」原则——粒子/音效等可叠加职责单独开方法（`spawnXxxParticles` / `playXxxSound`）收集，便于扩展 N 个表现。

> 各反应模块 `apply` 编排两者：先调 `react` 拿伤害，`damage > 0`（触发信号）时才调 `applyImpacts`。与元素攻击的「伤害 + 影响」同构，但反应的伤害算法收敛到引擎、表现收敛到各模块。

### 12. 创造物品栏（模组级基础设施）

- `ModCreativeTab`（根包）是模组共用的创造物品栏，本质只是物品分组、不含玩法逻辑；
- 各业务模块通过 `addDisplayItems` 正向注册物品展示，主类一句 `register(bus)` 组装。
- 归类判据（业务契约 vs 平台基础设施、组装层 vs 注册中心）见 `technical_issues.md` 二十七~二十九。

---

## 五、如何新增一个元素

以新增「风元素（wind）」为例：

1. **在 `api/element/ElementType.java` 增加枚举值**：
   ```java
   public enum ElementType {
      FIRE, ICE, LIGHTNING, WIND
   }
   ```

2. **创建元素目录** `element/wind/`（元素只含自身逻辑与状态，不含触发内容）：
   ```txt
   element/wind/
   ├─ WindElement.java        implements IElement
   ├─ WindInit.java           注册 wind 元素状态效果
   └─ effect/WindStatusEffect.java
   ```

3. **实现 `WindElement`**（只暴露 type / statusEffect / onHit，不感知触发）：
   ```java
   public class WindElement implements IElement {
      @Override public ElementType type() { return ElementType.WIND; }
      @Override public MobEffect statusEffect() { return WindInit.WIND_STATUS.get(); }
      @Override public float onHit(LivingEntity attacker, LivingEntity target, int level) {
         // 施加风元素效果，返回额外伤害
         return 0.0F;
      }
   }
   ```

4. **在主类注册元素与其状态**：
   ```java
   WindInit.register(modEventBus);
   ElementRegistry.register(new WindElement());
   ```

5. **如需触发该元素**：在 `trigger/effecttrigger/effect/` 新增触发效果（如 `wind_attack`），在 `ElementCombatConfig` 增加 `WIND_MAX_LEVEL`，并在 `EffectTrigger` 增加一行映射：
   ```java
   total += tryTrigger(attacker, target, TriggerEffects.WIND_ATTACK, ElementType.WIND, ElementCombatConfig.WIND_MAX_LEVEL.get());
   ```

6. **如需新元素状态**：新元素状态效果归本元素目录注册（如 `effect/WindStatusEffect.java`）。

---

## 六、如何新增一种触发方式

触发方式按业务拆包（`effecttrigger` / `itemtrigger` / ...），每个触发方式内部自收敛（入口 + Init）。以新增「手持物品触发」为例（已预留 `itemtrigger`）：

1. **创建触发方式业务包** `trigger/itemtrigger/`：
   ```txt
   trigger/itemtrigger/
   ├─ ItemTrigger.java        implements ITrigger（入口，判定条件 + 触发元素）
   └─ ItemTriggerInit.java    注册编排（收敛本触发方式的注册）
   ```

2. **实现入口 `ItemTrigger`**（内部技术实现从略，只对齐架构）：
   ```java
   public class ItemTrigger implements ITrigger {
      @Override public float dispatch(LivingEntity attacker, LivingEntity target) {
         // 持有「物品 → 元素」映射，检查手持物品并触发对应元素
         return 0.0F;
      }
   }
   ```

3. **实现注册编排 `ItemTriggerInit`**：
   ```java
   public final class ItemTriggerInit {
      public static void register(IEventBus bus) {
         // 物品定义与注册（DeferredRegister，如需）
         TriggerRegistry.register(new ItemTrigger());
      }
   }
   ```

4. **在 `TriggerInit` 增加一行编排**：
   ```java
   public static void register(IEventBus bus) {
      EffectTriggerInit.register(bus);
      ItemTriggerInit.register(bus);   // 新增
   }
   ```

`TriggerDispatcher` 遍历 `TriggerRegistry` 累加伤害，无需改动；`element` 领域零改动。

---

## 七、如何新增一种反应

> 当前元素反应是「已知表」硬编码（见决策 7）：新增反应 = 改代码 + 重新编译，非配置驱动；若未来要「用户可配置反应」，再上表驱动。

以新增「蒸发反应（水 + 火）」为例（假设已新增水元素）：

1. **在 `reaction/reactions/` 新增反应模块**（自包含：配对元素 + 反应标记 + 特效）：
   ```txt
   reaction/reactions/evaporate/
   └─ EvaporateReaction.java    apply（编排伤害 + 影响）
   ```

2. **在 `reaction/effect/ReactionEffects` 注册反应标记**：
   ```java
   public static final RegistryObject<MobEffect> EVAPORATE = MOB_EFFECTS.register("evaporate", EvaporateEffect::new);
   ```

3. **在 `reaction/trigger/ReactionTrigger` 补充「施加元素 → 反应」映射**：
   ```java
   total += EvaporateReaction.apply(target, level, ElementType.FIRE);
   ```

反应模块内部（配对判定、伤害计算、粒子 / 音效）复用 `engine/ReactionEngine.react` 通用引擎 + `apply` 编排伤害 + 影响，具体技术实现对齐现有 `reaction/reactions/` 模块。

---

## 八、重构行为一致性

> 本章是重构期的过程性说明（验证重构零行为变化）；架构现已稳定，保留作为历史备注，后续新增功能不再更新此章。

本次重构为纯架构搬移，**行为零变化**：

- 元素遍历顺序 `fire → ice → lightning` 保持一致（`EnumMap` 按枚举声明顺序迭代）。
- 所有 effect / 音效注册名保持不变，`lang/*.json` 与 `sounds.json` 无需改动。
- 硬编码常量（如 `ELEMENT_MARKER_DURATION`）随类原样迁移，数值未变。
