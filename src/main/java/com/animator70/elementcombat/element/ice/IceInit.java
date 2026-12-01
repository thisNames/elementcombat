package com.animator70.elementcombat.element.ice;

import com.animator70.elementcombat.ElementCombat;
import com.animator70.elementcombat.element.ice.effect.FrozenEffect;
import com.animator70.elementcombat.element.ice.effect.IceAttackEffect;

import net.minecraft.world.effect.MobEffect;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 冰元素领域注册：攻击 buff（ice_attack）+ 元素状态标记（frozen）。
 */
public final class IceInit {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(
            ForgeRegistries.MOB_EFFECTS,
            ElementCombat.MODID);

    public static final RegistryObject<MobEffect> ICE_ATTACK = MOB_EFFECTS.register("ice_attack",
            IceAttackEffect::new);

    public static final RegistryObject<MobEffect> FROZEN = MOB_EFFECTS.register("frozen", FrozenEffect::new);
}
