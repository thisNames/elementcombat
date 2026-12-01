package com.animator70.elementcombat.trigger;

import net.minecraft.world.entity.LivingEntity;

/**
 * 触发器契约：决定「什么条件下触发元素攻击」。
 * 当前只有 effect（持有效果）一种实现，未来可扩展 item（手持物品）等。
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
