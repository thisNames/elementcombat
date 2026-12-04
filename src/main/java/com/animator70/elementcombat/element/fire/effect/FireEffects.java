package com.animator70.elementcombat.element.fire.effect;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 火元素效果注册：元素状态标记（blaze）。
 * 状态效果定义归火元素领域，注册编排由
 * {@link com.animator70.elementcombat.element.fire.FireInit} 收敛调用。
 */
public final class FireEffects {

    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> BLAZE = MOB_EFFECTS.register("blaze", BlazeEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
