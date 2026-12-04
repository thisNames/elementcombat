package com.animator70.elementcombat.element.ice;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.element.ice.combat.IceCombatHelper;
import com.animator70.elementcombat.element.ice.combat.IceDamage;
import com.animator70.elementcombat.element.ice.effect.IceEffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * 冰元素攻击：对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 * 编排影响与伤害：影响见 {@link IceCombatHelper}，伤害见 {@link IceDamage}。
 */
public class IceElement implements IElement {

    @Override
    public ElementType type() {
        return ElementType.ICE;
    }

    @Override
    public MobEffect statusEffect() {
        return IceEffects.FROZEN.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int level) {
        double multiplier = AttackMultipliers.of(level);

        IceCombatHelper.applyImpacts(target, level, multiplier);
        
        return IceDamage.calculate(target, level, multiplier);
    }
}
