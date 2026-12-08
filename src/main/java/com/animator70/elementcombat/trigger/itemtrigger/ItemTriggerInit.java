package com.animator70.elementcombat.trigger.itemtrigger;

import com.animator70.elementcombat.ModCreativeTab;
import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.itemtrigger.item.ItemTriggerItems;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 物品触发方式注册编排：收敛物品注册 + 触发器对象注册。
 * 物品定义与注册归 item 子包，本类只编排。
 */
public final class ItemTriggerInit {

    private ItemTriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 物品注册
        ItemTriggerItems.register(bus);

        // 触发器对象注册
        TriggerRegistry.register(new ItemTrigger());

        // 元素木棍变体挂载到创造物品栏
        ModCreativeTab.addDisplayItems(ItemTriggerItems::collectDisplayItems);
    }
}
