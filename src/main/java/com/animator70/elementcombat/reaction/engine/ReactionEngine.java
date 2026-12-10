package com.animator70.elementcombat.reaction.engine;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 元素反应引擎：反应的通用执行核心（唯一一份）。
 *
 * 只负责「判定 → 伤害计算 → 打标记」这条通用流水线，不关心具体是哪种反应：
 * - 反应配对（谁 + 谁）、标记由各反应模块（melt / superconduct / overload）提供；
 * - 本类通过 existingEffect / reactionMarker 参数接收，不直接感知具体反应。
 *
 * 反应表现（粒子 + 音效）不属于本层，由各反应模块在拿到伤害后自行编排。
 *
 * 伤害公式：单个反应伤害 = 反应基础伤害 × (施加元素等级 × 已有元素等级 × 0.1)。
 * 等级按 1 起算（I 级 = 1）。反应相关数值均从配置读取。
 *
 * 冷却/去重：用反应标记自身充当冷却计时器——目标已有该反应标记时不再触发。
 * 伤害合并：本类只负责「打标记 + 累加伤害」，由调用方把累加结果一次性 hurt。
 */
public final class ReactionEngine {

    private ReactionEngine() {
    }

    /**
     * 执行单个反应：目标身上存在 existingEffect 时，打上反应标记并返回该反应伤害，否则返回 0。
     * 不在此处结算伤害——伤害由调用方累加后一次性 hurt，避免无敌帧吞掉多段叠加。
     *
     * 返回值语义：0 = 未触发；&gt; 0 = 触发，返回反应伤害（去重判定保证「打标记」只执行一次）。
     * 调用方以「返回值 &gt; 0」作为触发信号，自行编排反应表现。
     *
     * @param appliedLevel   施加元素等级（1 起）
     * @param existingEffect 已有元素的状态效果（由反应模块传入）
     * @param reactionMarker 反应标记（由反应模块传入）
     */
    public static double react(
            LivingEntity target,
            int appliedLevel,
            MobEffect existingEffect,
            MobEffect reactionMarker) {
        // 是否存在效果？
        MobEffectInstance existing = resolveExistingInstance(target, existingEffect, reactionMarker);

        if (existing == null) {
            return 0.0D;
        }

        // 等级 1 起：I 级 = 1，乘积最高 3×3=9 → 90%
        int existingLevel = existing.getAmplifier() + 1;
        double percentage = appliedLevel * existingLevel * 0.1D;

        // 打反应标记（冷却随等级：等级越高冷却越长，与伤害成正比）
        int cooldown = (int) (ElementCombatConfig.REACTION_BASE_DURATION.get()
                * (1.0D + (appliedLevel - 1) * ElementCombatConfig.REACTION_COOLDOWN_PER_LEVEL.get()));

        // 施加标记效果（一次）
        target.addEffect(new MobEffectInstance(reactionMarker, cooldown, 0));

        // 基础伤害 * 本次反应伤害
        return ElementCombatConfig.REACTION_BASE_DAMAGE.get() * percentage;
    }

    /**
     * 入口校验：反应开关、冷却去重、状态元素注册、目标是否携带已有元素标记。
     * 任一条件不满足则返回 null（null = 不应触发反应）；否则返回目标身上的已有元素标记实例。
     */
    private static MobEffectInstance resolveExistingInstance(
            LivingEntity target,
            MobEffect existingEffect,
            MobEffect reactionMarker) {
        // 是否启用了元素反应
        if (!ElementCombatConfig.REACTION_ENABLED.get()) {
            return null;
        }

        // 冷却/去重：目标已有该反应标记，不再触发
        if (target.hasEffect(reactionMarker)) {
            return null;
        }

        // 防御：状态元素未注册时 statusEffect 返回 null，视为无该状态
        if (existingEffect == null) {
            return null;
        }

        // 是否存在已有的元素标记（冰/火/电），null 即未触发
        return target.getEffect(existingEffect);
    }
}
