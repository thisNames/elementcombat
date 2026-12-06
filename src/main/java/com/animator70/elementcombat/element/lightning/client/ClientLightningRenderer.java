package com.animator70.elementcombat.element.lightning.client;

import com.animator70.elementcombat.config.ElementCombatClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

/**
 * 【闪电】粒子绘制代理
 */
@OnlyIn(Dist.CLIENT)
public final class ClientLightningRenderer {
    private ClientLightningRenderer() {
    }

    /**
     * 创建闪电粒子
     */
    public static void spawn(List<Vec3> positions) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;

        // 至少两个点：中心点 + 目标点
        if (level == null || positions.size() < 2) {
            return;
        }

        // 第一个坐标是闪电链的中心，从中心向其余每个点放射状发散
        Vec3 centerPos = positions.get(0);
        // 蔓延时长（tick）
        int spreadDuration = ElementCombatClientConfig.LIGHTNING_SPREAD_DURATION.get();

        // 坐标分发，粒子画链
        for (int i = 1; i < positions.size(); i++) {
            Vec3 targetPos = positions.get(i);

            if (spreadDuration > 0) {
                mc.particleEngine.add(new SpreadLightningParticle(level, centerPos, targetPos));
            } else {
                mc.particleEngine.add(new LightningChainParticle(level, centerPos, targetPos));
            }
        }
    }
}
