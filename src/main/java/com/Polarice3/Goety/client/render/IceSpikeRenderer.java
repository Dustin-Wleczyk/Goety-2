package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.IceSpike;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class IceSpikeRenderer<T extends IceSpike> extends ArrowRenderer<T, ArrowRenderState> {
    public static final Identifier TEXTURE_LOCATION = Goety.location("textures/entity/projectiles/ice_spike.png");

    private final float scale;

    public IceSpikeRenderer(EntityRendererProvider.Context context) {
        this(context, 0.05625F);
    }

    protected IceSpikeRenderer(EntityRendererProvider.Context context, float scale) {
        super(context);
        this.scale = scale;
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    public void submit(ArrowRenderState state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        pose.rotateDegrees(Axis.ZP, state.xRot);
        if (state.shake > 0.0F) {
            pose.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 3.0F) * state.shake);
        }
        pose.rotateDegrees(Axis.XP, 45.0F);
        pose.scale(this.scale, this.scale, this.scale);
        pose.translate(-4.0D, 0.0D, 0.0D);
        nodes.submitCustomGeometry(pose, RenderTypes.entityCutoutCull(TEXTURE_LOCATION),
                (matrix, vertices) -> this.body(vertices, matrix, LightCoordsUtil.FULL_BRIGHT, 0.15F));
        pose.popPose();
    }

    private void body(VertexConsumer vertexConsumer, PoseStack.Pose sourcePose, int packedLight, float alpha) {
        PoseStack.Pose posestack$pose = sourcePose.copy();
        Matrix4f matrix4f = posestack$pose.pose();
        Matrix3f matrix3f = posestack$pose.normal();
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix4f, matrix3f, vertexConsumer, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, packedLight, alpha);

        for(int j = 0; j < 4; ++j) {
            posestack$pose.rotate(Axis.XP.rotationDegrees(90.0F));
            this.vertex(matrix4f, matrix3f, vertexConsumer, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix4f, matrix3f, vertexConsumer, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix4f, matrix3f, vertexConsumer, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix4f, matrix3f, vertexConsumer, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, packedLight, alpha);
        }
    }

    public void vertex(Matrix4f p_113826_, Matrix3f p_113827_, VertexConsumer p_113828_, int p_113829_, int p_113830_, int p_113831_, float p_113832_, float p_113833_, int p_113834_, int p_113835_, int p_113836_, int p_113837_, float alpha) {
        RenderBlockUtils.setNormal(p_113828_.addVertex(p_113826_, (float)p_113829_, (float)p_113830_, (float)p_113831_).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(p_113832_, p_113833_).setOverlay(OverlayTexture.NO_OVERLAY).setLight(p_113837_), p_113827_, (float)p_113834_, (float)p_113836_, (float)p_113835_);
    }

    @Override
    public Identifier getTextureLocation(ArrowRenderState state) {
        return TEXTURE_LOCATION;
    }
}
