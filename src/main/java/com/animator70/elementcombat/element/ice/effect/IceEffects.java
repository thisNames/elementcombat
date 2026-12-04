package com.animator70.elementcombat.element.ice.effect;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 冰元素效果注册：元素状态标记（frozen）。
 * 状态效果定义归冰元素领域，注册编排由
 * {@link com.animator70.elementcombat.element.ice.IceInit} 收敛调用。
 */
public final class IceEffects {

    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> FROZEN = MOB_EFFECTS.register("frozen", FrozenEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
