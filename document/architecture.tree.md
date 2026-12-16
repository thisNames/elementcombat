# Element Combat 架构（树）说明

> 单独说明项目的目录结构（架构图），不含任何额外说明。

## 最终目录结构（架构图）

Element Combat 架构说明：`architecture.md`

```
src/main/java/com/animator70/elementcombat/
│
├─ ElementCombat.java                     组装层（唯一知道所有模块的地方）
├─ ElementCombatConstants.java            模组全局常量（MODID / 联动模组 MODID 等，供各模块共享，避免反向依赖主类）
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
│  ├─ ReactionType.java                   反应类型枚举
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
│  ├─ network/ReactionEffectPacket.java   反应特效同步包
│  ├─ client/ReactionEffectRenderer.java  反应特效渲染代理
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
   │  ├─ effect/
   │  │  ├─ TriggerEffects.java           注册触发效果（fire_attack 等资格标记）
   │  │  ├─ FireAttackEffect.java         火元素触发效果
   │  │  ├─ IceAttackEffect.java          冰元素触发效果
   │  │  └─ LightningAttackEffect.java    雷元素触发效果
   │  └─ potion/
   │     ├─ TriggerPotions.java           药水注册（9 个 Potion：3 元素 × base/long/strong）
   │     ├─ BrewingRecipeSpec.java        酿造配方描述（材料 + 输入 + 输出 + 开关，package-private 共享）
   │     ├─ TriggerPotionBrewing.java     酿造配方入口（门控选来源 + 时长/等级恒定配方 + 注册）
   │     ├─ DefaultBrewingRecipes.java    默认基础配方（原版材料：岩浆块/蓝冰/紫水晶块）
   │     └─ IafBrewingRecipes.java        冰火传说基础配方（龙血/龙心，唯一 import IafItemRegistry）
   ├─ itemtrigger/                        物品触发（业务，AN，数据驱动）
   │  ├─ ItemTrigger.java                 入口（implements ITrigger，查询索引 + 命中判定 + 结算）
   │  ├─ ItemTriggerInit.java             注册编排（收敛物品注册 + 触发器对象注册）
   │  ├─ data/
   │  │  ├─ ItemTriggerEntry.java         规则数据（纯数据 record）
   │  │  ├─ ItemTriggerParser.java        解析（JSON → 规则）
   │  │  ├─ ItemTriggerIndex.java         索引（item → 规则列表，volatile 整体替换）
   │  │  └─ ItemTriggerReloadListener.java 加载调度（读文件 → 解析 → 建索引）
   │  └─ item/
   │     ├─ ElementStickItem.java         元素木棍物品定义（不可堆叠 + 发光）
   │     └─ ItemTriggerItems.java         物品注册（element_stick + 4 个 NBT 变体展示）
   ├─ enchanttrigger/                     附魔触发（业务，AN）
   │  ├─ EnchantTrigger.java              入口（implements ITrigger，持有「附魔 → 元素」映射）
   │  ├─ EnchantTriggerInit.java          注册编排（附魔注册 + 对象注册 + 创造物品栏展示）
   │  └─ enchantment/
   │     ├─ TriggerEnchantments.java      附魔注册（3 个元素攻击附魔 + 附魔书展示）
   │     └─ ElementAttackEnchantment.java 元素攻击附魔（通用类：稀有 + 武器 + 主手）
   ├─ tic3trigger/                        匠魂3 能力触发（业务，AN，可选联动）
   │  ├─ Tic3Trigger.java                 入口（implements ITrigger，读匠魂工具能力等级 → 元素）
   │  ├─ Tic3TriggerInit.java             注册编排（能力注册 + 触发器对象注册）
   │  └─ modifier/
   │     ├─ Tic3Modifiers.java            元素攻击能力注册（ModifierId + ModifierModule.LOADER）
   │     └─ ElementAttackModule.java      元素攻击能力模块（纯标识，无战斗 hook）
   ├─ iaftrigger/                         冰火传说拦截（业务，AN，可选联动，触发兼容层）
   │  └─ mixin/
   │     ├─ DragonSteelOverridesMixin.java  @Overwrite 覆盖龙钢默认特效（interface default，remap=false）
   │     └─ ItemAlchemySwordMixin.java      @Overwrite 覆盖元素龙骨剑默认特效（保留克制伤害，super 保耐久）
   ├─ fntrigger/                          双截棍拦截（业务，AN，可选联动，触发兼容层）
   │  ├─ FnIafCompat.java                 FN × IAF 交互门面（唯一 import IAF 类，预处理期隔离）
   │  └─ mixin/
   │     ├─ FireDragonBoneNunchakuMixin.java      @Overwrite 覆盖火龙骨双截棍默认特效（保留 Combo）
   │     ├─ IceDragonBoneNunchakuMixin.java       @Overwrite 覆盖冰龙骨双截棍默认特效（保留 Combo）
   │     └─ LightningDragonBoneNunchakuMixin.java @Overwrite 覆盖雷龙骨双截棍默认特效（保留 Combo，@Shadow 还原闪电链）
   └─ swiaftrigger/                       斯巴达武器冰火传说拦截（业务，AN，可选联动，触发兼容层）
      └─ mixin/
         ├─ FlamedTraitMixin.java         @Inject(cancellable) 拦截火特效 trait（点燃 + 击退）
         ├─ IcedTraitMixin.java           @Inject(cancellable) 拦截冰特效 trait（冰冻 + 减速）
         └─ ShockedTraitMixin.java        @Inject(cancellable) 拦截雷特效 trait（击退 + 落雷）
```

---
