# 被遗忘的双截棍联动（Forgotten Nunchakus）

> 可选联动：装了被遗忘的双截棍启用「拦截默认元素特效」，不装也能玩。
> 本文档记录源码调研结论与 mixin 实现方案，作为开发依据。
> 仅供参考。

## 一、目标与背景

1. **目标**：被遗忘的双截棍（FN）的龙双截棍自带默认元素特效（火龙 = 点燃 + 击退、冰龙 = 冰冻 + 减速 + 击退、雷龙 = 闪电链 + 击退）。
    - 本模组通过 itemtrigger 数据包给这些武器配元素攻击后，会产生「特效重复」。
    - 故用 mixin 拦截 FN 的默认特效，让本模组元素攻击（`onHit` 自带伤害 + 特效）接管。

2. **定位**：`trigger/fntrigger` 是「触发兼容层」——不实现 `ITrigger`、零触发逻辑，只做拦截；
    - 元素攻击触发完全由 itemtrigger 数据包承担，两者运行时通过同一武器 id 碰头、代码零耦合。
    - 与 `iaftrigger` 同构，是「触发兼容层」的第二个成员。

---

## 二、源码调研结论

被遗忘的双截棍（1.20.1，1.0.5e）的 3 个龙双截棍（火/冰/雷），特效**各自内联**在各自 class 的 `hurtEnemy`（**非接口 default**，与冰火传说不同），且 `hurtEnemy` 里混着 Combo 连击逻辑：

| 双截棍 | 默认特效（`hurtEnemy` 内） |
|---|---|
| 火龙双截棍 | 点燃 15s + 击退 + 对冰龙 +8（`onFire` 伤害源） |
| 冰龙双截棍 | 冰冻 300t（IAF `setFrozen`）+ 减速 III 300t + 击退 + 对火龙 +8（`drown` 伤害源） |
| 雷龙双截棍 | 小闪电链（伤害 5/4/3/2/1 + 对龙 +4 + 减速）+ 击退 |

- **Combo 连击逻辑**：`ComboValue` / `ComboTimer`（`CommonSidedEvents` + `FNEnchantments.COMBO` 附魔加成），是双截棍核心，必须保留。
- **耐久**：FN 双截棍耐久在 `onLeftClickEntity` 消耗，**不在** `hurtEnemy`，故 `hurtEnemy` 返回 `false`。
- **前置 PML**：FN 前置 Progressive-Mechanics-Library（PML），双截棍伤害走 PML 的 `DamageControl`（`LivingHurtEvent` 阶段），与元素特效（`hurtEnemy` 阶段）无关。
- **源码零分层**：特效 + Combo + 克制全堆在 `hurtEnemy` 里，没有统一的特效方法可拦。

---

## 三、mixin 方案（三个点）

1. 三个 class mixin（`Fire/Ice/LightningDragonBoneNunchakuMixin`）：
    - mixin 到各双截棍 class 的 `hurtEnemy`，`@Overwrite` 整体重写。
    - `extends BaseNunchakuItem`（`hurtEnemy` 是原版 `Item.hurtEnemy` 重写，故 `@Overwrite` **不加** `remap = false`，参与 searge 重映射）。
    - 保留 Combo 连击逻辑 + `return false`（耐久在 `onLeftClickEntity`，不在此）。
    - 默认特效（点燃 / 冰冻 / 闪电链 / 击退）是否还原由开关控制（默认拦截）；对龙克制伤害保留在开关外。

2. 雷双截棍的闪电链：
    - 用 `@Shadow(remap = false)` 引用 FN 自有方法 `applyChainLightning`（非原版方法，class mixin 标准用法），开关还原时调用。
    - 闪电链内含对龙克制（+4），随闪电链整体拦截。

3. 门控（三层）：
    - 第一层（mixin 加载期）：`elementcombat-fn.mixins.json` 的 `defaultRequire: 0`，未装 FN 时 target 类缺失 → 静默跳过、mixin 类不加载（防 NoClassDefFoundError）。
    - 第二层（mixin 预处理期）：门面隔离 `FnIafCompat`（唯一 import IAF 类），mixin 方法体只引用门面，避免未装 IAF 时预处理解析 IAF 类崩溃（详见第七节）。
    - 第三层（运行期）：克制 / 冰冻代码引用了冰火传说类（`EntityIceDragon` / `EntityFireDragon` / `EntityDataProvider`），用 `ModList.isLoaded("iceandfire")` 包裹，未装冰火传说时不触发 IAF 类加载。

