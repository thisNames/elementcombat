package com.animator70.elementcombat.element.lightning.chain;

import com.animator70.elementcombat.api.combat.AttackMultipliers;
import com.animator70.elementcombat.api.combat.EntityTransformHelper;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.lightning.LightningInit;
import com.animator70.elementcombat.network.ModNetwork;
import com.animator70.elementcombat.reaction.ReactionEngine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 【电龙】闪电链逻辑：以被击中的目标为中心，向四周方向均衡地发散闪电，
 * 被链到的目标也会受到电击伤害。
 *
 * 整体流程：
 * 1. 被击中的目标（中心）先受到闪电伤害，并播放一次雷声；
 * 2. 找出中心周围 RANGE 范围内所有可被链到的目标；
 * 3. 用“方向均衡”算法挑出最多 MAX_CHAIN_TARGETS 个，避免都朝一个方向；
 * 4. 把「中心 + 被链目标」的实体 ID 通过包发给客户端，由客户端渲染闪电链粒子。
 *
 * 所有数值均从 {@link ElementCombatConfig} 读取，可在配置文件中调整。
 */
public class ChainLightningHelper {
    // 每级固定成长量：半径每级 +2 格，目标数每级 +1（起始值与上限可配置）
    private static final int RANGE_PER_LEVEL = 2;
    private static final int TARGETS_PER_LEVEL = 1;

    /**
     * 以被击中的目标为中心生成闪电链。
     *
     * @param level     当前世界
     * @param target    被击中的目标（闪电链的中心）
     * @param attacker  攻击者（拥有电龙之力效果的实体）
     * @param amplifier 攻击者电龙之力 buff 的等级，用于增强伤害并镜像为感电的等级
     */
    public static float createChainLightning(
            Level level,
            LivingEntity target,
            LivingEntity attacker,
            int amplifier) {
        // 目标已死或无敌则直接返回
        if (target.isDeadOrDying() || target.isInvulnerable()) {
            return 0.0F;
        }

        // —— 从配置读取参数 ——
        int maxLevel = ElementCombatConfig.LIGHTNING_ATTACK_MAX_LEVEL.get();
        int effectiveLevel = Math.min(amplifier, maxLevel);
        double damageMultiplier = AttackMultipliers.of(amplifier, maxLevel);

        int range = Math.min(
                ElementCombatConfig.CHAIN_RANGE.get(),
                ElementCombatConfig.CHAIN_RANGE_BASE.get() + effectiveLevel * RANGE_PER_LEVEL);

        int maxTargets = Math.min(
                ElementCombatConfig.CHAIN_MAX_TARGETS.get(),
                ElementCombatConfig.CHAIN_MAX_TARGETS_BASE.get() + effectiveLevel * TARGETS_PER_LEVEL);

        float centerDamage = (float) (ElementCombatConfig.CHAIN_CENTER_DAMAGE.get() * damageMultiplier);
        float chainDamageBase = (float) (ElementCombatConfig.CHAIN_DAMAGE_BASE.get() * damageMultiplier);
        float chainDamageDecay = ElementCombatConfig.CHAIN_DAMAGE_DECAY.get().floatValue();

        // 实体集合
        List<LivingEntity> chain = new ArrayList<>();
        Set<LivingEntity> visited = new HashSet<>();

        chain.add(target);
        visited.add(target);

        // 中心目标：计算伤害 + 施加感电/变体转换，但不结算伤害（伤害由调用方合并到玩家攻击里）
        float centerTotal = centerLightning(level, target, amplifier, centerDamage);

        // 被攻击到的身上播放雷声
        target.playSound(LightningInit.LIGHTNING_STRIKE.get(), 1.0F, 1.0F);

        // ------ 后面的都是被链目标，属于独立的 hurt 逻辑 ------
        AABB box = target.getBoundingBox().inflate(range);

        boolean pvpAllowed = level instanceof ServerLevel serverLevel && serverLevel.getServer().isPvpAllowed();

        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> canChainTo(e, attacker, visited, pvpAllowed));

        List<LivingEntity> selected = selectBalanced(candidates, target, maxTargets);

        for (int i = 0; i < selected.size(); i++) {
            LivingEntity chained = selected.get(i);
            chain.add(chained);

            float damage = chainDamageBase * Math.max(1.0F - i * chainDamageDecay, 0.1F);
            hurtWithLightning(level, chained, attacker, damage, amplifier);
        }

        // ------ 仅在服务端发送包（客户端由包处理器生成闪电链粒子）------
        if (!level.isClientSide && chain.size() >= 2 && level instanceof ServerLevel serverLevel) {
            List<Vec3> positions = new ArrayList<>();

            for (LivingEntity e : chain) {
                positions.add(e.position().add(0.0D, e.getBbHeight() / 2.0D, 0.0D));
            }

            ModNetwork.sendChainLightning(serverLevel, target.blockPosition(), positions);
        }

