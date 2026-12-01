package com.Polarice3.Goety.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public abstract class SpellBillboardRenderer<T extends Entity> extends EntityRenderer<T, SpellBillboardRenderer.State> {
    public SpellBillboardRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static final class State extends EntityRenderState {
        Identifier texture;
        float scale;
        float verticalOffset;
        float bottom = -0.25F;
        float minU;
        float maxU = 1.0F;
        boolean translucent;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T projectile, State state, float partialTick) {
        super.extractRenderState(projectile, state, partialTick);
        state.texture = this.getTextureLocation(projectile);
        state.scale = this.scale(projectile);
    }

    @Override
    protected int getBlockLightLevel(T projectile, BlockPos position) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(state.scale, state.scale, state.scale);
        pose.translate(0.0, state.verticalOffset, 0.0);
        pose.rotate(camera.orientation);
        pose.rotateDegrees(Axis.YP, 180.0F);
        int light = state.lightCoords;
        float bottom = state.bottom;
        float top = bottom + 1.0F;
        float minU = state.minU;
        float maxU = state.maxU;
        var type = state.translucent ? RenderTypes.entityTranslucent(state.texture) : RenderTypes.entityCutout(state.texture);
        collector.submitCustomGeometry(pose, type, (matrix, vertices) -> {
            vertex(vertices, matrix, -0.5F, bottom, minU, 1.0F, light);
            vertex(vertices, matrix, 0.5F, bottom, maxU, 1.0F, light);
            vertex(vertices, matrix, 0.5F, top, maxU, 0.0F, light);
            vertex(vertices, matrix, -0.5F, top, minU, 0.0F, light);
        });
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        vertices.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public float scale(T projectile) {
        return 1.5F;
    }

    public abstract Identifier getTextureLocation(T projectile);
}
