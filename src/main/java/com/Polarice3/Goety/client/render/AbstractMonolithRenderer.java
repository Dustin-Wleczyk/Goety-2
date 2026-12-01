package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.MonolithModel;
import com.Polarice3.Goety.client.render.model.MonolithModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.Map;

public abstract class AbstractMonolithRenderer<T extends AbstractMonolith> extends EntityRenderer<T, State> {
    protected final MonolithModel model;

    protected AbstractMonolithRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new MonolithModel(context.bakeLayer(ModModelLayer.MONOLITH));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        state.emerging = entity.isEmerging();
        float height = entity.localEmergingTime();
        state.heightOffset = state.emerging || entity.isDescending() ? height - Math.min(height, entity.getAge()) : 0;
        state.activated = null;
        state.cracks = null;
        if (!state.emerging && !state.isInvisible) {
            state.activated = this.getActivatedTextureLocation(entity);
            if (entity.getCrackiness() != AbstractMonolith.Crackiness.NONE) {
                state.cracks = this.crackTextures().get(entity.getCrackiness());
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.scale(-1.0F, -1.0F, 1.0F);
        nodes.submitModel(this.model, state, pose, this.getTextureLocation(state), state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.outlineColor);
        if (state.activated != null) {
            nodes.order(1).submitModel(this.model, state, pose, state.activated, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        if (state.cracks != null) {
            nodes.order(2).submitModel(this.model, state, pose, RenderTypes.entityCutout(state.cracks),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public abstract Identifier getTextureLocation(State state);

    public abstract RenderType getActivatedTextureLocation(T monolith);

    public Map<AbstractMonolith.Crackiness, Identifier> crackTextures() {
        return Map.of();
    }
}
