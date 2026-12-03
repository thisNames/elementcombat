package com.animator70.elementcombat.element.ice.effect;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.element.ice.IceInit;
import com.animator70.elementcombat.element.ice.capability.FrozenCapability;
import com.animator70.elementcombat.network.ModNetwork;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * FROZEN 效果的生命周期事件：监听添加 / 到期 / 移除，自动同步冰块渲染状态。
 * 归属 effect 技术子包——这些监听的是 MobEffectEvent，本质是 effect 技术职责。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)
public class FrozenEffectEvents {

    /**
     * FROZEN 效果添加：设 Capability + 同步给所有追踪者
     */
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide) {
            return;
        }

        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == IceInit.FROZEN.get()) {
            int ticks = event.getEffectInstance().getDuration();

            FrozenCapability.get(entity).ifPresent(cap -> cap.setFrozenTicks(ticks));
            ModNetwork.sendFrozen(entity, ticks);
        }
    }

    /**
     * FROZEN 效果自然到期：清 Capability + 同步解除
     */
    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide) {
            return;
        }

        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == IceInit.FROZEN.get()) {
            FrozenCapability.get(entity).ifPresent(cap -> cap.setFrozenTicks(0));
            ModNetwork.sendFrozen(entity, 0);

            spawnBreakEffects(entity);
        }
    }

    /**
     * FROZEN 效果被移除（牛奶 / 命令 / 死亡等）：清 Capability + 同步解除
     */
    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide) {
            return;
        }

        if (event.getEffect() == IceInit.FROZEN.get()) {
            FrozenCapability.get(entity).ifPresent(cap -> cap.setFrozenTicks(0));
            ModNetwork.sendFrozen(entity, 0);

            spawnBreakEffects(entity);
        }
    }

    /**
     * 播放原版碎冰音效 + 生成原版冰块碎裂粒子（效果消失时调用，模拟冰块碎裂融化）
     */
    private static void spawnBreakEffects(LivingEntity entity) {
        entity.playSound(SoundEvents.GLASS_BREAK, 1.0F, 1.0F);

        if (entity.level() instanceof ServerLevel serverLevel) {
            BlockState iceState = Blocks.ICE.defaultBlockState();
            double x = entity.getX();
            double y = entity.getY() + entity.getBbHeight() / 2.0D;
            double z = entity.getZ();
            double dx = entity.getBbWidth() / 2.0D;
            double dy = entity.getBbHeight() / 2.0D;
            double dz = entity.getBbWidth() / 2.0D;

            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, iceState),
                    x, y, z, 8, dx, dy, dz, 0.1D);
        }
    }
}
