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

## 七、联动数据包配置（默认）

为龙武器配置元素攻击的 itemtrigger 数据包，位于 `data/elementcombat/itemtrigger/`，文件名 `spartanfire_<物品ID>.json`。数据包作者可用 **同名文件** 覆盖默认配置。

物品 id 规则：`spartanfire:<材料名>_<武器类型>`，共 6 材料 × 24 类型 = **144 个**。等级映射对齐 IAF：龙血骨（dragon_bone）level 1、龙钢（dragonsteel）level 2。下表按武器类型分组，每张子表 6 个材料变体。

### 锤（battle_hammer）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血锤 | `spartanfire_flamed_dragon_bone_battle_hammer.json` | `spartanfire:flamed_dragon_bone_battle_hammer` | fire | 1 |
| 龙炎钢锤 | `spartanfire_fire_dragonsteel_battle_hammer.json` | `spartanfire:fire_dragonsteel_battle_hammer` | fire | 2 |
| 龙霜骨血锤 | `spartanfire_iced_dragon_bone_battle_hammer.json` | `spartanfire:iced_dragon_bone_battle_hammer` | ice | 1 |
| 龙霜钢锤 | `spartanfire_ice_dragonsteel_battle_hammer.json` | `spartanfire:ice_dragonsteel_battle_hammer` | ice | 2 |
| 龙霆骨血锤 | `spartanfire_lightning_dragon_bone_battle_hammer.json` | `spartanfire:lightning_dragon_bone_battle_hammer` | lightning | 1 |
| 龙霆钢锤 | `spartanfire_lightning_dragonsteel_battle_hammer.json` | `spartanfire:lightning_dragonsteel_battle_hammer` | lightning | 2 |

### 战斧（battleaxe）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血战斧 | `spartanfire_flamed_dragon_bone_battleaxe.json` | `spartanfire:flamed_dragon_bone_battleaxe` | fire | 1 |
| 龙炎钢战斧 | `spartanfire_fire_dragonsteel_battleaxe.json` | `spartanfire:fire_dragonsteel_battleaxe` | fire | 2 |
| 龙霜骨血战斧 | `spartanfire_iced_dragon_bone_battleaxe.json` | `spartanfire:iced_dragon_bone_battleaxe` | ice | 1 |
| 龙霜钢战斧 | `spartanfire_ice_dragonsteel_battleaxe.json` | `spartanfire:ice_dragonsteel_battleaxe` | ice | 2 |
| 龙霆骨血战斧 | `spartanfire_lightning_dragon_bone_battleaxe.json` | `spartanfire:lightning_dragon_bone_battleaxe` | lightning | 1 |
| 龙霆钢战斧 | `spartanfire_lightning_dragonsteel_battleaxe.json` | `spartanfire:lightning_dragonsteel_battleaxe` | lightning | 2 |

### 回旋镖（boomerang）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血回旋镖 | `spartanfire_flamed_dragon_bone_boomerang.json` | `spartanfire:flamed_dragon_bone_boomerang` | fire | 1 |
| 龙炎钢回旋镖 | `spartanfire_fire_dragonsteel_boomerang.json` | `spartanfire:fire_dragonsteel_boomerang` | fire | 2 |
| 龙霜骨血回旋镖 | `spartanfire_iced_dragon_bone_boomerang.json` | `spartanfire:iced_dragon_bone_boomerang` | ice | 1 |
| 龙霜钢回旋镖 | `spartanfire_ice_dragonsteel_boomerang.json` | `spartanfire:ice_dragonsteel_boomerang` | ice | 2 |
| 龙霆骨血回旋镖 | `spartanfire_lightning_dragon_bone_boomerang.json` | `spartanfire:lightning_dragon_bone_boomerang` | lightning | 1 |
| 龙霆钢回旋镖 | `spartanfire_lightning_dragonsteel_boomerang.json` | `spartanfire:lightning_dragonsteel_boomerang` | lightning | 2 |

