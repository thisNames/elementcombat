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
| 10 | lightning 模块优化 | element 内 NA 技术层拆分：chain 纯算法 + combat 子包 + 事件归位 + 冷却抽离 + 注册编排收敛 | `50f3e1b` |
| 11 | fire / ice 注册编排收敛 | Init 只编排，效果注册收敛到 effect/FireEffects / effect/IceEffects，对齐 lightning | `0b26eae` |
| 12 | reaction 模块化 | 引擎/触发器/反应模块拆分 + 反应伤害/影响分离 + ElementStatusHelper 上提 api | `c5762be` |
| 13 | trigger 模块化 | 触发方式业务化拆分（effecttrigger/itemtrigger）+ 各触发方式 Init 自收敛 | `f06aec8` |
| 14 | 创造物品栏 | 根包 `ModCreativeTab` 模组级基础设施 + `addDisplayItems` 贡献注册中心，主类组装 | `8fef82a` |
| 15 | 元素药水 | 9 个药水注册 + 9 个酿造配方（表驱动）+ 配置开关 + 物品栏展示 | `63ec2ab` |
| 16 | 物品触发 | itemtrigger 数据驱动：规则数据 / 解析 / 索引 / 加载调度四职责分离 + item 哈希索引 | `69f03ae` |
| 17 | 附魔触发 | enchanttrigger：元素攻击附魔（稀有 + 近战武器）+ ITrigger 自动调度 + 附魔书展示 | `0c1ba79` |
| 18 | 匠魂3 联动 | tic3trigger：元素攻击能力（纯标识 ModifierModule）+ ITrigger 自动调度 + 可选联动门控 | `b6ff4c5` |
| 19 | 冰火传说联动 | iaftrigger：mixin @Overwrite 覆盖龙武器默认元素特效 + 可选联动门控（defaultRequire:0） | `196e8ce` |
| 20 | 酿造配方来源拆分 | effecttrigger 药水酿造：基础配方按「来源」拆 Default/Iaf 两文件 + 入口门控选来源（冰火传说龙血/龙心可选联动） | `892fe67` |
| 21 | 反应特效网络化 | 反应特效粒子从「服务端 sendParticles」改为「服务端发坐标 + 客户端渲染」，扩散系数迁 client，对齐闪电链范式 | `f5872f3` |
| 22 | iaf 拦截开关化 + 修复遗留隐患 | 龙武器默认特效拦截改为可配置（`trigger.iafTrigger` 3 开关）；修复阶段 19 的 interface mixin 抽象声明隐患（改 `extends`） | `f84f9f6` |
| 23 | 双截棍联动 | fntrigger：mixin @Overwrite 覆盖龙双截棍默认元素特效 + 可选联动门控（defaultRequire:0） | `2f9a096` |
| 24 | 斯巴达武器冰火传说联动 | swiaftrigger：mixin @Inject(cancellable) 拦截龙武器默认元素特效 trait + 可选联动门控（defaultRequire:0） | `930c330` |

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

## fire combat 子包归位

**目标**：与 ice 对齐，把已解耦的 fire 伤害/影响类物理归位到 `combat/` 子包。

**要点**：纯目录归位，无业务逻辑变更；依赖方向 `FireElement` → `combat/`。

---

## lightning 模块优化

**目标**：雷元素内部 NA（技术层）拆分，与 fire / ice 对齐。

**结构**：

- `LightningElement`：对外唯一入口 + 编排（冷却 → 倍率 → 中心伤害 → 特效）。
- `combat/`：`LightningDamage`（中心伤害）+ `LightningCombatHelper`（攻击特效）+ `LightningCooldown`（冷却状态）+ `LightningCooldownEvents`（冷却清理）。
- `chain/ChainLightningHelper`：收敛为纯算法（闪电链目标选择）。
- `effect/`、`sound/`：注册编排收敛到 `LightningInit`。

**设计要点**：

