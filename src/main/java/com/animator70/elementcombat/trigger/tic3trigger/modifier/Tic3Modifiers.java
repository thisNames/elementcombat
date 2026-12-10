package com.animator70.elementcombat.trigger.tic3trigger.modifier;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;

/**
 * 元素攻击能力注册：匠魂3 触发方式所用的「资格标识」能力。
 * 三种能力共享同一纯标识模块（ElementAttackModule），仅 ModifierId 不同。
 * 注册走匠魂3 的 ModifierModule.LOADER（借用 recipe serializer 注册表，与 BuildersConstruct
 * 同构）。
 */
public final class Tic3Modifiers {

    private Tic3Modifiers() {
    }

    public static final ModifierId FIRE_ATTACK = id("fire_attack");
    public static final ModifierId ICE_ATTACK = id("ice_attack");
    public static final ModifierId LIGHTNING_ATTACK = id("lightning_attack");

    private static final String MODULES_TYPE = "element_attack";

    private static ModifierId id(String name) {
        return new ModifierId(ElementCombatConstants.MODID, name);
    }

    private static ResourceLocation resource(String name) {
        return ResourceLocation.fromNamespaceAndPath(ElementCombatConstants.MODID, name);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Tic3Modifiers::registerSerializers);
    }

    private static void registerSerializers(RegisterEvent event) {
        if (event.getRegistryKey() != Registries.RECIPE_SERIALIZER) {
            return;
        }

        // 3 个元素能力共享同一纯标识模块类型：module type 只注册一次。
        // 注意 GenericLoaderRegistry 内部用 HashBiMap 存 name→loader，同一 loader 实例不可注册多个 name；
        // modifier 的区分靠 ModifierId（定义 JSON 文件名 + 配方 result），不靠 module type。
        ModifierModule.LOADER.register(resource(MODULES_TYPE), ElementAttackModule.LOADER);
    }
}
