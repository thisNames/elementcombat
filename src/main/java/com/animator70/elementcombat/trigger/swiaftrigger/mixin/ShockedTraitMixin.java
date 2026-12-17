package com.animator70.elementcombat.trigger.swiaftrigger.mixin;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;

import krelox.spartanfire.trait.ShockedTrait;
import krelox.spartantoolkit.BetterWeaponTrait;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「雷龙骨 / 雷龙钢」的默认雷特效。
 *
 * 特效内联在 {@link ShockedTrait#onHitEntity}（void，纯特效：击退 + 落雷），
 * 与对冰龙 / 对火龙克制（两个 DamageBonus trait）分离在不同 trait 类。
 *
 * 故用 {@code @Inject(cancellable)} 在方法头拦截：开关 false（默认）→ cancel 不执行特效；
 * 开关 true → 不 cancel，还原 SWIAF 源特效。
 *
 * 注意：{@code onHitEntity} 是 {@code IMeleeTraitCallback} 接口方法（第三方），
 * 非原版 searge 方法，故 {@code remap = false}。
 *
 * 原落雷逻辑虽引用冰火传说类（{@code ServerEvents.BOLT_DONT_DESTROY_LOOT}），但本 mixin 用 cancel
 * 拦截、不复制该逻辑，
 * 方法体零第三方类引用，门控仅需 {@code defaultRequire: 0}。
 */
@Mixin(ShockedTrait.class)
public abstract class ShockedTraitMixin extends BetterWeaponTrait {

    public ShockedTraitMixin(String typeIn, String modIdIn, WeaponTrait.TraitQuality qualityIn) {
        super(typeIn, modIdIn, qualityIn);
    }

    /**
     * 取消默认雷特效
     */
    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private void elementcombat_swiaf_cancelShocked(CallbackInfo ci) {
        if (!ElementCombatConfig.SWIAF_USE_VANILLA_LIGHTNING.get()) {
            ci.cancel();
        }
    }
}