- 冷却抽离为 `combat/LightningCooldown`（模块级状态管理，非 capability）。
- 链式伤害「计算 + 结算」内聚在 `LightningCombatHelper.dealChainDamage`；新增 `chainKillCredit` 配置（魔法电击杀归属开关）。
- 修复伤害源 `indirectMagic(attacker, null)` → `indirectMagic(attacker, attacker)`，使击杀归属正确。
- 已知权衡：冷却 Map 用 `EntityLeaveLevelEvent` 清理，该事件在跨维度传送 / 区块卸载时也会触发（实体仍存活）→ 跨维度会提前清冷却，短冷却场景可接受；若未来冷却变长，需改为按时间戳判断而非「离开即清」。

---

## fire / ice 注册编排收敛

**目标**：对齐 lightning 的注册编排——`Init` 只编排、不直接持有注册项，效果注册收敛到 effect 子包。

**结构**：

- `FireInit`：只编排 `FireEffects.register`，不再直接持有 `DeferredRegister` / `BLAZE`。
- `IceInit`：只编排 `IceEffects.register`，不再直接持有 `DeferredRegister` / `FROZEN`。
- `effect/FireEffects`、`effect/IceEffects`：新增，持有 `DeferredRegister` + `RegistryObject`（blaze / frozen）。

**设计要点**：

- 注册编排与效果定义分离：`Init`（编排）→ `Effects`（注册项）→ `XxxEffect`（定义），与 lightning 同构。

---

## reaction 模块化

**目标**：reaction 领域从「`ReactionEngine` 单类穷举」重构为「引擎 + 触发器 + 反应模块」分层，并将反应伤害与反应影响分离。

**结构**：

- `engine/ReactionEngine`：通用引擎 `react`（判定 → 伤害计算 → 打标记），去掉 Consumer 回调，返回 double。
- `trigger/ReactionTrigger`：对外唯一入口，硬编码「施加元素 → 反应」映射（`applyFrozenReactions` / `applyBlazeReactions` / `applyShockedReactions`）。
- `reactions/{melt,superconduct,overload}`：各反应模块自包含（配对元素 + 标记 + 特效）。
- `effect/ReactionEffects` + `sound/ReactionSounds`：扁平化注册共享；`ReactionInit` 只编排。

**设计要点**：

- 反应伤害 / 影响分离：`react` 纯伤害 + 打标记；各模块 `apply` 编排伤害 + 影响（`damage > 0` 才触发）；`applyImpacts` 收敛粒子 + 音效（可 N）。
- 入口校验抽离为 `resolveExistingInstance`，`react` 只保留计算职责。
- `ElementStatusHelper` 查询上提 `api/element/`，供元素克制与反应判定复用。

---

## trigger 模块化（重构收尾）

**目标**：trigger 领域从「扁平 effect / item」重构为「触发方式业务化 + 各触发方式 Init 自收敛」。

**结构**：

- `TriggerInit`：触发领域注册编排，只编排各触发方式 init（可 N）。
- `effecttrigger/`：效果触发业务——`EffectTrigger`（入口）+ `EffectTriggerInit`（注册编排）+ `effect/`（效果定义 + 注册）。
- `itemtrigger/`：物品触发业务——`ItemTrigger`（入口，预留）+ `ItemTriggerInit`（注册编排，预留）。

**设计要点**：

- 触发方式按业务拆包（AN），内部按技术拆（NA），与 reaction 的「AN 套 AN」同构。
- 包名 `effecttrigger` / `itemtrigger` 避开 Minecraft 的 `effect` / `item` 概念撞名。
- 每个触发方式一个 `Init` 自收敛（效果注册 + 对象注册 + 将来音效/数据包），`TriggerInit` 不触碰子领域内部技术子包。
- 主类 `registerTriggers` 薄转发方法删除，构造直接调 `TriggerInit.register(bus)`。

---

## 创造物品栏

**目标**：为后续模组物品提供统一展示入口，先把物品栏基础设施落地（业务挂载点先行）。

