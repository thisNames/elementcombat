package com.animator70.elementcombat.element.fire.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.reaction.trigger.ReactionTrigger;

import net.minecraft.world.entity.LivingEntity;

/**
 * 火元素伤害计算：元素基础伤害 + 元素反应伤害，单一职责（纯计算，不在此结算）。
 */
public final class FireDamage {

    private FireDamage() {
    }

    /**
     * 计算火元素本次攻击的总伤害（基础 + 反应，由调用方统一结算）。
     */
    public static float calculate(LivingEntity target, int level, double multiplier) {
        float base = baseDamage(multiplier);
        double reaction = reactionDamage(target, level);
        return base + (float) reaction;
    }

    /**
     * 元素基础伤害。
     */
    private static float baseDamage(double multiplier) {
        return (float) (ElementCombatConfig.FIRE_CENTER_DAMAGE.get() * multiplier);
    }

    /**
     * 元素反应伤害（委托反应引擎联动各元素）。
     */
    private static double reactionDamage(LivingEntity target, int level) {
        return ReactionTrigger.applyBlazeReactions(target, level);
    }
}
