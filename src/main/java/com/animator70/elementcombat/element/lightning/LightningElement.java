package com.animator70.elementcombat.element.lightning;

import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.lightning.chain.ChainLightningHelper;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 电元素攻击：闪电链（带冷却，防止手速过快导致鬼畜）。
 * 对外唯一入口，由 trigger 通过 {@link ElementRegistry} 收敛调用。
 */
public class LightningElement implements IElement {

    // 记录每个攻击者上次触发闪电链的世界时间（tick），用于冷却。
    private static final Map<UUID, Long> LAST_TRIGGER_TIME = new HashMap<>();

    @Override
    public ElementType type() {
        return ElementType.LIGHTNING;
    }

    @Override
    public MobEffect attackEffect() {
        return LightningInit.LIGHTNING_ATTACK.get();
    }

    @Override
    public MobEffect statusEffect() {
        return LightningInit.SHOCKED.get();
    }

    @Override
    public float onHit(LivingEntity attacker, LivingEntity target, int amplifier) {
        long now = attacker.level().getGameTime();
        long cooldown = ElementCombatConfig.CHAIN_COOLDOWN.get();
        Long lastTrigger = LAST_TRIGGER_TIME.get(attacker.getUUID());

        // 冷却过了才触发
        if (lastTrigger == null || now - lastTrigger >= cooldown) {
            LAST_TRIGGER_TIME.put(attacker.getUUID(), now);

            return ChainLightningHelper.createChainLightning(
                    attacker.level(),
                    target,
                    attacker,
                    amplifier);
        }

        return 0.0F;
    }

    /**
     * 清理指定实体的冷却记录（实体离开世界时调用）。
     */
    public static void clearCooldown(UUID uuid) {
        LAST_TRIGGER_TIME.remove(uuid);
    }
}
