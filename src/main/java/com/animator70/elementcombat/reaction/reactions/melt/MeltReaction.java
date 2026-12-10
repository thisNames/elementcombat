package com.animator70.elementcombat.reaction.reactions.melt;

import com.animator70.elementcombat.api.element.ElementStatusHelper;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.reaction.effect.ReactionEffects;
import com.animator70.elementcombat.reaction.engine.ReactionEngine;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

/**
 * 融化反应模块：冰 + 火。
 * 自包含本反应的全部知识——配对元素、反应标记、表现特效。触发编排见 trigger/ReactionTrigger。
 */
public final class MeltReaction {

    private MeltReaction() {
    }

    /**
     * 从「被施加元素」触发融化：另一半元素为冰/火中非 applied 的那个，存在时执行反应。
     * 反应伤害由引擎计算，表现由 {@link #applyImpacts} 编排。
     */
    public static double apply(LivingEntity target, int level, ElementType applied) {
        ElementType other = (applied == ElementType.ICE) ? ElementType.FIRE : ElementType.ICE;

        double damage = ReactionEngine.react(
                target,
                level,
                ElementStatusHelper.statusEffect(other),
                ReactionEffects.MELT.get());

        if (damage > 0) {
            applyImpacts(target);
        }

        return damage;
    }

    /**
     * 融化影响：收敛粒子与音效（可 N，独立方法）。
     */
    private static void applyImpacts(LivingEntity target) {
        spawnMeltParticles(target);
        playMeltSound(target);
    }

    /**
     * 融化粒子：白色水汽 + 火焰（服务端发包，原版粒子）。
     */
    private static void spawnMeltParticles(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() / 2.0D;
        double z = target.getZ();

        serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z, 8, 0.5D, 0.5D, 0.5D, 0.1D);
        serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 6, 0.4D, 0.4D, 0.4D, 0.1D);
    }

    /**
     * 融化音效：灭火音效。
     */
    private static void playMeltSound(LivingEntity target) {
        target.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.6F, 1.0F);
    }
}
