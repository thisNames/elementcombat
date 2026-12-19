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

Element Combat 架构（树）说明：`architecture.tree`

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

- 触发内容（`effecttrigger` 的触发效果 / `itemtrigger` 的触发物品 / `enchanttrigger` 的元素攻击附魔）只是各触发方式的资格标记，属于 trigger 领域。
- 元素（element）只暴露 `type()` + `statusEffect()` + `onHit()`，完全不感知「怎么被触发」。
- trigger 领域统一持有「触发内容 → 元素」映射（`EffectTrigger` 里 effect → ElementType；`ItemTrigger` 里 item → ElementType，由数据包配置；`EnchantTrigger` 里 enchantment → ElementType）。
- **trigger 领域的职责 = 所有「触发入口」的集合**：`ITrigger` 是「自动调度」的契约（实现它即注册进 `TriggerRegistry`，由 `TriggerDispatcher` 统一 `setAmount` 叠加防无敌帧）。所有含伤害的触发方式都必须走此调度——附魔钩子（`doPostAttack` / `doPostHurt`）无 event、时序在伤害结算后，无法 `setAmount`，故不用于伤害结算。
- 新增触发方式时 element 零改动。
- **判定来源是攻击者主手**：item / enchant / tic3 触发器都读主手物品；投掷物（武器离手）命中时主手为空，故不触发——属设计/平衡（远程触发请走效果触发），非缺陷。
- 若未来需支持投掷物：让 `TriggerDispatcher` 解析「有效武器」（主手优先，主手空时经 AT 公开 `AbstractArrow.getPickupItem()` 还原被投掷武器），`ITrigger.dispatch` 扩为三参（`attacker, target, weapon`）下发即可——本次已评估未落地，记录备查。
- **trigger 领域还包含「触发兼容层」**：可以不实现 `ITrigger`、不产生触发，只负责拦截第三方模组武器的默认元素特效，让本模组触发（itemtrigger）无重复接管。它是「触发」的配套，故归 trigger 领域——`ITrigger` 不是 trigger 领域的准入门槛。

### 4. 注册模式（模块自注册 + 注册编排收敛）

- 每个领域暴露 `register(IEventBus)` 方法自行挂载；主类构造时按模块分组调用。
- 元素领域的 `XxxInit` 只做注册编排（不直接持有注册项）；
- 具体 `DeferredRegister` 与 `RegistryObject` 归 `effect` / `sound` 等技术子领域（`FireEffects` / `IceEffects` / `LightningEffects` / `LightningSounds`）持有。
- trigger 领域同理：每个触发方式一个 `Init`（`EffectTriggerInit` / `ItemTriggerInit` / `EnchantTriggerInit`）收敛自身注册，`TriggerInit` 只编排各触发方式 init，不触碰触发方式内部的技术子包。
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

> 依据（为什么当前 n=3）：元素反应是「两两无序组合」（不自反、不重复、不做高阶组合），数量 = `C(n,2) = n(n−1)/2`，递推 `f(n) = f(n−1) + (n−1)`——平方级增长。非线性增量乘在「内容（每反应一套特效/数值/语义/测试）、平衡（一元素强弱取决于它与其他所有元素的反应）、认知（玩家背 `C(n,2)` 个组合）」三项最贵成本上，故「两两全组合」随 n 增长不可行。通行剪枝法：控 n / 稀疏图 / 结果归类 / 规则生成。本项目选「控 n」：n=3 恰为 `C(3,2)=3` 反应，增量在源头失效，也让「硬编码已知表」可行（n 小、表可手写）。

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

### 13. 物品触发采用数据包驱动（数据驱动）

- itemtrigger 不走代码注册，改用数据包（`data/<ns>/itemtrigger/*.json`）配置规则，整合包作者可覆盖（同名 namespace+path）、可禁用（空对象）；
- 规则结构：`ingredient`（物品身份，复用原版 `Ingredient`）+ `nbt`（部分 NBT 谓词，复用 `NbtPredicate`）+ `elements`（元素列表，独立 level）；
- 加载用 `SimplePreparableReloadListener`（prepare 后台读文件 / apply 主线程建索引），`/reload` 重建索引；
- 数据-行为分离：`ItemTriggerEntry`（纯数据）/ `ItemTriggerParser`（解析）/ `ItemTriggerIndex`（索引）/ `ItemTriggerReloadListener`（调度）四职责分离；
- 性能：Item 单例 identity hash 做索引 key，O(1) 定位 + k≈1 次 NBT 部分匹配，无缓存。

