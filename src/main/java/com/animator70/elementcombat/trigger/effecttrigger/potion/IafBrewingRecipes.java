package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.List;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;

import net.minecraft.world.item.alchemy.Potions;

/**
 * 冰火传说基础酿造配方：粗制药水 + 龙材料 → 元素攻击药水。
 * 全项目唯一 import {@link IafItemRegistry} 的类（可选联动隔离）；纯配方数据，
 * 不感知门控（门控在 {@link TriggerPotionBrewing} 入口判断加载哪个来源）。
 * 龙血 / 龙心两种材料都能酿造，各元素基础药水共享对应 {@code X_ATTACK_ENABLE} 开关。
 */
final class IafBrewingRecipes {

    private IafBrewingRecipes() {
    }

    /** 基础配方：粗制药水 + 龙血/龙心 → 基础药水（3 元素 × 血/心 共 6 条） */
    static List<BrewingRecipeSpec> baseRecipes() {
        return List.of(
                // 火：火龙血 / 火龙心
                new BrewingRecipeSpec(
                        IafItemRegistry.FIRE_DRAGON_BLOOD.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.FIRE_ATTACK::get,
                        ElementCombatConfig.FIRE_ATTACK_ENABLE),
                new BrewingRecipeSpec(
                        IafItemRegistry.FIRE_DRAGON_HEART.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.FIRE_ATTACK::get,
                        ElementCombatConfig.FIRE_ATTACK_ENABLE),
                // 冰：冰龙血 / 冰龙心
                new BrewingRecipeSpec(
                        IafItemRegistry.ICE_DRAGON_BLOOD.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.ICE_ATTACK::get,
                        ElementCombatConfig.ICE_ATTACK_ENABLE),
                new BrewingRecipeSpec(
                        IafItemRegistry.ICE_DRAGON_HEART.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.ICE_ATTACK::get,
                        ElementCombatConfig.ICE_ATTACK_ENABLE),
                // 雷：电龙血 / 电龙心
                new BrewingRecipeSpec(
                        IafItemRegistry.LIGHTNING_DRAGON_BLOOD.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.LIGHTNING_ATTACK::get,
                        ElementCombatConfig.LIGHTNING_ATTACK_ENABLE),
                new BrewingRecipeSpec(
                        IafItemRegistry.LIGHTNING_DRAGON_HEART.get(),
                        () -> Potions.AWKWARD,
                        TriggerPotions.LIGHTNING_ATTACK::get,
                        ElementCombatConfig.LIGHTNING_ATTACK_ENABLE));
    }
}
