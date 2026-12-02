package com.animator70.elementcombat.reaction;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.reaction.effect.MeltEffect;
import com.animator70.elementcombat.reaction.effect.OverloadEffect;
import com.animator70.elementcombat.reaction.effect.SuperconductEffect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 元素反应领域注册：反应标记（融化/超导/超载）+ 超导音效。
 * 元素状态标记（frozen/blaze/shocked）归各元素领域注册（见各元素 Init）。
 */
public final class ReactionInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS,
            ElementCombatConstants.MODID);

    // 反应标记（冰+火=融化 / 冰+电=超导 / 火+电=超载）
    public static final RegistryObject<MobEffect> MELT = MOB_EFFECTS.register("melt", MeltEffect::new);
    public static final RegistryObject<MobEffect> SUPERCONDUCT = MOB_EFFECTS.register("superconduct",
            SuperconductEffect::new);
    public static final RegistryObject<MobEffect> OVERLOAD = MOB_EFFECTS.register("overload", OverloadEffect::new);

    // 超导音效
    public static final RegistryObject<SoundEvent> SUPERCONDUCT_SOUND = SOUND_EVENTS.register(
            "superconduct",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ElementCombatConstants.MODID, "superconduct")));

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
        SOUND_EVENTS.register(bus);
    }
}
