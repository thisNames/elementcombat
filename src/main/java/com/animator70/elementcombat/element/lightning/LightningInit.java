package com.animator70.elementcombat.element.lightning;

import com.animator70.elementcombat.element.lightning.effect.LightningEffects;
import com.animator70.elementcombat.element.lightning.sound.LightningSounds;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 雷元素领域注册编排：收敛状态效果（{@link LightningEffects}）与音效（{@link LightningSounds}）的注册。
 * 具体效果与音效定义分别归 effect/sound 子领域，本类不直接持有任何注册项。
 */
public final class LightningInit {

    public static void register(IEventBus bus) {
        LightningEffects.register(bus);
        LightningSounds.register(bus);
    }
}
