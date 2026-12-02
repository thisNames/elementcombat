package com.animator70.elementcombat.reaction;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import org.joml.Vector3f;

/**
 * 元素反应引擎：集中处理元素互相触发的反应。
 *
 * 反应规则（顺序无关）：元素两两组合触发对应反应，具体配对见各 applyXxxReactions 方法。
 *
 * 元素状态效果（frozen / blaze / shocked）归各元素领域注册，本引擎通过
 * {@link ElementRegistry} + {@link IElement#statusEffect()} 契约查询，不直接 import 具体元素类。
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
     * 冰（frozen）被施加：检查目标已有的其他元素标记并触发对应反应，返回总反应伤害（不含结算）。
     */
    public static double applyFrozenReactions(LivingEntity target, int iceAmplifier) {
        int effectiveLevel = Math.min(iceAmplifier, ElementCombatConfig.ICE_MAX_LEVEL.get());
        double total = 0.0D;

        total += react(
                target,
                iceAmplifier,
                statusOf(ElementType.FIRE),
                ReactionInit.MELT.get(), effectiveLevel);
        total += react(
                target,
                iceAmplifier,
                statusOf(ElementType.LIGHTNING),
                ReactionInit.SUPERCONDUCT.get(),
                effectiveLevel);

        return total;
    }

    /**
     * 火（blaze）被施加：检查目标已有的其他元素标记并触发对应反应，返回总反应伤害（不含结算）。
     */
    public static double applyBlazeReactions(LivingEntity target, int fireAmplifier) {
        int effectiveLevel = Math.min(fireAmplifier, ElementCombatConfig.FIRE_MAX_LEVEL.get());
        double total = 0.0D;

        total += react(
                target,
                fireAmplifier,
                statusOf(ElementType.ICE),
                ReactionInit.MELT.get(),
                effectiveLevel);

        total += react(
                target,
                fireAmplifier,
                statusOf(ElementType.LIGHTNING),
                ReactionInit.OVERLOAD.get(),
                effectiveLevel);

        return total;
    }

    /**
     * 电（shocked）被施加：检查目标已有的其他元素标记并触发对应反应，返回总反应伤害（不含结算）。
     */
    public static double applyShockedReactions(LivingEntity target, int lightningAmplifier) {
        int effectiveLevel = Math.min(lightningAmplifier, ElementCombatConfig.LIGHTNING_MAX_LEVEL.get());
        double total = 0.0D;

        total += react(
                target,
                lightningAmplifier,
                statusOf(ElementType.ICE),
                ReactionInit.SUPERCONDUCT.get(),
                effectiveLevel);
        total += react(
                target,
                lightningAmplifier,
                statusOf(ElementType.FIRE),
                ReactionInit.OVERLOAD.get(),
                effectiveLevel);

        return total;
    }

    /**
     * 目标身上是否有指定元素的状态效果（供元素克制等逻辑查询）。
     */
    public static boolean hasStatus(LivingEntity target, ElementType type) {
        IElement element = ElementRegistry.get(type);
        return element != null && target.hasEffect(element.statusEffect());
    }

    /**
     * 获取指定元素的状态效果（用于反应判定）。元素未注册时返回 null。
     */
    private static MobEffect statusOf(ElementType type) {
        IElement element = ElementRegistry.get(type);
        return element == null ? null : element.statusEffect();
    }

    /**
     * 单个反应：目标身上存在 existingEffect 时，打上反应标记并返回该反应伤害，否则返回 0。
     * 不在此处结算伤害——伤害由调用方累加后一次性 hurt，避免无敌帧吞掉多段叠加。
     */
    private static double react(
            LivingEntity target,
            int appliedAmplifier,
            MobEffect existingEffect,
            MobEffect reactionMarker,
            int effectiveLevel) {
        // 是否启用了元素反应
        if (!ElementCombatConfig.REACTION_ENABLED.get()) {
            return 0.0D;
        }

        // 冷却/去重：目标已有该反应标记，不再触发
        if (target.hasEffect(reactionMarker)) {
            return 0.0D;
        }

        // 防御：状态元素未注册时 statusOf 返回 null，视为无该状态
        if (existingEffect == null) {
            return 0.0D;
        }

        // 是否存在已有的元素标记（冰/火/电）
        MobEffectInstance existing = target.getEffect(existingEffect);
        if (existing == null) {
            return 0.0D;
        }

        // 等级 1 起：I 级 = 1，乘积最高 3×3=9 → 90%
        int appliedLevel = appliedAmplifier + 1;
        int existingLevel = existing.getAmplifier() + 1;
        double percentage = appliedLevel * existingLevel * 0.1D;

        // 打反应标记（冷却随等级：等级越高冷却越长，与伤害成正比）
        int cooldown = (int) (ElementCombatConfig.REACTION_BASE_DURATION.get()
                * (1.0D + effectiveLevel * ElementCombatConfig.REACTION_COOLDOWN_PER_LEVEL.get()));
        target.addEffect(new MobEffectInstance(reactionMarker, cooldown, 0));

        // 反应特效（只有新反应才会走到这里，天然防抖）
        spawnReactionParticles(target, reactionMarker);

        return ElementCombatConfig.REACTION_BASE_DAMAGE.get() * percentage;
    }

    /**
     * 在目标身上生成元素反应的粒子特效与音效（仅服务端）。
     * 三种反应各配一组粒子 + 音效，视觉上可区分。
     */
    private static void spawnReactionParticles(LivingEntity target, MobEffect reactionMarker) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() / 2.0D;
        double z = target.getZ();

        if (reactionMarker == ReactionInit.MELT.get()) {
            // 融化：白色水汽 + 火焰
            serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z, 8, 0.5D, 0.5D, 0.5D, 0.1D);
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 6, 0.4D, 0.4D, 0.4D, 0.1D);

            target.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.6F, 1.0F);
        } else if (reactionMarker == ReactionInit.SUPERCONDUCT.get()) {
            // 超导：亮紫色粒子 + 大冰晶
            serverLevel.sendParticles(new DustParticleOptions(
                    new Vector3f(0.706F, 0.302F, 1.0F), 2.5F), x, y, z, 15, 1.0D, 1.0D, 1.0D, 0.25D);

            serverLevel.sendParticles(new DustParticleOptions(
                    new Vector3f(0.8F, 0.9F, 1.0F), 3.5F), x, y, z, 10, 1.0D, 1.0D, 1.0D, 0.15D);

            target.playSound(ReactionInit.SUPERCONDUCT_SOUND.get(), 0.2F, 0.8F);
        } else if (reactionMarker == ReactionInit.OVERLOAD.get()) {
            // 超载：爆炸（改小）+ 火焰（加量）
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 4, 0.3D, 0.3D, 0.3D, 0.1D);
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 14, 0.5D, 0.5D, 0.5D, 0.2D);

            target.playSound(SoundEvents.GENERIC_EXPLODE, 0.3F, 0.9F);
        }
    }
}