**结构**：

- 根包 `ModCreativeTab`：主 tab（`Registries.CREATIVE_MODE_TAB`）+ 静态 `DISPLAY_CONTRIBUTORS` 列表 + `addDisplayItems(Consumer<CreativeModeTab.Output>)` 收集入口 + `register(bus)`。
- 主类 `ElementCombat`：一句 `ModCreativeTab.register(bus)` 组装。
- 各业务模块：注册期经 `addDisplayItems` 塞入展示 lambda。

**设计要点**：

- 各模块**正向注册**展示贡献，`ModCreativeTab` 只认 `Consumer` 契约、不 import 任何业务模块（不沦为第二个上帝类）。
- `displayItems` 是运行期回调：注册期填 List、打开 tab 时才遍历输出，时序天然错开，`.get()` 届时已就绪。
- 收集入口不防 null（fail-fast），与 `ElementRegistry` 约定一致。
- 已验证普通 / 自定义 NBT / `display.Name` / `Potion` 栈展示正常。

---

## 元素药水

**目标**：为效果触发提供「元素药水」载体——喝下获得元素攻击效果，酿造获取。

**结构**：

- `effecttrigger/potion/TriggerPotions`：9 个 Potion 注册（3 元素 × base/long/strong）+ `collectDisplayItems` 物品栏展示。
- `effecttrigger/potion/TriggerPotionBrewing`：9 个酿造配方（表驱动 `RecipeSpec` + `filter`），`Supplier` 延迟求值防时序 null。
- `ElementCombatConfig`：9 个 `_enable` 开关，平铺 `[trigger.effectTrigger]`（后缀对齐 `fire_attack_long_enable`）。

**设计要点**：

- 药水（物品注册）与配方（酿造配方）两个独立维度：药水始终注册，配方按开关启用。
- 配方开关为启动时一次性消费，改后需重启。

---

## 物品触发

**目标**：实现物品触发方式 `itemtrigger`——攻击者主手物品命中规则时触发元素攻击，数据包驱动。

**结构**：
- `itemtrigger/ItemTrigger`：入口（implements ITrigger），读主手 → 查索引 → 命中判定 → 多元素结算。
- `itemtrigger/ItemTriggerInit`：注册编排（收敛触发器对象注册）。
- `itemtrigger/data/ItemTriggerEntry`：规则数据（纯数据 record，含内部 ElementLevel）。
- `itemtrigger/data/ItemTriggerParser`：解析（JSON → 规则，空 / 非法数据清洗）。
- `itemtrigger/data/ItemTriggerIndex`：索引（item → 规则列表，volatile 整体替换）。
- `itemtrigger/data/ItemTriggerReloadListener`：加载调度（reload 读文件 → 解析 → 建索引）。

**设计要点**：
- 数据包驱动：`data/<ns>/itemtrigger/*.json` 配置规则，整合包作者可覆盖（同名 namespace+path）、可禁用（空对象）。
- 规则结构：`ingredient`（复用原版 Ingredient）+ `nbt`（部分 NBT 谓词，复用 NbtPredicate）+ `elements`（元素列表，独立 level）。
- 数据-行为分离：Entry / Parser / Index / ReloadListener 四职责分离。
- 判定只读主手 `getMainHandItem()`，不读 swingingArm、不判主副手（副手攻击模组 = 交换插槽）。
- 性能：Item 单例 identity hash 索引，O(1) 定位 + k≈1 次 NBT 匹配，无缓存、不去重。

---

## 附魔触发

**目标**：实现附魔触发方式 `enchanttrigger` —— 攻击者主手武器持有元素攻击附魔时触发对应元素，附魔作为资格标识、走 `ITrigger` 自动调度。

