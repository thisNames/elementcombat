package com.animator70.elementcombat.trigger.swiaftrigger.mixin;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;

import krelox.spartanfire.trait.FlamedTrait;
import krelox.spartantoolkit.BetterWeaponTrait;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「火龙骨 / 火龙钢」的默认火特效。
 *
 * 特效内联在 {@link FlamedTrait#onHitEntity}（void，纯特效：点燃 + 击退），
 * 与对冰龙克制（{@code IceDragonDamageBonusTrait}）分离在不同 trait 类。
 *
 * 故用 {@code @Inject(cancellable)} 在方法头拦截：开关 false（默认）→ cancel 不执行特效；
 * 开关 true → 不 cancel，还原 SWIAF 源特效。
 *
 * 注意：{@code onHitEntity} 是 {@code IMeleeTraitCallback} 接口方法（第三方），
 * 非原版 searge 方法，故 {@code remap = false}。
 *
 * 方法体只引用本模组配置 + CallbackInfo，零第三方特效类引用，门控仅需 {@code defaultRequire: 0}。
 */
@Mixin(FlamedTrait.class)
public abstract class FlamedTraitMixin extends BetterWeaponTrait {

    public FlamedTraitMixin(String typeIn, String modIdIn, WeaponTrait.TraitQuality qualityIn) {
        super(typeIn, modIdIn, qualityIn);
    }

    /**
     * 取消默认火特效
     */
    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private void elementcombat_swiaf_cancelFlamed(CallbackInfo ci) {
        if (!ElementCombatConfig.SWIAF_USE_VANILLA_FIRE.get()) {
            ci.cancel();
        }
    }
}
