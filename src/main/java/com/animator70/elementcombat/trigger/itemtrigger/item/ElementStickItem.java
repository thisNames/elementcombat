package com.animator70.elementcombat.trigger.itemtrigger.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 元素木棍物品定义：通过 NBT 的 element 字段区分全元素 / 火 / 冰 / 雷四种变体。
 * 不可堆叠、发光（附魔光泽），贴图复用原版木棍。
 * 变体的 NBT 与独立显示名由 {@link ItemTriggerItems} 在创造物品栏中构造。
 */
public class ElementStickItem extends Item {

    public ElementStickItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
