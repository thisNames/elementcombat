# 药水 API 备忘（Forge 1.20.1）

> 本文档记录本模组注册自定义药水时遇到的问题、解决方式、准确 API 与实现方式，方便后续查阅，避免重复踩坑。
>
> 适用环境：Minecraft 1.20.1 / Forge 47.4.10 / Parchment 2023.09.03。
>
> 背景：1.19.3 的 registry rework 将 `Potion` 移出了原版注册表，导致大量旧教程（1.16/1.17 的 `PotionTypes`、`ForgeRegistries.POTION_TYPES`）全部失效，网上 1.20.1 的准确资料零散。本文档即为此整理。

## 药水注册与展示

### 核心概念（先理解本质）

药水不是「独立物品」，而是三层正交概念：

| 层次 | 说明 | 药水例子 |
|---|---|---|
| 物品类型 Item | 一种物品种类 | `Items.POTION` / `SPLASH_POTION` / `LINGERING_POTION` / `TIPPED_ARROW`（4 个固定） |
| 数据对象 Potion | 有 ID、翻译键、可被配方引用 | 我们注册的 `fire_attack` 等 |
| 物品栈数据 NBT | ItemStack 上的自由数据 | `Potion` 标签（`PotionUtils` 读写） |

- 效果靠 NBT 的 `Potion` 标签区分，指向注册的 `Potion` 数据对象。
- 注册一个 Potion = 4 个形态（喝/投掷/滞留/箭）自动可用，因为 4 个 Item 固定、共享同一个 Potion 数据。
- NBT 不需要注册；只有「新物品类型」才需要注册 `Item`。

### 注册 Potion 数据对象

```java
public final class TriggerPotions {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(
            ForgeRegistries.POTIONS,        // 注意：是 POTIONS，不是旧版 POTION_TYPES
            ElementCombatConstants.MODID);

    public static final RegistryObject<Potion> FIRE_ATTACK =
            POTIONS.register("fire_attack",
                    () -> new Potion(new MobEffectInstance(TriggerEffects.FIRE_ATTACK.get(), 2400, 0)));

    public static void register(IEventBus bus) {
        POTIONS.register(bus);
    }
}
```

关键 API：

- `new Potion(MobEffectInstance...)`：Potion 构造函数，可变参数效果。
- `new MobEffectInstance(MobEffect effect, int duration, int amplifier)`：duration 单位 tick（1 秒 = 20 tick），amplifier `0` = I 级、`1` = II 级。
- 编排：在领域 Init 里调用 `TriggerPotions.register(bus)`（本项目在 `EffectTriggerInit` 中）。

### 展示到创造物品栏

```java
public static void collectDisplayItems(CreativeModeTab.Output output) {
    // 按瓶子形态分组（普通 → 投掷 → 滞留 → 箭矢），组内按变体（基础/长时/强效）
    for (RegistryObject<Potion> potion : ALL_POTIONS) {
        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), potion.get()));
    }
    for (RegistryObject<Potion> potion : ALL_POTIONS) {
        output.accept(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion.get()));
    }
    // ... LINGERING_POTION、TIPPED_ARROW 同理
}
```

- `PotionUtils.setPotion(ItemStack, Potion)`：1.20.1 签名接受的是 `Potion`（不是 `Holder<Potion>`），直接用 `RegistryObject.get()` 传入。
- 投掷/滞留/箭矢共享原版 Item，仅 NBT 不同，无需额外注册。
- 挂载：`ModCreativeTab.addDisplayItems(TriggerPotions::collectDisplayItems);`。

### 翻译键

mod 药水的翻译键**不含 modid namespace**（只有 path）：

| 形态 | 键格式 |
|---|---|
| 普通 | `item.minecraft.potion.effect.<name>` |
| 投掷 | `item.minecraft.splash_potion.effect.<name>` |
| 滞留 | `item.minecraft.lingering_potion.effect.<name>` |
| 箭矢 | `item.minecraft.tipped_arrow.effect.<name>` |

示例（`name = fire_attack`）：`item.minecraft.potion.effect.fire_attack`。

