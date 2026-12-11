package com.animator70.elementcombat.trigger.iaftrigger.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.github.alexthe666.iceandfire.item.DragonSteelOverrides;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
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
 * 保留银 / 蚁螈的额外伤害，删除三种龙钢特效（点燃 / 冰冻 / 落雷 / 击退）。
 *
 * 实现「干净拦截」—— 特效由本模组元素攻击（itemtrigger 触发）接管。
 *
 * 武器耐久由 {@code ItemModXxx.hurtEnemy} 里的 {@code super.hurtEnemy}
 * 单独结算，与本方法无关，天然保留。
 *
 * 注意：{@code hurtEnemy} 是冰火传说自有接口方法（签名含 TieredItem），非重写原版方法，
 * 故 {@code @Overwrite} 加 {@code remap = false}。
 */
@Mixin(DragonSteelOverrides.class)
public interface DragonSteelOverridesMixin<T extends TieredItem> {

    /**
     * 引用 {@link DragonSteelOverrides#getAttackDamage}，供重写后的 {@code hurtEnemy} 调用。
     */
    float getAttackDamage(T item);

    /**
     * @author animator70
     * @reason 拦截龙钢默认元素特效（点燃/冰冻/落雷），保留银/蚁螈额外伤害，特效由本模组元素攻击接管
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
        // 三种龙钢特效（点燃 / 冰冻 / 落雷 / 击退）已删除，由本模组元素攻击接管
    }
}
