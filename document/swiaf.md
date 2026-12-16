# 斯巴达的武器：冰火传说联动（Spartan Weaponry: Ice and Fire，SWIAF）

> 可选联动：装了 SWIAF 启用「拦截默认元素特效」，不装也能玩。
> 本文档记录源码调研结论与 mixin 实现方案，作为开发依据。

## 一、目标与背景

1. **目标**：SWIAF 给斯巴达武器添加冰火传说（IAF）材料变体，其龙武器自带默认元素特效（火 = 点燃 + 击退、冰 = 冰冻 + 减速、雷 = 落雷 + 击退）。
   - 本模组通过 itemtrigger 数据包给这些武器配元素攻击后，会产生「特效重复」。
   - 故用 mixin 拦截 SWIAF 的默认特效，让本模组元素攻击（`onHit` 自带伤害 + 特效）接管。

2. **依赖链**：SWIAF（`spartanfire`）硬依赖【Spartan Weaponry Addon Toolkit（`spartantoolkit`）、Ice And Fire（`iceandfire`）】；Toolkit 硬依赖【Spartan Weaponry（`spartanweaponry`）】。

3. **定位**：`trigger/swiaftrigger` 是「触发兼容层」第三个成员（iaf / fn / swiaf）——不实现 `ITrigger`、零触发逻辑，只做拦截；元素攻击触发完全由 itemtrigger 数据包承担，与 `iaftrigger` / `fntrigger` 同构。

## 二、源码调研结论

SWIAF 架构清晰，特效 / 克制分离，全部是 `BetterWeaponTrait.onHitEntity`（void，`IMeleeTraitCallback` 接口方法）：

| trait 类别 | trait 类 | 内容 |
|---|---|---|
| 特效（火） | `FlamedTrait` | 点燃 + 击退 |
| 特效（冰） | `IcedTrait` | 冰冻（IAF `setFrozen`）+ 减速 |
| 特效（雷） | `ShockedTrait` | 击退 + 落雷 |
| 特效（毒） | `PoisonedTrait` | 中毒（蚁螈毒针，非本模组三元素） |
| 克制 | `FireDragonDamageBonusTrait` | 对火龙（`drown` 伤害源） |
| 克制 | `IceDragonDamageBonusTrait` | 对冰龙（`inFire` 伤害源） |
| 克制 | `NonArthropodDamageBonusTrait` | 非节肢 + 死亡蠕虫 |

材料在 `SpartanFire` 绑定 trait（`SpartanMaterial` 构造传入）：

| 材料 | 特效 trait | 克制 trait |
|---|---|---|
| 火龙骨 | `FLAMED_I` | `ICE_DAMAGE_BONUS_II` |
| 冰龙骨 | `ICED_I` | `FIRE_DAMAGE_BONUS_II` |
| 雷龙骨 | `SHOCKED` | `ICE_I + FIRE_I` |
| 火龙钢 | `FLAMED_II` | — |
| 冰龙钢 | `ICED_II` | — |
| 雷龙钢 | `SHOCKED` | — |
| 蚁螈甲壳 / 毒针 | `POISONED`（毒针） | `NON_ARTHROPOD` |

**调度机制**：特效 trait 的 `onHitEntity` 所有入口收敛到一个点——近战（`SwordBaseItem.hurtEnemy` 遍历 traits 直接调 `getMeleeCallback().onHitEntity`）、远程（`onRangedHitEntity` 转调 `onHitEntity`）、投掷（`releaseUsing` / `hurtEnemy` 遍历）。故一个注入点覆盖 24 种武器类型。

## 三、mixin 方案（三个 `@Inject(cancellable)`）

三个 class mixin 拦截特效 trait 的 `onHitEntity`（`@Inject` at `HEAD`，cancellable）：

1. `FlamedTraitMixin` → `FlamedTrait.onHitEntity`（火特效）
2. `IcedTraitMixin` → `IcedTrait.onHitEntity`（冰特效）
3. `ShockedTraitMixin` → `ShockedTrait.onHitEntity`（雷特效）

开关 `trigger.swiafTrigger.useVanillaFire / Ice / Lightning`（默认 `false`）：`false` = 拦截（cancel 不执行特效）、`true` = 还原 SWIAF 源特效。

## 四、关键技术点

1. **拦截方式选型：`@Inject(cancellable)` 而非 `@Overwrite`**：
   - `onHitEntity` 是 void、纯特效、无返回值语义、无 Combo / 耐久混入（克制在隔壁 trait 类），故 `HEAD` cancel 干净利落，无需复制特效逻辑。
   - 对照 IAF / FN：`hurtEnemy` 是 boolean（返回值 = 耐久语义）+ FN 混 Combo，`@Inject(cancellable)` cancel 会破坏返回值 / 吞 Combo，才被迫 `@Overwrite` 精确保留。
   - 原则：非必要不用 `@Overwrite`；`@Overwrite` 是架构不清晰、`@Inject` 拦不干净时的兜底。

2. **`remap = false`**：`onHitEntity` 是 `IMeleeTraitCallback` 接口方法（Spartan Weaponry 核心的第三方方法），非原版 searge 方法。

3. **门控一层 `defaultRequire: 0`**（对照 FN 三层）：
   - `@Inject` 方法体只引用本模组配置 + `CallbackInfo`，零第三方特效类引用（原特效逻辑如 IAF 的 `EntityDataProvider` / `ServerEvents` 都在原方法体里，cancel 不复制），故无需 FN 的门面隔离 + `ModList` 门控。
   - 未装 SWIAF → target 类（`FlamedTrait` 等）缺失 → 静默跳过。

4. **mixin 类 `extends BetterWeaponTrait`**：SWIAF 特效 trait 的超类是 `BetterWeaponTrait`，mixin 类需 extends 并匹配构造器（`WeaponTrait.TraitQuality` 嵌套枚举）。

## 五、只拦特效不拦伤害

- 对龙克制 trait（FireDragon / IceDragon / NonArthropod DamageBonus）不碰。
- 中毒 trait（蚁螈毒针）非本模组三元素，不拦。

## 六、Mixin 基建

- 与 iaf / fn 各自独立一份 mixin 配置：`elementcombat-swiaf.mixins.json`（`package = ...swiaftrigger.mixin`，3 个 mixin，`defaultRequire: 0`）。
- 共享 refmap `elementcombat.refmap.json`、插件（`org.spongepowered.mixin` 0.7.+）/ processor（0.8.5）。

## 七、未来规划（暂不实施）

- **数据包配置**：斯巴达武器类型多（24 种），龙血骨 / 龙钢材料对应的物品 ID 待梳理后，再为 SWIAF 龙武器配置 itemtrigger 数据包（对应元素 level）。
- 与 iaf / fn 同理，未来将 swiaftrigger 拆独立 addon（mixin + 数据包 + 开关一起迁）。
