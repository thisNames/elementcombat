package com.animator70.elementcombat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 创造物品栏（模组级基础设施）：主物品栏标签页 + 各模块物品展示贡献的收集入口。
 * 各业务模块通过 {@link #addDisplayItems} 自收敛贡献物品（正向依赖本类），
 * 本类只认识 Consumer 契约、不感知具体业务模块，与 {@code api.element.ElementRegistry} 同为注册中心。
 */
public final class ModCreativeTab {

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB,
            ElementCombatConstants.MODID);

    /**
     * 图标 item：仅作 tab 图标载体（走标准 item 渲染），不参与任何玩法、不出现在物品栏。
     */
    private static final DeferredRegister<Item> ICON_ITEMS = DeferredRegister.create(
            ForgeRegistries.ITEMS,
            ElementCombatConstants.MODID);

    /**
     * 图标：main.png
     */
    public static final RegistryObject<Item> ICON = ICON_ITEMS.register(
            "icon",
            () -> new Item(new Item.Properties()));

    /**
     * 各模块注册的物品展示贡献。displayItems 在 tab 打开时才执行（运行时），
     * 届时各模块已通过 {@link #addDisplayItems} 完成注册，故可延迟遍历。
     */
    private static final List<Consumer<CreativeModeTab.Output>> DISPLAY_CONTRIBUTORS = new ArrayList<>();

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.elementcombat.main"))
                .icon(() -> new ItemStack(ICON.get()))
                .displayItems((parameters, output) -> {
                    for (Consumer<CreativeModeTab.Output> contributor : DISPLAY_CONTRIBUTORS) {
                        contributor.accept(output);
                    }
                })
                .build());
    }

    private ModCreativeTab() {
    }

    /**
     * 各模块自收敛「往物品栏加什么物品」，通过此方法注册贡献（正向依赖本类，自收敛）。
     */
    public static void addDisplayItems(Consumer<CreativeModeTab.Output> contributor) {
        DISPLAY_CONTRIBUTORS.add(contributor);
    }

    public static void register(IEventBus bus) {
        // 物品栏注册
        TABS.register(bus);
        // 图标注册
        ICON_ITEMS.register(bus);
    }
}
