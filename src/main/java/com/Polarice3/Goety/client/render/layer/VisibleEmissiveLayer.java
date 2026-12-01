package com.Polarice3.Goety.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

import java.util.function.Function;

public class VisibleEmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final Function<S, RenderType> renderType;

    public VisibleEmissiveLayer(RenderLayerParent<S, M> renderer, Function<S, RenderType> renderType) {
        super(renderer);
        this.renderType = renderType;
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector queue, int light, S state, float yaw, float pitch) {
        if (!state.isInvisible) {
            queue.order(1).submitModel(this.getParentModel(), state, poses, this.renderType.apply(state),
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
