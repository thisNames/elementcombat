package com.animator70.elementcombat.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 服务端（COMMON）配置：数值、机制等仅在服务端读取的配置。
 * 按业务领域分组（AN 架构），与 client 配置语义一致。
 */
public class ElementCombatConfig {
    public static final ForgeConfigSpec SPEC;

    // —— 反应引擎 ——
    public static final ForgeConfigSpec.BooleanValue REACTION_ENABLED;
    public static final ForgeConfigSpec.DoubleValue REACTION_BASE_DAMAGE;
    public static final ForgeConfigSpec.IntValue REACTION_BASE_DURATION;
    public static final ForgeConfigSpec.DoubleValue REACTION_COOLDOWN_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue REACTION_SYNC_DISTANCE;

    // —— 雷元素（闪电链）——
    public static final ForgeConfigSpec.IntValue LIGHTNING_SEARCH_RANGE;
    public static final ForgeConfigSpec.IntValue LIGHTNING_SEARCH_RANGE_BASE;
    public static final ForgeConfigSpec.IntValue LIGHTNING_RANGE_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue LIGHTNING_MAX_TARGETS;
    public static final ForgeConfigSpec.IntValue LIGHTNING_MAX_TARGETS_BASE;
    public static final ForgeConfigSpec.IntValue LIGHTNING_TARGETS_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue LIGHTNING_MAX_LEVEL;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_CENTER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_CHAIN_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_CHAIN_DAMAGE_DECAY;
    public static final ForgeConfigSpec.IntValue LIGHTNING_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_SYNC_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_USE_VANILLA;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_CREEPER_CONVERSION;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_CHAIN_KILL_CREDIT;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_IMMOBILIZE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_KNOCKBACK_BASE;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_CHAIN_EXCLUDE_PASSIVE;

    // —— 火元素 ——
    public static final ForgeConfigSpec.IntValue FIRE_MAX_LEVEL;
    public static final ForgeConfigSpec.DoubleValue FIRE_BURN_DURATION;
    public static final ForgeConfigSpec.DoubleValue FIRE_CENTER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FIRE_KNOCKBACK_BASE;

    // —— 冰元素 ——
    public static final ForgeConfigSpec.IntValue ICE_MAX_LEVEL;
    public static final ForgeConfigSpec.IntValue ICE_SLOW_DURATION;
    public static final ForgeConfigSpec.IntValue ICE_SLOW_AMPLIFIER;
    public static final ForgeConfigSpec.DoubleValue ICE_CENTER_DAMAGE;

    // —— 战斗（公共）——
    public static final ForgeConfigSpec.IntValue ELEMENT_MARKER_DURATION;
    public static final ForgeConfigSpec.DoubleValue COMBAT_LEVEL_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue COMBAT_KNOCKBACK_BASE;

    // —— 触发器 ——
    public static final ForgeConfigSpec.BooleanValue TRIGGER_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TRIGGER_PLAYER_ONLY;
    public static final ForgeConfigSpec.BooleanValue TRIGGER_EFFECT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TRIGGER_ITEM_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TRIGGER_ENCHANT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TRIGGER_TIC3_ENABLED;

    // —— 冰火传说拦截（触发兼容层）——
    public static final ForgeConfigSpec.BooleanValue IAF_USE_VANILLA_FIRE;
    public static final ForgeConfigSpec.BooleanValue IAF_USE_VANILLA_ICE;
    public static final ForgeConfigSpec.BooleanValue IAF_USE_VANILLA_LIGHTNING;

    // —— 被遗忘的双截棍拦截（触发兼容层）——
    public static final ForgeConfigSpec.BooleanValue FN_USE_VANILLA_FIRE;
    public static final ForgeConfigSpec.BooleanValue FN_USE_VANILLA_ICE;
    public static final ForgeConfigSpec.BooleanValue FN_USE_VANILLA_LIGHTNING;

