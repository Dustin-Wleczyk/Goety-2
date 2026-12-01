package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.effects.EvokerFangsModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FangsRenderer extends EntityRenderer<Fangs, EvokerFangsRenderState> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/evoker_fangs.png");
    private final EvokerFangsModel model;

    public FangsRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new EvokerFangsModel(context.bakeLayer(ModelLayers.EVOKER_FANGS));
    }

    @Override
    public EvokerFangsRenderState createRenderState() {
        return new EvokerFangsRenderState();
    }

    @Override
    public void extractRenderState(Fangs entity, EvokerFangsRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot();
        state.biteProgress = entity.getAnimationProgress(partialTick);
    }

    @Override
    public void submit(EvokerFangsRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.biteProgress == 0.0F) {
            return;
        }
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yRot);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0, -1.501, 0.0);
        collector.submitModel(this.model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
