package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SpikeModel;
import com.Polarice3.Goety.client.render.model.SpikeModel.State;
import com.Polarice3.Goety.common.entities.projectiles.Spike;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SpikeRenderer extends EntityRenderer<Spike, State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/spike.png");
    private final SpikeModel model;

    public SpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SpikeModel(context.bakeLayer(ModModelLayer.SPIKE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Spike entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.progress = entity.getAnimationProgress(partialTick);
        state.yaw = entity.getYRot();
        state.spin = state.ageInTicks * 0.1F;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        if (state.progress == 0.0F) {
            return;
        }
        float scale = state.progress > 0.9F ? (1.0F - state.progress) * 20.0F : 2.0F;
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-scale, -scale, scale);
        pose.translate(0.0F, -0.626F, 0.0F);
        pose.scale(0.5F, 0.5F, 0.5F);
        nodes.submitModel(this.model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }
}
