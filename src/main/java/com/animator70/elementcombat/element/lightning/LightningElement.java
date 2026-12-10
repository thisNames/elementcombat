package com.animator70.elementcombat.element.lightning;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.element.lightning.combat.LightningCombatHelper;
import com.animator70.elementcombat.element.lightning.combat.LightningCooldown;
import com.animator70.elementcombat.element.lightning.combat.LightningDamage;
import com.animator70.elementcombat.element.lightning.effect.LightningEffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * 雷元素攻击：闪电链（带冷却，防止手速过快导致鬼畜）。
 * 对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 * 编排基础伤害（{@link LightningDamage}）与攻击特效（{@link LightningCombatHelper}）。
 */
public class LightningElement implements IElement {

    @Override
    public ElementType type() {
        return ElementType.LIGHTNING;
    }

    @Override
    public MobEffect statusEffect() {
        return LightningEffects.SHOCKED.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int level) {
        // 冷却检查 + 记录
        if (!LightningCooldown.tryTrigger(attacker)) {
            return 0.0F;
        }

        // 目标已死或无敌则不触发（对齐原 createChainLightning 的前置短路）
        if (target.isDeadOrDying() || target.isInvulnerable()) {
            return 0.0F;
        }

        double multiplier = AttackMultipliers.of(level);
        float damage = LightningDamage.calculate(target, level, multiplier);

        // 应用影响
        LightningCombatHelper.applyImpacts(attacker, target, level, multiplier);

        return damage;
    }
}
