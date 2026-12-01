package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ViciousPikeModel;
import com.Polarice3.Goety.common.entities.projectiles.ViciousPike;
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

public class ViciousPikeRenderer extends EntityRenderer<ViciousPike, ViciousPikeRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/vicious_pike.png");
    private final ViciousPikeModel model;

    public ViciousPikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ViciousPikeModel(context.bakeLayer(ModModelLayer.VICIOUS_PIKE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ViciousPike entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.progress = entity.getAnimationProgress(partialTick);
        state.yaw = entity.getYRot();
        state.animation.copyFrom(entity.mainAnimationState);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.progress == 0.0F) {
            return;
        }
        float scale = 2.25F;
        if (state.progress > 0.9F) {
            scale *= (1.0F - state.progress) / 0.1F;
        }
        poses.pushPose();
        poses.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        poses.scale(-scale, -scale, scale);
        poses.translate(0.0D, -0.73D, 0.0D);
        poses.scale(0.5F, 0.5F, 0.5F);
        collector.submitModel(this.model, state, poses, this.model.renderType(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }

    public static class State extends EntityRenderState {
        public final AnimationState animation = new AnimationState();
        float progress;
        float yaw;
    }
}
