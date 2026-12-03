package com.animator70.elementcombat.element.ice.capability;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 冰冻 Capability 的注册事件：给每个 LivingEntity 动态附加冰冻 Capability。
 * 归属 capability 技术子包——这是 capability 的注册入口，不是独立的"事件"职责。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)
public class FrozenCapabilityEvents {

    /**
     * 给每个 LivingEntity 动态附加冰冻 Capability
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof LivingEntity) {
            event.addCapability(
                    new ResourceLocation(ElementCombatConstants.MODID, "frozen"),
                    new FrozenCapability.Provider());
        }
    }
}
