package com.animator70.elementcombat.element.lightning.client;

import com.animator70.elementcombat.config.ElementCombatClientConfig;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * 【雷】蔓延成型闪电链粒子：继承 {@link LightningChainParticle}，
 * 与瞬时粒子共享同一套几何生成与双层发光渲染，唯一差异是「渲染时按进度逐段露出」，
 * 模拟闪电从中心向目标蔓延成型。
 *
 * 仅当客户端配置 {@code spreadDuration > 0} 时由 {@link ClientLightningRenderer} 选用；
 * 形态、配色、粗细、分支全部同源，只是显示时机不同。
 */
@OnlyIn(Dist.CLIENT)
public class SpreadLightningParticle extends LightningChainParticle {

    // 蔓延时长（tick）
    private final int spreadDuration;

    // 蔓延完成后完整显示的 tick 数
    private static final int HOLD_DURATION = 5;

    // 淡出 tick 数
    private static final int FADE_DURATION = 5;

    public SpreadLightningParticle(ClientLevel level, Vec3 start, Vec3 end) {
        super(level, start, end);

        this.spreadDuration = ElementCombatClientConfig.LIGHTNING_SPREAD_DURATION.get();

        // 生命周期 = 蔓延 + 完整显示 + 淡出
        this.lifetime = this.spreadDuration + HOLD_DURATION + FADE_DURATION;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        // 蔓延进度（0~1）
        float progress = this.spreadDuration > 0
                ? Math.min(1.0F, this.age / (float) this.spreadDuration)
                : 1.0F;

        // 不透明度：蔓延 + 完整显示阶段保持满，之后淡出
        int alpha = 255;
        int fadeStart = this.spreadDuration + HOLD_DURATION;
        if (this.age > fadeStart) {
            float fadeFraction = (this.age - fadeStart) / (float) FADE_DURATION;
            alpha = (int) (255 * (1.0F - Math.min(1.0F, fadeFraction)));
        }
        if (alpha <= 0) {
            return;
        }

        Vec3 cam = camera.getPosition();

        // 主链：按蔓延进度截断渲染（从中心端向目标端推进）
        renderSegments(buffer, cam, truncate(this.mainSegments, progress), 1.0D, alpha);

        // 分支：主链蔓延完成后再显示（简化：不精确跟随分支挂载点）
        if (progress >= 1.0F) {
            renderSegments(buffer, cam, this.branchSegments, 0.6D, alpha / 2);
        }
    }

    /**
     * 按进度截断分段列表：返回「已蔓延到」的前部分分段。
     */
    private static List<Vec3[]> truncate(List<Vec3[]> segments, float progress) {
        int total = segments.size();
        int visible = (int) Math.ceil(total * progress);

        if (visible <= 0) {
            return new ArrayList<>();
        }
        if (visible >= total) {
            return segments;
        }
        return new ArrayList<>(segments.subList(0, visible));
    }
}