### 颜色

**自动生效**，无需额外注册 `ItemColors`——原版已为 `POTION`/`SPLASH_POTION`/`LINGERING_POTION`/`TIPPED_ARROW` 注册了颜色 provider，读 Potion 效果派生颜色。所以药水颜色 = 挂载效果的 buff 颜色。

### 踩坑点汇总

| 坑 | 正确做法 |
|---|---|
| 用旧版 `ForgeRegistries.POTION_TYPES` | 1.20.1 用 `ForgeRegistries.POTIONS` |
| 以为 `setPotion` 收 `Holder<Potion>` | 1.20.1 收 `Potion`，直接 `RegistryObject.get()` |
| 用 `getHolder()` 拿 Holder | `getHolder()` 返回 `Optional<Holder<Potion>>`，别用；用 `.get()` |
| 翻译键带 modid | 翻译键不含 modid，只有 path |
| 手动注册 ItemColors | 颜色自动，不用注册 |

### 特性（非 bug）

药水会自动出现在原版创造物品栏的【食物与饮品】分类下，这是原版机制（所有 Potion 注册表项自动归入），本模组 tab 只是额外再展示一份。

## 酿造配方注册

### 关键点

- 原版酿造配方是数据包（`minecraft:brewing`），JEI 原生识别；本模组走 Forge `BrewingRecipeRegistry.addRecipe(Ingredient, Ingredient, ItemStack)`（代码方式，保留 config 开关）。
- **必须**在 `event.enqueueWork(...)` 中调用（`addRecipe` 非线程安全）。
- 1.19.3 后 `addRecipe(Ingredient, Potion, ItemStack)` 重载**已移除**（lint 报错确认），药水输入（匹配 Potion NBT）需用 `PartialNBTIngredient` 构造 input `Ingredient`（普通 `Ingredient.of` 不匹配 NBT）。
- **不要**用自定义 `IBrewingRecipe`：游戏内能酿造，但**不被 JEI 识别**（JEI 只认 Forge `BrewingRecipe` 与原版 `VanillaBrewingRecipe`）。
- 投掷（火药）/ 滞留（龙息）/ 箭矢的配方由原版通用机制**自动生效**，无需手动注册。

### 实现方式

走 Forge `BrewingRecipe` 重载，输入药水用 `PartialNBTIngredient` 部分匹配 Potion NBT（仅校验 `Potion` 标签，忽略其他额外 NBT）：

```java
private static void addPotionRecipe(Item ingredient, Potion inputPotion, Potion outputPotion) {
    // 输入：普通药水瓶 + 指定药水 NBT（部分匹配，仅校验 Potion 标签）
    ItemStack inputStack = PotionUtils.setPotion(new ItemStack(Items.POTION), inputPotion);
    Ingredient input = PartialNBTIngredient.of(inputStack.getItem(), inputStack.getOrCreateTag());
    // 材料：普通物品
    Ingredient catalyst = Ingredient.of(ingredient);
    // 输出：普通药水瓶 + 指定药水 NBT
    ItemStack output = PotionUtils.setPotion(new ItemStack(Items.POTION), outputPotion);

    BrewingRecipeRegistry.addRecipe(input, catalyst, output);
}
```

> 坑：`Ingredient.of(PotionUtils.setPotion(...))`（单栈）会退化为 `Ingredient.of(item)` 而**丢弃 NBT**，导致输入匹配「任意药水」——必须用 `PartialNBTIngredient` 才能精确匹配。

注册入口（`@Mod.EventBusSubscriber` 订阅 mod 总线，`FMLCommonSetupEvent` 是 mod 总线事件）：

```java
@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TriggerPotionBrewing {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TriggerPotionBrewing::registerRecipes);
    }
}
```

### 本模组配方

| 类型 | 配方 |
|---|---|
| 基础 | 粗制药水 + 岩浆块 / 蓝冰 / 紫水晶块 → fire/ice/lightning_attack |
| 时长 | 基础药水 + 红石粉 → `long_` 变体 |
| 等级 | 基础药水 + 萤石粉 → `strong_` 变体 |
