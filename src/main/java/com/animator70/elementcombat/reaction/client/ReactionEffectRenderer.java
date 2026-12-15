package com.animator70.elementcombat.reaction.client;

import com.animator70.elementcombat.config.ElementCombatClientConfig;
import com.animator70.elementcombat.reaction.ReactionType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.joml.Vector3f;

/**
 * 【反应】特效渲染代理：收到服务端反应特效包后，在客户端本地渲染粒子。
 * 扩散范围读客户端配置（个人可调），粒子类型 / 数量 / 基础偏移与改造前服务端 sendParticles 一致。
 */
@OnlyIn(Dist.CLIENT)
public final class ReactionEffectRenderer {

    private ReactionEffectRenderer() {
    }

    /**
     * 按反应类型分发到各反应的特效渲染。
     */
    public static void spawn(ReactionType type, Vec3 pos) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;

        if (level == null) {
            return;
        }

        // YAGIN 原则（目前只需放在这里进行渲染）
        // 可同时渲染多个反应特效
        switch (type) {
            case MELT -> spawnMelt(level, pos);
            case SUPERCONDUCT -> spawnSuperconduct(level, pos);
            case OVERLOAD -> spawnOverload(level, pos);
        }
    }

    /**
     * 融化粒子：白色水汽 + 火焰。
     */
    private static void spawnMelt(ClientLevel level, Vec3 pos) {
        double scale = scale(ElementCombatClientConfig.MELT_PARTICLE_SPREAD_SCALE.get());

        spawnSpread(level, pos, ParticleTypes.CLOUD, 8, 0.5D * scale, 0.1D);
        spawnSpread(level, pos, ParticleTypes.FLAME, 6, 0.4D * scale, 0.1D);
    }

    /**
     * 超导粒子：亮紫色粒子 + 大冰晶。
     */
    private static void spawnSuperconduct(ClientLevel level, Vec3 pos) {
        double scale = scale(ElementCombatClientConfig.SUPERCONDUCT_PARTICLE_SPREAD_SCALE.get());

        spawnSpread(level, pos, new DustParticleOptions(
                new Vector3f(0.706F, 0.302F, 1.0F), 2.5F), 15, 1.0D * scale, 0.25D);
        spawnSpread(level, pos, new DustParticleOptions(
                new Vector3f(0.8F, 0.9F, 1.0F), 3.5F), 10, 1.0D * scale, 0.15D);
    }

    /**
     * 超载粒子：爆炸 + 火焰。
     */
    private static void spawnOverload(ClientLevel level, Vec3 pos) {
        double scale = scale(ElementCombatClientConfig.OVERLOAD_PARTICLE_SPREAD_SCALE.get());

        spawnSpread(level, pos, ParticleTypes.EXPLOSION, 4, 0.3D * scale, 0.1D);
        spawnSpread(level, pos, ParticleTypes.FLAME, 14, 0.5D * scale, 0.2D);
    }

    /**
     * 实际扩散系数 = 全局缩放系数 × 各反应局部系数。
     */
    private static double scale(double local) {
        return local * ElementCombatClientConfig.REACTION_GLOBAL_PARTICLE_SPREAD_SCALE.get();
    }

    /**
     * 复现原版 sendParticles 的散布：位置 = 中心 + 高斯随机偏移，速度 = 高斯随机 × speed。
     */
    private static void spawnSpread(
            ClientLevel level,
            Vec3 pos,
            ParticleOptions options,
            int count,
            double offset,
            double speed) {
        RandomSource random = level.random;

        // 随机偏移
        for (int i = 0; i < count; i++) {
            double dx = random.nextGaussian() * offset;
            double dy = random.nextGaussian() * offset;
            double dz = random.nextGaussian() * offset;

            level.addParticle(options,
                    pos.x + dx, pos.y + dy, pos.z + dz,
                    random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed);
        }
    }
}