        // 是返回中心伤害，因为电链属于独立的伤害，不与玩家攻击里的伤害合并
        return centerTotal;
    }

    /**
     * 判断某个实体是否能被闪电链链到（是否受到电击伤害与感电）
     */
    private static boolean canChainTo(
            LivingEntity entity,
            LivingEntity attacker,
            Set<LivingEntity> visited,
            boolean pvpAllowed) {
        if (entity == attacker) {
            return false;
        }
        if (visited.contains(entity)) {
            return false;
        }
        if (entity.isDeadOrDying() || entity.isInvulnerable()) {
            return false;
        }

        return !shouldExcludePlayerTarget(attacker, entity, pvpAllowed);
    }

    /**
     * 判断“目标玩家”是否应被排除在闪电链之外。
     */
    private static boolean shouldExcludePlayerTarget(LivingEntity attacker, LivingEntity target, boolean pvpAllowed) {
        return attacker instanceof Player && target instanceof Player && !pvpAllowed;
    }

    /**
     * 方向均衡选择：从候选目标中挑出最多 maxCount 个，让它们相对中心的方向尽量分散。
     */
    private static List<LivingEntity> selectBalanced(List<LivingEntity> candidates, LivingEntity center, int maxCount) {
        List<LivingEntity> selected = new ArrayList<>();

        if (candidates.isEmpty()) {
            return selected;
        }

        List<LivingEntity> remaining = new ArrayList<>(candidates);

        remaining.sort(Comparator.comparingDouble(e -> e.distanceToSqr(center)));
        selected.add(remaining.remove(0));

        while (selected.size() < maxCount && !remaining.isEmpty()) {
            int bestIndex = -1;
            double bestDiversity = -1.0D;

            for (int i = 0; i < remaining.size(); i++) {
                double diversity = directionDiversity(remaining.get(i), center, selected);

                if (diversity > bestDiversity) {
                    bestDiversity = diversity;
                    bestIndex = i;
                }
            }

            if (bestIndex < 0) {
                break;
            }

            selected.add(remaining.remove(bestIndex));
        }

        return selected;
    }

    /**
     * 计算候选目标相对中心的方向，与所有已选目标方向的最小夹角
     */
    private static double directionDiversity(LivingEntity candidate, LivingEntity center, List<LivingEntity> selected) {
        double angle = horizontalAngle(center, candidate);
        double minDiff = Double.MAX_VALUE;

        for (LivingEntity s : selected) {
            minDiff = Math.min(minDiff, angleDiff(angle, horizontalAngle(center, s)));
        }

        return minDiff;
    }

    /**
     * 计算目标相对中心在水平面（XZ 平面）上的方向角，范围 [-PI, PI]
     */
    private static double horizontalAngle(LivingEntity center, LivingEntity entity) {
        double dx = entity.getX() - center.getX();
        double dz = entity.getZ() - center.getZ();

        return Math.atan2(dz, dx);
    }

    /**
     * 计算两个方向角的角度差，并处理角度环绕问题，返回值为 [0, PI]
     */
    private static double angleDiff(double a, double b) {
        double diff = Math.abs(a - b);

        return diff > Math.PI ? 2.0D * Math.PI - diff : diff;
    }

    /**
     * 中心目标：计算电击 + 元素反应的总伤害，并施加感电与变体转换，但不结算伤害。
     */
    private static float centerLightning(
            Level level,
            LivingEntity entity,
            int amplifier,
            float damage) {
        double reactionDamage = ReactionEngine.applyShockedReactions(entity, amplifier);
        float totalDamage = damage + (float) reactionDamage;

        // 添加感电标记
        entity.addEffect(
                new MobEffectInstance(LightningInit.SHOCKED.get(), ReactionEngine.ELEMENT_MARKER_DURATION,
                        amplifier));
        // 实体转换
        EntityTransformHelper.applyConversion(level, entity);

        return totalDamage;
    }

    /**
     * 被链目标：结算电击伤害并施加感电与变体转换（先伤害后转换，替换型转换不丢伤害）。
     */
    private static void hurtWithLightning(
            Level level,
            LivingEntity entity,
            LivingEntity attacker,
            float damage,
            int amplifier) {
        double reactionDamage = ReactionEngine.applyShockedReactions(entity, amplifier);
        float totalDamage = damage + (float) reactionDamage;

        // 是否使用原版雷击
        if (ElementCombatConfig.USE_VANILLA_LIGHTNING.get()) {
            entity.hurt(level.damageSources().lightningBolt(), totalDamage);
        } else {
            entity.hurt(level.damageSources().indirectMagic(attacker, null), totalDamage);
        }

        // 感电定身
        entity.addEffect(new MobEffectInstance(
                LightningInit.SHOCKED.get(),
                ReactionEngine.ELEMENT_MARKER_DURATION,
                amplifier));

        // 转换
        EntityTransformHelper.applyConversion(level, entity);
    }
}
