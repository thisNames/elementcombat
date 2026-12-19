package com.animator70.elementcombat.trigger;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 触发分发器：监听攻击事件，把所有触发器贡献的额外伤害累加后一次性结算。
 * 遍历全部触发器（不命中即 return），支持多种触发方式同时生效。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)
public class TriggerDispatcher {

    /**
     * 无敌帧判定之后
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        // 触发器总开关关闭时直接跳过
        if (!ElementCombatConfig.TRIGGER_ENABLED.get()) {
            return;
        }

        Entity sourceEntity = event.getSource().getEntity();

        // 攻击者必须是活体实体
        if (!(sourceEntity instanceof LivingEntity attacker)) {
            return;
        }
        // 客户端不处理
        if (attacker.level().isClientSide) {
            return;
        }
        // 仅玩家触发（playerOnly）：元素攻击为玩家专属技能时，非玩家直接短路
        if (ElementCombatConfig.TRIGGER_PLAYER_ONLY.get() && !(attacker instanceof Player)) {
            return;
        }

        // 目标
        LivingEntity target = event.getEntity();
        // 额外的伤害
        float extraDamage = 0.0F;

        // 调度
        for (ITrigger trigger : TriggerRegistry.all()) {
            extraDamage += trigger.dispatch(attacker, target);
        }

        event.setAmount(event.getAmount() + extraDamage);
    }
}
