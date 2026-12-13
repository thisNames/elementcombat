package com.animator70.elementcombat.element.ice.capability;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 【冰】冰冻状态：冰元素攻击施加的"剩余冰冻 tick"。
 * 状态存 Capability，通过自定义网络包（SetFrozenPacket）同步到所有追踪者，
 * 不依赖 vanilla 的 MobEffect 同步（后者在 1.20.1 对远程实体同步不可靠）。
 *
 * 注意：冰冻是临时状态（10 秒），因此**不做持久化**（不实现 ICapabilitySerializable）。
 */
public class FrozenCapability {

    // 能力
    public static final Capability<FrozenCapability> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });

    // 剩余冰冻 tick（0 表示未冰冻）
    private int frozenTicks = 0;

    /**
     * 剩余冰冻 tick
     */
    public int getFrozenTicks() {
        return this.frozenTicks;
    }

    /**
     * 设置剩余冰冻 tick（负值会被钳制为 0）
     */
    public void setFrozenTicks(int ticks) {
        this.frozenTicks = Math.max(0, ticks);
    }

    /**
     * 是否处于冰冻状态
     */
    public boolean isFrozen() {
        return this.frozenTicks > 0;
    }

    /**
     * 客户端每 tick 递减剩余冰冻 tick（供裂纹 / 渐变动画读取剩余时长）。
     * 服务端不调用——服务端的剩余时长由 FROZEN 效果自身管理。
     * 调用：FrozenCapability.get(entity).ifPresent(FrozenCapability::tick);
     */
    public void tick() {
        if (this.frozenTicks > 0) {
            this.frozenTicks--;
        }
    }

    /**
     * 获取实体的冰冻 Capability
     */
    public static LazyOptional<FrozenCapability> get(Entity entity) {
        return entity.getCapability(CAPABILITY);
    }

    /**
     * 能力提供者：把 {@link FrozenCapability} 暴露给 Forge（不持久化，冰冻是临时状态）
     */
    public static class Provider implements ICapabilityProvider {
        private final FrozenCapability instance = new FrozenCapability();
        private final LazyOptional<FrozenCapability> lazy = LazyOptional.of(() -> this.instance);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return CAPABILITY.orEmpty(cap, this.lazy);
        }
    }
}
