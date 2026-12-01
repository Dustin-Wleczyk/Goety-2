package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TridentStormModel;
import com.Polarice3.Goety.common.entities.util.TridentStorm;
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

public class TridentStormRenderer extends EntityRenderer<TridentStorm, TridentStormRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/trident_storm.png");
    private final TridentStormModel model;

    public TridentStormRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TridentStormModel(context.bakeLayer(ModModelLayer.TRIDENT_STORM));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TridentStorm entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.animation.copyFrom(entity.mainAnimationState);
        state.activated = entity.isActivated();
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0.0D, 1.6D, 0.0D);
        poses.rotateDegrees(Axis.ZP, 180.0F);
        collector.submitModel(this.model, state, poses, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }

    public static class State extends EntityRenderState {
        public final AnimationState animation = new AnimationState();
        public boolean activated;
    }
}
