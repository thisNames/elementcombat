package com.animator70.elementcombat;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.config.ElementCombatClientConfig;
import com.animator70.elementcombat.element.fire.FireElement;
import com.animator70.elementcombat.element.fire.FireInit;
import com.animator70.elementcombat.element.ice.IceElement;
import com.animator70.elementcombat.element.ice.IceInit;
import com.animator70.elementcombat.element.lightning.LightningElement;
import com.animator70.elementcombat.element.lightning.LightningInit;
import com.animator70.elementcombat.network.ModNetwork;
import com.animator70.elementcombat.reaction.ReactionInit;
import com.animator70.elementcombat.trigger.TriggerInit;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 入口（组装层）：唯一知道所有模块的地方，负责把各领域收敛组装起来。
 */
@Mod(ElementCombatConstants.MODID)
public class ElementCombat {

    /**
     * 构造函数：按模块分组调用注册入口。
     */
    public ElementCombat(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();

        // 元素注册
        registerElements(bus);
        
        // 反应引擎、
        ReactionInit.register(bus);
        // 触发器
        TriggerInit.register(bus);
        // 创造物品栏
        ModCreativeTab.register(bus);

        // 网络
        ModNetwork.register();
        // 配置
        context.registerConfig(ModConfig.Type.COMMON, ElementCombatConfig.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, ElementCombatClientConfig.SPEC);
    }

    /**
     * 元素模块注册：状态效果/音效 + 元素对象。
     */
    private static void registerElements(IEventBus bus) {
        FireInit.register(bus);
        IceInit.register(bus);
        LightningInit.register(bus);

        // 注册元素（单例模式、策略方法）
        ElementRegistry.register(new FireElement());
        ElementRegistry.register(new IceElement());
        ElementRegistry.register(new LightningElement());
    }
}