**结构**：
- `enchanttrigger/EnchantTrigger`：入口（implements ITrigger），读主手附魔等级 → 映射元素 → `onHit`。
- `enchanttrigger/EnchantTriggerInit`：注册编排（附魔注册 + 对象注册 + 创造物品栏展示）。
- `enchanttrigger/enchantment/TriggerEnchantments`：元素攻击附魔注册 + 附魔书展示。
- `enchanttrigger/enchantment/ElementAttackEnchantment`：元素攻击附魔（通用类：稀有 + 近战武器 + 主手，getMaxLevel 读配置）。

**设计要点**：
- 附魔 = 纯标识，伤害走 `TriggerDispatcher`，影响走元素层 `onHit`；
- 附魔参数：`Rarity.RARE`（稀有）+ `EnchantmentCategory.WEAPON`（重写 `canEnchant` 限定剑/斧）+ `EquipmentSlot.MAINHAND`；
- `isDiscoverable` / `isTradeable` 默认 true（附魔台可出 + 村民交易）。
- `getMaxLevel` 读对应元素 `X_MAX_LEVEL` 配置

---

## 匠魂3 联动能力触发

**目标**：联动匠魂3（可选联动，装了才启用）—— 玩家给匠魂工具添加元素攻击能力后，攻击触发对应元素攻击。

**结构**：
- `tic3trigger/Tic3Trigger`：入口（implements ITrigger），读主手匠魂工具的 modifier 等级 → 映射元素 → `onHit`。
- `tic3trigger/Tic3TriggerInit`：注册编排（能力注册 + 对象注册）。
- `tic3trigger/modifier/Tic3Modifiers`：元素攻击能力注册（ModifierId + ModifierModule.LOADER）。
- `tic3trigger/modifier/ElementAttackModule`：元素攻击能力模块（纯标识，无战斗 hook）。

**设计要点**：
- 能力 = 纯标识（与附魔触发同构），伤害走 `TriggerDispatcher`，影响走元素层 `onHit`；
- 触发方式选型：匠魂3 modifier 的战斗 hook（getMeleeDamage / afterMeleeHit / onDamageDealt）均无 event、无法 setAmount，故走分离写法（第 4 种 ITrigger）；
- 多元素共存：3 个 upgrade 槽位容纳火/冰/雷，与附魔触发一致；
- 可选联动：`TriggerInit` 里 `ModList.isLoaded("tconstruct")` 门控注册，防 NoClassDefFoundError；
- 配方 JSON：普通 modifier（5 材料固定 + `level.max` 3）限定 `tconstruct:modifiable/melee/primary`（近战主武器），强化材料对齐药水（岩浆块 / 蓝冰 / 紫水晶块）；

---

## 冰火传说联动

**目标**：联动冰火传说（可选联动，装了才启用）—— 拦截龙武器默认元素特效（点燃 / 冰冻 / 落雷），让 itemtrigger 数据包配置的元素攻击接管，避免特效重复。

**结构**：
- `iaftrigger/mixin/DragonSteelOverridesMixin`：`@Overwrite(remap = false)` 覆盖「龙钢」接口 default `hurtEnemy`，保留银/蚁螈额外伤害，删三种龙钢特效。
- `iaftrigger/mixin/ItemAlchemySwordMixin`：`@Overwrite` 覆盖「元素龙骨剑」`hurtEnemy`，保留对龙克制伤害，删默认特效，末尾 `super` 保留耐久。

**设计要点**：
- iaftrigger 是「触发兼容层」：不实现 ITrigger、零触发逻辑，只做拦截；元素攻击触发由 itemtrigger 数据包（配武器 id）承担，两者运行时通过同一武器 id 碰头、代码零耦合；
- 两套龙武器特效分两处：龙钢（`DragonSteelOverrides` 接口 default，5 工具 × 3 元素）+ 元素龙骨剑（`ItemAlchemySword`，3 把剑），故需两个 mixin 点；
- mixin 基建：mixingradle 0.7 + annotationProcessor 0.8.5 + `elementcombat-iaf.mixins.json` + jar manifest `MixinConfigs`；
- 门控：`elementcombat-iaf.mixins.json` 的 `defaultRequire: 0`（Mixin 官方可选 target 机制），未装冰火传说时 target 类缺失 → 静默跳过、mixin 类不加载（防 NoClassDefFoundError），不碰 `ModList` 规避 mixin 阶段 NPE；
- `@Overwrite` 需带 `@author`/`@reason` Javadoc，否则编译告警；
- 龙钢 super 耐久在 `ItemModXxx` 另一行天然保留；元素龙骨剑末尾 `super.hurtEnemy` 保留耐久；
- 克制伤害保留：火对冰龙 +13.5、冰对火龙 +13.5、电对火龙/冰龙 +9.5（仍受 `IafConfig` 开关控制）。

