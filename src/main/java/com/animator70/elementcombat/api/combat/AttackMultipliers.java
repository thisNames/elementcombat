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
     * 根据攻击等级（amplifier）计算效果强度系数。
     *
     * @param amplifier 攻击等级的 amplifier（0 表示 I 级）
     * @param maxLevel  攻击等级上限（来自配置），超出部分按上限计算
     * @return 强度系数（1.0 起步，每级 +0.25）
     */
    public static double of(int amplifier, int maxLevel) {
        return 1.0D + Math.min(amplifier, maxLevel) * ElementCombatConfig.COMBAT_LEVEL_MULTIPLIER.get();
    }
}
