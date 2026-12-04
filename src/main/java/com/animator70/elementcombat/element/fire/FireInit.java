package com.animator70.elementcombat.element.fire;

import com.animator70.elementcombat.element.fire.effect.FireEffects;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 火元素领域注册编排：收敛状态效果（{@link FireEffects}）的注册。
 * 具体效果定义归 effect 子领域，本类不直接持有任何注册项。
 */
public final class FireInit {

    public static void register(IEventBus bus) {
        FireEffects.register(bus);
    }
}
