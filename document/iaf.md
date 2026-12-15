# 冰火传说联动（Ice and Fire）

> 可选联动：装了冰火传说启用「拦截默认元素特效」，不装也能玩。
> 本文档记录源码调研结论与 mixin 实现方案，作为开发依据。
> 仅供参考。

## 一、目标与背景

1. **目标**：冰火传说的龙武器自带默认元素特效（火龙 = 点燃 + 击退、冰龙 = 冰冻 + 减速、电龙 = 召唤落雷）。
    - 本模组通过 itemtrigger 数据包给这些武器配元素攻击后，会产生「特效重复」。
    - 故用 mixin 拦截冰火传说的默认特效，让本模组元素攻击（`onHit` 自带伤害 + 特效）接管。

2. **定位**：`trigger/iaftrigger` 是「触发兼容层」——不实现 `ITrigger`、零触发逻辑，只做拦截；
    - 元素攻击触发完全由 itemtrigger 数据包承担，两者运行时通过同一武器 id 碰头、代码零耦合。

---

## 二、源码调研结论

冰火传说（1.20.1，2.1.13）带元素特效的龙武器分**两套**，特效写在**两个不同地方**（非统一特效方法）：

| 套 | 物品 | 特效位置 | 判定 |
|---|---|---|---|
| 龙钢（Dragonsteel） | 剑/斧/镐/锹/锄 × 火/冰/电 | `DragonSteelOverrides.hurtEnemy`（interface default） | `tier` 三种龙钢 |
| 元素龙骨剑（Dragonbone） | 火/冰/电 3 把剑 | `ItemAlchemySword.hurtEnemy`（直接内联重写） | `this` 三把元素龙骨剑 |

- **龙钢**：5 工具都 `implements DragonSteelOverrides`，特效收敛到接口 default 方法；`super.hurtEnemy`（耐久）在 `ItemModXxx` 里单独一行，与特效天然分离。
- **元素龙骨剑**：`ItemAlchemySword extends SwordItem`，特效 + 对龙克制伤害 + 耐久（`super`）都内联在同一个 `hurtEnemy` 里。
- 银 / 蚁螈 / 铜 / 普通龙骨 / 恐惧等武器无元素特效（银 / 蚁螈只有额外伤害），不在拦截范围。

---

## 三、mixin 方案（两个点）

1. `DragonSteelOverridesMixin`：
    - mixin 到接口 default `hurtEnemy`，`@Overwrite(remap = false)` 整体重写。
    - 保留银 / 蚁螈额外伤害；三种龙钢特效（点燃 / 冰冻 / 落雷 / 击退）是否还原由开关控制（默认拦截）。
    - 耐久在 `ItemModXxx` 另一行，天然保留。

2. `ItemAlchemySwordMixin`：
    - mixin 到 `hurtEnemy`，`@Overwrite` 整体重写。
    - 保留对龙克制伤害；默认特效（点燃 / 冰冻 / 减速 / 落雷 / 击退）是否还原由开关控制（默认拦截）。
    - 末尾 `super.hurtEnemy` 保留耐久。

3. 门控：
    - 删 `IafMixinPlugin`，改用 `elementcombat-iaf.mixins.json` 的 `defaultRequire: 0`（Mixin 官方可选 target 机制）：
    - 未装冰火传说时 target 类缺失 → 静默跳过，mixin 类不加载（防 NoClassDefFoundError）。
    - 不碰 `ModList`，规避 mixin 阶段 `ModList.get()` 为 null 的时序 NPE。

4. 特效还原开关：
    - 配置 `trigger.iafTrigger.useVanillaFire / useVanillaIce / useVanillaLightning`（默认 `false`）。
    - `false` = 拦截（现状，由本模组元素攻击接管）；`true` = 还原 IAF 源特效。
    - 开关只切「特效」，不切「伤害」：对龙克制伤害、银蚁螈额外伤害、耐久均不受开关影响，仍只受 IAF 自身 `IafConfig.dragonWeaponXxxAbility` 控制。
    - 与第 3 点「门控」正交：门控 = 加载期（`defaultRequire: 0`，决定装没装 IAF）；开关 = 运行期（`useVanillaXxx`，决定拦不拦）。

### 兼容性提示

本模组通过 mixin 重写了冰火传说的 `DragonSteelOverrides.hurtEnemy` 与 `ItemAlchemySword.hurtEnemy` 两个方法，并剥离了（可配置还原，但不解决兼容性问题）龙武器的默认特效（点燃 / 冰冻 / 落雷 / 击退）。因此：

1. 其他**同样 `@Overwrite` 这两个方法**的模组（如 [spartanfireextras](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-spartan-weaponry-extras) 也 overwrite 相同方法）与本模组同装时，会因 overwrite 冲突崩溃；
2. 其他**依赖冰火龙武器默认特效**的模组：
    - 其依赖该默认特效的逻辑会**静默失效**（检测不到特效、不触发）。
    - **不会崩溃，也不影响冰火龙武器本身的伤害 / 耐久 / 克制**，默认仅剥离默认特效（可由 `trigger.iafTrigger` 开关还原）并交由本模组元素攻击接管。
    - 也就是说：只剥离默认攻击特效（且由我们接管）→ 武器伤害/耐久/克制全保留 → 不闪退不 NPE；
    - 只有「另一模组也 @Overwrite 同一方法」才会硬崩溃。

