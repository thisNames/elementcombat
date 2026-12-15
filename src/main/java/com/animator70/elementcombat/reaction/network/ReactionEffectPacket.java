package com.animator70.elementcombat.reaction.network;

import com.animator70.elementcombat.reaction.ReactionType;
import com.animator70.elementcombat.reaction.client.ReactionEffectRenderer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 反应特效包：服务端只发「反应类型 + 中心坐标」，客户端自行渲染粒子。
 * 视觉参数（粒子类型 / 扩散范围）由客户端配置决定，服务端不参与。
 */
public class ReactionEffectPacket {
    private final ReactionType type;
    private final Vec3 pos;

    public ReactionEffectPacket(ReactionType type, Vec3 pos) {
        this.type = type;
        this.pos = pos;
    }

    public ReactionEffectPacket(FriendlyByteBuf buf) {
        this.type = buf.readEnum(ReactionType.class);
        this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(this.type);
        buf.writeDouble(this.pos.x);
        buf.writeDouble(this.pos.y);
        buf.writeDouble(this.pos.z);
    }

    /**
     * 处理包：在客户端渲染对应反应的特效粒子。
     */
    @SuppressWarnings("deprecation")
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            DistExecutor.runWhenOn(Dist.CLIENT, () -> {
                return () -> ReactionEffectRenderer.spawn(this.type, this.pos);
            });
        });

        context.setPacketHandled(true);
    }
}