### 匕首（dagger）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血匕首 | `spartanfire_flamed_dragon_bone_dagger.json` | `spartanfire:flamed_dragon_bone_dagger` | fire | 1 |
| 龙炎钢匕首 | `spartanfire_fire_dragonsteel_dagger.json` | `spartanfire:fire_dragonsteel_dagger` | fire | 2 |
| 龙霜骨血匕首 | `spartanfire_iced_dragon_bone_dagger.json` | `spartanfire:iced_dragon_bone_dagger` | ice | 1 |
| 龙霜钢匕首 | `spartanfire_ice_dragonsteel_dagger.json` | `spartanfire:ice_dragonsteel_dagger` | ice | 2 |
| 龙霆骨血匕首 | `spartanfire_lightning_dragon_bone_dagger.json` | `spartanfire:lightning_dragon_bone_dagger` | lightning | 1 |
| 龙霆钢匕首 | `spartanfire_lightning_dragonsteel_dagger.json` | `spartanfire:lightning_dragonsteel_dagger` | lightning | 2 |

### 凸缘钉头锤（flanged_mace）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血凸缘钉头锤 | `spartanfire_flamed_dragon_bone_flanged_mace.json` | `spartanfire:flamed_dragon_bone_flanged_mace` | fire | 1 |
| 龙炎钢凸缘钉头锤 | `spartanfire_fire_dragonsteel_flanged_mace.json` | `spartanfire:fire_dragonsteel_flanged_mace` | fire | 2 |
| 龙霜骨血凸缘钉头锤 | `spartanfire_iced_dragon_bone_flanged_mace.json` | `spartanfire:iced_dragon_bone_flanged_mace` | ice | 1 |
| 龙霜钢凸缘钉头锤 | `spartanfire_ice_dragonsteel_flanged_mace.json` | `spartanfire:ice_dragonsteel_flanged_mace` | ice | 2 |
| 龙霆骨血凸缘钉头锤 | `spartanfire_lightning_dragon_bone_flanged_mace.json` | `spartanfire:lightning_dragon_bone_flanged_mace` | lightning | 1 |
| 龙霆钢凸缘钉头锤 | `spartanfire_lightning_dragonsteel_flanged_mace.json` | `spartanfire:lightning_dragonsteel_flanged_mace` | lightning | 2 |

### 长戈（glaive）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血长戈 | `spartanfire_flamed_dragon_bone_glaive.json` | `spartanfire:flamed_dragon_bone_glaive` | fire | 1 |
| 龙炎钢长戈 | `spartanfire_fire_dragonsteel_glaive.json` | `spartanfire:fire_dragonsteel_glaive` | fire | 2 |
| 龙霜骨血长戈 | `spartanfire_iced_dragon_bone_glaive.json` | `spartanfire:iced_dragon_bone_glaive` | ice | 1 |
| 龙霜钢长戈 | `spartanfire_ice_dragonsteel_glaive.json` | `spartanfire:ice_dragonsteel_glaive` | ice | 2 |
| 龙霆骨血长戈 | `spartanfire_lightning_dragon_bone_glaive.json` | `spartanfire:lightning_dragon_bone_glaive` | lightning | 1 |
| 龙霆钢长戈 | `spartanfire_lightning_dragonsteel_glaive.json` | `spartanfire:lightning_dragonsteel_glaive` | lightning | 2 |

### 大剑（greatsword）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血大剑 | `spartanfire_flamed_dragon_bone_greatsword.json` | `spartanfire:flamed_dragon_bone_greatsword` | fire | 1 |
| 龙炎钢大剑 | `spartanfire_fire_dragonsteel_greatsword.json` | `spartanfire:fire_dragonsteel_greatsword` | fire | 2 |
| 龙霜骨血大剑 | `spartanfire_iced_dragon_bone_greatsword.json` | `spartanfire:iced_dragon_bone_greatsword` | ice | 1 |
| 龙霜钢大剑 | `spartanfire_ice_dragonsteel_greatsword.json` | `spartanfire:ice_dragonsteel_greatsword` | ice | 2 |
| 龙霆骨血大剑 | `spartanfire_lightning_dragon_bone_greatsword.json` | `spartanfire:lightning_dragon_bone_greatsword` | lightning | 1 |
| 龙霆钢大剑 | `spartanfire_lightning_dragonsteel_greatsword.json` | `spartanfire:lightning_dragonsteel_greatsword` | lightning | 2 |

