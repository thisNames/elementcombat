package com.animator70.elementcombat.trigger.itemtrigger;

import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.ITrigger;

import net.minecraft.world.entity.LivingEntity;

/**
 * 手持物品触发（预留）：攻击者手持特定物品时触发对应元素。
 * 当前为空实现，后续扩展。
 */
public class ItemTrigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        if (!ElementCombatConfig.TRIGGER_ITEM_ENABLED.get()) {
            return 0.0F;
        }

        // 预留：手持特定物品触发元素
        return 0.0F;
    }
}
