package com.animator70.elementcombat.trigger.tic3trigger.modifier;

import java.util.List;

import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * 元素攻击能力模块（纯标识）：仅作为「匠魂3 触发」方式的资格标记，不实现任何战斗 hook。
 * 伤害与影响统一由元素层（IElement.onHit）结算，经 TriggerDispatcher.setAmount 防无敌帧；
 * 能力本身零副作用，与附魔触发的 ElementAttackEnchantment 同构。
 */
public record ElementAttackModule(ModifierCondition<IToolStackView> condition)
        implements ModifierModule, ModifierCondition.ConditionalModule<IToolStackView> {

    /** 数据加载器：condition 为可选字段（默认 ANY_TOOL），JSON 中可不写。 */
    public static final RecordLoadable<ElementAttackModule> LOADER = RecordLoadable.create(
            ModifierCondition.TOOL_FIELD,
            ElementAttackModule::new);

    @Override
    public RecordLoadable<? extends ModifierModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        // 纯标识：无任何 hook，资格判定由 Tic3Trigger 读取等级后触发元素层
        return List.of();
    }
}
