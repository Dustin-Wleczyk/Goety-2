package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TramplerModel;
import com.Polarice3.Goety.client.render.model.TramplerModel.State;
import com.Polarice3.Goety.common.entities.hostile.illagers.Trampler;
import com.Polarice3.Goety.common.items.TramplerArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class TramplerRenderer extends MobRenderer<Trampler, State, TramplerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/trampler/trampler.png");

    public TramplerRenderer(EntityRendererProvider.Context context) {
        super(context, new TramplerModel(context.bakeLayer(ModModelLayer.TRAMPLER)), 0.5F);
        this.addLayer(new TramplerArmorLayer(this, context.getModelSet()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Trampler entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractPose(entity, partialTick, entity.getStandingAnimationScale(partialTick), entity.getMouthAnim(partialTick));
        state.armorTexture = entity.getArmor().getItem() instanceof TramplerArmorItem armor ? armor.getTexture() : null;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    static class TramplerArmorLayer extends RenderLayer<State, TramplerModel> {
        private final TramplerModel model;

        TramplerArmorLayer(RenderLayerParent<State, TramplerModel> parent, EntityModelSet models) {
            super(parent);
            this.model = new TramplerModel(models.bakeLayer(ModModelLayer.TRAMPLER));
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
            if (state.armorTexture != null) {
                collector.submitModel(this.model, state, pose, RenderTypes.entityCutout(state.armorTexture),
                        light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        }
    }
}
