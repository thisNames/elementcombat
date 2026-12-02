package com.animator70.elementcombat.element.lightning.event;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.element.lightning.LightningElement;

import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 闪电链冷却清理：实体离开世界（死亡 / 消失 / 区块卸载 / 换维度 / 玩家退出）时清理其冷却记录，
 * 防止冷却 Map 长期累积。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)
public class LightningCooldownEvents {

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        LightningElement.clearCooldown(event.getEntity().getUUID());
    }
}
