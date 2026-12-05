package com.animator70.elementcombat.element.lightning.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.reaction.trigger.ReactionTrigger;

import net.minecraft.world.entity.LivingEntity;

/**
 * 雷元素基础伤害：中心目标的基础伤害 + 元素反应伤害，单一职责（纯计算，不在此结算）。
 * 伤害由入口 {@link com.animator70.elementcombat.element.lightning.LightningElement}
 * 返回，
 * 由触发层统一 setAmount 结算。
 */
public final class LightningDamage {

    private LightningDamage() {
    }

    /**
     * 计算中心目标本次攻击的总伤害（基础 + 反应，由调用方统一结算）。
     */
    public static float calculate(LivingEntity target, int level, double multiplier) {
        float base = (float) (ElementCombatConfig.LIGHTNING_CENTER_DAMAGE.get() * multiplier);
        double reaction = ReactionTrigger.applyShockedReactions(target, level);
        return base + (float) reaction;
    }
}
