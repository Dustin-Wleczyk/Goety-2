package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.IceBouquetModel;
import com.Polarice3.Goety.common.entities.projectiles.GroundProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

abstract class GroundEffectRenderer<T extends GroundProjectile> extends EntityRenderer<T, GroundEffectRenderer.State> {
    private final IceBouquetModel model;

    protected GroundEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new IceBouquetModel(context.bakeLayer(ModModelLayer.ICE_BOUQUET));
    }

    protected abstract Identifier texture(T entity);

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = this.texture(entity);
        state.yaw = entity.getYRot();
        state.progress = entity.getAnimationProgress(partialTick);
        state.width = state.progress;
        state.height = state.progress + 0.25F;
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.progress == 0.0F) {
            return;
        }
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-state.width, -state.height, state.width);
        pose.translate(0.0, -1.45, 0.0);
        collector.submitModel(this.model, state, pose, this.model.renderType(state.texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, state.outlineColor);
        collector.order(1).submitModel(this.model, state, pose, ModRenderType.wraith(state.texture),
                15728640, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    static class State extends EntityRenderState {
        Identifier texture;
        float yaw;
        float progress;
        float width;
        float height;
    }
}
