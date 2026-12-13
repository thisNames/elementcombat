package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.List;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

/**
 * 默认 Minecraft 基础酿造配方：粗制药水 + 原版材料 → 元素攻击药水。
 * 纯配方数据，不感知联动门控（门控在 {@link TriggerPotionBrewing} 入口判断加载哪个来源）。
 */
final class DefaultBrewingRecipes {

    private DefaultBrewingRecipes() {
    }

    /** 基础配方：粗制药水 + 材料 → 基础药水（岩浆块 / 蓝冰 / 紫水晶块） */
    static List<BrewingRecipeSpec> baseRecipes() {
        return List.of(
                // 火：岩浆块
                new BrewingRecipeSpec(
                        Items.MAGMA_BLOCK,
                        () -> Potions.AWKWARD,
                        TriggerPotions.FIRE_ATTACK::get,
                        ElementCombatConfig.FIRE_ATTACK_ENABLE),
                // 冰：蓝冰
                new BrewingRecipeSpec(
                        Items.BLUE_ICE,
                        () -> Potions.AWKWARD,
                        TriggerPotions.ICE_ATTACK::get,
                        ElementCombatConfig.ICE_ATTACK_ENABLE),
                // 雷：紫水晶块
                new BrewingRecipeSpec(
                        Items.AMETHYST_BLOCK,
                        () -> Potions.AWKWARD,
                        TriggerPotions.LIGHTNING_ATTACK::get,
                        ElementCombatConfig.LIGHTNING_ATTACK_ENABLE));
    }
}
