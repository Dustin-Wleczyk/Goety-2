package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.EarthFistModel;
import com.Polarice3.Goety.common.entities.projectiles.EarthFist;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class EarthFistRenderer extends EntityRenderer<EarthFist, EarthFistRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/earth_fist.png");
    private final EarthFistModel model;

    public EarthFistRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new EarthFistModel(context.bakeLayer(ModModelLayer.EARTH_FIST));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EarthFist entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        state.started = entity.isSentSpikeEvent();
        state.attack.copyFrom(entity.attackAnimationState);
        state.retreat.copyFrom(entity.retreatAnimationState);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.started) {
            return;
        }
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0, -1.0, 0.0);
        pose.scale(1.5F, 1.5F, 1.5F);
        collector.submitModel(this.model, state, pose, this.model.renderType(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static class State extends EntityRenderState {
        public final AnimationState attack = new AnimationState();
        public final AnimationState retreat = new AnimationState();
        float yaw;
        boolean started;
    }
}
