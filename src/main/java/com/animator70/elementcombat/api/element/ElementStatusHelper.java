package com.animator70.elementcombat.api.element;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * 元素状态查询：通过 {@link ElementRegistry} + {@link IElement#statusEffect()} 契约查询元素状态，
 * 不直接 import 具体元素类。供元素克制判定（如冰克火）与反应判定使用。
 */
public final class ElementStatusHelper {

    private ElementStatusHelper() {
    }

    /**
     * 获取指定元素的状态效果；元素未注册时返回 null。
     */
    public static MobEffect statusEffect(ElementType type) {
        IElement element = ElementRegistry.get(type);
        return element == null ? null : element.statusEffect();
    }

    /**
     * 目标身上是否有指定元素的状态效果。
     */
    public static boolean hasStatus(LivingEntity target, ElementType type) {
        MobEffect effect = statusEffect(type);
        return effect != null && target.hasEffect(effect);
    }
}
