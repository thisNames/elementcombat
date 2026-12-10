package com.animator70.elementcombat.reaction.effect;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 元素反应效果注册：反应标记（melt / superconduct / overload）。
 * 反应标记定义归 reaction 领域，注册编排由
 * {@link com.animator70.elementcombat.reaction.ReactionInit} 收敛调用。
 */
public final class ReactionEffects {

    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> MELT = MOB_EFFECTS.register(
            "melt",
            MeltEffect::new);
    public static final RegistryObject<MobEffect> SUPERCONDUCT = MOB_EFFECTS.register(
            "superconduct",
            SuperconductEffect::new);
    public static final RegistryObject<MobEffect> OVERLOAD = MOB_EFFECTS.register(
            "overload",
            OverloadEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
