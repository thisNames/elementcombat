package com.animator70.elementcombat.element.ice;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.reaction.ReactionEngine;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * 冰元素攻击：冰封标记 + 缓慢 III + 挖掘疲劳 III（随等级持续）+ 灭火。
 * 对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 */
public class IceElement implements IElement {

    @Override
    public ElementType type() {
        return ElementType.ICE;
    }

    @Override
    public MobEffect attackEffect() {
        return IceInit.ICE_ATTACK.get();
    }

    @Override
    public MobEffect statusEffect() {
        return IceInit.FROZEN.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int amplifier) {
        double iceMultiplier = AttackMultipliers.of(
                amplifier,
                ElementCombatConfig.ICE_ATTACK_MAX_LEVEL.get());

        // 冰封标记的等级镜像冰元素之力的等级（缓慢/挖掘疲劳保持固定 III）
        int frozenAmplifier = amplifier;
        int duration = (int) Math.round(200 * iceMultiplier);

        // 冰克制火：直接灭火
        target.clearFire();

        // 添加效果
        target.addEffect(new MobEffectInstance(
                IceInit.FROZEN.get(),
                ReactionEngine.ELEMENT_MARKER_DURATION,
                frozenAmplifier));

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 2));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 2));

        // 元素反应：冰 + 火(融化) / 冰 + 电(超导)，返回反应伤害（不结算）
        double reactionDamage = ReactionEngine.applyFrozenReactions(target, amplifier);

        return (float) reactionDamage;
    }
}
