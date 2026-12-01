package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.SpriteMob;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class SpriteMobRenderer extends EntityRenderer<SpriteMob, SpriteMobRenderer.State> {
    private static final Identifier TEXTURE_LOCATION = Goety.location("textures/entity/servants/sprite_core.png");
    private static final Identifier CAGE_LOCATION = Goety.location("textures/entity/servants/sprite_cage.png");
    private static final RenderType RENDER_TYPE = RenderTypes.eyes(TEXTURE_LOCATION);
    private static final RenderType RENDER_TYPE2 = RenderTypes.entityTranslucentCull(CAGE_LOCATION);
    private static final float SIN_45 = (float)Math.sin((Math.PI / 4D));
    private final ModelPart glass;

    public SpriteMobRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart modelpart = context.bakeLayer(ModModelLayer.CRYSTAL_EFFECT);
        this.glass = modelpart.getChild("glass");
    }

    @Override
    protected int getBlockLightLevel(SpriteMob entity, BlockPos blockPos) {
        return 15;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SpriteMob entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.tick = entity.tickCount;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int tick = state.tick;
        int light = state.lightCoords;
        float pulse = Mth.sin(tick / 5.0F) * 0.2F + 1.2F;
        float firstU = tick % 16 / 16.0F;
        float lastU = firstU + 0.0625F;

        pose.pushPose();
        pose.scale(pulse, pulse, pulse);
        pose.translate(0.0, 0.25, 0.0);
        pose.rotate(camera.orientation);
        pose.rotateDegrees(Axis.YP, 180.0F);
        collector.submitCustomGeometry(pose, RENDER_TYPE, (frame, vertices) -> {
            Matrix4f matrix = frame.pose();
            Matrix3f normal = frame.normal();
            vertex(vertices, matrix, normal, light, -0.5F, -0.5F, firstU, 1.0F);
            vertex(vertices, matrix, normal, light, 0.5F, -0.5F, lastU, 1.0F);
            vertex(vertices, matrix, normal, light, 0.5F, 0.5F, lastU, 0.0F);
            vertex(vertices, matrix, normal, light, -0.5F, 0.5F, firstU, 0.0F);
        });
        pose.popPose();

        float turn = state.ageInTicks * 9.0F;
        Quaternionf incline = new Quaternionf().setAngleAxis(Mth.PI / 3.0F, SIN_45, 0.0F, SIN_45);
        pose.pushPose();
        pose.scale(1.25F, 1.25F, 1.25F);
        pose.rotateDegrees(Axis.YP, turn);
        pose.translate(0.0, 0.25, 0.0);
        pose.rotate(incline);
        collector.submitModelPart(this.glass, pose, RENDER_TYPE2, light, OverlayTexture.NO_OVERLAY, null,
                ARGB.colorFromFloat(0.25F, 1.0F, 1.0F, 1.0F));
        pose.scale(0.875F, 0.875F, 0.875F);
        pose.rotate(incline);
        pose.rotateDegrees(Axis.YP, turn);
        collector.submitModelPart(this.glass, pose, RENDER_TYPE2, light, OverlayTexture.NO_OVERLAY, null,
                ARGB.colorFromFloat(0.5F, 1.0F, 1.0F, 1.0F));
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, int packedLight, float xPos, float yPos, float u, float v) {
        RenderBlockUtils.setNormal(consumer.addVertex(matrix4f, xPos, yPos , 0.0F)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                , matrix3f, 0.0F, 1.0F, 0.0F);
    }

    public static class State extends EntityRenderState {
        private int tick;
    }
}