    // —— 斯巴达的武器：冰火传说拦截（触发兼容层）——
    public static final ForgeConfigSpec.BooleanValue SWIAF_USE_VANILLA_FIRE;
    public static final ForgeConfigSpec.BooleanValue SWIAF_USE_VANILLA_ICE;
    public static final ForgeConfigSpec.BooleanValue SWIAF_USE_VANILLA_LIGHTNING;

    // —— 元素药水酿造配方开关 ——
    public static final ForgeConfigSpec.BooleanValue FIRE_ATTACK_ENABLE;
    public static final ForgeConfigSpec.BooleanValue FIRE_ATTACK_LONG_ENABLE;
    public static final ForgeConfigSpec.BooleanValue FIRE_ATTACK_STRONG_ENABLE;
    public static final ForgeConfigSpec.BooleanValue ICE_ATTACK_ENABLE;
    public static final ForgeConfigSpec.BooleanValue ICE_ATTACK_LONG_ENABLE;
    public static final ForgeConfigSpec.BooleanValue ICE_ATTACK_STRONG_ENABLE;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_ATTACK_ENABLE;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_ATTACK_LONG_ENABLE;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_ATTACK_STRONG_ENABLE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        // 反应引擎
        builder.push("reaction");

        REACTION_ENABLED = builder
                .comment("元素反应总开关。true = 开启（默认）；false = 关闭。")
                .define("enabled", true);

        REACTION_BASE_DAMAGE = builder
                .comment("反应基础伤害：单个反应伤害 = 基础伤害 × (施加等级 × 已有等级 × 0.1)。")
                .defineInRange("baseDamage", 10.0D, 0.0D, 1000.0D);

        REACTION_BASE_DURATION = builder
                .comment("反应标记的基础持续时长（tick），作为冷却计时器。2 秒 = 40 tick。")
                .defineInRange("reactionBaseDuration", 40, 1, 1200);

        REACTION_COOLDOWN_PER_LEVEL = builder
                .comment("反应冷却每级增量系数：冷却 = 基础 × (1 + (等级 - 1) × 此值)。")
                .defineInRange("cooldownPerLevel", 0.5D, 0.0D, 10.0D);

        REACTION_SYNC_DISTANCE = builder
                .comment("反应特效粒子同步半径（格）：只向该范围内玩家发送反应特效包。")
                .defineInRange("syncDistance", 64.0D, 8.0D, 256.0D);

        builder.pop();

        // 元素
        builder.push("element");

        // 雷元素（闪电链）
        builder.push("lightning");

        LIGHTNING_SEARCH_RANGE = builder
                .comment("闪电链搜索半径上限（格）：随等级每级 +rangePerLevel 格，不超过此值。")
                .defineInRange("searchRange", 14, 1, 48);

        LIGHTNING_SEARCH_RANGE_BASE = builder
                .comment("闪电链搜索半径起始值（格），随等级每级 +rangePerLevel 格，封顶 searchRange。")
                .defineInRange("searchRangeBase", 8, 1, 48);

        LIGHTNING_RANGE_PER_LEVEL = builder
                .comment("闪电链搜索半径每级成长量（格）。")
                .defineInRange("rangePerLevel", 2, 0, 16);

        LIGHTNING_MAX_TARGETS = builder
                .comment("最多受到闪电链伤害的实体数量上限（不含被击中的中心目标）。")
                .defineInRange("maxTargets", 9, 1, 32);

        LIGHTNING_MAX_TARGETS_BASE = builder
                .comment("闪电链目标数量起始值，随等级每级 +targetsPerLevel，封顶 maxTargets。")
                .defineInRange("maxTargetsBase", 6, 1, 32);

        LIGHTNING_TARGETS_PER_LEVEL = builder
                .comment("闪电链目标数量每级成长量。")
                .defineInRange("targetsPerLevel", 1, 0, 16);

        LIGHTNING_MAX_LEVEL = builder
                .comment("雷元素攻击（lightning_attack）的最大有效等级，超过部分按此上限计算。")
                .defineInRange("maxLevel", 3, 1, 10);

