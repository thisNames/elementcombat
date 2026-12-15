package com.animator70.elementcombat.trigger.iaftrigger.mixin;

import com.animator70.elementcombat.config.ElementCombatConfig;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.github.alexthe666.iceandfire.item.DragonSteelOverrides;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * 拦截冰火传说「龙钢」武器的默认元素特效（点燃 / 冰冻 / 落雷）。
 *
 * 龙钢特效集中在接口 {@link DragonSteelOverrides} 的 default 方法 {@code hurtEnemy}
 * 5 种工具（剑 / 斧 / 镐 / 锹 / 锄）× 3 元素共享这一处。
 *
 * 此处用 {@code @Overwrite} 完整重写方法体：
 * 保留银 / 蚁螈的额外伤害；三种龙钢特效（点燃 / 冰冻 / 落雷 / 击退）是否还原，
 * 由本模组配置 {@code trigger.iafTrigger.useVanillaXxx} 控制（默认拦截）。
 *
 * 武器耐久由 {@code ItemModXxx.hurtEnemy} 里的 {@code super.hurtEnemy}
 * 单独结算，与本方法无关，天然保留。
 *
 * 注意：{@code hurtEnemy} 是冰火传说自有接口方法（签名含 TieredItem），非重写原版方法，
 * 故 {@code @Overwrite} 加 {@code remap = false}。
 */
@Mixin(DragonSteelOverrides.class)
public interface DragonSteelOverridesMixin<T extends TieredItem> extends DragonSteelOverrides<T> {

    /**
     * @author animator70
     * @reason 拦截龙钢默认元素特效（点燃/冰冻/落雷），特效是否还原由本模组 trigger.iafTrigger 开关控制；保留银/蚁螈额外伤害
     */
    @Overwrite(remap = false)
    default void hurtEnemy(T item, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // 银：对亡灵额外伤害（保留）
        if (item.getTier() == IafItemRegistry.SILVER_TOOL_MATERIAL) {
            if (target.getMobType() == MobType.UNDEAD) {
                target.hurt(attacker.level().damageSources().magic(), getAttackDamage(item) + 3.0F);
            }
        }
        // 蚁螈：对非节肢 + 死亡蠕虫额外伤害（保留）
        if (item.getTier() == IafItemRegistry.MYRMEX_CHITIN_TOOL_MATERIAL) {
            if (target.getMobType() != MobType.ARTHROPOD) {
                target.hurt(attacker.level().damageSources().generic(), getAttackDamage(item) + 5.0F);
            }
            if (target instanceof EntityDeathWorm) {
                target.hurt(attacker.level().damageSources().generic(), getAttackDamage(item) + 5.0F);
            }
        }

        // 火龙钢：点燃 + 击退（受本模组开关控制是否还原）
        if (isDragonsteelFire(item.getTier()) && IafConfig.dragonWeaponFireAbility
                && ElementCombatConfig.IAF_USE_VANILLA_FIRE.get()) {
            // 点燃
            target.setSecondsOnFire(15);
            target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        }
        // 冰龙钢：冰冻 + 减速 + 击退（受本模组开关控制是否还原）
        if (isDragonsteelIce(item.getTier()) && IafConfig.dragonWeaponIceAbility
                && ElementCombatConfig.IAF_USE_VANILLA_ICE.get()) {
            // 使用 IAF 冰冻系统
            EntityDataProvider.getCapability(target).ifPresent(data -> data.frozenData.setFrozen(target, 300));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 2));
            target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        }
        // 雷龙钢：落雷 + 击退（受本模组开关控制是否还原）
        if (isDragonsteelLightning(item.getTier()) && IafConfig.dragonWeaponLightningAbility
                && ElementCombatConfig.IAF_USE_VANILLA_LIGHTNING.get()) {
            // 还原 IAF 默认落雷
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
}
