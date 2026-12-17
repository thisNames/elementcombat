package com.animator70.elementcombat.trigger.swiaftrigger.mixin;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;

import krelox.spartanfire.trait.IcedTrait;
import krelox.spartantoolkit.BetterWeaponTrait;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「冰龙骨 / 冰龙钢」的默认冰特效。
 *
 * 特效内联在 {@link IcedTrait#onHitEntity}（void，纯特效：冰冻 + 减速），
 * 与对火龙克制（{@code FireDragonDamageBonusTrait}）分离在不同 trait 类。
 *
 * 故用 {@code @Inject(cancellable)} 在方法头拦截：开关 false（默认）→ cancel 不执行特效；
 * 开关 true → 不 cancel，还原 SWIAF 源特效。
 *
 * 注意：{@code onHitEntity} 是 {@code IMeleeTraitCallback} 接口方法（第三方），
 * 非原版 searge 方法，故 {@code remap = false}。
 *
 * 原冰冻逻辑虽引用冰火传说类（{@code EntityDataProvider}），但本 mixin 用 cancel 拦截、不复制该逻辑，
 * 方法体零第三方类引用，门控仅需 {@code defaultRequire: 0}。
 */
@Mixin(IcedTrait.class)
public abstract class IcedTraitMixin extends BetterWeaponTrait {

    public IcedTraitMixin(String typeIn, String modIdIn, WeaponTrait.TraitQuality qualityIn) {
        super(typeIn, modIdIn, qualityIn);
    }

    /**
     * 取消默认冰特效
     */
    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private void elementcombat_swiaf_cancelIced(CallbackInfo ci) {
        if (!ElementCombatConfig.SWIAF_USE_VANILLA_ICE.get()) {
            ci.cancel();
        }
    }
}