        LIGHTNING_CENTER_DAMAGE = builder
                .comment("中心目标（被击中的实体）受到的闪电伤害。")
                .defineInRange("centerDamage", 5.0D, 0.0D, 100.0D);

        LIGHTNING_CHAIN_DAMAGE_BASE = builder
                .comment("第一个被链目标受到的基础闪电伤害，后续目标按 chainDamageDecay 逐级递减。")
                .defineInRange("chainDamageBase", 4.0D, 0.0D, 100.0D);

        LIGHTNING_CHAIN_DAMAGE_DECAY = builder
                .comment("每个后续被链目标的伤害递减比例（0~1）。例如 0.125 表示每级递减 12.5%。")
                .defineInRange("chainDamageDecay", 0.125D, 0.0D, 1.0D);

        LIGHTNING_COOLDOWN = builder
                .comment("闪电链触发冷却（tick），平衡 AOE 频率。下限 4（=200ms）为硬边界：设置过低时闪电链可能反复链到附近目标，造成无限伤害循环。")
                .defineInRange("cooldown", 10, 4, 200);

        LIGHTNING_SYNC_DISTANCE = builder
                .comment("闪电链粒子效果的同步半径（格）：只向该范围内玩家发送粒子包。建议不小于闪电链搜索半径。")
                .defineInRange("syncDistance", 64.0D, 8.0D, 256.0D);

        LIGHTNING_USE_VANILLA = builder
                .comment("雷元素攻击的伤害方式：true = 原版雷击；false = 魔法电（魔法伤害，不点燃不转换，默认）。")
                .define("useVanillaLightning", false);

        LIGHTNING_CREEPER_CONVERSION = builder
                .comment("魔法电模式下是否把苦力怕转换成闪电苦力怕。true = 转换（默认）；false = 不转换。")
                .define("magicCreeperConversion", true);

        LIGHTNING_CHAIN_KILL_CREDIT = builder
                .comment("魔法电模式下，链式伤害是否归属攻击者（true = 拉仇恨 + 算玩家击杀 + 掉经验/掉落，默认；false = 无）。")
                .define("chainKillCredit", true);

        LIGHTNING_IMMOBILIZE = builder
                .comment("感电是否定身：true = 定身（每 tick 清零水平速度，默认）；false = 不定身（感电仅作反应标记）。注意：定身开启时击退会被清零，无法生效。")
                .define("immobilize", true);

        LIGHTNING_KNOCKBACK_BASE = builder
                .comment("闪电链击退基础强度：中心目标与链式目标统一击退，方向为远离攻击者，随等级按倍率增长。0 = 不击退（默认）。注意：需关闭定身（immobilize=false）击退才会生效。")
                .defineInRange("knockbackBase", 0.0D, 0.0D, 10.0D);

        LIGHTNING_CHAIN_EXCLUDE_PASSIVE = builder
                .comment("闪电链是否排除被动生物。false = 链到所有生物（默认）；true = 只链到敌对与中立生物（Enemy 或 NeutralMob）。")
                .define("chainExcludePassive", false);

        builder.pop();

        // 火元素
        builder.push("fire");

        FIRE_MAX_LEVEL = builder
                .comment("火元素攻击（fire_attack）的最大有效等级，超过部分按此上限计算。")
                .defineInRange("maxLevel", 3, 1, 10);

        FIRE_BURN_DURATION = builder
                .comment("火元素攻击的基础点燃时长（秒），随等级按倍率增长。")
                .defineInRange("burnDuration", 5.0D, 0.0D, 120.0D);

        FIRE_CENTER_DAMAGE = builder
                .comment("火元素攻击的基础伤害，不依赖元素反应，随等级按倍率增长。")
                .defineInRange("centerDamage", 5.0D, 0.0D, 100.0D);

        FIRE_KNOCKBACK_BASE = builder
                .comment("火元素攻击的击退基础强度，随等级按倍率增长。0 = 不击退。")
                .defineInRange("knockbackBase", 1.5D, 0.0D, 10.0D);

        builder.pop();

        // 冰元素
        builder.push("ice");

