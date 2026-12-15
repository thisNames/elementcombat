package com.animator70.elementcombat.trigger.iaftrigger.mixin;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.ItemAlchemySword;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * 拦截冰火传说「元素龙骨剑」的默认元素特效（点燃 / 冰冻 / 落雷）。
 *
 * 元素龙骨剑（{@code dragonbone_sword_fire / ice / lightning}）不走
 * {@code DragonSteelOverrides} 接口，而是直接内联重写在 {@link ItemAlchemySword#hurtEnemy}，
 * 故需单独一个 mixin 点。
 *
 * 此处用 {@code @Overwrite} 完整重写方法体：
 * 保留对特定龙的克制额外伤害；三种龙钢特效（点燃 / 冰冻 / 减速 / 落雷 / 击退）是否还原，
 * 由本模组配置 {@code trigger.iafTrigger.useVanillaXxx} 控制（默认拦截）；
 * 末尾调用 {@code super.hurtEnemy} 保留耐久扣减。
 */
@Mixin(ItemAlchemySword.class)
public abstract class ItemAlchemySwordMixin extends SwordItem {

    public ItemAlchemySwordMixin(Tier tier, int attackDamage, float attackSpeed, Item.Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    /**
     * @author animator70
     * @reason 拦截元素龙骨剑默认元素特效，特效是否还原由本模组 trigger.iafTrigger 开关控制；保留对龙克制伤害，末尾 super
     *         保留耐久
     */
    @Overwrite
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // 火龙骨剑：对冰龙额外伤害（保留）；点燃 + 击退（受本模组开关控制是否还原）
        if (this == IafItemRegistry.DRAGONBONE_SWORD_FIRE.get() && IafConfig.dragonWeaponFireAbility) {
            if (target instanceof EntityIceDragon) {
                target.hurt(attacker.level().damageSources().inFire(), 13.5F);
            }
            if (ElementCombatConfig.IAF_USE_VANILLA_FIRE.get()) {
                target.setSecondsOnFire(5);
                target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
        }
        // 冰龙骨剑：对火龙额外伤害（保留）；冰冻 + 减速 + 挖掘疲劳 + 击退（受本模组开关控制是否还原）
        if (this == IafItemRegistry.DRAGONBONE_SWORD_ICE.get() && IafConfig.dragonWeaponIceAbility) {
            if (target instanceof EntityFireDragon) {
                target.hurt(attacker.level().damageSources().drown(), 13.5F);
            }
            if (ElementCombatConfig.IAF_USE_VANILLA_ICE.get()) {
                // 使用 IAF 的冰冻系统
                EntityDataProvider.getCapability(target).ifPresent(data -> data.frozenData.setFrozen(target, 200));

                // 缓慢+挖掘疲劳
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2));
                target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
        }
        // 电龙骨剑：对火龙/冰龙额外伤害（保留）；落雷 + 击退（受本模组开关控制是否还原）
        if (this == IafItemRegistry.DRAGONBONE_SWORD_LIGHTNING.get() && IafConfig.dragonWeaponLightningAbility) {
            if (target instanceof EntityFireDragon || target instanceof EntityIceDragon) {
                target.hurt(attacker.level().damageSources().lightningBolt(), 9.5F);
            }
            if (ElementCombatConfig.IAF_USE_VANILLA_LIGHTNING.get()) {
                boolean flag = true;

                if (attacker instanceof Player) {
                    if (attacker.attackAnim > 0.2) {
                        flag = false;
                    }
                }
                if (!attacker.level().isClientSide && flag) {
                    LightningBolt lightningboltentity = EntityType.LIGHTNING_BOLT.create(target.level());

                    lightningboltentity.getTags().add(ServerEvents.BOLT_DONT_DESTROY_LOOT);
                    lightningboltentity.getTags().add(attacker.getStringUUID());
                    lightningboltentity.moveTo(target.position());

                    if (!target.level().isClientSide) {
                        target.level().addFreshEntity(lightningboltentity);
                    }
                }

                target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
        }

        // 末尾 super 保留耐久扣减
        return super.hurtEnemy(stack, target, attacker);
    }
}