### 骨戟（halberd）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血骨戟 | `spartanfire_flamed_dragon_bone_halberd.json` | `spartanfire:flamed_dragon_bone_halberd` | fire | 1 |
| 龙炎钢骨戟 | `spartanfire_fire_dragonsteel_halberd.json` | `spartanfire:fire_dragonsteel_halberd` | fire | 2 |
| 龙霜骨血骨戟 | `spartanfire_iced_dragon_bone_halberd.json` | `spartanfire:iced_dragon_bone_halberd` | ice | 1 |
| 龙霜钢骨戟 | `spartanfire_ice_dragonsteel_halberd.json` | `spartanfire:ice_dragonsteel_halberd` | ice | 2 |
| 龙霆骨血骨戟 | `spartanfire_lightning_dragon_bone_halberd.json` | `spartanfire:lightning_dragon_bone_halberd` | lightning | 1 |
| 龙霆钢骨戟 | `spartanfire_lightning_dragonsteel_halberd.json` | `spartanfire:lightning_dragonsteel_halberd` | lightning | 2 |

### 强化重弩（heavy_crossbow）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血强化重弩 | `spartanfire_flamed_dragon_bone_heavy_crossbow.json` | `spartanfire:flamed_dragon_bone_heavy_crossbow` | fire | 1 |
| 龙炎钢强化重弩 | `spartanfire_fire_dragonsteel_heavy_crossbow.json` | `spartanfire:fire_dragonsteel_heavy_crossbow` | fire | 2 |
| 龙霜骨血强化重弩 | `spartanfire_iced_dragon_bone_heavy_crossbow.json` | `spartanfire:iced_dragon_bone_heavy_crossbow` | ice | 1 |
| 龙霜钢强化重弩 | `spartanfire_ice_dragonsteel_heavy_crossbow.json` | `spartanfire:ice_dragonsteel_heavy_crossbow` | ice | 2 |
| 龙霆骨血强化重弩 | `spartanfire_lightning_dragon_bone_heavy_crossbow.json` | `spartanfire:lightning_dragon_bone_heavy_crossbow` | lightning | 1 |
| 龙霆钢强化重弩 | `spartanfire_lightning_dragonsteel_heavy_crossbow.json` | `spartanfire:lightning_dragonsteel_heavy_crossbow` | lightning | 2 |

### 投枪（javelin）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血投枪 | `spartanfire_flamed_dragon_bone_javelin.json` | `spartanfire:flamed_dragon_bone_javelin` | fire | 1 |
| 龙炎钢投枪 | `spartanfire_fire_dragonsteel_javelin.json` | `spartanfire:fire_dragonsteel_javelin` | fire | 2 |
| 龙霜骨血投枪 | `spartanfire_iced_dragon_bone_javelin.json` | `spartanfire:iced_dragon_bone_javelin` | ice | 1 |
| 龙霜钢投枪 | `spartanfire_ice_dragonsteel_javelin.json` | `spartanfire:ice_dragonsteel_javelin` | ice | 2 |
| 龙霆骨血投枪 | `spartanfire_lightning_dragon_bone_javelin.json` | `spartanfire:lightning_dragon_bone_javelin` | lightning | 1 |
| 龙霆钢投枪 | `spartanfire_lightning_dragonsteel_javelin.json` | `spartanfire:lightning_dragonsteel_javelin` | lightning | 2 |

