package com.animator70.elementcombat.element.fire.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 火元素：作为攻击方式的标记 buff，本身不产生副作用
 */
public class FireAttackEffect extends MobEffect {
    public FireAttackEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFE850A);
    }
}