---

## 酿造配方来源拆分

**目标**：effecttrigger 药水酿造基础配方支持「装了 iceandfire 用龙血/龙心材料，否则用原版默认材料」的可选联动，架构上按「来源」分离、功能上互斥。

**结构**：
- `potion/BrewingRecipeSpec`：酿造配方描述（package-private record：材料 + 输入 + 输出 + 开关），三文件共享。
- `potion/DefaultBrewingRecipes`：默认基础配方（岩浆块 / 蓝冰 / 紫水晶块），纯数据。
- `potion/IafBrewingRecipes`：冰火传说基础配方（龙血 ×3 + 龙心 ×3 共 6 条），唯一 import `IafItemRegistry`。
- `potion/TriggerPotionBrewing`：入口引擎（门控选来源 + 时长/等级恒定配方 + 过滤注册）。

**设计要点**：
- 架构分离 + 功能互斥：门控在入口 if-else 判断加载哪个来源类，配方类零门控逻辑、互不 import。
- 时长（红石）/等级（萤石）恒定、单来源，留在引擎不拆（YAGNI）。
- 开关共享：默认与 iceandfire 基础配方共用 `X_ATTACK_ENABLE`；龙血/龙心同绑一个开关。
- 未装 iceandfire 时 `IafBrewingRecipes` 类不加载（入口 else 分支不执行），隔离最彻底。
- 门控用 `ModList.isLoaded(IAF_MODID)`（运行时门控，FMLCommonSetup 阶段，与 tic3trigger 同构）。

---

## 反应特效网络化

**目标**：反应特效粒子从「服务端 sendParticles」改为「服务端发坐标 + 客户端渲染」，让粒子扩散范围成为客户端个人可调配置。

**结构**：
- `reaction/ReactionType`：反应类型枚举（MELT / SUPERCONDUCT / OVERLOAD）。
- `reaction/network/ReactionEffectPacket`：反应特效同步包（服务端 → 客户端，只带反应类型 + 中心坐标）。
- `reaction/client/ReactionEffectRenderer`：反应特效渲染代理（@OnlyIn(CLIENT)，读客户端配置，本地 addParticle 渲染）。
- 三个反应模块 `XxxReaction.spawnXxxParticles`：从 sendParticles 改为 `ModNetwork.sendReactionEffect(...)`，音效保留在服务端。
- `ModNetwork`：注册 ReactionEffectPacket + `sendReactionEffect(level, pos, type)`（NEAR + reaction.syncDistance）。

**设计要点**：
- 客户端渲染器复现原版 sendParticles 的散布（位置 = 中心 + 高斯随机偏移），系数 1.0 时视觉零变化。
- 配置迁移：扩散系数 `particleSpreadScale` 从 common 迁到 client；同步半径 `syncDistance` 新增于 common。

---

## iaf 拦截开关化 + 修复阶段 19 遗留隐患

**目标**：冰火传说龙武器默认特效拦截从「写死拦截」改为「可配置开关」，把取舍交给玩家；顺带修复阶段 19 遗留的 interface mixin 抽象声明隐患。

