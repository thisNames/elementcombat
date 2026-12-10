package com.animator70.elementcombat.reaction.reactions.superconduct;

import com.animator70.elementcombat.api.element.ElementStatusHelper;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.reaction.effect.ReactionEffects;
import com.animator70.elementcombat.reaction.engine.ReactionEngine;
import com.animator70.elementcombat.reaction.sound.ReactionSounds;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import org.joml.Vector3f;

/**
 * 超导反应模块：冰 + 电。
 * 自包含本反应的全部知识——配对元素、反应标记、表现特效。触发编排见 trigger/ReactionTrigger。
 */
public final class SuperconductReaction {

    private SuperconductReaction() {
    }

    /**
     * 从「被施加元素」触发超导：另一半元素为冰/电中非 applied 的那个，存在时执行反应。
     * 反应伤害由引擎计算，表现由 {@link #applyImpacts} 编排。
     */
    public static double apply(LivingEntity target, int level, ElementType applied) {
        ElementType other = (applied == ElementType.ICE) ? ElementType.LIGHTNING : ElementType.ICE;

        double damage = ReactionEngine.react(
                target,
                level,
                ElementStatusHelper.statusEffect(other),
                ReactionEffects.SUPERCONDUCT.get());

        if (damage > 0) {
            applyImpacts(target);
        }

        return damage;
    }

    /**
     * 超导影响：收敛粒子与音效（可 N，独立方法）。
     */
    private static void applyImpacts(LivingEntity target) {
        spawnSuperconductParticles(target);
        playSuperconductSound(target);
    }

    /**
     * 超导粒子：亮紫色粒子 + 大冰晶（服务端发包，原版粒子）。
     */
    private static void spawnSuperconductParticles(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() / 2.0D;
        double z = target.getZ();

        serverLevel.sendParticles(new DustParticleOptions(
                new Vector3f(0.706F, 0.302F, 1.0F), 2.5F), x, y, z, 15, 1.0D, 1.0D, 1.0D, 0.25D);

        serverLevel.sendParticles(new DustParticleOptions(
                new Vector3f(0.8F, 0.9F, 1.0F), 3.5F), x, y, z, 10, 1.0D, 1.0D, 1.0D, 0.15D);
    }

    /**
     * 超导音效。
     */
    private static void playSuperconductSound(LivingEntity target) {
        target.playSound(ReactionSounds.SUPERCONDUCT_SOUND.get(), 0.2F, 0.8F);
    }
}
