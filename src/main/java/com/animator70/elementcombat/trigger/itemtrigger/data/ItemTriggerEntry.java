package com.animator70.elementcombat.trigger.itemtrigger.data;

import com.animator70.elementcombat.api.element.ElementType;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

/**
 * 物品触发规则（纯数据）：ingredient（物品身份）+ nbt（部分 NBT 谓词）+ elements（元素列表）。
 * 解析归 {@link ItemTriggerReloadListener}，命中判定归触发器层。
 */
public record ItemTriggerEntry(
        Ingredient ingredient,
        NbtPredicate nbt,
        List<ElementLevel> elements) {

    /** 单条元素攻击：元素类型 + 等级。 */
    public record ElementLevel(ElementType type, int level) {
    }
}
