package com.animator70.elementcombat.trigger.effecttrigger.effect;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 触发效果注册：持有效果触发方式所用的「触发资格标记」效果。
 * 这些效果仅用于判断攻击者是否具备某元素的攻击能力，属于 trigger 领域；
 * 元素（element）本身不感知这些触发效果。
 */
public final class TriggerEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<MobEffect> FIRE_ATTACK = MOB_EFFECTS.register(
            "fire_attack",
            FireAttackEffect::new);

    public static final RegistryObject<MobEffect> ICE_ATTACK = MOB_EFFECTS.register(
            "ice_attack",
            IceAttackEffect::new);

    public static final RegistryObject<MobEffect> LIGHTNING_ATTACK = MOB_EFFECTS.register(
            "lightning_attack",
            LightningAttackEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
