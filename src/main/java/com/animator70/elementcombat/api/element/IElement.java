package com.animator70.elementcombat.api.element;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * 元素契约（唯一对外接口）：定义一种「元素攻击」的触发方式与命中逻辑。
 *
 * 各元素（fire / ice / lightning）在 element 目录内实现本接口，
 * 并通过 {@link ElementRegistry} 收敛注册；外部（trigger）只依赖本接口，
 * 不直接 import 任何具体元素类，从而保持 api 层无反向依赖。
 */
public interface IElement {

    /**
     * 元素类型标识。
     */
    ElementType type();

    /**
     * 触发本元素需要攻击者持有的攻击 buff（当前触发方式为「持有效果」）。
     */
    MobEffect attackEffect();

    /**
     * 本元素攻击施加给目标的状态效果（frozen / blaze / shocked）。
     * 供反应系统通过 {@link ElementRegistry} 查询，避免直接 import 具体元素类。
     */
    MobEffect statusEffect();

    /**
     * 攻击命中目标时施加本元素效果。
     *
     * @param attacker  攻击者
     * @param target    目标
     * @param amplifier 攻击 buff 等级（0 表示 I 级）
     * @return 本元素贡献的额外伤害（不在此结算，由调用方统一累加）
     */
    float onHit(LivingEntity attacker, LivingEntity target, int amplifier);
}
