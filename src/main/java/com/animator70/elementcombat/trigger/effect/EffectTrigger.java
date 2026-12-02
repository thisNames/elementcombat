package com.animator70.elementcombat.trigger.effect;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.trigger.ITrigger;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import net.minecraftforge.registries.RegistryObject;

/**
 * 持有效果触发：攻击者持有对应触发效果时，触发对应元素。
 * 「触发效果 → 元素」映射归本领域维护，元素（element）不感知触发效果。
 */
public class EffectTrigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        float total = 0.0F;

        total += tryTrigger(attacker, target, TriggerEffects.FIRE_ATTACK, ElementType.FIRE);
        total += tryTrigger(attacker, target, TriggerEffects.ICE_ATTACK, ElementType.ICE);
        total += tryTrigger(attacker, target, TriggerEffects.LIGHTNING_ATTACK, ElementType.LIGHTNING);

        return total;
    }

    private float tryTrigger(
            LivingEntity attacker,
            LivingEntity target,
            RegistryObject<MobEffect> effect,
            ElementType type) {
        MobEffectInstance instance = attacker.getEffect(effect.get());
        if (instance == null) {
            return 0.0F;
        }

        IElement element = ElementRegistry.get(type);
        if (element == null) {
            return 0.0F;
        }

        return element.onHit(attacker, target, instance.getAmplifier());
    }
}
