package com.animator70.elementcombat;

import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.init.ModMobEffects;
import com.animator70.elementcombat.init.ModSounds;
import com.animator70.elementcombat.network.ModNetwork;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 入口
 */
@Mod(ElementCombat.MODID)
public class ElementCombat {
    public static final String MODID = "elementcombat";

    /**
     * 构造函数
     */
    public ElementCombat(FMLJavaModLoadingContext context) {
        // 注册事件总线
        IEventBus modEventBus = context.getModEventBus();

        // 效果注册
        ModMobEffects.MOB_EFFECTS.register(modEventBus);
        // 声音注册
        ModSounds.SOUND_EVENTS.register(modEventBus);
        // 网络注册
        ModNetwork.register();

        // 注册通用配置（COMMON）
        context.registerConfig(ModConfig.Type.COMMON, ElementCombatConfig.SPEC);
    }
}
