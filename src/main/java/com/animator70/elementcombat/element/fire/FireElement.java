package com.animator70.elementcombat.element.fire;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.element.fire.combat.FireCombatHelper;
import com.animator70.elementcombat.element.fire.combat.FireDamage;
import com.animator70.elementcombat.element.fire.effect.FireEffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * 火元素攻击：对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 * 编排伤害（{@link FireDamage}）与影响（{@link FireCombatHelper}）。
 */
public class FireElement implements IElement {

    @Override
    public ElementType type() {
        return ElementType.FIRE;
    }

    @Override
    public MobEffect statusEffect() {
        return FireEffects.BLAZE.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int level) {
        double multiplier = AttackMultipliers.of(level);

        FireCombatHelper.applyImpacts(attacker, target, level, multiplier);

        return FireDamage.calculate(target, level, multiplier);
    }
}
