package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.CycloneModel;
import com.Polarice3.Goety.common.entities.projectiles.AbstractCyclone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class CycloneRenderer<T extends AbstractCyclone> extends EntityRenderer<T, CycloneRenderer.State> {
    private final CycloneModel model;
    private final RenderType renderType;
    private final int color;

    public CycloneRenderer(EntityRendererProvider.Context context) {
        this(context, RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/cyclone.png")), 0x73FFFFFF);
    }

    protected CycloneRenderer(EntityRendererProvider.Context context, RenderType renderType, int color) {
        super(context);
        this.model = new CycloneModel(context.bakeLayer(ModModelLayer.FIRE_TORNADO));
        this.renderType = renderType;
        this.color = color;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0, state.boundingBoxHeight, 0.0);
        pose.rotateDegrees(Axis.ZP, 180.0F);
        pose.scale(state.size, state.size, state.size);
        collector.submitModel(this.model, state, pose, this.renderType, state.lightCoords,
                OverlayTexture.NO_OVERLAY, this.color, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static class State extends EntityRenderState {
        float size;
    }
}
