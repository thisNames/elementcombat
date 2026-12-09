package com.animator70.elementcombat.trigger;

import net.minecraft.world.entity.LivingEntity;

/**
 * 触发器契约：决定「什么条件下触发元素攻击」。
 * 当前有 effect（持有效果）、item（手持物品）、enchant（手持附魔）三种实现。
 * 职责：所有含伤害的触发方式都应实现此接口走自动调度（TriggerDispatcher 用 setAmount 叠加防无敌帧）；
 * 关于：trigger 领域并非「自动触发」本身，而是所有和触发相关的职责都收敛在 trigger 里。
 */
public interface ITrigger {

    /**
     * 判定是否满足触发条件，满足则触发对应元素。
     *
     * @param attacker 攻击者
     * @param target   目标
     * @return 本触发器贡献的额外伤害（由调用方统一累加结算）
     */
    float dispatch(LivingEntity attacker, LivingEntity target);
}
