package com.animator70.elementcombat.trigger;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.trigger.effecttrigger.EffectTriggerInit;
import com.animator70.elementcombat.trigger.enchanttrigger.EnchantTriggerInit;
import com.animator70.elementcombat.trigger.itemtrigger.ItemTriggerInit;
import com.animator70.elementcombat.trigger.tic3trigger.Tic3TriggerInit;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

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

        // 匠魂3 可选联动：装了才注册（类加载隔离，防 NoClassDefFoundError）
        if (ModList.get().isLoaded(ElementCombatConstants.TIC3_MODID)) {
            Tic3TriggerInit.register(bus);
        }
    }
}