### 武士刀（katana）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血武士刀 | `spartanfire_flamed_dragon_bone_katana.json` | `spartanfire:flamed_dragon_bone_katana` | fire | 1 |
| 龙炎钢武士刀 | `spartanfire_fire_dragonsteel_katana.json` | `spartanfire:fire_dragonsteel_katana` | fire | 2 |
| 龙霜骨血武士刀 | `spartanfire_iced_dragon_bone_katana.json` | `spartanfire:iced_dragon_bone_katana` | ice | 1 |
| 龙霜钢武士刀 | `spartanfire_ice_dragonsteel_katana.json` | `spartanfire:ice_dragonsteel_katana` | ice | 2 |
| 龙霆骨血武士刀 | `spartanfire_lightning_dragon_bone_katana.json` | `spartanfire:lightning_dragon_bone_katana` | lightning | 1 |
| 龙霆钢武士刀 | `spartanfire_lightning_dragonsteel_katana.json` | `spartanfire:lightning_dragonsteel_katana` | lightning | 2 |

### 骑枪（lance）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血骑枪 | `spartanfire_flamed_dragon_bone_lance.json` | `spartanfire:flamed_dragon_bone_lance` | fire | 1 |
| 龙炎钢骑枪 | `spartanfire_fire_dragonsteel_lance.json` | `spartanfire:fire_dragonsteel_lance` | fire | 2 |
| 龙霜骨血骑枪 | `spartanfire_iced_dragon_bone_lance.json` | `spartanfire:iced_dragon_bone_lance` | ice | 1 |
| 龙霜钢骑枪 | `spartanfire_ice_dragonsteel_lance.json` | `spartanfire:ice_dragonsteel_lance` | ice | 2 |
| 龙霆骨血骑枪 | `spartanfire_lightning_dragon_bone_lance.json` | `spartanfire:lightning_dragon_bone_lance` | lightning | 1 |
| 龙霆钢骑枪 | `spartanfire_lightning_dragonsteel_lance.json` | `spartanfire:lightning_dragonsteel_lance` | lightning | 2 |

### 强化弓（longbow）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血强化弓 | `spartanfire_flamed_dragon_bone_longbow.json` | `spartanfire:flamed_dragon_bone_longbow` | fire | 1 |
| 龙炎钢强化弓 | `spartanfire_fire_dragonsteel_longbow.json` | `spartanfire:fire_dragonsteel_longbow` | fire | 2 |
| 龙霜骨血强化弓 | `spartanfire_iced_dragon_bone_longbow.json` | `spartanfire:iced_dragon_bone_longbow` | ice | 1 |
| 龙霜钢强化弓 | `spartanfire_ice_dragonsteel_longbow.json` | `spartanfire:ice_dragonsteel_longbow` | ice | 2 |
| 龙霆骨血强化弓 | `spartanfire_lightning_dragon_bone_longbow.json` | `spartanfire:lightning_dragon_bone_longbow` | lightning | 1 |
| 龙霆钢强化弓 | `spartanfire_lightning_dragonsteel_longbow.json` | `spartanfire:lightning_dragonsteel_longbow` | lightning | 2 |

### 长剑（longsword）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血长剑 | `spartanfire_flamed_dragon_bone_longsword.json` | `spartanfire:flamed_dragon_bone_longsword` | fire | 1 |
| 龙炎钢长剑 | `spartanfire_fire_dragonsteel_longsword.json` | `spartanfire:fire_dragonsteel_longsword` | fire | 2 |
| 龙霜骨血长剑 | `spartanfire_iced_dragon_bone_longsword.json` | `spartanfire:iced_dragon_bone_longsword` | ice | 1 |
| 龙霜钢长剑 | `spartanfire_ice_dragonsteel_longsword.json` | `spartanfire:ice_dragonsteel_longsword` | ice | 2 |
| 龙霆骨血长剑 | `spartanfire_lightning_dragon_bone_longsword.json` | `spartanfire:lightning_dragon_bone_longsword` | lightning | 1 |
| 龙霆钢长剑 | `spartanfire_lightning_dragonsteel_longsword.json` | `spartanfire:lightning_dragonsteel_longsword` | lightning | 2 |

