package com.animator70.elementcombat.trigger.enchanttrigger;

import com.animator70.elementcombat.ModCreativeTab;
import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.enchanttrigger.enchantment.TriggerEnchantments;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 附魔触发方式注册编排：收敛附魔注册 + 触发器对象注册。
 * 附魔定义与注册归 enchantment 子包，本类只编排。
 */
public final class EnchantTriggerInit {

    private EnchantTriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 附魔注册：元素攻击附魔
        TriggerEnchantments.register(bus);

        // 触发器对象注册
        TriggerRegistry.register(new EnchantTrigger());

        // 附魔书挂载到创造物品栏
        ModCreativeTab.addDisplayItems(TriggerEnchantments::collectDisplayItems);
    }
}
