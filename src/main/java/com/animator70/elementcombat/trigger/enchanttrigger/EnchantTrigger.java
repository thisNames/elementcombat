package com.animator70.elementcombat.trigger.enchanttrigger;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.ITrigger;
import com.animator70.elementcombat.trigger.enchanttrigger.enchantment.TriggerEnchantments;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import net.minecraftforge.registries.RegistryObject;

/**
 * 手持附魔触发：攻击者主手武器持有对应元素攻击附魔时，触发对应元素。
 * 「附魔 → 元素」映射归本领域维护，元素（element）不感知附魔。
 */
public class EnchantTrigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        if (!ElementCombatConfig.TRIGGER_ENCHANT_ENABLED.get()) {
            return 0.0F;
        }

        // 获取主手物品（副手攻击模组 = 交换插槽，读主手天然覆盖，且排除副手空手误触发）
        ItemStack used = attacker.getMainHandItem();

        // 空跳过（涵盖鸡、牛、铁傀儡等非玩家实体）
        if (used.isEmpty()) {
            return 0.0F;
        }

        float total = 0.0F;

        total += tryTrigger(attacker, target, used, TriggerEnchantments.FIRE_ATTACK, ElementType.FIRE,
                ElementCombatConfig.FIRE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, used, TriggerEnchantments.ICE_ATTACK, ElementType.ICE,
                ElementCombatConfig.ICE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, used, TriggerEnchantments.LIGHTNING_ATTACK, ElementType.LIGHTNING,
                ElementCombatConfig.LIGHTNING_MAX_LEVEL.get());

        return total;
    }

    /** 尝试触发 */
    private float tryTrigger(
            LivingEntity attacker,
            LivingEntity target,
            ItemStack used,
            RegistryObject<Enchantment> enchantment,
            ElementType type,
            int maxLevel) {
        // 读取主手武器的附魔等级（附魔书 StoredEnchantments 不会被读到）
        int enchantLevel = used.getEnchantmentLevel(enchantment.get());

        if (enchantLevel <= 0) {
            return 0.0F;
        }

        // 获取对应元素攻击方式
        IElement element = ElementRegistry.get(type);

        if (element == null) {
            return 0.0F;
        }

        // 触发层统一做 0→1 转换 + 封顶（[1, maxLevel]），元素层只认 level
        int level = Math.max(1, Math.min(enchantLevel, maxLevel));

        return element.onHit(attacker, target, level);
    }
}
