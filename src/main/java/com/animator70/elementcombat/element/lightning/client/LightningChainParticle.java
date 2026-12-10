package com.animator70.elementcombat.element.lightning.client;

import com.animator70.elementcombat.config.ElementCombatClientConfig;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 【雷】闪电链粒子：在两个实体之间生成锯齿状闪电。
 *
 * 视觉结构：
 * - 主链：一条锯齿状的链条（中点位移分形生成）；
 * - 分支：主链上随机长出侧枝，侧枝再继续分叉，形成类似菌类根茎的发散形状。
 *
 * 渲染为“外层光晕 + 内层亮芯”双层，加色混合叠加，随时间淡出。
 * 颜色从 {@link ElementCombatClientConfig} 读取，每个闪电使用独立随机种子保证形状不同。
 */
@OnlyIn(Dist.CLIENT)
public class LightningChainParticle extends Particle {

    /**
     * 自定义粒子渲染类型：
     * 用加色混合（SRC_ALPHA + ONE）画纯色四边形，关闭深度写入让闪电半透明叠加。
     */
    private static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override
        public void begin(BufferBuilder buffer, TextureManager textureManager) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);

            RenderSystem.setShader(GameRenderer::getPositionColorShader);

            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        }

        @Override
        public void end(Tesselator tesselator) {
            tesselator.end();

            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    };

    // 主链与分支的分段（每段为 [起点, 终点]）
    protected final List<Vec3[]> mainSegments = new ArrayList<>();
    protected final List<Vec3[]> branchSegments = new ArrayList<>();

    // 独立随机源：每个闪电用世界随机播种，保证每次形状不同
    private final Random rand;

    // 闪电链的总长度，用于按长度缩放宽度（短链更细）
    private final double totalLength;

    // 闪电链颜色（从配置读取）
    private final int outerColor;
    private final int innerColor;
    // 闪电链不透明度（从配置读取）
    private final float outerOpacity;
    private final float innerOpacity;
    // 闪电链宽度系数（从配置读取）
    private final double chainWidth;

    public LightningChainParticle(ClientLevel level, Vec3 start, Vec3 end) {
        super(level, start.x, start.y, start.z);

        this.rand = new Random(level.random.nextLong());
        this.totalLength = end.subtract(start).length();

        this.outerColor = ElementCombatClientConfig.LIGHTNING_OUTER_COLOR.get();
        this.innerColor = ElementCombatClientConfig.LIGHTNING_INNER_COLOR.get();
        this.outerOpacity = ElementCombatClientConfig.LIGHTNING_OUTER_OPACITY.get().floatValue();
        this.innerOpacity = ElementCombatClientConfig.LIGHTNING_INNER_OPACITY.get().floatValue();
        this.chainWidth = ElementCombatClientConfig.LIGHTNING_CHAIN_WIDTH.get();

        this.lifetime = 10 + this.rand.nextInt(5);
        this.age = 0;

        generateBolt(start, end);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        if (GameRenderer.getPositionColorShader() == null) {
            return ParticleRenderType.NO_RENDER;
        }
        return RENDER_TYPE;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float lifeFraction = this.age / (float) this.lifetime;
        int alpha = (int) (255 * (1.0F - lifeFraction));

        if (alpha <= 0) {
            return;
        }

        Vec3 cam = camera.getPosition();

        renderSegments(buffer, cam, this.mainSegments, 1.0D, alpha);
        renderSegments(buffer, cam, this.branchSegments, 0.6D, alpha / 2);
    }

    /**
     * 把一批分段画成“外层 + 内芯”的双层发光四边形
     */
    protected void renderSegments(
            VertexConsumer buffer,
            Vec3 cam,
            List<Vec3[]> segments,
            double widthScale,
            int alpha) {
        // 如果不透明度为 0，则不渲染
        if (alpha <= 0) {
            return;
        }

        int outerAlpha = (int) (alpha * this.outerOpacity);
        int innerAlpha = (int) (alpha * this.innerOpacity);

        for (Vec3[] segment : segments) {
            Vec3 a = segment[0].subtract(cam);
            Vec3 c = segment[1].subtract(cam);
            Vec3 dir = c.subtract(a);
            double len = dir.length();

            // 如果分段长度过短，则跳过渲染
            if (len < 1.0E-4D) {
                continue;
            }

            Vec3 mid = a.add(dir.scale(0.5D));

            Vec3 perpendicular = dir.cross(mid.scale(-1.0D)).normalize();

            double distFactor = mid.length() / 5.0D + 1.0D;
            double lengthFactor = 0.4D + 0.6D * Math.min(this.totalLength / 3.0D, 1.0D);
            double widthBase = 0.012D * distFactor * lengthFactor * this.chainWidth;

            emitQuad(buffer, a, c, perpendicular, widthBase * 2.5D * widthScale, this.outerColor, outerAlpha);
            emitQuad(buffer, a, c, perpendicular, widthBase * widthScale, this.innerColor, innerAlpha);
        }
    }

    /**
     * 以 a、c 为两端点，向宽度方向（perpendicular）两侧各展开 width 生成一个四边形。
     */
    private void emitQuad(
            VertexConsumer buffer,
            Vec3 a,
            Vec3 c,
            Vec3 perpendicular,
            double width,
            int color,
            int alpha) {
        Vec3 offset = perpendicular.scale(width);

        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        buffer.vertex(a.x - offset.x, a.y - offset.y, a.z - offset.z).color(r, g, b, alpha).endVertex();
        buffer.vertex(a.x + offset.x, a.y + offset.y, a.z + offset.z).color(r, g, b, alpha).endVertex();
        buffer.vertex(c.x + offset.x, c.y + offset.y, c.z + offset.z).color(r, g, b, alpha).endVertex();
        buffer.vertex(c.x - offset.x, c.y - offset.y, c.z - offset.z).color(r, g, b, alpha).endVertex();
    }

    /**
     * 生成整条闪电的几何：先做主链分形，再从主链中间点长出分支
     */
    private void generateBolt(Vec3 start, Vec3 end) {
        int levels = this.totalLength < 2.0D ? 2 : 4;
        double roughness = 0.3D + this.rand.nextDouble() * 0.2D;
        List<Vec3> mainPoints = displace(start, end, levels, roughness);

        // 添加链条
        addChain(mainPoints, this.mainSegments);

        double lengthScale = Math.min(this.totalLength / 3.0D, 1.0D);
        double branchChance = (0.4D + this.rand.nextDouble() * 0.3D) * lengthScale;

        for (int i = 1; i < mainPoints.size() - 1; i++) {
            if (this.rand.nextFloat() < branchChance) {
                double spreadAngle = 55.0D + this.rand.nextDouble() * 20.0D;
                double lengthFactor = 0.3D + this.rand.nextDouble() * 0.2D;

                // 递归生成分支
                growBranch(mainPoints, i, totalLength, spreadAngle, lengthFactor, 1);
            }
        }
    }

    /**
     * 从父链的某个中间点长出一条分支（递归）。
     */
    private void growBranch(
            List<Vec3> parentPoints,
            int index,
            double parentLength,
            double spreadAngle,
            double lengthFactor,
            int depth) {
        // 从父链的 index 位置取出两个点，计算分支方向和长度
        Vec3 from = parentPoints.get(index);
        Vec3 prev = parentPoints.get(index - 1);
        Vec3 next = parentPoints.get(index + 1);
        Vec3 tangent = next.subtract(prev).normalize();

        Vec3 branchDir = deviate(tangent, spreadAngle);
        double branchLength = parentLength * lengthFactor * (0.5D + this.rand.nextDouble());
        Vec3 to = from.add(branchDir.scale(branchLength));

        List<Vec3> branchPoints = displace(from, to, 2, 0.5D);

        // 添加链条
        addChain(branchPoints, this.branchSegments);

        if (depth > 0) {
            for (int j = 1; j < branchPoints.size() - 1; j++) {
                if (this.rand.nextFloat() < 0.35F) {
                    growBranch(branchPoints, j, branchLength, spreadAngle + 15.0D, 0.5D, depth - 1);
                }
            }
        }
    }

    /**
     * 中点位移分形（Midpoint Displacement）
     */
    private List<Vec3> displace(Vec3 start, Vec3 end, int levels, double roughness) {
        List<Vec3> pts = new ArrayList<>();

        pts.add(start);
        pts.add(end);

        double rough = roughness;
        for (int level = 0; level < levels; level++) {
            List<Vec3> next = new ArrayList<>();

            for (int i = 0; i < pts.size() - 1; i++) {
                Vec3 a = pts.get(i);
                Vec3 b = pts.get(i + 1);

                next.add(a);

                Vec3 dir = b.subtract(a);
                Vec3 mid = a.add(dir.scale(0.5D));
                Vec3 perpendicular = randomPerpendicular(dir);
                double offsetMagnitude = dir.length() * rough * (this.rand.nextDouble() * 2.0D - 1.0D);

                next.add(mid.add(perpendicular.scale(offsetMagnitude)));
            }

            next.add(pts.get(pts.size() - 1));

            pts = next;
            rough *= 0.7D;
        }

        return pts;
    }

    /**
     * 把一条点列按相邻两点拆成线段，追加到 segments 列表。
     */
    private void addChain(List<Vec3> points, List<Vec3[]> segments) {
        for (int i = 0; i < points.size() - 1; i++) {
            segments.add(new Vec3[] { points.get(i), points.get(i + 1) });
        }
    }

    /**
     * 将方向向量绕一个随机垂直轴旋转 [0, maxAngleDeg] 度（罗德里格斯旋转公式）。
     */
    private Vec3 deviate(Vec3 dir, double maxAngleDeg) {
        Vec3 axis = randomPerpendicular(dir);

        double angle = this.rand.nextDouble() * Math.toRadians(maxAngleDeg);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        return dir.scale(cos).add(axis.cross(dir).scale(sin)).normalize();
    }

    /**
     * 返回一个随机的、垂直于 dir 的单位向量。
     */
    private Vec3 randomPerpendicular(Vec3 dir) {
        Vec3 n = dir.normalize();

        Vec3 axis = n.cross(new Vec3(0.0D, 1.0D, 0.0D));

        if (axis.lengthSqr() < 1.0E-4D) {
            axis = n.cross(new Vec3(1.0D, 0.0D, 0.0D));
        }

        axis = axis.normalize();

        double angle = this.rand.nextDouble() * Math.PI * 2.0D;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        return axis.scale(cos).add(n.cross(axis).scale(sin)).normalize();
    }
}
