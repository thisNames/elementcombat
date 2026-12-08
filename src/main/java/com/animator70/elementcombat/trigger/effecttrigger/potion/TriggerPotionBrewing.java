package com.animator70.elementcombat.trigger.effecttrigger.potion;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * 元素药水酿造配方注册：基础（粗制药水 + 材料）、时长（红石粉）、等级（萤石粉）。
 * 酿造配方须在 FMLCommonSetupEvent 的 enqueueWork 中注册（addRecipe 非线程安全）。
 * 药水输入需自定义 IBrewingRecipe 匹配 Potion NBT（1.19.3 后无 addRecipe(Ingredient, Potion,
 * ItemStack) 重载）。
 * 投掷（火药）/ 滞留（龙息）/ 箭矢的配方由原版通用机制自动生效，无需处理。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TriggerPotionBrewing {

    /**
     * 配方描述：材料 + 输入药水 + 输出药水 + 启用开关（表驱动，自收敛）。
     * 输入/输出用 Supplier 延迟求值——Potion 注册在 RegisterEvent 完成后才可用，
     * 若在静态初始化时直接 .get() 会拿到 null。
     */
    private record RecipeSpec(
            Item ingredient,
            Supplier<Potion> input,
            Supplier<Potion> output,
            ForgeConfigSpec.BooleanValue enabled) {
    }

    /** 所有配方驱动表 */
    private static final List<RecipeSpec> RECIPES = List.of(
            // —— 基础：粗制药水 + 材料 → 基础药水 ——
            new RecipeSpec(
                    Items.MAGMA_BLOCK,
                    () -> Potions.AWKWARD,
                    TriggerPotions.FIRE_ATTACK::get,
                    ElementCombatConfig.FIRE_ATTACK_ENABLE),
            new RecipeSpec(
                    Items.BLUE_ICE,
                    () -> Potions.AWKWARD,
                    TriggerPotions.ICE_ATTACK::get,
                    ElementCombatConfig.ICE_ATTACK_ENABLE),
            new RecipeSpec(
                    Items.AMETHYST_BLOCK,
                    () -> Potions.AWKWARD,
                    TriggerPotions.LIGHTNING_ATTACK::get,
                    ElementCombatConfig.LIGHTNING_ATTACK_ENABLE),

            // —— 时长：红石粉 ——
            new RecipeSpec(
                    Items.REDSTONE,
                    TriggerPotions.FIRE_ATTACK::get,
                    TriggerPotions.LONG_FIRE_ATTACK::get,
                    ElementCombatConfig.FIRE_ATTACK_LONG_ENABLE),
            new RecipeSpec(
                    Items.REDSTONE,
                    TriggerPotions.ICE_ATTACK::get,
                    TriggerPotions.LONG_ICE_ATTACK::get,
                    ElementCombatConfig.ICE_ATTACK_LONG_ENABLE),
            new RecipeSpec(
                    Items.REDSTONE,
                    TriggerPotions.LIGHTNING_ATTACK::get,
                    TriggerPotions.LONG_LIGHTNING_ATTACK::get,
                    ElementCombatConfig.LIGHTNING_ATTACK_LONG_ENABLE),

            // —— 等级：萤石粉 ——
            new RecipeSpec(
                    Items.GLOWSTONE_DUST,
                    TriggerPotions.FIRE_ATTACK::get,
                    TriggerPotions.STRONG_FIRE_ATTACK::get,
                    ElementCombatConfig.FIRE_ATTACK_STRONG_ENABLE),
            new RecipeSpec(
                    Items.GLOWSTONE_DUST,
                    TriggerPotions.ICE_ATTACK::get,
                    TriggerPotions.STRONG_ICE_ATTACK::get,
                    ElementCombatConfig.ICE_ATTACK_STRONG_ENABLE),
            new RecipeSpec(
                    Items.GLOWSTONE_DUST,
                    TriggerPotions.LIGHTNING_ATTACK::get,
                    TriggerPotions.STRONG_LIGHTNING_ATTACK::get,
                    ElementCombatConfig.LIGHTNING_ATTACK_STRONG_ENABLE));

    private TriggerPotionBrewing() {
    }

    /** 组装配方 */
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TriggerPotionBrewing::registerRecipes);
    }

    /** 过滤只注册的配方 */
    private static void registerRecipes() {
        RECIPES.stream()
                .filter(spec -> spec.enabled().get())
                .forEach(spec -> addPotionRecipe(spec.ingredient(), spec.input().get(), spec.output().get()));
    }

    /**
     * 注册一条「普通药水瓶 + 催化剂 → 普通药水瓶」的配方（匹配输入药水的 Potion NBT）。
     */
    private static void addPotionRecipe(Item ingredient, Potion inputPotion, Potion outputPotion) {
        // 添加一个酿造配方
        BrewingRecipeRegistry.addRecipe(new IBrewingRecipe() {
            @Override
            public boolean isInput(ItemStack stack) {
                return stack.is(Items.POTION) && Objects.equals(PotionUtils.getPotion(stack), inputPotion);
            }

            @Override
            public boolean isIngredient(ItemStack stack) {
                return stack.is(ingredient);
            }

            @Override
            public ItemStack getOutput(ItemStack input, ItemStack ingredientStack) {
                if (!isInput(input) || !isIngredient(ingredientStack)) {
                    return ItemStack.EMPTY;
                }

                return PotionUtils.setPotion(new ItemStack(Items.POTION), outputPotion);
            }
        });
    }
}
