package com.animator70.elementcombat.element.lightning;

import com.animator70.elementcombat.ElementCombat;
import com.animator70.elementcombat.element.lightning.effect.LightningAttackEffect;
import com.animator70.elementcombat.element.lightning.effect.ShockedEffect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 电元素领域注册：攻击 buff（lightning_attack）+ 元素状态标记（shocked）+ 雷电打击音效。
 */
public final class LightningInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombat.MODID);

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS,
            ElementCombat.MODID);

    public static final RegistryObject<MobEffect> LIGHTNING_ATTACK = MOB_EFFECTS.register("lightning_attack",
            LightningAttackEffect::new);

    public static final RegistryObject<MobEffect> SHOCKED = MOB_EFFECTS.register("shocked", ShockedEffect::new);

    public static final RegistryObject<SoundEvent> LIGHTNING_STRIKE = SOUND_EVENTS.register(
            "lightning_strike",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ElementCombat.MODID, "lightning_strike")));
}
