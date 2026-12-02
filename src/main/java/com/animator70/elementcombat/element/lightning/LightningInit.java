package com.animator70.elementcombat.element.lightning;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.element.lightning.effect.ShockedEffect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 电元素领域注册：元素状态标记（shocked）+ 雷电打击音效。
 */
public final class LightningInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> SHOCKED = MOB_EFFECTS.register("shocked", ShockedEffect::new);

    public static final RegistryObject<SoundEvent> LIGHTNING_STRIKE = SOUND_EVENTS.register(
            "lightning_strike",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ElementCombatConstants.MODID, "lightning_strike")));

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
        SOUND_EVENTS.register(bus);
    }
}
