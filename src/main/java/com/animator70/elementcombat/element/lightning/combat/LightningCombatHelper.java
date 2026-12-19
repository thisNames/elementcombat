package com.animator70.elementcombat.element.lightning.combat;

import com.animator70.elementcombat.api.combat.EntityTransformHelper;
import com.animator70.elementcombat.api.combat.KnockbackHelper;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.lightning.chain.ChainLightningHelper;
import com.animator70.elementcombat.element.lightning.effect.LightningEffects;
import com.animator70.elementcombat.element.lightning.sound.LightningSounds;
import com.animator70.elementcombat.network.ModNetwork;
import com.animator70.elementcombat.reaction.trigger.ReactionTrigger;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 雷元素攻击特效：中心感电定身 + 实体转换 + 雷声 + 闪电链（AOE 链式伤害 + 感电 + 转换）+ 视觉同步。
 * 由 {@link com.animator70.elementcombat.element.lightning.LightningElement}
 * 编排调用，不对外直接暴露。
 */
public final class LightningCombatHelper {

    private LightningCombatHelper() {
    }

    /**
     * 应用雷元素攻击的全部特效（除中心基础伤害外的一切，含 AOE 链式伤害）。
     */
    public static void applyImpacts(LivingEntity attacker, LivingEntity target, int level, double multiplier) {
        applyCenterImpacts(attacker, target, level, multiplier);
        applyChainImpacts(attacker, target, level, multiplier);
    }

    /**
     * 中心目标特效：感电定身 + 实体转换 + 雷声 + 击退。
     */
    private static void applyCenterImpacts(LivingEntity attacker, LivingEntity target, int level, double multiplier) {
        applyShocked(target, level);
        EntityTransformHelper.applyConversion(target.level(), target);
        playStrikeSound(target);
        applyKnockback(target, attacker, multiplier);
    }

    /**
     * 闪电链特效：挑选链式目标 → 对每个链式目标结算伤害并施加感电/转换 → 视觉同步。
     */
    private static void applyChainImpacts(LivingEntity attacker, LivingEntity target, int level, double multiplier) {
        List<LivingEntity> chainTargets = ChainLightningHelper.selectTargets(target.level(), target, attacker, level);

        float chainDamageBase = (float) (ElementCombatConfig.LIGHTNING_CHAIN_DAMAGE_BASE.get() * multiplier);
        float chainDamageDecay = ElementCombatConfig.LIGHTNING_CHAIN_DAMAGE_DECAY.get().floatValue();

        List<LivingEntity> chain = new ArrayList<>();

        chain.add(target);

        for (int i = 0; i < chainTargets.size(); i++) {
            LivingEntity chained = chainTargets.get(i);

            chain.add(chained);

            float damage = chainDamageBase * Math.max(1.0F - i * chainDamageDecay, 0.1F);

            hurtChained(target.level(), chained, attacker, damage, level, multiplier);
        }

        sendChainVisual(target.level(), chain);
    }

    /**
     * 播放雷击音效。独立收敛，便于将来叠加多种音效。
     */
    private static void playStrikeSound(LivingEntity target) {
        target.playSound(LightningSounds.LIGHTNING_STRIKE.get(), 1.0F, 1.0F);
    }

    /**
     * 施加感电效果（amplifier 0 起 = level - 1）。独立收敛，便于将来扩展多种效果。
     */
    private static void applyShocked(LivingEntity target, int level) {
        target.addEffect(new MobEffectInstance(
                LightningEffects.SHOCKED.get(),
                ElementCombatConfig.ELEMENT_MARKER_DURATION.get(),
                level - 1));
    }

    /**
     * 击退目标：沿「远离攻击者」方向，强度随等级增长。
     * 定身开启（immobilize=true）时击退会被每 tick 清零，直接跳过，避免无效击退；
     * 0 强度由 KnockbackHelper 内部短路。
     */
    private static void applyKnockback(LivingEntity target, LivingEntity attacker, double multiplier) {
        if (ElementCombatConfig.LIGHTNING_IMMOBILIZE.get()) {
            return;
        }

        float strength = (float) (ElementCombatConfig.LIGHTNING_KNOCKBACK_BASE.get() * multiplier);

        KnockbackHelper.knockback(target, attacker, strength);
    }

    /**
     * 链式目标：结算电击伤害 + 施加感电 + 实体转换（先伤害后转换，替换型转换不丢伤害）。
     */
    private static void hurtChained(
            Level level,
            LivingEntity entity,
            LivingEntity attacker,
            float damage,
            int attackLevel,
            double multiplier) {
        dealChainDamage(level, entity, attacker, damage, attackLevel);
        applyShocked(entity, attackLevel);
        EntityTransformHelper.applyConversion(level, entity);
        applyKnockback(entity, attacker, multiplier);
    }

    /**
     * 链式伤害结算：计算反应伤害 + 结算电击（原版雷击 or 魔法电，击杀归属按配置）。
     */
    private static void dealChainDamage(
            Level level,
            LivingEntity entity,
            LivingEntity attacker,
            float damage,
            int attackLevel) {
        // 我要参与反应
        double reactionDamage = ReactionTrigger.applyShockedReactions(entity, attackLevel);
        // 总伤害 = 电击伤害 + 反应伤害
        float totalDamage = damage + (float) reactionDamage;

        // 是否使用原版雷击
        if (ElementCombatConfig.LIGHTNING_USE_VANILLA.get()) {
            entity.hurt(level.damageSources().lightningBolt(), totalDamage);
        } else {
            // 链式伤害击杀归属：true=归属玩家（拉仇恨+掉经验/掉落），false=不归属。
            // owner 非空时 getEntity() 为攻击者，链式目标会连带触发元素攻击（同 tick 重入由 cooldown 边界下限挡住）。
            Entity owner = ElementCombatConfig.LIGHTNING_CHAIN_KILL_CREDIT.get() ? attacker : null;

            entity.hurt(level.damageSources().indirectMagic(attacker, owner), totalDamage);
        }
    }

    /**
     * 把「中心 + 链式目标」的坐标通过包发给客户端渲染闪电链粒子（仅服务端、至少两个点）。
     */
    private static void sendChainVisual(Level level, List<LivingEntity> chain) {
        // 至少两个点，且非客户端
        if (!level.isClientSide && chain.size() >= 2 && level instanceof ServerLevel serverLevel) {
            List<Vec3> positions = new ArrayList<>();

            for (LivingEntity e : chain) {
                positions.add(e.position().add(0.0D, e.getBbHeight() / 2.0D, 0.0D));
            }

            // 发送闪电链粒子
            ModNetwork.sendChainLightning(serverLevel, chain.get(0).blockPosition(), positions);
        }
    }
}
