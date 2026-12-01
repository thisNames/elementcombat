package com.animator70.elementcombat.element.lightning.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 雷元素：作为攻击方式的标记 buff，本身不产生副作用
 */
public class LightningAttackEffect extends MobEffect {
    public LightningAttackEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF48DEB);
    }
}
