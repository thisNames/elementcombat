package com.animator70.elementcombat.trigger.itemtrigger.item;

import com.animator70.elementcombat.ElementCombatConstants;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 物品触发的物品注册：1 个元素木棍定义 + 4 个 NBT 变体（全元素 / 火 / 冰 / 雷）。
 * 后续新增元素只需在此追加变体 + 数据包规则，无需注册新物品。
 * 本类收敛物品注册与创造物品栏展示（collectDisplayItems）。
 */
public final class ItemTriggerItems {

    private ItemTriggerItems() {
    }

    /** 元素 NBT 值（与数据包 nbt 谓词、elements[].element 保持一致的小写）。 */
    private static final String[] ELEMENT_TAGS = { "fire", "ice", "lightning" };

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(
            ForgeRegistries.ITEMS,
            ElementCombatConstants.MODID);

    /** 注册：元素木棍 */
    public static final RegistryObject<Item> ELEMENT_STICK = ITEMS.register(
            "element_stick",
            ElementStickItem::new);

    /**
     * 创造物品栏展示：构造 1 个全元素基础木棍（element=all，兜底名）+ 3 个单元素变体（独立显示名）。
     * 全部变体都带 element NBT，规则互斥，避免「无 nbt 规则（ANY）匹配所有变体」的歧义。
     * displayItems 在打开物品栏时才执行，运行时读取语言翻译。
     */
    public static void collectDisplayItems(CreativeModeTab.Output output) {
        // 基础木棍：全元素，显示名用兜底名「元素木棍」
        ItemStack all = new ItemStack(ELEMENT_STICK.get());

        // 所有元素
        all.getOrCreateTag().putString("element", "all");
        output.accept(all);

        // 3 个单元素木棍
        for (String element : ELEMENT_TAGS) {
            ItemStack stack = new ItemStack(ELEMENT_STICK.get());

            // 创建 NBT
            stack.getOrCreateTag().putString("element", element);
            // 添加翻译键
            stack.setHoverName(Component.translatable("item.elementcombat.element_stick." + element));
            // 添加到物品栏
            output.accept(stack);
        }
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
