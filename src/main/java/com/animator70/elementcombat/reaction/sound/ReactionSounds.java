package com.animator70.elementcombat.reaction.sound;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 元素反应音效注册：超导音效（superconduct）。
 * 音效定义归 reaction 领域，注册编排由
 * {@link com.animator70.elementcombat.reaction.ReactionInit} 收敛调用。
 */
public final class ReactionSounds {

    private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<SoundEvent> SUPERCONDUCT_SOUND = SOUND_EVENTS.register(
            "superconduct",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ElementCombatConstants.MODID, "superconduct")));

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
