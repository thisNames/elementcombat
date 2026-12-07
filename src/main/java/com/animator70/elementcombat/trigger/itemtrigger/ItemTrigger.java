package com.animator70.elementcombat.trigger.itemtrigger;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.ITrigger;
import com.animator70.elementcombat.trigger.itemtrigger.data.ItemTriggerEntry;
import com.animator70.elementcombat.trigger.itemtrigger.data.ItemTriggerIndex;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 手持物品触发：攻击者主手物品命中 itemtrigger 数据包规则时，触发对应元素（可多元素累加）。
 * 查询 {@link ItemTriggerIndex}，只做命中判定 + 结算。
 */
public class ItemTrigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        if (!ElementCombatConfig.TRIGGER_ITEM_ENABLED.get()) {
            return 0.0F;
        }

        ItemStack used = attacker.getMainHandItem();
        if (used.isEmpty()) {
            return 0.0F;
        }

        List<ItemTriggerEntry> candidates = ItemTriggerIndex.candidates(used.getItem());
        if (candidates == null) {
            return 0.0F;
        }

        for (ItemTriggerEntry entry : candidates) {
            if (!entry.ingredient().test(used) || !entry.nbt().matches(used)) {
                continue;
            }
            float total = 0.0F;
            for (ItemTriggerEntry.ElementLevel el : entry.elements()) {
                IElement element = ElementRegistry.get(el.type());
                if (element != null) {
                    total += element.onHit(attacker, target, el.level());
                }
            }
            return total;
        }
        return 0.0F;
    }
}
