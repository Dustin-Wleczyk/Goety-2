package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.util.SummonApostle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class SummonApostleRenderer extends EntityRenderer<SummonApostle, EntityRenderState> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/cultist/summon_apostle.png");
    public static final Identifier RING = Goety.location("textures/entity/cultist/summon_apostle_ring.png");

    public SummonApostleRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float age = state.ageInTicks;
        float size = age >= 440 ? (450 - age) / 10 * 3 : Mth.clamp(age * 0.1F, 0.0F, 3.0F);
        submitRing(pose, collector, RenderTypes.entityCutout(TEXTURE), size, 0.001F, 90.0F + age);
        submitRing(pose, collector, RenderTypes.entityCutout(RING), size, Mth.clamp(age * 0.3F, 0.001F, 2.001F), 90.0F - age / 2);
        submitRing(pose, collector, RenderTypes.entityCutout(RING), size, Mth.clamp(age * 0.6F, 0.001F, 4.001F), 90.0F + age / 2);
    }

    private void submitRing(PoseStack pose, SubmitNodeCollector collector, RenderType layer,
                            float size, float height, float rotation) {
        pose.pushPose();
        pose.translate(0.0F, height, 0.0F);
        pose.scale(size, size, size);
        pose.rotateDegrees(Axis.YP, rotation);
        collector.submitCustomGeometry(pose, layer, (frame, vertices) -> drawRing(frame.pose(), frame.normal(), vertices));
        pose.popPose();
    }

    public void drawRing(Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer consumer) {
        this.drawVertex(matrix4f, matrix3f, consumer, -1.0F, 0.0F, -1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, -1.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, 1.0F, 0.0F, -1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
    }

    public void drawVertex(Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(matrix4f, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT), matrix3f, normalX, normalY, normalZ);
    }

    @Override
    public boolean shouldRender(SummonApostle entity, Frustum frustum, double cameraX, double cameraY, double cameraZ,
                                float partialTick) {
        if (!this.affectedByCulling(entity)) {
            return true;
        }
        AABB bounds = this.getBoundingBoxForCulling(entity, partialTick).inflate(16.0D);
        if (bounds.hasNaN() || bounds.getSize() == 0.0D) {
            double size = 32.0D;
            bounds = new AABB(entity.getX() - size, entity.getY() - size, entity.getZ() - size,
                    entity.getX() + size, entity.getY() + size, entity.getZ() + size);
        }
        return frustum.isVisible(bounds);
    }
}
