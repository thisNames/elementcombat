package com.animator70.elementcombat.element.ice;

import com.animator70.elementcombat.element.ice.effect.IceEffects;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 冰元素领域注册编排：收敛状态效果（{@link IceEffects}）的注册。
 * 具体效果定义归 effect 子领域，本类不直接持有任何注册项。
 */
public final class IceInit {

    public static void register(IEventBus bus) {
        IceEffects.register(bus);
    }
}
