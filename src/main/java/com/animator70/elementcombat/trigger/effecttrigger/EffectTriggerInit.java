package com.animator70.elementcombat.trigger.effecttrigger;

import com.animator70.elementcombat.ModCreativeTab;
import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.effecttrigger.effect.TriggerEffects;
import com.animator70.elementcombat.trigger.effecttrigger.potion.TriggerPotions;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 效果触发方式注册编排：收敛触发资格标记效果 + 元素药水 + 触发器对象注册。
 * 效果 / 药水的定义与注册归各自子包，本类只编排。
 */
public final class EffectTriggerInit {

    private EffectTriggerInit() {
    }

    public static void register(IEventBus bus) {
        // 效果注册：触发资格标记效果
        TriggerEffects.register(bus);

        // 药水注册：元素攻击药水
        TriggerPotions.register(bus);

        // 触发器对象注册
        TriggerRegistry.register(new EffectTrigger());

        // 药水展示挂载到创造物品栏
        ModCreativeTab.addDisplayItems(TriggerPotions::collectDisplayItems);
    }
}
