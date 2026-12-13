package com.animator70.elementcombat.element.ice.client;

import com.animator70.elementcombat.ElementCombatConstants;
import com.animator70.elementcombat.config.ElementCombatConfig;
import com.animator70.elementcombat.config.ElementCombatClientConfig;
import com.animator70.elementcombat.element.ice.capability.FrozenCapability;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 【冰】冰块视觉：当生物处于“冰冻”状态（FrozenCapability）时，在其身上渲染一个半透明的冰块立方体。
 * 纯视觉、无碰撞箱、不阻挡玩家。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID, value = Dist.CLIENT)
public class FrozenRenderHandler {

    // 冰块纹理（原版 Frost Walker 的冰纹理，随剩余时间递增裂纹：0 完整 → 3 快碎）
    private static final ResourceLocation[] ICE_TEXTURES = {
            new ResourceLocation("textures/block/frosted_ice_0.png"),
            new ResourceLocation("textures/block/frosted_ice_1.png"),
            new ResourceLocation("textures/block/frosted_ice_2.png"),
            new ResourceLocation("textures/block/frosted_ice_3.png"),
    };

    @SubscribeEvent
    public static void onPostRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();

        int frozenTicks = FrozenCapability
                .get(entity)
                .map(FrozenCapability::getFrozenTicks)
                .orElse(0);

        if (frozenTicks <= 0) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource bufferSource = event.getMultiBufferSource();
        int packedLight = event.getPackedLight();

        AABB box = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());

        box = box.inflate(0.25D);
        box = applyWidthScale(box);

        int crackStage = computeCrackStage(frozenTicks);
        RenderType renderType = RenderType.entityTranslucent(ICE_TEXTURES[crackStage]);
        VertexConsumer consumer = bufferSource.getBuffer(renderType);

        poseStack.pushPose();
        renderIceCube(poseStack, consumer, box, packedLight);
        poseStack.popPose();
    }

    /**
     * 客户端每 tick 递减所有实体的剩余冰冻 tick（供裂纹 / 渐变动画读取剩余时长）。
     * 只遍历渲染实体列表，未冰冻的实体 tick() 内部空转（开销可忽略）。
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null) {
            return;
        }

        for (Entity entity : mc.level.entitiesForRendering()) {
            FrozenCapability.get(entity).ifPresent(FrozenCapability::tick);
        }
    }

    /**
     * 按剩余冰冻 tick 计算裂纹阶段（0 完整 → 3 快碎）。
     * 剩余比例映射到 4 段：最后 25% 时间显示最多裂纹。
     */
    private static int computeCrackStage(int frozenTicks) {
        int maxTicks = ElementCombatConfig.ELEMENT_MARKER_DURATION.get();

        if (maxTicks <= 0 || frozenTicks >= maxTicks) {
            return 0;
        }

        double ratio = (double) frozenTicks / (double) maxTicks;

        return Math.min(3, (int) ((1.0 - ratio) * 4.0));
    }

    /**
     * 按配置对冰块做 x/z 中心缩放（高度 y 不变）。
     * scale = 1.0 时原样返回（现状）；<1 收窄露出四肢，>1 加宽。
     */
    private static AABB applyWidthScale(AABB box) {
        double scale = ElementCombatClientConfig.ICE_BLOCK_WIDTH.get();
        if (scale == 1.0D) {
            return box;
        }

        double cx = (box.minX + box.maxX) * 0.5D;
        double cz = (box.minZ + box.maxZ) * 0.5D;
        double hx = (box.maxX - box.minX) * 0.5D * scale;
        double hz = (box.maxZ - box.minZ) * 0.5D * scale;

        return new AABB(cx - hx, box.minY, cz - hz, cx + hx, box.maxY, cz + hz);
    }

    /**
     * 画一个轴对齐的带纹理立方体（6 个面）。
     */
    private static void renderIceCube(PoseStack poseStack, VertexConsumer buffer, AABB box, int packedLight) {
        PoseStack.Pose pose = poseStack.last();

        float minX = (float) box.minX;
        float maxX = (float) box.maxX;
        float minY = (float) box.minY;
        float maxY = (float) box.maxY;
        float minZ = (float) box.minZ;
        float maxZ = (float) box.maxZ;

        // 各方向边长（纹理单位：1 方块 = 1 张纹理）。UV 按边长平铺，缩放后格子不拉伸。
        float widthX = maxX - minX;
        float heightY = maxY - minY;
        float depthZ = maxZ - minZ;

        // 顶/底面（xz 平面）：u 沿 x，v 沿 z
        quad(buffer, pose, packedLight, 0, -1, 0, 0.0F, 0.0F, widthX, depthZ,
                minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
        quad(buffer, pose, packedLight, 0, 1, 0, 0.0F, 0.0F, widthX, depthZ,
                minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ);

        // 前/后面（xy 平面）：u 沿 x，v 沿 y
        quad(buffer, pose, packedLight, 0, 0, -1, 0.0F, 0.0F, widthX, heightY,
                minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ);
        quad(buffer, pose, packedLight, 0, 0, 1, 0.0F, 0.0F, widthX, heightY,
                maxX, minY, maxZ, minX, minY, maxZ, minX, maxY, maxZ, maxX, maxY, maxZ);

        // 左/右面（zy 平面）：u 沿 z，v 沿 y
        quad(buffer, pose, packedLight, -1, 0, 0, 0.0F, 0.0F, depthZ, heightY,
                minX, minY, maxZ, minX, minY, minZ, minX, maxY, minZ, minX, maxY, maxZ);
        quad(buffer, pose, packedLight, 1, 0, 0, 0.0F, 0.0F, depthZ, heightY,
                maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
    }

    /**
     * 写一个四边形面（4 个顶点）。
     * UV 按「世界空间边长」传入（1 方块 = 1 张纹理），而非归一化铺满，
     * 这样冰块被非等比缩放后纹理格子仍保持正方形、不会被拉伸。
     */
    private static void quad(VertexConsumer buffer, PoseStack.Pose pose, int packedLight,
            float nx, float ny, float nz,
            float u0, float v0, float u1, float v1,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4) {

        buffer.vertex(pose.pose(), x1, y1, z1).color(255, 255, 255, 255).uv(u0, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(nx, ny, nz).endVertex();
        buffer.vertex(pose.pose(), x2, y2, z2).color(255, 255, 255, 255).uv(u1, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(nx, ny, nz).endVertex();
        buffer.vertex(pose.pose(), x3, y3, z3).color(255, 255, 255, 255).uv(u1, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(nx, ny, nz).endVertex();
        buffer.vertex(pose.pose(), x4, y4, z4).color(255, 255, 255, 255).uv(u0, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(nx, ny, nz).endVertex();
    }
}