### 格挡匕首（parrying_dagger）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血格挡匕首 | `spartanfire_flamed_dragon_bone_parrying_dagger.json` | `spartanfire:flamed_dragon_bone_parrying_dagger` | fire | 1 |
| 龙炎钢格挡匕首 | `spartanfire_fire_dragonsteel_parrying_dagger.json` | `spartanfire:fire_dragonsteel_parrying_dagger` | fire | 2 |
| 龙霜骨血格挡匕首 | `spartanfire_iced_dragon_bone_parrying_dagger.json` | `spartanfire:iced_dragon_bone_parrying_dagger` | ice | 1 |
| 龙霜钢格挡匕首 | `spartanfire_ice_dragonsteel_parrying_dagger.json` | `spartanfire:ice_dragonsteel_parrying_dagger` | ice | 2 |
| 龙霆骨血格挡匕首 | `spartanfire_lightning_dragon_bone_parrying_dagger.json` | `spartanfire:lightning_dragon_bone_parrying_dagger` | lightning | 1 |
| 龙霆钢格挡匕首 | `spartanfire_lightning_dragonsteel_parrying_dagger.json` | `spartanfire:lightning_dragonsteel_parrying_dagger` | lightning | 2 |

### 长矛（pike）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血长矛 | `spartanfire_flamed_dragon_bone_pike.json` | `spartanfire:flamed_dragon_bone_pike` | fire | 1 |
| 龙炎钢长矛 | `spartanfire_fire_dragonsteel_pike.json` | `spartanfire:fire_dragonsteel_pike` | fire | 2 |
| 龙霜骨血长矛 | `spartanfire_iced_dragon_bone_pike.json` | `spartanfire:iced_dragon_bone_pike` | ice | 1 |
| 龙霜钢长矛 | `spartanfire_ice_dragonsteel_pike.json` | `spartanfire:ice_dragonsteel_pike` | ice | 2 |
| 龙霆骨血长矛 | `spartanfire_lightning_dragon_bone_pike.json` | `spartanfire:lightning_dragon_bone_pike` | lightning | 1 |
| 龙霆钢长矛 | `spartanfire_lightning_dragonsteel_pike.json` | `spartanfire:lightning_dragonsteel_pike` | lightning | 2 |

### 锤头棍（quarterstaff）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血锤头棍 | `spartanfire_flamed_dragon_bone_quarterstaff.json` | `spartanfire:flamed_dragon_bone_quarterstaff` | fire | 1 |
| 龙炎钢锤头棍 | `spartanfire_fire_dragonsteel_quarterstaff.json` | `spartanfire:fire_dragonsteel_quarterstaff` | fire | 2 |
| 龙霜骨血锤头棍 | `spartanfire_iced_dragon_bone_quarterstaff.json` | `spartanfire:iced_dragon_bone_quarterstaff` | ice | 1 |
| 龙霜钢锤头棍 | `spartanfire_ice_dragonsteel_quarterstaff.json` | `spartanfire:ice_dragonsteel_quarterstaff` | ice | 2 |
| 龙霆骨血锤头棍 | `spartanfire_lightning_dragon_bone_quarterstaff.json` | `spartanfire:lightning_dragon_bone_quarterstaff` | lightning | 1 |
| 龙霆钢锤头棍 | `spartanfire_lightning_dragonsteel_quarterstaff.json` | `spartanfire:lightning_dragonsteel_quarterstaff` | lightning | 2 |

