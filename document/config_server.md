# Element Combat 服务端配置

配置文件：`config/elementcombat-common.toml`（COMMON）—— 服务端数值、机制，按业务领域分组（AN 架构）。

> 服务端逻辑只读此文件，不跨端同步。

---

## `[reaction]` 反应引擎

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 元素反应总开关 | `true` | — |
| `baseDamage` | 反应基础伤害 | `10.0` | `0.0 ~ 1000.0` |
| `reactionBaseDuration` | 反应标记基础时长（tick，充当冷却） | `40` | `1 ~ 1200` |
| `cooldownPerLevel` | 反应冷却每级增量系数 | `0.5` | `0.0 ~ 10.0` |
| `syncDistance` | 反应特效粒子同步半径（格，只向该范围内玩家发包） | `64.0` | `8.0 ~ 256.0` |

---

## `[element.lightning]` 雷元素（闪电链）

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `searchRange` | 搜索半径上限（格） | `14` | `1 ~ 48` |
| `searchRangeBase` | 半径起始值（格） | `8` | `1 ~ 48` |
| `rangePerLevel` | 每级半径成长（格） | `2` | `0 ~ 16` |
| `maxTargets` | 目标数上限 | `9` | `1 ~ 32` |
| `maxTargetsBase` | 目标数起始值 | `6` | `1 ~ 32` |
| `targetsPerLevel` | 每级目标数成长 | `1` | `0 ~ 16` |
| `maxLevel` | 元素攻击最大等级（1 起） | `3` | `1 ~ 10` |
| `centerDamage` | 中心目标伤害 | `5.0` | `0.0 ~ 100.0` |
| `chainDamageBase` | 链式基础伤害 | `4.0` | `0.0 ~ 100.0` |
| `chainDamageDecay` | 链式伤害逐级递减比例 | `0.125` | `0.0 ~ 1.0` |
| `cooldown` | 闪电链触发冷却（tick），平衡 AOE 频率。下限 4（=200ms）为硬边界（设置过低会反复链到附近目标，造成无限伤害循环） | `10` | `4 ~ 200` |
| `syncDistance` | 粒子同步半径（格） | `64.0` | `8.0 ~ 256.0` |
| `useVanillaLightning` | 是否使用原版雷击（`false`=魔法电） | `false` | — |
| `magicCreeperConversion` | 魔法电是否把苦力怕转闪电苦力怕 | `true` | — |
| `chainKillCredit` | 魔法电模式下链式伤害是否归属攻击者（`true`=拉仇恨+算击杀+掉经验/掉落，默认；`false`=无） | `true` | — |
| `immobilize` | 感电是否定身（`true` = 定身；`false` = 仅作反应标记，此时击退才生效） | `true` | — |
| `knockbackBase` | 闪电链击退基础强度（中心 + 链式统一，方向远离攻击者，`0` = 不击退；需 `immobilize = false` 生效） | `0.0` | `0.0 ~ 10.0` |
| `chainExcludePassive` | 闪电链是否排除被动生物（`false` = 链到所有生物；`true` = 只链到敌对与中立，即 `Enemy` 或 `NeutralMob`） | `false` | — |

---

## `[element.fire]` 火元素

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `maxLevel` | 元素攻击最大等级（1 起） | `3` | `1 ~ 10` |
| `burnDuration` | 燃烧基础时长（秒） | `5.0` | `0.0 ~ 120.0` |
| `centerDamage` | 火元素基础伤害 | `5.0` | `0.0 ~ 100.0` |
| `knockbackBase` | 击退基础强度（0 = 不击退） | `1.5` | `0.0 ~ 10.0` |

---

## `[element.ice]` 冰元素

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `maxLevel` | 元素攻击最大等级（1 起） | `3` | `1 ~ 10` |
| `slowDuration` | 缓慢/挖掘疲劳基础时长（tick） | `200` | `1 ~ 1200` |
| `slowAmplifier` | 缓慢/挖掘疲劳等级（2 = III 级） | `2` | `0 ~ 10` |
| `centerDamage` | 冰元素基础伤害 | `5.0` | `0.0 ~ 100.0` |

---

## `[combat]` 战斗（公共）

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `elementMarkerDuration` | 元素状态标记统一时长（tick） | `60` | `1 ~ 1200` |
| `levelMultiplier` | 攻击每级强度增量系数（0.25 = 每级 +25%） | `0.25` | `0.0 ~ 10.0` |
| `knockbackBase` | 全局击退系数（所有元素击退统一缩放） | `1.0` | `0.0 ~ 10.0` |