4. 特效还原开关：
    - 配置 `trigger.fnTrigger.useVanillaFire / useVanillaIce / useVanillaLightning`（默认 `false`）。
    - `false` = 拦截（现状，由本模组元素攻击接管）；`true` = 还原 FN 源特效。
    - Combo 连击逻辑**不受开关影响**（始终保留，它是双截棍本体机制，不是「特效」）。
    - 对龙克制伤害**不受开关影响**（火/冰 +8 保留在开关外）；雷链 +4 因内联在 `applyChainLightning`（与链伤害耦合），随闪电链被迫拦截。

### 兼容性提示

本模组通过 mixin 重写了被遗忘的双截棍的三个龙双截棍的 `hurtEnemy`，并剥离了（可配置还原）默认元素特效。因此：

1. 其他**同样 `@Overwrite` 这三个方法**的模组与本模组同装时，会因 overwrite 冲突崩溃；
2. 其他**依赖 FN 龙双截棍默认特效**的模组：其依赖该默认特效的逻辑会**静默失效**（不会崩溃，也不影响双截棍本身的伤害 / 耐久 / Combo）。
3. 引入此类模组时需慎重评估兼容性。

---

## 四、关键技术点

1. **`hurtEnemy` 是原版 `Item.hurtEnemy` 的重写**：
    - 与 `iaftrigger` 的 interface default 方法（需 `remap = false`）不同，FN 的 `hurtEnemy` 参与 searge 重映射，故 `@Overwrite` **不加** `remap = false`。

2. **class mixin 引用 FN 自有方法用 `@Shadow(remap = false)`**：
    - `applyChainLightning` 是 FN 自有方法（非原版），不在 searge 映射表，故 `@Shadow(remap = false)`。
    - 这是 class mixin 引用目标类自有方法的标准用法（区别于 `iaftrigger` 的 interface mixin 用 `extends` 继承 default 方法）。

3. **`@author` / `@reason`**：`@Overwrite` 必须带 Javadoc `@author` + `@reason`，否则 Mixin 编译告警。

4. **保留逻辑**：
    - Combo 连击（`ComboValue` / `ComboTimer` + `FNEnchantments.COMBO` 加成）——双截棍核心，始终保留。
    - 耐久：`return false`（耐久在 `onLeftClickEntity` 消耗）。

---

## 五、已解决事项

1. 特效与 Combo 混在一起：`@Overwrite` 重写时显式保留 Combo 三行（`ComboValue.put` / `ComboTimer.put`），并保留对龙克制伤害（开关外），只把「特效」放进开关包裹（对齐 IAF 的「只拦特效不拦伤害」）。
2. 雷双截棍的闪电链是独立私有逻辑：用 `@Shadow(remap = false)` 还原调用，而非复制粘贴闪电链算法（避免与本模组闪电链重复，且保持 FN 原行为一致）。
3. 雷闪电链不重写做「特效 / 伤害」分离：`applyChainLightning` 把「链伤害 + 减速 + 对龙克制 + 视觉渲染」内聚在同一个循环里，方法边界上只有「整体还原 / 整体拦截」两个选项；要「只拦特效、不误伤伤害」就得 `@Overwrite` 重写整个方法（`remap=false` + 复制链式搜索算法）。权衡后不做：
   - **职责边界**：联动层只负责「拦截重复特效」，不改造第三方方法体内部结构；
   - **收益有限**：重写的产出是「FN 闪电链视觉 + 本模组雷伤害」，而本模组雷元素自带闪电链视觉与伤害，组合价值有限，甚至视觉重复；
   - **成本偏高**：需复制 AABB 链式搜索、随机选目标、去重算法，并随 FN 版本更新同步维护；
   - **与「能还原就还原」一致**：`@Shadow` 直接调原方法已是最优解——开关开 = 完整还原原行为，开关关 = 完整拦截交本模组接管，无需中间态。

---

## 六、Mixin 基建

- 与 `iaftrigger` 各自独立一份 mixin 配置文件（插件 / processor 共享：`org.spongepowered.mixin` 0.7.+ + `org.spongepowered:mixin:0.8.5:processor`）。
- `elementcombat-iaf.mixins.json`：`package = ...trigger.iaftrigger.mixin`，2 个 iaf mixin。
- `elementcombat-fn.mixins.json`：`package = ...trigger.fntrigger.mixin`，3 个 fn mixin。
- 两者共享 refmap `elementcombat.refmap.json`，各自 `defaultRequire: 0`（可选联动门控）。
- 拆分原因：mixin `package` 是「命名空间」，不能与普通类包重叠（曾上提到 `trigger` 与 `TriggerInit` 撞包启动崩溃），详见 technical_issues 四十八节。