### 迅捷剑（rapier）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血迅捷剑 | `spartanfire_flamed_dragon_bone_rapier.json` | `spartanfire:flamed_dragon_bone_rapier` | fire | 1 |
| 龙炎钢迅捷剑 | `spartanfire_fire_dragonsteel_rapier.json` | `spartanfire:fire_dragonsteel_rapier` | fire | 2 |
| 龙霜骨血迅捷剑 | `spartanfire_iced_dragon_bone_rapier.json` | `spartanfire:iced_dragon_bone_rapier` | ice | 1 |
| 龙霜钢迅捷剑 | `spartanfire_ice_dragonsteel_rapier.json` | `spartanfire:ice_dragonsteel_rapier` | ice | 2 |
| 龙霆骨血迅捷剑 | `spartanfire_lightning_dragon_bone_rapier.json` | `spartanfire:lightning_dragon_bone_rapier` | lightning | 1 |
| 龙霆钢迅捷剑 | `spartanfire_lightning_dragonsteel_rapier.json` | `spartanfire:lightning_dragonsteel_rapier` | lightning | 2 |

### 军刀（saber）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血军刀 | `spartanfire_flamed_dragon_bone_saber.json` | `spartanfire:flamed_dragon_bone_saber` | fire | 1 |
| 龙炎钢军刀 | `spartanfire_fire_dragonsteel_saber.json` | `spartanfire:fire_dragonsteel_saber` | fire | 2 |
| 龙霜骨血军刀 | `spartanfire_iced_dragon_bone_saber.json` | `spartanfire:iced_dragon_bone_saber` | ice | 1 |
| 龙霜钢军刀 | `spartanfire_ice_dragonsteel_saber.json` | `spartanfire:ice_dragonsteel_saber` | ice | 2 |
| 龙霆骨血军刀 | `spartanfire_lightning_dragon_bone_saber.json` | `spartanfire:lightning_dragon_bone_saber` | lightning | 1 |
| 龙霆钢军刀 | `spartanfire_lightning_dragonsteel_saber.json` | `spartanfire:lightning_dragonsteel_saber` | lightning | 2 |

### 镰刀（scythe）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血镰刀 | `spartanfire_flamed_dragon_bone_scythe.json` | `spartanfire:flamed_dragon_bone_scythe` | fire | 1 |
| 龙炎钢镰刀 | `spartanfire_fire_dragonsteel_scythe.json` | `spartanfire:fire_dragonsteel_scythe` | fire | 2 |
| 龙霜骨血镰刀 | `spartanfire_iced_dragon_bone_scythe.json` | `spartanfire:iced_dragon_bone_scythe` | ice | 1 |
| 龙霜钢镰刀 | `spartanfire_ice_dragonsteel_scythe.json` | `spartanfire:ice_dragonsteel_scythe` | ice | 2 |
| 龙霆骨血镰刀 | `spartanfire_lightning_dragon_bone_scythe.json` | `spartanfire:lightning_dragon_bone_scythe` | lightning | 1 |
| 龙霆钢镰刀 | `spartanfire_lightning_dragonsteel_scythe.json` | `spartanfire:lightning_dragonsteel_scythe` | lightning | 2 |

### 长枪（spear）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血长枪 | `spartanfire_flamed_dragon_bone_spear.json` | `spartanfire:flamed_dragon_bone_spear` | fire | 1 |
| 龙炎钢长枪 | `spartanfire_fire_dragonsteel_spear.json` | `spartanfire:fire_dragonsteel_spear` | fire | 2 |
| 龙霜骨血长枪 | `spartanfire_iced_dragon_bone_spear.json` | `spartanfire:iced_dragon_bone_spear` | ice | 1 |
| 龙霜钢长枪 | `spartanfire_ice_dragonsteel_spear.json` | `spartanfire:ice_dragonsteel_spear` | ice | 2 |
| 龙霆骨血长枪 | `spartanfire_lightning_dragon_bone_spear.json` | `spartanfire:lightning_dragon_bone_spear` | lightning | 1 |
| 龙霆钢长枪 | `spartanfire_lightning_dragonsteel_spear.json` | `spartanfire:lightning_dragonsteel_spear` | lightning | 2 |

