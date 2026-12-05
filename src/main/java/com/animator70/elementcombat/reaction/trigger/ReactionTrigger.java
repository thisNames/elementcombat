package com.animator70.elementcombat.reaction.trigger;

import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.reaction.reactions.melt.MeltReaction;
import com.animator70.elementcombat.reaction.reactions.overload.OverloadReaction;
import com.animator70.elementcombat.reaction.reactions.superconduct.SuperconductReaction;

import net.minecraft.world.entity.LivingEntity;

/**
 * 元素反应触发层：对外唯一入口。
 *
 * 负责「某个元素被施加时，触发它与哪些已有元素的反应」的编排，把调用分发到各反应模块。
 * 映射（施加元素 → 反应）硬编码于此（已知表，见架构文档决策 7，不表驱动）。
 *
 * 外部（element 领域）只依赖本类，不直接接触引擎层（engine）与反应模块（melt / ...）。
 */
public final class ReactionTrigger {

    private ReactionTrigger() {
    }

    /**
     * 冰（frozen）被施加：触发融化（+火）与超导（+电）。
     */
    public static double applyFrozenReactions(LivingEntity target, int iceLevel) {
        double total = 0.0D;
        total += MeltReaction.apply(target, iceLevel, ElementType.ICE);
        total += SuperconductReaction.apply(target, iceLevel, ElementType.ICE);
        return total;
    }

    /**
     * 火（blaze）被施加：触发融化（+冰）与超载（+电）。
     */
    public static double applyBlazeReactions(LivingEntity target, int fireLevel) {
        double total = 0.0D;
        total += MeltReaction.apply(target, fireLevel, ElementType.FIRE);
        total += OverloadReaction.apply(target, fireLevel, ElementType.FIRE);
        return total;
    }

    /**
     * 电（shocked）被施加：触发超导（+冰）与超载（+火）。
     */
    public static double applyShockedReactions(LivingEntity target, int lightningLevel) {
        double total = 0.0D;
        total += SuperconductReaction.apply(target, lightningLevel, ElementType.LIGHTNING);
        total += OverloadReaction.apply(target, lightningLevel, ElementType.LIGHTNING);
        return total;
    }
}
