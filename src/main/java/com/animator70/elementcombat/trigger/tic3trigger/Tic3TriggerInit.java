package com.animator70.elementcombat.trigger.tic3trigger;

import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.tic3trigger.modifier.Tic3Modifiers;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 匠魂3 触发方式注册编排：收敛能力注册 + 触发器对象注册。
 * 能力定义与注册归 modifier 子包，本类只编排（对齐 EnchantTriggerInit）。
 * 注：可选联动门控（ModList.isLoaded）在 TriggerInit 层，本类不感知。
 */
public final class Tic3TriggerInit {

    private Tic3TriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 能力注册：元素攻击能力
        Tic3Modifiers.register(bus);

        // 触发器对象注册
        TriggerRegistry.register(new Tic3Trigger());
    }
}
