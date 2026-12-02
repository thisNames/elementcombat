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
import com.animator70.elementcombat.trigger.TriggerRegistry;
import com.animator70.elementcombat.trigger.effect.EffectTrigger;
import com.animator70.elementcombat.trigger.effect.TriggerEffects;
import com.animator70.elementcombat.trigger.item.ItemTrigger;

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

        registerElements(bus);
        registerReactions(bus);
        registerTriggers(bus);

        ModNetwork.register();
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

        ElementRegistry.register(new FireElement());
        ElementRegistry.register(new IceElement());
        ElementRegistry.register(new LightningElement());
    }

    /**
     * 反应模块注册：反应标记效果 + 反应音效。
     */
    private static void registerReactions(IEventBus bus) {
        ReactionInit.register(bus);
    }

    /**
     * 触发器模块注册：触发标记效果 + 触发器对象。
     */
    private static void registerTriggers(IEventBus bus) {
        TriggerEffects.register(bus);

        TriggerRegistry.register(new EffectTrigger());
        TriggerRegistry.register(new ItemTrigger());
    }
}
