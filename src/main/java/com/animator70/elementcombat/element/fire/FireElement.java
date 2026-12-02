package com.animator70.elementcombat.element.fire;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.combat.KnockbackHelper;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.reaction.ReactionEngine;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 火元素攻击：点燃 + 烈焰标记 + 击退（等级越高持续越久、击退越强）。
 * 对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 */
public class FireElement implements IElement {

    @Override
    public ElementType type() {
        return ElementType.FIRE;
    }

    @Override
    public MobEffect statusEffect() {
        return FireInit.BLAZE.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int amplifier) {
        double fireMultiplier = AttackMultipliers.of(
                amplifier,
                ElementCombatConfig.FIRE_MAX_LEVEL.get());

        // 烈焰标记的等级镜像火元素攻击的等级（例：3 级火元素 → 3 级烈焰）
        int blazeAmplifier = amplifier;

        // 燃烧时间随等级增加（冰克制火：目标身上有冰封状态时不点燃）
        if (!ReactionEngine.hasStatus(target, ElementType.ICE)) {
            target.setSecondsOnFire((int) Math.round(ElementCombatConfig.FIRE_BURN_DURATION.get() * fireMultiplier));
        }
        // 添加烈焰标记
        target.addEffect(new MobEffectInstance(
                FireInit.BLAZE.get(),
                ElementCombatConfig.ELEMENT_MARKER_DURATION.get(), blazeAmplifier));

        // 元素反应：检查目标已有元素标记并触发对应反应，返回反应伤害（不结算）
        double reactionDamage = ReactionEngine.applyBlazeReactions(target, amplifier);

        // 击退
        KnockbackHelper.knockback(target, attacker, (float) fireMultiplier);

        return (float) reactionDamage;
    }
}
