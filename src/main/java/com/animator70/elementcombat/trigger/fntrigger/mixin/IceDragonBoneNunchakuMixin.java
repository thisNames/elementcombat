package com.animator70.elementcombat.trigger.fntrigger.mixin;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.trigger.fntrigger.FnIafCompat;

import com.kettle.nunchakus.Enchantments.FNEnchantments;
import com.kettle.nunchakus.NunchakusConfig;
import com.kettle.nunchakus.events.CommonSidedEvents;
import com.kettle.nunchakus.items.BaseNunchakuItem;
import com.kettle.nunchakus.items.IceDragonBoneNunchaku;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraftforge.fml.ModList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * 拦截被遗忘的双截棍（FN）「冰龙骨双截棍」的默认元素特效。
 *
 * 特效内联在 {@link IceDragonBoneNunchaku#hurtEnemy}，与 Combo 逻辑混在一起。
 * 此处用 {@code @Overwrite} 完整重写：保留 Combo 连击逻辑与对火龙克制伤害（开关外），
 * 特效（冰冻 / 减速 / 击退）是否还原由本模组配置 {@code trigger.fnTrigger.useVanillaIce} 控制
 * （默认拦截，由本模组元素攻击接管）。
 *
 * 对火龙克制伤害与冰冻涉及的冰火传说类（EntityFireDragon / EntityDataProvider）引用隔离在门面
 * {@link FnIafCompat}，避免 mixin 预处理期解析缺失类（详见 technical_issues 四十九节）。
 *
 * 注意：{@code hurtEnemy} 是原版 {@code Item.hurtEnemy} 的重写，故 {@code @Overwrite}
 * 不加 {@code remap = false}。
 */
@Mixin(IceDragonBoneNunchaku.class)
public abstract class IceDragonBoneNunchakuMixin extends BaseNunchakuItem {

    public IceDragonBoneNunchakuMixin(Tier tier, Item.Properties properties, float attackDamage, float attackSpeed) {
        super(tier, properties, attackDamage, attackSpeed);
    }

    /**
     * @author animator70
     * @reason 拦截冰龙骨双截棍默认特效（冰冻/减速/击退），保留 Combo 逻辑与对火龙克制伤害，特效是否还原由 trigger.fnTrigger
     *         开关控制
     */
    @Overwrite
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity source) {
        boolean modloaded = ModList.get().isLoaded(ElementCombatConstants.IAF_MODID);

        if (source instanceof Player player) {
            float bonus = 0.05f * stack.getEnchantmentLevel(FNEnchantments.COMBO.get());

            CommonSidedEvents.ComboValue.put(player.getUUID(),
                    CommonSidedEvents.ComboValue.getOrDefault(player.getUUID(), 0.1f) + 0.1f + bonus);
            CommonSidedEvents.ComboTimer.put(player.getUUID(), (int) NunchakusConfig.comboDuration);

            // 对火龙克制伤害（保留，不受开关影响）；IAF 类引用隔离在门面 FnIafCompat
            if (modloaded) {
                FnIafCompat.hurtFireDragon(target, player);
            }

            // 源特效（冰冻 + 减速 + 击退）受开关控制，默认拦截由本模组元素攻击接管
            if (ElementCombatConfig.FN_USE_VANILLA_ICE.get()) {
                if (modloaded) {
                    FnIafCompat.applyFrozen(target);
                }

                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 2, false, false));
                target.knockback(1F, source.getX() - target.getX(), source.getZ() - target.getZ());
            }
        }

        return false;
    }
}
