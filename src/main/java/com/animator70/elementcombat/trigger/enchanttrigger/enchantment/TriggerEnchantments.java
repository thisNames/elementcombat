package com.animator70.elementcombat.trigger.enchanttrigger.enchantment;

import java.util.List;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 元素攻击附魔注册：附魔触发方式所用的「资格标识」附魔。
 * 元素附魔共享同一通用类，仅 maxLevel 配置引用不同（各元素独立上限）。
 * 元素（element）本身不感知这些附魔，「附魔 → 元素」映射归 EnchantTrigger 维护。
 * 本类收敛附魔注册与创造物品栏展示（collectDisplayItems）。
 */
public final class TriggerEnchantments {

    private TriggerEnchantments() {
    }

    private static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(
            ForgeRegistries.ENCHANTMENTS,
            ElementCombatConstants.MODID);

    public static final RegistryObject<Enchantment> FIRE_ATTACK = ENCHANTMENTS.register(
            "fire_attack",
            () -> new ElementAttackEnchantment(ElementCombatConfig.FIRE_MAX_LEVEL::get));

    public static final RegistryObject<Enchantment> ICE_ATTACK = ENCHANTMENTS.register(
            "ice_attack",
            () -> new ElementAttackEnchantment(ElementCombatConfig.ICE_MAX_LEVEL::get));

    public static final RegistryObject<Enchantment> LIGHTNING_ATTACK = ENCHANTMENTS.register(
            "lightning_attack",
            () -> new ElementAttackEnchantment(ElementCombatConfig.LIGHTNING_MAX_LEVEL::get));

    /** 全部元素攻击附魔。 */
    private static final List<RegistryObject<Enchantment>> ALL_ENCHANTMENTS = List.of(
            FIRE_ATTACK,
            ICE_ATTACK,
            LIGHTNING_ATTACK);

    /** 构造一本指定附魔 + 等级的附魔书。 */
    private static ItemStack createBook(Enchantment enchantment, int level) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantedBookItem.addEnchantment(book, new EnchantmentInstance(enchantment, level));
        return book;
    }

    /** 创造物品栏展示：等级分组（先最小等级组，再最大等级组） */
    public static void collectDisplayItems(CreativeModeTab.Output output) {
        // 最小等级组（1 级）
        for (RegistryObject<Enchantment> enchantment : ALL_ENCHANTMENTS) {
            output.accept(createBook(enchantment.get(), enchantment.get().getMinLevel()));
        }
        // 最大等级组（maxLevel）
        for (RegistryObject<Enchantment> enchantment : ALL_ENCHANTMENTS) {
            output.accept(createBook(enchantment.get(), enchantment.get().getMaxLevel()));
        }
    }

    public static void register(IEventBus bus) {
        ENCHANTMENTS.register(bus);
    }
}
