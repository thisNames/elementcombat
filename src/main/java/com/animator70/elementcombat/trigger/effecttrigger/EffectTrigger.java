package com.animator70.elementcombat.trigger.effecttrigger;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.ITrigger;
import com.animator70.elementcombat.trigger.effecttrigger.effect.TriggerEffects;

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
        if (!ElementCombatConfig.TRIGGER_EFFECT_ENABLED.get()) {
            return 0.0F;
        }

        float total = 0.0F;

        total += tryTrigger(attacker, target, TriggerEffects.FIRE_ATTACK, ElementType.FIRE,
                ElementCombatConfig.FIRE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, TriggerEffects.ICE_ATTACK, ElementType.ICE,
                ElementCombatConfig.ICE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, TriggerEffects.LIGHTNING_ATTACK, ElementType.LIGHTNING,
                ElementCombatConfig.LIGHTNING_MAX_LEVEL.get());

        return total;
    }

    /** 尝试触发 */
    private float tryTrigger(
            LivingEntity attacker,
            LivingEntity target,
            RegistryObject<MobEffect> effect,
            ElementType type,
            int maxLevel) {
        // 获取对象身上效果实例
        MobEffectInstance instance = attacker.getEffect(effect.get());

        if (instance == null) {
            return 0.0F;
        }

        // 获取对应元素攻击方式
        IElement element = ElementRegistry.get(type);

        if (element == null) {
            return 0.0F;
        }

        // 触发层统一做 0→1 转换 + 封顶（[1, maxLevel]），元素层只认 level
        int level = Math.max(1, Math.min(instance.getAmplifier() + 1, maxLevel));

        return element.onHit(attacker, target, level);
    }
}
