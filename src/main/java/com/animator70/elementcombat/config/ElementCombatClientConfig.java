package com.animator70.elementcombat.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 客户端（CLIENT）配置：粒子、颜色等视觉效果，仅在客户端读取。
 * 按业务领域分组（AN 架构），与 common 配置语义一致。
 */
public class ElementCombatClientConfig {
    public static final ForgeConfigSpec SPEC;

    // —— 反应特效（粒子扩散范围）视觉 ——
    public static final ForgeConfigSpec.DoubleValue REACTION_GLOBAL_PARTICLE_SPREAD_SCALE;
    public static final ForgeConfigSpec.DoubleValue MELT_PARTICLE_SPREAD_SCALE;
    public static final ForgeConfigSpec.DoubleValue SUPERCONDUCT_PARTICLE_SPREAD_SCALE;
    public static final ForgeConfigSpec.DoubleValue OVERLOAD_PARTICLE_SPREAD_SCALE;

    // —— 雷元素（闪电链）视觉 ——
    public static final ForgeConfigSpec.IntValue LIGHTNING_OUTER_COLOR;
    public static final ForgeConfigSpec.IntValue LIGHTNING_INNER_COLOR;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_OUTER_OPACITY;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_INNER_OPACITY;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_CHAIN_WIDTH;
    public static final ForgeConfigSpec.IntValue LIGHTNING_SPREAD_DURATION;

    // —— 冰元素（冰块）视觉 ——
    public static final ForgeConfigSpec.DoubleValue ICE_BLOCK_WIDTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        // 反应特效（粒子扩散范围）
        builder.push("reaction");

        REACTION_GLOBAL_PARTICLE_SPREAD_SCALE = builder
                .comment("全局粒子扩散范围系数：作用于所有反应，实际系数 = 全局 × 各反应局部系数。1.0 = 现状不变。")
                .defineInRange("globalParticleSpreadScale", 1.0D, 0.2D, 3.0D);

        builder.push("melt");
        MELT_PARTICLE_SPREAD_SCALE = builder
                .comment("融化反应粒子扩散范围系数：1.0 = 现状不变；<1 收缩（粒子更集中），>1 扩大。")
                .defineInRange("particleSpreadScale", 1.0D, 0.2D, 3.0D);
        builder.pop();

        builder.push("superconduct");
        SUPERCONDUCT_PARTICLE_SPREAD_SCALE = builder
                .comment("超导反应粒子扩散范围系数：1.0 = 现状不变；<1 收缩（粒子更集中），>1 扩大。")
                .defineInRange("particleSpreadScale", 1.0D, 0.2D, 3.0D);
        builder.pop();

        builder.push("overload");
        OVERLOAD_PARTICLE_SPREAD_SCALE = builder
                .comment("超载反应粒子扩散范围系数：1.0 = 现状不变；<1 收缩（粒子更集中），>1 扩大。")
                .defineInRange("particleSpreadScale", 0.5D, 0.2D, 3.0D);
        builder.pop();

        builder.pop();

        // 雷元素（视觉）
        builder.push("element");
        builder.push("lightning");

        LIGHTNING_OUTER_COLOR = builder
                .comment("闪电链外层光晕颜色（十六进制 0xRRGGBB）。默认亮紫 0xB44DFF。")
                .defineInRange("outerColor", 0xB44DFF, 0x000000, 0xFFFFFF);

        LIGHTNING_INNER_COLOR = builder
                .comment("闪电链内芯颜色（十六进制 0xRRGGBB）。默认白色 0xFFFFFF。")
                .defineInRange("innerColor", 0xFFFFFF, 0x000000, 0xFFFFFF);

        LIGHTNING_OUTER_OPACITY = builder
                .comment("闪电链外层光晕的不透明度系数（0~1）。1.0 为完全不透明。")
                .defineInRange("outerOpacity", 0.9D, 0.0D, 1.0D);

        LIGHTNING_INNER_OPACITY = builder
                .comment("闪电链内芯的不透明度系数（0~1）。1.0 为完全不透明。")
                .defineInRange("innerOpacity", 1.0D, 0.0D, 1.0D);

        LIGHTNING_CHAIN_WIDTH = builder
                .comment("闪电链宽度系数：越大越粗、越小越细。")
                .defineInRange("chainWidth", 0.5D, 0.2D, 3.0D);

        LIGHTNING_SPREAD_DURATION = builder
                .comment("闪电链蔓延成型时长（tick）。0 = 瞬时成型（默认）；想蔓延推荐 5（有蔓延感且不拖沓）。")
                .defineInRange("spreadDuration", 0, 0, 20);

        builder.pop();
        builder.pop();

        // 冰元素（视觉）
        builder.push("element");
        builder.push("ice");

        ICE_BLOCK_WIDTH = builder
                .comment("冰块宽度系数（仅 x/z，高度 y 不变）：1.0 = 现状完全包裹；<1 收窄露出四肢；>1 加宽。")
                .defineInRange("blockWidth", 0.5D, 0.2D, 3.0D);

        builder.pop();
        builder.pop();

        SPEC = builder.build();
    }

    private ElementCombatClientConfig() {
    }
}
