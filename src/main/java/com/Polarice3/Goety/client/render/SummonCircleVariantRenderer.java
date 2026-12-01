package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.SummonCircleModel;
import com.Polarice3.Goety.common.entities.util.SummonCircleVariant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public class SummonCircleVariantRenderer extends EntityRenderer<SummonCircleVariant, SummonCircleRenderer.State> {
    private final SummonCircleModel model;

    public SummonCircleVariantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SummonCircleModel(context.bakeLayer(ModModelLayer.SUMMON_CIRCLE));
    }

    @Override
    public SummonCircleRenderer.State createRenderState() {
        return new SummonCircleRenderer.State();
    }

    @Override
    public void extractRenderState(SummonCircleVariant circle, SummonCircleRenderer.State state, float partialTick) {
        super.extractRenderState(circle, state, partialTick);
        state.texture = circle.getResourceLocation();
    }

    @Override
    public void submit(SummonCircleRenderer.State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        SummonCircleRenderer.submitCircle(this.model, 0.0F, pose, collector, state.texture, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        super.submit(state, pose, collector, camera);
    }
}
