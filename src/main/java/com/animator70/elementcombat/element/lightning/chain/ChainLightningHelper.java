package com.animator70.elementcombat.element.lightning.chain;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 【雷】闪电链目标选择：纯算法层。
 * 以中心目标为圆心，搜索范围内可被链到的实体，再用「方向均衡」算法挑出最多 N 个，
 * 使它们相对中心的方向尽量分散。本类只做「读 + 计算」，不改变任何实体状态。
 *
 * 所有数值均从 {@link ElementCombatConfig} 读取，可在配置文件中调整。
 */
public final class ChainLightningHelper {

    private ChainLightningHelper() {
    }

    /**
     * 搜索并挑选链式目标（不含中心自身）。
     *
     * @param level       当前世界
     * @param center      中心目标（闪电链的起点）
     * @param attacker    攻击者（拥有雷元素效果的实体）
     * @param attackLevel 雷元素攻击等级（1 起），决定搜索半径与目标数的成长
     */
    public static List<LivingEntity> selectTargets(
            Level level,
            LivingEntity center,
            LivingEntity attacker,
            int attackLevel) {
        // 选择范围
        int range = Math.min(
                ElementCombatConfig.LIGHTNING_SEARCH_RANGE.get(),
                ElementCombatConfig.LIGHTNING_SEARCH_RANGE_BASE.get()
                        + (attackLevel - 1) * ElementCombatConfig.LIGHTNING_RANGE_PER_LEVEL.get());

        // 最大目标数
        int maxTargets = Math.min(
                ElementCombatConfig.LIGHTNING_MAX_TARGETS.get(),
                ElementCombatConfig.LIGHTNING_MAX_TARGETS_BASE.get()
                        + (attackLevel - 1) * ElementCombatConfig.LIGHTNING_TARGETS_PER_LEVEL.get());

        AABB box = center.getBoundingBox().inflate(range);

        boolean pvpAllowed = level instanceof ServerLevel serverLevel && serverLevel.getServer().isPvpAllowed();

        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> canChainTo(e, attacker, center, pvpAllowed));

        return selectBalanced(candidates, center, maxTargets);
    }

    /**
     * 判断某个实体是否能被闪电链链到（是否受到电击伤害与感电）
     */
    private static boolean canChainTo(
            LivingEntity entity,
            LivingEntity attacker,
            LivingEntity center,
            boolean pvpAllowed) {
        // 攻击者自己
        if (entity == attacker) {
            return false;
        }
        // 中心目标
        if (entity == center) {
            return false;
        }
        // 死亡或无敌实体
        if (entity.isDeadOrDying() || entity.isInvulnerable()) {
            return false;
        }
        // 玩家目标只受 PVP 规则约束（见 shouldExcludePlayerTarget）
        if (shouldExcludePlayerTarget(attacker, entity, pvpAllowed)) {
            return false;
        }
        // 被动生物过滤：chainExcludePassive=true 时排除：非敌对的非玩家生物
        if (ElementCombatConfig.LIGHTNING_CHAIN_EXCLUDE_PASSIVE.get() && isPassiveMob(entity)) {
            return false;
        }

        return true;
    }

    /**
     * 判断目标是否为「被动生物」：非玩家、非敌对（Enemy）、非中立（NeutralMob）。
     * 仅当 chainExcludePassive=true 时用于过滤。
     */
    private static boolean isPassiveMob(LivingEntity entity) {
        // 德摩根定律 !A && !B && !C = !(A || B || C)
        return !(entity instanceof Player || entity instanceof Enemy || entity instanceof NeutralMob);
    }

    /**
     * 判断“目标玩家”是否应被排除在闪电链之外。
     */
    private static boolean shouldExcludePlayerTarget(LivingEntity attacker, LivingEntity target, boolean pvpAllowed) {
        // 攻击者是玩家、目标是玩家、!PVP（游戏规则）
        return attacker instanceof Player && target instanceof Player && !pvpAllowed;
    }

    /**
     * 方向均衡选择：从候选目标中挑出最多 maxCount 个，让它们相对中心的方向尽量分散。（采用贪心算法+方向均衡）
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
}