---

## `[trigger]` 触发器

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 触发器总开关（关闭后所有触发方式均不生效） | `true` | — |
| `playerOnly` | 是否仅玩家可触发元素攻击（`false` = 所有活体实体均可触发；`true` = 仅玩家，元素攻击为玩家专属技能） | `false` | — |

---

## `[trigger.effectTrigger]` 效果触发

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 效果触发开关（攻击者持有对应触发效果时触发元素） | `true` | — |
| `fire_attack_enable` | 火元素攻击药水（基础，粗制药水 + 岩浆块）酿造配方开关 | `true` | — |
| `fire_attack_long_enable` | 火元素攻击药水（长时，红石粉）酿造配方开关 | `true` | — |
| `fire_attack_strong_enable` | 火元素攻击药水（强效，萤石粉）酿造配方开关 | `true` | — |
| `ice_attack_enable` | 冰元素攻击药水（基础，粗制药水 + 蓝冰）酿造配方开关 | `true` | — |
| `ice_attack_long_enable` | 冰元素攻击药水（长时，红石粉）酿造配方开关 | `true` | — |
| `ice_attack_strong_enable` | 冰元素攻击药水（强效，萤石粉）酿造配方开关 | `true` | — |
| `lightning_attack_enable` | 雷元素攻击药水（基础，粗制药水 + 紫水晶块）酿造配方开关 | `true` | — |
| `lightning_attack_long_enable` | 雷元素攻击药水（长时，红石粉）酿造配方开关 | `true` | — |
| `lightning_attack_strong_enable` | 雷元素攻击药水（强效，萤石粉）酿造配方开关 | `true` | — |

---

## `[trigger.itemTrigger]` 物品触发

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 物品触发开关（攻击者手持对应触发物品时触发元素） | `true` | — |

---

## `[trigger.enchantTrigger]` 附魔触发

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 附魔触发开关（攻击者主手武器持有对应元素攻击附魔时触发元素） | `true` | — |

---

## `[trigger.tic3Trigger]` 匠魂 3 能力触发

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `enabled` | 能力触发开关（攻击者主手武器持有对应元素攻击能力时触发元素） | `true` | — |

---

## `[trigger.iafTrigger]` 冰火传说拦截（触发兼容层）

> 拦截冰火传说（IAF）龙武器默认特效；`false` = 拦截（由本模组元素攻击接管），`true` = 还原 IAF 源特效。
> 仅特效受开关控制，克制伤害 / 银蚁螈额外伤害 / 耐久不受影响。

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `useVanillaFire` | 是否还原 IAF 火元素武器默认特效（点燃 + 击退） | `false` | — |
| `useVanillaIce` | 是否还原 IAF 冰元素武器默认特效（冰冻 + 减速 + 击退） | `false` | — |
| `useVanillaLightning` | 是否还原 IAF 雷元素武器默认特效（落雷 + 击退） | `false` | — |

---

## `[trigger.fnTrigger]` 被遗忘的双截棍拦截（触发兼容层）

> 拦截被遗忘的双截棍（FN）龙双截棍默认特效；`false` = 拦截（由本模组元素攻击接管），`true` = 还原 FN 源特效。
> Combo 连击逻辑与对龙克制伤害不受开关影响；雷对龙克制（+4）内联在闪电链里，随闪电链被迫整体拦截。

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `useVanillaFire` | 是否还原 FN 火元素双截棍默认特效 | `false` | — |
| `useVanillaIce` | 是否还原 FN 冰元素双截棍默认特效 | `false` | — |
| `useVanillaLightning` | 是否还原 FN 雷元素双截棍默认特效 | `false` | — |

---

## `[trigger.swiafTrigger]` 斯巴达武器冰火传说拦截（触发兼容层）

> 拦截斯巴达的武器：冰火传说（SWIAF）龙武器默认特效 trait；`false` = 拦截（由本模组元素攻击接管），`true` = 还原 SWIAF 源特效。
> 只拦火 / 冰 / 雷特效 trait；中毒 trait 与对龙克制 trait 不拦。

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `useVanillaFire` | 是否还原 SWIAF 火元素武器默认特效（点燃 + 击退） | `false` | — |
| `useVanillaIce` | 是否还原 SWIAF 冰元素武器默认特效（冰冻 + 减速） | `false` | — |
| `useVanillaLightning` | 是否还原 SWIAF 雷元素武器默认特效（击退 + 落雷） | `false` | — |
