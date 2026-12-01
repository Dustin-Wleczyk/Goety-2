package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.HoglinServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.hoglin.HoglinModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractHoglinRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.resources.Identifier;

public class HoglinServantRenderer extends AbstractHoglinRenderer<HoglinServant> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin.png");
    private static final Identifier BABY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin_baby.png");
    private static final Identifier BANDS = Goety.location("textures/entity/servants/hoglin_servant_bands.png");

    public HoglinServantRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.HOGLIN, ModelLayers.HOGLIN_BABY, 0.7F);
        this.addLayer(new RenderLayer<HoglinRenderState, HoglinModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, HoglinRenderState state, float yRot, float xRot) {
                coloredCutoutModelCopyLayerRender(getParentModel(), BANDS, pose, nodes, light, state, -1, 1);
            }
        });
    }

    @Override
    public void extractRenderState(HoglinServant entity, HoglinRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isConverting = entity.isConverting();
    }

    @Override
    public Identifier getTextureLocation(HoglinRenderState state) {
        return state.isBaby ? BABY_TEXTURE : TEXTURE;
    }

    @Override
    protected boolean isShaking(HoglinRenderState state) {
        return super.isShaking(state) || state.isConverting;
    }
}
