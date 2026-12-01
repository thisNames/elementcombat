package com.animator70.elementcombat.element.ice.network;

import com.animator70.elementcombat.element.ice.capability.FrozenCapability;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;

import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 冰冻状态同步包（服务端 → 客户端）
 * 客户端收到后，把实体的冰冻 tick 写入其 Capability（供渲染层读取）。
 */
public class SetFrozenPacket {
    // 实体 id
    private final int entityId;
    // 剩余冰冻 tick（0 表示解除冰冻）
    private final int frozenTicks;

    public SetFrozenPacket(int entityId, int frozenTicks) {
        this.entityId = entityId;
        this.frozenTicks = frozenTicks;
    }

    public SetFrozenPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.frozenTicks = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.frozenTicks);
    }

    /**
     * 客户端接收：按实体 id 找到实体，把冰冻 tick 写入其 Capability。
     */
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();

            if (mc.level != null) {
                Entity entity = mc.level.getEntity(this.entityId);

                if (entity != null) {
                    FrozenCapability.get(entity).ifPresent(cap -> cap.setFrozenTicks(this.frozenTicks));
                }
            }
        });

        context.setPacketHandled(true);
    }
}