        ICE_MAX_LEVEL = builder
                .comment("冰元素攻击（ice_attack）的最大有效等级，超过部分按此上限计算。")
                .defineInRange("maxLevel", 3, 1, 10);

        ICE_SLOW_DURATION = builder
                .comment("冰元素攻击施加缓慢/挖掘疲劳的基础时长（tick），随等级按倍率增长。")
                .defineInRange("slowDuration", 200, 1, 1200);

        ICE_SLOW_AMPLIFIER = builder
                .comment("冰元素攻击施加缓慢/挖掘疲劳的等级（0 = I 级，2 = III 级）。")
                .defineInRange("slowAmplifier", 2, 0, 10);

        ICE_CENTER_DAMAGE = builder
                .comment("冰元素攻击的基础伤害，不依赖元素反应，随等级按倍率增长。")
                .defineInRange("centerDamage", 5.0D, 0.0D, 100.0D);

        builder.pop();

        builder.pop(); // element

        // 战斗（公共）
        builder.push("combat");

        ELEMENT_MARKER_DURATION = builder
                .comment("元素状态标记（烈焰/冰封/感电）的统一持续时长（tick）。3 秒 = 60 tick。")
                .defineInRange("elementMarkerDuration", 60, 1, 1200);

        COMBAT_LEVEL_MULTIPLIER = builder
                .comment("元素攻击每级强度增量系数：强度 = 1 + (等级 - 1) × 此值。0.25 表示每级 +25%。")
                .defineInRange("levelMultiplier", 0.25D, 0.0D, 10.0D);

        COMBAT_KNOCKBACK_BASE = builder
                .comment("全局击退系数：所有元素击退强度统一乘以该值。1.0 = 不缩放。")
                .defineInRange("knockbackBase", 1.0D, 0.0D, 10.0D);

        builder.pop();

        // 触发器
        builder.push("trigger");

        TRIGGER_ENABLED = builder
                .comment("触发器总开关。true = 开启（默认）；false = 关闭（所有触发方式均不生效）。")
                .define("enabled", true);

        TRIGGER_PLAYER_ONLY = builder
                .comment("是否仅玩家可触发元素攻击。false = 所有活体实体均可触发（默认）；true = 仅玩家触发（元素攻击为玩家专属技能）。")
                .define("playerOnly", false);

        // 效果触发
        builder.push("effectTrigger");

        TRIGGER_EFFECT_ENABLED = builder
                .comment("效果触发开关：攻击者持有对应触发效果时触发元素攻击。true = 开启（默认）；false = 关闭。")
                .define("enabled", true);

