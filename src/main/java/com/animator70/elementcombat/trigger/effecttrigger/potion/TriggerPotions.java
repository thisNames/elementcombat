package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.List;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.trigger.effecttrigger.effect.TriggerEffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 元素药水数据对象注册：效果触发方式所用的「元素攻击药水」。
 * 每个元素 3 个变体（基础 / 长时 / 强效），效果挂载触发资格标记效果。
 * 本类收敛 Potion 注册与创造物品栏展示（collectDisplayItems），酿造配方由后续职责类处理。
 */
public final class TriggerPotions {

    private TriggerPotions() {
    }

    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(
            ForgeRegistries.POTIONS,
            ElementCombatConstants.MODID);

    // —— 火元素药水 ——
    public static final RegistryObject<Potion> FIRE_ATTACK = register(
            "fire_attack", TriggerEffects.FIRE_ATTACK, 2400, 0);
    public static final RegistryObject<Potion> LONG_FIRE_ATTACK = register(
            "long_fire_attack", TriggerEffects.FIRE_ATTACK, 4800, 0);
    public static final RegistryObject<Potion> STRONG_FIRE_ATTACK = register(
            "strong_fire_attack", TriggerEffects.FIRE_ATTACK, 1800, 1);

    // —— 冰元素药水 ——
    public static final RegistryObject<Potion> ICE_ATTACK = register(
            "ice_attack", TriggerEffects.ICE_ATTACK, 2400, 0);
    public static final RegistryObject<Potion> LONG_ICE_ATTACK = register(
            "long_ice_attack", TriggerEffects.ICE_ATTACK, 4800, 0);
    public static final RegistryObject<Potion> STRONG_ICE_ATTACK = register(
            "strong_ice_attack", TriggerEffects.ICE_ATTACK, 1800, 1);

    // —— 雷元素药水 ——
    public static final RegistryObject<Potion> LIGHTNING_ATTACK = register(
            "lightning_attack", TriggerEffects.LIGHTNING_ATTACK, 2400, 0);
    public static final RegistryObject<Potion> LONG_LIGHTNING_ATTACK = register(
            "long_lightning_attack", TriggerEffects.LIGHTNING_ATTACK, 4800, 0);
    public static final RegistryObject<Potion> STRONG_LIGHTNING_ATTACK = register(
            "strong_lightning_attack", TriggerEffects.LIGHTNING_ATTACK, 1800, 1);

    /**
     * 全部元素药水（用于创造物品栏遍历展示等收集场景）。
     */
    private static final List<RegistryObject<Potion>> ALL_POTIONS = List.of(
            FIRE_ATTACK,
            LONG_FIRE_ATTACK,
            STRONG_FIRE_ATTACK,
            ICE_ATTACK,
            LONG_ICE_ATTACK,
            STRONG_ICE_ATTACK,
            LIGHTNING_ATTACK,
            LONG_LIGHTNING_ATTACK,
            STRONG_LIGHTNING_ATTACK);

    /** 注册药水工厂函数 */
    private static RegistryObject<Potion> register(
            String name,
            RegistryObject<MobEffect> effect,
            int duration,
            int amplifier) {
        return POTIONS.register(name, () -> new Potion(new MobEffectInstance(effect.get(), duration, amplifier)));
    }

    /**
     * 创造物品栏展示：按瓶子形态分组（普通 → 投掷 → 滞留 → 箭矢），
     * 组内按变体顺序（基础 / 长时 / 强效）排列，对齐原版排版。
     * 投掷 / 滞留 / 箭矢共享原版 Item，仅 NBT 的 Potion 标签不同，无需额外注册。
     */
    public static void collectDisplayItems(CreativeModeTab.Output output) {
        for (RegistryObject<Potion> potion : ALL_POTIONS) {
            output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), potion.get()));
        }
        for (RegistryObject<Potion> potion : ALL_POTIONS) {
            output.accept(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion.get()));
        }
        for (RegistryObject<Potion> potion : ALL_POTIONS) {
            output.accept(PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), potion.get()));
        }
        for (RegistryObject<Potion> potion : ALL_POTIONS) {
            output.accept(PotionUtils.setPotion(new ItemStack(Items.TIPPED_ARROW), potion.get()));
        }
    }

    public static void register(IEventBus bus) {
        POTIONS.register(bus);
    }
}
