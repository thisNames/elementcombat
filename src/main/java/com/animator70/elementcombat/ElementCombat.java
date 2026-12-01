package com.animator70.elementcombat;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.config.ElementCombatConfig;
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
import com.animator70.elementcombat.trigger.item.ItemTrigger;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 入口（组装层）：唯一知道所有模块的地方，负责把各领域收敛组装起来。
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

        // 各领域效果与声音注册
        FireInit.MOB_EFFECTS.register(modEventBus);

        IceInit.MOB_EFFECTS.register(modEventBus);

        LightningInit.MOB_EFFECTS.register(modEventBus);
        LightningInit.SOUND_EVENTS.register(modEventBus);
        
        ReactionInit.MOB_EFFECTS.register(modEventBus);
        ReactionInit.SOUND_EVENTS.register(modEventBus);

        // 元素注册（收敛进 ElementRegistry）
        ElementRegistry.register(new FireElement());
        ElementRegistry.register(new IceElement());
        ElementRegistry.register(new LightningElement());

        // 触发器注册
        TriggerRegistry.register(new EffectTrigger());
        TriggerRegistry.register(new ItemTrigger());

        // 网络注册
        ModNetwork.register();

        // 注册通用配置（COMMON）
        context.registerConfig(ModConfig.Type.COMMON, ElementCombatConfig.SPEC);
    }
}
