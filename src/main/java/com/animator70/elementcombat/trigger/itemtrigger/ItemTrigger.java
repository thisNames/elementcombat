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

        // 获取主手物品
        ItemStack used = attacker.getMainHandItem();

        // 空跳过（涵盖鸡呀、牛呀、铁傀儡等）
        if (used.isEmpty()) {
            return 0.0F;
        }

        // 使用索引表 O(1) 查看是否有这个物品
        List<ItemTriggerEntry> candidates = ItemTriggerIndex.candidates(used.getItem());

        // 如果没有此物品，则无需进入 NBT 校验
        if (candidates == null) {
            return 0.0F;
        }

        return tryTrigger(attacker, target, candidates, used);
    }

    /** 尝试触发 */
    private float tryTrigger(
            LivingEntity attacker,
            LivingEntity target,
            List<ItemTriggerEntry> candidates,
            ItemStack used) {
        // 查找匹配物品，含 NBT（注意：NBT 的组合是无限可能，无需去重，匹配首个即可返回）
        for (ItemTriggerEntry entry : candidates) {
            if (!entry.ingredient().test(used) || !entry.nbt().matches(used)) {
                continue;
            }

            // 总伤害
            float total = 0.0F;

            // 遍历元素列表（一个武器可以触发多个元素）
            for (ItemTriggerEntry.ElementLevel el : entry.elements()) {
                // 通过元素注册表获取对应攻击方式
                IElement element = ElementRegistry.get(el.type());

                // 如果元素不存在，则跳过
                if (element != null) {
                    total += element.onHit(attacker, target, el.level());
                }
            }

            // 直接返回本次伤害
            return total;
        }

        return 0.0F;
    }
}
