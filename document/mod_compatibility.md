# 模组兼容性冲突记录（不是重点）

> 记录第三方模组之间的兼容性冲突（与本模组 elementcombat 无关，仅排查留档，供后续同类问题参考）。
> 证据强度分级：✅ 源码确认 / ⚠️ 机制推断 / ❓ 推测（待验证）。
> 仅供参考。

---

## 案例 1：副手战斗（OffHandCombat）× 被遗忘的双截棍（FN）

### 一、现象（怎么发现的）

- **复现操作**：主手双截棍按住持续攻击（左键）+ 副手剑快速连点攻击（右键）。
- **症状**：主手双截棍、副手剑的特效间歇性消失；元素反应停（`LivingHurtEvent` 未触发）；实体仍变红。
- **边界**：
  - 单独用双截棍（主手按住）→ 正常。
  - 副手战斗 + 两把普通剑（左键主手 + 右键副手同时按）→ 正常。
  - 只有「双截棍 + 副手快速连点」组合才出问题。
- **概率性**：一开始几乎无特效，攻击一段时间后特效逐渐恢复；整体呈「概率触发」，非 100% 稳定复现。

### 二、原因

#### 主因：原版无敌帧竞争 ✅/⚠️

原版 `LivingEntity.hurt` 的无敌帧判定（目标级、跨来源）：

```java
if (this.invulnerableTime > 10 && amount <= this.lastHurt) {
    return false; // 不触发 LivingHurtEvent、不扣血、Player.attack 不调 hurtEnemy
}
```

- ✅ 副手战斗服务端只在「副手攻击」时清无敌帧（`ListenerImplMixin` 的 `((Packet) packet).get()` 条件）。
- ✅ FN 双截棍主攻击不清无敌帧（只在「额外伤害」前清）。
- ⚠️ 结论：双截棍的 `hurt()` 被副手剑高频攻击制造的无敌帧概率性吞掉 → 特效、元素反应停。
- **核心机制（`LivingHurtEvent` 被吞）**：无敌帧判定在 `LivingHurtEvent` **之前**，`hurt()` 提前 `return false` → `LivingHurtEvent` 根本没进 → 本模组元素攻击（特效 + 伤害 + 反应）全停。通用机制见 `technical_issues.md` 四十三节。

#### 次因：攻击冷却竞争 ✅

- ✅ 副手战斗 `HandPlatform.attack` 副手攻击后把主手冷却压到 `halfTick = attackTimeoutAfterSwing × delay`（默认 `0.5 × delay`）。
- ✅ 双截棍 `BaseNunchakuItem.inventoryTick` 需 `getAttackStrengthScale >= 1.0`（冷却满）才攻击。
- 结论：副手连点反复压主手冷却，双截棍打不出来。`attackTimeoutAfterSwing = 1.0` 可缓解此点，但**不解决无敌帧主因**（实测无效）。

### 三、排查过程（讨论内容）

1. 先怀疑副手战斗（重置主手冷却）→ 尝试 `attackTimeoutAfterSwing = 1.0` 无效 → 排除「冷却」为主因。
2. 定位无敌帧：服务端清无敌帧条件只针对「副手攻击」，主手攻击（双截棍）无人清。
3. 概率恢复的机制解释：无敌帧双条件（`invulnerableTime` 递减 + `lastHurt` 波动）动态变化 + Combo 正反馈（❓ 见第六节）。

### 四、解决方案

- **暂无**。治本需改第三方模组之一：
  - 让副手战斗对主手攻击也清无敌帧，或
  - 让 FN 双截棍主攻击清无敌帧。
- 本模组无法干预：元素伤害 + 反应挂在 `LivingHurtEvent`，该事件在 `hurt()` 被无敌帧吞掉时根本不触发。

### 五、关键代码位置

| 作用 | 位置 |
|---|---|
| 服务端只清副手攻击无敌帧 | `template/OffHandCombat/common/src/main/java/cinnamon/ofc/mixin/ListenerImplMixin.java:28` |
| 客户端清无敌帧（本地，无实际伤害效果） | `template/OffHandCombat/common/src/main/java/cinnamon/ofc/mixin/GameModeAttackMixin.java:23` |
| 副手攻击后压主手冷却 | `template/OffHandCombat/common/src/main/java/cinnamon/ofc/HandPlatform.java:46` |
| 冷却退还比例配置（默认 0.5） | `template/OffHandCombat/common/src/main/java/cinnamon/ofc/Config.java:7` |
| 双截棍冷却满才攻击 | `template/Forgotten-Nunchakus/src/main/java/com/kettle/nunchakus/items/BaseNunchakuItem.java:56` |
| FN 主攻击不清无敌帧（仅额外伤害清） | `template/Forgotten-Nunchakus/src/main/java/com/kettle/nunchakus/items/FireDragonBoneNunchaku.java:36` |

### 六、证据强度分级

- ✅ **源码确认**：两个模组的攻击机制叠加；原版无敌帧判定；副手战斗只清副手攻击无敌帧；FN 主攻击不清无敌帧；冷却竞争。
- ⚠️ **机制推断**：双截棍 `hurt()` 与副手剑无敌帧竞争（机制上必然存在，但具体「概率分布」取决于运行时 `invulnerableTime` / `lastHurt` 的实时值，无法静态确定）。
- ❓ **推测（待验证）**：Combo 正反馈导致「延迟恢复」；且 `combo_base` / `combo_cap` 在 `NunchakusConfig` 中缺失，该链无法精确验证。
