package com.animator70.elementcombat.trigger.tic3trigger;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.ElementType;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.ITrigger;
import com.animator70.elementcombat.trigger.tic3trigger.modifier.Tic3Modifiers;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;

/**
 * 匠魂3 能力触发：攻击者主手匠魂工具持有对应元素攻击能力时，触发对应元素。
 * 「能力 → 元素」映射归本领域维护，元素（element）不感知匠魂3。
 * 判定只读主手（与附魔触发一致），能力等级经 ModifierUtil 读取，多元素共存（遍历累加）。
 */
public class Tic3Trigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        if (!ElementCombatConfig.TRIGGER_TIC3_ENABLED.get()) {
            return 0.0F;
        }

        ItemStack used = attacker.getMainHandItem();

        // 空手或非匠魂工具跳过
        if (used.isEmpty() || !(used.getItem() instanceof ModifiableItem)) {
            return 0.0F;
        }

        float total = 0.0F;

        total += tryTrigger(attacker, target, used, Tic3Modifiers.FIRE_ATTACK, ElementType.FIRE,
                ElementCombatConfig.FIRE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, used, Tic3Modifiers.ICE_ATTACK, ElementType.ICE,
                ElementCombatConfig.ICE_MAX_LEVEL.get());
        total += tryTrigger(attacker, target, used, Tic3Modifiers.LIGHTNING_ATTACK, ElementType.LIGHTNING,
                ElementCombatConfig.LIGHTNING_MAX_LEVEL.get());

        return total;
    }

    /** 尝试触发单个元素能力。 */
    private float tryTrigger(
            LivingEntity attacker,
            LivingEntity target,
            ItemStack used,
            ModifierId modifierId,
            ElementType type,
            int maxLevel) {
        // 读取匠魂工具上的能力等级
        int modifierLevel = ModifierUtil.getModifierLevel(used, modifierId);

        if (modifierLevel <= 0) {
            return 0.0F;
        }

        IElement element = ElementRegistry.get(type);

        if (element == null) {
            return 0.0F;
        }

        // 触发层统一做 0→1 转换 + 封顶（[1, maxLevel]），元素层只认 level
        int level = Math.max(1, Math.min(modifierLevel, maxLevel));

        return element.onHit(attacker, target, level);
    }
}
