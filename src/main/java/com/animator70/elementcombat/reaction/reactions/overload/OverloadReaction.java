package com.animator70.elementcombat.reaction.reactions.overload;

import com.animator70.elementcombat.api.element.ElementStatusHelper;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.network.ModNetwork;
import com.animator70.elementcombat.reaction.ReactionType;
import com.animator70.elementcombat.reaction.effect.ReactionEffects;
import com.animator70.elementcombat.reaction.engine.ReactionEngine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 超载反应模块：火 + 电。
 * 自包含本反应的全部知识——配对元素、反应标记、表现特效。触发编排见 trigger/ReactionTrigger。
 */
public final class OverloadReaction {

    private OverloadReaction() {
    }

    /**
     * 从「被施加元素」触发超载：另一半元素为火/电中非 applied 的那个，存在时执行反应。
     * 反应伤害由引擎计算，表现由 {@link #applyImpacts} 编排。
     */
    public static double apply(LivingEntity target, int level, ElementType applied) {
        ElementType other = (applied == ElementType.FIRE) ? ElementType.LIGHTNING : ElementType.FIRE;

        double damage = ReactionEngine.react(
                target,
                level,
                ElementStatusHelper.statusEffect(other),
                ReactionEffects.OVERLOAD.get());

        if (damage > 0) {
            applyImpacts(target);
        }

        return damage;
    }

    /**
     * 超载影响：收敛粒子与音效（可 N，独立方法）。
     */
    private static void applyImpacts(LivingEntity target) {
        spawnOverloadParticles(target);
        playOverloadSound(target);
    }

    /**
     * 超载粒子：发包给客户端渲染（爆炸 + 火焰）。
     */
    private static void spawnOverloadParticles(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 pos = new Vec3(target.getX(), target.getY() + target.getBbHeight() / 2.0D, target.getZ());

        // 发送粒子包
        ModNetwork.sendReactionEffect(serverLevel, pos, ReactionType.OVERLOAD);
    }

    /**
     * 超载音效：爆炸音效。
     */
    private static void playOverloadSound(LivingEntity target) {
        target.playSound(SoundEvents.GENERIC_EXPLODE, 0.3F, 0.9F);
    }
}