### 14. 元素攻击的冷却策略与中心伤害定位

- **中心伤害 = 独立伤害层**：`onHit` 返回的额外伤害经 `TriggerDispatcher` 的 `setAmount` 叠加，是「命令式、动态、命中即结算」的独立加算，而非「声明式、常驻」的属性修饰符；随等级线性增长（`baseDamage × (1 + (level−1) × levelMultiplier)`），且不参与原版攻击冷却衰减（`setAmount` 是 `LivingHurtEvent` 阶段的事后加法，衰减已在 `Player.attack` 内完成）。

- **冷却按元素分**：雷整体冷却（`LightningCooldown`），火 / 冰无冷却。判据 = 冷却看「是否需平衡 / 是否溢出」，不看「是否额外伤害」：
  - 雷的 AOE（中心 + 链式 + 反应）整体偏强，整体冷却是对强 AOE 的平衡；拆成「只冷却链式」会造出「半次雷击」（中心触发反应却无链式特效），故不拆；
  - 火 / 冰的「影响」是状态刷新（点燃 / 减速 / 标记），重复施加仅刷新、无溢出，故不冷却。

- **冷却下限是 cooldown 的本职边界**：链式伤害的 `hurt` 会同步触发 `LivingHurtEvent`，`chainKillCredit=true`（且 `useVanillaLightning=false`）时 `getEntity()` 为攻击者、会再次进入雷 `onHit` 构成同 tick 重入；下限 `4`（=200ms）是「防非法值」的边界，`cooldown=0` 这类值会被排除，避免栈溢出（见 `technical_issues.md` 五十一节）。

- 冷却职责留在 `onHit` 编排层（见决策 9），不下移 combat helper（见 `technical_issues.md` 第六节）。

### 15. 闪电链目标类型过滤：chainExcludePassive（排除被动生物）

- 配置 `chainExcludePassive`（默认 `false`）：`false` = 链到所有生物（现状）；`true` = 只链到敌对与中立生物。
- 判定 `isPassiveMob = !(Player || Enemy || NeutralMob)`：「被动」= 非玩家、非敌对、非中立；「敌对」用 `Enemy` 接口。
- 作用域：只作用于链式候选过滤（`canChainTo`），不碰中心伤害 —— 配置管「被动行为」（链式自动扩散，玩家不可控），不管「主动行为」（玩家主动打中心）。
- 「智能闪电」取舍：默认 `false` 保持雷的「无差别」特质，语义偏离由用户主动开启。

> 命名与 API 的取舍论证见 `technical_issues.md` 四十四。

### 16. 元素交互范式：克制范式 vs 反应范式（选「反应」）

元素交互两种范式：
- **克制**（状态互斥、攻击移除对方状态）与**反应**（状态共存、组合触发新效果）。
- 本项目选**反应**：元素标记独立共存，组合触发反应。

故**不做对称克制**（火碎冰 + 冰灭火）：
- 对称克制要求「移除对方状态」，把状态推向「互斥」，与「共存」前提冲突 → 时序矛盾 + 视觉闪烁。
- 现状「不对称但自洽」：冰克火是单向附带影响（`clearFire` + 冰封时免疫点燃），不破坏共存。

判据：
- 范式主体由状态共存性决定——**共存走反应，互斥走克制**；
- 冲突仅在「同一对元素既要求互斥又要求共存」时发生，不要求互斥的单向附带影响（如冰灭火）不构成冲突。

### 17. 渲染职责分离：服务端发坐标 + 客户端渲染

特效（粒子）的「视觉渲染」与「触发逻辑」（伤害 + 标记）职责分离：
- 服务端只发「事实」（反应类型 + 中心坐标），客户端决定「表现」（粒子类型 / 扩散范围），视觉参数读 client 配置（个人可调）。

