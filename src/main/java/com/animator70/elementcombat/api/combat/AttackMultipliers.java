package com.animator70.elementcombat.api.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;

/**
 * 元素攻击等级换算工具：等级越高效果越强（每级倍率增量见配置）。
 * 火 / 冰 / 电三种攻击共用同一套倍率算法，避免多处实现不一致。
 */
public final class AttackMultipliers {

    private AttackMultipliers() {
    }

    /**
     * 根据攻击等级计算效果强度系数。
     *
     * @param level 攻击等级（1 起，I 级 = 1），上限已由触发层封顶
     * @return 强度系数（1.0 起步，每级 +配置倍率）
     */
    public static double of(int level) {
        return 1.0D + (level - 1) * ElementCombatConfig.COMBAT_LEVEL_MULTIPLIER.get();
    }
}
