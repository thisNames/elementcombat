package com.animator70.elementcombat.element.fire;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.element.fire.effect.BlazeEffect;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 火元素领域注册：元素状态标记（blaze）。
 */
public final class FireInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> BLAZE = MOB_EFFECTS.register("blaze", BlazeEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
