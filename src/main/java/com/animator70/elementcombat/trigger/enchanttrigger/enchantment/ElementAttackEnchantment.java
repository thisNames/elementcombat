package com.animator70.elementcombat.trigger.enchanttrigger.enchantment;

import java.util.function.Supplier;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 元素攻击附魔：作为「附魔触发」方式的资格标识，本身不产生副作用（不重写攻击钩子）。
 * 攻击者主手武器持有此附魔时，命中目标触发对应元素攻击，伤害与影响统一由元素层结算。
 * 稀有度 RARE、仅近战武器（剑 / 斧）、仅主手、可出（附魔台）、可交易（村民）、等级上限读对应元素 maxLevel 配置。
 */
public class ElementAttackEnchantment extends Enchantment {

    /** 等级上限（读对应元素 maxLevel 配置，运行时最新值，支持热更新）。 */
    private final Supplier<Integer> maxLevel;

    public ElementAttackEnchantment(Supplier<Integer> maxLevel) {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[] { EquipmentSlot.MAINHAND });
        this.maxLevel = maxLevel;
    }

    /**
     * 可附魔物品：仅近战武器（剑 / 斧），排除镐、锄、铲等工具。
     * 注意：【创造模式】在使用铁砧附魔时，忽略 canEnchant 方法，故不是 BUG！（啥都能附魔、就连地上的一块泥土都可以）
     */
    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem;
    }

    /** 附魔最大等级：读对应元素 maxLevel 配置。 */
    @Override
    public int getMaxLevel() {
        return maxLevel.get();
    }

    /** 附魔台出现此附魔的最低经验消耗（RARE 稀有度公式，参考火焰附加）。 */
    @Override
    public int getMinCost(int level) {
        return 10 + 20 * (level - 1);
    }

    /** 附魔台出现此附魔的最高经验消耗 = 最低消耗 + 50（RARE 稀有度公式，参考火焰附加）。 */
    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 50;
    }

    /** 附魔台出现。 */
    @Override
    public boolean isDiscoverable() {
        return true;
    }

    /** 与村民交易。 */
    @Override
    public boolean isTradeable() {
        return true;
    }
}
