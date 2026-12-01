package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.hostile.Rattled;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;

public class RattledRenderer extends AbstractSkeletonRenderer<Rattled, SkeletonRenderState> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/rattled.png");
    private static final Identifier OVERLAY = Goety.location("textures/entity/servants/skeleton/rattled_overlay.png");

    public RattledRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.STRAY, ModelLayers.STRAY_ARMOR);
        SkeletonModel<SkeletonRenderState> outer = new SkeletonModel<>(context.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
        this.addLayer(new RenderLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, SkeletonRenderState state, float yRot, float xRot) {
                coloredCutoutModelCopyLayerRender(outer, OVERLAY, pose, nodes, light, state, -1, 1);
            }
        });
    }

    @Override
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }

    @Override
    public void extractRenderState(Rattled entity, SkeletonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isShaking = state.isShaking || entity.tickCount % 100 > 80;
    }

    @Override
    public Identifier getTextureLocation(SkeletonRenderState state) {
        return TEXTURE;
    }
}
