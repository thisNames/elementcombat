package com.animator70.elementcombat.network;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.element.ice.network.SetFrozenPacket;
import com.animator70.elementcombat.element.lightning.network.ChainLightningPacket;
import com.animator70.elementcombat.reaction.ReactionType;
import com.animator70.elementcombat.reaction.network.ReactionEffectPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;

/**
 * 网络
 */
public class ModNetwork {
    // 协议版本
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ElementCombatConstants.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static void register() {
        int id = 0;

        // 闪电链渲染包
        CHANNEL.messageBuilder(ChainLightningPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ChainLightningPacket::encode)
                .decoder(ChainLightningPacket::new)
                .consumerMainThread(ChainLightningPacket::handle)
                .add();

        // 冰冻状态同步包
        CHANNEL.messageBuilder(SetFrozenPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SetFrozenPacket::encode)
                .decoder(SetFrozenPacket::new)
                .consumerMainThread(SetFrozenPacket::handle)
                .add();

        // 反应特效包（服务端只发坐标，客户端渲染粒子）
        CHANNEL.messageBuilder(ReactionEffectPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ReactionEffectPacket::encode)
                .decoder(ReactionEffectPacket::new)
                .consumerMainThread(ReactionEffectPacket::handle)
                .add();
    }

    /**
     * 发送闪电链包，将搜索到的实体坐标发送给客户端，而非发送实体 ID（如果实体已死，特效可能会丢失）
     */
    public static void sendChainLightning(ServerLevel level, BlockPos center, List<Vec3> positions) {
        CHANNEL.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(
                center.getX() + 0.5,
                center.getY() + 0.5,
                center.getZ() + 0.5,
                ElementCombatConfig.LIGHTNING_SYNC_DISTANCE.get(),
                level.dimension())),
                new ChainLightningPacket(positions));
    }

    /**
     * 把冰冻状态同步给所有追踪该实体的客户端 + 实体自己
     */
    public static void sendFrozen(Entity entity, int frozenTicks) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                new SetFrozenPacket(entity.getId(), frozenTicks));
    }

    /**
     * 把反应特效发送给附近玩家：服务端只发「反应类型 + 中心坐标」，客户端自行渲染粒子。
     */
    public static void sendReactionEffect(ServerLevel level, Vec3 pos, ReactionType type) {
        CHANNEL.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(
                pos.x,
                pos.y,
                pos.z,
                ElementCombatConfig.REACTION_SYNC_DISTANCE.get(),
                level.dimension())),
                new ReactionEffectPacket(type, pos));
    }
}
