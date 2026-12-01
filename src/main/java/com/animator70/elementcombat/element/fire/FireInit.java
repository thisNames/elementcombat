package com.animator70.elementcombat.element.fire;

import com.animator70.elementcombat.ElementCombat;
import com.animator70.elementcombat.element.fire.effect.BlazeEffect;
import com.animator70.elementcombat.element.fire.effect.FireAttackEffect;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 火元素领域注册：攻击 buff（fire_attack）+ 元素状态标记（blaze）。
 */
public final class FireInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombat.MODID);

    public static final RegistryObject<MobEffect> FIRE_ATTACK = MOB_EFFECTS.register("fire_attack",
            FireAttackEffect::new);

    public static final RegistryObject<MobEffect> BLAZE = MOB_EFFECTS.register("blaze", BlazeEffect::new);
}