**结构**：
- `config/ElementCombatConfig`：`trigger.iafTrigger` 下 3 个开关 `useVanillaFire` / `useVanillaIce` / `useVanillaLightning`（默认 `false`）。
- `iaftrigger/mixin/DragonSteelOverridesMixin`：还原龙钢三组源特效（点燃 / 冰冻+减速 / 落雷 + 击退），各用开关包裹；接口改为 `extends DragonSteelOverrides<T>`。
- `iaftrigger/mixin/ItemAlchemySwordMixin`：还原元素龙骨剑三组源特效（冰多挖掘疲劳），各用开关包裹。

**设计要点**：
- 开关语义：`false` = 拦截（向后兼容现状）；`true` = 还原 IAF 源特效；默认 `false`。
- 边界：开关只切「特效」，不切「伤害」——对龙克制伤害（+13.5 / +9.5）、银蚁螈额外伤害、耐久均不受开关影响，仍只受 IAF 自身 `IafConfig.dragonWeaponXxxAbility` 控制。
- 命名对齐：值名 `useVanillaXxx` 对齐 `element.lightning.useVanillaLightning`；作用域 `iafTrigger` 对齐现有 `effectTrigger` / `itemTrigger` / `enchantTrigger` / `tic3Trigger`。
- 架构取舍：特效还原代码直接写在两个 mixin 方法体内，不抽「还原类」（两处参数天然不同，YAGNI）。

**修复遗留隐患（重点）**：
- 阶段 19 的 `DragonSteelOverridesMixin` 用抽象方法声明（`float getAttackDamage(T item);`）来「引用」目标接口的 default 方法，是颗潜伏雷——Mixin 会把 default 方法覆盖成 abstract；只因 `getAttackDamage` 仅在被 @Overwrite 的 `hurtEnemy` 里调用（走 Mixin 软实现转发）而恰好未引爆。
- 本次新增 `isDragonsteelFire/Ice/Lightning` 抽象声明后，目标接口未 @Overwrite 的 `appendHoverText` 也调用它们 → 立即触发 `AbstractMethodError`（进存档构建搜索树时崩溃）。
- 修复：接口改为 `extends DragonSteelOverrides<T>` 继承 default 方法，删除所有抽象声明；`getAttackDamage` 与 `isDragonsteelXxx` 两颗雷一并拆除。
- 教训：interface mixin 引用目标接口 default 方法，必须用 `extends` 继承，不能用 abstract 声明（详见 `iaf.md` 第四节）。

---

## 双截棍联动

**目标**：联动被遗忘的双截棍（可选联动，装了才启用）——拦截龙双截棍默认元素特效，让 itemtrigger 数据包配置的元素攻击接管，避免特效重复。

**结构**：
- `fntrigger/FnIafCompat`：FN × IAF 交互门面，唯一 import IAF 类（预处理期隔离，防未装 IAF 时 mixin 预处理崩）。
- `fntrigger/mixin/FireDragonBoneNunchakuMixin`：`@Overwrite` 覆盖火龙骨双截棍 `hurtEnemy`，保留 Combo + 对冰龙克制伤害，拦截点燃 / 击退。
- `fntrigger/mixin/IceDragonBoneNunchakuMixin`：`@Overwrite` 覆盖冰龙骨双截棍 `hurtEnemy`，保留 Combo + 对火龙克制伤害，拦截冰冻 / 减速 / 击退。
- `fntrigger/mixin/LightningDragonBoneNunchakuMixin`：`@Overwrite` 覆盖雷龙骨双截棍 `hurtEnemy`，保留 Combo，拦截闪电链 / 击退（`@Shadow` 还原 `applyChainLightning`）。
- `elementcombat-fn.mixins.json`：fn 的 mixin 配置（`package = ...fntrigger.mixin`，`defaultRequire: 0`）。