3. 引入此类模组时需慎重评估兼容性。

---

## 四、关键技术点

1. **mixin 到 interface default 方法**：
    - `DragonSteelOverridesMixin` 声明为 `interface DragonSteelOverridesMixin<T extends TieredItem> extends DragonSteelOverrides<T>`，通过 `extends` 继承目标接口的 default 方法（`getAttackDamage` / `isDragonsteelFire/Ice/Lightning`），在 `@Overwrite` 的 `hurtEnemy` 里直接调用。
    - **坑**：不能用抽象方法声明（如 `boolean isDragonsteelFire(Tier tier);`）来「引用」目标接口的 default 方法——Mixin 会把它覆盖成 abstract，导致目标接口**其他未被 @Overwrite 的 default 方法**（如 `appendHoverText`）调用它时抛 `AbstractMethodError`（实现类未实现这个被改成 abstract 的方法）。必须用 `extends` 继承，而非抽象声明。

2. **`remap = false`**：
    - `DragonSteelOverrides.hurtEnemy` 是冰火传说自有接口方法（签名含 `TieredItem`），
    - 非重写原版方法，不在原版 searge 映射表，故 `@Overwrite` 加 `remap = false`。

3. **`@author` / `@reason`**：
    - `@Overwrite` 必须带 Javadoc `@author` + `@reason`，否则 Mixin 编译告警。

4. **保留逻辑**：
    - 银对亡灵 +3、蚁螈非节肢 / 死亡蠕虫 +5（龙钢）；
    - 火→冰龙 +13.5、冰→火龙 +13.5、电→火龙/冰龙 +9.5（元素龙骨剑，仍受 `IafConfig` 开关控制）。
    - 耐久由 `super.hurtEnemy` 保留（龙钢在 `ItemModXxx` 另一行，龙骨剑在末尾 `super`）。

---

## 五、已解决事项

1. 如果用 HEAD cancel 方案会连「对龙克制额外伤害」（火对冰龙 +13.5、冰对火龙 +13.5、电对龙 +9.5）一并拦掉；
2. 改为 `@Overwrite` 后，克制伤害在重写的方法体内显式保留，只删默认特效，符合「只拦特效不拦伤害」的约束。

---

## 六、Mixin 基建

- 插件：`org.spongepowered.mixin` 0.7.+（buildscript classpath + plugins）+ `org.spongepowered:mixin:0.8.5:processor`（annotationProcessor）。
- 配置：`elementcombat-iaf.mixins.json`（package = `...trigger.iaftrigger.mixin` + mixins 列表 + refmap + `defaultRequire: 0`）。
- 注册：jar manifest `MixinConfigs` 属性（Forge 1.20.1 自动加载）。
- run 配置已预留 `mixin.env.remapRefMap` / `refMapRemappingFile`（原为 Architectury 加）。

---

## 七、门控为何不用 `ModList.isLoaded`

同为「可选联动」，匠魂3 与冰火传说的门控方式不同，源于门控发生的时机不同：

| 联动 | 门控位置 | 时机 | 能否用 `ModList.isLoaded` |
|---|---|---|---|
| 匠魂3 | `TriggerInit`（运行时注册能力/触发器） | Forge 初始化完成后 | 能（`ModList` 已就绪） |
| 冰火传说 | mixin 配置解析阶段 | 早于 `ModList` 初始化 | 不能（`ModList.get()` 为 null，会 NPE） |

- 冰火传说是纯 mixin 联动（无运行时代码），门控只能发生在 mixin 处理阶段；此时 Forge 的 `ModList` 尚未构建，`ModList.get()` 返回 null，`ModList.get().isLoaded(...)` 直接 NPE 崩溃。
- 故改用 Mixin 官方的 `defaultRequire: 0`：target 类缺失时静默跳过，既不依赖 `ModList`，也能防 NoClassDefFoundError。

---

## 八、未来规划（暂不实施）

### 目标
- 将 `iaftrigger` 从主模组拆分为独立 addon，定位为「本模组 × 冰火传说」的联动附属（类似 spartanfireextras 之于 Spartan Weaponry）。

### 迁移项
- 两个 mixin：`DragonSteelOverridesMixin` / `ItemAlchemySwordMixin`；
- `elementcombat-iaf.mixins.json`（含 `defaultRequire: 0` 门控）；
- IAF 的 `compileOnly` 依赖 + `mods.toml` 弱依赖声明（移到 addon 的构建文件）；
- 给 IAF 武器配元素攻击的 itemtrigger 数据包 JSON（可选，写在哪里都一样）
- 与主模组的版本对应关系。

