package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.ArrayList;
import java.util.List;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * 元素药水酿造配方入口：编排基础（联动可选）+ 时长（红石粉）+ 等级（萤石粉）。
 * 酿造配方须在 FMLCommonSetupEvent 的 enqueueWork 中注册（addRecipe 非线程安全）。
 *
 * 输入药水用 PartialNBTIngredient 部分匹配 Potion NBT（1.19.3 后无
 * addRecipe(Ingredient,Potion,ItemStack) 重载，普通 Ingredient 不匹配
 * NBT，自定义 IBrewingRecipe 又不被 JEI 识别）。
 *
 * 投掷（火药）/ 滞留（龙息）/ 箭矢的配方由原版通用机制自动生效，无需处理。
 * 基础配方按「是否安装联动模组」在入口门控选择来源（架构分离）。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TriggerPotionBrewing {

    private TriggerPotionBrewing() {
    }

    /** 组装配方 */
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TriggerPotionBrewing::registerRecipes);
    }

    /** 汇总各来源配方 + 过滤只注册启用的配方 */
    private static void registerRecipes() {
        List<BrewingRecipeSpec> recipes = new ArrayList<>();

        // 基础配方：入口门控选择来源（装了 iceandfire 用龙材料，否则用原版默认）
        if (ModList.get().isLoaded(ElementCombatConstants.IAF_MODID)) {
            recipes.addAll(IafBrewingRecipes.baseRecipes());
        } else {
            recipes.addAll(DefaultBrewingRecipes.baseRecipes());
        }

        // 时长 + 等级：恒定配方，不随联动变化（目前）
        recipes.addAll(durationRecipes());
        recipes.addAll(levelRecipes());

        // 开关过滤
        recipes.stream()
                .filter(spec -> spec.enabled().get())
                .forEach(spec -> addPotionRecipe(spec.ingredient(), spec.input().get(), spec.output().get()));
    }

    /** 时长配方：红石粉（目前就一种来源：留在引擎） */
    private static List<BrewingRecipeSpec> durationRecipes() {
        return List.of(
                new BrewingRecipeSpec(
                        Items.REDSTONE,
                        TriggerPotions.FIRE_ATTACK::get,
                        TriggerPotions.LONG_FIRE_ATTACK::get,
                        ElementCombatConfig.FIRE_ATTACK_LONG_ENABLE),
                new BrewingRecipeSpec(
                        Items.REDSTONE,
                        TriggerPotions.ICE_ATTACK::get,
                        TriggerPotions.LONG_ICE_ATTACK::get,
                        ElementCombatConfig.ICE_ATTACK_LONG_ENABLE),
                new BrewingRecipeSpec(
                        Items.REDSTONE,
                        TriggerPotions.LIGHTNING_ATTACK::get,
                        TriggerPotions.LONG_LIGHTNING_ATTACK::get,
                        ElementCombatConfig.LIGHTNING_ATTACK_LONG_ENABLE));
    }

    /** 等级配方：萤石粉（目前就一种来源：留在引擎） */
    private static List<BrewingRecipeSpec> levelRecipes() {
        return List.of(
                new BrewingRecipeSpec(
                        Items.GLOWSTONE_DUST,
                        TriggerPotions.FIRE_ATTACK::get,
                        TriggerPotions.STRONG_FIRE_ATTACK::get,
                        ElementCombatConfig.FIRE_ATTACK_STRONG_ENABLE),
                new BrewingRecipeSpec(
                        Items.GLOWSTONE_DUST,
                        TriggerPotions.ICE_ATTACK::get,
                        TriggerPotions.STRONG_ICE_ATTACK::get,
                        ElementCombatConfig.ICE_ATTACK_STRONG_ENABLE),
                new BrewingRecipeSpec(
                        Items.GLOWSTONE_DUST,
                        TriggerPotions.LIGHTNING_ATTACK::get,
                        TriggerPotions.STRONG_LIGHTNING_ATTACK::get,
                        ElementCombatConfig.LIGHTNING_ATTACK_STRONG_ENABLE));
    }

    /**
     * 注册一条「普通药水瓶 + 催化剂 → 普通药水瓶」的配方（输入药水按 Potion NBT 精确匹配）。
     * 走 Forge BrewingRecipe 重载以便 JEI 识别；输入用 PartialNBTIngredient 部分匹配药水标签。
     */
    private static void addPotionRecipe(Item ingredient, Potion inputPotion, Potion outputPotion) {
        // 输入：普通药水瓶 + 指定药水 NBT（部分匹配，仅校验 Potion 标签）
        ItemStack inputStack = PotionUtils.setPotion(new ItemStack(Items.POTION), inputPotion);
        Ingredient input = PartialNBTIngredient.of(inputStack.getItem(), inputStack.getOrCreateTag());
        // 材料：普通物品
        Ingredient catalyst = Ingredient.of(ingredient);
        // 输出：普通药水瓶 + 指定药水 NBT
        ItemStack output = PotionUtils.setPotion(new ItemStack(Items.POTION), outputPotion);

        BrewingRecipeRegistry.addRecipe(input, catalyst, output);
    }
}
