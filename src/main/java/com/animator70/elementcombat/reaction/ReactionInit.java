package com.animator70.elementcombat.reaction;

import com.animator70.elementcombat.reaction.effect.ReactionEffects;
import com.animator70.elementcombat.reaction.sound.ReactionSounds;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 元素反应领域注册编排：收敛反应标记（{@link ReactionEffects}）与音效（{@link ReactionSounds}）的注册。
 * 具体效果与音效定义分别归 effect / sound 子领域，本类不直接持有任何注册项。
 */
public final class ReactionInit {

    public static void register(IEventBus bus) {
        ReactionEffects.register(bus);
        ReactionSounds.register(bus);
    }
}
