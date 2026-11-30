package com.animator70.elementcombat.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 【元素反应】超导：冰 + 电 触发的反应标记效果，本身不产生副作用。
 * 实际额外伤害由 {@code ElementalReactionHelper} 在触发时直接结算。
 */
public class SuperconductEffect extends MobEffect {
    public SuperconductEffect() {
        super(MobEffectCategory.HARMFUL, 0xDA6EC4);
    }
}
