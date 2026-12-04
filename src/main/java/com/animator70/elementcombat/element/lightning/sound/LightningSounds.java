package com.animator70.elementcombat.element.lightning.sound;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 雷元素音效注册：雷电打击音效（lightning_strike）。
 * 音效定义归雷元素领域，注册编排由
 * {@link com.animator70.elementcombat.element.lightning.LightningInit} 收敛调用。
 */
public final class LightningSounds {

    private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<SoundEvent> LIGHTNING_STRIKE = SOUND_EVENTS.register(
            "lightning_strike",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ElementCombatConstants.MODID, "lightning_strike")));

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
