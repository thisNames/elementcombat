package com.animator70.elementcombat.trigger.effecttrigger;

import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.effecttrigger.effect.TriggerEffects;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 效果触发方式注册编排：收敛触发资格标记效果 + 触发器对象注册。
 * 效果定义与注册归 effect/ 子包，本类只编排。
 */
public final class EffectTriggerInit {

    private EffectTriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 效果注册：触发资格标记效果（不可 N，单值）
        TriggerEffects.register(bus);

        // 触发器对象注册（不可 N，单值）
        TriggerRegistry.register(new EffectTrigger());
    }
}
