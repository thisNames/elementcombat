package com.animator70.elementcombat.api.combat;

import com.animator70.elementcombat.config.ElementCombatConfig;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/**
 * 实体转换工具：默认魔法电只把苦力怕转闪电苦力怕；原版雷击电走 thunderHit（猪→僵尸猪灵等）。
 */
public final class EntityTransformHelper {

    private EntityTransformHelper() {
    }

    /**
     * 变体转换：根据配置选择魔法电转换或原版雷击转换。
     */
    public static void applyConversion(Level level, LivingEntity entity) {
        if (ElementCombatConfig.LIGHTNING_USE_VANILLA.get()) {
            applyThunderConversion(level, entity);
        } else if (ElementCombatConfig.LIGHTNING_CREEPER_CONVERSION.get()) {
            applyMagicCreeperConversion(entity);
        }
    }

    /**
     * 只有苦力怕受伤的世界达成！
     * 只把苦力怕转换成闪电苦力怕：通过 Access Transformer 直接设置 DATA_IS_POWERED 同步字段，
     * 不走原版 thunderHit（魔法电模式无需雷击转换的其他变体，也不涉及点燃）。
     */
    private static void applyMagicCreeperConversion(LivingEntity entity) {
        if (entity instanceof Creeper creeper && !creeper.isPowered()) {
            creeper.getEntityData().set(Creeper.DATA_IS_POWERED, true);
        }
    }

    /**
     * 原版雷击变体转换：复用原版 {@link LivingEntity#thunderHit} 逻辑，构造一个「不真正生成」的
     * LightningBolt 仅用于触发转换。
     */
    private static void applyThunderConversion(Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel);

        bolt.moveTo(entity.getX(), entity.getY(), entity.getZ());
        entity.thunderHit(serverLevel, bolt);
    }
}