判据（视觉 vs 机制）：
- 扩散范围是「纯视觉」参数（不影响伤害），放 client 配置；
- 同步半径是「服务端决定广播范围」的机制参数，放 common 配置。

以反应特效为例：
- 三个反应模块 `spawnXxxParticles` 改为 `ModNetwork.sendReactionEffect(...)`，客户端 `ReactionEffectRenderer` 按 `ReactionType` 分发渲染，对齐闪电链既有范式（`ChainLightningPacket` → `ClientLightningRenderer`）。
- `ReactionType` 枚举作为网络包轻量标识——当前硬编码 3 反应下枚举即可；未来若走「运行时可配置反应」需换运行时标识（见决策 7）。

好处：职责分离、客户端个人可调、为复杂自定义特效（电弧环绕）铺路——网络协议 `(type, pos)` 不变，未来只在渲染器加分支。

---

## 五、如何新增一个元素

以新增「风元素（wind）」为例：

1. **在 `api/element/ElementType.java` 增加枚举值**：
   ```java
   public enum ElementType {
      FIRE, ICE, LIGHTNING, WIND // <- 新来的需要登记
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
   ├─ ItemTrigger.java        implements ITrigger（入口，查询索引 + 命中判定 + 结算）
   ├─ ItemTriggerInit.java    注册编排（收敛触发器对象注册）
   └─ data/                   技术子包（数据驱动）
      ├─ ItemTriggerEntry.java         规则数据（纯数据）
      ├─ ItemTriggerParser.java        解析（JSON → 规则）
      ├─ ItemTriggerIndex.java         索引（item → 规则列表）
      └─ ItemTriggerReloadListener.java 加载调度（reload 读文件 → 解析 → 建索引）
   ```

2. **实现入口 `ItemTrigger`**（内部技术实现从略，只对齐架构）：
   ```java
   public class ItemTrigger implements ITrigger {
      @Override public float dispatch(LivingEntity attacker, LivingEntity target) {
         // 读主手物品 → 查数据包规则索引 → 命中则触发对应元素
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

1. **在 `reaction/reactions/` 新增反应模块**（自包含：配对元素 + 反应标记 + 音效 + 发粒子包）：
   ```txt
   reaction/reactions/evaporate/
   └─ EvaporateReaction.java    apply（编排伤害 + 影响）
   ```

2. **在 `reaction/ReactionType` 增加反应类型枚举值**：
   ```java
   public enum ReactionType {
       MELT, SUPERCONDUCT, OVERLOAD, EVAPORATE // <- 新来的需要登记
   }
   ```

3. **在 `reaction/effect/ReactionEffects` 注册反应标记**：
   ```java
   public static final RegistryObject<MobEffect> EVAPORATE = MOB_EFFECTS.register("evaporate", EvaporateEffect::new);
   ```

4. **在 `reaction/trigger/ReactionTrigger` 补充「施加元素 → 反应」映射**：
   ```java
   total += EvaporateReaction.apply(target, level, ElementType.FIRE);
   ```

5. **在 `reaction/client/ReactionEffectRenderer` 增加蒸发渲染分支**（读客户端扩散系数，本地渲染粒子）：
   ```java
   case EVAPORATE -> spawnEvaporate(level, pos);
   ```

反应模块内部（配对判定、伤害计算）复用 `engine/ReactionEngine.react` 通用引擎 + `apply` 编排伤害 + 影响；粒子经 `ModNetwork.sendReactionEffect(...)` 发包、由客户端 `ReactionEffectRenderer` 渲染（见决策 17），音效留在服务端 `playSound`。具体技术实现对齐现有 `reaction/reactions/` 模块。

---

## 八、重构行为一致性

> 本章是重构期的过程性说明（验证重构零行为变化）；架构现已稳定，保留作为历史备注，后续新增功能不再更新此章。

本次重构为纯架构搬移，**行为零变化**：

- 元素遍历顺序 `fire → ice → lightning` 保持一致（`EnumMap` 按枚举声明顺序迭代）。
- 所有 effect / 音效注册名保持不变，`lang/*.json` 与 `sounds.json` 无需改动。
- 硬编码常量（如 `ELEMENT_MARKER_DURATION`）随类原样迁移，数值未变。
