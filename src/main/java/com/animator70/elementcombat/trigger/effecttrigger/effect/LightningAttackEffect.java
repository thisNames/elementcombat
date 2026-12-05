package com.animator70.elementcombat.trigger.effecttrigger.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 雷元素触发效果：作为「持有效果触发」方式的资格标记，本身不产生副作用。
 * 攻击者持有此效果时，命中目标触发雷元素攻击。
 */
public class LightningAttackEffect extends MobEffect {
    public LightningAttackEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF48DEB);
    }
}
