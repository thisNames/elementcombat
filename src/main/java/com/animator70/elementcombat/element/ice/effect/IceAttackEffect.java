package com.animator70.elementcombat.element.ice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 冰元素：作为攻击方式的标记 buff，本身不产生副作用
 */
public class IceAttackEffect extends MobEffect {
    public IceAttackEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x5AC4D8);
    }
}
