package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 酿造配方描述：材料 + 输入药水 + 输出药水 + 启用开关（表驱动，自收敛）。
 * 输入/输出用 Supplier 延迟求值 —— Potion 注册在 RegisterEvent 完成后才可用，
 * 若在静态初始化时直接 .get() 会拿到 null。
 */
record BrewingRecipeSpec(
        Item ingredient,
        Supplier<Potion> input,
        Supplier<Potion> output,
        ForgeConfigSpec.BooleanValue enabled) {
}
