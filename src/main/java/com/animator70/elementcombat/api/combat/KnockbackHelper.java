package com.animator70.elementcombat.api.combat;

import net.minecraft.world.entity.LivingEntity;

/**
 * 击退工具：把目标沿「攻击者 → 目标」方向击退。
 */
public final class KnockbackHelper {

    private KnockbackHelper() {
    }

    public static void knockback(LivingEntity target, LivingEntity attacker, float strength) {
        double dx = attacker.getX() - target.getX();
        double dz = attacker.getZ() - target.getZ();

        target.knockback(strength, dx, dz);
    }
}
