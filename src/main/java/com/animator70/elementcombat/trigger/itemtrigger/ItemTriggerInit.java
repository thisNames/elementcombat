package com.animator70.elementcombat.trigger.itemtrigger;

import com.animator70.elementcombat.trigger.TriggerRegistry;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 物品触发方式注册编排：收敛触发器对象注册。
 * 物品定义与注册（触发资格物品）后续补充到本领域技术子包，本类只编排。
 */
public final class ItemTriggerInit {

    private ItemTriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 触发器对象注册（不可 N，单值）
        TriggerRegistry.register(new ItemTrigger());

        // 预留：物品定义与注册（DeferredRegister），后续补充
    }
}