**设计要点**：
- fntrigger 是「触发兼容层」：不实现 `ITrigger`、零触发逻辑，只拦截默认特效；元素攻击触发由 itemtrigger 数据包承担，与 `iaftrigger` 同构。
- 只拦特效不拦伤害（对齐 IAF）：对龙克制伤害（火/冰 +8）保留在开关外；雷对龙克制（+4）因内联在 `applyChainLightning`（与链伤害耦合），随闪电链被迫整体拦截。
- 雷闪电链用 `@Shadow(remap = false)` 还原调用（FN 自有方法），而非复制链式算法。
- 三层门控：`defaultRequire: 0`（未装 FN 静默跳过）+ 门面隔离 `FnIafCompat`（mixin 预处理期，IAF 类引用不能直接进方法体）+ `ModList.isLoaded("iceandfire")`（运行期，克制 / 冰冻代码）。
- mixin 配置拆分为 `elementcombat-fn.mixins.json`（`package` 精确到各自 mixin 子包，避免与普通类 `TriggerInit` 撞包，详见 technical_issues 四十八节）。

---

## 斯巴达武器冰火传说联动（最新阶段）

**目标**：联动斯巴达的武器：冰火传说（SWIAF，可选联动，装了才启用）——拦截龙武器默认元素特效 trait，让 itemtrigger 数据包配置的元素攻击接管，避免特效重复。

**结构**：
- `swiaftrigger/mixin/FlamedTraitMixin`：`@Inject(cancellable)` 拦截火特效 trait（`FlamedTrait.onHitEntity`，点燃 + 击退）。
- `swiaftrigger/mixin/IcedTraitMixin`：`@Inject(cancellable)` 拦截冰特效 trait（`IcedTrait.onHitEntity`，冰冻 + 减速）。
- `swiaftrigger/mixin/ShockedTraitMixin`：`@Inject(cancellable)` 拦截雷特效 trait（`ShockedTrait.onHitEntity`，击退 + 落雷）。
- `elementcombat-swiaf.mixins.json`：swiaf 的 mixin 配置（`package = ...swiaftrigger.mixin`，`defaultRequire: 0`）。
- `data/elementcombat/itemtrigger/spartanfire_*.json`：144 个 itemtrigger 数据包（6 材料 × 24 类型，龙血骨 level1 + 龙钢 level2）。

**设计要点**：
- swiaftrigger 是「触发兼容层」第三个成员（iaf / fn / swiaf）：不实现 `ITrigger`、零触发逻辑，只拦截默认特效；元素攻击触发由 itemtrigger 数据包承担。
- **拦截方式选型：`@Inject(cancellable)` 而非 `@Overwrite`**——SWIAF 架构清晰，特效 trait 的 `onHitEntity` 是 void 纯特效（点燃 / 冰冻 / 落雷），克制在隔壁 DamageBonus trait 类；无返回值语义、无 Combo 混入，故 `HEAD` cancel 干净利落，无需复制特效逻辑。对照：IAF / FN 的 `hurtEnemy` 是 boolean（耐久语义）+ FN 混 Combo，才被迫 `@Overwrite`。
- 特效所有入口收敛到 `onHitEntity` 一个点：近战（`hurtEnemy` 直接调）、远程（`onRangedHitEntity` 转调）、投掷（`releaseUsing` / `hurtEnemy` 遍历），故一个注入点覆盖 24 种武器类型。
- 只拦特效不拦伤害：对龙克制 trait（FireDragon / IceDragon / NonArthropod DamageBonus）不碰；中毒 trait（蚁螈毒针）非本模组三元素，不拦。
- 门控一层：`defaultRequire: 0`（未装 SWIAF 静默跳过）；`@Inject` 方法体只引用本模组配置 + CallbackInfo，零第三方特效类引用，无需 FN 的门面隔离 / ModList 门控。
- `onHitEntity` 是 `IMeleeTraitCallback` 接口方法（第三方），`remap = false`。
- 数据包收敛：拦截是全局的（`onHitEntity` 统一入口，24 种类型特效全拦），故数据包也必须全局覆盖（144 个全配），避免远程 / 投掷武器「拦了特效却没接管」；文件全堆 itemtrigger 目录，命名 `spartanfire_<物品ID>.json`。
