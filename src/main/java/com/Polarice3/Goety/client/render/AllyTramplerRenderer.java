package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TramplerModel;
import com.Polarice3.Goety.client.render.model.TramplerModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyTrampler;
import com.Polarice3.Goety.common.items.TramplerArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class AllyTramplerRenderer extends MobRenderer<AllyTrampler, State, TramplerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/trampler/trampler.png");
    private static final Identifier UNARMORED = Goety.location("textures/entity/illagers/trampler/unarmored_trampler.png");

    public AllyTramplerRenderer(EntityRendererProvider.Context context) {
        super(context, new TramplerModel(context.bakeLayer(ModModelLayer.TRAMPLER)), 0.5F);
        this.addLayer(new TramplerRenderer.TramplerArmorLayer(this, context.getModelSet()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AllyTrampler entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractPose(entity, partialTick, entity.getStandingAnimationScale(partialTick), entity.getMouthAnim(partialTick));
        state.armorTexture = entity.getArmor().getItem() instanceof TramplerArmorItem armor ? armor.getTexture() : null;
        state.saddled = entity.hasSaddle();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.saddled ? TEXTURE : UNARMORED;
    }
}
