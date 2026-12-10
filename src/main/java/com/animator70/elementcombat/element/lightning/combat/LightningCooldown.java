package com.animator70.elementcombat.element.lightning.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 雷元素闪电链触发冷却：模块级状态管理（transient 内存状态，非 capability）。
 * 记录每个攻击者上次触发闪电链的世界时间（tick），用于判断冷却是否结束。
 * Map 本身不对外暴露，只通过 get / set / remove / clear 操作，便于后续扩展。
 */
public final class LightningCooldown {

    // 记录每个攻击者上次触发闪电链的世界时间（tick），用于冷却。
    private static final Map<UUID, Long> LAST_TRIGGER_TIME = new HashMap<>();

    private LightningCooldown() {
    }

    /**
     * 获取指定实体的上次触发时间（tick）；从未触发返回 null。
     */
    public static Long get(UUID uuid) {
        return LAST_TRIGGER_TIME.get(uuid);
    }

    /**
     * 记录指定实体的触发时间（tick）。
     */
    public static void set(UUID uuid, long time) {
        LAST_TRIGGER_TIME.put(uuid, time);
    }

    /**
     * 移除指定实体的冷却记录（实体离开世界时调用）。
     */
    public static void remove(UUID uuid) {
        LAST_TRIGGER_TIME.remove(uuid);
    }

    /**
     * 清空所有冷却记录。
     */
    public static void clear() {
        LAST_TRIGGER_TIME.clear();
    }

    /**
     * 尝试触发：冷却已过则记录当前时间并返回 true，否则返回 false。
     */
    public static boolean tryTrigger(LivingEntity attacker) {
        long now = attacker.level().getGameTime();
        long cooldown = ElementCombatConfig.LIGHTNING_COOLDOWN.get();
        Long lastTrigger = get(attacker.getUUID());

        if (lastTrigger == null || now - lastTrigger >= cooldown) {
            set(attacker.getUUID(), now);

            return true;
        }

        return false;
    }
}
