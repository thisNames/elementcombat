# 匠魂3 联动（Tinkers' Construct 3）

> 可选联动：装了匠魂3 启用元素能力，不装也能玩。
> 本文档记录 API 调研结论与实现方案，作为开发依据。
> 仅供参考。

## 一、目标与术语
1. **目标**：玩家装了匠魂3 后，注册元素能力，玩家给匠魂工具添加元素能力后，攻击触发对应元素攻击。
2. **术语澄清**：匠魂3 的「能力（ability）」「升级（upgrade）」「特质（trait）」本质是同一个 `Modifier`，区别只在 slot 与来源。
    - **ability**：默认 1 slot，玩家主动加，质变效果。
    - **upgrade**：默认 3 slot，玩家主动加，数值类效果。
    - **trait**：材料自带，制作部件时自动继承。
3. **选定 upgrade**：本项目「多元素共存」是既定设计（`EnchantTrigger` 遍历元素累加、元素附魔不互斥）。

---

## 二、关键 API

> 匠魂3 版本 3.11.2.166，采用「模块化 modifier」新 API（`ModifierModule`）。

### 1. 一个 modifier 需要 3 类文件
**Java 类**（`ModifierModule` + hook 接口 + 数据驱动）：

```java
public record XxxModule(...) implements ModifierModule, 若干Hook接口 {
    public static final RecordLoadable<XxxModule> LOADER = RecordLoadable.create(...);
    @Override public List<ModuleHook<?>> getDefaultHooks() { ... }
}
```

**能力 modifier 定义 JSON**（`data/<ns>/tinkering/modifiers/xxx.json`）：
```json
{
    "level_display": "tconstruct:default",
    "modules": [
        {
            "type": "ns:xxx", ...
        }
    ],
    "priority": 100,
    "tooltip_display": "always"
}
```

**配方 JSON** `data/<ns>/recipes/tools/modifiers/upgrade`（决定 slot，放 `ability/` 或 `upgrade/` 目录）：
```json
{
    "type": "tconstruct:modifier",
    "inputs": [...
    ],
    "level": {
        "max": 3
    },
    "result": "ns:xxx",
    "slots": {
        "upgrades": 1
    }, // ability 则写 "abilities": 1
    "tools": {
        "tag": "tconstruct:modifiable/melee/primary"
    }
}
```

### 2. 注册方式

```java
// 通过 RegisterEvent + RECIPE_SERIALIZER 判断注册 loader
ModifierModule.LOADER.register(ResourceLocation, RecordLoadable);
// modifier 标识
new ModifierId(modid, name);
```

### 3. 战斗类 hook 签名

```java
// 近战伤害：返回 float，参与工具伤害计算
float getMeleeDamage(IToolStackView, ModifierEntry, ToolAttackContext, float baseDamage, float damage);

// 近战命中：命中后 void（结算后）
default void afterMeleeHit(IToolStackView, ModifierEntry, ToolAttackContext, float);
default void failedMeleeHit(IToolStackView, ModifierEntry, ToolAttackContext, float);

// 造成伤害后：void（结算后）
void onDamageDealt(IToolStackView, ModifierEntry, EquipmentContext, EquipmentSlot, LivingEntity, DamageSource, float, boolean);
```

### 4. 读 modifier 等级（黄金 API）

```java
ModifierUtil.getModifierLevel(ItemStack stack, ModifierId id) // → int
```

与 `ItemStack.getEnchantmentLevel(...)` 完全同构，是 `Tic3Trigger` 读等级的关键。

---

## 三、触发方式决策：分离写法（第 4 种 ITrigger）

**结论：modifier 当纯标识，伤害走 `TriggerDispatcher.setAmount`。**

判据与 enchanttrigger 一致：所有战斗 hook **都没有 event 对象、没有 setAmount**：

- `getMeleeDamage` 返回 float，但结的是「工具自身伤害」，混进匠魂3 伤害管线，不是「额外伤害 setAmount 叠加」。
- `afterMeleeHit` / `onDamageDealt` 都是 void + 结算后调用，会被无敌帧吞（同原版 `doPostHurt`）。

故在 hook 里算伤害这条路被封死，必须分离写法。

---

## 四、实现方案
1. **modifier**（元素能力），`ModifierModule` 注册，JSON `slots` 用 `upgrades`。
2. **modifier 纯标识**：不实现战斗 hook，只作资格标识（对齐
`ElementAttackEnchantment`）。
3. **`Tic3Trigger implements ITrigger`**：
    ```java
    dispatch(attacker, target) {
        读主手 ItemStack → 判 ModifiableItem
        ModifierUtil.getModifierLevel(stack, FIRE_MODIFIER_ID)      // 火等级
        ModifierUtil.getModifierLevel(stack, ICE_MODIFIER_ID)       // 冰等级
        ModifierUtil.getModifierLevel(stack, LIGHTNING_MODIFIER_ID) // 雷等级
        逐个触发 IElement.onHit，累加返回
    }
    ```
4. 伤害统一走 `TriggerDispatcher.setAmount`，与 effect / item / enchant 三种触发方式共用同一套伤害结算语义。

---

## 五、数据包门控（配方 conditions）

**问题**：3 个元素 modifier 的升级配方（`fire_attack` / `ice_attack` / `lightning_attack`，见第二章「配方 JSON」）用了匠魂配方类型 `tconstruct:modifier`。没装匠魂时该配方类型不存在，`RecipeManager` 解析失败报 `Parsing error`——无害但污染日志，且配方在客户端 + 集成服务器各加载一遍、共报两次。

**原因**：代码层已有门控（`TriggerInit` 用 `ModList.isLoaded("tconstruct")`），但数据包配方漏了门控，没装匠魂时仍会去解析这些配方。

**方案**：配方顶层加 Forge 的 `conditions` 条件门控，没装匠魂时静默跳过：

```json
{
    "type": "tconstruct:modifier",
    "conditions": [
        {
            "type": "forge:mod_loaded",
            "modid": "tconstruct"
        }
    ],
    "inputs": [...
    ]
}
```

**结论**：可选联动的数据包（recipe 等引用了可选依赖 type 的 JSON）必须也加 `conditions` 门控。Java 门控（`ModList.isLoaded`）+ 数据包门控（`forge:mod_loaded` conditions）要同时做，缺一不可。
