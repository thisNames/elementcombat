package com.animator70.elementcombat.trigger;

import com.animator70.elementcombat.trigger.effecttrigger.EffectTriggerInit;
import com.animator70.elementcombat.trigger.enchanttrigger.EnchantTriggerInit;
import com.animator70.elementcombat.trigger.itemtrigger.ItemTriggerInit;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 触发领域注册编排：编排各触发方式的注册。
 */
public final class TriggerInit {

    private TriggerInit() {
    }

    public static void register(IEventBus bus) {
        EffectTriggerInit.register(bus);
        ItemTriggerInit.register(bus);
        EnchantTriggerInit.register(bus);
    }
}
