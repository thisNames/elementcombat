package com.animator70.elementcombat.element.ice.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.ice.effect.IceEffects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * 冰元素攻击影响：灭火 + 冰封标记 + 缓慢/挖掘疲劳。
 * 由 IceElement 委托调用，不对外直接暴露。
 */
public final class IceCombatHelper {

    private IceCombatHelper() {
    }

    /**
     * 应用冰元素攻击的全部影响。
     */
    public static void applyImpacts(LivingEntity target, int level, double multiplier) {
        extinguishFire(target);
        applyFrozenMarker(target, level);
        applySlowdown(target, multiplier);
    }

    /**
     * 灭火（冰克火）。
     */
    private static void extinguishFire(LivingEntity target) {
        target.clearFire();
    }

    /**
     * 施加冰封标记（amplifier 0 起 = level - 1）。
     */
    private static void applyFrozenMarker(LivingEntity target, int level) {
        target.addEffect(new MobEffectInstance(
                IceEffects.FROZEN.get(),
                ElementCombatConfig.ELEMENT_MARKER_DURATION.get(), level - 1));
    }

    /**
     * 施加缓慢 + 挖掘疲劳（固定等级，时长随等级增长）。
     */
    private static void applySlowdown(LivingEntity target, double multiplier) {
        int duration = (int) Math.round(ElementCombatConfig.ICE_SLOW_DURATION.get() * multiplier);
        int amplifier = ElementCombatConfig.ICE_SLOW_AMPLIFIER.get();

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, amplifier));
    }
}