---

## 七、门控为何是「三层」

FN 与 IAF 同为「可选联动」，但 FN 的 mixin target 是 FN 类、方法体却引用了第三方（冰火传说）类，故需三层门控：

| 联动 | mixin target | 门控层 | 说明 |
|---|---|---|---|
| 冰火传说 | IAF 自身类 | 一层（`defaultRequire: 0`） | 克制 / 冰冻类都是 IAF 自身，target 缺失即全跳过 |
| 被遗忘的双截棍 | FN 类 | 三层 | target 是 FN 类、方法体引用 IAF 类，需「预处理门面隔离 + 运行时门控」 |

- 第一层 `defaultRequire: 0`（mixin 加载期）：防「未装 FN」（target 类缺失静默跳过）。
- 第二层「门面隔离」（mixin 预处理期）：mixin 方法体不能直接引用 IAF 类——预处理会扫描方法体类型引用、读取元数据，IAF 缺失即 `ClassMetadataNotFoundException`；故把 IAF 类引用隔离到门面 `FnIafCompat`（唯一 import IAF 类），mixin 只调门面。
- 第三层 `ModList.isLoaded("iceandfire")`（运行期）：防「装了 FN 但没装冰火传说」时执行 IAF 代码（门面方法仅在此通过后调用，JVM 惰性加载）。
- 三层分别在 mixin 加载期、预处理期、运行期，互不替代。

---

## 八、未来规划（暂不实施）

### 雷对龙克制的处理
- 火 / 冰对龙克制伤害**保留**（不拦）：`hurtEnemy` 的 `target.hurt(8)` 在开关外，`NunchakusScaleDamage` 的 `addBaseFlatBonus(8f)` 走 PML 路径，两处均维持 FN 原逻辑。
- 雷对龙克制（+4）内联在 `applyChainLightning`（与链伤害耦合），随闪电链**被迫整体拦截**——「只拦特效」的副作用，非主动拦克制。
- 恢复方向（暂不做）：重写 `applyChainLightning` 做特效 / 伤害分离，或由本模组元素攻击统一接管雷对龙克制。

### 拆独立 addon
- 与 `iaftrigger` 同理，未来将 `fntrigger` 从主模组拆为独立 addon（mixin + 数据包 + 开关一起迁）。

---

## 九、联动数据包配置（默认）

为龙双截棍配置元素攻击的 itemtrigger 数据包，位于 `data/elementcombat/itemtrigger/`，文件名 `fn_<物品ID>.json`。数据包作者可用**同名文件**覆盖默认配置。

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 火龙双截棍 | `fn_firedragonbone_nunchakus.json` | `fn:firedragonbone_nunchakus` | fire | 1 |
| 冰龙双截棍 | `fn_icedragonbone_nunchakus.json` | `fn:icedragonbone_nunchakus` | ice | 1 |
| 雷龙双截棍 | `fn_lightningdragonbone_nunchakus.json` | `fn:lightningdragonbone_nunchakus` | lightning | 1 |

> FN 的龙双截棍使用冰火传说的 DRAGON_BONE（龙血骨）材料，故对应 level 1（与 IAF 龙血骨武器同等级）。

---

## 十、设计取舍：为何不在 `hurtEnemy` 内注入触发

> 与 `iaf.md` 第十节同结论，简述如下：

`@Overwrite` 已完全掌控 `hurtEnemy`，理论上可直接手动注入元素触发，但结论是**不做**：

1. **伤害受无敌帧约束**：`hurtEnemy` 在基础伤害结算后调用，此时目标已处于无敌帧，`hurt()` 会被吞；伤害必须在 `LivingHurtEvent` 里 `setAmount`（伤害结算前叠加）才有效。
2. **特效 / 标记不受此约束**：可在 `hurtEnemy` 内注入（不涉及对目标造成伤害）。
3. **但「纯特效」场景现有架构已覆盖**：数据包 + 配置一行不改就能达成，`hurtEnemy` 注入无独立价值。

结论：mixin 只拦截默认特效，触发交给数据包 + 配置表达；平衡问题留给配置，而非写死进 mixin。

---

> 感觉到作者 fn 写得挺放飞的 haha
