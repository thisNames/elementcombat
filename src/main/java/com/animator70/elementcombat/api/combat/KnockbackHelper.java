package com.animator70.elementcombat.api.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.entity.LivingEntity;

/**
 * 击退工具：把目标沿「攻击者 → 目标」方向击退。
 * 实际击退强度 = 传入强度 × 全局击退系数（COMBAT_KNOCKBACK_BASE）。
 * 强度 ≤ 0 时不击退，统一在此短路，调用方无需各自判断。
 */
public final class KnockbackHelper {

    private KnockbackHelper() {
    }

    public static void knockback(LivingEntity target, LivingEntity attacker, float strength) {
        float scaled = strength * ElementCombatConfig.COMBAT_KNOCKBACK_BASE.get().floatValue();

        if (scaled <= 0.0F) {
            return;
        }

        double dx = attacker.getX() - target.getX();
        double dz = attacker.getZ() - target.getZ();

        target.knockback(scaled, dx, dz);
    }
}