### 意义
- 模组 jar 更纯粹、无 IAF 痕迹；用户自主决定是否安装联动。

### 注意
- 拆 addon **不解决** 与类似 spartanfireextras 模组的 `@Overwrite` 冲突（详细见：`第二章`），只是让「二选一」更明确。

---

## 九、联动数据包配置（默认）

为龙武器配置元素攻击的 itemtrigger 数据包，位于 `data/elementcombat/itemtrigger/`，文件名 `iceandfire_<物品ID>.json`。数据包作者可用 **同名文件** 覆盖默认配置。

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 龙炎骨血剑 | `iceandfire_dragonbone_sword_fire.json` | `iceandfire:dragonbone_sword_fire` | fire | 1 |
| 龙霜骨血剑 | `iceandfire_dragonbone_sword_ice.json` | `iceandfire:dragonbone_sword_ice` | ice | 1 |
| 龙霆骨血剑 | `iceandfire_dragonbone_sword_lightning.json` | `iceandfire:dragonbone_sword_lightning` | lightning | 1 |
| 龙炎钢剑 | `iceandfire_dragonsteel_fire_sword.json` | `iceandfire:dragonsteel_fire_sword` | fire | 2 |
| 龙炎钢斧 | `iceandfire_dragonsteel_fire_axe.json` | `iceandfire:dragonsteel_fire_axe` | fire | 2 |
| 龙炎钢镐 | `iceandfire_dragonsteel_fire_pickaxe.json` | `iceandfire:dragonsteel_fire_pickaxe` | fire | 2 |
| 龙炎钢锹 | `iceandfire_dragonsteel_fire_shovel.json` | `iceandfire:dragonsteel_fire_shovel` | fire | 2 |
| 龙炎钢锄 | `iceandfire_dragonsteel_fire_hoe.json` | `iceandfire:dragonsteel_fire_hoe` | fire | 2 |
| 龙霜钢剑 | `iceandfire_dragonsteel_ice_sword.json` | `iceandfire:dragonsteel_ice_sword` | ice | 2 |
| 龙霜钢斧 | `iceandfire_dragonsteel_ice_axe.json` | `iceandfire:dragonsteel_ice_axe` | ice | 2 |
| 龙霜钢镐 | `iceandfire_dragonsteel_ice_pickaxe.json` | `iceandfire:dragonsteel_ice_pickaxe` | ice | 2 |
| 龙霜钢锹 | `iceandfire_dragonsteel_ice_shovel.json` | `iceandfire:dragonsteel_ice_shovel` | ice | 2 |
| 龙霜钢锄 | `iceandfire_dragonsteel_ice_hoe.json` | `iceandfire:dragonsteel_ice_hoe` | ice | 2 |
| 龙霆钢剑 | `iceandfire_dragonsteel_lightning_sword.json` | `iceandfire:dragonsteel_lightning_sword` | lightning | 2 |
| 龙霆钢斧 | `iceandfire_dragonsteel_lightning_axe.json` | `iceandfire:dragonsteel_lightning_axe` | lightning | 2 |
| 龙霆钢镐 | `iceandfire_dragonsteel_lightning_pickaxe.json` | `iceandfire:dragonsteel_lightning_pickaxe` | lightning | 2 |
| 龙霆钢锹 | `iceandfire_dragonsteel_lightning_shovel.json` | `iceandfire:dragonsteel_lightning_shovel` | lightning | 2 |
| 龙霆钢锄 | `iceandfire_dragonsteel_lightning_hoe.json` | `iceandfire:dragonsteel_lightning_hoe` | lightning | 2 |

> 武器变体咋这么多啊啊啊啊啊！(╯‵□′)╯︵┻━┻
> ┳━┳ ノ( ゜-゜ノ)

---

## 十、设计取舍：为何不在 `hurtEnemy` 内注入触发

> 详情可参考：technical_issues 第四十三条

`@Overwrite` 已完全掌控 `hurtEnemy`，理论上可直接手动注入元素触发（`ElementRegistry.get` → 调 `onHit`）。但结论是**不做**，原因：

1. **伤害受无敌帧约束**：
    - `hurtEnemy` 在基础伤害结算后调用，此时目标已处于无敌帧，`hurt()` 会被吞；
    - 伤害必须在攻击事件（`LivingHurtEvent`）里 `setAmount`（伤害结算前叠加）才有效。

2. **特效 / 标记不受此约束**：
    - 可在 `hurtEnemy` 内注入（不涉及对目标造成伤害）。

3. **但「纯特效」场景现有架构已覆盖**：
    把中心伤害 0 + 反应伤害 0 都关掉，就是「纯特效 + 标记 + 反应影响」；
    而这一点用**数据包 + 配置**一行不改就能达成，`hurtEnemy` 注入无独立价值。

结论：

1. mixin 只拦截默认特效，触发交给数据包 + 配置表达。
2. 要不要伤害、要不要特效这类平衡问题，留给配置（中心伤害 / 反应伤害可分别关闭）去表达，而非写死进 mixin。