        // 元素药水酿造配方开关（平铺于 effectTrigger 下，按「药水注册名 + 变体 + _enable」命名）
        FIRE_ATTACK_ENABLE = builder
                .comment("火元素攻击药水（基础，粗制药水 + 岩浆块）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("fire_attack_enable", true);
        FIRE_ATTACK_LONG_ENABLE = builder
                .comment("火元素攻击药水（长时，红石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("fire_attack_long_enable", true);
        FIRE_ATTACK_STRONG_ENABLE = builder
                .comment("火元素攻击药水（强效，萤石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("fire_attack_strong_enable", true);

        ICE_ATTACK_ENABLE = builder
                .comment("冰元素攻击药水（基础，粗制药水 + 蓝冰）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("ice_attack_enable", true);
        ICE_ATTACK_LONG_ENABLE = builder
                .comment("冰元素攻击药水（长时，红石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("ice_attack_long_enable", true);
        ICE_ATTACK_STRONG_ENABLE = builder
                .comment("冰元素攻击药水（强效，萤石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("ice_attack_strong_enable", true);

        LIGHTNING_ATTACK_ENABLE = builder
                .comment("雷元素攻击药水（基础，粗制药水 + 紫水晶块）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("lightning_attack_enable", true);
        LIGHTNING_ATTACK_LONG_ENABLE = builder
                .comment("雷元素攻击药水（长时，红石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("lightning_attack_long_enable", true);
        LIGHTNING_ATTACK_STRONG_ENABLE = builder
                .comment("雷元素攻击药水（强效，萤石粉）酿造配方开关。true = 启用（默认）；false = 禁用。")
                .define("lightning_attack_strong_enable", true);

        builder.pop();

        // 物品触发
        builder.push("itemTrigger");

        TRIGGER_ITEM_ENABLED = builder
                .comment("物品触发开关：攻击者手持对应触发物品时触发元素攻击。true = 开启（默认）；false = 关闭。")
                .define("enabled", true);

        builder.pop();

        // 附魔触发
        builder.push("enchantTrigger");

        TRIGGER_ENCHANT_ENABLED = builder
                .comment("附魔触发开关：攻击者主手武器持有对应元素攻击附魔时触发元素攻击。true = 开启（默认）；false = 关闭。")
                .define("enabled", true);

        builder.pop();

        // 匠魂3 触发
        builder.push("tic3Trigger");

        TRIGGER_TIC3_ENABLED = builder
                .comment("匠魂3 触发开关：攻击者主手匠魂工具持有对应元素攻击能力时触发元素攻击。true = 开启（默认）；false = 关闭。")
                .define("enabled", true);

        builder.pop();

        // 冰火传说拦截（触发兼容层）
        builder.push("iafTrigger");

        IAF_USE_VANILLA_FIRE = builder
                .comment("是否还原冰火传说（IAF）火元素武器默认特效（点燃 + 击退）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 IAF 源特效。")
                .define("useVanillaFire", false);

        IAF_USE_VANILLA_ICE = builder
                .comment("是否还原冰火传说（IAF）冰元素武器默认特效（冰冻 + 减速 + 击退）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 IAF 源特效。")
                .define("useVanillaIce", false);

        IAF_USE_VANILLA_LIGHTNING = builder
                .comment("是否还原冰火传说（IAF）雷元素武器默认特效（落雷 + 击退）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 IAF 源特效。")
                .define("useVanillaLightning", false);

        builder.pop();

        // 被遗忘的双截棍拦截（触发兼容层）
        builder.push("fnTrigger");

        FN_USE_VANILLA_FIRE = builder
                .comment("是否还原被遗忘的双截棍（FN）火元素双截棍默认特效（点燃 + 击退 + 对冰龙克制）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 FN 源特效。")
                .define("useVanillaFire", false);

        FN_USE_VANILLA_ICE = builder
                .comment("是否还原被遗忘的双截棍（FN）冰元素双截棍默认特效（冰冻 + 减速 + 击退 + 对火龙克制）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 FN 源特效。")
                .define("useVanillaIce", false);

        FN_USE_VANILLA_LIGHTNING = builder
                .comment(
                        "是否还原被遗忘的双截棍（FN）雷元素双截棍默认特效（落雷 + 闪电链 + 击退，闪电链含对龙克制）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 FN 源特效。")
                .define("useVanillaLightning", false);

        builder.pop();

        // 斯巴达的武器：冰火传说拦截（触发兼容层）
        builder.push("swiafTrigger");

        SWIAF_USE_VANILLA_FIRE = builder
                .comment("是否还原斯巴达的武器：冰火传说（SWIAF）火元素武器默认特效（点燃 + 击退）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 SWIAF 源特效。")
                .define("useVanillaFire", false);

        SWIAF_USE_VANILLA_ICE = builder
                .comment("是否还原斯巴达的武器：冰火传说（SWIAF）冰元素武器默认特效（冰冻 + 减速）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 SWIAF 源特效。")
                .define("useVanillaIce", false);

        SWIAF_USE_VANILLA_LIGHTNING = builder
                .comment("是否还原斯巴达的武器：冰火传说（SWIAF）雷元素武器默认特效（击退 + 落雷）。false = 拦截，由本模组元素攻击接管（默认）；true = 还原 SWIAF 源特效。")
                .define("useVanillaLightning", false);

        builder.pop();

        builder.pop(); // trigger

        SPEC = builder.build();
    }

    private ElementCombatConfig() {
    }
}
