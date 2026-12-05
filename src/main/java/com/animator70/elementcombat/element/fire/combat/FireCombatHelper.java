package com.animator70.elementcombat.element.fire.combat;

import com.animator70.elementcombat.api.combat.KnockbackHelper;
import com.animator70.elementcombat.api.element.ElementStatusHelper;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.fire.effect.FireEffects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 火元素攻击影响：点燃 + 烈焰标记 + 击退。
 * 由 FireElement 编排调用，不对外直接暴露。
 */
public final class FireCombatHelper {

    private FireCombatHelper() {
    }

    /**
     * 应用火元素攻击的影响（点燃 / 烈焰标记 / 击退）。
     */
    public static void applyImpacts(LivingEntity attacker, LivingEntity target, int level, double multiplier) {
        applyBurn(target, multiplier);
        applyBlazeMarker(target, level);
        applyKnockback(target, attacker, multiplier);
    }

    /**
     * 点燃目标（冰克火：目标带冰封状态时不点燃）。
     */
    private static void applyBurn(LivingEntity target, double multiplier) {
        if (!ElementStatusHelper.hasStatus(target, ElementType.ICE)) {
            target.setSecondsOnFire((int) Math.round(ElementCombatConfig.FIRE_BURN_DURATION.get() * multiplier));
        }
    }

    /**
     * 施加烈焰标记（amplifier 0 起 = level - 1）。
     */
    private static void applyBlazeMarker(LivingEntity target, int level) {
        target.addEffect(new MobEffectInstance(
                FireEffects.BLAZE.get(),
                ElementCombatConfig.ELEMENT_MARKER_DURATION.get(), level - 1));
    }

    /**
     * 击退目标：强度随等级增长（是否击退由 KnockbackHelper 内部短路）。
     */
    private static void applyKnockback(LivingEntity target, LivingEntity attacker, double multiplier) {
        float strength = (float) (ElementCombatConfig.FIRE_KNOCKBACK_BASE.get() * multiplier);
        KnockbackHelper.knockback(target, attacker, strength);
    }
}
