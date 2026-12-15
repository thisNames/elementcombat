package com.animator70.elementcombat.trigger.fntrigger.mixin;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;

import com.kettle.nunchakus.Enchantments.FNEnchantments;
import com.kettle.nunchakus.NunchakusConfig;
import com.kettle.nunchakus.events.CommonSidedEvents;
import com.kettle.nunchakus.items.BaseNunchakuItem;
import com.kettle.nunchakus.items.LightningDragonBoneNunchaku;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraftforge.fml.ModList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * 拦截被遗忘的双截棍（FN）「雷龙骨双截棍」的默认元素特效。
 *
 * 特效内联在 {@link LightningDragonBoneNunchaku#hurtEnemy}，与 Combo 逻辑混在一起。
 * 此处用 {@code @Overwrite} 完整重写：保留 Combo 连击逻辑，特效（落雷 / 闪电链 / 击退）
 * 是否还原由本模组配置 {@code trigger.fnTrigger.useVanillaLightning} 控制
 * （默认拦截，由本模组元素攻击接管）。闪电链（{@link LightningDragonBoneNunchaku#applyChainLightning}）
 * 内含对龙克制伤害，随闪电链整体拦截。
 *
 * 注意：{@code hurtEnemy} 是原版 {@code Item.hurtEnemy} 的重写，故 {@code @Overwrite}
 * 不加 {@code remap = false}。
 */
@Mixin(LightningDragonBoneNunchaku.class)
public abstract class LightningDragonBoneNunchakuMixin extends BaseNunchakuItem {

    public LightningDragonBoneNunchakuMixin(Tier tier, Item.Properties properties, float attackDamage,
            float attackSpeed) {
        super(tier, properties, attackDamage, attackSpeed);
    }

    /**
     * 引用 {@link LightningDragonBoneNunchaku#applyChainLightning}，供开关还原时调用。
     * FN 自有方法，不在原版 searge 映射表，故 {@code remap = false}。
     */
    @Shadow(remap = false)
    public abstract void applyChainLightning(LivingEntity target, Player player, boolean modloaded);

    /**
     * @author animator70
     * @reason 拦截雷龙骨双截棍默认特效（落雷/闪电链/击退），保留 Combo 逻辑，特效是否还原由 trigger.fnTrigger 开关控制
     */
    @Overwrite
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity source) {
        boolean modloaded = ModList.get().isLoaded(ElementCombatConstants.IAF_MODID);

        if (source instanceof Player player) {
            float bonus = 0.05f * stack.getEnchantmentLevel(FNEnchantments.COMBO.get());

            CommonSidedEvents.ComboValue.put(
                    player.getUUID(),
                    CommonSidedEvents.ComboValue.getOrDefault(player.getUUID(), 0.1f) + 0.1f + bonus);
            CommonSidedEvents.ComboTimer.put(player.getUUID(), (int) NunchakusConfig.comboDuration);

            // 源特效（落雷 + 闪电链 + 击退，闪电链含对龙克制）受开关控制，默认拦截由本模组元素攻击接管
            if (ElementCombatConfig.FN_USE_VANILLA_LIGHTNING.get()) {
                LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(player.level());

                if (lightningBolt != null) {
                    lightningBolt.moveTo(target.getX(), target.getY(), target.getZ());
                    lightningBolt.setVisualOnly(true);

                    player.level().addFreshEntity(lightningBolt);
                }

                applyChainLightning(target, player, modloaded);

                target.knockback(1F, source.getX() - target.getX(), source.getZ() - target.getZ());
            }
        }

        return false;
    }
}