### 飞刀（throwing_knife）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血飞刀 | `spartanfire_flamed_dragon_bone_throwing_knife.json` | `spartanfire:flamed_dragon_bone_throwing_knife` | fire | 1 |
| 龙炎钢飞刀 | `spartanfire_fire_dragonsteel_throwing_knife.json` | `spartanfire:fire_dragonsteel_throwing_knife` | fire | 2 |
| 龙霜骨血飞刀 | `spartanfire_iced_dragon_bone_throwing_knife.json` | `spartanfire:iced_dragon_bone_throwing_knife` | ice | 1 |
| 龙霜钢飞刀 | `spartanfire_ice_dragonsteel_throwing_knife.json` | `spartanfire:ice_dragonsteel_throwing_knife` | ice | 2 |
| 龙霆骨血飞刀 | `spartanfire_lightning_dragon_bone_throwing_knife.json` | `spartanfire:lightning_dragon_bone_throwing_knife` | lightning | 1 |
| 龙霆钢飞刀 | `spartanfire_lightning_dragonsteel_throwing_knife.json` | `spartanfire:lightning_dragonsteel_throwing_knife` | lightning | 2 |

### 第安战斧（tomahawk）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血第安战斧 | `spartanfire_flamed_dragon_bone_tomahawk.json` | `spartanfire:flamed_dragon_bone_tomahawk` | fire | 1 |
| 龙炎钢第安战斧 | `spartanfire_fire_dragonsteel_tomahawk.json` | `spartanfire:fire_dragonsteel_tomahawk` | fire | 2 |
| 龙霜骨血第安战斧 | `spartanfire_iced_dragon_bone_tomahawk.json` | `spartanfire:iced_dragon_bone_tomahawk` | ice | 1 |
| 龙霜钢第安战斧 | `spartanfire_ice_dragonsteel_tomahawk.json` | `spartanfire:ice_dragonsteel_tomahawk` | ice | 2 |
| 龙霆骨血第安战斧 | `spartanfire_lightning_dragon_bone_tomahawk.json` | `spartanfire:lightning_dragon_bone_tomahawk` | lightning | 1 |
| 龙霆钢第安战斧 | `spartanfire_lightning_dragonsteel_tomahawk.json` | `spartanfire:lightning_dragonsteel_tomahawk` | lightning | 2 |

### 战锤（warhammer）

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血战锤 | `spartanfire_flamed_dragon_bone_warhammer.json` | `spartanfire:flamed_dragon_bone_warhammer` | fire | 1 |
| 龙炎钢战锤 | `spartanfire_fire_dragonsteel_warhammer.json` | `spartanfire:fire_dragonsteel_warhammer` | fire | 2 |
| 龙霜骨血战锤 | `spartanfire_iced_dragon_bone_warhammer.json` | `spartanfire:iced_dragon_bone_warhammer` | ice | 1 |
| 龙霜钢战锤 | `spartanfire_ice_dragonsteel_warhammer.json` | `spartanfire:ice_dragonsteel_warhammer` | ice | 2 |
| 龙霆骨血战锤 | `spartanfire_lightning_dragon_bone_warhammer.json` | `spartanfire:lightning_dragon_bone_warhammer` | lightning | 1 |
| 龙霆钢战锤 | `spartanfire_lightning_dragonsteel_warhammer.json` | `spartanfire:lightning_dragonsteel_warhammer` | lightning | 2 |

> 武器材料和类型咋这么多啊啊啊啊啊！(╯‵□′)╯︵┻━┻(╯‵□′)╯︵┻━┻(╯‵□′)╯︵┻━┻
> ┳━┳ ノ( ゜-゜ノ) ┳━┳ ノ( ゜-゜ノ) ┳━┳ ノ( ゜-゜ノ)

## 八、未来规划（暂不实施）

- 与 iaf / fn 同理，未来将 swiaftrigger 拆独立 addon（mixin + 数据包 + 开关一起迁）。
